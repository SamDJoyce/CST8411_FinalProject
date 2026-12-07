
package lms.dao;

import java.util.List;
import java.util.Objects;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import lms.model.Borrowable;
import lms.model.Events;
import lms.model.Record;
import lms.model.User;
import lms.repository.RecordRepository;

/**
 * 
 */
public class RecordDAO implements RecordRepository {

    private final SessionFactory sessionFactory;

    public RecordDAO(SessionFactory sessionFactory) {
        this.sessionFactory = Objects.requireNonNull(
            sessionFactory,
            "SessionFactory cannot be null."
        );
    }

    @Override
    public List<Record> findAll() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                "FROM Record r "
              + "ORDER BY r.timeStamp ASC",
                Record.class
            ).getResultList();
        }
    }

    @Override
    public Record findById(Long id) {
        if (id == null) {
            return null;
        }

        try (Session session = sessionFactory.openSession()) {
            return session.find(Record.class, id);
        }
    }

    @Override
    public Record save(Record record) {
        Objects.requireNonNull(
        		record, 
        		"Record cannot be null."
        );

        Transaction transaction = null;

        try (Session session = sessionFactory.openSession()) {
            transaction = session.beginTransaction();

            Record savedRecord = session.merge(record);

            transaction.commit();

            return savedRecord;

        } catch (RuntimeException e) {
            if (transaction != null 
            &&  transaction.isActive()) {
                transaction.rollback();
            }

            throw e;
        }
    }
    
    @Override
    public Record save(Record rec, Session session) {
        return session.merge(rec);
    }

    @Override
    public List<Record> getItemRecords(Borrowable item) {

        if (item == null || item.getId() == null) {
            return List.of();
        }

        try (Session session = sessionFactory.openSession()) {

            return session.createQuery(
                "SELECT r FROM Record r "
                + "LEFT JOIN FETCH r.user "
                + "WHERE r.item.id = :itemId "
                + "ORDER BY r.timeStamp ASC",
                Record.class
            )
            .setParameter("itemId", item.getId())
            .getResultList();
        }
    }
    
    @Override
    public List<Record> getItemRecords(Long itemId) {

        if (itemId == null) {
            return List.of();
        }

        try (Session session = sessionFactory.openSession()) {

            return session.createQuery(
                "SELECT r FROM Record r "
                + "LEFT JOIN FETCH r.user "
                + "WHERE r.item.id = :itemId "
                + "ORDER BY r.timeStamp ASC",
                Record.class
            )
            .setParameter("itemId", itemId)
            .getResultList();
        }
    }
 
    @Override
    public List<Record> getUserRecords(User user) {
        if (user == null || user.getUserId() == null) {
            return List.of();
        }

        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                "FROM Record r "
              + "WHERE r.user.userId = :userId "
              + "ORDER BY r.timeStamp ASC",
                Record.class
            )
            .setParameter("userId", user.getUserId())
            .getResultList();
        }
    }
    
    @Override
    public List<Record> getUserRecords(Long userId) {
        if (userId ==null) {
            return List.of();
        }

        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                "FROM Record r "
              + "WHERE r.user.userId = :userId "
              + "ORDER BY r.timeStamp ASC",
                Record.class
            )
            .setParameter("userId", userId)
            .getResultList();
        }
    }

    @Override
    public List<Record> getBorrowedItemRecordsByUser(Long userId) {
        if (userId == null) {
            return List.of();
        }

        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                "SELECT r FROM Record r "
              + "JOIN FETCH r.item "
              + "LEFT JOIN FETCH r.user "
              + "WHERE r.user.userId = :userId "
              + "AND r.event IN (:checkoutEvent, :renewedEvent) "
              + "AND r.item.checkedIn = false "
              + "AND r.recordId = ("
              + "    SELECT MAX(latest.recordId) "
              + "    FROM Record latest "
              + "    WHERE latest.item.id = r.item.id"
              + ") "
              + "ORDER BY r.dueDate ASC",
                Record.class
            )
            .setParameter("userId", userId)
            .setParameter("checkoutEvent", Events.CHECKED_OUT)
            .setParameter("renewedEvent", Events.RENEWED)
            .getResultList();
        }
    }
}
