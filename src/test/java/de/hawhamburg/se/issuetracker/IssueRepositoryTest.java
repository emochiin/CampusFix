package de.hawhamburg.se.issuetracker;

import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class IssueRepositoryTest {
    @Test
    void createsAnOpenIssue() {
        var repository = new IssueRepository();

        var issue = repository.create(
                "Tests schreiben", "Repository testen", "A1.01",
                Prio.HOCH, Building.NEU, Category.TECHNIK, null
        );

        assertEquals("Tests schreiben", issue.title());
        assertEquals(IssueStatus.OPEN, issue.status());
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void updatesTheIssueStatus() {
        var repository = new IssueRepository();
        var issue = repository.create(
                "Review durchführen", "Diff prüfen", "B2.03",
                Prio.MITTEL, Building.ALT, Category.SONSTIGES, null
        );

        var updatedIssue = repository.updateStatus(issue.id(), IssueStatus.DONE);

        assertEquals(IssueStatus.DONE, updatedIssue.status());
    }

    @Test
    void rejectsStatusUpdatesForUnknownIssues() {
        var repository = new IssueRepository();

        assertThrows(
                NoSuchElementException.class,
                () -> repository.updateStatus(UUID.randomUUID(), IssueStatus.DONE)
        );
    }
}
