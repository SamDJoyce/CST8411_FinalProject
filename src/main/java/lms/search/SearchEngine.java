package lms.search;

import java.util.List;
import java.util.Objects;

import lms.model.Borrowable;
import lms.services.SearchService;

public class SearchEngine implements SearchService {

    private SearchStrategy strategy;
    

    // Constructor
    public SearchEngine() {}

    public SearchEngine(SearchStrategy strategy) {
    	this.strategy = strategy;
    }
    
    /**
     * Set the active search strategy
     * 
     * @param strategy
     */
    @Override
    public void setStrategy(SearchStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy);
    }

    /**
     * Perform the search with the provided query
     * using the selected strategy.
     */
    @Override
    public List<Borrowable> search(String query) {

        if (query == null 
        ||  query.isBlank()
        ||  strategy == null) {
            return List.of();
        }

        return strategy.search(query.trim());
    }

}