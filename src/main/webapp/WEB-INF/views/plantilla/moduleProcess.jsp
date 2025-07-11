<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
	pageEncoding="ISO-8859-1"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ page import="com.soin.sgrm.model.ButtonCommand"%>

<div class="row clearfix activeSection">
	<div class="col-sm-12">
		<h5 class="titulares">Seccion Modulos</h5>
	</div>

		<div class="col-lg-12 col-md-12 col-sm-12 col-xs-12">
			
				<div class="col-lg-3 col-md-4 col-sm-12 col-xs-12">
					<label>Modulos</label>
					<div class="form-group m-b-0">
						<select id="sIdModule" name="sIdModule"
							class="form-control show-tick selectpicker"
							data-live-search="true" data-dropup-auto="false"  data-container="body">
							<option value="">-- Seleccione una opci&oacute;n --</option>
							<c:forEach items="${modules}" var="module">
								<option value="${module.id }">${module.name }</option>
							</c:forEach>
							</select>
							
					</div>

				</div>
				<div class="col-lg-3 col-md-4 col-sm-12 col-xs-12">
					<label>Procesos</label>
					<div class="form-group m-b-0">
						<select id="sIdProcess" name="sIdProcess" disabled
							class="form-control show-tick selectpicker"
							data-live-search="true" data-dropup-auto="false"  data-container="body">
							<option value="">-- Seleccione una opci&oacute;n --</option>
							
						</select>
					</div>

				</div>
				<div class="alig_btn" style="margin-top: 10px;">
			
				<button type="button" class="btn btn-primary setIcon"
					onclick="addModule()">
					<span>AGREGAR</span><span><i class="material-icons m-t--2 ">add</i></span>
				</button>
				<button type="button" class="btn btn-danger setIcon"
					onclick="deleteAllModule()">
					<span>ELIMINAR TODOS</span><span><i class="material-icons m-t--2 ">remove</i></span>
				</button>
			</div>
			<div class="col-lg-12 col-md-12 col-sm-12 col-xs-12">
						<div class="table-responsive m-b-20" style="overflow-x: auto;">
							<table class="table table-bordered table-striped table-hover"
								id="dtModules" style="width: 100%;"><thead>
												<tr>
													<th></th>
													<th>M&oacute;dulo</th>
													<th>Proceso</th>
													<th>Acciones</th>
												</tr>
											</thead>

										</table>
									</div>
								</div>
							</div>
						</div>
		
