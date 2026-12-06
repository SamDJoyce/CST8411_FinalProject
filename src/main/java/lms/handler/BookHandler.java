
package lms.handler;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import lms.dao.BorrowableDAO;
import lms.dao.RecordDAO;
import lms.model.Book;
import lms.model.Borrowable;
import lms.model.Events;
import lms.model.Record;
import lms.model.User;
import lms.services.BookService;

public class BookHandler implements BookService {

    private final SessionFactory sessionFactory;
    private final BorrowableDAO borrowableRepo;
    private final RecordDAO recordRepo;

    public BookHandler(
            SessionFactory       sessionFactory,
            BorrowableDAO borrowableRepo,
            RecordDAO     recordRepo) {

        this.sessionFactory = sessionFactory;
        this.borrowableRepo = borrowableRepo;
        this.recordRepo     = recordRepo;
    }

    @Override
    public Book addBook(Book book, User user) {
        
    	// Null check arguments
    	if (book == null) {
            throw new IllegalArgumentException("Book cannot be null.");
        }
        
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null.");
        }

        
        // Begin transaction
        Transaction transaction = null;

        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();

            // Save the new book.
            Book savedBook = (Book) borrowableRepo.save(book, session);

            // Create and save its initial audit record.
            Record record = savedBook.addRecord(user, Events.ITEM_ADDED);
            recordRepo.save(record, session);

            transaction.commit();

