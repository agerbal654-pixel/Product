/*
Ce script contrôle lors de l'enregistrement d'un produit que tous les starters qui lui sont liés ont les champs
starterid, starteddate et palnt id remplis.
Auteur: Aurélien Barjou
*/
function ValidationProduct(){
	var i=0;
	while(eval('document.maint_iframe.sdiedit.starterprod_starterid_'+i)!=null){
		if(eval('document.maint_iframe.sdiedit.starterprod_starterid_'+i+'.value')==''){
			//alert('Veuillez remplir les champs \"Starter ID\", \"Started date\" et \"Plant ID\" pour tous les ferments (starters) li\u00e9s au produit');
			alert('Please fill-in the fields \"Starter ID\", \"Started date\" and \"Plant ID\" for all the Starters linked to the Product');
			return false;
		}
		if(eval('document.maint_iframe.sdiedit.starterprod_starteddate_'+i+'.value')==''){
			//alert('Veuillez remplir les champs \"Starter ID\", \"Started date\" et \"Plant ID\" pour tous les ferments (starters) li\u00e9s au produit');
			alert('Please fill-in the fields \"Starter ID\", \"Started date\" and \"Plant ID\" for all the Starters linked to the Product');
			return false;
		}
		if(eval('document.maint_iframe.sdiedit.starterprod_plantid_'+i+'.value')==''){
			//alert('Veuillez remplir les champs \"Starter ID\", \"Started date\" et \"Plant ID\" pour tous les ferments (starters) li\u00e9s au produit');
			alert('Please fill-in the fields \"Starter ID\", \"Started date\" and \"Plant ID\" for all the Starters linked to the Product');
			return false;
		}
		i++;
	}
	return true;
}