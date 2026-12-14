/**
 *	Projet DANONE SHIVA
 *
 *	Description : Script to send the characterization to Upload Characterization button
 *
 *  Page:  StrainList
 *
 *
 *	@version
 * 		$Author: dsoares $
 * 		$Revision: 1.1.1.1 $
 * 		$Date: 2021/07/30 07:15:03 $
 *
 */




 function uploadcharacterization(){

	var caracterisation = submitdata.param1.value;
	if (caracterisation == '')
	{
		sapphire.ui.dialog.alert('Select a Technical characterization in the query');
		return false;
	}
	
	var strainidselected = getSelectedIdsInAllPages().replaceAll('%3B',';');

	var FormId = 'submitdata';
	var form = document.forms[FormId];

	if (typeof(form.action_caracterisation) == 'undefined')
		addField(form, 'hidden', 'action_caracterisation', caracterisation, 'action_caracterisation');
	else
		document.submitdata.action_caracterisation.value = caracterisation;

	if (typeof(form.action_strainid) == 'undefined')
		addField(form, 'hidden', 'action_strainid', strainidselected, 'action_strainid');
	else
		document.submitdata.action_strainid.value = strainidselected;

	return true;
}