package lms.dao;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import lms.model.Book;
import lms.model.Borrowable;
import lms.repository.BorrowableRepository;

/**
 * Provides CRUD methods related to <b>Borrowable </b>
 * items and subclasses.
 * 
 * Implementing class for <b>BorrowableRepository</b>
 * 
 * @author Sam Joyce 041175029
 */
public class BorrowableDAO implements BorrowableRepository {

	private final SessionFactory sessionFactory;
	
	// Constructor
	public BorrowableDAO(SessionFactory sessionFactory) {
		this.sessionFactory = sessionFactory;
	}
	
	
	// CRUD Methods
	
	/**
	 * Retrieves all Borrowable items from the DB
	 * 
	 * @return All of borrowable items in the DB
	 */
	@Override
	public List<Borrowable> findAll() {

		try (Session session = sessionFactory.openSession()) {
			List<Borrowable> items =
					session.createQuery(
						"FROM Borrowable",
						Borrowable.class
					).getResultList();
			return items;
		}
	}
	
	/**
	 * Retrieve all books, including their categories.
	 * 
	 * @return all book objects in the DB
	 */
	public List<Book> findAllBooks() {

	    try (Session session = sessionFactory.openSession()) {

	        return session.createQuery(
	                "SELECT DISTINCT b FROM Book b "
	              + "LEFT JOIN FETCH b.categories",
	                Book.class
	        ).getResultList();
	    }
	}
	
	/**
	 * Retrieve all books whose ISBN contains the
	 * provided string.
	 * 
	 * @param isbn
	 * @return a list of matching books
	 */
	public List<Book> findBooksByIsbn(String isbn){
		
		String normalizedIsbn = isbn.trim().toLowerCase();
		
	    try (Session session = sessionFactory.openSession()) {

	        return session.createQuery(
	                "SELECT DISTINCT b FROM Book b "
	              + "LEFT JOIN FETCH b.categories "
	              + "WHERE LOWER(b.isbn) like :isbn "
	              + "AND b.active = true",
	                Book.class
	        )
	        .setParameter("isbn", "%" + normalizedIsbn + "%")
	        .getResultList();
	    }
	}
	
	/**
	 * Retrieve all books whose title contains the
	 * provided string.
	 * 
	 * @param title
	 * @return a list of matching books
	 */
	@Override
	public List<Book> findBooksByTitle(String title){
		
		String normalizedTitle = title.trim().toLowerCase();
		
	    try (Session session = sessionFactory.openSession()) {

	        return session.createQuery(
	                "SELECT DISTINCT b FROM Book b "
	              + "LEFT JOIN FETCH b.categories "
	              + "WHERE LOWER(b.title) like :title "
	              + "AND b.active = true",
	                Book.class
	        )
	        .setParameter("title", "%" + normalizedTitle + "%")
	        .getResultList();
	    }
	}
	
	/**
	 * Retrieve all books whose author contains the
	 * provided string.
	 * 
	 * @param author
	 * @return a list of matching books
	 */
	@Override
	public List<Book> findBooksByAuthor(String author){
		
		String normalizedAuthor = author.trim().toLowerCase();
		
	    try (Session session = sessionFactory.openSession()) {

	        return session.createQuery(
	                "SELECT DISTINCT b FROM Book b "
	              + "LEFT JOIN FETCH b.categories "
	              + "WHERE LOWER(b.author) LIKE :author "
	              + "AND b.active = true",
	                Book.class
	        )
	        .setParameter("author", "%" + normalizedAuthor + "%")
	        .getResultList();
	    }
	}
	
	/**
	 * Retrieve all books whose categories contain
	 * the provided string.
	 * 
	 * @param category
	 * @return a list of matching books.
	 */
	public List<Book> findBooksByCategory(String category) {

	    String normalizedCategory = category.trim().toLowerCase();

	    try (Session session = sessionFactory.openSession()) {

	        return session.createQuery(
	                "SELECT DISTINCT b FROM Book b "
	              + "LEFT JOIN FETCH b.categories "
	              + "WHERE b.active = true "
	              + "AND EXISTS ("
	              + "    SELECT c FROM Book b2 "
	              + "    JOIN b2.categories c "
	              + "    WHERE b2.id = b.id "
	              + "    AND LOWER(c) LIKE :category"
	              + ")",
	                Book.class
	        )
	        .setParameter("category", "%" + normalizedCategory + "%")
	        .getResultList();

	    }
	}
	
	/**
	 * Retrieve all books whose author, title,
	 * categories, or publisher contains the 
	 * provided string.
	 * 
	 * @param keyword
	 * @return a list of matching books
	 */
	public List<Book> findBooksByKeyword(String keyword){
		
		String normalizedKeyword = keyword.trim().toLowerCase();
		
	    try (Session session = sessionFactory.openSession()) {

	        return session.createQuery(
	                "SELECT DISTINCT b FROM Book b "
	              + "LEFT JOIN FETCH b.categories "
	              + "WHERE (LOWER(b.title) LIKE :keyword "
	              + "OR LOWER(b.author) LIKE :keyword "
	              + "OR LOWER(b.isbn) LIKE :keyword "
	              + "OR LOWER(b.publisher) LIKE :keyword) "
	              + "AND b.active = true",
	                Book.class
	        )
	        .setParameter("keyword", "%" + normalizedKeyword + "%")
	        .getResultList();
	    }
	}
	


