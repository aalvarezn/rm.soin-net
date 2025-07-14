var $formChangeStatus = $('#changeStatusForm');
var switchStatus=true;
$(function() {
	
	$('.tableIni').DataTable({
		"language": optionLanguaje,
		"searching" : true,
		"paging" : true,
		"bInfo" : true
	});
	
	$('#configurationItemsTable').DataTable({
		"language": optionLanguaje,
		"searching" : true,
		"paging" : true,
		"bInfo" : true
	});
	
	$('#configurationItemsTable').on('draw.dt', function() {
		$("#countObject").text($('#configurationItemsTable').DataTable().rows().count());
	});
	
	dropDownChange();
	$('textarea').each(
			function() {
				this.setAttribute('style', 'height:'
						+ (this.scrollHeight)
						+ 'px;overflow-y:hidden;');
			}).on('input', function() {
				this.style.height = 'auto';
				this.style.height = (this.scrollHeight) + 'px';
			});

	$formChangeStatus.find('#statusId').change(function() {
		$formChangeStatus.find('#motive').val($(this).children("option:selected").attr('data-motive'));
	});
	
	showSendEmail();
	 $('.tagInitMail').tagsInput({
		 placeholder: 'Ingrese los correos'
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
	 
});


function confirmCancelRequest(index){
	Swal.fire({
		title: '\u00BFEst\u00e1s seguro que desea cancelar la solicitud?',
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
			cancelRequest(index);
		}		
	});
}
function cancelRequest(index) {
	blockUI();
	$.ajax({
		type : "GET",
		url : getCont() + "management/request/" + "cancelRequest",
		timeout : 60000,
		data : {
			idRequest : index
		},
		success : function(response) {
			responseCancelRequest(response);
		},
		error : function(x, t, m) {
			notifyAjaxError(x, t, m);
		}
	});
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

function responseCancelRequest(response) {
	switch (response.status) {
	case 'success':
		swal("Correcto!", "La solicitud ha sido anulado exitosamente.",
				"success", 2000)
				location.reload(true);
		break;
	case 'fail':
		swal("Error!", response.exception, "error")
		break;
	case 'exception':
		swal("Error!", response.exception, "error")
		break;
	}
}
function showSendEmail(){
	$('#sendMail').change(function() {
		// this will contain a reference to the checkbox
		if (this.checked) {
			
			 switchStatus= $(this).is(':checked');
			 console.log(switchStatus);
			$('#divEmail').attr( "hidden",false);
			$('#divEmailNot').attr( "hidden",true);
		} else {
			$('#divEmail').attr( "hidden",true);
			$('#divEmailNot').attr( "hidden",false);
			switchStatus= $(this).is(':checked');
			 console.log(switchStatus);
		}
		});
}
function changeStatusRequest(requestId, requestNumRequest,ccs,status) {
	$formChangeStatus[0].reset();
	$formChangeStatus.find('#idRequest').val(requestId);
	$('.tagInitMail#senders').importTags(ccs ? ccs : "" );
	$formChangeStatus.find('#requestNumRequest').val(requestNumRequest);
    $formChangeStatus.find('#note').val("");
    $formChangeStatus.find('#statusRequest').val(status);
	$formChangeStatus.find('.selectpicker').selectpicker('refresh');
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

function saveChangeStatusModal(){
	
	let statusName = $formChangeStatus.find('#statusId option:selected').text();
	let statusNow =$formChangeStatus.find('#statusRequest').val();
	console.log(statusNow);
	if(statusName==="Completado"){
		if(statusNow==='En proceso'){
			
			updateStatus();
		}else{
			swal("Error!","Se necesita estar en proceso para poder completarla.", "error");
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
function responseStatusRequest(response) {
	switch (response.status) {
	case 'success':
		swal("Correcto!", "La solicitud ha sido modificado exitosamente.",
				"success", 2000);
		location.reload(true);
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

function closeChangeStatusModal(){
	$formChangeStatus[0].reset();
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
			console.log(input.id);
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
