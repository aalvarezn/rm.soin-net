
var $dtTypeLicense;
var $mdTypeLicense = $('#typeLicenseModal');
var $fmTypeLicense = $('#typeLicenseModalForm');

$(function() {
	
	
	activeItemMenu("infraCatalogsItem",true);
	initDataTable();
	initTypeLicenseFormValidation();
});

function initDataTable() {
	$dtTypeLicense = $('#typeLicenseTable')
	.DataTable(
			{
			
				lengthMenu : [ [ 10, 25, 50, -1 ],
					[ '10', '25', '50', 'Mostrar todo' ] ],
					"iDisplayLength" : 10,
					"language" : optionLanguaje,
					"iDisplayStart" : 0,
					"sAjaxSource" :getCont() + "managementInfra/typeLicense/list",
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
	$fmTypeLicense.validate().resetForm();
	$fmTypeLicense[0].reset();
	var obj = $dtTypeLicense.row(index).data();
	$fmTypeLicense.find('#sId').val(obj.id);
	$fmTypeLicense.find('#sName').val(obj.name);
	$fmTypeLicense.find('#sDescription').val(obj.description);
	$mdTypeLicense.find('#update').show();
	$mdTypeLicense.find('#largeModalLabel').text("Editar tipo de licencia");
	$mdTypeLicense.find('#save').hide();
	$mdTypeLicense.modal('show');
}
function updatebutton() {
	if (!$fmTypeLicense.valid())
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
				url : getCont() + "managementInfra/typeLicense/" ,
				dataType : "json",
				contentType: "application/json; charset=utf-8",
				timeout : 60000,
				data : JSON.stringify({
					id : $fmTypeLicense.find('#sId').val(),
					name : $fmTypeLicense.find('#sName').val(),
					description : $fmTypeLicense.find('#sDescription').val(),
				}),
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtTypeLicense.ajax.reload();
					$mdTypeLicense.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
					
				}
			});
		}
	});
}


function savebutton() {
	console.log( $fmTypeLicense.find('#sName').val());
	if (!$fmTypeLicense.valid())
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
				url : getCont() + "managementInfra/typeLicense/" ,
				dataType : "json",
				contentType: "application/json; charset=utf-8",
				timeout : 60000,
				data : JSON.stringify({
					name : $fmTypeLicense.find('#sName').val(),
					description : $fmTypeLicense.find('#sDescription').val(),
				}),
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtTypeLicense.ajax.reload();
					$mdTypeLicense.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
				
				}
			});
		}
	});
}

function deletebutton(index) {
	var obj = $dtTypeLicense.row(index).data();
	Swal.fire({
		title: '\u00BFEst\u00e1s seguro que desea eliminar el registro?',
		text: 'Esta acci\u00F3n no se puede reversar.',
		...swalDefault
	}).then((result) => {
		if(result.value){
			blockUI();
			$.ajax({
				type : "DELETE",
				url : getCont() + "managementInfra/typeLicense/"+obj.id ,
				timeout : 60000,
				data : {},
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtTypeLicense.ajax.reload();
					$mdTypeLicense.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
					
				}
			});
		}
	});
}

function addtypeLicense(){
	$fmTypeLicense.validate().resetForm();
	$fmTypeLicense[0].reset();
	$mdTypeLicense.find('#save').show();
	$mdTypeLicense.find('#update').hide();
	$mdTypeLicense.find('#largeModalLabel').text("Agregar tipo licencia");
	$mdTypeLicense.modal('show');
}


function closebutton(){
	$mdTypeLicense.modal('hide');
}


function initTypeLicenseFormValidation() {
	$fmTypeLicense.validate({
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
