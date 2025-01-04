
var $dtTypeActive;
var $mdTypeActive = $('#typeActiveModal');
var $fmTypeActive = $('#typeActiveModalForm');

$(function() {
	
	
	activeItemMenu("infraCatalogsItem",true);
	initDataTable();
	initTypeActiveFormValidation();
});

function initDataTable() {
	$dtTypeActive = $('#typeActiveTable')
	.DataTable(
			{
			
				lengthMenu : [ [ 10, 25, 50, -1 ],
					[ '10', '25', '50', 'Mostrar todo' ] ],
					"iDisplayLength" : 10,
					"language" : optionLanguaje,
					"iDisplayStart" : 0,
					"sAjaxSource" :getCont() + "managementInfra/typeActive/list",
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
	$fmTypeActive.validate().resetForm();
	$fmTypeActive[0].reset();
	var obj = $dtTypeActive.row(index).data();
	$fmTypeActive.find('#sId').val(obj.id);
	$fmTypeActive.find('#sName').val(obj.name);
	$fmTypeActive.find('#sDescription').val(obj.description);
	$mdTypeActive.find('#update').show();
	$mdTypeActive.find('#largeModalLabel').text("Editar tipo de activo");
	$mdTypeActive.find('#save').hide();
	$mdTypeActive.modal('show');
}
function updatebutton() {
	if (!$fmTypeActive.valid())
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
				url : getCont() + "managementInfra/typeActive/" ,
				dataType : "json",
				contentType: "application/json; charset=utf-8",
				timeout : 60000,
				data : JSON.stringify({
					id : $fmTypeActive.find('#sId').val(),
					name : $fmTypeActive.find('#sName').val(),
					description : $fmTypeActive.find('#sDescription').val(),
				}),
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtTypeActive.ajax.reload();
					$mdTypeActive.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
					
				}
			});
		}
	});
}


function savebutton() {
	console.log( $fmTypeActive.find('#sName').val());
	if (!$fmTypeActive.valid())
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
				url : getCont() + "managementInfra/typeActive/" ,
				dataType : "json",
				contentType: "application/json; charset=utf-8",
				timeout : 60000,
				data : JSON.stringify({
					name : $fmTypeActive.find('#sName').val(),
					description : $fmTypeActive.find('#sDescription').val(),
				}),
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtTypeActive.ajax.reload();
					$mdTypeActive.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
				
				}
			});
		}
	});
}

function deletebutton(index) {
	var obj = $dtTypeActive.row(index).data();
	Swal.fire({
		title: '\u00BFEst\u00e1s seguro que desea eliminar el registro?',
		text: 'Esta acci\u00F3n no se puede reversar.',
		...swalDefault
	}).then((result) => {
		if(result.value){
			blockUI();
			$.ajax({
				type : "DELETE",
				url : getCont() + "managementInfra/typeActive/"+obj.id ,
				timeout : 60000,
				data : {},
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtTypeActive.ajax.reload();
					$mdTypeActive.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
					
				}
			});
		}
	});
}

function addtypeActive(){
	$fmTypeActive.validate().resetForm();
	$fmTypeActive[0].reset();
	$mdTypeActive.find('#save').show();
	$mdTypeActive.find('#update').hide();
	$mdTypeActive.find('#largeModalLabel').text("Agregar tipo de activo");
	$mdTypeActive.modal('show');
}


function closebutton(){
	$mdTypeActive.modal('hide');
}


function initTypeActiveFormValidation() {
	$fmTypeActive.validate({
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
