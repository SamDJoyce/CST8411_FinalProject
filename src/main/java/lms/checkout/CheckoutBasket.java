
package lms.checkout;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import lms.model.Book;
import lms.model.Borrowable;
import lms.repository.BorrowableRepository;

/**
 * A container for physical items selected by a user
 * for checkout.
 *
 * Items remain in the basket until removed or checked out.
 *
 * @author Sam Joyce 041175029
 */
public class CheckoutBasket {

    // Stores the IDs of physical copies in the basket.
    private final Set<Long> basket = new LinkedHashSet<>();

    private final BorrowableRepository borrowableRepo;

    public CheckoutBasket(BorrowableRepository borrowableRepo) {
        if (borrowableRepo == null) {
            throw new IllegalArgumentException(
                    "Borrowable repository cannot be null."
            );
        }

        this.borrowableRepo = borrowableRepo;
    }

    /**
     * Add the first available physical copy of an edition
     * to the basket.
     *
     * @param isbn ISBN of the selected edition
     * @return true if a copy was successfully added
     */
    public boolean addToBasket(String isbn) {

        if (isbn == null 
        ||  isbn.isBlank()) {
            return false;
        }

        // Retrieve all physical copies of the selected edition.
        List<Book> books = borrowableRepo.findBooksByIsbn(isbn.trim());

        // Find the first active, checked-in copy not already
        // present in the basket.
        for (Book book : books) {

            if (book.isActive()
            &&  book.isCheckedIn()
            && !basket.contains(book.getId())) {

                basket.add(book.getId());
                return true;
            }
        }

        // No available copies.
        return false;
    }

    /**
     * Remove a physical copy from the basket.
     *
     * @param itemId ID of the physical copy
     * @return true if the item was removed
     */
    public boolean removeFromBasket(Long itemId) {

        if (itemId == null) {
            return false;
        }

        return basket.remove(itemId);
    }

    /**
     * Check whether a physical copy is already in the basket.
     * 
     * @return true if the item is present
     */
    public boolean contains(Long itemId) {
        return basket.contains(itemId);
    }

    /**
     * Return the IDs currently stored in the basket.
     */
    public List<Long> getBasket() {
        return Collections.unmodifiableList(
                new ArrayList<>(basket)
        );
    }

    /**
     * Retrieve the Book objects corresponding to the
     * physical copies in the basket.
     * 
     * @return List of Books present in the basket
     */
    public List<Book> getBasketBooks() {

        List<Book> basketBooks = new ArrayList<>();

        for (Long itemId : basket) {

            Borrowable item = borrowableRepo.findById(itemId);

            if (item instanceof Book book) {
                basketBooks.add(book);
            }
        }

        return basketBooks;
    }

    /**
     * Remove all items from the basket.
     */
    public void emptyBasket() {
        basket.clear();
    }

    /**
     * Check whether the basket is empty.
     */
    public boolean isEmpty() {
        return basket.isEmpty();
    }

    /**
     * Return the number of physical copies in the basket.
     */
    public int getCountInBasket() {
        return basket.size();
    }
    
    public static CheckoutBasket create(BorrowableRepository borrowableRepo) {
    	return new CheckoutBasket(borrowableRepo);
    }
}
