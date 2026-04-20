const startBtn = document.getElementById("startBtn");
const pauseBtn = document.getElementById("pauseBtn");
const resetBtn = document.getElementById("resetBtn");
const addVehicleBtn = document.getElementById("addVehicleBtn");
const vehicleType = document.getElementById("vehicleType");
const vehicleDirection = document.getElementById("vehicleDirection");
const vehicleCount = document.getElementById("vehicleCount");
const speedSlider = document.getElementById("speedSlider");
const speedValue = document.getElementById("speedValue");
const densitySlider = document.getElementById("densitySlider");
const densityValue = document.getElementById("densityValue");
const smartModeToggle = document.getElementById("smartModeToggle");
const logBox = document.getElementById("logBox");
const vehicleLayer = document.getElementById("vehicleLayer");
const simStatus = document.getElementById("simStatus");
const totalVehicles = document.getElementById("totalVehicles");
const simTime = document.getElementById("simTime");
const avgWait = document.getElementById("avgWait");
const greenAxis = document.getElementById("greenAxis");

// Preset Buttons
const presetLightBtn = document.getElementById("presetLightBtn");
const presetMediumBtn = document.getElementById("presetMediumBtn");
const presetHeavyBtn = document.getElementById("presetHeavyBtn");

const laneCountEls = {
    NORTH: document.getElementById("countNorth"),
    SOUTH: document.getElementById("countSouth"),
    EAST: document.getElementById("countEast"),
    WEST: document.getElementById("countWest")
};

const signalEls = {
    NORTH: document.querySelector('.signal[data-direction="NORTH"]'),
    SOUTH: document.querySelector('.signal[data-direction="SOUTH"]'),
    EAST: document.querySelector('.signal[data-direction="EAST"]'),
    WEST: document.querySelector('.signal[data-direction="WEST"]')
};

// Simulation tracking variables
let startTime = null;
let isRunning = false;

async function api(path, options = {}) {
    const response = await fetch(path, {
        headers: { "Content-Type": "application/json" },
        ...options
    });

    if (!response.ok) {
        throw new Error(`API ${path} failed`);
    }
    return response.json();
}

function vehicleClass(type) {
    if (type === "AMBULANCE") return "ambulance";
    if (type === "BUS") return "bus";
    return "car";
}

function vehiclePosition(direction, position) {
    const normalized = (position + 30) / 130;
    const t = Math.max(0, Math.min(1, normalized));

    switch (direction) {
        case "NORTH":
            return { x: 47.5, y: 2 + t * 95, rotate: 90 };
        case "SOUTH":
            return { x: 51.3, y: 98 - t * 95, rotate: -90 };
        case "EAST":
            return { x: 98 - t * 95, y: 47.5, rotate: 180 };
        default:
            return { x: 2 + t * 95, y: 51.3, rotate: 0 };
    }
}

function renderVehicles(state) {
    vehicleLayer.innerHTML = "";

    Object.entries(state.laneVehicles).forEach(([direction, vehicles]) => {
        vehicles.forEach((v) => {
            const el = document.createElement("div");
            const pos = vehiclePosition(direction, v.position);

            el.className = `vehicle ${vehicleClass(v.type)}`;
            el.style.left = `${pos.x}%`;
            el.style.top = `${pos.y}%`;
            el.style.transform = `translate(-50%, -50%) rotate(${pos.rotate}deg)`;
            el.title = `${v.type} (${v.id})`;

            vehicleLayer.appendChild(el);
        });
    });
}

function renderSignals(state) {
    Object.entries(state.signals).forEach(([direction, signal]) => {
        const el = signalEls[direction];
        if (!el) return;

        el.querySelector(".red").classList.toggle("on", signal.currentColor === "RED");
        el.querySelector(".yellow").classList.toggle("on", signal.currentColor === "YELLOW");
        el.querySelector(".green").classList.toggle("on", signal.currentColor === "GREEN");
    });
}

function renderLaneCounts(state) {
    Object.entries(state.laneVehicles).forEach(([direction, list]) => {
        laneCountEls[direction].textContent = list.length;
    });
}

