
package lms.handler;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import lms.dao.BorrowableDAO;
import lms.dao.RecordDAO;
import lms.model.Book;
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
        if (book == null) {
            throw new IllegalArgumentException("Book cannot be null.");
        }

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
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Book findById(Long bookId) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Book> findAll() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Record> getBookHistory(Long bookId) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void removeBook(Long bookId, User user) {
		// TODO Auto-generated method stub
		
	}
}
