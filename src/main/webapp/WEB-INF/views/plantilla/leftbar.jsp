<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
	pageEncoding="ISO-8859-1"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<aside id="leftsidebar" class="sidebar">
	<!-- User Info -->
	<div class="user-info">
		<div class="image">
			<a href="<c:url value='/'/> "> <img
				src="<c:url value='/static/images/logo_interno.svg'/>" width="150"
				height="40" alt="User" />
			</a>
		</div>

	</div>
	<!-- #User Info -->
	<!-- Menu -->
	<div id="menuListItems" class="menu">
		<ul class="list">
			<c:forEach items="${userInfo.authorities}" var="authority">
				<c:if test="${authority.name == 'Admin'}">
					<li><a id="adminItem" href="<c:url value='/admin/'/> "> <span>Administraci&oacute;n</span>
					</a></li>
				</c:if>
			</c:forEach>
			<c:set var="releaseAccess" value="false"></c:set>
			<c:forEach items="${userInfo.authorities}" var="authority">
				<c:if test="${authority.name == 'Release Manager'}">
					<li><a id="managemetReleaseItem"
						href="<c:url value='/management/release/'/> "> <span>Gesti&oacute;n
								Release</span>
					</a></li>
					<li><a id="managerRFCItem"
						href="<c:url value='/management/rfc/'/> "> <span>Gesti&oacute;n
								RFC</span>
					</a></li>
					<li><a id="managerRequestItem"
						href="<c:url value='/management/request/'/> "> <span>Gesti&oacute;n
								Solicitudes</span>
					</a></li>
					<li><a id="managerBaseSessionItem"
						href="<c:url value='/management/baseSession/'/> "> <span>Gesti&oacute;n
								de Sesiones</span>
					</a></li>
					<li class=""><a id="managerButtonItem"
						href="javascript:void(0);" class="menu-toggle"> <span>Gesti&oacute;n
								Botones</span>
					</a>
						<ul class="ml-menu">
							<li><a href="<c:url value='/management/buttonStatus/'/>">Estado
									botones</a></li>
							<li><a href="<c:url value='/management/buttonFunction/'/>">Funciones
									botones</a></li>
							<li><a href="<c:url value='/management/buttonInfra/'/>">Botones</a></li>
						</ul></li>
					<li class=""><a id="errorItem" href="javascript:void(0);"
						class="menu-toggle"> <span>Gesti&oacute;n Salidas</span>
					</a>
						<ul class="ml-menu">
							<li><a href="<c:url value='/management/error/release'/>">Releases</a></li>
							<li><a href="<c:url value='/management/error/rfc'/>">RFC</a></li>
							<li><a href="<c:url value='/management/error/request'/>">Solicitudes</a></li>
						</ul></li>
					<li class=""><a id="managemetWorkFlowItem"
						href="javascript:void(0);" class="menu-toggle"> <span>Gesti&oacute;n
								Tr&aacute;mites</span>
					</a>
						<ul class="ml-menu">
							<li><a href="<c:url value='/management/wf/release/'/>">Releases</a></li>
							<li><a href="<c:url value='/management/wf/rfc/'/>">RFC</a></li>
						</ul></li>
				</c:if>
				<c:if
					test="${authority.name == 'Gestores' or authority.name == 'Desarrolladores'}">
					<c:set var="releaseAccess" value="true"></c:set>
				</c:if>
				<c:if
					test="${authority.name == 'Gestores' or authority.name == 'Lider Tecnico' or authority.name=='Tramites'}">
					<c:set var="tramiteAccess" value="true"></c:set>
				</c:if>
				<c:if test="${authority.name == 'Gestores'}">
					<c:set var="managerAccess" value="true"></c:set>
				</c:if>
				<c:if test="${authority.name == 'QA_OPERATIVO'}">
					<c:set var="qaAccess" value="true"></c:set>
				</c:if>
				<c:if test="${authority.name == 'QA_ADMIN'}">
					<c:set var="qaAdmin" value="true"></c:set>
				</c:if>
				<c:if test="${authority.name == 'Gestor Solicitudes'}">
					<c:set var="managerRequestAccess" value="true"></c:set>
				</c:if>
				<c:if test="${authority.name == 'Incidencias'}">
					<c:set var="incidenceAccess" value="true"></c:set>
				</c:if>
				<c:if test="${authority.name == 'Gestor Incidencias'}">
					<c:set var="managerIncidenceAccess" value="true"></c:set>
				</c:if>
				<c:if test="${authority.name == 'Infra'}">
					<c:set var="infraAccess" value="true"></c:set>
				</c:if>
				<c:if
					test="${authority.name == 'Gestor Basecono'or authority.name == 'Release Manager'}">
					<c:set var="managerKnowledgeAccess" value="true"></c:set>
				</c:if>
				<c:if test="${authority.name == 'Gestor infra'}">
					<c:set var="managerInfraAccess" value="true"></c:set>
				</c:if>
				<c:if test="${authority.name == 'Admin infra'}">
					<c:set var="managerInfraAdminAccess" value="true"></c:set>
				</c:if>

				<c:if test="${authority.name == 'Conexiones ssh'}">
					<c:set var="connectionSSH" value="true"></c:set>
				</c:if>
			</c:forEach>
			<c:if test="${managerKnowledgeAccess}">
				<!---- 	#Seccion de incidencias ---->
				<li class=""><a id="knowledgeManagementItem"
					href="javascript:void(0);" class="menu-toggle"> <span>Gesti&oacute;n
							base conocimientos</span>
				</a>
					<ul class="ml-menu">
						<li><a id="incidenceManagementItem"
							href="<c:url value='/statusKnowledge/'/> "> Estados base
								conocimiento </a></li>
						<li><a href="<c:url value='/component/'/>">Componentes
								base conocimiento</a></li>
						<li><a href="<c:url value='/baseKnowledge/'/>">Base
								conocimiento</a></li>
					</ul></li>

			</c:if>
			<c:if test="${managerInfraAccess}">
				<!---- 	#Seccion de incidencias ---->
				<li class=""><a id="infraCatalogsItem"
					href="javascript:void(0);" class="menu-toggle"> <span>Gesti&oacute;n
							inventarios Infra</span>
				</a>
					<ul class="ml-menu">
						<c:if test="${managerInfraAdminAccess}">
							<li><a href="<c:url value='/managementInfra/typeActive/'/> ">
									Catalogo de tipos de activos </a></li>
							<li><a
								href="<c:url value='/managementInfra/statusActive/'/> ">
									Catalogo de estado de activos </a></li>
							<li><a href="<c:url value='/managementInfra/typeUsers/'/>">Catalogo
									Tipo de usuarios</a></li>
							<li><a href="<c:url value='/managementInfra/statusUser/'/>">Catalogo
									Estado Usuarios</a></li>
							<li><a href="<c:url value='/managementInfra/period/'/>">Catalogo
									periodos</a></li>
							<li><a href="<c:url value='/managementInfra/typeLicense/'/>">Catalogo
									Tipo Licencia</a></li>
							<li><a
								href="<c:url value='/managementInfra/statusLicense/'/>">Catalogo
									estado licencia</a></li>
						</c:if>
						<li><a href="<c:url value='/baseKnowledge/'/>">Inventario
								maquinas</a></li>
						<li><a href="<c:url value='/baseKnowledge/'/>">Inventario
								Usuarios</a></li>
						<li><a href="<c:url value='/baseKnowledge/'/>">Inventario
								de licencias</a></li>
					</ul></li>

			</c:if>

			<c:if test="${managerIncidenceAccess}">
				<!---- 	#Seccion de incidencias ---->
				<li class=""><a id="incidenceManagementItem"
					href="javascript:void(0);" class="menu-toggle"> <span>Gesti&oacute;n
							Tickets</span>
				</a>
					<ul class="ml-menu">
						<li><a href="<c:url value='/incidenceManagement/'/>">
								Tickets</a></li>
						<li><a href="<c:url value='/systemPriority/'/>">Prioridad
								Ticket</a></li>
						<li><a href="<c:url value='/systemTypeIn/'/>">Tipo Ticket</a></li>
						<li><a href="<c:url value='/systemStatusIn/'/>">Estado
								Ticket</a></li>
					</ul></li>

			</c:if>
			<c:if test="${qaAccess or qaAdmin}">
				<!---- 	#Seccion de incidencias ---->
				<li class=""><a id="releasesQAItem"
					href="javascript:void(0);" class="menu-toggle"> <span>Gesti&oacute;n QA</span>
				</a>
					<ul class="ml-menu">
						<li><a href="<c:url value='/release/qa'/>">
								QA Release</a></li>
								<li><a href="<c:url value='/new_qa/'/>">
								QA NEW</a></li>
								<c:if test="${qaAdmin}">
						<li><a href="<c:url value='/manager/wf/tpoQa/'/>">Requerimientos</a></li>
						</c:if>
	
					</ul></li>

			</c:if>
	
			<c:if test="${releaseAccess}">
				<li><a id="releasesItem" href="<c:url value='/release/'/> ">
						<span>Mis Releases</span>
				</a></li>
				<!---- 	#Seccion de reportes ---->
				<li class=""><a id="reportItem" href="javascript:void(0);"
					class="menu-toggle"> <span>Reportes</span>
				</a>
					<ul class="ml-menu">
						<li><a href="<c:url value='/report/releases/'/>">Releases</a></li>
						<li><a href="<c:url value='/report/rfc/'/>">RFC</a></li>
						<li><a href="<c:url value='/report/request/'/>">Solicitudes</a></li>
					</ul></li>

			</c:if>


			<c:if test="${tramiteAccess}">
				<li>
				<li><a id="RFCItem" href="<c:url value='/rfc/'/> "> <span>
							RFC</span>
				</a></li>
				<!---- 	#Seccion de tramites ---->
				<li class=""><a id="managerWorkFlowItem"
					href="javascript:void(0);" class="menu-toggle"> <span>Mis
							Tr&aacute;mites</span>
				</a>
					<ul class="ml-menu">
						<li><a href="<c:url value='/manager/wf/release/'/>">Releases</a></li>
						<li><a href="<c:url value='/manager/wf/rfc/'/>">RFC</a></li>
						<li><a href="<c:url value='/manager/wf/tpo/'/>">TPOs</a></li>

					</ul></li>

			</c:if>
			<c:if test="${managerAccess}">
				<li><a id="requestItem" href="<c:url value='/request/'/> ">
						<span>Mis Solicitudes</span>
				</a></li>
			</c:if>
			<c:if test="${incidenceAccess}">
				<li><a id="incidenceItem" href="<c:url value='/incidence/'/> ">
						<span>Mis tickets</span>
				</a></li>
			</c:if>
			<c:if test="${infraAccess}">
				<li><a id="buttonInfraItem"
					href="<c:url value='/buttonInfra/'/> "> <span>Mis
							botones</span>
				</a></li>
			</c:if>
			<c:if test="${connectionSSH}">
				<li><a id="buttonSessionItem"
					href="<c:url value='/buttonSession/'/> "> <span>Mis
							Sesiones</span>
				</a></li>
			</c:if>
			<li><a id="profileItem" href="<c:url value='/profile/'/> ">
					<span>Perfil de usuario</span>
			</a></li>

		</ul>
	</div>
	<!-- #Menu -->

</aside>