package de.hawhamburg.se.issuetracker;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class IssueRepository {
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .findAndRegisterModules()
            .enable(SerializationFeature.INDENT_OUTPUT)
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private final ConcurrentHashMap<UUID, Issue> issues = new ConcurrentHashMap<>();
    private final Path file;

    public IssueRepository() {
        this.file = null;
    }

    public IssueRepository(Path file) {
        this.file = file;
        load();
    }

    public List<Issue> findAll() {
        return findAll(IssueFilter.none(), IssueSortField.TITLE, false);
    }

    public List<Issue> findAll(IssueFilter filter, IssueSortField sortField, boolean descending) {
        var comparator = comparatorFor(sortField)
                .thenComparing(Issue::title, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Issue::createdAt);

        if (descending) {
            comparator = comparator.reversed();
        }

        return issues.values().stream()
                .filter(issue -> matches(issue, filter))
                .sorted(comparator)
                .toList();
    }

    public IssueStatistics statistics() {
        var all = List.copyOf(issues.values());
        long total = all.size();
        long open = countByStatus(all, IssueStatus.OPEN);
        long inProgress = countByStatus(all, IssueStatus.IN_PROGRESS);
        long solved = countByStatus(all, IssueStatus.DONE);
        long solvedQuote = total == 0 ? 0 : Math.round(solved * 100.0 / total);

        return new IssueStatistics(total, open, inProgress, solved, solvedQuote);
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
        save();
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

        save();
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

        save();
        return updatedIssue;
    }

    public void delete(UUID id) {
        if (issues.remove(id) == null) {
            throw new NoSuchElementException("Issue nicht gefunden.");
        }

        save();
    }

    private void load() {
        if (!Files.exists(file)) {
            return;
        }

        try {
            List<Issue> loaded = MAPPER.readValue(file.toFile(), new TypeReference<>() {
            });
            for (var issue : loaded) {
                issues.put(issue.id(), issue);
            }
        } catch (IOException exception) {
            throw new UncheckedIOException("Die Datei " + file + " konnte nicht gelesen werden.", exception);
        }
    }

    private synchronized void save() {
        if (file == null) {
            return;
        }

        try {
            var parent = file.toAbsolutePath().getParent();
            Files.createDirectories(parent);
            var temporaryFile = Files.createTempFile(parent, "issues", ".tmp");
            MAPPER.writeValue(temporaryFile.toFile(), List.copyOf(issues.values()));
            Files.move(temporaryFile, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException exception) {
            throw new UncheckedIOException("Die Issues konnten nicht gespeichert werden.", exception);
        }
    }

    private static long countByStatus(List<Issue> issues, IssueStatus status) {
        return issues.stream()
                .filter(issue -> issue.status() == status)
                .count();
    }

    private static boolean matches(Issue issue, IssueFilter filter) {
        return (filter.statuses().isEmpty() || filter.statuses().contains(issue.status()))
                && (filter.prios().isEmpty() || filter.prios().contains(issue.prio()))
                && (filter.buildings().isEmpty() || filter.buildings().contains(issue.building()))
                && (filter.categories().isEmpty() || filter.categories().contains(issue.category()))
                && matchesRoomNumber(issue.roomNumber(), filter.roomNumber());
    }

    private static boolean matchesRoomNumber(String roomNumber, String search) {
        if (search == null || search.isBlank()) {
            return true;
        }

        return roomNumber.toLowerCase(Locale.ROOT).contains(search.trim().toLowerCase(Locale.ROOT));
    }

    private static Comparator<Issue> comparatorFor(IssueSortField sortField) {
        return switch (sortField) {
            case TITLE -> Comparator.comparing(Issue::title, String.CASE_INSENSITIVE_ORDER);
            case CREATED_AT -> Comparator.comparing(Issue::createdAt);
            case ROOM_NUMBER -> Comparator.comparing(Issue::roomNumber, String.CASE_INSENSITIVE_ORDER);
            case PRIO -> Comparator.comparing(Issue::prio);
            case BUILDING -> Comparator.comparing(Issue::building);
            case CATEGORY -> Comparator.comparing(Issue::category);
            case STATUS -> Comparator.comparing(Issue::status);
        };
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
