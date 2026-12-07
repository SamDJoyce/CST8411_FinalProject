package lms.search;

import java.util.List;

import lms.model.Borrowable;
import lms.repository.BorrowableRepository;

/**
 * Searches the DB comparing the provided keyword against
 * <b>title, author, isbn, and publisher</b>
 */
public class KeywordSearchStrategy  implements SearchStrategy {

	private final BorrowableRepository borrowableRepo;
	
	public KeywordSearchStrategy(BorrowableRepository borrowableRepo) {
		this.borrowableRepo = borrowableRepo;
	}
	
	@Override
	public List<Borrowable> search(String searchTerm) {
		
        String query = searchTerm.trim().toLowerCase();

        return borrowableRepo.findBooksByKeyword(query)
                .stream()
                .map(book -> (Borrowable) book)
                .toList();
        
	}
}
