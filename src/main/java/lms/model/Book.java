package lms.model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Transient;

/**
 * Represents a Borrowable Book item.
 * Book editions are identifid by ISBN.
 */
@Entity
@DiscriminatorValue("book")
public class Book extends Borrowable {
	// Fields
	
	// Common identifier for Books
	@Column
	private String		isbn;
	
	@Column
	private String 		title;
	
	@Column
	private String 		author;
	
	@Column
	private String		publisher;
	
	@Transient
	private static String type = "book";
	
	@ElementCollection
	@CollectionTable(
		    name = "book_categories",
		    joinColumns = @JoinColumn(name = "book_id")
	)
	@Column(name = "category")
	private Set<String>	categories;
	
	@Column
	private int 		publicationYear;

    @OneToMany(mappedBy = "item", fetch = FetchType.LAZY)
    @OrderBy("timeStamp ASC")
    private List<Record> history = new ArrayList<>();
	
	@Transient
	private List<RecordObserver> observers = new ArrayList<>();
	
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
	    this.categories = categories != null
	            ? categories
	            : new HashSet<>();
	}

	public int getPublicationYear() {
		return publicationYear;
	}

	public void setPublicationYear(int publicationYear) {
		this.publicationYear = publicationYear;
	}
	
	@Override
	public String getType() {
		return type;
	}

	@Override
	public Record getRecord(int index) {
		return history.get(index);
	}
	
	@Override
	public void registerObserver(RecordObserver observer) {
		observers.add(observer);
	}

	@Override
	public void removeObserver(RecordObserver observer) {
		observers.remove(observer);
	}

	@Override
	public void notifyObservers(Record rec) {
		for (RecordObserver o : observers) {
    		o.onNewRecord(rec);
    	}
	}

	@Override
	public Record addRecord(User user, Events event) {
		Record rec = Record.create(
				this,
				user, 
				event
		);
		history.add(rec);
		notifyObservers(rec);
		return rec;
	}

	@Override
	public void setHistory(List<Record> history) {
	    this.history = history != null
	            	 ? history
        			 : new ArrayList<>();
	}
	
	@Override
	public List<Record> getHistory(){
		return this.history;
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
