/*
 * Copyright (c) 2014 Software Point Oy. All rights reserved.
 *
 * This software is the proprietary information of Software Point Oy.
 * Use is subject to licence terms.
 */

/**
 * JavaScript file for SPC API.
 *
 * $Author: amaire $
 * $Revision: 1.2 $
 * $Date: 2022/03/02 07:27:38 $
 *
 * User: het
 * Date: 28.11.2013
 */

/*global $, sapphire, top, setKeyidValues, dynamicmaint, insertNewItem_linkedsdi, contextJS, paramitemJS, openWindow */

//noinspection JSLint
/**
 * @namespace Holds all SPC functionality
 * @property {string} defaultErrorCallback - Default error callback function to use if none specified
 */
var SPC = SPC || {};
SPC.CANNOT_SETUP_IN_VIEW_MODE = 'Changes not allowed while in view mode.';
SPC.CANNOT_SETUP_WITH_VERSIONSTATUS = 'Changes not allowed for this version status';
SPC.stackedDialogNumber = undefined;
SPC.dashBoardDialogNumber = undefined;

SPC.reasonFormId = "SPCEsigReasonForm";
SPC.reasonFormParent = document.body;

/**
 * Process a calculation method function.
 *
 * @param {string} calcMethodId - Calculation method ID
 * @param {string} calcMethodFuncId - Calculation method function ID
 * @param {object} calcMethodFuncProps - Calculation method function properties
 * @param {string} callback - Callback function to call after processing is done
 * @param {string} [errorCallback] - Optional error callback function to call if processing fails
 */
SPC.processCalculationMethodFunction = function (calcMethodId, calcMethodFuncId, calcMethodFuncProps, callback, errorCallback) {

    "use strict";

    var processCalculationMethodFunctionProps;

    if (errorCallback === undefined || errorCallback === null || errorCallback === "") {
        errorCallback = SPC.defaultErrorCallback;
    }

    processCalculationMethodFunctionProps = {};
    processCalculationMethodFunctionProps.calcmethodid = calcMethodId;
    processCalculationMethodFunctionProps.calcmethodfunctionid = calcMethodFuncId;
    processCalculationMethodFunctionProps.calcmethodfunctionpropsjson = JSON.toString(calcMethodFuncProps);

    sapphire.ajax.callClass("com.softwarepoint.spc.ajax.ProcessCalculationMethodFunction", callback, processCalculationMethodFunctionProps, true, false, errorCallback);

};

// TODO-het JSdoc
SPC.getCalculationMethodId = function (controlCardParamItemId, callback, errorCallback) {

    "use strict";

    var getCalculationMethodIdProps;

    if (controlCardParamItemId === undefined || controlCardParamItemId === null || controlCardParamItemId === "") {
        throw new Error("Invalid control card param ID: " + controlCardParamItemId);
    }
    if (errorCallback === undefined || errorCallback === null || errorCallback === "") {
        errorCallback = SPC.defaultErrorCallback;
    }

    getCalculationMethodIdProps = {};
    getCalculationMethodIdProps.controlcardparamitem = controlCardParamItemId;

    sapphire.ajax.callClass("com.softwarepoint.spc.ajax.GetCalculationMethodId", callback, getCalculationMethodIdProps, true, false, errorCallback);
};

// TODO-het JSdoc
SPC.setupControlCardParamItem = function (controlCardParamItemId, calcMethodFunctionId, calcMethodFuncProps, callback) {

    "use strict";

    var getCalculationMethodIdProps;

    getCalculationMethodIdProps = {};
    getCalculationMethodIdProps.controlcardparamitemid = controlCardParamItemId;

    // These props are just passed to next callback
    getCalculationMethodIdProps.functionid = calcMethodFunctionId;
    getCalculationMethodIdProps.calcmethodfuncprops = JSON.stringify(calcMethodFuncProps);
    getCalculationMethodIdProps.nextcallback = callback;

    sapphire.ajax.callClass("com.softwarepoint.spc.ajax.GetCalculationMethodId", "SPC.setupControlCardParamItemCb", getCalculationMethodIdProps, true, false);

};

// TODO-het JSdoc
SPC.setupControlCardParamItemCb = function (calcMethodId, calcMethodFunctionId, outputProps) {

    "use strict";

    var processCalculationMethodFunctionProps;

    processCalculationMethodFunctionProps = {};
    processCalculationMethodFunctionProps.calcmethodid = calcMethodId;
    processCalculationMethodFunctionProps.calcmethodfunctionid = calcMethodFunctionId;
    processCalculationMethodFunctionProps.calcmethodfunctionpropsjson = outputProps.calcmethodfuncprops;

    sapphire.ajax.callClass("com.softwarepoint.spc.ajax.ProcessCalculationMethodFunction", outputProps.nextcallback, processCalculationMethodFunctionProps, true, false);
};

// TODO-het JSdoc Sample;MR2-01287;(null);(null);Sulphur;1;1;1;Sulphur;Standard;1%3BSample;MR2-01288;(null);(null);Sulphur;1;1;1;Sulphur;Standard;1
SPC.setupMovingRangeFromSelected = function (calcMethodId, selectedItemKeys) {

    "use strict";

    var sdcId,
        keyId1s,
        keyId2s,
        keyId3s,
        paramListIds,
        paramListVersionIds,
        variantIds,
        dataSets,
        paramIds,
        paramTypes,
        replicateIds,
        itemKeyArr,
        getControlCardIdProps;

    if (calcMethodId === undefined || calcMethodId === null || calcMethodId === "") {
        throw new Error("Invalid calculation method ID: " + calcMethodId);
    }
    if (selectedItemKeys === undefined || selectedItemKeys === null || selectedItemKeys === "") {
        throw new Error("Selected item keys is missing");
    }

    sdcId = "";
    keyId1s = "";
    keyId2s = "";
    keyId3s = "";
    paramListIds = "";
    paramListVersionIds = "";
    variantIds = "";
    dataSets = "";
    paramIds = "";
    paramTypes = "";
    replicateIds = "";
    itemKeyArr = selectedItemKeys.split("%3B");

    // Construct lists of keys based on item key array
    $.each(itemKeyArr, function (index, value) {
        var keyArr;

        keyArr = value.split(";");

        sdcId = keyArr[0]; // Only single SDC ID
        keyId1s += ";" + keyArr[1];
        keyId2s += ";" + keyArr[2];
        keyId3s += ";" + keyArr[3];
        paramListIds += ";" + keyArr[4];
        paramListVersionIds += ";" + keyArr[5];
        variantIds += ";" + keyArr[6];
        dataSets += ";" + keyArr[7];
        paramIds += ";" + keyArr[8];
        paramTypes += ";" + keyArr[9];
        replicateIds += ";" + keyArr[10];
    });

    getControlCardIdProps = {};
    getControlCardIdProps.calcmethodid = calcMethodId;
    getControlCardIdProps.sdcid = sdcId;
    getControlCardIdProps.keyid1 = keyId1s.substring(1);
    getControlCardIdProps.keyid2 = keyId2s.substring(1);
    getControlCardIdProps.keyid3 = keyId3s.substring(1);
    getControlCardIdProps.paramlistid = paramListIds.substring(1);
    getControlCardIdProps.paramlistversionid = paramListVersionIds.substring(1);
    getControlCardIdProps.variantid = variantIds.substring(1);
    getControlCardIdProps.dataset = dataSets.substring(1);
    getControlCardIdProps.paramid = paramIds.substring(1);
    getControlCardIdProps.paramtype = paramTypes.substring(1);
    getControlCardIdProps.replicateid = replicateIds.substring(1);

    sapphire.ajax.callClass("com.softwarepoint.spc.ajax.GetControlCardId", "SPC.setupMovingRangeFromSelectedCb", getControlCardIdProps, true, false);
};

// TODO-het Jsdoc
SPC.setupMovingRangeFromSelectedCb = function (controlCardIds, sdiDataItemIds) {

    "use strict";

    var controlCardIdArr,
        sdiDataItemIdArr,
        controlCardDataItemMap;

    if (controlCardIds === null || controlCardIds === "") {
        sapphire.alert("No control cards found on selected items.");
    }

    controlCardIds = decodeURIComponent(controlCardIds);
    sdiDataItemIds = decodeURIComponent(sdiDataItemIds);

    controlCardIdArr = controlCardIds.split(";");
    sdiDataItemIdArr = sdiDataItemIds.split(";");

    // Construct distinct map of control cards and their respective sdi data items
    controlCardDataItemMap = {};
    $.each(controlCardIdArr, function (index, controlCardId) {
        var sdiDataItemIdList;

        sdiDataItemIdList = controlCardDataItemMap[controlCardId]; // Get existing list of sdi data item IDs
        if (sdiDataItemIdList === undefined) {
            sdiDataItemIdList = [];
            controlCardDataItemMap[controlCardId] = sdiDataItemIdList;
        }

        sdiDataItemIdList.push(sdiDataItemIdArr[index]); // Add the sdi data item ID to the list of IDs
    });

    $.each(controlCardDataItemMap, function (i, v) {
        sapphire.ui.dialog.alert(v);
    });


};

SPC.checkAllowCCParamItemChanges = function () {
    var setupAllowed;

    setupAllowed = true;
    if (dynamicmaint.getPageMode() === 'view') {
        setupAllowed = false;
        sapphire.ui.dialog.alert(SPC.CANNOT_SETUP_IN_VIEW_MODE);
    }
    else if ((dm.getFormValue('controlcardid_autoversionflag') === 'M' && (dm.getFormValue('versionstatus') !== "P"
        || dm.getFormValue('pendingsdiapproval') === "P")) || (dm.getFormValue('controlcardid_autoversionflag') !== 'M'
        && dm.getFormValue('versionstatus') !== 'C')) {
        setupAllowed = false;
        sapphire.ui.dialog.alert(SPC.CANNOT_SETUP_WITH_VERSIONSTATUS);
    }
    return setupAllowed;
};


