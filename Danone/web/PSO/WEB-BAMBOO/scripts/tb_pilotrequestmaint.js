
/**
 * page: PilotRequestMaint
 */
function getLinkedAnalysisRequest(){
	sapphire.page.elements.sdcLinkMaint.selectAll('analysisrequests', true);
	var sel = sapphire.page.elements.sdcLinkMaint.getSelected ('analysisrequests', 's_requestid').replace(new RegExp('\\|', 'g'), ';');
	sapphire.page.elements.sdcLinkMaint.selectAll('analysisrequests', false);
	window.open('rc?command=viewreport&reportid=DRPCSimplified&mode=submitarg&'+'param1='+sel)
}


function checkRequestPresence(){
	var num = sapphire.page.maint.getRowCount();
	var askClient = false;
	for (var int = 0; int < num; int++) {
		var val = sapphire.page.maint.getFieldValue('analysisrequestflag', '', '', '', i);
		if("N" == val)
			askClient = true;
	}

	if(askClient)
		return confirm(sapphire.translate("Warning : All the Analysis Request linked to the Pilot Request"+sapphire.page.maint.getKeyId1()+"will be deleted. Do you want to continue ?"));
	else
		return true;
}