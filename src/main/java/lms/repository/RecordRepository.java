package lms.repository;

import java.util.List;

import org.hibernate.Session;

import lms.model.Borrowable;
import lms.model.Record;
import lms.model.User;
/**
 * @author Sam Joyce 041175029
 * 
 * 
 */
public interface RecordRepository {

	/**
	 * Retrieve all Records
	 * @return
	 */
	List<Record> findAll();

	/**
	 * Retrieve a Record by its ID
	 * @param id
	 * @return
	 */
	Record findById(Long id);
	
	/**
	 * Save a new Record or update an existing one
	 * @param rec
	 * @return
	 */
	Record save(Record rec);
	
	/**
	 * Save a record using an existing session.
	 * Allows for atomic transaction which could
	 * include other objects.
	 * @param rec
	 * @param session
	 * @return
	 */
	Record save(Record rec, Session session);
	
//	/**
//	 * Delete a record from the DB
//	 * @param rec
//	 */
//	void delete(Record rec);
	
	/**
	 * Retrieve all Records for a given Borrowable item
	 * @param itemID
	 * @return
	 */
	List<Record> getItemRecords(Borrowable item);
	
	/**
	 * Retrieve all Records for a given User
	 * @param userID
	 * @return
	 */
	List<Record> getUserRecords(User user);
	
	/**
	 * Get records for all books a user has
	 * borrowed but not yet returned.
	 * @param userID
	 * @return
	 */
	List<Record> getBorrowedItemRecordsByUser (Long userID);
	
}
