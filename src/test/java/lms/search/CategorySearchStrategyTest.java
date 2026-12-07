package lms.search;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import lms.model.Book;
import lms.model.Borrowable;
import lms.repository.BorrowableRepository;

class CategorySearchStrategyTest {

    private BorrowableRepository borrowableRepo;
    private CategorySearchStrategy strategy;

    @BeforeEach
    void setUp() {
        borrowableRepo = mock(BorrowableRepository.class);
        strategy = new CategorySearchStrategy(borrowableRepo);
    }

    @Test
    void search_Success() {

        // Arrange
        Book book = mock(Book.class);

        when(borrowableRepo.findBooksByCategory("science fiction"))
                .thenReturn(List.of(book));

        // Act
        List<Borrowable> results =
                strategy.search(" Science Fiction ");

        // Assert
        assertEquals(1, results.size());
        assertSame(book, results.get(0));

        verify(borrowableRepo).findBooksByCategory("science fiction");
    }

    @Test
    void search_NoResults_ReturnsEmptyList() {

        // Arrange
        when(borrowableRepo.findBooksByCategory("unknown"))
                .thenReturn(List.of());

        // Act
        List<Borrowable> results =
                strategy.search("Unknown");

        // Assert
        assertTrue(results.isEmpty());

        verify(borrowableRepo).findBooksByCategory("unknown");
    }
}