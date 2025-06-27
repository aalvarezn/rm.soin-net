
var $dttypeVerification;
var $mdtypeVerification = $('#typeVerificationModal');
var $fmtypeVerification = $('#typeVerificationModalForm');

$(function() {
	activeItemMenu("releaseItem", true);
	initDataTable();
	inittypeVerificationFormValidation();
	
});

function initDataTable() {
	 if ($.fn.DataTable.isDataTable('#typeVerificationTable')) {
	        $dttypeVerification = $('#typeVerificationTable').DataTable();
	        return;
	    }
	$dttypeVerification = $('#typeVerificationTable')
	.DataTable({
		'columnDefs': [{
			'visible': false,
			'targets': [0]
		}],
		lengthMenu: [
			[10, 25, 50, -1],
			['10', '25', '50', 'Mostrar todo']
		],
		"iDisplayLength": 10,
		"language": optionLanguaje,
		"iDisplayStart": 0,
		"sAjaxSource": getCont() + "admin/typeVerification/list",
		"fnServerParams": function(aoData) {
		},
		"aoColumns": [
			{
				"mDataProp": 'id'
			},
			{
				"mDataProp": 'name'
			},
			{
				render : function(data, type, row, meta) {
					var typeVerifications = '<div class="iconLineC">';

					typeVerifications += '<a onclick="showtypeVerification('
						+ meta.row
						+ ')" title="Editar"><i class="material-icons gris">mode_edit</i></a>';
					typeVerifications += '<a onclick="deletetypeVerification('
						+ meta.row
						+ ')" title="Borrar"><i class="material-icons gris">delete</i></a>';

					typeVerifications += ' </div>';

					return typeVerifications;
				}
			}
		],
		ordering: false,
	});
}



function showtypeVerification(index){
	$fmtypeVerification[0].reset();
	var obj = $dttypeVerification.row(index).data();
	 $fmtypeVerification.find('#id').val(obj.id);
     $fmtypeVerification.find('#name').val(obj.name);
	console.log(obj.id);
	$mdtypeVerification.find('#largeModalLabel').text("Editar Verificaci\u00F3n");
	$mdtypeVerification.find('#updatetypeVerification').show();
	$mdtypeVerification.find('#savetypeVerification').hide();
	$mdtypeVerification.modal('show');
}


function updatetypeVerification() {
	if (!$fmtypeVerification.valid())
		return;
	Swal.fire({
		title: '\u00BFEst\u00e1s seguro que desea actualizar la verififcaci\u00F3n?',
		text: 'Esta acci\u00F3n no se puede reversar.',
		...swalDefault
	}).then((result) => {
		if(result.value){
			blockUI();
			$.ajax({
				type : "PUT",
				url : getCont() + "admin/typeVerification/" ,
				dataType : "json",
				contentType: "application/json; charset=utf-8",
				timeout : 60000,
				data : JSON.stringify({
					id : $fmtypeVerification.find('#id').val(),
					name : $fmtypeVerification.find('#name').val()
				}),
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dttypeVerification.ajax.reload();
					$mdtypeVerification.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
					
				}
			});
		}
	});
}


function savetypeVerification() {
	if (!$fmtypeVerification.valid())
		return;
	Swal.fire({
		title: '\u00BFEst\u00e1s seguro que desea crear la verificaci\u00F3n?',
		text: 'Esta acci\u00F3n no se puede reversar.',
		...swalDefault
	}).then((result) => {
		if(result.value){
			blockUI();
			$.ajax({
				type : "POST",
				url : getCont() + "admin/typeVerification/" ,
				dataType : "json",
				contentType: "application/json; charset=utf-8",
				timeout : 60000,
				data : JSON.stringify({
					name : $fmtypeVerification.find('#name').val(),
					
				}),
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dttypeVerification.ajax.reload();
					$mdtypeVerification.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
				
				}
			});
		}
	});
}



function deletetypeVerification(index) {
	var obj = $dttypeVerification.row(index).data();
	Swal.fire({
		title: '\u00BFEst\u00e1s seguro que desea eliminar la verificaci\u00F3n?',
		text: 'Esta acci\u00F3n no se puede reversar.',
		...swalDefault
	}).then((result) => {
		if(result.value){
			blockUI();
			$.ajax({
				type : "DELETE",
				url : getCont() + "admin/typeVerification/"+obj.id ,
				timeout : 60000,
				data : {},
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dttypeVerification.ajax.reload();
					$mdtypeVerification.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
					
				}
			});
		}
	});
}

function AddtypeVerification(){
	$fmtypeVerification.validate().resetForm();
	$fmtypeVerification[0].reset();
	$mdtypeVerification.find('#savetypeVerification').show();
	$mdtypeVerification.find('#updatetypeVerification').hide();
	$mdtypeVerification.find('#largeModalLabel').text("Agregar verificaci\u00F3n");
	$mdtypeVerification.modal('show');
}


function closetypeVerification(){
	$mdtypeVerification.modal('hide');
	$fmtypeVerification[0].reset();
}

function inittypeVerificationFormValidation() {
	
	$fmtypeVerification.validate({
		ignore: [],
		rules : {
			'name' : {
				required : true,
				minlength : 1,
				maxlength : 255,
			}
			
		},
		messages : {
			'name' : {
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
