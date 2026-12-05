
package lms.model;

import java.time.LocalDateTime;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Each record associates an item, user, and event with a timestamp.
 * Can also contain a due date if it is a borrow record.
 *
 * @author Sam Joyce 041175029
 */

@Entity
@Table(name = "records")
public class Record {

    private static final int BORROW_TIME_WEEKS = 2;

    // Fields

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Long recordId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "item_id",
        nullable = false
    )
    protected Borrowable item;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "time_stamp", nullable = false)
    protected LocalDateTime timeStamp;

    @Column(name = "due_date")
    protected LocalDateTime dueDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    protected Events event;


    // Constructors

    public Record() {
    }

    // New Record
    private Record(
            Borrowable 	item,
            User 		user,
            Events 		event
    ) {
        this.item = Objects.requireNonNull(
        				item, 
        				"Item cannot be null."
        				);
        this.user = user;
        this.event = Objects.requireNonNull(
        				event, 
        				"Event cannot be null."
        				);

        this.timeStamp = LocalDateTime.now();

        parseEvent(event);
    }

    // Existing Record
    private Record(
            Long 			recordId,
            Borrowable 		item,
            User 			user,
            LocalDateTime	timeStamp,
            Events 			event,
            LocalDateTime 	dueDate
    ) {
        this.recordId = recordId;
        this.item = Objects.requireNonNull(
        				item, 
        				"Item cannot be null."
        				);
        this.user = user;
        this.timeStamp = Objects.requireNonNull(
        				timeStamp, 
        				"Timestamp cannot be null."
        				);
        this.event = Objects.requireNonNull(
        				event, 
        				"Event cannot be null."
        			 	);
        this.dueDate = dueDate;
    }


    // Setters/Getters

    // Record Id
    public void setRecordId(Long recordId) {
        this.recordId = recordId;
    }

    public Long getRecordId() {
        return this.recordId;
    }

    // Item
    public void setItem(Borrowable item) {
        this.item = Objects.requireNonNull(
        		item, 
        		"Item cannot be null."
        );
    }

    public Borrowable getItem() {
        return this.item;
    }

    // User
    public void setUser(User user) {
        this.user = user;
    }

    public User getUser() {
        return this.user;
    }

    // Event
    public void setEvent(Events event) {
        this.event = Objects.requireNonNull(
        		event, 
        		"Event cannot be null."
        );
        parseEvent(event);
    }

    public Events getEvent() {
        return this.event;
    }

    // Timestamp
    public void setTimeStamp(LocalDateTime timeStamp) {
        this.timeStamp = Objects.requireNonNull(
        		timeStamp, 
        		"Timestamp cannot be null."
        );
    }

    public LocalDateTime getTimeStamp() {
        return this.timeStamp;
    }

    // Due Date
    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDateTime getDueDate() {
        return this.dueDate;
    }


    // Object Methods

    @Override
    public String toString() {
        return "Record Id: " + recordId
             + ", Item Id: " + (item != null 
             				 ? item.getId() 
             				 : "-")
             + ", User Id: " + (user != null 
             				 ? user.getUserId() 
             				 : "-")
             + ", Time Stamp: " + timeStamp
             + ", Event: " + event;
    }


    // Factory Methods

    /**
     * 
     * @param item
     * @param user
     * @param event
     * @return
     */
    public static Record create(
            Borrowable	item,
            User 		user,
            Events 		event
    ) {
        return new Record(item, user, event);
    }

    /**
     * 
     * @param recordId
     * @param item
     * @param user
     * @param timeStamp
     * @param event
     * @param dueDate
     * @return
     */
    public static Record create(
            Long 			recordId,
            Borrowable		item,
            User 			user,
            LocalDateTime 	timeStamp,
            Events 			event,
            LocalDateTime 	dueDate
    ) {
        return new Record(
            recordId,
            item,
            user,
            timeStamp,
            event,
            dueDate
        );
    }


    // Private Methods

    /**
     * 
     * @param event
     */
    private void parseEvent(Events event) {
        switch (event) {
            case CHECKED_OUT:
                this.dueDate = timeStamp
                				.plusWeeks(BORROW_TIME_WEEKS);
                break;

            case RENEWED:
            	if (this.dueDate == null) {
            		this.dueDate 
            			= LocalDateTime
            				.now()
            				.plusWeeks(BORROW_TIME_WEEKS);
            	}
            	
            	LocalDateTime newDueDate 
            		= item.getDueDate()
            			  .plusWeeks(BORROW_TIME_WEEKS);
                this.dueDate = newDueDate;
                break;

            default:
                this.dueDate = null;
                break;
        }
    }
}
