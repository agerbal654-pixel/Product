function MakeUsageDecision(){

let ajaxValidationReturn = '';

this.checkReasonCode= function()
{
    var palletIds= decodeURIComponent(sapphire.page.maint.getSelectedKeyId1());
	var usageDecisionNew = decodeURIComponent(sapphire.page.maint.getSelectedColumnValue('status'));
	var qualityInspection = '';
	var currentUsageDecision = '';
	var numRows = maint_iframe.__pr_rows.value;
	if(numRows>1){
        for (let i = 0; i < numRows ; i++) {
    	    let isChecked = maint_iframe.document.getElementById('__pr' + i).checked;
    	    if(isChecked) {
    		    qualityInspection =  qualityInspection+';'+maint_iframe.document.getElementById('pr'+i+'_qualityInspection').value; //Aggregate QI of pallet
    		    var curr = maint_iframe.document.getElementById('pr'+i+'_usageDecision').value;
    		    if(curr===''){
    		    curr = 'NA'
    		    }
    		    currentUsageDecision = currentUsageDecision+';'+curr //Current Usage Decision

    	    }
        }
        var lengthQI = qualityInspection.length;
        qualityInspection = qualityInspection.substring(1);
        var lengthCUD = currentUsageDecision.length;
        currentUsageDecision = currentUsageDecision.substring(1);
    }
    else{
        qualityInspection = maint_iframe.document.getElementById('pr0_qualityInspection').value
        var curr = maint_iframe.document.getElementById('pr0_usageDecision').value;
          if(curr===''){
                curr = 'NA'
            }
        currentUsageDecision = curr;
    }
    //As per JIRA-335, all status changes except from Null and Approved sources are to be blocked(puja.agarwal)
    if(currentUsageDecision.includes('Rejected')||currentUsageDecision.includes('Reworked')||currentUsageDecision.includes('Rejected after Approved')||currentUsageDecision.includes('Reworked after Approved')||currentUsageDecision.includes('Approve Partially for QC Shipement')||currentUsageDecision.includes('Unrestricted')||currentUsageDecision.includes('Quality')||currentUsageDecision.includes('Block')){
        sapphire.ui.dialog.alert("Unpermitted status change detected. Operation not allowed.");
        return false;
        }
	sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.MakeUsageDecisionQICheck', 'makeUsageDecision.checkReasonCodeandUD', {'u_palletid': palletIds,'newUsageDecision': usageDecisionNew, 'qualityInspection': qualityInspection, 'currentUsageDecision':currentUsageDecision}, true, true);
    return ajaxValidationReturn;
}

this.checkReasonCodeandUD= function(checkCurrentUDandReason){

    if(confirm("You are going to change the existing status of one or more pallets. Do you want to continue?"))
    {
    if(checkCurrentUDandReason === 'notAllowed'){
        sapphire.ui.dialog.alert("Unpermitted status change detected. Operation not allowed.");
        ajaxValidationReturn = false;
    }
    else if(checkCurrentUDandReason === 'Similar'){
        sapphire.ui.dialog.alert("Unpermitted base conditions relating to Reason Code detected for one/more Pallets, related to usage of 'Rejected'. Operation not allowed.");
        ajaxValidationReturn = false;
    }
    else{
        ajaxValidationReturn = true;
    }

    }
}
}
var makeUsageDecision= new MakeUsageDecision();