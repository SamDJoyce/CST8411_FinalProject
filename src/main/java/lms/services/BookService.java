package lms.services;

import java.util.List;

import lms.model.Book;
import lms.model.Record;
import lms.model.User;

public interface BookService {

	/**
	 * Add a new book to the DB and generate
	 * a unique ID
	 * 
	 * @param book
	 * @param user
	 * @return the saved book object with generated ID
	 */
    Book addBook(Book book, User user);

    /**
     * Save an updated book to the DB
     * 
     * @param book
     * @param user
     * @return the updated book object
     */
    Book updateBook(Book book, User user);

    /**
     * Retrieve a book object by its ID property
     * 
     * @param bookId
     * @return
     */
    Book findBookById(Long bookId);
    
    /**
     * Retrieve all books sharing a common ISBN
     * 
     * @param isbn
     * @return
     */
    List<Book> findBooksByIsbn(String isbn);

    /**
     * Retrieve a list of all book objects in the DB
     * 
     * @return
     */
    List<Book> findAllBooks();

    /**
     * Retrieve all records associated with the provided
     * book ID
     * 
     * @param bookId
     * @return
     */
    List<Record> getBookHistory(Long bookId);

    /**
     * Remove the book from active circulation.
     * Does <b>NOT</b> delete the book from the DB.
     * 
     * @param bookId
     * @param user
     * @return
     */
    Record removeBook(Long bookId, User user);
    
    /**
     * Generate a record indicating the selected
     * book has been damaged. Remains in circulation.
     * 
     * @param bookId
     * @param user
     * @return
     */
    Record markBookDamaged(Long bookId, User user);
    
    /**
     * Generate a record indicating the selected
     * book has been lost, and is no longer active.
     * Book is marked inactive.
     * 
     * @param id
     * @param user
     * @return
     */
    Record markBookLost(Long id, User user);
}