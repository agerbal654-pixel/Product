function confirmDeleteTI(){
	var tabTISdc = sapphire.page.list.getSelectedValue('linksdcid').split('%3B');
	
	for(var i=0; i<tabTISdc.length; i++){
		if(tabTISdc[i] != 'Study'){
			sapphire.ui.dialog.alert(sapphire.translate('Only trackitem linked to Study SDC can be deleted '));
			return false;
		}
	}
	
	var deleteTIResponse = sapphire.ui.dialog.confirm("Warning", "Warning: Are you OK to delete the selected reservation? "); 
	
	deleteTIResponse.yescallback = yesConfirmDeleteTIFunc;
	deleteTIResponse.nocallback = noConfirmDeleteTIFunc;
	
	
}

function yesConfirmDeleteTIFunc () {
	var Form = document.forms['submitdata'];


	if ( typeof(Form.action_keyid1) == 'undefined' ) {  addField (Form ,'hidden','action_keyid1',sapphire.page.list.getSelectedKeyIds().replaceAll('%3B',';'),'action_keyid1'); }
	else { document.submitdata.action_keyid1.value = sapphire.page.list.getSelectedKeyIds().replaceAll('%3B',';'); }
	continueDelete();
}
function noConfirmDeleteTIFunc () {
	return false;
}