            return savedBook;

        } catch (RuntimeException e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }

            throw e;
        }
    }

	@Override
	public Book updateBook(Book book, User user) {
		// Null check arguments
		if (book == null) {
			throw new IllegalArgumentException(
					"Book cannot be null."
			);
		}
		
		if (user == null) {
			throw new IllegalArgumentException(
					"User cannot be null."
			);
		}
		
		Transaction transaction = null;
		
		try (Session session = sessionFactory.openSession()){
			transaction = session.beginTransaction();
			
			// Save the updated book
			Book updatedBook = (Book) borrowableRepo.save(book, session);
			// Create a record of the update
			Record record = updatedBook.addRecord(user, Events.UPDATED);
			// Save the update record
			recordRepo.save(record, session);
			
			transaction.commit();
			
			return updatedBook;
		}  catch (RuntimeException e) {
    		if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw e;
    	}
	}

	@Override
	public Book findBookById(Long bookId) {
		// Null check bookId
		if (bookId == null){
			throw new IllegalArgumentException(
					"Book ID cannot be null."
			);
		}
		
		// Retrieve the item matching the ID
		Borrowable item = borrowableRepo.findById(bookId);
		
		// Verify retrieved item is a Book
		if (item == null) {
		    throw new IllegalArgumentException(
		    		"Book could not be retrieved."
		    );
		}

		if (!(item instanceof Book)) {
		    throw new IllegalArgumentException(
		    		"Retrieved item is not a book."
		    );
		}
		
		return (Book) item;
	}
	
	@Override
	public List<Book> findBooksByIsbn(String isbn) {
		List<Book> allBooks = findAllBooks();
		List<Book> matchingBooks = new ArrayList<>();
		
		for (Book book : allBooks) {
			if (book.getIsbn().equalsIgnoreCase(isbn)) {
				matchingBooks.add(book);
			}
		}
		
		return matchingBooks;
	}

	@Override
	public List<Book> findAllBooks() {
		List<Borrowable> items = borrowableRepo.findAll();
		List<Book> books = new ArrayList<>();
		
		// Retrieve books from the list of all items
		for (Borrowable item : items) {
			if (item instanceof Book book) {
				books.add(book);
			}
		}
		
		return books;
	}

	@Override
	public List<Record> getBookHistory(Long bookId) {
		// Null check bookId
		if (bookId == null){
			throw new IllegalArgumentException(
					"Book ID cannot be null."
			);
		}
		
		return recordRepo.getItemRecords(bookId);
	}

	@Override
	public Record removeBook(Long bookId, User user) {
		// Null check arguments
		if (bookId == null) {
			throw new IllegalArgumentException(
					"Book ID cannot be null."
			);
		}
		
		if (user == null) {
			throw new IllegalArgumentException(
					"User cannot be null."
			);
		}
		
		Transaction transaction = null;
		
		try (Session session = sessionFactory.openSession()) {
			
			transaction = session.beginTransaction();
			
			Borrowable item = borrowableRepo.findById(bookId, session);

			if (item == null) {
			    throw new IllegalArgumentException(
			    		"Book could not be retrieved."
			    );
			}

			if (!(item instanceof Book book)) {
			    throw new IllegalArgumentException(
			    		"Retrieved item is not a book."
			    );
			}
			
			// Deactivate book but do not delete it.
			book.setActive(false);
			Record record = book.addRecord(user, Events.ITEM_REMOVED);
			
			// Save the deactivated book
			borrowableRepo.save(book, session);
			// Save the deactivation record
			Record savedRecord = recordRepo.save(record, session);
			
			transaction.commit();
			
			return savedRecord;
			
		} catch (RuntimeException e) {
    		if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw e;
		}
	}
	
	@Override
	public Record markBookDamaged(Long bookId, User user) {
		
		// Null check arguments
	    if (bookId == null) {
	        throw new IllegalArgumentException("Book ID cannot be null.");
	    }

	    if (user == null) {
	        throw new IllegalArgumentException("User cannot be null.");
	    }

	    Transaction transaction = null;

	    try (Session session = sessionFactory.openSession()) {
	        transaction = session.beginTransaction();

	        Borrowable item = borrowableRepo.findById(bookId, session);

	        if (item == null) {
	            throw new IllegalArgumentException(
	            		"Book could not be retrieved."
	            );
	        }

	        if (!(item instanceof Book book)) {
	            throw new IllegalArgumentException(
	            		"Retrieved item is not a book."
	            );
	        }

	        Record record = book.addRecord(user, Events.DAMAGED);
	        Record savedRecord = recordRepo.save(record, session);

	        transaction.commit();
	        return savedRecord;

	    } catch (RuntimeException e) {
	        if (transaction != null && transaction.isActive()) {
	            transaction.rollback();
	        }
	        throw e;
	    }
	}
	
	@Override
	public Record markBookLost(Long bookId, User user) {
		// Null check arguments
	    if (bookId == null) {
	        throw new IllegalArgumentException(
	        		"Book ID cannot be null."
	        );
	    }

	    if (user == null) {
	        throw new IllegalArgumentException(
	        		"User cannot be null."
	        );
	    }
	    
	    Transaction transaction = null;

	    try (Session session = sessionFactory.openSession()) {
	        transaction = session.beginTransaction();

	        Borrowable item = borrowableRepo.findById(bookId, session);

	        if (item == null) {
	            throw new IllegalArgumentException(
	            		"Book could not be retrieved."
	            );
	        }

	        if (!(item instanceof Book book)) {
	            throw new IllegalArgumentException(
	            		"Retrieved item is not a book."
	            );
	        }

	        // Generate records for Lost, Inactive, 
	        // then mark the book inactive
	        Record lostRecord = book.addRecord(user, Events.LOST);
	        Record removedRecord = book.addRecord(user,Events.ITEM_REMOVED);
	        book.setActive(false);
	        
	        // Save the modified book
	        borrowableRepo.save(book, session);
	        
	        // Save the generated records
	        Record savedRecord = recordRepo.save(lostRecord, session);
	        recordRepo.save(removedRecord, session);
	        
	        transaction.commit();
	        
	        // Return the LOST record
	        return savedRecord;

	    } catch (RuntimeException e) {
	        if (transaction != null && transaction.isActive()) {
	            transaction.rollback();
	        }
	        throw e;
	    }
	}
}
