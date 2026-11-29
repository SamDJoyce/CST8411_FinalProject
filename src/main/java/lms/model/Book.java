package lms.model;

import java.util.List;

public class Book implements Borrowable {
	// Fields
	private int 			id;
	private String			isbn;
	private String 			title;
	private String 			author;
	private String			publisher;
	private List<String>	categories;
	private int 			publicationYear;
	private boolean 		checkedIn;
	private CheckoutCard 	card;
	
	// Constructor
	public Book(){
		card = new CheckoutCard(id);
	}
	
	// Getters/Setters
	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getIsbn() {
		return isbn;
	}

	public void setIsbn(String isbn) {
		this.isbn = isbn;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getAuthor() {
		return author;
	}

	public void setAuthor(String author) {
		this.author = author;
	}
	
	public String getPublisher() {
		return publisher;
	}

	public void setPublisher(String publisher) {
		this.publisher = publisher;
	}

	public List<String> getCategories() {
		return categories;
	}

	public void setCategories(List<String> categories) {
		this.categories = categories;
	}

	public int getPublicationYear() {
		return publicationYear;
	}

	public void setPublicationYear(int publicationYear) {
		this.publicationYear = publicationYear;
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

	@Override
	public Record getRecord(int index) {
		return card.getRecord(index);
	}
	
	@Override
	public void registerObserver(RecordObserver observer) {
		card.registerObserver(observer);
	}

	@Override
	public void removeObserver(RecordObserver observer) {
		card.removeObserver(observer);
	}

	@Override
	public void notifyObservers(Record rec) {
		card.notifyObservers(rec);
	}

	@Override
	public void addRecord(int userID, Events event) {
		card.addRecord(userID, event);
	}

	@Override
	public void setHistory(List<Record> history) {
		card.setHistory(history);	
	}
	
	@Override
	public List<Record> getHistory(){
		return card.getHistory();
	}
}
