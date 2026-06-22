package org.example.persistence;

import org.example.model.Player;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.Optional;

public class PlayerRepository {

    public Optional<Player> findByAlias(String alias) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Player player = session.createQuery(
                            "from Player p where p.alias = :alias", Player.class)
                    .setParameter("alias", alias)
                    .uniqueResult();
            return Optional.ofNullable(player);
        }
    }

    public Player save(Player player) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(player);
            tx.commit();
            return player;
        } catch (RuntimeException e) {
            if (tx != null) {
                tx.rollback();
            }
            throw e;
        }
    }
}
