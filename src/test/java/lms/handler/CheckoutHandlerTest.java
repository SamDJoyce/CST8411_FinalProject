
package lms.handler;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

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

    private CheckoutHandler checkoutHandler;

    @BeforeEach
    void setUp() {
        sessionFactory = mock(SessionFactory.class);
        session = mock(Session.class);
        transaction = mock(Transaction.class);

        borrowableRepository = mock(BorrowableDAO.class);
        recordRepository = mock(RecordDAO.class);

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
            () -> checkoutHandler.checkOut(null, mock(User.class))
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
            () -> checkoutHandler.checkOut(1L, mock(User.class))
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
            () -> checkoutHandler.checkOut(1L, mock(User.class))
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
            () -> checkoutHandler.checkOut(1L, mock(User.class))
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
        User user = mock(User.class);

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
}
