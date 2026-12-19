package com.se3.bookapi.service;

import com.se3.bookapi.exception.BookNotFoundException;
import com.se3.bookapi.exception.InvalidBookException;
import com.se3.bookapi.model.Book;
import com.se3.bookapi.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;

    public BookServiceImpl(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Override
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    @Override
    public Book addBook(Book book) {
        if (book.getTitle() == null || book.getTitle().isBlank()) {
            throw new InvalidBookException("title must not be empty");
        }

        if (book.getAuthor() == null || book.getAuthor().isBlank()) {
            throw new InvalidBookException("author must not be empty");
        }

        return bookRepository.save(book);
    }

    @Override
    public void deleteBook(Long id) {
        if (!bookRepository.deleteById(id)) {
            throw new BookNotFoundException("Book not found with id: " + id);
        }
    }
}