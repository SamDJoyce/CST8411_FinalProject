package lms.dao;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import lms.model.Book;
import lms.model.Borrowable;
import lms.repository.BorrowableRepository;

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
	 * @return The provided Borrowable item as saved in the DB.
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
	 * 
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


	@Override
	public int getCountById(Long id) {
		// Null check ID
		if (id == null) {
            return 0;
        }
		
		Borrowable item = findById(id);
		
		// Null check retrieved item.
		if (item == null) {
			return 0;
		}
		
		Long count;
		
		switch (item.getType()) {

	        case "book":
	
	            // Cast the item to Book to retrieve its ISBN
	            Book book = (Book) item;
	
	            try (Session session = sessionFactory.openSession()) {
	
	                count = session.createQuery(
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
	
	        default:
	            return 0;
		}
	}


	@Override
	public int getCountById(Long id, Session session) {
		// Null check ID
		if (id == null) {
            return 0;
        }
		
		return 0;
	}


	@Override
	public int getCountAvailableById(Long id) {
		// Null check ID
		if (id == null) {
            return 0;
        }
		
		return 0;
	}


	@Override
	public int getCountAvailableById(Long id, Session session) {
		// Null check ID
		if (id == null) {
            return 0;
        }
		
		return 0;
	}

}
