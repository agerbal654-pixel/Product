/**
*
*
*	@param listOfArgs list of argument must be writes in fields of the submitdata form to be passed to the Java ReportVersion action
* 			args MUST be passed in the following order : sdcid, keyid1, keyid2, keyid3
*			args can be named randomly like reportitemsdcid or reportitemkeyid1
*	@example	reportitemsdcid;reportitemkeyid1;reportitemkeyid2;reportitemkeyid3
*
*/
function getAndSetItemsIds(listOfArgs){

	if(listOfArgs!=null && typeof listOfArgs != 'undefined'){
		var allKeys = getKeyids123Andsdcid(listOfArgs);
		if(allKeys==null || typeof allKeys == 'undefined'){
			var allKeys = getKeyids123Andsdcid();
		}
	}
	else{
		var allKeys = getKeyids123Andsdcid();
	}
	if(allKeys==null || typeof allKeys == 'undefined'){
		top.showMessage('Target items can\'t be retrieved.');
		return false;
	}

	//var keyid1 = allKeys[1];
	var keyid1 = '';
	if ( typeof(document.submitdata.action_sampleids) != 'undefined' ){
		keyid1=document.submitdata.action_sampleids.value;
	}
	if(keyid1==''){
		var keyid1 = getKeyId1FromParentPage();//No more get key from URL (for keyid1) cause truncated if too many values...
	}
	var keyid2  = allKeys[2];
	var keyid3  = allKeys[3];
	var sdcid  = allKeys[0];

	var reportIds = getSelectedColumnValue( "reportid;reportversionid;displaytype" ).split("|");

	if ( typeof(document.submitdata.action_keyid1) == 'undefined' ) {  addField (document.submitdata ,'hidden','action_keyid1',keyid1,'action_keyid1'); }
	else { document.submitdata.action_keyid1.value = keyid1; }

	if ( typeof(document.submitdata.action_keyid2) == 'undefined' ) {  addField (document.submitdata ,'hidden','action_keyid2',keyid2,'action_keyid2'); }
	else { document.submitdata.action_keyid2.value = keyid2; }

	if ( typeof(document.submitdata.action_keyid3) == 'undefined' ) {  addField (document.submitdata ,'hidden','action_keyid3',keyid3,'action_keyid3'); }
	else { document.submitdata.action_keyid3.value = keyid3; }

	if ( typeof(document.submitdata.action_sdcid) == 'undefined' ) {  addField (document.submitdata ,'hidden','action_sdcid',sdcid,'action_sdcid'); }
	else { document.submitdata.action_sdcid.value = sdcid; }

	if ( typeof(document.submitdata.action_reportid) == 'undefined' ) {  addField (document.submitdata ,'hidden','action_reportid',reportIds[0],'action_reportid'); }
	else { document.submitdata.action_reportid.value = reportIds[0]; }

	if ( typeof(document.submitdata.action_reportversionid) == 'undefined' ) {  addField (document.submitdata ,'hidden','action_reportversionid',reportIds[1],'action_reportversionid'); }
	else { document.submitdata.action_reportversionid.value = reportIds[1]; }

	if ( typeof(document.submitdata.action_filetype) == 'undefined' ) {  addField (document.submitdata ,'hidden','action_filetype',reportIds[2],'action_filetype'); }
	else { document.submitdata.action_filetype.value = reportIds[2]; }

	return true;
}


function viewVersionnedReport(listOfArgs){

	if(listOfArgs!=null && typeof listOfArgs != 'undefined'){
		var allKeys = getKeyids123Andsdcid(listOfArgs);
		if(allKeys==null || typeof allKeys == 'undefined'){
			var allKeys = getKeyids123Andsdcid();
		}
	}
	else{
		var allKeys = getKeyids123Andsdcid();
	}
	if(allKeys==null || typeof allKeys == 'undefined'){
		top.showMessage('Target items can\'t be retrieved.');
		return null;
	}

	var keyid1 = allKeys[1];
	var keyid2  = allKeys[2];
	var keyid3  = allKeys[3];
	var sdcid  = allKeys[0];
	var reportIds = getSelectedColumnValue( "reportid;reportversionid;displaytype" ).split("|");

	fnOpenWindow('rc?command=viewreport&mode=submitarg&reportid='+reportIds[0]+'&displaytype='+reportIds[2]+'&keyid1='+keyid1+'&keyid2='+keyid2+'&keyid3='+keyid3+'&sdcid='+sdcid, 'Report', 600, 400,'scrollbars=yes,resizable=yes');


}

