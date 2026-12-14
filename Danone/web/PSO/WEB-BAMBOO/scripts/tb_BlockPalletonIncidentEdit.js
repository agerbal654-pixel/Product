function BlockPallets(){

let ajaxValidationReturn = '';

this.checkReasonCode= function()
{
	var reasonCode = decodeURIComponent(sapphire.page.maint.getSelectedColumnValue('u_reasoncode'));
	    if(reasonCode == null || reasonCode == ''){
	        sapphire.ui.dialog.alert("Reason Code value not present on the Incident. Operation not allowed.");
	        return false;
	    }
	    else{
	        sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.QualityInspectionAndReasonCodeofLinkedPallets', 'blockPallet.checkQIandReasonCode', {'incidentid': decodeURIComponent(sapphire.page.maint.getSelectedColumnValue('incidentid'))}, true, true);
	        console.log('ajaxValidationReturn'+ ajaxValidationReturn);
	        return ajaxValidationReturn;
	    }
}

this.checkQIandReasonCode= function(checkQIReasonCode){
    console.log('Blocking pallets')
	if(checkQIReasonCode == 'true'){
		sapphire.ui.dialog.alert("One or more Pallets linked to this Incident are already set to Quality Inspection = ‘Yes’. Operation not allowed.");
		ajaxValidationReturn = false;
	}
	else if(checkQIReasonCode == 'Similar'){
		sapphire.ui.dialog.alert('At least one included Pallet is found to be connected to other Incidents with the respective Incident Reason Codes not different (duplicates Reason Codes found). Operation not allowed.');
		ajaxValidationReturn = false;
	}
	else if(checkQIReasonCode == 'NotSimilar'){
        ajaxValidationReturn = true;
	}
    }
}
var blockPallet= new BlockPallets();