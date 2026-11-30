package lms.repository;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import lms.model.Borrowable;
import lms.services.BorrowableService;

public class BorrowableRepository implements BorrowableService {

	private final SessionFactory sessionFactory;
	
	// Constructor
	public BorrowableRepository(SessionFactory sessionFactory) {
		this.sessionFactory = sessionFactory;
	}
	
	
	// CRUD Methods
	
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
