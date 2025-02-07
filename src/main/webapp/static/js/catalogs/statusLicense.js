
var $dtStatusLicense;
var $mdStatusLicense = $('#statusLicenseModal');
var $fmStatusLicense = $('#statusLicenseModalForm');

$(function() {
	
	
	activeItemMenu("infraCatalogsItem",true);
	initDataTable();
	initStatusLicenseFormValidation();
});

function initDataTable() {
	$dtStatusLicense = $('#statusLicenseTable')
	.DataTable(
			{
			
				lengthMenu : [ [ 10, 25, 50, -1 ],
					[ '10', '25', '50', 'Mostrar todo' ] ],
					"iDisplayLength" : 10,
					"language" : optionLanguaje,
					"iDisplayStart" : 0,
					"sAjaxSource" :getCont() + "managementInfra/statusLicense/list",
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
	$fmStatusLicense.validate().resetForm();
	$fmStatusLicense[0].reset();
	var obj = $dtStatusLicense.row(index).data();
	$fmStatusLicense.find('#sId').val(obj.id);
	$fmStatusLicense.find('#sName').val(obj.name);
	$fmStatusLicense.find('#sDescription').val(obj.description);
	$mdStatusLicense.find('#update').show();
	$mdStatusLicense.find('#largeModalLabel').text("Editar estado de licencia");
	$mdStatusLicense.find('#save').hide();
	$mdStatusLicense.modal('show');
}
function updatebutton() {
	if (!$fmStatusLicense.valid())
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
				url : getCont() + "managementInfra/statusLicense/" ,
				dataType : "json",
				contentType: "application/json; charset=utf-8",
				timeout : 60000,
				data : JSON.stringify({
					id : $fmStatusLicense.find('#sId').val(),
					name : $fmStatusLicense.find('#sName').val(),
					description : $fmStatusLicense.find('#sDescription').val(),
				}),
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtStatusLicense.ajax.reload();
					$mdStatusLicense.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
					
				}
			});
		}
	});
}


function savebutton() {
	console.log( $fmStatusLicense.find('#sName').val());
	if (!$fmStatusLicense.valid())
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
				url : getCont() + "managementInfra/statusLicense/" ,
				dataType : "json",
				contentType: "application/json; charset=utf-8",
				timeout : 60000,
				data : JSON.stringify({
					name : $fmStatusLicense.find('#sName').val(),
					description : $fmStatusLicense.find('#sDescription').val(),
				}),
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtStatusLicense.ajax.reload();
					$mdStatusLicense.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
				
				}
			});
		}
	});
}

function deletebutton(index) {
	var obj = $dtStatusLicense.row(index).data();
	Swal.fire({
		title: '\u00BFEst\u00e1s seguro que desea eliminar el registro?',
		text: 'Esta acci\u00F3n no se puede reversar.',
		...swalDefault
	}).then((result) => {
		if(result.value){
			blockUI();
			$.ajax({
				type : "DELETE",
				url : getCont() + "managementInfra/statusLicense/"+obj.id ,
				timeout : 60000,
				data : {},
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtStatusLicense.ajax.reload();
					$mdStatusLicense.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
					
				}
			});
		}
	});
}

function addstatusLicense(){
	$fmStatusLicense.validate().resetForm();
	$fmStatusLicense[0].reset();
	$mdStatusLicense.find('#save').show();
	$mdStatusLicense.find('#update').hide();
	$mdStatusLicense.find('#largeModalLabel').text("Agregar estado de licencia");
	$mdStatusLicense.modal('show');
}


function closebutton(){
	$mdStatusLicense.modal('hide');
}


function initStatusLicenseFormValidation() {
	$fmStatusLicense.validate({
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
