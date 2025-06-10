
var $dtbaseSession;
var $mdbaseSession = $('#baseSessionModal');
var $fmbaseSession = $('#baseSessionModalForm');

$(function() {
	
	
	activeItemMenu("managerbaseSessionItem",true);
	initDataTable();
	tabsBaseSession();
	
	initbaseSessionFormValidation
	
});

function initDataTable() {
	$dtbaseSession = $('#baseSessionTable')
	.DataTable(
			{
				'columnDefs' : [ {
					'visible' : false,
					'targets' : [ 0]
				} ],
				lengthMenu : [ [ 10, 25, 50, -1 ],
					[ '10', '25', '50', 'Mostrar todo' ] ],
					"iDisplayLength" : 10,
					"language" : optionLanguaje,
					"iDisplayStart" : 0,
					"sAjaxSource" : getCont() + "management/baseSession/list",
					"fnServerParams" : function(aoData) {
					},
					"aoColumns" : [
						{
							"mDataProp" : 'id'
						},
						{
							"mDataProp" : 'system.name'
						},
						{
							"mDataProp" : 'ociBastion'
						},
						{
							"mDataProp" : 'ociTargetSources'
						},
						{
							"mDataProp" : 'portSession'
						},
						{
							"mDataProp" : 'timeLife'
						},
						{
							"mDataProp" : 'pemKey'
						},
						{
							"mDataProp" : 'description'
						},
						{
							render : function(data, type, row, meta) {
								var options = '<div class="iconLineC">';

								options += '<a onclick="showbaseSession('
									+ meta.row
									+ ')" title="Editar"><i class="material-icons gris">mode_edit</i></a>';
								options += '<a onclick="deletebaseSession('
									+ meta.row
									+ ')" title="Borrar"><i class="material-icons gris">delete</i></a>';

								options += ' </div>';

								return options;
							}
						} ],
						ordering : false,
			});
}

function showbaseSession(index){
	$fmbaseSession.validate().resetForm();
	$fmbaseSession[0].reset();
	var obj = $dtbaseSession.row(index).data();
	$fmbaseSession.find('#sId').val(obj.id);
	$fmbaseSession.find('#sStatus').val(obj.status);
	$fmbaseSession.find('#sValue').val(obj.value);
	$mdbaseSession.find('#largeModalLabel').text("Editar estado de boton");
	$mdbaseSession.find('#update').show();
	$mdbaseSession.find('#save').hide();
	$mdbaseSession.modal('show');
}
function updatebaseSession() {
	if (!$fmbaseSession.valid())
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
				url : getCont() + "management/baseSessionStatus/" ,
				dataType : "json",
				contentType: "application/json; charset=utf-8",
				timeout : 60000,
				data : JSON.stringify({
					id : $fmbaseSession.find('#sId').val(),
					status : $fmbaseSession.find('#sStatus').val(),
					value : $fmbaseSession.find('#sValue').val(),
				}),
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtbaseSession.ajax.reload();
					$mdbaseSession.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
					
				}
			});
		}
	});
}


function savebaseSession() {
	
	if (!$fmbaseSession.valid())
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
				url : getCont() + "management/baseSessionStatus/" ,
				dataType : "json",
				contentType: "application/json; charset=utf-8",
				timeout : 60000,
				data : JSON.stringify({
					status : $fmbaseSession.find('#sStatus').val(),
					value : $fmbaseSession.find('#sValue').val(),
				}),
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtbaseSession.ajax.reload();
					$mdbaseSession.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
				
				}
			});
		}
	});
}

function deletebaseSession(index) {
	var obj = $dtbaseSession.row(index).data();
	Swal.fire({
		title: '\u00BFEst\u00e1s seguro que desea eliminar el registro?',
		text: 'Esta acci\u00F3n no se puede reversar.',
		...swalDefault
	}).then((result) => {
		if(result.value){
			blockUI();
			$.ajax({
				type : "DELETE",
				url : getCont() + "management/baseSessionStatus/"+obj.id ,
				timeout : 60000,
				data : {},
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtbaseSession.ajax.reload();
					$mdbaseSession.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
					
				}
			});
		}
	});
}
function tabsBaseSession(){
	$mdbaseSession.find('#users').multiSelect({
		selectableHeader: "<div class='custom-header'>Usuarios</div><input type='text' class='search-input filterMS' autocomplete='off' placeholder='Buscar ...'>",
		selectionHeader: "<div class='custom-header'>Usuarios con acceso</div><input type='text' class='search-input filterMS' autocomplete='off' placeholder='Buscar ...'>",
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
			$mdbaseSession.find("#users option[id='" + values + "']").attr("selected", "selected");
		},
		afterDeselect : function(values) {
			$mdbaseSession.find("#users option[id='" + values + "']").removeAttr('selected');
		}
	});

}

function baseSessionAdd(){
	$fmbaseSession.validate().resetForm();
	$fmbaseSession[0].reset();
	$fmbaseSession.find('#sStatus').selectpicker('val',"");
	$fmbaseSession.find('#sValue').selectpicker('val',"");
	$mdbaseSession.find('#save').show();
	$mdbaseSession.find('#update').hide();
	$mdbaseSession.find('#largeModalLabel').text("Agregar Boton Infra");
	$mdbaseSession.modal('show');
}


function closebaseSession(){
	$mdbaseSession.modal('hide');
}


function initbaseSessionFormValidation() {
	$fmbaseSessions.validate({
		rules : {
			
			'sStatus' : {
				required : true,
				minlength : 1,
				maxlength : 100,
			},
			'sValue' : {
				required : true,
				minlength : 1,
				maxlength : 100,
			}
		},
		messages : {
			'sStatus' : {
				required :  "Ingrese un valor",
				minlength : "Ingrese un valor",
				maxlength : "No puede poseer mas de {0} caracteres"
			},
			'sValue' : {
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
