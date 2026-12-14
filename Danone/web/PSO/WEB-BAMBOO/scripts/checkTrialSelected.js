/*
	Check if at least one trial is selected.
*/


function checkTrialSelected() {
	
	var cadFlag =  sapphire.page.maint.getSelectedColumnValue("cadflag");
	var caeFlag =  sapphire.page.maint.getSelectedColumnValue("caeflag");
	var injectionFlag =  sapphire.page.maint.getSelectedColumnValue("injectionflag");
	var printing3dFlag =  sapphire.page.maint.getSelectedColumnValue("printing3dflag");
	var blowingFlag = sapphire.page.maint.getSelectedColumnValue("blowingflag");
	var capFlag = sapphire.page.maint.getSelectedColumnValue("capflag");
	var bottleFlag = sapphire.page.maint.getSelectedColumnValue("bottleflag");
	var palletFlag = sapphire.page.maint.getSelectedColumnValue("palletflag");
	var expeditionFlag = sapphire.page.maint.getSelectedColumnValue("expeditionflag");
	var analysisrequestflag = sapphire.page.maint.getSelectedColumnValue("analysisrequestflag");

	if(cadFlag == "Y" ||
		caeFlag == "Y" ||
		injectionFlag == "Y" ||
		printing3dFlag == "Y" ||
		blowingFlag == "Y" ||
		capFlag == "Y" ||
		bottleFlag == "Y" ||
		palletFlag == "Y" ||
		expeditionFlag == "Y"||
		analysisrequestflag == "Y"){

		return true;

	} else {

		top.showMessage("Please select at least one trial.");
		return false;

	}

}