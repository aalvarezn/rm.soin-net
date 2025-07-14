<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>

<div class="modal fade" id="moduleOperationModal" tabindex="-1" role="dialog">
	<div class="modal-dialog modal-lg" role="document">
		<div class="modal-content">
			<div class="modal-header">
				<h4 class="modal-title" id="largeModalLabel">Agregar Módulo </h4>
			</div>
			<div class="modal-body">
				<form id="moduleOperationModalForm" action="">
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<input type="hidden" id="id" name="id" value="" />

					<div class="row">
						<div class="col-xs-12 col-sm-12 col-md-12 col-lg-12">
							<!-- Nav tabs -->
							<ul class="nav nav-tabs tab-nav-right" role="tablist">
								<li role="presentation" class="active">
									<a href="#tabInfo" data-toggle="tab">Información</a>
								</li>
								<li role="presentation">
									<a href="#tabProcesses" data-toggle="tab">Procesos Asociados</a>
								</li>
							</ul>
						</div>
					</div>

					<!-- Tab panes -->
					<div class="tab-content">
						<!-- TAB 1: Información -->
						<div role="tabpanel" class="tab-pane active" id="tabInfo">
							<div class="row m-t-20">
								<div class="col-lg-6 col-md-6 col-sm-12 col-xs-12">
									<label for="name">Nombre</label>
									<div class="form-group">
										<div class="form-line">
											<input type="text" class="form-control" id="name" name="name"
												placeholder="Ingrese un nombre" style="height: 60px;">
										</div>
									</div>
								</div>

								<div class="col-lg-6 col-md-6 col-sm-12 col-xs-12">
									<label for="description">Descripción</label>
									<div class="form-group">
										<div class="form-line">
											<input type="text" class="form-control" id="description"
												name="description" placeholder="Ingrese una descripción"
												style="height: 60px;">
										</div>
									</div>
								</div>

								<div class="col-lg-12 col-md-12 col-sm-12 col-xs-12 m-t-10">
									<div class="form-group">
										<div class="demo-switch">
											<label for="status" class="m-r-10">Estado</label>
											<div class="switch">
												<label> Inactivo <input type="checkbox" id="status" name="status"> <span class="lever"></span> Activo </label>
											</div>
										</div>
									</div>
								</div>
							</div>
						</div>

						<!-- TAB 2: Procesos Asociados -->
						<div role="tabpanel" class="tab-pane" id="tabProcesses">
							<div class="row m-t-20">
								<div class="col-lg-12 col-md-12 col-sm-12 col-xs-12 multSelect">
									<select id="processes" multiple="multiple">
										<c:forEach items="${processes}" var="process">
											<option value="${process.id}">${process.name}</option>
										</c:forEach>
									</select>
								</div>
							</div>
						</div>
					</div> <!-- END .tab-content -->
				</form>
			</div>
			<div class="modal-footer">
				<button type="button" class="btn btn-default waves-effect" onclick="closemoduleOperation()">CANCELAR</button>
				<button id="savemoduleOperation" type="button" class="btn btn-primary waves-effect" onclick="savemoduleOperation()">GUARDAR</button>
				<button id="updatemoduleOperation" type="button" class="btn btn-primary waves-effect" onclick="updatemoduleOperation()">ACTUALIZAR</button>
			</div>
		</div>
	</div>
</div>
