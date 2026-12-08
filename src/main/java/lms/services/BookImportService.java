package lms.services;

import java.io.IOException;
import java.util.List;

import java.nio.file.Path;
import lms.model.Book;
import lms.model.User;

public interface BookImportService {

	List<Book> importBooks(Path csvPath, User user) throws IOException;
	
}
