package lms.search;

import java.util.List;

import lms.model.Borrowable;
import lms.repository.BorrowableRepository;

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