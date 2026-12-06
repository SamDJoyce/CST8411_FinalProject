
package lms.controller;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import lms.model.Book;
import lms.viewmodel.BookManagementViewModel;

public class EditBookController {

    @FXML
    private TextField isbnField;

    @FXML
    private TextField titleField;

    @FXML
    private TextField authorField;

    @FXML
    private TextField publisherField;

    @FXML
    private TextField publicationYearField;

    @FXML
    private TextField categoriesField;

    @FXML
    private Label statusLabel;

    @FXML
    private Button saveButton;

    private BookManagementViewModel viewModel;

    private Book selectedBook;

    private Runnable onSaved;

    // Receive the selected Book and ViewModel
    public void setBook(
            Book selectedBook,
            BookManagementViewModel viewModel,
            Runnable onSaved) {

        this.selectedBook = selectedBook;
        this.viewModel = viewModel;
        this.onSaved = onSaved;

        populateFields();
    }

    // Populate the form with the existing book information
    private void populateFields() {

        isbnField.setText(selectedBook.getIsbn());
        titleField.setText(selectedBook.getTitle());
        authorField.setText(selectedBook.getAuthor());
        publisherField.setText(selectedBook.getPublisher());

        publicationYearField.setText(
                String.valueOf(selectedBook.getPublicationYear())
        );

        categoriesField.setText(
                String.join(", ", selectedBook.getCategories())
        );
    }

    // Save the updated book information
    @FXML
    private void handleSave() {

        try {

            // Validate required fields
            if (titleField.getText().isBlank()
            ||  authorField.getText().isBlank()
            ||  publisherField.getText().isBlank()
            ||  publicationYearField.getText().isBlank()) {

                statusLabel.setText(
                        "Please complete all required fields."
                );

                return;
            }

            // Parse publication year
            int publicationYear;

            try {

                publicationYear = Integer.parseInt(
                        publicationYearField.getText().trim()
                );

            } catch (NumberFormatException e) {

                statusLabel.setText(
                        "Publication year must be a valid number."
                );

                return;
            }

            // Convert comma-separated categories into a Set
            Set<String> categories = Arrays.stream(
                    categoriesField.getText().split(",")
            )
            .map(String::trim)
            .filter(category -> !category.isEmpty())
            .collect(Collectors.toSet());

            // Update all copies sharing this ISBN
            viewModel.updateBooksByISBN(
                    selectedBook.getIsbn(),
                    titleField.getText().trim(),
                    authorField.getText().trim(),
                    publisherField.getText().trim(),
                    categories,
                    publicationYear
            );

            // Refresh the copies window
            if (onSaved != null) {
                onSaved.run();
            }

            // Close after successful saving
            Stage stage = (Stage) saveButton.getScene().getWindow();
            stage.close();

        } catch (RuntimeException e) {

            statusLabel.setText(
                    "Unable to update the book: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }

    // Close without saving
    @FXML
    private void handleCancel() {

        Stage stage = (Stage) saveButton.getScene().getWindow();
        stage.close();
    }
}
