/**
 *	Projet Bamboo Blendina
 *
 *	Description : Script to show confirm message for Release button
 * 	@author David Soares
 *	@version
 * 		$Author: dsoares $
 * 		$Revision: 1.1.1.1 $
 * 		$Date: 2021/07/30 07:15:00 $
 *
 */


function releaseAndSave(){
	var keyid1 = '';
	var sdidataitem = rightframe.sdidataitemJSON;
	
	if(sdidataitem != null && sdidataitem != 'undefined' && sdidataitem != undefined){
		if(getChangesMade()){
			window.rightframe.top.showMessage(top.modifiedDICannotBeReleasedMsg) ;
	     	return false;
		}
		else{
			var i=0;
			while(rightframe.sdidataitemJSON.dataset[i] != undefined && rightframe.sdidataitemJSON.dataset[i] != 'undefined'){
				var tabValue = rightframe.sdidataitemJSON.dataset[i];
				keyid1 += ";" + tabValue[0];
				i++;
			}

			if(keyid1 == '') { return false; }

			var Form_2 = document.forms['submitdata'];

			if ( typeof(Form_2.action_keyid1) == 'undefined' ) {  addField (Form_2 ,'hidden','action_keyid1',keyid1,'action_keyid1'); }
	       	else { document.submitdata.action_keyid1.value = keyid1; }
		}
	}
	else{
		var diNbr = document.rightframe.document.getElementById("__di_rows").value;

		if(diNbr == null){
			return false;
		}

		if(getChangesMade()){
			window.rightframe.top.showMessage(top.modifiedDICannotBeReleasedMsg) ;
			return false;
		}
		else{
			var root = document.rightframe.document;
			var alreadyFill = false;

			for(var i=0;i<diNbr;i++){
				var itemRow = eval("root.getElementById('__di"+i+"_key').value");
				var enteredtext = eval('root.getElementById("di'+i+'_enteredtext").value');
				if(enteredtext ==''){
					continue;
				}

				var tabValue = itemRow.split(';');

				if(alreadyFill==false){
					alreadyFill = true;
					keyid1 = tabValue[1];
				}
				else { keyid1 += ";" + tabValue[1]; }
			}

			if(keyid1 == '') { return false; }

			var Form_2 = document.forms['submitdata'];

			if ( typeof(Form_2.action_keyid1) == 'undefined' ) {  addField (Form_2 ,'hidden','action_keyid1',keyid1,'action_keyid1'); }
			else { document.submitdata.action_keyid1.value = keyid1; }
		}
	}
	
	sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.ReleaseAllCheck', 'RollbackFunction3',{'s_sampleid' : keyid1}, true, false); //Change of function name RollbackFunction1 to avoid conflict between all JavScript for button release, releaseandsave and releaseall = Change by SM ticket MANTIS 4777 and ticket FR3044
	//setReleaseFlag(true); //Removed By SM ticket MANTIS 4777 and ticket FR3044
}


function RollbackFunction3(returnmessage) { //Change of function name RollbackFunction1 to avoid conflict between all JavScript for button release, releaseandsave and releaseall = Change by SM ticket MANTIS 4777 and ticket FR3044

	if(returnmessage != ''){

		//At least one result with specification found

		if(confirm("The following result has been found without any specifications! \n" + returnmessage + " Do you want to continue? " )){
			top.hideProcessingDiv();
			//continueProcess(); //Removed By SM ticket MANTIS 4777 and ticket FR3044
			setReleaseFlag(true);
			save();
			return true;
		}
		else{
			top.hideProcessingDiv();
			return false;
		}

	}
	else{
		top.hideProcessingDiv();
		//continueProcess(); //Removed By SM ticket MANTIS 4777 and ticket FR3044
		setReleaseFlag(true);
		save();
		return true;
	}

}

/*function releaseAndSave(){
var dataItem = rightframe.getSelectedDataitemElements();
	if(getChangesMade()){
	  	top.showMessage(top.modifiedDICannotBeReleasedMsg);
		return false;
	}
	else if (dataItem.length==0){
        top.showMessage(top.diSelectAtleastOneItemMsg);
        return false;
    }
    else{
		setReleaseFlag(true);
		return true;
	}
}*/