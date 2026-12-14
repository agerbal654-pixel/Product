function editAnalysisRequest(){

	var sel = custGetSelected("analysisrequests");
	if(sel.length > 0){
		sapphire.lookup.util.openWindow('add_analysis_request', 'Add Analysis Request', 'rc?command=page&page=AnalysisRequestMaintPop&mode=Edit&sdcid=Request&keyid1='+sel, '', '', false, null, true);
	}
	else{
		alert(top.selectItemsMsg);
	}
}


function initActionField(){

	var sel = custGetSelected("analysisrequests");

	if(sel.length == 0)
		alert(top.selectItemsMsg);
	else{

		sapphire.util.dom.setFormField('submitdetail', 'action_analysisrequestid', sel, 'hidden');
		return true;
	}
}


function custGetSelected(elementid){
	var keyCol = sapphire.page.elements.sdcLinkMaint.getKeyColumns(elementid);
	return sapphire.page.elements.sdcLinkMaint.getSelected(elementid, keyCol).replace(/\|/g, ';');
}