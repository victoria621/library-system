package by.bntu.library.model;

import java.time.LocalDate;

public record Reader(long id, String fullName, String cardNumber, String studentGroup,
                     String phone, LocalDate registeredAt) {

    public Reader withId(long newId) {
        return new Reader(newId, fullName, cardNumber, studentGroup, phone, registeredAt);
    }
}
