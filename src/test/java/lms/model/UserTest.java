
package lms.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UserTest {

    private User user;

    @BeforeEach
    void setUp() {
        user = User.create(
                "Sam",
                "Joyce",
                " Sam.Joyce@Example.com ",
                "hashedPassword",
                Role.REGISTERED
        );

        user.setUserId(1L);
    }

    // Construction tests

    @Test
    void create_shouldInitializeUserCorrectly() {
        assertEquals("Sam", user.getfirstName());
        assertEquals("Joyce", user.getLastName());
        assertEquals("sam.joyce@example.com", user.getEmail());
        assertEquals("hashedPassword", user.getPassHash());
        assertEquals(Role.REGISTERED, user.checkRole());
    }

    @Test
    void create_shouldInitializeEmptyBorrowedBooks() {
        assertNotNull(user.getBorrowedBooks());
        assertTrue(user.getBorrowedBooks().isEmpty());
    }

    // Getter tests

    @Test
    void getFullName_shouldReturnFirstAndLastName() {
        assertEquals("Sam Joyce", user.getFullName());
    }

    @Test
    void getUserId_shouldReturnUserId() {
        assertEquals(1L, user.getUserId());
    }

    // Setter tests

    @Test
    void setFirstName_shouldUpdateFirstName() {
        user.setFirstName("Alex");

        assertEquals("Alex", user.getfirstName());
    }

    @Test
    void setLastName_shouldUpdateLastName() {
        user.setLastName("Smith");

        assertEquals("Smith", user.getLastName());
    }

    @Test
    void setEmail_shouldNormalizeEmail() {
        user.setEmail("  NEW.EMAIL@EXAMPLE.COM  ");

        assertEquals("new.email@example.com", user.getEmail());
    }

    @Test
    void setPassHash_shouldUpdatePasswordHash() {
        user.setPassHash("newHash");

        assertEquals("newHash", user.getPassHash());
    }

    @Test
    void setRole_shouldUpdateRole() {
        user.setRole(Role.ADMIN);

        assertEquals(Role.ADMIN, user.checkRole());
    }

    @Test
    void setUserId_shouldUpdateUserId() {
        user.setUserId(25L);

        assertEquals(25L, user.getUserId());
    }

    // Borrowed books tests

    @Test
    void setBorrowedBooks_shouldReplaceCollection() {
        Record record = Record.create(
                10L,
                1L,
                Events.CHECKED_OUT
        );

        java.util.Set<Record> records = new java.util.HashSet<>();
        records.add(record);

        user.setBorrowedBooks(records);

        assertEquals(1, user.getBorrowedBooks().size());
        assertTrue(user.getBorrowedBooks().contains(record));
    }

    // Permission tests

    @Test
    void canCheckOut_shouldReturnTrueForRegisteredUser() {
        assertTrue(user.canCheckOut());
    }

    @Test
    void canCheckOut_shouldReturnFalseForVisitor() {
        user.setRole(Role.VISITOR);

        assertFalse(user.canCheckOut());
    }

    @Test
    void canModify_shouldReturnFalseForRegisteredUser() {
        assertFalse(user.canModify());
    }

    @Test
    void canModify_shouldReturnTrueForEmployee() {
        user.setRole(Role.EMPLOYEE);

        assertTrue(user.canModify());
    }

    @Test
    void isAdmin_shouldReturnFalseForRegisteredUser() {
        assertFalse(user.isAdmin());
    }

    @Test
    void isAdmin_shouldReturnTrueForAdmin() {
        user.setRole(Role.ADMIN);

        assertTrue(user.isAdmin());
    }

    // RecordObserver tests

    @Test
    void onNewRecord_shouldAddRecordWhenUserChecksOutItem() {
        Record record = Record.create(
                10L,
                1L,
                Events.CHECKED_OUT
        );

        user.onNewRecord(record);

        assertTrue(user.getBorrowedBooks().contains(record));
    }

    @Test
    void onNewRecord_shouldRemoveRecordWhenUserReturnsItem() {
        Record record = Record.create(
                10L,
                1L,
                Events.CHECKED_OUT
        );

        user.onNewRecord(record);

        assertTrue(user.getBorrowedBooks().contains(record));

        record.setEvent(Events.RETURNED);

        user.onNewRecord(record);

        assertFalse(user.getBorrowedBooks().contains(record));
    }

    @Test
    void onNewRecord_shouldIgnoreRecordsFromOtherUsers() {
        Record record = Record.create(
                10L,
                2L,
                Events.CHECKED_OUT
        );

        user.onNewRecord(record);

        assertTrue(user.getBorrowedBooks().isEmpty());
    }

    @Test
    void onNewRecord_shouldIgnoreUnrelatedEvents() {
        Record record = Record.create(
                10L,
                1L,
                Events.ITEM_ADDED
        );

        user.onNewRecord(record);

        assertTrue(user.getBorrowedBooks().isEmpty());
    }
}
