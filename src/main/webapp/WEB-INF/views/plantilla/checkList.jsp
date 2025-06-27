<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
	pageEncoding="ISO-8859-1"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ page import="com.soin.sgrm.model.ButtonCommand"%>

<div class="row clearfix">
    <div class="col-sm-12">
        <h5 class="titulares">Cuestionario</h5>
    </div>

    <!-- Verificar si hay opciones disponibles -->
    <c:choose>
        <c:when test="${empty options}">
            <!-- Mensaje cuando no hay opciones -->
            <div class="col-lg-12 col-md-12 col-sm-12 col-xs-12">
                <div class="alert alert-warning" role="alert">
                    <i class="material-icons">warning</i>
                    No hay opciones válidas para el formulario
                </div>
            </div>
        </c:when>
        <c:otherwise>
            <!-- Contar opciones manualmente -->
            <c:set var="numOpciones" value="0" />
            <c:forEach var="option" items="${options}">
                <c:set var="numOpciones" value="${numOpciones + 1}" />
            </c:forEach>
            
            <!-- Formulario tipo tabla con tamaño adaptativo -->
            <c:choose>
                <c:when test="${numOpciones <= 2}">
                    <div class="col-lg-6 col-md-8 col-sm-12 col-xs-12">
                        <form id="formularioDinamico">
                            <div class="tabla-formulario tabla-compacta">
                </c:when>
                <c:when test="${numOpciones <= 4}">
                    <div class="col-lg-8 col-md-10 col-sm-12 col-xs-12">
                        <form id="formularioDinamico">
                            <div class="tabla-formulario tabla-mediana">
                </c:when>
                <c:otherwise>
                    <div class="col-lg-12 col-md-12 col-sm-12 col-xs-12">
                        <form id="formularioDinamico">
                            <div class="tabla-formulario tabla-completa">
                </c:otherwise>
            </c:choose>
            
                        <!-- Encabezados de las opciones -->
                        <div class="tabla-header">
                            <div class="pregunta-header">Preguntas</div>
                            <c:forEach var="option" items="${options}">
                                <div class="opcion-header">${option.descriptionOption}</div>
                            </c:forEach>
                        </div>
                        
                        <!-- Filas de preguntas -->
                        <c:forEach var="checkList" items="${checksList}" varStatus="statusPregunta">
                            <!-- Verificar si esta pregunta tiene alguna respuesta -->
                            <c:set var="tieneRespuesta" value="false" />
                            <c:forEach var="checkListAnswer" items="${checksListAnswer}">
                                <c:if test="${checkListAnswer.checkList.id == checkList.id}">
                                    <c:set var="tieneRespuesta" value="true" />
                                </c:if>
                            </c:forEach>
                            
                            <div class="tabla-row ${tieneRespuesta ? 'pregunta-respondida' : 'pregunta-sin-respuesta'}" data-pregunta-id="${checkList.id}">
                                <!-- Texto de la pregunta -->
                                <div class="pregunta-cell">
                                    <label class="pregunta-texto">${checkList.descQuestion}</label>
                                </div>
                                
                                <!-- Opciones como radio buttons nativos -->
                                <c:forEach var="option" items="${options}">
                                    <div class="opcion-cell">
                                        <!-- Verificar si esta combinación pregunta-opción está seleccionada -->
                                        <c:set var="isChecked" value="false" />
                                        <c:forEach var="checkListAnswer" items="${checksListAnswer}">
                                            <c:if test="${checkListAnswer.checkList.id == checkList.id && checkListAnswer.option.id == option.id}">
                                                <c:set var="isChecked" value="true" />
                                            </c:if>
                                        </c:forEach>
                                        
                                        <input type="radio" 
                                               id="radio_${checkList.id}_${option.id}" 
                                               name="pregunta_${checkList.id}" 
                                               value="${option.id}"
                                               data-pregunta-id="${checkList.id}"
                                               data-opcion-id="${option.id}"
                                               <c:if test="${isChecked}">checked</c:if>
                                               onchange="actualizarSeleccion(this)" />
                                        <label for="radio_${checkList.id}_${option.id}" class="radio-label-native"></label>
                                    </div>
                                </c:forEach>
                            </div>
                        </c:forEach>
                    </div>
                </form>
                <label id="haveCheckList_error" class="error fieldError" for="name"
					style="visibility: hidden;">Campo Requerido.</label>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<!-- CSS con tamaños adaptativos -->
<style>
/* Estilos para labels de error */
.error {
    color: #dc3545 !important;
    font-size: 12px;
    font-weight: normal;
    margin-top: 5px;
    display: block;
}

.fieldError {
    color: #dc3545 !important;
    font-size: 12px;
    font-weight: normal;
    margin-top: 5px;
    display: block;
}

.error.fieldError {
    color: #dc3545 !important;
    font-size: 12px;
    font-weight: normal;
    margin-top: 5px;
    display: block;
}

/* Estilos base de la tabla */
.tabla-formulario {
    border: 1px solid #ddd;
    border-radius: 5px;
    overflow: hidden;
    background-color: white;
    box-shadow: 0 2px 4px rgba(0,0,0,0.1);
    width: 100%;
    margin: 0 auto;
}

.tabla-header {
    display: flex;
    background-color: #f8f9fa;
    border-bottom: 2px solid #dee2e6;
    font-weight: bold;
}

