/*
Ce script contrôle lors de l'enregistrement d'un patent que toutes les souches qui lui sont liées ont leur champ strainid rempli.
Auteur: Aurélien Barjou
*/
function ValidationPatent(){
	var i=0;
	while(eval('document.maint_iframe.sdiedit.strain_u_strainid_'+i)!=null){
		if(eval('document.maint_iframe.sdiedit.strain_u_strainid_'+i+'.value')=='*'){
			//alert('Veuillez remplir le champ \"Strain ID\" pour toutes les souches (strains) li\u00e9es au brevet (patent)');
			alert('Please fill-in the field \"Strain ID\" for all the Strains linked to the Patent');
			return false;
		}
		i++;
	}
	return true;
}