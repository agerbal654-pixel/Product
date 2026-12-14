/**
 *	Projet SPLIMS
 *
 *	Description : Script to control button. Check if value required are ok.
 *
 *	@param
 *		$fieldId: Name of keyid1 field. This field need to have the property "Return Value" to "Yes" on listpage.
 *		$fieldName: Name of field to check. This field need to have the property "Return Value" to "Yes" on listpage.
 *		$valuesRequired: List of values need to access to the functionnality separated by ";".
 * 	@author Emmanuelle GICQUELLO
 *	@version: 09/04/03 $
 *
 */
function isFieldValue(fieldId, fieldName, valuesRequired){

    var selectedItemsIds = getSelectedIds();
	var valuesNeedTab= new Array();

    var errorStatusCount = 0;
    var errorSampleIdForWrongStatus = "";

    if(selectedItemsIds == ""){
        top.showMessage(top.selectAtleastOneItemMsg);
        return false;
    }

	// For each item
    for(var i = 0; i < selectedItemsIds.split("%3B").length; i++) {
		var value = eval('selectedItemsIds.split("%3B")[i].split("|")[getColIndex("' + fieldName + '")]');
		var result = valuesRequired.search(value);

		if(result == -1){
            errorStatusCount++;
            errorSampleIdForWrongStatus += eval('selectedItemsIds.split("%3B")[i].split("|")[getColIndex("' + fieldId + '")]') + " - ";
        }
    }

    if(eval(errorStatusCount) > 0){

		top.showMessage('Items "' + errorSampleIdForWrongStatus.substr(0, errorSampleIdForWrongStatus.length - 3) + '" are not at required value(s): ' + valuesRequired.replace(/;/g," - "));

        return false;
    }
    else{
    	return true;
    }
}

function verifyFieldValue(fieldid, value){
	var values = sapphire.page.list.getSelectedValue('requeststatus');
	if(values.length > 0){
		var tabVal = values.split('%3B');
		for (var int = 0; int < tabVal.length; int++) {
			if(tabVal[int] != value){
				alert(sapphire.translate("Items don't have the required value "+value));
				return false;
			}
		}
	}
	return true;

}





