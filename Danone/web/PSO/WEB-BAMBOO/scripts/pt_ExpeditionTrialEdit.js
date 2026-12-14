sapphire.events.attachEvent(this,'onload', setDescription);

function setDescription(){
	var pildesc = sapphire.page.maint.getSelectedColumnValue('pildesc');
	var expetrialdesc=sapphire.page.maint.getSelectedColumnValue('expetrialdesc');
	if (expetrialdesc==''){
		sapphire.page.maint.setFieldValue('sdiedit', 'expetrialdesc', pildesc,'', false, true);
	}
}
