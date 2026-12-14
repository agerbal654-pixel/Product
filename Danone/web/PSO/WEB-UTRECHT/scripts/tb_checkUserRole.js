/**
 * @author amaire
 * @version 29/12/2015
 * @description Check User Roles
 * <BR>Web Page : StudyUTRECHTList
 */

 /*
  * AtLeastOne : true : at least one role
  * 			false : all roles
  */
function checkUserRole(target,AtLeastOne,message){
	
	var stUserRole = sapphire.connection.sysUserRoleList.split(';');
	var stTarget = target.split(';');
	
	var result;
	if(AtLeastOne){
		result = false;
	}else{
		result = true;
	}
	
	for(var i = 0; i < stTarget.length; i++){
		var find = false;
		for(var j = 0; j < stUserRole.length; j++){
			if(stTarget[i] == stUserRole[j]) find = true;
		}
		if(AtLeastOne) result = result || find;
		else result = result && find;
	}
	if(!result && message != '') sapphire.ui.dialog.alert(sapphire.translate(message));
	return result;
}

 