
package lms.controller;

import java.util.List;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.Scene;
import javafx.stage.Stage;

import lms.config.AppSession;
import lms.model.Book;
import lms.viewmodel.CheckoutViewModel;
import lms.viewmodel.CheckoutViewModel.CheckoutResult;

public class CheckoutController {

    @FXML
    private TableView<Book> basketTable;

    @FXML
    private TableColumn<Book, String> isbnColumn;

    @FXML
    private TableColumn<Book, String> titleColumn;

    @FXML
    private TableColumn<Book, String> authorColumn;

    @FXML
    private Label statusLabel;

    @FXML
    private Button checkoutButton;

    private CheckoutViewModel viewModel;

    private Scene returnScene;

    private Runnable basketChanged;

    private final ObservableList<Book> basketBooks =
            FXCollections.observableArrayList();

    @FXML
    public void initialize() {

        isbnColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(
                        cell.getValue().getIsbn()
                )
        );

        titleColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(
                        cell.getValue().getTitle()
                )
        );

        authorColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(
                        cell.getValue().getAuthor()
                )
        );

        basketTable.setItems(basketBooks);
    }

    /**
     * Inject the CheckoutViewModel.
     */
    public void setViewModel(CheckoutViewModel viewModel) {

        this.viewModel = viewModel;

        loadBasket();
    }

    /**
     * Set the scene to return to when leaving checkout.
     */
    public void setReturnScene(Scene returnScene) {

        this.returnScene = returnScene;
    }

    /**
     * Set the callback used to update the navigation basket count.
     */
    public void setBasketChanged(Runnable basketChanged) {

        this.basketChanged = basketChanged;
    }

    /**
     * Load the current basket contents.
     */
    private void loadBasket() {

        basketBooks.setAll(
                viewModel.getBasketBooks()
        );

        checkoutButton.setDisable(basketBooks.isEmpty());

        if (basketBooks.isEmpty()) {

            statusLabel.setText(
                    "Your basket is currently empty."
            );

        } else {

            statusLabel.setText(
                    basketBooks.size() + " item(s) in your basket."
            );
        }
    }

    /**
     * Remove the selected physical copy.
     */
    @FXML
    private void handleRemove() {

        Book selectedBook = basketTable
                .getSelectionModel()
                .getSelectedItem();

        if (selectedBook == null) {

            statusLabel.setText(
                    "Please select a book to remove."
            );

            return;
        }

        boolean removed = viewModel.removeFromBasket(
                selectedBook.getId()
        );

        if (removed) {

            loadBasket();

            notifyBasketChanged();

            statusLabel.setText(
                    "Book removed from your basket."
            );
        }
    }

    /**
     * Check out all books in the basket.
     */
    @FXML
    private void handleCheckout() {

        if (!AppSession.isLoggedIn()) {

            statusLabel.setText(
                    "Please log in before checking out."
            );

            return;
        }

        if (basketBooks.isEmpty()) {

            statusLabel.setText(
                    "Your basket is empty."
            );

            return;
        }

        checkoutButton.setDisable(true);

        try {

            CheckoutResult result = viewModel.checkout(
                    AppSession.getCurrentUser()
            );

            loadBasket();

            notifyBasketChanged();

            if (result.hasFailures()) {

                statusLabel.setText(
                        result.successful()
                        + " item(s) checked out successfully. "
                        + result.failures().size()
                        + " item(s) could not be checked out. "
                        + String.join("; ", result.failures())
                );

            } else {

                statusLabel.setText(
                        result.successful()
                        + " item(s) checked out successfully."
                );
            }

        } catch (RuntimeException e) {

            statusLabel.setText(
                    "An error occurred during checkout: "
                    + e.getMessage()
            );

            e.printStackTrace();

            loadBasket();

        } finally {

            checkoutButton.setDisable(basketBooks.isEmpty());
        }
    }

    /**
     * Return to the catalogue.
     */
    @FXML
    private void handleBack() {

        if (returnScene == null) {
            return;
        }

        Stage stage = (Stage) basketTable
                .getScene()
                .getWindow();

        stage.setScene(returnScene);
        stage.setTitle("Library Management System");
    }

    /**
     * Notify MainController that the basket count changed.
     */
    private void notifyBasketChanged() {

        if (basketChanged != null) {
            basketChanged.run();
        }
    }
}