.tabla-row {
    display: flex;
    border-bottom: 1px solid #dee2e6;
    transition: background-color 0.2s ease;
}

.tabla-row:hover {
    background-color: #f8f9fa;
}

.tabla-row:last-child {
    border-bottom: none;
}

.pregunta-header {
    flex: 2;
    padding: 15px;
    border-right: 1px solid #dee2e6;
    text-align: center;
    color: #495057;
}

.opcion-header {
    flex: 1;
    padding: 15px;
    border-right: 1px solid #dee2e6;
    text-align: center;
    color: #495057;
    min-width: 100px;
    word-wrap: break-word;
}

.opcion-header:last-child {
    border-right: none;
}

.pregunta-cell {
    flex: 2;
    padding: 15px;
    border-right: 1px solid #dee2e6;
    display: flex;
    align-items: center;
}

.opcion-cell {
    flex: 1;
    padding: 15px;
    border-right: 1px solid #dee2e6;
    display: flex;
    justify-content: center;
    align-items: center;
    min-width: 100px;
    position: relative;
}

.opcion-cell:last-child {
    border-right: none;
}

/* Ajustes específicos para tabla compacta (1-2 opciones) */
.tabla-compacta .pregunta-header {
    flex: 1.5;
    padding: 12px 10px;
    font-size: 13px;
}

.tabla-compacta .opcion-header {
    flex: 1;
    padding: 12px 8px;
    font-size: 12px;
    min-width: 80px;
}

.tabla-compacta .pregunta-cell {
    flex: 1.5;
    padding: 12px 10px;
}

.tabla-compacta .opcion-cell {
    flex: 1;
    padding: 12px 8px;
    min-width: 80px;
}

.tabla-compacta .pregunta-texto {
    font-size: 13px;
}

.tabla-compacta .opcion-cell input[type="radio"] {
    transform: scale(1.2);
}

/* Ajustes específicos para tabla mediana (3-4 opciones) */
.tabla-mediana .pregunta-header {
    flex: 1.8;
    padding: 13px;
    font-size: 13px;
}

.tabla-mediana .opcion-header {
    flex: 1;
    padding: 13px 10px;
    font-size: 12px;
    min-width: 85px;
}

.tabla-mediana .pregunta-cell {
    flex: 1.8;
    padding: 13px;
}

.tabla-mediana .opcion-cell {
    flex: 1;
    padding: 13px 10px;
    min-width: 85px;
}

.tabla-mediana .pregunta-texto {
    font-size: 13px;
}

.tabla-mediana .opcion-cell input[type="radio"] {
    transform: scale(1.2);
}

/* Estados de las preguntas */
.pregunta-respondida .pregunta-cell {
    background-color: #e8f5e8;
}

.pregunta-sin-respuesta .pregunta-cell {
    background-color: #f8d7da;
}

.pregunta-texto {
    margin: 0;
    font-size: 14px;
    color: #333;
    line-height: 1.4;
    word-wrap: break-word;
    overflow-wrap: break-word;
}

/* Radio buttons nativos */
.opcion-cell input[type="radio"] {
    margin: 0;
    padding: 0;
    transform: scale(1.3);
    position: relative;
    top: 0;
    left: 0;
    outline: none;
    vertical-align: middle;
    appearance: auto;
    -webkit-appearance: radio;
    -moz-appearance: radio;
}

.opcion-cell input[type="radio"]:not(:checked) {
    transform: scale(1.3);
    margin: 0;
    padding: 0;
    background-color: transparent;
    border: none;
}

.opcion-cell input[type="radio"]:checked {
    transform: scale(1.3);
    margin: 0;
    padding: 0;
}

.opcion-cell input[type="radio"]:focus {
    outline: none;
    box-shadow: none;
}

.opcion-cell input[type="radio"]:active {
    transform: scale(1.3);
}

.opcion-cell input[type="radio"]:hover {
    transform: scale(1.3);
}

.radio-label-native {
    display: none;
}

.alert {
    padding: 15px;
    margin-bottom: 20px;
    border: 1px solid transparent;
    border-radius: 4px;
    display: flex;
    align-items: center;
}

.alert-warning {
    color: #856404;
    background-color: #fff3cd;
    border-color: #ffeaa7;
}

.alert i {
    margin-right: 10px;
}

/* Feedback visual para actualizaciones */
.feedback-success .pregunta-cell {
    background-color: #d4edda !important;
    border-left: 3px solid #28a745;
}

.feedback-error .pregunta-cell {
    background-color: #f8d7da !important;
    border-left: 3px solid #dc3545;
}

/* Responsive */
@media (max-width: 992px) {
    .tabla-compacta, .tabla-mediana {
        width: 100%;
    }
}

@media (max-width: 768px) {
    .tabla-header, .tabla-row {
        flex-direction: column;
    }
    
    .pregunta-header, .opcion-header, 
    .pregunta-cell, .opcion-cell {
        flex: none;
        border-right: none;
        border-bottom: 1px solid #dee2e6;
        min-width: auto;
    }
    
    .pregunta-header, .pregunta-cell {
        padding: 15px;
    }
    
    .opcion-header, .opcion-cell {
        padding: 12px;
        justify-content: flex-start;
        padding-left: 30px;
    }
    
    .pregunta-texto {
        font-size: 14px;
    }
}
</style>