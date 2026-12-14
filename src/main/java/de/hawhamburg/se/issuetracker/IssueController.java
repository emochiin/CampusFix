package de.hawhamburg.se.issuetracker;

import io.javalin.http.Context;
import io.javalin.http.HttpStatus;

import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class IssueController {
    private static final Map<String, IssueSortField> SORT_FIELDS = Map.of(
            "title", IssueSortField.TITLE,
            "createdAt", IssueSortField.CREATED_AT,
            "roomNumber", IssueSortField.ROOM_NUMBER,
            "prio", IssueSortField.PRIO,
            "building", IssueSortField.BUILDING,
            "category", IssueSortField.CATEGORY,
            "status", IssueSortField.STATUS
    );

    private final IssueRepository repository;

    public IssueController(IssueRepository repository) {
        this.repository = repository;
    }

    public void getAll(Context context) {
        var filter = new IssueFilter(
                parseEnumValues(context.queryParams("status"), IssueStatus.class, "status"),
                parseEnumValues(context.queryParams("prio"), Prio.class, "prio"),
                parseEnumValues(context.queryParams("building"), Building.class, "building"),
                parseEnumValues(context.queryParams("category"), Category.class, "category"),
                context.queryParam("roomNumber")
        );
        var sortField = parseSortField(context.queryParam("sort"));
        var descending = parseDescending(context.queryParam("order"));

        context.json(repository.findAll(filter, sortField, descending));
    }

    public void getStatistics(Context context) {
        context.json(repository.statistics());
    }

    public void create(Context context) {
        var request = context.bodyAsClass(CreateIssueRequest.class);
        var issue = repository.create(
                request.title(),
                request.description(),
                request.roomNumber(),
                request.prio(),
                request.building(),
                request.category(),
                request.comment()
        );

        context.status(HttpStatus.CREATED).json(issue);
    }

    public void updateStatus(Context context) {
        var issueId = parseIssueId(context.pathParam("id"));
        var request = context.bodyAsClass(UpdateIssueStatusRequest.class);
        var issue = repository.updateStatus(issueId, request.status());

        context.json(issue);
    }

    public void update(Context context) {
        var issueId = parseIssueId(context.pathParam("id"));
        var request = context.bodyAsClass(UpdateIssueRequest.class);
        var issue = repository.update(
                issueId,
                request.title(),
                request.description(),
                request.roomNumber(),
                request.prio(),
                request.building(),
                request.category(),
                request.comment()
        );

        context.json(issue);
    }

    public void delete(Context context) {
        var issueId = parseIssueId(context.pathParam("id"));
        repository.delete(issueId);

        context.status(HttpStatus.NO_CONTENT);
    }

    private static <E extends Enum<E>> Set<E> parseEnumValues(List<String> values, Class<E> type, String parameter) {
        var result = EnumSet.noneOf(type);

        for (var value : values) {
            try {
                result.add(Enum.valueOf(type, value.trim().toUpperCase(Locale.ROOT)));
            } catch (IllegalArgumentException exception) {
                throw new IllegalArgumentException(
                        "Ungültiger Wert „" + value + "“ für den Parameter „" + parameter + "“.", exception);
            }
        }

        return result;
    }

    private static IssueSortField parseSortField(String value) {
        if (value == null || value.isBlank()) {
            return IssueSortField.TITLE;
        }

        var sortField = SORT_FIELDS.get(value.trim());
        if (sortField == null) {
            throw new IllegalArgumentException("Ungültiges Sortierfeld „" + value + "“.");
        }

        return sortField;
    }

    private static boolean parseDescending(String value) {
        if (value == null || value.isBlank() || value.equalsIgnoreCase("asc")) {
            return false;
        }
        if (value.equalsIgnoreCase("desc")) {
            return true;
        }

        throw new IllegalArgumentException("Ungültige Sortierreihenfolge „" + value + "“. Erlaubt sind asc und desc.");
    }

    private UUID parseIssueId(String value) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Die Issue-ID ist ungültig.", exception);
        }
    }
}
