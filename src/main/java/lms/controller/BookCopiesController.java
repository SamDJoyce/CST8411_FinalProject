
package lms.controller;

import java.util.List;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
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
}
