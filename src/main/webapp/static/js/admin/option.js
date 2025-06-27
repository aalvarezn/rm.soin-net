
var $dtoption;
var $mdoption = $('#optionModal');
var $fmOption = $('#optionModalForm');

$(function() {
	activeItemMenu("releaseItem", true);
	initDataTable();
	initOptionFormValidation();
	
});

function initDataTable() {
	 if ($.fn.DataTable.isDataTable('#optionTable')) {
	        $dtoption = $('#optionTable').DataTable();
	        return;
	    }
	$dtoption = $('#optionTable')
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
		"sAjaxSource": getCont() + "admin/option/list",
		"fnServerParams": function(aoData) {
		},
		"aoColumns": [
			{
				"mDataProp": 'id'
			},
			{
				"mDataProp": 'descriptionOption'
			},
			{
				render : function(data, type, row, meta) {
					var options = '<div class="iconLineC">';

					options += '<a onclick="showOption('
						+ meta.row
						+ ')" title="Editar"><i class="material-icons gris">mode_edit</i></a>';
					options += '<a onclick="deleteOption('
						+ meta.row
						+ ')" title="Borrar"><i class="material-icons gris">delete</i></a>';

					options += ' </div>';

					return options;
				}
			}
		],
		ordering: false,
	});
}



function showOption(index){
	$fmOption[0].reset();
	var obj = $dtoption.row(index).data();
	 $fmOption.find('#id').val(obj.id);
     $fmOption.find('#descriptionOption').val(obj.descriptionOption);
	console.log(obj.id);
	$mdoption.find('#largeModalLabel').text("Editar Opciones");
	$mdoption.find('#updateOption').show();
	$mdoption.find('#saveOption').hide();
	$mdoption.modal('show');
}


function updateOption() {
	if (!$fmOption.valid())
		return;
	Swal.fire({
		title: '\u00BFEst\u00e1s seguro que desea actualizar la opci&oacute;n?',
		text: 'Esta acci\u00F3n no se puede reversar.',
		...swalDefault
	}).then((result) => {
		if(result.value){
			blockUI();
			$.ajax({
				type : "PUT",
				url : getCont() + "admin/option/" ,
				dataType : "json",
				contentType: "application/json; charset=utf-8",
				timeout : 60000,
				data : JSON.stringify({
					id : $fmOption.find('#id').val(),
					descriptionOption : $fmOption.find('#descriptionOption').val()
				}),
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtoption.ajax.reload();
					$mdoption.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
					
				}
			});
		}
	});
}


function saveOption() {
	if (!$fmOption.valid())
		return;
	Swal.fire({
		title: '\u00BFEst\u00e1s seguro que desea crear la opci&oacute;n?',
		text: 'Esta acci\u00F3n no se puede reversar.',
		...swalDefault
	}).then((result) => {
		if(result.value){
			blockUI();
			$.ajax({
				type : "POST",
				url : getCont() + "admin/option/" ,
				dataType : "json",
				contentType: "application/json; charset=utf-8",
				timeout : 60000,
				data : JSON.stringify({
					descriptionOption : $fmOption.find('#descriptionOption').val(),
					
				}),
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtoption.ajax.reload();
					$mdoption.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
				
				}
			});
		}
	});
}



function deleteOption(index) {
	var obj = $dtoption.row(index).data();
	Swal.fire({
		title: '\u00BFEst\u00e1s seguro que desea eliminar la opci\u00F3n?',
		text: 'Esta acci\u00F3n no se puede reversar.',
		...swalDefault
	}).then((result) => {
		if(result.value){
			blockUI();
			$.ajax({
				type : "DELETE",
				url : getCont() + "admin/option/"+obj.id ,
				timeout : 60000,
				data : {},
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtoption.ajax.reload();
					$mdoption.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
					
				}
			});
		}
	});
}

function Addoption(){
	$fmOption.validate().resetForm();
	$fmOption[0].reset();
	$mdoption.find('#saveOption').show();
	$mdoption.find('#updateOption').hide();
	$mdoption.find('#largeModalLabel').text("Agregar opci\u00F3n");
	$mdoption.modal('show');
}


function closeOption(){
	$mdoption.modal('hide');
	$fmOption[0].reset();
}

function initOptionFormValidation() {
	
	$fmOption.validate({
		ignore: [],
		rules : {
			'descriptionOption' : {
				required : true,
				minlength : 1,
				maxlength : 255,
			}
			
		},
		messages : {
			'descriptionOption' : {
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
