
<!DOCTYPE html>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>
<html>
<head>
<%@include file="../plantilla/header.jsp"%>

<!-- Bootstrap Core Css -->
<link
	href="<c:url value='/static/plugins/bootstrap/css/bootstrap.css'/>"
	rel="stylesheet" type="text/css">

<!-- Animation Css -->
<link href="<c:url value='/static/plugins/animate-css/animate.css'/>"
	rel="stylesheet" type="text/css">

<!-- Morris Chart Css-->
<link href="<c:url value='/static/plugins/morrisjs/morris.css'/>"
	rel="stylesheet" type="text/css">

<!-- JQuery DataTable Css -->
<link
	href="<c:url value='/static/plugins/jquery-datatable/skin/bootstrap/css/dataTables.bootstrap.css'/>"
	rel="stylesheet" type="text/css">

<!-- <!-- Bootstrap Select Css -->
<!-- <link rel="stylesheet" -->
<!-- 	href="https://cdn.jsdelivr.net/npm/bootstrap-select@1.13.9/dist/css/bootstrap-select.min.css"> -->

<!-- Sweetalert Css -->
<link href="<c:url value='/static/plugins/sweetalert/sweetalert.css'/>"
	rel="stylesheet" />


<!-- Materialize Css -->
<%-- <link href="<c:url value='/static/plugins/materialize-css/css/materialize.css'/>" --%>
<!-- 	rel="stylesheet" /> -->

<!-- Custom Css -->
<link href="<c:url value='/static/css/style.css'/>" rel="stylesheet"
	type="text/css">

<!-- Bootstrap Select Css -->
<link
	href="<c:url value='/static/plugins/bootstrap-select/css/bootstrap-select.css'/>"
	rel="stylesheet" type="text/css">

<link rel="stylesheet"
	href="//code.jquery.com/ui/1.12.1/themes/smoothness/jquery-ui.css">

<!-- AdminBSB Themes. You can choose a theme from css/themes instead of get all themes -->
<link href="<c:url value='/static/css/themes/all-themes.css'/>"
	rel="stylesheet" type="text/css">

<link rel="stylesheet" type="text/css"
	href="https://cdn.jsdelivr.net/npm/daterangepicker/daterangepicker.css" />

<link rel="stylesheet" type="text/css"
	href="<c:url value='/static/plugins/bootstrap-datetimepicker/css/bootstrap-datetimepicker.css'/>" />
<link
	href="<c:url value='/static/plugins/jquery-tag-input/jquery.tagsinput-revisited.css'/>"
	rel="stylesheet" type="text/css">

<style>
@media ( max-width : 1864px) {
	#requestDateEstimate+.bootstrap-datetimepicker-widget {
		position: relative;
		/* Estilos personalizados para el calendario */
		bottom: calc(100% + 2px) !important;
	}
}

.btn-purple {
	background-color: #6f42c1; /* Color morado */
	color: white; /* Letras blancas */
	border: none; /* Opcional: eliminar bordes */
}

/* Botones base */
.btn {
	transition: background-color 0.3s ease, color 0.3s ease;
	/* Suave transición */
}

/* Hover general para todos los botones excepto el púrpura */
.btn:hover {
	filter: brightness(0.85); /* Oscurecer el fondo */
	color: black; /* Cambiar letras a negro */
}

button {
	position: relative;
	/* Esto es importante para posicionar el spinner dentro del botón */
	display: inline-block;
	/* Asegura que el botón sea un bloque en línea */
	padding: 10px 20px;
	/* Puedes ajustar el padding según el tamaño de tu botón */
	text-align: center; /* Asegura que el texto esté centrado */
}
/* Estilo para el spinner (círculo de progreso) */
.spinner {
	position: absolute;
	top: 20%; /* Centrar verticalmente */
	left: 30%; /* Centrar horizontalmente */
	transform: translate(-50%, -50%);
	/* Ajuste para que el spinner esté perfectamente centrado */
	border: 4px solid #f3f3f3; /* Fondo claro */
	border-top: 4px solid #3498db; /* Color de la parte giratoria */
	border-radius: 50%;
	width: 24px; /* Tamaño del spinner */
	height: 24px;
	animation: spin 1s linear infinite; /* Animación de rotación */
	display: none; /* El spinner estará oculto por defecto */
}

/* Animación para hacer que gire */
@
keyframes spin { 0% {
	transform: rotate(0deg);
}
100%
{
transform


:

 

rotate


(360
deg
);

 

}
}
.swal-wide {
  min-width: 500px; /* o el ancho que necesites */
}

