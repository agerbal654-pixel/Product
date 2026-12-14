 /**
 *	Projet DANONE SAB
 *
 *	Description : script for sending request id and requester contact to the action SendEmailNotification
 *
 *  Page:  RequestCreatList
 *
 *
 *	@version
 * 		$Author: dsoares $
 * 		$Revision: 1.1.1.1 $
 * 		$Date: 2021/07/30 07:15:00 $
 *
 */

 function getRequesters(){
 	if(getAndSetAtLeastOneSelectionForACB()){
 		var valeurcolonnelist="";
		var elemselected=getSelectedIds().split('%3B');

		for (var i = 0; i < elemselected.length; i++) {
    		valeurcolonnelist += elemselected[i].split("|")[getColIndex('u_requester_contact')] + ";";
		}
		addField (document.submitdata,'hidden','action_requester',valeurcolonnelist,'action_requester');
		return true;
	}
	else
		return false;
 }

 function getColIndex(columnid) {
   if (columnid.length > 0) {
       var columnlist = list_iframe.columnlistmap['list_returncolidlist'].split(';');
       for (i = 0; i < columnlist.length; i++) {
           if (columnlist[i] == columnid) {
               return i;
           }
       }
       return false;
   }
   else {
       return false;
   }
}
