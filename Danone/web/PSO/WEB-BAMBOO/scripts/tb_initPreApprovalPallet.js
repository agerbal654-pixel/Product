/**
 *	Copyright (c) 2016 LabVantage SPLIMS.  All rights reserved.
 */
/**
 * 	@author Said MOJEMMI
 *	@version
 * 		$Author: dsoares $
 * 		$Source: jboss-eap-5.1\jboss-as\server\labvantage60\deploy\labvantage.ear\sapphire.war\WEB-BAMBOO\scripts\
 * 		$Revision: 1.1.1.1 $
 * 		$Date: 2021/07/30 07:15:01 $
 * 		$Id: onloadDatasetLookup.js,v 1
 */


function InitPreApprovalPallet(){
	
	
var batchstatus = sapphire.page.list.getSelectedValue('batchstatus').split('%3B');

var nbRow = sapphire.page.list.getSelectedKeyId1().split('%3B').length;

for(var i = 0; i < nbRow; i++){
	if(batchstatus[i] == 'O'|| batchstatus[i] == 'IP'|| batchstatus[i] == 'AD'){
		return true;
	}else{
		sapphire.ui.dialog.alert(sapphire.translate('Please only select batches in the following statuses :  Open, InProgress or Awaiting Decision'));
		return false;
	}

}

	
}  