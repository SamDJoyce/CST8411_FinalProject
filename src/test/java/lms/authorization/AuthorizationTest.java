package lms.authorization;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mockStatic;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import lms.config.AppSession;
import lms.model.Role;

class AuthorizationTest {

    private Authorization authorization;

    @BeforeEach
    void setUp() {
        authorization = new Authorization();
    }

    @Test
    void isAuthenticated_LoggedIn_ReturnsTrue() {

        // Arrange
        try (MockedStatic<AppSession> appSession =
                mockStatic(AppSession.class)) {

            appSession.when(AppSession::isLoggedIn).thenReturn(true);

            // Act
            boolean result = authorization.isAuthenticated();

            // Assert
            assertTrue(result);
            appSession.verify(AppSession::isLoggedIn);
        }
    }

    @Test
    void isAuthenticated_NotLoggedIn_ReturnsFalse() {

        // Arrange
        try (MockedStatic<AppSession> appSession =
                mockStatic(AppSession.class)) {

            appSession.when(AppSession::isLoggedIn).thenReturn(false);

            // Act
            boolean result = authorization.isAuthenticated();

            // Assert
            assertFalse(result);
            appSession.verify(AppSession::isLoggedIn);
        }
    }

    @Test
    void hasRole_UserHasRole_ReturnsTrue() {

        // Arrange
        try (MockedStatic<AppSession> appSession =
                mockStatic(AppSession.class)) {

            appSession.when(() -> AppSession.hasRole(Role.ADMIN))
                    .thenReturn(true);

            // Act
            boolean result = authorization.hasRole(Role.ADMIN);

            // Assert
            assertTrue(result);
            appSession.verify(() -> AppSession.hasRole(Role.ADMIN));
        }
    }

    @Test
    void hasRole_UserDoesNotHaveRole_ReturnsFalse() {

        // Arrange
        try (MockedStatic<AppSession> appSession =
                mockStatic(AppSession.class)) {

            appSession.when(() -> AppSession.hasRole(Role.ADMIN))
                    .thenReturn(false);

            // Act
            boolean result = authorization.hasRole(Role.ADMIN);

            // Assert
            assertFalse(result);
            appSession.verify(() -> AppSession.hasRole(Role.ADMIN));
        }
    }

    @Test
    void requireAuthentication_Authenticated_DoesNotThrowException() {

        // Arrange
        try (MockedStatic<AppSession> appSession =
                mockStatic(AppSession.class)) {

            appSession.when(AppSession::isLoggedIn).thenReturn(true);

            // Act and Assert
            authorization.requireAuthentication();

            appSession.verify(AppSession::isLoggedIn);
        }
    }

    @Test
    void requireAuthentication_NotAuthenticated_ThrowsException() {

        // Arrange
        try (MockedStatic<AppSession> appSession =
                mockStatic(AppSession.class)) {

            appSession.when(AppSession::isLoggedIn).thenReturn(false);

            // Act and Assert
            SecurityException exception = assertThrows(
                    SecurityException.class,
                    () -> authorization.requireAuthentication()
            );

            assertEquals(
                    "You must be logged in to perform this operation.",
                    exception.getMessage()
            );

            appSession.verify(AppSession::isLoggedIn);
        }
    }

    @Test
    void requireRole_UserHasRequiredRole_DoesNotThrowException() {

        // Arrange
        try (MockedStatic<AppSession> appSession =
                mockStatic(AppSession.class)) {

            appSession.when(AppSession::isLoggedIn).thenReturn(true);

            appSession.when(() -> AppSession.hasRole(Role.EMPLOYEE))
                    .thenReturn(true);

            // Act and Assert
            authorization.requireRole(Role.EMPLOYEE);

            appSession.verify(AppSession::isLoggedIn);
            appSession.verify(() -> AppSession.hasRole(Role.EMPLOYEE));
        }
    }

    @Test
    void requireRole_UserDoesNotHaveRequiredRole_ThrowsException() {

        // Arrange
        try (MockedStatic<AppSession> appSession =
                mockStatic(AppSession.class)) {

            appSession.when(AppSession::isLoggedIn).thenReturn(true);

            appSession.when(() -> AppSession.hasRole(Role.ADMIN))
                    .thenReturn(false);

            // Act and Assert
            SecurityException exception = assertThrows(
                    SecurityException.class,
                    () -> authorization.requireRole(Role.ADMIN)
            );

            assertEquals(
                    "You do not have permission to perform this operation.",
                    exception.getMessage()
            );

            appSession.verify(AppSession::isLoggedIn);
            appSession.verify(() -> AppSession.hasRole(Role.ADMIN));
        }
    }

    @Test
    void requireRole_NotAuthenticated_ThrowsAuthenticationException() {

        // Arrange
        try (MockedStatic<AppSession> appSession =
                mockStatic(AppSession.class)) {

            appSession.when(AppSession::isLoggedIn).thenReturn(false);

            // Act and Assert
            SecurityException exception = assertThrows(
                    SecurityException.class,
                    () -> authorization.requireRole(Role.ADMIN)
            );

            assertEquals(
                    "You must be logged in to perform this operation.",
                    exception.getMessage()
            );

            appSession.verify(AppSession::isLoggedIn);

            // Role should not be checked if authentication fails.
            appSession.verify(
                    () -> AppSession.hasRole(Role.ADMIN),
                    org.mockito.Mockito.never()
            );
        }
    }

    @Test
    void requireAdmin_UserIsAdmin_DoesNotThrowException() {

        // Arrange
        try (MockedStatic<AppSession> appSession =
                mockStatic(AppSession.class)) {

            appSession.when(AppSession::isLoggedIn).thenReturn(true);

            appSession.when(() -> AppSession.hasRole(Role.ADMIN))
                    .thenReturn(true);

            // Act and Assert
            authorization.requireAdmin();

            appSession.verify(AppSession::isLoggedIn);
            appSession.verify(() -> AppSession.hasRole(Role.ADMIN));
        }
    }

    @Test
    void requireAdmin_UserIsNotAdmin_ThrowsException() {

        // Arrange
        try (MockedStatic<AppSession> appSession =
                mockStatic(AppSession.class)) {

            appSession.when(AppSession::isLoggedIn).thenReturn(true);

            appSession.when(() -> AppSession.hasRole(Role.ADMIN))
                    .thenReturn(false);

            // Act and Assert
            assertThrows(
                    SecurityException.class,
                    () -> authorization.requireAdmin()
            );
        }
    }

    @Test
    void requireEmployee_UserIsEmployee_DoesNotThrowException() {

        // Arrange
        try (MockedStatic<AppSession> appSession =
                mockStatic(AppSession.class)) {

            appSession.when(AppSession::isLoggedIn).thenReturn(true);

            appSession.when(() -> AppSession.hasRole(Role.EMPLOYEE))
                    .thenReturn(true);

            // Act and Assert
            authorization.requireEmployee();

            appSession.verify(AppSession::isLoggedIn);
            appSession.verify(() -> AppSession.hasRole(Role.EMPLOYEE));
        }
    }

    @Test
    void requireEmployee_UserIsNotEmployee_ThrowsException() {

        // Arrange
        try (MockedStatic<AppSession> appSession =
                mockStatic(AppSession.class)) {

            appSession.when(AppSession::isLoggedIn).thenReturn(true);

            appSession.when(() -> AppSession.hasRole(Role.EMPLOYEE))
                    .thenReturn(false);

            // Act and Assert
            assertThrows(
                    SecurityException.class,
                    () -> authorization.requireEmployee()
            );
        }
    }
}