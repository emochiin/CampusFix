package de.hawhamburg.se.issuetracker;

import java.util.UUID;

public record Issue(
        UUID id,
        String title,
        String description,
        IssueStatus status
) {
}
