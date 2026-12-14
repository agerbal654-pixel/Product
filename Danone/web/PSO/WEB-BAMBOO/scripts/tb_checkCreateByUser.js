/*
@author AGaude
@version 2016/11/25
@description: please note that only the creator of the master sample can edit a master sample. This means that if one of the selected master samples were not created by the connected user, the edition must be blocked and the following error message must appeared : "Action failed : you must be the creator of all the selected master samples"
WebPage : MasterSampleList
*/


function checkCreateByUser() {

	var sCurrentUser = sapphire.connection.sysUserId;
	var sCreateBy = sapphire.page.list.getSelectedValue('createby');

	// For each item
    for(var i = 0; i < sCreateBy.split("%3B").length; i++) {
    	if(sCreateBy.split("%3B")[i] != sCurrentUser){
    		top.showMessage( 'Action failed : you must be the creator of all the selected master samples' );
    		return false;
    	}
    }

    checkRequest();

	//return true;
}

function checkRequest(){
	var numberofsample = sapphire.page.list.getSelectedValue('numberofsample');
	for(var i = 0; i < numberofsample.split("%3B").length; i++) {
		if(parseInt(numberofsample.split("%3B")[i]) > 0 ){
    		top.showMessage( 'Action failed : you can\'t edit a Master sample that is associated to a Request' );
    		return false;
    	}
    }
    continueProcess();
}