<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="es" class="h-full bg-gray-50 dark:bg-gray-900">
<head>
<meta charset="UTF-8">
<title>QA - Sistema</title>

<!-- Tailwind -->
<script src="https://cdn.tailwindcss.com"></script>
<script>
    tailwind.config = {
        theme: {
            extend: {
                colors: {
                    primary: {50:'#eff6ff',100:'#dbeafe',500:'#3b82f6',600:'#2563eb',700:'#1d4ed8',900:'#1e3a8a'},
                    gray: {850:'#1f2937',950:'#030712'},
                    'soin-blue':'#4F46E5','soin-blue-light':'#6366F1',
                    'soin-purple':'#8B5CF6','soin-green':'#10B981',
                    'soin-orange':'#F59E0B','soin-red':'#EF4444'
                }
            }
        },
        darkMode: 'class'
    }
</script>

<!-- FontAwesome -->
<link rel="stylesheet"
	href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">

<!-- Custom styles -->
<style>
/* Botones principales */
.btn-primary { @apply bg-primary-600 hover:bg-primary-700text-whitefont-mediumpx-6py-3rounded-lgtransition-colorsfocus
	:outline-nonefocus :ring-2focus :ring-primary-500focus :ring-offset-2inline-flexitems-centergap-2;
	
}

/* Ocultar todos los controles de DataTables */
.dataTables_wrapper .dataTables_length, .dataTables_wrapper .dataTables_filter,
	.dataTables_wrapper .dataTables_info, .dataTables_wrapper .dataTables_paginate
	{
	display: none !important;
}

/* Ajustar el ancho de las columnas */
#tableTypeProject th:nth-child(1) {
	width: 25%;
}

#tableTypeProject th:nth-child(2) {
	width: 50%;
}

#tableTypeProject th:nth-child(3) {
	width: 25%;
	text-align: right;
}

/* Mejor espaciado para la tabla */
#tableTypeProject tbody td {
	padding: 1rem 1.5rem !important;
	vertical-align: middle !important;
}

#tableTypeProject thead th {
	padding: 1rem 1.5rem !important;
}
</style>

<link href="<c:url value='/static/css/styles.css'/>" rel="stylesheet"
	type="text/css">

