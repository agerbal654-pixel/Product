sapphire.events.attachEvent(this,'onload', setDescription);

function setDescription(){
	var pildesc = sapphire.page.maint.getSelectedColumnValue('pildesc');
	var injectiontrialdesc=sapphire.page.maint.getSelectedColumnValue('injctiontrialdesc');
	if (injectiontrialdesc==''){
		sapphire.page.maint.setFieldValue('sdiedit', 'injctiontrialdesc', pildesc,'', false, true);
	}
}

/**
*
*
*	Script Open Page with u_injectionrefid to Open Edit PAge (on Button Edit element Page InjectionRef)
*
*
*/

function editInjectionRef() {

    if(getChangesMade()) {
		sapphire.alert(top.saveBeforeContinueMsg);
		return false;
	}
	var selecteditems = sapphire.page.elements.sdcLinkMaint.getSelected ('injref', 'u_injectionrefid').replace(new RegExp('\\|', 'g'), ';');
	if(selecteditems==''){
	    sapphire.alert(top.selectItemsMsg);
		return false;
	}
	if(selecteditems.indexOf(';')>-1){
		sapphire.alert(top.selectOnlyOneItemMsg);
		return false;
	}

	var oPL = sapphire.util.propertyList.create();
	oPL.set('sdcid','InjectionRef');
	oPL.set('mode','Edit');
	oPL.set('keyid1',selecteditems);
	sapphire.ui.dialog.open('', 'rc?command=page&page=InjectionRefPopup','true','','',null, sapphire.util.propertyList.toForm(oPL), 'true');
	setPageLoadCompleted();
}


function viewInjectionRef() {


	var selecteditems = sapphire.page.elements.sdcLinkMaint.getSelected ('injref', 'u_injectionrefid').replace(new RegExp('\\|', 'g'), ';');
	if(selecteditems==''){
	    sapphire.alert(top.selectItemsMsg);
		return false;
	}
	if(selecteditems.indexOf(';')>-1){
		sapphire.alert(top.selectOnlyOneItemMsg);
		return false;
	}

	var oPL = sapphire.util.propertyList.create();
	oPL.set('sdcid','InjectionRef');
	oPL.set('mode','View');
	oPL.set('keyid1',selecteditems);
	sapphire.page.navigate('rc?command=page&page=InjectionRefView','N','_blank',sapphire.util.propertyList.toForm(oPL));
	setPageLoadCompleted();
}