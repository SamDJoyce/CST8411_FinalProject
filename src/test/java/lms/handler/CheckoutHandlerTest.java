
package lms.handler;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;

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

class CheckoutHandlerTest {

    private SessionFactory sessionFactory;
    private Session session;
    private Transaction transaction;

    private BorrowableDAO borrowableRepository;
    private RecordDAO recordRepository;

    private User user;
    
    private CheckoutHandler checkoutHandler;

    @BeforeEach
    void setUp() {
        sessionFactory = mock(SessionFactory.class);
        
        session = mock(Session.class);
        transaction = mock(Transaction.class);

        borrowableRepository = mock(BorrowableDAO.class);
        recordRepository = mock(RecordDAO.class);

        user = mock(User.class);
        
        checkoutHandler = new CheckoutHandler(
            sessionFactory,
            borrowableRepository,
            recordRepository
        );
    }

    private Book createBook() {
        Book book = Book.create(
            "9780134685991",
            "Effective Java",
            "Joshua Bloch",
            "Addison-Wesley",
            null,
            2018
        );

        book.setActive(true);
        book.setCheckedIn(true);

        return book;
    }

    // --------------------------------
    // Successful checkout
    // --------------------------------

    @Test
    void checkOut_Success() {
        // Arrange
        Book book = createBook();
        User user = mock(User.class);

        when(sessionFactory.openSession()).thenReturn(session);
        when(session.beginTransaction()).thenReturn(transaction);
        when(borrowableRepository.findById(1L, session))
            .thenReturn(book);
        when(borrowableRepository.save(book, session))
            .thenReturn(book);

        when(recordRepository.save(any(Record.class), eq(session)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Record result = checkoutHandler.checkOut(1L, user);

        // Assert
        assertNotNull(result);

        assertAll(
            () -> assertFalse(book.isCheckedIn()),
            () -> assertSame(book, result.getItem()),
            () -> assertSame(user, result.getUser()),
            () -> assertEquals(Events.CHECKED_OUT, result.getEvent()),
            () -> assertNotNull(result.getTimeStamp()),
            () -> assertNotNull(result.getDueDate()),
            () -> assertEquals(
                result.getTimeStamp().plusWeeks(2),
                result.getDueDate()
            )
        );

        verify(borrowableRepository).save(book, session);
        verify(recordRepository).save(result, session);
        verify(transaction).commit();
        verify(transaction, never()).rollback();
    }

    // --------------------------------
    // Invalid arguments
    // --------------------------------

    @Test
    void checkOut_NullItemId_ThrowsException() {
        // Act and Assert
        assertThrows(
            IllegalArgumentException.class,
            () -> checkoutHandler.checkOut(null, user)
        );

        verifyNoInteractions(sessionFactory);
        verifyNoInteractions(borrowableRepository);
        verifyNoInteractions(recordRepository);
    }

    @Test
    void checkOut_NullUser_ThrowsException() {
        // Act and Assert
        assertThrows(
            IllegalArgumentException.class,
            () -> checkoutHandler.checkOut(1L, null)
        );

        verifyNoInteractions(sessionFactory);
        verifyNoInteractions(borrowableRepository);
        verifyNoInteractions(recordRepository);
    }

    // --------------------------------
    // Item validation
    // --------------------------------

    @Test
    void checkOut_ItemNotFound_ThrowsException() {
        // Arrange
        when(sessionFactory.openSession()).thenReturn(session);
        when(session.beginTransaction()).thenReturn(transaction);
        when(transaction.isActive()).thenReturn(true);
        when(borrowableRepository.findById(1L, session))
            .thenReturn(null);

        // Act and Assert
        assertThrows(
            IllegalArgumentException.class,
            () -> checkoutHandler.checkOut(1L, user)
        );

        verify(transaction).rollback();
        verify(transaction, never()).commit();
        verifyNoInteractions(recordRepository);
    }

    @Test
    void checkOut_InactiveItem_ThrowsException() {
        // Arrange
        Book book = createBook();
        book.setActive(false);

        when(sessionFactory.openSession()).thenReturn(session);
        when(session.beginTransaction()).thenReturn(transaction);
        when(transaction.isActive()).thenReturn(true);
        when(borrowableRepository.findById(1L, session))
            .thenReturn(book);

        // Act and Assert
        assertThrows(
            IllegalStateException.class,
            () -> checkoutHandler.checkOut(1L, user)
        );

        verify(transaction).rollback();
        verify(transaction, never()).commit();
        verifyNoInteractions(recordRepository);
    }

    @Test
    void checkOut_AlreadyCheckedOut_ThrowsException() {
        // Arrange
        Book book = createBook();
        book.setCheckedIn(false);

        when(sessionFactory.openSession()).thenReturn(session);
        when(session.beginTransaction()).thenReturn(transaction);
        when(transaction.isActive()).thenReturn(true);
        when(borrowableRepository.findById(1L, session))
            .thenReturn(book);

        // Act and Assert
        assertThrows(
            IllegalStateException.class,
            () -> checkoutHandler.checkOut(1L, user)
        );

        verify(transaction).rollback();
        verify(transaction, never()).commit();
        verifyNoInteractions(recordRepository);
    }

    // --------------------------------
    // Transaction failure
    // --------------------------------

    @Test
    void checkOut_RecordSaveFails_RollsBackTransaction() {
        // Arrange
        Book book = createBook();

        when(sessionFactory.openSession()).thenReturn(session);
        when(session.beginTransaction()).thenReturn(transaction);
        when(transaction.isActive()).thenReturn(true);

        when(borrowableRepository.findById(1L, session))
            .thenReturn(book);

        when(borrowableRepository.save(book, session))
            .thenReturn(book);

        when(recordRepository.save(any(Record.class), eq(session)))
            .thenThrow(new RuntimeException("Database failure"));

        // Act and Assert
        assertThrows(
            RuntimeException.class,
            () -> checkoutHandler.checkOut(1L, user)
        );

        verify(transaction).rollback();
        verify(transaction, never()).commit();
    }
    
    @Test
    void checkIn_Success() {
        Book book = createBook();
        book.setId(1L);
        book.setCheckedIn(false);

        when(sessionFactory.openSession()).thenReturn(session);
        when(session.beginTransaction()).thenReturn(transaction);
        when(borrowableRepository.findById(1L, session)).thenReturn(book);

        when(borrowableRepository.save(book, session)).thenReturn(book);

        when(recordRepository.save(any(Record.class), eq(session)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Record result = checkoutHandler.checkIn(1L, user);

        assertNotNull(result);
        assertEquals(Events.RETURNED, result.getEvent());
        assertEquals(user, result.getUser());
        assertEquals(book, result.getItem());
        assertNotNull(result.getTimeStamp());

        assertTrue(book.isCheckedIn());

        verify(borrowableRepository).save(book, session);
        verify(recordRepository).save(any(Record.class), eq(session));
        verify(transaction).commit();
        verify(transaction, never()).rollback();
    }
    
    @Test
    void checkIn_NullItemId_ThrowsException() {

        assertThrows(
                IllegalArgumentException.class,
                () -> checkoutHandler.checkIn(null, user)
        );

        verifyNoInteractions(sessionFactory);
    }
    
    @Test
    void checkIn_NullUser_ThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> checkoutHandler.checkIn(1L, null)
        );

        verifyNoInteractions(sessionFactory);
    }
    @Test
    void checkIn_ItemNotFound_RollsBackTransaction() {
        when(sessionFactory.openSession()).thenReturn(session);
        when(session.beginTransaction()).thenReturn(transaction);
        when(transaction.isActive()).thenReturn(true);
        when(borrowableRepository.findById(1L, session)).thenReturn(null);
        
        assertThrows(
                IllegalArgumentException.class,
                () -> checkoutHandler.checkIn(1L, user)
        );

        verify(transaction).rollback();
        verify(transaction, never()).commit();
        verifyNoInteractions(recordRepository);
    }
    
    @Test
    void checkIn_AlreadyCheckedIn_RollsBackTransaction() {
        Book book = createBook();
        book.setId(1L);
        book.setCheckedIn(true);

        when(sessionFactory.openSession()).thenReturn(session);
        when(session.beginTransaction()).thenReturn(transaction);
        when(borrowableRepository.findById(1L, session)).thenReturn(book);
        when(transaction.isActive()).thenReturn(true);
        
        assertThrows(
                IllegalStateException.class,
                () -> checkoutHandler.checkIn(1L, user)
        );

        verify(transaction).rollback();
        verify(transaction, never()).commit();
        verifyNoInteractions(recordRepository);
    }
    
    @Test
    void checkIn_InactiveItem_RollsBackTransaction() {
        Book book = createBook();
        book.setId(1L);
        book.setCheckedIn(false);
        book.setActive(false);

        when(sessionFactory.openSession()).thenReturn(session);
        when(session.beginTransaction()).thenReturn(transaction);
        when(borrowableRepository.findById(1L, session)).thenReturn(book);
        when(transaction.isActive()).thenReturn(true);

        assertThrows(
                IllegalStateException.class,
                () -> checkoutHandler.checkIn(1L, user)
        );

        verify(transaction).rollback();
        verify(transaction, never()).commit();
        verifyNoInteractions(recordRepository);
    }
    
    @Test
    void checkIn_RecordSaveFails_RollsBackTransaction() {
        Book book = createBook();
        book.setId(1L);
        book.setCheckedIn(false);

        when(sessionFactory.openSession()).thenReturn(session);
        when(session.beginTransaction()).thenReturn(transaction);
        when(borrowableRepository.findById(1L, session)).thenReturn(book);
        when(transaction.isActive()).thenReturn(true);
        when(recordRepository.save(any(Record.class), eq(session)))
                .thenThrow(new RuntimeException("Database error"));

        assertThrows(
                RuntimeException.class,
                () -> checkoutHandler.checkIn(1L, user)
        );

        verify(borrowableRepository).save(book, session);
        verify(transaction).rollback();
        verify(transaction, never()).commit();
    }
    
    @Test
    void renew_Success() {
        Book book = createBook();
        book.setId(1L);
        book.setCheckedIn(false);

        LocalDateTime originalDueDate =
                LocalDateTime.of(2026, 12, 18, 0, 0);

        book.setDueDate(originalDueDate);

        when(sessionFactory.openSession()).thenReturn(session);
        when(session.beginTransaction()).thenReturn(transaction);
        when(borrowableRepository.findById(1L, session))
                .thenReturn(book);

        when(borrowableRepository.save(book, session))
                .thenReturn(book);

        when(recordRepository.save(any(Record.class), eq(session)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Record result = checkoutHandler.renew(1L, user);

        LocalDateTime expectedDueDate = originalDueDate.plusWeeks(2);

        assertNotNull(result);
        assertEquals(Events.RENEWED, result.getEvent());
        assertEquals(book, result.getItem());
        assertEquals(user, result.getUser());

        assertEquals(expectedDueDate, result.getDueDate());
        assertEquals(expectedDueDate, book.getDueDate());

        assertFalse(book.isCheckedIn());

        verify(borrowableRepository).save(book, session);
        verify(recordRepository).save(any(Record.class), eq(session));

        verify(transaction).commit();
        verify(transaction, never()).rollback();
    }
    
    @Test
    void checkOut_BorrowableSaveFails_RollsBackTransaction() {
        Book book = createBook();
        book.setId(1L);

        when(sessionFactory.openSession()).thenReturn(session);
        when(session.beginTransaction()).thenReturn(transaction);
        when(transaction.isActive()).thenReturn(true);

        when(borrowableRepository.findById(1L, session))
                .thenReturn(book);

        when(borrowableRepository.save(book, session))
                .thenThrow(new RuntimeException("Database error"));

        assertThrows(
                RuntimeException.class,
                () -> checkoutHandler.checkOut(1L, user)
        );

        verify(borrowableRepository).save(book, session);
        verifyNoInteractions(recordRepository);

        verify(transaction).rollback();
        verify(transaction, never()).commit();
    }
    
    @Test
    void checkIn_BorrowableSaveFails_RollsBackTransaction() {
        Book book = createBook();
        book.setId(1L);
        book.setCheckedIn(false);
        book.setDueDate(LocalDateTime.of(2026, 12, 18, 0, 0));

        when(sessionFactory.openSession()).thenReturn(session);
        when(session.beginTransaction()).thenReturn(transaction);
        when(transaction.isActive()).thenReturn(true);

        when(borrowableRepository.findById(1L, session))
                .thenReturn(book);

        when(borrowableRepository.save(book, session))
                .thenThrow(new RuntimeException("Database error"));

        assertThrows(
                RuntimeException.class,
                () -> checkoutHandler.checkIn(1L, user)
        );

        verify(borrowableRepository).save(book, session);
        verifyNoInteractions(recordRepository);

        verify(transaction).rollback();
        verify(transaction, never()).commit();
    }
    
    @Test
    void renew_NullItemId_ThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> checkoutHandler.renew(null, user)
        );

        verifyNoInteractions(sessionFactory);
        verifyNoInteractions(borrowableRepository);
        verifyNoInteractions(recordRepository);
    }
    
    @Test
    void renew_NullUser_ThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> checkoutHandler.renew(1L, null)
        );

        verifyNoInteractions(sessionFactory);
        verifyNoInteractions(borrowableRepository);
        verifyNoInteractions(recordRepository);
    }
    
