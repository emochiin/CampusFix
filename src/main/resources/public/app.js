const issueList = document.querySelector("#issue-list");
const issueForm = document.querySelector("#issue-form");
const reloadButton = document.querySelector("#reload-button");
const formMessage = document.querySelector("#form-message");
const issueTemplate = document.querySelector("#issue-template");

const statsList = document.querySelector("#issue-stats");
const solvedQuote = document.querySelector("#solved-quote");

const statusLabels = {
    OPEN: "Offen",
    IN_PROGRESS: "In Bearbeitung",
    DONE: "Erledigt"
};

// Anzeigetexte für die Enum-Werte aus dem Backend
const labels = {
    building: {ALT: "Altbau", NEU: "Neubau"},
    category: {TECHNIK: "Technik", MOBILIAR: "Mobiliar", GEBAEUDE: "Gebäude", SANITAER: "Sanitär", SONSTIGES: "Sonstiges"},
    prio: {NIEDRIG: "Niedrig", MITTEL: "Mittel", HOCH: "Hoch"}
};

// Lädt Liste und Statistik neu; Formular und Filter rufen diese Funktion nach Änderungen auf.
async function loadIssues() {
    issueList.innerHTML = "<p>Meldungen werden geladen …</p>";

    try {
        const response = await fetch("/api/issues");
        if (!response.ok) {
            throw new Error(`HTTP ${response.status}`);
        }
        renderIssues(await response.json());
    } catch (error) {
        issueList.innerHTML = "<p class=\"error\">Die Meldungen konnten nicht geladen werden. Läuft der Server?</p>";
    }

    await loadStatistics();
}

async function loadStatistics() {
    try {
        const response = await fetch("/api/issues/stats");
        if (!response.ok) {
            throw new Error(`HTTP ${response.status}`);
        }
        const stats = await response.json();
        for (const value of statsList.querySelectorAll("[data-stat]")) {
            value.textContent = stats[value.dataset.stat];
        }
        solvedQuote.textContent = stats.total > 0 ? `${stats.solvedQuote} % der Meldungen sind erledigt.` : "";
    } catch (error) {
        solvedQuote.textContent = "Die Statistik konnte nicht geladen werden.";
    }
}

function formatMeta(issue) {
    const parts = [
        `Raum ${issue.roomNumber}`,
        labels.building[issue.building],
        labels.category[issue.category],
        `Priorität ${labels.prio[issue.prio]}`,
        // Jackson liefert Instant als Sekunden seit 1970, Date erwartet Millisekunden
        issue.createdAt ? new Date(issue.createdAt * 1000).toLocaleDateString("de-DE") : null
    ];
    return parts.filter(Boolean).join(" · ");
}

function renderIssues(issues) {
    issueList.replaceChildren();

    if (issues.length === 0) {
        issueList.innerHTML = "<p>Noch keine Meldungen vorhanden.</p>";
        return;
    }

    for (const issue of issues) {
        const fragment = issueTemplate.content.cloneNode(true);
        const card = fragment.querySelector(".issue-card");
        const heading = fragment.querySelector("h3");
        const description = fragment.querySelector(".description");
        const select = fragment.querySelector("select");

        heading.textContent = issue.title || "";
        fragment.querySelector(".meta").textContent = formatMeta(issue);
        description.textContent = issue.description || "Keine Beschreibung";
        if (issue.comment) {
            const comment = fragment.querySelector(".comment");
            comment.textContent = `Kommentar: ${issue.comment}`;
            comment.hidden = false;
        }
        select.value = issue.status;
        select.setAttribute("aria-label", `Status von ${heading.textContent}`);

        card.dataset.status = issue.status;
        select.addEventListener("change", () => updateStatus(issue.id, select.value));
        issueList.append(fragment);
    }
}

async function createIssue(event) {
    event.preventDefault();
    formMessage.textContent = "";

    // Feldnamen im Formular entsprechen den Feldern von CreateIssueRequest im Backend
    const body = JSON.stringify(Object.fromEntries(new FormData(issueForm)));
    let response;
    try {
        response = await fetch("/api/issues", {
            method: "POST",
            headers: {"Content-Type": "application/json"},
            body
        });
    } catch (error) {
        formMessage.textContent = "Der Server ist nicht erreichbar. Die Meldung wurde nicht gespeichert.";
        return;
    }

    if (!response.ok) {
        const result = await response.json().catch(() => ({}));
        formMessage.textContent = result.fehler ?? "Die Meldung konnte nicht angelegt werden.";
        return;
    }

    issueForm.reset();
    formMessage.textContent = "Meldung wurde angelegt.";
    await loadIssues();
}

async function updateStatus(issueId, status) {
    const response = await fetch(`/api/issues/${issueId}/status`, {
        method: "PATCH",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify({status})
    });

    if (!response.ok) {
        await loadIssues();
        return;
    }

    const updatedIssue = await response.json();
    formMessage.textContent = `„${updatedIssue.title}“: ${statusLabels[updatedIssue.status]}`;
    await loadIssues();
}

issueForm.addEventListener("submit", createIssue);
reloadButton.addEventListener("click", loadIssues);
loadIssues();
