
var $dtPeriod;
var $mdPeriod = $('#periodModal');
var $fmPeriod = $('#periodModalForm');

$(function() {
	
	
	activeItemMenu("infraCatalogsItem",true);
	initDataTable();
	initPeriodFormValidation();
});

function initDataTable() {
	$dtPeriod = $('#periodTable')
	.DataTable(
			{
			
				lengthMenu : [ [ 10, 25, 50, -1 ],
					[ '10', '25', '50', 'Mostrar todo' ] ],
					"iDisplayLength" : 10,
					"language" : optionLanguaje,
					"iDisplayStart" : 0,
					"sAjaxSource" :getCont() + "managementInfra/period/list",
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
	$fmPeriod.validate().resetForm();
	$fmPeriod[0].reset();
	var obj = $dtPeriod.row(index).data();
	$fmPeriod.find('#sId').val(obj.id);
	$fmPeriod.find('#sName').val(obj.name);
	$fmPeriod.find('#sDescription').val(obj.description);
	$mdPeriod.find('#update').show();
	$mdPeriod.find('#largeModalLabel').text("Editar periodo");
	$mdPeriod.find('#save').hide();
	$mdPeriod.modal('show');
}
function updatebutton() {
	if (!$fmPeriod.valid())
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
				url : getCont() + "managementInfra/period/" ,
				dataType : "json",
				contentType: "application/json; charset=utf-8",
				timeout : 60000,
				data : JSON.stringify({
					id : $fmPeriod.find('#sId').val(),
					name : $fmPeriod.find('#sName').val(),
					description : $fmPeriod.find('#sDescription').val(),
				}),
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtPeriod.ajax.reload();
					$mdPeriod.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
					
				}
			});
		}
	});
}


function savebutton() {
	console.log( $fmPeriod.find('#sName').val());
	if (!$fmPeriod.valid())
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
				url : getCont() + "managementInfra/period/" ,
				dataType : "json",
				contentType: "application/json; charset=utf-8",
				timeout : 60000,
				data : JSON.stringify({
					name : $fmPeriod.find('#sName').val(),
					description : $fmPeriod.find('#sDescription').val(),
				}),
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtPeriod.ajax.reload();
					$mdPeriod.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
				
				}
			});
		}
	});
}

function deletebutton(index) {
	var obj = $dtPeriod.row(index).data();
	Swal.fire({
		title: '\u00BFEst\u00e1s seguro que desea eliminar el registro?',
		text: 'Esta acci\u00F3n no se puede reversar.',
		...swalDefault
	}).then((result) => {
		if(result.value){
			blockUI();
			$.ajax({
				type : "DELETE",
				url : getCont() + "managementInfra/period/"+obj.id ,
				timeout : 60000,
				data : {},
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtPeriod.ajax.reload();
					$mdPeriod.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
					
				}
			});
		}
	});
}

function addperiod(){
	$fmPeriod.validate().resetForm();
	$fmPeriod[0].reset();
	$mdPeriod.find('#save').show();
	$mdPeriod.find('#update').hide();
	$mdPeriod.find('#largeModalLabel').text("Agregar periodo");
	$mdPeriod.modal('show');
}


function closebutton(){
	$mdPeriod.modal('hide');
}


function initPeriodFormValidation() {
	$fmPeriod.validate({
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
