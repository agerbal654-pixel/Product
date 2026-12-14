/**
 *	Projet Bamboo
 *
 *	Description : Script to open the TeleSurveillance page
 * 	@author Fred RABER
 *	@date: 06/04/2010
 *
 * updated by Bader HAMIDOUCHE
 * @date: 12/07/2013
 * Mantis 0006980: function runByPost()
 */

function runReport(reportid,reportversionid){

 	var submitdata = document.getElementById("submitdata");
 	submitdata.target = '_blank';
 	if( typeof(submitdata.reportid) == 'undefined'){
            addField (submitdata, "hidden", "reportid", reportid ,"reportid");
    }else{
            submitdata.reportid.value =  reportid;
    }
    if( typeof(submitdata.reportversionid) == 'undefined'){
            addField (submitdata, "hidden", "reportversionid", reportversionid ,"reportversionid");
    }
    else{
            submitdata.reportversionid.value =  reportversionid;
    }
    submitdata.action = 'rc?command=page&page=RunReport';
 	submitdata.submit();
 }



function runReport2(){
	var items=getSelectedIds();
	var element=items.split('|');
	var reportid=element[0];
	var reportversionid=element[1];

 	var submitdata = document.getElementById("submitdata");
 	submitdata.target = '_blank';
 	if( typeof(submitdata.reportid) == 'undefined'){
            addField (submitdata, "hidden", "reportid", reportid ,"reportid");
    }else{
            submitdata.reportid.value =  reportid;
    }
    if( typeof(submitdata.reportversionid) == 'undefined'){
            addField (submitdata, "hidden", "reportversionid", reportversionid ,"reportversionid");
    }
    else{
            submitdata.reportversionid.value =  reportversionid;
    }
    submitdata.action = 'rc?command=page&page=RunReport';
 	submitdata.submit();
 }


function runReportStandard(){

	var items=getSelectedIds();
	var element=items.split('|');
	var reportid=element[0];
	var reportversionid=element[1];

	//lanch report with view report command
    window.open('rc?command=viewreport&reportid='+reportid+'&reportversionid='+reportversionid);

 	//lanch report with a custom jsp "reportRun.jsp"
    //window.open('rc?command=page&page=reportRun&reportid='+reportid+'&reportversionid='+reportversionid);

 }

function runReportStandardXLS(){

	var items=getSelectedIds();
	var element=items.split('|');
	var reportid=element[0];
	var reportversionid=element[1];

	//lanch report with view report command
    window.open('rc?command=viewreport&reportid='+reportid+'&reportversionid='+reportversionid+'&displaytype=XLS');

    //lanch report with a custom jsp "reportRun.jsp"
    //window.open('rc?command=page&page=reportRun&reportid='+reportid+'&reportversionid='+reportversionid+'&displaytype=XLS');

 }



function runByPost(){

	auditwindow = window.open("rc?command=page&page=ViewReportPage", '_blank', 'resizable=yes,scrollbars=yes,height=600,width=800');

	if(wichBrowser() == "Internet Explorer"){
		//alert('Internet Explorer');
		auditwindow.attachEvent('onload', sendPost);
	} else {
		//alert('Chrome');
		auditwindow.addEventListener('load', sendPost, false);
	}

}

function runByPost2(){

	auditwindow = window.open("rc?command=page&page=ViewReportPage", '_blank', 'resizable=yes,scrollbars=yes,height=600,width=800');

	if(wichBrowser() == "Internet Explorer"){
		//alert('Internet Explorer');
		auditwindow.attachEvent('onload', sendPost2);
	} else {
		//alert('Chrome');
		auditwindow.addEventListener('load', sendPost2, false);
	}

}

//viewVersionnedReport('reportitemsdcid;reportitemkeyid1');
//viewVersionnedReportManyParams('reportitemsdcid;reportitemkeyid1;reportitemkeyid2;reportitemkeyid3');
function sendPost(){

	var sURL = 'rc?command=viewreport';
	var submitdata = auditwindow.document.getElementById("frmSubmit");

	auditwindow.clearForm("frmSubmit");
	addFieldCustom (submitdata, 'command', 'viewreport');
	var reportIds = getSelectedColumnValue( "reportid;reportversionid;displaytype" ).split("|");
	//alert('reportIds=' + reportIds);
	addFieldCustom (submitdata, 'reportid', reportIds[0]);
	addFieldCustom (submitdata, 'displaytype', reportIds[2]);
	submitdata.param2.value = top.opener.sapphire.connection.connectionId;
	submitdata.param3.value = top.opener.sapphire.connection.sysUserId;
	submitdata.param1.value = getKeyId1FromParentPage();
 	//alert(getKeyId1FromParentPage());
	submitdata.sdcid.value = top.opener.getSdcId();
	submitdata.mode.value = 'submitarg';
	submitdata.keyid1.value = getKeyId1FromParentPage();
	submitdata.action = sURL;
	submitdata.target = '_self';
	//alert(submitdata);
	submitdata.submit();

}

