

function saveNextpage()
{
	var copie=document.maint_iframe.copie.value;
	if (copie!='')
	{
		if (isNaN(parseInt(copie)))
		{
	 		alert('Invalid Number');
		}
		else
		{
		parent.addTaskVariable("copie", document.maint_iframe.copie.value);
  	parent.callNextPageLS(false);
		}
  }
}