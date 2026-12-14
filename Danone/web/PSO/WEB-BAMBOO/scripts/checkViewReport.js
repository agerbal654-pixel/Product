/*
	Check if only One Item is Selected On Parent Page.
*/


function checkViewReport() {

	if(getAndSetAtLeastOneSelectionForACB()){

		var keyid1 = getKeyId1FromParentPage();

		if(keyid1.split(";").length > 1){
			top.showMessage("Only one item can be selected on parent page.");
			return false;
		} else {
			return true;
		}

	}

}