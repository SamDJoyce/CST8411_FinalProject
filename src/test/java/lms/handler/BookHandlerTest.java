
package lms.handler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import lms.dao.BorrowableDAO;
import lms.dao.RecordDAO;
import lms.model.Book;
import lms.model.Borrowable;
import lms.model.Events;
import lms.model.Record;
import lms.model.Role;
import lms.model.User;

public class BookHandlerTest {

    private SessionFactory sessionFactory;
    private Session session;
    private Transaction transaction;

    private BorrowableDAO borrowableRepo;
    private RecordDAO recordRepo;

    private BookHandler bookHandler;

    private Book book;
    private User user;

    @BeforeEach
    void setUp() {

        sessionFactory = mock(SessionFactory.class);
        session = mock(Session.class);
        transaction = mock(Transaction.class);

        borrowableRepo = mock(BorrowableDAO.class);
        recordRepo = mock(RecordDAO.class);

        when(sessionFactory.openSession()).thenReturn(session);
        when(session.beginTransaction()).thenReturn(transaction);

        bookHandler = new BookHandler(
                sessionFactory,
                borrowableRepo,
                recordRepo
        );

        book = createBook();
        user = createUser();
    }

    private Book createBook() {
        return Book.create(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                "Addison-Wesley",
                null,
                2018
        );
    }

    private User createUser() {
        return User.create(
                "Test",
                "User",
                "test@example.com",
                "test-password-hash",
                Role.REGISTERED
        );
    }

    @Test
    void addBook_Success_CreatesInitialRecord() {

        // Arrange
        when(borrowableRepo.save(book, session)).thenReturn(book);

        // Act
        Book result = bookHandler.addBook(book, user);

        // Assert: returned book
        assertNotNull(result);
        assertSame(book, result);

        // Assert: book persistence
        verify(borrowableRepo).save(book, session);

        // Assert: initial audit record
        ArgumentCaptor<Record> recordCaptor =
                ArgumentCaptor.forClass(Record.class);

        verify(recordRepo).save(
                recordCaptor.capture(),
                eq(session)
        );

        Record savedRecord = recordCaptor.getValue();

        assertNotNull(savedRecord);
        assertSame(book, savedRecord.getItem());
        assertSame(user, savedRecord.getUser());
        assertEquals(Events.ITEM_ADDED, savedRecord.getEvent());
        assertNotNull(savedRecord.getTimeStamp());

        // Assert: transaction
        verify(transaction).commit();
        verify(transaction, never()).rollback();
    }

    @Test
    void addBook_NullBook_ThrowsException() {

        // Act and Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> bookHandler.addBook(null, user)
        );

        // No database operations should occur
        verifyNoInteractions(sessionFactory);
        verifyNoInteractions(borrowableRepo);
        verifyNoInteractions(recordRepo);
    }

    @Test
    void addBook_BookSaveFails_RollsBackTransaction() {

        // Arrange
        RuntimeException exception =
                new RuntimeException("Book save failed");

        when(transaction.isActive()).thenReturn(true);

        when(borrowableRepo.save(book, session))
                .thenThrow(exception);

        // Act and Assert
        RuntimeException thrown = assertThrows(
                RuntimeException.class,
                () -> bookHandler.addBook(book, user)
        );

        assertSame(exception, thrown);

        // Assert: rollback
        verify(transaction).rollback();
        verify(transaction, never()).commit();

        // Record should never be created or saved
        verify(recordRepo, never()).save(
                any(Record.class),
                eq(session)
        );
    }

    @Test
    void addBook_RecordSaveFails_RollsBackTransaction() {

        // Arrange
        RuntimeException exception =
                new RuntimeException("Record save failed");

        when(transaction.isActive()).thenReturn(true);

        when(borrowableRepo.save(book, session))
                .thenReturn(book);

        doThrow(exception)
                .when(recordRepo)
                .save(any(Record.class), eq(session));

        // Act and Assert
        RuntimeException thrown = assertThrows(
                RuntimeException.class,
                () -> bookHandler.addBook(book, user)
        );

        assertSame(exception, thrown);

        // Assert: rollback
        verify(borrowableRepo).save(book, session);
        verify(recordRepo).save(any(Record.class), eq(session));

        verify(transaction).rollback();
        verify(transaction, never()).commit();
    }
    

	@Test
	void addBook_NullUser_ThrowsException() {
	
	    assertThrows(
	            IllegalArgumentException.class,
	            () -> bookHandler.addBook(book, null)
	    );
	
	    verifyNoInteractions(sessionFactory);
	    verifyNoInteractions(borrowableRepo);
	    verifyNoInteractions(recordRepo);
	}
	

