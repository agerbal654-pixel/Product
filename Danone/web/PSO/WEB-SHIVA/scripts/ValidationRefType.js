/*
Ce script contrôle lors de l'enregistrement d'une reftype que toutes ses valeurs ont les champs
refvalueid et refvaluedesc remplis.
Auteur: Aurélien Barjou
*/
function ValidationRefType(){
	var i=0;
	while(eval('document.maint_iframe.sdiedit.refvalue_refvaluedesc_'+i)!=null){
		if(eval('document.maint_iframe.sdiedit.refvalue_refvaluedesc_'+i+'.value')==''){
			//alert('Veuillez remplir les champs \"Description\" et \"RefValue\" pour toutes les valeurs li\u00e9s \u00e0 la reference type');
			alert('Please fill-in the field \"RefValue\" for all the Values linked to the Reference Type');
			return false;
		}
		/*if(eval('document.maint_iframe.sdiedit.refvalue_refvalueid_'+i+'.value')==''
				|| eval('document.maint_iframe.sdiedit.refvalue_refvalueid_'+i+'.value')=='*'
				|| eval('document.maint_iframe.sdiedit.refvalue_refvalueid_'+i+'.value')=='(null)'){
			//alert('Veuillez remplir les champs \"Description\" et \"RefValue\" pour toutes les valeurs li\u00e9s \u00e0 la reference type');
			alert('Please fill-in the fields \"Dexcription\" and \"RefValue\" for all the Values linked to the Reference Type');
			return false;
		}*/
		i++;
	}
	return true;
}