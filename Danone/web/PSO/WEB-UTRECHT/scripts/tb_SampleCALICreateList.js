/**
 * @author maennami
 * @version 10/10/2015
 * @description Only Expected Samples and display message Warning: Are you OK to change sample status to ‘Directly to lab?"
 * <BR>Web Page : SampleCALIReceptList
 */

/*
 * this function is for the first validation in buton Directly Sent to External Lab in page SampleCALIReceptList
 * */
function doAddValueInSubmitdata(){
	
	var sSStudyId = sapphire.page.list.getSelectedValue('sstudyid','');
	var sStudySiteId = sapphire.page.list.getSelectedValue('u_studysiteid','');
	var sSubjectId = sapphire.page.list.getSelectedValue('u_subjectid','');
	
	var Form = document.getElementById("submitdata" );  
	
	addField (Form,'hidden','action_sstudyid',sSStudyId,'action_sstudyid');
	addField (Form,'hidden','action_u_studysiteid',sStudySiteId,'action_u_studysiteid');
	addField (Form,'hidden','action_u_subjectid',sSubjectId,'action_u_subjectid');
	
	
	return true;
	
}

