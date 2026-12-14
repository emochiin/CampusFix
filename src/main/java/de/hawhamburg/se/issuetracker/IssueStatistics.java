package de.hawhamburg.se.issuetracker;

public record IssueStatistics(
        long total,
        long open,
        long inProgress,
        long solved,
        long solvedQuote
) {
}
