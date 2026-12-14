/**
 * @author jdelage
 * @version 12 déc. 2019
 * @description use to alert user to resend a notifcation. 
 Webpage : PilotRequestAtchCompleteManager 
 */

function saveAndConfirmNotif(){
	
	if(!attachmentManager.saved){//save required
		alert(sapphire.translate('If you want to send a new email notification, please use ReSend Notification button in Trial form page'));
	}
	save();
	
}

/**
 * @author jdelage
 * @version 12 déc. 2019
 * @description use to alert user if a notifcation is not sent before. 
 Webpage :  
 */

function checkReSendNotf(){
	var selected =getSelectedIds();

	if (selected=="") {
		top.showMessage(top.selectAtleastOneItemMsg );
		return false;
	}
	var stMailSent= sapphire.page.maint.getSelectedColumnValue('mailsent').split('%3B');
	var bSent = true;
	for (var i=0;i<stMailSent.length;i++) {
		if(stMailSent[i]!='Y'){
			bSent = false;
		}
	}
	if (bSent){
		
		return true;
	}else{
		sapphire.ui.dialog.alert('At least one Trial have not its first Notification sent');
		return false;
	}
	save();
	
}