
/*
 @initial ehodos
 @author ehodos
 @version 2019/08/02
 @description Box Location Validation. 
 */

var result = false;

	
function validateBoxLocation() {

	var boxid = sapphire.page.maint.getSelectedColumnValue('boxid');
	var shelfposition = sapphire.page.maint.getSelectedColumnValue('shelfposition');
	
	var relocatebox = false ;
	if(boxid != '' && shelfposition != ''){
		var sSQL = "SELECT storageunitid  ";
		sSQL += " FROM storageunit "
		sSQL += " WHERE linksdcid = 'LV_Box' ";
		sSQL += " AND parentid = '" + shelfposition + "' ";
		sSQL += " AND linkkeyid1 = '" + boxid + "' ";
		
		sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.GetDatasetBySql','vaidateBoxLocationCallBack', {'sql' : sSQL}, true, true, 'errorcallback');

		if (!result){
			if (confirm('Do you confirm to relocate the scanned box into the scanned shelf position ?')) {
				successfull = true;
			}
			
		}
		if (typeof(document.submitdata.action_relocatebox) == 'undefined'){
			    addField (document.getElementById('submitdata'), 'hidden', 'action_relocatebox', relocatebox, 'action_relocatebox');
		} else { 
			document.submitdata.action_relocatebox.value = relocatebox; 
		}
		if (typeof(document.submitdata.action_boxid) == 'undefined'){
			    addField (document.getElementById('submitdata'), 'hidden', 'action_boxid', boxid, 'action_boxid');
		} else { 
			document.submitdata.action_boxid.value = boxid; 
		}
		if (typeof(document.submitdata.action_shelfposition) == 'undefined'){
			    addField (document.getElementById('submitdata'), 'hidden', 'action_shelfposition', shelfposition, 'action_shelfposition');
		} else { 
			document.submitdata.action_shelfposition.value = shelfposition; 
		}
		return true;
	}
	else {
		sapphire.alert('Both fields must be filled');
		//NEW 
		return false;
	}

	
}

function vaidateBoxLocationCallBack(dataset, errmsg){
	if (errmsg.length == 0) {
		if (dataset.length > 0) {
			result = true;
		}else{
			result = false;
		}
		return true;
	}	
	return false;
}



/********************************************
 ***             Callbacks               ****
 ********************************************/
/* error callback to show the error message returned by
 * the ajax call */
function errorcallback(msg) {
	console.log('START => errorcalback() ');
	sapphire.alert(sapphire.translate(msg.toString()));
	sapphire.page.toggleLoading(false);
	console.log('END => errorcalback() ');
} 
 
