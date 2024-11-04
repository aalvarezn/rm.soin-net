<!DOCTYPE html>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn"%>
<html>
<head>
<%@include file="../plantilla/header.jsp"%>
<!-- Style Section -->
<%@include file="../plantilla/styleSection.jsp"%>
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/spectrum/1.8.1/spectrum.min.css">
    
<!-- #END# Style Section -->
</head>
<body class="theme-grey">
	<input type="hidden" id="postMSG" name="postMSG" value="${data}">
	<!-- Page Loader -->
	<%@include file="../plantilla/pageLoader.jsp"%>
	<!-- #END# Page Loader -->

	<!-- Overlay For Sidebars -->
	<div class="overlay"></div>
	<!-- #END# Overlay For Sidebars -->

	<!-- #END# Page Loader -->

	<!-- Overlay For Sidebars -->
	<div class="overlay"></div>
	<!-- #END# Overlay For Sidebars -->

	<!-- Top Bar -->
	<%@include file="../plantilla/topbar.jsp"%>
	<!-- #Top Bar -->
	<%@include file="../buttons/buttonModal.jsp"%>
	<!-- #Top Bar -->
	<%@include file="../buttons/buttonsModal.jsp"%>
	<section>
		<!-- Left Sidebar -->
		<%@include file="../plantilla/leftbar.jsp"%>
		<!-- #END# Left Sidebar -->
	</section>

	<section class="content m-t-90I">
		<div class="container-fluid">
			<div class="col-lg-12 col-md-12 col-sm-12 col-xs-12 p-b-20">
				<div class="row clearfix">
					<div class="col-lg-12 col-md-12 col-sm-12 col-xs-12">
						<div class="" style="padding-top: -5pc;">
							<h2 class="title-Adm m-t-0">Botones</h2>
						</div>
						<hr>
					</div>
				</div>
				<!-- tableFilters -->
				<div id="tableFilters" class="row clearfix m-t-20">
					<div class="col-lg-3 col-md-3 col-sm-12 col-xs-12">
						<label>Sistemas</label>
						<div class="form-group m-b-0">
							<select id="systemId" class="form-control show-tick selectpicker"
								data-live-search="true">
								<option value="0">-- Todos --</option>
								<c:forEach items="${systems}" var="system">
									<option value="${system.id }">${system.name }</option>
								</c:forEach>
							</select>
						</div>
					</div>
					<div class="col-lg-2 col-md-2 col-sm-12 col-xs-12">
						<div class="button-demo-refresh" style="padding-top: 25px;">
							<button title="Refrescar tabla con filtros!" type="button"
								class="btn btn-primary setIcon" onclick="refreshTable()">
								<span><i class="material-icons m-t--2 ">update</i></span>
							</button>
						</div>
					</div>
				</div>
				<div class="col-lg-12 col-md-12 col-sm-12 col-xs-12">
					<div class="table-responsive m-b-20" style="overflow-x: auto;">
						<table class="table table-bordered table-striped table-hover"
							id="buttonTable" style="width: 100%;">
							<thead>
								<tr>
									<th>Nombre</th>
									<th>Funcion</th>
									<th>Descripción</th>
									<th>Tipo</th>
									<th>ID_Cuenta</th>
									<th>Region</th>
									<th>SK</th>
									<th>AK</th>
									<th>Sistema</th>
									<th class="actCol" style="text-align: center;">Acciones</th>
								</tr>
							</thead>
							<tbody>
							</tbody>
						</table>
					</div>
				</div>

			</div>
		</div>
		<a id="buttonAddSiges" type="button"
			class="btn btn-primary btn-fab waves-effect fixedDown"
			onclick="addbutton()"> <i class="material-icons lh-1-8">add</i>
		</a>
	</section>

	<!-- Script Section -->
	<%@include file="../plantilla/scriptSection.jsp"%>
	<!-- #END# Script Section -->
	<script src="<c:url value='/static/js/button/button.js'/>"></script>
<script src="https://cdnjs.cloudflare.com/ajax/libs/spectrum/1.8.1/spectrum.min.js"></script>

</body>

</html>