// TODO-het JSdoc
SPC.setupMovingRangePreviousN = function (controlCardParamItemId) {

    "use strict";

    var dialog,
        promptText;
    if (SPC.checkAllowCCParamItemChanges()) {

        if (controlCardParamItemId === undefined || controlCardParamItemId === null || controlCardParamItemId === "") {
            throw new Error("Invalid control card param item ID: " + controlCardParamItemId);
        }
        promptText = sapphire.translate("Number of previous results");

        dialog = sapphire.ui.dialog.prompt(promptText, promptText, "", "SPC.setupMovingRangePreviousNCb", true);
        dialog.controlcardparamitemid = controlCardParamItemId;
    }
};

// TODO-het JSdoc
SPC.setupMovingRangePreviousNCb = function (dialog, promptValue) {

    "use strict";

    var controlCardParamItemId,
        controlLimitFactor;

    if (promptValue === "") {
        sapphire.ui.dialog.alert(sapphire.translate("Number of previous results is empty"));
        return;
    }

    if (promptValue % 1 !== 0) {
        sapphire.ui.dialog.alert(sapphire.translate("Invalid number") + ": " + promptValue);
        return;
    }

    controlLimitFactor = SPC.getFieldValue('pr0_cl_multiplier');

    controlCardParamItemId = dialog.controlcardparamitemid;

    SPC.setupControlCardParamItem(controlCardParamItemId, "MovingRangeSetupFromPreviousN", {controlcardparamitemid: controlCardParamItemId, datapointcount: promptValue, controllimitfactor: controlLimitFactor}, "SPC.setupMovingRangePreviousNCb2");
};

/**
 * Private callback function of setting up a moving range control card from previous N data points.
 *
 * @param {string} outputPropsJson - Ajax output properties as JSON
 * @param {string} outputPropsJson.mean - Mean value of the moving range calculation
 * @param {string} outputPropsJson.ucl - Upper control limit of the moving range calculation
 * @param {string} outputPropsJson.uclfactor - Upper control limit factor of the moving range calculation
 */
SPC.setupMovingRangePreviousNCb2 = function (outputPropsJson) {

    "use strict";

    var formatValuesProps,
        outputProps;

    //todo-het values should be formatted when retrieved from server side, not by ajax

    outputProps = JSON.parse(outputPropsJson);
    formatValuesProps = {};
    formatValuesProps.value = outputProps.mean + ";" + outputProps.ucl + ";" + outputProps.uclfactor;

    sapphire.ajax.callClass("com.softwarepoint.spc.ajax.FormatValues", "SPC.setupMovingRangePreviousNCb3", formatValuesProps, true, false);
};

// TODO-het JSDoc
SPC.setupMovingRangePreviousNCb3 = function (formattedValue) {

    "use strict";

    var mean,
        ucl,
        uclFactor;

    mean = formattedValue.split(";")[0];
    ucl = formattedValue.split(";")[1];
    uclFactor = formattedValue.split(";")[2];

    /*
       NOTE:
       As MovingRange has only one limit (Control limit)
       we save the control limit in the SPC data structure in the Alarm limit, thus
       here we talk about the control limit, but it is saved in the UAL_VALUE attribute
     */

    sapphire.events.fireEvent($("#pr0_ual_value").val(ucl).get(0), "onchange");
    sapphire.events.fireEvent($("#pr0_target_value").val(mean).get(0), "onchange");
};

/**
 *  Open a setup data entry page for control card calculation method. Filters out SDIs which are not included in a
 *  control card with given calculation method ID. Intended to be used from advanced toolbar of list or maintenance
 *  page.
 *
 * @param {string} calcMethodId - Calculation method ID
 * @param {string} pageId - Setup page to open after filtering is done
 * @param {string} sdcId - SDC ID of the SDIs (only single value)
 * @param {string} keyId1 - Semicolon separated list of key ID1s
 * @param {string} [keyId2] - Semicolon separated list of key ID2s
 * @param {string} [keyId3] - Semicolon separated list of key ID3s
 */
SPC.openSetupDataEntry = function (calcMethodId, pageId, sdcId, keyId1, keyId2, keyId3) {

    "use strict";

    // Sanity checks
    if (calcMethodId === undefined || calcMethodId === null || calcMethodId === "") {
        throw new Error("Calculation method ID is undefined, null or empty: " + calcMethodId);
    }
    if (pageId === undefined || pageId === null || pageId === "") {
        throw new Error("Page ID is undefined, null or empty: " + pageId);
    }
    if (sdcId === undefined || sdcId === null || sdcId === "") {
        throw new Error("SDC ID is undefined, null or empty: " + sdcId);
    }
    if (keyId1 === undefined || keyId1 === null || keyId1 === "") {
        throw new Error("Key ID1 is undefined, null or empty: " + keyId1);
    }

    // Default values
    if (keyId2 === undefined || keyId2 === null) {
        keyId2 = "";
    }
    if (keyId3 === undefined || keyId3 === null) {
        keyId3 = "";
    }

    sapphire.ajax.callClass("com.softwarepoint.spc.ajax.FilterByCalculationMethodId", "SPC.openSetupDataEntryCb", {sdcid: sdcId, keyid1: keyId1, keyid2: keyId2, keyid3: keyId3, calcmethodid: calcMethodId, pageid: pageId}, true, false);
};

/**
 *  Private callback function for openSetup. Opens a data entry with filtered sample IDs.
 *
 * @param {string} sdcId - SDC ID of the SDIs
 * @param {string} keyId1 - Semicolon separated list of sample IDs to open
 * @param {string} keyId2 - Not used
 * @param {string} keyId3 - Not used
 * @param {object} inputProps - Input properties of the parent ajax call
 * @param {string} inputProps.pageid - Data entry page ID
 * @param {string} inputProps.calcmethodid - Calculation method ID

 */
SPC.openSetupDataEntryCb = function (sdcId, keyId1, keyId2, keyId3, inputProps) {

    "use strict";

    /**
     * Type definitions for submitData
     *
     * @typedef {object}
     * @property {object} filterkeyid1list
     * @property {object} filtersdcid
     */

    var submitData;

    if (keyId1 === "") {
        sapphire.alert("Select at least one valid SDI. Selected SDIs must be linked to control card with calculation method: " + inputProps.calcmethodid);
    }

    // Open data entry
    submitData = document.getElementById("frmSubmit");

    setKeyidValues(keyId1, submitData.id);

    submitData.mode.value = "DataEntry";
    submitData.target = "_self";
    submitData.queryid.value = "";
    submitData.filterkeyid1list.value = keyId1;
    submitData.filtersdcid.value = sdcId;
    submitData.action = inputProps.pageid;

    submitData.submit();
};

/**
 * Function to set up a chart. It is run in multiple steps:
 * - define calculation method and setup function
 * - ask for previous points
 * - ask for number of decimals
 * - get setup parameters and put them onto form (do not save).
 */
SPC.setupXChart = function () {
    "use strict";

    var controlCardParamItemId,
        getCalculationMethodIdProps;
    if (SPC.checkAllowCCParamItemChanges()) {

        controlCardParamItemId = dynamicmaint.getKeyid1();

        if (controlCardParamItemId === undefined || controlCardParamItemId === null || controlCardParamItemId === "") {
            throw new Error("Invalid control card param ID: " + controlCardParamItemId);
        }

        getCalculationMethodIdProps = {};
        getCalculationMethodIdProps.controlcardparamitemid = controlCardParamItemId;
        getCalculationMethodIdProps.functionid = "setup";

        sapphire.ajax.callClass("com.softwarepoint.spc.ajax.GetCalculationMethodId", "SPC.setupXChart2", getCalculationMethodIdProps);
    }
};

SPC.setupXChart2 = function (calcmethodid, calcmethodfunctionid) {

    "use strict";

    var title,
        dialog;

    if (calcmethodid === "" || calcmethodfunctionid === "") {
        sapphire.alert(sapphire.translate("Invalid calculation method or function"));
        return;
    }

    title = sapphire.translate("Number of previous results");
    dialog = sapphire.ui.dialog.prompt(title, title, "20", "SPC.setupXChart3", true);
    dialog.calcmethodid = calcmethodid;
    dialog.calcmethodfunctionid = calcmethodfunctionid;
};

SPC.setupXChart3 = function (dialog, promptValue) {

    "use strict";

    var title,
        calcmethodid,
        calcmethodfunctionid;

    if (promptValue % 1 !== 0) {
        sapphire.alert(sapphire.translate("Invalid number") + ": " + promptValue);
        return;
    }

    calcmethodid = dialog.calcmethodid;
    calcmethodfunctionid = dialog.calcmethodfunctionid;

    title = sapphire.translate("Number of decimals");
    dialog = sapphire.ui.dialog.prompt(title, title, "2", "SPC.setupXChart4", true);
    dialog.datapointcount = promptValue;
    dialog.calcmethodid = calcmethodid;
    dialog.calcmethodfunctionid = calcmethodfunctionid;
};

SPC.getFieldValue = function (fieldId) {
    var field,
        value;

    field = document.getElementById(fieldId);
    value = "";
    if (field) {
        value = field.value;
    }
    return value;
};

