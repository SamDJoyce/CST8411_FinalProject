
package lms.search;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import lms.model.Book;
import lms.model.Borrowable;
import lms.repository.BorrowableRepository;

class KeywordSearchStrategyTest {

    private BorrowableRepository borrowableRepo;
    private KeywordSearchStrategy strategy;

    @BeforeEach
    void setUp() {
        borrowableRepo = mock(BorrowableRepository.class);
        strategy = new KeywordSearchStrategy(borrowableRepo);
    }

    @Test
    void search_Success() {

        // Arrange
        Book book = mock(Book.class);

        when(borrowableRepo.findBooksByKeyword("frank herbert"))
                .thenReturn(List.of(book));

        // Act
        List<Borrowable> results =
                strategy.search(" Frank Herbert ");

        // Assert
        assertEquals(1, results.size());
        assertSame(book, results.get(0));

        verify(borrowableRepo).findBooksByKeyword("frank herbert");
    }

    @Test
    void search_NoResults_ReturnsEmptyList() {

        // Arrange
        when(borrowableRepo.findBooksByKeyword("unknown"))
                .thenReturn(List.of());

        // Act
        List<Borrowable> results =
                strategy.search("Unknown");

        // Assert
        assertTrue(results.isEmpty());

        verify(borrowableRepo).findBooksByKeyword("unknown");
    }

    @Test
    void search_MultipleResults_ReturnsAllBooks() {

        // Arrange
        Book book1 = mock(Book.class);
        Book book2 = mock(Book.class);
        Book book3 = mock(Book.class);

        when(borrowableRepo.findBooksByKeyword("science"))
                .thenReturn(List.of(book1, book2, book3));

        // Act
        List<Borrowable> results =
                strategy.search("Science");

        // Assert
        assertEquals(3, results.size());
        assertSame(book1, results.get(0));
        assertSame(book2, results.get(1));
        assertSame(book3, results.get(2));

        verify(borrowableRepo).findBooksByKeyword("science");
    }
}
