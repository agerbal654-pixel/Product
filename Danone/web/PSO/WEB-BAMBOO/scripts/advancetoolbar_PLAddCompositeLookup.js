/**
*	PROJET : DANONE GAp ISTRA
*	Description: Script to pass Sample Ids to action
* 	@author :Raber Frederic
*	@version
* 		$Author: dsoares $
* 		$Date: 2021/07/30 07:15:00 $
*/



function initAddComposite() {

  if(getAndSetAtLeastOneSelectionForACB()){
  
	var sampleid = top.sapphire.page.request.data.sampleid;
	
	//Ajout du code de l'�l�ment dans un champ action
	var FormId = 'submitdata';
    var Form = document.forms[FormId];

    //Creation d'un champ cache qui permettra a l'action de recuperer le code de l'element
    if ( typeof(Form.action_sampleid) == 'undefined' ){
       	 addField (Form,'hidden','action_sampleid',sampleid,'action_sampleid');
  	}
    else{
	 	 Form.action_sampleid.value = sampleid;
     }
     return true;
  }


}

