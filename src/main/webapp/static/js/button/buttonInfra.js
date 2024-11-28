var $dtButtonInfra;
var $dtbutton;
var $mdbuttonsInfra = $('#buttonsInfraModal');
var $fmbuttonsInfra = $('#buttonsInfraModalForm');
var $formChangeStatus = $('#changeStatusForm');
var $formChangeUser = $('#changeUserForm');
var $trackingRequestForm = $('#trackingRequestForm');
var switchStatus=false;
const buttonStates = {
        '-1': {  class: 'btn-danger', tooltip: 'Hubo un error por favor contarse con un administrador' },
        '0': {class: 'btn-secondary', tooltip: 'El botón no se activado' },
        '1': {  class: 'btn-success', tooltip: 'Encender servidor' },
        '2': { class: 'btn-warning', tooltip: 'Apagar servidor' },
        '3': {  class: 'btn-info', tooltip: 'El botón está procesando...' }
    };
$(document).ready(function() {
	// initImpactFormValidation
	activeItemMenu("buttonInfraItem");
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
	 console.log(buttonElements);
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
	    console.log(buttonObjects);
	    buttonObjects.forEach(button =>{
	    	console.log(button)
	    	const buttonId =button.id;
	        const currentState = button.state;
	    	$.ajax({
	    		type : "GET",
	    		url : getCont() + "buttonInfra/" + "verifyButton /" + buttonId,
	    		data : {},
	    		success : function(response) {
	    			console.log(response);
	    			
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
    console.log(button);
    console.log(progress);
    console.log(newState);
    console.log(buttonStates[newState]);
    if (buttonStates[newState]) {
        const { class: newClass, tooltip } = buttonStates[newState];
        console.log(buttonStates[newState]);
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
function openButtonAction(index){
	 	let firsTime=true;
	 	rechargeButtons(index,firsTime);
	  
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
function rechargeButtons(index,firstTime){
	console.log(firstTime+"si estoy haciendo recarga");
	
		$.ajax({
		      url: getCont() + "buttonInfra/listButtons/"+index, // Reemplaza con la URL de tu API
		      method: 'GET',
		      success: function(response) {
		        // Limpia el contenedor de botones antes de agregar nuevos
		        $('#dynamicButtonsContainer').empty();
		        console.log(response.data);
		        var data=response.data;
		        console.log(data.length);
		        // Iterar sobre la respuesta y crear botones dinámicamente
		        if(data.length===0){
		        	swal("Error!", "Se necesita asignar botones para poder ver este apartado", "warning")
		        }
		        data.forEach(function(button) {
		        	 var buttonHtml = `
		        	 <div class="row">
		                 <button id="${button.id}" 
		                        class="btn  setIcon"
		                        title=${button.description}
		                         style="background-color: ${button.color}; border: 1px solid black; color: white; margin: 5px;" 
		                         onclick="actionButton('${button.id}',${button.status},${index})">
		                   ${button.name}
		                 </button>
		                 <div>
		                 `;
		          $('#dynamicButtonsContainer').append(buttonHtml);
		      	if(firstTime){
		      		 // Mostrar el modal
			        $mdbuttonsInfra.modal('show');
		      	}
		         
		        });

		      
		      },
		      error: function() {
		        alert('Error al cargar los botones.');
		      }
		    });

}
function actionButton(index,status,indexRecharge) {
	event.preventDefault();
	blockUI();
	var cont = getCont();
console.log(index+"  status:"+status);
	if(status===false){
	$.ajax({
		type : "GET",
		url : cont + "buttonInfra/" + "action /" + index,
		data : {},
		success : function(response) {
			switch (response.status) {
			case 'success':
				swal("Respuesta del servidor!",response.data,
						"success", 4000);
				let firsTime=false;
			 	rechargeButtons(indexRecharge,firsTime);
						
				break;
			case 'fail':
				swal("Error!", response.exception, "error")
				break;
			case 'exception':
				swal("Error!", response.exception, "warning")
				break;
			default:
				location.reload();
			
			}
		},
		error : function(x, t, m) {
			notifyAjaxError(x, t, m);
		}
	});
	
	}else{
		swal("Error!", "La acci\u00F3n no se puede realizar ya que ya hay una acci\u00F3n previa revisar el apartado de estado de botones", "warning")
	}
}

