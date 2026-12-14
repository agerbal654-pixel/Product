function getPlanidAnalysis () {

	var planid = parent.opener.document.getElementById('submitdetail').keyid1.value;
	addField (document.submitdata, 'hidden', 'action_planid', planid, 'action_planid');

	return true;

}

