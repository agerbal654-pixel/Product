/*
@author AGaude
@version 2016/11/29
@description: This button is restricted for "In Progress" requests with the flag "Workorder" checked. If at least one the selected requests is not at "InProgress" status, the following error message appears : "All selected items must have the status 'InProgress'"
WebPage : RequestList3
*/


function checkInProgressAndWO() {

	var sRequestStatus = sapphire.page.list.getSelectedValue('requeststatus');
	var sWorkOrder = sapphire.page.list.getSelectedValue('u_workorder');

	// For each item
    for(var i = 0; i < sRequestStatus.split("%3B").length; i++) {
    	if(sRequestStatus.split("%3B")[i] != 'InProgress'){
    		top.showMessage( "All selected items must have the status 'InProgress'" );
    		return false;
    	} else if (sWorkOrder.split("%3B")[i] != 'Y'){
    		top.showMessage( "All selected items must be External request.");
    		return false;
    	}
    }
    
	return true;
}