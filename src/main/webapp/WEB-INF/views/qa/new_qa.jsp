
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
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
                        primary: {
                            50: '#eff6ff',
                            100: '#dbeafe',
                            500: '#3b82f6',
                            600: '#2563eb',
                            700: '#1d4ed8',
                            900: '#1e3a8a'
                        },
                        gray: {
                            850: '#1f2937',
                            950: '#030712'
                        },
                        'soin-blue': '#4F46E5',
                        'soin-blue-light': '#6366F1',
                        'soin-purple': '#8B5CF6',
                        'soin-green': '#10B981',
                        'soin-orange': '#F59E0B',
                        'soin-red': '#EF4444'
                    }
                }
            },
            darkMode: 'class'
        }
    </script>

    <!-- FontAwesome -->
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" rel="stylesheet">
<link
	href="<c:url value='/static/css/styles.css'/>"
	rel="stylesheet" type="text/css">
    
</head>
<body class="h-full bg-gray-50 dark:bg-gray-900 transition-smooth">
    <div class="flex h-full">
<input type="hidden" id="postMSG" name="postMSG" value="${data}">
        <%@ include file="../plantilla/new_view/sidebar.jsp" %>

        <main class="flex-1 overflow-y-auto">
            <%@ include file="../plantilla/new_view/header.jsp" %>
            <jsp:include page="../plantilla/new_view/main.jsp"/>
            <%@ include file="../plantilla/new_view/footer.jsp" %>
        </main>

    </div>
<script src="<c:url value='/static/js/app.js'/>"></script>
</body>
</html>
