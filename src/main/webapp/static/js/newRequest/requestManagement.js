var $dtRequests;

var $formChangeStatus = $('#changeStatusForm');
var $formChangeUser = $('#changeUserForm');
var $trackingRequestForm = $('#trackingRequestForm');
var switchStatus=true;
$(document).ready(function() {
	$('input[name="daterange"]').daterangepicker({
		"autoUpdateInput": false,
		"opens": 'left',
		"orientation": 'right',
		"locale": {
			"format": "DD/MM/YYYY",
			"separator": " - ",
			"applyLabel": "Aplicar",
			"cancelLabel": "Cancelar",
			"fromLabel": "Desde",
			"toLabel": "Hasta",
			"customRangeLabel": "Custom",
			"daysOfWeek": [
				"Do",
				"Lu",
				"Ma",
				"Mi",
				"Ju",
				"Vi",
				"Sa"
				],
				"monthNames": [
					"Enero",
					"Febrero",
					"Marzo",
					"Abril",
					"Mayo",
					"Junio",
					"Julio",
					"Agosto",
					"Septiembre",
					"Octubre",
					"Noviembre",
					"Deciembre"
					],
					"firstDay": 1
		}
	});
	// Datetimepicker plugin
	$('#dateChange').datetimepicker({
		locale: 'es',
		format: 'DD/MM/YYYY hh:mm a',
		maxDate : new Date()
	});
	
	// Datetimepicker plugin
	$('#requestDateEstimate').datetimepicker({
		locale: 'es',
		format: 'DD/MM/YYYY hh:mm a',
		minDate : new Date()
	});
	$('input[name="daterange"]').attr('value', moment().subtract(7, 'day').format("DD/MM/YYYY")+' - '+ moment().format('DD/MM/YYYY'));
	// initImpactFormValidation
	activeItemMenu("managerRequestItem");
	// dropDownChange();
	// $("#addRFCSection").hide();
	// $fmRFC.find("#sId").selectpicker('val',"");
	dropDownChange();
	initRFCTable();
	showSendEmail();
	 $('.tagInitMail').tagsInput({
		 placeholder: 'Ingrese los correos'
	 });
		$formChangeStatus.find('#statusId').change(function() {
			$formChangeStatus.find('#motive').val($(this).children("option:selected").attr('data-motive'));
		});
	// initRFCFormValidation();
});

$('input[name="daterange"]').on('apply.daterangepicker', function(ev, picker) {
	$('input[name="daterange"]').val(picker.startDate.format('DD/MM/YYYY') + ' - ' + picker.endDate.format('DD/MM/YYYY'));
	$dtRequests.ajax.reload();
});

$('input[name="daterange"]').on('cancel.daterangepicker', function(ev, picker) {
	$('input[name="daterange"]').val('');
	$dtRequests.ajax.reload();
});

$('#tableFilters #typePetitionId').change(function() {
	$dtRequests.ajax.reload();
});

$('#tableFilters #systemId').change(function() {
	$dtRequests.ajax.reload();
});

