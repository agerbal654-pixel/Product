sapphire.events.attachEvent(this,'onload', setDescription);

function setDescription(){
	var pildesc = sapphire.page.maint.getSelectedColumnValue('pildesc');
	var captrialdesc=sapphire.page.maint.getSelectedColumnValue('captrialdesc');
	if (captrialdesc==''){
		sapphire.page.maint.setFieldValue('sdiedit', 'captrialdesc', pildesc,'', false, true);
	}
	//alert(pildesc);
}

function addTestToPerform(){
	if(getChangesMade()) {
		sapphire.alert(top.saveBeforeContinueMsg);

	}else{
		var captype = sapphire.page.maint.getSelectedColumnValue('captype', '');
		var captrialid = sapphire.page.maint.getSelectedKeyId1();
		dataView.addDataViewRowFromLookup('rc?command=page&page=CapTestLookup','CapTest','', '',true,'u_captestid;captestdesc;protocolnumber;quantity','Cap Test ID;Description;Protocol number;Quantity','u_captestid;captestdesc;protocolnumber;quantity','testsToPerform','u_captrial_test', '', true,'',oALUPD_testsToPerform,'u_captest.u_captestid in (select ch.u_captestid from u_captypehomolo ch where ch.captype =\''+captype+'\')',false,true);
	}
}

function addTestToPerform2(){
	if(window.opener.parent.getChangesMade()) {
		alert(top.saveBeforeContinueMsg);
		top.closePopupWindow();
	}else{
	return true;
	}
}