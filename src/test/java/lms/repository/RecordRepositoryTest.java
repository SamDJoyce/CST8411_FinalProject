
package lms.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Set;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import lms.dao.RecordDAO;
import lms.model.Book;
import lms.model.Borrowable;
import lms.model.Events;
import lms.model.Record;
import lms.model.Role;
import lms.model.User;

class RecordRepositoryTest {

    private static SessionFactory sessionFactory;

    private RecordDAO recordRepository;

    @BeforeAll
    static void setUpDatabase() {

        Configuration configuration = new Configuration();

        configuration.setProperty(
            "hibernate.connection.driver_class",
            "org.h2.Driver"
        );

        configuration.setProperty(
            "hibernate.connection.url",
            "jdbc:h2:mem:record_repository_test;DB_CLOSE_DELAY=-1"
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

        configuration.addAnnotatedClass(User.class);
        configuration.addAnnotatedClass(Record.class);
        configuration.addAnnotatedClass(Borrowable.class);
        configuration.addAnnotatedClass(Book.class);

        sessionFactory = configuration.buildSessionFactory();
    }

    @AfterAll
    static void tearDownDatabase() {
        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }

    @BeforeEach
    void setUp() {
        recordRepository = new RecordDAO(sessionFactory);

        clearDatabase();
    }

    private void clearDatabase() {
        try (Session session = sessionFactory.openSession()) {

            Transaction transaction = session.beginTransaction();

            session.createMutationQuery(
                "DELETE FROM Record"
            ).executeUpdate();

            session.createMutationQuery(
                "DELETE FROM Borrowable"
            ).executeUpdate();

            session.createMutationQuery(
                "DELETE FROM User"
            ).executeUpdate();

            transaction.commit();
        }
    }

    // Test Data Helpers

    private User createTestUser(String email) {
        return User.create(
            "Sam",
            "Joyce",
            email,
            "hashedPassword",
            Role.REGISTERED
        );
    }

    private Book createTestBook(String isbn) {
        return Book.create(
            isbn,
            "Test Book",
            "Test Author",
            "Test Publisher",
            Set.of(),
            2026
        );
    }

    private void persistEntities(Object... entities) {
        try (Session session = sessionFactory.openSession()) {

            Transaction transaction = session.beginTransaction();

            for (Object entity : entities) {
                session.persist(entity);
            }

            transaction.commit();
        }
    }

    private Record createTestRecord(
            Book book,
            User user,
            Events event
    ) {
        return Record.create(book, user, event);
    }


    // Save Tests

    @Test
    void save_shouldPersistNewRecord() {

        User user = createTestUser("sam@example.com");
        Book book = createTestBook("1111111111");

        persistEntities(user, book);

        Record record = createTestRecord(
            book,
            user,
            Events.ITEM_ADDED
        );

        Record savedRecord = recordRepository.save(record);

        assertNotNull(savedRecord);
        assertNotNull(savedRecord.getRecordId());
        assertEquals(Events.ITEM_ADDED, savedRecord.getEvent());

        Record retrievedRecord =
            recordRepository.findById(savedRecord.getRecordId());

        assertNotNull(retrievedRecord);
        assertEquals(
            savedRecord.getRecordId(),
            retrievedRecord.getRecordId()
        );
    }

    @Test
    void save_shouldUpdateExistingRecord() {

        User user = createTestUser("sam@example.com");
        Book book = createTestBook("2222222222");

        persistEntities(user, book);

        Record record = createTestRecord(
            book,
            user,
            Events.ITEM_ADDED
        );

        Record savedRecord = recordRepository.save(record);

        savedRecord.setEvent(Events.CHECKED_OUT);

        Record updatedRecord = recordRepository.save(savedRecord);

        assertEquals(
            Events.CHECKED_OUT,
            updatedRecord.getEvent()
        );

        Record retrievedRecord =
            recordRepository.findById(updatedRecord.getRecordId());

        assertEquals(
            Events.CHECKED_OUT,
            retrievedRecord.getEvent()
        );
    }

    @Test
    void save_shouldRejectNullRecord() {
        assertThrows(
            NullPointerException.class,
            () -> recordRepository.save(null)
        );
    }


    // Find All Tests

    @Test
    void findAll_shouldReturnAllRecords() {

        User user = createTestUser("sam@example.com");

        Book book1 = createTestBook("3333333333");
        Book book2 = createTestBook("4444444444");

        persistEntities(user, book1, book2);

        recordRepository.save(
            createTestRecord(book1, user, Events.ITEM_ADDED)
        );

        recordRepository.save(
            createTestRecord(book2, user, Events.ITEM_ADDED)
        );

        List<Record> records = recordRepository.findAll();

        assertEquals(2, records.size());
    }

    @Test
    void findAll_shouldReturnEmptyListWhenNoRecordsExist() {

        List<Record> records = recordRepository.findAll();

        assertNotNull(records);
        assertTrue(records.isEmpty());
    }


    // Find By ID Tests

    @Test
    void findById_shouldReturnRecordWhenIdExists() {

        User user = createTestUser("sam@example.com");
        Book book = createTestBook("5555555555");

        persistEntities(user, book);

        Record savedRecord = recordRepository.save(
            createTestRecord(book, user, Events.ITEM_ADDED)
        );

        Record foundRecord =
            recordRepository.findById(savedRecord.getRecordId());

        assertNotNull(foundRecord);
        assertEquals(
            savedRecord.getRecordId(),
            foundRecord.getRecordId()
        );
    }

    @Test
    void findById_shouldReturnNullWhenIdDoesNotExist() {

        Record record = recordRepository.findById(999L);

        assertNull(record);
    }

    @Test
    void findById_shouldReturnNullWhenIdIsNull() {

        Record record = recordRepository.findById(null);

        assertNull(record);
    }


    // Get Item Records Tests

    @Test
    void getItemRecords_shouldReturnRecordsForSpecifiedItem() {

        User user = createTestUser("sam@example.com");

        Book book1 = createTestBook("6666666666");
        Book book2 = createTestBook("7777777777");

        persistEntities(user, book1, book2);

        recordRepository.save(
            createTestRecord(book1, user, Events.ITEM_ADDED)
        );

        recordRepository.save(
            createTestRecord(book1, user, Events.CHECKED_OUT)
        );

        recordRepository.save(
            createTestRecord(book2, user, Events.ITEM_ADDED)
        );

        List<Record> records =
            recordRepository.getItemRecords(book1);

        assertEquals(2, records.size());

        assertTrue(
            records.stream().allMatch(
                record -> record.getItem().getId().equals(book1.getId())
            )
        );
    }

    @Test
    void getItemRecords_shouldReturnEmptyListWhenNoRecordsExist() {

        Book book = createTestBook("8888888888");

        persistEntities(book);

        List<Record> records =
            recordRepository.getItemRecords(book);

        assertNotNull(records);
        assertTrue(records.isEmpty());
    }

    @Test
    void getItemRecords_shouldReturnEmptyListWhenItemIsNull() {
    	Borrowable item = null;
        List<Record> records =
            recordRepository.getItemRecords(item);

        assertNotNull(records);
        assertTrue(records.isEmpty());
    }


    // Get User Records Tests

    @Test
    void getUserRecords_shouldReturnRecordsForSpecifiedUser() {

        User user1 = createTestUser("sam@example.com");
        User user2 = createTestUser("alex@example.com");

        Book book1 = createTestBook("9999999999");
        Book book2 = createTestBook("1010101010");

        persistEntities(user1, user2, book1, book2);

        recordRepository.save(
            createTestRecord(book1, user1, Events.CHECKED_OUT)
        );

        recordRepository.save(
            createTestRecord(book2, user1, Events.RETURNED)
        );

        recordRepository.save(
            createTestRecord(book2, user2, Events.CHECKED_OUT)
        );

        List<Record> records =
            recordRepository.getUserRecords(user1);

        assertEquals(2, records.size());

        assertTrue(
            records.stream().allMatch(
                record -> record.getUser().getUserId()
                    .equals(user1.getUserId())
            )
        );
    }

    @Test
    void getUserRecords_shouldReturnEmptyListWhenNoRecordsExist() {

        User user = createTestUser("sam@example.com");

        persistEntities(user);

        List<Record> records =
            recordRepository.getUserRecords(user);

        assertNotNull(records);
        assertTrue(records.isEmpty());
    }

    @Test
    void getUserRecords_shouldReturnEmptyListWhenUserIsNull() {
    	User user = null;
        List<Record> records =
            recordRepository.getUserRecords(user);

        assertNotNull(records);
        assertTrue(records.isEmpty());
    }


    // Get Borrowed Item Records Tests

    @Test
    void getBorrowedItemRecordsByUser_shouldReturnCurrentlyBorrowedItems() {

        User user = createTestUser("sam@example.com");

        Book checkedOutBook = createTestBook("1212121212");
        Book availableBook = createTestBook("1313131313");

        checkedOutBook.setCheckedIn(false);
        availableBook.setCheckedIn(true);

        persistEntities(user, checkedOutBook, availableBook);

        recordRepository.save(
            createTestRecord(
                checkedOutBook,
                user,
                Events.CHECKED_OUT
            )
        );

        recordRepository.save(
            createTestRecord(
                availableBook,
                user,
                Events.CHECKED_OUT
            )
        );

        List<Record> records =
            recordRepository.getBorrowedItemRecordsByUser(
                user.getUserId()
            );

        assertEquals(1, records.size());

        assertEquals(
            checkedOutBook.getId(),
            records.get(0).getItem().getId()
        );
    }

    @Test
    void getBorrowedItemRecordsByUser_shouldNotReturnOtherUsersItems() {

        User user1 = createTestUser("sam@example.com");
        User user2 = createTestUser("alex@example.com");

        Book book = createTestBook("1414141414");
        book.setCheckedIn(false);

        persistEntities(user1, user2, book);

        recordRepository.save(
            createTestRecord(
                book,
                user2,
                Events.CHECKED_OUT
            )
        );

        List<Record> records =
            recordRepository.getBorrowedItemRecordsByUser(
                user1.getUserId()
            );

        assertTrue(records.isEmpty());
    }

    @Test
    void getBorrowedItemRecordsByUser_shouldReturnEmptyListWhenUserIdIsNull() {

        List<Record> records =
            recordRepository.getBorrowedItemRecordsByUser(null);

        assertNotNull(records);
        assertTrue(records.isEmpty());
    }
}
