
function fieldValue(fieldId, fieldName, valuesRequired){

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
		top.showMessage('Item(s) "' + errorSampleIdForWrongStatus.substr(0, errorSampleIdForWrongStatus.length - 3) + '" are not at required value(s): ' + valuesRequired.replace(/;/g," - "));

        return false;
    }
	return true;
}

function FieldValue(fieldId, fieldName, valuesRequired){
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