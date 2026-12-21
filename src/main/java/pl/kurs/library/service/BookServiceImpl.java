package pl.kurs.library.service;

import pl.kurs.library.domain.Book;
import pl.kurs.library.dto.BookDto;
import pl.kurs.library.exception.BookNotFoundException;
import pl.kurs.library.repository.BookRepository;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final AtomicLong idSequence = new AtomicLong(1);

    public BookServiceImpl(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Override
    public BookDto addBook(BookDto bookDto) {
        Long id = bookDto.id() != null ? bookDto.id() : idSequence.getAndIncrement();

        Book book = new Book(id, bookDto.isbn(), bookDto.title(), bookDto.author(), bookDto.year(),
                bookDto.availableCopies());

        bookRepository.save(book);
        return toDto(book);
    }

    @Override
    public BookDto findByIsbn(String isbn) {
        Book book = bookRepository.findByIsbn(isbn).orElseThrow(() -> new BookNotFoundException("Book not found"));

        return toDto(book);
    }

    @Override
    public List<BookDto> findAvailable() {
        return bookRepository.findAll().stream()
                .filter(book -> book.getAvailableCopies() > 0)
                .map(this::toDto)
                .toList();
    }

    @Override
    public List<BookDto> search(String query) {
        String searchedText = query.toLowerCase();

        return bookRepository.findAll().stream()
                .filter(book -> book.getTitle().toLowerCase().contains(searchedText)
                        || book.getAuthor().toLowerCase().contains(searchedText))
                .map(this::toDto)
                .toList();
    }

    private BookDto toDto(Book book) {
        return new BookDto(book.getId(), book.getIsbn(), book.getTitle(), book.getAuthor(), book.getYear(),
                book.getAvailableCopies());
    }
}