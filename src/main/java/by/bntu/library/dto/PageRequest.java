package by.bntu.library.dto;

/** Параметры пагинации и сортировки. Колонка сортировки проверяется по белому списку в DAO. */
public record PageRequest(int page, int size, String sortBy, boolean ascending) {

    public static final int MAX_SIZE = 200;

    public PageRequest {
        if (page < 1) {
            page = 1;
        }
        if (size < 1) {
            size = 20;
        }
        if (size > MAX_SIZE) {
            size = MAX_SIZE;
        }
    }

    public int offset() {
        return (page - 1) * size;
    }
}
