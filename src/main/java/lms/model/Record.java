package lms.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

/**
 * <p>Each record associates item Id, user Id, and event, along with a time stamp.
 * Can also contain a return date if it is a borrow record.</p>
 * 
 * @author Sam Joyce 041175029
 */

@Entity
public class Record {
	
	private final int BORROW_TIME_WEEKS = 2;
	
	// Fields
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	protected int    recordId;
	
	@Column
	protected int    itemId;
	
	@Column
	protected int	 userId;
	
	@Column
	@Temporal(TemporalType.TIMESTAMP)
	protected LocalDateTime timeStamp;
	
	@Column
	@Temporal(TemporalType.TIMESTAMP)
	protected LocalDateTime dueDate;
	
	@Enumerated(EnumType.STRING)
	protected Events event;
	
	
	// Constructors
	public Record() {};
	
		// New Record
	public Record(int itemId, int userId, Events event) {
		// When the record was created
		timeStamp = LocalDateTime.now();
		// What item this record represents
		this.itemId = itemId;
		this.userId = userId;
		this.event  = event;
		// If the book is being checked out, set a due date
		if (event == Events.CHECKED_OUT) {
			this.dueDate = timeStamp.plusWeeks(BORROW_TIME_WEEKS);
		} else {
			this.dueDate = null;
		}
	}
		// Existing Record
	public Record(int recordId, 
			      int itemId, 
			      int userId, 
			      LocalDateTime timeStamp,
			      Events event,
			      LocalDateTime dueDate) {
		this.recordId  = recordId;
		this.itemId    = itemId;
		this.userId    = userId;
		this.timeStamp = timeStamp;
		this.event     = event;
		this.dueDate   = dueDate;
	}
	
	// Setters/Getters
		// Record Id
	public void setRecordId(int recordId) {
		this.recordId = recordId;
	}
	public int getRecordId() {
		return this.recordId;
	}
		// Item Id
	public void setItemId(int itemId) {
		this.itemId = itemId;
	}
	public int getItemId() {
		return this.itemId;
	}
		// User Id
	public void setUserId (int userId) {
		this.userId = userId;
	}
	public int getUserId () {
		return userId;
	}
		// Event
	public void setEvent(Events event) {
		this.event = event;
	}
	public Events getEvent() {
		return this.event;
	}
		// Time stamp
	public void setTimeStamp(LocalDateTime timeStamp) {
		this.timeStamp = timeStamp;
	}
	public LocalDateTime getTimeStamp() {
		return timeStamp;
	}
		// DueDate
	public void setDueDate(LocalDateTime dueDate) {
		this.dueDate = dueDate;
	}
	public LocalDateTime getDueDate() {
		return this.dueDate;
	}
	
	public String toString() {
		return "Record Id: " + recordId
			  +", Item Id: " + itemId
			  +", User Id: " + userId
			  +", Time Stamp: " + timeStamp
			  +", Event:" + event.toString();
				
	}
	
	public static Record create(
			int itemId, 
			int userId, 
			Events event) {
		return new Record(itemId, userId, event);
	}
	
}

