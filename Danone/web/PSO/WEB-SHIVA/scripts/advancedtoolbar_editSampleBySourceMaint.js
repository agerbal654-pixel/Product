/*
Ce script controle lors de l'edit la valeur du champs Source pour ouvrir la page correspondant.
Auteur: Sandra MAIGNE
@pages: StrainEdit
		GMOMaint
		PhageMaint
		PlasmidMaint
@date: 18/12/2012 
*/
//Added By SM ticket MANTIS 5007
function openMaintSample(){
	var elementID='sample';
	var element = parent.maint_iframe.a1_sample;
	var element2 = parent.maint_iframe.c1_sample;
	var rowID = parent.maint_iframe.getSelectedRowID(elementID);

	if (rowID!=''){
		var colId = -1;
		var colSource = -1;
	
		for (j=0; j<element2.length; j++){
			 if (element2[j][0] == 's_sampleid'){
				 colId = j;
			 }
			 if (element2[j][0] == 'u_shivasamplesource'){
				 colSource = j;
			 }
		}
		 var caseValue = '';
		 var caseValueSource = '';
		 var rowTab = rowID.split(";");
		 
		 for(var i=0;i<rowTab.length;i++){
			 // R�cuperation de la valeur dans le tableau a1_<elementid>
			 caseValue +=';'+ element[rowTab[i]][colId];
			 caseValueSource +=';'+ element[rowTab[i]][colSource];  
		 }
		 
		 if (caseValue.length>0){
			caseValue=caseValue.substring(1);
			var source = caseValueSource.substring(1).split(";");
		
			var sourceOK = true;
			for(var i=0;i<(source.length-1);i++){
				if(source[i]!=source[i+1]){
					sourceOK = false;
				}
			}
			if (sourceOK){
				
				var source_current = source[0];
				if ( source_current== 'G') {
					window.open('rc?command=page&page=SampleGMOMaint&mode=Edit&keyid1='+caseValue);			
				}
				else if ( source_current == 'S') {
					window.open('rc?command=page&page=SampleStrainMaint&mode=Edit&keyid1='+caseValue);	
				}
				else {
					window.open('rc?command=page&page=SampleShivaPHMaint&mode=Edit&keyid1='+caseValue);	
				}			
			
			}
			else {
				sapphire.ui.dialog.alert("You can modify only sample with the same source.");
				return true;
			}
		 }
	}else{
		 top.showMessage("Select at least one element");
		 return false;
	 }
}

function openMaintSampleOrigin(){
	var elementID='sample';
	var element = parent.maint_iframe.a1_sample;
	var element2 = parent.maint_iframe.c1_sample;
	var rowID = parent.maint_iframe.getSelectedRowID(elementID);

	if (rowID!=''){
		var colId = -1;
		var colSource = -1;
	
		for (j=0; j<element2.length; j++){
			 if (element2[j][0] == 'u_origin'){
				 colId = j;
			 }
			 if (element2[j][0] == 'sourceorigin'){
				 colSource = j;
			 }
		}
		 var caseValue = '';
		 var caseValueSource = '';
		 var rowTab = rowID.split(";");
		 
		 for(var i=0;i<rowTab.length;i++){
			 // R�cuperation de la valeur dans le tableau a1_<elementid>
			 caseValue +=';'+ element[rowTab[i]][colId];
			 caseValueSource +=';'+ element[rowTab[i]][colSource];  
		 }
		 
		 if (caseValue.length>0){
			caseValue=caseValue.substring(1);
			if (caseValue!=''){
				var source = caseValueSource.substring(1).split(";");
			
				var sourceOK = true;
				for(var i=0;i<(source.length-1);i++){
					if(source[i]!=source[i+1]){
						sourceOK = false;
					}
				}
				if (sourceOK){
					
					var source_current = source[0];
					if ( source_current== 'G') {
						window.open('rc?command=page&page=SampleGMOMaint&mode=Edit&keyid1='+caseValue);			
					}
					else if ( source_current == 'S') {
						window.open('rc?command=page&page=SampleStrainMaint&mode=Edit&keyid1='+caseValue);	
					}
					else {
						window.open('rc?command=page&page=SampleShivaPHMaint&mode=Edit&keyid1='+caseValue);	
					}			
				
				}
				else {
					sapphire.ui.dialog.alert("You can modify only sample with the same source.");
					return true;
				}
			}else{
				 top.showMessage("Sample(s) selected has(have) not origin.");
				 return false;
			 }
			
		 }
	}else{
		 top.showMessage("Select at least one element");
		 return false;
	 }
}