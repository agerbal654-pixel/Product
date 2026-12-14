function verifyMandatoryRequestersite(){

	var nbrows = document.maint_iframe.sdiedit.__pr_rows.value;
	if (document.maint_iframe.sdiedit.mode.value != 'Add'){

		for(i = 0; i <nbrows; i++){
			eval ('document.maint_iframe.sdiedit.pr'+i+'_requeststatus.disabled=false');
			if (eval('document.maint_iframe.sdiedit.pr'+i+'_u_requester_site.value')==''){
				top.showMessage('Field "Requester Site" cannot be empty to update visibility');
				return false;
			}
		}
	}
	return true;
}

function enableField(){
	var nbrows = document.maint_iframe.sdiedit.__pr_rows.value;
	for(var j = 0; j <nbrows; j++){
		eval ('document.maint_iframe.sdiedit.pr'+j+'_requeststatus.disabled=false');
	}
	return true;
}