
var $dtbutton;
var $mdbutton = $('#buttonModal');
var $fmbutton = $('#buttonModalForm');
var $dtbuttons;
var $mdbuttons = $('#buttonsModal');
var $fmbuttons = $('#buttonsModalForm');

$(function() {
	
	
	activeItemMenu("managerButtonItem",true);
        $("#colorPicker").spectrum({
            color: "rgbrgb(0, 181, 212)", // Color inicial
            showInput: true,
            preferredFormat: "rgb",
            showPalette: true,
            palette: [
                ['rgb(0, 150, 136)', 'rgb(255, 87, 34)', 'rgb(63, 81, 181)'],
                ['rgb(255, 193, 7)', 'rgb(139, 195, 74)', 'rgb(233, 30, 99)']
            ]
        });
	initDataTable();
	initbuttonFormValidation();
	initbuttonsFormValidation();
	toggleAccountFields();
	refreshTable();
    // Detectar el cambio en el campo "sType"
    $('#sType').change(function() {
        toggleAccountFields();
    });
});
function changeColor(newColor) {
    $("#colorPicker").spectrum("set", newColor);
}
$('#tableFilters #systemId').change(function() {
	$dtbutton.ajax.reload();
});

function refreshTable(){
	$dtbutton.ajax.reload();
}
function initDataTable() {
	$dtbutton = $('#buttonTable')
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
					"processing" : true,
					"serverSide" : true,
					"sAjaxSource" : getCont() + "management/buttonInfra/list",
					"fnServerParams" : function(aoData) {
						aoData.push(
								{"name": "systemId", "value": $('#tableFilters #systemId').children("option:selected").val()}
						);
					},
					"aoColumns" : [
						{
							"mDataProp" : 'id'
						},
						{
							"mDataProp" : 'name'
						},
						{
							"mDataProp" : 'serverName'
						},
						{
							"mDataProp" : 'type'
						},
						{
							"mDataProp" : 'idAccount'
						},
						{
							"mDataProp" : 'region'
						},
						{
							"mDataProp" : 'system.name'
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
function initbuttonsTable(index) {
	if ($dtbuttons != undefined) {
		$dtbuttons.destroy();
	}
	$dtbuttons = $('#dtButtons')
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
					"processing" : true,
					"serverSide" : true,
					"sAjaxSource" : getCont() + "management/buttonInfra/listButtons/"+index,
					"aoColumns" : [
						{
							"mDataProp" : 'id'
						},
						{
							"mDataProp" : 'name'
						},
						{
							"mDataProp" : 'function'
						},
						
						{
					        // Columna para mostrar el input con el color seleccionado
					        "mDataProp": 'color',
					        "render": function(data, type, row, meta) {
					            // Crear un input de tipo text que muestra el color seleccionado como fondo y valor
					            return '<input type="text" id="colorPickerSelected" value="' + data + '" style="background-color: ' + data + '; width: 100px; color: white; border: none; text-align: center;" readonly />';
					        }
					    },
						{
							"mDataProp" : 'description'
						},
						{
							render : function(data, type, row, meta) {
								var options = '<div class="iconLineC">';

								options += '<a onclick="showbuttons('
									+ meta.row
									+ ')" title="Editar"><i class="material-icons gris">mode_edit</i></a>';
								options += '<a onclick="deletebuttonAction('
									+ meta.row
									+ ')" title="Borrar"><i class="material-icons gris">delete</i></a>';

								options += ' </div>';

								return options;
							}
						} ],
						ordering : false,
			});
}

function showbuttons(index){
	var idButton=$fmbuttons.find('#idButton').val();
	
	$fmbuttons.validate().resetForm();
	$fmbuttons[0].reset();
	var obj = $dtbuttons.row(index).data();
	$fmbuttons.find('#sId').val(obj.id);
	$fmbuttons.find('#sName').val(obj.name);
	$fmbuttons.find('#sFunction').val(obj.function);
	$fmbuttons.find('#idButton').val(idButton);
	changeColor(obj.color);
	$mdbuttons.find('#largeModalLabel').text("Editar Boton Infra");
	$fmbuttons.find('#sDescription').val(obj.description);
	$mdbuttons.find('#update').show();
	$mdbuttons.find('#save').hide();
	
}

function showbutton(index){
	$fmbutton.validate().resetForm();
	$fmbutton[0].reset();
	var obj = $dtbutton.row(index).data();
	$fmbutton.find('#sId').val(obj.id);
	$fmbutton.find('#sName').val(obj.name);
	$fmbutton.find('#sServerName').val(obj.serverName);
	$fmbutton.find('#sIdAccount').val(obj.idAccount);
	$fmbutton.find('#sRegion').val(obj.region);
	$fmbutton.find('#sAK').val(obj.accessKey);
	$fmbutton.find('#sSK').val(obj.secretKey);
	$fmbutton.find('#ociId').val(obj.ociId);
	$fmbutton.find('#functionVerificationOn').val(obj.functionVerificationOn);
	$fmbutton.find('#functionVerificationOff').val(obj.functionVerificationOff);
	$mdbutton.find('#largeModalLabel').text("Editar Boton Infra");
	$fmbutton.find('#functionOnId').selectpicker('val',obj.buttonOn.id);
	$fmbutton.find('#functionOffId').selectpicker('val',obj.buttonOff.id);
	$fmbutton.find('#systemId').selectpicker('val',obj.system.id);
	$fmbutton.find('#sType').selectpicker('val',obj.type);
	$fmbutton.find('#sTypeOCI').selectpicker('val',obj.typeOci);
	$fmbutton.find('#functionOffId').selectpicker('refresh');
	$fmbutton.find('#functionOnId').selectpicker('refresh');
	$fmbutton.find('#systemId').selectpicker('refresh');
	$fmbutton.find('#sTypeOCI').selectpicker('refresh');
	$fmbutton.find('#sType').selectpicker('refresh');
	toggleAccountFields();
	$('#systemId').prop('disabled', true);
	$mdbutton.find('#update').show();
	$mdbutton.find('#save').hide();
	$mdbutton.modal('show');
}
function updatebuttons() {
	var selectedColor = $("#colorPicker").spectrum("get").toRgbString();
	
	if (!$fmbuttons.valid())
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
				url : getCont() + "management/buttonInfra/updateButtons" ,
				dataType : "json",
				contentType: "application/json; charset=utf-8",
				timeout : 60000,
				data : JSON.stringify({
					id : $fmbuttons.find('#sId').val(),
					name : $fmbuttons.find('#sName').val(),
					buttonId :$fmbuttons.find('#idButton').val(),
					function : $fmbuttons.find('#sFunction').val(),
					description:$fmbuttons.find('#sDescription').val(),
					color:selectedColor,
				}),
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtbuttons.ajax.reload();
					$mdbuttons.find('#largeModalLabel').text("Agregar Boton Infra");
					var idButton=$fmbuttons.find('#idButton').val();
					$fmbuttons.validate().resetForm();
					$fmbuttons[0].reset();
					$fmbuttons.find('#idButton').val(idButton);
					$mdbuttons.find('#save').show();
					$mdbuttons.find('#update').hide();
					changeColor("rgbrgb(0, 181, 212)");
				},
				error : function(x, t, m) {
					unblockUI();
					
				}
			});
		}
	});
}

