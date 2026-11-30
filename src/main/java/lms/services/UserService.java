package lms.services;

import java.util.List;

import lms.model.User;
/**
 * @author Sam Joyce 041175029
 * 
 * 
 */
public interface UserService {

	List<User> findAll();
	
	User findById(Long id);
	
	User save(User user);
	
	void delete(User user);
	
	
	
}
