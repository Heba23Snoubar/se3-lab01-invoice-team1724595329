package com.se3.bookapi.service;

import com.se3.bookapi.model.Book;

import java.util.List;

public interface BookService {

    List<Book> getAllBooks();

    /** @throws com.se3.bookapi.exception.InvalidBookException if title or author is empty */
    Book addBook(Book book);

    /** @throws com.se3.bookapi.exception.BookNotFoundException if the id does not exist */
    void deleteBook(Long id);
}
