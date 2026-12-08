
package lms.viewmodel;

import java.io.IOException;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import lms.config.AppSession;
import lms.handler.BookImportHandler;
import lms.model.Book;
import lms.model.BookSummary;
import lms.model.Record;
import lms.model.User;
import lms.services.BookImportService;
import lms.services.BookService;

public class BookManagementViewModel {

    private final BookService bookService;
    private final BookImportService bookImportHandler;

    private final ObservableList<BookSummary> bookSummaries =
            FXCollections.observableArrayList();

    // Constructor
    public BookManagementViewModel(
            BookService bookService,
            BookImportService bookImportHandler
    ) {
        this.bookService = bookService;
        this.bookImportHandler = bookImportHandler;
    }

    // Retrieve grouped inventory
    public void loadInventory() {

        List<Book> books = bookService.findAllBooks();

        Map<String, BookSummary> groupedBooks =
                new LinkedHashMap<>();

        for (Book book : books) {

            // Exclude inactive copies from current inventory
            if (!book.isActive()) {
                continue;
            }

            String isbn = book.getIsbn();

            BookSummary summary = groupedBooks.get(isbn);
            // If a summary is not already present
            if (summary == null) {

                summary = new BookSummary(
                        isbn,
                        book.getTitle(),
                        book.getAuthor(),
                        book.isCheckedIn() ? 1 : 0,
                        1
                );

                groupedBooks.put(isbn, summary);

            } else { // A summary for this edition is present

                // Rebuild the summary with updated copy counts
                int available = summary.getCountAvailable()
                        + (book.isCheckedIn() ? 1 : 0);
                // Increment copy count
                int total = summary.getCountTotal() + 1;
                // Update the stored BookSummary
                groupedBooks.put(
                        isbn,
                        new BookSummary(
                                isbn,
                                summary.getTitle(),
                                summary.getCreator(),
                                available,
                                total
                        )
                );
            }
        }

        bookSummaries.setAll(groupedBooks.values());
    }

    // Add a new physical copy
    public Book addBook(Book book) {

        User user = AppSession.getCurrentUser();

        Book savedBook = bookService.addBook(book, user);

        loadInventory();

        return savedBook;
    }

    // Update book information
    public Book updateBook(Book book) {

        User user = AppSession.getCurrentUser();

        Book updatedBook = bookService.updateBook(book, user);

        loadInventory();

        return updatedBook;
    }

    // Remove a physical copy
    public Record removeBook(Long bookId) {

        User user = AppSession.getCurrentUser();

        Record record = bookService.removeBook(bookId, user);

        loadInventory();

        return record;
    }

    // Mark a physical copy as damaged
    public Record markBookDamaged(Long bookId) {

        User user = AppSession.getCurrentUser();

        Record record = bookService.markBookDamaged(bookId, user);

        loadInventory();

        return record;
    }

    // Mark a physical copy as lost
    public Record markBookLost(Long bookId) {

        User user = AppSession.getCurrentUser();

        Record record = bookService.markBookLost(bookId, user);

        loadInventory();

        return record;
    }

    // Access the observable inventory collection
    public ObservableList<BookSummary> getBookSummaries() {
        return bookSummaries;
    }
    
    public List<Book> findCopiesByISBN(String isbn){
    	return bookService.findBooksByIsbn(isbn);
    }
    
 // Update bibliographic information for every copy sharing an ISBN
    public void updateBooksByISBN(
            String isbn,
            String title,
            String author,
            String publisher,
            Set<String> categories,
            int publicationYear) {

        List<Book> copies = findCopiesByISBN(isbn);

        for (Book book : copies) {

            book.setTitle(title);
            book.setAuthor(author);
            book.setPublisher(publisher);
            book.setCategories(categories);
            book.setPublicationYear(publicationYear);

            bookService.updateBook(book, AppSession.getCurrentUser());
        }

        loadInventory();
    }
    
 // Import physical book copies from a CSV file
    public int importBooks(Path csvPath) throws IOException {

        User user = AppSession.getCurrentUser();

        int importedCount = bookImportHandler.importBooks(
                csvPath,
                user
        	).size();

        loadInventory();

        return importedCount;
    }
    
 // Retrieve the history of a physical book copy
    public List<Record> getBookHistory(Long bookId) {

        return bookService.getBookHistory(bookId);
    }
    

}
