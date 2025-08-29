$(function () {
  initDataTable();
});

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
    lengthMenu: [[10, 25, 50, -1], ['10', '25', '50', 'Mostrar todo']],
    language: optionLanguaje,
    columnDefs: [{
      visible: false,
      targets: [0] // oculta id
    }],
    columns: [
      { data: 'id' },
      {
        data: 'name',
        render: function (data) {
          return `<span class="px-6 py-4 font-semibold text-gray-900">${data}</span>`;
        }
      },
      {
        data: 'description',
        render: function (data) {
          return `<span class="px-6 py-4 text-gray-500">${data}</span>`;
        }
      },
      {
        render: function (data, type, row) {
        	  return `
              <div class="px-6 h-full flex items-center justify-center gap-2">
                <!-- Ver -->
                <button class="p-2 rounded-full text-blue-600 hover:bg-blue-100" onclick="showItem(${row.id})" title="Ver">
                  <i class="fas fa-eye text-sm"></i>
                </button>
                <!-- Editar -->
                <button class="p-2 rounded-full text-yellow-600 hover:bg-yellow-100" onclick="editItem(${row.id})" title="Editar">
                  <i class="fas fa-pen text-sm"></i>
                </button>
                <!-- Borrar -->
                <button class="p-2 rounded-full text-red-600 hover:bg-red-100" onclick="deleteItem(${row.id})" title="Borrar">
                  <i class="fas fa-trash-alt text-sm"></i>
                </button>
              </div>`;
        }
      }
    ],
    ordering: false,
    drawCallback: function () {
      // Search (filtro)
      $('#tableTypeProject_filter')
        .addClass('float-right mb-2');
      $('#tableTypeProject_filter input')
        .addClass('border border-gray-300 rounded-lg px-3 py-1 text-sm focus:ring focus:ring-blue-200 focus:outline-none')
        .attr('placeholder', 'Buscar...');

      // Select de "mostrar n registros"
      $('#tableTypeProject_length')
        .addClass('float-right mr-4 mb-2');
      $('#tableTypeProject_length select')
        .addClass('border border-gray-300 rounded-lg px-2 py-1 text-sm focus:ring focus:ring-blue-200 focus:outline-none');

      // Texto de información ("Mostrando n de m registros")
      $('#tableTypeProject_info')
        .addClass('float-right text-sm text-gray-600 mt-2');

      // Paginación
      $('#tableTypeProject_paginate')
        .addClass('mt-2 flex gap-1');
      $('#tableTypeProject_paginate .paginate_button')
        .addClass('px-3 py-1 rounded-lg border text-sm text-gray-700 bg-white hover:bg-gray-100');
      $('#tableTypeProject_paginate .paginate_button.current')
        .addClass('bg-blue-500 text-white border-blue-500 hover:bg-blue-600');
    }
  });
}
