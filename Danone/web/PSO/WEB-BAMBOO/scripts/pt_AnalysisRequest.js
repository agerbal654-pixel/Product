/**
 * webpage: AnalysisRequestMaintPop, AnalysisRequestMaint
 *
 */




/**
 * Initialize the u_pilotrequestid of the request
 */
function initFields(){
	var linkPilotId = sapphire.page.data.u_pilotrequestid;
	var fieldPilotId = sapphire.page.maint.getFieldValue('u_pilotrequestid');
	if(typeof linkPilotId != 'undefined' && linkPilotId.length > 0 && typeof fieldPilotId != 'undefined' && fieldPilotId.length == 0){
		setAllfieldsValue('u_pilotrequestid', linkPilotId);
	}

	var nbrows = sapphire.page.maint.getRowCount();
	if (sapphire.page.data.mode == 'Add'){
		var curDate = sapphire.page.maint.getFieldValue('createdt');
		setAllfieldsValue('u_localtime', curDate);
	}
}


function setAllfieldsValue(id, value){

	var nbrows = sapphire.page.maint.getRowCount();
	for(var i = 0; i <nbrows; i++){
		var field = top.maint_iframe.document.getElementById('pr'+i+'_'+id);
		if(typeof field != 'undefined'){
			field.value = value;
			sapphire.events.fireEvent(field, 'onchange');
		}
	}

}

sapphire.events.registerLoadListener(initFields);
