package ma.projet.util;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Builds the SessionFactory from application.properties (no hibernate.cfg.xml).
 */
public final class HibernateUtil {

    private static final SessionFactory SESSION_FACTORY = buildSessionFactory();

    private HibernateUtil() {
    }

    private static SessionFactory buildSessionFactory() {
        Properties properties = new Properties();
        try (InputStream in = HibernateUtil.class.getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (in == null) {
                throw new IllegalStateException("application.properties not found in the classpath");
            }
            properties.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read application.properties", e);
        }

        Configuration configuration = new Configuration();
        configuration.addAnnotatedClass(ma.projet.classes.Categorie.class);
        configuration.addAnnotatedClass(ma.projet.classes.Produit.class);
        configuration.addAnnotatedClass(ma.projet.classes.Commande.class);
        configuration.addAnnotatedClass(ma.projet.classes.LigneCommande.class);

        configuration.setProperty("hibernate.connection.driver_class", properties.getProperty("jdbc.driver"));
        configuration.setProperty("hibernate.connection.url", properties.getProperty("jdbc.url"));
        configuration.setProperty("hibernate.connection.username", properties.getProperty("jdbc.username"));
        configuration.setProperty("hibernate.connection.password", properties.getProperty("jdbc.password", ""));
        configuration.setProperty("hibernate.dialect", properties.getProperty("hibernate.dialect"));
        configuration.setProperty("hibernate.show_sql", properties.getProperty("hibernate.show_sql", "true"));
        configuration.setProperty("hibernate.format_sql", properties.getProperty("hibernate.format_sql", "true"));
        configuration.setProperty("hibernate.hbm2ddl.auto", properties.getProperty("hibernate.hbm2ddl.auto", "update"));

        return configuration.buildSessionFactory();
    }

    public static SessionFactory getSessionFactory() {
        return SESSION_FACTORY;
    }

    public static void shutdown() {
        SESSION_FACTORY.close();
    }
}
