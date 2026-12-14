function releaseAllCheck(){
	//releaseAll();//Removed By SM ticket MANTIS 4777 and ticket FR3044
	var resultRelease=releaseAll(); //Added By SM ticket MANTIS 4777 and ticket FR3044 because action ReleaseAllCheck was launched even if "getChangesMade" was detected
	if (resultRelease){//Added By SM ticket MANTIS 4777 and ticket FR3044
		var info = document.submitdata.action_keyid1.value;
		sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.ReleaseAllCheck', 'RollbackFunction2',{'s_sampleid' : info}, true, false);
	//Added By SM ticket MANTIS 4777 and ticket FR3044
	}
	else {top.hideProcessingDiv();} //END Added By SM ticket MANTIS 4777 and ticket FR3044
}

function RollbackFunction2(returnmessage) {

	if(returnmessage != ''){

		//At least one result with specification found

		if(confirm("The following result has been found without any specifications! \n" + returnmessage + " Do you want to continue? " )){
			top.hideProcessingDiv();
			continueProcess();
		}
		else{
			top.hideProcessingDiv();
		}

	}
	else{
		top.hideProcessingDiv();
		continueProcess();
	}

}

function releaseAll(){
	top.showProcessingDiv();

	var sdidataitem = rightframe.gwtdataentryjson.sdidataitemJSON; //Modified from rightframe.sdidataitemJSON; Mantis 21570

	if(sdidataitem != null && sdidataitem != 'undefined' && sdidataitem != undefined){
		if(getChangesMade()){
			window.rightframe.top.showMessage(top.modifiedDICannotBeReleasedMsg) ;
			return false;
		}
		else{
			var keyid1 = "";//1
			var paramlistid = "";//4
			var paramlistversionid = "";//5
			var variantid = "";//6
			var dataset = "";//7
			var paramid = "";//8
			var paramtype = "";//9
			var replicateid = "";//10
			var i=0;

			//Modified from while(rightframe.sdidataitemJSON.dataset[i] != undefined && rightframe.sdidataitemJSON.dataset[i] != 'undefined'); Mantis 21570
			while(rightframe.gwtdataentryjson.sdidataitemJSON.dataset[i] != undefined && rightframe.gwtdataentryjson.sdidataitemJSON.dataset[i] != 'undefined'){
				var tabValue = rightframe.gwtdataentryjson.sdidataitemJSON.dataset[i]; //Modified from  rightframe.sdidataitemJSON.dataset[i]; Mantis 21570

				keyid1 += ";" + tabValue[0];
				paramlistid += ";" + tabValue[3];
				paramlistversionid += ";" + tabValue[4];
				variantid += ";" + tabValue[5];
				dataset += ";" + tabValue[6];
				paramid += ";" + tabValue[7];
				paramtype += ";" + tabValue[8];
				replicateid += ";" + tabValue[9];
				i++;
			}

			if(keyid1==''){
				return false;
			}

			var Form_2 = document.forms['submitdata'];

			if ( typeof(Form_2.action_keyid1) == 'undefined' ) {  addField (Form_2 ,'hidden','action_keyid1',keyid1,'action_keyid1'); }
			else { document.submitdata.action_keyid1.value = keyid1; }

			if ( typeof(Form_2.action_paramlistid) == 'undefined' ) {  addField (Form_2 ,'hidden','action_paramlistid',paramlistid,'action_paramlistid'); }
			else { document.submitdata.action_paramlistid.value = paramlistid; }

			if ( typeof(Form_2.action_paramlistversionid) == 'undefined' ) {  addField (Form_2 ,'hidden','action_paramlistversionid',paramlistversionid,'action_paramlistversionid'); }
			else { document.submitdata.action_paramlistversionid.value = paramlistversionid; }

			if ( typeof(Form_2.action_variantid) == 'undefined' ) {  addField (Form_2 ,'hidden','action_variantid',variantid,'action_variantid'); }
			else { document.submitdata.action_variantid.value = variantid; }

			if ( typeof(Form_2.action_dataset) == 'undefined' ) {  addField (Form_2 ,'hidden','action_dataset',dataset,'action_dataset'); }
			else { document.submitdata.action_dataset.value = dataset; }

			if ( typeof(Form_2.action_paramid) == 'undefined' ) {  addField (Form_2 ,'hidden','action_paramid',paramid,'action_paramid'); }
			else { document.submitdata.action_paramid.value = paramid; }

			if ( typeof(Form_2.action_paramtype) == 'undefined' ) {  addField (Form_2 ,'hidden','action_paramtype',paramtype,'action_paramtype'); }
			else { document.submitdata.action_paramtype.value = paramtype; }

			if ( typeof(Form_2.action_replicateid) == 'undefined' ) {  addField (Form_2 ,'hidden','action_replicateid',replicateid,'action_replicateid'); }
			else { document.submitdata.action_replicateid.value = replicateid; }

			top.hideProcessingDiv();

			return true;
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

			var keyid1 = "";//1
			var paramlistid = "";//4
			var paramlistversionid = "";//5
			var variantid = "";//6
			var dataset = "";//7
			var paramid = "";//8
			var paramtype = "";//9
			var replicateid = "";//10

			var alreadyFill = false;
			for(var i=0;i<diNbr;i++){
				var itemRow = eval("root.getElementById('__di"+i+"_key').value");
				var enteredtext = eval('root.getElementById("di'+i+'_enteredtext").value');
				if(enteredtext==''){
					continue;
				}

				var tabValue = itemRow.split(';');

				if(alreadyFill==false){
					alreadyFill = true;
					keyid1 = tabValue[1];
					paramlistid = tabValue[4];
					paramlistversionid = tabValue[5];
					variantid = tabValue[6];
					dataset = tabValue[7];
					paramid = tabValue[8];
					paramtype = tabValue[9];
					replicateid = tabValue[10];
				}
				else{

					keyid1 += ";" + tabValue[1];
					paramlistid += ";" + tabValue[4];
					paramlistversionid += ";" + tabValue[5];
					variantid += ";" + tabValue[6];
					dataset += ";" + tabValue[7];
					paramid += ";" + tabValue[8];
					paramtype += ";" + tabValue[9];
					replicateid += ";" + tabValue[10];
				}
			}

			if(keyid1==''){
				return false;
			}

			var Form_2 = document.forms['submitdata'];

			if ( typeof(Form_2.action_keyid1) == 'undefined' ) {  addField (Form_2 ,'hidden','action_keyid1',keyid1,'action_keyid1'); }
			else { document.getElementById( 'action_keyid1' ).value = keyid1;}//document.submitdata.action_keyid1.value = keyid1; }

			if ( typeof(Form_2.action_paramlistid) == 'undefined' ) {  addField (Form_2 ,'hidden','action_paramlistid',paramlistid,'action_paramlistid'); }
			else { document.submitdata.action_paramlistid.value = paramlistid; }

			if ( typeof(Form_2.action_paramlistversionid) == 'undefined' ) {  addField (Form_2 ,'hidden','action_paramlistversionid',paramlistversionid,'action_paramlistversionid'); }
			else { document.submitdata.action_paramlistversionid.value = paramlistversionid; }

			if ( typeof(Form_2.action_variantid) == 'undefined' ) {  addField (Form_2 ,'hidden','action_variantid',variantid,'action_variantid'); }
			else { document.submitdata.action_variantid.value = variantid; }

			if ( typeof(Form_2.action_dataset) == 'undefined' ) {  addField (Form_2 ,'hidden','action_dataset',dataset,'action_dataset'); }
			else { document.submitdata.action_dataset.value = dataset; }


			if ( typeof(Form_2.action_paramid) == 'undefined' ) {  addField (Form_2 ,'hidden','action_paramid',paramid,'action_paramid'); }
			else { document.submitdata.action_paramid.value = paramid; }


			if ( typeof(Form_2.action_paramtype) == 'undefined' ) {  addField (Form_2 ,'hidden','action_paramtype',paramtype,'action_paramtype'); }
			else { document.submitdata.action_paramtype.value = paramtype; }


			if ( typeof(Form_2.action_replicateid) == 'undefined' ) {  addField (Form_2 ,'hidden','action_replicateid',replicateid,'action_replicateid'); }
			else { document.submitdata.action_replicateid.value = replicateid; }

			top.hideProcessingDiv();

			return true;

		}
	}

}

