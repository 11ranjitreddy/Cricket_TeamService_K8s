package com.Cricket.Team.service;

import com.Cricket.Team.model.Team;
import com.Cricket.Team.model.Player;
import com.Cricket.Team.model.TeamCreationEmail;
import com.Cricket.Team.repository.TeamRepository;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class TeamServiceImpl implements TeamService {

    private static final Logger logger = LoggerFactory.getLogger(TeamServiceImpl.class);

    private final TeamRepository teamRepository;
    private final RabbitTemplate rabbitTemplate;
    private final JavaMailSender mailSender;

    @Value("${team.notification.email:admin@cricketmanager.com}")
    private String fixedEmailAddress;

    public TeamServiceImpl(TeamRepository teamRepository, RabbitTemplate rabbitTemplate, JavaMailSender mailSender) {
        this.teamRepository = teamRepository;
        this.rabbitTemplate = rabbitTemplate;
        this.mailSender = mailSender;
    }

    @Override
    public Team createTeam(Team team) {
        // Link each player to the team to avoid detached entity errors
        if (team.getPlayers() != null) {
            for (Player player : team.getPlayers()) {
                player.setTeam(team);
                // Ensure new player IDs are null for new entities
                player.setId(null);
            }
        }

        Team savedTeam = teamRepository.save(team);

        // Send email notification (with fallback)
        sendTeamCreationNotification(savedTeam);

        return savedTeam;
    }

    private void sendTeamCreationNotification(Team team) {
        try {
            // Use current time if createdAt is null
            String creationDate = team.getCreatedAt() != null
                    ? team.getCreatedAt().toString()
                    : LocalDateTime.now().toString();

            TeamCreationEmail emailRequest = new TeamCreationEmail(
                    team.getName(),
                    team.getCaptain(),
                    team.getPlayers() != null ? team.getPlayers().size() : 0,
                    creationDate
            );

            // Try RabbitMQ first
            rabbitTemplate.convertAndSend("team_creation_queue", emailRequest);
            logger.info("Team creation notification sent via RabbitMQ");

        } catch (AmqpException e) {
            logger.warn("RabbitMQ not available, sending email directly: {}", e.getMessage());
            // Fallback: Send email directly
            sendEmailDirectly(team);
        } catch (Exception e) {
            logger.error("Error in team creation notification: {}", e.getMessage());
            // Don't break team creation if notification fails
        }
    }

    private void sendEmailDirectly(Team team) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(fixedEmailAddress);
            message.setSubject("New Team Created: " + team.getName());
            message.setText(createEmailContent(team));

            mailSender.send(message);
            logger.info("Team creation email sent directly to: {}", fixedEmailAddress);
        } catch (Exception e) {
            logger.error("Failed to send team creation email: {}", e.getMessage());
            // Don't throw exception - email failure shouldn't break team creation
        }
    }

    private String createEmailContent(Team team) {
        // Safe date formatting
        String creationDate = team.getCreatedAt() != null
                ? team.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                : LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        return String.format(
                "NEW TEAM CREATION NOTIFICATION\n\n" +
                        "A new cricket team has been registered in the system:\n\n" +
                        "Team Details:\n" +
                        "Team Name: %s\n" +
                        "Captain: %s\n" +
                        "Number of Players: %d\n" +
                        "Created On: %s\n\n" +
                        "This is an automated notification from Cricket Team Management System",
                team.getName(),
                team.getCaptain(),
                team.getPlayers() != null ? team.getPlayers().size() : 0,
                creationDate
        );
    }

    @Override
    public Team updateTeam(Long id, Team updatedTeam) {
        Team existingTeam = getTeamById(id);
        existingTeam.setName(updatedTeam.getName());
        existingTeam.setCaptain(updatedTeam.getCaptain());

        // Remove old players and add new/updated players
        if (existingTeam.getPlayers() != null) {
            existingTeam.getPlayers().clear();
        }

        if (updatedTeam.getPlayers() != null) {
            for (Player player : updatedTeam.getPlayers()) {
                player.setTeam(existingTeam);
                if (player.getId() != null) {
                    player.setId(null); // treat as new
                }
                existingTeam.getPlayers().add(player);
            }
        }

        return teamRepository.save(existingTeam);
    }

    @Override
    public Team getTeamById(Long id) {
        return teamRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Team not found"));
    }

    @Override
    public List<Team> getAllTeams() {
        return teamRepository.findAll();
    }

    @Override
    public void deleteTeam(Long id) {
        Team existingTeam = getTeamById(id);
        teamRepository.delete(existingTeam);
    }
}