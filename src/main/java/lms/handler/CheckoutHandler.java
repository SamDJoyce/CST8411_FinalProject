package lms.handler;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import lms.dao.BorrowableDAO;
import lms.dao.RecordDAO;
import lms.model.Borrowable;
import lms.model.Events;
import lms.model.User;
import lms.model.Record;
import lms.services.CheckoutService;

public class CheckoutHandler implements CheckoutService {

	private final SessionFactory sessionFactory;
	private final BorrowableDAO borrowableRepo;
	private final RecordDAO recordRepo;
	
	public CheckoutHandler(
			SessionFactory 		 sessionFactory,
			BorrowableDAO borrowableRepo,
			RecordDAO 	 recordRepo
	) {
		this.sessionFactory = sessionFactory;
		this.borrowableRepo = borrowableRepo;
		this.recordRepo     = recordRepo;
	}

	/**
	 * 
	 * @return A record of the checkout event as saved in the DB
	 */
	@Override
	public Record checkOut(Long itemId, User user) {
		
		// Null checks
		
	    if (itemId == null) {
	        throw new IllegalArgumentException("Item ID cannot be null.");
	    }
	
	    if (user == null) {
	        throw new IllegalArgumentException("User cannot be null.");
	    }
	
	    Transaction transaction = null;
	
	    try (Session session = sessionFactory.openSession()) {
	        transaction = session.beginTransaction();
	
	        // Retrieve the borrowable item.
	        Borrowable item = borrowableRepo.findById(itemId, session);
	
	        if (item == null) {
	            throw new IllegalArgumentException("Item not found.");
	        }
	
	        if (!item.isActive()) {
	            throw new IllegalStateException(
	                "Item is no longer available in the collection."
	            );
	        }
	
	        if (!item.isCheckedIn()) {
	            throw new IllegalStateException(
	                "Item is already checked out."
	            );
	        }
	
	        // Update availability.
	        item.setCheckedIn(false);
	
	        // Create and save the checkout record.
	        Record record = item.addRecord(user, Events.CHECKED_OUT);
	
	        // Save
	        borrowableRepo.save(item, session);
	        Record savedRecord = recordRepo.save(record, session);
	
	        transaction.commit();
	
	        // Return the event record with generated ID
	        return savedRecord;
	
	    } catch (RuntimeException e) {
	        if (transaction != null && transaction.isActive()) {
	            transaction.rollback();
	        }
	
	        throw e;
	    }
	}


	@Override
	public Record checkIn(Long itemId, User user) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Record renew(Long itemId, User user) {
		// TODO Auto-generated method stub
		return null;
	}

}
