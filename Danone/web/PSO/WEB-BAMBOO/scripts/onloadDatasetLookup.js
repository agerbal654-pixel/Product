/**
 *	Copyright (c) 2016 LabVantage SPLIMS.  All rights reserved.
 */
/**
 * 	@author Said MOJEMMI
 *	@version
 * 		$Author: dsoares $
 * 		$Source: jboss-eap-5.1\jboss-as\server\labvantage60\deploy\labvantage.ear\sapphire.war\WEB-BAMBOO\scripts\
 * 		$Revision: 1.1.1.1 $
 * 		$Date: 2021/07/30 07:15:00 $
 * 		$Id: onloadDatasetLookup.js,v 1
 */



sapphire.events.registerLoadListener(onloadPageJS);


function onloadPageJS()
{
	
	var field_transformated = sapphire.page.request.getParameter('param1','',false,true).replace(/;/g, "','");;
		
	document.getElementById('AnalysisBySamples2_arg1').value = field_transformated;
	
}