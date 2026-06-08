/* ═══════════════════════════════════════════════════
   METAS DE AHORRO — metas.js
═══════════════════════════════════════════════════ */

/* ── Variables globales ────────────────────────── */
let chartEvolucion = null;

/* ══════════════════════════════════════════════════
   MODAL: abrir / cerrar
══════════════════════════════════════════════════ */
function abrirModal(id) {
    document.getElementById(id).classList.add('open');
    document.body.style.overflow = 'hidden';
}
function cerrarModal(id) {
    document.getElementById(id).classList.remove('open');
    document.body.style.overflow = '';
}
function cerrarModalAlClick(e, id) {
    if (e.target === e.currentTarget) cerrarModal(id);
}
document.addEventListener('keydown', e => {
    if (e.key === 'Escape') {
        ['modal-crear', 'modal-editar', 'modal-aporte', 'modal-historial']
            .forEach(id => cerrarModal(id));
    }
});

/* ══════════════════════════════════════════════════
   MODAL CREAR META
══════════════════════════════════════════════════ */
function abrirModalCrear() {
    abrirModal('modal-crear');
}

/* ══════════════════════════════════════════════════
   MODAL EDITAR META
══════════════════════════════════════════════════ */
function abrirModalEditar(id, nombre, descripcion, montoObjetivo, fechaLimite) {
    document.getElementById('editId').value          = id;
    document.getElementById('editNombre').value      = nombre;
    document.getElementById('editDescripcion').value = descripcion || '';
    document.getElementById('editMonto').value       = montoObjetivo;
    document.getElementById('editFecha').value       = fechaLimite || '';
    document.getElementById('form-editar').action    = '/metas/editar/' + id;
    abrirModal('modal-editar');
}

/* ══════════════════════════════════════════════════
   MODAL APORTE RÁPIDO
══════════════════════════════════════════════════ */
function abrirModalAporte(metaId, metaNombre, montoObjetivo, montoActual) {
    document.getElementById('aporteMetaId').value   = metaId;
    document.getElementById('aporteMetaNombre').textContent = metaNombre;

    // Slider máximo = lo que falta para completar (o montoObjetivo si ya no queda)
    const falta = Math.max(montoObjetivo - montoActual, 0);
    const sliderMax = falta > 0 ? falta : montoObjetivo;
    const slider = document.getElementById('sliderAporte');
    slider.max   = sliderMax;
    slider.value = Math.round(sliderMax * 0.25);
    actualizarDisplayAporte(slider.value);
    abrirModal('modal-aporte');
}

function actualizarDisplayAporte(val) {
    const num = Number(val);
    document.getElementById('aporteMontoDisplay').textContent =
        '$' + num.toLocaleString('es-CO');
    document.getElementById('aporteMontoInput').value = num;
}

/* ══════════════════════════════════════════════════
   MODAL HISTORIAL APORTES
══════════════════════════════════════════════════ */
function abrirModalHistorial(metaId, metaNombre) {
    document.getElementById('historialTitulo').textContent = metaNombre;
    document.getElementById('historial-lista-contenido').innerHTML =
        '<div class="historial-vacio"><i class="bi bi-hourglass-split"></i> Cargando...</div>';
    abrirModal('modal-historial');

    fetch('/metas/' + metaId + '/aportes')
        .then(r => r.json())
        .then(aportes => {
            const contenedor = document.getElementById('historial-lista-contenido');
            if (!aportes || aportes.length === 0) {
                contenedor.innerHTML = '<div class="historial-vacio">Sin aportes registrados aún</div>';
                return;
            }
            contenedor.innerHTML = aportes.map(a => `
                <div class="aporte-item">
                    <div class="aporte-dot"></div>
                    <div class="aporte-info">
                        <div class="aporte-fecha">${a.fecha}</div>
                        <div class="aporte-desc">${a.descripcion || 'Sin descripción'}</div>
                    </div>
                    <div class="aporte-monto">$${Number(a.monto).toLocaleString('es-CO')}</div>
                    <form action="/metas/aportes/eliminar/${a.id}" method="post" style="margin:0">
                        <button type="submit" class="btn-eliminar-aporte"
                                onclick="return confirm('¿Eliminar este aporte?')"
                                title="Eliminar">
                            <i class="bi bi-trash3"></i>
                        </button>
                    </form>
                </div>
            `).join('');
        })
        .catch(() => {
            document.getElementById('historial-lista-contenido').innerHTML =
                '<div class="historial-vacio">Error al cargar aportes</div>';
        });
}

/* ══════════════════════════════════════════════════
   CHIPS MONTO RÁPIDO
══════════════════════════════════════════════════ */
function setMontoChip(chip, val, inputId) {
    document.getElementById(inputId).value = val;
    chip.closest('.monto-chips').querySelectorAll('.monto-chip')
        .forEach(c => c.classList.remove('active'));
    chip.classList.add('active');
}

