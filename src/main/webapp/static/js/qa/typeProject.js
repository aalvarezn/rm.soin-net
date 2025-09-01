var $tableTypeProject; // Declarar la variable globalmente

$(function () {
  initDataTable();
});

var optionLanguaje2 = {
  decimal: "",
  emptyTable: "No hay información disponible",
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

  $tableTypeProject = $('#tableTypeProject').DataTable({
    ajax: cont + "/qa/typeProjectQa/list",
    serverSide: false,
    processing: true,
    paging: true,
    searching: true,
    info: true,
    responsive: false,
    pageLength: 10,
    lengthMenu: [[10, 25, 50, -1], ['10', '25', '50', 'Todos']],
    language: optionLanguaje2,
    columnDefs: [{
      visible: false,
      targets: [0] // oculta id
    }],
    columns: [
      { data: 'id' },
      {
        data: 'name',
        render: function (data) {
          return `<span class="font-semibold text-gray-900 dark:text-white">${data}</span>`;
        }
      },
      {
        data: 'description',
        render: function (data) {
          const truncatedDesc = data && data.length > 100 ? data.substring(0, 100) + '...' : data;
          return `<span class="text-gray-500 dark:text-gray-400" title="${data || ''}">${truncatedDesc || '-'}</span>`;
        }
      },
      {
        render: function (data, type, row) {
          return `
            <div class="flex justify-end gap-2">
              <button class="p-2 rounded-full text-blue-600 hover:bg-blue-100 dark:text-blue-400 dark:hover:bg-blue-900/40 transition-colors" 
                      onclick="showItem(${row.id})" title="Ver detalles">
                <i class="fas fa-eye text-sm"></i>
              </button>
              <button class="p-2 rounded-full text-yellow-600 hover:bg-yellow-100 dark:text-yellow-300 dark:hover:bg-yellow-900/40 transition-colors" 
                      onclick="editItem(${row.id})" title="Editar">
                <i class="fas fa-pen text-sm"></i>
              </button>
              <button class="p-2 rounded-full text-red-600 hover:bg-red-100 dark:text-red-400 dark:hover:bg-red-900/40 transition-colors" 
                      onclick="deleteItem(${row.id})" title="Eliminar">
                <i class="fas fa-trash-alt text-sm"></i>
              </button>
            </div>`;
        }
      }
    ],
    ordering: false,
    dom: 't', // Solo la tabla
    drawCallback: function (settings) {
      // Aplicar estilos a las filas
      $('#tableTypeProject tbody tr').addClass('hover:bg-gray-50 dark:hover:bg-gray-700 transition-colors');
      
      // Actualizar controles personalizados
      setTimeout(function() {
        updateCustomInfo();
        updateCustomPagination();
      }, 100);
    }
  });

  // Búsqueda personalizada
  $('#customSearch').on('keyup', function() {
    $tableTypeProject.search(this.value).draw();
  });

  // Control de longitud personalizado - asegurar que inicie en 10
  $('#customLength').val('10').on('change', function() {
    $tableTypeProject.page.len(parseInt(this.value)).draw();
  });
}

// Función para actualizar la información personalizada
function updateCustomInfo() {
  if (!$tableTypeProject) return;
  
  try {
    var info = $tableTypeProject.page.info();
    var infoText = '';
    
    if (info.recordsTotal === 0) {
      infoText = 'No hay registros para mostrar';
    } else if (info.recordsDisplay === 0) {
      infoText = 'No se encontraron registros que coincidan con la búsqueda';
    } else {
      infoText = `Mostrando ${info.start + 1} a ${info.end} de ${info.recordsDisplay} registros`;
      if (info.recordsFiltered < info.recordsTotal) {
        infoText += ` (filtrado de ${info.recordsTotal} registros totales)`;
      }
    }
    
    $('#tableInfo').text(infoText);
  } catch(e) {
    console.log('Error updating info:', e);
  }
}

