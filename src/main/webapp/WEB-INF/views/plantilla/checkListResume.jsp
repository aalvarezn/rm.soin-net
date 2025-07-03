<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
	pageEncoding="ISO-8859-1"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<%@ page import="com.soin.sgrm.model.ButtonCommand"%>

<!-- Calcular número de opciones para aplicar clase CSS dinámica -->
<c:set var="numOpciones" value="${fn:length(options)}" />
<c:set var="claseTabla" value="tabla-formulario-readonly" />
<c:choose>
    <c:when test="${numOpciones <= 2}">
        <c:set var="claseTabla" value="tabla-formulario-readonly tabla-compacta" />
    </c:when>
    <c:when test="${numOpciones <= 4}">
        <c:set var="claseTabla" value="tabla-formulario-readonly tabla-mediana" />
    </c:when>
    <c:otherwise>
        <c:set var="claseTabla" value="tabla-formulario-readonly tabla-completa" />
    </c:otherwise>
</c:choose>

<div class="row clearfix">
    <div class="col-sm-12">
        <h5 class="titulares">Cuestionario - Vista de Solo Lectura</h5>
    </div>

    <!-- Verificar si hay opciones disponibles -->
    <c:choose>
        <c:when test="${empty options}">
            <!-- Mensaje cuando no hay opciones -->
            <div class="col-lg-6 col-md-6 col-sm-12 col-xs-12">
                <div class="alert alert-info" role="alert">
                    <i class="material-icons">info</i>
                    No hay opciones disponibles para mostrar
                </div>
            </div>
        </c:when>
        <c:otherwise>
            <!-- Formulario tipo tabla - Solo lectura ocupando media columna -->
            <div class="col-lg-6 col-md-6 col-sm-12 col-xs-12">
                <div class="${claseTabla}" data-num-opciones="${numOpciones}">
                    <!-- Encabezados de las opciones -->
                    <div class="tabla-header-readonly">
                        <div class="pregunta-header-readonly">Preguntas</div>
                        <c:forEach var="option" items="${options}">
                            <div class="opcion-header-readonly">${option.descriptionOption}</div>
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
                        
                        <div class="tabla-row-readonly ${tieneRespuesta ? 'pregunta-respondida-readonly' : 'pregunta-sin-respuesta-readonly'}" data-pregunta-id="${checkList.id}">
                            <!-- Texto de la pregunta -->
                            <div class="pregunta-cell-readonly">
                                <label class="pregunta-texto-readonly">${checkList.descQuestion}</label>
                            </div>
                            
                            <!-- Opciones como indicadores visuales -->
                            <c:forEach var="option" items="${options}">
                                <div class="opcion-cell-readonly">
                                    <!-- Verificar si esta combinación pregunta-opción está seleccionada -->
                                    <c:set var="isSelected" value="false" />
                                    <c:forEach var="checkListAnswer" items="${checksListAnswer}">
                                        <c:if test="${checkListAnswer.checkList.id == checkList.id && checkListAnswer.option.id == option.id}">
                                            <c:set var="isSelected" value="true" />
                                        </c:if>
                                    </c:forEach>
                                    
                                    <!-- Indicador visual en lugar de radio button -->
                                    <div class="radio-indicator ${isSelected ? 'selected' : 'unselected'}" 
                                         data-pregunta-id="${checkList.id}"
                                         data-opcion-id="${option.id}">
                                        <c:if test="${isSelected}">
                                            <i class="material-icons">radio_button_checked</i>
                                        </c:if>
                                        <c:if test="${!isSelected}">
                                            <i class="material-icons">radio_button_unchecked</i>
                                        </c:if>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </c:forEach>
                </div>
        
            </div>
            
            <!-- Columna vacía para mantener el layout -->
            <div class="col-lg-6 col-md-6 col-sm-12 col-xs-12">
                <!-- Aquí puedes agregar otro contenido si es necesario -->
            </div>
        </c:otherwise>
    </c:choose>
</div>

<!-- CSS optimizado para media columna -->
<style>
/* Estilos base optimizados para media columna */
.tabla-formulario-readonly {
    border: 1px solid #ddd;
    border-radius: 5px;
    overflow: hidden;
    background-color: #f8f9fa;
    box-shadow: 0 2px 4px rgba(0,0,0,0.1);
    opacity: 0.9;
    width: 100%; /* Ocupa todo el ancho de la columna */
    margin: 0;
}

/* Tamaños adaptativos basados en número de opciones */
.tabla-compacta {
    max-width: 600px; /* Para 1-2 opciones */
}

.tabla-mediana {
    max-width: 800px; /* Para 3-4 opciones */
}

.tabla-completa {
    max-width: 100%; /* Para 5+ opciones */
}
.tabla-header-readonly {
    display: flex;
    background-color: #e9ecef;
    border-bottom: 2px solid #dee2e6;
    font-weight: bold;
}

.tabla-row-readonly {
    display: flex;
    border-bottom: 1px solid #dee2e6;
    background-color: #ffffff;
}

.tabla-row-readonly:last-child {
    border-bottom: none;
}

