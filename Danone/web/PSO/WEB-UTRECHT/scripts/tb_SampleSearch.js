/*
 @initial bhamidouche
 @author abounhar
 @version 2019/04/27
 @description All script use to open lookup or report use by cali. 
 */

var sSamplesCount = 0,
	studies = '',
	samples = '',
	sSampleIds = '',
	subjects = '';
var sites = '',
	visits = '',
	pi = '',
	sampleTypes = '',
	sampleStatus = '',
	additionalFiltre = '';
var reconciliationFlag = '',
	query = '',
	sSQLConditions = '',
	displaytime = '',
	datewithouttime = '',
	consenttype = '';
var laboratory = '',
	markfordisposal = '',
	sDisposalstartdt = '',
	sDisposalenddt = '',
	failValidation = false,
	statusCurrentCheck = '',
	startDateFilled = false,
	bTimeFlagSentToLab = false;
var iDisposalStartYear = 0,
	iDisposalStartMonth = 0,
	iDisposalStartDay = 0;
var iDisposalEndYear = 0,
	iDisposalEndMonth = 0,
	iDisposalEndDay = 0;
var disposalstartdt = '',
	disposalenddt = '';
var sTrackitemCount = 0,
	sTrackitemIds = '';
/*********************************
 ***         Init logic        ***
 *********************************/
/* This method will retrive all the fields from the maint
 * */
function initFieldVariables() {
	disposalstartdt = '';
	disposalenddt = '';

	//console.log('START => field initialization');
	studies = sapphire.page.maint.getSelectedColumnValue('sstudyid');
	samples = sapphire.page.maint.getSelectedColumnValue('notes');
	subjects = sapphire.page.maint.getSelectedColumnValue('u_subjectid');
	sites = sapphire.page.maint.getSelectedColumnValue('securitydepartment');
	visits = sapphire.page.maint.getSelectedColumnValue('u_visitid');
	pi = sapphire.page.maint.getSelectedColumnValue('qcsampletype');
	sampleTypes = sapphire.page.maint.getSelectedColumnValue('sampletypeid');
	/*sampleStatus*/
	getSQLSampleStatusList(); /*sampleStatus*/
	additionalFiltre = sapphire.page.maint.getSelectedColumnValue('deviations');
	reconciliationFlag = sapphire.page.maint.getSelectedColumnValue('u_preparation_status');
	displaytime = sapphire.page.maint.getSelectedColumnValue('yesnovalue');
	datewithouttime = sapphire.page.maint.getSelectedColumnValue('withoutvalue');
	consenttype = sapphire.page.maint.getSelectedColumnValue('u_consenttype1');
	laboratory = sapphire.page.maint.getSelectedColumnValue('u_laboratory');
	markfordisposal = sapphire.page.maint.getSelectedColumnValue('disposalstatus');

	sDisposalstartdt = sapphire.page.maint.getSelectedColumnValue('disposaltargetdt');
	sDisposalenddt = sapphire.page.maint.getSelectedColumnValue('cancelleddt');

	//ticket DANON09885-584
	var frame1 = top._nav_frame1.maint_iframe.document.getElementById('timeFlagSentToLab');
    	if(frame1 !=null){
    		bTimeFlagSentToLab = top._nav_frame1.maint_iframe.document.getElementById('timeFlagSentToLab').checked;
    	}

	startDateFilled = false;
	if (sDisposalstartdt != '') {
		sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.GetServerFormattedDate', 'getFormattedDateCallback', {
			'datetoformat': sDisposalstartdt
		}, true, true, 'errorcalback');
		disposalstartdt = iDisposalStartYear + "/" + iDisposalStartMonth + "/" + iDisposalStartDay;
	}
	if (sDisposalenddt != '') {
		sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.GetServerFormattedDate', 'getFormattedDateCallback', {
			'datetoformat': sDisposalenddt
		}, true, true, 'errorcalback');
		disposalenddt = iDisposalEndYear + "/" + iDisposalEndMonth + "/" + iDisposalEndDay;
	}

	var logData = [{
		column: "sstudyid",
		value: studies
	}, {
		column: "notes as samples",
		value: samples
	}, {
		column: "u_subjectid",
		value: subjects
	}, {
		column: "securitydepartment",
		value: sites
	}, {
		column: "u_visitid",
		value: visits
	}, {
		column: "qcsampletype",
		value: pi
	}, {
		column: "sampletypeid",
		value: sampleTypes
	}, {
		column: "u_cali_status",
		value: sampleStatus
	}, {
		column: "deviations as page filtre",
		value: additionalFiltre
	}, {
		column: "u_preparation_status",
		value: reconciliationFlag
	}, {
		column: "yesnovalue",
		value: displaytime
	}, {
		column: "withoutvalue",
		value: datewithouttime
	}, {
		column: "u_consenttype1",
		value: consenttype
	}, {
		column: "u_laboratory",
		value: laboratory
	}, {
		column: "disposalstatus",
		value: markfordisposal
	}, {
		column: "disposaltargetdt as disposalstartdt",
		value: disposalstartdt
	}, {
		column: "cancelleddt as disposalenddt",
		value: disposalenddt
	},
	{
	    column: "Time Flag for Sent to Lab",
        value: bTimeFlagSentToLab
	}, ];
	console.table(logData);
	//console.log('END => field initialization');
}
/* Will check all the fields from the maint page
 * and progressively concatenate the right SQL clause*/
