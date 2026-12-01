
package lms.repository;

import java.util.List;
import java.util.Locale;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import lms.model.User;
import lms.services.UserService;

public class UserRepository implements UserService {

    private final SessionFactory sessionFactory;

    // Constructor
    public UserRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    /**
     * Retrieve all User accounts.
     *
     * @return List of all Users.
     */
    @Override
    public List<User> findAll() {
        try (Session session = sessionFactory.openSession()) {

            List<User> users = session.createQuery(
                    "FROM User",
                    User.class
            ).getResultList();

            return users;
        }
    }

    /**
     * Find a User by their database ID.
     *
     * @param id User ID
     * @return User if found, otherwise null.
     */
    @Override
    public User findById(Long id) {

        if (id == null) {
            return null;
        }

        try (Session session = sessionFactory.openSession()) {

            User user = session.find(User.class, id);

            return user;
        }
    }

    /**
     * Find a User account by email.
     *
     * @param email Email address to search for.
     * @return User if found, otherwise null.
     */
    @Override
    public User findByEmail(String email) {

        if (email == null || email.isBlank()) {
            return null;
        }

        String normalizedEmail =
                email.trim().toLowerCase(Locale.ROOT);

        try (Session session = sessionFactory.openSession()) {

            List<User> users = session.createQuery(
                    "FROM User WHERE email = :email",
                    User.class
            )
            .setParameter("email", normalizedEmail)
            .getResultList();

            return users.isEmpty() ? null : users.get(0);
        }
    }

    /**
     * Check whether an email address is already registered.
     *
     * @param email Email address to check.
     * @return true if the email is registered.
     */
    @Override
    public boolean emailIsRegistered(String email) {

        if (email == null || email.isBlank()) {
            return false;
        }

        String normalizedEmail =
                email.trim().toLowerCase(Locale.ROOT);

        try (Session session = sessionFactory.openSession()) {

            Long count = session.createQuery(
                    "SELECT COUNT(u) FROM User u "
                    + "WHERE u.email = :email",
                    Long.class
            )
            .setParameter("email", normalizedEmail)
            .getSingleResult();

            return count > 0;
        }
    }

    /**
     * Save a new User or update an existing User.
     *
     * @param user User to save.
     * @return Saved User with database-generated ID.
     */
    @Override
    public User save(User user) {

        if (user == null) {
            throw new IllegalArgumentException(
                    "User cannot be null."
            );
        }

        Transaction transaction = null;

        try (Session session = sessionFactory.openSession()) {

            transaction = session.beginTransaction();

            User savedUser = session.merge(user);

            transaction.commit();

            return savedUser;

        } catch (RuntimeException e) {

            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }

            throw e;
        }
    }

    /**
     * Delete a User account.
     *
     * @param user User to delete.
     */
    @Override
    public void delete(User user) {

        if (user == null || user.getUserId() == null) {
            return;
        }

        Transaction transaction = null;

        try (Session session = sessionFactory.openSession()) {

            transaction = session.beginTransaction();

            User toDelete = session.find(
                    User.class,
                    user.getUserId()
            );

            if (toDelete != null) {
                session.remove(toDelete);
            }

            transaction.commit();

        } catch (RuntimeException e) {

            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }

            throw e;
        }
    }
}
