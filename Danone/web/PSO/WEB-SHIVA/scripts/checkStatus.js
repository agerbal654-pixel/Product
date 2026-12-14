/*
 Author: Marc Couture
 Creation Date: 2011/11/02
 Description: Script for checking status of an element from a list
 Web Page: Request16SList
 
 
 */

function checkStatus(column,statusToCheck,message){ 
	var itemsselected = getSelectedIds();
	
	if(itemsselected == ''){
		sapphire.ui.dialog.alert('Select at least one item.');
		return false;
	}
	
	var status = sapphire.page.list.getSelectedValue(column,'').split('%3B');
	document.submitdata.action_keyid1.value = itemsselected.replaceAll('%3B',';');
	
	var statutOK = true;
	for(var i=0;i<status.length;i++){
		if(statusToCheck.lastIndexOf(status[i]) == -1 ){
			statutOK = false;
		}
	}
	if (!statutOK){
		sapphire.ui.dialog.alert(message);
	}
	return(statutOK);
}