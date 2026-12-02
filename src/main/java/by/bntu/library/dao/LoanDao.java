package by.bntu.library.dao;

import by.bntu.library.dto.LoanDto;
import by.bntu.library.dto.LoanFilter;
import by.bntu.library.dto.Page;
import by.bntu.library.dto.PageRequest;
import by.bntu.library.model.Loan;

import java.time.LocalDate;
import java.util.Optional;

public interface LoanDao {

    long insert(Loan loan);

    /** Обновляет статус, дату возврата и штраф записи журнала. */
    void update(Loan loan);

    Optional<Loan> findById(long id);

    Optional<LoanDto> findDtoById(long id);

    Page<LoanDto> search(LoanFilter filter, PageRequest pageRequest);

    long countActiveByReader(long readerId);

    /** Количество просроченных выдач читателя на дату today. */
    long countOverdueByReader(long readerId, LocalDate today);

    boolean existsActive(long readerId, long bookId);

    long countByBook(long bookId);

    long countByReader(long readerId);

    /** Переводит выданные книги с истёкшим сроком в статус OVERDUE; возвращает число изменённых записей. */
    int markOverdue(LocalDate today);
}
