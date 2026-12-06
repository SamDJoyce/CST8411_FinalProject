package lms.services;

import java.util.List;

import lms.model.Book;
import lms.model.Record;
import lms.model.User;

public interface BookService {

    Book addBook(Book book, User user);

    Book updateBook(Book book, User user);

    Book findBookById(Long bookId);

    List<Book> findAllBooks();

    List<Record> getBookHistory(Long bookId);

    Record removeBook(Long bookId, User user);
    
    Record markBookDamaged(Long bookId, User user);
    
    Record markBookLost(Long id, User user);
}