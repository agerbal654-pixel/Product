/*
 @author fraber
 @version 2015/10/17
 @description Used on Batch maintenance form for the page element pallet
 */

function addMultiRow(elementid){

		if(typeof elementid === 'undefined') elementid='pallets';

		sapphire.ui.dialog.prompt( 'Select the number of rows to add', 'Number of rows', '1', 'addMultiRowCallback'+elementid );

}

/*
 @author dsoares
 @description Used to update an action property with selected pallet for Cancel button
*/
function selectPalletForAction(id){

	if(typeof id == 'undefined') id = 'pallets';

    eval('var _sdcid = ' + id + '_sdcid');
    eval('var _keyid1 = ' + id + '_sdckey');
    eval('var _editpage = ' + id + '_editurl');
    eval('var a2array = a2_' + id);
    eval('var c1array = c1_' + id);

    var list = getSelectedRowID(id);

    var palletid = '';

    if ( list.length > 0 ) {
        var rowid = list.split(';');
		for(var i = 0; i < rowid.length; i++){
            if ( a2array[rowid[i]][ c1array.length ] == 'N' ) {
                 top.showMessage(top.saveBeforeEditMsg);
                return;
            }

            var keyvalue = getColumnValue(id, rowid[i], _keyid1);

			var Form_2 = document.submitdetail;
			palletid += ';'+keyvalue;

		}

		addField (document.submitdetail ,'hidden','action_palletid', palletid.substring(1), 'action_palletid', false);
        return true;

    }

    else {
        top.showMessage(top.selectAtleastOneItemMsg);
    }

}