/* ══════════════════════════════════════════════════
   GRÁFICO EVOLUCIÓN (Chart.js)
══════════════════════════════════════════════════ */
function renderChart(data) {
    const ctx = document.getElementById('chartEvolucion');
    if (!ctx) return;

    const labels = Object.keys(data).map(k => {
        const [y, m] = k.split('-');
        const meses = ['Ene','Feb','Mar','Abr','May','Jun','Jul','Ago','Sep','Oct','Nov','Dic'];
        return meses[parseInt(m) - 1] + ' ' + y.slice(2);
    });
    const valores = Object.values(data).map(v => parseFloat(v));

    if (chartEvolucion) chartEvolucion.destroy();

    chartEvolucion = new Chart(ctx, {
        type: 'line',
        data: {
            labels,
            datasets: [{
                label: 'Ahorro acumulado',
                data: valores,
                borderColor: '#7c43f2',
                backgroundColor: (context) => {
                    const chart = context.chart;
                    const { ctx: c, chartArea } = chart;
                    if (!chartArea) return 'transparent';
                    const gradient = c.createLinearGradient(0, chartArea.top, 0, chartArea.bottom);
                    gradient.addColorStop(0, 'rgba(124,67,242,.35)');
                    gradient.addColorStop(1, 'rgba(124,67,242,.01)');
                    return gradient;
                },
                fill: true,
                tension: 0.45,
                pointBackgroundColor: '#ed437d',
                pointBorderColor: '#0F172A',
                pointBorderWidth: 2,
                pointRadius: 5,
                pointHoverRadius: 7,
                borderWidth: 2.5,
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: { display: false },
                tooltip: {
                    backgroundColor: '#1E293B',
                    titleColor: 'rgba(255,255,255,.6)',
                    bodyColor: '#fff',
                    borderColor: 'rgba(124,67,242,.3)',
                    borderWidth: 1,
                    callbacks: {
                        label: ctx => ' $' + ctx.parsed.y.toLocaleString('es-CO')
                    }
                }
            },
            scales: {
                x: {
                    grid: { color: 'rgba(255,255,255,.05)', drawBorder: false },
                    ticks: { color: 'rgba(255,255,255,.35)', font: { size: 11 } }
                },
                y: {
                    grid: { color: 'rgba(255,255,255,.05)', drawBorder: false },
                    ticks: {
                        color: 'rgba(255,255,255,.35)',
                        font: { size: 11 },
                        callback: v => '$' + (v >= 1000000
                            ? (v/1000000).toFixed(1) + 'M'
                            : v >= 1000 ? (v/1000).toFixed(0) + 'k' : v)
                    }
                }
            }
        }
    });
}

/* Cambio de meta en selector del gráfico */
function cambiarMetaChart(metaId) {
    if (!metaId) return;
    fetch('/metas/' + metaId + '/evolucion')
        .then(r => r.json())
        .then(data => renderChart(data))
        .catch(() => {});
}

/* ══════════════════════════════════════════════════
   CALENDARIO CONTRIBUCIONES
══════════════════════════════════════════════════ */
function renderCalendario(actividadData) {
    const grid = document.getElementById('calendar-grid');
    if (!grid) return;

    const hoy = new Date();
    // 364 días atrás + hoy = 365 días, empezamos en domingo
    const inicio = new Date(hoy);
    inicio.setDate(inicio.getDate() - 364);
    // Retroceder al domingo de esa semana
    while (inicio.getDay() !== 0) inicio.setDate(inicio.getDate() - 1);

    const celdas = [];
    const cursor = new Date(inicio);

    while (cursor <= hoy) {
        const iso = cursor.toISOString().slice(0, 10);
        const count = actividadData[iso] || 0;
        let nivel = 0;
        if (count === 1) nivel = 1;
        else if (count === 2) nivel = 2;
        else if (count === 3) nivel = 3;
        else if (count >= 4)  nivel = 4;

        const cell = document.createElement('div');
        cell.className = 'cal-cell' + (nivel > 0 ? ' nivel-' + nivel : '');
        cell.title = iso + (count > 0 ? ' — ' + count + ' aporte(s)' : '');
        celdas.push(cell);
        cursor.setDate(cursor.getDate() + 1);
    }

    grid.innerHTML = '';
    celdas.forEach(c => grid.appendChild(c));
}

/* ══════════════════════════════════════════════════
   TOAST AUTO-HIDE
══════════════════════════════════════════════════ */
setTimeout(() => {
    document.querySelectorAll('.toast').forEach(t => {
        t.style.transition = 'opacity .6s';
        t.style.opacity = '0';
        setTimeout(() => t.remove(), 700);
    });
}, 3000);

/* ══════════════════════════════════════════════════
   INIT: ejecutar al cargar
══════════════════════════════════════════════════ */
document.addEventListener('DOMContentLoaded', () => {
    // Gráfico evolución
    const evolucionRaw = window.EVOLUCION_JSON;
    if (evolucionRaw && Object.keys(evolucionRaw).length > 0) {
        renderChart(evolucionRaw);
    }

    // Calendario contribuciones
    const actividadRaw = window.ACTIVIDAD_JSON;
    if (actividadRaw) {
        renderCalendario(actividadRaw);
    }
});