// Variables globales
var $dtUsersQa;
var $mdUserRoles = $('#userRolesModal');
var availableQaRoles = []; // Se carga desde el servidor
var optionLanguaje2 = {
	    decimal: "",
	    emptyTable: "No hay informaci\u00F3n disponible",
	    info: "Mostrando _START_ a _END_ de _TOTAL_ registros",
	    infoEmpty: "Mostrando 0 a 0 de 0 registros",
	    infoFiltered: "(filtrado de _MAX_ registros totales)",
	    thousands: ",",
	    lengthMenu: "Mostrar _MENU_ registros",
	    loadingRecords: "Cargando...",
	    processing: "Procesando...",
	    search: "Buscar:",
	    zeroRecords: "No se encontraron coincidencias",
	    paginate: {
	        first: "Primero",
	        last: "Último",
	        next: "Siguiente",
	        previous: "Anterior"
	    }
	};
// Inicializar DataTable
function initUsersDataTable() {
    var cont = window.location.pathname.substring(
        0,
        window.location.pathname.indexOf("/", 2)
    );    
    
    $dtUsersQa = $('#tableUsersQa').DataTable({
        // DOM - Define dónde aparecen los controles
        "dom": '<"flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4 mb-4"<"flex items-center"l><"flex items-center"f>>t<"flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4 mt-4"<"flex items-center"i><"flex items-center"p>>',
        
        // Opciones de paginación
        lengthMenu: [[10, 25, 50, -1], ['10', '25', '50', 'Mostrar todo']],
        pageLength: 10, // Usar pageLength en lugar de iDisplayLength
        
        // Configuración de idioma
        "language": optionLanguaje2,
        
        // Paginación
        paging: true,
        searching: true,
        info: true,
        lengthChange: true,
        
        // Configuración AJAX
        processing: true,
        serverSide: false, // Cambia a true si quieres procesamiento del lado del servidor
        "ajax": {
            "url": cont + "/qa/users/list",
            "type": "GET"
        },
        
        // Columnas
        "columns": [
            {
                "data": 'username',
                render: function(data, type, row) {
                    return `<div class="flex items-center">
                        <div class="h-8 w-8 rounded-full bg-primary-100 dark:bg-primary-900 flex items-center justify-center mr-3">
                            <span class="text-xs font-medium text-primary-600 dark:text-primary-400">
                                ${data.charAt(0).toUpperCase()}
                            </span>
                        </div>
                        <span class="font-medium text-gray-900 dark:text-white">${data}</span>
                    </div>`;
                }
            },
            {
                "data": 'emailAddress',
                render: function(data) {
                    return `<span class="text-gray-500 dark:text-gray-400">${data}</span>`;
                }
            },
            {
                "data": 'qaRoles',
                render: function(data, type, row) {
                    if (!data || data.length === 0) {
                        return `<span class="text-gray-400 dark:text-gray-500 italic">Sin roles QA</span>`;
                    }
                    
                    let rolesHtml = '';
                    data.forEach(role => {
                        rolesHtml += `<span class="inline-flex items-center px-2 py-1 rounded-full text-xs font-medium bg-blue-100 text-blue-800 dark:bg-blue-900 dark:text-blue-300 mr-1 mb-1">
                            ${role.replace('QA_', '')}
                        </span>`;
                    });
                    
                    return `<div class="flex flex-wrap">${rolesHtml}</div>`;
                }
            },
            {
                "data": null,
                render: function(data, type, row, meta) {
                    return `<div class="flex justify-end gap-2">
                        <button onclick="openUserRolesModal(${meta.row})" 
                            class="p-2 rounded-full text-blue-600 hover:bg-blue-100 dark:text-blue-400 dark:hover:bg-blue-900/40 transition-colors" 
                            title="Gestionar Roles">
                            <i class="fas fa-user-cog text-sm"></i>
                        </button>
                        <button onclick="toggleInlineRoles(${meta.row})" 
                            class="p-2 rounded-full text-green-600 hover:bg-green-100 dark:text-green-400 dark:hover:bg-green-900/40 transition-colors" 
                            title="Editar Roles Inline">
                            <i class="fas fa-edit text-sm"></i>
                        </button>
                    </div>`;
                }
            }
        ],
        
        ordering: false,
        
        "drawCallback": function() {
            // Aplicar estilos de modo oscuro si es necesario
            if (document.documentElement.classList.contains('dark')) {
                $('.dataTables_empty').addClass('text-gray-400');
            }
        }
    });
}

