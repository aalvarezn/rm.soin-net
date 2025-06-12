
var $dtbaseSession;
var $mdbaseSession = $('#baseSessionModal');
var $fmbaseSession = $('#baseSessionModalForm');

$(function() {
	
	
	activeItemMenu("managerbaseSessionItem",true);
	initDataTable();
	tabsBaseSession();
	
	initbaseSessionFormValidation();
	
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
	$fmbaseSession.find('#sSystemId').selectpicker('val',obj.system.id);
	$fmbaseSession.find('#sSystemId').selectpicker('refresh');
	$fmbaseSession.find('#ociBastion').val(obj.ociBastion);
	$fmbaseSession.find('#ociTargetSources').val(obj.ociTargetSources);
	$fmbaseSession.find('#portSession').val(obj.portSession);
	$fmbaseSession.find('#timeLife').val(obj.timeLife);
	$fmbaseSession.find('#pemKey').val(obj.pemKey);
	$fmbaseSession.find('#description').val(obj.description);
	console.log(obj.system);
	var users = [];
	for (var i = 0, l = obj.users.length; i < l; i++){
		$mdbaseSession.find('#users option').each(
				function(index, element) {
					if (element.id == obj.users[i].id) {
						users.push((obj.users[i].id).toString());
					}
				});}
	$mdbaseSession.find('#users').multiSelect('select', users);	
	$mdbaseSession.find('#largeModalLabel').text("Editar Sesion");
	$mdbaseSession.find('#update').show();
	$mdbaseSession.find('#save').hide();
	$mdbaseSession.modal('show');
}


function updatebaseSession() {
	let users = getSelectIds($mdbaseSession, "#users");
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
				url : getCont() + "management/baseSession/" ,
				dataType : "json",
				contentType: "application/json; charset=utf-8",
				timeout : 60000,
				data : JSON.stringify({
					id : $fmbaseSession.find('#sId').val(),
					systemId : $fmbaseSession.find('#sSystemId').val(),
					ociBastion : $fmbaseSession.find('#ociBastion').val(),
					ociTargetSources : $fmbaseSession.find('#ociTargetSources').val(),
					portSession : $fmbaseSession.find('#portSession').val(),
					timeLife : $fmbaseSession.find('#timeLife').val(),
					pemKey : $fmbaseSession.find('#pemKey').val(),
					description : $fmbaseSession.find('#description').val(),
					usersId : JSON.stringify(users),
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
	let users = getSelectIds($mdbaseSession, "#users");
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
				url : getCont() + "management/baseSession/" ,
				dataType : "json",
				contentType: "application/json; charset=utf-8",
				timeout : 60000,
				data : JSON.stringify({
					systemId : $fmbaseSession.find('#sSystemId').val(),
					ociBastion : $fmbaseSession.find('#ociBastion').val(),
					ociTargetSources : $fmbaseSession.find('#ociTargetSources').val(),
					portSession : $fmbaseSession.find('#portSession').val(),
					timeLife : $fmbaseSession.find('#timeLife').val(),
					pemKey : $fmbaseSession.find('#pemKey').val(),
					description : $fmbaseSession.find('#description').val(),
					usersId : JSON.stringify(users),
					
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

function getSelectIds(form, name){
	let list = [];
	form.find(name).children("option:selected").each(function(j) {
		list.push(Number($(this).attr('id')));
	});
	return list;
 
}

function deletebaseSession(index) {
	var obj = $dtbaseSession.row(index).data();
	Swal.fire({
		title: '\u00BFEst\u00e1s seguro que desea eliminar la sesion?',
		text: 'Esta acci\u00F3n no se puede reversar.',
		...swalDefault
	}).then((result) => {
		if(result.value){
			blockUI();
			$.ajax({
				type : "DELETE",
				url : getCont() + "management/baseSession/"+obj.id ,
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
	$fmbaseSession.find('#sSystemId').selectpicker('val',"");
	$mdbaseSession.find('#users option').removeAttr('selected');
	$mdbaseSession.find('#users').multiSelect("refresh");
	$mdbaseSession.find('#save').show();
	$mdbaseSession.find('#update').hide();
	$mdbaseSession.find('#largeModalLabel').text("Agregar sesion");
	$mdbaseSession.modal('show');
}


function closebaseSession(){
	$mdbaseSession.modal('hide');
}


function initbaseSessionFormValidation() {
	
	$fmbaseSession.validate({
		rules : {
			
			'sSystemId' : {
				required : true,
			},
			'pemKey' : {
				required : true,
				minlength : 1,
				maxlength : 100,
			},
			'ociBastion' : {
				required : true,
				minlength : 1,
				maxlength : 100,
			},
			'portSession' : {
				required : true,
				minlength : 1,
				maxlength : 10,
			},
			'ociTargetSources' : {
				required : true,
				minlength : 1,
				maxlength : 255,
			},
			'timeLife' : {
				required: true,
				number: true,
				min: 0,
				max: 3
				
			},
			'description' : {
				required : true,
				minlength : 1,
				maxlength : 255,
				
			}
			
		},
		messages : {
			'sSystemId' : {
				required :  "Ingrese un valor",
			
			},
			'ociBastion' : {
				required :  "Ingrese un valor",
				minlength : "Ingrese un valor",
				maxlength : "No puede poseer mas de {0} caracteres"
			},
			'ociTargetSources' : {
				required :  "Ingrese un valor",
				minlength : "Ingrese un valor",
				maxlength : "No puede poseer mas de {0} caracteres"
			},
			'portSession' : {
				required :  "Ingrese un valor",
				minlength : "Ingrese un valor",
				maxlength : "No puede poseer mas de {0} caracteres"
			},
			'timeLife' : {
				required: "Ingrese un valor",
				number: "Ingrese un número válido",
				min: "No se permiten números negativos",
				max: "El valor no puede ser mayor a 3"
			},
			'pemKey' : {
				required :  "Ingrese un valor",
			},
			'description' : {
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