function buildsql(forsample) {

	//console.log('START => build SQL query ');
	atleastOneParamBefore = false;

	var conditions = '';
	var sSQL = "";

	if (forsample) {
		sSQL = "SELECT s_sampleid  ";
		sSQL += "FROM s_sample WHERE ";
	} else {
		sSQL = "SELECT trackitemid  ";
		sSQL += " FROM s_sample ";
		sSQL += " join trackitem on trackitem.linksdcid = 'Sample' and trackitem.linkkeyid1 = s_sample.s_sampleid  ";
		sSQL += " WHERE ";

	}


	if (studies != '') {
		sSQL += "SSTUDYID IN ('" + studies.replace(/;/g, "','") + "') ";
		conditions += "SSTUDYID IN ('" + studies.replace(/;/g, "','") + "') ";
		atleastOneParamBefore = true;
	} else {
		sSQL += "SSTUDYID IS NOT NULL ";
		conditions += "SSTUDYID IS NOT NULL ";
	}
	if (samples != '') {
		sSQL += " AND S_SAMPLEID IN ('" + samples.replace(/;/g, "','") + "') ";
		conditions += " AND S_SAMPLEID IN ('" + samples.replace(/;/g, "','") + "') ";
		atleastOneParamBefore = true;
	}
	if (subjects != '') {
		sSQL += " AND U_SUBJECTID IN ('" + subjects.replace(/;/g, "','") + "')  ";
		conditions += " AND U_SUBJECTID IN ('" + subjects.replace(/;/g, "','") + "')  ";
		atleastOneParamBefore = true;
	}
	if (visits != '') {
		sSQL += " AND U_VISITID IN ('" + visits.replace(/;/g, "','") + "') ";
		conditions += " AND U_VISITID IN ('" + visits.replace(/;/g, "','") + "') ";
		atleastOneParamBefore = true;
	}
	if (sampleTypes != '') {
		sSQL += " AND SAMPLETYPEID IN ('" + sampleTypes.replace(/;/g, "','") + "') ";
		conditions += " AND SAMPLETYPEID IN ('" + sampleTypes.replace(/;/g, "','") + "') ";
		atleastOneParamBefore = true;
	}
	if (sampleStatus != '') {
		sSQL += " AND U_CALI_STATUS IN ('" + sampleStatus.replace(/;/g, "','") + "') ";
		conditions += " AND U_CALI_STATUS IN ('" + sampleStatus.replace(/;/g, "','") + "') ";
		atleastOneParamBefore = true;
	} else {
		sSQL += " AND U_CALI_STATUS IS NOT NULL ";
		conditions += " AND U_CALI_STATUS IS NOT NULL ";
	}

	if (sites != '' && pi != '') {
		sSQL += " AND U_STUDYSITEID IN (SELECT ss.s_studysiteid  FROM department D JOIN S_STUDYSITE ss ON d.departmentid = ss.departmentid WHERE D.departmentid IN ('" + sites.replace(/;/g, "','") + "') AND D.U_CONTACT IN ('" + pi.replace(/;/g, "','") + "')) ";
		conditions += " AND U_STUDYSITEID IN (SELECT ss.s_studysiteid  FROM department D JOIN S_STUDYSITE ss ON d.departmentid = ss.departmentid WHERE D.departmentid IN ('" + sites.replace(/;/g, "','") + "') AND D.U_CONTACT IN ('" + pi.replace(/;/g, "','") + "')) ";
		atleastOneParamBefore = true;
	} else {
		if (sites != '') {
			sSQL += " AND U_STUDYSITEID IN (SELECT ss.s_studysiteid  FROM department D JOIN S_STUDYSITE ss ON d.departmentid = ss.departmentid WHERE D.departmentid IN ('" + sites.replace(/;/g, "','") + "')) ";
			conditions += " AND U_STUDYSITEID IN (SELECT ss.s_studysiteid  FROM department D JOIN S_STUDYSITE ss ON d.departmentid = ss.departmentid WHERE D.departmentid IN ('" + sites.replace(/;/g, "','") + "')) ";
			atleastOneParamBefore = true;
		}
		if (pi != '') {
			sSQL += " AND U_STUDYSITEID IN (SELECT ss.s_studysiteid  FROM department D JOIN S_STUDYSITE ss ON d.departmentid = ss.departmentid WHERE D.U_CONTACT IN ('" + pi.replace(/;/g, "','") + "')) ";
			conditions += " AND U_STUDYSITEID IN (SELECT ss.s_studysiteid  FROM department D JOIN S_STUDYSITE ss ON d.departmentid = ss.departmentid WHERE D.U_CONTACT IN ('" + pi.replace(/;/g, "','") + "')) ";
			atleastOneParamBefore = true;
		}
	}
	if (reconciliationFlag == 'Y') {
		sSQL += " AND U_PREPARATION_STATUS = 'SentToReconciliation' ";
		conditions += " AND U_PREPARATION_STATUS = 'SentToReconciliation' ";
		atleastOneParamBefore = true;
	}

	if (consenttype != '') {
		sSQL += " AND (u_consenttype1 in ('" + consenttype.replace(/;/g, "','") + "') or u_consenttype2 in ('" + consenttype.replace(/;/g, "','") + "') or u_consenttype3 in ('" + consenttype.replace(/;/g, "','") + "') )";
		conditions += " AND (u_consenttype1 in ('" + consenttype.replace(/;/g, "','") + "') or u_consenttype2 in ('" + consenttype.replace(/;/g, "','") + "') or u_consenttype3 in ('" + consenttype.replace(/;/g, "','") + "') )";
		atleastOneParamBefore = true;
	}
	if (laboratory != '') {
		sSQL += " AND u_laboratory = '" + laboratory + "' ";
		conditions += " AND u_laboratory = '" + laboratory + "' ";
		atleastOneParamBefore = true;
	}
	if (sDisposalstartdt != '') {
		sSQL += " AND TO_DATE(TO_CHAR(u_expirationdt, 'YYYY-MM-DD'), 'YYYY-MM-DD') >= TO_DATE('" + iDisposalStartYear + "-" + iDisposalStartMonth + "-" + iDisposalStartDay + "', 'YYYY-MM-DD') ";
		conditions += " AND TO_DATE(TO_CHAR(u_expirationdt, 'YYYY-MM-DD'), 'YYYY-MM-DD') >= TO_DATE('" + iDisposalStartYear + "-" + iDisposalStartMonth + "-" + iDisposalStartDay + "', 'YYYY-MM-DD') ";
		atleastOneParamBefore = true;
	}
	if (sDisposalenddt != '') {
		sSQL += " AND TO_DATE(TO_CHAR(u_expirationdt, 'YYYY-MM-DD'), 'YYYY-MM-DD') <= TO_DATE('" + iDisposalEndYear + "-" + iDisposalEndMonth + "-" + iDisposalEndDay + "', 'YYYY-MM-DD') ";
		conditions += " AND TO_DATE(TO_CHAR(u_expirationdt, 'YYYY-MM-DD'), 'YYYY-MM-DD') <= TO_DATE('" + iDisposalEndYear + "-" + iDisposalEndMonth + "-" + iDisposalEndDay + "', 'YYYY-MM-DD') ";
		atleastOneParamBefore = true;
	}
	if (markfordisposal != '' && markfordisposal == 'Y') {
		sSQL += " AND disposalstatus = 'Marked for Disposal' ";
		conditions += " AND disposalstatus = 'Marked for Disposal' ";
		atleastOneParamBefore = true;
	}
	if (bTimeFlagSentToLab){
		sSQL += "AND s_sample.u_cali_status='Sent to lab' ";

		conditions += "AND s_sample.u_cali_status='Sent to lab' ";

		atleastOneParamBefore = true;

	    sSQL += "AND s_sample.u_shipmentdt < dateadd(MONTH, 1, getdate()-3) ";
	    sSQL += "AND s_sample.s_sampleid=s_sample.s_sampleid ";

	    conditions += "AND s_sample.u_shipmentdt < dateadd(MONTH, 1, getdate()-3) ";
	    conditions += "AND s_sample.s_sampleid=s_sample.s_sampleid ";
	}
	if (additionalFiltre != '') {
		sSQL += " AND (" + additionalFiltre + ") ";
		conditions += " AND (" + additionalFiltre + ") ";
	}

	if (!atleastOneParamBefore) {
		//console.log('END => build SQL query  atleastOneParamBefore');
		sapphire.page.toggleLoading(false);
		sapphire.alert(sapphire.translate("Please enter at least one criteria."));
		return false;
	} else {
		query = sSQL + " ORDER BY 1 ";
		sSQLConditions = conditions;
	}


	//console.log("QUERY : "+query);
	//console.log("CONDITIONS ONLY : "+conditions);
	//console.log('END => build SQL query ');
}
/* will enable the loading circle on the page
 * global variable filling from the page input
 * creating sql query with the updated global fields*/
