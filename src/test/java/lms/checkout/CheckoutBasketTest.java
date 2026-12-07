
package lms.checkout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import lms.model.Book;
import lms.repository.BorrowableRepository;

class CheckoutBasketTest {

    private BorrowableRepository borrowableRepo;
    private CheckoutBasket basket;

    private Book book1;
    private Book book2;

    @BeforeEach
    void setUp() {

        borrowableRepo = mock(BorrowableRepository.class);

        basket = new CheckoutBasket(borrowableRepo);

        book1 = mock(Book.class);
        book2 = mock(Book.class);

        when(book1.getId()).thenReturn(1L);
        when(book2.getId()).thenReturn(2L);

        when(book1.isActive()).thenReturn(true);
        when(book2.isActive()).thenReturn(true);

        when(book1.isCheckedIn()).thenReturn(true);
        when(book2.isCheckedIn()).thenReturn(true);
    }

    // --------------------------------------------------
    // Add to Basket Tests
    // --------------------------------------------------

    @Test
    void addToBasket_AvailableCopy_ReturnsTrue() {

        // Arrange
        when(borrowableRepo.findBooksByIsbn("1234567890"))
                .thenReturn(List.of(book1));

        // Act
        boolean result = basket.addToBasket("1234567890");

        // Assert
        assertTrue(result);
        assertTrue(basket.contains(1L));
        assertEquals(1, basket.getCountInBasket());

        verify(borrowableRepo).findBooksByIsbn("1234567890");
    }

    @Test
    void addToBasket_NoCopiesAvailable_ReturnsFalse() {

        // Arrange
        when(borrowableRepo.findBooksByIsbn("1234567890"))
                .thenReturn(List.of());

        // Act
        boolean result = basket.addToBasket("1234567890");

        // Assert
        assertFalse(result);
        assertTrue(basket.isEmpty());
    }

    @Test
    void addToBasket_AllCopiesCheckedOut_ReturnsFalse() {

        // Arrange
        when(book1.isCheckedIn()).thenReturn(false);

        when(borrowableRepo.findBooksByIsbn("1234567890"))
                .thenReturn(List.of(book1));

        // Act
        boolean result = basket.addToBasket("1234567890");

        // Assert
        assertFalse(result);
        assertTrue(basket.isEmpty());
    }

    @Test
    void addToBasket_InactiveCopy_ReturnsFalse() {

        // Arrange
        when(book1.isActive()).thenReturn(false);

        when(borrowableRepo.findBooksByIsbn("1234567890"))
                .thenReturn(List.of(book1));

        // Act
        boolean result = basket.addToBasket("1234567890");

        // Assert
        assertFalse(result);
        assertTrue(basket.isEmpty());
    }

    @Test
    void addToBasket_SkipsUnavailableCopyAndAddsNextAvailable() {

        // Arrange
        when(book1.isCheckedIn()).thenReturn(false);

        when(borrowableRepo.findBooksByIsbn("1234567890"))
                .thenReturn(List.of(book1, book2));

        // Act
        boolean result = basket.addToBasket("1234567890");

        // Assert
        assertTrue(result);
        assertFalse(basket.contains(1L));
        assertTrue(basket.contains(2L));
    }

    @Test
    void addToBasket_SameEditionTwice_AddsDifferentCopies() {

        // Arrange
        when(borrowableRepo.findBooksByIsbn("1234567890"))
                .thenReturn(List.of(book1, book2));

        // Act
        boolean firstResult = basket.addToBasket("1234567890");
        boolean secondResult = basket.addToBasket("1234567890");

        // Assert
        assertTrue(firstResult);
        assertTrue(secondResult);

        assertTrue(basket.contains(1L));
        assertTrue(basket.contains(2L));

        assertEquals(2, basket.getCountInBasket());
    }

    @Test
    void addToBasket_BlankIsbn_ReturnsFalse() {

        // Act
        boolean result = basket.addToBasket(" ");

        // Assert
        assertFalse(result);
        assertTrue(basket.isEmpty());

        verifyNoInteractions(borrowableRepo);
    }

