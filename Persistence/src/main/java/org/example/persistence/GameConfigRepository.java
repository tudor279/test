package org.example.persistence;

import org.example.model.GameConfig;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

public class GameConfigRepository {

    public List<GameConfig> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from GameConfig", GameConfig.class).list();
        }
    }

    public Optional<GameConfig> findById(long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return Optional.ofNullable(session.get(GameConfig.class, id));
        }
    }

    public Optional<GameConfig> findRandom() {
        List<GameConfig> all = findAll();
        if (all.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(all.get(ThreadLocalRandom.current().nextInt(all.size())));
    }

    public GameConfig save(GameConfig config) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(config);
            tx.commit();
            return config;
        } catch (RuntimeException e) {
            if (tx != null) {
                tx.rollback();
            }
            throw e;
        }
    }

    public GameConfig update(GameConfig config) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            GameConfig merged = session.merge(config);
            tx.commit();
            return merged;
        } catch (RuntimeException e) {
            if (tx != null) {
                tx.rollback();
            }
            throw e;
        }
    }

    public void deleteById(long id) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            GameConfig config = session.get(GameConfig.class, id);
            if (config != null) {
                session.remove(config);
            }
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null) {
                tx.rollback();
            }
            throw e;
        }
    }
}
