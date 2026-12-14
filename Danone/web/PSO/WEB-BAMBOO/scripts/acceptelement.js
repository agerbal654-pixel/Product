function acceptEntry(){

	var formname = "submitdetail";
	//on récupère la clé de la lookup
	var lookupkeyid1 = getSelectedIds();
	//add action fields to list page
	window.opener.CheckFieldAndAdd(formname, "action_lookupkeyid1", lookupkeyid1);

	//var lookupcallback = document.getElementById("action_lookupcallback").value;
	window.opener.actionbuttonscript('Genes', 'genesTB', 'lier', 'submitdetail', '', '' , '', '' ) ;
	window.close();
}

function acceptSelectedIdForAction(sdcid, toolbarid, buttonid, formid){

  try{
	//Get Selected Ids
	var lookupkeyid1 = getSelectedIds();

	//Add action fields to list page
	window.opener.CheckFieldAndAdd(formid, "action_lookupkeyid1", lookupkeyid1);

	//Execute action button
	window.opener.actionbuttonscript(sdcid, toolbarid, buttonid, formid, '', '' , '', '' ) ;
	window.close();

  }

  catch(e){
	top.shoMessage("Javacsript error ! " + e);
  }

}