// Función para actualizar la paginación personalizada
function updateCustomPagination() {
  if (!$tableTypeProject) return;
  
  try {
    var info = $tableTypeProject.page.info();
    var $pagination = $('#tablePagination');
    $pagination.empty();
    
    // Siempre mostrar los botones, incluso con una sola página
    
    // Botón Anterior
    var $prevBtn = $('<button>')
      .text('Anterior')
      .addClass('px-3 py-2 text-sm font-medium text-gray-500 bg-white border border-gray-300 rounded-l-md hover:bg-gray-50 hover:text-gray-700 disabled:opacity-50 disabled:cursor-not-allowed dark:bg-gray-800 dark:border-gray-600 dark:text-gray-400 dark:hover:bg-gray-700 dark:hover:text-white transition-colors')
      .prop('disabled', info.page === 0 || info.recordsTotal === 0)
      .click(function() {
        if (info.page > 0) {
          $tableTypeProject.page('previous').draw('page');
        }
      });
    
    $pagination.append($prevBtn);
    
    // Número de página actual (siempre mostrar al menos la página 1)
    var currentPageNum = info.recordsTotal > 0 ? info.page + 1 : 1;
    var $currentPage = $('<button>')
      .text(currentPageNum)
      .addClass('px-3 py-2 text-sm font-medium text-white bg-blue-600 border border-blue-600 -ml-px hover:bg-blue-700 focus:z-10 focus:ring-2 focus:ring-blue-500 focus:border-blue-500 dark:bg-blue-600 dark:hover:bg-blue-700 transition-colors')
      .prop('disabled', true);
    
    $pagination.append($currentPage);
    
    // Botón Siguiente
    var $nextBtn = $('<button>')
      .text('Siguiente')
      .addClass('px-3 py-2 text-sm font-medium text-gray-500 bg-white border border-gray-300 rounded-r-md -ml-px hover:bg-gray-50 hover:text-gray-700 disabled:opacity-50 disabled:cursor-not-allowed dark:bg-gray-800 dark:border-gray-600 dark:text-gray-400 dark:hover:bg-gray-700 dark:hover:text-white transition-colors')
      .prop('disabled', info.page >= info.pages - 1 || info.recordsTotal === 0)
      .click(function() {
        if (info.page < info.pages - 1) {
          $tableTypeProject.page('next').draw('page');
        }
      });
    
    $pagination.append($nextBtn);
    
  } catch(e) {
    console.error('Error updating pagination:', e);
  }
}

// Función para limpiar filtros
function clearFilters() {
  $('#customSearch').val('');
  $('#customLength').val('10');
  if ($tableTypeProject) {
    $tableTypeProject.search('').page.len(10).draw();
  }
}

// Funciones de acción
function addNew() {
  console.log('Agregar nuevo tipo de proyecto');
}

function showItem(id) {
  console.log('Mostrar item:', id);
}

function editItem(id) {
  console.log('Editar item:', id);
}

function deleteItem(id) {
  if (confirm('¿Está seguro de que desea eliminar este tipo de proyecto?')) {
    console.log('Eliminar item:', id);
    
    var cont = window.location.pathname.substring(
      0,
      window.location.pathname.indexOf("/", 2)
    );
    
    $.ajax({
      url: cont + "/qa/typeProjectQa/delete/" + id,
      type: 'DELETE',
      success: function(response) {
        if ($tableTypeProject) {
          $tableTypeProject.ajax.reload();
        }
        alert('Tipo de proyecto eliminado correctamente');
      },
      error: function(xhr, status, error) {
        alert('Error al eliminar el tipo de proyecto');
        console.error('Error:', error);
      }
    });
  }
}

//Funciones del modal
function openModal(title = 'Nuevo Tipo de Proyecto', id = null, name = '', description = '') {
  // Configurar título
  document.getElementById('modal-title').textContent = title;
  document.getElementById('saveButtonText').textContent = id ? 'Actualizar' : 'Guardar';
  
  // Limpiar errores
  clearErrors();
  
  // Llenar campos
  document.getElementById('typeProjectId').value = id || '';
  document.getElementById('typeProjectName').value = name;
  document.getElementById('typeProjectDescription').value = description;
  
  // Actualizar contador de caracteres
  updateCharCount();
  
  // Mostrar modal
  document.getElementById('typeProjectModal').classList.remove('hidden');
  document.body.classList.add('overflow-hidden');
  
  // Focus en el primer campo
  setTimeout(() => {
    document.getElementById('typeProjectName').focus();
  }, 100);
}

function closeModal() {
  document.getElementById('typeProjectModal').classList.add('hidden');
  document.body.classList.remove('overflow-hidden');
  
  // Limpiar formulario
  document.getElementById('typeProjectForm').reset();
  document.getElementById('typeProjectId').value = '';
  clearErrors();
  updateCharCount();
}

function clearErrors() {
  document.getElementById('nameError').classList.add('hidden');
  document.getElementById('descriptionError').classList.add('hidden');
  
  // Remover clases de error de los campos
  document.getElementById('typeProjectName').classList.remove('border-red-500', 'focus:ring-red-500', 'focus:border-red-500');
  document.getElementById('typeProjectDescription').classList.remove('border-red-500', 'focus:ring-red-500', 'focus:border-red-500');
}

function showError(fieldId, message) {
  const errorDiv = document.getElementById(fieldId + 'Error');
  const field = document.getElementById(fieldId);
  
  errorDiv.textContent = message;
  errorDiv.classList.remove('hidden');
  
  // Agregar clases de error al campo
  field.classList.add('border-red-500', 'focus:ring-red-500', 'focus:border-red-500');
  field.classList.remove('border-gray-300', 'focus:ring-primary-500', 'focus:border-primary-500');
}

function updateCharCount() {
  const textarea = document.getElementById('typeProjectDescription');
  const charCount = document.getElementById('charCount');
  charCount.textContent = textarea.value.length;
}

