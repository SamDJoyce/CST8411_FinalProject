package lms.model;

import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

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
public class User implements RecordObserver {
	// Fields
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long 	userId;
	
	@Column
    private String 	userName;
	
	@Column
    private String 	passHash;
	
	@Column
    private Role 	role;
    
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "record_id")
    private Set<Record> borrowed;
    
    // Constructor
    public User() {
    }
    
    // Getters
    public Long getUserId() { 
    	return this.userId; 
    }
    public String getUserName() { 
    	return this.userName; 
    }
    public String getPassHash() { 
    	return this.passHash;
    }
    public Role checkRole() { 
    	return this.role;
    }
    public Set<Record> getBorrowedBooks(){
    	return this.borrowed;
    }
    // Setters
    public void setUserId(Long userId) {
    	this.userId = userId;
    }
    
    public void setUserName(String userName) { 
    	this.userName = userName; 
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
     * @return	true if this user's role 
     * 			allows them to checkout books.
     * 			Must be at least REGISTERED.
     */
    public Boolean canCheckOut() {
    	return role.canCheckout();
    }
    
    /**
     * @return	true if this user's role allows
     * 			them to add/edit/delete catalog items.
     * 			Must be at least EMPLOYEE
     */
    public Boolean canModify() {
    	return role.canModify();
    }
    
    /**
     * @return	true if the user has admin rights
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
	 * @param rec 	A record created on an item
	 * 				the user is subscribed to.
	 */
	@Override
	public void onNewRecord(Record rec) {
		Long    userId = rec.getUserId();
		Events event  = rec.getEvent();
		
;		// Ignore if its not this user
		if (userId != this.userId) return ;
		// Add a borrowed book to the user's list
		if (event.equals(Events.CHECKED_OUT)) {
			borrowed.add(rec);
		// Remove from the user's list when the item is returned
		} else if (event.equals(Events.RETURNED)) {
			borrowed.remove(rec);
		}
	}
    
    
    
    
}
