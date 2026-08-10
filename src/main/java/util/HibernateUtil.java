package util;

import model.Event;
import model.File;
import model.User;
import org.flywaydb.core.Flyway;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class HibernateUtil {

    private static final String URL;
    private static final String USERNAME;
    private static final String PASSWORD;

    static {
        URL = AppConfig.get("url");
        USERNAME = AppConfig.get("user");
        PASSWORD = AppConfig.get("password");
    }

    private static SessionFactory sessionFactory;

    public static synchronized SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            migrate();

            Configuration configuration = getConfiguration();

             configuration.addAnnotatedClass(User.class);
             configuration.addAnnotatedClass(Event.class);
             configuration.addAnnotatedClass(File.class);

            sessionFactory = configuration.buildSessionFactory();
        }
        return sessionFactory;
    }

    private static void migrate() {
        Flyway.configure()
                .dataSource(URL, USERNAME, PASSWORD)
                .load()
                .migrate();
    }

    private static Configuration getConfiguration() {
        Configuration configuration = new Configuration();

        configuration.setProperty("hibernate.connection.url", URL);
        configuration.setProperty("hibernate.connection.username", USERNAME);
        configuration.setProperty("hibernate.connection.password", PASSWORD);
        configuration.setProperty("hibernate.dialect", "org.hibernate.dialect.MySQLDialect");
        configuration.setProperty("hibernate.hbm2ddl.auto", "none");
        configuration.setProperty("hibernate.generate_statistics", "true");
        configuration.setProperty("hibernate.show_sql", "true");
        configuration.setProperty("hibernate.format_sql", "true");
        return configuration;
    }
}