function updatebutton() {
	if (!$fmbutton.valid())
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
				url : getCont() + "management/buttonInfra/" ,
				dataType : "json",
				contentType: "application/json; charset=utf-8",
				timeout : 60000,
				data : JSON.stringify({
					id : $fmbutton.find('#sId').val(),
					name : $fmbutton.find('#sName').val(),
					serverName : $fmbutton.find('#sServerName').val(),
					idAccount : $fmbutton.find('#sIdAccount').val(),
					region : $fmbutton.find('#sRegion').val(),
					type : $fmbutton.find('#sType').val(),
					secretKey : $fmbutton.find('#sSK').val(),
					accessKey : $fmbutton.find('#sAK').val(),
					systemId :$fmbutton.find('#systemId').val(),
					functionOnId :$fmbutton.find('#functionOnId').val(),
					functionOffId :$fmbutton.find('#functionOffId').val(),
					functionVerificationOn :$fmbutton.find('#functionVerificationOn').val(),
					functionVerificationOff :$fmbutton.find('#functionVerificationOff').val(),
					typeOci: $fmbutton.find('#sTypeOCI').val(),
					ociId: $fmbutton.find('#ociId').val(),
				}),
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtbutton.ajax.reload();
					$mdbutton.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
					
				}
			});
		}
	});
}


