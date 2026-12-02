package lms.config;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import lms.model.Book;
import lms.model.Borrowable;
import lms.model.Record;
import lms.model.User;

public class HibernateUtil {

    private static final SessionFactory SESSION_FACTORY =
        buildSessionFactory();

    private static SessionFactory buildSessionFactory() {
        try {
            return new Configuration()
            	.addAnnotatedClass(Borrowable.class)
                .addAnnotatedClass(Book.class)
                .addAnnotatedClass(Record.class)
                .addAnnotatedClass(User.class)
                
                .buildSessionFactory();

        } catch (Throwable ex) {
            System.err.println(
                "SessionFactory creation failed: " + ex
            );

            throw new ExceptionInInitializerError(ex);
        }
    }

    public static SessionFactory getSessionFactory() {
        return SESSION_FACTORY;
    }

    public static void shutdown() {
        getSessionFactory().close();
    }
}