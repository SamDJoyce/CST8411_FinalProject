
package lms.controller;

import java.util.Map;

import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import lms.checkout.CheckoutBasket;
import lms.config.AppSession;
import lms.model.BookSummary;
import lms.search.SearchStrategy;
import lms.viewmodel.SearchViewModel;

/**
 * Controller connecting SearchViewModel and SearchView
 * 
 * @author Sam Joyce 041175029
 */
public class SearchController {

    @FXML
    private ComboBox<String> searchTypeComboBox;

    @FXML
    private TextField searchField;

    @FXML
    private TableView<BookSummary> searchTable;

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

    private SearchViewModel viewModel;
    
    private CheckoutBasket checkoutBasket;
    
    private Runnable basketChanged;

    private Map<String, SearchStrategy> searchStrategies;

    @FXML
    public void initialize() {

        // Populate the search-type selector.
        searchTypeComboBox.setItems(
                FXCollections.observableArrayList(
                        "Keyword",
                        "Title",
                        "Author",
                        "ISBN",
                        "Category"
                )
        );

        searchTypeComboBox.setValue("Keyword");

        // Configure the catalogue table columns.
        isbnColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(
                        cell.getValue().getISBN()
                )
        );

        titleColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(
                        cell.getValue().getTitle()
                )
        );

        authorColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(
                        cell.getValue().getCreator()
                )
        );

        availableColumn.setCellValueFactory(cell ->
                new ReadOnlyIntegerWrapper(
                        cell.getValue().getCountAvailable()
                ).asObject()
        );

        totalColumn.setCellValueFactory(cell ->
                new ReadOnlyIntegerWrapper(
                        cell.getValue().getCountTotal()
                ).asObject()
        );
    }

    /**
     * Inject the SearchViewModel.
     *
     * @param viewModel search view model
     */
    public void setViewModel(SearchViewModel viewModel) {

        this.viewModel = viewModel;

        // Bind the table to the ViewModel's observable results.
        searchTable.setItems(
                viewModel.getSearchResults()
        );
    }
    
    /**
     * Inject the user's checkout basket.
     *
     * @param checkoutBasket shared checkout basket
     */
    public void setCheckoutBasket(CheckoutBasket checkoutBasket) {

        this.checkoutBasket = checkoutBasket;
    }

    /**
     * Inject the available search strategies.
     *
     * @param searchStrategies map of search types to strategies
     */
    public void setSearchStrategies(
            Map<String, SearchStrategy> searchStrategies) {

        this.searchStrategies = Map.copyOf(searchStrategies);
    }

    public void setBasketChanged(Runnable basketChanged) {
        this.basketChanged = basketChanged;
    }
    
    /**
     * Execute a search.
     */
    @FXML
    private void handleSearch() {

        String query = searchField.getText();
        String searchType = searchTypeComboBox.getValue();

        // Ensure dependencies are present
        if (viewModel == null 
        ||  searchStrategies == null) {

            statusLabel.setText(
                    "The search service has not been initialized."
            );

            return;
        }

        // Validate the search term.
        if (query == null 
        ||  query.isBlank()) {

            viewModel.clearSearch();

            statusLabel.setText(
                    "Please enter a search term."
            );

            return;
        }

        // Retrieve the selected strategy.
        SearchStrategy strategy =
                searchStrategies.get(searchType);

        if (strategy == null) {

            statusLabel.setText(
                    "Please select a valid search type."
            );

            return;
        }

        try {

            // Execute the search.
            viewModel.search(query, strategy);

            // Update the status message.
            int resultCount =
                    viewModel.getSearchResults().size();
            // No Results
            if (resultCount == 0) {

                statusLabel.setText(
                        "No matching books were found."
                );
               
            } else { // Non-Zero Results

                statusLabel.setText(
                        resultCount + " matching edition(s) found."
                );
            }

        } catch (RuntimeException e) {

            statusLabel.setText(
                    "An error occurred while searching the catalogue."
            );

            e.printStackTrace();
        }
    }

    /**
     * Clear the search field and results.
     */
    @FXML
    private void handleClear() {

        searchField.clear();

        if (viewModel != null) {
            viewModel.clearSearch();
        }

        statusLabel.setText("");
    }
    
    /**
     * Add the first available physical copy of the
     * selected edition to the checkout basket.
     */
    @FXML
    private void handleAddToBasket() {

        // Verify that a user is logged in.
        if (!AppSession.isLoggedIn()) {

            statusLabel.setText(
                    "Please log in before adding books to your basket."
            );

            return;
        }

        // Verify basket initialization.
        if (checkoutBasket == null) {

            statusLabel.setText(
                    "The checkout basket has not been initialized."
            );

            return;
        }

        // Retrieve the selected edition.
        BookSummary selectedBook = getSelectedBook();

        if (selectedBook == null) {

            statusLabel.setText(
                    "Please select a book from the search results."
            );

            return;
        }

        // Attempt to add an available physical copy.
        boolean added = checkoutBasket.addToBasket(
                selectedBook.getISBN()
        );

        if (added) {

            statusLabel.setText(
                    selectedBook.getTitle()
                    + " was added to your basket."
            );
            
            if (basketChanged != null) {
            	basketChanged.run();
            }

        } else {

            statusLabel.setText(
                    "No additional available copies of this book were found."
            );
        }
    }

    /**
     * Return the currently selected catalogue result.
     *
     * @return selected BookSummary, or null if nothing is selected
     */
    public BookSummary getSelectedBook() {

        return searchTable.getSelectionModel()
                .getSelectedItem();
    }
}
