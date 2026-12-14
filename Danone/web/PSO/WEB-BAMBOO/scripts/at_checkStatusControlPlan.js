/**
 * @author kayrault
 * @version 31/07/2017
 * @description Check status on a Control Plan
 * <BR>Web Page :
 */

 function checkStatus(){
 	var status = sapphire.page.list.getSelectedValue('planstatus');

 	if ((status == 'Approved') ^ (status == 'Expired')){
 		sapphire.alert('You can\'t modify an approved or expired Control Plan. ');
 		return false;
 	}
 	return true;
 }