package de.hawhamburg.se.issuetracker;

public record UpdateIssueRequest(
    String title,
    String description,
    String roomNumber,
    Prio prio,
    Building building,
    Category category,
    String comment)
{
}
