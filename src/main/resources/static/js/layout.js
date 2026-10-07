/**
 * Renders the top navbar + left sidebar into #app-shell and wires up logout.
 * Call renderLayout("dashboard") from each authenticated page.
 */
async function renderLayout(activePage) {
    const shell = document.getElementById("app-shell");
    if (!shell) return;

    let user = { name: "" };
    try {
        user = await Api.get("/auth/me");
    } catch (e) {
        return; // apiRequest already redirects to login on 401
    }

    const links = [
        { key: "dashboard", label: "Dashboard", href: "/pages/dashboard.html", icon: "bi-speedometer2" },
        { key: "income", label: "Income", href: "/pages/income.html", icon: "bi-cash-coin" },
        { key: "expense", label: "Expenses", href: "/pages/expense.html", icon: "bi-wallet2" },
        { key: "budget", label: "Budget", href: "/pages/budget.html", icon: "bi-pie-chart" },
        { key: "reports", label: "Reports", href: "/pages/reports.html", icon: "bi-graph-up" },
        { key: "profile", label: "Profile", href: "/pages/profile.html", icon: "bi-person-circle" },
    ];

    const navLinks = links.map(link => `
        <a href="${link.href}" class="nav-link d-flex align-items-center gap-2 px-3 py-2 ${link.key === activePage ? "active fw-semibold" : ""}">
            <i class="bi ${link.icon}"></i> ${link.label}
        </a>
    `).join("");

    shell.innerHTML = `
        <nav class="navbar navbar-expand bg-brand navbar-dark px-3 shadow-sm">
            <span class="navbar-brand"><i class="bi bi-wallet-fill me-2"></i>Personal Expense Tracker</span>
            <div class="ms-auto d-flex align-items-center gap-3">
                <a href="/pages/profile.html" class="text-white-50 small text-decoration-none">Hi, ${user.name}</a>
                <button id="logout-btn" class="btn btn-sm btn-outline-light">Logout</button>
            </div>
        </nav>
        <div class="d-flex">
            <div class="sidebar bg-white border-end p-3" style="width: 230px; min-height: calc(100vh - 56px);">
                <nav class="nav flex-column">${navLinks}</nav>
            </div>
            <div class="flex-grow-1 p-4" id="page-content"></div>
        </div>
    `;

    document.getElementById("logout-btn").addEventListener("click", async () => {
        try {
            await fetch("/api/auth/logout", { method: "POST", credentials: "include" });
        } finally {
            window.location.href = "/index.html";
        }
    });
}
