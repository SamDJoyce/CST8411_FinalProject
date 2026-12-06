
package lms.controller;

import java.time.format.DateTimeFormatter;
import java.util.List;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;

import lms.model.Record;
import lms.viewmodel.BookManagementViewModel;

public class ItemHistoryController {

    @FXML
    private Label itemLabel;

    @FXML
    private TableView<Record> historyTable;

    @FXML
    private TableColumn<Record, Long> recordIdColumn;

    @FXML
    private TableColumn<Record, String> dateColumn;

    @FXML
    private TableColumn<Record, String> eventColumn;

    @FXML
    private TableColumn<Record, String> userColumn;

    @FXML
    private TableColumn<Record, String> dueDateColumn;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // Configure table columns
    @FXML
    public void initialize() {

        recordIdColumn.setCellValueFactory(
                cellData -> new ReadOnlyObjectWrapper<>(
                        cellData.getValue().getRecordId()
                )
        );

        dateColumn.setCellValueFactory(
                cellData -> new ReadOnlyStringWrapper(
                        formatDate(cellData.getValue().getTimeStamp())
                )
        );

        eventColumn.setCellValueFactory(
                cellData -> new ReadOnlyStringWrapper(
                        cellData.getValue().getEvent().toString()
                )
        );

        userColumn.setCellValueFactory(
                cellData -> new ReadOnlyStringWrapper(
                        cellData.getValue().getUser() != null
                                ? String.valueOf(
                                        cellData.getValue()
                                                .getUser()
                                                .getUserId()
                                )
                                : "System"
                )
        );

        dueDateColumn.setCellValueFactory(
                cellData -> new ReadOnlyStringWrapper(
                        formatDate(cellData.getValue().getDueDate())
                )
        );
    }

    // Receive the selected Book and ViewModel
    public void setViewModel(
            BookManagementViewModel viewModel,
            Long bookId,
            String title) {

        itemLabel.setText(
                "Copy ID: " + bookId + " | " + title
        );

        loadHistory(viewModel, bookId);
    }

    // Load the item's history
    private void loadHistory(
            BookManagementViewModel viewModel,
            Long bookId) {

        List<Record> history = viewModel.getBookHistory(bookId);

        historyTable.setItems(
                FXCollections.observableArrayList(history)
        );
    }

    // Format dates for display
    private String formatDate(
            java.time.LocalDateTime date) {

        return date != null
                ? date.format(DATE_FORMAT)
                : "-";
    }

    // Close the window
    @FXML
    private void handleClose() {

        Stage stage = (Stage) historyTable.getScene().getWindow();
        stage.close();
    }
}
