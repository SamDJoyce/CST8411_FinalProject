package lms.services;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import lms.model.Book;

public interface BookReaderService {
	List<Book> read(Path csvPath) throws IOException;
}
