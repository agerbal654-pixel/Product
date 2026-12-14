/**
 * Script on advancedtoolbar (SampleTB) of page PalletMaint(U)
 * @author ikaci
 */

function linkSampleToPallet(){

	var batchid = sapphire.page.maint.getSelectedColumnValue('batchid');

	var restrictivewhere = '(s_sample.templateflag is null or s_sample.templateflag!=\'Y\' ) and s_sample.u_palletid is null and s_sample.batchid = \''+batchid+'\'';

	fnOpenWindow('rc?command=page&page=LinkSampleToPalletLookup&restrictivewhere='+restrictivewhere, 'LinkSample', '800', '600', 'scrollbars,resizable,status');

}

function addSampleToPallet(){
	
	if(checkBatchValidity())
		sapphire.lookup.util.openWindow('addsample', 'Add Sample', 'rc?command=page&page=SampleLookupMaint&mode=Add&u_palletid='+sapphire.page.maint.getKeyId1()+'&productid='+sapphire.page.maint.getFieldValue('batchid.productid')+'&productionline='+sapphire.page.maint.getFieldValue('batchid.u_production_line')+'&controlpointid='+sapphire.page.maint.getFieldValue('batchid.u_samplepointid')+'&batchid='+sapphire.page.maint.getSelectedColumnValue('batchid'), '800', '600');		
}

function editSampleOnSDCLinkMaint(){

	if(checkBatchValidity()){
		var sampleId = sapphire.page.elements.sdcLinkMaint.getSelected('samples','hidden_sample').replace(new RegExp('\\|','g'),';');
		if(sampleId.length == 0)
			alert("Please, select at least one item.");
		else
			fnOpenWindow('rc?command=page&page=SampleLookupMaint&sdcid=Sample&keyid1='+sampleId, 'EditSample', '1000', '800', 'scrollbars,resizable,status');	
	}
}

function unlinkSampleFromPallet(){

	var sampleId = sapphire.page.elements.sdcLinkMaint.getSelected('samples','hidden_sample').replace(new RegExp('\\|','g'),';');

	if(sampleId.length == 0)
		alert("You must select at least one item.");
	else{
		if(confirm('Are you sure you want to unlink the selected items?'))
			dataView.deleteDataviewRow('samples','sdiedit','samples_table','samples', getSelectedDetail('samples'),true);

	}
}

function removeSample(){

	if(checkBatchValidity()){
		var sampleId = sapphire.page.elements.sdcLinkMaint.getSelected('samples','hidden_sample').replace(new RegExp('\\|','g'),';');

		if(sampleId.length == 0)
			alert("You must select at least one item.");
		else{
			if(confirm('Do you really want to delete the selected item(s)?'))
				dataView.deleteDataviewRow('samples','sdiedit','samples_table','samples', getSelectedDetail('samples'),false);
		}
	}
}

var batchvalidity = false;

function checkBatchValidity(){
	
	batchvalidity = false;

	var batchid = sapphire.page.maint.getSelectedColumnValue('batchid');

	var sql = 'select batchstatus from s_batch where s_batchid =\''+batchid+'\' and batchstatus in (\'A\',\'R\',\'AWD\',\'AWC\')';
	sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.GetDatasetBySql', 'executequerycallback', {'sql': sql}, true, true, 'executequerycallbackerror');

	return batchvalidity;
}

function executequerycallback(dataset, errmsg){
	
	if(errmsg.length == 0){
		
		if(dataset.length > 0){
			
			batchvalidity = false;
			var batchstatus = dataset[0].batchstatus;
			
			sapphire.ui.dialog.alert('The status of the batch ('+batchstatus+') does not allow this operation.');
		
		}else{
			batchvalidity = true;
		}
	}else{
		batchvalidity = false;
		sapphire.ui.dialog.alert(top.sapphire.translate(errmsg));
	}
}

function executequerycallbackerror(){
	sapphire.ui.dialog.alert(top.sapphire.translate('An error occured when checking the validity of the batch status.'));
	batchvalidity = false;
}