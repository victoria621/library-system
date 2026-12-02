package by.bntu.library.service.impl;

import by.bntu.library.dao.LoanDao;
import by.bntu.library.dao.ReaderDao;
import by.bntu.library.dto.Page;
import by.bntu.library.dto.PageRequest;
import by.bntu.library.dto.ReaderFilter;
import by.bntu.library.dto.ReaderRequest;
import by.bntu.library.exception.BusinessRuleException;
import by.bntu.library.exception.EntityNotFoundException;
import by.bntu.library.exception.ValidationException;
import by.bntu.library.model.Reader;
import by.bntu.library.service.ReaderService;
import by.bntu.library.service.Validator;

import java.time.Clock;
import java.time.LocalDate;
import java.util.logging.Logger;

public final class ReaderServiceImpl implements ReaderService {

    private static final Logger LOG = Logger.getLogger(ReaderServiceImpl.class.getName());

    private final ReaderDao readerDao;
    private final LoanDao loanDao;
    private final Clock clock;

    public ReaderServiceImpl(ReaderDao readerDao, LoanDao loanDao, Clock clock) {
        this.readerDao = readerDao;
        this.loanDao = loanDao;
        this.clock = clock;
    }

    @Override
    public Page<Reader> search(ReaderFilter filter, PageRequest pageRequest) {
        return readerDao.search(filter, pageRequest);
    }

    @Override
    public Reader get(long id) {
        return readerDao.findById(id).orElseThrow(() -> new EntityNotFoundException("Читатель не найден"));
    }

    @Override
    public Reader create(ReaderRequest request) {
        validate(request);
        String card = request.cardNumber().trim();
        if (readerDao.existsByCardNumber(card, 0)) {
            throw new BusinessRuleException("Читатель с билетом № " + card + " уже зарегистрирован");
        }
        Reader reader = new Reader(0, request.fullName().trim(), card, request.studentGroup().trim(),
                request.phone().trim(), LocalDate.now(clock));
        long id = readerDao.insert(reader);
        LOG.info("Зарегистрирован читатель id=" + id);
        return reader.withId(id);
    }

    @Override
    public Reader update(long id, ReaderRequest request) {
        validate(request);
        Reader current = get(id);
        String card = request.cardNumber().trim();
        if (readerDao.existsByCardNumber(card, id)) {
            throw new BusinessRuleException("Читатель с билетом № " + card + " уже зарегистрирован");
        }
        Reader updated = new Reader(id, request.fullName().trim(), card, request.studentGroup().trim(),
                request.phone().trim(), current.registeredAt());
        readerDao.update(updated);
        LOG.info("Изменены данные читателя id=" + id);
        return updated;
    }

    @Override
    public void delete(long id) {
        get(id);
        if (loanDao.countByReader(id) > 0) {
            throw new BusinessRuleException(
                    "Нельзя удалить читателя, у которого есть записи в журнале выдачи");
        }
        readerDao.delete(id);
        LOG.info("Удалён читатель id=" + id);
    }

    private void validate(ReaderRequest request) {
        if (request == null) {
            throw new ValidationException("Пустой запрос");
        }
        new Validator()
                .notBlank("ФИО", request.fullName(), 150)
                .matches("ФИО", request.fullName(), Validator.FULL_NAME, "допустимы буквы, пробелы, точка, дефис")
                .notBlank("Номер читательского билета", request.cardNumber(), 8)
                .matches("Номер читательского билета", request.cardNumber(), Validator.CARD_NUMBER, "ровно 8 цифр")
                .notBlank("Группа", request.studentGroup(), 20)
                .matches("Группа", request.studentGroup(), Validator.STUDENT_GROUP, "3-20 букв, цифр или дефисов")
                .notBlank("Телефон", request.phone(), 20)
                .matches("Телефон", request.phone(), Validator.PHONE, "формат +375291234567 (9-15 цифр)")
                .throwIfInvalid();
    }
}
