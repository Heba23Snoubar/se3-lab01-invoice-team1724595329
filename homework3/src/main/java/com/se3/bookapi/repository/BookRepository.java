package com.se3.bookapi.repository;

import com.se3.bookapi.model.Book;

import java.util.List;

public interface BookRepository {

    List<Book> findAll();

    Book save(Book book);

    /** @return true if a book was deleted, false if no book has this id */
    boolean deleteById(Long id);
}
