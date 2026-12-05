
package lms.handler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import lms.dao.BorrowableDAO;
import lms.dao.RecordDAO;
import lms.model.Book;
import lms.model.Borrowable;
import lms.model.Events;
import lms.model.Record;
import lms.model.Role;
import lms.model.User;

public class CheckoutHandlerIntegrationTest {

    private static SessionFactory sessionFactory;

    private BorrowableDAO borrowableRepository;
    private RecordDAO recordRepository;
    private CheckoutHandler checkoutHandler;

    private User user;
    private Book book;

    @BeforeAll
    static void createSessionFactory() {
        Configuration configuration = new Configuration();

        configuration.addAnnotatedClass(Borrowable.class);
        configuration.addAnnotatedClass(Book.class);
        configuration.addAnnotatedClass(Record.class);
        configuration.addAnnotatedClass(User.class);

        configuration.setProperty(
                "hibernate.connection.driver_class",
                "org.h2.Driver"
        );

        configuration.setProperty(
                "hibernate.connection.url",
                "jdbc:h2:mem:checkout_test;DB_CLOSE_DELAY=-1"
        );

        configuration.setProperty(
                "hibernate.connection.username",
                "sa"
        );

        configuration.setProperty(
                "hibernate.connection.password",
                ""
        );

        configuration.setProperty(
                "hibernate.dialect",
                "org.hibernate.dialect.H2Dialect"
        );

        configuration.setProperty(
                "hibernate.hbm2ddl.auto",
                "create-drop"
        );

        configuration.setProperty(
                "hibernate.show_sql",
                "false"
        );

        sessionFactory = configuration.buildSessionFactory();
    }

    @AfterAll
    static void closeSessionFactory() {
        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }

