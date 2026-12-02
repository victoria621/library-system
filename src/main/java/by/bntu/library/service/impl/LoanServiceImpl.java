package by.bntu.library.service.impl;

import by.bntu.library.dao.LoanDao;
import by.bntu.library.dao.TransactionManager;
import by.bntu.library.dto.BookDto;
import by.bntu.library.dto.IssueRequest;
import by.bntu.library.dto.LoanDto;
import by.bntu.library.dto.LoanFilter;
import by.bntu.library.dto.Page;
import by.bntu.library.dto.PageRequest;
import by.bntu.library.exception.BusinessRuleException;
import by.bntu.library.exception.EntityNotFoundException;
import by.bntu.library.exception.ValidationException;
import by.bntu.library.model.Loan;
import by.bntu.library.model.LoanStatus;
import by.bntu.library.model.Reader;
import by.bntu.library.service.FineCalculator;
import by.bntu.library.service.LoanPolicy;
import by.bntu.library.service.LoanService;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Logger;

/**
 * Бизнес-логика журнала выдачи. Критические операции (выдача и возврат) защищены
 * {@link ReentrantLock} на уровне приложения и блокировкой строки книги на уровне БД
 * (SELECT ... FOR UPDATE), а изменения нескольких таблиц выполняются в одной транзакции.
 */
public final class LoanServiceImpl implements LoanService {

    private static final Logger LOG = Logger.getLogger(LoanServiceImpl.class.getName());

    private final LoanDao loanDao;
    private final TransactionManager transactions;
    private final Clock clock;
    private final LoanPolicy policy;
    private final FineCalculator fineCalculator;
    private final ReentrantLock lock = new ReentrantLock();

    public LoanServiceImpl(LoanDao loanDao, TransactionManager transactions, Clock clock,
                           LoanPolicy policy, FineCalculator fineCalculator) {
        this.loanDao = loanDao;
        this.transactions = transactions;
        this.clock = clock;
        this.policy = policy;
        this.fineCalculator = fineCalculator;
    }

    @Override
    public Page<LoanDto> search(LoanFilter filter, PageRequest pageRequest) {
        LocalDate today = LocalDate.now(clock);
        return loanDao.search(filter, pageRequest).map(dto -> enrich(dto, today));
    }

    @Override
    public LoanDto get(long id) {
        LoanDto dto = loanDao.findDtoById(id)
                .orElseThrow(() -> new EntityNotFoundException("Запись журнала не найдена"));
        return enrich(dto, LocalDate.now(clock));
    }

    @Override
    public LoanDto issue(IssueRequest request, long issuedByUserId) {
        int days = validateIssue(request);
        lock.lock();
        try {
            LocalDate today = LocalDate.now(clock);
            long loanId = transactions.execute(session -> {
                if (!session.books().lockForUpdate(request.bookId())) {
                    throw new EntityNotFoundException("Книга не найдена");
                }
                BookDto book = session.books().findById(request.bookId())
                        .orElseThrow(() -> new EntityNotFoundException("Книга не найдена"));
                Reader reader = session.readers().findById(request.readerId())
                        .orElseThrow(() -> new EntityNotFoundException("Читатель не найден"));

                if (book.availableCopies() <= 0) {
                    throw new BusinessRuleException("Нет свободных экземпляров книги «" + book.title() + "»");
                }
                long overdue = session.loans().countOverdueByReader(reader.id(), today);
                if (overdue > 0) {
                    throw new BusinessRuleException("У читателя есть просроченные книги (" + overdue
                            + "), выдача запрещена до их возврата");
                }
                long active = session.loans().countActiveByReader(reader.id());
                if (active >= policy.maxActiveLoans()) {
                    throw new BusinessRuleException("Достигнут лимит выдач на одного читателя ("
                            + policy.maxActiveLoans() + ")");
                }
                if (session.loans().existsActive(reader.id(), book.id())) {
                    throw new BusinessRuleException("Читатель уже взял эту книгу и ещё не вернул её");
                }
                if (!session.books().decrementAvailable(book.id())) {
                    throw new BusinessRuleException("Нет свободных экземпляров книги «" + book.title() + "»");
                }
                return session.loans().insert(new Loan(0, book.id(), reader.id(), issuedByUserId, today,
                        today.plusDays(days), null, LoanStatus.ISSUED, BigDecimal.ZERO.setScale(2)));
            });
            LOG.info("Выдача книги: loanId=" + loanId + ", bookId=" + request.bookId()
                    + ", readerId=" + request.readerId() + ", срок " + days + " дн.");
            return get(loanId);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public LoanDto returnBook(long loanId) {
        lock.lock();
        try {
            LocalDate today = LocalDate.now(clock);
            transactions.run(session -> {
                Loan loan = session.loans().findById(loanId)
                        .orElseThrow(() -> new EntityNotFoundException("Запись журнала не найдена"));
                if (loan.status() == LoanStatus.RETURNED) {
                    throw new BusinessRuleException("Книга уже возвращена " + loan.returnDate());
                }
                if (!session.books().lockForUpdate(loan.bookId())) {
                    throw new EntityNotFoundException("Книга не найдена");
                }
                BigDecimal fine = fineCalculator.calculate(loan.dueDate(), today);
                session.loans().update(loan.returned(today, fine));
                if (!session.books().incrementAvailable(loan.bookId())) {
                    throw new BusinessRuleException("Нарушена целостность остатков книги, возврат отменён");
                }
            });
            LoanDto result = get(loanId);
            LOG.info("Возврат книги: loanId=" + loanId + ", штраф=" + result.fine());
            return result;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public int refreshOverdue() {
        int changed = loanDao.markOverdue(LocalDate.now(clock));
        if (changed > 0) {
            LOG.info("Фоновая проверка: переведено в статус OVERDUE записей: " + changed);
        }
        return changed;
    }

    private int validateIssue(IssueRequest request) {
        if (request == null) {
            throw new ValidationException("Пустой запрос");
        }
        int days = request.days() == 0 ? policy.defaultDays() : request.days();
        new by.bntu.library.service.Validator()
                .check(request.bookId() > 0, "Необходимо выбрать книгу")
                .check(request.readerId() > 0, "Необходимо выбрать читателя")
                .range("Срок выдачи (дней)", days, 1, policy.maxDays())
                .throwIfInvalid();
        return days;
    }

    /** Вычисляет просрочку и актуальный штраф для невозвращённых книг. */
    private LoanDto enrich(LoanDto dto, LocalDate today) {
        if (dto.status().isActive() && dto.dueDate().isBefore(today)) {
            return dto.withOverdue(LoanStatus.OVERDUE, fineCalculator.overdueDays(dto.dueDate(), today),
                    fineCalculator.calculate(dto.dueDate(), today));
        }
        return dto;
    }
}
