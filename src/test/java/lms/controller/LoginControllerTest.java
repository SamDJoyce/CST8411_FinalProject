package lms.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
import lms.viewmodel.LoginViewModel;

class LoginControllerTest {

    private LoginController controller;
    private LoginViewModel viewModel;

    private TextField emailField;
    private PasswordField passwordField;
    private Label errorLabel;
    private Label successLabel;
    private Button loginButton;
    private Button createAccountButton;

    private StringProperty emailProperty;
    private StringProperty passwordProperty;

    @BeforeAll
    static void initializeJavaFX() throws Exception {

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

            controller = new LoginController();
            viewModel = mock(LoginViewModel.class);

            emailField = new TextField();
            passwordField = new PasswordField();
            errorLabel = new Label();
            successLabel = new Label();
            loginButton = new Button();
            createAccountButton = new Button();

            emailProperty = new SimpleStringProperty();
            passwordProperty = new SimpleStringProperty();

            setField("emailField", emailField);
            setField("passwordField", passwordField);
            setField("errorLabel", errorLabel);
            setField("successLabel", successLabel);
            setField("loginButton", loginButton);
            setField("createAccountButton", createAccountButton);

            when(viewModel.emailProperty()).thenReturn(emailProperty);
            when(viewModel.passwordProperty()).thenReturn(passwordProperty);

            return null;
        });
    }

    @Test
    void setViewModel_NullViewModel_ThrowsException() throws Exception {

        runOnFxThread(() -> {

            // Act and Assert
            NullPointerException exception = assertThrows(
                    NullPointerException.class,
                    () -> controller.setViewModel(null)
            );

            assertEquals(
                    "LoginViewModel cannot be null.",
                    exception.getMessage()
            );

            return null;
        });
    }

    @Test
    void setViewModel_ValidViewModel_BindsFields() throws Exception {

        runOnFxThread(() -> {

            // Act
            controller.setViewModel(viewModel);

            // Assert: email binding
            emailField.setText("test@example.com");

            assertEquals("test@example.com", emailProperty.get());

            emailProperty.set("another@example.com");

            assertEquals("another@example.com", emailField.getText());

            // Assert: password binding
            passwordField.setText("test-password");

            assertEquals("test-password", passwordProperty.get());

            passwordProperty.set("updated-password");

            assertEquals("updated-password", passwordField.getText());

            return null;
        });
    }

    @Test
    void handleLogin_InvalidCredentials_DisplaysErrorMessage()
            throws Exception {

        runOnFxThread(() -> {

            // Arrange
            controller.setViewModel(viewModel);

            errorLabel.setText("Previous error");
            successLabel.setText("Previous success");

            when(viewModel.login())
                    .thenThrow(new IllegalArgumentException(
                            "Invalid email or password."
                    ));

            // Act
            invokePrivateMethod("handleLogin");

            // Assert
            assertEquals(
                    "Invalid email or password.",
                    errorLabel.getText()
            );

            assertEquals("", successLabel.getText());

            verify(viewModel).login();

            return null;
        });
    }

    @Test
    void handleLogin_UnexpectedRuntimeException_DisplaysGenericError()
            throws Exception {

        runOnFxThread(() -> {

            // Arrange
            controller.setViewModel(viewModel);

            errorLabel.setText("Previous error");
            successLabel.setText("Previous success");

            when(viewModel.login())
                    .thenThrow(new RuntimeException("Unexpected failure"));

            // Act
            invokePrivateMethod("handleLogin");

            // Assert
            assertEquals(
                    "An unexpected error occurred. Please try again.",
                    errorLabel.getText()
            );

            assertEquals("", successLabel.getText());

            verify(viewModel).login();

            return null;
        });
    }

    @Test
    void handleLogin_ClearsPreviousMessagesBeforeLogin()
            throws Exception {

        runOnFxThread(() -> {

            // Arrange
            controller.setViewModel(viewModel);

            errorLabel.setText("Previous error");
            successLabel.setText("Previous success");

            when(viewModel.login())
                    .thenThrow(new IllegalArgumentException("Login failed."));

            // Act
            invokePrivateMethod("handleLogin");

            // Assert
            assertEquals("Login failed.", errorLabel.getText());
            assertEquals("", successLabel.getText());

            return null;
        });
    }

    @Test
    void setSuccessMessage_ValidMessage_UpdatesLabel()
            throws Exception {

        runOnFxThread(() -> {

            // Act
            controller.setSuccessMessage("Account created successfully.");

            // Assert
            assertEquals(
                    "Account created successfully.",
                    successLabel.getText()
            );

            return null;
        });
    }

    @Test
    void setSuccessMessage_EmptyMessage_ClearsLabel()
            throws Exception {

        runOnFxThread(() -> {

            // Arrange
            successLabel.setText("Account created successfully.");

            // Act
            controller.setSuccessMessage("");

            // Assert
            assertEquals("", successLabel.getText());

            return null;
        });
    }

    /*
     * Helper method to inject values into private FXML fields.
     */
    private void setField(String fieldName, Object value)
            throws Exception {

        Field field = LoginController.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(controller, value);
    }

    /*
     * Helper method to invoke private controller methods.
     */
    private void invokePrivateMethod(String methodName) {

        try {
            Method method = LoginController.class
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