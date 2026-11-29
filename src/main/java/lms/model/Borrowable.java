package lms.model;

import java.util.List;

/**
 * @author Sam Joyce 041175029
 */
public interface Borrowable {

	void registerObserver(RecordObserver observer);
	
	void removeObserver(RecordObserver observer);
	
	void notifyObservers(Record rec);
	
	void addRecord(int userID, Events event);
	
	Record getRecord(int index);
	
	void setHistory(List<Record> history);
	
	List<Record> getHistory();
}