$('#tableFilters #statusId').change(function() {
	$dtRequests.ajax.reload();
});
function refreshTable(){
	$dtRequests.ajax.reload();
}

	function initRFCTable() {
		$dtRequests = $('#dtRequests').DataTable(
				{
					
					'columnDefs' : [ {
						'visible' : false,
						'targets' : [ 0]
					} ],
					lengthMenu : [ [ 10, 25, 50, -1 ],
						[ '10', '25', '50', 'Mostrar todo' ] ],
						"iDisplayLength" : 10,
						"language" : optionLanguaje,
						"iDisplayStart" : 0,
						"processing" : true,
						"serverSide" : true,
						"sAjaxSource" : getCont() + "management/request/list",
						"fnServerParams" : function(aoData) {
							aoData.push({"name": "dateRange", "value": $('#tableFilters input[name="daterange"]').val()},
									{"name": "typePetitionId", "value": $('#tableFilters #typePetitionId').children("option:selected").val()},
									{"name": "statusId", "value": $('#tableFilters #statusId').children("option:selected").val()},
									{"name": "systemId", "value": $('#tableFilters #systemId').children("option:selected").val()}
							);
						},
						"aoColumns" : [
							{
								"mDataProp" : "id",
							},
							{
							
							"mDataProp" : "numRequest"
						},
						{
							
							"mDataProp" : "systemInfo.name"
						},
						{
							"sClass" : "block-with-text",
							  "mRender": function(data, type, row, meta) {
							    const id = row.id;
							    setTimeout(() => {
							      getDescriptionRequest(id);
							    }, 0);
							    return `<span id="desc-${id}">Cargando...</span>`;
							  }
							}
						,
						{
							"mRender" : function(data, type, row, meta) {
								if(row.typePetition)
									return row.typePetition.code;
								else
									return '';
							},
						}, {
							"mRender" : function(data, type, row, meta) {
								return row.user.fullName;
							},
						}, {
							"mRender" : function(data, type, row, meta) {
								return moment(row.requestDate).format('DD/MM/YYYY h:mm:ss a');
							},
						}, {
							"mRender" : function(data, type, row, meta) {
								if(row.status)
									return row.status.name;
								else
									return '';
							},
						}, {
							"mRender" : function(data, type, row, meta) {
								var options = '<div class="iconLine">';
								if(row.status.name != 'Anulado') {
									options = options
									+ '<a onclick="confirmDeleteRequest('+row.id+')" title="Anular"><i class="material-icons gris" style="font-size: 25px;">highlight_off</i></a>';
								}
							
								options = options
								+ '<a onclick="changeStatusRequest('+row.id+')" title="Cambiar Estado"><i class="material-icons gris" style="font-size: 25px;">offline_pin</i></a>';
								options = options
								+ '<a onclick="openRequestTrackingModal('
								+ row.id
								+ ')" title="Rastreo"><i class="material-icons gris" style="font-size: 25px;">location_on</i> </a>';
	
								options = options
								+ '<a href="'
								+ getCont()
								+ 'request/summaryRequest-'
								+ row.id
								+ '" title="Resumen"><i class="material-icons gris">info</i></a> </div>';
								return options;
							},
						} ],
						ordering : false,
				});
	}


	function getDescriptionRequest(id) {
		  $.ajax({
		    type: "GET",
		    url: getCont() + "/request/getDescription/" + id,
		    timeout: 60000,
		    success: function(response) {
		      
		      let description = response.description || response || "Sin descripción";
		      $('#desc-' + id).text(description).css('font-size', '12px');
		    },
		    error: function(x, t, m) {
		      $('#desc-' + id).text('Error');
		      notifyAjaxError(x, t, m);
		    }
		  });
		}

function openRequestTrackingModal(idRequest) {
	var dtRequests = $('#dtRequests').dataTable();
	var idRow = dtRequests.fnFindCellRowIndexes(idRequest, 0); // idRow
	var rowData = $dtRequests.row(idRow[0]).data();
	$trackingRequestForm.find('#idRequest').val(rowData.id);
	$trackingRequestForm.find('#requestNumber').text(rowData.numRequest);
	
	$.ajax({
		type : "GET",
		url : getCont() + "request/tracking/"+ rowData.id ,
		timeout : 600000,
		data : {},
		success : function(response) {
			tracking=response.obj;
			loadTrackingRequest(tracking);
			$('#trackingRequestModal').modal('show');
		},
		error : function(x, t, m) {
			notifyAjaxError(x, t, m);
		}
	});
}

