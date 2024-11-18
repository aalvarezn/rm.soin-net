<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
	pageEncoding="ISO-8859-1"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<div class="modal fade" id="buttonsInfraModal" tabindex="-1" role="dialog">
	<div class="modal-dialog modal-sm" role="document">
		<div class="modal-content">
			<div class="modal-header">
				<h4 class="modal-title text-center" id="largeModalLabel">Accionar Botones</h4>
			</div>
			<div class="modal-body"
				style="margin-left: 20px; margin-right: 20px;">
				<form id="buttonsInfraModalForm" action="">
					<div class="row clearfix">
						<input type="hidden" name="${_csrf.parameterName}"
							value="${_csrf.token}" /> <input type="hidden" id="idButton" value="" />
							<input type="hidden" id="sId" value="" />
					</div>
					<div class="row clearfix  text-center">
						<div class="row m-t-20">
							<div id="dynamicButtonsContainer" class="col-lg-12 col-md-12 col-sm-12 col-xs-12"></div>
						</div>
					</div>

					

				</form>
			</div>
			<div class="modal-footer">
				<button type="button" class="btn btn-default waves-effect"
					onclick="closebuttons()">CANCELAR</button>
			</div>
		</div>
	</div>
</div>
