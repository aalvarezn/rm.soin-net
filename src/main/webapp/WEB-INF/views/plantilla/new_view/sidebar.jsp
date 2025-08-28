<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
	pageEncoding="ISO-8859-1"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<aside
	class="w-64 bg-gray-900 dark:bg-gray-950 text-white flex-shrink-0 sidebar-scroll overflow-y-auto">
	<div class="p-6">
		<c:forEach items="${userInfo.authorities}" var="authority">
			<c:if test="${authority.name == 'QA_OPERATIVO'}">
				<c:set var="qaAccess" value="true"></c:set>
			</c:if>
			<c:if test="${authority.name == 'QA_ADMIN'}">
				<c:set var="qaAdmin" value="true"></c:set>
			</c:if>
		</c:forEach>
		<!-- Logo y título -->
		<div class="flex items-center gap-3 mb-8">
			<div
				class="w-10 h-10 bg-primary-600 rounded-lg flex items-center justify-center">
				<i class="fas fa-clipboard-check text-white"></i>
			</div>
			<div>
				<h1 class="text-lg font-bold">Aseguramiento de Calidad (QA)</h1>
				<p class="text-xs text-gray-400">Sistema de Gestión</p>
			</div>
		</div>
		<!-- Navegación -->
		<nav class="space-y-2">
		<c:if test="${qaAdmin}">
			<div class="mb-6">
				<h3
					class="text-xs font-semibold text-gray-400 uppercase tracking-wider mb-3">Administración</h3>
				<a href="#"
					class="nav-item flex items-center gap-3 px-3 py-2 rounded-lg text-gray-300 hover:bg-gray-800 hover:text-white transition-smooth">
					<i class="fas fa-cog w-5"></i><span>Configuración</span>
				</a> <a href="#"
					class="nav-item flex items-center gap-3 px-3 py-2 rounded-lg text-gray-300 hover:bg-gray-800 hover:text-white transition-smooth">
					<i class="fas fa-users w-5"></i><span>Usuarios</span>
				</a>
			</div>
		</c:if>
	 <c:if test="${qaAccess or qaAdmin}">
	 	<div class="mb-6">
				<h3
					class="text-xs font-semibold text-gray-400 uppercase tracking-wider mb-3">Solicitudes</h3>
				<a href="#"
					class="nav-item flex items-center gap-3 px-3 py-2 rounded-lg text-gray-300 hover:bg-gray-800 hover:text-white transition-smooth">
					 <i class="fas fa-clipboard-list w-5"></i><span>Mis Solicitudes</span>
				</a> <a href="#"
					class="nav-item flex items-center gap-3 px-3 py-2 rounded-lg text-gray-300 hover:bg-gray-800 hover:text-white transition-smooth">
					<i class="fas fa-plus-circle w-5"></i><span>Nueva Solicitud</span>
				</a>
			</div>
		</c:if>
		<div class="mb-6">
				<h3
					class="text-xs font-semibold text-gray-400 uppercase tracking-wider mb-3">Requerimientos</h3>
				<a href="#"
					class="nav-item flex items-center gap-3 px-3 py-2 rounded-lg text-gray-300 hover:bg-gray-800 hover:text-white transition-smooth">
					<i class="fas fa-chart-bar w-5"></i><span>Dashboard</span>
				</a> <a href="#"
					class="nav-item flex items-center gap-3 px-3 py-2 rounded-lg text-gray-300 hover:bg-gray-800 hover:text-white transition-smooth">
					<i class="fas fa-download w-5"></i><span>Pruebas del Antes</span>
				</a>
			</div>
		
		</nav>
	</div>
</aside>