    @BeforeEach
    void setUp() {
        borrowableRepository = new BorrowableDAO(sessionFactory);
        recordRepository = new RecordDAO(sessionFactory);

        checkoutHandler = new CheckoutHandler(
                sessionFactory,
                borrowableRepository,
                recordRepository
        );

        clearDatabase();

        user = User.create(
                "Integration",
                "Tester",
                "integration@example.com",
                "test-password-hash",
                Role.REGISTERED
        );

        book = Book.create(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                "Addison-Wesley",
                null,
                2018
        );

        book.setActive(true);
        book.setCheckedIn(true);

        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();

            session.persist(user);
            session.persist(book);

            transaction.commit();
        }
    }

    private void clearDatabase() {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();

            session.createQuery("DELETE FROM Record").executeUpdate();
            session.createQuery("DELETE FROM Borrowable").executeUpdate();
            session.createQuery("DELETE FROM User").executeUpdate();

            transaction.commit();
        }
    }

    /*
     * Compares due dates by calendar date only.
     * The database may store LocalDateTime at a lower precision
     * than Java, but that precision is irrelevant to a due date.
     */
    private void assertSameDueDate(
            LocalDate expected,
            LocalDateTime actual) {

        assertNotNull(actual);
        assertEquals(expected, actual.toLocalDate());
    }

    @Test
    void checkOut_PersistsBookAndRecord() {

        // Act
        Record checkoutRecord = checkoutHandler.checkOut(
                book.getId(),
                user
        );

        // Assert: reload the book in a new session
        try (Session session = sessionFactory.openSession()) {
            Book savedBook = session.get(Book.class, book.getId());

            assertNotNull(savedBook);

            assertFalse(savedBook.isCheckedIn());
            assertNotNull(savedBook.getDueDate());

            assertSameDueDate(
                    checkoutRecord.getDueDate().toLocalDate(),
                    savedBook.getDueDate()
            );
        }

        // Assert: reload the Record from the database
        try (Session session = sessionFactory.openSession()) {
            List<Record> records = session.createQuery(
                    "FROM Record r WHERE r.item.id = :itemId",
                    Record.class
            )
            .setParameter("itemId", book.getId())
            .getResultList();

            assertEquals(1, records.size());

            Record savedRecord = records.get(0);

            assertEquals(Events.CHECKED_OUT, savedRecord.getEvent());
            assertNotNull(savedRecord.getTimeStamp());
            assertNotNull(savedRecord.getDueDate());

            assertSameDueDate(
                    checkoutRecord.getDueDate().toLocalDate(),
                    savedRecord.getDueDate()
            );

            assertEquals(book.getId(), savedRecord.getItem().getId());
            assertEquals(user.getUserId(), savedRecord.getUser().getUserId());
        }
    }

    @Test
    void checkIn_PersistsReturnedStateAndRecord() {

        // Arrange: check out the book first
        checkoutHandler.checkOut(book.getId(), user);

        // Act
        Record returnRecord = checkoutHandler.checkIn(
                book.getId(),
                user
        );

        // Assert: reload the book
        try (Session session = sessionFactory.openSession()) {
            Book savedBook = session.get(Book.class, book.getId());

            assertNotNull(savedBook);
            assertTrue(savedBook.isCheckedIn());
            assertNull(savedBook.getDueDate());
        }

        // Assert: verify the event history
        try (Session session = sessionFactory.openSession()) {
            List<Record> records = session.createQuery(
                    "FROM Record r WHERE r.item.id = :itemId ORDER BY r.timeStamp ASC",
                    Record.class
            )
            .setParameter("itemId", book.getId())
            .getResultList();

            assertEquals(2, records.size());

            assertEquals(
                    Events.CHECKED_OUT,
                    records.get(0).getEvent()
            );

            assertEquals(
                    Events.RETURNED,
                    records.get(1).getEvent()
            );

            assertNull(records.get(1).getDueDate());

            assertEquals(
                    returnRecord.getRecordId(),
                    records.get(1).getRecordId()
            );
        }
    }

    @Test
    void renew_ConsecutiveRenewals_PersistCumulativeDueDate() {

        // Arrange: check out the book
        Record checkoutRecord = checkoutHandler.checkOut(
                book.getId(),
                user
        );

        LocalDate originalDueDate =
                checkoutRecord.getDueDate().toLocalDate();

        // Act: renew twice
        Record firstRenewal = checkoutHandler.renew(
                book.getId(),
                user
        );

        Record secondRenewal = checkoutHandler.renew(
                book.getId(),
                user
        );

        LocalDate expectedFirstDueDate =
                originalDueDate.plusWeeks(2);

        LocalDate expectedSecondDueDate =
                originalDueDate.plusWeeks(4);

        // Assert: verify renewal calculations
        assertSameDueDate(
                expectedFirstDueDate,
                firstRenewal.getDueDate()
        );

        assertSameDueDate(
                expectedSecondDueDate,
                secondRenewal.getDueDate()
        );

        // Assert: reload the book from the database
        try (Session session = sessionFactory.openSession()) {
            Book savedBook = session.get(Book.class, book.getId());

            assertNotNull(savedBook);
            assertFalse(savedBook.isCheckedIn());

            assertSameDueDate(
                    expectedSecondDueDate,
                    savedBook.getDueDate()
            );
        }

        // Assert: verify all three records were persisted
        try (Session session = sessionFactory.openSession()) {
            List<Record> records = session.createQuery(
                    "FROM Record r WHERE r.item.id = :itemId ORDER BY r.timeStamp ASC",
                    Record.class
            )
            .setParameter("itemId", book.getId())
            .getResultList();

            assertEquals(3, records.size());

            assertEquals(Events.CHECKED_OUT, records.get(0).getEvent());
            assertEquals(Events.RENEWED, records.get(1).getEvent());
            assertEquals(Events.RENEWED, records.get(2).getEvent());

            assertSameDueDate(
                    expectedFirstDueDate,
                    records.get(1).getDueDate()
            );

            assertSameDueDate(
                    expectedSecondDueDate,
                    records.get(2).getDueDate()
            );
        }
    }
}
