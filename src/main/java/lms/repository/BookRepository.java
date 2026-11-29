package lms.repository;

import java.util.HashMap;
import java.util.List;

import lms.model.Book;
import lms.model.BookSummary;
import lms.services.BookCatalogService;

public class BookRepository implements BookCatalogService {

	@Override
	public Book createBook(
			String 	isbn, 
			String 	title, 
			String 	creator, 
			Integer pubDate, 
			Integer origPubDate,
			String 	category, 
			String 	seriesName, 
			Integer seriesNum, 
			Integer publisherID, 
			String 	binding,
			String 	language) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Boolean deleteBook(int itemID) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Book updateBook(
			Integer bookID, 
			String isbn, 
			String title, 
			String creator, 
			Integer pubDate,
			Integer origPubDate, 
			String category, 
			String seriesName, 
			Integer seriesNum, 
			Integer publisherID,
			String binding, 
			String language, 
			Boolean checkedIn) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void updateBook(Book book) {
		// TODO Auto-generated method stub

	}

	@Override
	public Book getBook(int itemID) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public BookSummary getBookSummary(String isbn) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public BookSummary getBookSummary(int itemID) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public HashMap<Integer, Book> getBooksByISBN(
			String isbn
	) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<BookSummary> getBooksByTitle(
			String title
	) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<BookSummary> getBooksByAuthor(
			String author
	) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<BookSummary> getBooksByBinding(
			String binding
	) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<BookSummary> getBooksByCat(
			String category
	) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<BookSummary> getBooksByLanguage(
			String language
	) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<BookSummary> getBooksBySeries(
			String series
	) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<BookSummary> getBooksByAny(
			String searchTerm
	) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<BookSummary> getAllBooksSummary() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public HashMap<Integer, Book> getAllBooks() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Book> getAvailableCopies(String isbn) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public HashMap<Integer, Book> getCheckedOut() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public int getCountAvailable(String isbn) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public HashMap<String, Integer> getCountByISBN() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public int getCountByISBN(String isbn) {
		// TODO Auto-generated method stub
		return 0;
	}

}