function validateForm() {
  let isValid = true;
  clearErrors();
  
  const name = document.getElementById('typeProjectName').value.trim();
  const description = document.getElementById('typeProjectDescription').value.trim();
  
  // Validar nombre
  if (!name) {
    showError('typeProjectName', 'El nombre es requerido');
    isValid = false;
  } else if (name.length < 3) {
    showError('typeProjectName', 'El nombre debe tener al menos 3 caracteres');
    isValid = false;
  } else if (name.length > 100) {
    showError('typeProjectName', 'El nombre no puede exceder 100 caracteres');
    isValid = false;
  }
  
  // Validar descripción
  if (!description) {
    showError('typeProjectDescription', 'La descripción es requerida');
    isValid = false;
  } else if (description.length < 10) {
    showError('typeProjectDescription', 'La descripción debe tener al menos 10 caracteres');
    isValid = false;
  } else if (description.length > 500) {
    showError('typeProjectDescription', 'La descripción no puede exceder 500 caracteres');
    isValid = false;
  }
  
  return isValid;
}

function saveTypeProject(event) {
  event.preventDefault();
  
  if (!validateForm()) {
    return;
  }
  
  const id = document.getElementById('typeProjectId').value;
  const name = document.getElementById('typeProjectName').value.trim();
  const description = document.getElementById('typeProjectDescription').value.trim();
  
  const saveButton = document.getElementById('saveButton');
  const originalText = saveButton.innerHTML;
  
  // Mostrar loading
  saveButton.disabled = true;
  saveButton.innerHTML = '<i class="fas fa-spinner fa-spin"></i> Guardando...';
  
  var cont = window.location.pathname.substring(
    0,
    window.location.pathname.indexOf("/", 2)
  );
  
  const url = id ? 
    cont + "/qa/typeProjectQa/update/" + id : 
    cont + "/qa/typeProjectQa/save";
  
  const method = id ? 'PUT' : 'POST';
  
  $.ajax({
    url: url,
    type: method,
    contentType: 'application/json',
    data: JSON.stringify({
      id: id || null,
      name: name,
      description: description
    }),
    success: function(response) {
      // Recargar tabla
      if ($tableTypeProject) {
        $tableTypeProject.ajax.reload();
      }
      
      // Mostrar mensaje de éxito
      showSuccessMessage(id ? 'Tipo de proyecto actualizado correctamente' : 'Tipo de proyecto creado correctamente');
      
      // Cerrar modal
      closeModal();
    },
    error: function(xhr, status, error) {
      console.error('Error:', error);
      
      let errorMessage = 'Error al guardar el tipo de proyecto';
      
      if (xhr.responseJSON && xhr.responseJSON.message) {
        errorMessage = xhr.responseJSON.message;
      } else if (xhr.status === 409) {
        errorMessage = 'Ya existe un tipo de proyecto con ese nombre';
      }
      
      showErrorMessage(errorMessage);
    },
    complete: function() {
      // Restaurar botón
      saveButton.disabled = false;
      saveButton.innerHTML = originalText;
    }
  });
}

// Funciones de utilidad para mensajes
function showSuccessMessage(message) {
  // Puedes implementar tu sistema de notificaciones aquí
  alert(message);
}

function showErrorMessage(message) {
  // Puedes implementar tu sistema de notificaciones aquí
  alert(message);
}

// Actualizar las funciones existentes
function addNew() {
  openModal('Nuevo Tipo de Proyecto');
}

function editItem(id) {
  // Obtener datos del registro
  var cont = window.location.pathname.substring(
    0,
    window.location.pathname.indexOf("/", 2)
  );
  
  $.ajax({
    url: cont + "/qa/typeProjectQa/get/" + id,
    type: 'GET',
    success: function(data) {
      openModal('Editar Tipo de Proyecto', data.id, data.name, data.description);
    },
    error: function(xhr, status, error) {
      console.error('Error:', error);
      showErrorMessage('Error al cargar los datos del tipo de proyecto');
    }
  });
}

// Event listeners
$(document).ready(function() {
  // Contador de caracteres en tiempo real
  $('#typeProjectDescription').on('input', updateCharCount);
  
  // Cerrar modal con ESC
  $(document).on('keydown', function(e) {
    if (e.key === 'Escape' && !$('#typeProjectModal').hasClass('hidden')) {
      closeModal();
    }
  });
  
  // Cerrar modal al hacer clic en el overlay
  $('#typeProjectModal').on('click', function(e) {
    if (e.target === this) {
      closeModal();
    }
  });
  
  // Limpiar errores al escribir
  $('#typeProjectName, #typeProjectDescription').on('input', function() {
    const fieldId = this.id;
    const errorDiv = document.getElementById(fieldId + 'Error');
    
    if (!errorDiv.classList.contains('hidden')) {
      clearErrors();
      
      // Restaurar clases normales
      this.classList.remove('border-red-500', 'focus:ring-red-500', 'focus:border-red-500');
      this.classList.add('border-gray-300', 'focus:ring-primary-500', 'focus:border-primary-500');
    }
  });
});