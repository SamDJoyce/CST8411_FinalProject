
package lms.controller;

import java.io.IOException;
import java.util.Objects;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import lms.model.User;
import lms.viewmodel.LoginViewModel;
import lms.viewmodel.AccountCreationViewModel;
import lms.repository.UserRepository;
import lms.config.AppSession;
import lms.config.HibernateUtil;

public class LoginController {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;
    
    @FXML
    private Label successLabel;

    @FXML
    private Button loginButton;

    @FXML
    private Button createAccountButton;

    private LoginViewModel viewModel;

    public void setViewModel(LoginViewModel viewModel) {
        this.viewModel = Objects.requireNonNull(
                viewModel,
                "LoginViewModel cannot be null."
        );

        emailField.textProperty().bindBidirectional(
                viewModel.emailProperty()
        );

        passwordField.textProperty().bindBidirectional(
                viewModel.passwordProperty()
        );
    }



@FXML
private void handleLogin() {

    errorLabel.setText("");
    successLabel.setText("");

    try {

        User user = viewModel.login();

        // Store the authenticated user.
        AppSession.login(user);

        // Return to the main search page.
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource(
                		"/lms/view/MainView.fxml"
                )
        );

        Parent root = loader.load();

        Stage stage = (Stage) loginButton
				                .getScene()
				                .getWindow();

        stage.setScene(new Scene(root));
        stage.setTitle("Library Management System");

    } catch (IllegalArgumentException e) {

        errorLabel.setText(e.getMessage());

    } catch (IOException e) {

        errorLabel.setText("Unable to open the main application.");

        // Authentication succeeded, but navigation failed.
        AppSession.logout();

        e.printStackTrace();

    } catch (RuntimeException e) {

        errorLabel.setText(
                "An unexpected error occurred. Please try again."
        );

        e.printStackTrace();
    }
}



    @FXML
    private void handleCreateAccount() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                    		"/lms/view/AccountCreationView.fxml")
            );

            Parent root = loader.load();

            AccountCreationController controller 
            		= loader.getController();

            controller.setViewModel(
                    new AccountCreationViewModel(
                            new UserRepository(
                            		HibernateUtil.getSessionFactory()
                            )
                    )
            );

            Stage stage = (Stage) createAccountButton.getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.setTitle("Create Account");

        } catch (IOException e) {
            errorLabel.setText("Unable to open account creation.");
            e.printStackTrace();
        }
    }
    
    public void setSuccessMessage(String message) {
        successLabel.setText(message);
    }
}
