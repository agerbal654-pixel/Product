/**
 *	PROJET : Shiva
 *
 *	Description : Script permettant de demander une confirmation 
 * 				pour l action de modification d une request qui est au statut Completed.
 *
 *  Page:  RequestStrainList
 *
 */

 function editRequest() {	
	var itemsselected = getSelectedIds();
	var statutReq = sapphire.page.list.getSelectedValue('u_status','').split("%3B");

	if ( itemsselected == '') {
		alert( 'Select at least one element' );
		return false;
	}

	var statutOK = true;
	for(var i=0;i<statutReq.length;i++){
		if(statutReq[i]=='Completed'){
			statutOK = false;
		}
	}
	if (!statutOK){
		if (!confirm('Are you sure you want to edit requests at status \'Completed\'?')) {
            return false;
        }
		else {return true;}
	}
	return(statutOK);
}
 
//Added By SM 28/08/12 Ticket MANTIS 4224
function completeRequest() {	
	if(checkOnlyOneSelected()){
		var statutReq = sapphire.page.list.getSelectedValue('u_status','');
	
		if(statutReq!='Completed'){
			if (!confirm('Are you sure you want to complete request selected ?')) {
	            return false;
	        }
			else {return true;}
		}
		else{
			sapphire.ui.dialog.alert("Request Selected is already at status Completed.");
			return false;
		}
	}
}
//END Added By SM 28/08/12 Ticket MANTIS

function viewRequestStrain(){
	
	var requestType = sapphire.page.getSelected('u_type');
	var requestId = sapphire.page.getKeyId1();
	
	var viewURL = 'rc?command=page&page=Request'+requestType+'View&keyid1='+requestId;

	sapphire.page.list.view(viewURL,'_view');
	
}
