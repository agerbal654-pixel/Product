/*
Ce script permet de passer d'une page Maint (en mode Add) � la page Edit juste apr�s la sauvegarde.
int�r�t: certains champs sont lecture seule sur la page Edit (non modifiables apr�s la 1�re saisie).
utilis� pour Strain, Plate et Rack
Auteur: Aur�lien BARJOU pour SPLims
*/
sapphire.events.attachEvent( window, 'onload', changePage) ;
function changePage(){
	if(document.sdiedit.mode.value!='Add'){
		var page=parent.document.URL;
		var newPage=page.replace('Maint','Edit');
		top.sapphire.page.navigate(newPage+'&mode=Edit&keyid1='+getSelectedIds(),'N','_self');
	}
}