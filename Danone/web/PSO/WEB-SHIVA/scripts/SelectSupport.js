/*
Ce script permet de rediriger la page principale vers la liste des plaques ou des tubes selmon le type de support choisi.
Auteur: Aurélien Barjou
*/
function SelectSupport(){
	if(checkAtleastOneSelected()){
		var url=document.URL;
		var index1=url.indexOf('&sourcesdc=')+11;
		var index2=url.indexOf('&',index1);
		var sourcesdc=url.substring(index1,index2);
		var index3=url.indexOf('&sourcekeyid1=')+14;
		var sourcekeyid1=url.substring(index3);
		//window.close();
		window./*opener.*/navigate('rc?command=page&page='+getSelectedIds()+'Support&sourcesdc='+sourcesdc+'&sourcekeyid1='+sourcekeyid1);
	}
}