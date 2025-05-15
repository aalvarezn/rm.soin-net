var $dtButtonInfra;
var $dtbutton;
var $mdbuttonsInfra = $('#buttonsInfraModal');
var $fmbuttonsInfra = $('#buttonsInfraModalForm');
var $formChangeStatus = $('#changeStatusForm');
var $formChangeUser = $('#changeUserForm');
var $trackingRequestForm = $('#trackingRequestForm');
var switchStatus=false;
const buttonStates = {
	    '2': { class: 'btn-danger', tooltip: 'Apagar servidor' },
	    '0': { class: 'btn-purple', tooltip: 'El bot\u00F3n no se a activado' }, // Clase morada con letras blancas
	    '1': { class: 'btn-success', tooltip: 'Encender servidor' },
	    '-1': { class: 'btn-warning', tooltip: 'Hubo un error, por favor cont\u00E1ctese con un administrador' },
	    '3': { class: 'btn-info', tooltip: 'El bot\u00F3n est\u00E1 procesando...' }
	};

$(document).ready(function() {
	// initImpactFormValidation
	activeItemMenu("buttonInfraItem");
	
	checkButtonStates();
	//initButtonTable();
	// Revisión del estado cada minuto
	setInterval(checkButtonStates, 30000); // 60,000 ms = 1 min
});

$('#tableFilters #systemId').change(function() {
	$dtButtonInfra.ajax.reload();
});

function refreshTable(){
	$dtButtonInfra.ajax.reload();
}
function checkButtonStates(){
	 const buttonElements = document.querySelectorAll('#divButtons button.btn[type="button"]');
	 
	    const buttonObjects = [];
	    // Recorremos todos los botones encontrados
	    buttonElements.forEach(button => {
	        // Creamos un objeto con las propiedades del botón
	        const buttonObject = {
	            id: button.id,
	            status: button.dataset.status
	        };

	        // Agregamos el objeto al arreglo
	        buttonObjects.push(buttonObject);
	    });
	  
	    buttonObjects.forEach(button =>{
	    	
	    	const buttonId =button.id;
	        const currentState = button.state;
	    	$.ajax({
	    		type : "GET",
	    		url : getCont() + "buttonInfra/" + "verifyButton /" + buttonId,
	    		data : {},
	    		success : function(response) {
	                    updateButtonState(buttonId, response.status);
	                
	    		},
	    		error : function(x, t, m) {
	    			notifyAjaxError(x, t, m);
	    		}
	    	});
	    	
	    	});

	        
	    }


//Función para actualizar el estado de los botones
function updateButtonState(buttonId, newState) {
    const button = document.getElementById(`${buttonId}`);
    const progress = document.getElementById(`progress-${buttonId}`);
    if (buttonStates[newState]) {
        const { class: newClass, tooltip } = buttonStates[newState];
        button.className = `btn m-1 ${newClass}`;
        button.title = tooltip;
        progress.style.display = newState == 3 ? 'inline-block' : 'none';
    }
}


function initButtonTable() {
	$dtButtonInfra = $('#dtButtonInfra').DataTable(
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
					"serverSide" : true,
					"sAjaxSource" : getCont() + "buttonInfra/list",
					"fnServerParams" : function(aoData) {
						aoData.push(
								{"name": "systemId", "value": $('#tableFilters #systemId').children("option:selected").val()}
						);
					},
					"aoColumns" : [
						{
							"mDataProp" : "id",
						},
						
						
						{
						
						"mDataProp" : "name"
					},
					{
						
						"mDataProp" : "description"
					},
					{
						
						"mDataProp" : "system.name"
					}
					 , {
						"mRender" : function(data, type, row, meta) {
							var options = '<div class="iconLine">';
							options += '<button title="Mostrar botones" type="button" class="btn btn-primary setIcon" onclick="openButtonAction('+row.id+')">';
							options += '<span><i class="material-icons m-t--2" style="font-size: 25px;">offline_pin</i></span>Botones';
							options += '</button>';
							options += '</div>';

							return options;

						},
					} ],
					ordering : false,
			});
}

function closebuttons(){
	$mdbuttonsInfra.modal('hide');
}
function confirmAction(element) {
	// $('#deleteReleaseModal').modal('show');
	Swal.fire({
		title: '\u00BFEst\u00e1s seguro que desea realizar esta acci\u00F3n?',
		text: "Esta acci\u00F3n no se puede reversar.",
		icon: 'question',
		showCancelButton: true,
		customClass: 'swal-wide',
		cancelButtonText: 'Cancelar',
		cancelButtonColor: '#f14747',
		confirmButtonColor: '#3085d6',
		confirmButtonText: 'Aceptar',
	}).then((result) => {
		if(result.value){
			deleteRFC(element);
		}		
	});
}

function actionButton(index) {
	event.preventDefault();
	blockUI();
	var cont = getCont();
	const button = document.getElementById(`${index}`);
	console.log(button);
	button.disabled = true;
	var status = button.getAttribute('data-status');
	if(status==1 || status==2){
		Swal.fire({
			title: '\u00BFEst\u00e1s seguro que desea realizar esta acci\u00F3n?',
			text: "Esta acci\u00F3n no se puede reversar.",
			icon: 'question',
			showCancelButton: true,
			customClass: 'swal-wide',
			cancelButtonText: 'Cancelar',
			cancelButtonColor: '#f14747',
			confirmButtonColor: '#3085d6',
			confirmButtonText: 'Aceptar',
		}).then((result) => {
			if (result.isConfirmed) {
				swal("Se va procesar su accion por favor espere!",response.data,
						"success", 6000);
				$.ajax({
					type : "GET",
					url : cont + "buttonInfra/" + "action /" + index,
					data : {},
					success : function(response) {
						let firsTime=false;
						switch (response.status) {
						case 'success':
							swal("Respuesta del servidor!",response.data,
									"success", 4000);
							verifyOneButton(index);
							break;
						case 'fail':
							swal("Error!", response.exception, "error")
							break;
						case 'exception':
							
							verifyOneButton(index);
							swal("Error!", response.data, "warning");
							
							break;
						default:
							location.reload();
						
						}
						button.disabled = false;
					},
					error : function(x, t, m) {
						notifyAjaxError(x, t, m);
						button.disabled = false;
					}
				});
			} else {
				// Rehabilitar botón si cancela
				button.disabled = false;
			}
			
		});
	}else{
		$.ajax({
			type : "GET",
			url : cont + "buttonInfra/" + "action /" + index,
			data : {},
			success : function(response) {
				let firsTime=false;
				switch (response.status) {
				case 'success':
					swal("Respuesta del servidor!",response.data,
							"success", 4000);
					verifyOneButton(index);
					break;
				case 'fail':
					swal("Error!", response.exception, "error")
					break;
				case 'exception':
					
					verifyOneButton(index);
					swal("Error!", response.data, "warning");
					
					break;
				default:
					location.reload();
				
				}
				button.disabled = false;
			},
			error : function(x, t, m) {
				notifyAjaxError(x, t, m);
				button.disabled = false;
			}
		});
	}

	/*
	
	*/

}
function verifyOneButton(index){
	$.ajax({
		type : "GET",
		url : getCont() + "buttonInfra/" + "verifyButton /" + index,
		data : {},
		success : function(response) {
                updateButtonState(index, response.status);
            
		},
		error : function(x, t, m) {
			notifyAjaxError(x, t, m);
		}
	});;
}
