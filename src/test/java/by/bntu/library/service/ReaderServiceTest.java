package by.bntu.library.service;

import by.bntu.library.dto.IssueRequest;
import by.bntu.library.dto.ReaderRequest;
import by.bntu.library.exception.BusinessRuleException;
import by.bntu.library.exception.ValidationException;
import by.bntu.library.model.Reader;
import by.bntu.library.support.Fixture;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReaderServiceTest {

    private final Fixture f = new Fixture();

    @Test
    void createSetsRegistrationDate() {
        Reader reader = f.readers.create(Fixture.readerRequest("20260001"));
        assertEquals(LocalDate.of(2026, 11, 28), reader.registeredAt());
    }

    @Test
    void duplicateCardNumberIsRejected() {
        f.readers.create(Fixture.readerRequest("20260001"));
        assertThrows(BusinessRuleException.class, () -> f.readers.create(Fixture.readerRequest("20260001")));
    }

    @Test
    void invalidFieldsAreRejected() {
        assertThrows(ValidationException.class,
                () -> f.readers.create(new ReaderRequest("", "12", "10501124", "abc")));
    }

    @Test
    void readerWithHistoryCannotBeDeleted() {
        Reader reader = f.readers.create(Fixture.readerRequest("20260001"));
        long book = f.books.create(Fixture.bookRequest(Fixture.VALID_ISBN, 1)).id();
        f.loans.issue(new IssueRequest(book, reader.id(), 7), 1);
        assertThrows(BusinessRuleException.class, () -> f.readers.delete(reader.id()));
    }
}
