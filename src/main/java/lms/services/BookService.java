package lms.services;

import java.util.List;

import lms.model.Book;
import lms.model.Record;
import lms.model.User;

public interface BookService {

    Book addBook(Book book, User user);

    Book updateBook(Book book, User user);

    Book findById(Long bookId);

    List<Book> findAll();

    List<Record> getBookHistory(Long bookId);

    void removeBook(Long bookId, User user);
}