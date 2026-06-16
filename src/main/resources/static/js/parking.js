// ParkPilot - Parking Lots Search and Query Manager

document.addEventListener("DOMContentLoaded", () => {
    checkAuthentication();

    const searchInput = document.getElementById("lot-search-input");
    const searchBtn = document.getElementById("lot-search-btn");

    loadLots();

    if (searchBtn && searchInput) {
        searchBtn.addEventListener("click", () => {
            loadLots(searchInput.value);
        });
        searchInput.addEventListener("keypress", (e) => {
            if (e.key === 'Enter') {
                loadLots(searchInput.value);
            }
        });
    }
});

async function loadLots(query = "") {
    const container = document.getElementById("lots-container");
    if (!container) return;

    container.innerHTML = `<div style="grid-column: 1/-1; text-align: center; padding: 2rem">Searching lots...</div>`;

    try {
        let url = `${API_BASE}/lots`;
        if (query) {
            url += `?query=${encodeURIComponent(query)}`;
        }

        const res = await fetch(url, { headers: getAuthHeaders() });
        const result = await res.json();

        if (result.success && result.data.length > 0) {
            container.innerHTML = result.data.map(lot => {
                const isFull = lot.availableSlots === 0;
                return `
                    <div class="lot-card">
                        <h3 class="lot-name">${lot.name}</h3>
                        <div class="lot-details">
                            <p><strong>Address:</strong> ${lot.address}</p>
                            <p><strong>City:</strong> ${lot.city}</p>
                            <p><strong>Capacity:</strong> ${lot.totalSlots} total bays</p>
                            <p><strong>Location:</strong> ${lot.latitude.toFixed(4)}° N, ${lot.longitude.toFixed(4)}° E</p>
                        </div>
                        <div style="display:flex;justify-content:space-between;align-items:center;margin-top:auto">
                            <span class="badge ${isFull ? 'badge-danger' : 'badge-success'}">
                                ${lot.availableSlots} / ${lot.totalSlots} Slots Free
                            </span>
                            <a href="slots.html?lotId=${lot.id}" class="btn-primary" style="padding:0.4rem 1rem;font-size:0.9rem;${isFull ? 'background-color:#64748b;pointer-events:none' : ''}">
                                ${isFull ? 'House Full' : 'Book Bay'}
                            </a>
                        </div>
                    </div>
                `;
            }).join('');
        } else {
            container.innerHTML = `<div style="grid-column: 1/-1; text-align: center; padding: 2rem; color:var(--text-secondary)">No parking lots found matching query.</div>`;
        }
    } catch (err) {
        container.innerHTML = `<div style="grid-column: 1/-1; text-align: center; padding: 2rem; color:#ef4444">Failed to fetch parking locations.</div>`;
        console.error(err);
    }
}
