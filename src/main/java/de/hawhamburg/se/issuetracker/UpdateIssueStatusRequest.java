package de.hawhamburg.se.issuetracker;

public record UpdateIssueStatusRequest(
        IssueStatus status
) {
}
