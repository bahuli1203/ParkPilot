// ParkPilot - Payment Invoice and Processing

let activeReservationId = null;
let calculatedAmount = 0.0;

document.addEventListener("DOMContentLoaded", () => {
    checkAuthentication();

    const params = new URLSearchParams(window.location.search);
    activeReservationId = params.get("id");

    if (activeReservationId) {
        loadInvoiceDetails(activeReservationId);
    }

    const payForm = document.getElementById("payment-form");
    if (payForm) {
        payForm.addEventListener("submit", handlePaymentSubmit);
    }
});

async function loadInvoiceDetails(resId) {
    try {
        const res = await fetch(`${API_BASE}/reservations/${resId}`, { headers: getAuthHeaders() });
        const result = await res.json();

        if (result.success) {
            const data = result.data;
            document.getElementById("invoice-lot-name").innerText = data.parkingLotName;
            document.getElementById("invoice-slot-number").innerText = data.slotNumber;
            document.getElementById("invoice-start-time").innerText = formatDateTime(data.startTime);
            document.getElementById("invoice-end-time").innerText = formatDateTime(data.endTime);

            // Calculate duration-based amount (100 Rs/hour, min 1 hour)
            const start = new Date(data.startTime);
            const end = new Date(data.endTime);
            const hours = Math.max(1, Math.ceil((end - start) / (1000 * 60 * 60)));
            calculatedAmount = hours * 100.00;

            document.getElementById("invoice-amount").innerText = `₹${calculatedAmount.toFixed(2)}`;
            document.getElementById("summary-total").innerText = `₹${calculatedAmount.toFixed(2)}`;
        }
    } catch (err) {
        showToast("Failed to fetch invoice details", "error");
        console.error(err);
    }
}

async function handlePaymentSubmit(e) {
    e.preventDefault();
    if (!activeReservationId) return;

    const paymentMethod = document.getElementById("paymentMethod").value;
    const cardNumber = document.getElementById("cardNumber").value;

    if (cardNumber.length < 16) {
        showToast("Invalid card details", "error");
        return;
    }

    showLoader();
    try {
        const res = await fetch(`${API_BASE}/payments`, {
            method: "POST",
            headers: getAuthHeaders(),
            body: JSON.stringify({
                reservationId: activeReservationId,
                amount: calculatedAmount,
                paymentMethod: paymentMethod
            })
        });
        const result = await res.json();

        if (result.success) {
            showToast("Payment Successful!");
            // Display success modal or screen
            const cardSection = document.getElementById("payment-details-card");
            if (cardSection) {
                cardSection.innerHTML = `
                    <div style="text-align:center;padding:3rem 1rem;display:flex;flex-direction:column;gap:1.5rem;align-items:center">
                        <div style="width:80px;height:80px;background-color:rgba(16,185,129,0.1);color:#10b981;border-radius:50%;display:flex;align-items:center;justify-content:center;font-size:3.5rem">✓</div>
                        <h2 style="color:var(--accent-navy)">Transaction Successful</h2>
                        <p style="color:var(--text-secondary)">Your booking is confirmed. You can now download the entry QR code ticket.</p>
                        <a href="reservation.html?id=${activeReservationId}" class="btn-primary" style="margin-top:1rem">View QR Ticket</a>
                    </div>
                `;
            }
        } else {
            showToast(result.message || "Payment processing failed", "error");
        }
    } catch (err) {
        showToast("Server connection error", "error");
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
