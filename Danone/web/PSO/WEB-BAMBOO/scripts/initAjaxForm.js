function initAjaxForm(){

	try{

    var keyidlist = getSelectedIds();
    var tabKeyIdList = keyidlist.split("%3B");
    var keyid1list = '';
    for ( i = 0; i < tabKeyIdList.length; i++ ) {
        if ( tabKeyIdList[i].indexOf( '|' ) < 0 ) {
           keyid1list += ';' + tabKeyIdList[i];
        }
        else {
            var keyid123 = tabKeyIdList[i].split( '|' );
            keyid1list += ';' + keyid123[0];
        }
    }
  		var elt = document.getElementById("ajaxForm").keyid1;
  		elt.value = keyid1list;
  	}
  	catch(e){
  	}
	return true;
}