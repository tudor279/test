package org.example.persistence;

import org.example.model.RoundMove;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class RoundMoveRepository {

    public RoundMove save(RoundMove move) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(move);
            tx.commit();
            return move;
        } catch (RuntimeException e) {
            if (tx != null) {
                tx.rollback();
            }
            throw e;
        }
    }

    public List<RoundMove> findByGameId(long gameId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "from RoundMove rm where rm.gameId = :gameId order by rm.roundNum", RoundMove.class)
                    .setParameter("gameId", gameId)
                    .list();
        }
    }

    public List<RoundMove> findByGameIdAndPlayer(long gameId, String alias) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "from RoundMove rm where rm.gameId = :gameId and rm.playerAlias = :alias order by rm.roundNum",
                            RoundMove.class)
                    .setParameter("gameId", gameId)
                    .setParameter("alias", alias)
                    .list();
        }
    }
}
