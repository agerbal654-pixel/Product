/*
Ce script contrôle lors de l'enregistrement la valeur du champs Origin.
Auteur: Sandra MAIGNE
@pages: SampleShivaPhageMaint
		SampleShivaPlasmidMaint
		SampleShivaStrainMaint
		SampleShivaGMOMaint
 */

function CheckOrigin(){

	var nbrows = sapphire.page.maint.getRowCount();
	var check = true;
	
	for(var i = 0 ; i < nbrows ; i++){
		
		var origin = eval('document.maint_iframe.sdiedit.pr'+i+'_u_origin.value');
				
		if (origin == ''){
			
			if(confirm('Sample will be created has not origin sample. Would you continue?')){
				check=true;
			}else{
				check=false;
			}
			
			break;
		}
	}

	return check;
}