/**
 *	Projet SHIVA
 *
 *	Description : Script permettant d ouvrir une page avec l url necessaire a l envoi de l action par la suite
 *
 *  Page:  RequestSubjetLookup
 *
 *
 *	@version
 * 		$Author: dsoares $
 * 		$Revision: 1.1.1.1 $
 * 		$Date: 2021/07/30 07:15:03 $
 *
 */

function openAddAttachmt(){
	 
	 var requestid = "";
	  var url = top.document.location.href;
	  var tabURL = url.split("?");
	  var tabParametres = tabURL[1].split("&");
	  for(var k = 0; k < tabParametres.length; k++){
	   	   var tabParamValue = tabParametres[k].split("=");
	       if(tabParamValue[0] == 'requestid'){
	    	   requestid = tabParamValue[1];
	       }
	  }
	  
	  window.open('rc?command=page&page=ReqSubjectAddAttachmt&keyid1='+sapphire.page.list.getSelectedKeyId1()+'&requestid='+requestid,'_self');
}