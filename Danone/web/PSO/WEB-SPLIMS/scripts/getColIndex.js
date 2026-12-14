/***
 Description : This function returns the column index
 */

function getColIndex(columnid) {
    if (columnid.length > 0) {
        var columnlist = list_iframe.columnlistmap['list_returncolidlist'].split(';');
        for (i = 0; i < columnlist.length; i++) {
            if (columnlist[i] == columnid) {
                return i;
            }
        }
        return false;
    }
    else {
        return false;
    }
}


function getColIndexElement(columnid, elementid) {

 	//var tab_element=eval('document.c1_'+elementid);
 	var tab_element = eval('document.c1_'+elementid);
 	//var tab = document.maint_if.a2_echantillons;

 	if (typeof(tab_element) != "undefined"){

 		for (var j =0;j<tab_element.length;j++){
        	if(tab_element[j][0] == columnid){
            	return j;
            }
        }

 		return false;
    }

    else {
        return false;
    }
}