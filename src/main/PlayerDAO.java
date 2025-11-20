package main;

import java.util.List;

import main.java.com.leaderboard.Player;

public interface PlayerDAO {

    // Add player
    /**
     * @param name
     * @param score
     */
    void addPlayer(String name, int score);

    // Update player
    void updatePlayer(int id, String name, int score);

    // Delete player
    void deletePlayer(int id);

    // Get all players
    List<Player> getAllPlayers();

    // Get top players by score (DESC)
    List<Player> getTopPlayers();

    // Find by ID
    Player findPlayerById(int id);

    // Find by name
    List<Player> findPlayerByName(String name);

}