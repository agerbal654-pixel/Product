/**
 *	Project Danoneworld
 *
 *	Description :
 *
 *  Pages:  WorkitemSRLookup2
 *
 *
 *	@version
 * 		$Author: dsoares $
 * 		$Revision: 1.1.1.1 $
 * 		$Date: 2021/07/30 07:15:00 $
 *
 */


function initActionWorkitem(){

	var str = top.sapphire.page.list.getSelected('workitemid;workitemversionid');
	if(str == '' || str == undefined){
		top.showMessage("Please select at least one analysis.");
        return false;
	}

	var workItemTab = str.split("%3B");
	var workItemList = "";
	var versionList = "";
	

	for(i=0; i<workItemTab.length; i++){
		dataset = workItemTab[i];
		analyseTab = dataset.split("|");
		workItemList = workItemList + ";" + analyseTab[0];
		versionList = versionList + ";" + analyseTab[1];
		
	}

	workItemList = workItemList.substring(1);
	versionList = versionList.substring(1);
	

	if(workItemTab.length > 0){

       	var Form = document.forms['submitdata'];

       	if ( typeof(Form.action_workitemid) == 'undefined' ) {
       		addField (Form ,'hidden','action_workitemid',workItemList,'action_workitemid'); }
      	else { document.submitdata.action_workitemid.value = workItemList; }


       	if ( typeof(Form.action_workitemversionid) == 'undefined' ) {
      	 	addField (Form ,'hidden','action_workitemversionid',versionList,'action_workitemversionid'); }
      	else { document.submitdata.action_workitemversionid.value = versionList; }


  	  	return true;
   	 	}
    	else{
    	 	top.showMessage("Please select at least one analysis.") ;
   	  		return false;
     	}

}