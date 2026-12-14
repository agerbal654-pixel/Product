/**
 *
 */
function openCommonAnalysisPageSelection(param1, sampleid){

	url = 'rc?command=page&page=DSAddCompositeLookup';
	var oProps = sapphire.util.propertyList.create();
	oProps.set("param1", param1);
	oProps.set("sampleid", sampleid);
	oProps.set("queryid", "SamplesCommonDS");

	sapphire.lookup.util.openWindow('commonparameterlookup', 'Select common parameter lists', url, 800, 600, false, oProps);
}

function getCommonAnalysis(){

	sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.GetCommonAnalysis', 'openCommonAnalysisPageSelection', {'s_sampleid': decodeURIComponent(sapphire.page.list.getSelectedKeyId1())}, true, true, "getCommonAnalysisErrorCB");

}

function getCommonAnalysisErrorCB(msg){
	alert(msg);
}