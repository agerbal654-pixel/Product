/*
* Equivalent de la fonction getStrainID pour l'ajout d'une nouvelle reference
* Web Page: NewReference 
*/
sapphire.events.attachEvent( window, 'onload', getStrainID2) ;
function getStrainID2(){
	var strainid=sapphire.page.data.parentstrain;
	setFieldValue('sdiedit', 'parentstrain', strainid,'', false , true);
}