function loadTrackingRequest(rowData){
	$trackingRequestForm.find('tbody tr').remove();
	if(rowData.tracking.length == 0){
		$trackingRequestForm.find('tbody').append('<tr><td colspan="4" style="text-align: center;">No hay movimientos</td></tr>');
	}
	$.each(rowData.tracking, function(i, value) {
		$trackingRequestForm.find('tbody').append('<tr style="padding: 10px 0px 0px 0px;" > <td><span style="background-color: '+getColorNode(value.status)+';" class="round-step"></span></td>	<td>'+value.status+'</td>	<td>'+moment(value.trackingDate).format('DD/MM/YYYY h:mm:ss a')+'</td>	<td>'+value.operator+'</td> <td>'+(value.motive && value.motive != null && value.motive != 'null' ? value.motive:'' )+'</td>	</tr>');
	});
}

function closeTrackingRequestModal(){
	$trackingRequestForm[0].reset();
	$('#trackingRequestModal').modal('hide');
}
function getColorNode(status){
	switch (status) {
	case 'Produccion':
		return 'rgb(0, 150, 136)';
		break;
	case 'Certificacion':
		return 'rgb(255, 152, 0)';
		break;
	case 'Solicitado':
		return 'rgb(76, 175, 80)';
		break;
	case 'Borrador':
		return 'rgb(31, 145, 243)';
		break;
	case 'Anulado':
		return 'rgb(233, 30, 99)';
	case 'Error':
		return 'rgb(255,0,0)';
		break;
		break;
	default:
		return 'rgb(0, 181, 212)';
	break;
	}
}


function confirmDeleteRequest(element) {
	// $('#deleteReleaseModal').modal('show');
	Swal.fire({
		title: '\u00BFEst\u00e1s seguro que desea anular?',
		text: "Esta acci\u00F3n no se puede reversar.",
		icon: 'question',
		showCancelButton: true,
		customClass: 'swal-wide',
		cancelButtonText: 'Cancelar',
		cancelButtonColor: '#f14747',
		confirmButtonColor: '#3085d6',
		confirmButtonText: 'Aceptar',
	}).then((result) => {
		if(result.value){
			deleteRequest(element);
		}		
	});
}

function deleteRequest(element) {
	blockUI();
	var cont = getCont();
	$.ajax({
		type : "DELETE",
		url : cont + "management/request/" + "deleteRequest /" + element,
		timeout : 60000,
		data : {},
		success : function(response) {
			switch (response.status) {
			case 'success':
				swal("Correcto!", "La solicitud ha sido anulada exitosamente.",
						"success", 2000)
						$dtRequests.ajax.reload();
				break;
			case 'fail':
				swal("Error!", response.exception, "error")
				break;
			case 'exception':
				swal("Error!", response.exception, "warning")
				break;
			default:
				location.reload();
			}
		},
		error : function(x, t, m) {
			notifyAjaxError(x, t, m);
		}
	});
}

function changeStatusRequest(idRequest) {
	var dtRequests = $('#dtRequests').dataTable();
	var idRow = dtRequests.fnFindCellRowIndexes(idRequest, 0); // idRow
	var rowData = $dtRequests.row(idRow[0]).data();
	$formChangeStatus[0].reset();
	let resultado=fusionarCorreos(rowData.typePetition.emailTemplate.cc ? rowData.typePetition.emailTemplate.cc:"",rowData.senders?rowData.senders:"");
	$('.tagInitMail#senders').importTags(resultado ? resultado : "" );
	$formChangeStatus.find('#idRequest').val(idRequest);
	$formChangeStatus.find('#statusRequest').val(rowData.status.name);
	$formChangeStatus.find('#note').val("");
	$formChangeStatus.find('#requestNumRequest').val(rowData.numRequest);
	$formChangeStatus.find('#dateChange').val(moment().format('DD/MM/YYYY hh:mm a'));
	$formChangeStatus.find('#requestDateEstimate').val(moment().format('DD/MM/YYYY hh:mm a'));
	$formChangeStatus.find('.selectpicker').selectpicker('refresh');
	$formChangeStatus.find("#statusId_error").css("visibility", "hidden");
	$formChangeStatus.find(".fieldError").css("visibility", "hidden");
	$formChangeStatus.find('.fieldError').removeClass('activeError');
	$formChangeStatus.find('.form-line').removeClass('error');
	$formChangeStatus.find('.form-line').removeClass('focused');
	$('#divError').attr( "hidden",true);
	$('#divEmail').attr( "hidden",false);
	$('#divEmailNot').attr( "hidden",true);
	$('#divDateEstimate').attr( "hidden",true);
	$('#changeStatusModal').modal('show');
	
}
function fusionarCorreos(cadena1, cadena2) {
    // Dividir las cadenas en arrays
    let correosArray1 = cadena1.split(",");
    let correosArray2 = cadena2.split(",");

    // Combinar ambos arrays
    let combinados = correosArray1.concat(correosArray2);

    // Eliminar duplicados usando un Set
    let sinDuplicados = [...new Set(combinados)];

    // Convertir de vuelta a cadena
    return sinDuplicados.join(",");
}