</head>
<body class="h-full bg-gray-50 dark:bg-gray-900 transition-smooth">

	<div class="flex h-full">
		<%@include file="../plantilla/new_view/pageLoader.jsp"%>
		<%@ include file="../plantilla/new_view/sidebar.jsp"%>

		<main class="flex-1 overflow-y-auto"> <%@ include
			file="../plantilla/new_view/header.jsp"%>

		<div class="p-6 max-w-full mx-auto">
			<!-- Header con botón de agregar -->
			<div class="mb-8 flex items-center justify-between">
				<div>
					<h1 class="text-2xl font-bold text-gray-900 dark:text-white">Catálogo
						- Tipos de Proyecto</h1>
					<p class="text-gray-500 dark:text-gray-400 mt-1">Gestiona los
						tipos de proyecto disponibles en el sistema</p>
				</div>
				<button onclick="addNew()"
					class="bg-primary-600 hover:bg-primary-700 dark:bg-primary-600 dark:hover:bg-primary-700 text-white font-medium px-6 py-3 rounded-lg transition-colors focus:outline-none focus:ring-2 focus:ring-primary-500 focus:ring-offset-2 dark:focus:ring-offset-gray-800 inline-flex items-center gap-2">
					<i class="fas fa-plus"></i> Nuevo Tipo
				</button>
			</div>

			<!-- Tabla principal -->
			<div
				class="bg-white dark:bg-gray-800 rounded-xl shadow-sm border border-gray-200 dark:border-gray-700 overflow-hidden">
				<!-- Header de la tabla -->
				<div class="px-6 py-4 border-b border-gray-200 dark:border-gray-700">
					<h3 class="text-xl font-bold text-gray-900 dark:text-white">Tipos
						de Proyecto</h3>
				</div>

				<!-- Controles superiores -->
				<div
					class="px-6 py-4 bg-gray-50 dark:bg-gray-700/50 border-b border-gray-200 dark:border-gray-700">
					<div
						class="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
						<!-- Búsqueda -->
						<div class="relative w-full sm:w-96">
							<label
								class="text-sm text-gray-600 dark:text-gray-400 font-medium mr-2">Buscar:</label>
							<input type="text" id="customSearch"
								class="px-3 py-2 text-sm border border-gray-300 dark:border-gray-600 rounded-md bg-white dark:bg-gray-700 text-gray-900 dark:text-white focus:ring-2 focus:ring-primary-500 focus:border-primary-500 transition"
								placeholder="Buscar...">
						</div>

						<!-- Controles de tabla -->
						<div class="flex items-center gap-4">
							<!-- Mostrar registros -->
							<div class="flex items-center gap-2">
								<label
									class="text-sm text-gray-600 dark:text-gray-400 font-medium">Mostrar</label>
								<select id="customLength"
									class="px-3 py-2 text-sm border border-gray-300 dark:border-gray-600 rounded-md bg-white dark:bg-gray-700 text-gray-900 dark:text-white focus:ring-2 focus:ring-primary-500 focus:border-primary-500 transition">
									<option value="10" selected>10</option>
									<option value="25">25</option>
									<option value="50">50</option>
									<option value="-1">Todos</option>
								</select> <label
									class="text-sm text-gray-600 dark:text-gray-400 font-medium">registros</label>
							</div>

							<!-- Limpiar filtros -->
							<button onclick="clearFilters()"
								class="text-sm text-gray-500 hover:text-primary-600 dark:hover:text-primary-400 font-medium transition">
								Limpiar filtros</button>
						</div>
					</div>
				</div>

				<!-- Tabla -->
				<div class="w-full">
					<table id="tableTypeProject" class="w-full text-sm">
						<thead
							class="text-xs text-gray-700 dark:text-gray-300 uppercase bg-gray-50 dark:bg-gray-700/50 border-b border-gray-200 dark:border-gray-700">
							<tr>
								<th class="font-semibold tracking-wider text-left"
									style="display: none;">ID</th>
								<th class="font-semibold tracking-wider text-left">NOMBRE</th>
								<th class="font-semibold tracking-wider text-left">DESCRIPCIÓN</th>
								<th class="font-semibold tracking-wider text-right">ACCIONES</th>
							</tr>
						</thead>
						<tbody
							class="divide-y divide-gray-200 dark:divide-gray-700 bg-white dark:bg-gray-800">
							<!-- DataTables llenará aquí -->
						</tbody>
					</table>
				</div>

				<!-- Controles inferiores -->
				<div
					class="px-6 py-4 bg-white dark:bg-gray-800 border-t border-gray-200 dark:border-gray-700">
					<div
						class="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
						<!-- Información -->
						<div id="tableInfo"
							class="text-sm text-gray-700 dark:text-gray-300">Mostrando
							1 a 1 de 1 registros</div>

						<!-- Paginación -->
						<div id="tablePagination" class="flex">
							<!-- Los botones se generarán aquí -->
						</div>
					</div>
				</div>
			</div>
		</div>
