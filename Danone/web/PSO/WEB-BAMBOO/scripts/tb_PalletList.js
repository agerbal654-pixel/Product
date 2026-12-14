function checkIfIncidentExist(){

	sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.CheckOpenedIncident', 'validateUsageDecision', {'u_palletid': decodeURIComponent(sapphire.page.list.getSelectedKeyId1())}, true, true);
	return ajaxValidationReturn;
}

function validateUsageDecision(incidents_exists){

	if(incidents_exists){
		ajaxValidationReturn = confirm("Incident found with a status different than Completed, Closed and Cancelled: '"+incidents_exists+".\nDo you want to continue ? ");
	}
	else {
		ajaxValidationReturn = true;
	}

}
function checkPalletStatusAQS()
{
	var sPalletAnalStatus = decodeURIComponent(sapphire.page.list.getSelectedValue("analyticalstatus")).split(";");
	for (var i=0;i<sPalletAnalStatus.length;i++) {
	    if(sPalletAnalStatus[i]!= "AQS"){
	        sapphire.alert(sapphire.translate("The status of this pallets is not Awaiting decision QC shipment"));
	        return false;
	    }
	}
	return true;

}

function validatePalletUsageDecision3(palletid_id_in_AQS)
{

	if(palletid_id_in_AQS=="Y"){
		sapphire.ui.dialog.alert("Invalid status");
		ajaxValidationReturn = false;

	}else {
		ajaxValidationReturn = true;
	}
}

function checkBatchesStatus()
{
	sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.PaletteReleaseDecisionWarningMessage1', 'validatePalletUsageDecision1', {'u_palletid': decodeURIComponent(sapphire.page.list.getSelectedKeyId1())}, true, true);
	return ajaxValidationReturn;
}


// checking conditions for both incidents and batches and printing whichever applicable(Bamboo - 335 -- puja.agarwal)
function validatePalletUsageDecision1(batchesAndIncidents)
{
	if(batchesAndIncidents)
	{
	    var batchandIncidentArr = batchesAndIncidents.split('##||||##');

	    if(batchandIncidentArr[0].length > 0 && batchandIncidentArr[1].length > 0){
	        var message = confirm("The selected pallet(s) belongs to Batch "+batchandIncidentArr[0]+" which is/are not in Awaiting Decision. The pallet/s is/are in Quality Inspection - "+ batchandIncidentArr[1]+"\nDo you want to continue? ");
		    ajaxValidationReturn = message;
		}
		else if(batchandIncidentArr[0].length > 0){
		    var message2 = confirm("The selected pallet(s) belongs to Batch "+batchandIncidentArr[0]+" which is/are not in Awaiting Decision.\nDo you want to continue? ");
		    ajaxValidationReturn = message2;
		}
		else if(batchandIncidentArr[1].length > 0)
		    ajaxValidationReturn = confirm("The pallet/s is/are in Quality Inspection - "+ batchandIncidentArr[1]+"\nDo you want to continue? ");

		else{
            ajaxValidationReturn = true;
        }
	}
	else
	{
		ajaxValidationReturn = true;
	}
}

function checkIncidentsAndConformity()
{
	sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.PaletteReleaseDecisionWarningMessage2', 'validatePalletUsageDecision2', {'u_palletid': decodeURIComponent(sapphire.page.list.getSelectedKeyId1())}, true, true);
	return ajaxValidationReturn;
}


function validatePalletUsageDecision2(msg)
{
    
	if(msg!=""){
		ajaxValidationReturn = confirm( msg );//confirm( msg + "Do you want to continue ? ");
	}else {
		ajaxValidationReturn = true;
	}
}

var ajaxValidationReturn;

function initUnlinkPallets(){
	var incidentid = sapphire.page.request.data.incidentid;
	sapphire.util.dom.setFormField('submitdata', 'incidentid', incidentid);
	return true;
}