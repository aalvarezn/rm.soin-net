<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="es" class="h-full bg-gray-50 dark:bg-gray-900">
<head>
<meta charset="UTF-8">
<title>QA - Ambientes</title>

<!-- Meta tags para CSRF -->
<meta name="_csrf" content="${_csrf.token}"/>
<meta name="_csrf_header" content="${_csrf.headerName}"/>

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
.btn-primary { 
    @apply bg-primary-600 hover:bg-primary-700 text-white font-medium px-6 py-3 rounded-lg transition-colors focus:outline-none focus:ring-2 focus:ring-primary-500 focus:ring-offset-2 inline-flex items-center gap-2; 
}

/* Ocultar todos los controles de DataTables */
.dataTables_wrapper .dataTables_length, .dataTables_wrapper .dataTables_filter,
	.dataTables_wrapper .dataTables_info, .dataTables_wrapper .dataTables_paginate {
	display: none !important;
}

/* Ajustar el ancho de las columnas */
#tableEnvironmentQa th:nth-child(1) { width: 25%; }
#tableEnvironmentQa th:nth-child(2) { width: 50%; }
#tableEnvironmentQa th:nth-child(3) { width: 25%; text-align: right; }

/* Mejor espaciado para la tabla */
#tableEnvironmentQa tbody td {
	padding: 1rem 1.5rem !important;
	vertical-align: middle !important;
}

#tableEnvironmentQa thead th {
	padding: 1rem 1.5rem !important;
}

/* Estilos para campos con error (jQuery Validate) */
.error {
    color: #ef4444 !important;
    font-size: 0.875rem;
    margin-top: 0.25rem;
}

input.error, textarea.error {
    border-color: #ef4444 !important;
    box-shadow: 0 0 0 1px #ef4444 !important;
}

/* Animaciones para el modal */
.modal-enter {
    opacity: 0;
    transform: scale(0.95);
}

.modal-enter-active {
    opacity: 1;
    transform: scale(1);
    transition: opacity 300ms, transform 300ms;
}

.modal-exit {
    opacity: 1;
    transform: scale(1);
}

.modal-exit-active {
    opacity: 0;
    transform: scale(0.95);
    transition: opacity 300ms, transform 300ms;
}

.backdrop-enter {
    opacity: 0;
}

.backdrop-enter-active {
    opacity: 1;
    transition: opacity 300ms;
}

.backdrop-exit {
    opacity: 1;
}

.backdrop-exit-active {
    opacity: 0;
    transition: opacity 300ms;
}
</style>

<link href="<c:url value='/static/css/styles.css'/>" rel="stylesheet" type="text/css">

</head>
<body class="h-full bg-gray-50 dark:bg-gray-900 transition-smooth">

	<div class="flex h-full">
		<%@include file="../plantilla/new_view/pageLoader.jsp"%>
		<%@ include file="../plantilla/new_view/sidebar.jsp"%>

		<main class="flex-1 overflow-y-auto"> 
			<%@ include file="../plantilla/new_view/header.jsp"%>

		<div class="p-6 max-w-full mx-auto">
			<!-- Header con botón de agregar -->
			<div class="mb-8 flex items-center justify-between">
				<div>
					<h1 class="text-2xl font-bold text-gray-900 dark:text-white">Catálogo - Ambientes QA</h1>
					<p class="text-gray-500 dark:text-gray-400 mt-1">Gestiona los ambientes disponibles en el módulo QA</p>
				</div>
				<button onclick="addEnvironmentQa()" 
					class="bg-primary-600 hover:bg-primary-700 dark:bg-primary-600 dark:hover:bg-primary-700 text-white font-medium px-6 py-3 rounded-lg transition-colors focus:outline-none focus:ring-2 focus:ring-primary-500 focus:ring-offset-2 dark:focus:ring-offset-gray-800 inline-flex items-center gap-2">
					<i class="fas fa-plus"></i> Nuevo Ambiente
				</button>
			</div>

			<!-- Tabla principal -->
			<div class="bg-white dark:bg-gray-800 rounded-xl shadow-sm border border-gray-200 dark:border-gray-700 overflow-hidden">
				<!-- Header de la tabla -->
				<div class="px-6 py-4 border-b border-gray-200 dark:border-gray-700">
					<h3 class="text-xl font-bold text-gray-900 dark:text-white">Ambientes QA</h3>
				</div>

				<!-- Tabla -->
				<div class="w-full">
					<table id="tableEnvironmentQa" class="w-full text-sm">
						<thead class="text-xs text-gray-700 dark:text-gray-300 uppercase bg-gray-50 dark:bg-gray-700/50 border-b border-gray-200 dark:border-gray-700">
							<tr>
								<th class="font-semibold tracking-wider text-left">NOMBRE</th>
								<th class="font-semibold tracking-wider text-left">DESCRIPCIÓN</th>
								<th class="font-semibold tracking-wider text-right">ACCIONES</th>
							</tr>
						</thead>
						<tbody class="divide-y divide-gray-200 dark:divide-gray-700 bg-white dark:bg-gray-800">
							<!-- DataTables llenará aquí -->
						</tbody>
					</table>
				</div>
			</div>
		</div>
		<%@ include file="environmentQaModal.jsp"%>
		<%@ include file="../plantilla/new_view/footer.jsp"%>
		</main>
	</div>

	<%@ include file="../plantilla/new_view/scripts.jsp"%>
	
	<script src="<c:url value='/static/js/app.js'/>"></script>
	<script src="<c:url value='/static/js/qa/environmentQa.js'/>"></script>

</body>
</html>