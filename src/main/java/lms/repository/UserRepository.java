package lms.repository;

import java.util.List;

import lms.model.User;
/**
 * @author Sam Joyce 041175029
 * 
 * 
 */
public interface UserRepository {

	List<User> findAll();
	
	User findById(Long id);
	
	User findByEmail(String email);
	
	boolean emailIsRegistered(String email);
	
	User save(User user);
	
	void delete(User user);
	
	
	
}
