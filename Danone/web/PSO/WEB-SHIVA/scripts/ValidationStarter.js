/*
Ce script contrôle lors de l'enregistrement d'un starter que tous les strains, les produits et les forms qui lui sont liés
ont tous leurs champs obligatoires remplis.
Auteur: Aurélien Barjou
*/
function ValidationStarter(){
	var i=0;
	var totalpercentage=0;
	while(eval('document.maint_iframe.sdiedit.startercompo_strainid_'+i)!=null){
		if(eval('document.maint_iframe.sdiedit.startercompo_strainid_'+i+'.value')==''
			&& eval('document.maint_iframe.sdiedit.startercompo_ingredient_'+i+'.value')==''){
			//alert('Veuillez remplir les champs \"Strain ID\" et \"Percentage\" pour toutes les souche (strains) li\u00e9es au starter');
			alert('Please fill-in one of the fields \"Strain ID\" and \"ingredient\" for all the Strains linked to the Starter');
			return false;
		}
		if(eval('document.maint_iframe.sdiedit.startercompo_percentage_'+i+'.value')==''){
			//alert('Veuillez remplir les champs \"Strain ID\" et \"Percentage\" pour toutes les souche (strains) li\u00e9es au starter');
			alert('Please fill-in the field \"Percentage\" for all the Strains linked to the Starter');
			return false;
		}
		if(eval('document.maint_iframe.sdiedit.startercompo_strainid_'+i+'.value')!=''
			&& eval('document.maint_iframe.sdiedit.startercompo_ingredient_'+i+'.value')!=''){
			//alert('Veuillez remplir les champs \"Strain ID\" et \"Percentage\" pour toutes les souche (strains) li\u00e9es au starter');
			alert('Please fill-in only one of the fields \"Strain ID\" and \"ingredient\" for all the Strains linked to the Starter');
			return false;
		}
		if(isNaN(eval('document.maint_iframe.sdiedit.startercompo_percentage_'+i+'.value'))){
			//alert('Veuillez remplir les champs \"Percentage\" avec eds valeurs numériques');
			alert('Please fill-in the field \"Percentage\" with numerical values');
			return false;
		}
		totalpercentage+=parseInt(eval('document.maint_iframe.sdiedit.startercompo_percentage_'+i+'.value'));
		i++
	}
	i=0;
	while(eval('document.maint_iframe.sdiedit.starterprod_productid_'+i)!=null){
		if(eval('document.maint_iframe.sdiedit.starterprod_productid_'+i+'.value')==''){
			//alert('Veuillez remplir les champs \"Product ID\", \"Started date\" et \"Plant ID\" pour tous les ferments (starters) li\u00e9s au produit');
			alert('Please fill-in the fields \"Product ID\", \"Started date\" and \"Plant ID\" for all the Products linked to the Starter');
			return false;
		}
		if(eval('document.maint_iframe.sdiedit.starterprod_starteddate_'+i+'.value')==''){
			//alert('Veuillez remplir les champs \"Product ID\", \"Started date\" et \"Plant ID\" pour tous les ferments (starters) li\u00e9s au produit');
			alert('Please fill-in the fields \"Product ID\", \"Started date\" and \"Plant ID\" for all the Products linked to the Starter');
			return false;
		}
		if(eval('document.maint_iframe.sdiedit.starterprod_plantid_'+i+'.value')==''){
			//alert('Veuillez remplir les champs \"Product ID\", \"Started date\" et \"Plant ID\" pour tous les ferments (starters) li\u00e9s au produit');
			alert('Please fill-in the fields \"Product ID\", \"Started date\" and \"Plant ID\" for all the Products linked to the Starter');
			return false;
		}
		i++;
	}
	i=0;
	while(eval('document.maint_iframe.sdiedit.starterform_formtype_'+i)!=null){
		if(eval('document.maint_iframe.sdiedit.starterform_formtype_'+i+'.value')==''){
			//alert('Veuillez remplir les champs \"Type\" et \"Usage\" pour tous les starterforms li\u00e9s au starter');
			alert('Please fill-in the fields \"Type\" and \"Usage\" for all the StarterForms linked to the Starter');
			return false;
		}
		if(eval('document.maint_iframe.sdiedit.starterform_usage_'+i+'.value')==''){
			//alert('Veuillez remplir les champs \"Type\" et \"Usage\" pour tous les starterforms li\u00e9s au starter');
			alert('Please fill-in the fields \"Type\" and \"Usage\" for all the StarterForms linked to the Starter');
			return false;
		}
		i++;
	}
	i=0;
	while(eval('document.maint_iframe.sdiedit.backup_childstarterid_'+i)!=null){
		if(eval('document.maint_iframe.sdiedit.backup_childstarterid_'+i+'.value')==''){
			alert('Please fill-in the field \"Backup starter ID\" for all the backup Starters linked to the Starter');
			return false;
		}
		i++;
	}
	if(totalpercentage>100 || totalpercentage<0){
		//alert('la somme des pourcentages ne peut pas d\u00e9passer 100 '+totalpercentage);
		alert('The sum of all percentages cannot be over 100 or be negative');
		return false;
	}
	return true;
}