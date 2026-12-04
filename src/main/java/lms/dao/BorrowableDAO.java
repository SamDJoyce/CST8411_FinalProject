package lms.dao;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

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

}
