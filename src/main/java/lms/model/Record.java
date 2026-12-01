package lms.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

/**
 * Each record associates item Id, user Id, and event, along with a time stamp.
 * Can also contain a return date if it is a borrow record.
 * 
 * @author Sam Joyce 041175029
 */

@Entity
@Table(name = "records")
public class Record {
	
	private final int BORROW_TIME_WEEKS = 2;
	
	// Fields
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	protected Long recordId;
	
	@Column
	protected Long itemId;
	
	@Column
	protected Long userId;
	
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
	private Record(
			Long itemId, 
			Long userId, 
			Events event
	) {
		// Creation timestamp
		timeStamp = LocalDateTime.now();
		
		this.itemId = itemId;
		this.userId = userId;
		this.event  = event;
		parseEvent(event);
	}
	
		// Existing Record
	private Record(
			Long recordId, 
			Long itemId, 
			Long userId, 
			LocalDateTime timeStamp,
			Events event,
			LocalDateTime dueDate
	) {
		this.recordId  = recordId;
		this.itemId    = itemId;
		this.userId    = userId;
		this.timeStamp = timeStamp;
		this.event     = event;
		this.dueDate   = dueDate;
	}
	
	// Setters/Getters
		// Record Id
	public void setRecordId(Long recordId) {
		this.recordId = recordId;
	}
	public Long getRecordId() {
		return this.recordId;
	}
		// Item Id
	public void setItemId(Long itemId) {
		this.itemId = itemId;
	}
	public Long getItemId() {
		return this.itemId;
	}
		// User Id
	public void setUserId (Long userId) {
		this.userId = userId;
	}
	public Long getUserId () {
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
			Long itemId, 
			Long userId, 
			Events event
	) {
		return new Record(
				itemId, 
				userId, 
				event
		);
	}
	
	public static Record create (
			Long recordId, 
			Long itemId, 
			Long userId, 
			LocalDateTime timeStamp,
			Events event,
			LocalDateTime dueDate		
	) {
		return new Record(
				recordId,
				itemId,
				userId,
				timeStamp,
				event,
				dueDate
		);
	}
	
	private void parseEvent(Events event) {
		// If the book is being checked out, set a due date
		if (event == Events.CHECKED_OUT) {
			this.dueDate = timeStamp.plusWeeks(BORROW_TIME_WEEKS);
		} else {
			this.dueDate = null;
		}
	}
	
}

