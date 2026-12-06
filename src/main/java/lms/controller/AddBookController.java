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

public class AddBookController {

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

    // Receive the ViewModel
    public void setViewModel(BookManagementViewModel viewModel) {
        this.viewModel = viewModel;
    }

    // Save the new physical copy
    @FXML
    private void handleSave() {

        try {

            // Validate required text fields.
            if (isbnField.getText().isBlank()
                    || titleField.getText().isBlank()
                    || authorField.getText().isBlank()
                    || publisherField.getText().isBlank()
                    || publicationYearField.getText().isBlank()) {

                statusLabel.setText(
                        "Please complete all required fields."
                );

                return;
            }

            // Parse the publication year.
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

            // Convert comma-separated categories into a Set.
            Set<String> categories = Arrays.stream(
                    categoriesField.getText().split(",")
            )
            .map(String::trim)
            .filter(category -> !category.isEmpty())
            .collect(Collectors.toSet());

            // Create the Book entity.
            Book book = Book.create(
                    isbnField.getText().trim(),
                    titleField.getText().trim(),
                    authorField.getText().trim(),
                    publisherField.getText().trim(),
                    categories,
                    publicationYear
            );

            // Save through the ViewModel.
            viewModel.addBook(book);

            // Close the form after successful saving.
            Stage stage = (Stage) saveButton.getScene().getWindow();
            stage.close();

        } catch (RuntimeException e) {

            statusLabel.setText(
                    "Unable to save the book: " + e.getMessage()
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