SPC.setupXChart4 = function (dialog, promptValue) {

    "use strict";

    var ajaxProps,
        functionProps;

    functionProps = {};
    functionProps.controlcardparamitemid = dynamicmaint.getKeyid1();
    functionProps.controlcardparamitemversionid = dynamicmaint.getKeyid2();
    functionProps.autoversionflag = dm.getFormValue("templateflag");
    functionProps.alarmlimitfactor = SPC.getFieldValue('pr0_al_multiplier');
    functionProps.controllimitfactor = SPC.getFieldValue('pr0_cl_multiplier');
    functionProps.notificationlimitfactor = SPC.getFieldValue('pr0_nl_multiplier');
    functionProps.datapointcount = dialog.datapointcount;
    functionProps.scale = promptValue;

    if (promptValue % 1 !== 0) {
        sapphire.alert(sapphire.translate("Invalid number") + ": " + promptValue);
        return;
    }

    ajaxProps = { };
    ajaxProps.calcmethodid = dialog.calcmethodid;
    ajaxProps.calcmethodfunctionid = dialog.calcmethodfunctionid;
    ajaxProps.calcmethodfunctionpropsjson = JSON.stringify(functionProps);

    sapphire.ajax.callClass("com.softwarepoint.spc.ajax.ProcessCalculationMethodFunction", "SPC.setupXChartCb", ajaxProps, true, false);
};

SPC.enterLimit = function (limitId, newValue, clearWithEmptyValue) {

    "use strict";

    var cbElement,
        element,
        oldValue;

    if (clearWithEmptyValue === undefined) {
        clearWithEmptyValue = true;
    }

    if ((newValue === "" && clearWithEmptyValue) || newValue.length > 0)   {
        cbElement = document.getElementById("pr0_" + limitId + "_checkbox");
        if (cbElement && !cbElement.checked) {
            newValue = "";
        }

        element = document.getElementById("pr0_" + limitId + "_value");
        if (element) {
            oldValue = element.value;
            if (oldValue !== newValue) {
                element.value = newValue;
                sapphire.events.fireEvent(element, "onchange");
            }
        }
    }
};

SPC.setupXChartCb = function (outputPropsJson) {

    "use strict";

    var outputProps,
        element,
        clearWithEmptyNewValues,
        addMeanStd;

    outputProps = JSON.parse(outputPropsJson);

    element = document.getElementById("pr0_mean");
    if (element) {
        element.value = outputProps.mean;
        sapphire.events.fireEvent(element, "onchange");
    }

    element = document.getElementById("pr0_stdev");
    if (element) {
        element.value = outputProps.stdev;
        sapphire.events.fireEvent(element, "onchange");
    }

    clearWithEmptyNewValues = true;
    addMeanStd = false;

    if (outputProps.clearlimitswithemptyvalues === "N") {
        clearWithEmptyNewValues = false;
    }

    if (outputProps.addmeanstd === "Y") {
        addMeanStd = true;
    }


    SPC.enterLimit("ual", outputProps.ual, clearWithEmptyNewValues);
    SPC.enterLimit("ucl", outputProps.ucl, clearWithEmptyNewValues);
    SPC.enterLimit("unl", outputProps.unl, clearWithEmptyNewValues);
    SPC.enterLimit("target", outputProps.target, clearWithEmptyNewValues);
    SPC.enterLimit("lnl", outputProps.lnl, clearWithEmptyNewValues);
    SPC.enterLimit("lcl", outputProps.lcl, clearWithEmptyNewValues);
    SPC.enterLimit("lal", outputProps.lal, clearWithEmptyNewValues);
    if (addMeanStd) {
        if (outputProps.mean.length > 0) {
            dm.setFormValue("mean", outputProps.mean, "attribute");
        }
        if (outputProps.stdev.length > 0) {
            dm.setFormValue("stdev", outputProps.stdev, "attribute");
        }
    }

    if (outputProps.msg !== undefined && outputProps.msg !== "") {
        sapphire.alert(outputProps.msg);
    }
};

/**
 * Function to set up a chart with given X and S. It is run in multiple steps:
 * - define calculation method and setup function
 * - ask for number of decimals
 * - get setup parameters and put them onto form (do not save).
 */
SPC.setupXRChartByXAndS = function () {
    "use strict";

    var controlCardParamItemId,
        getCalculationMethodIdProps;
    if (SPC.checkAllowCCParamItemChanges()) {
        controlCardParamItemId = dynamicmaint.getKeyid1();

        if (controlCardParamItemId === undefined || controlCardParamItemId === null || controlCardParamItemId === "") {
            throw new Error("Invalid control card param ID: " + controlCardParamItemId);
        }

        getCalculationMethodIdProps = {};
        getCalculationMethodIdProps.controlcardparamitemid = controlCardParamItemId;
        getCalculationMethodIdProps.functionid = "setupUsingXAndS";

        sapphire.ajax.callClass("com.softwarepoint.spc.ajax.GetCalculationMethodId", "SPC.setupXRChartByXAndS2", getCalculationMethodIdProps);
    }
};


SPC.setupXRChartByXAndS2 = function (calcmethodid, calcmethodfunctionid) {

    "use strict";

    var title,
        dialog;

    if (calcmethodid === "" || calcmethodfunctionid === "") {
        sapphire.alert(sapphire.translate("Invalid calculation method or function"));
        return;
    }

    title = sapphire.translate("Number of decimals");
    dialog = sapphire.ui.dialog.prompt(title, title, "2", "SPC.setupXRChartByXAndS3", true);
    dialog.calcmethodid = calcmethodid;
    dialog.calcmethodfunctionid = calcmethodfunctionid;
};

SPC.setupXRChartByXAndS3 = function (dialog, promptValue) {

    "use strict";

    var mean,
        stDev,
        ajaxProps,
        functionProps;

    mean = document.getElementById('pr0_mean').value;
    stDev = document.getElementById('pr0_stdev').value;

    if (mean === "" || stDev === "") {
        sapphire.alert(sapphire.translate("Mean and Standard deviation must be provided."));
        return;
    }

    functionProps = {};
    functionProps.controlcardparamitemid = dynamicmaint.getKeyid1();

    functionProps.mean = mean;
    functionProps.stdev = stDev;
    functionProps.alMultiplier = document.getElementById('pr0_al_multiplier').value;
    functionProps.clMultiplier = document.getElementById('pr0_cl_multiplier').value;
    functionProps.nlMultiplier = document.getElementById('pr0_nl_multiplier').value;
    functionProps.scale = promptValue;

    if (promptValue % 1 !== 0) {
        sapphire.alert(sapphire.translate("Invalid number") + ": " + promptValue);
        return;
    }

    ajaxProps = { };
    ajaxProps.calcmethodid = dialog.calcmethodid;
    ajaxProps.calcmethodfunctionid = dialog.calcmethodfunctionid;
    ajaxProps.calcmethodfunctionpropsjson = JSON.stringify(functionProps);

    sapphire.ajax.callClass("com.softwarepoint.spc.ajax.ProcessCalculationMethodFunction", "SPC.setupXChartCb", ajaxProps, true, false);
};




/**
 * Function to set up a chart with given X and S. It is run in multiple steps:
 * - define calculation method and setup function
 * - ask for number of decimals
 * - get setup parameters and put them onto form (do not save).
 */
SPC.setupXRChartBySpecLimits = function () {
    "use strict";

    var controlCardParamItemId,
        getCalculationMethodIdProps,
        isSpecActive;
    if (SPC.checkAllowCCParamItemChanges()) {
        controlCardParamItemId = dynamicmaint.getKeyid1();

        if (controlCardParamItemId === undefined || controlCardParamItemId === null || controlCardParamItemId === "") {
            throw new Error("Invalid control card param ID: " + controlCardParamItemId);
        }

        isSpecActive = document.getElementById("pr0_use_spec_limits_as_control_limits").checked;

        if (!isSpecActive) {
            sapphire.ui.dialog.alert("Use Specification Limits as Control limits is not active!");
            return;
        }

        getCalculationMethodIdProps = {};
        getCalculationMethodIdProps.controlcardparamitemid = controlCardParamItemId;
        getCalculationMethodIdProps.functionid = "setupUsingSpecValues";
        getCalculationMethodIdProps.scale = document.getElementById("pr0_limit_nof_decimals").value;



        sapphire.ajax.callClass("com.softwarepoint.spc.ajax.GetCalculationMethodId", "SPC.setupXRChartBySpecLimits2", getCalculationMethodIdProps);
    }
};

SPC.setupXRChartBySpecLimits2 = function (calcmethodid, calcmethodfunctionid, props) {

    "use strict";

    var lsl,
        usl,
        ajaxProps,
        functionProps,
        nofDecimals;

    usl = document.getElementById('pr0_usl_value').value;
    lsl = document.getElementById('pr0_lsl_value').value;

    if (lsl === "" && usl === "") {
        sapphire.alert(sapphire.translate("Upper or Lower Specification Limit must be given"));
        return;
    }

    nofDecimals = props.scale;

    functionProps = {};
    functionProps.controlcardparamitemid = dynamicmaint.getKeyid1();

    functionProps.lsl = lsl;
    functionProps.usl = usl;
    functionProps.alMultiplier = document.getElementById('pr0_al_multiplier').value;
    functionProps.clMultiplier = document.getElementById('pr0_cl_multiplier').value;
    functionProps.nlMultiplier = document.getElementById('pr0_nl_multiplier').value;
    functionProps.scale = nofDecimals;
    functionProps.clearlimitswithemptyvalues = "N";

    if (nofDecimals % 1 !== 0) {
        sapphire.alert(sapphire.translate("Invalid number of decimals") + ": " + nofDecimals);
        return;
    }

    ajaxProps = { };
    ajaxProps.calcmethodid = calcmethodid;
    ajaxProps.calcmethodfunctionid = calcmethodfunctionid;
    ajaxProps.calcmethodfunctionpropsjson = JSON.stringify(functionProps);

    ajaxProps.addmeanstd = "Y";

    sapphire.ajax.callClass("com.softwarepoint.spc.ajax.ProcessCalculationMethodFunction", "SPC.setupXChartCb", ajaxProps, true, false);
};


/**
 * Function to retrieve the specification limits
 */
