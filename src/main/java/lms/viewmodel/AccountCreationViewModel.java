
package lms.viewmodel;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import lms.model.Role;
import lms.model.User;
import lms.repository.UserRepository;
import simple_password_utility.PasswordUtility;

public class AccountCreationViewModel {

    private final UserRepository userRepo;

    // Email validation pattern
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile(
                    "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
            );
    private static final int MIN_LENGTH = 8;

    // Form properties
    private final StringProperty firstName =
            new SimpleStringProperty("");

    private final StringProperty lastName =
            new SimpleStringProperty("");

    private final StringProperty email =
            new SimpleStringProperty("");

    private final StringProperty password =
            new SimpleStringProperty("");

    private final StringProperty confirmPassword =
            new SimpleStringProperty("");


    // Constructor

    public AccountCreationViewModel(UserRepository userRepo) {
        this.userRepo = Objects.requireNonNull(
        		userRepo,
                "UserRepository cannot be null."
        );
    }


    // Property accessors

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


    /**
     * Handles the creation of new User accounts.
     *
     * @return A saved User object with a database-generated ID.
     */
    public User newUser() {

        // Validate form inputs
        inputsValid();

        // Normalize user information
        String normalizedFirstName = firstName.get().trim();
        String normalizedLastName = lastName.get().trim();
        String normalizedEmail =
                email.get().trim().toLowerCase(Locale.ROOT);

        // Hash the password for secure storage
        String hashedPass = PasswordUtility.hashPassword(
                password.get().toCharArray()
        );

        // Create the new User
        // Public registration always creates REGISTERED accounts.
        User user = User.create(
                normalizedFirstName,
                normalizedLastName,
                normalizedEmail,
                hashedPass,
                Role.REGISTERED
        );

        // Save the User and return the persisted object
        return userRepo.save(user);
    }


    /**
     * Validates the contents of each registration field.
     *
     * @return true if all fields are valid.
     * @throws IllegalArgumentException if validation fails.
     */
    private boolean inputsValid() {

        // Validate first name
        if (firstName.get() == null
        ||  firstName.get().isBlank()
        ) {
            throw new IllegalArgumentException(
                    "First name cannot be empty."
            );
        }

        // Validate last name
        if (lastName.get() == null
        ||  lastName.get().isBlank()) {

            throw new IllegalArgumentException(
                    "Last name cannot be empty."
            );
        }

        // Validate email
        if (email.get() == null
        ||  email.get().isBlank()) {

            throw new IllegalArgumentException(
                    "Email cannot be empty."
            );
        }

        String normalizedEmail =
                email.get().trim().toLowerCase(Locale.ROOT);

        if (!EMAIL_PATTERN.matcher(normalizedEmail).matches()) {

            throw new IllegalArgumentException(
                    "Please enter a valid email address."
            );
        }

        // Check for an existing account
        if (userRepo.emailIsRegistered(normalizedEmail)) {

            throw new IllegalArgumentException(
                    "An account with that email already exists."
            );
        }

        // Validate password
        if (password.get() == null
        ||  password.get().isBlank()) {

            throw new IllegalArgumentException(
                    "Password cannot be empty."
            );
        }

        // Validate password confirmation
        if (confirmPassword.get() == null
        ||  confirmPassword.get().isBlank()) {

            throw new IllegalArgumentException(
                    "Confirm password cannot be empty."
            );
        }
        
        // Verify passwords match
        if (!password.get().equals(confirmPassword.get())) {

            throw new IllegalArgumentException(
                    "Passwords do not match."
            );
        }
        
        // Verify Password Length
        if (!passwordLongEnough(password.get())) {
        	throw new IllegalArgumentException(
        			"Password must be at least 8 characters long."
        	);
        }
        
        // Validate password complexity
        if (!passwordComplexityValid(password.get())) {

            throw new IllegalArgumentException(
                    "Password must contain at least one uppercase "
                  + "letter, one lowercase letter, and one number."
            );
        }

        return true;
    }

    /**
     * Checks password length requirement
     * 
     * @param password	Password to validate
     * @return true if password is greater than or equal to
     * 			the minimum length.
     */
    private boolean passwordLongEnough(String password) {
    	return password.trim().length() >= MIN_LENGTH;
    }

    /**
     * Checks password complexity requirements.
     *
     * A valid password must contain:
     * - At least one uppercase letter.
     * - At least one lowercase letter.
     * - At least one number.
     *
     * @param password Password to validate.
     * @return true if password meets complexity requirements.
     */
    private boolean passwordComplexityValid(String password) {

        boolean hasUppercase = false;
        boolean hasLowercase = false;
        boolean hasNumber = false;

        
        for (char c : password.toCharArray()) {

            if (Character.isUpperCase(c)) {
                hasUppercase = true;
            }

            if (Character.isLowerCase(c)) {
                hasLowercase = true;
            }

            if (Character.isDigit(c)) {
                hasNumber = true;
            }
        }
        
        
        return hasUppercase && hasLowercase && hasNumber;
    }

}
