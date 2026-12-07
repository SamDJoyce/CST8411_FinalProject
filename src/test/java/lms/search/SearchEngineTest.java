package lms.search;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import lms.model.Borrowable;

class SearchEngineTest {

    private SearchStrategy strategy;
    private SearchEngine searchEngine;

    @BeforeEach
    void setUp() {
        strategy = mock(SearchStrategy.class);
        searchEngine = new SearchEngine(strategy);
    }

    @Test
    void search_Success() {

        // Arrange
        Borrowable item = mock(Borrowable.class);

        when(strategy.search("Dune"))
                .thenReturn(List.of(item));

        // Act
        List<Borrowable> results = searchEngine.search("Dune");

        // Assert
        assertEquals(1, results.size());
        assertSame(item, results.get(0));

        verify(strategy).search("Dune");
    }

    @Test
    void setStrategy_UsesNewStrategy() {

        // Arrange
        SearchStrategy newStrategy = mock(SearchStrategy.class);

        Borrowable item = mock(Borrowable.class);

        when(newStrategy.search("Herbert"))
                .thenReturn(List.of(item));

        // Act
        searchEngine.setStrategy(newStrategy);

        List<Borrowable> results = searchEngine.search("Herbert");

        // Assert
        assertEquals(1, results.size());
        assertSame(item, results.get(0));

        verify(newStrategy).search("Herbert");
        verify(strategy, never()).search(anyString());
    }

    @Test
    void search_BlankQuery_ReturnsEmptyList() {

        // Act
        List<Borrowable> results = searchEngine.search("   ");

        // Assert
        assertTrue(results.isEmpty());

        verify(strategy, never()).search(anyString());
    }
}