function savebutton() {
	
	if (!$fmbutton.valid())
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
				url : getCont() + "management/buttonInfra/" ,
				dataType : "json",
				contentType: "application/json; charset=utf-8",
				timeout : 60000,
				data : JSON.stringify({
					name : $fmbutton.find('#sName').val(),
					serverName : $fmbutton.find('#sServerName').val(),
					idAccount : $fmbutton.find('#sIdAccount').val(),
					region : $fmbutton.find('#sRegion').val(),
					type : $fmbutton.find('#sType').val(),
					secretKey : $fmbutton.find('#sSK').val(),
					accessKey : $fmbutton.find('#sAK').val(),
					systemId :$fmbutton.find('#systemId').val(),
					functionOnId :$fmbutton.find('#functionOnId').val(),
					functionOffId :$fmbutton.find('#functionOffId').val(),
					functionVerificationOn :$fmbutton.find('#functionVerificationOn').val(),
					functionVerificationOff :$fmbutton.find('#functionVerificationOff').val(),
					typeOci: $fmbutton.find('#sTypeOCI').val(),
					ociId: $fmbutton.find('#ociId').val(),
				}),
				success : function(response) {
					unblockUI();
					if(response.status==="error"){
						notifyMs(response.message, response.status)
					}else{
						notifyMs(response.message, response.status)
						$dtbutton.ajax.reload();
						$mdbutton.modal('hide');
					}
					
				},
				error : function(x, t, m) {
					unblockUI();
				
				}
			});
		}
	});
}
function savebuttons() {
	 var selectedColor = $("#colorPicker").spectrum("get").toRgbString();
	if (!$fmbuttons.valid())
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
				url : getCont() + "management/buttonInfra/saveButtons" ,
				dataType : "json",
				contentType: "application/json; charset=utf-8",
				timeout : 60000,
				data : JSON.stringify({
					name : $fmbuttons.find('#sName').val(),
					function : $fmbuttons.find('#sFunction').val(),
					buttonId : $fmbuttons.find('#idButton').val(),
					color : selectedColor,
					description:$fmbuttons.find('#sDescription').val(),
				}),
				success : function(response) {
					unblockUI();
					if(response.status==="error"){
						notifyMs(response.message, response.status)
					}else{
						notifyMs(response.message, response.status)
						$dtbuttons.ajax.reload();
						var idButton= $fmbuttons.find('#idButton').val();
						$fmbuttons.validate().resetForm();
						$fmbuttons[0].reset();
						changeColor("rgbrgb(0, 181, 212)");
						
					}
					
				},
				error : function(x, t, m) {
					unblockUI();
				
				}
			});
		}
	});
}
function deletebutton(index) {
	var obj = $dtbutton.row(index).data();
	Swal.fire({
		title: '\u00BFEst\u00e1s seguro que desea eliminar el registro?',
		text: 'Esta acci\u00F3n no se puede reversar.',
		...swalDefault
	}).then((result) => {
		if(result.value){
			blockUI();
			$.ajax({
				type : "DELETE",
				url : getCont() + "management/buttonInfra/"+obj.id ,
				timeout : 60000,
				data : {},
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtbutton.ajax.reload();
					$mdbutton.modal('hide');
				},
				error : function(x, t, m) {
					unblockUI();
					
				}
			});
		}
	});
}

function deletebuttonAction(index) {
	var obj = $dtbuttons.row(index).data();
	Swal.fire({
		title: '\u00BFEst\u00e1s seguro que desea eliminar el registro?',
		text: 'Esta acci\u00F3n no se puede reversar.',
		...swalDefault
	}).then((result) => {
		if(result.value){
			blockUI();
			$.ajax({
				type : "DELETE",
				url : getCont() + "management/buttonInfra/deleteButton/"+obj.id ,
				timeout : 60000,
				data : {},
				success : function(response) {
					unblockUI();
					notifyMs(response.message, response.status)
					$dtbuttons.ajax.reload();
					
				},
				error : function(x, t, m) {
					unblockUI();
					
				}
			});
		}
	});
}
function toggleAccountFields() {
    var selectedType = $('#sType').val();
    if (selectedType == 'AWS') {
    	console.log("aws");
        // Ocultar campos si el tipo seleccionado no es AWS
        $('.account-info').hide();
        $('.account-oci').hide();
        $('.account-nooci-aws-huawei').show();
    } else if(selectedType=='HUAWEI'){
    	
        // Mostrar campos si el tipo seleccionado es HUAWEI
        $('.account-info').show();
        $('.account-oci').hide();
        $('.account-nooci-aws-huawei').show();
    }else if(selectedType=='OCI'){
    	 // Mostrar campos si el tipo seleccionado es OCI
        $('.account-oci').show();
        $('.account-nooci').hide();
        $('.account-nooci-aws-huawei').hide();
    }
}

