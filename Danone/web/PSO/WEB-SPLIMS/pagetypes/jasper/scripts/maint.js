
window.attachEvent('onload',onloadFile);


function onloadFile()
{
	var rows = document.sdiedit.__pr_rows.value;
	for (var i=0 ; i<rows;i++)
	{
		var parentpath=document.sdiedit.document.getElementById('pr'+i+'_path').parentNode;
		var button = document.createElement("input");
		button.id="pr"+i+"_path_button";
		button.name="pr"+i+"_path";
	 	button.value="Browser";
	 	button.type="button";
	 	button.attachEvent("onclick",filebrowser);
	 	button.onclick="lookupfilesystem('pr'"+i+"'_path','jasper','C:\\',false,false)";
	 	parentpath.appendChild(button);
	}
}

function filebrowser()
{
	var oObject = event.srcElement;
	var pathjr=document.sdiedit.document.getElementById(oObject.name).value;
	lookupfilesystem(oObject.name,'jasper','',false,false);	
}


function lookupfilesystem( fieldid, fileType, baseDir, relative, forceSub ) {
	var left = ( window.screen.availWidth / 2 ) - 250;
	var top = ( window.screen.availHeight / 2 ) - 150;
	if ( newlookup ) newlookup.close();
	var urlArgs = "";
	if ( relative == null ) {
		if ( baseDir != null && baseDir.length > 0 ) {
			relative = true;
		 }
		 else {
			relative = false;
		}
	}
	if ( relative ) forceSub = true; //have not done the ../.. stuff yet
	if ( fileType != null && fileType.length > 0 ) urlArgs += "&filetype=" + fileType;
	if ( baseDir != null && baseDir.length > 0 ) urlArgs += "&basedir=" + baseDir;
	if ( forceSub != null && forceSub ) urlArgs += "&forcesub=Y";
	if ( relative ) urlArgs += "&relative=Y";
	newlookup = window.open( "rc?command=file&file=WEB-CORE/lookup/filesystem.jsp&fieldid=" + fieldid + urlArgs, "", "resizable=no,scrollbars=no,height=300,width=550,left=" + left + ",top=" + top );
}