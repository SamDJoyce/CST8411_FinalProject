package lms.repository;

import java.util.List;

import org.hibernate.Session;

import lms.model.Book;
import lms.model.Borrowable;
/**
 * @author Sam Joyce 041175029
 * 
 * 
 */
public interface BorrowableRepository {
	
	/**
	 * Retrieve all stored items from the DB.
	 * 
	 * @return 	a list of all borrowable items
	 * 			in the DB.
	 */
	List<Borrowable> findAll();
	
	/**
	 * Retrieves all Book items from the DB.
	 * 
	 * @return a list of all Books stored in the DB.
	 */
	List<Book> findAllBooks();
	
	/**
	 * Retrieve all books whose ISBN contains the
	 * provided string.
	 * 
	 * @param isbn
	 * @return a list of matching books
	 */
	List<Book> findBooksByIsbn(String isbn);
	
	/**
	 * Retrieve all books whose title contains the
	 * provided string.
	 * 
	 * @param title
	 * @return a list of matching books
	 */
	List<Book> findBooksByTitle(String title);
	
	
	/**
	 * Retrieve all books whose author contains the
	 * provided string.
	 * 
	 * @param author
	 * @return a list of matching books
	 */
	List<Book> findBooksByAuthor(String author);
	
	/**
	 * Retrieve all books whose categories contain
	 * the provided string.
	 * 
	 * @param category
	 * @return a list of matching books.
	 */
	List<Book> findBooksByCategory(String category);
	
	/**
	 * Retrieve all books whose author, title, or
	 * categories contains the provided string.
	 * 
	 * @param keyword
	 * @return a list of matching books
	 */
	List<Book> findBooksByKeyword(String keyword);
	
	/**
	 * Find a specific Book by its unique ID
	 * 
	 * @param id
	 * @return the book identified by the provided ID
	 */
	Borrowable findById(Long id);
	
	/**
	 * Find a specific book by its unique ID'
	 * using an existing DB session.
	 * 
	 * @param id
	 * @param session
	 * @return the book identified by the provided ID
	 */
	Borrowable findById(Long id, Session session);
	
	/**
	 * Get a count of items similar to the Item 
	 * associated with the provided ID. i.e. all
	 * books with the same ISBN.
	 * 
	 * @param id
	 * @return	count of items that share a secondary ID
	 */
	int getCountById(Long id);
	
	/**
	 * Get a count of items similar to the Item 
	 * associated with the provided ID. i.e. all
	 * books with the same ISBN.
	 * Uses an existing DB session.
	 * 
	 * @param id
	 * @param session
	 * @return count of items that share a secondary ID
	 */
	int getCountById(Long id, Session session);
	
	/**
	 * Get a count of items similar to the Item 
	 * associated with the provided ID and are 
	 * checked in. i.e. all books with the same ISBN.
	 * 
	 * @param Id
	 * @return 	count of items that share a secondary ID
	 * 			and are checked in
	 */
	int getCountAvailableById(Long Id);
	
	/**
	 * Get a count of items similar to the Item 
	 * associated with the provided ID and are 
	 * checked in. i.e. all books with the same ISBN.
	 * Uses an existing DB session.
	 * 
	 * @param Id
	 * @param session
	 * @return	count of items that share a secondary ID
	 * 			and are checked in
	 */
	int getCountAvailableById(Long Id, Session session);
	
	/**
	 * Persist a Borrowable item in the DB.
	 * 
	 * @param item
	 * @return The item as saved, including DB generated ID
	 */
	Borrowable save(Borrowable item);
	
	
	/**
	 * Persist a Borrowable item in the DB.
	 * Uses an existing session.
	 * 
	 * @param item
	 * @param session
	 * @return	The item as saved, including DB generated ID
	 */
	Borrowable save(Borrowable item, Session session);
	
	
	/**
	 * Remove a Borrowable item from the DB.
	 * This cannot be reversed.
	 * 
	 * @param item
	 */
	void delete (Borrowable item);
	
}