/* Botón celeste para confirmar */
.btn-celeste {
  background-color: #00aee3ff !important;
  color: white !important;
  border: none;
  border-radius: 4px;
  padding: 10px 20px;
  margin: 0 5px;
}
/* Botón azul para confirmar */
.btn-azul {
  background-color: #2f85d6ff !important;
  color: white !important;
  border: none;
  border-radius: 4px;
  padding: 10px 20px;
  margin: 0 5px;
}

/* Botón rojo para cancelar */
.btn-rojo {
  background-color: #f14747 !important;
  color: white !important;
  border: none;
  border-radius: 4px;
  padding: 10px 20px;
  margin: 0 5px;
}



</style>
</head>

<body class="theme-grey">
	<input type="hidden" id="postMSG" name="postMSG" value="${data}">
	<!-- Page Loader -->
	<%@include file="../plantilla/pageLoader.jsp"%>
	<!-- #END# Page Loader -->

	<!-- Overlay For Sidebars -->
	<div class="overlay"></div>
	<!-- #END# Overlay For Sidebars -->

	<!-- Top Bar -->
	<%@include file="../plantilla/topbar.jsp"%>
	<!-- #Top Bar -->
	<%@include file="../buttons/buttonsInfraModal.jsp"%>
	<section>
		<!-- Left Sidebar -->
		<%@include file="../plantilla/leftbar.jsp"%>
		<!-- #END# Left Sidebar -->
	</section>

	<section class="content m-t-80I">
		<div class="container-fluid">

			<div class="row clearfix">
				<%@include file="../release/changeUserModal.jsp"%>
			</div>

			<div class="row clearfix">
				<%@include file="../request/changeStatusModal.jsp"%>
			</div>

			<div class="row clearfix">
				<%@include file="../request/trackingRequestModal.jsp"%>
			</div>

			<!-- tableFilters -->
			<div id="tableFilters" class="row clearfix m-t-20">
				<div class="row clearfix">
					<div class="col-lg-12 col-md-12 col-sm-12 col-xs-12">
						<div class="" style="padding-top: -5pc;">
							<h3 class="title-Adm m-t-0">Botones para crear Sesiones</h3>
						</div>
						<hr>
					</div>
				</div>
			</div>

		</div>
		<div id="divButtons">
			<c:set var="lastSystem" value="" />

			<!-- Iterar sobre los botones -->
			<c:forEach var="boton" items="${buttons}">
				<!-- Verifica si el sistema cambió -->
				<c:if test="${boton.system.name != lastSystem}">
					<!-- Si cambió, cierra el bloque anterior (si existe) -->
					<c:if test="${lastSystem != ''}">
		</div>
		</div>
		<!-- Cierre del bloque del sistema anterior -->
		</c:if>
		<div class="row clearfix activeSection">
			<!-- Abre un nuevo bloque para el sistema actual -->
			<div class="col-sm-12">
				<h5 class="titularesbotones">${boton.system.name}</h5>
				</c:if>

				<!-- Renderiza el botón dentro del bloque del sistema -->

				<button type="button" id="${boton.id}" class="btn m-1 btn-celeste "
					title="${button.description }"
					style="margin-top: 20px; margin-bottom: 20px;"
					onclick="actionButton('${boton.id}')" data-status="3">

					<span id="progress-${boton.id}" style="display: none;"
						class="spinner"></span> <span id="button-label-${boton.id}">${boton.description}</span>
				</button>
				<c:set var="lastSystem" value="${boton.system.name}" />
				</c:forEach>

				<!-- Cierra el último bloque -->
				<c:if test="${lastSystem != ''}">
			</div>
			<!-- Cierre del último sistema -->
			</c:if>
		</div>
	</section>

	<%@include file="../plantilla/footer.jsp"%>
	<script
		src="<c:url value='/static/plugins/jquery-validation/jquery.validate.js'/>"></script>
	<script src="<c:url value='/static/js/pages/index.js'/>"></script>
	<script src="<c:url value='/static/js/pages/ui/modals.js'/>"></script>
	<script
		src="<c:url value='/static/js/pages/forms/basic-form-elements.js'/>"></script>
	<script
		src="<c:url value='/static/js/pages/tables/jquery-datatable.js'/>"></script>
	<script src="<c:url value='/static/js/baseSession/buttonSession.js'/>"></script>
	
	<script
		src="<c:url value='/static/plugins/jquery-tag-input/jquery.tagsinput-revisited.js'/>"></script>
</body>

</html>