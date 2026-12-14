/*
    Check if the report can be generated for multiple items.
*/

function checkGenerateReport() {

	if(getAndSetAtLeastOneSelectionForACB()){

		var keyid1 = getKeyId1FromParentPage();

		if(keyid1.split(";").length > 1){

			var multipleSelection = sapphire.page.list.getSelectedValue('u_multi', '');

			if(multipleSelection != null && multipleSelection != "" && multipleSelection == "N"){

				top.showMessage("This report can not be generated for multiple items. \n\nPlease return to the previous step and select only one item.");

				return false;

			} else {
				return true;
			}

		} else {
				return true;
		}

	}

}