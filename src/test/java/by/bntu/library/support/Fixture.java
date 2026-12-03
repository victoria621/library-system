package by.bntu.library.support;

import by.bntu.library.dto.BookRequest;
import by.bntu.library.dto.ReaderRequest;
import by.bntu.library.service.FineCalculator;
import by.bntu.library.service.LoanPolicy;
import by.bntu.library.service.PasswordHasher;
import by.bntu.library.service.impl.AuthServiceImpl;
import by.bntu.library.service.impl.BookServiceImpl;
import by.bntu.library.service.impl.LoanServiceImpl;
import by.bntu.library.service.impl.ReaderServiceImpl;
import by.bntu.library.service.impl.UserServiceImpl;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;

/** Общая сборка сервисов на заглушках DAO для модульных тестов. */
public final class Fixture {

    public static final String VALID_ISBN = "978-985-001-037-7";

    public final InMemoryStore store = new InMemoryStore();
    public final MutableClock clock = new MutableClock(LocalDate.of(2026, 11, 28));
    public final LoanPolicy policy = new LoanPolicy(14, 30, 2, new BigDecimal("0.10"));
    public final PasswordHasher hasher = new PasswordHasher(1000);
    public final BookServiceImpl books = new BookServiceImpl(store.books, store.loans, store, clock);
    public final ReaderServiceImpl readers = new ReaderServiceImpl(store.readers, store.loans, clock);
    public final LoanServiceImpl loans = new LoanServiceImpl(store.loans, store, clock, policy,
            new FineCalculator(policy.finePerDay()));
    public final UserServiceImpl users = new UserServiceImpl(store.users, hasher, clock);
    public final AuthServiceImpl auth = new AuthServiceImpl(store.users, hasher, clock, Duration.ofMinutes(30));

    public static BookRequest bookRequest(String isbn, int copies) {
        return new BookRequest(isbn, "Чистый код", "Мартин Роберт", "Программирование", 2022, copies);
    }

    public static ReaderRequest readerRequest(String card) {
        return new ReaderRequest("Иванов Иван Иванович", card, "10501124", "+375291234567");
    }
}
