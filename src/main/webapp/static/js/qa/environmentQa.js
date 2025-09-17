var $dtEnvironmentQa;
var $mdEnvironmentQa = $('#environmentQaModal');
var $fmEnvironmentQa = $('#environmentQaForm');

// Variables para CSRF
var token = $("meta[name='_csrf']").attr("content");
var header = $("meta[name='_csrf_header']").attr("content");

// Configurar AJAX para incluir siempre el token CSRF
$(document).ajaxSend(function(e, xhr, options) {
    xhr.setRequestHeader(header, token);
});

$(function() {
    initDataTable();
    initEnvironmentQaFormValidation();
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

    $dtEnvironmentQa = $('#tableEnvironmentQa').DataTable({
        lengthMenu: [[10, 25, 50, -1], ['10', '25', '50', 'Mostrar todo']],
        "iDisplayLength": 10,
        "language": optionLanguaje2,
        "iDisplayStart": 0,
        "sAjaxSource": cont + "/qa/environmentQa/list",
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
                              'onclick="editEnvironmentQa(' + meta.row + ')" title="Editar">' +
                              '<i class="fas fa-pen text-sm"></i></button>';
                              
                    options += '<button class="p-2 rounded-full text-red-600 hover:bg-red-100 dark:text-red-400 dark:hover:bg-red-900/40 transition-colors" ' +
                              'onclick="deleteEnvironmentQa(' + meta.row + ')" title="Eliminar">' +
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

function showEnvironmentQa(index) {
    $fmEnvironmentQa.validate().resetForm();
    $fmEnvironmentQa[0].reset();
    var obj = $dtEnvironmentQa.row(index).data();
    
    $fmEnvironmentQa.find('#environmentQaId').val(obj.id);
    $fmEnvironmentQa.find('#environmentQaName').val(obj.name);
    $fmEnvironmentQa.find('#environmentQaDescription').val(obj.description);
    
    $('#updateButton').show();
    $('#saveButton').hide();
    $('#modal-title').text('Editar Ambiente');
    
    updateCharCount();
    openModal();
}

function editEnvironmentQa(index) {
    showEnvironmentQa(index);
}

function updateEnvironmentQa() {
    if (!$fmEnvironmentQa.valid())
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
                url: getCont() + "/qa/environmentQa/",
                dataType: "json",
                contentType: "application/json; charset=utf-8",
                timeout: 60000,
                data: JSON.stringify({
                    id: $fmEnvironmentQa.find('#environmentQaId').val(),
                    name: $fmEnvironmentQa.find('#environmentQaName').val().trim(),
                    description: $fmEnvironmentQa.find('#environmentQaDescription').val().trim()
                }),
                success: function(response) {
                    unblockUI();
                    notifyMs(response.message, response.status);
                    
                    if (response.status === "success") {
                        $dtEnvironmentQa.ajax.reload();
                        closeModal();
                    }
                },
                error: function(x, t, m) {
                    unblockUI();
                    notifyMs("Error al actualizar el ambiente", "error");
                }
            });
        }
    });
}

function saveEnvironmentQa() {
    if (!$fmEnvironmentQa.valid())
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
                url: getCont() + "/qa/environmentQa/",
                dataType: "json",
                contentType: "application/json; charset=utf-8",
                timeout: 60000,
                data: JSON.stringify({
                    name: $fmEnvironmentQa.find('#environmentQaName').val().trim(),
                    description: $fmEnvironmentQa.find('#environmentQaDescription').val().trim()
                }),
                success: function(response) {
                    unblockUI();
                    notifyMs(response.message, response.status);
                    
                    if (response.status === "success") {
                        $dtEnvironmentQa.ajax.reload();
                        closeModal();
                    }
                },
                error: function(x, t, m) {
                    unblockUI();
                    notifyMs("Error al crear el ambiente", "error");
                }
            });
        }
    });
}

function deleteEnvironmentQa(index) {
    var obj = $dtEnvironmentQa.row(index).data();
    
    Swal.fire({
        title: '\u00BFEst\u00e1s seguro que desea eliminar el registro?',
        text: 'Esta acci\u00F3n no se puede reversar.',
        ...swalDefault
    }).then((result) => {
        if (result.value) {
            blockUI();
            $.ajax({
                type: "DELETE",
                url: getCont() + "/qa/environmentQa/" + obj.id,
                timeout: 60000,
                data: {},
                success: function(response) {
                    unblockUI();
                    notifyMs(response.message, response.status);
                    $dtEnvironmentQa.ajax.reload();
                },
                error: function(x, t, m) {
                    unblockUI();
                    notifyMs("Error al eliminar el ambiente", "error");
                }
            });
        }
    });
}

function addEnvironmentQa() {
    $fmEnvironmentQa.validate().resetForm();
    $fmEnvironmentQa[0].reset();
    
    $('#saveButton').show();
    $('#updateButton').hide();
    $('#modal-title').text('Nuevo Ambiente');
    
    updateCharCount();
    openModal();
}

function openModal() {
    $mdEnvironmentQa.removeClass('hidden');
    document.body.classList.add('overflow-hidden');
    
    // Animación de entrada
    setTimeout(() => {
        $('#modalBackdrop').removeClass('backdrop-enter').addClass('backdrop-enter-active');
        $('#modalPanel').removeClass('modal-enter').addClass('modal-enter-active');
    }, 10);
    
    // Focus en el primer campo
    setTimeout(() => {
        $('#environmentQaName').focus();
    }, 100);
}

function closeModal() {
    // Animación de salida
    $('#modalBackdrop').removeClass('backdrop-enter-active').addClass('backdrop-exit-active');
    $('#modalPanel').removeClass('modal-enter-active').addClass('modal-exit-active');
    
    setTimeout(() => {
        $mdEnvironmentQa.addClass('hidden');
        document.body.classList.remove('overflow-hidden');
        
        // Resetear clases de animación
        $('#modalBackdrop').removeClass('backdrop-exit-active').addClass('backdrop-enter');
        $('#modalPanel').removeClass('modal-exit-active').addClass('modal-enter');
        
        // Limpiar formulario
        $fmEnvironmentQa[0].reset();
        $('#environmentQaId').val('');
        updateCharCount();
    }, 300);
}

function closeEnvironmentQa() {
    closeModal();
}

function initEnvironmentQaFormValidation() {
    $fmEnvironmentQa.validate({
        rules: {
            'environmentQaName': {
                required: true,
                minlength: 3,
                maxlength: 50,
            },
            'environmentQaDescription': {
                required: true,
                maxlength: 50,
            }
        },
        messages: {
            'environmentQaName': {
                required: "El nombre es requerido",
                maxlength: "El nombre no puede exceder 255 caracteres"
            },
            'environmentQaDescription': {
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
    const textarea = document.getElementById('environmentQaDescription');
    const charCount = document.getElementById('charCount');
    if (textarea && charCount) {
        charCount.textContent = textarea.value.length;
    }
}

// Event listeners
$(document).ready(function() {
    // Contador de caracteres en tiempo real
    $('#environmentQaDescription').on('input', updateCharCount);
    
    // Cerrar modal con ESC
    $(document).on('keydown', function(e) {
        if (e.key === 'Escape' && !$mdEnvironmentQa.hasClass('hidden')) {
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
    addEnvironmentQa();
}