// Abrir modal de roles
function openUserRolesModal(rowIndex) {
    var userData = $dtUsersQa.row(rowIndex).data();
    
    $('#selectedUserId').val(userData.id);
    $('#username-display').text(userData.username);
    
    // Cargar roles disponibles
    loadQaRoles(userData.id, userData.qaRoles || []);
    
    openModal();
}
function getCont(){
    var cont = window.location.pathname.substring(
	        0,
	        window.location.pathname.indexOf("/", 2)
	    );    
    return cont;
}
// Cargar roles QA disponibles
function loadQaRoles(userId, userRoles) {
    var rolesContainer = $('#rolesContainer');
    rolesContainer.empty();

    // Obtener roles QA disponibles del servidor
    $.ajax({
        url: getCont() + '/qa/users/qa-roles',
        type: 'GET',
        success: function(response) {
            availableQaRoles = response.data || [];
            
            availableQaRoles.forEach(role => {
                var isChecked = userRoles.includes(role.name);
                var roleHtml = `
                    <div class="flex items-center justify-between p-3 border border-gray-200 dark:border-gray-600 rounded-lg hover:bg-gray-50 dark:hover:bg-gray-700/50 transition-colors">
                        <div class="flex items-center">
                            <input type="checkbox" 
                                id="role_${role.id}" 
                                name="qaRoles" 
                                value="${role.name}"
                                ${isChecked ? 'checked' : ''}
                                class="h-4 w-4 text-primary-600 focus:ring-primary-500 border-gray-300 dark:border-gray-600 rounded">
                            <label for="role_${role.id}" class="ml-3 flex-1 cursor-pointer">
                                <div class="font-medium text-gray-900 dark:text-white">
                                    ${role.displayName || role.name.replace('QA_', '')}
                                </div>
                                <div class="text-sm text-gray-500 dark:text-gray-400">
                                    ${role.description || 'Sin descripción'}
                                </div>
                            </label>
                        </div>
                        <div class="ml-3">
                            <span class="inline-flex items-center px-2 py-1 rounded-full text-xs font-medium bg-blue-100 text-blue-800 dark:bg-blue-900 dark:text-blue-300">
                                ${role.name}
                            </span>
                        </div>
                    </div>
                `;
                rolesContainer.append(roleHtml);
            });
        },
        error: function() {
            notifyMs('Error al cargar los roles QA', 'error');
        }
    });
}

// Guardar roles del usuario
function saveUserRoles() {
    var userId = $('#selectedUserId').val();
    var selectedRoles = [];
    
    $('input[name="qaRoles"]:checked').each(function() {
        selectedRoles.push($(this).val());
    });
    
    Swal.fire({
        title: '¿Confirmar cambios?',
        text: `Se asignarán ${selectedRoles.length} roles QA al usuario.`,
        ...swalDefault
    }).then((result) => {
        if (result.value) {
            blockUI();
            $.ajax({
                type: "PUT",
                url: getCont() + "/qa/users/" + userId + "/roles",
                dataType: "json",
                contentType: "application/json; charset=utf-8",
                data: JSON.stringify({
                    userId: userId,
                    qaRoles: selectedRoles
                }),
                success: function(response) {
                    unblockUI();
                    notifyMs(response.message, response.status);
                    
                    if (response.status === "success") {
                        $dtUsersQa.ajax.reload();
                        closeModal();
                    }
                },
                error: function() {
                    unblockUI();
                    notifyMs("Error al actualizar los roles del usuario", "error");
                }
            });
        }
    });
}

// Funciones del modal
function openModal() {
    $mdUserRoles.removeClass('hidden');
    document.body.classList.add('overflow-hidden');
    
    setTimeout(() => {
        $('#modalBackdrop').removeClass('backdrop-enter').addClass('backdrop-enter-active');
        $('#modalPanel').removeClass('modal-enter').addClass('modal-enter-active');
    }, 10);
}

function closeModal() {
    $('#modalBackdrop').removeClass('backdrop-enter-active').addClass('backdrop-exit-active');
    $('#modalPanel').removeClass('modal-enter-active').addClass('modal-exit-active');
    
    setTimeout(() => {
        $mdUserRoles.addClass('hidden');
        document.body.classList.remove('overflow-hidden');
        
        $('#modalBackdrop').removeClass('backdrop-exit-active').addClass('backdrop-enter');
        $('#modalPanel').removeClass('modal-exit-active').addClass('modal-enter');
        
        $('#rolesContainer').empty();
        $('#selectedUserId').val('');
    }, 300);
}

function closeUserRolesModal() {
    closeModal();
}

// Inicialización
$(function() {
    initUsersDataTable();
});