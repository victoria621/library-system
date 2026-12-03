package by.bntu.library.support;

import by.bntu.library.dao.LoanDao;
import by.bntu.library.dto.LoanDto;
import by.bntu.library.dto.LoanFilter;
import by.bntu.library.dto.Page;
import by.bntu.library.dto.PageRequest;
import by.bntu.library.model.Loan;
import by.bntu.library.model.LoanStatus;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class InMemoryLoanDao implements LoanDao {

    final Map<Long, Loan> data = new HashMap<>();
    private final InMemoryBookDao books;
    private final InMemoryReaderDao readers;
    private long sequence = 0;

    public InMemoryLoanDao(InMemoryBookDao books, InMemoryReaderDao readers) {
        this.books = books;
        this.readers = readers;
    }

    @Override
    public long insert(Loan loan) {
        long id = ++sequence;
        data.put(id, new Loan(id, loan.bookId(), loan.readerId(), loan.issuedBy(), loan.issueDate(),
                loan.dueDate(), loan.returnDate(), loan.status(), loan.fine()));
        return id;
    }

    @Override
    public void update(Loan loan) {
        data.put(loan.id(), loan);
    }

    @Override
    public Optional<Loan> findById(long id) {
        return Optional.ofNullable(data.get(id));
    }

    @Override
    public Optional<LoanDto> findDtoById(long id) {
        return Optional.ofNullable(data.get(id)).map(this::toDto);
    }

    @Override
    public Page<LoanDto> search(LoanFilter filter, PageRequest pageRequest) {
        List<LoanDto> all = data.values().stream()
                .filter(l -> filter.status() == null || l.status() == filter.status())
                .map(this::toDto).toList();
        return new Page<>(all, all.size(), pageRequest.page(), pageRequest.size());
    }

    @Override
    public long countActiveByReader(long readerId) {
        return data.values().stream().filter(l -> l.readerId() == readerId && l.status().isActive()).count();
    }

    @Override
    public long countOverdueByReader(long readerId, LocalDate today) {
        return data.values().stream().filter(l -> l.readerId() == readerId && l.status().isActive()
                && l.dueDate().isBefore(today)).count();
    }

    @Override
    public boolean existsActive(long readerId, long bookId) {
        return data.values().stream().anyMatch(l -> l.readerId() == readerId && l.bookId() == bookId
                && l.status().isActive());
    }

    @Override
    public long countByBook(long bookId) {
        return data.values().stream().filter(l -> l.bookId() == bookId).count();
    }

    @Override
    public long countByReader(long readerId) {
        return data.values().stream().filter(l -> l.readerId() == readerId).count();
    }

    @Override
    public int markOverdue(LocalDate today) {
        int changed = 0;
        for (Loan l : List.copyOf(data.values())) {
            if (l.status() == LoanStatus.ISSUED && l.dueDate().isBefore(today)) {
                data.put(l.id(), new Loan(l.id(), l.bookId(), l.readerId(), l.issuedBy(), l.issueDate(),
                        l.dueDate(), l.returnDate(), LoanStatus.OVERDUE, l.fine()));
                changed++;
            }
        }
        return changed;
    }

    private LoanDto toDto(Loan l) {
        String title = books.findById(l.bookId()).map(b -> b.title()).orElse("?");
        var reader = readers.findById(l.readerId());
        return new LoanDto(l.id(), l.bookId(), title, l.readerId(),
                reader.map(r -> r.fullName()).orElse("?"), reader.map(r -> r.cardNumber()).orElse("?"),
                l.issueDate(), l.dueDate(), l.returnDate(), l.status(), l.fine(), 0L, l.fine());
    }
}
