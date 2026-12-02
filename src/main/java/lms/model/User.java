
package lms.model;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

/**
 * This class contains all the metadata for a user.
 * A list of the user's currently borrowed books is
 * also attached. The User is a RecordObserver, meaning
 * it can register with an item's checkout card to be
 * notified of any changes in state, like check-in/out
 * or reservations.
 * 
 * @author Sam Joyce 041175029
 */

@Entity
@Table(name = "users")
public class User implements RecordObserver {
    // Fields
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    @Column
    private String firstName;

    @Column
    private String lastName;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String passHash;

    @Column
    @Enumerated(EnumType.STRING)
    private Role role;

    @OneToMany(
    		mappedBy = "user", 
    		fetch = FetchType.LAZY
    )
    private Set<Record> records = new HashSet<>();
    
    @Transient
    private Set<Record> borrowed = new HashSet<>();

    // Constructor
    public User() {
        this.borrowed = new HashSet<>();
    }

    private User(
            String firstName,
            String lastName,
            String email,
            String passhash,
            Role role
    ) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email.trim().toLowerCase();
        this.passHash = passhash;
        this.role = role;
        this.borrowed = new HashSet<>();
    }

    // Getters
    public Long getUserId() {
        return this.userId;
    }

    public String getfirstName() {
        return this.firstName;
    }

    public String getLastName() {
        return this.lastName;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public String getEmail() {
        return this.email;
    }

    public String getPassHash() {
        return this.passHash;
    }

    public Role checkRole() {
        return this.role;
    }

    public Set<Record> getBorrowedBooks() {
        return this.borrowed;
    }

    // Setters
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setEmail(String email) {
        this.email = email.trim().toLowerCase();
    }

    public void setPassHash(String passHash) {
        this.passHash = passHash;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public void setBorrowedBooks(Set<Record> borrowed) {
        this.borrowed = borrowed;
    }

    /**
     * @return true if this user's role
     *         allows them to checkout books.
     *         Must be at least REGISTERED.
     */
    public Boolean canCheckOut() {
        return role.canCheckout();
    }

    /**
     * @return true if this user's role allows
     *         them to add/edit/delete catalog items.
     *         Must be at least EMPLOYEE
     */
    public Boolean canModify() {
        return role.canModify();
    }

    /**
     * @return true if the user has admin rights
     */
    public Boolean isAdmin() {
        return role.isAdmin();
    }

    /**
     * When a new record is created on an item
     * the user is subscribed to, this method
     * examines the record to determine if it
     * is a check in or out and adds or removes
     * the item from the user's borrowed items
     * list, as appropriate.
     *
     * @param rec A record created on an item
     *            the user is subscribed to.
     */
    @Override
    public void onNewRecord(Record rec) {
        User   u     = rec.getUser();
        Events event = rec.getEvent();

        // Ignore if it's not this user
        if (u.getUserId() != this.userId) return;

        // Add a borrowed book to the user's list
        if (event.equals(Events.CHECKED_OUT)) {
            borrowed.add(rec);

        // Remove from the user's list when the item is returned
        } else if (event.equals(Events.RETURNED)) {
            borrowed.remove(rec);
        }
    }

    /**
     * Factory method to create User objects
     *
     * @param firstName
     * @param lastName
     * @param email
     * @param passhash
     * @param role
     * @return populated User object.
     */
    public static User create(
            String firstName,
            String lastName,
            String email,
            String passhash,
            Role role
    ) {
        return new User(
                firstName,
                lastName,
                email,
                passhash,
                role
        );
    }
}
