
package com.Cricket.Team.service;

import com.Cricket.Team.model.Team;
import java.util.List;

public interface TeamService {
    Team createTeam(Team team);
    Team getTeamById(Long id);
    List<Team> getAllTeams();
    Team updateTeam(Long id, Team team);
    void deleteTeam(Long id);
}
