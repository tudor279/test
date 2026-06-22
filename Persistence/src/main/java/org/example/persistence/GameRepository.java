package org.example.persistence;

import org.example.model.Game;
import org.example.model.GamePlayer;
import org.example.model.GameStatus;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Optional;

public class GameRepository {

    public Game save(Game game) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            if (game.getId() == null) {
                session.persist(game);
            } else {
                game = session.merge(game);
            }
            tx.commit();
            return game;
        } catch (RuntimeException e) {
            if (tx != null) {
                tx.rollback();
            }
            throw e;
        }
    }

    public Optional<Game> findById(long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return Optional.ofNullable(session.get(Game.class, id));
        }
    }

    public GamePlayer addPlayer(GamePlayer gamePlayer) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(gamePlayer);
            tx.commit();
            return gamePlayer;
        } catch (RuntimeException e) {
            if (tx != null) {
                tx.rollback();
            }
            throw e;
        }
    }

    public GamePlayer updatePlayer(GamePlayer gamePlayer) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            GamePlayer merged = session.merge(gamePlayer);
            tx.commit();
            return merged;
        } catch (RuntimeException e) {
            if (tx != null) {
                tx.rollback();
            }
            throw e;
        }
    }

    public Optional<GamePlayer> findPlayerInGame(long gameId, String alias) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            GamePlayer gp = session.createQuery(
                            "from GamePlayer gp where gp.gameId = :gameId and gp.alias = :alias", GamePlayer.class)
                    .setParameter("gameId", gameId)
                    .setParameter("alias", alias)
                    .uniqueResult();
            return Optional.ofNullable(gp);
        }
    }

    public List<GamePlayer> findPlayersByGame(long gameId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "from GamePlayer gp where gp.gameId = :gameId order by gp.joinOrder", GamePlayer.class)
                    .setParameter("gameId", gameId)
                    .list();
        }
    }

    public List<Long> findFinishedGameIdsByPlayer(String alias) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "select g.id from Game g, GamePlayer gp " +
                                    "where g.id = gp.gameId and gp.alias = :alias and g.status = :status " +
                                    "order by g.startTime desc",
                            Long.class)
                    .setParameter("alias", alias)
                    .setParameter("status", GameStatus.FINISHED.name())
                    .list();
        }
    }

    public List<Game> findAllFinishedGames() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "from Game g where g.status = :status order by g.startTime desc", Game.class)
                    .setParameter("status", GameStatus.FINISHED.name())
                    .list();
        }
    }
}
