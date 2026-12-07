package lms.search;

import java.util.List;

import lms.model.Borrowable;
import lms.repository.BorrowableRepository;

/**
 * Searches the DB comparing the provided keyword
 * against the book's <b>Categories</b>
 */
public class CategorySearchStrategy implements SearchStrategy {

	private final BorrowableRepository borrowableRepo;
	
	public CategorySearchStrategy(BorrowableRepository borrowableRepo) {
		this.borrowableRepo = borrowableRepo;
	}
	
	@Override
	public List<Borrowable> search(String searchTerm) {
        String query = searchTerm.trim().toLowerCase();

        return borrowableRepo.findBooksByCategory(query)
                .stream()
                .map(book -> (Borrowable) book)
                .toList();
        
	}

}
