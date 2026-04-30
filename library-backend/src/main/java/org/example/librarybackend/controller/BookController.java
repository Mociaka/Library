package org.example.librarybackend.controller;


import org.example.librarybackend.client.OrderClient;
import org.example.librarybackend.model.Book;
import org.example.librarybackend.service.BookService;
import org.example.librarybackend.service.FileService;
import org.example.librarybackend.service.ImagesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authorization.method.AuthorizeReturnObject;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;
    private final FileService fileService;
    private final ImagesService imagesService;
    private final OrderClient orderClient;

    @Value("${urls.file-service}")
    private String fileServiceURL;
    @Autowired
    public BookController(BookService bookService, FileService fileService, ImagesService imagesService, OrderClient orderClient) {
        this.bookService = bookService;
        this.fileService = fileService;
        this.imagesService = imagesService;
        this.orderClient = orderClient;
    }

    @GetMapping
    public List<Book> getAllBooks() {
        return bookService.getAllBooks();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Book> getBookById(@PathVariable UUID id) {
        return bookService.getBookById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Book createBook(@RequestBody Book book) {
//        System.out.println(book.toString());
        fileService.checkFile(book.getDataObjectName());
        if (!book.getImageUrl().startsWith("http")) {
            imagesService.checkImage(book.getImageUrl());
            book.setImageUrl(fileServiceURL + "/images/" + book.getImageUrl());
        }
        return bookService.createBook(book);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Book> updateBook(@PathVariable UUID id, @RequestBody Book bookDetails) {
        System.out.println(bookDetails);
        try {
            return ResponseEntity.ok(bookService.updateBook(id, bookDetails));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/getAmount")
    public ResponseEntity<Long> getAmount(@RequestBody List<UUID> ids) {
        return ResponseEntity.ok(bookService.getSumOfBooks(ids));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable UUID id) {
        bookService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("download")
    public ResponseEntity<String> downloadBook(@RequestParam UUID bookId, @AuthenticationPrincipal Jwt jwt) {

        if (orderClient.hasPurchased(jwt.getSubject(), bookId)){
            Book book = bookService.getBookById(bookId).orElseThrow(() ->new RuntimeException("book not found"));
            return ResponseEntity.ok(fileService.getFliesUrl(book.getDataObjectName()));
        }
        return ResponseEntity.notFound().build();
    }
}
