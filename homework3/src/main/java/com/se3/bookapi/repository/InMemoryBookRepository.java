package com.se3.bookapi.repository;

import com.se3.bookapi.model.Book;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;


@Repository
public class InMemoryBookRepository implements BookRepository {

    private final List<Book> books = new CopyOnWriteArrayList<>();

    // Starts at 0, so the first generated id is 1. Never reused, even after deletes.
    private final AtomicLong idGenerator = new AtomicLong(0);

    @Override
    public List<Book> findAll() {
        // Return a copy so callers can't modify the internal list
        return new ArrayList<>(books);
    }

    @Override
    public Book save(Book book) {
        book.setId(idGenerator.incrementAndGet());
        books.add(book);
        return book;
    }

    @Override
    public boolean deleteById(Long id) {
        // removeIf returns true if at least one element was removed
        return books.removeIf(book -> book.getId().equals(id));
    }
}