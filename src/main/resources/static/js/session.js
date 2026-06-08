/* ============================================================
   DICEBEAR AVATAR PICKER
   Estilos disponibles: https://www.dicebear.com/styles/
============================================================ */
const STYLES = [
    { id: 'adventurer',        label: 'Aventurero' },
    { id: 'avataaars',         label: 'Cartoon' },
    { id: 'big-smile',         label: 'Smile' },
    { id: 'bottts',            label: 'Robot' },
    { id: 'croodles',          label: 'Doodle' },
    { id: 'fun-emoji',         label: 'Emoji' },
    { id: 'icons',             label: 'Íconos' },
    { id: 'lorelei',           label: 'Lorelei' },
    { id: 'micah',             label: 'Micah' },
    { id: 'miniavs',           label: 'Mini' },
];

const API = 'https://api.dicebear.com/9.x';

let currentStyle = STYLES[0].id;
let currentSeed  = randomWord();

/* ── Utilidades ── */
function randomWord() {
    return Math.random().toString(36).slice(2, 10);
}

function avatarUrl(style, seed) {
    return `${API}/${style}/svg?seed=${seed}&radius=50`;
}

/* ── Render miniatura de cada estilo ── */
function buildStyleGrid() {
    const container = document.getElementById('avatarStyles');
    container.innerHTML = '';

    STYLES.forEach(s => {
        const btn = document.createElement('button');
        btn.type = 'button';
        btn.className = 'avatar-style-btn' + (s.id === currentStyle ? ' active' : '');
        btn.dataset.style = s.id;

        const img = document.createElement('img');
        img.src = avatarUrl(s.id, currentSeed);
        img.alt = s.label;
        img.loading = 'lazy';

        const span = document.createElement('span');
        span.textContent = s.label;

        btn.appendChild(img);
        btn.appendChild(span);

        btn.addEventListener('click', () => {
            currentStyle = s.id;
            updatePreview();
            highlightActive();
        });

        container.appendChild(btn);
    });
}

function highlightActive() {
    document.querySelectorAll('.avatar-style-btn').forEach(btn => {
        btn.classList.toggle('active', btn.dataset.style === currentStyle);
    });
}

/* ── Actualiza imagen grande y campo oculto ── */
function updatePreview() {
    const url = avatarUrl(currentStyle, currentSeed);
    document.getElementById('avatarPreview').src = url;
    document.getElementById('avatarUrl').value    = url;
    /* Actualiza también las miniaturas del estilo activo */
    document.querySelectorAll('.avatar-style-btn').forEach(btn => {
        if (btn.dataset.style === currentStyle) {
            btn.querySelector('img').src = url;
        }
    });
}

/* ── Botón aleatorio: nueva semilla, misma rejilla ── */
function randomSeed() {
    currentSeed = randomWord();
    /* Refresca todas las miniaturas con la nueva semilla */
    document.querySelectorAll('.avatar-style-btn').forEach(btn => {
        btn.querySelector('img').src = avatarUrl(btn.dataset.style, currentSeed);
    });
    updatePreview();
}

/* ── Init ── */
buildStyleGrid();
updatePreview();


/* ============================================================
   PASSWORD STRENGTH
============================================================ */
function checkStrength(val) {
    const fill = document.getElementById('strengthFill');
    const text = document.getElementById('strengthText');
    let score = 0;
    if (val.length >= 8)                        score++;
    if (/[A-Z]/.test(val))                      score++;
    if (/[0-9]/.test(val))                      score++;
    if (/[^A-Za-z0-9]/.test(val))               score++;

    const levels = [
        { pct: '0%',   color: 'transparent',            label: '' },
        { pct: '25%',  color: '#ef4444',                label: 'Débil' },
        { pct: '50%',  color: '#f97316',                label: 'Regular' },
        { pct: '75%',  color: '#eab308',                label: 'Buena' },
        { pct: '100%', color: '#22c55e',                label: 'Fuerte' },
    ];
    const lvl = levels[score] || levels[0];
    fill.style.width      = lvl.pct;
    fill.style.background = lvl.color;
    text.textContent      = lvl.label;
    text.style.color      = lvl.color;
}

/* ============================================================
   VALIDAR CONTRASEÑAS COINCIDEN ANTES DE ENVIAR
============================================================ */
document.querySelector('form').addEventListener('submit', function(e) {
    const p1 = document.getElementById('password').value;
    const p2 = document.getElementById('confirmPassword').value;
    if (p1 !== p2) {
        e.preventDefault();
        alert('Las contraseñas no coinciden.');
    }
});