    @Test
    void renew_ItemNotFound_RollsBackTransaction() {
        when(sessionFactory.openSession()).thenReturn(session);
        when(session.beginTransaction()).thenReturn(transaction);
        when(transaction.isActive()).thenReturn(true);
        when(borrowableRepository.findById(1L, session)).thenReturn(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> checkoutHandler.renew(1L, user)
        );

        verify(transaction).rollback();
        verify(transaction, never()).commit();
        verifyNoInteractions(recordRepository);
    }
    
    @Test
    void renew_InactiveItem_RollsBackTransaction() {
        Book book = createBook();
        book.setId(1L);
        book.setCheckedIn(false);
        book.setActive(false);
        book.setDueDate(LocalDateTime.of(2026, 12, 18, 0, 0));

        when(sessionFactory.openSession()).thenReturn(session);
        when(session.beginTransaction()).thenReturn(transaction);
        when(transaction.isActive()).thenReturn(true);
        when(borrowableRepository.findById(1L, session)).thenReturn(book);

        assertThrows(
                IllegalStateException.class,
                () -> checkoutHandler.renew(1L, user)
        );

        verify(transaction).rollback();
        verify(transaction, never()).commit();
        verifyNoInteractions(recordRepository);
    }
    
    @Test
    void renew_AlreadyCheckedIn_RollsBackTransaction() {
        Book book = createBook();
        book.setId(1L);
        book.setCheckedIn(true);
        book.setDueDate(LocalDateTime.of(2026, 12, 18, 0, 0));

        when(sessionFactory.openSession()).thenReturn(session);
        when(session.beginTransaction()).thenReturn(transaction);
        when(transaction.isActive()).thenReturn(true);
        when(borrowableRepository.findById(1L, session)).thenReturn(book);

        assertThrows(
                IllegalStateException.class,
                () -> checkoutHandler.renew(1L, user)
        );

        verify(transaction).rollback();
        verify(transaction, never()).commit();
        verifyNoInteractions(recordRepository);
    }
    
