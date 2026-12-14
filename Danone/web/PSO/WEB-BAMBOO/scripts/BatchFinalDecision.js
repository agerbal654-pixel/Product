var confirmation ;

function BatchFinalDecision(){

	var Selection = sapphire.page.list.getSelectedKeyId1();
	if ( Selection.length <= 0 )
	{
		//alert('No Item Selected');
		top.showMessage('No Data Item is Selected');
	}else{
		sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.BatchFinalDecision','RollbackFunction',{'s_batch' : Selection}, true, true);
	}
	return confirmation ;
}

function batchFinalDecisionMaint(){

	var Selection = sapphire.page.maint.getSelectedKeyId1();
	if ( Selection.length <= 0 )
	{
		//alert('No Item Selected');
		top.showMessage('No Data Item is Selected');
	}else{
		sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.BatchFinalDecision','RollbackFunction',{'s_batch' : Selection}, true, true);
	}
	return confirmation ;
}

function RollbackFunction(retourMessage , s_batch) {
	if (retourMessage == 'fail' ){
		if ( typeof(document.submitdata.action_detailkeyid1) == 'undefined' )
			{addField(document.getElementById('submitdata'), 'hidden', 'action_keyid1', s_batch , 'action_keyid1'); }
		else { document.submitdata.action_keyid1.value = s_batch; }
		confirmation = true ;
	}else{
		confirmation = confirm('Incident found with a status different than Completed, Closed and Cancelled: '+ retourMessage +'. Do you want to continue ? ');
		if (confirmation == true){
			if ( typeof(document.submitdata.action_detailkeyid1) == 'undefined' )
				{addField(document.getElementById('submitdata'),'hidden','action_keyid1',s_batch,'action_keyid1');}
			else{document.submitdata.action_keyid1.value = s_batch;}
		}
	}
}