SPC.setupSpecLimits = function () {
    "use strict";

    var controlCardParamItemId,
        controlCardParamItemVersionId,
        specId,
        specVersionId,
        getSpecLimitProps;
    if (SPC.checkAllowCCParamItemChanges()) {
        if (typeof dynamicmaint !== "undefined" && dynamicmaint.getChangesMade()) {

            sapphire.alert("You have unsaved changes. Please save first.");

        }
        else {
            controlCardParamItemId = dynamicmaint.getKeyid1();
            controlCardParamItemVersionId = dynamicmaint.getKeyid2();
            specId = dm.getFormValue("specid");
            specVersionId = dm.getFormValue("specversionid");

            if (specId.length === 0 || specVersionId.length === 0) {
                sapphire.ui.dialog.alert("No Spec given!")
            }
            else {

                if (controlCardParamItemId === undefined || controlCardParamItemId === null || controlCardParamItemId === "") {
                    throw new Error("Invalid control card param ID: " + controlCardParamItemId);
                }

                getSpecLimitProps = {};
                getSpecLimitProps.controlcardparamitemid = controlCardParamItemId;
                getSpecLimitProps.controlcardparamitemversionid = controlCardParamItemVersionId;
                getSpecLimitProps.specid = specId;
                getSpecLimitProps.specversionid = specVersionId;


                sapphire.ajax.callClass("com.softwarepoint.spc.ajax.GetSpecLimitValues", "SPC.setupSpecLimitsCB", getSpecLimitProps);

            }
        }
    }
};

SPC.setupSpecLimitsCB = function (msg, usl, lsl) {

    "use strict";

    var outputProps,
        element;

    SPC.enterLimit("usl", usl);
    SPC.enterLimit("lsl", lsl);

    if (msg !== undefined && msg !== "") {
        sapphire.alert(msg);
    }
};

SPC.enterSetupMode = function () {
    // If manual versioning, use the keyid2, otherwise open the page in ‘current’ mode.
    var keyid2 = dm.getFormValue('controlcardid_autoversionflag') === 'M' ? dm.getKeyid2() : 'C';
    sapphire.page.navigate('rc?command=page&page=SPC_CCParamItemSetup&keyid1=' + dm.getKeyid1() + '&keyid2=' + keyid2);
};

/**
 * Helper method to make assigning callbacks to dialogs easier. Example usage:
 * var dialog = sapphire.ui.dialog.prompt(title, prompt, defaultValue, "SPC.dialogCallbackHelper", true);
 *
 * dialog.spccallback = function (returnValue) {
 *     //‘this’ refers to the dialog object
 * }
 *
 * @param dialog
 * @param returnValue
 */
SPC.dialogCallbackHelper = function (dialog, returnValue) {
    if ('spccallback' in dialog) {
        dialog.spccallback.call(dialog, returnValue);
    }
};

/**
 * Method to run a calculation method function to load training data.
 * The method checks if training data already exists and if it does, asks the user to confirm the reload.
 * The user is prompted for the number of data points which is then passed to the calculation method function.
 *
 * @param calculationMethodId
 * @param calculationMethodFunctionId
 */
SPC.getTrainingData = function (calculationMethodId, calculationMethodFunctionId) {

    "use strict";

    var dialogTitle,
        confirmResultReload,
        promptDataPointCount,
        validateDataPointCount,
        confirmWrongNumberOfPoints,
        callAjax;

    dialogTitle = "Load Latest Results";

    confirmResultReload = function () {
        var dialog = sapphire.ui.dialog.confirm(
            dialogTitle,
            "Existing training data will be replaced. Do you want to continue?",
            "SPC.dialogCallbackHelper",
            true
        );
        dialog.spccallback = function (value) {
            if (value === true) {
                promptDataPointCount();
            }
        };
    };

    promptDataPointCount = function (defaultDataPointCount, error) {
        var title,
            label,
            dialog;
        if (typeof defaultDataPointCount === "undefined") {
            defaultDataPointCount = "20";
        }
        title = sapphire.translate(dialogTitle);
        label = sapphire.translate("Number of data points (15&ndash;50)");
        if (typeof error !== "undefined") {
            label += "<br><span style='color:red'>" + sapphire.translate(error) + "</span>";
        }
        dialog = sapphire.ui.dialog.prompt(title, label, defaultDataPointCount, "SPC.dialogCallbackHelper", false);
        dialog.spccallback = validateDataPointCount;
    };

    confirmWrongNumberOfPoints = function(pointCount, error) {
        var title,
            label,
            dialog;

        title = sapphire.translate(dialogTitle);
        label = sapphire.translate("Entered number of points: ");
        label = label + pointCount;
        if (typeof error !== "undefined") {
            label += "<br><span style='color:red'>" + sapphire.translate(error) + "</span>";
        }
        dialog =sapphire.ui.dialog.confirm(title, label);
        dialog.yescallback = callAjax;
        dialog.yescallbackarguments = [pointCount];

    };

    validateDataPointCount = function (dataPointCount) {
        if (!/^[0-9]+$/.test(dataPointCount)) {
            promptDataPointCount(dataPointCount, "Invalid number");
        } else if ( (parseInt(dataPointCount) < 15 || parseInt(dataPointCount) > 50)) {
            confirmWrongNumberOfPoints(dataPointCount, "Number of entered data points is not between 15 and 50 points. Some functionality might not be available. Are you sure you want to continue?");
        }
        else {
            callAjax(dataPointCount);
        }
    };

    callAjax = function (dataPointCount) {
        var ajaxProps = {
            calcmethodid: calculationMethodId,
            calcmethodfunctionid: calculationMethodFunctionId,
            calcmethodfunctionpropsjson: JSON.stringify({
                controlcardparamitemid: dynamicmaint.getKeyid1(),
                controlcardparamitemversionid: dynamicmaint.getKeyid2(),
                datapointcount: dataPointCount
            })
        };
        sapphire.ajax.callClass("com.softwarepoint.spc.ajax.ProcessCalculationMethodFunction", 'SPC.getTrainingDataCb', ajaxProps, true, false);
    };

    if (dynamicmaint.getFormData("trainingdata").length > 0) {
        confirmResultReload();
    } else {
        promptDataPointCount();
    }
};

/**
 * Reloads page or displays error message
 * @param outputPropsJSON Values returned
 */
SPC.getTrainingDataCb = function(outputPropsJSON) {
    var outputProps = JSON.parse(outputPropsJSON);
    if (outputProps.msg) {
        sapphire.alert(outputProps.msg);
    } else {
        dynamicmaint.reload();
    }
};

SPC.getXChartLimits = function (calculationMethodId, calculationMethodFunctionId) {

    "use strict";

    var dialogTitle,
        promptScale,
        validateScale,
        callAjax;

    dialogTitle = "Set Up Limits";

    promptScale = function (defaultScale, error) {
        var title,
            label,
            dialog;
        if (typeof defaultScale === "undefined") {
            defaultScale = "2";
        }
        title = sapphire.translate(dialogTitle);
        label = sapphire.translate("Number of Decimals");
        if (typeof error !== "undefined") {
            label += "<br><span style='color:red'>" + sapphire.translate("error") + "</span>";
        }
        dialog = sapphire.ui.dialog.prompt(dialogTitle, label, defaultScale, "SPC.dialogCallbackHelper", false);
        dialog.spccallback = validateScale;
    };

    validateScale = function (scale) {
        if (!/^[0-9]+$/.test(scale)) {
            promptDataPointCount(dataPointCount, "Invalid number");
        } else {
            callAjax(scale);
        }
    };

    callAjax = function (scale) {
        var ajaxProps = {
            calcmethodid: calculationMethodId,
            calcmethodfunctionid: calculationMethodFunctionId,
            calcmethodfunctionpropsjson: JSON.stringify({
                controlcardparamitemid: dynamicmaint.getKeyid1(),
                controlcardparamitemversionid: dynamicmaint.getKeyid2(),
                autoversionflag: dm.getFormValue("templateflag"),
                alarmlimitfactor: SPC.getFieldValue('pr0_al_multiplier'),
                controllimitfactor: SPC.getFieldValue('pr0_cl_multiplier'),
                notificationlimitfactor: SPC.getFieldValue('pr0_nl_multiplier'),
                scale: scale
            })
        };

        sapphire.ajax.callClass("com.softwarepoint.spc.ajax.ProcessCalculationMethodFunction", "SPC.setupXChartCb", ajaxProps, true, false);
    };

    promptScale();
};

/**
 * Helper method to make assigning callbacks to dialogs easier. Example usage:
 * var dialog = sapphire.ui.dialog.prompt(title, prompt, defaultValue, "SPC.dialogCallbackHelper", true);
 *
 * dialog.spccallback = function (returnValue) {
 *     //‘this’ refers to the dialog object
 * }
 *
 * @param dialog
 * @param returnValue
 */
SPC.dialogCallbackHelper = function (dialog, returnValue) {
    if ('spccallback' in dialog) {
        dialog.spccallback.call(dialog, returnValue);
    }
};


/**
 * Function to set up a EWMA chart. It is run in multiple steps:
 * - define calculation method and setup function
 * - ask for previous points
 * - ask for number of decimals
 * - get setup parameters and put them onto form (do not save).
 */
SPC.setupEWMAChart = function () {
    "use strict";

    var controlCardParamItemId,
        getCalculationMethodIdProps;
    if (SPC.checkAllowCCParamItemChanges()) {
        controlCardParamItemId = dynamicmaint.getKeyid1();

        if (controlCardParamItemId === undefined || controlCardParamItemId === null || controlCardParamItemId === "") {
            throw new Error("Invalid control card param ID: " + controlCardParamItemId);
        }

        getCalculationMethodIdProps = {};
        getCalculationMethodIdProps.controlcardparamitemid = controlCardParamItemId;
        getCalculationMethodIdProps.functionid = "setup";

        sapphire.ajax.callClass("com.softwarepoint.spc.ajax.GetCalculationMethodId", "SPC.setupEWMAChart2", getCalculationMethodIdProps);
    }
};

