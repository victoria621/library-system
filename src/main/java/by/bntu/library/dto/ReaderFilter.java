package by.bntu.library.dto;

/** Критерии поиска читателей: строка поиска (ФИО/№ билета/телефон) и группа. */
public record ReaderFilter(String query, String studentGroup) {
}
