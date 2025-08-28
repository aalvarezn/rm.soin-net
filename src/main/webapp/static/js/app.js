// Toggle Dark Mode
function toggleDarkMode() {
	console.log("soy el cambio de color");
    const html = document.documentElement;
    const isDark = html.classList.contains('dark');
    if (isDark) {
        html.classList.remove('dark');
        localStorage.setItem('darkMode', 'false');
    } else {
        html.classList.add('dark');
        localStorage.setItem('darkMode', 'true');
    }
}

// Inicializar Dark Mode desde localStorage
function initDarkMode() {
    const darkMode = localStorage.getItem('darkMode');
    if (darkMode === 'true' || (!darkMode && window.matchMedia('(prefers-color-scheme: dark)').matches)) {
        document.documentElement.classList.add('dark');
    }
}

// Ejecutar al cargar la página
document.addEventListener('DOMContentLoaded', initDarkMode);

// Ejemplo de validación de formulario (main.jsp)
const form = document.getElementById('qaForm');
if (form) {
    form.addEventListener('submit', function (e) {
        e.preventDefault();
        alert('Solicitud QA creada exitosamente');
    });
}
