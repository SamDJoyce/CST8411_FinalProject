package lms.services;

import java.util.List;

public interface SearchService {
	List<Record> search(String searchTerm);
}
