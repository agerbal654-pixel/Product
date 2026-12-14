/**
 * Project Danone Bamboo
 * 
 * Description : Script used for "Remove Dataset" button on SampleManageList
 * Allow to retrieve information (selected paramlists) from PLsLinkedToSamples popup.
 * @author Rachid AHMED
 * @version 
 * 		$author: Rachid AHMED
 * 		$revision: 1.0
 * 		$Date: 2017/11/20
 * 
 */


function openCommonPlLookUp(){
	var sSelectedSamples = decodeURIComponent(sapphire.page.list.getSelectedKeyId1());
	sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.GetCommonPL', 'openCommonPlLookUpContinue', {'s_sampleid':sSelectedSamples}, true, true, "openCommonPlLookUpError");
}

function openCommonPlLookUpContinue(pParam1, pParam2, pParam3, pSelectedsamples){
	sapphire.lookup.util.openWindow('ParamList', 'ParamList', 'rc?command=page&page=PLsLinkedToSamples&queryid=SamplesCommonPL&selectedsamples='+pSelectedsamples+'&param1='+pParam1+'&param2='+pParam2+'&param3='+pParam3, 800, 600);
}

function openCommonPlLookUpError(msg){
	alert(msg);
}

function initRemoveDataset(pSselectedSampleIds, pSelectedParamlistIds, pSelectedParamlistVersions, pSelectedParamlistVariants){
	
	var selectedSampleIds = decodeURIComponent(pSselectedSampleIds);
	var selectedParamlistIds = decodeURIComponent(pSelectedParamlistIds);
	var selectedParamlistVersions = decodeURIComponent(pSelectedParamlistVersions);
	var selectedParamlistVariants = decodeURIComponent(pSelectedParamlistVariants);
	
	var Form = document.forms['submitdata'];
	
	if ( typeof(Form.action_selectedSampleIds) == 'undefined' ) {
		addField (Form ,'hidden','action_selectedSampleIds',selectedSampleIds,'action_selectedSampleIds');
	}
	else {
		Form.action_selectedSampleIds.value = selectedSampleIds;
	}
	
	if ( typeof(Form.action_selectedParamlistIds) == 'undefined' ) {
		addField (Form ,'hidden','action_selectedParamlistIds',selectedParamlistIds,'action_selectedParamlistIds');
	}
	else {
		Form.action_selectedParamlistIds.value = selectedParamlistIds;
	}	
	
	if ( typeof(Form.action_selectedParamlistVersions) == 'undefined' ) {
		addField (Form ,'hidden','action_selectedParamlistVersions',selectedParamlistVersions,'action_selectedParamlistVersions');
	}
	else {
		Form.action_selectedParamlistVersions.value = selectedParamlistVersions;
	}
	
	
	if ( typeof(Form.action_selectedParamlistVariants) == 'undefined' ) {
		addField (Form ,'hidden','action_selectedParamlistVariants',selectedParamlistVariants,'action_selectedParamlistVariants');
	}
	else {
		Form.action_selectedParamlistVariants.value = selectedParamlistVariants;
	}
	
	continueRemoveDataset();
}











