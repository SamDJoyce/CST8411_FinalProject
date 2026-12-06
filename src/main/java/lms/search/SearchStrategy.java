package lms.search;

import java.util.List;

import lms.model.Borrowable;

public interface SearchStrategy {

	void setStrategy(SearchStrategy strategy);
    List<Borrowable> search(String searchTerm);
}