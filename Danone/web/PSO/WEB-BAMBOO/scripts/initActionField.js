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

function SendMailtoLabRequest(){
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
		selectedSample = selectedSample +";"+ Sampleid ;
	}

	if ( typeof(document.submitdetail.action_selectedsample) == 'undefined' )
			{ 	addField (document.submitdetail ,'hidden','action_selectedsample',selectedSample.substring(1),'action_selectedsample'); }
	else 	{ 	document.submitdetail.action_selectedsample.value = selectedSample.substring(1); }

	return true ;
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

function addAnalysis(){

	var selectedSample = getSelectedSamples();
	if (selectedSample != false){
		var lookupPage = 'rc?command=page&page=AddAnalysisPopup&queryid=AllParameterList&param1='+selectedSample.substring(1);
		var oPropertyList = sapphire.util.propertyList.create();
	    oPropertyList.set( "action_samples", selectedSample.substring(1) );
	    sapphire.lookup.util.openWindow( 'TestWindow', 'Test', lookupPage, 800, 600, false, oPropertyList, false );
	}

}


function delAnalysis(){

	var selectedSample = getSelectedSamples();
	if (selectedSample != false){
		var samples=selectedSample.substring(1);
		selectedSample=selectedSample.substring(1);
		var regEx = new RegExp(";","g");
		//selectedSample = '\''+selectedSample.replace(regEx, "','")+'\'';
        selectedSample = selectedSample.replace(regEx, ";");
		sapphire.page.navigate('rc?command=page&page=DelAnalysisPopup&queryid=AnalysisBySamples&param1='+selectedSample+ '&samples='+samples,'N','_blank');
		setPageLoadCompleted();
	}
}

