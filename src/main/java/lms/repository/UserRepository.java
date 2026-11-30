package lms.repository;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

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
