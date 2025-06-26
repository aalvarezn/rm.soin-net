<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
	pageEncoding="ISO-8859-1"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>

<div class="modal fade" id="checkListModal" tabindex="-1" role="dialog">
	<div class="modal-dialog" role="document">
		<div class="modal-content">
			<div class="modal-header">
				<h4 class="modal-title" id="largeModalLabel">Agregar CheckList</h4>
			</div>
			<div class="modal-body">
				<form id="checkListModalForm" action="">
					<div class="row clearfix">
						<input type="hidden" name="${_csrf.parameterName}"
							value="${_csrf.token}" /> <input type="hidden" id="id" name="id" />
					</div>
					<div class="row clearfix">
						<div class="col-lg-12 col-md-12 col-sm-12 col-xs-12">
							<label for="idType">Tipo de Verificaci&oacute;n</label>
							<div class="form-group m-t-12">
								<select id="idType" name="idType"
									class="form-control show-tick selectpicker"
									data-live-search="true">
									<option value="">-- Seleccione una opci&oacute;n --</option>
									<c:forEach var="type" items="${typeVerifications}">
										<option value="${type.id}">${type.name}</option>
									</c:forEach>
								</select>
							</div>
						</div>
						<div class="col-lg-12 col-md-12 col-sm-12 col-xs-12">
							<label for="descQuestion">Descripci&oacute;n de la
								pregunta</label>
							<div class="form-group m-t-12">
								<div class="form-line">
									<input type="text" class="form-control" id="descQuestion"
										name="descQuestion" placeholder="Ingrese una descripción"
										maxlength="255" style="height: 60px;">
									<div class="help-info">Máx. 255 caracteres</div>
								</div>
							</div>
						</div>
					</div>
				</form>
			</div>


			<div class="modal-footer">
				<button type="button" class="btn btn-default waves-effect"
					onclick="closecheckList()">CANCELAR</button>
				<button id="savecheckList" type="button"
					class="btn btn-primary waves-effect" onclick="savecheckList()">GUARDAR</button>
				<button id="updatecheckList" type="button"
					class="btn btn-primary waves-effect" onclick="updatecheckList()">ACTUALIZAR</button>
			</div>
		</div>
	</div>
</div>
