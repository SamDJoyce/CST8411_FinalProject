
package lms.importer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import lms.model.Book;

class CsvBookReaderTest {

    @TempDir
    Path tempDir;

    private CsvBookReader reader;

    @BeforeEach
    void setUp() {
        reader = new CsvBookReader();
    }

    // Helper method to create temporary CSV files
    private Path createCsv(String content) throws IOException {

        Path csvPath = tempDir.resolve("test-books.csv");

        Files.writeString(csvPath, content);

        return csvPath;
    }

    @Test
    void read_ValidCsv_ReturnsBooks() throws IOException {

        // Arrange
        String csv = """
                isbn,title,author,publisher,categories,publication_year
                9780140328721,Matilda,Roald Dahl,Penguin Books,Fantasy,1988
                """;

        Path csvPath = createCsv(csv);

        // Act
        List<Book> books = reader.read(csvPath);

        // Assert
        assertEquals(1, books.size());

        Book book = books.get(0);

        assertEquals("9780140328721", book.getIsbn());
        assertEquals("Matilda", book.getTitle());
        assertEquals("Roald Dahl", book.getAuthor());
        assertEquals("Penguin Books", book.getPublisher());
        assertEquals(Set.of("Fantasy"), book.getCategories());
        assertEquals(1988, book.getPublicationYear());
    }

    @Test
    void read_MultipleRows_ReturnsAllBooks() throws IOException {

        // Arrange
        String csv = """
                isbn,title,author,publisher,categories,publication_year
                9780140328721,Matilda,Roald Dahl,Penguin Books,Fantasy,1988
                9780140328738,The Hobbit,J.R.R. Tolkien,HarperCollins,Fantasy,1937
                9780140328745,Animal Farm,George Orwell,Penguin Books,Fiction,1945
                """;

        Path csvPath = createCsv(csv);

        // Act
        List<Book> books = reader.read(csvPath);

        // Assert
        assertEquals(3, books.size());

        assertEquals("Matilda", books.get(0).getTitle());
        assertEquals("The Hobbit", books.get(1).getTitle());
        assertEquals("Animal Farm", books.get(2).getTitle());
    }

    @Test
    void read_DuplicateIsbn_CreatesSeparateBooks() throws IOException {

        // Arrange
        String csv = """
                isbn,title,author,publisher,categories,publication_year
                9780140328721,Matilda,Roald Dahl,Penguin Books,Fantasy,1988
                9780140328721,Matilda,Roald Dahl,Penguin Books,Fantasy,1988
                """;

        Path csvPath = createCsv(csv);

        // Act
        List<Book> books = reader.read(csvPath);

        // Assert
        assertEquals(2, books.size());

        assertEquals(
                books.get(0).getIsbn(),
                books.get(1).getIsbn()
        );

        assertTrue(books.get(0) != books.get(1));
    }

    @Test
    void read_QuotedFieldsWithCommas_ParsesCorrectly()
            throws IOException {

        // Arrange
        String csv = """
                isbn,title,author,publisher,categories,publication_year
                9780140328721,"The Lion, the Witch and the Wardrobe",C.S. Lewis,"Harper, Collins",Fantasy,1950
                """;

        Path csvPath = createCsv(csv);

        // Act
        List<Book> books = reader.read(csvPath);

        // Assert
        assertEquals(1, books.size());

        Book book = books.get(0);

        assertEquals(
                "The Lion, the Witch and the Wardrobe",
                book.getTitle()
        );

        assertEquals("Harper, Collins", book.getPublisher());
    }

    @Test
    void read_EmptyRequiredField_ThrowsException()
            throws IOException {

        // Arrange
        String csv = """
                isbn,title,author,publisher,categories,publication_year
                9780140328721,,Roald Dahl,Penguin Books,Fantasy,1988
                """;

        Path csvPath = createCsv(csv);

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> reader.read(csvPath)
        );
    }

    @Test
    void read_InvalidPublicationYear_ThrowsException()
            throws IOException {

        // Arrange
        String csv = """
                isbn,title,author,publisher,categories,publication_year
                9780140328721,Matilda,Roald Dahl,Penguin Books,Fantasy,unknown
                """;

        Path csvPath = createCsv(csv);

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> reader.read(csvPath)
        );
    }

    @Test
    void read_MissingRequiredHeader_ThrowsException()
            throws IOException {

        // Arrange
        String csv = """
                isbn,title,author,publisher,publication_year
                9780140328721,Matilda,Roald Dahl,Penguin Books,1988
                """;

        Path csvPath = createCsv(csv);

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> reader.read(csvPath)
        );
    }

    @Test
    void read_InconsistentNumberOfColumns_ThrowsException()
            throws IOException {

        // Arrange
        String csv = """
                isbn,title,author,publisher,categories,publication_year
                9780140328721,Matilda,Roald Dahl,Penguin Books,Fantasy
                """;

        Path csvPath = createCsv(csv);

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> reader.read(csvPath)
        );
    }

    @Test
    void read_HeaderOnlyCsv_ReturnsEmptyList()
            throws IOException {

        // Arrange
        String csv = """
                isbn,title,author,publisher,categories,publication_year
                """;

        Path csvPath = createCsv(csv);

        // Act
        List<Book> books = reader.read(csvPath);

        // Assert
        assertTrue(books.isEmpty());
    }
}
