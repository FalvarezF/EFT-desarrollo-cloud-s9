const API_URL = `${window.location.protocol}//${window.location.hostname}:8083/bff`;

let events = [];
let selectedEvent = null;

// Elementos HTML
const eventsContainer = document.getElementById("events-container");
const purchaseSection = document.getElementById("purchase-section");
const purchaseForm = document.getElementById("purchase-form");
const quantityInput = document.getElementById("quantity");

const selectedEventElement = document.getElementById("selected-event");
const unitPriceElement = document.getElementById("unit-price");
const totalPriceElement = document.getElementById("total-price");
const purchaseResult = document.getElementById("purchase-result");

// Formato de moneda chilena
function formatPrice(price) {
    return new Intl.NumberFormat("es-CL", {
        style: "currency",
        currency: "CLP",
        maximumFractionDigits: 0
    }).format(price);
}

// Formato de fecha
function formatDate(date) {
    return new Date(date).toLocaleString("es-CL", {
        dateStyle: "long",
        timeStyle: "short"
    });
}

// Consultar eventos al iniciar
async function loadEvents() {
    try {
        const response = await fetch(`${API_URL}/events`);

        if (!response.ok) {
            throw new Error("No se pudieron cargar los eventos");
        }

        events = await response.json();

        eventsContainer.innerHTML = "";

        const activeEvents = events.filter(event => event.active);

        if (activeEvents.length === 0) {
            eventsContainer.innerHTML = "<p>No hay eventos disponibles.</p>";
            return;
        }

        activeEvents.forEach(event => {

            const card = document.createElement("article");
            card.className = "event-card";

            card.innerHTML = `
                <h3>${event.name}</h3>

                <p>${event.description || "Evento disponible"}</p>

                <p><strong>Fecha:</strong> ${formatDate(event.eventDate)}</p>

                <div class="event-price">
                    ${formatPrice(event.price)}
                </div>

                <button type="button" onclick="selectEvent(${event.id})">
                    Comprar entradas
                </button>
            `;

            eventsContainer.appendChild(card);
        });

    } catch (error) {
        eventsContainer.innerHTML = `
            <p class="error">
                Error al cargar eventos. Comprueba que los servicios estén funcionando.
            </p>
        `;

        console.error(error);
    }
}

// Seleccionar evento
function selectEvent(eventId) {

    selectedEvent = events.find(event => event.id === eventId);

    if (!selectedEvent) {
        return;
    }

    purchaseSection.classList.remove("hidden");

    selectedEventElement.textContent = selectedEvent.name;

    unitPriceElement.textContent = formatPrice(selectedEvent.price);

    quantityInput.value = 1;

    updateTotal();

    purchaseResult.innerHTML = "";

    purchaseSection.scrollIntoView({
        behavior: "smooth"
    });
}

// Actualizar total automáticamente
function updateTotal() {

    if (!selectedEvent) {
        return;
    }

    const quantity = Math.max(1, Number(quantityInput.value) || 1);

    const total = selectedEvent.price * quantity;

    totalPriceElement.textContent = formatPrice(total);
}

quantityInput.addEventListener("input", updateTotal);

// Enviar compra al BFF
purchaseForm.addEventListener("submit", async function(event) {

    event.preventDefault();

    if (!selectedEvent) {
        return;
    }

    const userId = document.getElementById("userId").value.trim();

    const quantity = Number(quantityInput.value);

    if (!userId || !Number.isInteger(quantity) || quantity < 1) {
        purchaseResult.innerHTML = `
            <div class="error">
                Ingresa un usuario y una cantidad válida de entradas.
            </div>
        `;
        return;
    }

    const purchase = {
        userId: userId,
        eventId: selectedEvent.id,
        quantity: quantity
    };

    try {

        const response = await fetch(`${API_URL}/purchases`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(purchase)
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.message || "Error al procesar la solicitud");
        }

        const total = selectedEvent.price * quantity;

        purchaseResult.innerHTML = `
            <div class="success">
                <h3>¡Solicitud de compra enviada!</h3>

                <p>Usuario: ${userId}</p>
                <p>Evento: ${selectedEvent.name}</p>
                <p>Entradas: ${quantity}</p>
                <p>Total solicitado: ${formatPrice(total)}</p>
                <p>Estado inicial: ${result.status}</p>

                <p>La solicitud fue enviada correctamente para su procesamiento.</p>
            </div>
        `;

    } catch (error) {

        purchaseResult.innerHTML = `
            <div class="error">
                ${error.message}
            </div>
        `;

        console.error(error);
    }
});

// Cargar eventos al abrir la página
loadEvents();