function initRequirements(forsample) {
	//console.log('START => init all requirements');
	sapphire.page.toggleLoading(true);
	initFieldVariables();
	buildsql(forsample);
	getSampleData(forsample);
	//console.log('END => init all requirements');
}

/***************************************
 *** functions for specific buttons ****
 **************************************/
/* function for edit button */
function editReturnedSamples(returnToPage) {
	//console.log('START => editReturnedSamples() ');
	// enbaling the loading circle on the page
	// global variable filling from the page input
	// creating sql query with the updated global fields

	initRequirements(true);

	// checking if the query global variable is updated by the buildsql()
	// if it's not updated that means none of the field in the maint was
	// updated, if so an alert is shown and the script is stopped.

	if (query == null) {
		sapphire.page.toggleLoading(false);
		sapphire.alert(sapphire.translate("Please enter at least one criteria."));
		return false;
	}

	// checking if the query returned at least one sample
	// and less than 1000, if more than 1000 samples is returned
	// an alert is shown to the user and stopping the script
	// if no sample is retuned the script prompt the user to select
	// other criteria

	if (sSamplesCount > 0 && sSamplesCount <= 1000) {

		// creating a property list containing all the properties
		// to be passed to the page SampleMaint(R5) then navigating
		// to the SampleMaint

		var url = 'rc?command=page';
		var oProps = top.sapphire.util.propertyList.create();
		oProps.set("page", 'SampleCALIMaint');
		oProps.set("mode", 'Edit');
		oProps.set("sdcid", 'Sample');
		oProps.set("keyid1", sSampleIds);
		if (returnToPage != '') {
			oProps.set("returntolistpage", returnToPage + "&mode=Add&returntolistpage=SampleCALIReceptList");
		}
		top.sapphire.page.navigate(url, 'N', '_self', top.sapphire.util.propertyList.toForm(oProps));
	} else if (sSamplesCount == 0) {
		sapphire.alert(sapphire.translate("Creteria returns no samples."));
	} else {
		sapphire.page.toggleLoading(false);
		sapphire.alert(sapphire.translate("Too many samples for page edit."));
		return false;
	}
	sapphire.page.toggleLoading(false);
	//console.log('END => editReturnedSamples() ');
}
/* function for view details */
function displayDetails() {
	//console.log('START => displayDetails() ');
	initRequirements(true);

	// if sample exceed 1000 unit the report will be generated
	// if it's not the case the page will be shown using the samples

	if (sSamplesCount > 1000) {
		// creating a propety list that will be used for calling
		// the generation of the report CALISampleListing

		var toReport = 'rc?command=viewreport';
		var plReport = top.sapphire.util.propertyList.create();
		plReport.set("reportid", 'CALISampleListing');
		plReport.set("mode", 'submitarg');
		plReport.set("displaytype", 'xls');
		plReport.set("studies", studies);
		plReport.set("samples", samples);
		plReport.set("subjects", subjects);
		plReport.set("sites", sites);
		plReport.set("visits", visits);
		plReport.set("pi", pi);
		plReport.set("sampletypes", sampleTypes);
		plReport.set("samplestatus", sampleStatus);

		sapphire.ui.dialog.alert("Cannot display more than 1000 samples. Excel export initiated");
		top.sapphire.page.navigate(toReport, 'N', '_blank', top.sapphire.util.propertyList.toForm(plReport));
		setPageLoadCompleted();
	} else if (sSamplesCount < 1000 && sSamplesCount != 0) {
		// creating a property list that will be used for
		// calling the list page if samples are less than 1000

		var toLookup = 'rc?command=page';
		var plListPage = top.sapphire.util.propertyList.create();
		plListPage.set("page", "SampleCALILookup");
		plListPage.set("keyid1", sSampleIds);

		top.sapphire.page.navigate(toLookup, 'N', '_blank', top.sapphire.util.propertyList.toForm(plListPage));
	} else if (sSamplesCount == 0) {
		sapphire.page.toggleLoading(false);
		sapphire.alert(sapphire.translate("Creteria returns no samples."));
		return false;
	}
	/* hide the loading indicator */
	sapphire.page.toggleLoading(false);
	//console.log('END => displayDetails() ');
}
/* function for print small label */
function printLabelById(sLabelId, displaytype) {
	//console.log('START => printLabelById('+sLabelId+') ');
	initRequirements(true);

	if (sSamplesCount != 0) {
	    if(sLabelId=='CALILABReport'){
	        if(!checkNotSentToLab()){
	            sapphire.page.toggleLoading(false);
	            return false;
	        }
	    }
		var FormId = 'submitdata';
		var Form = document.forms[FormId];
		if (typeof(Form.action_sampleids) == 'undefined') {
			addField(Form, 'hidden', 'action_sampleids', sSampleIds, 'action_sampleids');
		} else {
			document.submitdata.action_sampleids.value = sSampleIds;
		}
		if (displaytype == null) {
			displaytype = 'xls';
		}
		var url = 'rc?command=viewreport';
		var oProps = top.sapphire.util.propertyList.create();

		oProps.set("reportid", sLabelId);
		oProps.set("mode", 'submitarg');
		oProps.set("displaytype", displaytype);
		oProps.set("sdcid", 'Sample');
		oProps.set("keyid1", samples);
		oProps.set("studies", studies);
		oProps.set("subjects", subjects);
		oProps.set("sites", sites);
		oProps.set("visits", visits);
		oProps.set("pi", pi);
		oProps.set("sampletypes", sampleTypes);
		oProps.set("samplestatus", sampleStatus);
		oProps.set("additionalfiltre", additionalFiltre);
		oProps.set("consenttype", consenttype);
		oProps.set("disposalstartdate", disposalstartdt);
		oProps.set("disposalenddate", disposalenddt);
		oProps.set("markedfordisposal", markfordisposal);
		oProps.set("reconciled", reconciliationFlag);
		oProps.set("laboratory", laboratory);
		oProps.set("displaytime", displaytime);
		oProps.set("datewithouttime", datewithouttime);

		top.sapphire.page.navigate(url, 'N', '_blank', top.sapphire.util.propertyList.toForm(oProps));
		sapphire.page.toggleLoading(false);
		setPageLoadCompleted();
		return true;
	} else {
		//console.log('END => Creteria returns no samples on printLabelById('+sLabelId+') ');
		sapphire.page.toggleLoading(false);
		sapphire.alert(sapphire.translate("Creteria returns no samples."));
		return false;
	}
	//console.log('END => printLabelById('+sLabelId+') ');
}



