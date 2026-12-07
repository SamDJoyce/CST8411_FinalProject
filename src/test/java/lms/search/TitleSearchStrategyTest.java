package lms.search;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import lms.model.Book;
import lms.model.Borrowable;
import lms.repository.BorrowableRepository;

class TitleSearchStrategyTest {

    private BorrowableRepository borrowableRepo;
    private TitleSearchStrategy strategy;

    @BeforeEach
    void setUp() {
        borrowableRepo = mock(BorrowableRepository.class);
        strategy = new TitleSearchStrategy(borrowableRepo);
    }

    @Test
    void search_Success() {

        // Arrange
        Book book = mock(Book.class);

        when(borrowableRepo.findBooksByTitle("dune"))
                .thenReturn(List.of(book));

        // Act
        List<Borrowable> results = strategy.search(" Dune ");

        // Assert
        assertEquals(1, results.size());
        assertSame(book, results.get(0));

        verify(borrowableRepo).findBooksByTitle("dune");
    }

    @Test
    void search_NoResults_ReturnsEmptyList() {

        // Arrange
        when(borrowableRepo.findBooksByTitle("unknown"))
                .thenReturn(List.of());

        // Act
        List<Borrowable> results = strategy.search("Unknown");

        // Assert
        assertTrue(results.isEmpty());

        verify(borrowableRepo).findBooksByTitle("unknown");
    }
}