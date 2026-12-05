package lms.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;

/**
 * A Parent class for all items which can be borrowed from the library.
 * 
 * @author Sam Joyce 041175029
 */
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "item_type")
public abstract class Borrowable implements RecordObservable {
	// -------
	// Fields
	// -------
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	protected Long id;
	
	@Column(nullable = false)
	protected boolean active = true;
	
	@Column
	protected boolean checkedIn;
	
	@Column(name = "due_date")
	protected LocalDateTime dueDate;
	
	
	
	// -------
	// Constructor
	// -------
	
	public Borrowable() {
		checkedIn = true;
	}
	
	// Getters / Setters
	public Long getId() {
		return id;
	}
	
	public void setId(Long id) {
		this.id = id;
	}
	public boolean isCheckedIn() {
		return checkedIn;
	}

	public void setCheckedIn(boolean checkedIn) {
		this.checkedIn = checkedIn;
	}

	public boolean isActive() {
	    return active;
	}

	public void setActive(boolean active) {
	    this.active = active;
	}
	
	public LocalDateTime getDueDate() {
	    return this.dueDate;
	}

	public void setDueDate(LocalDateTime dueDate) {
	    this.dueDate = dueDate;
	}
	
	// -----
	// Abstract Methods
	// -----
	
	public abstract String getType();
}
