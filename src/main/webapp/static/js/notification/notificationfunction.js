/*$(document).ready(function() {
	// initImpactFormValidation
	activeItemMenu("buttonInfraItem");
	
	checkRfcStatus();
	//initButtonTable();
	// Revisión del estado cada minuto
	setInterval(chckRfcStatus, 30000); // 60,000 ms = 1 min
});

$('#tableFilters #systemId').change(function() {
	$dtButtonInfra.ajax.reload();
});

function refreshTable(){
	$dtButtonInfra.ajax.reload();
}
function checkRfcStatus(){
	 const  = document.querySelectorAll('#dtRFCs button.btn[type="button"]');
	 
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

	        
	    }*/
PRUEBA 
function countSolicitado() {
    const table = document.getElementById("dtRFCs");
    if (!table) {
        console.warn("Tabla no encontrada");
        return;
    }

    const rows = table.querySelectorAll("tbody tr");
    let solicitadoCount = 0;

    rows.forEach(row => {
        const cells = row.querySelectorAll("td");
        if (cells.length > 6) {
            const estado = cells[6].innerText.trim();
            if (estado === "Solicitado") {
                solicitadoCount++;
            }
        }
    });

    console.log(`🔍 Total de estados "Solicitado": ${solicitadoCount}`);
    // También puedes mostrarlo en pantalla con:
    // document.getElementById("contadorSolicitado").innerText = `Total Solicitados: ${solicitadoCount}`;
}

// Ejecutar cada 3 minutos (180000 ms)
setInterval(countSolicitado, 180000);

// Ejecutar al cargar
countSolicitado();