function addbutton(){
	$fmbutton.validate().resetForm();
	$fmbutton[0].reset();
	 $('#sType').val('AWS'); 
     $('#sType').selectpicker('refresh');
     $('#sType').val('COMPUTE'); 
     $fmbutton.find('#sTypeOCI').selectpicker('refresh');
	toggleAccountFields();
	$fmbutton.find('#systemId').selectpicker('val',"");
	$fmbutton.find('#functionOffId').selectpicker('val',"");
	$fmbutton.find('#functionOnId').selectpicker('val',"");
	$fmbutton.find('#systemId').selectpicker('refresh');
	$fmbutton.find('#sServerName').val("");
	$fmbutton.find('#sTypeOCI').selectpicker('refresh');
	$fmbutton.find('#functionOffId').selectpicker('refresh');
	$fmbutton.find('#functionOnId').selectpicker('refresh');
	$mdbutton.find('#save').show();
	$mdbutton.find('#update').hide();
	$mdbutton.find('#largeModalLabel').text("Agregar Boton Infra");
	$('#systemId').prop('disabled', false);
	$mdbutton.modal('show');
}
function addbuttons(index){
	$fmbuttons.find('#idButton').val(index);
	
	initbuttonsTable(index);
	$('#dtButtons').DataTable().ajax.reload(function() {
		unblockUI();
	});
	
	$fmbuttons.validate().resetForm();
	$fmbuttons[0].reset();
	changeColor("rgbrgb(0, 181, 212)");
	$mdbuttons.find('#save').show();
	$mdbuttons.find('#update').hide();
	$mdbuttons.find('#largeModalLabel').text("Agregar Boton Infra");
	$('#systemId').prop('disabled', false);
	$mdbuttons.modal('show');
}

function closebutton(){
	$mdbutton.modal('hide');
}

function closebuttons(){
	$mdbuttons.modal('hide');
}
function initbuttonsFormValidation() {
	$fmbuttons.validate({
		rules : {
			'sFunction' : {
				required : true,
				minlength : 1,
				maxlength : 20,
			},
			'sName' : {
				required : true,
				minlength : 1,
				maxlength : 20,
			},
			'sDescription' : {
				required : true,
				minlength : 1,
				maxlength : 100,
			}
		},
		messages : {
			'sFunction' : {
				required :  "Ingrese un valor",
				minlength : "Ingrese un valor",
				maxlength : "No puede poseer mas de {0} caracteres"
			},
			'sName' : {
				required :  "Ingrese un valor",
				minlength : "Ingrese un valor",
				maxlength : "No puede poseer mas de {0} caracteres"
			},
			'sDescription' : {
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
function initbuttonFormValidation() {
	$fmbutton.validate({
		rules : {
			'sRegion' : {
				required : true,
				minlength : 1,
				maxlength : 20,
			},
			'sName' : {
				required : true,
				minlength : 1,
				maxlength : 20,
			},
			'sDescription' : {
				minlength : 1,
				maxlength : 100,
			},
			'systemId':{
				required:true
			}
			,
	        'sIdAccount': {
	            required: function() {
	                // Requerido solo si el tipo es HUAWEI
	                return $('#sType').val() === 'HUAWEI';
	            },
	            minlength: 1,
	            maxlength: 100
	        },
	        'sAK': {
	            required: function() {
	                // Requerido solo si el tipo es HUAWEI
	                return $('#sType').val() === 'HUAWEI';
	            },
	            minlength: 1,
	            maxlength: 100
	        },
	        'sSK': {
	            required: function() {
	                // Requerido solo si el tipo es HUAWEI
	                return $('#sType').val() === 'HUAWEI';
	            },
	            minlength: 1,
	            maxlength: 100
	        },
	        'ociId': {
	            required: function() {
	                // Requerido solo si el tipo es OCI
	                return $('#sType').val() === 'OCI';
	            },
	            minlength: 1,
	            maxlength: 100
	        }
		},
		messages : {
	
			'sName' : {
				required :  "Ingrese un valor",
				minlength : "Ingrese un valor",
				maxlength : "No puede poseer mas de {0} caracteres"
			},
			'sDescription' : {
				minlength : "Ingrese un valor",
				maxlength : "No puede poseer mas de {0} caracteres"
			},
			'systemId':{
				required :  "Ingrese un valor",
				 remote: "Este ID ya esta en uso. Por favor, elija otro."
			},
			'sRegion': {
	            required: "Ingrese un valor",
	            minlength: "Ingrese un valor válido",
	            maxlength: "No puede poseer más de {0} caracteres"
	        },
	        'sIdAccount': {
	            required: "Ingrese un valor",
	            minlength: "Ingrese un valor válido",
	            maxlength: "No puede poseer más de {0} caracteres"
	        },
	        'sAK': {
	            required: "Ingrese un valor",
	            minlength: "Ingrese un valor válido",
	            maxlength: "No puede poseer más de {0} caracteres"
	        },
	        'sSK': {
	            required: "Ingrese un valor",
	            minlength: "Ingrese un valor válido",
	            maxlength: "No puede poseer más de {0} caracteres"
	        },
	        'ociId': {
	            required: "Ingrese un valor",
	            minlength: "Ingrese un valor válido",
	            maxlength: "No puede poseer más de {0} caracteres"
	        }
		},
		highlight,
		unhighlight,
		errorPlacement
	});
}