const API = "/api";

// ==============================
// TOKEN MANAGEMENT
// ==============================

function getToken() {
    return sessionStorage.getItem("token");
}

function logout() {
    sessionStorage.removeItem("token");
    window.location.replace("index.html");
}

// ==============================
// COMMON API FUNCTION
// ==============================

async function apiRequest(endpoint, method = "GET", data = null) {

    const headers = {
        "Content-Type": "application/json"
    };

    const token = getToken();
    const isAuth = endpoint.startsWith("/auth/");

    if (token && !isAuth) {
        headers["Authorization"] = `Bearer ${token}`;
    }

    const options = {
        method,
        headers
    };

    if (data !== null) {
        options.body = JSON.stringify(data);
    }

    const response = await fetch(API + endpoint, options);

    if (response.status === 401 && !isAuth) {
        logout();
        throw new Error("Session expired. Please login again.");
    }

    if (!response.ok) {

        const error = await response.json().catch(() => ({}));

        if (response.status === 401) {
            throw new Error("Invalid email or password.");
        }

        if (response.status === 409) {
            throw new Error("Email already registered.");
        }

        throw new Error(
            error.message || `Request failed (${response.status})`
        );
    }

    if (response.status === 204) {
        return null;
    }

    return response.json();
}

// ==============================
// MESSAGE FUNCTION
// ==============================

function showMessage(id, message, type = "error") {

    const element = document.getElementById(id);

    if (element) {
        element.textContent = message;
        element.className = type;
    }
}

// ==============================
// LOGIN
// ==============================

const loginForm = document.getElementById("loginForm");

if (loginForm) {

    loginForm.addEventListener("submit", async function (event) {

        event.preventDefault();

        const email = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value;
        const button = loginForm.querySelector("button");

        button.disabled = true;

        try {

            const result = await apiRequest("/auth/login", "POST", {
                email,
                password
            });

            sessionStorage.setItem("token", result.token);

            showMessage("message", "Login successful!", "success");

            window.location.replace("dashboard.html");

        } catch (error) {

            showMessage("message", error.message);

        } finally {

            button.disabled = false;

        }

    });

}

// ==============================
// REGISTRATION
// ==============================

const registerForm = document.getElementById("registerForm");

if (registerForm) {

    registerForm.addEventListener("submit", async function (event) {

        event.preventDefault();

        const username = document.getElementById("username").value.trim();
        const email = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value;
        const confirmPassword =
            document.getElementById("confirmPassword").value;

        if (password !== confirmPassword) {

            showMessage("message", "Passwords do not match.");
            return;

        }

        const button = registerForm.querySelector("button");

        button.disabled = true;

        try {

            await apiRequest("/auth/register", "POST", {
                username,
                email,
                password
            });

            showMessage(
                "message",
                "Account created successfully!",
                "success"
            );

            setTimeout(() => {
                window.location.replace("index.html");
            }, 1000);

        } catch (error) {

            showMessage("message", error.message);
            button.disabled = false;

        }

    });

}

// ==============================
// DASHBOARD
// ==============================

const taskList = document.getElementById("taskList");

let tasks = [];

if (taskList) {

    if (!getToken()) {

        logout();

    } else {

        loadDashboard();

    }

    document.getElementById("logoutBtn")
        .addEventListener("click", logout);

    document.getElementById("taskFilter")
        .addEventListener("change", renderTasks);

}

// ==============================
// LOAD DASHBOARD
// ==============================

async function loadDashboard() {

    try {

        const [player, taskData] = await Promise.all([
            apiRequest("/players/me"),
            apiRequest("/tasks")
        ]);

        tasks = taskData;

        updateProfile(player);
        updateStatistics();
        renderTasks();

    } catch (error) {

        showMessage("dashboardMessage", error.message);

    }

}

// ==============================
// PLAYER PROFILE & XP
// ==============================

function updateProfile(player) {

    document.getElementById("username").textContent =
        player.username;

    document.getElementById("navUsername").textContent =
        player.username;

    document.getElementById("playerEmail").textContent =
        player.email;

    document.getElementById("level").textContent =
        player.level;

    document.getElementById("totalXp").textContent =
        player.totalXp;

    const currentXp = player.totalXp % 100;
    const remainingXp = 100 - currentXp;

    document.getElementById("xpProgress").style.width =
        currentXp + "%";

    document.getElementById("xpText").textContent =
        `${currentXp} / 100 XP · ${remainingXp} XP to next level`;

}

// ==============================
// TASK STATISTICS
// ==============================

function updateStatistics() {

    const completed = tasks.filter(task => task.completed).length;

    document.getElementById("totalTasks").textContent =
        tasks.length;

    document.getElementById("completedTasks").textContent =
        completed;

    document.getElementById("pendingTasks").textContent =
        tasks.length - completed;

}

