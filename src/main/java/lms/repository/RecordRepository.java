package lms.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import lms.model.Events;
import lms.services.RecordCatalogService;

public class RecordRepository implements RecordCatalogService {

	@Override
	public Record createRecord(int itemID, int userID, Events event) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Boolean deleteRecord(int recordID) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Boolean deleteAllRecords(int itemID) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Record updateRecord(int recordID, int itemID, int userID, LocalDateTime timeStamp, Events event,
			LocalDateTime dueDate) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Record updateRecord(Record rec) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Record getRecord(int recordID) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Record> getAllRecords() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Record> getAllRecords(int itemID) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Record> getAllRecordsByUser(int userID) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Record> getBorrowedRecordsByUser(int userID) {
		// TODO Auto-generated method stub
		return null;
	}

}
