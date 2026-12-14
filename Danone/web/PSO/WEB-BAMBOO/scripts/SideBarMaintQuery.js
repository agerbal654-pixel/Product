/**
* creer par AJ 06/10/09
* Cette fonction est appeler dans une page Maint.
* Il va ouvrir la page PageListAOuvrir et le remplit avec la requette queryid
* cette requete prend en premier parametre les keyid1 selectionné
* remarque dans la doc pour l'utilisation de la fonction getSelectedKeyid1() => The "gridwithcheckbox" option must set in the maint Element.
*/
function OpenPageListByQueryid(PageListAOuvrir,queryid){

	var selectedIds=document.maint_iframe.getSelectedKeyid1();

	//selectedIds='sampleid|Closered|'
	var tabKeyid1=selectedIds.split('%3B');

	var lesKeyid1 ="";
	var premier=true;
	if(tabKeyid1.length==0){
		  top.showMessage(" Select at least one item ");
		  return false;
	}
	for (var indiceTabKeyid1 in tabKeyid1){
		if(premier){
			lesKeyid1 =tabKeyid1[indiceTabKeyid1];
			premier=false;
		}else {
			lesKeyid1 =lesKeyid1+"','"+tabKeyid1[indiceTabKeyid1];
		}
	}

	var url="rc?command=page&page="+PageListAOuvrir+"&queryid="+queryid+"&param1="+lesKeyid1;
	window.open(url);
	return true;

}
