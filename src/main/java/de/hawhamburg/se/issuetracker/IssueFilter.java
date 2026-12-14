package de.hawhamburg.se.issuetracker;

import java.util.Set;

public record IssueFilter(
        Set<IssueStatus> statuses,
        Set<Prio> prios,
        Set<Building> buildings,
        Set<Category> categories,
        String roomNumber
) {
    public static IssueFilter none() {
        return new IssueFilter(Set.of(), Set.of(), Set.of(), Set.of(), null);
    }
}
