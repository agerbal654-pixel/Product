function getAndSetPlateRackDeleted()
{
	var plateid='';
	var racktubeid='';
	var plateNb=0;
	var racktubeNb=0;
	if (typeof(document.maint_iframe.plate)!='undefined')
	{
		plateNb=document.maint_iframe.plate.__pr_rows.value;
	}
	if (typeof(document.maint_iframe.racktube)!='undefined')
	{
		racktubeNb=document.maint_iframe.racktube.__pr_rows.value;
	}
	for (var p=0;p<plateNb;p++)
	{
		if (eval('document.maint_iframe.plate.pr'+p+'_deleted.value=="Yes"'))
		{
			var keyid1=eval('document.maint_iframe.plate.__pr'+p+'_key.value').split(';')[0];
			plateid+=';'+keyid1;
		}
		
	
	}
	
	for (var r=0;r<racktubeNb;r++)
	{
		if (eval('document.maint_iframe.racktube.pr'+r+'_deleted.value=="Yes"'))
		{
			var keyid1=eval('document.maint_iframe.racktube.__pr'+r+'_key.value').split(';')[0];
			racktubeid+=';'+keyid1;
			
		}
	}
	if (plateid.length>0)
		plateid=plateid.substring(1);
	if (racktubeid.length>0)
		racktubeid=racktubeid.substring(1);
   var actionFormId = 'submitdata';
    var actionForm = document.getElementById( actionFormId );
  if (typeof(actionForm.action_plateid) == 'undefined')
  {
	    addField (actionForm,'hidden','action_plateid',plateid,'action_plateid');
	   	addField (actionForm,'hidden','action_racktubeid', racktubeid,'action_racktubeid');
	}
	else
	{
	    document.submitdata.action_plateid.value = plateid;
	    document.submitdata.action_racktubeid.value = racktubeid;
	}
	return true;
	
}

