/*
Ce script contrôle lors de l'enregistrement d'un phage que tous les strains et les starters qui lui sont liés ont les champs
strainid (starterid) et issensible remplis.
Auteur: Aurélien Barjou
*/
function ValidationPhage(){
	var i=0;
	while(eval('document.maint_iframe.sdiedit.strain_strainid_'+i)!=null){
		if(eval('document.maint_iframe.sdiedit.strain_strainid_'+i+'.value')==''){
			//alert('Veuillez remplir les champs \"Strain ID\" et \"Is sensible?\" pour toutes les souches (strains) li\u00e9es au phage');
			alert('Please fill-in the fields \"Strain ID\" and \"Is sensible?\" for all the Strains linked to the Phage');
			return false;
		}
		if(eval('document.maint_iframe.sdiedit.strain_issensible_'+i+'.value')==''){
			//alert('Veuillez remplir les champs \"Strain ID\" et \"Is sensible?\" pour toutes les souches (strains) li\u00e9es au phage');
			alert('Please fill-in the fields \"Strain ID\" and \"Is sensible?\" for all the Strains linked to the Phage');
			return false;
		}
		i++
	}
	i=0;
	while(eval('document.maint_iframe.sdiedit.starter_starterid_'+i)!=null){
		if(eval('document.maint_iframe.sdiedit.starter_starterid_'+i+'.value')==''){
			//alert('Veuillez remplir les champs \"Starter ID\" et \"Is sensible?\" pour tous les ferments (starters) li\u00e9s au phage');
			alert('Please fill-in the fields \"Starter ID\" and \"Is sensible?\" for all the Starters linked to the Phage');
			return false;
		}
		if(eval('document.maint_iframe.sdiedit.starter_issensible_'+i+'.value')==''){
			//alert('Veuillez remplir les champs \"Starter ID\" et \"Is sensible?\" pour tous les ferments (starters) li\u00e9s au phage');
			alert('Please fill-in the fields \"Starter ID\" and \"Is sensible?\" for all the Starters linked to the Phage');
			return false;
		}
		i++;
	}
	return true;
}