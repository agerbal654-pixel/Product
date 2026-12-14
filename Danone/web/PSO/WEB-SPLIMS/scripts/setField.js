/**
 *	Projet SPLIMS
 *
 *	Description : Script to set a field with a value contains in URL
 *
 *  @author Emmanuelle Gicquello
 *	@version: 09/04/05 $
 *
 */

sapphire.events.attachEvent(this,"onload", setField);

function setField(){
     // Get field from URL
     var field = "";
     var url = top.document.location.href;
     var tabURL = url.split("?");
     var tabParametres = tabURL[1].split("&");
     for(var k = 0; k < tabParametres.length; k++){
          var tabParamValue = tabParametres[k].split("=");
          if(eval("tabParamValue[0] == 'field'")){

               field = tabParamValue[1];

          }
     }


     // Get Value from URL
     var value = "";
     var url = top.document.location.href;
     var tabURL = url.split("?");
     var tabParametres = tabURL[1].split("&");
     for(var k = 0; k < tabParametres.length; k++){
          var tabParamValue = tabParametres[k].split("=");
          if(eval("tabParamValue[0] == 'value'")){
               value = tabParamValue[1];
          }
     }


	if(field!=''){
	if(typeof(document.maint_iframe)=='undefined'){
		var root = document.sdiedit;
	}
	else{
		var root = document.maint_iframe.sdiedit;
	}
	     // Set the value in field
	     var rows = root.__pr_rows.value;
	     for(var i = 0; i < rows; i++){
		 	if(eval('root.pr' + i + '_' + field + '.value == ""')){
		    	eval('root.pr' + i + '_' + field + '.value = "' + value + '"');
	     	}
	     }
     }
return true;
}
