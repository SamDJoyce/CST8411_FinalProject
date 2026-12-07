
package lms.viewmodel;

import java.util.ArrayList;
import java.util.List;

import lms.model.Book;
import lms.model.Record;
import lms.model.User;
import lms.repository.RecordRepository;
import lms.services.CheckoutService;

public class MyBooksViewModel {

    private final RecordRepository recordRepo;
    private final CheckoutService checkoutService;

    public MyBooksViewModel(
            RecordRepository recordRepo,
            CheckoutService checkoutService
    ) {
        this.recordRepo = recordRepo;
        this.checkoutService = checkoutService;
    }

    /**
     * Retrieve books currently checked out by a user.
     */
    public List<Book> getBorrowedBooks(User user) {

        if (user == null) {
            return List.of();
        }

        List<Record> records =
            recordRepo.getBorrowedItemRecordsByUser(user.getUserId());

        List<Book> books = new ArrayList<>();

        for (Record record : records) {
            if (record.getItem() instanceof Book book) {
                books.add(book);
            }
        }

        return books;
    }

    /**
     * Return multiple selected books.
     */
    public ReturnResult returnBooks(List<Long> itemIds, User user) {

        if (user == null) {
            throw new IllegalArgumentException(
                "User cannot be null."
            );
        }

        if (itemIds == null || itemIds.isEmpty()) {
            return new ReturnResult(0, List.of());
        }

        int successful = 0;
        List<String> failures = new ArrayList<>();

        for (Long itemId : itemIds) {
            try {
                checkoutService.checkIn(itemId, user);
                successful++;

            } catch (RuntimeException e) {
                failures.add(
                    "Item " + itemId + ": " + e.getMessage()
                );
            }
        }

        return new ReturnResult(successful, failures);
    }

    public record ReturnResult(
            int successful,
            List<String> failures
    ) {
        public boolean hasFailures() {
            return !failures.isEmpty();
        }
    }
}
