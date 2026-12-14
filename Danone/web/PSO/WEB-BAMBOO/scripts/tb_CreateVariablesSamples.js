/**
 * @author ielhakmaoui
 * @version 2016/12/14
 * @description A Script that creates variables on the element page Samples
 * <BR>Web Page : MasterSampleLookup2 (U)
 *  (FRS_020)
 */

	function createSampleVars(){
	// variables
		var sRequestId = sapphire.page.request.getParameter('requestid');		
		var sMasterSample = getSelectedColumnValue('u_mastersampleid').replaceAll("%3B", ";");
		var nbRow = getSelectedColumnValue('u_mastersampleid').split('%3B').length;
		var f = top.document.getElementById('submitdata');
		
	//	Creation des variables sur la page MarqueDemLookup
		addField(f, 'hidden', 'action_mastersampleid', sMasterSample, 'action_mastersampleid');
		addField(f, 'hidden', 'action_requestid', sRequestId, 'action_requestid');
		addField(f, 'hidden', 'action_nbRow', nbRow, 'action_nbRow');

		return true;
	}