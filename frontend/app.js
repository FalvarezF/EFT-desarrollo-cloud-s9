import { PublicClientApplication } from "@azure/msal-browser";

// CONFIGURACION API
const API_URL = "http://localhost:8083/bff";

// CONFIGURACION MICROSOFT ENTRA ID
const msalConfig = {
    auth: {
        clientId: "87b2c85d-b09d-42fc-b744-695bab25bf33",
        authority: "https://login.microsoftonline.com/f6103b98-7113-4aee-9a36-9e79baf5aaad",
        redirectUri: "http://localhost:5500"
    },
    cache: {
        cacheLocation: "localStorage",
        storeAuthStateInCookie: false
    }
};

const msalInstance = new PublicClientApplication(msalConfig);

const loginRequest = {
    scopes: [
        "openid",
        "profile",
        "email",
        "https://angelcacerescloud.onmicrosoft.com/87b2c85d-b09d-42fc-b744-695bab25bf33/access_as_user"
    ]
};

// VARIABLES
let events = [];
let selectedEvent = null;
let currentAccount = null;

// ELEMENTOS HTML
const eventsContainer = document.getElementById("events-container");
const purchaseSection = document.getElementById("purchase-section");
const purchaseForm = document.getElementById("purchase-form");
const quantityInput = document.getElementById("quantity");

const selectedEventElement = document.getElementById("selected-event");
const unitPriceElement = document.getElementById("unit-price");
const totalPriceElement = document.getElementById("total-price");
const purchaseResult = document.getElementById("purchase-result");

const loginButton = document.getElementById("login-button");
const logoutButton = document.getElementById("logout-button");
const userInfo = document.getElementById("user-info");

// AUTENTICACION
async function initializeAuthentication() {
    try {
        await msalInstance.initialize();

        const response = await msalInstance.handleRedirectPromise();

        currentAccount = response?.account ||
            msalInstance.getAllAccounts()[0] || null;

        updateAuthenticationUI();

    } catch (error) {
        console.error("Error inicializando Azure:", error);
        userInfo.textContent = "Error al iniciar la autenticacion.";
    }
}

function updateAuthenticationUI() {
    if (currentAccount) {
        loginButton.classList.add("hidden");
        logoutButton.classList.remove("hidden");

        const name = currentAccount.name || currentAccount.username;
        userInfo.textContent = `Sesion iniciada: ${name}`;

        document.getElementById("userId").value =
            currentAccount.username;

    } else {
        loginButton.classList.remove("hidden");
        logoutButton.classList.add("hidden");
        userInfo.textContent = "Inicia sesion para comprar entradas.";
    }
}

async function login() {
    try {
        await msalInstance.loginRedirect({
            ...loginRequest,
            prompt: "select_account"
        });
    } catch (error) {
        console.error("Error iniciando sesion:", error);
        userInfo.textContent = "No fue posible iniciar sesion.";
    }
}

async function logout() {
    if (!currentAccount) return;

    await msalInstance.logoutRedirect({
        account: currentAccount,
        postLogoutRedirectUri: "http://localhost:5500"
    });
}

async function getAccessToken() {
    if (!currentAccount) {
        throw new Error("Debes iniciar sesion para continuar.");
    }

    const tokenRequest = {
        ...loginRequest,
        account: currentAccount
    };

    try {
        const response = await msalInstance.acquireTokenSilent(tokenRequest);
        return response.accessToken;

    } catch (error) {
        console.warn("Se requiere autenticacion nuevamente:", error);
        await msalInstance.acquireTokenRedirect(tokenRequest);
    }
}

// EVENTOS DE AUTENTICACION
loginButton.addEventListener("click", login);
logoutButton.addEventListener("click", logout);

// FORMATO DE MONEDA
function formatPrice(price) {
    return new Intl.NumberFormat("es-CL", {
        style: "currency",
        currency: "CLP",
        maximumFractionDigits: 0
    }).format(price);
}

// FORMATO DE FECHA
function formatDate(date) {
    return new Date(date).toLocaleString("es-CL", {
        dateStyle: "long",
        timeStyle: "short"
    });
}

