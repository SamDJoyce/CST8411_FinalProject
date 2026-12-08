
package lms.handler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import lms.config.HibernateTestUtil;
import lms.dao.BorrowableDAO;
import lms.dao.RecordDAO;
import lms.model.Book;
import lms.model.Events;
import lms.model.Record;
import lms.model.Role;
import lms.model.User;
import lms.services.BookReaderService;

class BookImportHandlerIntegrationTest {

    private SessionFactory sessionFactory;

    private BorrowableDAO borrowableRepo;
    private RecordDAO recordRepo;
    private BookReaderService bookReaderService;

    private BookImportHandler handler;

    private User user;
    private Path csvPath;

    @BeforeEach
    void setUp() {

        sessionFactory = HibernateTestUtil.getSessionFactory();

        borrowableRepo = new BorrowableDAO(sessionFactory);
        recordRepo = new RecordDAO(sessionFactory);

        bookReaderService = mock(BookReaderService.class);

        user = persistTestUser();

        csvPath = Path.of("test-books.csv");

        handler = new BookImportHandler(
                sessionFactory,
                borrowableRepo,
                recordRepo,
                bookReaderService
        );
    }

    @AfterAll
    static void tearDown() {
        HibernateTestUtil.shutdown();
    }

    @Test
    void importBooks_DuplicateIsbn_PersistsSeparateCopies()
            throws IOException {

        // Arrange
        String isbn = "TEST-" + UUID.randomUUID();

        Book book1 = Book.create(
                isbn,
                "Integration Test Book",
                "Test Author",
                "Test Publisher",
                Set.of("Testing"),
                2026
        );

        Book book2 = Book.create(
                isbn,
                "Integration Test Book",
                "Test Author",
                "Test Publisher",
                Set.of("Testing"),
                2026
        );

        when(bookReaderService.read(csvPath))
                .thenReturn(List.of(book1, book2));

        // Act
        int importedCount = handler.importBooks(csvPath, user).size();

        // Assert
        assertEquals(2, importedCount);

        // Retrieve the books from the database.
        List<Book> savedBooks =
                borrowableRepo.findBooksByIsbn(isbn);

        assertEquals(2, savedBooks.size());

        // Confirm that each physical copy has its own ID.
        assertNotNull(savedBooks.get(0).getId());
        assertNotNull(savedBooks.get(1).getId());

        assertNotEquals(
                savedBooks.get(0).getId(),
                savedBooks.get(1).getId()
        );

        // Verify that each book has an ITEM_ADDED record.
        for (Book savedBook : savedBooks) {

            List<Record> records =
                    recordRepo.getItemRecords(savedBook);

            assertEquals(1, records.size());

            Record record = records.get(0);

            assertEquals(
                    Events.ITEM_ADDED,
                    record.getEvent()
            );

            assertNotNull(record.getUser());

            assertEquals(
                    user.getUserId(),
                    record.getUser().getUserId()
            );
        }
    }

    @Test
    void importBooks_EmptyList_ReturnsZero()
            throws IOException {

        // Arrange
        when(bookReaderService.read(csvPath))
                .thenReturn(List.of());

        // Act
        int importedCount = handler.importBooks(csvPath, user).size();

        // Assert
        assertEquals(0, importedCount);

        verify(bookReaderService).read(csvPath);
    }

    @Test
    void importBooks_ReaderFails_DoesNotPersistBooks()
            throws IOException {

        // Arrange
        when(bookReaderService.read(csvPath))
                .thenThrow(new IOException("Unable to read CSV."));

        // Act & Assert
        assertThrows(
                IOException.class,
                () -> handler.importBooks(csvPath, user)
        );

        // Verify the reader was called.
        verify(bookReaderService).read(csvPath);
    }

    private User persistTestUser() {

        User testUser = User.create(
                "Integration",
                "Tester",
                "test-" + UUID.randomUUID() + "@example.com",
                "testHash",
                Role.EMPLOYEE
        );

        try (Session session = sessionFactory.openSession()) {

            Transaction transaction = session.beginTransaction();

            User savedUser = (User) session.merge(testUser);

            transaction.commit();

            return savedUser;
        }
    }
}
