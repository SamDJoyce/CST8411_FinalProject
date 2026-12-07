
package lms.viewmodel;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import lms.model.Book;
import lms.model.BookSummary;
import lms.model.Borrowable;
import lms.search.SearchStrategy;
import lms.services.SearchService;

/**
 * ViewModel for the SearchView
 * 
 * @author Sam Joyce 041175029
 */
public class SearchViewModel {

    private final SearchService searchServ;

    // Search results displayed in the catalogue
    private final ObservableList<BookSummary> searchResults =
            FXCollections.observableArrayList();

    // Physical copies belonging to each matching ISBN
    private final Map<String, List<Book>> copiesByISBN =
            new LinkedHashMap<>();

    // Constructor
    public SearchViewModel(SearchService searchService) {
        this.searchServ = searchService;
    }

    /**
     * Search the catalogue using the selected strategy.
     *
     * @param query search term
     * @param strategy selected search strategy
     */
    public void search(String query, SearchStrategy strategy) {

        // Clear previous results
        searchResults.clear();
        copiesByISBN.clear();

        // Validate search input
        if (query == null || query.isBlank()) {
            return;
        }

        // Set the selected search strategy
        searchServ.setStrategy(
                Objects.requireNonNull(strategy)
        );

        // Execute the search
        List<Borrowable> results =
                searchServ.search(query);

        // Group matching physical copies by ISBN
        Map<String, List<Book>> groupedBooks =
                new LinkedHashMap<>();

        for (Borrowable item : results) {

            // Search results should contain Books
            if (!(item instanceof Book book)) {
                continue;
            }

            // Exclude inactive copies
            if (!book.isActive()) {
                continue;
            }

            String isbn = book.getIsbn();

            groupedBooks
                    .computeIfAbsent(
                            isbn,
                            key -> new ArrayList<>()
                    )
                    .add(book);
        }

        // Store physical copies and create catalogue summaries
        for (Map.Entry<String, List<Book>> entry
                : groupedBooks.entrySet()) {

            String isbn = entry.getKey();
            List<Book> copies = entry.getValue();

            // Count available physical copies
            int available = (int) copies.stream()
                    .filter(Book::isCheckedIn)
                    .count();

            // Store the matching physical copies
            copiesByISBN.put(isbn, copies);

            // Create the catalogue summary
            Book firstBook = copies.get(0);

            BookSummary summary = new BookSummary(
                    isbn,
                    firstBook.getTitle(),
                    firstBook.getAuthor(),
                    available,
                    copies.size()
            );

            searchResults.add(summary);
        }
    }

    /**
     * Retrieve the observable catalogue results.
     *
     * @return matching book summaries
     */
    public ObservableList<BookSummary> getSearchResults() {
        return searchResults;
    }

    /**
     * Retrieve physical copies belonging to a search result.
     *
     * @param isbn ISBN identifying the edition
     * @return matching physical copies
     */
    public List<Book> getCopiesByISBN(String isbn) {

        List<Book> copies = copiesByISBN.get(isbn);

        return copies == null
                ? List.of()
                : List.copyOf(copies);
    }

    /**
     * Clear the current search results.
     */
    public void clearSearch() {
        searchResults.clear();
        copiesByISBN.clear();
    }
}
