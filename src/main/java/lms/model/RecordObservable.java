package lms.model;

import java.util.List;

/**
 * @author Sam Joyce 041175029
 */
public interface RecordObservable {

	void registerObserver(RecordObserver observer);
	
	void removeObserver(RecordObserver observer);
	
	void notifyObservers(Record rec);
	
	void addRecord(Long userID, Events event);
	
	Record getRecord(int index);
	
	void setHistory(List<Record> history);
	
	List<Record> getHistory();
}
