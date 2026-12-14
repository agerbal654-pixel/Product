/**
 * @author maennami
 * @version 10/10/2015
 * @description
 * <BR>Web Page : SampleCALIMaint
 */

/*
 *
 * */
var sCountry = '';
var sSiteNumber = '';

	
 //Mantis 0022949 : change window.attachEvent to sapphire.events.attachEvent
sapphire.events.attachEvent(this,"onload", AddValues);
function AddValues(){

	var sSStudyId =sapphire.page.request.getParameter('sstudyid');
	var sStudySiteId =sapphire.page.request.getParameter('u_studysiteid');
	var sSubjectId =sapphire.page.request.getParameter('u_subjectid');

	if(sSStudyId != ''){
		setFieldValue('sdiedit', 'sstudyid', sSStudyId,'', false , true);
	}
	if(sStudySiteId != ''){
		setFieldValue('sdiedit', 'u_studysiteid', sStudySiteId,'', false , true);
	}
	if(sSubjectId != ''){
		setFieldValue('sdiedit', 'u_subjectid', sSubjectId,'', false , true);
	}


}

function populateSubjects(){
	
	var sMinimum = sapphire.page.maint.getSelectedColumnValue('subjectsequenceminimum');
	var sMaximum = sapphire.page.maint.getSelectedColumnValue('subjectsequencemaximum');
	var sStudyName = sapphire.page.maint.getSelectedColumnValue('sstudyid');
	var sStudySiteId = sapphire.page.maint.getSelectedColumnValue('securitydepartment');
	var sPrefix = '';

	var sMinimumInt = parseInt(sMinimum);
	var sMaximumInt = parseInt(sMaximum);
	
	//skip if any of the values is empty
	if (sMinimum === '' || sMaximum === '') {
		return true;
	}

	//skip if one range value is numeric and the other not numeric
	if ((!Number.isInteger(sMinimumInt) && Number.isInteger(sMaximumInt)) &&
			(Number.isInteger(sMinimumInt) && !Number.isInteger(sMaximumInt))) {
		return true;
	}

	//if both range values are not numeric extract the prefix and the numeric portion
	if (!Number.isInteger(sMinimumInt) && !Number.isInteger(sMaximumInt)) {
		sMinLoc = sMinimum.lastIndexOf('-');
		sMinimumInt = sMinimum.substring(sMinLoc + 1);
		sMaxLoc = sMaximum.lastIndexOf('-');
		sMaximumInt = sMaximum.substring(sMaxLoc + 1);
		sPrefix = sMinimum.substring(0, sMinLoc + 1);
	}
	
	sMinimumInt = parseInt(sMinimumInt);
	sMaximumInt = parseInt(sMaximumInt);

	//skip if extraction of numeric values failed
	if (!Number.isInteger(sMinimumInt) && !Number.isInteger(sMaximumInt)) {
		return true;
	}
	
	var sSQLWhere = "s_study.s_studyid = '" + sStudyName + "' and s_studysite.departmentid = '" + sStudySiteId + "'";
	
	var sQuery = "select department.u_country country, "+ 
	"(select s_studysite.u_sitenumber from s_studysite join s_study on s_study.s_studyid = s_studysite.sstudyid  " + 
	"where " + sSQLWhere + ") sitenumber "+ 
	"from s_studysite " + 
	"join s_study on s_study.s_studyid = s_studysite.sstudyid " + 
	"join department on department.departmentid = s_studysite.departmentid " + 
	"where " + sSQLWhere;
	
	console.log(sQuery);
	sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.GetDatasetBySql','getCountryAndSiteNumberCallBack', {'sql' : sQuery}, true, true, 'errorcallback');
	
	var output = '';
	if (sMaximumInt > sMinimumInt) {
		for(var i = sMinimumInt; i <= sMaximumInt; i++ ) {
			if (output != '')
				output += ";";
			
			var val = i.toString();
			var len = val.length;
			if (len == 2)
				val = '0' + val;
			if (len == 1)
				val = '00' + val;
			
			//if we used the prefix then use it otherwise use the values passed 
			//(sStudyName, sCountry and sSiteNumber)
			if (sPrefix === '')
				output += sStudyName + '-' + sCountry + '-' + sSiteNumber + '-' + val; 
			else
				output += sPrefix + val; 
		}
	}
	
	setFieldValue('sdiedit', 'u_subjectid', output,'', false , true);

	return true;
}

function getCountryAndSiteNumberCallBack(dataset, errmsg){
	if (errmsg.length == 0) {
		if (dataset.length > 1) {
			return false
		}else {
			if (dataset.length == 1){
				sCountry = dataset[0].country;
				sSiteNumber = dataset[0].sitenumber;				
				return true;
			}
		return false;
		}
	}
}

/* error callback to show the error message returned by
 * the ajax call */
function errorcallback(msg) {
	console.log('START => errorcallback() ');
	sapphire.alert(sapphire.translate(msg.toString()));
	sapphire.page.toggleLoading(false);
	console.log('END => errorcallback() ');
}
