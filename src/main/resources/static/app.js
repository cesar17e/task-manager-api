const API_BASE = "";

const taskForm = document.getElementById("task-form");
const taskList = document.getElementById("task-list");
const message = document.getElementById("message");

const titleInput = document.getElementById("title");
const descriptionInput = document.getElementById("description");
const dueDateInput = document.getElementById("dueDate");
const priorityInput = document.getElementById("priority");
const statusInput = document.getElementById("status");

const aiInput = document.getElementById("ai-input");
const suggestButton = document.getElementById("suggest-button");
const refreshButton = document.getElementById("refresh-button");

document.addEventListener("DOMContentLoaded", loadTasks);

taskForm.addEventListener("submit", async function (event) {
    event.preventDefault();
    await createTask();
});

suggestButton.addEventListener("click", async function () {
    await suggestTask();
});

refreshButton.addEventListener("click", async function () {
    await loadTasks();
});

/**
 * Fetches all tasks from GET /tasks and renders them on the page.
 */
async function loadTasks() {
    try {
        const response = await fetch(`${API_BASE}/tasks`);

        if (!response.ok) {
            throw new Error("Failed to load tasks");
        }

        const tasks = await response.json();
        renderTasks(tasks);
        showMessage("");
    } catch (error) {
        showMessage("Could not load tasks.");
    }
}

/**
 * Sends a new task to POST /tasks, then refreshes the task list.
 */
async function createTask() {
    const task = buildTaskRequestFromForm();

    try {
        const response = await fetch(`${API_BASE}/tasks`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(task)
        });

        if (!response.ok) {
            const errorBody = await response.json();
            throw new Error(errorBody.message || "Failed to create task");
        }

        clearForm();
        await loadTasks();
        showMessage("Task created successfully.");
    } catch (error) {
        showMessage(error.message);
    }
}

/**
 * Calls DELETE /tasks/{id}, then refreshes the task list.
 */
async function deleteTask(id) {
    try {
        const response = await fetch(`${API_BASE}/tasks/${id}`, {
            method: "DELETE"
        });

        if (!response.ok) {
            const errorBody = await response.json();
            throw new Error(errorBody.message || "Failed to delete task");
        }

        await loadTasks();
        showMessage("Task deleted successfully.");
    } catch (error) {
        showMessage(error.message);
    }
}

/**
 * Calls POST /tasks/suggest.
 * The suggestion fills the create form but does not save to the database.
 */
async function suggestTask() {
    const input = aiInput.value.trim();

    if (!input) {
        showMessage("Please enter a task idea for the AI suggestion.");
        return;
    }

    try {
        const response = await fetch(`${API_BASE}/tasks/suggest`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({ input })
        });

        if (!response.ok) {
            const errorBody = await response.json();
            throw new Error(errorBody.message || "Failed to get AI suggestion");
        }

        const suggestion = await response.json();
        fillFormWithSuggestion(suggestion);
        showMessage("AI suggestion added to the form. Review it, then click Create Task.");
    } catch (error) {
        showMessage(error.message);
    }
}

function buildTaskRequestFromForm() {
    const task = {
        title: titleInput.value.trim(),
        description: descriptionInput.value.trim() || null,
        dueDate: dueDateInput.value || null,
        priority: priorityInput.value || null,
        status: statusInput.value || null
    };

    return task;
}

function fillFormWithSuggestion(suggestion) {
    titleInput.value = suggestion.title || "";
    descriptionInput.value = suggestion.description || "";
    dueDateInput.value = suggestion.dueDate || "";
    priorityInput.value = suggestion.priority || "";
    statusInput.value = suggestion.status || "";
}

function clearForm() {
    titleInput.value = "";
    descriptionInput.value = "";
    dueDateInput.value = "";
    priorityInput.value = "";
    statusInput.value = "";
}

function renderTasks(tasks) {
    taskList.innerHTML = "";

    if (tasks.length === 0) {
        taskList.innerHTML = "<li>No tasks yet.</li>";
        return;
    }

    tasks.forEach(function (task) {
        const li = document.createElement("li");
        li.className = "task-item";

        li.innerHTML = `
            <div class="task-header">
                <span class="task-title">${escapeHtml(task.title)}</span>
                <button class="delete-button" data-id="${task.id}">Delete</button>
            </div>

            <div class="task-meta">
                Due: ${task.dueDate || "No due date"} |
                Priority: ${task.priority} |
                Status: ${task.status}
            </div>

            ${
                task.description
                    ? `<div class="task-description">${escapeHtml(task.description)}</div>`
                    : ""
            }
        `;

        const deleteButton = li.querySelector(".delete-button");
        deleteButton.addEventListener("click", async function () {
            await deleteTask(task.id);
        });

        taskList.appendChild(li);
    });
}

function showMessage(text) {
    message.textContent = text;
}

function escapeHtml(value) {
    return String(value)
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}