/**
 *    Projet SHIVA
 *
 *    Description : Script in order to give to lookup lookuppage value of mainkey given in url page maint

 *    @author Sandra MAIGNE - SPLims
 *    @version
 *    $Date: 2021/07/30 07:15:03 $
 *    
 *    Page: PCRTargetLUMaint
 *    		PCRStandardLUMaint
 *    		StudyShivaLUMaint
 *
 */

function returnToLookup( lookupPage ){
	 var url = top.document.location.href;
     var tabURL = url.split("?");
     var mainkey ='';
     var tabParametres = tabURL[1].split("&");

     for(var k = 0; k < tabParametres.length; k++){
          var tabParamValue = tabParametres[k].split("=");
          if(tabParamValue[0] == 'mainkey'){
        	  mainkey = tabParamValue[1];
          }
    }
    
    var pageid=lookupPage;
 	var oPL = sapphire.util.propertyList.create();
 	oPL.set('mainkey',mainkey); /*compris comme un champ action, cad a mettre dans les champs de l action qu il y a sur la page appele (pageid)
 	car c est passe dans l url donc nca focntionne*/
 	
 	sapphire.page.navigate('rc?command=page&page='+pageid,'N','_self',sapphire.util.propertyList.toForm(oPL));  
}