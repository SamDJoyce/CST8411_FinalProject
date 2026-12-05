
package lms.handler;

import static org.junit.jupiter.api.Assertions.*;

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

public class BookHandlerIntegrationTest {

    private static SessionFactory sessionFactory;

    private BorrowableDAO borrowableRepository;
    private RecordDAO recordRepository;
    private BookHandler bookHandler;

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
                "jdbc:h2:mem:book_test;DB_CLOSE_DELAY=-1"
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

        bookHandler = new BookHandler(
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
    

	@Test
	void addBook_PersistsBookAndInitialRecord() {
	
	    // Arrange
	    Book newBook = Book.create(
	            "9780132350884",
	            "Clean Code",
	            "Robert C. Martin",
	            "Prentice Hall",
	            null,
	            2008
	    );
	
	    // Act
	    Book savedBook = bookHandler.addBook(newBook, user);
	
	    // Assert: retrieve the book
	    try (Session session = sessionFactory.openSession()) {
	        Book retrievedBook = session.get(Book.class, savedBook.getId());
	
	        assertNotNull(retrievedBook);
	        assertEquals("Clean Code", retrievedBook.getTitle());
	        assertEquals("Robert C. Martin", retrievedBook.getAuthor());
	        assertTrue(retrievedBook.isActive());
	    }
	
	    // Assert: retrieve the audit record
	    try (Session session = sessionFactory.openSession()) {
	        List<Record> records = session.createQuery(
	                "FROM Record r WHERE r.item.id = :itemId",
	                Record.class
	        )
	        .setParameter("itemId", savedBook.getId())
	        .getResultList();
	
	        assertEquals(1, records.size());
	
	        Record savedRecord = records.get(0);
	
	        assertEquals(Events.ITEM_ADDED, savedRecord.getEvent());
	        assertEquals(savedBook.getId(), savedRecord.getItem().getId());
	        assertEquals(user.getUserId(), savedRecord.getUser().getUserId());
	        assertNotNull(savedRecord.getTimeStamp());
	    }
	}
	

	@Test
	void updateBook_PersistsChangesAndUpdateRecord() {
	
	    // Arrange
	    book.setTitle("Effective Java - Updated");
	    book.setPublicationYear(2019);
	
	    // Act
	    Book updatedBook = bookHandler.updateBook(book, user);
	
	    // Assert: retrieve updated book
	    try (Session session = sessionFactory.openSession()) {
	        Book retrievedBook = session.get(Book.class, updatedBook.getId());
	
	        assertNotNull(retrievedBook);
	        assertEquals("Effective Java - Updated", retrievedBook.getTitle());
	        assertEquals(2019, retrievedBook.getPublicationYear());
	    }
	
	    // Assert: retrieve update record
	    try (Session session = sessionFactory.openSession()) {
	        List<Record> records = session.createQuery(
	                "FROM Record r WHERE r.item.id = :itemId",
	                Record.class
	        )
	        .setParameter("itemId", book.getId())
	        .getResultList();
	
	        assertEquals(1, records.size());
	        assertEquals(Events.UPDATED, records.get(0).getEvent());
	    }
	}
	

	@Test
	void findBookById_ReturnsPersistedBook() {
	
	    Book result = bookHandler.findBookById(book.getId());
	
	    assertNotNull(result);
	    assertEquals(book.getId(), result.getId());
	    assertEquals("Effective Java", result.getTitle());
	    assertEquals("Joshua Bloch", result.getAuthor());
	}

	@Test
	void findAllBooks_ReturnsPersistedBooks() {
	
	    List<Book> result = bookHandler.findAllBooks();
	
	    assertNotNull(result);
	    assertEquals(1, result.size());
	    assertEquals(book.getId(), result.get(0).getId());
	    assertEquals("Effective Java", result.get(0).getTitle());
	}


	@Test
	void getBookHistory_ReturnsRecordsInOrder() {
	
	    // Arrange
	    Book newBook = Book.create(
	            "9780132350884",
	            "Clean Code",
	            "Robert C. Martin",
	            "Prentice Hall",
	            null,
	            2008
	    );
	
	    Book savedBook = bookHandler.addBook(newBook, user);
	
	    // Act
	    List<Record> history = bookHandler.getBookHistory(savedBook.getId());
	
	    // Assert
	    assertNotNull(history);
	    assertEquals(1, history.size());
	    assertEquals(Events.ITEM_ADDED, history.get(0).getEvent());
	    assertEquals(savedBook.getId(), history.get(0).getItem().getId());
	}


	@Test
	void removeBook_DeactivatesBookAndCreatesRecord() {
	
	    // Act
	    Record removalRecord = bookHandler.removeBook(book.getId(), user);
	
	    // Assert: book remains in database
	    try (Session session = sessionFactory.openSession()) {
	        Book retrievedBook = session.get(Book.class, book.getId());
	
	        assertNotNull(retrievedBook);
	        assertFalse(retrievedBook.isActive());
	    }
	
	    // Assert: removal record was persisted
	    try (Session session = sessionFactory.openSession()) {
	        List<Record> records = session.createQuery(
	                "FROM Record r WHERE r.item.id = :itemId",
	                Record.class
	        )
	        .setParameter("itemId", book.getId())
	        .getResultList();
	
	        assertEquals(1, records.size());
	        assertEquals(Events.ITEM_REMOVED, records.get(0).getEvent());
	        assertEquals(
	                removalRecord.getRecordId(),
	                records.get(0).getRecordId()
	        );
	    }
	}

	@Test
	void markBookDamages_PersistsDamageRecord() {
	
	    // Act
	    Record damageRecord = bookHandler.markBookDamages(book.getId(), user);
	
	    // Assert: book remains active
	    try (Session session = sessionFactory.openSession()) {
	        Book retrievedBook = session.get(Book.class, book.getId());
	
	        assertNotNull(retrievedBook);
	        assertTrue(retrievedBook.isActive());
	    }
	
	    // Assert: damage record was persisted
	    try (Session session = sessionFactory.openSession()) {
	        List<Record> records = session.createQuery(
	                "FROM Record r WHERE r.item.id = :itemId",
	                Record.class
	        )
	        .setParameter("itemId", book.getId())
	        .getResultList();
	
	        assertEquals(1, records.size());
	        assertEquals(Events.DAMAGED, records.get(0).getEvent());
	
	        assertEquals(
	                damageRecord.getRecordId(),
	                records.get(0).getRecordId()
	        );
	    }
	}

}
