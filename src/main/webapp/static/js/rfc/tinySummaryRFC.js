var $formChangeStatus = $('#changeStatusForm');
var switchStatus=true;
$(function() {
	$("#tinyContentSummary textarea").parent().removeClass('focused');
	$("#tinyContentSummary input").parent().removeClass('focused');
	$("#tinyContentSummary input").attr("disabled", true);
	$("#tinyContentSummary textarea").attr("disabled", true);
	autosize($('textarea'));

	$('table:not(#dtModules)').DataTable({
		"language" : {
			"emptyTable" : "No existen registros",
			"zeroRecords" : "No existen registros"
		},
		"searching" : false,
		"paging" : false
	});
	
		initDataTableModule();
});


function initDataTableModule() {
	console.log(getCont()  + "actionModule/list/2/"+$('#rfc_id').val());
	$dtModules = $('#dtModules')
	.DataTable(
			{'columnDefs': [{
				'visible': false,
				'targets': [0]
			}],
				lengthMenu : [ [ 10, 25, 50, -1 ],
					[ '10', '25', '50', 'Mostrar todo' ] ],
					"iDisplayLength" : 10,
					"language" : optionLanguaje,
					"iDisplayStart" : 0,
					"sAjaxSource" :   window.location.pathname.substring(0, window.location.pathname
							.indexOf("/", 2))  + "/actionModule/list/2/"+$('#rfc_id').val(),
					"fnServerParams" : function(aoData) {
					},
					"aoColumns" : [
						{
							"mDataProp": 'id'
						},
						{
							"mDataProp" : 'module.name'
						},
						{
							"mDataProp" : 'process.name'
						} ],
						ordering : false,
			});
}
