
package lms.search;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import lms.model.Book;
import lms.model.Borrowable;
import lms.repository.BorrowableRepository;

class AuthorSearchStrategyTest {

    private BorrowableRepository borrowableRepo;
    private AuthorSearchStrategy strategy;

    @BeforeEach
    void setUp() {
        borrowableRepo = mock(BorrowableRepository.class);
        strategy = new AuthorSearchStrategy(borrowableRepo);
    }

    @Test
    void search_Success() {

        // Arrange
        Book book = mock(Book.class);

        when(borrowableRepo.findBooksByAuthor("frank herbert"))
                .thenReturn(List.of(book));

        // Act
        List<Borrowable> results =
                strategy.search(" Frank Herbert ");

        // Assert
        assertEquals(1, results.size());
        assertSame(book, results.get(0));

        verify(borrowableRepo).findBooksByAuthor("frank herbert");
    }

    @Test
    void search_NoResults_ReturnsEmptyList() {

        // Arrange
        when(borrowableRepo.findBooksByAuthor("unknown author"))
                .thenReturn(List.of());

        // Act
        List<Borrowable> results =
                strategy.search("Unknown Author");

        // Assert
        assertTrue(results.isEmpty());

        verify(borrowableRepo).findBooksByAuthor("unknown author");
    }

}
