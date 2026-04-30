package org.example.librarybackend.service;

import org.example.librarybackend.model.Book;
import org.example.librarybackend.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public Optional<Book> getBookById(UUID id) {
        return bookRepository.findById(id);
    }

    public Book createBook(Book book) {
        return bookRepository.save(book);
    }

    @Transactional
    public Book updateBook(UUID id, Book bookDetails) {
        return bookRepository.findById(id).map(book -> {
            bookDetails.setId(id);
            return bookRepository.save(bookDetails);
        }).orElseThrow(() -> new RuntimeException("Book not found with id " + id));
    }

    public void deleteBook(UUID id) {
        bookRepository.deleteById(id);
    }

    public Long getSumOfBooks(List<UUID> ids) {
        return bookRepository.getSumOfBooks(ids);
    }
}
