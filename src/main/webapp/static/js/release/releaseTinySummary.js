var $dtObjects;
var $dtObjects2;
var $dtModules;
$(function() {
	
	initTableObject();
	initTableObject2();
	initDataTableModule();
	//initTableObjectSql();
});

	function initTableObject() {
		console.log();
		//console.log( getCont());
		$dtObjects = $('#tableTest6').DataTable(
				{

					lengthMenu : [ [ 10, 25, 50, -1 ],
						[ '10', '25', '50', 'Mostrar todo' ] ],
						"iDisplayLength" : 10,
						"language" : optionLanguaje,
						"iDisplayStart" : 0,
						"processing" : true,
						"serverSide" : true,
						"sAjaxSource" : window.location.pathname.substring(0, window.location.pathname
								.indexOf("/", 2)) + "/release/listObjects",
						"fnServerParams" : function(aoData) {
							aoData.push({"name": "releaseId", "value": $('#release_id').val()},
							);
						},
						"aoColumns" : [
							{
								"mDataProp" : "objects.name",
							},
							{
								"mRender" : function(data, type, row, meta) {
									return moment(row.objects.revision_Date).format('DD/MM/YYYY h:mm:ss a');
								}
							},
							{
								"mDataProp" : "objects.revision_SVN"
							},
							{
								"mDataProp" : "objects.typeObject.name"
							},
							{
								"mDataProp" : "objects.configurationItem.name"
							}
							 ],
						ordering : false,
				});
	}
	function initTableObject2() {

		$dtObjects2 = $('#tableTest7').DataTable(
				{

					lengthMenu : [ [ 10, 25, 50, -1 ],
						[ '10', '25', '50', 'Mostrar todo' ] ],
						"iDisplayLength" : 10,
						"language" : optionLanguaje,
						"iDisplayStart" : 0,
						"processing" : true,
						"serverSide" : true,
						"sAjaxSource" : window.location.pathname.substring(0, window.location.pathname
								.indexOf("/", 2)) + "/release/listObjects",
						"fnServerParams" : function(aoData) {
							aoData.push({"name": "releaseId", "value": $('#release_id').val()},
									{"name": "sql", "value": 1}
							);
						},
						"aoColumns" : [
							{
								"mDataProp" : "objects.name",
							},
							{
								"mRender" : function(data, type, row, meta) {
									options='<div class="switch">';
									if(row.objects.execute==1){
										options=options+'<label>NO<input disabled="disabled" type="checkbox" checked="checked" value="1"><span class="lever"></span>S&Iacute; </label> </div>';
									}else{
										options=options+'<label>NO<input disabled="disabled" type="checkbox" value="0"><span class="lever"></span>S&Iacute; </label> </div>'
									}
									return options;
								}
							},
							{
								"mRender" : function(data, type, row, meta) {
									if(row.objects.dbScheme!=null){
										return row.objects.dbScheme.replace( ',', ', ')
									}else{
										return "";
									}
									
									}
								}
							,
							{
								"mRender" : function(data, type, row, meta) {
									options='<div class="switch">';
									if(row.objects.executePlan==1){
										options=options+'<label>NO<input disabled="disabled" type="checkbox" checked="checked" value="1"><span class="lever"></span>S&Iacute; </label> </div>';
									}else{
										options=options+'<label>NO<input disabled="disabled" type="checkbox" value="0"><span class="lever"></span>S&Iacute; </label> </div>'
									}
									return options;
								}
							},
							 ],
						ordering : false,
				});
	}
	
	function getCont() {
		var cont = window.location.pathname.substring(0, window.location.pathname
				.indexOf("/", 2));
		return $('#systemContent').val();
	}
	
	function initDataTableModule() {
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
						"sAjaxSource" :  window.location.pathname.substring(0, window.location.pathname
								.indexOf("/", 2))  + "/actionModule/list/1/"+$('#release_id').val(),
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