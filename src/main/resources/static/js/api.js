/**
 * Small wrapper around fetch() that always sends session cookies
 * and throws a readable error when the API returns a non-2xx status.
 */
const API_BASE = "/api";

async function apiRequest(path, options = {}) {
    const response = await fetch(API_BASE + path, {
        credentials: "include",
        headers: { "Content-Type": "application/json" },
        ...options,
    });

    if (response.status === 401) {
        // Session expired or not logged in -> send back to login page
        if (!window.location.pathname.endsWith("index.html") && window.location.pathname !== "/") {
            window.location.href = "/index.html";
        }
        throw new Error("Not authenticated");
    }

    if (response.status === 204) {
        return null;
    }

    const contentType = response.headers.get("content-type") || "";
    const body = contentType.includes("application/json") ? await response.json() : null;

    if (!response.ok) {
        const message = (body && body.message) ? body.message : "Something went wrong";
        throw new Error(message);
    }

    return body;
}

const Api = {
    get: (path) => apiRequest(path, { method: "GET" }),
    post: (path, data) => apiRequest(path, { method: "POST", body: JSON.stringify(data) }),
    put: (path, data) => apiRequest(path, { method: "PUT", body: JSON.stringify(data) }),
    del: (path) => apiRequest(path, { method: "DELETE" }),
};

function formatCurrency(value) {
    const number = Number(value || 0);
    return "₹" + number.toLocaleString("en-IN", { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

function showToast(message, type = "success") {
    const container = document.getElementById("toast-container") || createToastContainer();
    const toast = document.createElement("div");
    toast.className = `alert alert-${type === "error" ? "danger" : "success"} alert-floating shadow`;
    toast.textContent = message;
    container.appendChild(toast);
    setTimeout(() => toast.remove(), 3500);
}

function createToastContainer() {
    const div = document.createElement("div");
    div.id = "toast-container";
    document.body.appendChild(div);
    return div;
}
