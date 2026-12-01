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
					= new SimpleObjectProperty("");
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
	
	public User newUser() {
		
		if (firstName.get() == null 
		||  firstName.get().isBlank()
		) {
			throw new IllegalArgumentException(
                    "First name cannot be empty.");
		}
		
		if (lastName.get() == null 
		||  lastName.get().isBlank()
		) {
			throw new IllegalArgumentException(
                    "Last name cannot be empty.");
		}
		
		if (email.get() == null 
		||  email.get().isBlank()
		) {
			throw new IllegalArgumentException(
                    "Email cannot be empty.");
		}
		
		if (password.get() == null 
		||  password.get().isBlank()
		) {
			throw new IllegalArgumentException(
                    "Password cannot be empty.");
		}
		
		if (password.get() != confirmPassword.get()) {
			throw new IllegalArgumentException(
					"Passwords do not match.");
		}
		
		// TODO check for minimum 1 cap, 1 lower 1 number
		
		String hashedPass = PasswordUtility
							.hashPassword(
								password.get().toCharArray()
							);
		
		User user = User.create(
						firstName.get(),
						lastName.get(),
						email.get(),
						hashedPass,
						role.get()
					);
		
		User savedUser = userServ.save(user);
		
		return savedUser;
	}
	
	
	
}
