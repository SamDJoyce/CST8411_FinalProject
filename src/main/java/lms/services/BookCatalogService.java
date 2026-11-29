package lms.services;

import java.util.HashMap;
import java.util.List;

import lms.model.Book;
import lms.model.BookSummary;
/**
 * @author Sam Joyce 041175029
 * 
 * 
 */
public interface BookCatalogService {
	public Book createBook ( 
			 String isbn,
			 String  title,
			 String  creator,
			 Integer pubDate,
			 Integer origPubDate,
			 String  category,
			 String  seriesName,
			 Integer seriesNum,
			 Integer publisherID,
			 String  binding,
			 String  language );

	public Boolean deleteBook (int itemID);

	public Book updateBook( 
			Integer bookID,
			String  isbn,
			String  title,
			String  creator,
			Integer pubDate,
			Integer origPubDate,
			String  category,
			String  seriesName,
			Integer seriesNum,
			Integer publisherID,
			String  binding,
			String  language,
			Boolean checkedIn );
	
	public void updateBook( Book book );

	public Book getBook (int itemID);
	
	public BookSummary getBookSummary(String isbn);
	
	public BookSummary getBookSummary(int itemID);
	
	public HashMap<Integer, Book> getBooksByISBN(String isbn);
	
	public List<BookSummary> getBooksByTitle(String title);
	
	public List<BookSummary> getBooksByAuthor(String author);
	
	public List<BookSummary> getBooksByBinding(String binding);
	
	public List<BookSummary> getBooksByCat(String category);
	
	public List<BookSummary> getBooksByLanguage(String language);
	
	public List<BookSummary> getBooksBySeries(String series);
	
	public List<BookSummary> getBooksByAny(String searchTerm);
	
	public List<BookSummary> getAllBooksSummary();
	
	public HashMap<Integer, Book> getAllBooks();
	
	public List<Book> getAvailableCopies(String isbn);

	public HashMap<Integer, Book> getCheckedOut();
	
	public int getCountAvailable(String isbn);
	
	public HashMap<String, Integer> getCountByISBN();
	
	public int getCountByISBN(String isbn);
	
	
	
	
	
}
