/**
 * @author amaire
 * @version 25/01/2016
 * @description Check values
 * <BR>Web Page : 
 */

function initSendPackage(message){

	//var laboratory = sapphire.page.list.getSelectedValue('u_laboratory').split('%3B');
	var location = sapphire.page.list.getSelectedValue('location').split('%3B');
	var nbRow = sapphire.page.list.getSelectedKeyId1().split('%3B').length;
	
	for(var i = 0; i < nbRow; i++){
		//if(laboratory[i] == '' || location[i] != '' ){
		if(location[i] != '' ){
			if(message != '')sapphire.ui.dialog.alert(sapphire.translate(message));
			return false;
		}
	}
	return true;
}


function initBackToReceived(message){

	var laboratory = sapphire.page.list.getSelectedValue('u_laboratory').split('%3B');
	
	
	var nbRow = sapphire.page.list.getSelectedKeyId1().split('%3B').length;
	
	for(var i = 0; i < nbRow; i++){
		if(laboratory[i] != ''){
			if(message != '')sapphire.ui.dialog.alert(sapphire.translate(message));
			return false;
		}
	}
	return true;
}

function doAddValueInSubmitdata(){
	
	var sSampleid = sapphire.page.list.getSelectedValue('s_sampleid','');
	var sSampleidkeyid1 = sSampleid.replaceAll('%3B', ';');
	var Form = document.getElementById("submitdata" );  
	
	addField (Form,'hidden','action_keyid1',sSampleidkeyid1,'action_keyid1');
	
	
	return true;
	
}

 