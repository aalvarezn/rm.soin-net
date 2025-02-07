
var $dtTypeChangeR5;
var $mdtypeChange = $('#typeChangeModal');
var $fmtypeChange = $('#typeChangeModalForm');

$(function() {
	activeItemMenu("releaseItem", true);
	initDataTable();
	inittypeChangeFormValidation();
});


function initDataTable() {
	$dtTypeChangeR5 = $('#typeChangeR5Table')
	.DataTable(
			{
				lengthMenu : [ [ 10, 25, 50, -1 ],
					[ '10', '25', '50', 'Mostrar todo' ] ],
					"iDisplayLength" : 10,
					"language" : optionLanguaje,
					"iDisplayStart" : 0,
					"sAjaxSource" : getCont() + "admin/typeChangeR5/list",
					"fnServerParams" : function(aoData) {
					},
					"aoColumns" : [
						{
							"mDataProp" : 'code'
						},
						{
							"mDataProp" : 'description'
						},
						{
							render : function(data, type, row, meta) {
								var options = '<div class="iconLineC">';

								options += '<a onclick="showtypeChange('
									+ meta.row
									+ ')" title="Editar"><i class="material-icons gris">mode_edit</i></a>';

								options += '<a onclick="deleteTypeChangeR5('
									+ meta.row
									+ ')" title="Borrar"><i class="material-icons gris">delete</i></a>';
			
								options += ' </div>';

								return options;
							}
						} ],
						ordering : false,
			});
}


function deleteTypeChangeR5(index) {
	var obj = $dtTypeChangeR5.row(index).data();
	Swal.fire({
		title: '\u00BFEst\u00e1s seguro que desea eliminar el registro?',
		text: 'Esta acci\u00F3n no se puede reversar.',
		...swalDefault
	}).then((result) => {
		if(result.value){
			blockUI();
			$.ajax({
				type : "DELETE",
				url : getCont() + "admin/typeChangeR5/"+obj.id ,
				timeout : 60000,
				data : {},
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtTypeChangeR5.ajax.reload();
					$mdTypeChangeR5.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
					
				}
			});
		}
	});
}
function ajaxDeleteSoftRequest(response, index) {
 switch (response.status) {
 case 'success':
	$('#requestTable').find('#softDeleteRequest_'+index).attr("onclick",'softDeleteRequest('+index+','+response.obj+')');
		if(response.obj == true){
		$('#requestTable').find('#softDeleteRequest_'+index).text('check_circle');
		swal("Correcto!", "Solicitud activado correctamente.", "success", 2000)
		}else{
		$('#requestTable').find('#softDeleteRequest_'+index).text('cancel');
		swal("Correcto!", "Requerimiento desactivado correctamente.", "success", 2000)
		}
		break;
		case 'fail':
		swal("Error!", response.exception, "error")
		break;
		case 'exception':
		swal("Exception!", response.exception, "warning")
		break;
		default:
		location.reload();
		}
}
function showtypeChange(index){
	$fmtypeChange.validate().resetForm();
	$fmtypeChange[0].reset();
	var obj = $dtTypeChangeR5.row(index).data();
	$fmtypeChange.find('#sId').val(obj.id);
	$fmtypeChange.find('#sCode').val(obj.code);
	$fmtypeChange.find('#sDescription').val(obj.description);
	$mdtypeChange.find('#update').show();
	$mdtypeChange.find('#save').hide();
	$mdtypeChange.modal('show');
}

function updatetypeChange() {
	if (!$fmtypeChange.valid())
		return;
	Swal.fire({
		title: '\u00BFEst\u00e1s seguro que desea actualizar el registro?',
		text: 'Esta acci\u00F3n no se puede reversar.',
		...swalDefault
	}).then((result) => {
		if(result.value){
			blockUI();
			$.ajax({
				type : "PUT",
				url : getCont() + "admin/typeChangeR5/" ,
				dataType : "json",
				contentType: "application/json; charset=utf-8",
				timeout : 60000,
				data : JSON.stringify({
					id : $fmtypeChange.find('#sId').val(),
					code : $fmtypeChange.find('#sCode').val(),
					description:$fmtypeChange.find('#sDescription').val(),
				}),
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtTypeChangeR5.ajax.reload();
					$mdtypeChange.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
					
				}
			});
		}
	});
}


function savetypeChange() {
	
	if (!$fmtypeChange.valid())
		return;
	Swal.fire({
		title: '\u00BFEst\u00e1s seguro que desea crear el registro?',
		text: 'Esta acci\u00F3n no se puede reversar.',
		...swalDefault
	}).then((result) => {
		if(result.value){
			blockUI();
			$.ajax({
				type : "POST",
				url : getCont() + "admin/typeChangeR5/" ,
				dataType : "json",
				contentType: "application/json; charset=utf-8",
				timeout : 60000,
				data : JSON.stringify({
					code : $fmtypeChange.find('#sCode').val(),
					description:$fmtypeChange.find('#sDescription').val()
				}),
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtTypeChangeR5.ajax.reload();
					$mdtypeChange.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
				
				}
			});
		}
	});
}

function deletetypeChange(index) {
	var obj = $dtTypeChangeR5.row(index).data();
	Swal.fire({
		title: '\u00BFEst\u00e1s seguro que desea eliminar el registro?',
		text: 'Esta acci\u00F3n no se puede reversar.',
		...swalDefault
	}).then((result) => {
		if(result.value){
			blockUI();
			$.ajax({
				type : "DELETE",
				url : getCont() + "admin/typeChangeR5/"+obj.id ,
				timeout : 60000,
				data : {},
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtTypeChangeR5.ajax.reload();
					$mdtypeChange.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
					
				}
			});
		}
	});
}

function addtypeChangeR5(){
	$fmtypeChange.validate().resetForm();
	$fmtypeChange[0].reset();
	$fmtypeChange.find('#sEmailId').selectpicker('val',"");
	$mdtypeChange.find('#save').show();
	$mdtypeChange.find('#update').hide();
	$mdtypeChange.modal('show');
}

function closetypeChange(){
	$mdtypeChange.modal('hide');
}

function inittypeChangeFormValidation() {
	$fmtypeChange.validate({
		rules : {

			'sCode' : {
				required : true,
				minlength : 1,
				maxlength : 20,
			},

			'sDescription' : {
				required : true,
				minlength : 1,
				maxlength : 100,
			}
		},
		messages : {

			'sCode' : {
				required :  "Ingrese un valor",
				minlength : "Ingrese un valor",
				maxlength : "No puede poseer mas de {0} caracteres"
			},
			'sDescription' : {
				required :  "Ingrese un valor",
				minlength : "Ingrese un valor",
				maxlength : "No puede poseer mas de {0} caracteres"
			}
		},
		highlight,
		unhighlight,
		errorPlacement
	});
}