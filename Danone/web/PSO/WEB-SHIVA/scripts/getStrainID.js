/*
page StrainMaint: lors de l'ajout d'une caract�risation � une souche, ce script
r�cup�re l'id de la souche et le place dans un champ cach� du formulaire popup qui s'ouvre.
utilis� �galement pour l'ajout d'une morphologie
Auteur: Aur�lien Barjou
*/

sapphire.events.attachEvent(window, "onload", getStrainID);

function getStrainID(){
	var strainid=parent.document.URL.substring(parent.document.URL.lastIndexOf('=')+1);
	document.sdiedit.pr0_strainid.value=strainid;
}