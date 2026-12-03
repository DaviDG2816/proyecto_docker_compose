// Carga los registros del endpoint /lista del backend (vía Nginx proxy)
async function cargarLista() {
    const tbody = document.getElementById('lista');
    const estado = document.getElementById('estado');
    estado.textContent = 'Cargando...';

    try {
        const resp = await fetch('/lista', { headers: { 'Accept': 'application/json' } });
        if (!resp.ok) {
            throw new Error('HTTP ' + resp.status);
        }
        const data = await resp.json();

        tbody.innerHTML = '';
        data.forEach(item => {
            const tr = document.createElement('tr');
            const tdId = document.createElement('td');
            const tdDesc = document.createElement('td');
            tdId.textContent = item.pru_id;
            tdDesc.textContent = item.pru_desc;
            tr.appendChild(tdId);
            tr.appendChild(tdDesc);
            tbody.appendChild(tr);
        });

        estado.textContent = data.length + ' registro(s)';
    } catch (err) {
        console.error('Error al cargar /lista:', err);
        estado.textContent = 'Error al cargar datos: ' + err.message;
    }
}

document.getElementById('recargar').addEventListener('click', cargarLista);
window.addEventListener('DOMContentLoaded', cargarLista);
