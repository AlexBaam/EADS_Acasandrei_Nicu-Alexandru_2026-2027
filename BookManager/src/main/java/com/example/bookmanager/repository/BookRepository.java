package com.example.bookmanager.repository;

import com.example.bookmanager.models.Book;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;

@Repository
public class BookRepository {
    private final Map<String, Book> books = new HashMap<>();

    @PostConstruct
    public void init() {
        books.put("B1", new Book("B1", "Spring Boot in Action", true));
        books.put("B2", new Book("B2", "Clean Code", true));
    }

    public Book findById(String id) { return books.get(id); }
    public void add(Book book) { books.put(book.getId(), book); }
}