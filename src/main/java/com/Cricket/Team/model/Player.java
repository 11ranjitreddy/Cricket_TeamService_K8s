package com.Cricket.Team.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

@Entity
@Table(name = "players")
public class Player {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "player_id")
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private Role role;

    @ManyToOne
    @JoinColumn(name = "team_id")
    @JsonIgnore
    private Team team;

    public enum Role {
        BATSMAN, BOWLER, ALL_ROUNDER, WICKET_KEEPER
    }

    public Player() {}

    // Constructor without team for JSON deserialization
    public Player(String name, Role role) {
        this.name = name;
        this.role = role;
    }

    public Player(Long id, String name, Role role) {
        this.id = id;
        this.name = name;
        this.role = role;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    @JsonIgnore
    public Team getTeam() { return team; }

    @JsonProperty
    public void setTeam(Team team) { this.team = team; }
}