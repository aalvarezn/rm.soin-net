
var $dtcheckList;
var $mdcheckList = $('#checkListModal');
var $fmcheckList = $('#checkListModalForm');

$(function() {
	activeItemMenu("releaseItem", true);
	initDataTable();
	initcheckListFormValidation();
	
});

function initDataTable() {
	 if ($.fn.DataTable.isDataTable('#checkListTable')) {
	        $dtcheckList = $('#checkListTable').DataTable();
	        return;
	    }
	$dtcheckList = $('#checkListTable')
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
		"sAjaxSource": getCont() + "admin/checkList/list",
		"fnServerParams": function(aoData) {
		},
		"aoColumns": [
			{
				"mDataProp": 'id'
			},
			{
				"mDataProp" : 'descQuestion'
					
			},
			{
				"mDataProp": 'typeVerification.name', 
				"defaultContent": "Sin tipo"
			},
			{
				render : function(data, type, row, meta) {
					var checkLists = '<div class="iconLineC">';

					checkLists += '<a onclick="showcheckList('
						+ meta.row
						+ ')" title="Editar"><i class="material-icons gris">mode_edit</i></a>';
					checkLists += '<a onclick="deletecheckList('
						+ meta.row
						+ ')" title="Borrar"><i class="material-icons gris">delete</i></a>';

					checkLists += ' </div>';

					return checkLists;
				}
			}
		],
		ordering: false,
	});
}



function showcheckList(index){
	$fmcheckList[0].reset();
	var obj = $dtcheckList.row(index).data();
	$fmcheckList.find('#idType').val(obj.idType);
	 $fmcheckList.find('#id').val(obj.id);
     $fmcheckList.find('#descQuestion').val(obj.descQuestion);
     if (obj.typeVerification && obj.typeVerification.id) {
 		$fmcheckList.find('#idType').val(obj.typeVerification.id);
 	} else {
 		$fmcheckList.find('#idType').val('');
 	}
	$mdcheckList.find('#largeModalLabel').text("Editar CheckList");
	$mdcheckList.find('#updatecheckList').show();
	$mdcheckList.find('#savecheckList').hide();
	$mdcheckList.modal('show');
}


function updatecheckList() {
	if (!$fmcheckList.valid())
		return;
	Swal.fire({
		title: '\u00BFEst\u00e1s seguro que desea actualizar la opcion?',
		text: 'Esta acci\u00F3n no se puede reversar.',
		...swalDefault
	}).then((result) => {
		if(result.value){
			blockUI();
			$.ajax({
				type : "PUT",
				url : getCont() + "admin/checkList/" ,
				dataType : "json",
				contentType: "application/json; charset=utf-8",
				timeout : 60000,
				data : JSON.stringify({
					id : $fmcheckList.find('#id').val(),
					descQuestion : $fmcheckList.find('#descQuestion').val(),
					idType : $fmcheckList.find('#idType').val()
				}),
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtcheckList.ajax.reload();
					$mdcheckList.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
					
				}
			});
		}
	});
}


function savecheckList() {
	if (!$fmcheckList.valid())
		return;
	Swal.fire({
		title: '\u00BFEst\u00e1s seguro que desea crear la descripcion?',
		text: 'Esta acci\u00F3n no se puede reversar.',
		...swalDefault
	}).then((result) => {
		if(result.value){
			blockUI();
			$.ajax({
				type : "POST",
				url : getCont() + "admin/checkList/" ,
				dataType : "json",
				contentType: "application/json; charset=utf-8",
				timeout : 60000,
				data : JSON.stringify({
					descQuestion : $fmcheckList.find('#descQuestion').val(),
					idType : $fmcheckList.find('#idType').val()
					
				}),
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtcheckList.ajax.reload();
					$mdcheckList.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
				
				}
			});
		}
	});
}



function deletecheckList(index) {
	var obj = $dtcheckList.row(index).data();
	Swal.fire({
		title: '\u00BFEst\u00e1s seguro que desea eliminar el CheckList?',
		text: 'Esta acci\u00F3n no se puede reversar.',
		...swalDefault
	}).then((result) => {
		if(result.value){
			blockUI();
			$.ajax({
				type : "DELETE",
				url : getCont() + "admin/checkList/"+obj.id ,
				timeout : 60000,
				data : {},
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtcheckList.ajax.reload();
					$mdcheckList.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
					
				}
			});
		}
	});
}

function AddcheckList(){
	$fmcheckList.validate().resetForm();
	$fmcheckList[0].reset();
	$fmcheckList.find('#idType').val('');
	$mdcheckList.find('#savecheckList').show();
	$mdcheckList.find('#updatecheckList').hide();
	$mdcheckList.find('#largeModalLabel').text("Agregar CheckList");
	$mdcheckList.modal('show');
}


function closecheckList(){
	$mdcheckList.modal('hide');
}

function initcheckListFormValidation() {
	
	$fmcheckList.validate({
		ignore: [],
		rules : {
			'descQuestion' : {
				required : true,
				minlength : 1,
				maxlength : 255,
			},
			'idType': {
				required: true
			}
			
		},
		messages : {
			'descQuestion' : {
				required :  "Ingrese un valor",
				minlength : "Ingrese un valor",
				maxlength : "No puede poseer mas de {0} caracteres"
			},
			'idType': {
				required: "Seleccione un valor"
			}
		},
		highlight,
		unhighlight,
		errorPlacement
	});
  }	
