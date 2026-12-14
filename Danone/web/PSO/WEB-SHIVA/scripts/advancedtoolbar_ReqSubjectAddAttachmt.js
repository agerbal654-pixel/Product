 /**
 *	Projet Shiva
 *
 *	Description : Script to initiate action. It gives attachment selected in order to add with action all document in same folder
 *
 *  Page:  RequestEXMaint: ReqSubjectAddAttachmt
 *
 *	@version
 * 		$Author: dsoares $
 * 		$Revision: 1.1.1.1 $
 * 		$Date: 2021/07/30 07:15:03 $
 *
 */

function initAttach(){
	
	var attachmentnum = "";
	var tabSelectedAttachment = maint_iframe.fileElement.elements.attachment.selection
	
	if (tabSelectedAttachment.length <1 ) {
        sapphire.ui.dialog.alert("Please select at least one item.");
        return false;
    }

	for(var i=0; i<tabSelectedAttachment.length; i++){
		attachmentnum = attachmentnum + tabSelectedAttachment[i].attachmentnum +"','";
	}
	
	attachmentnum = attachmentnum.substring(0, attachmentnum.lastIndexOf("','"));
	
	addField (document.getElementById('submitdata') ,'hidden','action_attachmentnum',attachmentnum,'action_attachmentnum'); 

	var requestid = "";
    var url = top.document.location.href;
    var tabURL = url.split("?");
    var tabParametres = tabURL[1].split("&");
    for(var k = 0; k < tabParametres.length; k++){
   	   var tabParamValue = tabParametres[k].split("=");
       if(tabParamValue[0] == 'requestid'){
    	   requestid = tabParamValue[1];
       }
	  }
	  
	  addField (document.getElementById('submitdata') ,'hidden','action_requestid',requestid,'action_requestid'); 

	
	return true;
}
