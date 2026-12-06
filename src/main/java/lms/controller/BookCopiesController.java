
package lms.controller;

import java.io.IOException;
import java.util.List;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;
import lms.model.Book;
import lms.viewmodel.BookManagementViewModel;

public class BookCopiesController {

    @FXML
    private Label titleLabel;

    @FXML
    private Label isbnLabel;

    @FXML
    private TableView<Book> copiesTable;

    @FXML
    private TableColumn<Book, Long> copyIdColumn;

    @FXML
    private TableColumn<Book, String> statusColumn;

    @FXML
    private TableColumn<Book, String> titleColumn;

    @FXML
    private TableColumn<Book, String> authorColumn;

    private BookManagementViewModel viewModel;

    private String isbn;

    // Configure table columns
    @FXML
    public void initialize() {

        copyIdColumn.setCellValueFactory(
                cellData -> new ReadOnlyObjectWrapper<>(
                        cellData.getValue().getId()
                )
        );

        statusColumn.setCellValueFactory(
                cellData -> new ReadOnlyStringWrapper(
                        getCopyStatus(cellData.getValue())
                )
        );

        titleColumn.setCellValueFactory(
                cellData -> new ReadOnlyStringWrapper(
                        cellData.getValue().getTitle()
                )
        );

        authorColumn.setCellValueFactory(
                cellData -> new ReadOnlyStringWrapper(
                        cellData.getValue().getAuthor()
                )
        );
    }

    // Receive the ViewModel and ISBN
    public void setViewModel(
            BookManagementViewModel viewModel,
            String isbn) {

        this.viewModel = viewModel;
        this.isbn = isbn;

        loadCopies();
    }

    // Load physical copies
    private void loadCopies() {

        List<Book> copies = viewModel.findCopiesByISBN(isbn);

        copiesTable.setItems(
                FXCollections.observableArrayList(copies)
        );

        isbnLabel.setText("ISBN: " + isbn);
    }

    // Determine the current copy status
    private String getCopyStatus(Book book) {

        if (!book.isActive()) {
            return "Removed";
        }

        if (book.isCheckedIn()) {
            return "Available";
        }

        return "Checked Out";
    }

    // Close the window
    @FXML
    private void handleClose() {

        Stage stage = (Stage) copiesTable.getScene().getWindow();
        stage.close();
    }
    
 // Open the edit form for the selected ISBN group
    @FXML
    private void handleEditBook() {

        Book selectedBook =
                copiesTable.getSelectionModel().getSelectedItem();

        if (selectedBook == null) {
            return;
        }

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/lms/view/EditBookView.fxml"
                    )
            );

            Parent root = loader.load();

            EditBookController controller =
                    loader.getController();

            controller.setBook(
                    selectedBook,
                    viewModel,
                    this::loadCopies
            );

            Stage stage = new Stage();

            stage.setTitle("Edit Book Details");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {

            e.printStackTrace();
        }
    }
    
 // Remove the selected physical copy
    @FXML
    private void handleRemoveCopy() {

        Book selectedBook =
                copiesTable.getSelectionModel().getSelectedItem();

        // Ensure a copy is selected
        if (selectedBook == null) {

            Alert alert = new Alert(Alert.AlertType.WARNING);

            alert.setTitle("No Copy Selected");
            alert.setHeaderText(null);
            alert.setContentText(
                    "Please select a physical copy to remove."
            );

            alert.showAndWait();

            return;
        }

        // Prevent removing a copy that is already inactive
        if (!selectedBook.isActive()) {

            Alert alert = new Alert(Alert.AlertType.INFORMATION);

            alert.setTitle("Copy Already Removed");
            alert.setHeaderText(null);
            alert.setContentText(
                    "This physical copy has already been removed."
            );

            alert.showAndWait();

            return;
        }

        // Ask for confirmation
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);

        confirmation.setTitle("Remove Book Copy");
        confirmation.setHeaderText("Remove this physical copy?");
        confirmation.setContentText(
                "Book: " + selectedBook.getTitle()
                + "\nCopy ID: " + selectedBook.getId()
                + "\n\nThis copy will be marked as inactive."
        );

        // Proceed only if the user confirms
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL)
                != ButtonType.OK) {

            return;
        }

        try {

            // Remove the selected physical copy
            viewModel.removeBook(selectedBook.getId());

            // Refresh the copies table
            loadCopies();

            Alert success = new Alert(Alert.AlertType.INFORMATION);

            success.setTitle("Copy Removed");
            success.setHeaderText(null);
            success.setContentText(
                    "The physical copy was successfully removed."
            );

            success.showAndWait();

        } catch (RuntimeException e) {

            Alert error = new Alert(Alert.AlertType.ERROR);

            error.setTitle("Removal Failed");
            error.setHeaderText("Unable to remove the physical copy.");
            error.setContentText(e.getMessage());

            error.showAndWait();

            e.printStackTrace();
        }
    }
    
 // Open the history window for the selected physical copy
    @FXML
    private void handleViewHistory() {

        Book selectedBook =
                copiesTable.getSelectionModel().getSelectedItem();

        if (selectedBook == null) {
            return;
        }

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/lms/view/ItemHistoryView.fxml"
                    )
            );

            Parent root = loader.load();

            ItemHistoryController controller =
                    loader.getController();

            controller.setViewModel(
                    viewModel,
                    selectedBook.getId(),
                    selectedBook.getTitle()
            );

            Stage stage = new Stage();

            stage.setTitle("Item History");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {

            e.printStackTrace();
        }
    }
}
