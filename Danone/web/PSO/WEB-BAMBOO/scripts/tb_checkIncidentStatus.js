/*
@author smaigne
@version 2014/06/03
@description: It is used to check the confirmation of deletion of an incident.
Adaptation of OOB script on Active Incident List: WEB-OPAL/pagetypes/capa/scripts/advancedtoolbar_lv_incdtapprlist.js for the maintenance page.
WebPage : LV_IncdtActiveMaint
*/


function checkstatus() {

    var incidentstatus = sapphire.page.maint.getFieldValue('incidentstatus');
    var actionPlans = sapphire.page.maint.getFieldValue('ap_count');
    var workOrders = sapphire.page.maint.getFieldValue('wo_count');

  	if (incidentstatus == 'Initial' || incidentstatus == 'Rejected' || incidentstatus == 'PendingApproval'){
  		top.showMessage( 'You cannot closed incident at Initial, Rejected or PendingApproval status.' );
        return false;
  	}
    if ( incidentstatus == 'Approved' ) {
        if ( actionPlans + workOrders == 0 ) {
            if ( confirm( top.confirmClose ) ) {
                return true;
            }
            else {
                return false;
            }
        }
        else {
            top.showMessage( top.cannotClose );
            return false;
        }
    }
    else if ( incidentstatus == 'Investigated' ) {
        if ( actionPlans + workOrders == 0 ) {
            if ( confirm( top.confirmInvestigatedClose ) ) {
                return true;
            }
            else {
                return false;
            }
        }
        else {
            top.showMessage( top.cannotClose );
            return false;
        }
    }
    else if ( incidentstatus == 'Closed' ) {
        top.showMessage( top.closedIncident );
        return false;
    }
    else if ( incidentstatus == 'InProgress' ) {
        top.showMessage( top.inProgressIncident );
        return false;
    }
    return true;
}