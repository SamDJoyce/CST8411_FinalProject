
package lms.controller;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import lms.config.AppSession;

public class MainController {

    @FXML
    private Button profileButton;

    @FXML
    private Button savedBooksButton;

    @FXML
    private Button loginLogoutButton;

    @FXML
    private TextField searchField;

    @FXML
    private Label statusLabel;

    @FXML
    public void initialize() {
        updateNavigation();
    }

    private void updateNavigation() {

        boolean loggedIn = AppSession.isLoggedIn();

        // Update the login/logout button.
        loginLogoutButton.setText(
                loggedIn ? "Logout" : "Login"
        );

        // Enable account-related navigation for authenticated users.
        profileButton.setDisable(!loggedIn);
        savedBooksButton.setDisable(!loggedIn);
    }

    @FXML
    private void handleLoginLogout() {

        if (AppSession.isLoggedIn()) {

            // End the current user session.
            AppSession.logout();

            updateNavigation();

            statusLabel.setText("You have been logged out.");

        } else {

            // Open the login screen.
            openLoginView();
        }
    }

    @FXML
    private void handleProfile() {

        statusLabel.setText(
                "The user profile page has not been implemented yet."
        );
    }

    @FXML
    private void handleSavedBooks() {

        statusLabel.setText(
                "The saved books page has not been implemented yet."
        );
    }

    @FXML
    private void handleSearch() {

        String searchTerm = searchField.getText();

        if (searchTerm == null || searchTerm.isBlank()) {
            statusLabel.setText("Please enter a search term.");
            return;
        }

        statusLabel.setText(
                "Catalogue searching will be implemented next."
        );
    }

    private void openLoginView() {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/lms/view/LoginView.fxml")
            );

            Parent root = loader.load();

            LoginController controller = loader.getController();

            controller.setViewModel(
                    new lms.viewmodel.LoginViewModel(
                            new lms.repository.UserRepository(
                                    lms.config.HibernateUtil.getSessionFactory()
                            )
                    )
            );

            Stage stage = (Stage) loginLogoutButton
                    .getScene()
                    .getWindow();

            stage.setScene(new Scene(root));
            stage.setTitle("Login");

        } catch (IOException e) {

            statusLabel.setText("Unable to open the login screen.");
            e.printStackTrace();
        }
    }
}
