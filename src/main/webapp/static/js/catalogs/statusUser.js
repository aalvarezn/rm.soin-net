
var $dtStatusUser;
var $mdStatusUser = $('#statusUserModal');
var $fmStatusUser = $('#statusUserModalForm');

$(function() {
	
	
	activeItemMenu("infraCatalogsItem",true);
	initDataTable();
	initStatusUserFormValidation();
});

function initDataTable() {
	$dtStatusUser = $('#statusUserTable')
	.DataTable(
			{
			
				lengthMenu : [ [ 10, 25, 50, -1 ],
					[ '10', '25', '50', 'Mostrar todo' ] ],
					"iDisplayLength" : 10,
					"language" : optionLanguaje,
					"iDisplayStart" : 0,
					"sAjaxSource" :getCont() + "managementInfra/statusUser/list",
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
	$fmStatusUser.validate().resetForm();
	$fmStatusUser[0].reset();
	var obj = $dtStatusUser.row(index).data();
	$fmStatusUser.find('#sId').val(obj.id);
	$fmStatusUser.find('#sName').val(obj.name);
	$fmStatusUser.find('#sDescription').val(obj.description);
	$mdStatusUser.find('#update').show();
	$mdStatusUser.find('#largeModalLabel').text("Editar estado de usuario");
	$mdStatusUser.find('#save').hide();
	$mdStatusUser.modal('show');
}
function updatebutton() {
	if (!$fmStatusUser.valid())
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
				url : getCont() + "managementInfra/statusUser/" ,
				dataType : "json",
				contentType: "application/json; charset=utf-8",
				timeout : 60000,
				data : JSON.stringify({
					id : $fmStatusUser.find('#sId').val(),
					name : $fmStatusUser.find('#sName').val(),
					description : $fmStatusUser.find('#sDescription').val(),
				}),
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtStatusUser.ajax.reload();
					$mdStatusUser.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
					
				}
			});
		}
	});
}


function savebutton() {
	console.log( $fmStatusUser.find('#sName').val());
	if (!$fmStatusUser.valid())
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
				url : getCont() + "managementInfra/statusUser/" ,
				dataType : "json",
				contentType: "application/json; charset=utf-8",
				timeout : 60000,
				data : JSON.stringify({
					name : $fmStatusUser.find('#sName').val(),
					description : $fmStatusUser.find('#sDescription').val(),
				}),
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtStatusUser.ajax.reload();
					$mdStatusUser.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
				
				}
			});
		}
	});
}

function deletebutton(index) {
	var obj = $dtStatusUser.row(index).data();
	Swal.fire({
		title: '\u00BFEst\u00e1s seguro que desea eliminar el registro?',
		text: 'Esta acci\u00F3n no se puede reversar.',
		...swalDefault
	}).then((result) => {
		if(result.value){
			blockUI();
			$.ajax({
				type : "DELETE",
				url : getCont() + "managementInfra/statusUser/"+obj.id ,
				timeout : 60000,
				data : {},
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtStatusUser.ajax.reload();
					$mdStatusUser.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
					
				}
			});
		}
	});
}

function addstatusUser(){
	$fmStatusUser.validate().resetForm();
	$fmStatusUser[0].reset();
	$mdStatusUser.find('#save').show();
	$mdStatusUser.find('#update').hide();
	$mdStatusUser.find('#largeModalLabel').text("Agregar estado de usuario");
	$mdStatusUser.modal('show');
}


function closebutton(){
	$mdStatusUser.modal('hide');
}


function initStatusUserFormValidation() {
	$fmStatusUser.validate({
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
