function initCopyOnPageElement2(id){


    eval('var _sdcid = ' + id + '_sdcid');
    eval('var _keyid1 = ' + id + '_sdckey');
    eval('var _editpage = ' + id + '_editurl');
    eval('var a2array = a2_' + id);
    eval('var c1array = c1_' + id);

    var list = getSelectedRowID(id);
    var sampleid = '';
    if ( list.length > 0 ) {
        var rowid = list.split(';');
		for(var i = 0; i < rowid.length; i++){
            if ( a2array[rowid[i]][ c1array.length ] == 'N' ) {
                 top.showMessage(top.saveBeforeEditMsg);
                return;
            }

            var keyvalue = getColumnValue(id, rowid[i], _keyid1);

			var Form_2 = document.submitdetail;
			sampleid += ';'+keyvalue;
		}
		addField (document.submitdetail ,'hidden','action_sampledetailid',sampleid.substring(1),'action_sampledetailid', false);
        return true;
    }

    else {
        top.showMessage(top.selectAtleastOneItemMsg);
    }

}

function initCopyOnPageElement1(id){
		
	var sampleid = sapphire.page.elements.sdcLinkMaint.getSelected(id, 'hidden_sample');
	
	if ( sampleid.length > 0 ) {
		addField (document.submitdetail ,'hidden','action_sampledetailid',sampleid.replaceAll('\|', ';'),'action_sampledetailid', false);
		return true;
	} else {
        top.showMessage(top.selectAtleastOneItemMsg);
    }
}

function initCopyOnPageElementOnlyOne(id){


    eval('var _sdcid = ' + id + '_sdcid');
    eval('var _keyid1 = ' + id + '_sdckey');
    eval('var _editpage = ' + id + '_editurl');
    eval('var a2array = a2_' + id);
    eval('var c1array = c1_' + id);

    var list = getSelectedRowID(id);
    var sampleid = '';
    if ( list.length > 0 ) {
        var rowid = list.split(';');
		 if ( rowid.length > 1 ) {
		 	top.showMessage(top.selectOnlyOneItemMsg);
		 }
		 else{
		 	var i=0;
            if ( a2array[rowid[i]][ c1array.length ] == 'N' ) {
                 top.showMessage(top.saveBeforeEditMsg);
                return;
            }

            var keyvalue = getColumnValue(id, rowid[i], _keyid1);

			var Form_2 = document.submitdetail;
			sampleid += ';'+keyvalue;

			addField (document.submitdetail ,'hidden','action_sampledetailid',sampleid.substring(1),'action_sampledetailid', false);
	        return true;
        }
    }

    else {
        top.showMessage(top.selectOnlyOneItemMsg);
    }

}