    @Test
    void addToBasket_NullIsbn_ReturnsFalse() {

        // Act
        boolean result = basket.addToBasket(null);

        // Assert
        assertFalse(result);
        assertTrue(basket.isEmpty());

        verifyNoInteractions(borrowableRepo);
    }

    // --------------------------------------------------
    // Remove from Basket Tests
    // --------------------------------------------------

    @Test
    void removeFromBasket_ExistingItem_ReturnsTrue() {

        // Arrange
        when(borrowableRepo.findBooksByIsbn("1234567890"))
                .thenReturn(List.of(book1));

        basket.addToBasket("1234567890");

        // Act
        boolean result = basket.removeFromBasket(1L);

        // Assert
        assertTrue(result);
        assertFalse(basket.contains(1L));
        assertTrue(basket.isEmpty());
    }

    @Test
    void removeFromBasket_ItemNotInBasket_ReturnsFalse() {

        // Act
        boolean result = basket.removeFromBasket(99L);

        // Assert
        assertFalse(result);
        assertTrue(basket.isEmpty());
    }

    @Test
    void removeFromBasket_NullId_ReturnsFalse() {

        // Act
        boolean result = basket.removeFromBasket(null);

        // Assert
        assertFalse(result);
        assertTrue(basket.isEmpty());
    }

    // --------------------------------------------------
    // Basket Contents Tests
    // --------------------------------------------------

    @Test
    void getBasket_ReturnsItemIds() {

        // Arrange
        when(borrowableRepo.findBooksByIsbn("1234567890"))
                .thenReturn(List.of(book1, book2));

        basket.addToBasket("1234567890");
        basket.addToBasket("1234567890");

        // Act
        List<Long> result = basket.getBasket();

        // Assert
        assertEquals(List.of(1L, 2L), result);
    }

    @Test
    void getBasket_ReturnsUnmodifiableList() {

        // Arrange
        when(borrowableRepo.findBooksByIsbn("1234567890"))
                .thenReturn(List.of(book1));

        basket.addToBasket("1234567890");

        // Act
        List<Long> result = basket.getBasket();

        // Assert
        assertThrows(
                UnsupportedOperationException.class,
                () -> result.add(99L)
        );
    }

    @Test
    void getBasketBooks_ReturnsCorrespondingBooks() {

        // Arrange
        when(borrowableRepo.findBooksByIsbn("1234567890"))
                .thenReturn(List.of(book1, book2));

        when(borrowableRepo.findById(1L)).thenReturn(book1);
        when(borrowableRepo.findById(2L)).thenReturn(book2);

        basket.addToBasket("1234567890");
        basket.addToBasket("1234567890");

        // Act
        List<Book> result = basket.getBasketBooks();

        // Assert
        assertEquals(2, result.size());
        assertSame(book1, result.get(0));
        assertSame(book2, result.get(1));
    }

    @Test
    void getBasketBooks_EmptyBasket_ReturnsEmptyList() {

        // Act
        List<Book> result = basket.getBasketBooks();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(borrowableRepo, never()).findById(anyLong());
    }

    // --------------------------------------------------
    // Empty Basket Tests
    // --------------------------------------------------

    @Test
    void emptyBasket_RemovesAllItems() {

        // Arrange
        when(borrowableRepo.findBooksByIsbn("1234567890"))
                .thenReturn(List.of(book1, book2));

        basket.addToBasket("1234567890");
        basket.addToBasket("1234567890");

        // Act
        basket.emptyBasket();

        // Assert
        assertTrue(basket.isEmpty());
        assertEquals(0, basket.getCountInBasket());
        assertTrue(basket.getBasket().isEmpty());
    }

    @Test
    void getCountInBasket_EmptyBasket_ReturnsZero() {

        // Act
        int result = basket.getCountInBasket();

        // Assert
        assertEquals(0, result);
    }

    @Test
    void isEmpty_BasketContainsItems_ReturnsFalse() {

        // Arrange
        when(borrowableRepo.findBooksByIsbn("1234567890"))
                .thenReturn(List.of(book1));

        basket.addToBasket("1234567890");

        // Act
        boolean result = basket.isEmpty();

        // Assert
        assertFalse(result);
    }
}
