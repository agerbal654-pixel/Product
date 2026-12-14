function getFileImport(){
	 var filepath=document.maint_iframe.filepath.value;
	 if (filepath!=''){
	    var myForm = document.getElementById( 'submitdata' );
	    if (typeof(myForm.action_filepath) == 'undefined'){
		    addField (myForm,
		                'hidden',
		                'action_filepath',
		                filepath,
		                'action_filepath');
		}
		else{
		    document.submitdata.action_filepath.value = filepath;
		}
		return true;
	}
else
	{
		top.showMessage("Veuillez selectionnez un fichier import");
	return false;
}
}

function getReturnValue(idx){
		var selectedIds = getSelectedIds();
		var tabSelected = selectedIds.split('%3B');
		var val="";
		for(var i=0;i<tabSelected.length;i++)
		{
			  var tabvalue = tabSelected[i].split('|');
			  if (tabvalue.length>idx)
			  	if (val=="")
			 			val=tabvalue[idx];
			 		else
			 			val+='%3B'+tabvalue[idx];
		}
		return val;
}