@Test
void updateBook_Success_CreatesUpdateRecord() {

    // Arrange
    when(borrowableRepo.save(book, session)).thenReturn(book);

    // Act
    Book result = bookHandler.updateBook(book, user);

    // Assert
    assertNotNull(result);
    assertSame(book, result);

    verify(borrowableRepo).save(book, session);

    ArgumentCaptor<Record> recordCaptor =
            ArgumentCaptor.forClass(Record.class);

    verify(recordRepo).save(
            recordCaptor.capture(),
            eq(session)
    );

    Record savedRecord = recordCaptor.getValue();

    assertSame(book, savedRecord.getItem());
    assertSame(user, savedRecord.getUser());
    assertEquals(Events.UPDATED, savedRecord.getEvent());
    assertNotNull(savedRecord.getTimeStamp());

    verify(transaction).commit();
    verify(transaction, never()).rollback();
}

@Test
void updateBook_NullBook_ThrowsException() {

    assertThrows(
            IllegalArgumentException.class,
            () -> bookHandler.updateBook(null, user)
    );

    verifyNoInteractions(sessionFactory);
    verifyNoInteractions(borrowableRepo);
    verifyNoInteractions(recordRepo);
}

@Test
void updateBook_NullUser_ThrowsException() {

    assertThrows(
            IllegalArgumentException.class,
            () -> bookHandler.updateBook(book, null)
    );

    verifyNoInteractions(sessionFactory);
    verifyNoInteractions(borrowableRepo);
    verifyNoInteractions(recordRepo);
}

	@Test
	void updateBook_RecordSaveFails_RollsBackTransaction() {
	
	    // Arrange
	    RuntimeException exception =
	            new RuntimeException("Record save failed");
	
	    when(transaction.isActive()).thenReturn(true);
	    when(borrowableRepo.save(book, session)).thenReturn(book);
	
	    doThrow(exception)
	            .when(recordRepo)
	            .save(any(Record.class), eq(session));
	
	    // Act and Assert
	    RuntimeException thrown = assertThrows(
	            RuntimeException.class,
	            () -> bookHandler.updateBook(book, user)
	    );
	
	    assertSame(exception, thrown);
	
	    verify(borrowableRepo).save(book, session);
	    verify(recordRepo).save(any(Record.class), eq(session));
	
	    verify(transaction).rollback();
	    verify(transaction, never()).commit();
	}


	@Test
	void findBookById_Success() {
	
	    when(borrowableRepo.findById(1L)).thenReturn(book);
	
	    Book result = bookHandler.findBookById(1L);
	
	    assertSame(book, result);
	
	    verify(borrowableRepo).findById(1L);
	}
	
	@Test
	void findBookById_NullId_ThrowsException() {
	
	    assertThrows(
	            IllegalArgumentException.class,
	            () -> bookHandler.findBookById(null)
	    );
	
	    verifyNoInteractions(borrowableRepo);
	}
	
	@Test
	void findBookById_BookNotFound_ThrowsException() {
	
	    when(borrowableRepo.findById(1L)).thenReturn(null);
	
	    assertThrows(
	            IllegalArgumentException.class,
	            () -> bookHandler.findBookById(1L)
	    );
	
	    verify(borrowableRepo).findById(1L);
	}


	@Test
	void findAllBooks_ReturnsBooks() {

	    // Arrange
	    when(borrowableRepo.findAllBooks())
	            .thenReturn(List.of(book));

	    // Act
	    List<Book> result = bookHandler.findAllBooks();

	    // Assert
	    assertEquals(1, result.size());
	    assertSame(book, result.get(0));

	    verify(borrowableRepo).findAllBooks();
	}
	
	@Test
	void findAllBooks_NoBooks_ReturnsEmptyList() {

	    // Arrange
	    when(borrowableRepo.findAllBooks())
	            .thenReturn(List.of());

	    // Act
	    List<Book> result = bookHandler.findAllBooks();

	    // Assert
	    assertNotNull(result);
	    assertTrue(result.isEmpty());

	    verify(borrowableRepo).findAllBooks();
	}

	@Test
	void getBookHistory_Success() {

	    // Arrange
	    Record record = mock(Record.class);
	    List<Record> history = List.of(record);

	    when(recordRepo.getItemRecords(1L)).thenReturn(history);

	    // Act
	    List<Record> result = bookHandler.getBookHistory(1L);

	    // Assert
	    assertEquals(1, result.size());
	    assertSame(record, result.get(0));

	    verify(recordRepo).getItemRecords(1L);
	}
	
	@Test
	void getBookHistory_NullId_ThrowsException() {
	
	    assertThrows(
	            IllegalArgumentException.class,
	            () -> bookHandler.getBookHistory(null)
	    );
	
	    verifyNoInteractions(borrowableRepo);
	    verifyNoInteractions(recordRepo);
	}


	@Test
	void removeBook_Success_CreatesRemovalRecord() {
	
	    // Arrange
	    when(borrowableRepo.findById(1L, session)).thenReturn(book);
	
	    when(recordRepo.save(any(Record.class), eq(session)))
	            .thenAnswer(invocation -> invocation.getArgument(0));
	
	    // Act
	    Record result = bookHandler.removeBook(1L, user);
	
	    // Assert
	    assertNotNull(result);
	    assertSame(book, result.getItem());
	    assertSame(user, result.getUser());
	    assertEquals(Events.ITEM_REMOVED, result.getEvent());
	
	    assertFalse(book.isActive());
	    verify(borrowableRepo).save(book, session);
	    verify(recordRepo).save(any(Record.class), eq(session));
	
	    verify(transaction).commit();
	    verify(transaction, never()).rollback();
	}

	@Test
	void removeBook_NullId_ThrowsException() {
	
	    assertThrows(
	            IllegalArgumentException.class,
	            () -> bookHandler.removeBook(null, user)
	    );
	
	    verifyNoInteractions(sessionFactory);
	    verifyNoInteractions(borrowableRepo);
	    verifyNoInteractions(recordRepo);
	}
	
	@Test
	void removeBook_NullUser_ThrowsException() {
	
	    assertThrows(
	            IllegalArgumentException.class,
	            () -> bookHandler.removeBook(1L, null)
	    );
	
	    verifyNoInteractions(sessionFactory);
	    verifyNoInteractions(borrowableRepo);
	    verifyNoInteractions(recordRepo);
	}
	
	@Test
	void removeBook_BookNotFound_RollsBackTransaction() {
	
	    // Arrange
	    when(borrowableRepo.findById(1L, session)).thenReturn(null);
	    when(transaction.isActive()).thenReturn(true);
	
	    // Act and Assert
	    assertThrows(
	            IllegalArgumentException.class,
	            () -> bookHandler.removeBook(1L, user)
	    );
	
	    verify(transaction).rollback();
	    verify(transaction, never()).commit();
	
	    verify(borrowableRepo, never()).save(any(), eq(session));
	    verifyNoInteractions(recordRepo);
	}


