package com.Cricket.Team.service;

import com.Cricket.Team.model.TeamCreationEmail;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class EmailNotificationService {

    private static final Logger logger = LoggerFactory.getLogger(EmailNotificationService.class);

    private final JavaMailSender mailSender;

    @Value("${team.notification.email:ranjithredd8479@gmail.com}")
    private String fixedEmailAddress;

    public EmailNotificationService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // Existing team creation email method
    @RabbitListener(queues = "team_creation_queue")
    public void sendTeamCreationEmail(TeamCreationEmail emailRequest) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(fixedEmailAddress);
            message.setSubject("Team Created Successfully - " + emailRequest.getTeamName());
            message.setText(createTeamEmailContent(emailRequest));

            mailSender.send(message);
            logger.info("Team creation email sent successfully to: {}", fixedEmailAddress);
        } catch (Exception e) {
            logger.error("Failed to send team creation email to: {}", fixedEmailAddress, e);
        }
    }




    private String createTeamEmailContent(TeamCreationEmail emailRequest) {
        return String.format(
                "NEW TEAM CREATION NOTIFICATION\n\n" +
                        "A new cricket team has been registered in the system:\n\n" +
                        "Team Details:\n" +
                        "Team Name: %s\n" +
                        "Captain: %s\n" +
                        "Number of Players: %d\n" +
                        "Created On: %s\n\n" +
                        "This is an automated notification from Cricket Team Management System",
                emailRequest.getTeamName() != null ? emailRequest.getTeamName() : "N/A",
                emailRequest.getCaptainName() != null ? emailRequest.getCaptainName() : "N/A",
                emailRequest.getPlayerCount(),
                emailRequest.getCreationDate() != null ? emailRequest.getCreationDate() : "N/A"
        );
    }


}