var DataEntry = function(){
	//var workorderid = [];
	//var workorderstatus = [];
	this.checkWorkorderStatus = function(){
		
		var requestid = sapphire.page.request.getParameter('param1');
		//alert("Request ID :"+requestid);
		var dataitemdetail = getSelectedDataitems();
		var paramlistid = getSelectedDataItemParamListIds();
		var paramlistversionid = getSelectedDataItemParamListVersionIds();
		var variantid = getSelectedDataItemVariantIds();
		var dataset = getSelectedDataItemDataSets();
			
			
		var submitdata = top.document.getElementById( "submitdata" ); 
		addField( submitdata, 'hidden', 'action_requestid', requestid , 'action_requestid' );
		addField( submitdata, 'hidden', 'action_dataitemdetail', dataitemdetail , 'action_dataitemdetail' );
		addField( submitdata, 'hidden', 'action_paramlistid', paramlistid , 'action_paramlistid' );
		addField( submitdata, 'hidden', 'action_paramlistversionid', paramlistversionid , 'action_paramlistversionid' );
		addField( submitdata, 'hidden', 'action_variantid', variantid , 'action_variantid' );
		addField( submitdata, 'hidden', 'action_dataset', dataset , 'action_dataset' );
		return true; 						
	};	
};



if(DataEntryobj==null || typeof(DataEntryobj)=='undefined')
var DataEntryobj = new DataEntry();