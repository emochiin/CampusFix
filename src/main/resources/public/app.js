const issueList = document.querySelector("#issue-list");
const issueForm = document.querySelector("#issue-form");
const reloadButton = document.querySelector("#reload-button");
const formMessage = document.querySelector("#form-message");
const issueTemplate = document.querySelector("#issue-template");

const statusLabels = {
    OPEN: "Offen",
    IN_PROGRESS: "In Bearbeitung",
    DONE: "Erledigt"
};

async function loadIssues() {
    issueList.innerHTML = "<p>Issues werden geladen …</p>";

    try {
        const response = await fetch("/api/issues");
        const issues = await response.json();
        renderIssues(issues);
    } catch (error) {
        issueList.innerHTML = "<p class=\"error\">Die Issues konnten nicht geladen werden.</p>";
    }
}

function renderIssues(issues) {
    issueList.replaceChildren();

    if (issues.length === 0) {
        issueList.innerHTML = "<p>Noch keine Issues vorhanden.</p>";
        return;
    }

    for (const issue of issues) {
        const fragment = issueTemplate.content.cloneNode(true);
        const card = fragment.querySelector(".issue-card");
        const heading = fragment.querySelector("h3");
        const description = fragment.querySelector(".description");
        const select = fragment.querySelector("select");

        heading.textContent = issue.title || "";
        description.textContent = issue.description || "Keine Beschreibung";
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

    const formData = new FormData(issueForm);
    const response = await fetch("/api/issues", {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify({
            title: formData.get("title"),
            description: formData.get("description")
        })
    });

    if (!response.ok) {
        const result = await response.json();
        formMessage.textContent = result.fehler ?? "Das Issue konnte nicht angelegt werden.";
        return;
    }

    issueForm.reset();
    formMessage.textContent = "Issue wurde angelegt.";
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
