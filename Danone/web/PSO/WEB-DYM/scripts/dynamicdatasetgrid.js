/*
 * Copyright (c) 2013 Software Point Oy.  All rights reserved.
 *
 * Project: DYNAMICMAINT
 *
 * This software is the proprietary information of Software Point Oy.
 * Use is subject to license terms.
 */

/*global top, $, sapphire, dynamicmaint, dynamicgrid, columnManager, GridHandler, confirm, cellFocus, cellKeyDown, cellContextMenu, cellMouseDown, cellMouseOver, cellMouseUp, cellAltMouseDown */

/**
 * @namespace Holds all DynamicMaintenance functionality
 */
var DYM = DYM || {};

/**
 * Dynamic dataset grid handling functionality
 *
 * $Author: amaire $
 * $Revision: 1.2 $
 * $Date: 2022/03/07 10:03:21 $
 *
 * @constructor
 */
DYM.DataSetGrid = function (varName, elementid) {

    "use strict";

    /**
     * Type definition for JSON parsed objects
     *
     * @typedef {object}
     * @property {object} events
     * @property {string} columntype
     * @property {object} fields
     * @property {number} indexrow
     * @property {number} indexcol
     * @property {string} datatypes
     * @property {string} datatypes__
     * @property {string} spec_target_target
     * @property {string} enteredtext
     * @property {string|undefined} enteredtext__
     * @property {string} releasedflag
     * @property {string} releasedflag__
     * @property {string} defaultvalue__
     * @property {number} usersequence__
     * @property {string} sdidataitemid
     * @property {string} dataentrypage
     * @property {string} readonlyrule
     * @property {string} s_datasetstatus
     * @property {string|undefined} __lockedby
     * @property {string} displayformat
     * @property {string} valuestatus
     * @property {string} entryreftypeid
     * @property {string} datatooltip
     * @property {string} approvalstep
     * @property {string} approvalflag
     * @property {string} approvalflag__
     * @property {string} availabilityflag
     * @property {string} availabilityflag__
     * @property {string} modby
     * @property {number} auditsequence
     * @property {string} sdidataid
     */

    var self,
        selectedDataItem,
        resizeTimer,
        dynamicgrid,
        cellTemplate,
        sdiworkitemRowTemplate,
        sdidataRowTemplate,
        sdidataitemRowTemplate,
        gridHandler,
        elementConfig;

    self = this;
    selectedDataItem = "";
    dynamicgrid = new DYM.Grid("ds" + varName, elementid);
    elementConfig = dynamicmaint.getFormConfig(elementid);

    function generateCellTemplate() {
        var sdiworkitemTrElem,
            sdidataTrElem,
            sdidataitemTrElem,
            tdElem,
            cellDiv,
            fields,
            i,
            columnid,
            columntype;

        cellTemplate = document.createDocumentFragment();
        tdElem = document.createElement("td");
        tdElem.className = "maintform_field_blue";
        tdElem.style.verticalAlign = "top";
        cellDiv = document.createElement("div");
        cellDiv.style.marginTop = "2px";
        tdElem.appendChild(cellDiv);
        cellTemplate.appendChild(tdElem);

        //workitem row
        sdiworkitemRowTemplate = document.createDocumentFragment();
        sdiworkitemTrElem = document.createElement("tr");
        sdiworkitemTrElem.style.height = "22px";

        sdidataRowTemplate = document.createDocumentFragment();
        sdidataTrElem = document.createElement("tr");
        sdidataTrElem.style.height = "22px";

        sdidataitemRowTemplate = document.createDocumentFragment();
        sdidataitemTrElem = document.createElement("tr");
        sdidataitemTrElem.style.height = "22px";

        //add checkbox field to sdiworkitem row
        tdElem = cellTemplate.cloneNode(true).firstChild;
        tdElem.style.textAlign = "center";

        sdiworkitemTrElem.appendChild(tdElem);

        fields = elementConfig.columns;

        for (i = 0; i < fields.length; i++) {
            columnid = fields[i].columnid;
            columntype = fields[i].columntype;
            if (columntype !== "hidden") {

                if (columnid.startsWith("sdiworkitem_")) {
                    sdiworkitemTrElem.appendChild(cellTemplate.cloneNode(true).firstChild);

                } else if (columnid.startsWith("sdidata_") || columnid.startsWith("approval_")) {
                    sdiworkitemTrElem.appendChild(cellTemplate.cloneNode(true).firstChild);
                    sdidataTrElem.appendChild(cellTemplate.cloneNode(true).firstChild);

                } else if (columnid.startsWith("sdidataitem_")) {
                    sdiworkitemTrElem.appendChild(cellTemplate.cloneNode(true).firstChild);
                    sdidataTrElem.appendChild(cellTemplate.cloneNode(true).firstChild);
                    sdidataitemTrElem.appendChild(cellTemplate.cloneNode(true).firstChild);

                } else {
                    sdiworkitemTrElem.appendChild(cellTemplate.cloneNode(true).firstChild);
                    sdidataTrElem.appendChild(cellTemplate.cloneNode(true).firstChild);
                    sdidataitemTrElem.appendChild(cellTemplate.cloneNode(true).firstChild);
                }
            }

        }

        sdiworkitemRowTemplate.appendChild(sdiworkitemTrElem);
        sdidataRowTemplate.appendChild(sdidataTrElem);
        sdidataitemRowTemplate.appendChild(sdidataitemTrElem);
    }

    generateCellTemplate();

    $(window).resize(function () {
        clearTimeout(resizeTimer);
        resizeTimer = setTimeout(function () {
            dynamicgrid.resizeGridWidth();
            dynamicgrid.resizeGridHeight();
        }, 100);
    });

    /**
     * Collect different spec limit types.
     *
     * @param {object} dataitemRow - data item row
     * @returns {object} spec limit types
     */
    function collectSpecLimitTypes(dataitemRow) {
        var key,
            limits;

        limits = {};
        for (key in dataitemRow) {
            if (dataitemRow.hasOwnProperty(key) && key.startsWith("spec_")) {
                key = key.substring(5);
                key = key.substring(0, key.indexOf("_"));
                limits[key] = true;
            }
        }
        return limits;
    }

    /**
     * Evaluates spec condition.
     *
     * The condition may be "Fail", "Warning", or "Pass" (or other defined by configuration).
     * After the condition, there may be a symbol like "&lt;" separated by pipe, so final return value
     * may be "Fail|&lt;&lt;".
     *
     * @param {string} resultIn - entered result
     * @param {object} dataitemRow - the DataItem row, containing also spec limits
     * @returns {string} condition
     */
    function evalCondition(resultIn, dataitemRow, isLiveLimitCheck) {

        var retval,
            limittype,
            i,
            datatype,
            spectarget,
            result,
            limittypes,
            targetlist,
            lowlimit,
            lowlimitOperator,
            highlimit,
            highlimitOperator,
            target,
            condition,
            dataitemspecCondition,
            dataitemspecLimittype;

        retval = "";
        datatype = dataitemRow.datatypes;
        spectarget = dataitemRow.spec_target_target;
        dataitemspecCondition = dataitemRow.sdidataitemspec_condition;
        dataitemspecLimittype = dataitemRow.sdidataitemspec_limittype;

        if (isLiveLimitCheck === undefined) {
            isLiveLimitCheck = true;
        }

        if (isLiveLimitCheck) {


            if (datatype === "N" || datatype === "NC") {
                result = Number(resultIn.replaceAll(",", "."));
                if (spectarget !== undefined) {
                    spectarget = spectarget.replaceAll(",", "."); //SimpleSpec only
                }
            }

            limittypes = collectSpecLimitTypes(dataitemRow);
            for (limittype in limittypes) {
                if (limittypes.hasOwnProperty(limittype)) {

                    lowlimit = dataitemRow["spec_" + limittype + "_low"];
                    lowlimitOperator = dataitemRow["spec_" + limittype + "_low_op"];
                    highlimit = dataitemRow["spec_" + limittype + "_high"];
                    highlimitOperator = dataitemRow["spec_" + limittype + "_high_op"];
                    target = dataitemRow["spec_" + limittype + "_target"];
                    condition = dataitemRow["spec_" + limittype + "_condition"];

                    if (lowlimit !== undefined && lowlimit !== "") {
                        lowlimit = Number(lowlimit.replaceAll(",", "."));
                    }
                    else {
                        lowlimit = NaN;
                    }

                    if (highlimit !== undefined && highlimit !== "") {
                        highlimit = Number(highlimit.replaceAll(",", "."));
                    }
                    else {
                        highlimit = NaN;
                    }

                    if (target === undefined) {
                        target = "";
                    }

                    if (condition === undefined) {
                        condition = "";
                    }

                    if ((datatype === "N" || datatype === "NC") && !((lowlimit === "" || isNaN(lowlimit)) && (highlimit === "" || isNaN(highlimit)))) {
                        if (((result > lowlimit && lowlimitOperator === ">") || (result >= lowlimit && lowlimitOperator === ">=") || isNaN(lowlimit)) && ((result < highlimit && highlimitOperator === "<") || (result <= highlimit && highlimitOperator === "<=") || isNaN(highlimit))) {
                            retval = condition;
                            if (spectarget !== undefined && spectarget !== "" && !isNaN(Number(spectarget))) {
                                if ((isLiveLimitCheck && result > Number(spectarget)) || limittype === "HighLimit3" || limittype === "HighLimit2" || limittype.indexOf("upper") === 0) {
                                    if (condition === "Fail") {
                                        retval += "|&gt;&gt;";
                                    }
                                    else if (condition === "Warning") {
                                        retval += "|&gt;";
                                    }
                                }
                                else if ((isLiveLimitCheck && result < Number(spectarget)) || limittype === "LowLimit3" || limittype === "LowLimit2" || limittype.indexOf("lower") === 0) {
                                    if (condition === "Fail") {
                                        retval += "|&lt;&lt;";
                                    }
                                    else if (condition === "Warning") {
                                        retval += "|&lt;";
                                    }
                                }
                            }

                        }
                        else if (result === target || resultIn === target) {
                            retval = condition;
                        }
                    }
                    else if (target !== "") {
                        targetlist = target.split(";");
                        for (i = 0; i < targetlist.length; i++) {
                            if (resultIn === targetlist[i]) {
                                retval = condition;
                                break;
                            }
                        }
                    }
                    if (retval !== "") {
                        break;
                    }
                }
            }
        }
        else {
            //Spec condition from database
            if (dataitemspecCondition !== undefined && dataitemspecLimittype !== undefined) {
                condition = dataitemspecCondition;
                limittype = dataitemspecLimittype.toLowerCase();
                retval = condition;
                if (limittype === "HighLimit3" || limittype === "HighLimit2" || limittype.indexOf("upper") === 0) {
                    if (condition === "Fail") {
                        retval += "|&gt;&gt;";
                    }
                    else if (condition === "Warning") {
                        retval += "|&gt;";
                    }
                }
                else if (limittype === "LowLimit3" || limittype === "LowLimit2" || limittype.indexOf("lower") === 0) {
                    if (condition === "Fail") {
                        retval += "|&lt;&lt;";
                    }
                    else if (condition === "Warning") {
                        retval += "|&lt;";
                    }
                }
            }
        }
        return retval;
    }

    /**
     * Runs live spec limit check.
     *
     * @param {string} dataitemRowId - data item row id
     */
    this.liveSpecLimitCheck = function (dataitemRowId) {
        var i,
            datasource,
            dataitemRow,
            condition,
            extraChars,
            bgColor,
            limitCell,
            result,
            isLiveDataEntry;

        datasource = dynamicmaint.getFormData("sdidataitem");
        isLiveDataEntry = true;

        for (i = 0; i < datasource.length; i++) {
            /*jslint nomen:true*/
            if (datasource[i] !== undefined && dataitemRowId === datasource[i].__rowid) {
                dataitemRow = datasource[i];
                break;
            }
        }

        result = dataitemRow.enteredtext__;
        if (result === undefined || result === "") {
            result = dataitemRow.enteredtext;
            isLiveDataEntry = false;
        }

        condition = "";

        if (result !== undefined && result !== "") {
            condition = evalCondition(result, dataitemRow, isLiveDataEntry);
        }

        extraChars = "&nbsp;&nbsp;&nbsp;&nbsp;";
        if (condition.indexOf("|") !== -1) {
            extraChars = condition.substring(condition.indexOf("|") + 1);
            condition = condition.substring(0, condition.indexOf("|"));
            if (extraChars === "") {
                extraChars = "&nbsp;&nbsp;&nbsp;&nbsp;";
            }
        }

        bgColor = "";
        if (condition === "Notification") {
            bgColor = "#a698ce";
        }
        else if (condition === "Warning") {
            bgColor = "yellow"; // simplespec uses "#efe4a9";
        }
        else if (condition === "Fail") {
            bgColor = "red"; // simplespec uses "#efaca9";
        }

        limitCell = document.getElementById(dataitemRowId + "_spec_limitcheck");
        if (limitCell) {
            limitCell.innerHTML = extraChars;
            limitCell.style.backgroundColor = bgColor;
        }

    };

    /**
     * Release/unrelease selected results.
     *
     * @param {boolean} doRelease - if true, release, otherwise unrelease
     */
    function switchReleasedFlag(doRelease) {
        var col,
            row,
            start,
            end,
            startElement,
            cellElementId,
            rowid,
            elementData,
            releasedflag,
            enteredtext,
            defaultvalue,
            datatypes,
            rownum,
            isLocked,
            rowData,
            startrow,
            endrow,
            cellElement,
            ddButton;

        start = Number(gridHandler.selectstartcol);
        end = Number(gridHandler.selectendcol);
        if (end === -2) {
            end = 0;
        }
        if (start > end) {
            start = gridHandler.selectendcol;
            end = gridHandler.selectstartcol;
        }

        if (doRelease) {
            dynamicmaint.setReleasesMade(true);
        } else {
            dynamicmaint.setUnreleasesMade(true);
        }

        for (col = start; col >= 0 && col <= end; col += 1) {
            startElement = gridHandler.cells[gridHandler.selectstartrow][col];

            if (startElement !== null) {

                startrow = gridHandler.selectstartrow;
                endrow = gridHandler.selectendrow;

                if (endrow === -2) {
                    endrow = startrow;
                }

                for (row = startrow; row <= endrow; row += 1) {
                    cellElement = gridHandler.cells[row][col];

                    cellElementId = cellElement.id;
                    rowid = cellElementId.substring(0, cellElementId.indexOf("_"));
                    elementData = dynamicmaint.getFormData("sdidataitem");

                    for (rownum = 0; rownum < elementData.length; rownum += 1) {
                        rowData = elementData[rownum];
                        /*jslint nomen:true*/
                        if (rowid === rowData.__rowid) {
                            releasedflag = rowData.releasedflag__;
                            if (releasedflag === undefined) {
                                releasedflag = rowData.releasedflag;
                            }
                            enteredtext = rowData.enteredtext__;
                            if (enteredtext === undefined) {
                                enteredtext = rowData.enteredtext;
                            }
                            if (enteredtext === undefined) {
                                enteredtext = "";
                            }
                            defaultvalue = rowData.defaultvalue__;
                            if (defaultvalue === undefined) {
                                defaultvalue = rowData.defaultvalue;
                            }
                            if (defaultvalue === undefined) {
                                defaultvalue = "";
                            }
                            datatypes = rowData.datatypes__;
                            if (datatypes === undefined) {
                                datatypes = rowData.datatypes;
                            }
                            if (datatypes === undefined) {
                                datatypes = "";
                            }
                            isLocked = (sapphire.util.dom.getAttribute(cellElement, "locked") === "Y");
                            break;
                        }
                    }
                    ddButton = document.getElementById(cellElementId + "_img");
                    if ((releasedflag === "N" || releasedflag === undefined) && doRelease && !isLocked) {
                        dynamicmaint.setChangedDataByRowId("sdidataitem", rowid, "releasedflag", "Y");
                        cellElement.style.fontStyle = "italic";
                        if (enteredtext === "" && defaultvalue !== "") {
                            cellElement.value = "";
                        }
                        cellElement.readOnly = true;
                        sapphire.util.dom.setAttribute(cellElement, "released", "Y");
                        if (ddButton) {
                            ddButton.disabled = true;
                        }

                    }
                    else if (releasedflag === "Y" && !doRelease && !isLocked) {
                        dynamicmaint.setChangedDataByRowId("sdidataitem", rowid, "releasedflag", "N");
                        cellElement.style.fontStyle = "normal";
                        if (enteredtext === "" && defaultvalue !== "") {
                            cellElement.value = defaultvalue;
                            cellElement.style.color = "grey";
                        }
                        if (datatypes !== "NC" && datatypes !== "V" && datatypes !== "S" && datatypes !== "TC" && datatypes !== "DC" && datatypes !== "OC") {
                            cellElement.readOnly = false;
                        }
                        if (datatypes !== "NC" && datatypes !== "TC" && datatypes !== "DC" && datatypes !== "OC") {
                            sapphire.util.dom.setAttribute(cellElement, "released", "N");
                        }
                        if (ddButton) {
                            ddButton.disabled = false;
                        }
                    }
                }
            }
        }
    }

    function getDataSetRowId(keyid1, keyid2, keyid3, paramlistid, paramlistversionid, variantid, dataset) {
        var rowId,
            sdiDataRows,
            i;

        sdiDataRows = dynamicmaint.getFormData("sdidata");
        for (i = 0; i < sdiDataRows.length; i++) {
            if (sdiDataRows[i].keyid1 === keyid1 && sdiDataRows[i].keyid2 === keyid2 && sdiDataRows[i].keyid3 === keyid3 &&
                sdiDataRows[i].paramlistid === paramlistid && sdiDataRows[i].paramlistversionid === paramlistversionid &&
                sdiDataRows[i].variantid === variantid && sdiDataRows[i].dataset === dataset) {
                rowId = sdiDataRows[i].__rowid;
                break;
            }
        }

        return rowId;
    }

    //noinspection JSUnusedGlobalSymbols
    /**
     * Marks the selected parameter list cancelled
     *
     * @param {boolean} doCancel - if false, uncancel
     */
    this.cancelParamList = function (doCancel) {
        var col,
            row,
            start,
            end,
            startElement,
            cellElementId,
            diRowid,
            dataitemData,
            dsRowid,
            datasetData,
            rownum,
            isLocked,
            rowData,
            startrow,
            endrow,
            cellElement,
            dataChanged;

        dataChanged = false;

        start = Number(gridHandler.selectstartcol);
        end = Number(gridHandler.selectendcol);
        if (end === -2) {
            end = 0;
        }
        if (start > end) {
            start = gridHandler.selectendcol;
            end = gridHandler.selectstartcol;
        }

        if (!confirm(dynamicmaint.msg_all_data_will_be_saved_proceed)) {
            return;
        }

        if (!dynamicmaint.preSave()) {
            return;
        }

        for (col = start; col >= 0 && col <= end; col += 1) {
            startElement = gridHandler.cells[gridHandler.selectstartrow][col];

            if (startElement !== null) {

                startrow = gridHandler.selectstartrow;
                endrow = gridHandler.selectendrow;

                if (endrow === -2) {
                    endrow = startrow;
                }

                datasetData = dynamicmaint.getFormData("sdidata");
                dataitemData = dynamicmaint.getFormData("sdidataitem");

                for (row = startrow; row <= endrow; row += 1) {
                    cellElement = gridHandler.cells[row][col];

                    cellElementId = cellElement.id;
                    diRowid = cellElementId.substring(0, cellElementId.indexOf("_"));

                    for (rownum = 0; rownum < dataitemData.length; rownum += 1) {
                        rowData = dataitemData[rownum];
                        /*jslint nomen:true*/
                        if (diRowid === rowData.__rowid) {
                            //dsRowid = rowData.__parentrowid;
                            dsRowid = getDataSetRowId(rowData.keyid1, rowData.keyid2, rowData.keyid3, rowData.paramlistid, rowData.paramlistversionid, rowData.variantid, rowData.dataset);

                            isLocked = (sapphire.util.dom.getAttribute(cellElement, "locked") === "Y");
                            break;
                        }
                    }
                    if (doCancel && !isLocked) {
                        dynamicmaint.setChangedDataByRowId("sdidata", dsRowid, "s_datasetstatus", "Cancelled");
                        dataChanged = true;
                    }
                    else if (!doCancel && !isLocked) {
                        dynamicmaint.setChangedDataByRowId("sdidata", dsRowid, "s_datasetstatus", "Initial");
                        dataChanged = true;
                    }
                }
            }
        }
        if (dataChanged) {
            dynamicmaint.save();
        }
    };

    function defineDataItemStyle(dataRow) {
        var valuestatus,
            calcexcludeflag,
            datatypes,
            cssClass;

        datatypes = dataRow.datatypes;
        if (datatypes === undefined) {
            datatypes = "";
        }
        valuestatus = dataRow.valuestatus;
        if (valuestatus === undefined) {
            valuestatus = "";
        }
        calcexcludeflag = dataRow.calcexcludeflag__;
        if (calcexcludeflag === undefined) {
            calcexcludeflag = dataRow.calcexcludeflag;
        }
        if (calcexcludeflag === undefined) {
            calcexcludeflag = "";
        }

        if (valuestatus !== "") {
            cssClass = "dataentrycell_error";
        } else if (calcexcludeflag === "Y") {
            cssClass = "dataentrycell_outlier";
        } else if (datatypes === "NC") {
            cssClass = "dataentrycell_calc";
        } else {
            cssClass = "dataentrycell_mandatory";
        }

        return cssClass;
    }

    //noinspection JSUnusedGlobalSymbols
    /**
     * Marks the selected parameter(s) as outlier(s)
     *
     * @param {boolean} doMarkOutlier - if false, clear outlier
     */
    this.markOutlier = function (doMarkOutlier) {
        var col,
            row,
            start,
            end,
            startElement,
            cellElementId,
            diRowid,
            dataitemData,
            rownum,
            isLocked,
            rowData,
            startrow,
            endrow,
            cellElement;

        start = Number(gridHandler.selectstartcol);
        end = Number(gridHandler.selectendcol);
        if (end === -2) {
            end = 0;
        }
        if (start > end) {
            start = gridHandler.selectendcol;
            end = gridHandler.selectstartcol;
        }

        for (col = start; col >= 0 && col <= end; col += 1) {
            startElement = gridHandler.cells[gridHandler.selectstartrow][col];

            if (startElement !== null) {

                startrow = gridHandler.selectstartrow;
                endrow = gridHandler.selectendrow;

                if (endrow === -2) {
                    endrow = startrow;
                }

                dataitemData = dynamicmaint.getFormData("sdidataitem");

                for (row = startrow; row <= endrow; row += 1) {
                    cellElement = gridHandler.cells[row][col];

                    cellElementId = cellElement.id;
                    diRowid = cellElementId.substring(0, cellElementId.indexOf("_"));

                    for (rownum = 0; rownum < dataitemData.length; rownum += 1) {
                        rowData = dataitemData[rownum];
                        /*jslint nomen:true*/
                        if (diRowid === rowData.__rowid) {
                            isLocked = (sapphire.util.dom.getAttribute(cellElement, "locked") === "Y");
                            break;
                        }
                    }
                    if (doMarkOutlier && !isLocked) {
                        dynamicmaint.setChangedDataByRowId("sdidataitem", diRowid, "calcexcludeflag", "Y");
                        cellElement.className = "dataentrycell_outlier";
                    }
                    else if (!doMarkOutlier && !isLocked) {
                        dynamicmaint.setChangedDataByRowId("sdidataitem", diRowid, "calcexcludeflag", "N");
                        cellElement.className = defineDataItemStyle(rowData);
                    }
                }
            }
        }
    };

    //noinspection JSUnusedGlobalSymbols
    /**
     * Release selected results.
     */
    this.release = function () {
        switchReleasedFlag(true);
    };

    //noinspection JSUnusedGlobalSymbols
    /**
     * Unrelease selected results.
     */
    this.unrelease = function () {
        switchReleasedFlag(false);
    };

    //noinspection JSUnusedGlobalSymbols
    /**
     * Accept default value as entered value.
     */
    this.acceptDefault = function () {
        var col,
            row,
            start,
            end,
            startelement,
            cellElementId,
            rowid,
            elementData,
            releasedflag,
            enteredtext,
            defaultvalue,
            rownum,
            isLocked,
            startrow,
            endrow,
            cellElement;

        start = Number(gridHandler.selectstartcol);
        end = Number(gridHandler.selectendcol);

        if (end === -2) {
            end = 0;
        }

        if (start > end) {
            start = gridHandler.selectendcol;
            end = gridHandler.selectstartcol;
        }

        for (col = start; col >= 0 && col <= end; col += 1) {
            startelement = gridHandler.cells[gridHandler.selectstartrow][col];

            if (startelement !== null) {

                startrow = gridHandler.selectstartrow;
                endrow = gridHandler.selectendrow;

                if (endrow === -2) {
                    endrow = startrow;
                }

                for (row = startrow; row <= endrow; row += 1) {
                    cellElement = gridHandler.cells[row][col];

                    cellElementId = cellElement.id;
                    rowid = cellElementId.substring(0, cellElementId.indexOf("_"));
                    elementData = dynamicmaint.getFormData("sdidataitem");

                    for (rownum = 0; rownum < elementData.length; rownum += 1) {
                        /*jslint nomen:true*/
                        if (rowid === elementData[rownum].__rowid) {
                            releasedflag = elementData[rownum].releasedflag__;
                            if (releasedflag === undefined) {
                                releasedflag = elementData[rownum].releasedflag;
                            }
                            enteredtext = elementData[rownum].enteredtext__;
                            if (enteredtext === undefined) {
                                enteredtext = elementData[rownum].enteredtext;
                            }
                            if (enteredtext === undefined) {
                                enteredtext = "";
                            }
                            defaultvalue = elementData[rownum].defaultvalue__;
                            if (defaultvalue === undefined) {
                                defaultvalue = elementData[rownum].defaultvalue;
                            }
                            if (defaultvalue === undefined) {
                                defaultvalue = "";
                            }
                            isLocked = (sapphire.util.dom.getAttribute(cellElement, "locked") === "Y");
                            break;
                        }
                    }
                    if (enteredtext === "" && defaultvalue !== "" && releasedflag === "N" && !isLocked) {
                        dynamicmaint.setChangedDataByRowId("sdidataitem", rowid, "enteredtext", defaultvalue);
                        cellElement.style.color = 'black';
                    }
                }
            }
        }
    };

    //noinspection JSUnusedGlobalSymbols
    /**
     * Calls LiveCalculation with Ajax. Callback function updates calculated values. Currently not used.
     */
    this.updateCalculatedParam = function () {
        var sdidataitems,
            props;

        sdidataitems = dynamicmaint.getFormData("sdidataitem");
        if (sdidataitems !== undefined) {
            props = {"sdidataitem": sdidataitems};
            sapphire.ajax.callClass(dynamicmaint.getAjaxPackage() + ".LiveCalculation",
                varName + ".updateCalculatedParamCallback", props, true, true);
        }
    };

    /**
     * Callback function for updateCalculatedParams function. Enters changed results to dataset element.
     *
     * @param {object} calcresults - calculated results
     */
    this.updateCalculatedParamCallback = function (calcresults) {
        var rowid,
            element;

        for (rowid in calcresults) {
            if (calcresults.hasOwnProperty(rowid)) {
                element = document.getElementById(rowid + "_displayvalue");
                if (element) {
                    element.value = calcresults[rowid];
                }
            }
        }
    };

    //noinspection JSUnusedGlobalSymbols
    /**
     * Delete selected dataset rows.
     */
    this.deleteSelectedDatasetRows = function () {
        var deleterowids;

        deleterowids = dynamicgrid.getSelectedRows();
        if (deleterowids === "") {
            return;
        }

        if (!confirm(dynamicmaint.msg_do_you_want_to_delete_selected_items)) {
            return;
        }

        dynamicmaint.removeDatasetRows(elementConfig.baselevel, deleterowids, false);
        self.repaintDatasetGrid();
        dynamicmaint.setDataChanged(true);
    };

    /**
     * This must be called when popup dataentry page is closed, because it has replaced the save function with its own.
     */
    function resetSaveFunction() {
        window.save = dynamicmaint.save;
        window.setESigReason = dynamicmaint.setESigReason;
    }

    /**
     * Opens data entry in a dialog.
     *
     * @param dataentryfield - data entry field that was double-clicked
     */
    this.popupDataentry = function (dataentryfield) {
        var i,
            fieldid,
            datarow,
            dataentrypage,
            releaseonsave,
            dataitems,
            sdidataitemid,
            keyid1,
            keyid2,
            keyid3,
            paramlistid,
            paramlistversionid,
            variantid,
            dataset,
            url,
            dialogObject,
            saveText,
            closeText,
            buttons,
            x,
            isNavigator;

        dataentrypage = dynamicmaint.getFormConfig(elementid).dataentrypage;
        releaseonsave = (dynamicmaint.getFormConfig(elementid).releaseonsave === "Y");
        dataitems = dynamicmaint.getFormData("sdidataitem");

        if (dataentrypage === "") {
            sapphire.alert(dynamicmaint.msg_dataentry_page_not_defined);
            return;
        }

        isNavigator = sapphire.navigator.isNavigator();

        fieldid = dataentryfield.id;
        for (i = 0; i < dataitems.length; i++) {
            /*jslint nomen:true*/
            if (fieldid.substring(0, fieldid.indexOf("_")) === dataitems[i].__rowid) {
                sdidataitemid = dataitems[i].sdidataitemid;
                //row is found, but is the sdidataitem saved? If not, the dataentry page cannot be opened
                if (sdidataitemid !== undefined && sdidataitemid !== "") {
                    datarow = dataitems[i];
                }
                else {
                    sapphire.alert(dynamicmaint.msg_save_first);
                }
                break;
            }
        }

        if (datarow !== undefined) {
            keyid1 = datarow.keyid1;
            keyid2 = datarow.keyid2;
            keyid3 = datarow.keyid3;
            paramlistid = datarow.paramlistid;
            paramlistversionid = datarow.paramlistversionid;
            variantid = datarow.variantid;
            dataset = datarow.dataset;

            //When opening inner dataentry page, you must of course use paramlistidLIST instead of paramlistid.
            url = dataentrypage +
            "&sdcid=" + dynamicmaint.getSdcid() +
            "&keyid1=" + keyid1 +
            "&keyid2=" + keyid2 +
            "&keyid3=" + keyid3 +
            "&paramlistidlist=" + paramlistid +
            "&paramlistversionidlist=" + paramlistversionid +
            "&variantidlist=" + variantid +
            "&datasetlist=" + dataset;


            buttons = {};
            saveText = dynamicmaint.title_save;
            if (dynamicmaint.getPageMode() === "edit") {
                if (releaseonsave) {
                    buttons[saveText] = 'saveAndRelease();';
                } else {
                    buttons[saveText] = 'save();';
                }
            }
            // Note that function save() must be tied to dynamicmaint.save() again,
            // because the dataentry popup window replaces it with its own save function!
            // Also refresh results after the popup page is closed.
            closeText = dynamicmaint.title_close;
            if (isNavigator) {
                buttons[closeText] = 'var dialognum=top.sapphire.ui.dialog.dialogCount-1; ' +
                'if (top.document.getElementById(\"dlg_frame\"+dialognum).contentWindow.getChangesMade() ' +
                '&& !confirm(\"' + dynamicmaint.msg_you_have_unsaved_modifications_continue + '\")) return;' +
                'sapphire.ui.dialog.close(dialognum);' +
                    //'save = function() {dynamicmaint.save();};' +
                'save = sapphire.page.getTop().pageframe.dynamicmaint.save;' +
                'setESigReason = sapphire.page.getTop().pageframe.dynamicmaint.setESigReason;' +
                'sapphire.page.getTop().pageframe.' + varName + '.reloadResults();';
            } else {
                buttons[closeText] = 'var dialognum=top.sapphire.ui.dialog.dialogCount-1; ' +
                'if (top.document.getElementById(\"dlg_frame\"+dialognum).contentWindow.getChangesMade() ' +
                '&& !confirm(\"' + dynamicmaint.msg_you_have_unsaved_modifications_continue + '\")) return;' +
                'sapphire.ui.dialog.close(dialognum);' +
                    //'save = function() {dynamicmaint.save();};' +
                'save = sapphire.page.getTop().dynamicmaint.save;' +
                'setESigReason = dynamicmaint.setESigReason;' +
                'sapphire.page.getTop().' + varName + '.reloadResults();';
            }

            //width = 800, height = 500
            dialogObject = sapphire.ui.dialog.open(dynamicmaint.title_dataentry, url, true, 800, 500, buttons, null, true);
            // Then mess up the X in the left corner of the dialog div
            x = dialogObject.ownerDocument.getElementById('dlgClose' + (top.sapphire.ui.dialog.dialogCount - 1));
            if (x) {
                if (isNavigator) {
                    x.onclick = function () {
                        var dialognum = top.sapphire.ui.dialog.dialogCount - 1;
                        if (top.document.getElementById("dlg_frame" + dialognum).contentWindow.getChangesMade() && !confirm(dynamicmaint.msg_you_have_unsaved_modifications_continue)) {
                            return;
                        }
                        sapphire.ui.dialog.close(dialognum);
                        resetSaveFunction();
                        sapphire.page.getTop().window[varName].reloadResults();
                    };
                } else {
                    x.onclick = function () {
                        var dialognum = top.sapphire.ui.dialog.dialogCount - 1;
                        if (top.document.getElementById("dlg_frame" + dialognum).contentWindow.getChangesMade() && !confirm(dynamicmaint.msg_you_have_unsaved_modifications_continue)) {
                            return;
                        }
                        sapphire.ui.dialog.close(dialognum);
                        resetSaveFunction();
                        sapphire.page.getTop().window[varName].reloadResults();
                    };
                }
            }
        }
    };

    /**
     * After results have been changed via Data Entry popup dialog, they must be refreshed
     * onto the dataset grid. This function fetches changed data from database. The data
     * is then passed to callback function.
     */
    this.reloadResults = function () {
        var props,
            specs,
            specid,
            specversionid;

        specs = dynamicmaint.getFormData("sdispec");
        if (specs !== undefined && specs.length > 0) {
            specid = specs[0]["specid"];
            specversionid = specs[0]["specversionid"];
        }
        else {
            specid = "";
            specversionid = "";
        }

        props = {
            "sdcid": dynamicmaint.getSdcid(),
            "keyid1": dynamicmaint.getSelectedIds(),
            "formconfig": dynamicmaint.getFormConfig(),
            "specid": specid,
            "specversionid": specversionid,
            "datasetelementid": elementid,
            "pageid": sapphire.page.name
        };
        sapphire.ajax.callClass(dynamicmaint.getAjaxPackage() + ".ReloadResults",
            varName + ".reloadResultsCallback", props, true, false);
    };

    //var changeBgColorToNormal = function (rowId, originalBgColor) {
    //    setTimeout(function () {
    //        var element = document.getElementById(rowId + '_displayvalue');
    //        if (element) {
    //            element.style.backgroundColor = originalBgColor;
    //        }
    //    }, 500);
    //};

    /**
     * Updates changed result data onto result grid.
     *
     * @param {Array} sdidataChanged - changed sdidata rows
     * @param {Array} sdidataitemChanged - changed sdidataitem rows
     * @param {Array} sdidataapprovalChanged - changed approval rows
     */
    this.reloadResultsCallback = function (sdidataChanged, sdidataitemChanged, sdidataapprovalChanged) {

        var i,
            j,
            sdidata,
            sdidataid,
            sdidataitem,
            sdidataapproval,
            approvalKey,
            sdidataitemid;

        sdidata = dynamicmaint.getFormData("sdidata");
        for (i = 0; i < sdidataChanged.length; i++) {
            sdidataid = sdidataChanged[i].sdidataid;
            for (j = 0; j < sdidata.length; j++) {
                if (sdidata[j].sdidataid === sdidataid) {
                    /*jslint nomen:true*/
                    if (sdidataChanged[i].auditsequence !== sdidata[j].auditsequence) {
                        sdidataChanged[i].__rowid = sdidata[j].__rowid;
                        sdidataChanged[i].__paramlistsinotherworkitems = sdidata[j].__paramlistsinotherworkitems;
                        sdidataChanged[i].__paramlistsinotherworkitemstxt = sdidata[j].__paramlistsinotherworkitemstxt;
                        sdidataChanged[i].__parentworkitemid = sdidata[j].__parentworkitemid;
                        sdidataChanged[i].__parentworkiteminstance = sdidata[j].__parentworkiteminstance;
                        sdidata[j] = sdidataChanged[i];
                    }
                    break;
                }
            }
        }

        sdidataitem = dynamicmaint.getFormData("sdidataitem");
        for (i = 0; i < sdidataitemChanged.length; i++) {
            sdidataitemid = sdidataitemChanged[i].sdidataitemid;
            for (j = 0; j < sdidataitem.length; j++) {
                if (sdidataitem[j].sdidataitemid === sdidataitemid) {
                    if (sdidataitemChanged[i].auditsequence !== sdidataitem[j].auditsequence) {
                        sdidataitemChanged[i].__rowid = sdidataitem[j].__rowid;
                        sdidataitem[j] = sdidataitemChanged[i];
                    }
                    break;
                }
            }
        }

        sdidataapproval = dynamicmaint.getFormData("sdidataapproval");
        for (i = 0; i < sdidataapprovalChanged.length; i++) {
            approvalKey = sdidataapprovalChanged[i].sdcid + ";" + sdidataapprovalChanged[i].keyid1 + ";" + sdidataapprovalChanged[i].keyid2 + ";" +
            sdidataapprovalChanged[i].keyid3 + ";" + sdidataapprovalChanged[i].paramlistid + ";" + sdidataapprovalChanged[i].paramlistversionid + ";" +
            sdidataapprovalChanged[i].variantid + ";" + sdidataapprovalChanged[i].dataset + ";" + sdidataapprovalChanged[i].paramid + ";" +
            sdidataapprovalChanged[i].paramtype + ";" + sdidataapprovalChanged[i].replicateid + ";" + sdidataapprovalChanged[i].approvalstep;
            for (j = 0; j < sdidataapproval.length; j++) {
                if (sdidataapproval[j].sdcid + ";" + sdidataapprovalChanged[i].keyid1 + ";" + sdidataapprovalChanged[i].keyid2 + ";" +
                    sdidataapproval[j].keyid3 + ";" + sdidataapproval[j].paramlistid + ";" + sdidataapproval[j].paramlistversionid + ";" +
                    sdidataapproval[j].variantid + ";" + sdidataapproval[j].dataset + ";" + sdidataapproval[j].paramid + ";" +
                    sdidataapproval[j].paramtype + ";" + sdidataapproval[j].replicateid + ";" + sdidataapproval[j].approvalstep === approvalKey) {
                    if (sdidataapprovalChanged[i].auditsequence !== sdidataapproval[j].auditsequence) {
                        sdidataapprovalChanged[i].__rowid = sdidataapproval[j].__rowid;
                        sdidataapproval[j] = sdidataapprovalChanged[i];
                    }
                    break;
                }
            }
        }

        self.repaintDatasetGrid(elementid);
    };

    /**
     * Draw single cell and its content element to data set grid.
     *
     * @param {object} trElem - table row
     * @param {number} colNum - column number in the row
     * @param {string} datasource - data source name
     * @param {object} fieldConfig - field configuration
     * @param {object} datarow - data collection
     * @param {string} columnid - column id
     * @param {number} rownum - row number
     * @param {string} rowLockedby - data set locked by
     * @param {string} rowId - row id
     * @param {boolean} elementReadonly - element is read-only
     * @param {number} tabIndex - tab index
     * @param {string} datasetstatus - is the data set cancelled?
     * @param {string} availabilityFlag - if N, a result cannot be entered
     */
    function drawDatasetField(trElem, colNum, datasource, fieldConfig, datarow, columnid, rownum, rowLockedby, rowId, elementReadonly, tabIndex, datasetstatus, availabilityFlag) {
        var isReadonly,
            tdElem,
            cellDiv,
            inputsize,
            datatooltip,
            value,
            rowspan,
            tempcolumnid,
            dataentryColumnObj,
            columnReadOnly,
            columnReadOnlyRule;

        inputsize = fieldConfig.inputsize;
        datatooltip = fieldConfig.datatooltip;

        value = datarow[columnid + "__"];
        if (value === undefined) {
            value = datarow[columnid];
        }
        if (value === undefined) {
            value = "";
        }
        /*jslint nomen:true*/

        if (datasource === "sdiworkitem") {
            datasetstatus = "";
        }

        rowspan = datarow.__rowspan;
        if (rowspan === undefined) {
            rowspan = 1;
        }

        //extra handling for text limit values; if high or low limit is not present but target value is, show target value
        if (columnid.startsWith("spec") && (columnid.endsWith("_high") || columnid.endsWith("_low")) && value === "") {
            tempcolumnid = columnid;
            if (columnid.endsWith("_high")) {
                tempcolumnid = columnid.substring(0, columnid.length - 5) + "_target";
            }
            if (columnid.endsWith("_low")) {
                tempcolumnid = columnid.substring(0, columnid.length - 4) + "_target";
            }

            value = datarow[tempcolumnid];
            if (value !== undefined && value !== "") {
                columnid = tempcolumnid;
            }
        }

        isReadonly = (rowLockedby !== "" || elementReadonly || availabilityFlag === "N");

        tdElem = trElem.childNodes[colNum];
        tdElem.name = rowId;
        cellDiv = tdElem.firstChild;

        columnManager.init(rownum, datasource);

        if (datasource === "sdidataitem" && columnid === "displayvalue") {

            columnReadOnly = false;
            columnReadOnlyRule = fieldConfig.readonlyrule;
            if (columnReadOnlyRule !== undefined && columnReadOnlyRule !== "") {
                try {
                    columnReadOnlyRule = dynamicmaint.replaceVar(columnReadOnlyRule, datarow);
                    columnReadOnly = eval(columnReadOnlyRule);
                } catch (err) {
                }
            }

            if (datarow.enteredtext__ !== undefined) {
                value = datarow.enteredtext__;
            }
            dataentryColumnObj = columnManager.dataentryColumnObj(datarow, value, inputsize, (isReadonly || columnReadOnly),
                elementid, tabIndex, datasetstatus, (rowLockedby !== ""), window[varName], elementConfig.popuptrigger);
            cellDiv.appendChild(dataentryColumnObj);

            //cellDiv.style.width = dataentryColumnObj.offsetWidth + 2;

            if (datasetstatus === "Completed") {
                cellDiv.parentElement.style.backgroundColor = "#CFE9CF";
            }
            if (datasetstatus === "Cancelled") {
                cellDiv.parentElement.style.backgroundColor = "#E9CFCF";
            }
            if (datasetstatus === "Released") {
                cellDiv.parentElement.style.backgroundColor = "#E9E9CF";
            }
            if (availabilityFlag === "N") {
                cellDiv.parentElement.style.backgroundColor = "#E0E0E0";
            }
        }
        else {
            columnManager.createObject(elementid, fieldConfig, datarow, cellDiv, tabIndex, isReadonly, columnid);
        }

        if (datatooltip !== undefined && datatooltip !== "") {
            cellDiv.title = dynamicmaint.replaceVar(datatooltip, datarow);
        }

        if (rowspan !== undefined && rowspan !== 1) {
            tdElem.rowSpan = rowspan;
        }
    }

    /**
     * Draw approval checkboxes.
     *
     * @param {object} trElem - table row element
     * @param {number} colNum - column number
     * @param {object} approvalDataRow - approval data row
     * @param {object} sdidataRow - sdidata data row
     * @param {number} rownum - row number
     * @param {number} rowSpan - row span
     */
    function drawApproval(trElem, colNum, approvalDataRow, sdidataRow, rownum, rowSpan) {
        var tdElem,
            tdDiv,
            cbPass,
            cbFail,
            approvalFlag,
            approvalRole,
            approvalUser,
            userRoles,
            datasetStatus,
            hasRole,
            i,
            img,
            marginSpan;

        tdElem = trElem.childNodes[colNum];
        tdElem.rowSpan = rowSpan;
        tdDiv = tdElem.firstChild;

        approvalFlag = approvalDataRow.approvalflag__;
        approvalUser = "";
        if (approvalFlag === undefined) {
            approvalFlag = approvalDataRow.approvalflag;
            approvalUser = approvalDataRow.modby;
        }
        if (approvalFlag === undefined) {
            approvalFlag = "U";
        }
        datasetStatus = sdidataRow.s_datasetstatus;
        approvalRole = approvalDataRow.roleid;
        hasRole = false;
        userRoles = sapphire.connection.sysUserRoleList.split(";");
        for (i = 0; i < userRoles.length; i++) {
            if (userRoles[i] === approvalRole) {
                hasRole = true;
                break;
            }
        }
        marginSpan = document.createElement("span");
        marginSpan.innerHTML = "&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;";
        tdDiv.appendChild(marginSpan);

        cbPass = document.createElement("input");
        cbPass.type = "checkbox";
        cbPass.name = "approval_pass";
        tdDiv.appendChild(cbPass);
        if (approvalFlag === "P") {
            cbPass.checked = true;
        }
        if (!hasRole || (datasetStatus !== "Released" && datasetStatus !== "Completed")) {
            cbPass.disabled = true;
        }
        else {
            sapphire.events.attachEvent(cbPass, "onclick", function () {
                dynamicmaint.setChangedData("sdidataapproval", rownum, "approvalflag", (cbPass.checked ? "P" : "U"), true);
                if (cbPass.checked) {
                    cbFail.checked = false;
                }
            });
        }

        cbFail = document.createElement("input");
        cbFail.type = "checkbox";
        cbFail.name = "approval_reject";
        tdDiv.appendChild(cbFail);
        if (approvalFlag === "F") {
            cbFail.checked = true;
        }
        if (!hasRole || (datasetStatus !== "Released" && datasetStatus !== "Completed")) {
            cbFail.disabled = true;
        }
        else {
            sapphire.events.attachEvent(cbFail, "onclick", function () {
                dynamicmaint.setChangedData("sdidataapproval", rownum, "approvalflag", (cbPass.checked ? "F" : "U"), true);
                if (cbFail.checked) {
                    cbPass.checked = false;
                }
            });
        }
        if (approvalFlag === "P") {
            img = document.createElement("img");
            img.src = "WEB-CORE/gwt/gwtdataentry/images/ItemPass.gif";
            img.title = dynamicmaint.title_reviewed_by + " " + approvalUser;
            tdDiv.appendChild(img);
        } else if (approvalFlag === "F") {
            img = document.createElement("img");
            img.src = "WEB-CORE/gwt/gwtdataentry/images/ItemFail.gif";
            img.title = dynamicmaint.title_reviewed_by + " " + approvalUser;
            tdDiv.appendChild(img);
        }

    }

    //noinspection JSUnusedGlobalSymbols
    /**
     * Mark dataset row as approved or rejected.
     *
     * @param {boolean} doApprove - if true, approve, otherwise reject
     */
    this.approve = function (doApprove) {
        var i,
            cbName,
            checkboxes;

        cbName = doApprove ? "approval_pass" : "approval_reject";

        checkboxes = document.getElementsByTagName("input");
        for (i = 0; i < checkboxes.length; i++) {
            if ((checkboxes[i].name === cbName || sapphire.util.dom.getAttribute(checkboxes[i], "submitName") === cbName) && !checkboxes[i].disabled) {
                checkboxes[i].checked = true;
                sapphire.events.fireEvent(checkboxes[i], "onclick");
            }
        }
    };

    /**
     * Draw a line to dynamicdatasetgrid table.
     *
     * This is a multi-level table having rowspan for sdiworkitem, sdidata, and sdidataitem rows.
     *
     * @param {boolean} isCheckboxRow - if true, checkbox is added in the beginning of the row
     * @param {object} trElemSdiworkitem - sdiworkitem row
     * @param {object} trElemSdidata - sdidata row
     * @param {object} trElemSdidataitem
     * @param {object} sdiworkitemRow - value collection of sdiworkitem row
     * @param {object} sdidataRow - value collection of sdidata row
     * @param {object} sdidataitemRow - value collection of sdidataitem row
     * @param {object} sdidataapprovalRow - value collection of sdidataapproval
     * @param {boolean} skipSdiworkitem  - if this is NOT the first sdidata row in the sdiworkitem, skip sdiworkitem fields (because of rowspan)
     * @param {boolean} skipSdidata - if this is NOT the first sdidataitem row in the sdidata, skip sdidata fields (because of rowspan)
     * @param {object} cells - cell collection for filldown etc.
     * @param {boolean} elementReadonly - true if element is read-only by rule
     */
    function drawDatasetRow(isCheckboxRow, trElemSdiworkitem, trElemSdidata, trElemSdidataitem, sdiworkitemRow, sdidataRow, sdidataitemRow, sdidataapprovalRow, skipSdiworkitem, skipSdidata, cells, elementReadonly) {
        var trElem,
            datasource,
            datarow,
            rownum,
            tabIndex,
            i,
            skipCell,
            tablerow,
            fields,
            rowLockedby,
            datasetstatus,
            availabilityFlag,
            columnid,
            columntype,
            rowId,
            fieldReadOnly,
            rowSpan,
            colnum;

        tabIndex = 101;
        colnum = isCheckboxRow ? 1 : 0;

        tablerow = cells.length;
        cells[tablerow] = [];

        fields = elementConfig.columns;

        datasetstatus = "";
        availabilityFlag = "";
        if (sdidataRow !== null) {
            /*jslint nomen:true*/
            rowLockedby = sdidataRow.__lockedby;
            datasetstatus = sdidataRow.s_datasetstatus;
            availabilityFlag = sdidataRow.availabilityflag;
        }

        if (rowLockedby === undefined) {
            rowLockedby = "";
        }

        for (i = 0; i < fields.length; i++) {
            columnid = fields[i].columnid;
            columntype = fields[i].columntype;
            skipCell = false;
            fieldReadOnly = false;    //****************

            if (columnid.startsWith("sdiworkitem_")) {
                columnid = columnid.substring(12);
                datasource = "sdiworkitem";
                datarow = sdiworkitemRow;
                trElem = trElemSdiworkitem;
                /*jslint nomen:true*/
                rownum = datarow.__rowid.substring(datasource.length);
                if (columntype === "input" || columntype === "lookup" || columntype === "datelookup") {
                    cells[tablerow][cells[tablerow].length] = datasource + rownum + "_" + columnid;
                }

                if (skipSdiworkitem || skipSdidata) {
                    skipCell = true;
                }
            }
            else if (columnid.startsWith("sdidata_") && sdidataRow !== null) {
                columnid = columnid.substring(8);
                datasource = "sdidata";
                datarow = sdidataRow;
                trElem = trElemSdidata;
                rownum = datarow.__rowid.substring(datasource.length);
                if (columntype === "input" || columntype === "lookup" || columntype === "datelookup") {
                    cells[tablerow][cells[tablerow].length] = datasource + rownum + "_" + columnid;
                }

                if (skipSdidata) {
                    skipCell = true;
                }

            }
            else if (columnid.startsWith("sdidataitem_") && sdidataitemRow !== null) {
                columnid = columnid.substring(12);
                datasource = "sdidataitem";
                datarow = sdidataitemRow;
                trElem = trElemSdidataitem;
                rownum = datarow.__rowid.substring(datasource.length);
                if (columntype === "input" || columntype === "lookup" || columntype === "datelookup") {
                    cells[tablerow][cells[tablerow].length] = datasource + rownum + "_" + columnid;
                }

            }
            else if (columnid.startsWith("approval_")) {
                trElem = trElemSdidata;
                if (sdidataapprovalRow !== null) {
                    if (columntype !== "hidden") {
                        columntype = "approval";
                    }
                    columnid = columnid.substring(9);
                    datasource = "sdidataapproval";
                    datarow = sdidataapprovalRow;
                    rownum = datarow.__rowid.substring(datasource.length);
                }
                else {
                    datasource = "";
                    if (columntype !== "hidden") {
                        fieldReadOnly = true;
                    }
                    datarow = {"__rowid": ""};
                    if (sdidataRow !== null) {
                        datarow.__rowspan = sdidataRow.__rowspan;
                    } else {
                        datarow.__rowspan = 1;
                    }
                    rownum = "";
                }
                if (skipSdidata) {
                    skipCell = true;
                }
            }
            else {
                datasource = "";
                if (columntype !== "hidden") {
                    fieldReadOnly = true;
                }
                datarow = {"__rowid": ""};
                trElem = trElemSdidataitem;
                rownum = "";
            }

            rowId = sdiworkitemRow.__rowid + "_td";

            if (columntype !== "hidden" && !skipCell) {
                if (columntype !== "approval") {
                    drawDatasetField(trElem, colnum, datasource, fields[i], datarow, columnid, rownum, rowLockedby, rowId, (elementReadonly || fieldReadOnly), tabIndex, datasetstatus, availabilityFlag);
                }
                else {
                    rowSpan = sdidataRow.__rowspan;
                    if (rowSpan === undefined) {
                        rowSpan = 1;
                    }
                    drawApproval(trElem, colnum, sdidataapprovalRow, sdidataRow, rownum, rowSpan);
                }
                colnum += 1;
                tabIndex += 1;
            }

        }

        if (cells[tablerow].length === 0) {
            cells.splice(-1, 1); //remove the last row if it is empty
        }
    }

    /**
     * Get userid of the user who has locked at least one of sdiworkitem's sdidata rows, or empty String if the row is not locked.
     *
     * @param {object} workitemRow - workitem row containing sdidata rows
     * @returns {string} Locked by
     */
    function getRowLockedBy(workitemRow) {
        var i,
            retval,
            lockedby,
            sdidataRows;

        retval = "";
        /*jslint nomen:true*/
        sdidataRows = workitemRow.__sdidata;
        if (sdidataRows !== undefined) {
            for (i = 0; i < sdidataRows.length; i++) {
                lockedby = sdidataRows[i].__lockedby;
                if (lockedby !== undefined && lockedby !== "") {
                    retval = lockedby;
                    break;
                }
            }
        }
        return retval;
    }

    function attachCheckboxClickEvent(checkbox) {
        sapphire.events.attachEvent(checkbox, "click", function () {
            dynamicgrid.selectRow(checkbox);
        });
    }

    /**
     * Draws dataset table.
     *
     * @param {object} sdidataGroup - SDIDataGroup object
     * @param {boolean} appendRows - if true, rows are appended (edit existing GridHandler)
     */
    function drawDatasetTable(sdidataGroup, appendRows) {

        var i,
            j,
            k,
            x,
            table,
            tbody,
            trElemSdiworkitem,
            trElemSdidata,
            trElemSdidataitem,
            tdElem,
            cellDiv,
            rowid,
            rowLockedBy,
            sdiworkitemRow,
            sdidataRow,
            sdidataitemRow,
            sdidataApprovalRow,
            datasetRownum,
            dataitemRownum,
            elementIsReadonly,
            cells,
            lockedtitle,
            sdidataitems,
            datarowid,
            checkbox,
            buttonDiv,
            isCheckboxRow;

        elementIsReadonly = (dynamicmaint.evalRule(elementConfig.readonlyrule) || (dynamicmaint.getPageMode() !== "add" && dynamicmaint.getPageMode() !== "edit"));

        cells = []; //object where to collect grid handler cells

        table = document.getElementById(elementid + "_table");
        if (!table) {
            table = document.createElement("table");
            table.id = elementid + "_table";
            table.cellPadding = 0;
            table.cellSpacing = 0;
            table.style.borderCollapse = "collapse";
            document.getElementById(elementid + "_tablediv").appendChild(table);
        }
        tbody = table.firstChild;
        if (!tbody) {
            tbody = document.createElement("tbody");
            table.appendChild(tbody);
        }

        for (i = 0; i < sdidataGroup.length; i++) {
            /*jslint nomen:true*/
            trElemSdiworkitem = sdiworkitemRowTemplate.cloneNode(true).firstChild;
            trElemSdiworkitem.id = sdidataGroup[i].__rowid;
            tbody.appendChild(trElemSdiworkitem);

            trElemSdidata = trElemSdiworkitem;
            trElemSdidataitem = trElemSdiworkitem;

            //checkbox column
            tdElem = trElemSdiworkitem.firstChild;
            cellDiv = tdElem.firstChild;

            rowid = sdidataGroup[i].__rowid;
            rowLockedBy = getRowLockedBy(sdidataGroup[i]);

            if (rowLockedBy !== "") {
                lockedtitle = dynamicmaint.msg_lockedby + " " + rowLockedBy;
                cellDiv.innerHTML = "<img title='" + lockedtitle + "' src='WEB-CORE/elements/images/locked.gif'/>";
            }
            else if ((dynamicmaint.getPageMode() !== "add" && dynamicmaint.getPageMode() !== "edit") || elementIsReadonly) {
                cellDiv.innerHTML = "&nbsp;";
            }
            else {
                checkbox = document.createElement("input");
                checkbox.type = "checkbox";
                checkbox.id = rowid + "_selector";
                checkbox.name = elementid + "_selector";
                cellDiv.appendChild(checkbox);
                attachCheckboxClickEvent(checkbox);
            }
            if (sdidataGroup[i].__rowspan !== null) {
                tdElem.rowSpan = sdidataGroup[i].__rowspan;
            }
            isCheckboxRow = true;

            sdiworkitemRow = sdidataGroup[i];
            datasetRownum = 0;
            for (j = 0; j < sdidataGroup[i].__sdidata.length; j++) {
                if (j > 0) {
                    trElemSdidata = sdidataRowTemplate.cloneNode(true).firstChild;
                    trElemSdidataitem = trElemSdidata;
                    tbody.appendChild(trElemSdidata);
                    isCheckboxRow = false;
                }
                sdidataRow = sdidataGroup[i].__sdidata[j];

                sdidataApprovalRow = null;
                if (sdidataGroup[i].__sdidata[j].__sdidataapproval !== undefined && sdidataGroup[i].__sdidata[j].__sdidataapproval.length !== undefined && sdidataGroup[i].__sdidata[j].__sdidataapproval.length > 0) {
                    sdidataApprovalRow = sdidataGroup[i].__sdidata[j].__sdidataapproval[0];
                }

                dataitemRownum = 0;
                for (k = 0; k < sdidataGroup[i].__sdidata[j].__sdidataitem.length; k += 1) {
                    if (k > 0) {
                        trElemSdidataitem = sdidataitemRowTemplate.cloneNode(true).firstChild;
                        tbody.appendChild(trElemSdidataitem);
                        isCheckboxRow = false;
                    }
                    sdidataitemRow = sdidataGroup[i].__sdidata[j].__sdidataitem[k];

                    drawDatasetRow(isCheckboxRow, trElemSdiworkitem, trElemSdidata, trElemSdidataitem, sdiworkitemRow, sdidataRow, sdidataitemRow, sdidataApprovalRow,
                        (j > 0), (k > 0), cells, elementIsReadonly);
                }

                if (sdidataGroup[i].__sdidata[j].__sdidataitem.length === 0) {
                    drawDatasetRow(isCheckboxRow, trElemSdiworkitem, trElemSdidata, trElemSdidataitem, sdiworkitemRow, sdidataRow, null, sdidataApprovalRow,
                        (j > 0), false, cells, elementIsReadonly);
                }
            }
            if (sdidataGroup[i].__sdidata.length === 0) {
                drawDatasetRow(isCheckboxRow, trElemSdiworkitem, trElemSdidata, trElemSdidataitem, sdiworkitemRow, null, null, null,
                    false, false, cells, elementIsReadonly);
            }
        }

        //check spec limits
        sdidataitems = dynamicmaint.getFormData("sdidataitem");
        if (sdidataitems !== undefined) {
            for (x = 0; x < sdidataitems.length; x += 1) {
                if (sdidataitems[x] !== undefined) {
                    datarowid = sdidataitems[x].__rowid;
                    self.liveSpecLimitCheck(datarowid);
                }
            }
        }

        if ((dynamicmaint.getPageMode() === "add" || dynamicmaint.getPageMode() === "edit") && !elementIsReadonly) {
            dynamicgrid.addFooterRow();

            if (appendRows) {
                gridHandler.appendRow(cells, document);
            } else {
                gridHandler = new GridHandler(cells, elementid + "menu1", elementid, -1, -1, elementid + "menu1shadow", elementid + "menu1selectblocker", true);
            }
        }

        //hide buttons if read-only mode
        buttonDiv = document.getElementById(elementid + "_buttondiv");
        if (buttonDiv) {
            if (elementIsReadonly || dynamicmaint.getPageMode() === "view") {
                buttonDiv.style.display = "none";
            } else {
                buttonDiv.style.display = "block";
            }
        }

        dynamicgrid.resizeGridWidth();
        dynamicgrid.resizeGridHeight();
    }

    /**
     * Repaints dataset grid.
     *
     * @param {string=} focusFieldId
     */
    this.repaintDatasetGrid = function (focusFieldId) {
        var sdidataGroup,
            focusField,
            titleNum;

        dynamicgrid.clearTable();
        sdidataGroup = dynamicmaint.generateDatasetObjects(elementConfig.baselevel);
        drawDatasetTable(sdidataGroup, false);

        if (focusFieldId !== null && focusFieldId !== "") {
            focusField = document.getElementById(focusFieldId);
            if (focusField) {
                focusField.focus();
            }
        }

        //update line count in tab header
        titleNum = document.getElementById(elementid + "_tabtitle");
        if (titleNum) {
            titleNum.innerHTML = " (" + dynamicmaint.getElementRowCount(elementConfig.baselevel) + ")";
        }

        selectedDataItem = "";
    };

    /**
     * Add new row(s) to grid.
     *
     * @param {Array} sdiworkitem
     * @param {Array} sdidata
     * @param {Array} sdidataitem
     * @param {Array} sdidataapproval
     */
    this.addNewDatasetRows = function (sdiworkitem, sdidata, sdidataitem, sdidataapproval) {
        var sdidataGroup,
            titleNum,
            i,
            j,
            columnId,
            tableId,
            defaultValue;

        for (i = 0; i < elementConfig.columns.length; i++) {
            columnId = elementConfig.columns[i].columnid;
            tableId = elementConfig.columns[i].tableid;
            defaultValue = elementConfig.columns[i].defaultvalue;
            if (defaultValue !== undefined && defaultValue !== "" && tableId !== undefined) {
                columnId = columnId.substring(tableId.length + 1);
                if (tableId === "sdiworkitem" && sdiworkitem[columnId] === undefined) {
                    for (j = 0; j < sdiworkitem.length; j++) {
                        sdiworkitem[j][columnId + "__"] = defaultValue;
                        dynamicmaint.setChangedDataByRowId("sdiworkitem", sdiworkitem[j].__rowid, columnId, defaultValue);
                    }
                }
                if (tableId === "sdidata" && sdidata[columnId] === undefined) {
                    for (j = 0; j < sdidata.length; j++) {
                        sdidata[j][columnId + "__"] = defaultValue;
                        dynamicmaint.setChangedDataByRowId("sdidata", sdidata[j].__rowid, columnId, defaultValue);
                    }
                }
                if (tableId === "sdidataitem" && sdidataitem[columnId] === undefined) {
                    for (j = 0; j < sdidataitem.length; j++) {
                        sdidataitem[j][columnId + "__"] = defaultValue;
                        dynamicmaint.setChangedDataByRowId("sdidataitem", sdidataitem[j].__rowid, columnId, defaultValue);
                    }
                }

            }
        }

        sdidataGroup = dynamicmaint.generateDatasetObjects(elementConfig.baselevel, sdiworkitem, sdidata, sdidataitem, sdidataapproval);
        drawDatasetTable(sdidataGroup, true);

        //update line count in tab header
        titleNum = document.getElementById(elementid + "_tabtitle");
        if (titleNum) {
            titleNum.innerHTML = " (" + dynamicmaint.getElementRowCount(elementConfig.baselevel) + ")";
        }

        showWorkItemItemRuleTxtRows();
    };

    //noinspection JSUnusedGlobalSymbols
    /**
     * Get selected data item ids.
     *
     * @returns {string}
     */
    this.getSelectedDataitems = function () {
        return selectedDataItem;
    };

    /**
     * Set the selected data item id.
     *
     * @param {string} dataitemid
     */
    this.setSelectedDataItem = function (dataitemid) {
        selectedDataItem = dataitemid;
    };

    this.resizeGridWidth = function () {
        dynamicgrid.resizeGridWidth();
    };

    this.resizeGridHeight = function () {
        dynamicgrid.resizeGridHeight();
    };

    this.moveUp = function () {
        dynamicgrid.moveUp();
    };

    this.moveDown = function () {
        dynamicgrid.moveDown();
    };

    //noinspection JSUnusedGlobalSymbols
    /**
     * Returns true if button operation can be performed.
     *
     * The rule is a JavaScript string that is parsed with eval() function.
     * It may contain dynamic parameters such as [workitemstatus] that are replaced with actual data values.
     *
     * This can be used for example to prevent deleting rows that have certain data entered.
     *
     * This function is executed when a button is clicked.
     *
     * @param {string} buttonid - rule string
     * @returns {boolean}
     */
    this.preventButtonOperation = function (buttonid) {
        return dynamicgrid.preventButtonOperation(buttonid);
    };

    this.headerSelectorClicked = function () {
        dynamicgrid.headerSelectorClicked();
    };

    this.showWorkItems = function (sdiworkitemids) {
        var data, i, j, sdiworkitemid, arr;

        arr = sdiworkitemids.split("|");

        for (j = 0; j < arr.length; j = j + 1) {
            sdiworkitemid = arr[j];

            data = dynamicmaint.getFormData("sdiworkitem");
            for (i = 0; i < data.length; i = i + 1) {
                if (sdiworkitemid === data[i].sdiworkitemid) {

                    $("#" + data[i].__rowid).addClass("highlightworkitems")

                }


            }
        }

    };

    this.hideWorkItems = function (sdiworkitemids) {
        var data, i, j, sdiworkitemid, arr;

        arr = sdiworkitemids.split("|");

        for (j = 0; j < arr.length; j = j + 1) {
            sdiworkitemid = arr[j];

            data = dynamicmaint.getFormData("sdiworkitem");
            for (i = 0; i < data.length; i = i + 1) {
                if (sdiworkitemid === data[i].sdiworkitemid) {

                    $("#" + data[i].__rowid).removeClass("highlightworkitems")

                }


            }
        }

    }


    function showWorkItemItemRuleTxtRows() {
        var data, i, ruletxt, sdiworkitemid, arr;

        data = dynamicmaint.getFormData("sdiworkitem");
        for (i = 0; i < data.length; i = i + 1) {
            ruletxt = data[i].__ruletxt;
            if (ruletxt !== undefined && ruletxt.length > 0) {
                $("#" + data[i].__rowid + "_workitemid").closest("td").addClass("workitemruleapplied").attr("title", ruletxt);
            }
        }


    };
};