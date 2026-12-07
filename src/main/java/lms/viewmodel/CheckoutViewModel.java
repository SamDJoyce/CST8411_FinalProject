
package lms.viewmodel;

import java.util.ArrayList;
import java.util.List;

import lms.checkout.CheckoutBasket;
import lms.model.Book;
import lms.model.User;
import lms.services.CheckoutService;

public class CheckoutViewModel {

    private final CheckoutBasket checkoutBasket;
    private final CheckoutService checkoutService;

    public CheckoutViewModel(
            CheckoutBasket checkoutBasket,
            CheckoutService checkoutService) {

        this.checkoutBasket = checkoutBasket;
        this.checkoutService = checkoutService;
    }

    /**
     * Retrieve the books currently in the basket.
     * 
     * @return List of books currently in the basket
     */
    public List<Book> getBasketBooks() {

        return checkoutBasket.getBasketBooks();
    }

    /**
     * Remove a physical copy from the basket.
     * 
     * @return true if the item was successfully removed
     */
    public boolean removeFromBasket(Long itemId) {

        return checkoutBasket.removeFromBasket(itemId);
    }

    /**
     * @return the number of items in the basket.
     */
    public int getBasketCount() {

        return checkoutBasket.getCountInBasket();
    }

    /**
     * Check out all items currently in the basket.
     *
     * Successfully checked-out items are removed.
     * Failed items remain in the basket.
     *
     * @param user current borrower
     * @return checkout result
     */
    public CheckoutResult checkout(User user) {

        if (user == null) {
            throw new IllegalArgumentException(
                    "A logged-in user is required."
            );
        }

        List<Long> itemIds = checkoutBasket.getBasket();

        int successful = 0;
        List<String> failures = new ArrayList<>();

        for (Long itemId : itemIds) {

            try {

                checkoutService.checkOut(itemId, user);

                checkoutBasket.removeFromBasket(itemId);

                successful++;

            } catch (RuntimeException e) {

                failures.add(
                        "Item " + itemId + ": " + e.getMessage()
                );
            }
        }

        return new CheckoutResult(successful, failures);
    }

    /**
     * Result of processing a checkout basket.
     */
    public record CheckoutResult(
            int successful,
            List<String> failures) {

        public boolean hasFailures() {
            return !failures.isEmpty();
        }
    }
}
