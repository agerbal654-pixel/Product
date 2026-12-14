/**
 *	Description: Script used to add Link Samples to an incident
 *  Web Page: LV_IncdtEditMaint...

 * 	@author R. Ahmed
 *	@version
 * 		$Author: dsoares $
 * 		$Revision: 1.1.1.1 $
 * 		$Date: 2021/07/30 07:15:01 $
 *
 */

function linkSampleToIncident(){
	var incidentid = sapphire.page.maint.getSelectedColumnValue('incidentid');
	var incidentbatchid = sapphire.page.maint.getSelectedColumnValue('u_linkkeyid1');
	
	if(incidentbatchid == null || incidentbatchid.length == 0){
		sapphire.alert(sapphire.translate('To link samples, the incident much be link to a batch'));
	}else{
		var restrictivewhere = '(s_sample.templateflag is null or s_sample.templateflag!=\'Y\' ) and s_sample.batchid = \''+incidentbatchid +'\'';
		fnOpenWindow('rc?command=page&page=LinkSampleToIncidentLookup&incidentid='+incidentid+'&restrictivewhere='+restrictivewhere, 'LinkSample', '800', '600', 'scrollbars,resizable,status');
	}
	
	
}