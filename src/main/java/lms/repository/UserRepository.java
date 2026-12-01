package lms.repository;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import jakarta.persistence.NoResultException;
import jakarta.persistence.NonUniqueResultException;
import lms.model.User;
import lms.services.UserService;


public class UserRepository implements UserService {
	private final SessionFactory sessionFactory;
	
    public UserRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }
	
	@Override
	public List<User> findAll() {
    	try (Session session = sessionFactory.openSession()) {
    		List<User> users = 
    				session.createQuery(
                     "FROM User",
                     User.class
             ).getResultList();
    		 
    		 return users;
    	}
	}

	@Override
	public User findById(Long id) {

        if (id == null) {
            return null;
        }

        try (Session session = sessionFactory.openSession()) {

        	User user =
                session.find(User.class, id);
           
            return user;
        }
	}
	
	/**
	 * Find a User account by email.
	 * 
	 * @field 
	 */
	@Override
	public User findByEmail(String email) {
		try (Session session = sessionFactory.openSession()) {
    		User user = 
    				session.createQuery
    				(
                     "FROM User "
                   + "WHERE email = :email",
                     User.class 
    				)
    				.setParameter("email", email.toLowerCase())
    				.getSingleResult();
    		 
    		 return user;
    	}
	}
	
	@Override
	public boolean emailIsRegistered(String email) {
		try (Session session = sessionFactory.openSession()) {
    		User user = 
    				session.createQuery
    				(
                     "FROM User "
                   + "WHERE email = :email",
                     User.class 
    				)
    				.setParameter("email", email.toLowerCase())
    				.getSingleResult();
    		 // If a single instance is found
    		 return true;
    	} catch (NonUniqueResultException e) {
    		// This should never trigger as emails
    		// are enforced as unique
    		return true;
    	} catch (NoResultException e) {
    		// If the email is not found
    		return false;
    	}
	}

	@Override
	public User save(User user) {
    	Transaction transaction = null;
    	
    	try(Session session = sessionFactory.openSession()){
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

	@Override
	public void delete(User user) {
    	Transaction transaction = null;
    	
    	try (Session session = sessionFactory.openSession()){
    		transaction = session.beginTransaction();
    		User toDelete =
    			    session.find(User.class, user.getUserId());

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
