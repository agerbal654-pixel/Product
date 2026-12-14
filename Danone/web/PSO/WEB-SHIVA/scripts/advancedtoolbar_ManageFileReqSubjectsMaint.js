 /**
 *	Projet Shiva
 *
 *	Description : Script to initiate action. It gives attachment selected in order to add with action all document in same folder
 *
 *  Page:  Request16SMaint: ManageFileReqSubjectsMaint
 *
 *	@version
 * 		$Author: dsoares $
 * 		$Revision: 1.1.1.1 $
 * 		$Date: 2021/07/30 07:15:03 $
 *
 */

function initAttach(){

	var tabSelectedAttachment = maint_iframe.fileElement.elements.attachment.selection
	
	if (tabSelectedAttachment.length != 1 ) {
        sapphire.ui.dialog.alert("Please select only one item.");
        return false;
    }
	
    var attachmentnum = tabSelectedAttachment[0].attachmentnum;
	
	addField (document.getElementById('submitdata') ,'hidden','action_attachmentnum',attachmentnum,'action_attachmentnum'); 

	return true;
}
