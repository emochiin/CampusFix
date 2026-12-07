package de.hawhamburg.se.issuetracker;

import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class IssueRepository {
    private final ConcurrentHashMap<UUID, Issue> issues = new ConcurrentHashMap<>();

    public List<Issue> findAll() {
        return issues.values().stream()
                .sorted(Comparator.comparing(Issue::title, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public Issue create(String title, String description) {
        var issue = new Issue(
                UUID.randomUUID(),
                title,
                description == null ? "" : description,
                IssueStatus.OPEN
        );

        issues.put(issue.id(), issue);
        return issue;
    }

    public Issue updateStatus(UUID id, IssueStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Der Status darf nicht leer sein.");
        }

        var updatedIssue = issues.computeIfPresent(id, (ignored, currentIssue) ->
                new Issue(
                        currentIssue.id(),
                        currentIssue.title(),
                        currentIssue.description(),
                        status
                )
        );

        if (updatedIssue == null) {
            throw new NoSuchElementException("Issue nicht gefunden.");
        }

        return updatedIssue;
    }
}
