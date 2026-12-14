/**
 * @author ielhakmaoui
 * @version 2016/12/14
 * @description opens the MasterSampleLookup2 page
 * <BR>Web Page : RequestMaintEdit2 (U)
 *  (FRS_020)
 */


function addSamples(){

	var url = "rc?command=page&page=MasterSampleLookup2";
	var oPropList = sapphire.util.propertyList.create();

	//Preparing variables to pass in Get Method which will be used by an action on the lookup page
	oPropList.set("requestid",sapphire.page.maint.getSelectedKeyId1());
	

	sapphire.lookup.util.openWindow('MasterSampleLookup2','Samples', url, 800, 600, false, oPropList, false );

	return true;
}