<!-- Modal para Agregar/Editar Tipo de Proyecto -->
<div id="typeProjectModal" class="fixed inset-0 z-50 hidden overflow-y-auto" aria-labelledby="modal-title" role="dialog" aria-modal="true">
  <!-- Overlay -->
  <div class="flex items-end justify-center min-h-screen pt-4 px-4 pb-20 text-center sm:block sm:p-0">
    <div class="fixed inset-0 bg-gray-500 bg-opacity-75 dark:bg-gray-900 dark:bg-opacity-75 transition-opacity" aria-hidden="true"></div>

    <!-- Centrar modal -->
    <span class="hidden sm:inline-block sm:align-middle sm:h-screen" aria-hidden="true">&#8203;</span>

    <!-- Modal panel -->
    <div class="relative inline-block align-bottom bg-white dark:bg-gray-800 rounded-lg px-4 pt-5 pb-4 text-left overflow-hidden shadow-xl transform transition-all sm:my-8 sm:align-middle sm:max-w-lg sm:w-full sm:p-6">
      <!-- Header del modal -->
      <div class="flex items-center justify-between mb-6">
        <h3 class="text-lg font-semibold text-gray-900 dark:text-white" id="modal-title">
          Nuevo Tipo de Proyecto
        </h3>
        <button type="button" onclick="closeModal()" class="text-gray-400 hover:text-gray-600 dark:hover:text-gray-300 transition-colors">
          <i class="fas fa-times text-xl"></i>
        </button>
      </div>

      <!-- Formulario -->
      <form id="typeProjectForm" onsubmit="saveTypeProject(event)">
        <input type="hidden" id="typeProjectId" value="">
        
        <!-- Campo Nombre -->
        <div class="mb-4">
          <label for="typeProjectName" class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
            Nombre <span class="text-red-500">*</span>
          </label>
          <input type="text" 
                 id="typeProjectName" 
                 name="name"
                 required
                 maxlength="100"
                 class="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white placeholder-gray-500 dark:placeholder-gray-400 focus:ring-2 focus:ring-primary-500 focus:border-primary-500 transition-colors"
                 placeholder="Ingrese el nombre del tipo de proyecto">
          <div id="nameError" class="text-red-500 text-sm mt-1 hidden"></div>
        </div>

        <!-- Campo Descripción -->
        <div class="mb-6">
          <label for="typeProjectDescription" class="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-2">
            Descripción <span class="text-red-500">*</span>
          </label>
          <textarea id="typeProjectDescription" 
                    name="description"
                    required
                    maxlength="500"
                    rows="4"
                    class="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg bg-white dark:bg-gray-700 text-gray-900 dark:text-white placeholder-gray-500 dark:placeholder-gray-400 focus:ring-2 focus:ring-primary-500 focus:border-primary-500 transition-colors resize-none"
                    placeholder="Ingrese la descripción del tipo de proyecto"></textarea>
          <div class="flex justify-between items-center mt-1">
            <div id="descriptionError" class="text-red-500 text-sm hidden"></div>
            <div class="text-xs text-gray-500 dark:text-gray-400">
              <span id="charCount">0</span>/500 caracteres
            </div>
          </div>
        </div>

        <!-- Botones -->
        <div class="flex justify-end gap-3">
          <button type="button" 
                  onclick="closeModal()" 
                  class="px-4 py-2 text-sm font-medium text-gray-700 dark:text-gray-300 bg-white dark:bg-gray-700 border border-gray-300 dark:border-gray-600 rounded-lg hover:bg-gray-50 dark:hover:bg-gray-600 focus:outline-none focus:ring-2 focus:ring-gray-500 focus:ring-offset-2 dark:focus:ring-offset-gray-800 transition-colors">
            Cancelar
          </button>
          <button type="submit" 
                  id="saveButton"
                  class="px-4 py-2 text-sm font-medium text-white bg-primary-600 hover:bg-primary-700 dark:bg-primary-600 dark:hover:bg-primary-700 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary-500 focus:ring-offset-2 dark:focus:ring-offset-gray-800 transition-colors inline-flex items-center gap-2">
            <i class="fas fa-save"></i>
            <span id="saveButtonText">Guardar</span>
          </button>
        </div>
      </form>
    </div>
  </div>
</div>
		<%@ include file="../plantilla/new_view/footer.jsp"%>
		</main>
	</div>

	<!-- Scripts -->
	<script src="<c:url value='/static/plugins/jquery/jquery.min.js'/>"></script>
	<script src="//code.jquery.com/ui/1.12.1/jquery-ui.js"></script>
	<script
		src="https://cdn.datatables.net/1.13.6/js/jquery.dataTables.min.js"></script>
	<script src="<c:url value='/static/js/app.js'/>"></script>
	<script src="<c:url value='/static/js/qa/typeProject.js'/>"></script>

</body>
</html>