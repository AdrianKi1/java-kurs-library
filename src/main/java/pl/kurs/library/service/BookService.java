package pl.kurs.library.service;

import pl.kurs.library.dto.BookDto;
import java.util.List;

public interface BookService {
    BookDto addBook(BookDto book);
    BookDto findByIsbn(String isbn);
    List<BookDto> findAvailable();
    List<BookDto> search(String query);
}