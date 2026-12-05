package lms.repository;

import java.util.List;

import org.hibernate.Session;

import lms.model.Borrowable;
import lms.model.User;
/**
 * @author Sam Joyce 041175029
 * 
 * 
 */
public interface BorrowableRepository {
	
	List<Borrowable> findAll();
	
	Borrowable findById(Long id);
	
	Borrowable findById(Long id, Session session);
	
	int getCountById(Long id);
	
	int getCountById(Long id, Session session);
	
	int getCountAvailableById(Long Id);
	
	int getCountAvailableById(Long Id, Session session);
	
	Borrowable save(Borrowable item);
	
	Borrowable save(Borrowable item, Session session);
	
	void delete (Borrowable item);
	
}
