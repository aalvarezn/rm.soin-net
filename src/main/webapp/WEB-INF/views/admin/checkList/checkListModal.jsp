<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
	pageEncoding="ISO-8859-1"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>

<div class="modal fade" id="checkListModal" tabindex="-1" role="dialog"
	aria-labelledby="largeModalLabel" aria-hidden="true">
	<div class="modal-dialog modal-lg" role="document">
		<div class="modal-content">
			<div
				class="modal-header d-flex justify-content-between align-items-center">
				<h4 class="modal-title mb-0" id="largeModalLabel">Agregar
					CheckList</h4>
			</div>

			<div class="modal-body">
				<form id="checkListModalForm">
					<input type="hidden" name="${_csrf.parameterName}"
						value="${_csrf.token}" /> <input type="hidden" id="id" name="id" />
					<div class="form-group">
						<label for="idType">Tipo de Verificaci&oacute;n</label>
						<div class="form-line">
							<select class="form-control" id="idType" name="idType">
								<option value="">Seleccione una opci&oacute;n</option>
								<c:forEach var="type" items="${typeVerifications}">
									<option value="${type.id}">${type.name}</option>
								</c:forEach>
							</select>
						</div>
					</div>

					<div class="form-group">
						<label for="descQuestion">Descripci&oacute;n de la
							pregunta</label>
						<div class="form-line">
							<input type="text" class="form-control" id="descQuestion"
								name="descQuestion" placeholder="Ingrese una descripción"
								maxlength="255" />
						</div>
					</div>
				</form>
			</div>

			<div class="modal-footer">
				<button type="button" class="btn btn-default waves-effect"
					onclick="closecheckList()">Cancelar</button>
				<button id="savecheckList" type="button"
					class="btn btn-primary waves-effect" onclick="savecheckList()">Guardar</button>
				<button id="updatecheckList" type="button"
					class="btn btn-primary waves-effect" onclick="updatecheckList()">Actualizar</button>
			</div>
		</div>
	</div>
</div>
