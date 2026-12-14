/*
@Author : Zine Fenjar;
@Date : 14/11/2018 09:41
@Description : Setting value of default field
@webpage : LV_IncdtMailQN (U)
*/

function validateStatusIsNew(){
	if (getChangesMade()) {
	    top.showMessage("Please save changes.");
	    return false;
	 }
	var vQnstatus = sapphire.page.maint.getFieldValue('u_qnstatus');
	
	if (Boolean(vQnstatus)) {
		if(vQnstatus != '10'){
			sapphire.ui.dialog.alert(sapphire.translate('This is not a new QN.'));
			return false;
		}
	}
    return true;
}

function validateStatusIsNotNew(){
	if (getChangesMade()) {
	    top.showMessage("Please save changes.");
	    return false;
	  }
	var vQnstatus = sapphire.page.maint.getFieldValue('u_qnstatus');
	
	if (Boolean(vQnstatus)) {
		if(vQnstatus == '10'){
			sapphire.ui.dialog.alert(sapphire.translate('This is a new QN, not an update.'));
			return false;
		}
	}
    return true;
}