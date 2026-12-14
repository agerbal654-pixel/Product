
 /**
 *	Projet SHIVA
 *
 *	Description : Script permettant initialiser le champ caracterisation
 *
 *  Page:  UploadChartMaint(U)
 *
 *
 *	@version
 * 		$Author: dsoares $
 * 		$Revision: 1.1.1.1 $
 * 		$Date: 2021/07/30 07:15:03 $
 *
 */

 sapphire.events.attachEvent( window, "onload", initCharacterization);

 function initCharacterization(){

	 var nbrows = document.sdiedit.__pr_rows.value;

	var url = top.document.location.href;
    var tabURL = url.split("?");
    var tabParametres = tabURL[1].split("&");

	var characterization = '';
	
    for(var k = 0; k < tabParametres.length; k++){
        var tabParamValue = tabParametres[k].split("=");
        if(tabParamValue[0] == 'charact'){
             characterization = tabParamValue[1];
        }  
     }
	 
	 
    for(i=0; i<nbrows; i++){
    	eval('document.sdiedit.pr' + i + '_caracterisation').value = characterization;
		eval("document.sdiedit.pr"+ i + "_caracterisation").fireEvent("onchange");
    }
 }
