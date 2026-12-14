/*
 * Copyright (c) 2013 Software Point Oy.  All rights reserved.
 *
 * Project: DYNAMICMAINT
 *
 * This software is the proprietary information of Software Point Oy.
 * Use is subject to license terms.
 */

/*global sapphire, $, dynamicmaint, dynamicdatasetgrid, dynamicmultimaint, columnManager, dataLoader, navigateTo, openWindow, confirm, GridHandler */

/**
 * @namespace Holds all DynamicMaintenance functionality
 */
var DYM = DYM || {};

/**
 * Dynamic grid handling functionality.
 *
 * $Author: amaire $
 * $Revision: 1.2 $
 * $Date: 2022/03/07 10:03:21 $
 *
 * @constructor
 */
DYM.Grid = function (varName, elementid) {

    "use strict";

    /**
     * Type definition for JSON parsed objects
     *
     * @typedef {object}
     * @property {string} baselevel
     * @property {string} linktype
     * @property {string} addemptyrow
     * @property {object} buttonscripts
     * @property {string} linkcolumns
     * @property {string} linkcolumnid
     * @property {string} linkcolumnid2
     * @property {string} rowreadonlyrule
     * @property {object} lookup
     * @property {object} attributes
     * @property {object} tab
     * @property {number} maxitemcount
     * @property {string} autoresizeheight
     * @property {string} tablebodyminheight
     * @property {string} deferredpaint
     * @property {string} deferredrowlimit
     * @property {object} lookupcolumns
     * @property {string} tableid
     *
     */

    var self,
        resizeTimer,
        maxUsersequence,
        gridHandler,
        cells,
        isPainted;

    self = this;
    maxUsersequence = 0;
    cells = [];
    isPainted = false;



    /**
     * Get function id.
     *
     * @returns {string} function id
     */
    this.getId = function () {
        return varName;
    };

    //noinspection JSUnusedGlobalSymbols
    /**
     * Select all rows when top checkbox is clicked.
     */
    this.headerSelectorClicked = function () {
        var i,
            headerSelector,
            checkboxes;

        headerSelector = document.getElementById(elementid + "_headerselector");
        //thanks to IE, we need to get all inputs and see if name OR submitName attribute matches the column id
        checkboxes = document.getElementsByTagName("input");
        for (i = 0; i < checkboxes.length; i++) {
            if (checkboxes[i].name === elementid + "_selector" || sapphire.util.dom.getAttribute(checkboxes[i], "submitName") === elementid + "_selector") {
                checkboxes[i].checked = headerSelector.checked;
                self.selectRow(checkboxes[i]);
            }
        }
    };

    /**
     * Return selected row ids.
     *
     * @returns {string} rows separated by ;
     */
    this.getSelectedRows = function () {
        var i,
            checkboxes,
            retval;

        checkboxes = document.getElementsByTagName("input");
        retval = "";
        for (i = 0; i < checkboxes.length; i++) {
            if ((checkboxes[i].name === elementid + "_selector" || sapphire.util.dom.getAttribute(checkboxes[i], "submitName") === elementid + "_selector") && checkboxes[i].checked) {
                if (retval !== "") {
                    retval += ";";
                }
                retval += checkboxes[i].id.substring(0, checkboxes[i].id.length - 9); //remove "_selector" to get row id
            }
        }
        return retval;
    };

    //noinspection JSUnusedGlobalSymbols
    /**
     * Set selected rows by row ids.
     *
     * @param {string} elementid - element id
     * @param {string} rowids - rows separated by ;
     */
    this.setSelectedRows = function (elementid, rowids) {
        var checkboxes,
            i,
            j,
            arrRowids;

        arrRowids = rowids.split(";");

        checkboxes = document.getElementsByTagName("input");
        for (i = 0; i < checkboxes.length; i++) {
            if (checkboxes[i].name === elementid + "_selector" || sapphire.util.dom.getAttribute(checkboxes[i], "submitName") === elementid + "_selector") {
                for (j = 0; j < arrRowids.length; j++) {
                    if (checkboxes[i].id.substring(0, checkboxes[i].id.length - 9) === arrRowids[j]) {
                        checkboxes[i].checked = true;
                        self.selectRow(checkboxes[i]);
                        break;
                    }
                }
            }
        }
    };

    /**
     * Return selected ids.
     *
     * @returns {string} - selected ids separated by ;
     */
    this.getSelectedIds = function () {
        var retval,
            i,
            j,
            checkboxes,
            rowid,
            keyid,
            elementConfig,
            keyColumns,
            arrKeyColumns;

        elementConfig = dynamicmaint.getFormConfig(elementid);
        keyColumns = elementConfig.keycolumns;
        arrKeyColumns = keyColumns.split(";");
        retval = "";

        checkboxes = document.getElementsByTagName("input");
        for (i = 0; i < checkboxes.length; i++) {
            if ((checkboxes[i].name === elementid + "_selector" || sapphire.util.dom.getAttribute(checkboxes[i], "submitName") === elementid + "_selector") && checkboxes[i].checked) {
                if (retval !== "") {
                    retval += ";";
                }
                rowid = checkboxes[i].id.substring(0, checkboxes[i].id.length - 9); //remove "_selector" to get row id

                keyid = "";
                for (j = 0; j < arrKeyColumns.length; j++) {
                    if (keyid !== "") {
                        keyid += "|";
                    }
                    keyid += dynamicmaint.getRowValue(elementid, rowid, arrKeyColumns[j]);
                }
                retval += keyid;
            }
        }
        return retval;
    };

    //noinspection JSUnusedGlobalSymbols
    /**
     * View or edit selected rows. This function should be called from a button.
     *
     * @param {string} url - target url
     * @param {string} target - "top" or "blank"
     */
    this.viewOrEditSelectedRows = function (url, target) {
        var keyids, keyidsArr, keyidArr, keyid1, keyid2, keyid3, i, j;

        keyids = self.getSelectedIds();
        if (keyids === "") {
            return;
        }
        keyid1 = "";
        keyid2 = "";
        keyid3 = "";

        keyidsArr = keyids.split(";");

        for (j = 0; j < keyidsArr.length; j = j + 1) {

            keyidArr = keyidsArr[j].split("|");
            if (keyidArr.length > 0) {
                keyid1 = keyid1 + ";" + keyidArr[0];
            }
            if (keyidArr.length > 1) {
                keyid2 = keyid2 + ";" + keyidArr[1];
            }
            if (keyidArr.length > 2) {
                keyid3 = keyid3 + ";" + keyidArr[2];
            }

        }

        url = url + "&keyid1=" + keyid1.substring(1);
        if (keyid2.length > 0) {
            url = url + "&keyid2=" + keyid2.substring(1);
        }
        if (keyid3.length > 0) {
            url = url + "&keyid3=" + keyid3.substring(1);
        }


        if (target === "top") {
            if (dynamicmaint.getListpageid !== "") {
                url += "&returntolistpage=" + encodeURIComponent(dynamicmaint.getListpageid());
            }
            navigateTo(url, "Y");
        }
        else {
            openWindow(url, "__blank");
        }
    };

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
        var i,
            retval,
            rowIds,
            elementConfig,
            datasource,
            rule,
            arrRowIds,
            dataRow;

        retval = false;
        rowIds = self.getSelectedRows();
        elementConfig = dynamicmaint.getFormConfig(elementid);
        datasource = elementConfig.datasource;
        if (datasource === "") {
            datasource = elementConfig.baselevel;
        }
        rule = elementConfig.buttonscripts[buttonid];

        arrRowIds = rowIds.split(";");
        for (i = 0; i < arrRowIds.length; i++) {
            dataRow = dynamicmaint.getRowData(datasource, arrRowIds[i]);
            if (rule !== undefined && rule !== "") {
                try {
                    rule = dynamicmaint.replaceVar(rule, dataRow);
                    /*jslint evil:true */
                    if (eval(rule)) {
                        retval = true;
                    }
                } catch (err) {
                    retval = true;
                }
            }
        }

        return retval;
    };

    /**
     * Return grid element's column ids as array.
     *
     * @param {number} rownum
     * @return {Array} column ids
     */
    function getCellIdsArray(rownum) {
        var arr,
            i,
            colNum,
            elementConfig,
            fields,
            columnid,
            columntype;

        arr = [];
        colNum = 0;
        elementConfig = dynamicmaint.getFormConfig(elementid);
        fields = elementConfig.columns;
        for (i = 0; i < fields.length; i++) {
            columnid = fields[i].columnid;
            columntype = fields[i].columntype;
            if (columntype !== "readonly" && columntype !== "hidden") {
                arr[colNum] = elementid + rownum + "_" + columnid;
                colNum += 1;
            }
        }

        return arr;
    }

    //noinspection JSUnusedGlobalSymbols
    /**
     * Add a new row to the end of grid. This method is normally called from a button.
     */
    this.addEmptyRow = function () {
        var newrow,
            innerTable,
            rownum;
        newrow = {};
        rownum = self.addRow(newrow);
        innerTable = document.getElementById(elementid + "_tablediv");
        innerTable.scrollTop = innerTable.scrollHeight;
        return rownum;
    };


    /**
     * Creates a document fragment.
     *
     * @param {object} elementConfig
     * @returns {DocumentFragment}
     */
    function createRowTemplate(elementConfig) {
        var fields,
            rowTemplate,
            row,
            cell,
            cellDiv,
            i,
            columnType;

        rowTemplate = document.createDocumentFragment();
        row = document.createElement("tr");

        //checkbox field
        cell = document.createElement("td");
        cell.className = "maintform_field_blue";
        cell.style.textAlign = "center";
        cellDiv = document.createElement("div");
        cellDiv.style.marginTop = "2px";
        //cellDiv.style.boxSizing = "border-box";
        cellDiv.style.height = "20px";
        cell.appendChild(cellDiv);
        row.appendChild(cell);

        fields = elementConfig.columns;

        for (i = 0; i < fields.length; i++) {
            columnType = fields[i].columntype;
            if (columnType !== "hidden") {
                cell = document.createElement("td");
                cell.className = "maintform_field_blue";
                cellDiv = document.createElement("div");
                cell.appendChild(cellDiv);
                row.appendChild(cell);
            }
        }

        rowTemplate.appendChild(row);

        return rowTemplate;
    }

    /**
     * Add row to a table element. This method adds the data to data cache and then calls
     * printRow() to draw the table row.
     *
     * @param {Object} sdidata - collection of key/value pairs; this is the data to be added onto row
     * @returns {number} new row number
     */
    this.addRow = function (sdidata) {
        var elementConfig,
            datasource,
            elementData,
            fieldid,
            rownum,
            rowid,
            hasEmptyRow,
            $table,
            linkColumns,
            column1,
            column2,
            keyid1,
            keyid2,
            linktype,
            i,
            columnId,
            defaultValue,
            columnIds,
            defaultFields;

        elementConfig = dynamicmaint.getFormConfig(elementid);
        datasource = elementConfig.datasource;
        elementData = dynamicmaint.getFormData(datasource);

        if (elementData === null) {
            elementData = [];
        }
        rownum = elementData.length;

        //setup default values
        defaultFields = [];
        for (fieldid in sdidata) {
            if (sdidata.hasOwnProperty(fieldid)) {
                defaultFields.push(fieldid);
            }
        }
        for (i = 0; i < defaultFields.length; i++) {
            sdidata[defaultFields[i] + "__"] = sdidata[defaultFields[i]];
        }

        linktype = elementConfig.linktype;
        if (linktype.startsWith("reversefk:")) {
            linkColumns = elementConfig.linkcolumns;
            column1 = linkColumns.linkcolumnid;
            column2 = linkColumns.linkcolumnid2;

            keyid1 = dynamicmaint.getKeyid1();
            keyid2 = dynamicmaint.getKeyid2();

            sdidata[column1] = keyid1;
            if (keyid1 === "" || keyid1 === "*") {
                keyid1 = "[parentkeyid1]";
            }
            sdidata[column1 + "__"] = keyid1;
            if (column2 !== undefined && column2 !== "") {
                sdidata[column2] = keyid2;
                if (keyid2 === "" || keyid2 === "*") {
                    keyid2 = "[parentkeyid2]";
                }
                sdidata[column2 + "__"] = keyid2;
            }
        }

        maxUsersequence += 1;
        //newrow.usersequence = maxUsersequence;
        sdidata.usersequence__ = maxUsersequence;

        for (i = 0; i < elementConfig.columns.length; i++) {
            columnId = elementConfig.columns[i].columnid;
            defaultValue = elementConfig.columns[i].defaultvalue;
            if (defaultValue !== undefined && defaultValue !== "" && sdidata[columnId] === undefined) {
                //newrow[columnId] = defaultValue;
                sdidata[columnId + "__"] = defaultValue;
            }
        }

        if (linktype.startsWith("sdclink:")) {
            keyid1 = dynamicmaint.getKeyid1();
            keyid2 = dynamicmaint.getKeyid2();

            if (keyid1 === "" || keyid1 === "*") {
                keyid1 = "[keyid1]";
            }

            sdidata.keyid1 = keyid1;
            if (keyid2 !== "") {
                sdidata.keyid2 = keyid2;
            }
        }

        /*jslint nomen:true*/
        rowid = sdidata.__rowid;
        if (rowid === undefined) {
            rowid = datasource + rownum;
            sdidata.__rowid = rowid;
            sdidata.__rowstatus = "A";
        }

        elementData[rownum] = {};
        for (fieldid in sdidata) {
            if (sdidata.hasOwnProperty(fieldid)) {
                dynamicmaint.setFormData(datasource, rownum, fieldid, sdidata[fieldid]);
            }
        }

        hasEmptyRow = (elementConfig.addemptyrow === "Y");

        $table = $("#" + elementid + "_table");
        self.printRow($table, sdidata, rownum, createRowTemplate(elementConfig), hasEmptyRow, false);

        self.resizeGridWidth();
        self.resizeGridHeight();

        //update line count in tab header
        updateTitleNum();

        columnIds = getCellIdsArray(rownum);
        if (columnIds !== null) {
            gridHandler.appendRow(columnIds, document);
        }

        dynamicmaint.setDataChanged(true);
        return rownum;
    };

    //noinspection JSUnusedGlobalSymbols
    /**
     * Asks how many rows should be added. The number may not exceed 100.
     */
    this.addMultipleRows = function () {
        var dialogObject,
            maxItemCount;

        maxItemCount = 100;
        dialogObject = sapphire.ui.dialog.prompt(dynamicmaint.title_number_of_items, dynamicmaint.title_number_of_items + ":", "1", varName + ".addMultipleRowsCallback");
        sapphire.util.dom.setAttribute(dialogObject, "maxitemcount", maxItemCount);
    };

    //noinspection JSUnusedGlobalSymbols
    /**
     * Callback function for "save multiple" prompt. Calls save with given argument.
     *
     * @param {object} dialogObject
     * @param {string} entry
     */
    this.addMultipleRowsCallback = function (dialogObject, entry) {
        var maxItemCount,
            nMaxItemCount,
            nEntry,
            i;

        maxItemCount = sapphire.util.dom.getAttribute(dialogObject, "maxitemcount");
        if (maxItemCount === undefined) {
            maxItemCount = dialogObject.attributes.maxitemcount;
        }
        nMaxItemCount = Number(maxItemCount);
        if (isNaN(nMaxItemCount)) {
            nMaxItemCount = 100;
        }

        if (entry !== null) {
            nEntry = Number(entry);
            if (isNaN(nEntry)) {
                sapphire.alert(dynamicmaint.msg_invalid_number);
                return;
            }
            if (nEntry > nMaxItemCount) {
                sapphire.alert(dynamicmaint.msg_number_is_over_maximum + " (" + nMaxItemCount + ")");
                return;
            }
            for (i = 0; i < nEntry; i++) {
                self.addEmptyRow();
            }
        }
    };

    /**
     * Adds a new row to a visible table.
     *
     * @param {jQuery} $table - the table object
     * @param {Object} rowData - SDI data of the row to be printed
     * @param {number} rownum - row number
     * @param {Node} rowTemplate - row template
     * @param {boolean} hasEmptyRow - if true, add new row before the last one
     * @param {boolean} elementReadOnly - if true, the element is read-only
     */
    this.printRow = function ($table, rowData, rownum, rowTemplate, hasEmptyRow, elementReadOnly) {

        var row,
            cell,
            cellDiv,
            $selector,
            elementConfig,
            datasource,
            fields,
            i,
            rowLockedBy,
            cellRowNum,
            lockedtitle,
            tabIndex,
            columnid,
            columntype,
            pkflag,
            events,
            ev,
            value,
            pagemode,
            isReadonly,
            colNum,
            usersequence,
            rowReadOnlyRule,
            rowReadOnly,
            rowstatus;

        elementConfig = dynamicmaint.getFormConfig(elementid);
        datasource = elementConfig.datasource;
        fields = elementConfig.columns;

        //add row to visible table
        /*jslint nomen:true*/
        row = rowTemplate.cloneNode(true).firstChild;
        row.id = rowData.__rowid;
        $table.append(row);

        rowLockedBy = rowData.__lockedby;
        if (rowLockedBy === undefined) {
            rowLockedBy = "";
        }

        if (cells !== undefined) {
            cellRowNum = cells.length;
            cells[cellRowNum] = [];
        }

        cell = row.firstChild;
        cellDiv = cell.firstChild;
        if (rowLockedBy !== "") {
            lockedtitle = dynamicmaint.msg_lockedby + " " + rowLockedBy;
            cellDiv.innerHTML = "<img title='" + lockedtitle + "' src='WEB-CORE/elements/images/locked.gif'/>";
        }
        else if (dynamicmaint.getPageMode() !== "add" && dynamicmaint.getPageMode() !== "edit" || elementReadOnly) {
            cellDiv.innerHTML = "&nbsp;";
        }
        else {
            $selector = $("<input>", {
                type: "checkbox",
                id: rowData.__rowid + "_selector",
                name: elementid + "_selector"
            });
            $selector.on("click", function () {
                self.selectRow($selector.get(0));
            });
            cellDiv.appendChild($selector.get(0));
        }

        usersequence = Number(rowData.usersequence);
        if (!isNaN(usersequence) && usersequence > maxUsersequence) {
            maxUsersequence = usersequence;
        }


        try {
            rowReadOnlyRule = elementConfig.rowreadonlyrule;
            rowReadOnlyRule = dynamicmaint.replaceVar(rowReadOnlyRule, rowData);
            if (rowReadOnlyRule !== undefined && rowReadOnlyRule !== "") {
                rowReadOnly = eval(rowReadOnlyRule);
            }
        } catch (err) {
            rowReadOnly = false;
        }

        //set correct row number etc. to columnmanager
        columnManager.init(rownum, datasource);

        //then fill values. Loop through the element config fields and try to find corresponding values from rowData collection

        tabIndex = 101;
        colNum = 1;
        rowstatus = rowData.__rowstatus;
        for (i = 0; i < fields.length; i++) {
            columnid = fields[i].columnid;
            columntype = fields[i].columntype;
            pkflag = fields[i].pkflag;
            fields[i].datasource = datasource;

            value = rowData[columnid + "__"];
            if (value === undefined) {
                value = rowData[columnid];
            }
            if (value === undefined) {
                value = "";
            }

            if (value === "[parentkeyid1]") {
                value = "*";
            }

            if (columntype === "hidden") {
                if (fields[i].events !== undefined) {
                    events = JSON.parse(JSON.stringify(fields[i].events));
                    for (ev in events) {
                        if (events.hasOwnProperty(ev)) {
                            events[ev].javascript = events[ev].javascript.replace(/\[rownum\]/g, String(rownum));
                            events[ev].javascript = dynamicmaint.replaceVar(events[ev].javascript, rowData);
                        }
                    }
                } else {
                    events = {};
                }
                $("body").append(columnManager.hiddenColumnObj(columnid, value, events));
            }
            else {
                cell = row.childNodes[colNum];
                cellDiv = cell.firstChild;
                colNum += 1;

                pagemode = dynamicmaint.getPageMode();
                isReadonly = ((pagemode !== "add" && pagemode !== "edit") || rowLockedBy !== "" || (rowstatus !== "A" && pkflag === "Y") || elementReadOnly || rowReadOnly);

                columnManager.createObject(elementid, fields[i], rowData, cellDiv, tabIndex, isReadonly, undefined, false, true, (elementReadOnly || rowReadOnly));

                if (cells !== undefined && columntype !== undefined && columntype !== "" && columntype !== "readonly") {
                    cells[cellRowNum][cells[cellRowNum].length] = datasource + rownum + "_" + columnid;
                }
            }

        }
    };

    //noinspection JSUnusedGlobalSymbols
    /**
     * Delete selected rows. This is normally called from a button object.
     */
    this.deleteSelectedRows = function () {

        var deleterowids = self.getSelectedRows();
        if (deleterowids === "") {
            return;
        }

        if (!confirm(dynamicmaint.msg_do_you_want_to_delete_selected_items)) {
            return;
        }

        self.removeRows(deleterowids);
        self.resizeGridHeight();
    };

    /**
     * Remove rows from table by row id and mark them as deleted.
     *
     * @param {string} rowids - row ids separated by ;
     */
    this.removeRows = function (rowids) {
        var datasource,
            elementData,
            arrRowids,
            i,
            j,
            rowstatus,
            rowid,
            rowElement,
            rowIndex;

        datasource = dynamicmaint.getFormConfig(elementid).datasource;
        elementData = dynamicmaint.getFormData(datasource);
        arrRowids = rowids.split(";");

        for (i = 0; i < elementData.length; i++) {
            /*jslint nomen:true*/
            rowstatus = elementData[i].__rowstatus;
            rowid = elementData[i].__rowid;
            for (j = 0; j < arrRowids.length; j++) {
                if (arrRowids[j] === rowid) {

                    //mark row deleted
                    if (rowstatus === "A") {
                        elementData[i].__rowstatus = "X";
                    }
                    else {
                        elementData[i].__rowstatus = "D";
                    }

                    //remove row from HTML table
                    rowElement = document.getElementById(rowid);
                    if (rowElement) {
                        rowIndex = rowElement.rowIndex;
                        gridHandler.removeRow(rowIndex);
                        rowElement.parentNode.removeChild(rowElement);
                        if (rowIndex === 0) {
                            self.resizeGridWidth();
                        }
                    }

                    break;
                }
            }
        }

        //update line count in tab header
        updateTitleNum();

        dynamicmaint.setDataChanged(true);
    };

    /**
     * Move row by changing usersequence.
     *
     * @param {string} moverowid - rowid of the row to be moved
     * @param {boolean} moveUp - true if up, false if down
     * @returns {boolean} - true if row was moved
     */
    function moveRow(moverowid, moveUp) {
        var i,
            userseq1,
            userseq2,
            rowid2,
            tempUserseq,
            elementConfig,
            datasourceId,
            datasource;

        userseq2 = (moveUp ? -1 : 1000);

        elementConfig = dynamicmaint.getFormConfig(elementid);
        datasourceId = elementConfig.datasource;
        if (datasourceId === "" && elementConfig.type === "datasetgrid") {
            datasourceId = elementConfig.baselevel;
        }

        //get usersequence of the row to be moved
        datasource = dynamicmaint.getFormData(datasourceId);
        for (i = 0; i < datasource.length; i++) {
            /*jslint nomen:true*/
            if (datasource[i].__rowid === moverowid) {
                userseq1 = Number(datasource[i].usersequence__);
                if (isNaN(userseq1)) {
                    userseq1 = Number(datasource[i].usersequence);
                }
                break;
            }
        }

        for (i = 0; i < datasource.length; i++) {
            tempUserseq = Number(datasource[i].usersequence__);
            if (isNaN(tempUserseq)) {
                tempUserseq = Number(datasource[i].usersequence);
            }
            if ((moveUp && tempUserseq < userseq1 && tempUserseq > userseq2) || (!moveUp && tempUserseq > userseq1 && tempUserseq < userseq2)) {
                userseq2 = tempUserseq;
                rowid2 = datasource[i].__rowid;
            }
        }

        if (rowid2 === undefined) {
            return false;
        }

        for (i = 0; i < datasource.length; i++) {
            if (datasource[i].__rowid === moverowid) {
                datasource[i].usersequence__ = userseq2;
                if (datasource[i].__rowstatus === undefined) {
                    datasource[i].__rowstatus = "E";
                }
            }
            else if (datasource[i].__rowid === rowid2) {
                datasource[i].usersequence__ = userseq1;
                if (datasource[i].__rowstatus === undefined) {
                    datasource[i].__rowstatus = "E";
                }
            }
        }
        return true;
    }

    /**
     * Get maximum rowspan from row. If row doesn't contain as much columns as the header, it means that previous rows
     * do have rowspan, so we must check the previous row to get the actual rowspan.
     *
     * @param {jQuery} $row
     * @returns {number}
     */
    function getMaxRowSpan($row) {
        var retVal,
            $table,
            tableColCount,
            rowColCount,
            rowSpan;

        retVal = 1;
        $table = $row.parent().parent();
        tableColCount = $table.find('tr')[0].cells.length;
        rowColCount = $row[0].cells.length;
        while (rowColCount < tableColCount) {
            $row = $row.prev();
            rowColCount = $row[0].cells.length;
        }

        $row.children("td").each(function (index, $cell) {
            rowSpan = $cell.rowSpan;
            if (rowSpan > retVal) {
                retVal = rowSpan;
            }
        });

        return retVal;
    }

    /**
     * Move selected row(s) up. This function is normally called from a button.
     */
    this.moveUp = function () {
        var i,
            j,
            k,
            moveRowId,
            $row,
            rowsToMove,
            rowsToSkip,
            arrRowsToMove,
            arrRowids;

        moveRowId = self.getSelectedRows();
        if (moveRowId === "") {
            return;
        }

        arrRowids = moveRowId.split(";");
        for (i = 0; i < arrRowids.length; i++) {
            if (!moveRow(arrRowids[i], true)) {
                break;
            }
            $row = $("#" + arrRowids[i]);
            //This may be a row group. In that case all rows must be moved, starting from top row.
            rowsToMove = getMaxRowSpan($row);
            //The previous row may be part of group, so we need to know how many rows to skip.
            rowsToSkip = getMaxRowSpan($row.prev());
            arrRowsToMove = [];
            arrRowsToMove.push($row);
            for (k = 1; k < rowsToMove; k += 1) {
                $row = $row.next();
                arrRowsToMove.push($row);
            }
            for (k = 0; k < rowsToMove; k += 1) {
                $row = arrRowsToMove[k];
                for (j = 0; j < rowsToSkip; j++) {
                    $row.insertBefore($row.prev());
                }
            }
        }

        dynamicmaint.setDataChanged(true);
    };

    /**
     * Move selected row(s) down. This function is normally called from a button.
     */
    this.moveDown = function () {
        var i,
            j,
            k,
            moveRowId,
            arrRowids,
            $row,
            rowsToMove,
            arrRowsToMove,
            rowsToSkip;

        moveRowId = self.getSelectedRows();
        if (moveRowId === "") {
            return;
        }

        arrRowids = moveRowId.split(";");
        for (i = arrRowids.length - 1; i >= 0; i--) {
            if (!moveRow(arrRowids[i], false)) {
                break;
            }
            $row = $("#" + arrRowids[i]);
            //This may be a row group. In that case all rows must be moved, starting from bottom row.
            rowsToMove = getMaxRowSpan($row);
            arrRowsToMove = [];
            arrRowsToMove.unshift($row);
            for (k = 1; k < rowsToMove; k += 1) {
                $row = $row.next();
                arrRowsToMove.unshift($row);
            }
            rowsToSkip = getMaxRowSpan($row.next());
            for (k = 0; k < rowsToMove; k += 1) {
                $row = arrRowsToMove[k];
                for (j = 0; j < rowsToSkip; j++) {
                    $row.insertAfter($row.next());
                }
            }
        }

        dynamicmaint.setDataChanged(true);
    };

    /**
     * Function to call when row selector checkbox is clicked.
     *
     * @param {object} checkboxElement - checkbox element
     */
    this.selectRow = function (checkboxElement) {
        var i,
            rowId,
            $trElem,
            $tdElem,
            rowspan;

        rowId = checkboxElement.id.substring(0, checkboxElement.id.length - 9); //id is row id + "_selector"
        $trElem = $("#" + rowId);
        if ($trElem.length === 0) {
            return;
        }

        $tdElem = $trElem.find("> td:first-child");
        rowspan = $tdElem.prop("rowspan");

        for (i = 0; i < rowspan; i++) {
            if (checkboxElement.checked) {
                $trElem.addClass('row_selected_blue');
            }
            else {
                $trElem.removeClass('row_selected_blue');
                //$trElem.addClass('row_default_blue');
            }
            $trElem = $trElem.next();
        }

    };

    /**
     * Remove all rows from table and footer table
     */
    this.clearTable = function () {
        var $table,
            $footerTable;

        $table = $("#" + elementid + "_table");
        if ($table.length !== 0) {
            $table.find("tbody").empty();
        }
        $footerTable = $("#" + elementid + "_footertable");
        if ($footerTable.length !== 0) {
            $footerTable.find("tbody").empty();
        }
        maxUsersequence = 0;
        isPainted = false;
    };

    /**
     * Add lookup function to footer row's lookup field.
     *
     * @param {object} lookupField - field object containing lookup sdi's keyid1
     * @param {object|undefined} lookupField2 - field object containing lookup sdi's keyid2 (may be undefined)
     * @param {object|undefined} lookupField3 - field object containing lookup sdi's keyid3 (may be undefined)
     * @param {string} elementid - element id
     * @param {string} keyid1 - master keyid 1
     * @param {string} keyid2 - master keyid 2
     * @param {string} keyid3 - master keyid 3
     * @param {string} lookupSdc - what to lookup
     */
    function addLookupFieldFunction(lookupField, lookupField2, lookupField3, elementid, keyid1, keyid2, keyid3, lookupSdc, applyWorkItem) {
        var eventField = lookupField;

        if (lookupField2 !== undefined) {
            eventField = lookupField2;
        }
        if (lookupField3 !== undefined) {
            eventField = lookupField3;
        }

        if (applyWorkItem === undefined) {
            applyWorkItem = "";
        }

        sapphire.events.attachEvent(eventField, "onchange", function () {
            dynamicmaint.setFocusFieldId(lookupField.id);
            if (lookupSdc === "WorkItem" || lookupSdc === "sdiworkitem") {
                dataLoader.workitemEntered(elementid, lookupField, lookupField2, keyid1, keyid2, keyid3, applyWorkItem);
            }
            if (lookupSdc === "ParamList" || lookupSdc === "sdidata") {
                setTimeout(function () {
                    dataLoader.paramlistEntered(elementid, lookupField, lookupField2, lookupField3, keyid1, keyid2, keyid3);
                }, 50);
            }
            if (lookupSdc === "SpecSDC" || lookupSdc === "sdispec") {
                dataLoader.specEntered(elementid, lookupField, keyid1, keyid2, keyid3);
            }
            if (lookupSdc === "Role" || lookupSdc === "sdirole") {
                dataLoader.roleEntered(elementid, lookupField, keyid1, keyid2, keyid3);
            }
            if (lookupSdc === "Category" || lookupSdc === "category") {
                dataLoader.categoryEntered(elementid, lookupField, keyid1, keyid2, keyid3);
            }
            if (lookupSdc === "Address" || lookupSdc === "sdiaddress") {
                dataLoader.addressEntered(elementid, lookupField, lookupField2.value, keyid1, keyid2, keyid3);
            }
            if (lookupSdc === "SPC_ControlCard" || lookupSdc === "sdicontrolcard") {
                dataLoader.controlCardEntered(elementid, lookupField, keyid1, keyid2, keyid3);
            }
        });
    }

    /**
     * Adds footer row to element table. The footer row contains the lookup field.
     */
    this.addFooterRow = function () {
        var $table,
            $row,
            $tbody,
            $cell,
            $cellDiv,
            j,
            elementConfig,
            fields,
            datasource,
            baselevel,
            detailLinkType,
            lookupSdc,
            fieldid,
            fieldtype,
            inputsize,
            lookupPage,
            lookupTable,
            lookup,
            hiddenField2,
            hiddenField3,
            lookupColCollection,
            olupd,
            applyWorkItem;

        elementConfig = dynamicmaint.getFormConfig(elementid);
        fields = elementConfig.columns;
        datasource = elementConfig.datasource;
        applyWorkItem = elementConfig.applyworkitem || "Y";

        $table = $("#" + elementid + "_footertable");
        if ($table.length === 0) {
            $table = $("<table>", {
                id: elementid + "_footertable",
                cellpadding: 0,
                cellspacing: 0
            });
            $table.css("border-collapse", "collapse");
            $tbody = $("<tbody>");
            $table.append($tbody);
            $("#" + elementid + "_footertablediv").append($table);
        }

        if ($table.get(0).rows.length > 0) {
            return;
        }

        $table = $table.children('tbody');
        $row = $("<tr>");
        $row.css({height: "20px"});
        $table.append($row);

        //checkbox field
        $cell = $("<td class='maintform_field_blue'></td>");
        $cell.css("border-top", "none");
        $row.append($cell);
        $cellDiv = $("<div style='margin-top: 2px'>");
        $cellDiv.html("&nbsp;");
        $cell.append($cellDiv);

        for (j = 0; j < fields.length; j++) {
            fieldid = fields[j].columnid;
            fieldtype = fields[j].columntype;
            inputsize = fields[j].inputsize;
            lookupPage = fields[j].lookup.lookuppage;
            lookupSdc = fields[j].lookup.lookupsdcid;
            if (fieldtype === undefined || fieldtype === "") {
                fieldtype = "readonly";
            }
            if (fieldtype !== "hidden") {
                $cell = $("<td class='maintform_field_blue'></td>");
                $cell.css("border-top", "none");
                $row.append($cell);
                $cellDiv = $("<div style='margin-top: 2px'>");
                $cell.append($cellDiv);

                if (fieldtype === "newitemlookup") {
                    detailLinkType = elementConfig.linktype;
                    baselevel = elementConfig.baselevel;
                    if (baselevel !== undefined && baselevel !== "") {
                        lookupSdc = baselevel;
                    }
                    else if (detailLinkType.startsWith("sdidetail:")) {
                        lookupSdc = detailLinkType.substring(10);
                    }

                    if (fieldid.startsWith("sdiworkitem_")) {
                        fieldid = fieldid.substring(12);
                    }
                    else if (fieldid.startsWith("sdidata_")) {
                        fieldid = fieldid.substring(8);
                    }


                    columnManager.init(999, datasource, elementid);
                    lookupColCollection = fields[j].lookup.lookupcolumns;
                    lookupTable = columnManager.lookupColumnObj(fieldid, "", inputsize, false, false, true, lookupPage, elementid, 100, true, undefined, lookupColCollection, fields[j].readonlylookup === "N");
                    lookup = lookupTable.firstChild.firstChild.firstChild.firstChild; //tbody->tr->td->input
                    $cellDiv.append(lookupTable);

                    if (datasource === "sdiaddress") {
                        hiddenField2 = columnManager.hiddenColumnObj("addresstype", "", null, true);
                        $cellDiv.append(hiddenField2);
                    }
                    if (datasource === "sdidata" || fields[j].tableid === "sdidata") {
                        hiddenField2 = columnManager.hiddenColumnObj("paramlistversionid", "", null, true);
                        $cellDiv.append(hiddenField2);
                        hiddenField3 = columnManager.hiddenColumnObj("variantid", "", null, true);
                        $cellDiv.append(hiddenField3);
                    }
                    if (datasource === "sdiworkitem" || fields[j].tableid === "sdiworkitem") {
                        try {
                            olupd = window["oLUPD_" + elementid + "_workitemid"];
                            if (olupd && olupd.columns && olupd.columns.length > 1) {
                                hiddenField2 = columnManager.hiddenColumnObj("workitemversionid", "", null, true);
                                $cellDiv.append(hiddenField2);
                            }
                        } catch (err) {
                        }
                    }


                    addLookupFieldFunction(lookup, hiddenField2, hiddenField3, elementid, dynamicmaint.getKeyid1(), dynamicmaint.getKeyid2(), dynamicmaint.getKeyid3(), lookupSdc, applyWorkItem);

                }
                else {
                    $cellDiv.html("&nbsp;");
                }
            }
        }
    };

    function getFirstRow(table) {
        var i,
            children,
            retVal;

        children = table.children;
        for (i = 0; i < children.length; i++) {
            if (children[i].tagName === "TBODY") {
                retVal = children[i].firstChild;
                break;
            }
        }
        return retVal;
    }

    /**
     * First resize header columns with data columns.
     *
     * Then resize the data table container so everything else fits onto screen.
     */
    this.resizeGridWidth = function () {
        var i,
            tr,
            tds,
            headerTable,
            table,
            footerTable,
            $headerTableContainer,
            $tableContainer,
            $footerTableContainer,
            $maintContainer,
            $sdiNotes,
            headerCols,
            cols,
            footerCols,
            totalWidth,
            widthArray,
            availableWidth,
            innerTableWidth,
            scrollLeft,
            maxWidth,
            headerCellWidth,
            cellWidth,
            footerCellWidth,
            sdiNotesWidth,
            hasTableRows,
            maintElement,
            maintElementWidth,
            originalWidth;

        headerTable = document.getElementById(elementid + "_headertable");
        table = document.getElementById(elementid + "_table");
        footerTable = document.getElementById(elementid + "_footertable");

        if (headerTable === undefined || headerTable.parentNode.parentNode.style.display === "none") {
            return;
        }

        totalWidth = 10;
        widthArray = [];

        //first loop all columns to get maximum size of table
        headerCols = [];
        tr = getFirstRow(headerTable);
        tds = tr.children;
        for (i = 0; i < tds.length; i++) {
            headerCols[i] = tds[i].firstChild;
        }

        cols = [];
        if (table && getFirstRow(table) !== undefined) {
            tr = getFirstRow(table);
            hasTableRows = (tr !== undefined && tr !== null);
            if (hasTableRows) {
                tds = tr.children;
                for (i = 0; i < tds.length; i++) {
                    cols[i] = tds[i].firstChild;
                }
            }
        }

        footerCols = [];
        if (footerTable && getFirstRow(footerTable) !== undefined) {
            tr = getFirstRow(footerTable);
            tds = tr.children;
            for (i = 0; i < tds.length; i++) {
                footerCols[i] = tds[i].firstChild;
            }
        }

        for (i = 0; i < headerCols.length; i++) {
            headerCellWidth = $(headerCols[i]).width();
            //need to restore the displayvalue column width always after reload
            //so need to load that from attribute
            if ($(headerCols[i]).attr("id") === elementid + "_colheader_sdidataitem_displayvalue") {
                originalWidth = $(headerCols[i]).attr("originalwidth");
                if (originalWidth !== undefined && originalWidth > 0) {
                    headerCellWidth = originalWidth;
                }
            }
            if (headerCols[i].firstChild && headerCols[i].firstChild.nodeName != "#text") {
                headerCellWidth = Math.max(headerCellWidth, $(headerCols[i].firstChild).width());
            }
            cellWidth = 0;
            if (hasTableRows) {
                if (sapphire.browser.ie && top.sapphire.page.html5) {
                    cellWidth = Math.max($(cols[i]).width(), $(cols[i].parentElement).width() + ((i === 0 || i === headerCols.length - 1) ? 0 : 1) - 1);
                } else {
                    cellWidth = Math.max($(cols[i]).width(), $(cols[i].parentElement).width() + ((i === 0 || i === headerCols.length - 1) ? 0 : 1));
                }

                //in case there is an updated select element in the cell:
                if (cols[i].firstChild && cols[i].firstChild.nodeName != "#text") {
                    cellWidth = Math.max(cellWidth, $(cols[i].firstChild).width() + 4);
                }
            }
            footerCellWidth = 0;
            if (footerTable && getFirstRow(footerTable) !== undefined) {
                footerCellWidth = $(footerCols[i]).width();
            }

            maxWidth = headerCellWidth;
            if (cellWidth > maxWidth) {
                maxWidth = cellWidth;
            }
            if (footerCellWidth > maxWidth) {
                maxWidth = footerCellWidth;
            }

            totalWidth += maxWidth + 1;
            widthArray[i] = maxWidth;
        }

        //then set the correct size to each cell
        for (i = 0; i < headerCols.length; i++) {
            headerCellWidth = $(headerCols[i]).width(widthArray[i]);
            if (hasTableRows) {
                cellWidth = $(cols[i]).width(widthArray[i]);
            }
            if (footerTable && getFirstRow(footerTable) !== undefined) {
                footerCellWidth = $(footerCols[i]).width(widthArray[i]);
            }
        }

        //$headerTable.width(totalWidth);
        //$table.width(totalWidth);
        //$footerTable.width(totalWidth);

        $maintContainer = $('#maint_container');
        $headerTableContainer = $("#" + elementid + "_headertablediv");
        $tableContainer = $("#" + elementid + "_tablediv");
        $footerTableContainer = $("#" + elementid + "_footertablediv");
        $sdiNotes = $("#sdinotes");
        //how much horizontal space can be used by the table element
        availableWidth = (window.innerWidth || document.body.clientWidth);
        maintElement = document.getElementById("toptable");
        if (maintElement) {
            maintElementWidth = maintElement.offsetWidth - dynamicmaint.getScrollBarWidth();
            if (!sapphire.browser.ie) {
                maintElementWidth -= 4;
            }
        }
        availableWidth -= ($maintContainer.offset().left + 2);

        if ($sdiNotes.length !== 0) {
            if ($sdiNotes.css("display") !== "none") {
                sdiNotesWidth = 306;
                if (sapphire.browser.ie === true) {
                    sdiNotesWidth += dynamicmaint.getScrollBarWidth();
                }
            }
            else {
                sdiNotesWidth = 31;
                //sdiNotesWidth = 6;
            }
            //sdiNotesWidth = $sdiNotes.width() + 6 + dynamicmaint.getScrollBarWidth();
            availableWidth -= sdiNotesWidth;
        }
        innerTableWidth = $(headerTable).width();
        if ($tableContainer.css("overflow-y") === "scroll") {
            innerTableWidth += dynamicmaint.getScrollBarWidth();
        }

        availableWidth -= 20; //right side
        availableWidth -= 20; //possible maintdiv scrollbar - actually presence should be checked
        availableWidth -= 40; //possible changes due to lv8 layout + sdinotes

        if (maintElementWidth > availableWidth) {
            availableWidth = maintElementWidth;
        }

        if (innerTableWidth > availableWidth) { //not enough space
            $headerTableContainer.width(availableWidth).css("overflow-x", "hidden");

            if (footerTable && getFirstRow(footerTable) !== undefined) {
                $tableContainer.width(availableWidth).css("overflow-x", "hidden");
                $footerTableContainer.width(availableWidth).css("overflow-x", "scroll");
                $footerTableContainer.on("scroll", function () {
                    scrollLeft = $footerTableContainer.prop("scrollLeft");
                    $headerTableContainer.prop("scrollLeft", scrollLeft);
                    $tableContainer.prop("scrollLeft", scrollLeft);
                });
            } else {
                $tableContainer.width(availableWidth).css("overflow-x", "scroll");
                $footerTableContainer.width(availableWidth).css("overflow-x", "hidden");
                $tableContainer.on("scroll", function () {
                    scrollLeft = $tableContainer.prop("scrollLeft");
                    $headerTableContainer.prop("scrollLeft", scrollLeft);
                    $footerTableContainer.prop("scrollLeft", scrollLeft);

                    $tableContainer.attr("scrollLeft", scrollLeft);
                });
            }
        }
        else {
            $headerTableContainer.width(innerTableWidth + 1).css("overflow-x", "hidden");
            $tableContainer.width(innerTableWidth + 1).css("overflow-x", "hidden");
            $footerTableContainer.width(innerTableWidth + 1).css("overflow-x", "hidden");
        }

    };

    this.resizeGridHeight = function () {

        var elementConfig,
            $maintContainer,
            $innerTableContainer,
            $innerTable,
            $footerTable,
            $sdiNotes,
            newHeight,
            scrollBarHeight,
            contentHeight,
            innerTableHeight,
            fixedHeight,
            availableHeight,
            innerDataHeight,
            resizeWidthNeeded,
            autoResizeHeight,
            minimumHeight;

        elementConfig = dynamicmaint.getFormConfig(elementid);
        autoResizeHeight = elementConfig.tab.autoresizeheight !== "N";
        minimumHeight = elementConfig.tab.tablebodyminheight;

        if (minimumHeight === undefined || minimumHeight.length === 0) {
            minimumHeight = 50;
        }

        resizeWidthNeeded = false;
        $maintContainer = $("#maint_div");
        $innerTableContainer = $("#" + elementid + "_tablediv");
        $innerTable = $("#" + elementid + "_table");
        $footerTable = $("#" + elementid + "_footertable");

        if ($innerTableContainer.length === 0) {
            return;
        }

        contentHeight = $('#top-component').height() + $('#bottom-component').height() + 14;
        //contentHeight = document.getElementById($('#maint_div').height());
        innerTableHeight = $innerTableContainer.height();
        fixedHeight = contentHeight - innerTableHeight;
        //note that $(window).height() cannot be used because of Quirks
        availableHeight = (window.innerHeight || document.body.clientHeight) - $maintContainer.offset().top - 2;
        innerDataHeight = $innerTable.height();
        scrollBarHeight = dynamicmaint.getScrollBarWidth();

        //$maintContainer.height(availableHeight);

        $sdiNotes = $("#sdinotes");
        if ($sdiNotes.length !== 0) {
            $sdiNotes.height(availableHeight);
        }
        $sdiNotes = $("#sdinotes_expand");
        if ($sdiNotes.length !== 0) {
            $sdiNotes.height(availableHeight);
        }

        //$("#sidebardiv").height(fullHeight);

        if ($innerTableContainer.css("overflow-x") === "scroll") {
            innerDataHeight += scrollBarHeight;
        }

        if (innerDataHeight > availableHeight - fixedHeight - 10 && innerDataHeight > minimumHeight && autoResizeHeight) {
            newHeight = availableHeight - fixedHeight - 10;
            if (newHeight < minimumHeight) {
                newHeight = minimumHeight;
            }

            $innerTableContainer.height(newHeight);
            $innerTableContainer.css({"border-bottom": "dotted 1px black", "overflow-y": "scroll"});

            //if height grows so that vertical scrollbar is needed, width resize is needed again
            //if ($innerTableContainer.css("overflow-y") === "visible") {
            if ($innerTableContainer.height() < innerDataHeight) {
                resizeWidthNeeded = true;
            }

            /*
             $innerTableContainer.on("scroll", function () {
             if ($innerTableContainer.prop("scrollTop") < $innerTableContainer.prop("scrollHeight")) {
             $innerTableContainer.css("border-bottom", "dotted 1px black");
             } else {
             $innerTableContainer.css("border-bottom", "");
             }
             if ($innerTable.prop("scrollTop") > 0) {
             $innerTableContainer.css("border-top", "dotted 1px black");
             } else {
             $innerTableContainer.css("border-top", "");
             }
             });
             */

        }
        else {
            if ($footerTable.length > 0) {
                $innerTableContainer.height(innerDataHeight);
            } else {
                $innerTableContainer.height(innerDataHeight + 1);
            }
            $innerTableContainer.css({"border-bottom": "none", "overflow-y": "hidden"});
        }

        if (resizeWidthNeeded) {
            self.resizeGridWidth(elementid);
        }
    };

    function updateTitleNum() {
        var titleNum = document.getElementById(elementid + "_tabtitle");
        if (titleNum) {
            titleNum.innerHTML = " (" + dynamicmaint.getElementRowCount(elementid) + ")";
        }
    }

    /**
     * Functionality to draw the dataset grids only if the grid is visible
     * otherwise draw it after the tab is selected
     */
    this.deferredRepaint = function () {

        var isDeferredPaint,
            elementConfig,
            rowCount,
            rowLimit,
            titleNum;

        elementConfig = dynamicmaint.getFormConfig(elementid);

        rowLimit = elementConfig.tab.deferredrowlimit;
        if (rowLimit === undefined || !isNaN(rowLimit)) {
            rowLimit = 50;
        }
        isDeferredPaint = elementConfig.tab.deferredpaint === "Y";

        rowCount = dynamicmaint.getElementRowCount(elementid);
        if (isDeferredPaint && rowCount < rowLimit) {
            isDeferredPaint = false;
        }

        if (!isPainted) {
            if (!isDeferredPaint) {
                this.repaintGrid();
                isPainted = true;
            }
            else if (!$("#" + elementid + "_tablediv").is(":visible") && isDeferredPaint) {
                //update line count in tab header
                titleNum = document.getElementById(elementid + "_tabtitle");
                if (titleNum) {
                    titleNum.innerHTML = " (" + rowCount + ")";
                }
                return;
            }
            else {
                var bodyElem = document.getElementById("pagebody");
                if (!bodyElem) {
                    bodyElem = document.getElementById("layoutbody");
                }
                var modalCover = sapphire.ui.modalCover.create(DYM.Dialog.modalCoverId, bodyElem, 20);
                modalCover.style.zIndex = 50;
                sapphire.ui.modalCover.show(modalCover);
                top.modernLayout.loader.show(0);
                window.setTimeout(function () {
                    self.repaintGrid(elementid, modalCover);
                }, 200);

                isPainted = true;
            }
        }

    };


    /**
     * Repaints a grid element.
     */
    this.repaintGrid = function (elementIdParam, modalCover) {
        var i,
            $table,
            $tbody,
            $footerTable,
            elementConfig,
            addEmptyRow,
            datasource,
            pagemode,
            elementData,
            rowTemplate,
            elementReadOnlyRule,
            elementReadOnly,
            primaryDataRow,
            rowStatus,
            buttonDiv,
            isDeferredPaint,
            rowCount,
            rowLimit;

        cells = []; // cell collection for filldown etc.
        elementConfig = dynamicmaint.getFormConfig(elementid);

        addEmptyRow = (elementConfig.addemptyrow === "Y");
        pagemode = dynamicmaint.getPageMode();
        datasource = elementConfig.datasource;

        elementData = dynamicmaint.getFormData(datasource);
        if (elementData === undefined) {
            elementData = [];
        }

        $table = $("#" + elementid + "_table");
        if ($table.length === 0) {
            $table = $("<table>", {
                id: elementid + "_table",
                cellpadding: 0,
                cellspacing: 0
            });
            $table.css("border-collapse", "collapse");
            $tbody = $("<tbody>");
            $table.append($tbody);

            $("#" + elementid + "_tablediv").append($table);
        }
        else {
            $table.find("tbody").empty();
        }

        //update line count in tab header
        updateTitleNum();


        rowLimit = elementConfig.tab.deferredrowlimit;
        if (rowLimit === undefined || !isNaN(rowLimit)) {
            rowLimit = 50;
        }
        isDeferredPaint = elementConfig.tab.deferredpaint === "Y";

        rowCount = dynamicmaint.getElementRowCount(elementid);
        if (isDeferredPaint && rowCount < rowLimit) {
            isDeferredPaint = false;
        }

        if (!$("#" + elementid + "_tablediv").is(":visible") && isDeferredPaint) {
            isPainted = false;
            return;
        } else {
            isPainted = true;
        }


        $footerTable = $("#" + elementid + "_footertable");
        if ($footerTable.length !== 0) {
            $footerTable.find("tbody").empty();
        }

        rowTemplate = createRowTemplate(elementConfig);

        try {
            elementReadOnlyRule = elementConfig.readonlyrule;
            primaryDataRow = dynamicmaint.getFormData("primary")[dynamicmaint.getActiveRow()];
            elementReadOnlyRule = dynamicmaint.replaceVar(elementReadOnlyRule, primaryDataRow);
            if (elementReadOnlyRule !== undefined && elementReadOnlyRule !== "") {
                elementReadOnly = eval(elementReadOnlyRule);
            }
        } catch (err) {
            elementReadOnly = false;
        }

        buttonDiv = document.getElementById(elementid + "_buttondiv");
        if (buttonDiv) {
            if (elementReadOnly || pagemode === "view") {
                buttonDiv.style.display = "none";
            } else {
                buttonDiv.style.display = "block";
            }
        }

        //then add new rows
        for (i = 0; i < elementData.length; i++) {
            rowStatus = elementData[i].__rowstatus;
            if (rowStatus !== "D" && rowStatus !== "X") {
                self.printRow($table, elementData[i], i, rowTemplate, false, elementReadOnly);
            }
        }

        //if add or edit mode, add new empty row
        if ((pagemode === 'add' || pagemode === 'edit') && addEmptyRow) {
            self.addFooterRow();
        }

        self.resizeGridWidth();
        self.resizeGridHeight();

        $(window).resize(function () {
            clearTimeout(resizeTimer);
            resizeTimer = setTimeout(function () {
                self.resizeGridWidth();
                self.resizeGridHeight();
            }, 100);
        });


        if (modalCover !== undefined) {
            sapphire.ui.modalCover.hide(modalCover);
            top.modernLayout.loader.hide();
        }

        gridHandler = new GridHandler(cells, elementid + "menu1", elementid, -1, -1, elementid + "menu1shadow", elementid + "menu1selectblocker");


    };

    this.loadDataCallback = function (dataSet) {
        var i;

        if (dataSet.length > 0) {
            if (dataSet[0].__rowid == undefined) { // data set doesn't have row ids, so let's add them
                for (i = 0; i < dataSet.length; i++) {
                    dataSet[i].__rowid = elementid + i;
                }
            }
        }

        dynamicmaint.setElementData(elementid, dataSet);
        self.repaintGrid();
    };

    //noinspection JSUnusedGlobalSymbols
    /**
     * Adds new rows using properties from entered rows. New row's status will be "A".
     *
     * @param {Array} clearFields - these fields are not copied. For example you may want to skip detail key columns.
     * @param {Array} fillFields - these additional field values are added to copied row
     * @param {boolean} copyDetails - if true, details are copied too by
     */
    this.copySelectedRows = function (clearFields, fillFields, copyDetails) {
        var elementConfig,
            datasource,
            elementData,
            rowIds,
            arrRowIds,
            i,
            j,
            k,
            newRow,
            originalRowCount,
            keyColumns,
            arrKeyColumns;

        elementConfig = dynamicmaint.getFormConfig(elementid);
        datasource = elementConfig.datasource;
        elementData = dynamicmaint.getFormData(datasource);
        rowIds = self.getSelectedRows();
        if (rowIds !== "") {
            arrRowIds = rowIds.split(";");

            originalRowCount = elementData.length;
            for (i = 0; i < arrRowIds.length; i++) {
                for (j = 0; j < originalRowCount; j++) {
                    if (arrRowIds[i] === elementData[j].__rowid) {
                        newRow = JSON.parse(JSON.stringify(elementData[j]));
                        newRow.__rowstatus = "A";
                        newRow.__rowid = elementid + elementData.length;
                        //clear fields
                        for (k = 0; k < clearFields.length; k++) {
                            delete newRow[clearFields[k]];
                        }

                        //update template
                        if (copyDetails) {
                            keyColumns = elementConfig.keycolumns;
                            arrKeyColumns = keyColumns.split(";");
                            if (arrKeyColumns.length === 1 && keyColumns !== "") {
                                newRow.templateid = elementData[j][arrKeyColumns[0]];
                            }
                        }
                        self.addRow(newRow);
                    }
                }
            }
        }

    };

    this.getGridHandler = function () {
        return gridHandler;
    };

    this.repaintGridField = function (field, elementIsReadonly, rownum, datasource) {
        var elementConfig = dynamicmaint.getFormConfig(elementid);
        //set correct row number etc. to columnmanager
        columnManager.init(rownum, datasource);
        datasource = elementConfig.datasource;
        var elementData = dynamicmaint.getFormData(datasource);

        columnManager.repaintField(field, elementIsReadonly, true, rownum, elementData[rownum]);
    };

};

