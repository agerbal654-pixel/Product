/*
 @author DSOARES
 @version 2015/06/23
 @description Used to update Batch Id for pallet creation
 */

function updateBatchId(){

	if( top.sapphire.page.maint.getSaveSuccessful() || top.sapphire.page.request.data.mode != 'Add' )
		return;
	
	var batchid = top.sapphire.page.request.data.batchid;
	
	if( typeof(top.sapphire.page.request.data.batchid) != 'undefined' ){
		top.sapphire.page.maint.setFieldValue('sdiedit', 'batchid', batchid, '', '', '');
	}

}

sapphire.events.registerLoadListener(updateBatchId);