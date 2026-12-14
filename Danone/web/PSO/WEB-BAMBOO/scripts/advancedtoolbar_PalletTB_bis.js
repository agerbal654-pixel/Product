 /**
 *	Projet DANONE GAP ISTRA
 *
 *	Description : script call by function addMultiRow on Advancedtoolbar PalletTB
 *
 *  Page:  BatchMaint on TB principal
 *
 *
 *	@version
 * 		$Author: dsoares $
 * 		$Revision: 1.1.1.1 $
 * 		$Date: 2021/07/30 07:15:00 $
 *
 */


function addMultiRowCallback(oDialog,sValue){

	if(isNaN(sValue)){
		alert('The Number of Rows must be a Integer.');
	}
	else{
	    var num=parseInt(sValue);
		for (var i=0;i<num;i++){
			addpallets('pallets');
		}
	}
}


function addMultiRowCallbacknewpallets(oDialog,sValue){

	if(isNaN(sValue)){
		alert('The Number of Rows must be a Integer.');
	}
	else{
	    var num=parseInt(sValue);
		for (var i=0;i<num;i++){
			addnewpallets('newpallets');
		}
	}
}


function addMultiRowCallbackpallets(oDialog,sValue){

	if(isNaN(sValue)){
		alert('The Number of Rows must be a Integer.');
	}
	else{
	    var num=parseInt(sValue);
		for (var i=0;i<num;i++){
			addpallets('pallets');
		}
	}
}