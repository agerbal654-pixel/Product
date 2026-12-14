/**
*	PROJET : AFSSA
*	Description: ce script ouvre la page d'�dition d'une ou plusieurs s�lection(s) dans un linkSDIMaint
* 	@author :Raber Frederic
*	@version
* 		$Author: dsoares $
* 		$Date: 2021/07/30 07:15:03 $
*/

function edit_linkedsdi_multi(id, pageid){
	var elementid = id;

	eval('var _sdcid = ' + id + '_sdcid');
    eval('var _keyid1 = ' + id + '_sdckey');
    eval('var a2array = a2_' + id);
    eval('var c1array = c1_' + id);

	var i=0;
	var keyid1s="";
    var list = fnGetSelected( id );

    if(list.length > 0){
    	var rowid = list.split(';');
      	if(a2array[c1array.length] == 'N'){
        	top.showMessage(top.saveBeforeEditMsg);
         	return;
     	}

        for(i = 0; i < rowid.length; i++){
      		var keyvalue = fnGetColumnValue(id, rowid[i], _keyid1);
        	if(i == 0){
              	keyid1s = keyvalue;
			}
           	else{
      	 		keyid1s = keyid1s + ";" + keyvalue;
            }
      	}

        var url = pageid + '&mode=Edit&sdcid=' + _sdcid + '&keyid1=' + keyid1s;
   	   	fnOpenWindow(url, id, '1000', '800', 'scrollbars,resizable,status');
	}
    else {
		top.showMessage(top.selectAtleastOneItemMsg);
    }
}