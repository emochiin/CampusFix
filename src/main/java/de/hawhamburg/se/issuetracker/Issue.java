package de.hawhamburg.se.issuetracker;


import java.time.Instant;
import java.util.UUID;

public record Issue(
        UUID id,
        String title,
        String description,
        IssueStatus status,
        String roomNumber,
        Prio prio,
        Building building,
        Category category,
        String comment,
        Instant createdAt
) {
}