/*********************************************************
 *** Common functions for usage on multiple scenarios ****
 ********************************************************/
/* getSamplesListByComa() method will update the global variable
 * of sSampleIds by the list of samples returned by the query */
function getSampleData(forsample) {
	//console.log('START => getSampleData ');
	if (forsample && query.length > 0) {
		//console.log('START => getSampleData(true) ');
		sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.GetDatasetBySql', 'getSampleDataCallBack', {
			'sql': query
		}, true, true, 'errorcalback');
		//console.log('END => getSampleData(true) ');
	} else if (query.length > 0) {
		//console.log('START => getSampleData(false) ');
		sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.GetDatasetBySql', 'getTrackitemDataCallBack', {
			'sql': query
		}, true, true, 'errorcalback');
		//console.log('END => getTrackitemData(false) ');
	}
	//console.log('END => getSampleData ');
}
/* setSampleIdsAsActionField() method will set the content of
 * the global variable of sSampleIds to a hidden field
 * on the submitdata form to be used in action property */
function setSampleIdsAsActionField(id) {
	//console.log('START => setSampleIdsAsActionField() ');

	initRequirements(true);
	if (sSamplesCount > 0) {
		switch (id) {
			case "Clear Location":
			case "Reconciliation to do":
			case "Unmark Sent for reconciliation":
				checkSampleCaliStatus('Received');
				break;
			case "Directly Sent to External Lab":
			case "Not Collected":
				checkSampleCaliStatus('Expected');
				break;
			case "Reconciliation done":
				checkSampleCaliAndPrepStatus('Received', 'SentToReconciliation');
				break;
			case "Send to Lab":
				checkSampleHaveNoTrackItemsAndNoLab();
				break;
			case "Remove Marked for Disposal":
			case "Dispose Now":
				checkSampleDisposalStatus('Marked for Disposal');
				break;
			case "Back to Initial":
				checkSampleCaliStatus('Sent to lab');
				break;
			case "Delete":
			case "Remove Laboratory":
			    checkNotSentToLab();
                break;
			case "Laboratory Destination":
			    checkNotSentToLab();
                break;
			case "Used Sample":
				checkSampleCaliStatus('Sent to lab');
				break;
			case "Cancel Sample":
				checkCancelStatus();
				break;
			case "Expected":
			case "Mark for Disposal":
				break;
			default:
				//console.log('Please pass the right paramater to the function.')
				sapphire.page.toggleLoading(false);
				return false;
		}
		if (failValidation) {
			sapphire.page.toggleLoading(false);
			return false;
		}

		var FormId = 'submitdata';
		var Form = document.forms[FormId];
		if (typeof(Form.action_sampleids) == 'undefined') {
			addField(Form, 'hidden', 'action_sampleids', sSampleIds, 'action_sampleids');
		} else {
			document.submitdata.action_sampleids.value = sSampleIds;
		}
		sapphire.page.toggleLoading(false);
		return true;
	} else if (sSamplesCount == 0) {
		sapphire.page.toggleLoading(false);
		sapphire.alert(sapphire.translate("Creteria returns no samples."));
		return false;
	}

	sapphire.page.toggleLoading(false);
	return true;
	//console.log('END => setSampleIdsAsActionField() ');
}