// CONSULTAR EVENTOS
async function loadEvents() {
    try {
        const token = await getAccessToken();

        const response = await fetch(`${API_URL}/events`, {
            method: "GET",
            headers: {
                "Authorization": `Bearer ${token}`,
                "Content-Type": "application/json"
            }
        });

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
                <div class="event-price">${formatPrice(event.price)}</div>
                <button type="button" class="buy-button">
                    Comprar entradas
                </button>
            `;

            card.querySelector(".buy-button").addEventListener(
                "click",
                () => selectEvent(event.id)
            );

            eventsContainer.appendChild(card);
        });

    } catch (error) {
        eventsContainer.innerHTML = `
            <p class="error">
                Error al cargar eventos. Comprueba que los servicios esten funcionando.
            </p>
        `;

        console.error(error);
    }
}

// SELECCIONAR EVENTO
function selectEvent(eventId) {
    selectedEvent = events.find(event => event.id === eventId);

    if (!selectedEvent) return;

    purchaseSection.classList.remove("hidden");
    selectedEventElement.textContent = selectedEvent.name;
    unitPriceElement.textContent = formatPrice(selectedEvent.price);

    quantityInput.value = 1;
    updateTotal();
    purchaseResult.innerHTML = "";

    purchaseSection.scrollIntoView({ behavior: "smooth" });
}

// ACTUALIZAR TOTAL
function updateTotal() {
    if (!selectedEvent) return;

    const quantity = Math.max(1, Number(quantityInput.value) || 1);
    const total = selectedEvent.price * quantity;

    totalPriceElement.textContent = formatPrice(total);
}

quantityInput.addEventListener("input", updateTotal);

// PROCESAR COMPRA
purchaseForm.addEventListener("submit", async function(event) {
    event.preventDefault();

    if (!selectedEvent) return;

    if (!currentAccount) {
        purchaseResult.innerHTML = `
            <div class="error">
                Debes iniciar sesion con Microsoft para comprar.
            </div>
        `;
        return;
    }

    const userId = currentAccount.username;
    const quantity = Number(quantityInput.value);

    if (!Number.isInteger(quantity) || quantity < 1) {
        purchaseResult.innerHTML = `
            <div class="error">
                Ingresa una cantidad valida de entradas.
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
        const token = await getAccessToken();

        const response = await fetch(`${API_URL}/purchases`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                "Authorization": `Bearer ${token}`
            },
            body: JSON.stringify(purchase)
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(
                result.message || "Error al procesar la solicitud"
            );
        }

        const total = selectedEvent.price * quantity;

        purchaseResult.innerHTML = `
            <div class="success">
                <h3>Solicitud de compra enviada</h3>
                <p>Usuario: ${userId}</p>
                <p>Evento: ${selectedEvent.name}</p>
                <p>Entradas: ${quantity}</p>
                <p>Total solicitado: ${formatPrice(total)}</p>
                <p>Estado inicial: ${result.status}</p>
                <p>La solicitud fue enviada para su procesamiento.</p>
            </div>
        `;

    } catch (error) {
        purchaseResult.innerHTML = `
            <div class="error">${error.message}</div>
        `;

        console.error(error);
    }
});

// INICIAR APLICACION
async function startApplication() {
    await initializeAuthentication();

    if (currentAccount) {
        await loadEvents();
    } else {
        eventsContainer.innerHTML = `
            <p class="info-message">
                Inicia sesión con Microsoft para consultar los eventos disponibles.
            </p>
        `;
    }
}

startApplication();

// DIAGNOSTICO TEMPORAL DE ROLES AZURE
async function checkUserRoles() {
    try {
        const token = await getAccessToken();

        const base64 = token.split(".")[1]
            .replace(/-/g, "+")
            .replace(/_/g, "/");

        const payload = JSON.parse(
            decodeURIComponent(
                atob(base64).split("").map(c =>
                    "%" + c.charCodeAt(0).toString(16).padStart(2, "0")
                ).join("")
            )
        );

        console.log("Usuario:", payload.preferred_username || payload.upn);
        console.log("Roles Azure:", payload.roles || []);
        console.log("Audiencia:", payload.aud);
        console.log("Emisor ISS:", payload.iss);

    } catch (error) {
        console.error("Error verificando roles:", error);
    }
}

window.checkUserRoles = checkUserRoles;