function updateMetrics(state) {
    // Total vehicles
    let total = 0;
    Object.values(state.laneVehicles).forEach(lane => {
        total += lane.length;
    });
    totalVehicles.textContent = total;

    // Simulation time
    if (state.running && !startTime) {
        startTime = Date.now();
    } else if (!state.running) {
        startTime = null;
    }

    if (startTime) {
        const elapsed = Math.floor((Date.now() - startTime) / 1000);
        const minutes = Math.floor(elapsed / 60);
        const seconds = elapsed % 60;
        simTime.textContent = `${String(minutes).padStart(2, '0')}:${String(seconds).padStart(2, '0')}`;
    }

    // Green signal axis
    const greenAxes = {
        "NS": "N-S",
        "EW": "E-W"
    };
    greenAxis.textContent = greenAxes[state.greenAxis] || state.greenAxis;

    // Simulation status
    if (state.running) {
        simStatus.textContent = "🟢 Running";
        simStatus.style.color = "#27ae60";
        simStatus.style.background = "#d5f4e6";
    } else {
        simStatus.textContent = "⚫ Paused";
        simStatus.style.color = "#7f8c8d";
        simStatus.style.background = "#ecf0f1";
    }

    // Average wait time (simplified calculation)
    avgWait.textContent = "N/A";
}

function renderLogs(state) {
    logBox.innerHTML = state.logs
        .slice(-35)
        .map((line) => `<div class="log-line">${line}</div>`)
        .join("");
    logBox.scrollTop = logBox.scrollHeight;
}

function renderState(state) {
    renderSignals(state);
    renderVehicles(state);
    renderLaneCounts(state);
    renderLogs(state);
    updateMetrics(state);
}

async function refreshState() {
    try {
        const state = await api("/state");
        renderState(state);
        isRunning = state.running;
    } catch (e) {
        console.error(e);
    }
}

// ========== EVENT LISTENERS ==========

startBtn.addEventListener("click", async () => {
    await api("/start", { method: "POST" });
    startTime = Date.now();
    await refreshState();
});

pauseBtn.addEventListener("click", async () => {
    await api("/pause", { method: "POST" });
    await refreshState();
});

resetBtn.addEventListener("click", async () => {
    startTime = null;
    await api("/reset", { method: "POST" });
    simTime.textContent = "00:00";
    avgWait.textContent = "0s";
    await refreshState();
});

addVehicleBtn.addEventListener("click", async () => {
    const count = Math.max(1, Math.min(20, Number(vehicleCount.value) || 1));
    const selectedDirection = vehicleDirection.value;
    const directions = selectedDirection === "ALL"
        ? ["NORTH", "EAST", "SOUTH", "WEST"]
        : [selectedDirection];

    const requests = [];
    for (let i = 0; i < count; i++) {
        directions.forEach((direction) => {
            requests.push(api("/addVehicle", {
                method: "POST",
                body: JSON.stringify({
                    type: vehicleType.value,
                    direction
                })
            }));
        });
    }

    await Promise.all(requests);
    await refreshState();
});

speedSlider.addEventListener("input", async () => {
    speedValue.textContent = `${Number(speedSlider.value).toFixed(1)}x`;
    await api(`/speed?value=${speedSlider.value}`, { method: "POST" });
});

densitySlider.addEventListener("input", async () => {
    densityValue.textContent = `${densitySlider.value}%`;
    await api(`/density?value=${densitySlider.value}`, { method: "POST" });
});

smartModeToggle.addEventListener("change", async () => {
    await api(`/smartMode?enabled=${smartModeToggle.checked}`, { method: "POST" });
});

// ========== PRESET BUTTONS ==========

presetLightBtn.addEventListener("click", async () => {
    densitySlider.value = 25;
    densityValue.textContent = "25%";
    await api("/density?value=25", { method: "POST" });

    // Add light traffic
    vehicleType.value = "CAR";
    vehicleCount.value = 3;
    vehicleDirection.value = "ALL";
    await addVehicleBtn.click();
});

presetMediumBtn.addEventListener("click", async () => {
    densitySlider.value = 50;
    densityValue.textContent = "50%";
    await api("/density?value=50", { method: "POST" });

    // Add medium traffic
    vehicleType.value = "CAR";
    vehicleCount.value = 6;
    vehicleDirection.value = "ALL";
    await addVehicleBtn.click();
});

presetHeavyBtn.addEventListener("click", async () => {
    densitySlider.value = 80;
    densityValue.textContent = "80%";
    await api("/density?value=80", { method: "POST" });

    // Add heavy traffic
    vehicleType.value = "CAR";
    vehicleCount.value = 10;
    vehicleDirection.value = "ALL";
    await addVehicleBtn.click();
});

// ========== AUTO-REFRESH ==========
setInterval(refreshState, 500);
refreshState();
