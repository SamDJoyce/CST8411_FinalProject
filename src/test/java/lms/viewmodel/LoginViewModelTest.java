
package lms.viewmodel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import lms.model.Role;
import lms.model.User;
import lms.repository.UserRepository;
import simple_password_utility.PasswordUtility;

@ExtendWith(MockitoExtension.class)
class LoginViewModelTest {

    @Mock
    private UserRepository userServ;

    private LoginViewModel viewModel;
    private User user;

    private static final String EMAIL = "sam@example.com";
    private static final String PASSWORD = "ValidPassword123";

    @BeforeEach
    void setUp() {
        viewModel = new LoginViewModel(userServ);

        String passwordHash =
                PasswordUtility.hashPassword(PASSWORD.toCharArray());

        user = User.create(
                "Sam",
                "Joyce",
                EMAIL,
                passwordHash,
                Role.REGISTERED
        );
    }

    @Test
    void constructor_shouldRejectNullUserService() {
        assertThrows(
                NullPointerException.class,
                () -> new LoginViewModel(null)
        );
    }

    @Test
    void login_shouldReturnUserWhenCredentialsAreValid() {
        when(userServ.findByEmail(EMAIL)).thenReturn(user);

        viewModel.emailProperty().set(EMAIL);
        viewModel.passwordProperty().set(PASSWORD);

        User result = viewModel.login();

        assertNotNull(result);
        assertEquals(EMAIL, result.getEmail());
        assertEquals("Sam", result.getfirstName());
        assertEquals("Joyce", result.getLastName());

        verify(userServ).findByEmail(EMAIL);
    }

    @Test
    void login_shouldNormalizeEmailBeforeLookup() {
        when(userServ.findByEmail(EMAIL)).thenReturn(user);

        viewModel.emailProperty().set("  SAM@EXAMPLE.COM  ");
        viewModel.passwordProperty().set(PASSWORD);

        User result = viewModel.login();

        assertNotNull(result);
        verify(userServ).findByEmail(EMAIL);
    }

    @Test
    void login_shouldRejectUnknownEmail() {
        when(userServ.findByEmail("unknown@example.com")).thenReturn(null);

        viewModel.emailProperty().set("unknown@example.com");
        viewModel.passwordProperty().set(PASSWORD);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.login()
        );

        assertEquals("Invalid email or password.", exception.getMessage());
        verify(userServ).findByEmail("unknown@example.com");
    }

    @Test
    void login_shouldRejectIncorrectPassword() {
        when(userServ.findByEmail(EMAIL)).thenReturn(user);

        viewModel.emailProperty().set(EMAIL);
        viewModel.passwordProperty().set("WrongPassword123");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.login()
        );

        assertEquals("Invalid email or password.", exception.getMessage());
    }

    @Test
    void login_shouldRejectEmptyEmail() {
        viewModel.emailProperty().set("");
        viewModel.passwordProperty().set(PASSWORD);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.login()
        );

        assertEquals("Email cannot be empty.", exception.getMessage());

        verify(userServ, never()).findByEmail(anyString());
    }

    @Test
    void login_shouldRejectBlankEmail() {
        viewModel.emailProperty().set("   ");
        viewModel.passwordProperty().set(PASSWORD);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.login()
        );

        assertEquals("Email cannot be empty.", exception.getMessage());

        verify(userServ, never()).findByEmail(anyString());
    }

    @Test
    void login_shouldRejectEmptyPassword() {
        viewModel.emailProperty().set(EMAIL);
        viewModel.passwordProperty().set("");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.login()
        );

        assertEquals("Password cannot be empty.", exception.getMessage());

        verify(userServ, never()).findByEmail(anyString());
    }

    @Test
    void login_shouldClearPasswordAfterSuccessfulLogin() {
        when(userServ.findByEmail(EMAIL)).thenReturn(user);

        viewModel.emailProperty().set(EMAIL);
        viewModel.passwordProperty().set(PASSWORD);

        viewModel.login();

        assertEquals("", viewModel.passwordProperty().get());
    }

    @Test
    void login_shouldClearPasswordAfterFailedLogin() {
        when(userServ.findByEmail(EMAIL)).thenReturn(user);

        viewModel.emailProperty().set(EMAIL);
        viewModel.passwordProperty().set("WrongPassword123");

        assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.login()
        );

        assertEquals("", viewModel.passwordProperty().get());
    }

    @Test
    void login_shouldRetainEmailAfterFailedLogin() {
        when(userServ.findByEmail(EMAIL)).thenReturn(user);

        viewModel.emailProperty().set(EMAIL);
        viewModel.passwordProperty().set("WrongPassword123");

        assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.login()
        );

        assertEquals(EMAIL, viewModel.emailProperty().get());
    }
}
