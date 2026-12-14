sapphire.events.attachEvent(this,'onload', setDescription);

function setDescription(){
	var pildesc = sapphire.page.maint.getSelectedColumnValue('pildesc');
	var bottletrialdesc=sapphire.page.maint.getSelectedColumnValue('bottletrialdesc');
	if (bottletrialdesc==''){
		sapphire.page.maint.setFieldValue('sdiedit', 'bottletrialdesc', pildesc,'', false, true);
	}
}

function addTestToPerform(){
	if(getChangesMade()) {
		sapphire.alert(top.saveBeforeContinueMsg);

	}else{
		var bottletrialid = sapphire.page.maint.getSelectedKeyId1();
		dataView.addDataViewRowFromLookup('rc?command=page&page=BottleTestLookup','BottleTest','', '',true,'u_bottletestid;bottletestdesc;protocolnumber;quantity','Bottle Test ID;Description;Protocol Number;Quantity','u_bottletestid;bottletestdesc;protocolnumber;quantity','TestsToPerform','u_bottletrial_test', '', true,'',oALUPD_TestsToPerform,'',false,true);
	}
}