function openPopup(listincident){
	if ( listincident != '' )
	{		window.open('rc?command=page&page=LV_IncdtEditMaint&keyid1='+listincident,'',''); 	}
}


function batchrecordincident(){

	var selection = getSelectedDataitems();
	var allInfoSample = selection.split('%3B');

	var allSamples = '';
	var allParamListIds = '';
	var allParamListVersions = '';
	var allParamListVariants = '';
	var allDatasets = '';
	var allParamIds = '';
	var allParamTypes = '';
	var allReplicateIds = '';

    if(selection == ''){
    	//No items selected
    	top.showMessage("No Selected Items");
    	return false ;
    }
    else{
    	for(var i=0 ; i<allInfoSample.length  ; i++){
    		var Samples = allInfoSample[i].split(';') ;
    		if(i==0){
    			allSamples = allSamples.concat(Samples[0]) ;
    			allParamListIds = allParamListIds.concat(Samples[1]);
    			allParamListVersions = allParamListVersions.concat(Samples[2]);
    			allParamListVariants = allParamListVariants.concat(Samples[3]);
    			allDatasets = allDatasets.concat(Samples[4]);
    			allParamIds = allParamIds.concat(Samples[5]);
    			allParamTypes = allParamTypes.concat(Samples[6]);
    			allReplicateIds = allReplicateIds.concat(Samples[7]);
    		}else{
    			allSamples = allSamples.concat(';').concat(Samples[0]) ;
    			// Removed By SM 21/08/12 Ticket MANTIS 3627
    			/*allParamListIds = allParamListIds.concat(Samples[1]);
    			allParamListVersions = allParamListVersions.concat(Samples[2]);
    			allParamListVariants = allParamListVariants.concat(Samples[3]);
    			allDatasets = allDatasets.concat(Samples[4]);
    			allParamIds = allParamIds.concat(Samples[5]);
    			allParamTypes = allParamTypes.concat(Samples[6]);
    			allReplicateIds = allReplicateIds.concat(Samples[7]);*/ // END Removed By SM 21/08/12 Ticket MANTIS 3627
    			// Added By SM 21/08/12 Ticket MANTIS 3627
    			allParamListIds = allParamListIds.concat(';').concat(Samples[1]);
    			allParamListVersions = allParamListVersions.concat(';').concat(Samples[2]);
    			allParamListVariants = allParamListVariants.concat(';').concat(Samples[3]);
    			allDatasets = allDatasets.concat(';').concat(Samples[4]);
    			allParamIds = allParamIds.concat(';').concat(Samples[5]);
    			allParamTypes = allParamTypes.concat(';').concat(Samples[6]);
    			allReplicateIds = allReplicateIds.concat(';').concat(Samples[7]);
    			// END Added By SM 21/08/12 Ticket MANTIS 3627
    		}
    	}
    }
    var Form_2 = document.forms['submitdata'];
    var elt = document.getElementById("action_samples");
    if ( typeof(Form_2.action_samples) == 'undefined' ){
    	addField(Form_2 ,'hidden', 'action_samples', allSamples, 'action_samples'); }
    else{ elt.value = allSamples; }

    if ( typeof(Form_2.action_paramlistid) == 'undefined' ) {
       	addField (Form_2 ,'hidden','action_paramlistid',allParamListIds,'action_paramlistid');}
    else { document.submitdata.action_paramlistid.value = allParamListIds; }

    if ( typeof(Form_2.action_paramlistversionid) == 'undefined' ) {
       	 addField (Form_2 ,'hidden','action_paramlistversionid',allParamListVersions,'action_paramlistversionid'); }
    else { document.submitdata.action_paramlistversionid.value = allParamListVersions; }

	if ( typeof(Form_2.action_variantid) == 'undefined' ) {
		 addField (Form_2 ,'hidden','action_variantid',allParamListVariants,'action_variantid'); }
    else { document.submitdata.action_variantid.value = allParamListVariants; }

	if ( typeof(Form_2.action_dataset) == 'undefined' ) {
		addField (Form_2 ,'hidden','action_dataset',allDatasets,'action_dataset'); }
    else { document.submitdata.action_dataset.value = allDatasets; }

	if ( typeof(Form_2.action_paramid) == 'undefined' ) {
		addField (Form_2 ,'hidden','action_paramid',allParamIds,'action_paramid'); }
    else { document.submitdata.action_paramid.value = allParamIds; }

	if ( typeof(Form_2.action_paramtype) == 'undefined' ) {
		addField (Form_2 ,'hidden','action_paramtype',allParamTypes,'action_paramtype'); }
    else { document.submitdata.action_paramtype.value = allParamTypes; }

	if ( typeof(Form_2.action_replicateid) == 'undefined' ) {
		addField (Form_2 ,'hidden','action_replicateid',allReplicateIds,'action_replicateid'); }
    else { document.submitdata.action_replicateid.value = allReplicateIds; }


    return true;

}




/**
 *
 * Author: Rodolphe MIGNOT
 * Creation Date: 21 janv. 2013
 * Web Page: Data Entry Custom Advancedtoolbar node
 * Description: Initialise action_samples field for BatchRecordIncident action. NO items need to be selected, all samples presents on the page are give to the action.
 */
function batchrecordincident2(){

	var keyid1 = submitdata.keyid1.value;
    var Form_2 = document.forms['submitdata'];

    var elt = document.getElementById("action_samples");

    if ( typeof(Form_2.action_samples) == 'undefined' ){
    	addField(Form_2 ,'hidden', 'action_samples', keyid1, 'action_samples'); }
    else{ elt.value = keyid1; }

    return true;

}

