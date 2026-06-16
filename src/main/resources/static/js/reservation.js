// ParkPilot - Reservation & Slots Map Manager

let selectedSlotId = null;
let currentLotId = null;

document.addEventListener("DOMContentLoaded", () => {
    checkAuthentication();

    const params = new URLSearchParams(window.location.search);
    currentLotId = params.get("lotId");

    if (currentLotId) {
        loadLotDetails(currentLotId);
        loadSlotsMap(currentLotId);

        // Connect WebSocket for live updates
        connectWebSocket({
            onSlotUpdate: (message) => {
                console.log("Websocket notification: " + message);
                // Refresh slots map live
                loadSlotsMap(currentLotId);
            }
        });
    }

    // Modal Close
    const closeBtn = document.getElementById("close-modal-btn");
    if (closeBtn) {
        closeBtn.addEventListener("click", closeModal);
    }

    const cancelBtn = document.getElementById("cancel-modal-btn");
    if (cancelBtn) {
        cancelBtn.addEventListener("click", closeModal);
    }

    // Reservation Submit
    const reserveForm = document.getElementById("reserve-form");
    if (reserveForm) {
        reserveForm.addEventListener("submit", handleReservationSubmit);
    }
});

async function loadLotDetails(lotId) {
    try {
        const res = await fetch(`${API_BASE}/lots/${lotId}`, { headers: getAuthHeaders() });
        const result = await res.json();
        if (result.success) {
            document.getElementById("lot-title").innerText = result.data.name;
            document.getElementById("lot-address").innerText = result.data.address + ", " + result.data.city;
        }
    } catch (err) {
        console.error("Failed to load lot title: ", err);
    }
}

async function loadSlotsMap(lotId) {
    const container = document.getElementById("slots-container");
    if (!container) return;

    try {
        const res = await fetch(`${API_BASE}/lots/${lotId}/slots`, { headers: getAuthHeaders() });
        const result = await res.json();

        if (result.success && result.data.length > 0) {
            container.innerHTML = result.data.map(slot => {
                let statusClass = "slot-available";
                if (slot.slotStatus === "RESERVED") statusClass = "slot-reserved";
                if (slot.slotStatus === "OCCUPIED") statusClass = "slot-occupied";

                return `
                    <div class="slot-box ${statusClass}" onclick="selectSlot(${slot.id}, '${slot.slotNumber}', '${slot.slotStatus}')">
                        <div>${slot.slotNumber}</div>
                        <div class="slot-type">${slot.slotType}</div>
                    </div>
                `;
            }).join('');
        } else {
            container.innerHTML = `<div style="grid-column: 1/-1; text-align: center">No slots configured in this lot.</div>`;
        }
    } catch (err) {
        container.innerHTML = `<div style="grid-column: 1/-1; text-align: center; color:#ef4444">Failed to load parking map.</div>`;
        console.error(err);
    }
}

function selectSlot(id, number, status) {
    if (status === "OCCUPIED") {
        showToast("This slot is currently occupied", "error");
        return;
    }
    if (status === "RESERVED") {
        showToast("This slot is already reserved by another user", "error");
        return;
    }

    selectedSlotId = id;
    document.getElementById("selected-slot-number").innerText = number;

    // Set default reservation times
    const now = new Date();
    const future = new Date(now.getTime() + 2 * 60 * 60 * 1000); // Default to 2 hours
    
    document.getElementById("startTime").value = formatLocalDateTime(now);
    document.getElementById("endTime").value = formatLocalDateTime(future);

    // Show Modal
    const modal = document.getElementById("reserve-modal");
    if (modal) modal.style.display = "flex";
}

function closeModal() {
    const modal = document.getElementById("reserve-modal");
    if (modal) modal.style.display = "none";
    selectedSlotId = null;
}

async function handleReservationSubmit(e) {
    e.preventDefault();
    if (!selectedSlotId) return;

    const startTime = document.getElementById("startTime").value;
    const endTime = document.getElementById("endTime").value;

    showLoader();
    try {
        const res = await fetch(`${API_BASE}/reservations`, {
            method: "POST",
            headers: getAuthHeaders(),
            body: JSON.stringify({
                parkingSlotId: selectedSlotId,
                startTime: startTime,
                endTime: endTime
            })
        });
        const result = await res.json();

        if (result.success) {
            showToast("Slot reserved successfully! Proceed to payment.");
            closeModal();
            setTimeout(() => {
                window.location.href = `payment.html?id=${result.data.id}`;
            }, 1000);
        } else {
            showToast(result.message || "Failed to book slot", "error");
        }
    } catch (err) {
        showToast("Server connection error", "error");
    } finally {
        hideLoader();
    }
}

function formatLocalDateTime(date) {
    const tzoffset = date.getTimezoneOffset() * 60000; //offset in milliseconds
    const localISOTime = (new Date(date - tzoffset)).toISOString().slice(0, 16);
    return localISOTime;
}
