package by.bntu.library.service;

import by.bntu.library.dto.BookDto;
import by.bntu.library.dto.BookFilter;
import by.bntu.library.dto.BookRequest;
import by.bntu.library.dto.Page;
import by.bntu.library.dto.PageRequest;

import java.util.List;

public interface BookService {

    Page<BookDto> search(BookFilter filter, PageRequest pageRequest);

    BookDto get(long id);

    BookDto create(BookRequest request);

    BookDto update(long id, BookRequest request);

    void delete(long id);

    List<String> genres();
}
