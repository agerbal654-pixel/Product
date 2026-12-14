/**
 *	Project Danoneworld
 *
 *	Description :
 *
 *  Pages:  DelAnalysisGroupPopup2
 *
 *
 *	@version
 *      $Author: dsoares $
 * 		$Revision: 1.1.1.1 $
 * 		$Date: 2021/07/30 07:15:00 $
 *
 */


function initActionWorkitemDelete(){

	var str = top.sapphire.page.list.getSelectedValue('keyid1;workitemid;workitemversionid;workiteminstance');
	if(str == '' || str == undefined){
		top.showMessage("Please select at least one analysis.");
        return false;
	}

	var workItemTab = str.split("%3B");
	var workItemList = "";
	var versionList = "";
	var keyid1List = "";
	var instanceList = "";

	for(i=0; i<workItemTab.length; i++){
		dataset = workItemTab[i];
		analyseTab = dataset.split("|");
		keyid1List = keyid1List + ";" + analyseTab[0];
		workItemList = workItemList + ";" + analyseTab[1];
		versionList = versionList + ";" + analyseTab[2];
		instanceList = instanceList + ";" + analyseTab[3];
	}

	workItemList = workItemList.substring(1);
	versionList = versionList.substring(1);
	keyid1List = keyid1List.substring(1);
	instanceList = instanceList.substring(1);

	if(workItemTab.length > 0){

       	var Form = document.forms['submitdata'];

       	if ( typeof(Form.action_workitemid) == 'undefined' ) {
       		addField (Form ,'hidden','action_workitemid',workItemList,'action_workitemid'); }
      	else { document.submitdata.action_workitemid.value = workItemList; }


       	if ( typeof(Form.action_workitemversionid) == 'undefined' ) {
      	 	addField (Form ,'hidden','action_workitemversionid',versionList,'action_workitemversionid'); }
      	else { document.submitdata.action_workitemversionid.value = versionList; }

      	if ( typeof(Form.action_keyid1) == 'undefined' ) {
      	 	addField (Form ,'hidden','action_keyid1',keyid1List,'action_keyid1'); }
      	else { document.submitdata.action_keyid1.value = keyid1List; }
      	
      	if ( typeof(Form.action_workiteminstance) == 'undefined' ) {
      	 	addField (Form ,'hidden','action_workiteminstance',instanceList,'action_workiteminstance'); }
      	else { document.submitdata.action_workiteminstance.value = instanceList; }
      	
  	  	return true;
   	 	}
    	else{
    	 	top.showMessage("Please select at least one analysis.") ;
   	  		return false;
     	}

}