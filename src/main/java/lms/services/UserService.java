package lms.services;

import java.util.HashMap;

import lms.model.Role;
import lms.model.User;
/**
 * @author Sam Joyce 041175029
 * 
 * 
 */
public interface UserService {

	public User createUser( 
			String userName,
			String passHash,
			Role   role);
	
	public User updateUser( 
			int	   userID,
			String userName,
			String passHash,
			Role   role);
	
	public void deleteUser( int userID );
	
	public User getUser( int userID );
	
	public User getUserByName(String userName);
	
	public HashMap<Integer, User> getAllUsers();
	
	public HashMap<Integer, User> getUsersByRole(Role role);
	
}
