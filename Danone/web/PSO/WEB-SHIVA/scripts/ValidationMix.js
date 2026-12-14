/*
Ce script contrôle lors de l'enregistrement d'un mix que toutes les souches qui lui sont liées ont les champs
strainid et percentage remplis.
Auteur: Aurélien Barjou
*/
function ValidationMix(){
	var i=0;
	var totalpercentage=0;
	while(eval('document.maint_iframe.sdiedit.strainmix_strainid_'+i)!=null){
		if(eval('document.maint_iframe.sdiedit.strainmix_strainid_'+i+'.value')==''){
			//alert('Veuillez remplir les champs \"Strain ID\" et \"Percentage\" pour toutes les souche (strains) li\u00e9es au mix');
			alert('Please fill-in the fields \"Strain ID\" and \"Percentage\" for all the Strains linked to the Mix');
			return false;
		}
		if(eval('document.maint_iframe.sdiedit.strainmix_percentage_'+i+'.value')==''){
			//alert('Veuillez remplir les champs \"Strain ID\" et \"Percentage\" pour toutes les souche (strains) li\u00e9es au mix');
			alert('Please fill-in the fields \"Strain ID\" and \"Percentage\" for all the Strains linked to the Mix');
			return false;
		}
		totalpercentage+=parseInt(eval('document.maint_iframe.sdiedit.strainmix_percentage_'+i+'.value'));
		i++;
	}
	if(totalpercentage>100 || totalpercentage<0){
		//alert('la somme des pourcentages ne peut pas d\u00e9passer 100 '+totalpercentage);
		alert('The sum of all percentages cannot be over 100 or be negative');
		return false;
	}
	return true;
}