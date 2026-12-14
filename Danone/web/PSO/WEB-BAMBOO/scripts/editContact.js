function editContact(){

	var pageId = 'rc?command=page&page=PilotContactMaintPopUp';
	var oPL = sapphire.util.propertyList.create();
	oPL.set('sdcid','Address');
	oPL.set('keyid1', sapphire.page.maint.getSelectedColumnValue('contactid'));
	oPL.set('keyid2', 'Pilot');

	sapphire.page.navigate(pageId,'','_blank',sapphire.util.propertyList.toForm(oPL));
	setPageLoadCompleted();

}