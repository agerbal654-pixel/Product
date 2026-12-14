/*
@Author : F Raber;
@Date : 14/11/2018 09:41
@Description : Setting value of default field
@webpage : LV_IncdtMailQN (U)
*/

sapphire.events.attachEvent(this, "onload",onloadIncdtMailQN);

function onloadIncdtMailQN(){
	var sIncidentId = sapphire.page.maint.getFieldValue('incidentid', '', '', '', 0);
	var sAddressDesc  = sapphire.page.maint.getFieldValue('sitedescription', '', '', '', 0);
	var sMaterialId =  sapphire.page.maint.getFieldValue('materialid', '', '', '', 0);
	var sExplanation = sapphire.page.maint.getFieldValue('explanation', '', '', '', 0);
	var sSubjectQN = sapphire.page.maint.getFieldValue('u_subjectqn', '', '', '', 0);
	var sBodyQN = sapphire.page.maint.getFieldValue('u_bodyqn', '', '', '', 0);
	
	if(sSubjectQN==''){
		var sDefaultvalue='DANONE';
		if(sAddressDesc!=''){
			sDefaultvalue=sDefaultvalue+'_'+sAddressDesc;
		}
		if(sIncidentId!=''){
			sDefaultvalue=sDefaultvalue+'_'+sIncidentId;
		}
		if(sMaterialId!=''){
			sDefaultvalue=sDefaultvalue+'_'+sMaterialId;
		}
		top.sapphire.page.maint.setFieldValue('sdiedit', 'u_subjectqn', sDefaultvalue, '', '', '');
	}
	if(sBodyQN==''){
		// NOT USED setFieldValue is not working if the Explanation columns has carriage return
		document.getElementById('pr0_u_bodyqn').value=sExplanation;
		
	}
}