package org.example.persistence;

import org.example.model.*;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;

public final class SampleDataSeeder {

    private static final Logger LOG = LoggerFactory.getLogger(SampleDataSeeder.class);

    private SampleDataSeeder() {
    }

    public static void seedIfEmpty() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long playerCount = session.createQuery("select count(p) from Player p", Long.class).uniqueResult();
            if (playerCount != null && playerCount > 0) {
                return;
            }

            Transaction tx = session.beginTransaction();
            try {
                for (String alias : List.of("Ana", "Ion", "Maria", "Dan", "Elena")) {
                    session.persist(new Player(alias));
                }

                session.persist(new GameConfig(5, "15,20,3,12,30"));
                session.persist(new GameConfig(5, "10,25,8,5,18"));
                session.persist(new GameConfig(5, "7,14,21,9,16"));
                session.persist(new GameConfig(5, "30,5,10,15,20"));
                session.persist(new GameConfig(5, "12,8,22,4,19"));

                Game finishedGame = new Game();
                finishedGame.setN(1);
                finishedGame.setSelectedConfigId(1L);
                finishedGame.setStatusEnum(GameStatus.FINISHED);
                finishedGame.setCurrentRound(3);
                finishedGame.setStartTime(LocalDateTime.now().minusDays(1));
                finishedGame.setEndTime(LocalDateTime.now().minusDays(1).plusMinutes(5));
                session.persist(finishedGame);
                session.flush();

                GamePlayer gp = new GamePlayer();
                gp.setGameId(finishedGame.getId());
                gp.setAlias("Ana");
                gp.setJoinOrder(1);
                gp.setPosition(4);
                gp.setTotalPoints(42);
                gp.setHasRolled(true);
                gp.setVisitedPositions("2,4,1");
                session.persist(gp);

                session.persist(createMove(finishedGame.getId(), 1, "Ana", 2, 2, -20));
                session.persist(createMove(finishedGame.getId(), 2, "Ana", 3, 5, -30));
                session.persist(createMove(finishedGame.getId(), 3, "Ana", 1, 1, -15));

                tx.commit();
                LOG.info("Date de test inserate in baza de date.");
            } catch (RuntimeException e) {
                tx.rollback();
                throw e;
            }
        }
    }

    private static RoundMove createMove(long gameId, int round, String alias, int roll, int posAfter, int score) {
        RoundMove move = new RoundMove();
        move.setGameId(gameId);
        move.setRoundNum(round);
        move.setPlayerAlias(alias);
        move.setRollValue(roll);
        move.setPositionAfter(posAfter);
        move.setPointsScored(score);
        return move;
    }
}
