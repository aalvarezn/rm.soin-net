var $dtmoduleOperation;
var $mdmoduleOperation = $('#moduleOperationModal');
var $fmmoduleOperation = $('#moduleOperationModalForm');

$(function () {
	activeItemMenu("releaseItem", true);
	initDataTable();
	initmoduleOperationFormValidation();
	tabsmoduleOperation();
});

function initDataTable() {
	if ($.fn.DataTable.isDataTable('#moduleOperationTable')) {
		$dtmoduleOperation = $('#moduleOperationTable').DataTable();
		return;
	}
	$dtmoduleOperation = $('#moduleOperationTable').DataTable({
		'columnDefs': [{ 'visible': false, 'targets': [0] }],
		lengthMenu: [[10, 25, 50, -1], ['10', '25', '50', 'Mostrar todo']],
		iDisplayLength: 10,
		language: optionLanguaje,
		iDisplayStart: 0,
		sAjaxSource: getCont() + "admin/moduleOperation/list",
		sAjaxDataProp: "data",
		aoColumns: [
			{ mDataProp: 'id' },
			{ mDataProp: 'name' },
			{ mDataProp: 'description' },
			{ 
				mDataProp: 'status',
				render: (data) => data ? 'Activo' : 'Inactivo'
			},
			{
				render : function(data, type, row, meta) {
					var options = '<div class="iconLineC">';

					options += '<a onclick="showmoduleOperation('
						+ meta.row
						+ ')" title="Editar"><i class="material-icons gris">mode_edit</i></a>';
					options += '<a onclick="deletemoduleOperation('
						+ meta.row
						+ ')" title="Borrar"><i class="material-icons gris">delete</i></a>';

					options += ' </div>';

					return options;

				}
			}
		],
		ordering: false
	});
}

function showmoduleOperation(index) {
	$fmmoduleOperation[0].reset();
	$fmmoduleOperation.validate().resetForm();
	let obj = $dtmoduleOperation.row(index).data();
	var processes = [];
	
	$fmmoduleOperation.find('#id').val(obj.id);
	$fmmoduleOperation.find('#description').val(obj.description);
	$fmmoduleOperation.find('#name').val(obj.name);
	$fmmoduleOperation.find('#status').prop('checked', obj.status);

	if (obj.processList) {
		let ids = obj.processList.map(p => p.id);
		$('#processes').val(ids).multiSelect('refresh');
	}

	$mdmoduleOperation.find('#largeModalLabel').text("Editar proceso");
	$mdmoduleOperation.find('#updatemoduleOperation').show();
	$mdmoduleOperation.find('#savemoduleOperation').hide();
	$mdmoduleOperation.modal('show');
}

function updatemoduleOperation() {
	if (!$fmmoduleOperation.valid()) return;

	Swal.fire({
		title: '\u00BFEst\u00e1 seguro que desea actualizar el m\u00F3dulo?',
		text: 'Esta acci\u00F3n no se puede reversar.',
		...swalDefault
	}).then((result) => {
		if (result.value) {
			blockUI();
			$.ajax({
				type: "PUT",
				url: getCont() + "admin/moduleOperation/" + $fmmoduleOperation.find('#id').val(),
				dataType: "json",
				contentType: "application/json; charset=utf-8",
				timeout: 60000,
				data: JSON.stringify({
					id: $fmmoduleOperation.find('#id').val(),
					description: $fmmoduleOperation.find('#description').val(),
					status: $fmmoduleOperation.find('#status').is(':checked'),
					name: $fmmoduleOperation.find('#name').val(),
					processId: $('#processes').val()
				}),
				success: function (response) {
					unblockUI();
					notifyMs(response.message, response.status);
					$dtmoduleOperation.ajax.reload();
					$mdmoduleOperation.modal('hide');
				},
				error: function () {
					unblockUI();
				}
			});
		}
	});
}

