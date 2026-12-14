/*
@author R. AHMED
@version 2017/06/20
@description: Script used to check the status of an incident before set the status to Inital
WebPage : IncdtSearchList 
*/

function isAllIncidentPendingApproval(){
	var proceed = true;
	var tabIncidentStatus = sapphire.page.list.getSelectedValue("incidentstatus").split('%3B');
	for(var i=0; i<tabIncidentStatus.length; i++){
		if(tabIncidentStatus[i] != 'PendingApproval'){
			proceed = false;
			break;
	    }
	}
	if(proceed == false){
		sapphire.ui.dialog.alert(sapphire.translate('The status can be set to \'Initial\' only for incident with \'Pending Aproval\' status.'));
		return false;
	}else{
		continueProcess();
	}
}