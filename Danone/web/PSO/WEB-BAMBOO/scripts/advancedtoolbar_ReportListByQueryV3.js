/**
 *	Projet Danone
 *
 *	Description : Script permettant d'ouvrire une prompt et recuperer la valeur saisié
 *
 *  Function:  checktypereport
 *
 *
 *	@version
 * 		$Author: mayans $
 * 		$Revision: 1.5 $
 * 		$Date: 2023/01/27 11:00:22 $
 *
 */

 function checkIfVersionExist(){
	var requestid = sapphire.page.request.getParameter('reportitemkeyid1');
	
	sapphire.ajax.callClass(
							'sapphire.custom.danoneworld.ajax.CheckReportVersion', 'checktypereport', 
							{'reportitemkeyid1': decodeURIComponent(requestid), 
							 'reportid': decodeURIComponent(sapphire.page.list.getSelectedValue('reportid')),
							 'reportversionid': decodeURIComponent(sapphire.page.list.getSelectedValue('reportversionid'))
							},
							true, false
							);

}
 
 
function checktypereport(VERSION_exists){

//initVariable
var requestid = sapphire.page.request.getParameter('reportitemkeyid1');
var reportid = sapphire.page.list.getSelectedValue('reportid');
var reportversionid = sapphire.page.list.getSelectedValue('reportversionid');
var versionrapgen = sapphire.page.list.getSelectedValue('versionrapgen');
var sCancelreason="";

	if(reportid == 'S-WW-5002-R-COA-COF' || reportid == 'S-WW-5002-R-COA-COFP' || reportid == 'B-NZ-LAB_REPORT' || reportid == 'ID2-COA-Report'
		|| reportid == 'APC_COA_REPORT'){
		if(VERSION_exists){
			var sPromptPage = "rc?command=page&page=ReportListByQueryPrompt";
			while (sCancelreason==""){
			var sCancelreason=prompt('Please enter a Cancel reason',"");
			}
			if(sCancelreason== null){
			return false;
			}
			//var sCancelreason=top.sapphire.ui.dialog.prompt('test',sPromptPage,'','');
			addField(document.getElementById('submitdata'),'hidden','action_cancelreason',sCancelreason,'action_cancelreason');
			continueProcess();
		}else{
			continueProcess();
		}
	}
	else{
		continueProcess();
	}
	
}	
//END OF FILE