function dropDownChange(){
	
	$('#statusId').on('change', function(){
		
		var status =$("#statusId").find("option:selected").text();

		if(status==="Error"){
			$('#divError').attr( "hidden",false);
		}else if(status==="En proceso"){
			$('#divDateEstimate').attr( "hidden",false);
			$('#divError').attr( "hidden",true);
		}
		else{
			$('#divDateEstimate').attr( "hidden",true);
			$('#divError').attr( "hidden",true);
		}
		
	});
}

function showSendEmail(){
	$('#sendMail').change(function() {
		// this will contain a reference to the checkbox
		if (this.checked) {
			
			 switchStatus= $(this).is(':checked');
			 
			 $('#divEmailNot').attr( "hidden",true);
			$('#divEmail').attr( "hidden",false);
		} else {
			$('#divEmail').attr( "hidden",true);
			$('#divEmailNot').attr( "hidden",false);
			switchStatus= $(this).is(':checked');
			 
		}
		});
}

function saveChangeStatusModal(){
	
	let statusName = $formChangeStatus.find('#statusId option:selected').text();
	let statusNow =$formChangeStatus.find('#statusRequest').val();
	if(statusName==="Completado"){
		if(statusNow==='En proceso'){
			
			updateStatus();
		}else{
			swal("Error!","Se necesita haber estado en proceso la solicitud para poder completarla.", "error");
		}
	}else if(statusName==="En proceso"){
	 let dateRequest=$formChangeStatus.find('#requestDateEstimate').val();
	 let dateChanges=$formChangeStatus.find('#dateChange').val();
	 

	 let dateChangesFormated = moment(dateChanges, 'DD/MM/YYYY hh:mm a');
	 let dateRequestFormated = moment(dateRequest, 'DD/MM/YYYY hh:mm a');
	 // Comparar que fecha2 sea al menos una hora mayor que fecha1
	 if (!dateChangesFormated.isValid() || !dateRequestFormated.isValid()) {
	     alert('Una de las fechas no es válida.');
	 } else if (dateRequestFormated.diff(dateChangesFormated, 'minutes') < 60) {
		 swal("Error!","Se necesita que la hora de finalizacion sea mayor al menos una hora de la hora de inicio de proceso de la solicitud.", "error")
	 }else {
		 updateStatus();
	 }
	}else{
		updateStatus();
	}
	
}

