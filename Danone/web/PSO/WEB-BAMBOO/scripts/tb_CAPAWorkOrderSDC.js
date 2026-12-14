/*
@Author : jdelage
@Date : 16/06/2021 09:41
@Description : Setting value of default field
@webpage : LV_WorkOrderPopMaint (R5)
*/

/* remarks select a template remove status ,sourcesdcid and sourcekeyid1 define by OOB. Before Save it is setting.
* Source : WEB-OPAL/pagetypes/capa/scripts/pt_lv_workorderpopmaint.js
*/
function setSourceAndKeyid1(){
	var mode =  maint_iframe.document.getElementById('mode').value;
	if ( mode == 'Add' ) {
        var sSDCid = document.getElementById('action_sourcesdcid').value;
        var sKeyiD1 = document.getElementById('action_sourcekeyid1').value;
        if ( sSDCid == 'LV_Incdt' ) {
            maint_iframe.document.getElementById('pr0_workorderstatus').value = 'Pending';
        }

        maint_iframe.document.getElementById('pr0_sourcesdcid').value = sSDCid;
        maint_iframe.document.getElementById('pr0_sourcekeyid1').value = sKeyiD1;

	}
	return true;
}