/* getSQLSampleStatusList() method will set the content of
 * the global variable of sampleStatus from a JSON containing
 * all the value of the status check boxs */
function getSQLSampleStatusList() {
	//console.log('START => getSQLSampleStatusList() ');
	var sampleStatusList = '';
	var statusOfSample = {
		"Initial": sapphire.page.maint.getFieldValue('u_cali_status_init'),
		"Expected": sapphire.page.maint.getFieldValue('u_cali_status_expected'),
		"Received": sapphire.page.maint.getFieldValue('u_cali_status_received'),
		"Returned": sapphire.page.maint.getFieldValue('u_cali_status_returned'),
		"Released": sapphire.page.maint.getFieldValue('u_cali_status_released'),
		"Sent to lab": sapphire.page.maint.getFieldValue('u_cali_status_stl'),
		"Used": sapphire.page.maint.getFieldValue('u_cali_status_used'),
		"Cancelled": sapphire.page.maint.getFieldValue('u_cali_status_cancelled'),
		"Disposed": sapphire.page.maint.getFieldValue('u_cali_status_disposed'),
		"Not Collected": sapphire.page.maint.getFieldValue('u_cali_status_notcol'),
		"Directly to lab": sapphire.page.maint.getFieldValue('u_cali_status_dtl')
	};

	Object.keys(statusOfSample).forEach(function(key) {
		if (statusOfSample[key] == 'Y') {
			sampleStatusList += key + ";";
		}
	});
	sampleStatus = sampleStatusList.substring(0, sampleStatusList.length - 1);
	//console.log('END => getSQLSampleStatusList() ');
}
/* showSampleCount() method will alert the content of
 * the global variable of sampleCount */
