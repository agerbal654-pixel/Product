/**
 * @author ptamisier
 * @version 26/10/2016
 * @description Check values
 * <BR>Web Page :
 */
function runReport(reportid, displaytype, sdcid, keyid1, displaytime, datewithouttime){
	url = 'rc?command=viewreport';
	keyid1=keyid1.replaceAll('%3B',';'); //Mantis 0021967 et 0021984

	var oProps = top.sapphire.util.propertyList.create();
	oProps.set("reportid", reportid);
	oProps.set("mode", 'submitarg');
	oProps.set("displaytype", displaytype);
	oProps.set("sdcid", sdcid);
	oProps.set("keyid1", keyid1);
	oProps.set("displaytime", displaytime);
	oProps.set("datewithouttime", datewithouttime);

	top.sapphire.page.navigate(url,'N','_blank',top.sapphire.util.propertyList.toForm(oProps));
	setPageLoadCompleted();
}

/**
Return False if u_cali_status equals to one of value statusexcluded
**/
function notSampleStatus(statusexcluded){
    var sExclude = statusexcluded.split(';');
    var sStatus = decodeURIComponent(sapphire.page.list.getSelectedValue('u_cali_status')).split(";");
    for(var i = 0; i < sStatus.length; i++) {
        for(var j = 0; j < sExclude.length; j++) {
            if (sStatus[i]==sExclude[j]){
                sapphire.alert(sapphire.translate('Invalid Status'));
                return false;
            }
        }
    }
    return true;
}

/**
Return False if u_cali_status is not equals to statuslist
**/
function onlyStatus(statuslist){
    var sOnly = statuslist.split(';');
    var sStatus = decodeURIComponent(sapphire.page.list.getSelectedValue('u_cali_status')).split(";");
    for(var i = 0; i < sStatus.length; i++) {
        for(var j = 0; j < sOnly.length; j++) {
            if (sStatus[i]!=sOnly[j]){
                sapphire.alert(sapphire.translate('Invalid Status'));
                return false;
            }
        }
    }
    return true;
}