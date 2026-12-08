
package lms.importer;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import lms.model.Book;
import lms.services.BookReaderService;

public class CsvBookReader implements BookReaderService{

    private static final Set<String> REQUIRED_HEADERS = Set.of(
            "isbn",
            "title",
            "author",
            "publisher",
            "categories",
            "publication_year"
    );

    @Override
    public List<Book> read(Path csvPath) throws IOException {

        List<Book> books = new ArrayList<>();

        try (
            Reader reader = Files.newBufferedReader(
                    csvPath,
                    StandardCharsets.UTF_8
            );

            CSVParser parser = CSVFormat.DEFAULT.builder()
                    .setHeader()
                    .setSkipHeaderRecord(true)
                    .setTrim(true)
                    .build()
                    .parse(reader)
        ) {

            // Validate CSV headers
            Set<String> headers = parser.getHeaderMap().keySet();

            if (!headers.containsAll(REQUIRED_HEADERS)) {
                throw new IllegalArgumentException(
                        "CSV is missing one or more required headers: "
                        + REQUIRED_HEADERS
                );
            }

            // Convert each CSV record into a Book
            for (CSVRecord record : parser) {

                if (!record.isConsistent()) {
                    throw new IllegalArgumentException(
                            "Invalid number of columns in CSV record "
                            + record.getRecordNumber()
                    );
                }

                try {
                    String isbn = record.get("isbn");
                    String title = record.get("title");
                    String author = record.get("author");
                    String publisher = record.get("publisher");
                    String category = record.get("categories");

                    int publicationYear = Integer.parseInt(
                            record.get("publication_year")
                    );

                    // Validate required fields
                    if (isbn.isBlank()
                    ||  title.isBlank()
                    ||  author.isBlank()
                    ||  publisher.isBlank()
                    ||  category.isBlank()) {

                        throw new IllegalArgumentException(
                                "One or more required fields are empty."
                        );
                    }

                    // Create a new physical book copy
                    Book book = Book.create(
                            isbn,
                            title,
                            author,
                            publisher,
                            Set.of(category),
                            publicationYear
                    );

                    books.add(book);

                } catch (NumberFormatException e) {

                    throw new IllegalArgumentException(
                            "Invalid publication year in CSV record "
                            + record.getRecordNumber(),
                            e
                    );

                } catch (IllegalArgumentException e) {

                    throw new IllegalArgumentException(
                            "Invalid CSV record "
                            + record.getRecordNumber()
                            + ": "
                            + e.getMessage(),
                            e
                    );
                }
            }
        }

        return books;
    }
}
