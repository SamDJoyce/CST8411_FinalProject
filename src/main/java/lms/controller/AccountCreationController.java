
package lms.controller;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import lms.config.HibernateUtil;
import lms.repository.UserRepository;
import lms.viewmodel.AccountCreationViewModel;
import lms.viewmodel.LoginViewModel;

public class AccountCreationController {

    @FXML
    private TextField firstNameField;

    @FXML
    private TextField lastNameField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private Label errorLabel;

    @FXML
    private Label successLabel;

    @FXML
    private Button cancelButton;

    private AccountCreationViewModel viewModel;

    public void setViewModel(AccountCreationViewModel viewModel) {
        this.viewModel = viewModel;

        // Connect ViewModel to controls
        firstNameField.textProperty()
                .bindBidirectional(viewModel.firstNameProperty());

        lastNameField.textProperty()
                .bindBidirectional(viewModel.lastNameProperty());

        emailField.textProperty()
                .bindBidirectional(viewModel.emailProperty());

        passwordField.textProperty()
                .bindBidirectional(viewModel.passwordProperty());

        confirmPasswordField.textProperty()
                .bindBidirectional(viewModel.confirmPasswordProperty());
    }

    @FXML
    private void handleRegister() {
        errorLabel.setText("");

        try {
            viewModel.newUser();

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/lms/view/LoginView.fxml")
            );

            Parent root = loader.load();

            LoginController controller = loader.getController();

            controller.setViewModel(
                    new LoginViewModel(
                            new UserRepository(HibernateUtil.getSessionFactory())
                    )
            );

            controller.setSuccessMessage(
                    "Your account was created successfully! You can now log in."
            );

            Stage stage = (Stage) cancelButton.getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.setTitle("Library Management System");

        } catch (IllegalArgumentException e) {
            errorLabel.setText(e.getMessage());

        } catch (IOException e) {
            errorLabel.setText("Unable to return to login.");
            e.printStackTrace();

        } catch (RuntimeException e) {
            errorLabel.setText(
                    "An unexpected error occurred. Please try again."
            );
            e.printStackTrace();
        }
    }

    @FXML
    private void handleCancel() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/lms/view/LoginView.fxml")
            );

            Parent root = loader.load();

            LoginController controller = loader.getController();

            controller.setViewModel(
                    new LoginViewModel(
                            new UserRepository(HibernateUtil.getSessionFactory())
                    )
            );

            Stage stage = (Stage) cancelButton.getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.setTitle("Library Management System");

        } catch (IOException e) {
            errorLabel.setText("Unable to return to login.");
            e.printStackTrace();
        }
    }
}
