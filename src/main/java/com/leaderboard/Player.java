package com.leaderboard;

   // <-- change this to your actual package



@Entity
@Table(name = "players")  // your MySQL table name
public class Player {

    /**
     *
     */
    @Id
    @Column(name = "id", nullable = false, length = 0)
    private int id;

    public Player(int id, String name, int score) {
        this.id = id;
        this.name = name;
        this.score = score;
    }

    public void setId(int id) {
        this.id = id;
    }

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "score", nullable = false, length = 0)
    private int score;

    // Default constructor required by Hibernate
    public Player() {}

    public Player(String name, int score) {
        this.name = name;
        this.score = score;
    }

    public int getId() { 
        return id; 
    }

    public String getName() { 
        return name; 
    }

    public int getScore() { 
        return score; 
    }

    public void setName(String name) { 
        this.name = name; 
    }

    public void setScore(int score) { 
        this.score = score; 
    }
}
