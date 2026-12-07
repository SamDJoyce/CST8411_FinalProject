package lms.search;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import lms.model.Book;
import lms.model.Borrowable;
import lms.repository.BorrowableRepository;

class IsbnSearchStrategyTest {

    private BorrowableRepository borrowableRepo;
    private IsbnSearchStrategy strategy;

    @BeforeEach
    void setUp() {
        borrowableRepo = mock(BorrowableRepository.class);
        strategy = new IsbnSearchStrategy(borrowableRepo);
    }

    @Test
    void search_Success() {

        // Arrange
        Book book = mock(Book.class);

        when(borrowableRepo.findBooksByIsbn("9780439708180"))
                .thenReturn(List.of(book));

        // Act
        List<Borrowable> results =
                strategy.search(" 9780439708180 ");

        // Assert
        assertEquals(1, results.size());
        assertSame(book, results.get(0));

        verify(borrowableRepo).findBooksByIsbn("9780439708180");
    }

    @Test
    void search_NoResults_ReturnsEmptyList() {

        // Arrange
        when(borrowableRepo.findBooksByIsbn("0000000000000"))
                .thenReturn(List.of());

        // Act
        List<Borrowable> results =
                strategy.search("0000000000000");

        // Assert
        assertTrue(results.isEmpty());

        verify(borrowableRepo).findBooksByIsbn("0000000000000");
    }
}