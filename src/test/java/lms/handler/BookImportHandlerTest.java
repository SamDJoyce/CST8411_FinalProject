
package lms.handler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import lms.dao.BorrowableDAO;
import lms.dao.RecordDAO;
import lms.model.Book;
import lms.model.Events;
import lms.model.Record;
import lms.model.User;
import lms.services.BookReaderService;

class BookImportHandlerTest {

    private SessionFactory sessionFactory;
    private Session session;
    private Transaction transaction;

    private BorrowableDAO borrowableRepo;
    private RecordDAO recordRepo;
    private BookReaderService bookReaderService;

    private BookImportHandler handler;

    private User user;
    private Path csvPath;

    @BeforeEach
    void setUp() {

        sessionFactory = mock(SessionFactory.class);
        session = mock(Session.class);
        transaction = mock(Transaction.class);

        borrowableRepo = mock(BorrowableDAO.class);
        recordRepo = mock(RecordDAO.class);
        bookReaderService = mock(BookReaderService.class);

        user = mock(User.class);
        csvPath = Path.of("books.csv");

        handler = new BookImportHandler(
                sessionFactory,
                borrowableRepo,
                recordRepo,
                bookReaderService
        );

        when(sessionFactory.openSession()).thenReturn(session);
        when(session.beginTransaction()).thenReturn(transaction);
    }

    @Test
    void importBooks_Success() throws IOException {

        // Arrange
        Book book1 = mock(Book.class);
        Book book2 = mock(Book.class);

        Record record1 = mock(Record.class);
        Record record2 = mock(Record.class);

        when(bookReaderService.read(csvPath))
                .thenReturn(List.of(book1, book2));

        when(borrowableRepo.save(book1, session))
                .thenReturn(book1);

        when(borrowableRepo.save(book2, session))
                .thenReturn(book2);

        when(book1.addRecord(user, Events.ITEM_ADDED))
                .thenReturn(record1);

        when(book2.addRecord(user, Events.ITEM_ADDED))
                .thenReturn(record2);

        // Act
        int importedCount = handler.importBooks(csvPath, user).size();

        // Assert
        assertEquals(2, importedCount);

        verify(bookReaderService).read(csvPath);

        verify(borrowableRepo).save(book1, session);
        verify(borrowableRepo).save(book2, session);

        verify(book1).addRecord(user, Events.ITEM_ADDED);
        verify(book2).addRecord(user, Events.ITEM_ADDED);

        verify(recordRepo).save(record1, session);
        verify(recordRepo).save(record2, session);

        verify(transaction).commit();
        verify(transaction, never()).rollback();
        verify(session).close();
    }

    @Test
    void importBooks_EmptyList_ReturnsZeroWithoutOpeningSession()
            throws IOException {

        // Arrange
        when(bookReaderService.read(csvPath))
                .thenReturn(List.of());

        // Act
        int importedCount = handler.importBooks(csvPath, user).size();

        // Assert
        assertEquals(0, importedCount);

        verify(bookReaderService).read(csvPath);

        verify(sessionFactory, never()).openSession();
        verifyNoInteractions(borrowableRepo, recordRepo);
    }

    @Test
    void importBooks_NullUser_ThrowsException() {

        // Act & Assert
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> handler.importBooks(csvPath, null)
        );

        assertEquals(
                "Importing user cannot be null.",
                exception.getMessage()
        );

        verifyNoInteractions(bookReaderService, sessionFactory);
    }

    @Test
    void importBooks_SaveFails_RollsBackTransaction()
            throws IOException {

        // Arrange
        Book book = mock(Book.class);

        when(bookReaderService.read(csvPath))
                .thenReturn(List.of(book));

        when(transaction.isActive()).thenReturn(true);

        when(borrowableRepo.save(book, session))
                .thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        assertThrows(
                RuntimeException.class,
                () -> handler.importBooks(csvPath, user)
        );

        verify(bookReaderService).read(csvPath);

        verify(transaction).rollback();
        verify(transaction, never()).commit();
        verify(session).close();
    }
}
