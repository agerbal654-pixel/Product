/*
@author rahmed
@version 2018/11/09
@description: This script is an adaptation of the OOB script : WEB-OPAL\pagetypes\list\scripts\dataentry.js
Access rules to access the dataset is describe on the following document 090717_FRS_Bamboo_Hydre_001_v69.0.docx section 3.1.1

The function getFilteredSamplesForDataEntry has been added in order to retrieve samples for which the user can access dataentry.

Element : Advancedtoolbar, Sample Custom List

*/


/**
 * 
 * @param f: dataEntryPage
 * @param g: target
 * @param e: queryid
 * @param a: storeSelection
 * @returns {Boolean}
 */
function dataentryWithRestriction(f, g, e, a) {
    if (!_pageLoaded) {
        return false
    }
    if (f == undefined) {
        f = "rc?command=page&page=DataEntry"
    }
    if (typeof(a) == "undefined") {
        a = false
    }
    var d = "";
    try {
		d0 = sapphire.page.list.getSelectedKeyIds();
        d = getFilteredSamplesForDataEntry();
		d = reorderingSamples(d0, d);
    } catch (c) {
        top.showMessage(top.exceptionCaughtMsg + " " + c.message);
        return
    }
    if (d0 == null || d0.length == 0) {
        top.showMessage(top.selectAtleastOneItemMsg);
    } else if (d == null || d.length == 0) {
		sapphire.ui.dialog.alert(top.sapphire.translate("No dataset found."));
    } else {
        try {
            var b = document.getElementById("frmSubmit");
            setKeyidValues(d, b.id);
            b.mode.value = "DataEntry";
            if (g == "") {
                g = "_blank"
            }
            b.target = g;
            if (e == "") {
                b.queryid.value = ""
            } else {
                b.queryid.value = e
            }
            b.filterkeyid1list.value = d;
            b.filtersdcid.value = getSdcId();
            b.action = f;
            if (typeof(__setReturnToListPage) != "undefined") {
                __setReturnToListPage(b, a)
            }
            sapphire.page.submit(b)
        } catch (c) {
            top.showMessage(top.fieldsMissingInFormMsg + "\n" + c.message)
        }
    }
}


var sFilteredSampleIds;

function getFilteredSamplesForDataEntry() {
	var sSelectedSampleIds = decodeURIComponent(sapphire.page.list.getSelectedKeyId1());
	var sCurrentUserId = sapphire.connection.sysUserId;
	sFilteredSampleIds = '';

	var sql = 'select s_sample.s_sampleid ';
	sql += 'from s_sample ';
	sql += 'left join s_request on s_sample.requestid = s_request.s_requestid ';
	sql += 'left join department on s_request.u_recipient_site = department.departmentid ';
	sql += 'left join departmentsysuser on department.departmentid = departmentsysuser.departmentid and departmentsysuser.sysuserid = \''+sCurrentUserId+'\' ';
	sql += 'where s_sample.s_sampleid in (\''+sSelectedSampleIds.replaceAll(";", "','")+'\') ';
	sql += 'and ';
	sql += '( ';
	sql += '  /* Condition 1: Sample linked to a request -> open dataset */ ';
	sql += '  (  s_sample.requestid is null ) ';
	sql += '  OR ';
	sql += '  ( /* if Condition 1 is not respected -> Condition 2: Receipt site is equal to requester site in request -> open dataset */ ';
	sql += '    s_sample.requestid is not null ';
	sql += '    and isnull(s_request.u_recipient_site, \'null\') = isnull(s_request.u_requester_site, \'null\')  ';
	sql += '  ) ';
	sql += '  OR  ';
	sql += '  ( /* if Condition 1 and Condition 2 are not respected -> Condition 3: Type of the recipien site is not equal to regional -> open dataset */ ';
	sql += '    s_sample.requestid is not null ';
	sql += '    and isnull(s_request.u_recipient_site, \'null\') != isnull(s_request.u_requester_site, \'null\') ';
	sql += '    and isnull(department.u_type, \'null\') != \'Regional\' ';
	sql += '  ) ';
	sql += '  OR';
	sql += '  ( /* if Condition 1 and Condition 2 and Condition 3 are not respected -> Condition 4: user does not have the recipient site has department -> open dataset */ ';
	sql += '	  s_sample.requestid is not null  ';
	sql += '	  and isnull(s_request.u_recipient_site, \'null\') != isnull(s_request.u_requester_site, \'null\') ';
	sql += '	  and isnull(department.u_type, \'null\') = \'Regional\' ';
	sql += '	  and isnull(department.departmentid, \'null\') = isnull(departmentsysuser.departmentid, \'null\') ';
	sql += '  ) ';
	sql += '  OR ';
	sql += '  ( /* if Condition 1 and Condition 2 and Condition 3 and Condition 4 are not respected -> Condition 5 : Sample is Reviewed or closed */ ';
	sql += '      s_sample.requestid is not null  ';
	sql += '      and isnull(s_request.u_recipient_site, \'null\') != isnull(s_request.u_requester_site, \'null\') ';
	sql += '      and isnull(department.u_type, \'null\') = \'Regional\' ';
	sql += '      and isnull(department.departmentid, \'null\')! = isnull(departmentsysuser.departmentid, \'null\') ';
	sql += '      and samplestatus in (\'Reviewed\',\'Closed\') ';
	sql += '  ) ';
	sql += ') ';

	sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.GetDatasetBySql', 'getFilteredSamplesForDataEntryOK', {'sql': sql}, true, true, 'getFilteredSamplesForDataEntryKO');
	return sFilteredSampleIds;
}


function getFilteredSamplesForDataEntryOK(dataset, errmsg){

	if(errmsg.length == 0){

		sFilteredSampleIds = '';

		if(dataset.length > 0){
			for(var i=0; i<dataset.length; i++){
				if(i>0){
					sFilteredSampleIds += ';';
				}
				sFilteredSampleIds += dataset[i].s_sampleid;
			}
		}

	}else{
		sapphire.ui.dialog.alert(top.sapphire.translate(errmsg));
	}
}

function getFilteredSamplesForDataEntryKO(){
	sapphire.ui.dialog.alert(top.sapphire.translate('An error occured when trying to open DataEntry Page'));
}

/**
d0: Selected samples from the list page
d: Filtered samples
This function will return the samples contains in d
by respecting the order of the samples in d0
Added for Jira
*/
function reorderingSamples(d0, d) {
	var arrayd0 = decodeURIComponent(d0).split(';');
	var arrayd = decodeURIComponent(d).split(';');

	var arraytemp = arrayd0.filter((value) => arrayd.includes(value))
	return arraytemp.join(';')
}