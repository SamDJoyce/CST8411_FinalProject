package lms.authorization;

import lms.config.AppSession;
import lms.model.Role;
import lms.services.AuthorizationService;

public class Authorization implements AuthorizationService {

	@Override
	public boolean isAuthenticated() {
        return AppSession.isLoggedIn();
    }

	@Override
    public boolean hasRole(Role role) {
        return AppSession.hasRole(role);
    }

	@Override
    public void requireAuthentication() {
        if (!isAuthenticated()) {
            throw new SecurityException(
                    "You must be logged in to perform this operation."
            );
        }
    }

	@Override
    public void requireRole(Role role) {
        requireAuthentication();

        if (!hasRole(role)) {
            throw new SecurityException(
                    "You do not have permission to perform this operation."
            );
        }
    }

	@Override
    public void requireAdmin() {
        requireRole(Role.ADMIN);
    }

	@Override
    public void requireEmployee() {
        requireRole(Role.EMPLOYEE);
    }

}
