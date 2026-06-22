package org.example.persistence;

import org.example.model.*;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.io.InputStream;
import java.util.Properties;

public final class HibernateUtil {

    private static final SessionFactory SESSION_FACTORY = buildSessionFactory();

    private HibernateUtil() {
    }

    private static SessionFactory buildSessionFactory() {
        try {
            Properties props = new Properties();
            try (InputStream in = HibernateUtil.class.getClassLoader().getResourceAsStream("database.properties")) {
                if (in != null) {
                    props.load(in);
                }
            }
            props.put("hibernate.connection.url", DatabasePathResolver.resolveJdbcUrl());
            props.put("hibernate.connection.driver_class", "org.sqlite.JDBC");

            Configuration configuration = new Configuration();
            configuration.setProperties(props);
            configuration.addAnnotatedClass(Player.class);
            configuration.addAnnotatedClass(GameConfig.class);
            configuration.addAnnotatedClass(Game.class);
            configuration.addAnnotatedClass(GamePlayer.class);
            configuration.addAnnotatedClass(RoundMove.class);
            return configuration.buildSessionFactory();
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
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
