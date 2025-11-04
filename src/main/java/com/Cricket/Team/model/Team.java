package com.Cricket.Team.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "teams")
public class Team {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "team_id")
    private Long id;

    private String name;
    private String captain;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "team_id")
    private List<Player> players;

    public Team() {
        this.createdAt = LocalDateTime.now();
    }

    public Team(Long id, String name, String captain) {
        this();
        this.id = id;
        this.name = name;
        this.captain = captain;
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCaptain() { return captain; }
    public void setCaptain(String captain) { this.captain = captain; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @JsonProperty // Allow setting players from JSON
    public void setPlayers(List<Player> players) {
        this.players = players;
        if (players != null) {
            for (Player player : players) {
                player.setTeam(this);
            }
        }
    }
    //@JsonIgnore // Still ignore when serializing to avoid circular reference
    public List<Player> getPlayers() { return players; }
}