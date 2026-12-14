/*
 @author Celia Boisson
 @version 2017/07/12
 @description Use to update the fields requeststatus, u_confirmed_by and u_confirmed_date
 Web Page: RequestCreatMaint
 */


function saveconfirm() {
	
	if (!_pageLoaded) return false;
	
	if(getChangesMade() || sapphire.page.data.mode == 'Add'){
	  
	    var row = document.maint_iframe.sdiedit.__pr_rows.value;
		var requeststatus = 'Confirmed';
		var u_confirmed_date = 'N';
		var u_confirmed_by = getCurrentUser();
		
		for(var i = 0; i < row; i++){
		
			eval ('document.maint_iframe.sdiedit.pr'+i+'_requeststatus').disabled=false;
			eval('document.maint_iframe.sdiedit.pr' + i + '_requeststatus').value = requeststatus;
			eval('sapphire.events.fireEvent(document.maint_iframe.sdiedit.pr'+i+'_requeststatus, "onchange")');
			eval('document.maint_iframe.sdiedit.pr' + i + '_u_confirmed_date').value = u_confirmed_date;
			eval('sapphire.events.fireEvent(document.maint_iframe.sdiedit.pr'+i+'_u_confirmed_date, "onchange")');
			eval('document.maint_iframe.sdiedit.pr' + i + '_u_confirmed_by').value = u_confirmed_by;
			eval('sapphire.events.fireEvent(document.maint_iframe.sdiedit.pr'+i+'_u_confirmed_by, "onchange")');
		}
		
	     document.maint_iframe.save();
	     
	} else {
		 var keyid1 = sapphire.page.maint.getSelectedKeyId1();
		    var u_confirmed_by = getCurrentUser();

			sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.ConfirmRequest', 'functionOK',
					{'keyid1': keyid1,'u_confirmed_by': u_confirmed_by}, true, false, 'executeNotOK');
		
	}
    
}


function functionOK(errmsg){
	document.maint_iframe.refreshMaintForm();
	if(errmsg.length != 0) {
		sapphire.alert(errmsg);
	}
}


function executeNotOK(errmsg){
	if(errmsg.length == 0) {
		document.maint_iframe.refreshMaintForm();
		sapphire.alert('An error has occured. Please, check the logs.');
	} else {
		document.maint_iframe.refreshMaintForm();
		sapphire.alert(errmsg);
	}
	
}