function savemoduleOperation() {
	if (!$fmmoduleOperation.valid()) return;

	Swal.fire({
		title: '\u00BFEst\u00e1s seguro que desea crear el m\u00F3dulo?',
		text: 'Esta accion no se puede reversar.',
		...swalDefault
	}).then((result) => {
		if (result.value) {
			blockUI();
			$.ajax({
				type: "POST",
				url: getCont() + "admin/moduleOperation/",
				dataType: "json",
				contentType: "application/json; charset=utf-8",
				timeout: 60000,
				data: JSON.stringify({
					status: $fmmoduleOperation.find('#status').is(':checked'),
					description: $fmmoduleOperation.find('#description').val(),
					name: $fmmoduleOperation.find('#name').val(),
					processId: $('#processes').val()
				}),
				success: function (response) {
					unblockUI();
					notifyMs(response.message, response.status);
					$dtmoduleOperation.ajax.reload();
					$mdmoduleOperation.modal('hide');
				},
				error: function () {
					unblockUI();
				}
			});
		}
	});
}
function getSelectIds(form, name){
	let list = [];
	form.find(name).children("option:selected").each(function(j) {
		list.push(Number($(this).attr('id')));
	});
	return list;
 
}
function tabsmoduleOperation(){
	$mdmoduleOperation.find('#processes').multiSelect({
		selectableHeader: "<div class='custom-header'>Procesos</div><input type='text' class='search-input filterMS' autocomplete='off' placeholder='Buscar ...'>",
		selectionHeader: "<div class='custom-header'>Procesos Agregados</div><input type='text' class='search-input filterMS' autocomplete='off' placeholder='Buscar ...'>",
		afterInit: function(ms){
			var that = this,
			$selectableSearch = that.$selectableUl.prev(),
			$selectionSearch = that.$selectionUl.prev(),
			selectableSearchString = '#'+that.$container.attr('id')+' .ms-elem-selectable:not(.ms-selected)',
			selectionSearchString = '#'+that.$container.attr('id')+' .ms-elem-selection.ms-selected';

			that.qs1 = $selectableSearch.quicksearch(selectableSearchString)
			.on('keydown', function(e){
				if (e.which === 40){
					that.$selectableUl.focus();
					return false;
				}
			});

			that.qs2 = $selectionSearch.quicksearch(selectionSearchString)
			.on('keydown', function(e){
				if (e.which == 40){
					that.$selectionUl.focus();
					return false;
				}
			});
		},
		afterSelect : function(values) {
			$mdmoduleOperation.find("#processes option[id='" + values + "']").attr("selected", "selected");
		},
		afterDeselect : function(values) {
			$mdmoduleOperation.find("#processes option[id='" + values + "']").removeAttr('selected');
		}
	});

}
function deletemoduleOperation(index) {
	let obj = $dtmoduleOperation.row(index).data();
	Swal.fire({
		title: '\u00BFEst\u00e1 seguro que desea eliminnar el m\u00F3dulo?',
		text: 'Esta acci\u00F3n no se puede reversar.',
		...swalDefault
	}).then((result) => {
		if (result.value) {
			blockUI();
			$.ajax({
				type: "DELETE",
				url: getCont() + "admin/moduleOperation/" + obj.id,
				timeout: 60000,
				success: function (response) {
					unblockUI();
					notifyMs(response.message, response.status);
					$dtmoduleOperation.ajax.reload();
					$mdmoduleOperation.modal('hide');
				},
				error: function () {
					unblockUI();
				}
			});
		}
	});
}

function AddmoduleOperation() {
	$fmmoduleOperation.validate().resetForm();
	$fmmoduleOperation[0].reset();
	$('#processes').val([]).multiSelect('refresh');
	
	$mdmoduleOperation.find('.nav-tabs a[href="#tabInfo"]').tab('show');

	$mdmoduleOperation.find('#savemoduleOperation').show();
	$mdmoduleOperation.find('#updatemoduleOperation').hide();
	$mdmoduleOperation.find('#largeModalLabel').text("Agregar proceso");
	$mdmoduleOperation.modal('show');
}

function closemoduleOperation() {
	$mdmoduleOperation.modal('hide');
	$fmmoduleOperation[0].reset();
	$('#processes').val([]).multiSelect('refresh');
}

function initmoduleOperationFormValidation() {
	$fmmoduleOperation.validate({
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
			},
			'processes': {
				required: true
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
			},
			'processes': {
				required: "Seleccione al menos un proceso"
			}
		},
		highlight,
		unhighlight,
		errorPlacement
	});
}
