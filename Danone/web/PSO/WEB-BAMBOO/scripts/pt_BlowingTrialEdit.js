sapphire.events.attachEvent(this,'onload', setDescription);

function setDescription(){
	var pildesc = sapphire.page.maint.getSelectedColumnValue('pildesc');
	var blowingtrialdesc=sapphire.page.maint.getSelectedColumnValue('blowingtrialdesc');
	if (blowingtrialdesc==''){
		sapphire.page.maint.setFieldValue('sdiedit', 'blowingtrialdesc', pildesc,'', false, true);
	}
}
