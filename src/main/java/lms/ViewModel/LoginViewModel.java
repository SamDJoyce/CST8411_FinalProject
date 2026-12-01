package lms.ViewModel;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import lms.model.User;
import lms.services.UserService;
import simple_password_utility.PasswordUtility;

public class LoginViewModel {
	
	// Fields
	
	private final UserService userServ;
	
	public StringProperty email
			= new SimpleStringProperty("");
	public StringProperty password
			= new SimpleStringProperty("");
	
	// Constuctor
	
	public LoginViewModel(UserService userServ) {
		this.userServ = userServ;
	}
	
	
	// Getters/ Setters
	
	public StringProperty emailProperty() {
		return email;
	}
	
	public StringProperty passwordProperty() {
		return password;
	}
	
	/**
	 * Validate email and password
	 * @return the appropriate User if valid
	 */
	public User login() {
		if (!emailValid() 
		||  !passwordValid()) {
			
			clearFields();
			throw new IllegalArgumentException(
					"Credential Mismatch."
			);
		};
		
		return userServ.findByEmail(email.get());
	}
	
	/**
	 * Validate that the provided email is stored
	 * associated with an existing User account.
	 * 
	 * @return true if the email is not found
	 */
	private boolean emailValid() {
		User user = userServ.findByEmail(email.get());
		if (user == null) {
			return false;
		}
		clearFields();
		return true;
	}
	
	
	/**
	 * Validate that the candidate password matches the
	 * stored password hash.
	 * @return true if the candidate matches the hash
	 */
	private boolean passwordValid() {
		User user = userServ.findByEmail(email.get());
		return PasswordUtility
				.verifyPassword(
						password.get().toCharArray(), 
						user.getPassHash()
				);
	}
	
	private void clearFields() {
		email.set("");
		password.set("");
	}
}
