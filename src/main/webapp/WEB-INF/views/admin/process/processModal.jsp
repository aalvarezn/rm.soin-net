<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
	pageEncoding="ISO-8859-1"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<div class="modal fade" id="processModal" tabindex="-1" role="dialog">
	<div class="modal-dialog" role="document">
		<div class="modal-content">
			<div class="modal-header">
				<h4 class="modal-title" id="largeModalLabel">Agregar Procesos</h4>
			</div>
			<div class="modal-body">
				<div class="row clearfix">
					<form id="processModalForm" action="">
						<input type="hidden" name="${_csrf.parameterName}"
							value="${_csrf.token}" /> <input type="hidden" id="id" value="" />

						<div class="col-lg-12 col-md-12 col-sm-12 col-xs-12 m-t-10 m-b-10">
							<label for="name">Nombre</label>
							<div class="form-group">
								<div class="form-line">
									<input type="text" class="form-control" id="name" name="name"
										placeholder="Ingrese un nombre" style="height: 60px;">
								</div>
							</div>
							<label for="description">Descripci&oacute;n</label>
							<div class="form-group">
								<div class="form-line">
									<input type="text" class="form-control" id="description"
										name="description"
										placeholder="Ingrese una descripci&oacute;n"
										style="height: 60px;">
								</div>
							</div>
							<div class="form-group m-t-10">
								<div class="demo-switch">
									<label for="status" class="m-r-10">Estado</label>
									<div class="switch">
										<label> Inactivo <input type="checkbox" id="status"
											name="status"> <span class="lever"></span> Activo
										</label>
									</div>
								</div>
							</div>

						</div>
					</form>
				</div>
			</div>
			<div class="modal-footer">
				<button type="button" class="btn btn-default waves-effect"
					onclick="closeProcess()">CANCELAR</button>
				<button id="saveProcess" type="button"
					class="btn btn-primary waves-effect" onclick="saveProcess()">GUARDAR</button>
				<button id="updateProcess" type="button"
					class="btn btn-primary waves-effect" onclick="updateProcess()">ACTUALIZAR</button>
			</div>
		</div>
	</div>
</div>
