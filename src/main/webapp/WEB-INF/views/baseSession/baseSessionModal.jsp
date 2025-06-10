<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
	pageEncoding="ISO-8859-1"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<div class="modal fade" id="baseSessionModal" tabindex="-1"
	role="dialog">
	<div class="modal-dialog modal-lg " role="document">
		<div class="modal-content">
			<div class="modal-header">
				<h4 class="modal-title" id="largeModalLabel">Agregar Bases de
					Sesiones</h4>
			</div>
			<div class="modal-body"
				style="margin-left: 20px; margin-right: 20px;">
				<form id="baseSessionModalForm" action="">
					<div class="row clearfix">
						<input type="hidden" name="${_csrf.parameterName}"
							value="${_csrf.token}" /> <input type="hidden" id="sId" value="" />
					</div>
					<div class="row">
						<div class="col-xs-12 col-sm-12 col-md-12 col-lg-12">
							<!-- Nav tabs -->
							<ul class="nav nav-tabs tab-nav-right" role="tablist">
								<li role="presentation" class="active"><a href="#tabHome"
									data-toggle="tab">Base de Sesiones</a></li>
								<li role="presentation"><a href="#tabUsers"
									data-toggle="tab">Usuarios con acceso</a></li>
							</ul>
						</div>
					</div>
					<!-- Tab panes -->
					<div class="tab-content">
						<div role="tabpanel" class="tab-pane active" id="tabHome">
							<div class="row m-t-20">
								<div class="row clearfix">
									<div class="row m-t-20">
										<div class="col-lg-6 col-md-6 col-sm-12 col-xs-12">
											<label for="description">Sistema</label>
											<div class="form-group m-t-12">
												<select id="sSystemId" name="sSystemId" required="required"
													class="form-control show-tick selectpicker"
													data-live-search="true">
													<option value="">-- Seleccione una opci&oacute;n
														--</option>
													<c:forEach items="${systems}" var="system">
														<option value="${system.id }">${system.code }</option>
													</c:forEach>
												</select>
											</div>
										</div>
										<div class="col-lg-6 col-md-6 col-sm-6 col-xs-6">
											<label for="name">Bastion</label>
											<div class="form-group">
												<div class="form-line">
													<input type="text" class="form-control" id="sValue"
														maxlength="20" name="sValue"
														placeholder="Ingrese un valor" style="height: 60px;">
													<div class="help-info">Máx. 100 caracteres</div>
												</div>
											</div>
										</div>
										<div class="col-lg-6 col-md-6 col-sm-6 col-xs-6">
											<label for="name">Target source</label>
											<div class="form-group">
												<div class="form-line">
													<input type="text" class="form-control" id="sValue"
														maxlength="20" name="sValue"
														placeholder="Ingrese un valor" style="height: 60px;">
													<div class="help-info">Máx. 100 caracteres</div>
												</div>
											</div>
										</div>
										<div class="col-lg-6 col-md-6 col-sm-6 col-xs-6">
											<label for="name">Puerto</label>
											<div class="form-group">
												<div class="form-line">
													<input type="text" class="form-control" id="sValue"
														maxlength="20" name="sValue"
														placeholder="Ingrese un valor" style="height: 60px;">
													<div class="help-info">Máx. 100 caracteres</div>
												</div>
											</div>
										</div>
										<div class="col-lg-6 col-md-6 col-sm-6 col-xs-6">
											<label for="name">Tiempo de vida</label>
											<div class="form-group">
												<div class="form-line">
													<input type="text" class="form-control" id="sValue"
														maxlength="20" name="sValue"
														placeholder="Ingrese un valor" style="height: 60px;">
													<div class="help-info">Máx. 100 caracteres</div>
												</div>
											</div>
										</div>
										<div class="col-lg-6 col-md-6 col-sm-6 col-xs-6">
											<label for="name">PEM</label>
											<div class="form-group">
												<div class="form-line">
													<input type="text" class="form-control" id="sValue"
														maxlength="20" name="sValue"
														placeholder="Ingrese un valor" style="height: 60px;">
													<div class="help-info">Máx. 100 caracteres</div>
												</div>
											</div>
										</div>
										<div class="col-lg-6 col-md-6 col-sm-6 col-xs-6">
											<label for="name">Descripcion</label>
											<div class="form-group">
												<div class="form-line">
													<input type="text" class="form-control" id="sValue"
														maxlength="20" name="sValue"
														placeholder="Ingrese un valor" style="height: 60px;">
													<div class="help-info">Máx. 100 caracteres</div>
												</div>
											</div>
										</div>
									</div>
								</div>
							</div>
						</div>
						<div role="tabpanel" class="tab-pane" id="tabUsers">
							<div class="row m-t-20">
								<div class="col-lg-12 col-md-12 col-sm-12 col-xs-12 multSelect">
									<select id='users' multiple='multiple'>
										<c:forEach items="${users}" var="user">
											<option id="${user.id}" value='${user.id}'>${user.fullName}</option>
										</c:forEach>
									</select>
								</div>
							</div>
						</div>
					</div>
				</form>
			</div>
			<div class="modal-footer">
				<button type="button" class="btn btn-default waves-effect"
					onclick="closebutton()">CANCELAR</button>
				<button id="save" type="button" class="btn btn-primary waves-effect"
					onclick="savebutton()">GUARDAR</button>
				<button id="update" type="button"
					class="btn btn-primary waves-effect" onclick="updatebutton()">ACTUALIZAR</button>
			</div>
		</div>
	</div>
</div>
