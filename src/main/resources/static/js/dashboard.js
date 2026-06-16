// ParkPilot - User Dashboard Controller

document.addEventListener("DOMContentLoaded", () => {
    checkAuthentication();
    initTheme();

    const userNameEl = document.getElementById("user-name");
    if (userNameEl) userNameEl.innerText = localStorage.getItem("name");

    // Load active dashboard metrics
    loadDashboardStats();

    // Init specific page sections if elements exist
    if (document.getElementById("vehicle-list")) loadMyVehicles();
    if (document.getElementById("history-table-body")) loadMyHistory();
    if (document.getElementById("profile-form")) loadProfileForm();

    // Event listener for vehicle register
    const vehicleForm = document.getElementById("vehicle-form");
    if (vehicleForm) {
        vehicleForm.addEventListener("submit", async (e) => {
            e.preventDefault();
            const vehicleNumber = document.getElementById("vehicleNumber").value;
            const vehicleType = document.getElementById("vehicleType").value;
            await addVehicle(vehicleNumber, vehicleType);
        });
    }

    // Event listener for profile update
    const profileForm = document.getElementById("profile-form");
    if (profileForm) {
        profileForm.addEventListener("submit", async (e) => {
            e.preventDefault();
            await updateProfile();
        });
    }
});

// Setup Dark/Light Theme toggles
function initTheme() {
    const themeBtn = document.getElementById("theme-toggle-btn");
    const currentTheme = localStorage.getItem("theme") || "light";
    document.documentElement.setAttribute("data-theme", currentTheme);
    if (themeBtn) {
        themeBtn.innerText = currentTheme === "dark" ? "☀️ Light Mode" : "🌙 Dark Mode";
        themeBtn.addEventListener("click", () => {
            const nowTheme = document.documentElement.getAttribute("data-theme") === "dark" ? "light" : "dark";
            document.documentElement.setAttribute("data-theme", nowTheme);
            localStorage.setItem("theme", nowTheme);
            themeBtn.innerText = nowTheme === "dark" ? "☀️ Light Mode" : "🌙 Dark Mode";
        });
    }
}

async function loadDashboardStats() {
    try {
        const res = await fetch(`${API_BASE}/reservations/history`, { headers: getAuthHeaders() });
        const result = await res.json();
        if (result.success) {
            const bookings = result.data;
            const total = bookings.length;
            const active = bookings.filter(b => b.reservationStatus === 'CONFIRMED').length;
            const pending = bookings.filter(b => b.reservationStatus === 'PENDING').length;

            const totalEl = document.getElementById("total-bookings-stat");
            const activeEl = document.getElementById("active-reservations-stat");
            const pendingEl = document.getElementById("pending-payments-stat");

            if (totalEl) totalEl.innerText = total;
            if (activeEl) activeEl.innerText = active;
            if (pendingEl) pendingEl.innerText = pending;
        }
    } catch (err) {
        console.error("Failed to load metrics: ", err);
    }
}

async function loadMyVehicles() {
    const list = document.getElementById("vehicle-list");
    list.innerHTML = `<tr><td colspan="3" style="text-align:center">Loading vehicles...</td></tr>`;

    try {
        const res = await fetch(`${API_BASE}/vehicles`, { headers: getAuthHeaders() });
        const result = await res.json();
        if (result.success && result.data.length > 0) {
            list.innerHTML = result.data.map(v => `
                <tr>
                    <td>${v.vehicleNumber}</td>
                    <td><span class="badge badge-info">${v.vehicleType}</span></td>
                    <td>
                        <button class="btn-secondary" style="padding: 0.25rem 0.5rem; border-color: #ef4444; color: #ef4444" onclick="deleteVehicle(${v.id})">Remove</button>
                    </td>
                </tr>
            `).join('');
        } else {
            list.innerHTML = `<tr><td colspan="3" style="text-align:center;color:var(--text-secondary)">No vehicles registered. Add one below.</td></tr>`;
        }
    } catch (err) {
        list.innerHTML = `<tr><td colspan="3" style="text-align:center;color:#ef4444">Failed to load vehicles.</td></tr>`;
    }
}

async function addVehicle(vehicleNumber, vehicleType) {
    showLoader();
    try {
        const res = await fetch(`${API_BASE}/vehicles`, {
            method: "POST",
            headers: getAuthHeaders(),
            body: JSON.stringify({ vehicleNumber, vehicleType })
        });
        const result = await res.json();
        if (result.success) {
            showToast("Vehicle registered successfully");
            document.getElementById("vehicleNumber").value = "";
            loadMyVehicles();
        } else {
            showToast(result.message || "Failed to add vehicle", "error");
        }
    } catch (err) {
        showToast("Error connecting to server", "error");
    } finally {
        hideLoader();
    }
}

async function deleteVehicle(id) {
    if (!confirm("Are you sure you want to remove this vehicle?")) return;
    showLoader();
    try {
        const res = await fetch(`${API_BASE}/vehicles/${id}`, {
            method: "DELETE",
            headers: getAuthHeaders()
        });
        const result = await res.json();
        if (result.success) {
            showToast("Vehicle removed successfully");
            loadMyVehicles();
        } else {
            showToast(result.message || "Failed to delete vehicle", "error");
        }
    } catch (err) {
        showToast("Error connecting to server", "error");
    } finally {
        hideLoader();
    }
}

