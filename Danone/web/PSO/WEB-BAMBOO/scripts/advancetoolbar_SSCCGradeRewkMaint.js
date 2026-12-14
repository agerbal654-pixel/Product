/*
@Author : jdelage
@Date : 16/06/2021 09:41
@Description : Validation on save button
@webpage : SSCCGradeRewkMaint (U)
*/

function preValidation(){

	var autoGrading =  decodeURIComponent(sapphire.page.maint.getAllColumnValues('autograding')).split(";");
	var defaultGrading =  decodeURIComponent(sapphire.page.maint.getAllColumnValues('defaultgrading')).split(";");
	for(i=0; i<autoGrading.length; i++){
	    if(autoGrading[i] == "Y" && defaultGrading[i] == "") {
		    sapphire.alert("Please select the default grading first");
		    return false;
	    }
	}
	return true;
}