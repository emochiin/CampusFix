package de.hawhamburg.se.issuetracker;

import io.javalin.http.Context;
import io.javalin.http.HttpStatus;

import java.util.UUID;

public final class IssueController {
    private final IssueRepository repository;

    public IssueController(IssueRepository repository) {
        this.repository = repository;
    }

    public void getAll(Context context) {
        context.json(repository.findAll());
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

    private UUID parseIssueId(String value) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Die Issue-ID ist ungültig.", exception);
        }
    }
}
