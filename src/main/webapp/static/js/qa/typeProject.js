var $dtTypeProject;
var $mdTypeProject = $('#typeProjectModal');
var $fmTypeProject = $('#typeProjectForm');

// Variables para CSRF
var token = $("meta[name='_csrf']").attr("content");
var header = $("meta[name='_csrf_header']").attr("content");

// Configurar AJAX para incluir siempre el token CSRF
$(document).ajaxSend(function(e, xhr, options) {
    xhr.setRequestHeader(header, token);
});

$(function() {
    initDataTable();
    initTypeProjectFormValidation();
});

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

function initDataTable() {
    var cont = window.location.pathname.substring(
        0,
        window.location.pathname.indexOf("/", 2)
    );

    $dtTypeProject = $('#tableTypeProject').DataTable({
        lengthMenu: [[10, 25, 50, -1], ['10', '25', '50', 'Mostrar todo']],
        "iDisplayLength": 10,
        "language": optionLanguaje2,
        "iDisplayStart": 0,
        "sAjaxSource": cont + "/qa/typeProjectQa/list",
        "fnServerParams": function(aoData) {
            // Parámetros adicionales si es necesario
        },
        "aoColumns": [
            {
                "mDataProp": 'name',
                render: function(data) {
                    return `<span class="font-semibold text-gray-900 dark:text-white">${data}</span>`;
                }
            },
            {
                "mDataProp": 'description',
                render: function(data) {
                    const truncatedDesc = data && data.length > 100 ? data.substring(0, 100) + '...' : data;
                    return `<span class="text-gray-500 dark:text-gray-400" title="${data || ''}">${truncatedDesc || '-'}</span>`;
                }
            },
            {
                render: function(data, type, row, meta) {
                    var options = '<div class="flex justify-end gap-2">';
                                                  
                    options += '<button class="p-2 rounded-full text-yellow-600 hover:bg-yellow-100 dark:text-yellow-300 dark:hover:bg-yellow-900/40 transition-colors" ' +
                              'onclick="editTypeProject(' + meta.row + ')" title="Editar">' +
                              '<i class="fas fa-pen text-sm"></i></button>';
                              
                    options += '<button class="p-2 rounded-full text-red-600 hover:bg-red-100 dark:text-red-400 dark:hover:bg-red-900/40 transition-colors" ' +
                              'onclick="deleteTypeProject(' + meta.row + ')" title="Eliminar">' +
                              '<i class="fas fa-trash-alt text-sm"></i></button>';
                              
                    options += '</div>';
                    return options;
                }
            }
        ],
        ordering: false,
    });
}

function getCont() {
    return window.location.pathname.substring(
        0,
        window.location.pathname.indexOf("/", 2)
    );
}

function showTypeProject(index) {
    $fmTypeProject.validate().resetForm();
    $fmTypeProject[0].reset();
    var obj = $dtTypeProject.row(index).data();
    
    $fmTypeProject.find('#typeProjectId').val(obj.id);
    $fmTypeProject.find('#typeProjectName').val(obj.name);
    $fmTypeProject.find('#typeProjectDescription').val(obj.description);
    
    $('#updateButton').show();
    $('#saveButton').hide();
    $('#modal-title').text('Editar Tipo de Proyecto');
    
    updateCharCount();
    openModal();
}

function editTypeProject(index) {
    showTypeProject(index);
}

function updateTypeProject() {
    if (!$fmTypeProject.valid())
        return;
        
    Swal.fire({
        title: '\u00BFEst\u00e1s seguro que desea actualizar el registro?',
        text: 'Esta acci\u00F3n no se puede reversar.',
        ...swalDefault
    }).then((result) => {
        if (result.value) {
            blockUI();
            $.ajax({
                type: "PUT",
                url: getCont() + "/qa/typeProjectQa/",
                dataType: "json",
                contentType: "application/json; charset=utf-8",
                timeout: 60000,
                data: JSON.stringify({
                    id: $fmTypeProject.find('#typeProjectId').val(),
                    name: $fmTypeProject.find('#typeProjectName').val().trim(),
                    description: $fmTypeProject.find('#typeProjectDescription').val().trim()
                }),
                success: function(response) {
                    unblockUI();
                    notifyMs(response.message, response.status);
                    
                    if (response.status === "success") {
                        $dtTypeProject.ajax.reload();
                        closeModal();
                    }
                },
                error: function(x, t, m) {
                    unblockUI();
                    notifyMs("Error al actualizar el tipo de proyecto", "error");
                }
            });
        }
    });
}

