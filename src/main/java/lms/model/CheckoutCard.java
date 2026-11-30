package lms.model;

import java.util.LinkedList;
import java.util.List;

import lms.repository.BorrowableRepository;
import lms.repository.RecordRepository;
import lms.services.BorrowableService;
import lms.services.RecordService;

public class CheckoutCard implements RecordObservable{
	
	// Fields
	
	//private static final RecordService 		catServ  = new RecordRepository();
	//private static final BorrowableService   bookServ = new BorrowableRepository();
	
	private Long itemId;
	private List<Record> history;
	private List<RecordObserver> observers;
	
	// Constructor
	
	public CheckoutCard() {
		this.history = new LinkedList<>();
		this.observers = new LinkedList<>();
	};
	
	public CheckoutCard(Long itemId) {
		this.itemId = itemId;
		this.history = new LinkedList<>();
		this.observers = new LinkedList<>();
	}
	
	// Methods
	
	public void setItemId(Long itemId) {
		this.itemId = itemId;
	}
	
	public Long getItemId() {
		return this.itemId;
	}
	
	public int getCountTotal(String isbn) {
		return 0;
		//return bookServ.getCountByISBN(isbn);
	}
	
	public int getCountAvailable(String isbn) {
		return 0;
		//return bookServ.getCountAvailable(isbn);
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
	public void addRecord(Long userId, Events event) {
		Record rec = Record.create(
				itemId,
				userId, 
				event
		);
		history.add(rec);
		//catServ.save(rec);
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
	
	public static CheckoutCard create(Long id) {
		return new CheckoutCard(id);
	}
}
