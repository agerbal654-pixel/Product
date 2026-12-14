function UnblockPallets(){

//var ajaxValidationReturn;

this.checkReasonCodeandQI= function()
{
    var incidentid = decodeURIComponent(sapphire.page.maint.getSelectedKeyId1());
    if(confirm('You are going to unblock selected Pallets linked with the Incident '+incidentid+'. Do you want to continue?')){
	var reasonCode = decodeURIComponent(sapphire.page.maint.getSelectedColumnValue('u_reasoncode'));
	    if(reasonCode === null || reasonCode === ''){
	        sapphire.ui.dialog.alert('Reason Code value not present on the Incident. Operation not allowed.');
	        return false;
	    }
	    else{
            var palletsArr = [];  // Empty array
            palletsArr = top._nav_frame1.maint_iframe.a1_newpallets;  // Assigning value from maint_iframe.a1_newpallets
            var palletIdsArr = [];
            if(palletsArr.length>0){
                for(var i = 0; i< palletsArr.length; i++) {
                    var isChecked = top._nav_frame1.maint_iframe.document.getElementById('selector_newpallets_row_' + i).checked;
                        if(isChecked) {
                            var palletid= palletsArr[i][0];
                            palletIdsArr.push(palletid);
                            var qualityInspection = palletsArr[i][2];
                            if (qualityInspection === null || qualityInspection === 'N') {
                            sapphire.ui.dialog.alert('Please select Pallets with Quality Inspection = "Yes" only.');
                            return false;
                            }
                        }
                    }
                }
            }
            if(palletIdsArr.length>0){
                var palletStr = palletIdsArr.join(";");
                var actionForm = top._nav_frame1.document.getElementById('submitdata'); // how to get submitdata form
                addField( actionForm, 'hidden', 'action_palletid', palletStr, 'action_palletid' ); // set the value for action props
                addField( actionForm, 'hidden', 'action_reasoncode', reasonCode, 'action_reasoncode' ); // set the value for action props
                return true;
            }
	    }
    }
}
if( unBlockPallet==null || typeof(unBlockPallet)== 'undefined') {
   var unBlockPallet = new UnblockPallets();
}
