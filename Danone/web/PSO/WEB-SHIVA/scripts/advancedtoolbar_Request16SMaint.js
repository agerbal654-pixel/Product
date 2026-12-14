/**
 *    Projet SHIVA
 *
 *    Description : Script récupérant les id des requestsubjects pour ouvrir le formulaire de gestion des fichiers attaches 
 *    					pour les Request Subjects selectionnes
 *                        (IN)  1 : u_requestsubjectid
 *                        (OUT)
 *    @author Frederic RABER - SPLims
 *    @version
 *    $Date: 2021/07/30 07:15:03 $
 *    
 *    Page: RequestSVMaint
 *    		Request16SMaint
 *    		RequestPVMaint
 *
 */
 /* id: nom de l element de page sur lequel on cherche a recuperer les IDs selectionnes
 * columnid: nom de la colonne contenant les IDs, de la SDC de l element de page, a recuperer
 */
function editattachment(){
	
	var selectitems=sapphire.page.elements.sdcLinkMaint.getSelected('reqtsubsple','u_requestsubjetid');
	var nbitems = selectitems.split('|');
    
    selectitems=selectitems.replaceAll('|',';');
    if ( selectitems.lastIndexOf(';') == -1 && nbitems[0]!='') {
    	window.open('rc?command=page&page=ManageFileReqSubjectsMaint&keyid1='+selectitems,'_blank');
    	//window.open('rc?command=page&page=AttachmentManagerAllReqSubj&keyid1='+selectitems+'&sdcid=RequestSubjet','_blank');   	
    }
    else {
    	sapphire.ui.dialog.alert("Please select only one item.");
        return false;
    }
}

function viewattachment(){
	
	var selectitems=sapphire.page.elements.sdcLinkMaint.getSelected('reqtsubsple','u_requestsubjetid');
	var nbitems = selectitems.split('|');
    
    selectitems=selectitems.replaceAll('|',';');
    if ( selectitems.lastIndexOf(';') == -1 && nbitems[0]!='') {
    	window.open('rc?command=page&page=ManageFileReqSubjectsView&keyid1='+selectitems+'&mode=View','_blank');
    	//window.open('rc?command=page&page=AttachmentManagerAllReqSubj&keyid1='+selectitems+'&sdcid=RequestSubjet','_blank');   	
    }
    else {
    	sapphire.ui.dialog.alert("Please select only one item.");
        return false;
    }
}

/*
Description: Script for opening subject lookup: sample, pcr target, ... 
*/

function openLookup( lookupPage ){
   var form = document.getElementById("submitdetail");
   if (typeof(form) != "undefined") {
       form.action = lookupPage;
       form.method = "post";

       if (typeof(submitdetail.mainkey) == 'undefined')
           addField(form, "hidden", "mainkey", sapphire.page.maint.getFieldValue('s_requestid', null, null, null, 0), "mainkey");
       else
           submitdetail.mainkey.value = sapphire.page.maint.getFieldValue('s_requestid', null, null, null, 0);

       sapphire.lookup.util.openWindow('TestWindow', 'Test', lookupPage, 800, 600, false, sapphire.util.propertyList.create(form), false);
   }   
}

