package de.hawhamburg.se.issuetracker;

public record CreateIssueRequest(
        String title,
        String description,
        String roomNumber,
        Prio prio,
        Building building,
        Category category,
        String comment
) {
}
