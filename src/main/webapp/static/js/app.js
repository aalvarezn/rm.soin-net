
let optionLanguaje = {
		"emptyTable" : "No existen registros",
		"zeroRecords" : "No existen registros",
		"processing" : "Cargando",
		"info" : "Mostrando _START_ a _END_ de _TOTAL_ registros",
		"infoEmpty" : "Mostrando 0 a 0 de 0 registros",
		"infoFiltered" : "",
};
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



function activeItemMenu(id) {
    // Quitar resaltado de TODAS las opciones de menú
    $("#menuListItems a").removeClass("bg-blue-600 text-white")
                         .addClass("text-gray-300 hover:bg-gray-800 hover:text-white");

    // Quitar resaltado de TODAS las opciones del submenú
    $("#config-submenu a").removeClass("bg-blue-600 text-white")
                          .addClass("text-gray-400 hover:bg-gray-800 hover:text-white");

    // Resaltar la opción seleccionada
    $("#" + id).removeClass("text-gray-300 text-gray-400 hover:bg-gray-800 hover:text-white")
               .addClass("bg-blue-600 text-white");

    // Guardar en localStorage
    localStorage.setItem("activeMenuItem", id);
}


function toggleSubmenu(id, el){
    const submenu = $("#"+id);
    submenu.toggleClass("hidden");

    // Rotar el chevron
    $(el).find("i.fas.fa-chevron-down").toggleClass("rotate-180");

    // Guardar estado
    if(!submenu.hasClass("hidden")){
        localStorage.setItem("submenuOpen", id);
    } else {
        localStorage.removeItem("submenuOpen");
    }
}

$(document).ready(function(){
    // Quitar transiciones durante la carga inicial
    $("aside").addClass("no-transition");

    const activeItem = localStorage.getItem("activeMenuItem");
    if(activeItem){
        activeItemMenu(activeItem);

        if($("#config-submenu #" + activeItem).length > 0){
            $("#config-submenu").removeClass("hidden");
            $("a[onclick*='config-submenu'] i.fas.fa-chevron-down").addClass("rotate-180");
            localStorage.setItem("submenuOpen", "config-submenu");
        } else {
            $("#config-submenu").addClass("hidden");
            $("a[onclick*='config-submenu'] i.fas.fa-chevron-down").removeClass("rotate-180");
            localStorage.removeItem("submenuOpen");
        }
    }

    // Rehabilitar transiciones después de 100ms
    setTimeout(() => {
        $("aside").removeClass("no-transition");
    }, 100);
});

//Cuando TODO el contenido está cargado
window.addEventListener("load", () => {
    const loader = document.getElementById("page-loader");
    if (loader) {
        loader.classList.add("opacity-0", "pointer-events-none");
        setTimeout(() => loader.style.display = "none", 500); // lo remueve después de la animación
    }
});

function getCont() {
	var cont = window.location.pathname.substring(0, window.location.pathname
			.indexOf("/", 2));
	return $('#systemContent').val();
}

var highlight = function(input) {
	$(input).parents('.form-line').addClass('error');
};
var unhighlight = function(input) {
	$(input).parents('.form-line').removeClass('error');
};
var errorPlacement = function(error, element) {
	$(element).parents('.form-group').append(error);;
};

//Configuración global de SweetAlert con Tailwind
var swalDefault = {
    icon: 'question',
    showCancelButton: true,
    confirmButtonText: 'Aceptar',
    cancelButtonText: 'Cancelar',
    reverseButtons: true,
    focusConfirm: false,
    focusCancel: true,
    allowOutsideClick: false,
    allowEscapeKey: true,
    customClass: {
        popup: 'swal2-popup',
        title: 'swal2-title',
        content: 'swal2-content',
        confirmButton: 'swal2-confirm',
        cancelButton: 'swal2-cancel'
    },
    buttonsStyling: false
};

// Función para mostrar notificaciones de éxito
function showSuccessNotification(message) {
    Swal.fire({
        icon: 'success',
        title: '¡Correcto!',
        text: message,
        confirmButtonText: 'OK',
        showCancelButton: false,
        customClass: {
            popup: 'swal2-popup',
            title: 'swal2-title',
            content: 'swal2-content',
            confirmButton: 'swal2-confirm'
        },
        buttonsStyling: false
    });
}

// Función para mostrar notificaciones de error
function showErrorNotification(message) {
    Swal.fire({
        icon: 'error',
        title: 'Error',
        text: message,
        confirmButtonText: 'OK',
        showCancelButton: false,
        customClass: {
            popup: 'swal2-popup',
            title: 'swal2-title',
            content: 'swal2-content',
            confirmButton: 'swal2-confirm'
        },
        buttonsStyling: false
    });
}

function notifyMs(message, status) {
    // Configuración base para todas las notificaciones
    const baseConfig = {
        text: message,
        timer: 3000,
        timerProgressBar: true,
        showConfirmButton: false,
        toast: false,
        position: 'center',
        customClass: {
            popup: 'swal2-popup',
            title: 'swal2-title',
            content: 'swal2-content',
            timerProgressBar: 'swal2-timer-progress-bar'
        },
        buttonsStyling: false,
        allowOutsideClick: true,
        allowEscapeKey: true,
        showClass: {
            popup: 'swal2-show'
        },
        hideClass: {
            popup: 'swal2-hide'
        }
    };

    switch (status) {
        case 'success':
            Swal.fire({
                ...baseConfig,
                icon: 'success',
                title: '\u00A1Correcto\u0021', // ¡Correcto!
                iconColor: '#10b981' // green-500
            });
            break;
            
        case 'error':
            Swal.fire({
                ...baseConfig,
                icon: 'error',
                title: 'Error',
                iconColor: '#ef4444', // red-500
                timer: 4000 // Un poco más de tiempo para errores
            });
            break;
            
        case 'warning':
            Swal.fire({
                ...baseConfig,
                icon: 'warning',
                title: 'Precauci\u00F3n', // Precaución
                iconColor: '#f59e0b' // yellow-500
            });
            break;
            
        case 'info':
            Swal.fire({
                ...baseConfig,
                icon: 'info',
                title: 'Informaci\u00F3n', // Información
                iconColor: '#06b6d4' // cyan-500
            });
            break;
            
        default:
            Swal.fire({
                ...baseConfig,
                icon: 'error',
                title: 'Error',
                iconColor: '#ef4444' // red-500
            });
            break;
    }
}
function blockUI(time) {
	Swal.fire({
		title : "Procesando...",
		text : "Por favor espere",
		imageUrl : getCont() + "/static/images/preloader.gif",
		imageHeight: 50,
		showConfirmButton : false,
		allowOutsideClick : false,
		customClass: 'swal-wide',
	});
}

function unblockUI() {
//	$.unblockUI();
	Swal.close()
}