SPC.setupEWMAChart2 = function (calcmethodid, calcmethodfunctionid) {

    "use strict";

    var title,
        dialog;

    if (calcmethodid === "" || calcmethodfunctionid === "") {
        sapphire.alert(sapphire.translate("Invalid calculation method or function"));
        return;
    }

    title = sapphire.translate("Number of previous results");
    dialog = sapphire.ui.dialog.prompt(title, title, "20", "SPC.setupEWMAChart3", true);
    dialog.calcmethodid = calcmethodid;
    dialog.calcmethodfunctionid = calcmethodfunctionid;
};

SPC.setupEWMAChart3 = function (dialog, promptValue) {

    "use strict";

    var title,
        calcmethodid,
        calcmethodfunctionid;

    if (promptValue % 1 !== 0) {
        sapphire.alert(sapphire.translate("Invalid number") + ": " + promptValue);
        return;
    }

    calcmethodid = dialog.calcmethodid;
    calcmethodfunctionid = dialog.calcmethodfunctionid;

    title = sapphire.translate("Number of decimals");
    dialog = sapphire.ui.dialog.prompt(title, title, "2", "SPC.setupEWMAChart4", true);
    dialog.datapointcount = promptValue;
    dialog.calcmethodid = calcmethodid;
    dialog.calcmethodfunctionid = calcmethodfunctionid;
};

SPC.setupEWMAChart4 = function (dialog, promptValue) {

    "use strict";

    var ajaxProps,
        functionProps;

    functionProps = {};
    functionProps.controlcardparamitemid = dynamicmaint.getKeyid1();
    functionProps.weight = SPC.getFieldValue('pr0_weight');
    functionProps.ewma_value = SPC.getFieldValue('pr0_ewma_value');
    functionProps.datapointcount = dialog.datapointcount;
    functionProps.scale = promptValue;

    if (promptValue % 1 !== 0) {
        sapphire.alert(sapphire.translate("Invalid number") + ": " + promptValue);
        return;
    }

    ajaxProps = { };
    ajaxProps.calcmethodid = dialog.calcmethodid;
    ajaxProps.calcmethodfunctionid = dialog.calcmethodfunctionid;
    ajaxProps.calcmethodfunctionpropsjson = JSON.stringify(functionProps);

    sapphire.ajax.callClass("com.softwarepoint.spc.ajax.ProcessCalculationMethodFunction", "SPC.setupEWMAChartCb", ajaxProps, true, false);
};

SPC.setupEWMAChartCb = function (outputPropsJson) {

    "use strict";

    var outputProps,
        element;

    outputProps = JSON.parse(outputPropsJson);

    element = document.getElementById("pr0_mean");
    if (element) {
        element.value = outputProps.mean;
        sapphire.events.fireEvent(element, "onchange");
    }

    element = document.getElementById("pr0_stdev");
    if (element) {
        element.value = outputProps.stdev;
        sapphire.events.fireEvent(element, "onchange");
    }

    element = document.getElementById("pr0_weight");
    if (element) {
        element.value = outputProps.weightfactor;
        sapphire.events.fireEvent(element, "onchange");
    }

    SPC.enterLimit("ucl", outputProps.ucl);
    SPC.enterLimit("target", outputProps.target);
    SPC.enterLimit("lcl", outputProps.lcl);

    if (outputProps.msg !== undefined && outputProps.msg !== "") {
        sapphire.alert(outputProps.msg);
    }
};

/**
 * Function to set up a chart with given mean and standard deviation. It is run in multiple steps:
 * - define calculation method and setup function
 * - ask for number of decimals
 * - get setup parameters and put them onto form (do not save).
 */
SPC.setupEWMAChartByXandS = function () {
    "use strict";

    var controlCardParamItemId,
        getCalculationMethodIdProps;

    controlCardParamItemId = dynamicmaint.getKeyid1();

    if (controlCardParamItemId === undefined || controlCardParamItemId === null || controlCardParamItemId === "") {
        throw new Error("Invalid control card param ID: " + controlCardParamItemId);
    }

        getCalculationMethodIdProps = {};
        getCalculationMethodIdProps.controlcardparamitemid = controlCardParamItemId;
        getCalculationMethodIdProps.functionid = "setupUsingXAndS";

    sapphire.ajax.callClass("com.softwarepoint.spc.ajax.GetCalculationMethodId", "SPC.setupEWMAChartByXandS2", getCalculationMethodIdProps);
};

SPC.setupEWMAChartByXandS2 = function (calcmethodid, calcmethodfunctionid) {

    "use strict";

    var title,
        dialog;

    if (calcmethodid === "" || calcmethodfunctionid === "") {
        sapphire.alert(sapphire.translate("Invalid calculation method or function"));
        return;
    }

    title = sapphire.translate("Number of decimals");
    dialog = sapphire.ui.dialog.prompt(title, title, "2", "SPC.setupEWMAChartByXandS3", true);
    dialog.calcmethodid = calcmethodid;
    dialog.calcmethodfunctionid = calcmethodfunctionid;
};

SPC.setupEWMAChartByXandS3 = function (dialog, promptValue) {

    "use strict";

    var mean,
        stDev,
        ewma_value,
        weightfactor,
        ajaxProps,
        functionProps;

    mean = document.getElementById('pr0_mean').value;
    stDev = document.getElementById('pr0_stdev').value;
    if (mean === "" || stDev === "") {
        sapphire.alert(sapphire.translate("Mean and Standard deviation must be provided."));
        return;
    }
    weightfactor = SPC.getFieldValue('pr0_weight');

    if (weightfactor === "") {
        sapphire.alert(sapphire.translate("Weighting factor must be provided."));
        return;
    }

    functionProps = {};
    functionProps.controlcardparamitemid = dynamicmaint.getKeyid1();
    functionProps.mean = mean;
    functionProps.stdev = stDev;
    functionProps.weight = weightfactor;
    functionProps.scale = promptValue;

    if (promptValue % 1 !== 0) {
        sapphire.alert(sapphire.translate("Invalid number") + ": " + promptValue);
        return;
    }

    ajaxProps = { };
    ajaxProps.calcmethodid = dialog.calcmethodid;
    ajaxProps.calcmethodfunctionid = dialog.calcmethodfunctionid;
    ajaxProps.calcmethodfunctionpropsjson = JSON.stringify(functionProps);

    sapphire.ajax.callClass("com.softwarepoint.spc.ajax.ProcessCalculationMethodFunction", "SPC.setupEWMAChartCb", ajaxProps, true, false);
};

SPC.openCcParamItem = function (sdiDataItemId, module) {

    "use strict";

    var props;

    props = {};
    props.sdidataitemid = sdiDataItemId;
    props.module = module;

    sapphire.ajax.callClass("com.softwarepoint.spc.ajax.GetCcParamItems", "SPC.openCcParamItemCb", props);

};

SPC.refreshControlChart = function (maintRefreshed) {
    "use strict";
    var datachartJS;
    var isDialogDashboard;
    var isDashboard;
    var isDialog;
    var dialogObj;
    var isStackedDialog;
    var dialogFrames;

    if (maintRefreshed === undefined) {
        maintRefreshed = false;
    }

    isDashboard = false;
    isDialogDashboard = false;
    isDialog = false;
    isStackedDialog = false;
    if (sapphire.ui.dialog.getDialogObject() !== null) {
        dialogObj = sapphire.ui.dialog.getDialogObject();
        if ( dialogObj.frame.SPC !== undefined && dialogObj.frame.SPC.isNewDashBoard) {
            isDialogDashboard = true;
        }
        else {
            isDialog = true;
        }
    }
    else if (sapphire.page.getTop().SPC !== undefined && sapphire.page.getTop().SPC.isNewDashBoard) {
        isDashboard = true;
    }
    else if (SPC.stackedDialogNumber !== undefined && sapphire.ui.dialog.getDialogObject(SPC.stackedDialogNumber)) {

        dialogObj = sapphire.ui.dialog.getDialogObject(SPC.stackedDialogNumber);
        isStackedDialog = true;

    }
    else if (SPC.dashBoardDialogNumber !== undefined && sapphire.ui.dialog.getDialogObject(SPC.dashBoardDialogNumber)) {

        dialogObj = sapphire.ui.dialog.getDialogObject(SPC.dashBoardDialogNumber);
        isDialogDashboard = true;

    }

    if (isStackedDialog || isDialog) {

        dialogFrames = [dialogObj.frame];
        datachartJS = SPC.getDatachartJS(dialogFrames);
        if (datachartJS !== undefined) {
            datachartJS.submitArgumentBar(true);
        }

    }
    else if (!(isDialogDashboard || isDashboard) && sapphire.page.getPageType() === sapphire.page.iOTHER && window["dynamicmaint"] !== undefined) {
        if (!maintRefreshed) {
            window["dynamicmaint"].reload();
        }
    }
    else if (sapphire.page.getPageType() === sapphire.page.iDATAENTRY) {
        datachartJS = SPC.getDatachartJS(sapphire.page.getTop().rightframe.frames);
        if (datachartJS !== undefined) {
            datachartJS.submitArgumentBar(true);
        }
    }
    else if (isDashboard || isDialogDashboard) {
        if (isDialogDashboard) {

            if (dialogObj.frame.groupGizmo) {
                dialogObj.frame.groupGizmo.grid.refresh(undefined, $("[gizmotype='SPC_controlcardgizmo']", dialogObj.frame.document));
            }
        }
        else {
            sapphire.page.getTop().groupGizmo.grid.refresh(undefined, $("[gizmotype='SPC_controlcardgizmo']"));

        }

    }

};
SPC.getDatachartJS = function (frames) {
    var datachartJS,
        i,
        chartFrame,
        chartId,
        chartFunc,
        href,
        location,
        $dataChartContainer;
    try {
        //find correct frame first
        if (frames === undefined) {
            if (sapphire.page.getPageType() === sapphire.page.iDATAENTRY) {
                frames = sapphire.page.getTop().rightframe.frames;
            }
        }

        for (i = 0; i < frames.length; i = i + 1) {

            chartFrame = frames[i];

            location = chartFrame.location;
            if (location !== undefined) {
                href = location.href;
                if (href !== undefined && href.indexOf("SPC_ControlChart") > 0) {

                    $dataChartContainer = $(".dataChartContainer", chartFrame.document);

                    if ($dataChartContainer.is(":visible")) {
                        //In pre LV 8.4 the chart function is datachart, but after 8.4 it varies, so we need to find out the corresponding function to be able to reload
                        chartFunc = "datachart";
                        if (chartFrame[chartFunc] === undefined) {
                            //Find the ID of the chart
                            chartId = $dataChartContainer.attr("id");
                            chartId = chartId.substr(0, chartId.indexOf("_Container"));

                            chartFunc = chartId + "_JS";
                        }

                        datachartJS = chartFrame[chartFunc];
                        break;
                    }
                }
            }

        }
    } catch (e) {
        console.log("Could not find Control Chart Frame or other error while refreshing chart");
    }
    return datachartJS;
};
SPC.openCcParamItemCb = function (rowCount, html, ccParamItemId, ccParamItemVersionId, pageId) {

    "use strict";

    var buttons;

    if (rowCount === 1) {
        openWindow("rc?command=page&page=" + pageId + "&keyid1=" + ccParamItemId + "&keyid2=" + ccParamItemVersionId,'Control Card',1000,700);
    } else {
        buttons = {};
        buttons[sapphire.translate("Cancel")] = "var dialognum = top.sapphire.ui.dialog.dialogCount-1;sapphire.ui.dialog.close(dialognum);";
        sapphire.ui.dialog.create(600, 200, sapphire.translate("Control Card"), html, buttons, true, true, true, 10);
    }
};