function viewVersionnedReportManyParams(listOfArgs){

	if(listOfArgs!=null && typeof listOfArgs != 'undefined'){
		var allKeys = getKeyids123Andsdcid(listOfArgs);
		if(allKeys==null || typeof allKeys == 'undefined'){
			var allKeys = getKeyids123Andsdcid();
		}
	}
	else{
		var allKeys = getKeyids123Andsdcid();
	}
	if(allKeys==null || typeof allKeys == 'undefined'){
		top.showMessage('Target items can\'t be retrieved.');
		return null;
	}

	//var keyid1 = allKeys[1];
	var keyid1 = getKeyId1FromParentPage();//No more get key from URL (for keyid1) cause truncated if too many values...
	var keyid2  = allKeys[2];
	var keyid3  = allKeys[3];
	var sdcid  = allKeys[0];
	var reportIds = getSelectedColumnValue( "reportid;reportversionid;displaytype" ).split("|");

	fnOpenWindow('rc?command=viewreport&mode=submitarg&reportid='+reportIds[0]+'&displaytype='+reportIds[2]+'&param1='+keyid1+'&param2='+keyid2+'&param3='+keyid3+'&sdcid='+sdcid, 'Report', 600, 400,'scrollbars=yes,resizable=yes');
//window.open('rc?command=viewreport&mode=submitarg&reportid=CN-2200-S-FULLANA&displaytype=PDF&param1=S-121102-000000002;S-121102-000000003;S-121102-000000004&param2=DANONE_DEV|rm1352293769693&param3=rm&sdcid=Sample', '_blank');

	/*var sURL = 'rc?command=viewreport';

	var reportIds = getSelectedColumnValue( "reportid;reportversionid;displaytype" ).split("|");
	var props = sapphire.util.propertyList.create();
	sapphire.util.propertyList.set(props, "command", "viewreport");
	sapphire.util.propertyList.set(props, "mode", "submitarg");
	sapphire.util.propertyList.set(props, "reportid", reportIds[0]);
	sapphire.util.propertyList.set(props, "displaytype", reportIds[2]);
	sapphire.util.propertyList.set(props, "param1", getKeyId1FromParentPage());
	sapphire.util.propertyList.set(props, "param2", sapphire.connection.connectionId);
	//sapphire.util.propertyList.set(props, "param3", keyid3);
	sapphire.util.propertyList.set(props, "sdcid", sdcid);
	props = sapphire.util.propertyList.toForm(props);

	//props = sapphire.util.propertyList.toForm(props);
	props.method = "POST";
	props.action = sURL;
	props.target = '_blank';
	document.body.appendChild(props);
	props.submit();*/
	/*var newWin = window.open('about:blank', '_blank');
	newWin.document.body.appendChild(props);
	props.submit();
	/*document.body.appendChild(props);
	props.submit();
	sapphire.page.navigate(sURL, "", "_blank", props);*/

}


