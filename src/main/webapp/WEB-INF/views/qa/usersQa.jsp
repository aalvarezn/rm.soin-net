<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="es" class="h-full bg-gray-50 dark:bg-gray-900">
<head>
<meta charset="UTF-8">
<title>QA - Gestión de Usuarios</title>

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
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">

<!-- Custom styles -->
<style>
/* Estilos para DataTables en modo oscuro */
.dark .dataTables_wrapper .dataTables_empty,
.dark table.dataTable tbody td.dataTables_empty {
    color: #9ca3af !important;
    background-color: #1f2937 !important;
}

.dark .dataTables_wrapper .dataTables_processing {
    background: rgba(31, 41, 55, 0.95) !important;
    color: #e5e7eb !important;
    border: 1px solid #374151 !important;
    border-radius: 0.5rem !important;
}

/* Ajustar el ancho de las columnas */
#tableUsersQa th:nth-child(1) { width: 30%; }
#tableUsersQa th:nth-child(2) { width: 25%; }
#tableUsersQa th:nth-child(3) { width: 35%; }
#tableUsersQa th:nth-child(4) { width: 10%; text-align: right; }

/* Espaciado de tabla */
#tableUsersQa tbody td {
    padding: 1rem 1.5rem !important;
    vertical-align: middle !important;
}

#tableUsersQa thead th {
    padding: 1rem 1.5rem !important;
}

/* Estilos para campos con error */
.error {
    color: #ef4444 !important;
    font-size: 0.875rem;
    margin-top: 0.25rem;
}

input.error, textarea.error {
    border-color: #ef4444 !important;
    box-shadow: 0 0 0 1px #ef4444 !important;
}

/* Animaciones del modal */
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
                <!-- Header -->
                <div class="mb-8">
                    <div>
                        <h1 class="text-2xl font-bold text-gray-900 dark:text-white">Gestión de Usuarios QA</h1>
                        <p class="text-gray-500 dark:text-gray-400 mt-1">Administra los roles QA asignados a cada usuario del sistema</p>
                    </div>
                </div>

                <!-- Tabla principal -->
                <div class="bg-white dark:bg-gray-800 rounded-xl shadow-sm border border-gray-200 dark:border-gray-700 overflow-hidden">
                    <!-- Header de la tabla -->
                    <div class="px-6 py-4 border-b border-gray-200 dark:border-gray-700">
                        <h3 class="text-xl font-bold text-gray-900 dark:text-white">Usuarios del Sistema</h3>
                    </div>

                    <!-- Tabla -->
                    <div class="w-full">
                        <table id="tableUsersQa" class="w-full text-sm">
                            <thead class="text-xs text-gray-700 dark:text-gray-300 uppercase bg-gray-50 dark:bg-gray-700/50 border-b border-gray-200 dark:border-gray-700">
                                <tr>
                                    <th class="font-semibold tracking-wider text-left">USUARIO</th>
                                    <th class="font-semibold tracking-wider text-left">EMAIL</th>
                                    <th class="font-semibold tracking-wider text-left">ROLES QA</th>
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
            
            <%@ include file="userRolesModal.jsp"%>
            <%@ include file="../plantilla/new_view/footer.jsp"%>
        </main>
    </div>

    <%@ include file="../plantilla/new_view/scripts.jsp"%>
    
    <script src="<c:url value='/static/js/app.js'/>"></script>
    <script src="<c:url value='/static/js/qa/usersQa.js'/>"></script>
</body>
</html>