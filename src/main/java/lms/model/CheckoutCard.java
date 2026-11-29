package lms.model;

import java.util.LinkedList;
import java.util.List;

import lms.repository.BookRepository;
import lms.repository.RecordRepository;
import lms.services.BookCatalogService;
import lms.services.RecordCatalogService;

public class CheckoutCard implements Borrowable{
	
	// Fields
	
	private static final RecordCatalogService catServ  = new RecordRepository();
	private static final BookCatalogService   bookServ = new BookRepository();
	
	
	private int itemId;
	private List<Record> history;
	private List<RecordObserver> observers;
	
	
	// Constructor
	
	public CheckoutCard() {
		this.history = new LinkedList<>();
		this.observers = new LinkedList<>();
	};
	
	public CheckoutCard(int itemId) {
		this.itemId = itemId;
		this.history = new LinkedList<>();
		this.observers = new LinkedList<>();
	}
	
	// Methods
	
	public void setItemId(int itemId) {
		this.itemId = itemId;
	}
	
	public int getItemId() {
		return this.itemId;
	}
	
	public int getCountTotal(String isbn) {
		return bookServ.getCountByISBN(isbn);
	}
	
	public int getCountAvailable(String isbn) {
		return bookServ.getCountAvailable(isbn);
	}
	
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
	public void addRecord(int userId, Events event) {
		Record rec = Record.create(
				itemId,
				userId, 
				event
		);
		history.add(rec);
		catServ.createRecord(
				itemId, 
				userId, 
				event
		);
		notifyObservers(rec);
	}

	@Override
	public void setHistory(List<Record> history) {
		this.history = history;
		
	}
	
	@Override
	public List<Record> getHistory(){
		return this.history;
	}
	
	public static CheckoutCard create(int id) {
		return new CheckoutCard(id);
	}
}
