function initInjectionRef(){

	if(getChangesMade()) {
		sapphire.alert(top.saveBeforeContinueMsg);
		return false;

	}else{

		var injectionrefid = sapphire.page.elements.sdcLinkMaint.getSelected('injref','u_injectionrefid');

		if(injectionrefid == ''){
			top.sapphire.translate(top.showMessage("You need to select one item first."));
		}else{
			if(injectionrefid.split('|').length > 1){
				top.sapphire.translate(top.showMessage(top.dsSelectOnlyOneItemMsg));
			}else{
				addField(document.forms['submitdetail'], 'hidden','action_u_injectionrefid',injectionrefid,'action_u_injectionrefid');
				return true;
			}
		}

		return false;
	}

}

function initInjectionRefCopy(){

	if(getChangesMade()) {
		sapphire.alert(top.saveBeforeContinueMsg);
		return false;

	}else{

	var injectionrefid = sapphire.page.elements.sdcLinkMaint.getSelected('injref','u_injectionrefid');

	if(injectionrefid == ''){
		top.sapphire.translate(top.showMessage("You need to select one item first."));
	}else{
		/*if(injectionrefid.split('|').length > 1){
			top.sapphire.translate(top.showMessage(top.dsSelectOnlyOneItemMsg));
		}else{
			addField(document.forms['submitdetail'], 'hidden','action_u_injectionrefid',injectionrefid,'action_u_injectionrefid');
			return true;
		}*/

		addField(document.forms['submitdetail'], 'hidden','action_u_injectionrefid',injectionrefid.replaceAll('\|', ';'),'action_u_injectionrefid');
		return true;
	}

	return false;
	}
}