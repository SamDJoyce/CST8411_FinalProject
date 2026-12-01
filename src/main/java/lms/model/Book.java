package lms.model;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("book")
public class Book extends Borrowable {
	// Fields
	
	@Column
	private String		isbn;
	
	@Column
	private String 		title;
	
	@Column
	private String 		author;
	
	@Column
	private String		publisher;
	
	@Column
	private Set<String>	categories;
	
	@Column
	private int 		publicationYear;

	
	// Constructor
	public Book(){
		super();
		categories = new HashSet<>();
	}
	
	private Book(
			String  	isbn,
			String  	title,
			String  	author,
			String  	publisher,
			Set<String> categories,
			int 		publicationYear
	) {
		this.isbn 		= isbn;
		this.title 		= title;
		this.author 	= author;
		this.publisher  = publisher;
		this.categories = categories != null 
						? categories
						: new HashSet<>();
		this.publicationYear = publicationYear;
	}
	
	// Getters/Setters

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

	public Set<String> getCategories() {
		return categories;
	}

	public void setCategories(Set<String> categories) {
		this.categories = categories;
	}

	public int getPublicationYear() {
		return publicationYear;
	}

	public void setPublicationYear(int publicationYear) {
		this.publicationYear = publicationYear;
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
	public void addRecord(Long userID, Events event) {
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
	
	public static Book create(
			String  	isbn,
			String  	title,
			String  	author,
			String  	publisher,
			Set<String> categories,
			int 		publicationYear
	) {
		return new Book(
				isbn,
				title,
				author,
				publisher,
				categories,
				publicationYear
		);
	}

}