function showSampleCount() {
	/* will enbale the loading circle on the page
	 * global variable filling from the page input
	 * creating sql query with the updated global fields
	 * */
	//console.log('START => showSampleCount() ');
	initRequirements(true);

	if (query == null) {
		sapphire.page.toggleLoading(false);
		sapphire.alert(sapphire.translate("Please enter at least one criteria."));
		return false;
	}

	if (sSamplesCount > 0) {
		sapphire.ui.dialog.alert(sSamplesCount + ' samples found.');
	} else {
		sapphire.alert(sapphire.translate("Creteria returns no samples."));
		sapphire.page.toggleLoading(false);
		return false;
	}
	sapphire.page.toggleLoading(false);
	//console.log('END => showSampleCount() ');
}


/********************************************
 ***             Callbacks               ****
 ********************************************/
/* error callback to show the error message returned by
 * the ajax call */
function errorcalback(msg) {
	//console.log('START => errorcalback() ');
	sapphire.alert(sapphire.translate(msg.toString()));
	sapphire.page.toggleLoading(false);
	//console.log('END => errorcalback() ');
}
/* callback to set the value of the global variable sampleCount
 * by the size of the dataset returned from executing the
 * the global variable query */
function getSampleDataCallBack(dataset, errmsg) {
	//console.log('START => getSampleDataCallBack() ');
	var allsamples = '';
	sSamplesCount = dataset.length;
	if (dataset.length == 0) {
		return false;
	}
	if (errmsg.length == 0) {

		/* looping over the returned dataset */
		for (var i = 0; i < dataset.length; i++) {
			allsamples += dataset[i].s_sampleid + ';';
		}

		/* trim the last coma submit by the last iteration of the loop */
		sSampleIds = allsamples.substring(0, allsamples.length - 1);
		return true;
	} else {
		sapphire.ui.dialog.alert('Error : ' + errmsg);
	}
	//console.log('END => getSampleDataCallBack() ');
}

