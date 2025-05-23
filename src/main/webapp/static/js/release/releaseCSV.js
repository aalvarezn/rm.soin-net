var $csvForm = $('#csvForm');
$(function() {
	$('#configurationItemsTable').on('draw.dt', function() {
		$("#countObject").text($('#configurationItemsTable').DataTable().rows().count());
	});
});

function openCSVModal() {
	$("#addCSVModal #csvForm")[0].reset();
	$('#addCSVModal').modal('show');
}

/**
 * Elimina todos los objetos y dependencias asociadas a un release específico.
 * 
 * Esta función se encarga de mostrar un cuadro de confirmación al usuario preguntando si está seguro de eliminar todos los objetos y sus dependencias relacionadas con un release. 
 * Si el usuario confirma la acción, se realiza una solicitud DELETE al servidor para eliminar la configuración de los objetos y dependencias asociados. 
 * En caso de éxito, se actualizan las vistas eliminando las filas de la tabla y limpiando las listas de dependencias.
 * Si no hay objetos disponibles para eliminar, se muestra un mensaje de información al usuario.
 * 
 * @author Christopher Ávila Castillo
 * @version 1.0
 * @since 20-12-2024
 * 
 * @returns No retorna ningún valor. La función realiza un proceso asíncrono para eliminar los objetos.
 */
function deleteAllObjects() {
	
    var count = parseInt($("#countObject").text());  
    console.log(count > 0);  
    console.log(count);  

    if (count > 0) {  
        Swal.fire({
            title: '\u00BFEst\u00E1s seguro que deseas eliminar todos los objetos?. Se eliminaran tambien todas las depencias relacionadas al release.',
            text: "Esta acci\u00F3n no se puede reversar.\u00BFSeguro que desea continuar?.",
            icon: 'question',
            showCancelButton: true,
            customClass: 'swal-wide',
            cancelButtonText: 'Cancelar',
            cancelButtonColor: '#f14747',
            confirmButtonColor: '#3085d6',
            confirmButtonText: 'Aceptar',
        }).then((result) => {
            if (result.value) {
                blockUI();  
                let listDependency = ("#listFunctionalsDependencies");
                let listDependencyTechnical = ("#listTechnicalsDependencies");
            	var tableSqlObject = $("#sqlObjectTable").DataTable();
                var cont = getCont();  
                var idRelease = $('#generateReleaseForm #release_id').val();  
                var ajaxReq = $.ajax({
                    url: cont + "release/deleteAllConfigurationItems/" + idRelease,  
                    timeout: 120000,
                    type: 'DELETE', 
                    data: {},  
                    success: function(response) {
                    	responseAjaxDeleteConfigurationItem(response);
                        $dtObjects.clear().draw(); 
                        tableSqlObject.clear().draw();
            			countObjects();
            			$(listDependency + ' ul ' ).remove();
            			$(listDependencyTechnical + ' ul ').remove();
                    },
                    error: function(x, t, m) {
                        
                        notifyAjaxError(x, t, m);
                    }
                });
            }
        });
    } else {
        Swal.fire({
            title: 'No hay objetos para eliminar',
            text: 'La tabla est\u00E1 vac\u00EDa, no hay elementos para eliminar.',
            icon: 'info',
            confirmButtonColor: '#3085d6',
            confirmButtonText: 'Aceptar',
        });
    }
}

function ajaxDeleteObjects(response){
	switch (response.status) {
	case 'success':
		//location.reload();
		swal("Correcto!", "El riesgo ha sido eliminado exitosamente.",
				"success", 2000)
		break;
	case 'fail':
		swal("Error!", response.exception, "error")
		break;
	case 'exception':
		swal("Error!", response.exception, "warning")
		break;
	default:
		//location.reload();
	}
}
function closeCSVModal() {
	$('#addCSVModal').modal('hide');
	$("#addCSVModal #csvForm")[0].reset();
}

function addRowObject(obj) {
	var table = $('#configurationItemsTable').DataTable();
	for (var i = 0; i < obj.length; i++) {


		if (obj[i].isSql == 1) {
			triggerDataBaseFile(obj[i].id, obj[i].name);
		}
	}
	
	closeCSVModal();
}

function uploadCSV() {
	if ($csvForm.find('#csv').val().length == 0
			|| $csvForm.find('#csv').val().trim() == "") {
		swal("Error!", "Ingrese un valor", "error")
		return false;
	}

	blockUI();
	var cont = getCont();
	var id = $('#generateReleaseForm #release_id').val();
	$.ajax({
		type : "POST",
		url : cont + "release/" + "uploadCSV/" + id,
		data : {
			csv : $csvForm.find('#csv').val(),
		},
		success : function(response) {
			responseAjaxSendReleaseCSV(response);
			
		},
		error : function(x, t, m) {
			notifyAjaxError(x, t, m);
		}
	});

}

function responseAjaxSendReleaseCSV(response) {
	switch (response.status) {
	case 'success':
		addRowObject(response.obj.objects);
		$.each(response.obj.dependencies, function(key, value) {
			modifyDependency(value.to_release);
		});
		swal("Correcto!", "CSV cargado correctamente.", "success", 2000)
		$dtObjects.ajax.reload();
		reloadPreview();
		countObjects();
		break;
	case 'fail':
		swalReport("Error!", response.exception, "error")
		break;
	case 'exception':
		swal("Exception!", response.exception, "error")
		break;
	default:
		unblockUI();
	}
}