/*
@author AGaude
@version 2016/12/29
@description: If one of the selected requests is external request (s_request.u_workorder = 'Y'), the following error message must be displayed: "Action failed: one of the selected requests is not an internal request".
WebPage : RequestList3
*/


function checkRequestInternal() {

	var sWorkOrder = sapphire.page.list.getSelectedValue('u_workorder');

	// For each item
    for(var i = 0; i < sWorkOrder.split("%3B").length; i++) {
    	if(sWorkOrder.split("%3B")[i] == 'Y'){
    		top.showMessage( "Action failed: one of the selected requests is not an internal request" );
    		return false;
    	}
    }
    
	return true;
}