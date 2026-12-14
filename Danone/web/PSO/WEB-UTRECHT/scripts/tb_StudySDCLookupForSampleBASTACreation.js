/**
 * @author Rachid AHMED
 * @version 18/05/2019/2016
 * @description Script used in StudySDCLookupForSampleBASTACreation page to return 
 * the following field when a study is selected during BASTA Sample creation :
 * - studyid
 * - productname
 * - disposaltargetdate 
 * <BR>Web Page : StudySDCLookupForSampleBASTACreation 
 */

function acceptStudyForBASTASample () {
	var studyid = sapphire.page.list.getSelectedKeyId1(); 
	var productname=sapphire.page.list.getSelectedValue('studydesc');
	var disposaltargetdate = sapphire.page.list.getSelected('sampleendstorage');
	var genlookupparam = 'studyid='+studyid+';sampledesc='+productname+';disposaltargetdt='+disposaltargetdate;
	parent.genLookup(genlookupparam);
}