function getKeyids123Andsdcid(listOfArgs){

	var keyTab = ['','','',''];//[0]=sdcid;[1]=keyid1;[2]=keyid2;[3]=keyid3

	if(listOfArgs != null && typeof listOfArgs != 'undefined'){
		var variableFromURL = getParameterFromURL( listOfArgs );
		if( variableFromURL != null ){
			for(var listOfArgLength in listOfArgs.split(';')){
				keyTab[listOfArgLength] = variableFromURL[listOfArgs.split(';')[listOfArgLength]];
			}
			/*keyTab[0] = variableFromURL[listOfArgs.split(';')[0]];
			keyTab[1] = variableFromURL[listOfArgs.split(';')[1]];
			keyTab[2] = variableFromURL[listOfArgs.split(';')[2]];
			keyTab[3] = variableFromURL[listOfArgs.split(';')[3]];*/
			return keyTab;
		}
	}

	var frame = window.opener.list_iframe;
	var frameType = 'list';

	if(typeof frame == 'undefined'){
		frame = window.opener.maint_iframe;
		frameType = 'maint';
	}

	if(typeof frame == 'undefined'){
		frame = window.opener.rightframe;
		frameType = 'dataentry';
	}

	if(typeof frame == 'undefined'){
		top.showMessage('Frame is missing.');
		return null;
	}

	if(frameType=='list' || frameType=='maint'){
		var itemsselected = frame.getSelectedIds();
		var sdcid  = window.opener.submitdata.sdcid.value;
	}
	else{
		var itemsselected = frame.getSelectedPrimary();
		if(frame.parent.getChangesMade()){
			top.showMessage(top.saveBeforeEditMsg);
			return null;
		}
		var sdcid  = frame.getSDISdcId();
	}

	var keyidlist = itemsselected.split( '%3B' );
	var keyid1list = '';
	var keyid2list = '';
	var keyid3list = '';
	for ( i = 0; i < keyidlist.length; i++ ) {
	    if ( keyidlist[i].indexOf( '|' ) < 0 ) {
	    	keyid1list += ';' + keyidlist[i];
	    }
	    else {
	        var keyid123 = keyidlist[i].split( '|' );
	        keyid1list += ';' + keyid123[0];
	        keyid2list += ';' + keyid123[1];
	        if ( keyid123.length == 3 ) keyid3list += ';' + keyid123[2];
	    }
	}

	var keyid1 = keyid1list.substring( 1 );
	var keyid2  = keyid2list.length > 0 ? keyid2list.substring( 1 ) : '';
	var keyid3  = keyid3list.length > 0 ? keyid3list.substring( 1 ) : '';

	keyTab[0]=sdcid;
	keyTab[1]=keyid1;
	keyTab[2]=keyid2;
	keyTab[3]=keyid3;
	return keyTab;
}

function getParameterFromURL( listOfFields ){

	var tabListOfFields = listOfFields.split(';');
	var argsToReturn = new Array();
	var field = "";
	var url = top.document.location.href;
	var tabURL = url.split("?");
	var tabParametres = tabURL[1].split("&");
	for(var k = 0; k < tabParametres.length; k++){
	    var tabParamValue = tabParametres[k].split("=");
	    for(var l=0 ; l < tabListOfFields.length ; l++){
		    if(tabParamValue[0] == tabListOfFields[l]){
		    	argsToReturn[tabParamValue[0]] = tabParamValue[1];
		    }
	    }
	}
	//COMMENT BY RM ON 28/01/10
	/*for(var i in tabListOfFields){
		if(argsToReturn[tabListOfFields[i]] == null || typeof argsToReturn[tabListOfFields[i]] == 'undefined'){
			return null;
		}
	}*/

	return argsToReturn;
}



function getKeyId1FromParentPage(){

	var page_element_id = document.forms['submitdata'].action_page_element_id;

	if(typeof page_element_id != 'undefined'){
		var selectedids = top.opener.getSelectedColumnValue(page_element_id.value, document.forms['submitdata'].action_page_element_columnid.value);
		if( selectedids == '' ){
			selectedids = top.opener.sapphire.page.elements.sdcLinkMaint.getSelected(page_element_id.value, document.forms['submitdata'].action_page_element_columnid.value);
		}
		return selectedids;
	}

	//Method getKeyId1 do not work on Incident Maintenance form
	var selecteditems = top.opener.sapphire.page.getKeyId1();
	if( selecteditems == '' )
		selecteditems = top.opener.sapphire.page.maint.getKeyId1();

	return selecteditems;

}
