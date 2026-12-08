
package lms.controller;

import java.io.File;
import java.io.IOException;
import java.util.Objects;

import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import lms.model.BookSummary;
import lms.viewmodel.BookManagementViewModel;

public class BookManagementController {

    @FXML
    private TableView<BookSummary> bookTable;

    @FXML
    private TableColumn<BookSummary, String> isbnColumn;

    @FXML
    private TableColumn<BookSummary, String> titleColumn;

    @FXML
    private TableColumn<BookSummary, String> authorColumn;

    @FXML
    private TableColumn<BookSummary, Integer> availableColumn;

    @FXML
    private TableColumn<BookSummary, Integer> totalColumn;

    @FXML
    private Label statusLabel;

    private BookManagementViewModel viewModel;

    // Configure the table columns
    @FXML
    public void initialize() {

        isbnColumn.setCellValueFactory(
                cellData -> new ReadOnlyStringWrapper(
                        cellData.getValue().getISBN()
                )
        );

        titleColumn.setCellValueFactory(
                cellData -> new ReadOnlyStringWrapper(
                        cellData.getValue().getTitle()
                )
        );

        authorColumn.setCellValueFactory(
                cellData -> new ReadOnlyStringWrapper(
                        cellData.getValue().getCreator()
                )
        );

        availableColumn.setCellValueFactory(
                cellData -> new ReadOnlyIntegerWrapper(
                        cellData.getValue().getCountAvailable()
                ).asObject()
        );

        totalColumn.setCellValueFactory(
                cellData -> new ReadOnlyIntegerWrapper(
                        cellData.getValue().getCountTotal()
                ).asObject()
        );
    }

    // Receive the ViewModel
    public void setViewModel(BookManagementViewModel viewModel) {

        this.viewModel = Objects.requireNonNull(
                viewModel,
                "BookManagementViewModel cannot be null."
        );

        bookTable.setItems(viewModel.getBookSummaries());

        loadInventory();
    }

    // Retrieve and display inventory
    private void loadInventory() {

        try {

            viewModel.loadInventory();

            statusLabel.setText("");

        } catch (RuntimeException e) {

            statusLabel.setText(
                    "Unable to load the book inventory."
            );

            e.printStackTrace();
        }
    }

    // Refresh button handler
    @FXML
    private void handleRefresh() {
        loadInventory();
    }
    
    @FXML
    private void handleAddBook() {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/lms/view/AddBookView.fxml"
                    )
            );

            Parent root = loader.load();

            AddBookController controller = loader.getController();

            controller.setViewModel(viewModel);

            Stage stage = new Stage();

            stage.setTitle("Add Book");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {

            e.printStackTrace();
        }
    }
    
 // Open the physical copies belonging to the selected ISBN
    @FXML
    private void handleViewCopies() {

        BookSummary selectedBook = getSelectedBookSummary();

        if (selectedBook == null) {
            statusLabel.setText(
                    "Please select a book from the inventory."
            );

            return;
        }

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/lms/view/BookCopiesView.fxml"
                    )
            );

            Parent root = loader.load();

            BookCopiesController controller =
                    loader.getController();

            controller.setViewModel(
                    viewModel,
                    selectedBook.getISBN()
            );

            Stage stage = new Stage();

            stage.setTitle("Book Copies");
            stage.setScene(new Scene(root));
            stage.show();

            statusLabel.setText("");

        } catch (IOException e) {

            statusLabel.setText(
                    "Unable to open the book copies window."
            );

            e.printStackTrace();
        }
    }
    
 // Import books from a CSV file
    @FXML
    private void handleImportBooks() {

        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle("Import Books from CSV");

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "CSV Files",
                        "*.csv"
                )
        );

        File selectedFile = fileChooser.showOpenDialog(
                bookTable.getScene().getWindow()
        );

        // User cancelled the file selection.
        if (selectedFile == null) {
            return;
        }

        try {

            int importedCount = viewModel.importBooks(
                    selectedFile.toPath()
            );

            statusLabel.setText(
                    importedCount + " book copies imported successfully."
            );

        } catch (IOException e) {

            statusLabel.setText(
                    "Unable to read the selected CSV file."
            );

            e.printStackTrace();

        } catch (RuntimeException e) {

            statusLabel.setText(
                    "Unable to import books. No changes were saved."
            );

            e.printStackTrace();
        }
    }

    // Retrieve the currently selected ISBN group
    public BookSummary getSelectedBookSummary() {
        return bookTable.getSelectionModel().getSelectedItem();
    }
}
