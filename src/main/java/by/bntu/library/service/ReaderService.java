package by.bntu.library.service;

import by.bntu.library.dto.Page;
import by.bntu.library.dto.PageRequest;
import by.bntu.library.dto.ReaderFilter;
import by.bntu.library.dto.ReaderRequest;
import by.bntu.library.model.Reader;

public interface ReaderService {

    Page<Reader> search(ReaderFilter filter, PageRequest pageRequest);

    Reader get(long id);

    Reader create(ReaderRequest request);

    Reader update(long id, ReaderRequest request);

    void delete(long id);
}
