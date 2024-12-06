
var $dtbutton;
var $mdbutton = $('#buttonFunctionModal');
var $fmbutton = $('#buttonFunctionModalForm');

$(function() {
	
	
	activeItemMenu("managerButtonItem",true);
	initDataTable();
	initbuttonFormValidation
});

function initDataTable() {
	$dtbutton = $('#buttonFunctionTable')
	.DataTable(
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
					"sAjaxSource" : getCont() + "management/buttonFunction/list",
					"fnServerParams" : function(aoData) {
					},
					"aoColumns" : [
						{
							"mDataProp" : 'id'
						},
						{
							"mDataProp" : 'function'
						},
						{
							"mDataProp" : 'description'
						},
						{
							"mRender" : function(data, type, row, meta) {
								if(row.status==='1')
									return 'Encendido';
								else
									return 'Apagado';
							},
						}, 
						{
							render : function(data, type, row, meta) {
								var options = '<div class="iconLineC">';

								options += '<a onclick="showbutton('
									+ meta.row
									+ ')" title="Editar"><i class="material-icons gris">mode_edit</i></a>';
								options += '<a onclick="deletebutton('
									+ meta.row
									+ ')" title="Borrar"><i class="material-icons gris">delete</i></a>';

								options += ' </div>';

								return options;
							}
						} ],
						ordering : false,
			});
}

function showbutton(index){
	$fmbutton.validate().resetForm();
	$fmbutton[0].reset();
	var obj = $dtbutton.row(index).data();
	$fmbutton.find('#sId').val(obj.id);
	$fmbutton.find('#sFunction').val(obj.function);
	$fmbutton.find('#sStatus').selectpicker('val',obj.status);
	$fmbutton.find('#sDescription').val(obj.description);
	$mdbutton.find('#update').show();
	$mdbutton.find('#largeModalLabel').text("Editar funcion de boton");
	$mdbutton.find('#save').hide();
	$mdbutton.modal('show');
}
function updatebutton() {
	if (!$fmbutton.valid())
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
				url : getCont() + "management/buttonFunction/" ,
				dataType : "json",
				contentType: "application/json; charset=utf-8",
				timeout : 60000,
				data : JSON.stringify({
					id : $fmbutton.find('#sId').val(),
					function : $fmbutton.find('#sFunction').val(),
					description : $fmbutton.find('#sDescription').val(),
					status :$fmbutton.find('#sStatus').val()
				}),
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtbutton.ajax.reload();
					$mdbutton.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
					
				}
			});
		}
	});
}


function savebutton() {
	
	if (!$fmbutton.valid())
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
				url : getCont() + "management/buttonFunction/" ,
				dataType : "json",
				contentType: "application/json; charset=utf-8",
				timeout : 60000,
				data : JSON.stringify({
					function : $fmbutton.find('#sFunction').val(),
					description : $fmbutton.find('#sDescription').val(),
					status :$fmbutton.find('#sStatus').val()
				}),
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtbutton.ajax.reload();
					$mdbutton.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
				
				}
			});
		}
	});
}

function deletebutton(index) {
	var obj = $dtbutton.row(index).data();
	Swal.fire({
		title: '\u00BFEst\u00e1s seguro que desea eliminar el registro?',
		text: 'Esta acci\u00F3n no se puede reversar.',
		...swalDefault
	}).then((result) => {
		if(result.value){
			blockUI();
			$.ajax({
				type : "DELETE",
				url : getCont() + "management/buttonFunction/"+obj.id ,
				timeout : 60000,
				data : {},
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtbutton.ajax.reload();
					$mdbutton.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
					
				}
			});
		}
	});
}

function addbuttonFunction(){
	$fmbutton.validate().resetForm();
	$fmbutton[0].reset();

	$fmbutton.find('#sStatus').selectpicker('val',"");
	$mdbutton.find('#save').show();
	$mdbutton.find('#update').hide();
	$mdbutton.find('#largeModalLabel').text("Agregar Boton Infra");
	$mdbutton.modal('show');
}


function closebutton(){
	$mdbutton.modal('hide');
}


function initbuttonFormValidation() {
	$fmbuttons.validate({
		rules : {
			
			'sStatus' : {
				required : true,
			},
			'sFunction' : {
				required : true,
				minlength : 1,
				maxlength : 100,
			},
			'sDescription' : {
				required : true,
				minlength : 1,
				maxlength : 100,
			}
			
		},
		messages : {
			'sStatus' : {
				required :  "Ingrese un valor",
			},
			'sFunction' : {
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
