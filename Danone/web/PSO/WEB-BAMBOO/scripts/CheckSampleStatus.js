function getColIndex(columnid) {
   if (columnid.length > 0) {
       var columnlist = list_iframe.columnlistmap['list_returncolidlist'].split(';');
       for (i = 0; i < columnlist.length; i++) {
           if (columnlist[i] == columnid) {
               return i;
           }
       }
       return false;
   }
   else {
       return false;
   }
}


/**
* creer par AJ
* le 01/09/09
*
*/

/**
* permet de verifier si tous les u_preparation_status des samples dans une list aie la valeur leStatu
* remarque getSelectedIds(); retourne sampleid|u_preparation_status%3B
*
*/
function checkSampleStatus(leStatu){

	var indiceStatus=getColIndex('samplestatus');
	var indiceColonne_u_preparation_status=getColIndex('u_preparation_status');
	var indiceColonneBatchid=getColIndex('batchid');

	if(getAndSetAtLeastOneSelectionForACB('submitdata')){
		var status=getSelectedIds();
		var tabStatus=status.split('%3B');
		for (var s in tabStatus){
		// pour chaque ligne
			var ligneCourant=tabStatus[s];
			var tabLigneCourant=ligneCourant.split('|');
			var statusCourant=tabLigneCourant[indiceStatus];

			if((statusCourant=='undefined')||(statusCourant=='')){
				statusCourant='(null)';
			}

			if(!(statusCourant==leStatu)){
				if(leStatu=='(null)'){
					top.showMessage("At least One of the sample has preparation status '"+statusCourant+"'") ;
				}else{
				 	top.showMessage("At least One of the sample isn't in the status '"+leStatu+"'") ;
				 }
				 return false;
			}

		}


		return true;
	}
	return false;
}