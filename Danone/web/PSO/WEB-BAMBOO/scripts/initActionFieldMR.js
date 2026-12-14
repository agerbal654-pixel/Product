function initActionField(){
	var sSelectedSample = getSelectedColumnValue('sample', 's_sampleid');

	if(sSelectedSample.length == 0){
		top.showMessage(top.selectAtleastOneItemMsg);
		return false;
	}
	else{
		if ( typeof(document.submitdetail.action_sbdetailkeyid1) == 'undefined' ){ 	
			addField (document.submitdetail ,'hidden','action_sbdetailkeyid1',sSelectedSample,'action_sbdetailkeyid1'); 
		}
		else {
			document.submitdetail.action_sbdetailkeyid1.value = sSelectedSample;
		}
		return true;
	}
}

function getSelectedSamples(){

	if (getChangesMade()) {
		top.showMessage(top.saveBeforeAction);
		return false;
	}
	var tab_value = a2_sample;
	var tab_column = c1_sample;
	var selectedRow = getSelectedRowID('sample').split(';');
	if(selectedRow == "" ){
		top.showMessage(top.selectAtleastOneItemMsg);
		return false;
	}
	var indexSampleidColumn = -1;
	for ( var j = 0; j < tab_column.length; j++) {
		if (tab_column[j][0] == 's_sampleid') {
			indexSampleidColumn = j;
		}
	}
	var selectedSample = "" ;
	var Sampleid="";
	for ( var i = 0; i < selectedRow.length; i++) {
		Sampleid = tab_value[selectedRow[i]][indexSampleidColumn];
		selectedSample = selectedSample +";"+ Sampleid;
	}
	
	return selectedSample;
}
function getSelectedSamples2(){

	if (getChangesMade()) {
		top.showMessage(top.saveBeforeAction);
		return false;
	}
	var tab_value = a2_sample;
	var tab_column = c1_sample;
	var selectedRow = getSelectedRowID('sample').split(';');
	if(selectedRow == "" ){
		//top.showMessage(top.selectAtleastOneItemMsg);
		return false;
	}
	var indexSampleidColumn = -1;
	for ( var j = 0; j < tab_column.length; j++) {
		if (tab_column[j][0] == 's_sampleid') {
			indexSampleidColumn = j;
		}
	}
	var selectedSample = "" ;
	/*var Sampleid="";
	for ( var i = 0; i < selectedRow.length; i++) {
		Sampleid = tab_value[selectedRow[i]][indexSampleidColumn];
		selectedSample = selectedSample +";"+ Sampleid;
	}*/
	
	selectedSample = tab_value[selectedRow[0]][indexSampleidColumn];
	
	return selectedSample;
}

function addAnalysisMR(){
    var selectedSample2 = getSelectedSamples2();
	var selectedSample = getSelectedSamples();
	if (selectedSample != false){
		var lookupPage = 'rc?command=page&page=ParamListSRLookupMulti2&queryid=ParamListByRecipientLab&param1='+selectedSample2;
		var oPropertyList = sapphire.util.propertyList.create();
	    oPropertyList.set( "action_samples", selectedSample.substring(1) );
	    sapphire.lookup.util.openWindow( 'TestWindow', 'Test', lookupPage, 800, 600, false, oPropertyList, false );
	}

}

function addGroupAnalysisMR(){
    var selectedSample2 = getSelectedSamples2();
	var selectedSample = getSelectedSamples();
	if (selectedSample != false){
		var lookupPage = 'rc?command=page&page=WorkitemSRLookup2&queryid=WorkitemByRecipientLab&param1='+selectedSample2;
		var oPropertyList = sapphire.util.propertyList.create();
	    oPropertyList.set( "action_samples", selectedSample.substring(1) );
	    sapphire.lookup.util.openWindow( 'TestWindow', 'Test', lookupPage, 800, 600, false, oPropertyList, false );
	}

}

function delAnalysisMR(){

	var selectedSample = getSelectedSamples();
	if (selectedSample != false){
		var samples=selectedSample.substring(1);
		selectedSample=selectedSample.substring(1);
		var regEx = new RegExp(";","g");
		selectedSample = '\''+selectedSample.replace(regEx, "','")+'\'';
		var lookupPage = 'rc?command=page&page=DelAnalysisPopup2&queryid=AnalysisBySamples&param1='+selectedSample+ '&samples='+samples;
		var oPropertyList = sapphire.util.propertyList.create();
	    oPropertyList.set( "action_samples", selectedSample.substring(1) );
	    sapphire.lookup.util.openWindow( 'TestWindow', 'Test', lookupPage, 800, 600, false, oPropertyList, false );

	}
}

function delGroupAnalysisMR(){

	var selectedSample = getSelectedSamples();
	if (selectedSample != false){
		var samples=selectedSample.substring(1);
		selectedSample=selectedSample.substring(1);
		var regEx = new RegExp(";","g");
		selectedSample = '\''+selectedSample.replace(regEx, "','")+'\'';
		var lookupPage = 'rc?command=page&page=DelAnalysisGroupPopup2&queryid=AnalysisGroupBySamples&param1='+selectedSample+ '&samples='+samples;
		var oPropertyList = sapphire.util.propertyList.create();
	    oPropertyList.set( "action_samples", selectedSample.substring(1) );
	    sapphire.lookup.util.openWindow( 'TestWindow', 'Test', lookupPage, 800, 600, false, oPropertyList, false );

	}
}

