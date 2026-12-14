/**
 * @author amaire
 * @version 29/12/2015
 * @description Check values
 * <BR>Web Page : StudyUTRECHTList
 */

function checkValues(target,columns,message){
	var stColumns = columns.split(';');
	var stData = [];
	for(var i = 0; i < stColumns.length; i++){
		stData[i] = sapphire.page.list.getSelectedValue(stColumns[i]).split('%3B');
	}
	var nbRow = sapphire.page.list.getSelectedKeyId1().split('%3B').length;
	var stTarget = target.split(';');

	var find = [];
	for(var i = 0; i < nbRow; i++){
		find[i]=false;
		for(var j = 0; j < stColumns.length; j++){
			for(var k = 0; k < stTarget.length; k++){
				if(stData[j][i] == stTarget[k]) find[i] = find[i]||true;
			}
		}
	}
	for(var i = 0; i < find.length; i++){
		if(!find[i]){
			if(message != '')sapphire.ui.dialog.alert(sapphire.translate(message));
			return false;
		}
	}
	return true;
}


function initFieldKeyid1(){
	//Add sSampleIds as an action column
	var sSampleIds = sapphire.page.list.getSelectedKeyId1().replaceAll( '%3B', ';' );
	var FormId = 'submitdata';
    var Form = document.forms[FormId];
	if ( typeof(Form.action_sampleids) == 'undefined' ){
		addField (Form, 'hidden', 'action_sampleids', sSampleIds, 'action_sampleids');
	}else{
		document.submitdata.action_sampleids.value = sSampleIds;
	}
	return true;
}