    @Test
    void renew_MissingDueDate_RollsBackTransaction() {
        Book book = createBook();
        book.setId(1L);
        book.setCheckedIn(false);
        book.setDueDate(null);

        when(sessionFactory.openSession()).thenReturn(session);
        when(session.beginTransaction()).thenReturn(transaction);
        when(transaction.isActive()).thenReturn(true);
        when(borrowableRepository.findById(1L, session)).thenReturn(book);

        assertThrows(
                IllegalStateException.class,
                () -> checkoutHandler.renew(1L, user)
        );

        verify(transaction).rollback();
        verify(transaction, never()).commit();
        verifyNoInteractions(recordRepository);
    }
    
    @Test
    void renew_RecordSaveFails_RollsBackTransaction() {
        Book book = createBook();
        book.setId(1L);
        book.setCheckedIn(false);
        book.setDueDate(LocalDateTime.of(2026, 12, 18, 0, 0));

        when(sessionFactory.openSession()).thenReturn(session);
        when(session.beginTransaction()).thenReturn(transaction);
        when(transaction.isActive()).thenReturn(true);
        when(borrowableRepository.findById(1L, session)).thenReturn(book);
        when(borrowableRepository.save(book, session)).thenReturn(book);

        when(recordRepository.save(any(Record.class), eq(session)))
                .thenThrow(new RuntimeException("Database error"));

        assertThrows(
                RuntimeException.class,
                () -> checkoutHandler.renew(1L, user)
        );

        verify(borrowableRepository).save(book, session);
        verify(recordRepository).save(any(Record.class), eq(session));

        verify(transaction).rollback();
        verify(transaction, never()).commit();
    }
    