// ==============================
// CREATE TASK
// ==============================

const taskForm = document.getElementById("taskForm");

if (taskForm) {

    taskForm.addEventListener("submit", async function (event) {

        event.preventDefault();

        const title =
            document.getElementById("taskTitle").value.trim();

        const description =
            document.getElementById("taskDescription").value.trim();

        if (!title) {

            showMessage("dashboardMessage", "Enter a quest title.");
            return;

        }

        const button = taskForm.querySelector("button");

        button.disabled = true;

        try {

            await apiRequest("/tasks", "POST", {
                title,
                description
            });

            taskForm.reset();

            document.getElementById("taskFilter").value = "all";

            showMessage(
                "dashboardMessage",
                "New quest created successfully!",
                "success"
            );

            await loadDashboard();

        } catch (error) {

            showMessage("dashboardMessage", error.message);

        } finally {

            button.disabled = false;

        }

    });

}

// ==============================
// DISPLAY TASKS
// ==============================

function renderTasks() {

    const filter = document.getElementById("taskFilter").value;

    let filteredTasks = tasks;

    if (filter === "completed") {
        filteredTasks = tasks.filter(task => task.completed);
    }

    if (filter === "pending") {
        filteredTasks = tasks.filter(task => !task.completed);
    }

    taskList.replaceChildren();

    if (filteredTasks.length === 0) {

        const empty = document.createElement("div");

        empty.className = "empty-state";
        empty.textContent = "No quests found. Start a new adventure!";

        taskList.appendChild(empty);

        return;

    }

    filteredTasks.forEach(task => {

        const card = document.createElement("div");

        card.className = task.completed
            ? "task-card completed"
            : "task-card";

        const content = document.createElement("div");
        content.className = "task-content";

        const title = document.createElement("h3");
        title.textContent = task.title;

        const description = document.createElement("p");
        description.textContent = task.description || "No description";

        const xp = document.createElement("span");
        xp.className = "task-xp";

        xp.textContent = task.completed
            ? `Completed · +${task.xp} XP`
            : `Reward: ${task.xp} XP`;

        content.append(title, description, xp);

        const actions = document.createElement("div");
        actions.className = "task-actions";

        if (!task.completed) {

            const completeButton = document.createElement("button");

            completeButton.className = "complete-btn";
            completeButton.textContent = "✓ Complete";

            completeButton.addEventListener("click", async () => {

                completeButton.disabled = true;

                try {
                    await completeTask(task);
                } finally {
                    completeButton.disabled = false;
                }

            });

            actions.appendChild(completeButton);

        }

        const editButton = document.createElement("button");

        editButton.className = "edit-btn";
        editButton.textContent = "Edit";

        editButton.addEventListener("click", () => editTask(task));

        const deleteButton = document.createElement("button");

        deleteButton.className = "delete-btn";
        deleteButton.textContent = "Delete";

        deleteButton.addEventListener("click", () => deleteTask(task.id));

        actions.append(editButton, deleteButton);

        card.append(content, actions);

        taskList.appendChild(card);

    });

}

// ==============================
// COMPLETE TASK
// ==============================

async function completeTask(task) {

    try {

        await apiRequest(`/tasks/${task.id}`, "PUT", {
            title: task.title,
            description: task.description,
            completed: true
        });

        showMessage(
            "dashboardMessage",
            `Quest completed! Reward: ${task.xp} XP`,
            "success"
        );

        await loadDashboard();

    } catch (error) {

        showMessage("dashboardMessage", error.message);

    }

}

// ==============================
// EDIT TASK
// ==============================

async function editTask(task) {

    const title = prompt("Edit quest title:", task.title);

    if (title === null || !title.trim()) {
        return;
    }

    const description = prompt(
        "Edit description:",
        task.description || ""
    );

    if (description === null) {
        return;
    }

    try {

        await apiRequest(`/tasks/${task.id}`, "PUT", {
            title: title.trim(),
            description: description.trim(),
            completed: task.completed
        });

        showMessage(
            "dashboardMessage",
            "Quest updated successfully!",
            "success"
        );

        await loadDashboard();

    } catch (error) {

        showMessage("dashboardMessage", error.message);

        await loadDashboard();

    }

}

// ==============================
// DELETE TASK
// ==============================

async function deleteTask(id) {

    if (!confirm("Are you sure you want to delete this quest?")) {
        return;
    }

    try {

        await apiRequest(`/tasks/${id}`, "DELETE");

        showMessage(
            "dashboardMessage",
            "Quest deleted successfully!",
            "success"
        );

        await loadDashboard();

    } catch (error) {

        showMessage("dashboardMessage", error.message);

    }

}