package com.leaderboard;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class PlayerDAO {

    private static final Path DATA_DIR = Paths.get("data");
    private static final Path DATA_FILE = DATA_DIR.resolve("players.csv");

    public PlayerDAO() {
        try {
            if (Files.notExists(DATA_DIR)) {
                Files.createDirectories(DATA_DIR);
            }
            if (Files.notExists(DATA_FILE)) {
                // create file with header
                try (BufferedWriter w = Files.newBufferedWriter(DATA_FILE, StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE_NEW)) {
                    w.write("id,name,score");
                    w.newLine();
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Unable to initialize data storage", e);
        }
    }

    private synchronized List<Player> readAll() {
        List<Player> list = new ArrayList<>();
        try (BufferedReader r = Files.newBufferedReader(DATA_FILE, StandardCharsets.UTF_8)) {
            String line = r.readLine(); // header
            while ((line = r.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length >= 3) {
                    try {
                        int id = Integer.parseInt(parts[0]);
                        String name = parts[1];
                        int score = Integer.parseInt(parts[2]);
                        list.add(new Player(id, name, score));
                    } catch (NumberFormatException ex) {
                        // skip malformed line
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Unable to read players data", e);
        }
        return list;
    }

    private synchronized void writeAll(List<Player> players) {
        try (BufferedWriter w = Files.newBufferedWriter(DATA_FILE, StandardCharsets.UTF_8,
                StandardOpenOption.TRUNCATE_EXISTING)) {
            w.write("id,name,score");
            w.newLine();
            for (Player p : players) {
                w.write(String.format("%d,%s,%d", p.getId(), escape(p.getName()), p.getScore()));
                w.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("Unable to write players data", e);
        }
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("\n", "\\n").replace("\r", "\\r");
    }

    public void addPlayer(String name, int score) {
        List<Player> players = readAll();
        int nextId = players.stream().mapToInt(Player::getId).max().orElse(0) + 1;
        Player p = new Player(nextId, name, score);
        players.add(p);
        writeAll(players);
    }

    public Player findPlayerById(int uid) {
        return readAll().stream().filter(p -> p.getId() == uid).findFirst().orElse(null);
    }

    public void updatePlayer(int uid, String uname, int uscore) {
        List<Player> players = readAll();
        Optional<Player> opt = players.stream().filter(p -> p.getId() == uid).findFirst();
        if (opt.isPresent()) {
            Player existing = opt.get();
            existing.setName(uname);
            existing.setScore(uscore);
            writeAll(players);
        }
    }

    public void deletePlayer(int did) {
        List<Player> players = readAll();
        List<Player> updated = players.stream().filter(p -> p.getId() != did).collect(Collectors.toList());
        writeAll(updated);
    }

    public List<Player> getAllPlayers() {
        return readAll();
    }

    public List<Player> getTopPlayers() {
        return readAll().stream().sorted(Comparator.comparingInt(Player::getScore).reversed())
                .limit(10).collect(Collectors.toList());
    }

    public List<Player> findPlayerByName(String input) {
        String lower = input.toLowerCase();
        return readAll().stream().filter(p -> p.getName() != null && p.getName().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

}
