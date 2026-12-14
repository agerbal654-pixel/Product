function initCopyOnPageElement(id){

    eval('var _sdcid = ' + id + '_sdcid');
    eval('var _keyid1 = ' + id + '_sdckey');
    eval('var _editpage = ' + id + '_editurl');
    eval('var a2array = a2_' + id);
    eval('var c1array = c1_' + id);

    var list = getSelectedRowID(id);
    if ( list.length > 0 ) {
        var rowid = list.split(';');
        if ( rowid.length > 1 ) {
            top.showMessage(top.dsSelectOnlyOneItemMsg);
        } else {
            if ( a2array[rowid][ c1array.length ] == 'N' ) {
                 top.showMessage(top.saveBeforeEditMsg);
                return;
            }
            var keyvalue = getColumnValue(id, rowid[0], _keyid1);

			var Form_2 = document.submitdetail;

            if ( typeof(Form_2.action_keyid1) == 'undefined' ) {  addField (Form_2 ,'hidden','action_keyid1',keyvalue,'action_keyid1'); }
       		else { Form_2.action_keyid1.value = keyvalue; }

       		var requestid = document.sdiedit.pr0_s_requestid.value;
       		if ( typeof(Form_2.action_requestid) == 'undefined' ) {  addField (Form_2 ,'hidden','action_requestid',requestid,'action_requestid'); }
       		else { Form_2.action_requestid.value = requestid; }

            return true;
        }
    }
    else {
        top.showMessage(top.selectAtleastOneItemMsg);
    }

}