 /*
 @author abounhar
 @version 2019/06/19
 @description used to generate report ShivaStrain to bypass problem of limit in url IExplorer 
 */

function runReportShivaStrain(){
	
	var sStrains =sapphire.page.maint.getSelectedColumnValue('u_strainid') ;
	var sUrl = 'rc?command=viewreport';
	var oProps = top.sapphire.util.propertyList.create();
	oProps.set("reportid", 'ShivaStrain');
	oProps.set("mode", 'submitarg');
	oProps.set("displaytype", 'xls');
	oProps.set("keyid1", sStrains);

	top.sapphire.page.navigate(sUrl, 'N', '_self',top.sapphire.util.propertyList.toForm(oProps));
	
}
