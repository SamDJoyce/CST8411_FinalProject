package lms.ViewModel;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import lms.model.Role;
import lms.model.User;
import lms.services.UserService;
import simple_password_utility.PasswordUtility;

public class AccountCreationViewModel {

	private final UserService userServ;
	
	private final StringProperty firstName 
					= new SimpleStringProperty("");
	private final StringProperty lastName  
					= new SimpleStringProperty("");
	private final StringProperty email 	  
					= new SimpleStringProperty("");
	private final ObjectProperty<Role> role	  
					= new SimpleObjectProperty<>();
	private final StringProperty password  
					= new SimpleStringProperty("");
	private final StringProperty confirmPassword  
					= new SimpleStringProperty("");
	
	public AccountCreationViewModel(UserService userServ) {
		this.userServ = userServ;
	}
	
	public StringProperty firstNameProperty() {
		return firstName;
	}
	
	public StringProperty lastNameProperty() {
		return lastName;
	}
	
	public StringProperty emailProperty() {
		return email;
	}
	
	public StringProperty passwordProperty() {
		return password;
	}
	
	public StringProperty confirmPasswordProperty() {
		return confirmPassword;
	}
	
	public ObjectProperty<Role> roleProperty() {
		return role;
	}
	
	
	/**
	 * Handles the creation of new Users in the system.
	 * 
	 * @return a new User object with an ID assigned by the DB
	 */
	public User newUser() {
		
		// Validate form inputs
		if (!inputsValid()) {
			throw new IllegalArgumentException(
						"Problem with new User arguements."
			);
		}
		
		// Hash the password for storage.
		String hashedPass = PasswordUtility
							.hashPassword(
								password.get().toCharArray()
							);
		// Instance a new user object
		User user = User.create(
						firstName.get(),
						lastName.get(),
						email.get(),
						hashedPass,
						role.get()
					);
		
		// Save the User and return the saved user
		// now with a DB generated ID.
		User savedUser = userServ.save(user);
		
		return savedUser;
	}
	
	/**
	 * Validates the contents of each form field.
	 * 
	 * @return true if all fields are valid.
	 */
	private boolean inputsValid() {
		// Verify first name not null
		if (firstName.get() == null 
		||  firstName.get().isBlank()
		) {
			throw new IllegalArgumentException(
                    "First name cannot be empty.");
		}
		
		// Verify last name not null
		if (lastName.get() == null 
		||  lastName.get().isBlank()
		) {
			throw new IllegalArgumentException(
                    "Last name cannot be empty.");
		}
		
		// Verify email not null
		if (email.get() == null 
		||  email.get().isBlank()
		) {
			throw new IllegalArgumentException(
                    "Email cannot be empty.");
		}
		
		// Verify email not already used
		if (userServ.findByEmail(email.get()) != null) {
			throw new IllegalArgumentException(
					"An account with that email already exists.");
		}
		
		// Verify password is not null
		if (password.get() == null 
		||  password.get().isBlank()
		) {
			throw new IllegalArgumentException(
                    "Password cannot be empty.");
		}
		
		if (confirmPassword.get() == null 
		||  confirmPassword.get().isBlank()
		) {
			throw new IllegalArgumentException(
                    "Confirm password cannot be empty.");
		}
		
		if (role.get() == null) {
			throw new IllegalArgumentException(
                    "User role cannot be empty.");
		}
		
		// Verify confirm password matches password
		if (password.get() != confirmPassword.get()) {
			throw new IllegalArgumentException(
					"Passwords do not match.");
		}
		
		// TODO check for minimum 1 cap, 1 lower 1 number
		
		return true;
	}
	
}
