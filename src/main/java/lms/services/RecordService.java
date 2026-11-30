package lms.services;

import lms.model.Record;
import java.util.List;
/**
 * @author Sam Joyce 041175029
 * 
 * 
 */
public interface RecordService {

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
	 * Delete a record from the DB
	 * @param rec
	 */
	void delete(Record rec);
	
	/**
	 * Retrieve all Records for a given Borrowable item
	 * @param itemID
	 * @return
	 */
	List<Record> getItemRecords(Long itemID);
	
	/**
	 * Retrieve all Records for a given User
	 * @param userID
	 * @return
	 */
	List<Record> getUserRecords(Long userID);
	
	/**
	 * Get records for all books a user has
	 * borrowed but not yet returned.
	 * @param userID
	 * @return
	 */
	List<Record> getBorrowedItemRecordsByUser (Long userID);
	
}