@Test
void markBookDamages_Success_CreatesDamageRecord() {

    // Arrange
    when(borrowableRepo.findById(1L, session)).thenReturn(book);

    when(recordRepo.save(any(Record.class), eq(session)))
            .thenAnswer(invocation -> invocation.getArgument(0));

    // Act
    Record result = bookHandler.markBookDamaged(1L, user);

    // Assert
    assertNotNull(result);
    assertSame(book, result.getItem());
    assertSame(user, result.getUser());
    assertEquals(Events.DAMAGED, result.getEvent());

    // Damage should not deactivate the book.
    assertTrue(book.isActive());

    verify(recordRepo).save(any(Record.class), eq(session));

    verify(transaction).commit();
    verify(transaction, never()).rollback();
}

@Test
void markBookDamages_NullId_ThrowsException() {

    assertThrows(
            IllegalArgumentException.class,
            () -> bookHandler.markBookDamaged(null, user)
    );

    verifyNoInteractions(sessionFactory);
    verifyNoInteractions(borrowableRepo);
    verifyNoInteractions(recordRepo);
}

	@Test
	void markBookDamages_NullUser_ThrowsException() {
	
	    assertThrows(
	            IllegalArgumentException.class,
	            () -> bookHandler.markBookDamaged(1L, null)
	    );
	
	    verifyNoInteractions(sessionFactory);
	    verifyNoInteractions(borrowableRepo);
	    verifyNoInteractions(recordRepo);
	}
	
	@Test
	void markBookDamages_BookNotFound_RollsBackTransaction() {
	
	    // Arrange
	    when(borrowableRepo.findById(1L, session)).thenReturn(null);
	    when(transaction.isActive()).thenReturn(true);
	
	    // Act and Assert
	    assertThrows(
	            IllegalArgumentException.class,
	            () -> bookHandler.markBookDamaged(1L, user)
	    );
	
	    verify(transaction).rollback();
	    verify(transaction, never()).commit();
	
	    verifyNoInteractions(recordRepo);
	}
	
	@Test
	void removeBook_RecordSaveFails_RollsBackTransaction() {
	
	    // Arrange
	    RuntimeException exception =
	            new RuntimeException("Record save failed");
	
	    when(transaction.isActive()).thenReturn(true);
	    when(borrowableRepo.findById(1L, session)).thenReturn(book);
	
	    doThrow(exception)
	            .when(recordRepo)
	            .save(any(Record.class), eq(session));
	
	    // Act and Assert
	    RuntimeException thrown = assertThrows(
	            RuntimeException.class,
	            () -> bookHandler.removeBook(1L, user)
	    );
	
	    assertSame(exception, thrown);
	
	    verify(borrowableRepo).save(book, session);
	    verify(recordRepo).save(any(Record.class), eq(session));
	
	    verify(transaction).rollback();
	    verify(transaction, never()).commit();
	}
	
	@Test
	void markBookDamages_RecordSaveFails_RollsBackTransaction() {
	
	    // Arrange
	    RuntimeException exception =
	            new RuntimeException("Record save failed");
	
	    when(transaction.isActive()).thenReturn(true);
	    when(borrowableRepo.findById(1L, session)).thenReturn(book);
	
	    doThrow(exception)
	            .when(recordRepo)
	            .save(any(Record.class), eq(session));
	
	    // Act and Assert
	    RuntimeException thrown = assertThrows(
	            RuntimeException.class,
	            () -> bookHandler.markBookDamaged(1L, user)
	    );
	
	    assertSame(exception, thrown);
	
	    verify(recordRepo).save(any(Record.class), eq(session));
	
	    verify(transaction).rollback();
	    verify(transaction, never()).commit();
	}

	@Test
	void markBookLost_Success_CreatesLostAndRemovedRecords() {

	    // Arrange
	    when(borrowableRepo.findById(1L, session)).thenReturn(book);

	    when(borrowableRepo.save(book, session)).thenReturn(book);

	    when(recordRepo.save(any(Record.class), eq(session)))
	            .thenAnswer(invocation -> invocation.getArgument(0));

	    // Act
	    Record result = bookHandler.markBookLost(1L, user);

	    // Assert: returned LOST record
	    assertNotNull(result);
	    assertSame(book, result.getItem());
	    assertSame(user, result.getUser());
	    assertEquals(Events.LOST, result.getEvent());

	    // Assert: book is inactive
	    assertFalse(book.isActive());

	    // Assert: both audit records were saved
	    ArgumentCaptor<Record> recordCaptor =
	            ArgumentCaptor.forClass(Record.class);

	    verify(recordRepo, times(2))
	            .save(recordCaptor.capture(), eq(session));

	    List<Record> savedRecords = recordCaptor.getAllValues();

	    assertEquals(Events.LOST, savedRecords.get(0).getEvent());
	    assertEquals(Events.ITEM_REMOVED, savedRecords.get(1).getEvent());

	    assertSame(result, savedRecords.get(0));

	    // Assert: persistence and transaction
	    verify(borrowableRepo).save(book, session);

	    verify(transaction).commit();
	    verify(transaction, never()).rollback();
	}

	@Test
	void markBookLost_NullId_ThrowsException() {

	    assertThrows(
	            IllegalArgumentException.class,
	            () -> bookHandler.markBookLost(null, user)
	    );

	    verifyNoInteractions(sessionFactory);
	    verifyNoInteractions(borrowableRepo);
	    verifyNoInteractions(recordRepo);
	}

	@Test
	void markBookLost_NullUser_ThrowsException() {

	    assertThrows(
	            IllegalArgumentException.class,
	            () -> bookHandler.markBookLost(1L, null)
	    );

	    verifyNoInteractions(sessionFactory);
	    verifyNoInteractions(borrowableRepo);
	    verifyNoInteractions(recordRepo);
	}

	@Test
	void markBookLost_BookNotFound_RollsBackTransaction() {

	    // Arrange
	    when(borrowableRepo.findById(1L, session)).thenReturn(null);
	    when(transaction.isActive()).thenReturn(true);

	    // Act and Assert
	    assertThrows(
	            IllegalArgumentException.class,
	            () -> bookHandler.markBookLost(1L, user)
	    );

	    verify(transaction).rollback();
	    verify(transaction, never()).commit();

	    verify(borrowableRepo, never()).save(any(), eq(session));
	    verifyNoInteractions(recordRepo);
	}

	@Test
	void markBookLost_ItemIsNotBook_RollsBackTransaction() {

	    // Arrange
	    Borrowable item = mock(Borrowable.class);

	    when(borrowableRepo.findById(1L, session)).thenReturn(item);
	    when(transaction.isActive()).thenReturn(true);

	    // Act and Assert
	    assertThrows(
	            IllegalArgumentException.class,
	            () -> bookHandler.markBookLost(1L, user)
	    );

	    verify(transaction).rollback();
	    verify(transaction, never()).commit();

	    verify(borrowableRepo, never()).save(any(), eq(session));
	    verifyNoInteractions(recordRepo);
	}

	@Test
	void markBookLost_BookSaveFails_RollsBackTransaction() {

	    // Arrange
	    RuntimeException exception =
	            new RuntimeException("Book save failed");

	    when(transaction.isActive()).thenReturn(true);
	    when(borrowableRepo.findById(1L, session)).thenReturn(book);

	    when(borrowableRepo.save(book, session))
	            .thenThrow(exception);

	    // Act and Assert
	    RuntimeException thrown = assertThrows(
	            RuntimeException.class,
	            () -> bookHandler.markBookLost(1L, user)
	    );

	    assertSame(exception, thrown);

	    verify(borrowableRepo).save(book, session);

	    verify(transaction).rollback();
	    verify(transaction, never()).commit();

	    verifyNoInteractions(recordRepo);
	}

	@Test
	void markBookLost_LostRecordSaveFails_RollsBackTransaction() {

	    // Arrange
	    RuntimeException exception =
	            new RuntimeException("Lost record save failed");

	    when(transaction.isActive()).thenReturn(true);
	    when(borrowableRepo.findById(1L, session)).thenReturn(book);
	    when(borrowableRepo.save(book, session)).thenReturn(book);

	    doThrow(exception)
	            .when(recordRepo)
	            .save(any(Record.class), eq(session));

	    // Act and Assert
	    RuntimeException thrown = assertThrows(
	            RuntimeException.class,
	            () -> bookHandler.markBookLost(1L, user)
	    );

	    assertSame(exception, thrown);

	    verify(borrowableRepo).save(book, session);
	    verify(recordRepo).save(any(Record.class), eq(session));

	    verify(transaction).rollback();
	    verify(transaction, never()).commit();
	}

	@Test
	void markBookLost_RemovedRecordSaveFails_RollsBackTransaction() {

	    // Arrange
	    RuntimeException exception =
	            new RuntimeException("Removed record save failed");

	    when(transaction.isActive()).thenReturn(true);
	    when(borrowableRepo.findById(1L, session)).thenReturn(book);
	    when(borrowableRepo.save(book, session)).thenReturn(book);

	    when(recordRepo.save(any(Record.class), eq(session)))
	            .thenAnswer(invocation -> {
	                Record record = invocation.getArgument(0);

	                if (record.getEvent() == Events.LOST) {
	                    return record;
	                }

	                throw exception;
	            });

	    // Act and Assert
	    RuntimeException thrown = assertThrows(
	            RuntimeException.class,
	            () -> bookHandler.markBookLost(1L, user)
	    );

	    assertSame(exception, thrown);

	    verify(borrowableRepo).save(book, session);

	    verify(recordRepo, times(2))
	            .save(any(Record.class), eq(session));

	    verify(transaction).rollback();
	    verify(transaction, never()).commit();
	}
	
}
