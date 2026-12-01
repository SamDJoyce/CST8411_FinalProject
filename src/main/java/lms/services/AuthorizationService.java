package lms.services;

import lms.model.Role;

public interface AuthorizationService {
	public boolean isAuthenticated();

    public boolean hasRole(Role role);

    public void requireAuthentication();

    public void requireRole(Role role);

    public void requireAdmin();

    public void requireEmployee();
}