	/**
	 * Retrieve a single item by ID
	 * 
	 * @return A Borrowable item matching the provided ID
	 */
	@Override
	public Borrowable findById(Long id) {
		// Null check ID
		if (id == null) {
            return null;
        }
		
        try (Session session = sessionFactory.openSession()) {

        	Borrowable item =
                session.find(Borrowable.class, id);
            
            return item;
        }
		
	}
	
	
	/**
	 * Retrieve a single item by ID using a provided
	 * open session.
	 * 
	 * @return A Borrowable item matching the provided ID
	 */
	@Override
	public Borrowable findById(Long id, Session session) {
	    if (id == null) {
	        return null;
	    }

	    return session.find(Borrowable.class, id);
	}

	/**
	 * Saves a Borrowable item to the DB.
	 * 
	 * @param 	The item to be saved.
	 * @return 	The provided Borrowable item as saved in the DB.
	 */
	@Override
	public Borrowable save(Borrowable item) {
		Transaction transaction = null;
		
		try(Session session = sessionFactory.openSession()){
			transaction = session.beginTransaction();
			Borrowable savedItem = session.merge(item);
			
			transaction.commit();
			
			// Return the item with ID assigned if new
			return savedItem;
		} catch (RuntimeException e) {
    		if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw e;
    	}
	}
	
	
	/**
	 * Saves a Borrowable item to the DB using an existing 
	 * open session.
	 * 
	 * @return The provided Borrowable item as saved in the DB.
	 */
	@Override
	public Borrowable save(Borrowable item, Session session) {
	    return session.merge(item);
	}

	/**
	 * Remove a Borrowable item from the DB.
	 * 
	 * @param item	The item to be deleted
	 */
	@Override
	public void delete(Borrowable item) {
		Transaction transaction = null;
		try (Session session = sessionFactory.openSession()){
		
			transaction = session.beginTransaction();
			
			Borrowable toDelete =
					session.find(Borrowable.class, item.getId());
			if (toDelete != null) {
			    session.remove(toDelete);
			}
			
			transaction.commit();
			
		} catch (RuntimeException e) {
    		if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }

            throw e;
    	}
	}

	/**
	 * Returns a count of active items 
	 * which share a secondary ID with the provided item.
	 * 
	 * @param id
	 * @return 	The count of items similar to the
	 * 			item provided.
	 */
	@Override
	public int getCountById(Long id) {

	    if (id == null) {
	        return 0;
	    }

	    try (Session session = sessionFactory.openSession()) {
	        return getCountById(id, session);
	    }
	}


	/**
	 * Returns a count of active, checked-in items 
	 * which share a secondary ID.
	 * Uses an existing session.
	 * 
	 * @return 
	 */
	@Override
	public int getCountById(Long id, Session session) {

	    if (id 		== null 
	    ||  session == null) {
	        return 0;
	    }

	    Borrowable item = findById(id, session);

	    if (!(item instanceof Book book)) {
	        return 0;
	    }

	    Long count = session.createQuery(
	            "SELECT COUNT(b) "
	          + "FROM Book b "
	          + "WHERE b.isbn = :isbn "
	          + "AND b.active = true",
	            Long.class
	    )
	    .setParameter("isbn", book.getIsbn())
	    .getSingleResult();

	    return count.intValue();
	}

	/**
	 * Returns a count of active, checked-in items 
	 * which share a secondary ID.
	 * This means ISBN for books.
	 * 
	 * @return 
	 */
	@Override
	public int getCountAvailableById(Long id) {

	    if (id == null) {
	        return 0;
	    }

	    try (Session session = sessionFactory.openSession()) {
	        return getCountAvailableById(id, session);
	    }
	}

	/**
	 * Returns a count of active, checked-in items 
	 * which share a secondary ID.
	 * This means ISBN for books. 
	 * 
	 * @return The count of copies of the given item
	 */
	@Override
	public int getCountAvailableById(Long id, Session session) {

	    if (id 		== null 
	    ||  session == null) {
	        return 0;
	    }

	    Borrowable item = findById(id, session);

	    if (!(item instanceof Book book)) {
	        return 0;
	    }

	    Long count = session.createQuery(
	            "SELECT COUNT(b) "
	          + "FROM Book b "
	          + "WHERE b.isbn = :isbn "
	          + "AND b.checkedIn = true "
	          + "AND b.active = true",
	            Long.class
	    )
	    .setParameter("isbn", book.getIsbn())
	    .getSingleResult();

	    return count.intValue();
	}

}