/* callback to set the value of the global variable sampleCount
 * by the size of the dataset returned from executing the
 * the global variable query */
function getTrackitemDataCallBack(dataset, errmsg) {
	//console.log('START => getTrackitemDataCallBack() ');
	var alltrackitems = '';
	sTrackitemCount = dataset.length;
	if (dataset.length == 0) {
		return false;
	}
	if (errmsg.length == 0) {

		/* looping over the returned dataset */
		for (var i = 0; i < dataset.length; i++) {
			alltrackitems += dataset[i].trackitemid + ';';
		}

		/* trim the last coma submit by the last iteration of the loop */
		sTrackitemIds = alltrackitems.substring(0, alltrackitems.length - 1);
		return true;
	} else {
		sapphire.ui.dialog.alert('Error : ' + errmsg);
	}
	//console.log('END => getTrackitemDataCallBack() ');
}

function checkSampleStatusCallBack(dataset, errmsg) {
	if (errmsg.length == 0) {
		if (dataset.length > 1) {
			failValidation = true;
			return false;
		} else {
			if (dataset[0].status == statusCurrentCheck) {
				failValidation = false;
				return true;
			} else {
				failValidation = true;
				return false;
			}
		}
	}
}

function checkCountEqualToZero(dataset, errmsg) {

	if (errmsg.length == 0) {
		//console.log('dataset lenght:'+dataset.lenght);
			if (dataset.length == 1) {
				if (dataset[0].nbr == 0) {
					failValidation = false;
					return true;
				} else {
					failValidation = true;
					return false;
				}
			}
		}
	}

	function getFormattedDateCallback(year, month, day) {
		if (startDateFilled) {
			iDisposalEndDay = day;
			iDisposalEndMonth = month;
			iDisposalEndYear = year;
		} else {
			iDisposalStartDay = day;
			iDisposalStartMonth = month;
			iDisposalStartYear = year;
			startDateFilled = true;
		}
	}

	/********************************************
	 ***             Validation              ****
	 ********************************************/
	/* Validation methode to check the user
	 * confirmation for actions
	 * */
	function yesNo(msg) {
		return confirm(sapphire.translate(msg));
	}

	function checkSampleCaliAndPrepStatus(caliStatus, prepStatus) {
		statusCurrentCheck = caliStatus;
		var tmpQuery = "SELECT DISTINCT U_CALI_STATUS status FROM S_SAMPLE WHERE " + sSQLConditions;
		//console.log(tmpQuery);
		sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.GetDatasetBySql', 'checkSampleStatusCallBack', {
			'sql': tmpQuery
		}, true, true, 'errorcalback');

		if (failValidation) {
			sapphire.alert(sapphire.translate("Only " + caliStatus + " Samples can be selected for this action."));
			return false;
		} else {
			statusCurrentCheck = prepStatus;
			tmpQuery = "SELECT DISTINCT u_preparation_status status FROM S_SAMPLE WHERE " + sSQLConditions;
			sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.GetDatasetBySql', 'checkSampleStatusCallBack', {
				'sql': tmpQuery
			}, true, true, 'errorcalback');

			if (failValidation) {
				if (prepStatus == 'SentToReconciliation') {
					sapphire.alert(sapphire.translate("Only Received Samples marked Sent for Reconciliation can be marked Released"));
				}
				return false;
			} else {
				return true;
			}
		}
	}
	/* Validation methode to check the status of sample
	 * using the field u_preparation_status
	 * */
	function checkPrepStatus(PREPstatusToChek) {

		statusCurrentCheck = caliStatus;
		var tmpQuery = "SELECT DISTINCT u_preparation_status status FROM S_SAMPLE WHERE " + sSQLConditions;
		sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.GetDatasetBySql', 'checkSampleStatusCallBack', {
			'sql': tmpQuery
		}, true, true, 'errorcalback');

		if (failValidation) {
			if (PREPstatusToChek == 'SentToReconciliation') {
				sapphire.alert(sapphire.translate("Only Received Samples marked Sent for Reconciliation can be marked Released"));
			}
			return false;
		} else {
			return true;
		}
	}
	/* Validation methode to check the status of sample
	 * using the field u_cali_status
	 * */
	function checkSampleCaliStatus(CALIstatusToCheck) {

		statusCurrentCheck = CALIstatusToCheck;
		var tmpQuery = "SELECT DISTINCT U_CALI_STATUS status FROM S_SAMPLE WHERE " + sSQLConditions;
		//console.log(tmpQuery);
		sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.GetDatasetBySql', 'checkSampleStatusCallBack', {
			'sql': tmpQuery
		}, true, true, 'errorcalback');

		if (failValidation) {
			sapphire.alert(sapphire.translate("Only " + CALIstatusToCheck + " Samples can be selected for this action."));
			return false;
		} else {
			return true;
		}
	}
	/* Validation methode to check if samples
	 * have a laboratory
	/* Validation methode to check if samples
	 * have trackitems
	 * */
	function checkSampleHaveNoTrackItemsAndNoLab() {

		var tmpQuery = "SELECT count(*) nbr FROM S_SAMPLE WHERE " + sSQLConditions + " and u_laboratory is null AND u_cali_status != 'Released' ";
		//console.log(tmpQuery);
		sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.GetDatasetBySql', 'checkCountEqualToZero', {
			'sql': tmpQuery
		}, true, true, 'errorcalback');

		if (failValidation) {
			sapphire.alert(sapphire.translate("Only Samples Released without laboratory can be marked as Sent to lab status"));
			return false;
		} else {
			tmpQuery = "SELECT count(*) nbr FROM TRACKITEM WHERE LINKSDCID = 'Sample' AND LINKKEYID1 in (select s_sampleid from s_sample where '" + sSQLConditions + "') ";
			sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.GetDatasetBySql', 'checkCountEqualToZero', {
				'sql': tmpQuery
			}, true, true, 'errorcalback');

			if (failValidation) {
				sapphire.alert(sapphire.translate("Only Samples with no trackitems can be marked as Sent to lab status"));
				return false;
			} else {
				return true;
			}
		}
	}

	/* Validation methode to check the disposalstatus of sample
	 * using the field disposalstatus
	 * */
	function checkSampleDisposalStatus(DisposalStatusToCheck) {

		statusCurrentCheck = DisposalStatusToCheck;
		var tmpQuery = "SELECT DISTINCT DISPOSALSTATUS status FROM S_SAMPLE WHERE " + sSQLConditions;
		//console.log(tmpQuery);
		sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.GetDatasetBySql', 'checkSampleStatusCallBack', {
			'sql': tmpQuery
		}, true, true, 'errorcalback');

		if (failValidation) {
			sapphire.alert(sapphire.translate("Only " + DisposalStatusToCheck + " Samples can be selected for this action."));
			return false;
		} else {
			return true;
		}
	}

	/* setTrackitemIdsAsActionField() method will set the content of
	 * the global variable of sTrackitemIds to a hidden field
	 * on the submitdata form to be used in action property */
	function setTrackitemIdsAsActionField() {
		//console.log('START => setTrackitemIdsAsActionField() ');

		initRequirements(false);
		if (sTrackitemCount > 0) {
            checkNotSentToLab();
			var FormId = 'submitdata';
			var Form = document.forms[FormId];
			if (typeof(Form.action_ti) == 'undefined') {
				addField(Form, 'hidden', 'action_ti', sTrackitemIds, 'action_ti');
			} else {
				document.submitdata.action_ti.value = sTrackitemIds;
			}
			sapphire.page.toggleLoading(false);
			return true;
		} else if (sTrackitemCount == 0) {
			sapphire.page.toggleLoading(false);
			sapphire.alert(sapphire.translate("Creteria returns no trackitems."));
			return false;
		}

		sapphire.page.toggleLoading(false);
		//console.log('END => setTrackitemIdsAsActionField() ');
	}

	function checkCancelStatus() {
		if (checkSampleCaliStatusCust('Initial') || checkSampleCaliStatusCust('Expected')) {
			return true;
		} else {
			sapphire.ui.dialog.alert("Initial and Expected Samples only can be cancelled.");
			return false;
		}
	}
    function checkNotSentToLab() {
    		if (checkSampleCaliStatusCust('Released') || checkSampleCaliStatusCust('Return')) {
    			return true;
    		} else {
    			sapphire.ui.dialog.alert("Only for Samples Released or Returned");
    			return false;
    		}
    	}
	function checkSampleCaliStatusCust(CALIstatusToCheck) {
		//console.log("checkSampleCaliStatus START...");
		statusCurrentCheck = CALIstatusToCheck;
		var tmpQuery = "SELECT DISTINCT U_CALI_STATUS status FROM S_SAMPLE WHERE " + sSQLConditions;
		//console.log("tmpQuery :"+tmpQuery);
		sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.GetDatasetBySql', 'checkSampleStatusCallBack', {
			'sql': tmpQuery
		}, true, true, 'errorcalback');

		if (failValidation) {
			//console.log("checkSampleCaliStatus END");
			return false;
		} else {
			//console.log("checkSampleCaliStatus END");
			return true;
		}
	}