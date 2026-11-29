package lms.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import lms.model.Events;
/**
 * @author Sam Joyce 041175029
 * 
 * 
 */
public interface RecordCatalogService {

	Record createRecord(int itemID, int userID, Events event);
	
	Boolean deleteRecord(int recordID);
	
	Boolean deleteAllRecords(int itemID);
	
	Record updateRecord(int recordID, 
						int itemID, 
						int userID,
						LocalDateTime timeStamp,
						Events event,
						LocalDateTime dueDate);
	
	Record updateRecord( Record rec);
	
	Record getRecord(int recordID);
	// Get all records for everything
	List<Record> getAllRecords();
	// Get all records for a single item
	List<Record> getAllRecords(int itemID);
	// Get all records for a single user
	List<Record> getAllRecordsByUser(int userID);
	// Get records for all books a user has borrowed
	// but not yet returned
	List<Record> getBorrowedRecordsByUser (int userID);
	
}
