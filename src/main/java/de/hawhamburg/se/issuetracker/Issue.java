package de.hawhamburg.se.issuetracker;

import java.sql.Timestamp;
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
        Timestamp createdAT
) {
}
