sapphire.events.attachEvent(this,'onload', setDescription);

function setDescription(){
	var pildesc = sapphire.page.maint.getSelectedColumnValue('pildesc');
	var pallettrialdesc=sapphire.page.maint.getSelectedColumnValue('pallettrialdesc');
	if (pallettrialdesc==''){
		sapphire.page.maint.setFieldValue('sdiedit', 'pallettrialdesc', pildesc,'', false, true);
	}
}
