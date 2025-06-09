<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
	pageEncoding="ISO-8859-1"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<div class="modal fade" id="buttonsModal" tabindex="-1" role="dialog">
	<div class="modal-dialog modal-lg" role="document">
		<div class="modal-content">
			<div class="modal-header">
				<h4 class="modal-title" id="largeModalLabel">Agregar Botones</h4>
			</div>
			<div class="modal-body"
				style="margin-left: 20px; margin-right: 20px;">
				<form id="buttonsModalForm" action="">
					<div class="row clearfix">
						<input type="hidden" name="${_csrf.parameterName}"
							value="${_csrf.token}" /> <input type="hidden" id="idButton" value="" />
							<input type="hidden" id="sId" value="" />
					</div>
					<div class="row clearfix">
						<div class="row m-t-20">
							<div class="col-lg-4 col-md-4 col-sm-4 col-xs-4">
								<label for="name">Nombre</label>
								<div class="form-group">
									<div class="form-line">
										<input type="text" class="form-control" id="sName"
											maxlength="20" name="sName" placeholder="Ingrese un nombre"
											style="height: 60px;">
										<div class="help-info">Máx. 20 caracteres</div>
									</div>
								</div>
							</div>

							<div class="col-lg-4 col-md-4 col-sm-4 col-xs-4">
								<label for="name">Funcion</label>
								<div class="form-group">
									<div class="form-line">
										<input type="text" class="form-control" id="sFunction"
											maxlength="20" name="sFunction"
											placeholder="Ingrese una funcion valida"
											style="height: 60px;">
										<div class="help-info">Máx. 20 caracteres</div>
									</div>
								</div>
							</div>

							<div class="col-lg-4 col-md-4 col-sm-4 col-xs-4">
								<label for="name">Descripción</label>
								<div class="form-group">
									<div class="form-line">
										<input type="text" class="form-control" id="sDescription"
											maxlength="100" name="sDescription"
											placeholder="Ingrese una descripción" style="height: 60px;">
										<div class="help-info">Máx. 100 caracteres</div>
									</div>
								</div>
							</div>
							
						</div>
						<div class="row m-t-20">
						<div class="col-lg-2 col-md-2 col-sm-2 col-xs-2">
								<label for="name">Color</label>
								<div class="form-group">

									<input type="text" class="form-control" id="colorPicker">

								</div>
							</div>
						</div>
					</div>

					<div class="row">
						<div class="col-lg-12 col-md-12 col-sm-12 col-xs-12 p-b-20">
							<div id="tableSection" class="row clearfix">
								<div class="col-lg-12 col-md-12 col-sm-12 col-xs-12">
									<div class="body ">
										<div class="body table-responsive">
											<table id="dtButtons"
												class="table table-bordered table-striped table-hover dataTable">
												<thead>
													<tr>
														<th>ID</th>
														<th>Nombre boton</th>
														<th>Funcion</th>
														<th>Color</th>
														<th>Descripcion</th>
														<th class="actCol" style="text-align: center;">Accion</th>
													</tr>
												</thead>

											</table>
										</div>
									</div>
								</div>
							</div>

						</div>


					</div>

				</form>
			</div>
			<div class="modal-footer">
				<button type="button" class="btn btn-default waves-effect"
					onclick="closebuttons()">CANCELAR</button>
				<button id="save" type="button" class="btn btn-primary waves-effect"
					onclick="savebuttons()">GUARDAR</button>
				<button id="update" type="button"
					class="btn btn-primary waves-effect" onclick="updatebuttons()">ACTUALIZAR</button>
			</div>
		</div>
	</div>
</div>
