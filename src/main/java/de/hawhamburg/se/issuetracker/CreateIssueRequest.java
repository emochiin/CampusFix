package de.hawhamburg.se.issuetracker;

public record CreateIssueRequest(
        String title,
        String description
) {
}
