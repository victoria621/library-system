package by.bntu.library.service;

import by.bntu.library.dto.BookDto;
import by.bntu.library.dto.BookRequest;
import by.bntu.library.dto.IssueRequest;
import by.bntu.library.exception.BusinessRuleException;
import by.bntu.library.exception.EntityNotFoundException;
import by.bntu.library.exception.ValidationException;
import by.bntu.library.support.Fixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BookServiceTest {

    private Fixture f;

    @BeforeEach
    void setUp() {
        f = new Fixture();
    }

    @Test
    void createStoresBookWithAllCopiesAvailableAndReusesAuthor() {
        BookDto first = f.books.create(Fixture.bookRequest(Fixture.VALID_ISBN, 3));
        BookDto second = f.books.create(Fixture.bookRequest("978-985-001-074-2", 1));
        assertEquals(3, first.availableCopies());
        assertEquals(first.authorId(), second.authorId());
    }

    @Test
    void duplicateIsbnIsRejected() {
        f.books.create(Fixture.bookRequest(Fixture.VALID_ISBN, 1));
        assertThrows(BusinessRuleException.class,
                () -> f.books.create(Fixture.bookRequest(Fixture.VALID_ISBN, 1)));
    }

    @Test
    void invalidDataIsRejectedWithAllErrors() {
        ValidationException e = assertThrows(ValidationException.class,
                () -> f.books.create(new BookRequest("123", " ", "", "Жанр", 1200, 0)));
        assertEquals(5, e.getErrors().size());
    }

    @Test
    void updateCannotReduceTotalBelowBooksOnHands() {
        BookDto book = f.books.create(Fixture.bookRequest(Fixture.VALID_ISBN, 3));
        long reader = f.readers.create(Fixture.readerRequest("20260001")).id();
        long reader2 = f.readers.create(Fixture.readerRequest("20260002")).id();
        f.loans.issue(new IssueRequest(book.id(), reader, 7), 1);
        f.loans.issue(new IssueRequest(book.id(), reader2, 7), 1);
        assertThrows(BusinessRuleException.class,
                () -> f.books.update(book.id(), Fixture.bookRequest(Fixture.VALID_ISBN, 1)));
        BookDto updated = f.books.update(book.id(), Fixture.bookRequest(Fixture.VALID_ISBN, 5));
        assertEquals(5, updated.totalCopies());
        assertEquals(3, updated.availableCopies());
    }

    @Test
    void bookWithLoanHistoryCannotBeDeleted() {
        BookDto book = f.books.create(Fixture.bookRequest(Fixture.VALID_ISBN, 1));
        long reader = f.readers.create(Fixture.readerRequest("20260001")).id();
        f.loans.issue(new IssueRequest(book.id(), reader, 7), 1);
        assertThrows(BusinessRuleException.class, () -> f.books.delete(book.id()));
    }

    @Test
    void deleteUnknownBookFails() {
        assertThrows(EntityNotFoundException.class, () -> f.books.delete(42));
    }
}
