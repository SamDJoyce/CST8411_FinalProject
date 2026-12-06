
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
import lms.config.HibernateUtil;
import lms.dao.BorrowableDAO;
import lms.dao.RecordDAO;
import lms.handler.BookHandler;
import lms.handler.CheckoutHandler;
import lms.services.BookService;
import lms.services.CheckoutService;
import lms.viewmodel.BookManagementViewModel;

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
    private Button bookInventoryButton;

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

        // Only employees and administrators can manage inventory.
        boolean canModify = loggedIn
                && AppSession.getCurrentUser().canModify();

        bookInventoryButton.setDisable(!canModify);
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
                            new lms.dao.UserDAO(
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
    
    @FXML
    private void handleBookInventory() {

        // Verify permissions before opening the inventory.
        if (!AppSession.isLoggedIn()
        ||  !AppSession.getCurrentUser().canModify()) {

            statusLabel.setText(
                    "You do not have permission to manage inventory."
            );

            return;
        }

        try {

            // Load the inventory view.
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/lms/view/BookManagementView.fxml"
                    )
            );

            Parent root = loader.load();

            // Retrieve the controller.
            BookManagementController controller =
                    loader.getController();

            // Create the required database repositories.
            BorrowableDAO borrowableRepo =
                    new BorrowableDAO(
                            HibernateUtil.getSessionFactory()
                    );

            RecordDAO recordRepo =
                    new RecordDAO(
                            HibernateUtil.getSessionFactory()
                    );

            // Create the BookHandler.
            BookService bookHandler = new BookHandler(
                    HibernateUtil.getSessionFactory(),
                    borrowableRepo,
                    recordRepo
            );
//            CheckoutService checkoutHandler = new CheckoutHandler(
//            		HibernateUtil.getSessionFactory(),
//            		borrowableRepo,
//            		recordRepo
//            );
            // Create and inject the ViewModel.
            BookManagementViewModel viewModel =
                    new BookManagementViewModel(bookHandler);

            controller.setViewModel(viewModel);

            // Open the inventory in a separate window.
            Stage stage = new Stage();

            stage.setTitle("Book Inventory");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {

            statusLabel.setText(
                    "Unable to open the book inventory."
            );

            e.printStackTrace();

        } catch (RuntimeException e) {

            statusLabel.setText(
                    "Unable to initialize the book inventory."
            );

            e.printStackTrace();
        }
    }
}
