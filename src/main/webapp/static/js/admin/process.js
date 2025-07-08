var $dtprocess;
var $mdprocess = $('#processModal');
var $fmprocess = $('#processModalForm');

$(function () {
	activeItemMenu("releaseItem", true);
	initDataTable();
	initProcessFormValidation();
});

function initDataTable() {
	if ($.fn.DataTable.isDataTable('#processTable')) {
		$dtprocess = $('#processTable').DataTable();
		return;
	}
	$dtprocess = $('#processTable').DataTable({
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
		"sAjaxSource": getCont() + "admin/process/list",
		"sAjaxDataProp": "data",
		"aoColumns": [
			{ "mDataProp": 'id' },
			{ "mDataProp": 'name' },
			{ "mDataProp": 'description' },
			 { 
			      "mDataProp": 'status',
			      "render": function(data, type, row) {
			          return data ? 'Activo' : 'Inactivo';
			 }
			 },
			{
				render: function (data, type, row, meta) {
					var options = '<div class="iconLineC">';
					options += '<a onclick="showProcess(' + meta.row + ')" title="Editar"><i class="material-icons gris">mode_edit</i></a>';
					options += '<a onclick="deleteProcess(' + meta.row + ')" title="Borrar"><i class="material-icons gris">delete</i></a>';
					options += '</div>';
					return options;
				}
			}
		],
		ordering: false
	});
}

function showProcess(index) {
	$fmprocess[0].reset();
	$fmprocess.validate().resetForm();
	var obj = $dtprocess.row(index).data();
	$fmprocess.find('#id').val(obj.id);
	$fmprocess.find('#description').val(obj.description);
	$fmprocess.find('#name').val(obj.name);
	 $fmprocess.find('#status').prop('checked', obj.status); 
	console.log(obj.id);
	$mdprocess.find('#largeModalLabel').text("Editar proceso");
	$mdprocess.find('#updateProcess').show();
	$mdprocess.find('#saveProcess').hide();
	$mdprocess.modal('show');
}

function updateProcess() {
	if (!$fmprocess.valid())
		return;
	Swal.fire({
		title: '\u00BFEst\u00e1s seguro que desea actualizar el proceso?',
		text: 'Esta acci\u00F3n no se puede reversar.',
		...swalDefault
	}).then((result) => {
		if(result.value){
			blockUI();
			$.ajax({
				type : "PUT",
				url : getCont() + "admin/process/" ,
				dataType : "json",
				contentType: "application/json; charset=utf-8",
				timeout : 60000,
				data : JSON.stringify({
					id : $fmprocess.find('#id').val(),
					description : $fmprocess.find('#description').val(),
					status: $fmprocess.find('#status').is(':checked'),
					name : $fmprocess.find('#name').val()
				}),
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtprocess.ajax.reload();
					$mdprocess.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
					
				}
			});
		}
	});
}

function saveProcess() {
	if (!$fmprocess.valid())
		return;
	Swal.fire({
		title: '\u00BFEst\u00e1s seguro que desea actualizar el proceso?',
		text: 'Esta acci\u00F3n no se puede reversar..',
		...swalDefault
	}).then((result) => {
		if (result.value) {
			blockUI();
			$.ajax({
				type: "POST",
				url: getCont() + "admin/process/",
				dataType: "json",
				contentType: "application/json; charset=utf-8",
				timeout: 60000,
				data: JSON.stringify({
					status : $fmprocess.find('#status').is(':checked'),
					description: $fmprocess.find('#description').val(),
					name: $fmprocess.find('#name').val()
				}),
				success: function (response) {
					unblockUI();
					notifyMs(response.message, response.status);
					$dtprocess.ajax.reload();
					$mdprocess.modal('hide');
				},
				error: function (x, t, m) {
					unblockUI();
				}
			});
		}
	});
}

function deleteProcess(index) {
	var obj = $dtprocess.row(index).data();
	Swal.fire({
		title: '\u00BFEst\u00e1s seguro que desea actualizar el proceso?',
		text: 'Esta acci\u00F3n no se puede reversar.',
		...swalDefault
	}).then((result) => {
		if (result.value) {
			blockUI();
			$.ajax({
				type: "DELETE",
				url: getCont() + "admin/process/" + obj.id,
				timeout: 60000,
				success: function (response) {
					unblockUI();
					notifyMs(response.message, response.status);
					$dtprocess.ajax.reload();
					$mdprocess.modal('hide');
				},
				error: function (x, t, m) {
					unblockUI();
				}
			});
		}
	});
}

function AddProcess() {
	$fmprocess.validate().resetForm();
	$fmprocess[0].reset();
	$mdprocess.find('#saveProcess').show();
	$mdprocess.find('#updateProcess').hide();
	$mdprocess.find('#largeModalLabel').text("Agregar proceso");
	$mdprocess.modal('show');
}

function closeProcess() {
	$mdprocess.modal('hide');
	$fmprocess[0].reset();
}

function initProcessFormValidation() {
	$fmprocess.validate({
		ignore: [],
		rules: {
			'description': {
				required: true,
				minlength: 1,
				maxlength: 255
			},
			'name': {
				required: true,
				minlength: 1,
				maxlength: 255
			}
		},
		messages: {
			'description': {
				required: "Ingrese un valor",
				minlength: "Ingrese un valor",
				maxlength: "No puede poseer más de {0} caracteres"
			},
			'name': {
				required: "Ingrese un valor",
				minlength: "Ingrese un valor",
				maxlength: "No puede poseer más de {0} caracteres"
			}
		},
		highlight,
		unhighlight,
		errorPlacement
	});
}
