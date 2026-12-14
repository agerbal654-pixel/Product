/**
*	PROJET : Bamboo
*	Description: ce script transferer les valeurs keyid1 au action
* 	@author :Zhufu LIU
*	@version
* 		$Author: dsoares $
* 		$Date: 2021/07/30 07:15:00 $
*/

 function initClose(id){

 	var elementid = id;

	eval('var _sdcid = ' + id + '_sdcid');
    eval('var _keyid1 = ' + id + '_sdckey');
    eval('var a2array = a2_' + id);
    eval('var c1array = c1_' + id);

    var i=0;
	var keyid1s="";
    var list = fnGetSelected( id );

    if(list.length > 0){
    	var rowid = list.split(';');
      	if(a2array[c1array.length] == 'N'){
        	top.showMessage(top.saveBeforeEditMsg);
         	return false;
     	}

        for(i = 0; i < rowid.length; i++){
      		var keyvalue = fnGetColumnValue(id, rowid[i], _keyid1);
        	if(i == 0){
              	keyid1s = keyvalue;
			}
           	else{
      	 		keyid1s = keyid1s + ";" + keyvalue;
            }
      	}


		var pasDeCloese = true;
      	var statutSample = getMultiCaseValue('sample', '3');

      	var listStatut = statutSample.split(";");
      	for(i=0;i<listStatut.length;i++){

			if(listStatut[i]=='Closed'){
				pasDeCloese = false;
			}
		}

		if(pasDeCloese == false){
			top.showMessage("Can not close a sample with status Closed");
   			return false;
		}


        var Form_2 = document.forms['submitdetail'];

		//alert('parent '+getActionButtonIframe());
		if ( typeof(Form_2.action_sampleids) == 'undefined' ) {  addField (Form_2 ,'hidden','action_sampleids',keyid1s,'action_sampleids'); }
    	else { document.submitdetail.action_sampleids.value = keyid1s; }

        return true;
	}
    else {
		top.showMessage(top.selectAtleastOneItemMsg);
		return false;
    }

 }

 function initCancelled(id){

	 	var elementid = id;

		eval('var _sdcid = ' + id + '_sdcid');
	    eval('var _keyid1 = ' + id + '_sdckey');
	    eval('var a2array = a2_' + id);
	    eval('var c1array = c1_' + id);

	    var i=0;
		var keyid1s="";
	    var list = fnGetSelected( id );

	    if(list.length > 0){
	    	var rowid = list.split(';');
	      	if(a2array[c1array.length] == 'N'){
	        	top.showMessage(top.saveBeforeEditMsg);
	         	return false;
	     	}

	        for(i = 0; i < rowid.length; i++){
	      		var keyvalue = fnGetColumnValue(id, rowid[i], _keyid1);
	        	if(i == 0){
	              	keyid1s = keyvalue;
				}
	           	else{
	      	 		keyid1s = keyid1s + ";" + keyvalue;
	            }
	      	}


			var pasDeCloese = true;
	      	var statutSample = getMultiCaseValue('sample', '3');

	      	var listStatut = statutSample.split(";");
	      	for(i=0;i<listStatut.length;i++){

				if(listStatut[i]=='Cancelled'){
					pasDeCloese = false;
				}
			}

			if(pasDeCloese == false){
				top.showMessage("Can not cancel a sample with status Cancelled.");
	   			return false;
			}


	        var Form_2 = document.forms['submitdetail'];

			//alert('parent '+getActionButtonIframe());
			if ( typeof(Form_2.action_sampleids) == 'undefined' ) {  addField (Form_2 ,'hidden','action_sampleids',keyid1s,'action_sampleids'); }
	    	else { document.submitdetail.action_sampleids.value = keyid1s; }

	        return true;
		}
	    else {
			top.showMessage(top.selectAtleastOneItemMsg);
			return false;
	    }

	 }


function getMultiCaseValue(elementId, colNumber){
     // Récuperation de la valeur de la case sous la forme <id>_row_<rowNumber>

     var rowid=getSelectedRowID(elementId);
     var caseValue ='';
     var rowtab=rowid.split(';');
     for(var i=0;i<rowtab.length;i++)
	{
     	// Récuperation de la valeur dans le tableau a1_<elementid>
     	caseValue +=';'+ eval('a2_' + elementId + '[' + rowtab[i] + '][' + colNumber + ']');

	}
	if (caseValue.length>0)
	{
	 caseValue=caseValue.substring(1);
	}
     return caseValue;
}
