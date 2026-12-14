/**
 * @author Rodolphe MIGNOT
 * @version 2011/12/02
 */



/**
 * @author Rodolphe MIGNOT
 * @version 2011/12/02
 * @description Used to check the of a column for selected items on the list page.
 * All selected rows must have the same value.
 */
function checkRequestStatusToGenWO(columnid, columnname, value){
	var sReqStatus = top.sapphire.page.list.getSelected(columnid).split('%3B');
	for(var i=0 ; i<sReqStatus.length ; i++){
		if(sReqStatus[i] != value){
			//sapphire.ui.dialog.alert("All selected items must have the "+columnname+" '"+value+"'");
			alert("All selected items must have the "+columnname+" '"+value+"'");
			return false;
		}
	}
	return true;
}