<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
	pageEncoding="ISO-8859-1"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<div class="modal fade" id="optionModal" tabindex="-1" role="dialog">
	<div class="modal-dialog" role="document">
		<div class="modal-content">
			<div class="modal-header">
				<h4 class="modal-title" id="largeModalLabel">Agregar Opciones</h4>
			</div>
			<div class="modal-body">
				<div class="row clearfix">
					<form id="optionModalForm" action="">
						<input type="hidden" name="${_csrf.parameterName}"
							value="${_csrf.token}" /> <input type="hidden" id="id" value="" />

						<div class="col-lg-12 col-md-12 col-sm-12 col-xs-12 m-t-10 m-b-10">
							<label for="description">Descripci&oacute;n</label> 
							<div class="form-group">
								<div class="form-line">
									<input type="text" class="form-control" id="descriptionOption"
										name="descriptionOption" placeholder="Ingrese una descripci&oacute;n"
										style="height: 60px;">
								</div>
								<label id="description_error" class="error fieldError"
									for="description" style="visibility: hidden">Campo
									Requerido.</label>
							</div>
						</div>
					</form>
				</div>
			</div>
			<div class="modal-footer">
				<button type="button" class="btn btn-default waves-effect"
					onclick="closeOption()">CANCELAR</button>
				<button id="saveOption" type="button"
					class="btn btn-primary waves-effect" onclick="saveOption()">GUARDAR</button>
				<button id="updateOption" type="button"
					class="btn btn-primary waves-effect" onclick="updateOption()">ACTUALIZAR</button>
			</div>
		</div>
	</div>
</div>
