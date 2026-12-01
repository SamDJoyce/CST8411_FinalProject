package lms.repository;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import lms.model.Record;
import lms.services.RecordService;

public class RecordRepository implements RecordService {

	private final SessionFactory sessionFactory;
	
	public RecordRepository(SessionFactory sessionFactory) {
		this.sessionFactory = sessionFactory;
	}
	
	@Override
	public List<Record> findAll() {
    	try (Session session = sessionFactory.openSession()) {
    		List<Record> records = 
    				session.createQuery(
                     "FROM AbstractRequirement",
                     Record.class
             ).getResultList();
    		 
    		 return records;
    	}
	}

	@Override
	public Record findById(Long id) {
        if (id == null) {
            return null;
        }

        try (Session session = sessionFactory.openSession()) {

        	Record record =
                session.find(Record.class, id);
            return record;
        }
	}

	@Override
	public Record save(Record record) {
    	Transaction transaction = null;
    	
    	try(Session session = sessionFactory.openSession()){
    		transaction = session.beginTransaction();
    		
    		Record savedRecord = session.merge(record);
    		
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
	public void delete(Record rec) {
    	Transaction transaction = null;
    	
    	try (Session session = sessionFactory.openSession()){
    		transaction = session.beginTransaction();
    		Record toDelete =
    			    session.find(Record.class, rec.getRecordId());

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
	public List<Record> getItemRecords(Long itemId) {
    	try (Session session = sessionFactory.openSession()) {
    		List<Record> records = 
    				session.createQuery(
                     "FROM Record "
                   + "WHERE itemId = :itemId",
                     Record.class )
    				.setParameter("itemId", itemId)
    				.getResultList();
    		 
    		 return records;
    	}
	}

	@Override
	public List<Record> getUserRecords(Long userId) {
		try (Session session = sessionFactory.openSession()) {
    		List<Record> records = 
    				session.createQuery(
                     "FROM Record "
                   + "WHERE userId = :userId",
                     Record.class )
    				.setParameter("userId", userId)
    				.getResultList();
    		 
    		 return records;
    	}
	}

	@Override
	public List<Record> getBorrowedItemRecordsByUser(Long userId) {
		try (Session session = sessionFactory.openSession()) {
    		List<Record> records = 
    				session.createQuery(
                     "FROM Record "
                   + "WHERE userId = :userId "
                   + "AND checkedIn = 0",
                     Record.class )
    				.setParameter("userId", userId)
    				.getResultList();
    		 
    		 return records;
    	}
	}



}
