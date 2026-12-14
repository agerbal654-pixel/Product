
function initBlowingRefCopy(){

	if(getChangesMade()) {
		sapphire.alert(top.saveBeforeContinueMsg);
		return false;

	}else{

		var blowingRefId = sapphire.page.elements.sdcLinkMaint.getSelected('blowingref','u_blowingrefid');

		if(blowingRefId == ''){
			top.sapphire.translate(top.showMessage("You need to select one item first."));
		}else{
			/*
			if(blowingRefId.split('|').length > 1){
				top.sapphire.translate(top.showMessage(top.dsSelectOnlyOneItemMsg));
			}else{
				addField(document.forms['submitdetail'], 'hidden','action_u_blowingrefid',blowingRefId,'action_u_blowingrefid');
				return true;
			}
			*/

			addField(document.forms['submitdetail'], 'hidden','action_u_blowingrefid',blowingRefId.replaceAll('\|', ';'),'action_u_blowingrefid');
			return true;

		}

		return false;

	}
}