
package lms.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import lms.dao.UserDAO;
import lms.model.Book;
import lms.model.Borrowable;
import lms.model.Record;
import lms.model.Role;
import lms.model.User;

class UserRepositoryTest {

    private static SessionFactory sessionFactory;
    private UserDAO userRepository;

    @BeforeAll
    static void setUpDatabase() {

        sessionFactory = new Configuration()
                .setProperty(
                        "hibernate.connection.driver_class",
                        "org.h2.Driver"
                )
                .setProperty(
                        "hibernate.connection.url",
                        "jdbc:h2:mem:user_repository_test;DB_CLOSE_DELAY=-1"
                )
                .setProperty(
                        "hibernate.connection.username",
                        "sa"
                )
                .setProperty(
                        "hibernate.connection.password",
                        ""
                )
                .setProperty(
                        "hibernate.dialect",
                        "org.hibernate.dialect.H2Dialect"
                )
                .setProperty(
                        "hibernate.hbm2ddl.auto",
                        "create-drop"
                )
                .setProperty(
                        "hibernate.show_sql",
                        "false"
                )
            	.addAnnotatedClass(Borrowable.class)
                .addAnnotatedClass(Book.class)
                .addAnnotatedClass(Record.class)
                .addAnnotatedClass(User.class)
                .buildSessionFactory();
    }

    @AfterAll
    static void tearDownDatabase() {
        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }

    @BeforeEach
    void setUp() {
        userRepository = new UserDAO(sessionFactory);

        // Clear the database before each test.
        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();

            session.createMutationQuery("DELETE FROM User")
                    .executeUpdate();

            session.getTransaction().commit();
        }
    }

    /**
     * Creates a sample User for repository tests.
     */
    private User createTestUser(
            String email
    ) {
        return User.create(
                "Sam",
                "Joyce",
                email,
                "hashedPassword",
                Role.REGISTERED
        );
    }

    // Save tests

    @Test
    void save_shouldPersistNewUser() {
        User user = createTestUser("sam@example.com");

        User savedUser = userRepository.save(user);

        assertNotNull(savedUser);
        assertNotNull(savedUser.getUserId());
        assertEquals("sam@example.com", savedUser.getEmail());
    }

    @Test
    void save_shouldThrowExceptionWhenUserIsNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> userRepository.save(null)
        );
    }

    // Find all tests

    @Test
    void findAll_shouldReturnAllUsers() {
        userRepository.save(createTestUser("sam@example.com"));
        userRepository.save(createTestUser("alex@example.com"));

        List<User> users = userRepository.findAll();

        assertEquals(2, users.size());
    }

    @Test
    void findAll_shouldReturnEmptyListWhenNoUsersExist() {
        List<User> users = userRepository.findAll();

        assertNotNull(users);
        assertTrue(users.isEmpty());
    }

    // Find by ID tests

    @Test
    void findById_shouldReturnUserWhenIdExists() {
        User savedUser = userRepository.save(
                createTestUser("sam@example.com")
        );

        User foundUser = userRepository.findById(
                savedUser.getUserId()
        );

        assertNotNull(foundUser);
        assertEquals(savedUser.getUserId(), foundUser.getUserId());
        assertEquals("sam@example.com", foundUser.getEmail());
    }

    @Test
    void findById_shouldReturnNullWhenIdDoesNotExist() {
        User foundUser = userRepository.findById(999L);

        assertNull(foundUser);
    }

    @Test
    void findById_shouldReturnNullWhenIdIsNull() {
        User foundUser = userRepository.findById(null);

        assertNull(foundUser);
    }

    // Find by email tests

    @Test
    void findByEmail_shouldReturnUserWhenEmailExists() {
        userRepository.save(createTestUser("sam@example.com"));

        User foundUser = userRepository.findByEmail(
                "sam@example.com"
        );

        assertNotNull(foundUser);
        assertEquals("sam@example.com", foundUser.getEmail());
    }

    @Test
    void findByEmail_shouldReturnNullWhenEmailDoesNotExist() {
        User foundUser = userRepository.findByEmail(
                "missing@example.com"
        );

        assertNull(foundUser);
    }

    @Test
    void findByEmail_shouldIgnoreEmailCase() {
        userRepository.save(createTestUser("sam@example.com"));

        User foundUser = userRepository.findByEmail(
                "SAM@EXAMPLE.COM"
        );

        assertNotNull(foundUser);
        assertEquals("sam@example.com", foundUser.getEmail());
    }

    @Test
    void findByEmail_shouldIgnoreSurroundingWhitespace() {
        userRepository.save(createTestUser("sam@example.com"));

        User foundUser = userRepository.findByEmail(
                "  sam@example.com  "
        );

        assertNotNull(foundUser);
        assertEquals("sam@example.com", foundUser.getEmail());
    }

    @Test
    void findByEmail_shouldReturnNullWhenEmailIsNull() {
        assertNull(userRepository.findByEmail(null));
    }

    @Test
    void findByEmail_shouldReturnNullWhenEmailIsBlank() {
        assertNull(userRepository.findByEmail("   "));
    }

    // Email registration tests

    @Test
    void emailIsRegistered_shouldReturnTrueWhenEmailExists() {
        userRepository.save(createTestUser("sam@example.com"));

        assertTrue(
                userRepository.emailIsRegistered("sam@example.com")
        );
    }

    @Test
    void emailIsRegistered_shouldReturnFalseWhenEmailDoesNotExist() {
        assertFalse(
                userRepository.emailIsRegistered("missing@example.com")
        );
    }

    @Test
    void emailIsRegistered_shouldIgnoreEmailCase() {
        userRepository.save(createTestUser("sam@example.com"));

        assertTrue(
                userRepository.emailIsRegistered("SAM@EXAMPLE.COM")
        );
    }

    @Test
    void emailIsRegistered_shouldIgnoreSurroundingWhitespace() {
        userRepository.save(createTestUser("sam@example.com"));

        assertTrue(
                userRepository.emailIsRegistered("  sam@example.com  ")
        );
    }

    @Test
    void emailIsRegistered_shouldReturnFalseWhenEmailIsNull() {
        assertFalse(userRepository.emailIsRegistered(null));
    }

    @Test
    void emailIsRegistered_shouldReturnFalseWhenEmailIsBlank() {
        assertFalse(userRepository.emailIsRegistered("   "));
    }

    // Delete tests

    @Test
    void delete_shouldRemoveExistingUser() {
        User savedUser = userRepository.save(
                createTestUser("sam@example.com")
        );

        userRepository.delete(savedUser);

        assertNull(
                userRepository.findById(savedUser.getUserId())
        );
    }

    @Test
    void delete_shouldNotFailWhenUserIsNull() {
        assertDoesNotThrow(
                () -> userRepository.delete(null)
        );
    }

    @Test
    void delete_shouldNotFailWhenUserHasNoId() {
        User user = createTestUser("sam@example.com");

        assertDoesNotThrow(
                () -> userRepository.delete(user)
        );
    }
}
