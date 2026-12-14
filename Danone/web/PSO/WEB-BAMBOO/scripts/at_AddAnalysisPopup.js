/**
 *	Project Danoneworld
 *
 *	Description :
 *
 *  Pages:  AddAnalysisPopup and DelAnalysisPopup
 *
 *
 *	@version
 * 		$Author: dsoares $
 * 		$Revision: 1.1.1.1 $
 * 		$Date: 2021/07/30 07:15:00 $
 *
 */


function initActionParams(){

	var str = top.sapphire.page.list.getSelected('paramlistid;paramlistversionid;variantid');
	if(str == '' || str == undefined){
		top.showMessage("Please select at least one analysis.");
        return false;
	}

	var paramListTab = str.split("%3B");
	var paramlistList = "";
	var versionList = "";
	var variantList = "";

	for(i=0; i<paramListTab.length; i++){
		dataset = paramListTab[i];
		analyseTab = dataset.split("|");
		paramlistList = paramlistList + ";" + analyseTab[0];
		versionList = versionList + ";" + analyseTab[1];
		variantList = variantList + ";" + analyseTab[2];
	}

	paramlistList = paramlistList.substring(1);
	versionList = versionList.substring(1);
	variantList = variantList.substring(1);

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


  	  	return true;
   	 	}
    	else{
    	 	top.showMessage("Please select at least one analysis.") ;
   	  		return false;
     	}

}