function saveTypeProject() {
    if (!$fmTypeProject.valid())
        return;
        
    Swal.fire({
        title: '\u00BFEst\u00e1s seguro que desea crear el registro?',
        text: 'Esta acci\u00F3n no se puede reversar.',
        ...swalDefault
    }).then((result) => {
        if (result.value) {
            blockUI();
            $.ajax({
                type: "POST",
                url: getCont() + "/qa/typeProjectQa/",
                dataType: "json",
                contentType: "application/json; charset=utf-8",
                timeout: 60000,
                data: JSON.stringify({
                    name: $fmTypeProject.find('#typeProjectName').val().trim(),
                    description: $fmTypeProject.find('#typeProjectDescription').val().trim()
                }),
                success: function(response) {
                    unblockUI();
                    notifyMs(response.message, response.status);
                    
                    if (response.status === "success") {
                        $dtTypeProject.ajax.reload();
                        closeModal();
                    }
                },
                error: function(x, t, m) {
                    unblockUI();
                    notifyMs("Error al crear el tipo de proyecto", "error");
                }
            });
        }
    });
}

function deleteTypeProject(index) {
    var obj = $dtTypeProject.row(index).data();
    
    Swal.fire({
        title: '\u00BFEst\u00e1s seguro que desea eliminar el registro?',
        text: 'Esta acci\u00F3n no se puede reversar.',
        ...swalDefault
    }).then((result) => {
        if (result.value) {
            blockUI();
            $.ajax({
                type: "DELETE",
                url: getCont() + "/qa/typeProjectQa/" + obj.id,
                timeout: 60000,
                data: {},
                success: function(response) {
                    unblockUI();
                    notifyMs(response.message, response.status);
                    $dtTypeProject.ajax.reload();
                },
                error: function(x, t, m) {
                    unblockUI();
                    notifyMs("Error al eliminar el tipo de proyecto", "error");
                }
            });
        }
    });
}

function addTypeProject() {
    $fmTypeProject.validate().resetForm();
    $fmTypeProject[0].reset();
    
    $('#saveButton').show();
    $('#updateButton').hide();
    $('#modal-title').text('Nuevo Tipo de Proyecto');
    
    updateCharCount();
    openModal();
}

function openModal() {
    $mdTypeProject.removeClass('hidden');
    document.body.classList.add('overflow-hidden');
    
    // Animación de entrada
    setTimeout(() => {
        $('#modalBackdrop').removeClass('backdrop-enter').addClass('backdrop-enter-active');
        $('#modalPanel').removeClass('modal-enter').addClass('modal-enter-active');
    }, 10);
    
    // Focus en el primer campo
    setTimeout(() => {
        $('#typeProjectName').focus();
    }, 100);
}

function closeModal() {
    // Animación de salida
    $('#modalBackdrop').removeClass('backdrop-enter-active').addClass('backdrop-exit-active');
    $('#modalPanel').removeClass('modal-enter-active').addClass('modal-exit-active');
    
    setTimeout(() => {
        $mdTypeProject.addClass('hidden');
        document.body.classList.remove('overflow-hidden');
        
        // Resetear clases de animación
        $('#modalBackdrop').removeClass('backdrop-exit-active').addClass('backdrop-enter');
        $('#modalPanel').removeClass('modal-exit-active').addClass('modal-enter');
        
        // Limpiar formulario
        $fmTypeProject[0].reset();
        $('#typeProjectId').val('');
        updateCharCount();
    }, 300);
}

function closeTypeProject() {
    closeModal();
}

function initTypeProjectFormValidation() {
    $fmTypeProject.validate({
        rules: {
            'typeProjectName': {
                required: true,
                minlength: 3,
                maxlength: 50,
            },
            'typeProjectDescription': {
                required: true,
                maxlength: 50,
            }
        },
        messages: {
            'typeProjectName': {
                required: "El nombre es requerido",
                maxlength: "El nombre no puede exceder 255 caracteres"
            },
            'typeProjectDescription': {
                required: "La descripci\u00F3n es requerida",
                maxlength: "La descripci\u00F3n no puede exceder 255 caracteres"
            },
        },
        highlight: function(element) {
            $(element).addClass('error');
        },
        unhighlight: function(element) {
            $(element).removeClass('error');
        },
        errorPlacement: function(error, element) {
            error.insertAfter(element);
        }
    });
}

function updateCharCount() {
    const textarea = document.getElementById('typeProjectDescription');
    const charCount = document.getElementById('charCount');
    if (textarea && charCount) {
        charCount.textContent = textarea.value.length;
    }
}

// Event listeners
$(document).ready(function() {
    // Contador de caracteres en tiempo real
    $('#typeProjectDescription').on('input', updateCharCount);
    
    // Cerrar modal con ESC
    $(document).on('keydown', function(e) {
        if (e.key === 'Escape' && !$mdTypeProject.hasClass('hidden')) {
            closeModal();
        }
    });
    
    // Cerrar modal al hacer clic en el backdrop
    $('#modalBackdrop').on('click', function(e) {
        if (e.target === this) {
            closeModal();
        }
    });
});

// Alias para mantener compatibilidad
function addNew() {
    addTypeProject();
}