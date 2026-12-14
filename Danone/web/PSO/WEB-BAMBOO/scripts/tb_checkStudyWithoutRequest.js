/**
@author AGaude
@version 2017/01/09
@description If one of the selected studies has request(s) the study can't be deleted.
@MANTIS 0019643
@WebPage StudyList2
*/


function checkStudyWithoutRequest() {

	var nbRequests = sapphire.page.list.getSelectedValue('req');
	
	// For each item
    for(var i = 0; i < nbRequests.split("%3B").length; i++) {
    	if(nbRequests.split("%3B")[i] != '0'){
    		top.showMessage( "Action failed: one of the selected studies has more than 0 request(s)." );
    		return false;
    	}
    }
    
	return true;
}