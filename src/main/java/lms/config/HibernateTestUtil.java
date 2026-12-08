
package lms.config;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import lms.model.Book;
import lms.model.Borrowable;
import lms.model.Record;
import lms.model.User;

public class HibernateTestUtil {

    private static final SessionFactory SESSION_FACTORY =
            buildSessionFactory();

    private static SessionFactory buildSessionFactory() {

        return new Configuration()
                .addAnnotatedClass(Borrowable.class)
                .addAnnotatedClass(Book.class)
                .addAnnotatedClass(Record.class)
                .addAnnotatedClass(User.class)

                .setProperty(
                        "hibernate.connection.driver_class",
                        "org.h2.Driver"
                )
                .setProperty(
                        "hibernate.connection.url",
                        "jdbc:h2:mem:lms_test;DB_CLOSE_DELAY=-1"
                )
                .setProperty(
                        "hibernate.connection.username",
                        "sa"
                )
                .setProperty(
                        "hibernate.connection.password",
                        ""
                )
                .setProperty(
                        "hibernate.dialect",
                        "org.hibernate.dialect.H2Dialect"
                )
                .setProperty(
                        "hibernate.hbm2ddl.auto",
                        "create-drop"
                )
                .setProperty(
                        "hibernate.show_sql",
                        "false"
                )
                .setProperty(
                        "hibernate.format_sql",
                        "false"
                )
                .buildSessionFactory();
    }

    public static SessionFactory getSessionFactory() {
        return SESSION_FACTORY;
    }

    public static void shutdown() {
        if (SESSION_FACTORY != null && !SESSION_FACTORY.isClosed()) {
            SESSION_FACTORY.close();
        }
    }
}
