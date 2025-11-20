package com.leaderboard;

import java.util.List;

import javax.management.Query;

import main.java.com.leaderboard.HibernateUtil;
import main.java.com.leaderboard.Player;
import main.java.com.leaderboard.Session;
import main.java.com.leaderboard.Transaction;

public class PlayerDAO implements PlayerDAO {

    // Add player
    /**
     * @param name
     * @param score
     */
    public void addPlayer(String name, int score) {
        Transaction tx = null;
        try (Session session = ((Object) HibernateUtil.getSessionFactory()).openSession()) {
            tx = session.beginTransaction();

            Player player = new Player(name, score);
            session.persist(player);

            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    // Update player
    public void updatePlayer(int id, String name, int score) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            Player player = session.get(Player.class, id);
            if (player != null) {
                player.setName(name);
                player.setScore(score);
                session.merge(player);
            }

            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    // Delete player
    public void deletePlayer(int id) {
        Transaction tx = null;
        try (Session session = ((Object) HibernateUtil.getSessionFactory()).openSession()) {
            tx = session.beginTransaction();

            Player player = session.get(Player.class, id);
            if (player != null) {
                session.remove(player);
            }

            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    // Get all players
    @Override
    public List<Player> getAllPlayers() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Player", Player.class).list();
        }
    }

    // Get top players by score (DESC)
    public List<Player> getTopPlayers() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Player p order by p.score desc", Player.class).list();
        }
    }

    // Find by ID
    public Player findPlayerById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(Player.class, id);
        }
    }

    // Find by name
    public List<Player> findPlayerByName(String name) {
        try (Session session = ((Object) HibernateUtil.getSessionFactory()).openSession()) {
            Query<Player> query = session.createQuery(
                "from Player p where p.name like :n", Player.class
            );
            query.setParameter("n", "%" + name + "%");

            return query.list();
        }
    }

    @Override
    public String toString() {
        return "PlayerDAO []";
    }
}
