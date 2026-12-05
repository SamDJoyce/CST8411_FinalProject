package lms.handler;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import lms.model.Borrowable;
import lms.model.Events;
import lms.model.Record;
import lms.model.User;
import lms.repository.BorrowableRepository;
import lms.repository.RecordRepository;
import lms.services.CheckoutService;


/**
 * Implementation class for Checkout Service.
 * Performs all tasks related to the checkout process.
 * 
 * @author Sam Joyce 041175029
 */
public class CheckoutHandler implements CheckoutService {

	private final SessionFactory 		sessionFactory;
	private final BorrowableRepository 	borrowableRepo;
	private final RecordRepository 		recordRepo;
	
	public CheckoutHandler(
			SessionFactory 		 sessionFactory,
			BorrowableRepository borrowableRepo,
			RecordRepository 	 recordRepo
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
	        throw new IllegalArgumentException(
	        		"Item ID cannot be null."
	        );
	    }
	
	    if (user == null) {
	        throw new IllegalArgumentException(
	        		"User cannot be null."
	        );
	    }
	
	    Transaction transaction = null;
	
	    try (Session session = sessionFactory.openSession()) {
	        transaction = session.beginTransaction();
	
	        // Retrieve the borrowable item.
	        Borrowable item = borrowableRepo.findById(itemId, session);
	
	        if (item == null) {
	            throw new IllegalArgumentException(
	            		"Item not found."
	            );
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
	        item.setDueDate(record.getDueDate());
	
	        // Save Item
	        borrowableRepo.save(item, session);
	        // Save record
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
		
		// Null check
		
	    if (itemId == null) {
	        throw new IllegalArgumentException("Item ID cannot be null.");
	    }

	    if (user == null) {
	        throw new IllegalArgumentException("User cannot be null.");
	    }

	    Transaction transaction = null;

	    try (Session session = sessionFactory.openSession()) {
	        transaction = session.beginTransaction();

	        Borrowable item = borrowableRepo.findById(itemId, session);

	        if (item == null) {
	            throw new IllegalArgumentException(
	            		"Item not found."
	            );
	        }

	        if (!item.isActive()) {
	            throw new IllegalStateException(
	            		"Item is no longer available in the collection."
	            );
	        }

	        if (item.isCheckedIn()) {
	            throw new IllegalStateException(
	            		"Item is already checked in."
	            );
	        }
	        
	        // Set checked in
	        item.setCheckedIn(true);
	        // Clear due date
	        item.setDueDate(null);

	        Record record = item.addRecord(user, Events.RETURNED);
	        // Save the Item
	        borrowableRepo.save(item, session);
	        // Save the record
	        Record savedRecord = recordRepo.save(record, session);

	        transaction.commit();

	        return savedRecord;

	    } catch (RuntimeException e) {
	        if (transaction != null && transaction.isActive()) {
	            transaction.rollback();
	        }

	        throw e;
	    }
	}

	@Override
	public Record renew(Long itemId, User user) {
	    if (itemId == null) {
	        throw new IllegalArgumentException(
	        		"Item ID cannot be null."
	        );
	    }

	    if (user == null) {
	        throw new IllegalArgumentException(
	        		"User cannot be null."
	        );
	    }

	    Transaction transaction = null;

	    try (Session session = sessionFactory.openSession()) {
	        transaction = session.beginTransaction();

	        // Retrieve item
	        Borrowable item = borrowableRepo.findById(itemId, session);

	        if (item == null) {
	            throw new IllegalArgumentException(
	            		"Item not found."
	            );
	        }

	        // Validate item
	        if (!item.isActive()) {
	            throw new IllegalStateException(
	                "Item is no longer available in the collection."
	            );
	        }

	        if (item.isCheckedIn()) {
	            throw new IllegalStateException(
	                "Cannot renew an item that is already checked in."
	            );
	        }

	        if (item.getDueDate() == null) {
	            throw new IllegalStateException(
	                "No valid due date exists for this item."
	            );
	        }

	        // Extend existing due date

	        // Create renewal record
	        Record record = item.addRecord(user, Events.RENEWED);
	        
	        // Verify due date is not null
	        if (record.getDueDate() == null) {
	            throw new IllegalStateException(
	                "Renewal failed to calculate a new due date."
	            );
	        }
	        
	        // Set extended due date for item from the new due 
	        // date calculated by the newly generated Record
	        item.setDueDate(record.getDueDate());

	        // Save changes
	        borrowableRepo.save(item, session);

	        Record savedRecord = recordRepo.save(record, session);

	        transaction.commit();

	        return savedRecord;

	    } catch (RuntimeException e) {
	        if (transaction != null && transaction.isActive()) {
	            transaction.rollback();
	        }

	        throw e;
	    }
	}

}