async function loadMyHistory() {
    const list = document.getElementById("history-table-body");
    list.innerHTML = `<tr><td colspan="6" style="text-align:center">Loading history...</td></tr>`;

    try {
        const res = await fetch(`${API_BASE}/reservations/history`, { headers: getAuthHeaders() });
        const result = await res.json();
        if (result.success && result.data.length > 0) {
            // Sort by booking time desc
            const data = result.data.sort((a,b) => new Date(b.bookingTime) - new Date(a.bookingTime));
            list.innerHTML = data.map(r => {
                let badgeClass = "badge-warning";
                if (r.reservationStatus === 'CONFIRMED') badgeClass = "badge-success";
                if (r.reservationStatus === 'CANCELLED') badgeClass = "badge-danger";
                if (r.reservationStatus === 'COMPLETED') badgeClass = "badge-info";

                let actionHtml = "";
                if (r.reservationStatus === 'PENDING') {
                    actionHtml = `<a href="payment.html?id=${r.id}" class="btn-primary" style="padding: 0.3rem 0.6rem;font-size:0.85rem">Pay Now</a>`;
                } else if (r.reservationStatus === 'CONFIRMED') {
                    actionHtml = `
                        <div style="display:flex;gap:5px">
                            <a href="reservation.html?id=${r.id}" class="btn-secondary" style="padding: 0.3rem 0.6rem;font-size:0.85rem">View QR</a>
                            <button class="btn-secondary" style="padding: 0.3rem 0.6rem;font-size:0.85rem;border-color:#ef4444;color:#ef4444" onclick="cancelBooking(${r.id})">Cancel</button>
                        </div>
                    `;
                } else {
                    actionHtml = `<a href="reservation.html?id=${r.id}" class="btn-secondary" style="padding: 0.3rem 0.6rem;font-size:0.85rem">Receipt</a>`;
                }

                return `
                    <tr>
                        <td>#RES-${r.id}</td>
                        <td>${r.parkingLotName} (${r.slotNumber})</td>
                        <td>${formatDateTime(r.startTime)}</td>
                        <td>${formatDateTime(r.endTime)}</td>
                        <td><span class="badge ${badgeClass}">${r.reservationStatus}</span></td>
                        <td>${actionHtml}</td>
                    </tr>
                `;
            }).join('');
        } else {
            list.innerHTML = `<tr><td colspan="6" style="text-align:center;color:var(--text-secondary)">No reservations found.</td></tr>`;
        }
    } catch (err) {
        list.innerHTML = `<tr><td colspan="6" style="text-align:center;color:#ef4444">Failed to load reservation history.</td></tr>`;
    }
}

async function cancelBooking(id) {
    if (!confirm("Are you sure you want to cancel this reservation?")) return;
    showLoader();
    try {
        const res = await fetch(`${API_BASE}/reservations/${id}`, {
            method: "DELETE",
            headers: getAuthHeaders()
        });
        const result = await res.json();
        if (result.success) {
            showToast("Reservation cancelled successfully");
            loadMyHistory();
            loadDashboardStats();
        } else {
            showToast(result.message || "Failed to cancel", "error");
        }
    } catch (err) {
        showToast("Error connecting to server", "error");
    } finally {
        hideLoader();
    }
}

async function loadProfileForm() {
    try {
        const res = await fetch(`${API_BASE}/users/profile`, { headers: getAuthHeaders() });
        const result = await res.json();
        if (result.success) {
            document.getElementById("name").value = result.data.name;
            document.getElementById("email").value = result.data.email;
            document.getElementById("phone").value = result.data.phoneNumber || "";
        }
    } catch (err) {
        showToast("Failed to load profile details", "error");
    }
}

async function updateProfile() {
    const name = document.getElementById("name").value;
    const email = document.getElementById("email").value;
    const phone = document.getElementById("phone").value;
    const password = document.getElementById("password").value;

    showLoader();
    try {
        const res = await fetch(`${API_BASE}/users/profile`, {
            method: "PUT",
            headers: getAuthHeaders(),
            body: JSON.stringify({ name, email, phoneNumber: phone, password })
        });
        const result = await res.json();
        if (result.success) {
            showToast("Profile updated successfully");
            localStorage.setItem("name", result.data.name);
            localStorage.setItem("email", result.data.email);
            document.getElementById("password").value = "";
        } else {
            showToast(result.message || "Failed to update profile", "error");
        }
    } catch (err) {
        showToast("Error connecting to server", "error");
    } finally {
        hideLoader();
    }
}

function formatDateTime(isoStr) {
    if (!isoStr) return "-";
    const date = new Date(isoStr);
    return date.toLocaleString('en-IN', {
        day: '2-digit',
        month: 'short',
        hour: '2-digit',
        minute: '2-digit',
        hour12: true
    });
}