SPC.openCcParamItemByKeyId = function (sdcid, keyid1, module) {

    "use strict";

    var props;

    props = {};
    props.sdcid = sdcid;
    props.keyid1 = keyid1;
    props.module = module;

    sapphire.ajax.callClass("com.softwarepoint.spc.ajax.GetCcParamItems", "SPC.openCcParamItemCb", props);

};

SPC.updatePIMaintToolbar = function (counter) {
    if (counter === undefined) {
        counter = 0;
    }
    if(!sapphire.ui.button.getDisabled(document.getElementById('save'))) {
        if (counter < 10) {
        }
        setTimeout(function () {
            counter++;

            SPC.updatePIMaintToolbar(counter);
        }, 500);
    } else {
        SPC.updatePIMaintToolbarReady();
    }
};

SPC.updatePIMaintToolbarReady = function () {
    var pageMode = dynamicmaint.getPageMode();
    var isViewPage = pageMode === "view";
    var manualVersioning = dm.getFormValue("controlcardid_autoversionflag") === "M";
    if (!isViewPage && manualVersioning && dm.getFormValue('versionstatus')==='P') {
        sapphire.ui.button.setDisabled(document.getElementById('approveversion'),'');
    } else {
        sapphire.ui.button.setDisabled(document.getElementById('approveversion'),'disabled');
    }
    if (!isViewPage && manualVersioning && dm.getFormValue('versionstatus')==='C' && dm.getFormValue("__currentversion") === dm.getFormValue("__maxversion")) {
        sapphire.ui.button.setDisabled(document.getElementById('newversion'),'');
    } else {
        sapphire.ui.button.setDisabled(document.getElementById('newversion'), 'disabled');
    }

    var controlCardType = dm.getFormValue('controlcardtype', 'primary');
    if (isViewPage || (controlCardType !== undefined && controlCardType !== null && controlCardType === "S")) {
        sapphire.ui.button.setDisabled(document.getElementById('approveversion'), 'disabled');
        sapphire.ui.button.setDisabled(document.getElementById('newversion'),'disabled');
        sapphire.ui.button.setDisabled(document.getElementById('submitforapproval'),'disabled');
        sapphire.ui.button.setDisabled(document.getElementById('ResetSDIApproval'),'disabled');
    }
};

SPC.enterComment = function (sdiCcParamItemId, isMaint) {
    "use strict";

    if (isMaint === undefined) {
        isMaint = false;
    }

    if (typeof dynamicmaint !== "undefined" && dynamicmaint.getChangesMade()) {
        sapphire.alert("You have unsaved changes. Please save first.");
        return;
    }

    var props;

    props = {
        "sdiccparamitemid": sdiCcParamItemId,
        "maint": isMaint
    };

    sapphire.ajax.callClass("com.softwarepoint.spc.ajax.GetPrevSDIDataItemCcComment", "SPC.enterCommentCb", props);
};

SPC.enterCommentCb = function (oldNoteId, oldNote, createBy, createDt, modBy, modDt, callProps) {

    "use strict";

    var html,
        buttons,
        sdiccNote,
        title;

    html = "<textarea autofocus cols=80 rows=10 style='resize: none; margin: 5px;' onchange=\"top.document.getElementById('sdicc_note').value=this.value\">" + oldNote + "</textarea>";
    buttons = { };
    buttons[sapphire.translate("Save")] = "SPC.saveComment('" + callProps.sdiccparamitemid + "','" + oldNoteId + "');var dialognum = top.sapphire.ui.dialog.dialogCount-1;sapphire.ui.dialog.close(dialognum);";
    buttons[sapphire.translate("Cancel")] = "var dialognum = top.sapphire.ui.dialog.dialogCount-1;sapphire.ui.dialog.close(dialognum);";

    sdiccNote = top.document.getElementById("sdicc_note");
    if (!sdiccNote) {
        sdiccNote = document.createElement("input");
        sdiccNote.type = "hidden";
        sdiccNote.id = "sdicc_note";
        sdiccNote.maint = callProps.maint || false;
        top.document.body.appendChild(sdiccNote);
    }
    title = sapphire.translate("Notes");
    if (modBy !== undefined && modBy !== null && modBy !== "") {
        title += sapphire.translate(" (") + modBy + " " + modDt + ")";
    }


    sapphire.ui.dialog.create(640, 250, title, html, buttons, true, true, true);
};

SPC.saveComment = function (sdiCcParamItemId, oldNoteId) {
    "use strict";

    var props;

    var sdiccNote = top.document.getElementById("sdicc_note");
    props = {
        "sdiccparamitemid": sdiCcParamItemId,
        "note": sdiccNote.value,
        "sdinoteid": oldNoteId,
        "maint": sdiccNote.maint
    };

    sapphire.ajax.callClass("com.softwarepoint.spc.ajax.SaveSDIDataItemCcComment", "SPC.saveCommentCb", props);

};

SPC.saveCommentCb = function (callProps) {
    "use strict";

    if (callProps.maint === true) {
        if (window["dynamicmaint"] !== undefined) {
            window["dynamicmaint"].reload();
        }
    }

    SPC.refreshControlChart(callProps.maint);

};

/**
 * Attach control card to SDI. Assumes maintenance page with linkedsdimaint element.
 *
 * @param {string} controlCardLookupPage - Lookup page used to select control card. Must return control card ID and
 * calculation method ID
 * @param {string} elementId - Element ID of the linkedsdimaint. Must contain field for spc_controlcardid and
 * calcmethodid
 */
SPC.addSDIControlCard = function (controlCardLookupPage, elementId) {

    "use strict";

    if (controlCardLookupPage === undefined || controlCardLookupPage === null || controlCardLookupPage === "") {
        controlCardLookupPage = "SPC_ControlCardLookup";
    }

    if (elementId === undefined || elementId === null || elementId === "") {
        throw new Error("Element ID not defined");
    }

    sapphire.lookup.open(controlCardLookupPage + "&lookupcallback=SPC.addSDIControlCardCb&lookupcallbackextra=" + elementId);
};


/*jslint unparam: true*/
/**
 * Private callback function for addSDIControlCard. Attach control card to SDI. Assumes maintenance page with
 * linkedsdimaint element.
 *
 * @param {string} selected - Selected values
 * @param fields - Not used
 * @param mapping - Not used
 * @param primaryRow - Not used
 * @param {string} extra - Extra properties of lookup callback function. Must contain element ID.
 */
SPC.addSDIControlCardCb = function (selected, fields, mapping, primaryRow, extra) {

    "use strict";

    var elementId,
        rowNumber,
        controlCardId,
        calcMethodId;

    elementId = extra;

    insertNewItem_linkedsdi(elementId); // Insert new row to linkedsdimaint

    rowNumber = $("#" + elementId + " tr").length - 2; // Get row number of the inserted row

    controlCardId = selected.split("|")[0];
    calcMethodId = selected.split("|")[1];

    $("#" + elementId + "_spc_controlcardid_" + rowNumber).val(controlCardId).trigger("change");
    $("#" + elementId + "_calcmethodid_" + rowNumber).val(calcMethodId).trigger("change");
};

/**
 * Add control card context to dynamicgrid element.
 *
 * @param {string} sdcId - Context SDC ID
 * @param {string} lookupPage - Lookup page to open for selecting the context key IDs
 */
SPC.addControlCardContext = function (sdcId, lookupPage) {

    "use strict";

    if (sdcId === undefined || sdcId === null || sdcId === "") {
        throw new Error("SDC ID not defined");
    }

    if (lookupPage === undefined || lookupPage === null || lookupPage === "") {
        throw new Error("Lookup page not defined");
    }

    sapphire.lookup.open(lookupPage + "&lookupcallback=SPC.addControlCardContextCb&lookupcallbackextra=" + sdcId);
};

