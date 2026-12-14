function init_DE_WO(){

	var batchid = document.getElementsByName('param1')[0].value;
	if(typeof(batchid)=='undefined'){
		top.showMessage('Unable to get param1 value.');
		return false;
	}
	if (typeof(document.submitdata.action_batchid) == 'undefined'){
		addField (document.getElementById('submitdata'), 'hidden', 'action_batchid', '', 'action_batchid');
	}
	document.getElementById('submitdata').action_batchid.value = batchid;
	return true;
}