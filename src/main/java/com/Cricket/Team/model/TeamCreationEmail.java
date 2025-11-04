package com.Cricket.Team.model;

public class TeamCreationEmail {
    private String teamName;
    private String captainName;
    private int playerCount;
    private String creationDate;

    public TeamCreationEmail() {}

    public TeamCreationEmail(String teamName, String captainName, int playerCount, String creationDate) {
        this.teamName = teamName;
        this.captainName = captainName;
        this.playerCount = playerCount;
        this.creationDate = creationDate;
    }

    // Getters and Setters
    public String getTeamName() { return teamName; }
    public void setTeamName(String teamName) { this.teamName = teamName; }

    public String getCaptainName() { return captainName; }
    public void setCaptainName(String captainName) { this.captainName = captainName; }

    public int getPlayerCount() { return playerCount; }
    public void setPlayerCount(int playerCount) { this.playerCount = playerCount; }

    public String getCreationDate() { return creationDate; }
    public void setCreationDate(String creationDate) { this.creationDate = creationDate; }
}