/*
@author smaigne
@version 2014/06/04
@description: It is used to to validate the reinitalize status of action plan.
WebPage : LV_IncdtActiveMaint
*/


function validateInitialStatus() {

	var currentActionPlanStatus = sapphire.page.maint.getFieldValue('actionplanstatus');
	//maint_iframe.document.getElementById("pr0_actionplanstatus").value;
	if ( currentActionPlanStatus == 'Rejected' ||  currentActionPlanStatus == 'Completed') {
		alert('Only approved action plans can be reinitialized.');
		return false;
	}
	else{
		return true;
	}
}