    @Test
    void renew_ConsecutiveRenewals_ExtendsExistingDueDate() {
        Book book = createBook();
        book.setId(1L);
        book.setCheckedIn(false);

        LocalDateTime originalDueDate =
                LocalDateTime.of(2026, 12, 18, 0, 0);

        book.setDueDate(originalDueDate);

        Session secondSession = mock(Session.class);
        Transaction secondTransaction = mock(Transaction.class);

        when(sessionFactory.openSession())
                .thenReturn(session, secondSession);

        when(session.beginTransaction())
                .thenReturn(transaction);

        when(secondSession.beginTransaction())
                .thenReturn(secondTransaction);

        when(borrowableRepository.findById(1L, session))
                .thenReturn(book);

        when(borrowableRepository.findById(1L, secondSession))
                .thenReturn(book);

        when(borrowableRepository.save(book, session))
                .thenReturn(book);

        when(borrowableRepository.save(book, secondSession))
                .thenReturn(book);

        when(recordRepository.save(any(Record.class), eq(session)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(recordRepository.save(any(Record.class), eq(secondSession)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Record firstRenewal = checkoutHandler.renew(1L, user);

        Record secondRenewal = checkoutHandler.renew(1L, user);

        assertEquals(
                originalDueDate.plusWeeks(2),
                firstRenewal.getDueDate()
        );

        assertEquals(
                originalDueDate.plusWeeks(4),
                secondRenewal.getDueDate()
        );

        assertEquals(
                originalDueDate.plusWeeks(4),
                book.getDueDate()
        );

        verify(transaction).commit();
        verify(secondTransaction).commit();
    }
}
