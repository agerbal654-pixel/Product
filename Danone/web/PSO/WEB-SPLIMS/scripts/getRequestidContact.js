
function getRequestidContact () {

	var user = document.submitdata.action_keyid1.value;
	var usertab = user.split(';');
	var key ='';
	for (var i=0 ; i<usertab.length ; i++){
		key = key + ';' + parent.opener.document.getElementById('submitdetail').action_keyid1.value;
	}

	if (key.length>0)
	{
	 key=key.substring(1);
	}

	document.submitdata.action_keyid2.value = key;
	document.submitdata.action_keyid3.value = usertab.length;
	return true;
}