function responseStatusRequest(response) {
	switch (response.status) {
	case 'success':
		swal("Correcto!", "La solicitud ha sido modificado exitosamente.",
				"success", 2000);
		$dtRequests.ajax.reload();
		closeChangeStatusModal();
		break;
	case 'fail':
		swal("Error!", response.exception, "error")
		break;
	case 'exception':
		swal("Error!", response.exception, "error")
		break;
	}
}
function updateStatus(){
	if (!validStatusRequest())
		return false;
	blockUI();
	$.ajax({
		type : "GET",
		url : getCont() + "management/request/statusRequest",
		timeout : 60000,
		data : {
			idRequest : $formChangeStatus.find('#idRequest').val(),
			idStatus: $formChangeStatus.find('#statusId').children("option:selected").val(),
			idError: $formChangeStatus.find('#errorId').children("option:selected").val(),
			dateChange: $formChangeStatus.find('#dateChange').val(),
			requestDateEstimate: $formChangeStatus.find('#requestDateEstimate').val(),
			motive: switchStatus?$formChangeStatus.find('#motive').val():$formChangeStatus.find('#motive').val()+" no se envia correo porque: "+$formChangeStatus.find('#emailNot').val(),
			sendEmail:switchStatus,
			senders:$formChangeStatus.find('#senders').val(),
			note:$formChangeStatus.find('#note').val()
		},
		success : function(response) {
			responseStatusRequest(response);
		},
		error : function(x, t, m) {
			notifyAjaxError(x, t, m);
		}
	});
}
function closeChangeStatusModal(){
	$formChangeStatus[0].reset();
	$formChangeStatus.validate().resetForm();
	$formChangeStatus.find('#userId').selectpicker('val', '');
	$('#changeStatusModal').modal('hide');
}


function validStatusRequest() {
	let valid = true;
	$formChangeStatus.find(".fieldError").css("visibility", "hidden");
	$formChangeStatus.find('.fieldError').removeClass('activeError');
	$formChangeStatus.find('.form-line').removeClass('error');
	$formChangeStatus.find('.form-line').removeClass('focused');

	$.each($formChangeStatus.find('select[required]'), function( index, select ) {
		if($.trim(select.value).length === 0 || select.value === ""){
			
			var statusSelected =$("#statusId").find("option:selected").text();
			if(select.id==="errorId"&&statusSelected!=="Error"){
			
			}else{
				$formChangeStatus.find('#'+select.id+"_error").css("visibility","visible");
				$formChangeStatus.find('#'+select.id+"_error").addClass('activeError');
				valid = false;
			}
			
		}
	});

	$.each($formChangeStatus.find('textarea[required]'), function( index, textarea ) {
		
		if(switchStatus){
			if(textarea.id==="emailNot"){
		
			}else{
				if($.trim(textarea.value).length == 0 || textarea.value == ""){
				$formChangeStatus.find('#'+textarea.id+"_error").css("visibility","visible");
				$formChangeStatus.find('#'+textarea.id+"_error").addClass('activeError');
				$formChangeStatus.find('#'+textarea.id+"").parent().attr("class",
				"form-line error focused");
				valid = false;
				}
			}
			
		}else{
			if($.trim(textarea.value).length == 0 || textarea.value == ""){
				$formChangeStatus.find('#'+textarea.id+"_error").css("visibility","visible");
				$formChangeStatus.find('#'+textarea.id+"_error").addClass('activeError');
				$formChangeStatus.find('#'+textarea.id+"").parent().attr("class",
				"form-line error focused");
				valid = false;
			}
		}
		
	});
	$.each($formChangeStatus.find('input[required]'), function( index, input ) {
		if($.trim(input.value) === ""){
			
			if(input.id==="senders"){
				if(switchStatus){
					$formChangeStatus.find('#'+input.id+"_error").css("visibility","visible");
					$formChangeStatus.find('#'+input.id+"_error").addClass('activeError');
					$formChangeStatus.find('#'+input.id+"").parent().attr("class",
					"form-line error focused");
					valid = false;
				}
			}else if(input.id==="requestDateEstimate"){
				var statusSelected =$("#statusId").find("option:selected").text();
				if(statusSelected==="En proceso"){
					$formChangeStatus.find('#'+input.id+"_error").css("visibility","visible");
					$formChangeStatus.find('#'+input.id+"_error").addClass('activeError');
					$formChangeStatus.find('#'+input.id+"").parent().attr("class",
					"form-line error focused");
					valid = false;
				}
				}else{
			$formChangeStatus.find('#'+input.id+"_error").css("visibility","visible");
			$formChangeStatus.find('#'+input.id+"_error").addClass('activeError');
			$formChangeStatus.find('#'+input.id+"").parent().attr("class",
			"form-line error focused");
			valid = false;
			}
		}});
	return valid;
}
	