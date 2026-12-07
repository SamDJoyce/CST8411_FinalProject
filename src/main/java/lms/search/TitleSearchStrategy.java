package lms.search;

import java.util.List;

import lms.model.Borrowable;
import lms.repository.BorrowableRepository;

/**
 * Searches the DB comparing the provided keyword
 * against the book's <b>Title</b>
 */
public class TitleSearchStrategy implements SearchStrategy {

    private final BorrowableRepository borrowableRepo;

    public TitleSearchStrategy(BorrowableRepository borrowableRepo) {
        this.borrowableRepo = borrowableRepo;
    }

    @Override
    public List<Borrowable> search(String searchTerm) {

        String query = searchTerm.trim().toLowerCase();

        return borrowableRepo.findBooksByTitle(query)
                .stream()
                .map(book -> (Borrowable) book)
                .toList();
        
    }
    
}