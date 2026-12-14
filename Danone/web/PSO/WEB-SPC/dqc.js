/**
 * Copyright (c) 2015 Software Point Oy. All rights reserved.
 *
 * This software is the proprietary information of Software Point Oy.
 * Use is subject to licence terms.
 */

/**
 * JavaScript file for DQC evaluation.
 *
 * $Author: amaire $
 * $Revision: 1.2 $
 * $Date: 2022/03/02 07:27:38 $
 *
 * User: het
 * Date: 3.2.2015
 */

/**
 * Namespace
 *
 * @type {{reasonFormId: string, reasonFormParent: object}} DQC
 */
var DQC = DQC || {};

/*global sapphire, getChangesMade, getEsig, getSdcId*/

DQC.reasonFormId = "DQCAcceptReasonForm";
DQC.reasonFormParent = document.body;

/**
 * Set data item DQC condition as Accepted.
 *
 * @param {string} sdcId - SDC ID
 * @param {string} selectedDataItems - Selected data items in following format S-150120-00011;Sulfur weight;1;1;1;Weight;Standard;1%3BS-150120-00012;Sulfur weight;1;1;1;Weight;Standard;1
 * @param {string} [reasonTitle] - Text shown as title of accept prompt window
 * @param {string} [reasonRefType] - Reference type used to populate reason drop down. If none provided then only input box will be shown.
 * @param {string} [reasonPromptOption] - "Required Standard Reason" or "Optional Standard Reason" or "Required Free Text Reason" or "Optional Free Text Reason"
 */
DQC.acceptDQCViolation = function (sdcId, selectedDataItems, reasonTitle, reasonRefType, reasonPromptOption) {

    "use strict";

    var dataItemArr,
        i,
        dataItemKeyArr,
        keyId1s,
        paramListIds,
        paramListVersionIds,
        variantIds,
        dataSets,
        paramIds,
        paramTypes,
        replicateIds,
        acceptDQCProps,
        reasonForm;

    if (selectedDataItems === undefined || selectedDataItems === null) {
        throw new Error("Invalid selected data items: " + selectedDataItems);
    }

    if (sdcId === undefined || sdcId === null || sdcId === "") {
        throw new Error("SDC ID is missing");
    }

    if (selectedDataItems === "") {
        sapphire.alert("Select at least one item");
        return;
    }

    if (getChangesMade() === true) {
        sapphire.alert("Save changes first");
        return;
    }

    if (reasonTitle === undefined || reasonTitle === null || reasonTitle === "") {
        reasonTitle = "Accept DQC Violation";
    }

    if (reasonRefType === undefined || reasonRefType === null || reasonRefType === "") {
        reasonRefType = "";
    }

    if (reasonPromptOption === undefined || reasonPromptOption === null || reasonPromptOption === "") {
        reasonPromptOption = "Required Free Text Reason";
    }

    dataItemArr = selectedDataItems.split("%3B");
    keyId1s = "";
    paramListIds = "";
    paramListVersionIds = "";
    variantIds = "";
    dataSets = "";
    paramIds = "";
    paramTypes = "";
    replicateIds = "";
    for (i = 0; i < dataItemArr.length; i++) {
        dataItemKeyArr = dataItemArr[i].split(";");

        if (dataItemKeyArr.length === 8) {
            keyId1s += ";" + dataItemKeyArr[0];
            paramListIds += ";" + dataItemKeyArr[1];
            paramListVersionIds += ";" + dataItemKeyArr[2];
            variantIds += ";" + dataItemKeyArr[3];
            dataSets += ";" + dataItemKeyArr[4];
            paramIds += ";" + dataItemKeyArr[5];
            paramTypes += ";" + dataItemKeyArr[6];
            replicateIds += ";" + dataItemKeyArr[7];
        }
        else {
            throw new Error("Selected data items have unexpected number of keys");
        }
    }

    if (keyId1s.length > 0) {
        acceptDQCProps = {};
        acceptDQCProps.sdcid = sdcId;
        acceptDQCProps.keyid1 = keyId1s.substring(1);
        acceptDQCProps.paramlistid = paramListIds.substring(1);
        acceptDQCProps.paramlistversionid = paramListVersionIds.substring(1);
        acceptDQCProps.variantid = variantIds.substring(1);
        acceptDQCProps.dataset = dataSets.substring(1);
        acceptDQCProps.paramid = paramIds.substring(1);
        acceptDQCProps.paramtype = paramTypes.substring(1);
        acceptDQCProps.replicateid = replicateIds.substring(1);

        reasonForm = document.getElementById(DQC.reasonFormId);

        if (reasonForm !== null) {
            DQC.reasonFormParent.removeChild(reasonForm);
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
            {id: "acceptdqcjson", name: "acceptdqcjson", value: JSON.stringify(acceptDQCProps)}
        ], DQC.reasonFormParent);
        reasonForm.id = DQC.reasonFormId;

        getEsig("rc?command=page&page=StandardESigForm", DQC.reasonFormId, reasonRefType, reasonPromptOption, reasonTitle,
            sdcId, "DQC.acceptDQCButtonCb();", "DQC.acceptDQCCb",
            "Accept DQC Violation", "", "", "", "", "AcceptDQCViolation", "R");
    }
    else {
        throw new Error("Keys not found in selected data items");
    }
};

/**
 * Callback for Esig functionality. Does not do anything.
 */
DQC.acceptDQCButtonCb = function () {
    // Nada
};

/**
 * Call back function of getting accept notes.
 *
 * @param {string} acceptNotes - Notes provided by user
 */
DQC.acceptDQCCb = function (acceptNotes) {

    "use strict";

    var reasonForm,
        acceptDQCProps;

    if (acceptNotes === "") {
        sapphire.alert("Please provide a reason for accept");
    }
    else {
        reasonForm = document.getElementById(DQC.reasonFormId);
        acceptDQCProps = JSON.parse(reasonForm["acceptdqcjson"].value);
        acceptDQCProps.acceptnotes = acceptNotes;

        //noinspection JSUnresolvedVariable,JSUnresolvedFunction
        sapphire.ajax.callClass("com.softwarepoint.spc.ajax.AcceptDQCViolation", "DQC.acceptDQCCb2", acceptDQCProps, true, false);
    }

    DQC.reasonFormParent.removeChild(reasonForm);
};

/**
 * Reload data entry page after accepting
 */
DQC.acceptDQCCb2 = function (accepted) {

    "use strict";

    if (accepted === "Y") {
        if (document.rightframe !== undefined) {
            document.rightframe.sdiSubmitFormCommand("refresh", "frmDataEntry"); // Reload data entry page
        }
        else {
            sapphire.page.list.refresh(); // Reload list or maint page
        }
    }
};