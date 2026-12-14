/*
Ce script controle lors de l'edit la valeur du champs Source pour ouvrir la page correspondant.
Auteur: Sandra MAIGNE
@pages: SampleShivaList
@date: 26/10/2012 
 */
//Added By SM ticket MANTIS 4160
function editSample(){
	var itemsselected = getSelectedIds();
	var source = sapphire.page.list.getSelectedValue('u_shivasamplesource', '').split("%3B");

	if ( itemsselected == '') {
		alert( 'Select at least one element' );
		return false;
	}

	var sourceOK = true;
	for(var i=0;i<(source.length-1);i++){
		if(source[i]!=source[i+1]){
			sourceOK = false;
		}
	}
	if (sourceOK){

		var source_current = source[0];

		var oPL = sapphire.util.propertyList.create();
		oPL.set('sdcid','Sample');
		oPL.set('mode','Edit');
		oPL.set('keyid1',decodeURIComponent(sapphire.page.list.getSelectedKeyId1()));
		oPL.set('returntolistpage',decodeURIComponent('SampleShivaList'));

		if ( source_current == 'G') {
			sapphire.page.navigate('rc?command=page&page=SampleShivaGMOMaint','','_parent',sapphire.util.propertyList.toForm(oPL));
		}
		else if ( source_current == 'S') {
			sapphire.page.navigate('rc?command=page&page=SampleShivaStrainMaint','','_parent',sapphire.util.propertyList.toForm(oPL));
		}
		else {
			sapphire.page.navigate('rc?command=page&page=SampleShivaMaint','','_parent',sapphire.util.propertyList.toForm(oPL));
		}
		
		return true;
	}
	else {
		sapphire.ui.dialog.alert("You can modify only sample with the same source.");
		return true;
	}

}

function postImportStrainSamples(samplecount, sampleids){
	
	var msg = sapphire.translate('Operation Successful.');
	msg += '\n';
	msg += samplecount;
	msg += ' ';
	msg += sapphire.translate('sample(s) have been created.');
	msg += '\n';
	msg += sapphire.translate('After clicking on Ok, you will be automatically redirected to the sample edit page in order to complete the samples.');
	msg += '\n\n';
	msg += sapphire.translate('Do you confirm?');
	
	if(confirm(msg)){
		var oPL = sapphire.util.propertyList.create();
		oPL.set('sdcid','Sample');
		oPL.set('mode','Edit');
		oPL.set('keyid1', decodeURIComponent(sampleids));
		oPL.set('returntolistpage',decodeURIComponent('SampleShivaList'));

		sapphire.page.navigate('rc?command=page&page=SampleShivaStrainMaint','','_parent',sapphire.util.propertyList.toForm(oPL));
	}
}

//this script permits to initialize values for CheckOutSample.java action issue 68606

function checkSampleid(){
	var sampleids= sapphire.page.list.getSelectedValue('s_sampleid');
	if (typeof(document.submitdata.action_sampleids) == 'undefined'){
		addField( document.submitdata, 'hidden', 'action_sampleids', sampleids, 'action_sampleids', false);
	}
	else{
    	document.submitdata.action_sampleids.value = sampleids;
	}
	return true;
	
}
