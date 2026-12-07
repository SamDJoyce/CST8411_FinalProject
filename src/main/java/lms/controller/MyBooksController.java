
package lms.controller;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.util.Callback;
import lms.config.AppSession;
import lms.model.Book;
import lms.model.User;
import lms.viewmodel.MyBooksViewModel;
import lms.viewmodel.MyBooksViewModel.ReturnResult;

public class MyBooksController {

    // FXML controls

    @FXML
    private TableView<Book> booksTable;

    @FXML
    private TableColumn<Book, Boolean> selectColumn;

    @FXML
    private TableColumn<Book, String> isbnColumn;

    @FXML
    private TableColumn<Book, String> titleColumn;

    @FXML
    private TableColumn<Book, String> authorColumn;

    @FXML
    private TableColumn<Book, String> dueDateColumn;

    @FXML
    private Label statusLabel;

    // Dependencies

    private MyBooksViewModel viewModel;

    private Scene returnScene;

    // Data

    private final ObservableList<Book> borrowedBooks =
            FXCollections.observableArrayList();

    private final Set<Long> selectedItemIds =
            new HashSet<>();

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("MMM d, yyyy");


    /**
     * Initialize the table.
     */
    @FXML
    public void initialize() {

        // Configure the table columns.

        isbnColumn.setCellValueFactory(
                new PropertyValueFactory<>("isbn")
        );

        titleColumn.setCellValueFactory(
                new PropertyValueFactory<>("title")
        );

        authorColumn.setCellValueFactory(
                new PropertyValueFactory<>("author")
        );

        // Format the due date.

        dueDateColumn.setCellValueFactory(cellData -> {

            if (cellData.getValue().getDueDate() == null) {
                return new javafx.beans.property.SimpleStringProperty(
                        "N/A"
                );
            }

            return new javafx.beans.property.SimpleStringProperty(
                    cellData.getValue()
                            .getDueDate()
                            .format(DATE_FORMAT)
            );
        });

        // Configure checkbox selection.

        selectColumn.setCellFactory(
                createCheckboxCellFactory()
        );

        // Connect the table to the observable list.

        booksTable.setItems(borrowedBooks);
    }


    /**
     * Inject the ViewModel.
     */
    public void setViewModel(MyBooksViewModel viewModel) {

        this.viewModel = viewModel;

        loadBooks();
    }


    /**
     * Preserve the catalogue scene for navigation.
     */
    public void setReturnScene(Scene returnScene) {

        this.returnScene = returnScene;
    }


    /**
     * Load the current user's borrowed books.
     */
    private void loadBooks() {

        if (viewModel == null || !AppSession.isLoggedIn()) {
            return;
        }

        User currentUser = AppSession.getCurrentUser();

        // Retrieve the user's outstanding books.

        List<Book> books =
                viewModel.getBorrowedBooks(currentUser);

        borrowedBooks.setAll(books);

        // Clear selections whenever the list is refreshed.

        selectedItemIds.clear();

        if (borrowedBooks.isEmpty()) {

            statusLabel.setText(
                    "You currently have no books checked out."
            );

        } else {

            statusLabel.setText(
                    "You have " + borrowedBooks.size()
                    + " book(s) checked out."
            );
        }
    }


    /**
     * Create the checkbox column.
     */
    private Callback<TableColumn<Book, Boolean>,
            TableCell<Book, Boolean>> createCheckboxCellFactory() {

        return column -> new TableCell<Book, Boolean>() {

            private final CheckBox checkBox = new CheckBox();

            {
                checkBox.setOnAction(event -> {

                    Book book = getTableRow().getItem();

                    if (book == null || book.getId() == null) {
                        return;
                    }

                    if (checkBox.isSelected()) {
                        selectedItemIds.add(book.getId());
                    } else {
                        selectedItemIds.remove(book.getId());
                    }
                });

                setGraphic(checkBox);
            }

            @Override
            protected void updateItem(
                    Boolean item,
                    boolean empty
            ) {
                super.updateItem(item, empty);

                if (empty || getTableRow() == null
                        || getTableRow().getItem() == null) {

                    setGraphic(null);

                } else {

                    Book book = getTableRow().getItem();

                    checkBox.setSelected(
                            selectedItemIds.contains(book.getId())
                    );

                    setGraphic(checkBox);
                }
            }
        };
    }


    /**
     * Return all selected books.
     */
    @FXML
    private void handleReturnSelected() {

        if (!AppSession.isLoggedIn()) {

            statusLabel.setText(
                    "Please log in to return books."
            );

            return;
        }

        if (selectedItemIds.isEmpty()) {

            statusLabel.setText(
                    "Please select at least one book to return."
            );

            return;
        }

        User currentUser = AppSession.getCurrentUser();

        // Create a copy of the selected IDs.

        List<Long> itemIds =
                new ArrayList<>(selectedItemIds);

        try {

            ReturnResult result =
                    viewModel.returnBooks(itemIds, currentUser);

            // Refresh the table after processing returns.

            loadBooks();

            // Display the results.

            StringBuilder message = new StringBuilder();

            message.append(result.successful())
                   .append(" book(s) successfully returned.");

            if (result.hasFailures()) {

                message.append("\n\nSome returns could not be processed:");

                for (String failure : result.failures()) {
                    message.append("\n").append(failure);
                }
            }

            statusLabel.setText(message.toString());

        } catch (RuntimeException e) {

            statusLabel.setText(
                    "Unable to process the selected returns."
            );

            e.printStackTrace();
        }
    }


    /**
     * Refresh the borrowed books list.
     */
    @FXML
    private void handleRefresh() {

        loadBooks();
    }


    /**
     * Return to the catalogue.
     */
    @FXML
    private void handleBack() {

        if (returnScene == null) {
            statusLabel.setText(
                    "Unable to return to the catalogue."
            );

            return;
        }

        Stage stage = (Stage) booksTable
                .getScene()
                .getWindow();

        stage.setScene(returnScene);
        stage.setTitle("Library Management System");
    }
}