.pregunta-header-readonly {
    flex: 2; /* Ajustado para media columna */
    padding: 10px 8px;
    border-right: 1px solid #dee2e6;
    text-align: center;
    color: #6c757d;
    background-color: #f1f3f4;
    font-size: 12px;
    word-wrap: break-word;
    line-height: 1.3;
}

.opcion-header-readonly {
    flex: 1;
    padding: 10px 6px;
    border-right: 1px solid #dee2e6;
    text-align: center;
    color: #6c757d;
    background-color: #f1f3f4;
    font-size: 11px;
    word-wrap: break-word;
    line-height: 1.2;
    min-width: 60px;
}

.opcion-header-readonly:last-child {
    border-right: none;
}

.pregunta-cell-readonly {
    flex: 2; /* Coincide con el header */
    padding: 10px 8px;
    border-right: 1px solid #dee2e6;
    display: flex;
    align-items: center;
    background-color: #fafafa;
}

.opcion-cell-readonly {
    flex: 1;
    padding: 10px 6px;
    border-right: 1px solid #dee2e6;
    display: flex;
    justify-content: center;
    align-items: center;
    background-color: #fafafa;
    min-width: 60px;
}

.opcion-cell-readonly:last-child {
    border-right: none;
}

/* Ajustes específicos para tabla compacta en media columna */
.tabla-compacta .pregunta-header-readonly {
    flex: 1.5;
    padding: 8px 6px;
    font-size: 11px;
}

.tabla-compacta .opcion-header-readonly {
    flex: 1;
    padding: 8px 4px;
    font-size: 10px;
    min-width: 50px;
}

.tabla-compacta .pregunta-cell-readonly {
    flex: 1.5;
    padding: 8px 6px;
}

.tabla-compacta .opcion-cell-readonly {
    flex: 1;
    padding: 8px 4px;
    min-width: 50px;
}

.tabla-compacta .pregunta-texto-readonly {
    font-size: 11px;
}

.tabla-compacta .radio-indicator i {
    font-size: 16px;
}

/* Ajustes específicos para tabla mediana en media columna */
.tabla-mediana .pregunta-header-readonly {
    flex: 1.8;
    font-size: 11px;
}

.tabla-mediana .pregunta-cell-readonly {
    flex: 1.8;
}

.tabla-mediana .opcion-header-readonly,
.tabla-mediana .opcion-cell-readonly {
    min-width: 55px;
    font-size: 10px;
}

.tabla-mediana .pregunta-texto-readonly {
    font-size: 11px;
}

.tabla-mediana .radio-indicator i {
    font-size: 16px;
}

/* Estados de las preguntas */
.pregunta-respondida-readonly .pregunta-cell-readonly {
    background-color: #e8f5e8;
    border-left: 2px solid #28a745;
}

.pregunta-sin-respuesta-readonly .pregunta-cell-readonly {
    background-color: #f8d7da;
    border-left: 2px solid #dc3545;
}

.pregunta-texto-readonly {
    margin: 0;
    font-size: 12px;
    color: #495057;
    line-height: 1.3;
    font-weight: normal;
    word-wrap: break-word;
    overflow-wrap: break-word;
}

/* Indicadores visuales optimizados */
.radio-indicator {
    display: flex;
    justify-content: center;
    align-items: center;
    cursor: default;
    pointer-events: none;
}

.radio-indicator i {
    font-size: 18px;
    color: #6c757d;
}

.radio-indicator.selected i {
    color: #007bff;
}

.radio-indicator.unselected i {
    color: #ced4da;
}

/* Alert */
.alert-info {
    color: #0c5460;
    background-color: #d1ecf1;
    border-color: #bee5eb;
}

.alert {
    padding: 12px;
    margin-bottom: 15px;
    border: 1px solid transparent;
    border-radius: 4px;
    display: flex;
    align-items: center;
    font-size: 13px;
}

.alert i {
    margin-right: 8px;
    font-size: 16px;
}

/* Deshabilitado general */
.tabla-formulario-readonly * {
    user-select: none;
    -webkit-user-select: none;
    -moz-user-select: none;
    -ms-user-select: none;
}

/* Responsive para media columna */
@media (max-width: 992px) {
    /* En tablets, ocupa toda la columna */
    .col-lg-6.col-md-6 {
        width: 100%;
    }
}

@media (max-width: 768px) {
    /* En móviles, cambiar a layout vertical */
    .tabla-header-readonly, .tabla-row-readonly {
        flex-direction: column;
    }
    
    .pregunta-header-readonly, .opcion-header-readonly, 
    .pregunta-cell-readonly, .opcion-cell-readonly {
        flex: none;
        border-right: none;
        border-bottom: 1px solid #dee2e6;
        min-width: auto;
    }
    
    .pregunta-header-readonly, .pregunta-cell-readonly {
        padding: 12px;
    }
    
    .opcion-header-readonly, .opcion-cell-readonly {
        padding: 10px;
        justify-content: flex-start;
        padding-left: 25px;
    }
    
    .radio-indicator {
        justify-content: flex-start;
    }
    
    .pregunta-texto-readonly {
        font-size: 13px;
    }
}

/* Información adicional */
.text-muted {
    color: #6c757d !important;
    font-size: 11px;
    margin-top: 8px;
    text-align: center;
    display: block;
}
</style>