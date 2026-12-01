
package lms.config;

import java.util.Objects;

import lms.model.Role;
import lms.model.User;

public class AppSession {

    private static User currentUser;

    private AppSession() {
        // Prevent instantiation.
    }

    public static void login(User user) {
        currentUser = Objects.requireNonNull(
                user,
                "Cannot create a session for a null user."
        );
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static boolean hasRole(Role role) {
        return currentUser != null
                && currentUser.checkRole() == role;
    }

    public static boolean isAdmin() {
        return hasRole(Role.ADMIN);
    }

    public static void logout() {
        currentUser = null;
    }
}
