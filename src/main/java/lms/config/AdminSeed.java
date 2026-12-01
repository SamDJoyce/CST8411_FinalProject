
package lms.config;

import lms.model.Role;
import lms.model.User;
import lms.repository.UserRepository;
import simple_password_utility.PasswordUtility;

public class AdminSeed {

    private final UserRepository userRepository;

    public AdminSeed(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void seedAdmin() {

        String adminEmail = "admin@lms.com";

        // Check whether the administrator already exists.
        if (userRepository.findByEmail(adminEmail) != null) {
            System.out.println("Admin account already exists.");
            return;
        }

        // Initial administrator credentials.
        String firstName = "System";
        String lastName = "Administrator";
        String password = "Password123";

        // Hash the password before storing it.
        String passwordHash =
                PasswordUtility.hashPassword(
                		password.toCharArray()
                );

        // Create the administrator.
        User admin = User.create(
                firstName,
                lastName,
                adminEmail,
                passwordHash,
                Role.ADMIN
        );

        userRepository.save(admin);

        System.out.println("Default administrator account created.");
    }
}
