
var $dtStatusActive;
var $mdStatusActive = $('#statusActiveModal');
var $fmStatusActive = $('#statusActiveModalForm');

$(function() {
	
	
	activeItemMenu("infraCatalogsItem",true);
	initDataTable();
	initStatusActiveFormValidation();
});

function initDataTable() {
	$dtStatusActive = $('#statusActiveTable')
	.DataTable(
			{
			
				lengthMenu : [ [ 10, 25, 50, -1 ],
					[ '10', '25', '50', 'Mostrar todo' ] ],
					"iDisplayLength" : 10,
					"language" : optionLanguaje,
					"iDisplayStart" : 0,
					"sAjaxSource" :getCont() + "managementInfra/statusActive/list",
					"fnServerParams" : function(aoData) {
					},
				
					"aoColumns" : [
						{
							"mDataProp" : 'id'
						},
						{
							"mDataProp" : 'name'
						},
						{
							"mDataProp" : 'description'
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
	$fmStatusActive.validate().resetForm();
	$fmStatusActive[0].reset();
	var obj = $dtStatusActive.row(index).data();
	$fmStatusActive.find('#sId').val(obj.id);
	$fmStatusActive.find('#sName').val(obj.name);
	$fmStatusActive.find('#sDescription').val(obj.description);
	$mdStatusActive.find('#update').show();
	$mdStatusActive.find('#largeModalLabel').text("Editar estado de activo");
	$mdStatusActive.find('#save').hide();
	$mdStatusActive.modal('show');
}
function updatebutton() {
	if (!$fmStatusActive.valid())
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
				url : getCont() + "managementInfra/statusActive/" ,
				dataType : "json",
				contentType: "application/json; charset=utf-8",
				timeout : 60000,
				data : JSON.stringify({
					id : $fmStatusActive.find('#sId').val(),
					name : $fmStatusActive.find('#sName').val(),
					description : $fmStatusActive.find('#sDescription').val(),
				}),
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtStatusActive.ajax.reload();
					$mdStatusActive.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
					
				}
			});
		}
	});
}


function savebutton() {
	console.log( $fmStatusActive.find('#sName').val());
	if (!$fmStatusActive.valid())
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
				url : getCont() + "managementInfra/statusActive/" ,
				dataType : "json",
				contentType: "application/json; charset=utf-8",
				timeout : 60000,
				data : JSON.stringify({
					name : $fmStatusActive.find('#sName').val(),
					description : $fmStatusActive.find('#sDescription').val(),
				}),
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtStatusActive.ajax.reload();
					$mdStatusActive.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
				
				}
			});
		}
	});
}

function deletebutton(index) {
	var obj = $dtStatusActive.row(index).data();
	Swal.fire({
		title: '\u00BFEst\u00e1s seguro que desea eliminar el registro?',
		text: 'Esta acci\u00F3n no se puede reversar.',
		...swalDefault
	}).then((result) => {
		if(result.value){
			blockUI();
			$.ajax({
				type : "DELETE",
				url : getCont() + "managementInfra/statusActive/"+obj.id ,
				timeout : 60000,
				data : {},
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtStatusActive.ajax.reload();
					$mdStatusActive.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
					
				}
			});
		}
	});
}

function addstatusActive(){
	$fmStatusActive.validate().resetForm();
	$fmStatusActive[0].reset();
	$mdStatusActive.find('#save').show();
	$mdStatusActive.find('#update').hide();
	$mdStatusActive.find('#largeModalLabel').text("Agregar estado de activo");
	$mdStatusActive.modal('show');
}


function closebutton(){
	$mdStatusActive.modal('hide');
}


function initStatusActiveFormValidation() {
	$fmStatusActive.validate({
		rules : {

			'sName' : {
				required : true,
				minlength : 1,
				maxlength : 100,
			},
			'sDescription' : {
				maxlength : 100,
			}
			
		},
		messages : {
	
			'sName' : {
				required :  "Ingrese un valor",
				minlength : "Ingrese un valor",
				maxlength : "No puede poseer mas de {0} caracteres"
			},
			'sDescription' : {
				maxlength : "No puede poseer mas de {0} caracteres"
			}
			
		},
		highlight,
		unhighlight,
		errorPlacement
	});
}
