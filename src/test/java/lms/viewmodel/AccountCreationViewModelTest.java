
package lms.viewmodel;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import lms.model.Role;
import lms.model.User;
import lms.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AccountCreationViewModelTest {

    @Mock
    private UserRepository userServ;

    private AccountCreationViewModel viewModel;

    @BeforeEach
    void setUp() {
        viewModel = new AccountCreationViewModel(userServ);

        // Populate the registration form with valid data.
        viewModel.firstNameProperty().set("Sam");
        viewModel.lastNameProperty().set("Joyce");
        viewModel.emailProperty().set("sam@example.com");
        viewModel.passwordProperty().set("ValidPassword123");
        viewModel.confirmPasswordProperty().set("ValidPassword123");
    }

    // Constructor tests

    @Test
    void constructor_shouldThrowExceptionWhenUserServiceIsNull() {
        assertThrows(
                NullPointerException.class,
                () -> new AccountCreationViewModel(null)
        );
    }

    // Successful registration tests

    @Test
    void newUser_shouldCreateAndSaveUser() {

        when(userServ.emailIsRegistered("sam@example.com"))
                .thenReturn(false);

        when(userServ.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User savedUser = viewModel.newUser();

        assertNotNull(savedUser);
        assertEquals("Sam", savedUser.getfirstName());
        assertEquals("Joyce", savedUser.getLastName());
        assertEquals("sam@example.com", savedUser.getEmail());

        verify(userServ).save(any(User.class));
    }

    @Test
    void newUser_shouldNormalizeUserInformation() {

        viewModel.firstNameProperty().set("  Sam  ");
        viewModel.lastNameProperty().set("  Joyce  ");
        viewModel.emailProperty().set("  SAM@EXAMPLE.COM  ");

        when(userServ.emailIsRegistered("sam@example.com"))
                .thenReturn(false);

        when(userServ.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User savedUser = viewModel.newUser();

        assertEquals("Sam", savedUser.getfirstName());
        assertEquals("Joyce", savedUser.getLastName());
        assertEquals("sam@example.com", savedUser.getEmail());
    }

    @Test
    void newUser_shouldAlwaysAssignRegisteredRole() {

        when(userServ.emailIsRegistered("sam@example.com"))
                .thenReturn(false);

        when(userServ.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User savedUser = viewModel.newUser();

        assertEquals(Role.REGISTERED, savedUser.checkRole());
    }

    @Test
    void newUser_shouldHashPasswordBeforeSaving() {

        when(userServ.emailIsRegistered("sam@example.com"))
                .thenReturn(false);

        when(userServ.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User savedUser = viewModel.newUser();

        assertNotNull(savedUser.getPassHash());

        assertNotEquals(
                "ValidPassword123",
                savedUser.getPassHash()
        );
    }

    @Test
    void newUser_shouldSaveNormalizedEmail() {

        viewModel.emailProperty().set(" SAM@EXAMPLE.COM ");

        when(userServ.emailIsRegistered("sam@example.com"))
                .thenReturn(false);

        when(userServ.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        viewModel.newUser();

        ArgumentCaptor<User> userCaptor =
                ArgumentCaptor.forClass(User.class);

        verify(userServ).save(userCaptor.capture());

        assertEquals(
                "sam@example.com",
                userCaptor.getValue().getEmail()
        );
    }

    // First name validation tests

    @Test
    void newUser_shouldRejectEmptyFirstName() {

        viewModel.firstNameProperty().set("");

        assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.newUser()
        );

        verify(userServ, never()).save(any(User.class));
    }

    @Test
    void newUser_shouldRejectBlankFirstName() {

        viewModel.firstNameProperty().set("   ");

        assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.newUser()
        );

        verify(userServ, never()).save(any(User.class));
    }

    // Last name validation tests

    @Test
    void newUser_shouldRejectEmptyLastName() {

        viewModel.lastNameProperty().set("");

        assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.newUser()
        );

        verify(userServ, never()).save(any(User.class));
    }

    @Test
    void newUser_shouldRejectBlankLastName() {

        viewModel.lastNameProperty().set("   ");

        assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.newUser()
        );

        verify(userServ, never()).save(any(User.class));
    }

    // Email validation tests

    @Test
    void newUser_shouldRejectEmptyEmail() {

        viewModel.emailProperty().set("");

        assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.newUser()
        );

        verify(userServ, never()).save(any(User.class));
        verify(userServ, never()).emailIsRegistered(anyString());
    }

    @Test
    void newUser_shouldRejectInvalidEmail() {

        viewModel.emailProperty().set("invalid-email");

        assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.newUser()
        );

        verify(userServ, never()).save(any(User.class));
        verify(userServ, never()).emailIsRegistered(anyString());
    }

    @Test
    void newUser_shouldRejectEmailWithoutDomain() {

        viewModel.emailProperty().set("sam@");

        assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.newUser()
        );

        verify(userServ, never()).save(any(User.class));
    }

    @Test
    void newUser_shouldRejectAlreadyRegisteredEmail() {

        when(userServ.emailIsRegistered("sam@example.com"))
                .thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.newUser()
        );

        assertEquals(
                "An account with that email already exists.",
                exception.getMessage()
        );

        verify(userServ, never()).save(any(User.class));
    }

    // Password validation tests

    @Test
    void newUser_shouldRejectEmptyPassword() {

        viewModel.passwordProperty().set("");

        assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.newUser()
        );

        verify(userServ, never()).save(any(User.class));
    }

    @Test
    void newUser_shouldRejectEmptyConfirmPassword() {

        viewModel.confirmPasswordProperty().set("");

        assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.newUser()
        );

        verify(userServ, never()).save(any(User.class));
    }

    @Test
    void newUser_shouldRejectMismatchedPasswords() {

        viewModel.confirmPasswordProperty().set("DifferentPassword123");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.newUser()
        );

        assertEquals(
                "Passwords do not match.",
                exception.getMessage()
        );

        verify(userServ, never()).save(any(User.class));
    }

    @Test
    void newUser_shouldAcceptEqualPasswordsWithDifferentReferences() {

        // Two separate String objects containing identical text.
        viewModel.passwordProperty().set(
                new String("ValidPassword123")
        );

        viewModel.confirmPasswordProperty().set(
                new String("ValidPassword123")
        );

        when(userServ.emailIsRegistered("sam@example.com"))
                .thenReturn(false);

        when(userServ.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        assertDoesNotThrow(() -> viewModel.newUser());

        verify(userServ).save(any(User.class));
    }

    // Password complexity tests

    @Test
    void newUser_shouldRejectPasswordWithoutUppercase() {

        viewModel.passwordProperty().set("validpassword123");
        viewModel.confirmPasswordProperty().set("validpassword123");

        assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.newUser()
        );

        verify(userServ, never()).save(any(User.class));
    }

    @Test
    void newUser_shouldRejectPasswordWithoutLowercase() {

        viewModel.passwordProperty().set("VALIDPASSWORD123");
        viewModel.confirmPasswordProperty().set("VALIDPASSWORD123");

        assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.newUser()
        );

        verify(userServ, never()).save(any(User.class));
    }

    @Test
    void newUser_shouldRejectPasswordWithoutNumber() {

        viewModel.passwordProperty().set("ValidPassword");
        viewModel.confirmPasswordProperty().set("ValidPassword");

        assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.newUser()
        );

        verify(userServ, never()).save(any(User.class));
    }

    @Test
    void newUser_shouldAcceptPasswordMeetingComplexityRequirements() {

        viewModel.passwordProperty().set("ValidPassword123");
        viewModel.confirmPasswordProperty().set("ValidPassword123");

        when(userServ.emailIsRegistered("sam@example.com"))
                .thenReturn(false);

        when(userServ.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        assertDoesNotThrow(() -> viewModel.newUser());

        verify(userServ).save(any(User.class));
    }
    
    @Test
    void newUser_shouldRejectPasswordShorterThanEightCharacters() {
        viewModel.passwordProperty().set("Abc1234");
        viewModel.confirmPasswordProperty().set("Abc1234");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> viewModel.newUser()
        );

        assertEquals("Password must be at least 8 characters long.",
                exception.getMessage());

        verify(userServ, never()).save(any(User.class));
    }
}
