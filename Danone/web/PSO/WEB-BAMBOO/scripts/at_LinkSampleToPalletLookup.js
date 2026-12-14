function initLinkSample(){
	
	var palletid = opener.sapphire.page.maint.getKeyId1();
	
	var FormId = 'submitdata';
    var form = document.forms[FormId];
    
    if (typeof(form.action_palletid) == 'undefined')
        addField(form, 'hidden', 'action_palletid', palletid, 'action_palletid');
    else
        document.submitdata.action_palletid.value = palletid;
    
    return true;
}