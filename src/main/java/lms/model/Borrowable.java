package lms.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Transient;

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
	
	@Column
	protected boolean checkedIn;
	
	@Transient
	protected CheckoutCard card;
	
	// -------
	// Constructor
	// -------
	
	public Borrowable() {
		card 	  = new CheckoutCard();
		checkedIn = true;
	}
	
	// Getters / Setters
	public Long getId() {
		return id;
	}
	
	public void setId(Long id) {
		this.id = id;
		card.setItemId(id);
	}
	public boolean isCheckedIn() {
		return checkedIn;
	}

	public void setCheckedIn(boolean checkedIn) {
		this.checkedIn = checkedIn;
	}

	public CheckoutCard getCard() {
		return card;
	}

	public void setCard(CheckoutCard card) {
		this.card = card;
	}

	
}
