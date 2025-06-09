<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
	pageEncoding="ISO-8859-1"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<div class="modal fade" id="buttonModal" tabindex="-1" role="dialog">
	<div class="modal-dialog modal-lg" role="document">
		<div class="modal-content">
			<div class="modal-header">
				<h4 class="modal-title" id="largeModalLabel">Agregar Boton
					Infra</h4>
			</div>
			<div class="modal-body"
				style="margin-left: 20px; margin-right: 20px;">
				<form id="buttonModalForm" action="">
					<div class="row clearfix">
						<input type="hidden" name="${_csrf.parameterName}"
							value="${_csrf.token}" /> <input type="hidden" id="sId" value="" />
					</div>
					<div class="row clearfix">
						<div class="row m-t-20">
							<div class="col-lg-4 col-md-4 col-sm-4 col-xs-4">
								<label for="name">Sistema</label>
								<div class="form-group">
									<select id="systemId" name="systemId"
										class="form-control show-tick selectpicker"
										data-live-search="true">
										<option value="">-- Seleccione una opci&oacute;n --</option>
										<c:forEach items="${systems}" var="system">
											<option value="${system.id}">${system.name }</option>
										</c:forEach>
									</select>
								</div>
							</div>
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
								<label for="name">Nombre de servidor</label>
								<div class="form-group">
									<div class="form-line">
										<input type="text" class="form-control" id="sServerName"
											maxlength="100" name="sServerName" placeholder="Ingrese un nombre de servidor"
											style="height: 60px;">
										<div class="help-info">Máx. 100 caracteres</div>
									</div>
								</div>
							</div>
							<!--  -->
							<div class="col-lg-4 col-md-4 col-sm-4 col-xs-4 account-nooci-aws-huawei">
								<label for="name">Region</label>
								<div class="form-group">
									<div class="form-line">
										<input type="text" class="form-control" id="sRegion"
											maxlength="20" name="sRegion"
											placeholder="Ingrese una region valida" style="height: 60px;">
										<div class="help-info">Máx. 20 caracteres</div>
									</div>
								</div>
							</div>
								<div class="col-lg-4 col-md-4 col-sm-4 col-xs-4 account-oci">
								<label for="name">Tipo OCI</label>
								<div class="form-group">
									<select id="sTypeOCI" name="sTypeOCI"
										class="form-control show-tick selectpicker"
										data-live-search="true">
										<option value="COMPUTE">COMPUTE</option>
										<option value="POOL">POOL</option>
										<option value="NODE">NODE</option>
									</select>
								</div>
							</div>
							<div class="col-lg-4 col-md-4 col-sm-4 col-xs-4">
								<label for="name">Funcion encendido</label>
								<div class="form-group">
									<select id="functionOnId" name="functionOnId"
										class="form-control show-tick selectpicker"
										data-live-search="true">
										<option value="">-- Seleccione una opci&oacute;n --</option>
										<c:forEach items="${functions}" var="function">
											<option value="${function.id}">${function.description }</option>
										</c:forEach>
									</select>
								</div>
							</div>

							<div class="col-lg-4 col-md-4 col-sm-4 col-xs-4">
								<label for="name">Funcion apagado</label>
								<div class="form-group">
									<select id="functionOffId" name="functionOffId"
										class="form-control show-tick selectpicker"
										data-live-search="true">
										<option value="">-- Seleccione una opci&oacute;n --</option>
										<c:forEach items="${functions}" var="function">
											<option value="${function.id}">${function.description }</option>
										</c:forEach>
									</select>
								</div>
							</div>
						</div>
						<div class="row">
							<div class="col-lg-4 col-md-4 col-sm-4 col-xs-4">
								<label for="name">Tipo</label>
								<div class="form-group">
									<select id="sType" name="sType"
										class="form-control show-tick selectpicker"
										data-live-search="true">
										<option value="AWS">AWS</option>
										<option value="HUAWEI">HUAWEI</option>
										<option value="OCI">OCI</option>
									</select>
								</div>
							</div>
							<div class="col-lg-4 col-md-4 col-sm-4 col-xs-4 account-info account-nooci">
								<label for="name">ID Cuenta</label>
								<div class="form-group">
									<div class="form-line">
										<input type="text" class="form-control" id="sIdAccount"
											maxlength="100" name="sIdAccount"
											placeholder="Ingrese un id de cuenta valido"
											style="height: 60px;">
										<div class="help-info">Máx. 100 caracteres</div>
									</div>
								</div>
							</div>

							<div class="col-lg-4 col-md-4 col-sm-4 col-xs-4 account-info account-nooci">
								<label for="name">Access Key</label>
								<div class="form-group">
									<div class="form-line">
										<input type="text" class="form-control" id="sAK"
											maxlength="100" name="sAK"
											placeholder="Ingrese una ak valida" style="height: 60px;">
										<div class="help-info">Máx. 100 caracteres</div>
									</div>
								</div>
							</div>

							<div class="col-lg-4 col-md-4 col-sm-4 col-xs-4 account-info account-nooci">
								<label for="name">Secret Key </label>
								<div class="form-group">
									<div class="form-line">
										<input type="text" class="form-control" id="sSK"
											maxlength="100" name="sSK"
											placeholder="Ingrese una sk valida" style="height: 60px;">
										<div class="help-info">Máx. 100 caracteres</div>
									</div>
								</div>
							</div>
							<div class="col-lg-4 col-md-4 col-sm-4 col-xs-4 account-info account-nooci">
								<label for="name">Funcion verificacion encendido</label>
								<div class="form-group">
									<div class="form-line">
										<input type="text" class="form-control" id="functionVerificationOn"
											maxlength="50" name="functionVerificationOn"
											placeholder="Ingrese una funcion valida" style="height: 60px;">
										<div class="help-info">Máx. 50 caracteres</div>
									</div>
								</div>
							</div>
							<div class="col-lg-4 col-md-4 col-sm-4 col-xs-4 account-info account-nooci">
								<label for="name">Funcion verificacion apagado</label>
								<div class="form-group">
									<div class="form-line">
										<input type="text" class="form-control" id="functionVerificationOff"
											maxlength="50" name="functionVerificationOff"
											placeholder="Ingrese una funcion valida" style="height: 60px;">
										<div class="help-info">Máx. 50 caracteres</div>
									</div>
								</div>
							</div>
							<div class="col-lg-4 col-md-4 col-sm-4 col-xs-4 account-info account-nooci">
								<label for="name">Funcion verificacion apagado</label>
								<div class="form-group">
									<div class="form-line">
										<input type="text" class="form-control" id="functionVerificationOff"
											maxlength="50" name="functionVerificationOff"
											placeholder="Ingrese una funcion valida" style="height: 60px;">
										<div class="help-info">Máx. 50 caracteres</div>
									</div>
								</div>
							</div>
							<div class="col-lg-4 col-md-4 col-sm-4 col-xs-4 account-info account-nooci">
								<label for="name">Funcion verificacion apagado</label>
								<div class="form-group">
									<div class="form-line">
										<input type="text" class="form-control" id="functionVerificationOff"
											maxlength="50" name="functionVerificationOff"
											placeholder="Ingrese una funcion valida" style="height: 60px;">
										<div class="help-info">Máx. 50 caracteres</div>
									</div>
								</div>
							</div>
							<div class="col-lg-4 col-md-4 col-sm-4 col-xs-4 account-oci">
								<label for="name">OCI ID</label>
								<div class="form-group">
									<div class="form-line">
										<input type="text" class="form-control" id="ociId"
											maxlength="100" name="ociId"
											placeholder="Ingrese una id valido" style="height: 60px;">
										<div class="help-info">Máx. 100 caracteres</div>
									</div>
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
