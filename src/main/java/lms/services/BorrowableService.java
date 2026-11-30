package lms.services;

import java.util.List;

import lms.model.Borrowable;
/**
 * @author Sam Joyce 041175029
 * 
 * 
 */
public interface BorrowableService {
	
	List<Borrowable> findAll();
	
	Borrowable findById(Long id);
	
	Borrowable save(Borrowable item);
	
	void delete (Borrowable item);
	
}
