
package lms.viewmodel;

import java.util.Locale;
import java.util.Objects;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import lms.model.User;
import lms.services.UserService;
import simple_password_utility.PasswordUtility;

public class LoginViewModel {

    // Fields

    private final UserService userServ;

    private final StringProperty email =
            new SimpleStringProperty("");

    private final StringProperty password =
            new SimpleStringProperty("");

    // Constructor

    public LoginViewModel(UserService userServ) {
        this.userServ = Objects.requireNonNull(
                userServ, "UserService cannot be null."
        );
    }

    // Getters / Setters

    public StringProperty emailProperty() {
        return email;
    }

    public StringProperty passwordProperty() {
        return password;
    }

    /**
     * Validate email and password.
     *
     * @return the appropriate User if valid
     */
    public User login() {

        try {
            if (email.get() == null 
            ||  email.get().isBlank()
            ) {
                throw new IllegalArgumentException(
                        "Email cannot be empty."
                );
            }

            if (password.get() == null 
            ||  password.get().isEmpty()
            ) {
                throw new IllegalArgumentException(
                        "Password cannot be empty."
                );
            }

            String normalizedEmail = email.get()
                    .trim()
                    .toLowerCase(Locale.ROOT);

            User user = userServ.findByEmail(normalizedEmail);

            if (!passwordMatches(user)) {
                throw new IllegalArgumentException(
                        "Invalid email or password."
                );
            }
            // TODO redirect to search screen
            return user;

        } finally {
            // Clear password regardless of login outcome
            password.set("");
        }
    }

    /**
     * Validate that the candidate password matches
     * the stored password hash.
     *
     * @param user the account being authenticated
     * @return true if the candidate matches the hash
     */
    private boolean passwordMatches(User user) {

        if (user == null) {
            return false;
        }

        return PasswordUtility.verifyPassword(
                password.get().toCharArray(),
                user.getPassHash()
        );
    }
}
