/**
 * @author Rachid AHMED
 * @version 17/05/2018
 * @description Check WorkOrder status before send to lab.
 * <BR>Web Page : WorkOrderMaint (U)
 */

function checkWorkorderStatusSendToLab(){
	var workorderstatus = sapphire.page.maint.getSelectedColumnValue('status');
	if(workorderstatus=='Cancelled' || workorderstatus=='In Progress' || workorderstatus=='Completed' || workorderstatus=='Invoiced' ){
		sapphire.alert(top.sapphire.translate('The status of the Work Order does not allow sending.'));
		return false;
	}else{
		return true;
	}
}


function checkWorkorderStatusCancel(){
	var workorderstatus = sapphire.page.maint.getSelectedColumnValue('status');
	if(workorderstatus=='Initial' || workorderstatus=='Sent to lab' ){
		return true;
	}else{
		sapphire.alert(top.sapphire.translate('Action failed : One of the selected WorkOrders is not at "Initial" or "Sent to lab" status'));
		return false;
		
	}
}
