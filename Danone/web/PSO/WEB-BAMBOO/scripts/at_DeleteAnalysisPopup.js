/**
 *	Project Danoneworld
 *
 *	Description :
 *
 *  Pages:  DelAnalysisPopup2
 *
 *
 *	@version
 * 		$Author: dsoares $
 * 		$Revision: 1.1.1.1 $
 * 		$Date: 2021/07/30 07:15:00 $
 *
 */


function initActionParamsRS(){

	var str = top.sapphire.page.list.getSelectedValue('paramlistid;paramlistversionid;variantid;keyid1;dataset');
	if(str == '' || str == undefined){
		top.showMessage("Please select at least one analysis.");
        return false;
	}

	var paramListTab = str.split("%3B");
	var paramlistList = "";
	var versionList = "";
	var variantList = "";
	var keyid1List = "";
	var datasetList = "";

	for(i=0; i<paramListTab.length; i++){
		dataset = paramListTab[i];
		analyseTab = dataset.split("|");
		paramlistList = paramlistList + ";" + analyseTab[0];
		versionList = versionList + ";" + analyseTab[1];
		variantList = variantList + ";" + analyseTab[2];
		keyid1List = keyid1List + ";" + analyseTab[3];
		datasetList = datasetList + ";" + analyseTab[4];
	}

	paramlistList = paramlistList.substring(1);
	versionList = versionList.substring(1);
	variantList = variantList.substring(1);
	keyid1List = keyid1List.substring(1);
	datasetList = datasetList.substring(1);

	if(paramListTab.length > 0){

       	var Form = document.forms['submitdata'];

       	if ( typeof(Form.action_paramlist) == 'undefined' ) {
       		addField (Form ,'hidden','action_paramlist',paramlistList,'action_paramlist'); }
      	else { document.submitdata.action_paramlist.value = paramlistList; }


    	if ( typeof(Form.action_variant) == 'undefined' ) {
    	   	addField (Form ,'hidden','action_variant',variantList,'action_variant'); }
     	else { document.submitdata.action_variant.value = variantList; }


      	if ( typeof(Form.action_paramlistversion) == 'undefined' ) {
      	 	addField (Form ,'hidden','action_paramlistversion',versionList,'action_paramlistversion'); }
      	else { document.submitdata.action_paramlistversion.value = versionList; }

      	if ( typeof(Form.action_keyid1) == 'undefined' ) {
      	 	addField (Form ,'hidden','action_keyid1',keyid1List,'action_keyid1'); }
      	else { document.submitdata.action_keyid1.value = keyid1List; }
      	
      	if ( typeof(Form.action_dataset) == 'undefined' ) {
      	 	addField (Form ,'hidden','action_dataset',datasetList,'action_dataset'); }
      	else { document.submitdata.action_dataset.value = datasetList; }
      	
  	  	return true;
   	 	}
    	else{
    	 	top.showMessage("Please select at least one analysis.") ;
   	  		return false;
     	}

}