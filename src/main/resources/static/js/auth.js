// ParkPilot - Authentication and Session Management

const API_BASE = "http://localhost:8080/api";

// Caches user details in localStorage
function saveSession(authResponse) {
    localStorage.setItem("token", authResponse.token);
    localStorage.setItem("email", authResponse.email);
    localStorage.setItem("role", authResponse.role);
    localStorage.setItem("name", authResponse.name);
    localStorage.setItem("userId", authResponse.userId);
}

function clearSession() {
    localStorage.clear();
    window.location.href = "login.html";
}

function getAuthHeaders() {
    const token = localStorage.getItem("token");
    return {
        "Content-Type": "application/json",
        "Authorization": token ? `Bearer ${token}` : ""
    };
}

function checkAuthentication() {
    const token = localStorage.getItem("token");
    if (!token) {
        window.location.href = "login.html";
    }
}

// Redirects users depending on role
function redirectByRole() {
    const role = localStorage.getItem("role");
    if (role === "ADMIN") {
        window.location.href = "admin-dashboard.html";
    } else if (role === "SECURITY") {
        window.location.href = "security-dashboard.html";
    } else {
        window.location.href = "dashboard.html";
    }
}

// Toast Notifications Helper
function showToast(message, type = "success") {
    let container = document.getElementById("toast-container");
    if (!container) {
        container = document.createElement("div");
        container.id = "toast-container";
        document.body.appendChild(container);
    }
    const toast = document.createElement("div");
    toast.className = `toast ${type}`;
    toast.innerHTML = `
        <span>${message}</span>
        <button style="background:none;border:none;color:inherit;cursor:pointer;font-weight:bold;margin-left:10px" onclick="this.parentElement.remove()">×</button>
    `;
    container.appendChild(toast);
    setTimeout(() => {
        toast.remove();
    }, 4000);
}

// Loading Spinner Helper
function showLoader() {
    const loader = document.getElementById("loader");
    if (loader) loader.style.display = "flex";
}

function hideLoader() {
    const loader = document.getElementById("loader");
    if (loader) loader.style.display = "none";
}

// Handle login submissions
async function handleLogin(email, password) {
    showLoader();
    try {
        const response = await fetch(`${API_BASE}/auth/login`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ email, password })
        });
        const result = await response.json();
        if (result.success) {
            saveSession(result.data);
            showToast("Login successful!");
            setTimeout(redirectByRole, 1000);
        } else {
            showToast(result.message || "Invalid credentials", "error");
        }
    } catch (err) {
        showToast("Server connection error", "error");
        console.error(err);
    } finally {
        hideLoader();
    }
}

// Handle registration submissions
async function handleRegister(name, email, password, phone, vehicleNumber, vehicleType) {
    showLoader();
    try {
        const response = await fetch(`${API_BASE}/auth/register`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ name, email, password, phoneNumber: phone })
        });
        const result = await response.json();
        if (result.success) {
            saveSession(result.data);
            showToast("User registration successful!");

            // Register vehicle if info provided
            if (vehicleNumber && vehicleType) {
                await fetch(`${API_BASE}/vehicles`, {
                    method: "POST",
                    headers: getAuthHeaders(),
                    body: JSON.stringify({ vehicleNumber, vehicleType })
                });
            }

            setTimeout(redirectByRole, 1000);
        } else {
            showToast(result.message || "Registration failed", "error");
        }
    } catch (err) {
        showToast("Server connection error", "error");
        console.error(err);
    } finally {
        hideLoader();
    }
}
