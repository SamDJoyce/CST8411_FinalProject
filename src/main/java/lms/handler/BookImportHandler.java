
package lms.handler;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import lms.model.Book;
import lms.model.Events;
import lms.model.Record;
import lms.model.User;
import lms.repository.BorrowableRepository;
import lms.repository.RecordRepository;
import lms.services.BookImportService;
import lms.services.BookReaderService;

public class BookImportHandler implements BookImportService {

    private final SessionFactory sessionFactory;
    private final BorrowableRepository borrowableRepo;
    private final RecordRepository recordRepo;
    private final BookReaderService csvBookReader;

    // Constructor
    public BookImportHandler(
            SessionFactory sessionFactory,
            BorrowableRepository borrowableRepo,
            RecordRepository     recordRepo,
            BookReaderService    csvBookReader
    ) {
        this.sessionFactory = sessionFactory;
        this.borrowableRepo = borrowableRepo;
        this.recordRepo     = recordRepo;
        this.csvBookReader  = csvBookReader;
    }

    @Override
    public List<Book> importBooks(Path csvPath, User user)
            throws IOException {

        Objects.requireNonNull(csvPath, "CSV path cannot be null.");
        Objects.requireNonNull(user, "Importing user cannot be null.");

        // Parse and validate the CSV before opening a transaction
        List<Book> books = csvBookReader.read(csvPath);

        // Nothing to import 
        if (books.isEmpty()) {
            return List.of();
        }

        List<Book> importedBooks = new ArrayList<>();

        try (Session session = sessionFactory.openSession()) {

            Transaction transaction = session.beginTransaction();

            try {

                for (Book book : books) {

                    // Persist the new physical copy
                    Book savedBook = (Book) borrowableRepo.save(
                            book,
                            session
                    );

                    // Create the audit record
                    Record record = savedBook.addRecord(
                            user,
                            Events.ITEM_ADDED
                    );

                    // Persist the audit record
                    recordRepo.save(record, session);

                    importedBooks.add(savedBook);
                }

                transaction.commit();

            } catch (RuntimeException e) {

                if (transaction.isActive()) {
                    transaction.rollback();
                }

                throw e;
            }
        }

        return importedBooks;
    }
}
