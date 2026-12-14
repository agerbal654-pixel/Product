/**
 * @author maennami
 * @version 10/10/2015
 * @description 
 * <BR>Web Page : SampleCALIMaint
 */

/*
 * 
 * */


function AddValues(){
	
	
	
	
		
		var sSStudyId =sapphire.page.maint.getSelectedColumnValue('sstudyid');
		var sStudySiteId =sapphire.page.maint.getSelectedColumnValue('u_studysiteid');
		var sSubjectId =sapphire.page.maint.getSelectedColumnValue('u_subjectid');
		
		var Form = document.getElementById("submitdata" );  
		
		addField (Form,'hidden','action_sstudyid',sSStudyId,'action_sstudyid');
		addField (Form,'hidden','action_u_studysiteid',sStudySiteId,'action_u_studysiteid');
		addField (Form,'hidden','action_u_subjectid',sSubjectId,'action_u_subjectid');
	
	
	return true;
	
	
}