/**
 * Private callback function for addControlCardContext.
 *
 * @param {string} selected - Selected values. Must contain keyId1 and optionally keyId2 and keyId3
 * @param fields - Not used
 * @param mapping - Not used
 * @param primaryRow - Not used
 * @param {string} extra - Extra properties of lookup callback function. Must contain SDC ID
 */
SPC.addControlCardContextCb = function (selected, fields, mapping, primaryRow, extra) {

    "use strict";

    var selectedRows,
        rowValues,
        i,
        dynamicGridRow,
        sdcId;

    sdcId = extra;
    selectedRows = decodeURIComponent(selected).split(";");

    for (i = 0; i < selectedRows.length; i += 1) {
        rowValues = selectedRows[i].split("|");
        dynamicGridRow = {};
        dynamicGridRow.sdc = sdcId;
        if (rowValues.length > 0) {
            dynamicGridRow.key1 = rowValues[0];

            if (rowValues.length > 1) {
                dynamicGridRow.key2 = rowValues[1];

                if (rowValues.length > 2) {
                    dynamicGridRow.key3 = rowValues[2];
                }
            }
        }

        contextJS.addRow(dynamicGridRow);
    }
};

/**
 * Add control card context to dynamicgrid element.
 *
 * @param {string} lookupPage - Lookup page to open for selecting the context key IDs
 */
SPC.addParamListsToControlCard = function (lookupPage) {

    "use strict";

    if (lookupPage === undefined || lookupPage === null || lookupPage === "") {
        throw new Error("Lookup page not defined");
    }

    sapphire.lookup.open(lookupPage + "&lookupcallback=SPC.addParamListsToControlCardCb");
};

/**
 * Private callback function for adding param items to control card.
 *
 * @param {string} selected - Selected values. Must contain paramlistid, paramlistversionid and variantid
 */
SPC.addParamListsToControlCardCb = function (selected) {

    "use strict";

    var getParamListParamsProps;

    getParamListParamsProps = {};
    getParamListParamsProps.paramlist = encodeURIComponent( selected.replace( /%3B/g, ";" ) );

    sapphire.ajax.callClass("com.softwarepoint.spc.ajax.GetParamListParams", "SPC.addParamListsToControlCardCb2", getParamListParamsProps, true, false);
};

SPC.addParamListsToControlCardCb2 = function (paramListItem) {

    "use strict";

    var i,
        dynamicGridRow;

    for (i = 0; i < paramListItem.length; i += 1) {
        dynamicGridRow = {};
        dynamicGridRow.paramlistid = paramListItem[i].paramlistid;
        dynamicGridRow.paramlistversionid = paramListItem[i].paramlistversionid;
        dynamicGridRow.variantid = paramListItem[i].variantid;
        dynamicGridRow.paramid = paramListItem[i].paramid;
        dynamicGridRow.paramtype = paramListItem[i].paramtype;

        paramitemJS.addRow(dynamicGridRow);
    }
};

SPC.changeOutlierCb2 = function () {
    
    SPC.refreshControlChart();

};

SPC.openPIMaint = openPIMaint;

/**
 * Open param item maint for selected Control Card Param Item.
 * @param controlCardParamItemId SPC Control Card ParamItem Id
 * @param width Optional width of the window
 * @param height Optional height of the window
 */
function openPIMaint(controlCardParamItemId, width, height) {
    "use strict";

    if (width === undefined) {
        width = 1000;
    }

    if (height === undefined) {
        height = 750;
    }

    var mode = sapphire.page.data.mode || "edit";
    if (mode === "add") {
        mode = "edit";
    }
    var modeStr = '&mode=' + mode;

    var paramItems = dm.getFormData('paramitem');

    for (var i = 0; i < paramItems.length; i = i + 1) {
        var rowNum = paramItems[i].rownum;
        var currentParamItemId = dm.getFormValue('spc_ccparamitemid', 'paramitem', rowNum);
        if (currentParamItemId === controlCardParamItemId) {
            var calcMethodId = dm.getFormValue('calcmethodid', 'paramitem', rowNum);
            var controlCardType = dm.getFormValue('controlcardtype', 'paramitem', rowNum);
            var pageId = "";

            switch (controlCardType) {
                case "C":
                    pageId = 'SPC_' + calcMethodId + 'PIMaint';
                    openWindow('rc?command=page&page=' + pageId + '&keyid1=' + controlCardParamItemId + '&keyid2=C' + modeStr, pageId, width, height);
                    break;
                case "S":
                    // open the parent instead
                    var parentCcParamItemId = dm.getFormValue('parentccparamitemid', 'paramitem', rowNum);
                    if (parentCcParamItemId !== "") {
                        openPIMaint(parentCcParamItemId, width, height);
                    }
                    return;
                case "V":
                    // open grouped param item maint
                    pageId = 'SPC_GroupedCCPIMaint';
                    openWindow('rc?command=page&page=' + pageId + '&keyid1=' + controlCardParamItemId + '&keyid2=C' + modeStr, pageId, width, height);
                    return;
                default:
                    sapphire.ui.dialog.alert(sapphire.translate("Control Card Type not defined"));
            }
        }
    }
}

SPC.recordIncident = function (sdiDataItemCcId, pageId) {

    "use strict";

    var props = {
        "sdidataitemccid": sdiDataItemCcId,
        "pageid": pageId
    };
    sapphire.ajax.callClass("com.softwarepoint.spc.ajax.RecordIncident",
        "SPC.recordIncidentCb", props, null, null, "SPC.recordIncidentErrorCb");

};

SPC.recordIncidentCb = function (incidentid, props) {
    if (incidentid !== undefined && incidentid !== null && incidentid.length > 0) {
        var pageId = props.pageid;
        openWindow("rc?command=page&page=" + pageId + "&keyid1=" + incidentid);
    } else {
        sapphire.ui.dialog.alert('Error. See log for details.')
    }
    if (window["dynamicmaint"] !== undefined) {
        window["dynamicmaint"].reload();
    }
};
SPC.recordIncidentErrorCb = function (message) {
    sapphire.ui.dialog.alert(message);
};
/**
 * SPC function for LV7 and LV8 compatibility.
 * Returns either navigator top / top for LV7 and sapphire.page.getTop() for LV8
 * @returns {window} main content frame
 */
SPC.getTop = function () {

    if (sapphire.page.getTop === undefined) {
        if (sapphire.navigator.util.getTop !== undefined) {
            return sapphire.navigator.util.getTop();
        }
        else {
            return top;
        }
    }
    else {
        return sapphire.page.getTop();
    }

};

SPC.registerSPCTopFunction = function (frame) {
    if (frame !== undefined && frame.sapphire !== undefined) {
        frame.sapphire.component = sapphire.component || {};
        if (frame.sapphire.component.spc === undefined) {
            frame.sapphire.component.spc = {};
            frame.sapphire.component.spc.getTop = SPC.getTop;
        }
    }

};


/**
 *
 * Open SPC Dashboard by query with given query and query parameters
 *
 * @param {string}  [queryid=SPC_CCParamItemByCC]   Query id to be used as the query - the query should always return distinct spc_ccparamitems, defaults to SPC_CCParamItemByCC
 * @param {string}  [sdcid=SPC_CCParamItem]         SDC ID for the query, typically SPC_CCParamItem, which is the default value
 * @param {string[] |string} [queryparams]          The query parameters, if empty, will use the keyid1 of the page
 */
SPC.openChartsByQuery = function (queryid, sdcid, queryparams) {

    var height;
    var width;
    var url;
    var i;
    var dialogObj;

    if (queryparams === undefined) {

        if (sapphire.page.getPageType() === sapphire.page.iLIST) {
            queryparams = [sapphire.page.list.getSelectedKeyId()];
        } else  if (sapphire.page.getPageType() === sapphire.page.iMAINT) {
            queryparams = [sapphire.page.maint.getSelectedKeyId1()];
        } else {
            queryparams = [sapphire.page.getTop().getSelectedIds()];
        }
    }
    else if (!Array.isArray(queryparams)) {
        queryparams = [queryparams];

    }
    if (sdcid === undefined) {
        sdcid = "SPC_CCParamItem";
    }
    if (queryid === undefined) {
        queryid = "SPC_CCParamItemByCC";
    }


    url = "rc?command=gizmo&gizmo=SPC_ControlChartsByQuery&queryid=" + queryid + "&sdcid=" + sdcid;


    for (i = 0; i < queryparams.length; i = i + 1) {
       url = url + "&param" + (i+1) + "=" + (queryparams[i]);
    }

    height = $(sapphire.page.getTop()).height() - 40;
    width = $(sapphire.page.getTop()).width() - 40;

    dialogObj = sapphire.ui.dialog.open(sapphire.translate("Control Charts"), url, true, width, height);

    SPC.dashBoardDialogNumber = sapphire.ui.dialog.getDialogNumber(dialogObj);
};

/**
 * Open the selected control card param item control charts in the control card maint in a dialog as a stacked chart
 */
SPC.openSelectedControlChartsMulti = function () {

    var ids;
    var idArr;
    var ccParamItem;
    var ccParamitemIds;
    var i;

    ids = paramitemJS.getSelectedIds();

    if (ids.length === 0) {
        sapphire.alert("Select at least one!");
    }
    else {

        ccParamitemIds = "";

        idArr = ids.split(";");
        for (i = 0; i < idArr.length; i = i + 1) {
            ccParamItem = idArr[i].split("|");
            ccParamitemIds = ccParamitemIds + ";" + ccParamItem[0];
        }

        SPC.openMultiChartByCCParamItem(ccParamitemIds.substr(1));
    }

};

