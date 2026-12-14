/*
 *  Copyright (c) 2000-2010 LabVantage Solutions, Inc.  All rights reserved.
 *
 *  No part of this work may be reproduced or distributed without the
 *  permission of LabVantage Solutions, Inc.
 *
 *  If you are not authorized by LabVantage to utilize this
 *  software and/or documentation, you must immediately discontinue any
 *  further use or viewing of this software and documentation.
 *  Violaters will be prosecuted to the fullest extent of the law by
 *  LabVantage Solutions, Inc.
 *
 *  Developed by LabVantage Solutions, Inc.
 *  1160 US Highway 22 East
 *  Bridgewater, NJ, 08807
 */

/**
 * Description: All the functions of this file are used for Run report dialog and cascading arguments.
 *
 * @author sayantans
 * @version $Author: dsoares $
 *          $Source: /extra/CVS/profserv/DanoneWorld/web/PSO/WEB-BAMBOO/scripts/reportParams.js,v $
 *          $Revision: 1.1.1.1 $
 *          $Date: 2021/07/30 07:15:00 $
 *          $State: Exp $
 *          $Id: reportParams.js,v 1.1.1.1 2021/07/30 07:15:00 dsoares Exp $
 */

function openPage() {
	var sel = list_iframe.getSelected();
	var arrSelection = sel.split('|');
	var reportid = arrSelection[0];
	var reportversionid = arrSelection[1];
    var url = encodeURI('rc?command=page&page=ReportExecuteOption&reportid=' + reportid + '&reportversionid=' + reportversionid);
    (reportid != undefined && reportid.length > 0) ? openWindow(url , 'reportoptions', 620, 620, getDefaultLookupWindowOptions() + ',scrollbars=no') : alert(top.selectAtleastOneItemMsg);

	//openWindow('rc?command=page&page=ReportExecuteOption', 'reportoptions', 370, 400, getDefaultLookupWindowOptions()+',scrollbars=no');
}

function lookupFolder() {

	var folderlocation = document.getElementById("txtexporttofile").value;

    if (folderlocation == null || folderlocation.length == 0) folderlocation = "C:/labvantagehome60/applications/sapphire"; //folderlocation = "c:\\";

	lookupfilesystem("txtexporttofile", "folder", folderlocation, "", "");

}

function cancel() {
	if ( window.opener != undefined ) {
		window.close();
	}
}

function submitDataToGenerateReport() {
		alert('hi there 1!');
        if (window.validate == null || validate()) {
			alert('hi there 2!');
            var bViewOnLocalWindow = document.getElementById("localwindow").checked;
            document.getElementById("viewonlocalwindow").value = bViewOnLocalWindow;

            var bPrintToPrinterChecked = document.getElementById("printtoprinter").checked;
            document.getElementById("printer_option").value = bPrintToPrinterChecked;

            var sPrinterName = document.getElementById("printerdropdown").value;
            document.getElementById("printer_name").value = (sPrinterName == undefined ? '' : sPrinterName);

            var bEmailToChecked = document.getElementById("emailto").checked;
            document.getElementById("email_to_address_option").value = bEmailToChecked;


            var sEmailAddress = document.getElementById("txtemailtoaddress").value ;
            document.getElementById("email_address").value = (sEmailAddress == undefined ? '' : sEmailAddress);

            var bToFileChecked = document.getElementById("exporttofile").checked;
            document.getElementById("export_to_file_option").value = bToFileChecked;

            var sToFilePath = document.getElementById("txtexporttofile").value;

            document.getElementById("file_path").value = (sToFilePath == undefined ? '' : sToFilePath);

            var arrFileType = document.getElementsByName("formatoption");

            var fileType = "";
            for (var x = 0; x < arrFileType.length; x++) {
                if (arrFileType[x].checked) {
                    fileType = arrFileType[x].value;
                }
            }

            document.getElementById("output_format").value = (fileType == undefined || fileType.length == 0 ? '' : fileType);

            var fileName = document.getElementById("filename").value;

            document.getElementById("filename_param").value = fileName;
            var params = document.getElementById("params").value;

            if (params.trim().length > 0) {


                var displaytype = document.submitarg.displaytype.value;
                document.getElementById("displaytype_param").value = displaytype;

                var page = document.submitarg.page.value;
                document.getElementById("page_param").value = page;

                var command = document.submitarg.command.value;

                document.getElementById("command_param").value = command;


                document.getElementById("parameters").value = params;

                var arrParams = params.split(';');
                for (var x = 0; x < arrParams.length; x++) {

                    var element = document.getElementById(arrParams[x]);
                    var param = "" ;
                    if (element.type == 'select-multiple') {

                        for (var i = 0; i < element.length; i++) {
                            if (element[i].selected) {
                                param += ";" + element[i].value;
                            }
                        }
                        if (param.length > 0) {
                            param = param.substr(1);
                        }
                    }
                    else {
                        param = document.getElementById(arrParams[x]).value;
                    }
                    param = param.replaceAll("\r\n", ";");
                    param = param.replaceAll("\n", ";");
                    document.getElementById(arrParams[x] + "_param").value = param
                    document.getElementById(arrParams[x] + "_dup_param").value = param
                }
            }
            var form = document.getElementById("submitoption");
            if (bViewOnLocalWindow) {
                form.target = "_self";
            }
            form.submit();
            if (!bViewOnLocalWindow) {
                sapphire.events.attachEvent(window, 'onunload', closeWindow);
            }
            else {
                top.showProcessingDiv();
            }
		}

}

