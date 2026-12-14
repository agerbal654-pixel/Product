/**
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

SPC.getFieldValue = function (fieldId) {

    "use strict";

    var field,
        value;

    field = document.getElementById(fieldId);
    value = "";
    if (field) {
        value = field.value;
    }
    return value;
};

/**
 * Function to set up a chart. It is run in multiple steps:
 * - define calculation method and setup function
 * - ask for previous points
 * - ask for number of decimals
 * - get setup parameters and put them onto form (do not save).
 */
SPC.setupRPercentChart = function () {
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

        sapphire.ajax.callClass("com.softwarepoint.spc.ajax.GetCalculationMethodId", "SPC.setupRPercentChart2", getCalculationMethodIdProps);
    }
};

SPC.setupRPercentChart2 = function (calcmethodid, calcmethodfunctionid) {

    "use strict";

    var title,
        dialog,
        limitCalcMethod;

    if (calcmethodid === "" || calcmethodfunctionid === "") {
        sapphire.alert(sapphire.translate("Invalid calculation method or function"));
        return;
    }

    limitCalcMethod = document.getElementById("pr0_rpercent_limit_calculation_method").value;
    if (limitCalcMethod === "Statistical Control Limits") {
        title = sapphire.translate("Number of previous results");
        dialog = sapphire.ui.dialog.prompt(title, title, "20", "SPC.setupRPercentChart3", true);
        dialog.calcmethodid = calcmethodid;
        dialog.calcmethodfunctionid = calcmethodfunctionid;
        dialog.limitcalcmethod = limitCalcMethod;
    } else if (limitCalcMethod === "Target Control Limits") {
        dialog = {};
        dialog.calcmethodid = calcmethodid;
        dialog.calcmethodfunctionid = calcmethodfunctionid;
        dialog.limitcalcmethod = limitCalcMethod;
        SPC.setupRPercentChart3(dialog, 0);
    } else {
        sapphire.alert(sapphire.translate("Select Limit calculation method"));
    }

};

SPC.setupRPercentChart3 = function (dialog, promptValue) {

    "use strict";

    var ajaxProps,
        functionProps;

    if (promptValue % 1 !== 0) {
        sapphire.alert(sapphire.translate("Invalid number") + ": " + promptValue);
        return;
    }

    functionProps = {};
    functionProps.controlcardparamitemid = dynamicmaint.getKeyid1();
    functionProps.datapointcount = dialog.datapointcount;
    functionProps.limit_calculation_method = dialog.limitcalcmethod;
    functionProps.repeatability_limit = SPC.getFieldValue("pr0_repeatability_limit");
    functionProps.datapointcount = promptValue;

    ajaxProps = { };
    ajaxProps.calcmethodid = dialog.calcmethodid;
    ajaxProps.calcmethodfunctionid = dialog.calcmethodfunctionid;
    ajaxProps.calcmethodfunctionpropsjson = JSON.stringify(functionProps);

    sapphire.ajax.callClass("com.softwarepoint.spc.ajax.ProcessCalculationMethodFunction", "SPC.setupRPercentChartCb", ajaxProps, true, false);
};

SPC.enterLimit = function (limitId, newValue) {

    "use strict";

    var cbElement,
        element,
        oldValue;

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
};

SPC.setupRPercentChartCb = function (outputPropsJson) {

    "use strict";

    var outputProps,
        element,
        oldValue;

    outputProps = JSON.parse(outputPropsJson);

    SPC.enterLimit("ual", outputProps.ual);
    SPC.enterLimit("ucl", outputProps.ucl);
    SPC.enterLimit("target", outputProps.target);

    if (outputProps.repeatability_limit !== undefined) {
        element = document.getElementById("pr0_repeatability_limit");
        if (element) {
            oldValue = element.value;
            if (oldValue !== outputProps.repeatability_limit) {
                element.value = outputProps.repeatability_limit;
                sapphire.events.fireEvent(element, "onchange");
            }
        }
    }

    if (outputProps.msg !== undefined && outputProps.msg !== "") {
        sapphire.alert(outputProps.msg);
    }
};
