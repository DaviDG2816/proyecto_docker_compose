const apiBaseInput = document.getElementById('api-base');
const statusBadge = document.getElementById('status-badge');

/**
 * Obtiene la URL base de la API. Cuando se sirve por Nginx usa rutas relativas;
 * si se abre como archivo local (file://) apunta al puerto del backend en Docker.
 */
function getApiBase() {
    const custom = apiBaseInput.value.trim().replace(/\/+$/, '');
    if (custom) {
        return custom;
    }
    return window.location.protocol === 'file:' ? 'http://localhost:8090' : '';
}

/**
 * Realiza una petición GET al backend y mide el tiempo de respuesta.
 */
async function requestApi(path, expectJson = false) {
    const start = performance.now();
    const resp = await fetch(`${getApiBase()}${path}`, {
        headers: { Accept: expectJson ? 'application/json' : 'text/plain, */*' }
    });
    const ms = Math.round(performance.now() - start);

    if (!resp.ok) {
        throw new Error(`HTTP ${resp.status}`);
    }

    const data = expectJson ? await resp.json() : await resp.text();
    return { data, ms };
}

function setResultState(element, text, state) {
    element.textContent = text;
    element.classList.remove('muted', 'ok', 'error');
    if (state) {
        element.classList.add(state);
    }
}

function setStatusBadge(text, state) {
    statusBadge.textContent = text;
    statusBadge.className = `badge badge-${state}`;
}

/**
 * Consulta un endpoint de texto plano (/saludar, /ping, /test_cd) y actualiza su tarjeta.
 */
async function runTextEndpoint(path, targetId, buttonEl) {
    const outputEl = document.getElementById(targetId);
    if (buttonEl) {
        buttonEl.disabled = true;
    }
    setResultState(outputEl, 'Consultando...', 'muted');

    try {
        const { data, ms } = await requestApi(path, false);
        setResultState(outputEl, `${data} (${ms} ms)`, 'ok');
        if (path === '/ping') {
            setStatusBadge(`En línea (${ms} ms)`, 'ok');
        }
    } catch (err) {
        setResultState(outputEl, `Error: ${err.message}`, 'error');
        if (path === '/ping') {
            setStatusBadge('Sin conexión', 'error');
        }
    } finally {
        if (buttonEl) {
            buttonEl.disabled = false;
        }
    }
}

/**
 * Envía los dos operandos a GET /sumar?numero1=&numero2=.
 */
async function handleSumar(event) {
    event.preventDefault();
    const n1 = document.getElementById('numero1').value.trim();
    const n2 = document.getElementById('numero2').value.trim();
    const outputEl = document.getElementById('out-sumar');
    const btn = document.getElementById('btn-sumar');

    if (!/^-?\d+$/.test(n1) || !/^-?\d+$/.test(n2)) {
        setResultState(outputEl, 'Ingresa números enteros válidos.', 'error');
        return;
    }

    btn.disabled = true;
    setResultState(outputEl, 'Calculando...', 'muted');

    try {
        const query = new URLSearchParams({ numero1: n1, numero2: n2 }).toString();
        const { data, ms } = await requestApi(`/sumar?${query}`, false);
        setResultState(outputEl, `${n1} + ${n2} = ${data} (${ms} ms)`, 'ok');
    } catch (err) {
        setResultState(outputEl, `Error al sumar: ${err.message}`, 'error');
    } finally {
        btn.disabled = false;
    }
}

/**
 * Carga todos los registros de la tabla `prueba` desde GET /lista.
 */
async function cargarLista() {
    const tbody = document.getElementById('lista');
    const estado = document.getElementById('estado');
    const btn = document.getElementById('recargar');

    btn.disabled = true;
    estado.textContent = 'Cargando...';

    try {
        const { data, ms } = await requestApi('/lista', true);
        tbody.innerHTML = '';

        if (data.length === 0) {
            const tr = document.createElement('tr');
            const td = document.createElement('td');
            td.colSpan = 2;
            td.className = 'muted';
            td.textContent = 'No hay registros en la tabla prueba.';
            tr.appendChild(td);
            tbody.appendChild(tr);
        } else {
            data.forEach((item) => {
                const tr = document.createElement('tr');
                const tdId = document.createElement('td');
                const tdDesc = document.createElement('td');
                tdId.textContent = item.pru_id;
                tdDesc.textContent = item.pru_desc;
                tr.appendChild(tdId);
                tr.appendChild(tdDesc);
                tbody.appendChild(tr);
            });
        }

        estado.textContent = `${data.length} registro(s) · ${ms} ms`;
    } catch (err) {
        tbody.innerHTML = '';
        estado.textContent = `Error al cargar /lista: ${err.message}`;
    } finally {
        btn.disabled = false;
    }
}

async function refreshAll() {
    const buttons = document.querySelectorAll('[data-endpoint]');
    const endpointTasks = Array.from(buttons).map((btn) =>
        runTextEndpoint(btn.dataset.endpoint, btn.dataset.target, btn)
    );
    await Promise.all([...endpointTasks, cargarLista()]);
}

document.querySelectorAll('[data-endpoint]').forEach((btn) => {
    btn.addEventListener('click', () => {
        runTextEndpoint(btn.dataset.endpoint, btn.dataset.target, btn);
    });
});

document.getElementById('form-sumar').addEventListener('submit', handleSumar);
document.getElementById('recargar').addEventListener('click', cargarLista);
document.getElementById('btn-check-all').addEventListener('click', refreshAll);

window.addEventListener('DOMContentLoaded', () => {
    if (window.location.protocol === 'file:') {
        apiBaseInput.value = 'http://localhost:8090';
    }
    refreshAll();
});