function closeWindow() {
	window.close();
}

function emptyElements( param, jSonForDependency ) {
	var arrDependency = jSonForDependency[param];
	if ( arrDependency != undefined && arrDependency.length > 0 ) {
		for ( var index = 0; index < arrDependency.length; index++ ) {
			var x = document.getElementById(arrDependency[index]);
			var id = x.id;
			var iCount = 0;
			for ( var j = x.length; j > 0; j-- ) {
				iCount++;
				x.options[j] = null;

			}
            sapphire.events.fireEvent( x, "onchange" );
		}
	}
}

function validateFields() {

	if ( document.getElementById("printtoprinter").checked ) {
		var sPrinterName = document.getElementById("printerdropdown").value;
		if ( sPrinterName == undefined || sPrinterName.length == 0 ) {
			document.getElementById("printerdropdown").className = 'validationfail';
			sapphire.ui.dialog.alert(top.providePrinterName);
			return false;
		}
	}
	if ( document.getElementById("emailto").checked ) {
		var sEmailAddress = document.getElementById("txtemailtoaddress").value ;
		if ( sEmailAddress == undefined || sEmailAddress.length == 0 ) {
			document.getElementById("txtemailtoaddress").className = 'validationfail';
			sapphire.ui.dialog.alert(top.provideEmailAddress);
			return false;
		}
		else {
			if ( sEmailAddress.indexOf('.') == -1 || sEmailAddress.indexOf('@') == -1 ) {
				document.getElementById("txtemailtoaddress").className = 'validationfail';
				sapphire.ui.dialog.alert(top.provideValidEmailAddress);
				return false;
			}
		}
	}
	if ( document.getElementById("exporttofile").checked ) {
		var sToFilePath = document.getElementById("txtexporttofile").value;

		if ( sToFilePath == undefined || sToFilePath.length == 0 ) {
			document.getElementById("txtexporttofile").className = 'validationfail';
			sapphire.ui.dialog.alert(top.provideFolderLocation);
			return false;
		}
		else {
			var fileName = document.getElementById("filename").value;

			if ( fileName == undefined || fileName.length == 0 ) {
				document.getElementById("filename").className = 'validationfail';
				sapphire.ui.dialog.alert(top.provideFileName);
				return false;
			}
		}
	}
	return true;
}


