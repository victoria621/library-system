package by.bntu.library.service;

import by.bntu.library.dto.IssueRequest;
import by.bntu.library.dto.LoanDto;
import by.bntu.library.dto.LoanFilter;
import by.bntu.library.dto.Page;
import by.bntu.library.dto.PageRequest;

public interface LoanService {

    Page<LoanDto> search(LoanFilter filter, PageRequest pageRequest);

    LoanDto get(long id);

    /** Выдача книги читателю (атомарная операция: остаток книги + запись в журнале). */
    LoanDto issue(IssueRequest request, long issuedByUserId);

    /** Приём книги: закрытие записи, расчёт штрафа, возврат экземпляра в фонд. */
    LoanDto returnBook(long loanId);

    /** Переводит просроченные выдачи в статус OVERDUE; возвращает число изменённых записей. */
    int refreshOverdue();
}
