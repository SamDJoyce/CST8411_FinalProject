package lms.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import lms.viewmodel.AccountCreationViewModel;

class AccountCreationControllerTest {

    private AccountCreationController controller;
    private AccountCreationViewModel viewModel;

    private TextField firstNameField;
    private TextField lastNameField;
    private TextField emailField;

    private PasswordField passwordField;
    private PasswordField confirmPasswordField;

    private Label errorLabel;
    private Label successLabel;

    private Button cancelButton;

    private StringProperty firstNameProperty;
    private StringProperty lastNameProperty;
    private StringProperty emailProperty;
    private StringProperty passwordProperty;
    private StringProperty confirmPasswordProperty;

    @BeforeAll
    static void initializeJavaFX() {

        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException e) {
            // JavaFX toolkit was already initialized.
        }

        Platform.setImplicitExit(false);
    }

    @BeforeEach
    void setUp() throws Exception {

        runOnFxThread(() -> {

            controller = new AccountCreationController();
            viewModel = mock(AccountCreationViewModel.class);

            firstNameField = new TextField();
            lastNameField = new TextField();
            emailField = new TextField();

            passwordField = new PasswordField();
            confirmPasswordField = new PasswordField();

            errorLabel = new Label();
            successLabel = new Label();

            cancelButton = new Button();

            firstNameProperty = new SimpleStringProperty();
            lastNameProperty = new SimpleStringProperty();
            emailProperty = new SimpleStringProperty();
            passwordProperty = new SimpleStringProperty();
            confirmPasswordProperty = new SimpleStringProperty();

            // Inject FXML fields.
            setField("firstNameField", firstNameField);
            setField("lastNameField", lastNameField);
            setField("emailField", emailField);
            setField("passwordField", passwordField);
            setField("confirmPasswordField", confirmPasswordField);
            setField("errorLabel", errorLabel);
            setField("successLabel", successLabel);
            setField("cancelButton", cancelButton);

            // Configure ViewModel properties.
            when(viewModel.firstNameProperty())
                    .thenReturn(firstNameProperty);

            when(viewModel.lastNameProperty())
                    .thenReturn(lastNameProperty);

            when(viewModel.emailProperty())
                    .thenReturn(emailProperty);

            when(viewModel.passwordProperty())
                    .thenReturn(passwordProperty);

            when(viewModel.confirmPasswordProperty())
                    .thenReturn(confirmPasswordProperty);

            return null;
        });
    }

    @Test
    void setViewModel_ValidViewModel_BindsFields() throws Exception {

        runOnFxThread(() -> {

            // Arrange and Act
            controller.setViewModel(viewModel);

            // Assert: first name binding
            firstNameField.setText("Test");

            assertEquals("Test", firstNameProperty.get());

            firstNameProperty.set("Updated");

            assertEquals("Updated", firstNameField.getText());

            // Assert: last name binding
            lastNameField.setText("User");

            assertEquals("User", lastNameProperty.get());

            lastNameProperty.set("Updated User");

            assertEquals("Updated User", lastNameField.getText());

            // Assert: email binding
            emailField.setText("test@example.com");

            assertEquals("test@example.com", emailProperty.get());

            emailProperty.set("updated@example.com");

            assertEquals("updated@example.com", emailField.getText());

            // Assert: password binding
            passwordField.setText("test-password");

            assertEquals("test-password", passwordProperty.get());

            passwordProperty.set("updated-password");

            assertEquals("updated-password", passwordField.getText());

            // Assert: confirm password binding
            confirmPasswordField.setText("test-password");

            assertEquals("test-password", confirmPasswordProperty.get());

            confirmPasswordProperty.set("updated-password");

            assertEquals(
                    "updated-password",
                    confirmPasswordField.getText()
            );

            return null;
        });
    }

    @Test
    void handleRegister_ValidationFails_DisplaysErrorMessage()
            throws Exception {

        runOnFxThread(() -> {

            // Arrange
            controller.setViewModel(viewModel);

            errorLabel.setText("Previous error");

            doThrow(new IllegalArgumentException(
                    "Passwords do not match."
            )).when(viewModel).newUser();

            // Act
            invokePrivateMethod("handleRegister");

            // Assert
            assertEquals(
                    "Passwords do not match.",
                    errorLabel.getText()
            );

            verify(viewModel).newUser();

            return null;
        });
    }

    @Test
    void handleRegister_UnexpectedRuntimeException_DisplaysGenericError()
            throws Exception {

        runOnFxThread(() -> {

            // Arrange
            controller.setViewModel(viewModel);

            errorLabel.setText("Previous error");

            doThrow(new RuntimeException("Unexpected failure"))
                    .when(viewModel).newUser();

            // Act
            invokePrivateMethod("handleRegister");

            // Assert
            assertEquals(
                    "An unexpected error occurred. Please try again.",
                    errorLabel.getText()
            );

            verify(viewModel).newUser();

            return null;
        });
    }

    @Test
    void handleRegister_ClearsPreviousErrorBeforeRegistration()
            throws Exception {

        runOnFxThread(() -> {

            // Arrange
            controller.setViewModel(viewModel);

            errorLabel.setText("Previous error");

            doThrow(new IllegalArgumentException("Registration failed."))
                    .when(viewModel).newUser();

            // Act
            invokePrivateMethod("handleRegister");

            // Assert
            assertEquals("Registration failed.", errorLabel.getText());

            verify(viewModel).newUser();

            return null;
        });
    }

    @Test
    void handleRegister_ValidationExceptionPreservesExceptionMessage()
            throws Exception {

        runOnFxThread(() -> {

            // Arrange
            controller.setViewModel(viewModel);

            String expectedMessage =
                    "An account with this email already exists.";

            doThrow(new IllegalArgumentException(expectedMessage))
                    .when(viewModel).newUser();

            // Act
            invokePrivateMethod("handleRegister");

            // Assert
            assertEquals(expectedMessage, errorLabel.getText());

            return null;
        });
    }

    /*
     * Helper method to inject values into private FXML fields.
     */
    private void setField(String fieldName, Object value)
            throws Exception {

        Field field = AccountCreationController.class
                .getDeclaredField(fieldName);

        field.setAccessible(true);
        field.set(controller, value);
    }

    /*
     * Helper method to invoke private controller methods.
     */
    private void invokePrivateMethod(String methodName) {

        try {
            Method method = AccountCreationController.class
                    .getDeclaredMethod(methodName);

            method.setAccessible(true);
            method.invoke(controller);

        } catch (InvocationTargetException e) {

            Throwable cause = e.getCause();

            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }

            if (cause instanceof Error error) {
                throw error;
            }

            throw new RuntimeException(cause);

        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    /*
     * Runs JavaFX operations on the JavaFX Application Thread.
     */
    private static <T> T runOnFxThread(Callable<T> callable)
            throws Exception {

        if (Platform.isFxApplicationThread()) {
            return callable.call();
        }

        FutureTask<T> task = new FutureTask<>(callable);

        Platform.runLater(task);

        return task.get();
    }
}