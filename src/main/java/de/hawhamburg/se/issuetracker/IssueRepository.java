package de.hawhamburg.se.issuetracker;

import java.time.Instant;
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

    public Issue create(String title, String description, String roomNumber, Prio prio, Building building, Category category, String comment) {
        validate(title, description, roomNumber, prio, building, category);

        var issue = new Issue(
                UUID.randomUUID(),
                title,
                description,
                IssueStatus.OPEN,
                roomNumber,
                prio,
                building,
                category,
                comment,
                Instant.now()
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
                        status,
                        currentIssue.roomNumber(),
                        currentIssue.prio(),
                        currentIssue.building(),
                        currentIssue.category(),
                        currentIssue.comment(),
                        currentIssue.createdAt()
                )
        );

        if (updatedIssue == null) {
            throw new NoSuchElementException("Issue nicht gefunden.");
        }

        return updatedIssue;
    }

    public Issue update(UUID id, String title, String description, String roomNumber, Prio prio, Building building, Category category, String comment) {
        validate(title, description, roomNumber, prio, building, category);

        var updatedIssue = issues.computeIfPresent(id, (ignored, currentIssue) ->
                new Issue(
                        currentIssue.id(),
                        title,
                        description,
                        currentIssue.status(),
                        roomNumber,
                        prio,
                        building,
                        category,
                        comment,
                        currentIssue.createdAt()
                )
        );

        if (updatedIssue == null) {
            throw new NoSuchElementException("Issue nicht gefunden.");
        }

        return updatedIssue;
    }

    public void delete(UUID id) {
        if (issues.remove(id) == null) {
            throw new NoSuchElementException("Issue nicht gefunden.");
        }
    }

    private static void validate(String title, String description, String roomNumber, Prio prio, Building building, Category category) {
        requireText(title, "Der Titel darf nicht leer sein.");
        requireText(description, "Die Beschreibung darf nicht leer sein.");
        requireText(roomNumber, "Die Raumnummer darf nicht leer sein.");
        requireValue(prio, "Die Priorität darf nicht leer sein.");
        requireValue(building, "Das Gebäude darf nicht leer sein.");
        requireValue(category, "Die Kategorie darf nicht leer sein.");
    }

    private static void requireValue(Object value, String message) {
        if (value == null) {
            throw new IllegalArgumentException(message);
        }
    }

    private static void requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }
}
