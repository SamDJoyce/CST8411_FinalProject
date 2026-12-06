package lms.search;

import java.util.List;

import lms.model.Borrowable;

public interface SearchStrategy {

    List<Borrowable> search(String searchTerm);
}