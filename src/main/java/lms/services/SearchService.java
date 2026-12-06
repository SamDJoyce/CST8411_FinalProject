package lms.services;

import java.util.List;

import lms.model.Borrowable;

public interface SearchService {
	
	List<Borrowable> search(
			String query
	);
}