/**
 * Opens the stacked chart for given Control Cards (spc_ccparamitems)
 *
 * @param {string}      ccparamitemids      the Semicolon separated list of spc_ccparamitems to be shown as a stacked chart in a dialog
 * @param {int}         [height]            optional width for the dialog, defaults to almost full screen
 * @param {int}         [width]             optional height for the dialog, defaults to almost full screen
 */
SPC.openMultiChartByCCParamItem = function (ccparamitemids, height, width) {

    var url;
    var dialogObj;

    url = "rc?command=page&page=SPC_ControlChartMulti&controlcardparamitemid=" + ccparamitemids;

    if (height === undefined) {
        height = $(sapphire.page.getTop()).height() - 40;
    }

    if (width === undefined) {
        width = $(sapphire.page.getTop()).width() - 40;
    }


    dialogObj = sapphire.ui.dialog.open(sapphire.translate("Control Charts"), url, true, width, height);

    SPC.stackedDialogNumber = sapphire.ui.dialog.getDialogNumber(dialogObj);

};

/**
 * Change the outlier flag
 * @param {string} sdiDataItemCcId - spc_sdidataitemccid for operation
 * @param {string} outlierFlag  - new outlier flag
 * @param {string} [esigmode] - esig mode
 * @param {string} [reasonTitle] - Text shown as title of accept prompt window
 * @param {string} [reasonRefType] - Reference type used to populate reason drop down. If none provided then only input box will be shown.
 * @param {string} [reasonPromptOption] - "Required Standard Reason" or "Optional Standard Reason" or "Required Free Text Reason" or "Optional Free Text Reason"
 */
SPC.changeOutlier = function (sdiDataItemCcId, outlierFlag, esigmode, reasonTitle, reasonRefType, reasonPromptOption) {

    "use strict";

    var changeOutlierProps,
        reasonForm;

    if (sdiDataItemCcId === undefined || sdiDataItemCcId === null) {
        throw new Error("Invalid SDIDataItemCCId: " + sdiDataItemCcId);
    }

    if (reasonTitle === undefined || reasonTitle === null || reasonTitle === "") {
        reasonTitle = "Change Outlier";
    }

    if (reasonRefType === undefined || reasonRefType === null || reasonRefType === "") {
        reasonRefType = "";
    }

    if (reasonPromptOption === undefined || reasonPromptOption === null || reasonPromptOption === "") {
        reasonPromptOption = "Required Free Text Reason";
    }

    if (esigmode === undefined || esigmode === null || esigmode === "") {
        esigmode = "Y";
    }


    changeOutlierProps = {};
    changeOutlierProps.outlierflag = outlierFlag;
    changeOutlierProps.sdidataitemccid = sdiDataItemCcId;

    reasonForm = document.getElementById(SPC.reasonFormId);

    if (reasonForm !== null) {
        SPC.reasonFormParent.removeChild(reasonForm);
    }

    //noinspection JSUnresolvedVariable,JSUnresolvedFunction
    reasonForm = top.sapphire.ajax.util.createForm("", false, [
        {id: "sdcid", name: "sdcid"}, {id: "message", name: "message"}, {
            id: "operation",
            name: "operation"
        }, {id: "callback", name: "callback"}, {id: "setesigreasoncallback", name: "setesigreasoncallback"},
        {id: "esigpage", name: "esigpage"}, {
            id: "auditreasonreftype",
            name: "auditreasonreftype"
        }, {id: "reasonpromptoption", name: "reasonpromptoption"},
        {id: "changeoutlierjson", name: "changeoutlierjson", value: JSON.stringify(changeOutlierProps)}
    ], SPC.reasonFormParent);
    reasonForm.id = SPC.reasonFormId;

    if (esigmode === "N") {
        SPC.changeOutlierCb("", reasonTitle, "N");
    }
    else {

        getEsig("rc?command=page&page=StandardESigForm", SPC.reasonFormId, reasonRefType, reasonPromptOption, reasonTitle,
            "SPC_SDIDataItemCC", "SPC.changeOutlierButtonCb();", "SPC.changeOutlierCb",
            "Change Outlier", "", "", "", "", "ChangeOutlier", esigmode);
    }

};

/**
 * Callback for Esig functionality. Does not do anything.
 */
SPC.changeOutlierButtonCb = function () {
    // Nada
};

/**
 * Call back function from change outlier eSig
 *
 * @param auditreason
 * @param auditactivity
 * @param signedflag
 */
SPC.changeOutlierCb = function (auditreason, auditactivity, signedflag) {

    "use strict";

    var reasonForm,
        changeOutlierProps;


    reasonForm = document.getElementById(SPC.reasonFormId);
    changeOutlierProps = JSON.parse(reasonForm["changeoutlierjson"].value);
    changeOutlierProps.auditreason = auditreason;
    changeOutlierProps.auditsignedflag = signedflag;
    changeOutlierProps.auditactivity = auditactivity;

    //noinspection JSUnresolvedVariable,JSUnresolvedFunction
    sapphire.ajax.callClass("com.softwarepoint.spc.ajax.ChangeOutlier",
        "SPC.changeOutlierCb2", changeOutlierProps);


    SPC.reasonFormParent.removeChild(reasonForm);
};


if (top.sapphire !== undefined) {
    SPC.registerSPCTopFunction(top);
}



/**
 * (Re)evaluate a data point
 *
 * NOTE: The Esig functionality is not supported by the server back-end!
 *
 * @param {string} sdiDataItemCcId - spc_sdidataitemccid for operation
 * @param {string} sdcid  - SDC Id
 * @param {string} [esigmode] - esig mode
 * @param {string} [reasonTitle] - Text shown as title of accept prompt window
 * @param {string} [reasonRefType] - Reference type used to populate reason drop down. If none provided then only input box will be shown.
 * @param {string} [reasonPromptOption] - "Required Standard Reason" or "Optional Standard Reason" or "Required Free Text Reason" or "Optional Free Text Reason"
 */
SPC.reEvaluateDataPoint = function (sdiDataItemCcId, sdcid, esigmode, reasonTitle, reasonRefType, reasonPromptOption) {

    "use strict";

    var evaluateDataPointProps,
        reasonForm;

    if (sdiDataItemCcId === undefined || sdiDataItemCcId === null) {
        throw new Error("Invalid SDIDataItemCCId: " + sdiDataItemCcId);
    }

    if (sdcid === undefined || sdcid === null || sdcid === "") {
        sdcid = "Sample";
    }

    if (reasonTitle === undefined || reasonTitle === null || reasonTitle === "") {
        reasonTitle = "Evaluate DataPoint";
    }

    if (reasonRefType === undefined || reasonRefType === null || reasonRefType === "") {
        reasonRefType = "";
    }

    if (reasonPromptOption === undefined || reasonPromptOption === null || reasonPromptOption === "") {
        reasonPromptOption = "Required Free Text Reason";
    }

    if (esigmode === undefined || esigmode === null || esigmode === "") {
        esigmode = "N";
    }


    evaluateDataPointProps = {};
    evaluateDataPointProps.outlierflag = sdcid;
    evaluateDataPointProps.sdidataitemccid = sdiDataItemCcId;

    reasonForm = document.getElementById(SPC.reasonFormId);

    if (reasonForm !== null) {
        SPC.reasonFormParent.removeChild(reasonForm);
    }

    //noinspection JSUnresolvedVariable,JSUnresolvedFunction
    reasonForm = top.sapphire.ajax.util.createForm("", false, [
        {id: "sdcid", name: "sdcid"}, {id: "message", name: "message"}, {
            id: "operation",
            name: "operation"
        }, {id: "callback", name: "callback"}, {id: "setesigreasoncallback", name: "setesigreasoncallback"},
        {id: "esigpage", name: "esigpage"}, {
            id: "auditreasonreftype",
            name: "auditreasonreftype"
        }, {id: "reasonpromptoption", name: "reasonpromptoption"},
        {id: "evaluatedatapointjson", name: "evaluatedatapointjson", value: JSON.stringify(evaluateDataPointProps)}
    ], SPC.reasonFormParent);
    reasonForm.id = SPC.reasonFormId;

    if (esigmode === "N") {
        SPC.reEvaluateDataPointCb("", reasonTitle, "N");
    }
    else {

        getEsig("rc?command=page&page=StandardESigForm", SPC.reasonFormId, reasonRefType, reasonPromptOption, reasonTitle,
            "SPC_SDIDataItemCC", "SPC.evaluateDataPointButtonCb();", "SPC.reEvaluateDataPointCb",
            "Change Outlier", "", "", "", "", "EvaluateDataPoint", esigmode);
    }

};

/**
 * Callback for Esig functionality. Does not do anything.
 */
SPC.evaluateDataPointButtonCb = function () {
    // Nada
};

/**
 * Call back function from re-evaluate eSig
 *
 * @param auditreason
 * @param auditactivity
 * @param signedflag
 */
SPC.reEvaluateDataPointCb = function (auditreason, auditactivity, signedflag) {

    "use strict";

    var reasonForm,
        evaluateDataPointProps;


    reasonForm = document.getElementById(SPC.reasonFormId);
    evaluateDataPointProps = JSON.parse(reasonForm["evaluatedatapointjson"].value);
    evaluateDataPointProps.auditreason = auditreason;
    evaluateDataPointProps.auditsignedflag = signedflag;
    evaluateDataPointProps.auditactivity = auditactivity;

    //noinspection JSUnresolvedVariable,JSUnresolvedFunction
    sapphire.ajax.callClass("com.softwarepoint.spc.ajax.EvaluateSPCDataPoint",
        "SPC.reEvaluateDataPointCb2", evaluateDataPointProps);


    SPC.reasonFormParent.removeChild(reasonForm);
};

SPC.reEvaluateDataPointCb2 = function () {
    SPC.refreshControlChart();
};
