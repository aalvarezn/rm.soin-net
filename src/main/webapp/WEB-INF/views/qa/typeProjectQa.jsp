<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="es" class="h-full bg-gray-50">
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

<!-- DataTables con soporte Tailwind -->
<link rel="stylesheet" href="https://cdn.datatables.net/2.0.5/css/dataTables.tailwindcss.css">

<!-- FontAwesome (para los íconos de acción) -->
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css">

<link href="<c:url value='/static/css/styles.css'/>" rel="stylesheet" type="text/css">


</head>
<body class="h-full bg-gray-50 dark:bg-gray-900 transition-smooth">

<div class="flex h-full">
    <%@include file="../plantilla/new_view/pageLoader.jsp"%>
    <%@ include file="../plantilla/new_view/sidebar.jsp"%>

    <main class="flex-1 overflow-y-auto">
        <%@ include file="../plantilla/new_view/header.jsp"%>

       <div class="max-w-5xl mx-auto bg-white p-6 rounded-2xl shadow">
    <h2 class="text-xl font-bold mb-4">Catálogo - Tipos de Proyecto</h2>
    
    <table id="tableTypeProject" class="min-w-full text-sm text-left text-gray-600">
      <thead class="text-xs uppercase bg-gray-100 text-gray-700">
        <tr>
        <th class="px-6 py-3"></th>
          <th class="px-6 py-3">Nombre</th>
          <th class="px-6 py-3">Descripción</th>
          <th class="px-6 py-3">Acciones</th>
        </tr>
      </thead>
      <tbody>
        <!-- DataTables llenará aquí -->
      </tbody>
    </table>
  </div>

        <%@ include file="../plantilla/new_view/footer.jsp"%>
    </main>
</div>

<!-- Scripts al final del body para evitar errores de DataTables -->
<script src="<c:url value='/static/plugins/jquery/jquery.min.js'/>"></script>
<script src="//code.jquery.com/ui/1.12.1/jquery-ui.js"></script>
<script src="https://cdn.datatables.net/1.13.6/js/jquery.dataTables.min.js"></script>

<!-- Script de inicialización -->
<script>
</script>

<script src="<c:url value='/static/js/app.js'/>"></script>
<script src="<c:url value='/static/js/qa/typeProject.js'/>"></script>

</body>
</html>