function checkDependents(obj, jSonForDependency, jSonSql, jSonDependentUpon, params) {
    var val = null;
    var id = obj.id;
    var arrParams = null;
    if (typeof(params) != 'undefined' || params != "") {
        arrParams = params.split('|');
    }

    if (obj.type == 'select-one' || obj.type == 'select-multiple') {
        val = obj.options[obj.selectedIndex].text;
    } else {
        val = obj.value;
    }

    var aDependentid = jSonForDependency[id];
    var arrDependsUpon = jSonDependentUpon[id];
    emptyElements(id, jSonForDependency);
    var parameter = '';
    for (var x = 0; x < aDependentid.length; x++) {
        var param = aDependentid[x];
        var sSql = jSonSql[param];
        if (sSql.indexOf('[' + id + ']') > 0) {
            sSql = sSql.replaceAll('[' + id + ']', '\'' + val + '\'');

            if (arrParams != null && arrParams.length > 0) {
                for (var index = 0; index < arrParams.length; index++) {
                    var paramId = arrParams[index];

                    if (sSql.indexOf('[' + paramId + ']') > 0) {
                        var paramComp = document.getElementById(paramId);
                        var paramVal = null;
                        if (paramComp.type == 'select-one' || paramComp.type == 'select-multiple') {
                            paramVal = paramComp.options[paramComp.selectedIndex].text;
                        } else {
                            paramVal = paramComp.value;
                        }
                        if (paramVal != null || paramVal != "" || typeof(paramVal) != 'undefined') {
                            sSql = sSql.replaceAll('[' + paramId + ']', '\'' + paramVal + '\'');
                        }

                    }
                }

            }
        }
        parameter += ';' + param + ':' + sSql;
    }
    parameter = parameter.substring(1, parameter.length);
    var url = "rc?command=operation&operationclass=com.labvantage.opal.validation.misc.GetValuesForSelection&parameter=" + encodeURIComponent(parameter);
    sapphire.ajax.request(url, "handlePageResponse", '');

}

function handlePageResponse(type, data, evt, nodeid) {
    if (data.length > 0) {
        var arrValues = data.split('%3B');
        for (var x = 0; x < arrValues.length; x++) {
            var singleData = arrValues[x];
            var seperatedData = singleData.split(':');
            var componentId = seperatedData[0];
            var arrActValues = seperatedData[1].split(";");
            var dropdown = document.getElementById(componentId);
            var optionFirst = document.createElement("option");
            for ( var j = dropdown.length; j >= 0; j-- ) {
				dropdown.options[j] = null;
			}
            insertValueInDropdown(optionFirst, "");
            dropdown.options[dropdown.options.length] = optionFirst;
            for (var index = 0; index < arrActValues.length; index++) {
                var option = document.createElement("option");
                insertValueInDropdown(option, arrActValues[index]);
                dropdown.options[dropdown.options.length] = option;

            }
        }
    }

}

function openFileNameDialog() {
	var promptPage = "rc?command=page&page=FileNamePrompt";
	//to prevent the page getting picked from the ie cache
	var windowParams = window.showModalDialog(promptPage, "", "resizable:yes; dialogHeight:300px; dialogWidth:390px; scroll:no; status:no");
	if ( windowParams != null ) {
		var promptIdList = windowParams["promptidlist"];
		var arrPrompts = promptIdList.split(";")
		var sFileName = windowParams[arrPrompts[0]];
		document.getElementById("filename").value = sFileName;

	}
	else {
		alert('window null');
	}
}

function insertValueInDropdown( option, sVal ) {
	option.text = sVal;
	option.value = sVal;
}

function validateHiddenField( element ) {
	var param = "" ;
	if ( element.type == 'select-multiple' ) {
		for ( var i = 0; i < element.length; i++ ) {
			if ( element[i].selected ) {
				param += ";" + element[i].value;
			}
		}
		if ( param.length > 0 ) {
			param = param.substr(1);
		}
	} else if (element.type == 'select-one') {
        param = element.options[element.selectedIndex].text;
    } else {
        param = element.value;
    }
    return param;
}

function setTextAreaValue(textAreaObject) {
    var textAreaId = textAreaObject.id;
    var value = textAreaObject.value;
    if (value.length > 0) {
        var arrValues = value.replaceAll(";", "\n");
        textAreaObject.value = arrValues;
    }
}