function sendPost2(){

	var selectedkeyid1 = '';
	if ( typeof(document.submitdata.action_sampleids) != 'undefined' ){
		selectedkeyid1=document.submitdata.action_sampleids.value;
	}

	if(selectedkeyid1==''){
    	selectedkeyid1 = decodeURIComponent(top.opener.sapphire.page.getKeyId1());
	}


	var sURL = 'rc?command=viewreport';
	var submitdata = auditwindow.document.getElementById("frmSubmit");

	auditwindow.clearForm("frmSubmit");
	addFieldCustom (submitdata, 'command', 'viewreport');
	var reportIds = getSelectedColumnValue( "reportid;reportversionid;displaytype" ).split("|");
	//alert('reportIds=' + reportIds);
	addFieldCustom (submitdata, 'reportid', reportIds[0]);
	addFieldCustom (submitdata, 'displaytype', reportIds[2]);
	submitdata.param2.value = top.opener.sapphire.connection.connectionId;
	submitdata.param3.value = top.opener.sapphire.connection.sysUserId;
	submitdata.param1.value = getKeyId1FromParentPage();
	//alert('samples='+samples);
	submitdata.sdcid.value = top.opener.getSdcId();
	submitdata.mode.value = 'submitarg';
	submitdata.keyid1.value = getKeyId1FromParentPage();
	submitdata.action = sURL;
	submitdata.target = '_self';
	//alert(submitdata);
	submitdata.submit();

}

function addFieldCustom(form, id, value){

	var input = auditwindow.document.createElement('input');
	input.type = 'hidden';
	input.name = id;
	input.value = value;
	input.id = id;
	form.appendChild(input);

}

//browser et version
function wichBrowser() {

	var detect = navigator.userAgent.toLowerCase();
	var OS,browser,version,total,thestring;

	if (checkIt('konqueror', detect))
	{
		browser = "Konqueror";
		OS = "Linux";
	}
	else if (checkIt('safari', detect)) browser = "Safari"
	else if (checkIt('omniweb', detect)) browser = "OmniWeb"
	else if (checkIt('opera', detect)) browser = "Opera"
	else if (checkIt('webtv', detect)) browser = "WebTV";
	else if (checkIt('icab', detect)) browser = "iCab"
	else if (checkIt('msie', detect)) browser = "Internet Explorer"
	else if (!checkIt('compatible', detect))
	{
		browser = "Netscape Navigator"
		version = detect.charAt(8);
	}
	else browser = "An unknown browser";

	if (!version) version = detect.charAt(place + thestring.length);

	if (!OS)
	{
		if (checkIt('linux', detect)) OS = "Linux";
		else if (checkIt('x11', detect)) OS = "Unix";
		else if (checkIt('mac', detect)) OS = "Mac"
		else if (checkIt('win', detect)) OS = "Windows"
		else OS = "an unknown operating system";
	}

	function checkIt(string, agent)
	{
		place = agent.indexOf(string) + 1;
		thestring = string;
		return place;
	}
	var curbrowser = sapphire.browser.name;
	if(curbrowser == "IE")
		browser = "Internet Explorer";

	return browser;
	//alert('OS: ' + OS + ' - browser: ' + browser + ', version: ' + version);

}


function checkOnlyOneItemSelectedOnParentPage(){
	var selectedkeyid1 = '';
	if ( typeof(document.submitdata.action_sampleids) != 'undefined' ){
		selectedkeyid1=document.submitdata.action_sampleids.value;
	}

	if(selectedkeyid1==''){
    	selectedkeyid1 = decodeURIComponent(top.opener.sapphire.page.getKeyId1());
	}

	var selectedkeyid1Tab=selectedkeyid1.split(';');

	if(selectedkeyid1Tab.length>1){
		sapphire.alert(sapphire.translate("Operation not permitted. Only one item are allowed for viewing a report"));
		return false;
	}
	return true;
}
