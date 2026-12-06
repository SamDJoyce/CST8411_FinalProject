package lms.services;

import java.util.List;

import lms.model.Borrowable;
import lms.search.SearchStrategy;

public interface SearchService {
	
	void setStrategy(SearchStrategy strategy);
	
	List<Borrowable> search(
			String query
	);
}
