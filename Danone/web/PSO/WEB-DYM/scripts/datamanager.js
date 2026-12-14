/*
 * Copyright (c) 2013 Software Point Oy.  All rights reserved.
 *
 * Project: DYNAMICMAINT
 *
 * This software is the proprietary information of Software Point Oy.
 * Use is subject to license terms.
 */

/*global $, dynamicmaint*/

/**
 * @namespace Holds all DynamicMaintenance functionality
 */
var DYM = DYM || {};

/**
 * JavaScript file for holding DynamicMaint data.
 *
 * $Author: amaire $
 * $Revision: 1.2 $
 * $Date: 2022/03/07 10:03:21 $
 *
 * @class DynamicMaint class
 */
DYM.DataManager = function () {

    "use strict";

    var self,
        formData,
        activeRow;

    //initialize the data collection
    formData = {};
    activeRow = 0;
    self = this;

    /**
     * Clear all data.
     */
    this.clear = function () {
        var elementid;

        for (elementid in formData) {
            if (formData.hasOwnProperty(elementid)) {
                formData[elementid] = [ ];
            }
        }
    };

    /**
     * Updates data collection.
     *
     * @param {string} datasource - data source name
     * @param {[]} collection - data rows
     */
    this.setElementData = function (datasource, collection) {
        formData[datasource] = collection;
    };

    /**
     * Add a new row or replace existing in a data collection
     *
     * @param {string} datasource
     * @param {number} rowNum
     * @param {object} data
     */
    this.setElementRow = function (datasource, rowNum, data) {
        if (formData[datasource] === undefined) {
            formData[datasource] = [];
        }
        formData[datasource][rowNum] = data;
    };

    /**
     * Add new data value to data row. The value is saved to data collection, not printed on form.
     *
     * @param {string} datasource
     * @param {number} rownum
     * @param {string} fieldid
     * @param {string} value
     */
    this.setFormData = function (datasource, rownum, fieldid, value) {
        if (formData[datasource] === undefined) {
            formData[datasource] = [ ];
        }
        if (rownum === null) {
            rownum = 0;
        }

        if (formData[datasource][rownum] === undefined) {
            formData[datasource][rownum] = { };
        }
        formData[datasource][rownum][fieldid] = value;
    };

    /**
     * Set new value to a field.
     *
     * @param {string} datasource
     * @param {string} rowid
     * @param {string} fieldid
     * @param {string} value
     */
    this.setChangedDataByRowId = function (datasource, rowid, fieldid, value) {
        var i,
            rowstatus;

        if (!fieldid.endsWith("__")) {
            fieldid += "__";
        }
        if (formData[datasource] === undefined) {
            formData[datasource] = [ ];
        }
        for (i = 0; i < formData[datasource].length; i++) {
            /*jslint nomen:true*/
            if (formData[datasource][i].__rowid === rowid) {
                formData[datasource][i][fieldid] = value;
                rowstatus = formData[datasource][i].__rowstatus;
                if (rowstatus === "X") {
                    formData[datasource][i].__rowstatus = "A";
                } else if (rowstatus !== "A") {
                    formData[datasource][i].__rowstatus = "E";
                }
                break;
            }
        }
    };

    /**
     * Set new value to a field.
     *
     * @param {string} datasource
     * @param {number} rowNum
     * @param {string} fieldid
     * @param {string} value
     */
    this.setChangedData = function (datasource, rowNum, fieldid, value) {
        var rowstatus;

        if (!fieldid.endsWith("__")) {
            fieldid += "__";
        }
        if (formData[datasource] === undefined) {
            formData[datasource] = [ ];
        }
        if (formData[datasource][rowNum] === undefined) {
            formData[datasource][rowNum] = { };
            formData[datasource][rowNum].__rowstatus = "A";
        }

        formData[datasource][rowNum][fieldid] = value;
        /*jslint nomen:true*/
        rowstatus = formData[datasource][rowNum].__rowstatus;
        if (rowstatus === "X") {
            formData[datasource][rowNum].__rowstatus = "A";
        } else if (rowstatus !== "A") {
            formData[datasource][rowNum].__rowstatus = "E";
        }
    };

    /**
     * Update value.
     *
     * @param {string} datasource - data source name
     * @param {number} rownum - row number
     * @param {string} fieldId - field id
     * @param {string} value - the value
     * @returns {boolean} - true if given datasource and row was found, otherwise false
     */
    this.updateValue = function (datasource, rownum, fieldId, value) {

        if (datasource === "parent" ) {
            //find the correct parent row for this row
            rownum = dynamicmaint.findParentRow(rownum);
        }

        if (formData[datasource] === undefined || formData[datasource][rownum] === undefined) {
            return false;
        }

        formData[datasource][rownum][fieldId + "__"] = value;
        return true;
    };

    /**
     * Adds rows from an object array (usually fetched with AJAX) to given data collection.
     *
     * @param {Array} fromArray - source array
     * @param {string} datasourceid - data source id
     */
    this.addRowsToFormData = function (fromArray, datasourceid) {
        var i,
            key,
            newrownum;

        if (formData[datasourceid] === undefined) {
            formData[datasourceid] = [ ];
        }
        for (i = 0; i < fromArray.length; i++) {
            newrownum = formData[datasourceid].length;
            formData[datasourceid][newrownum] = { };
            for (key in fromArray[i]) {
                if (fromArray[i].hasOwnProperty(key)) {
                    formData[datasourceid][newrownum][key] = fromArray[i][key];
                }
            }
        }
    };

    /**
     * Return form data collection.
     *
     * @param {string=} elementid - the data collection. If this is empty, return full form data collection.
     * @returns {object|Array|undefined} form or element data collection.
     */
    this.getFormData = function (elementid) {
        var retval;
        if (elementid === undefined || elementid === "") {
            retval = formData;
        } else {
            retval = formData[elementid];
            if (retval === undefined) {
                retval = [ ];
                formData[elementid] = retval;
            }
        }
        return retval;
    };

    /**
     * Returns value from field.
     *
     * @param {string} fieldid - field id
     * @param {string=} datasource (if left empty, defaults to "primary")
     * @param {number=} rownum (if left empty, defaults to active row)
     * @returns {string|undefined}
     */
    this.getFormValue = function (fieldid, datasource, rownum) {
        var retval;

        if (datasource === undefined) {
            datasource = "primary";
        }
        if (rownum === undefined) {
            rownum = activeRow;
        }

        if (datasource === "parent" ) {
            //find the correct parent row for this row
            rownum = dynamicmaint.findParentRow(rownum);
        }


        if (formData[datasource] !== undefined && formData[datasource][rownum] !== undefined) {
            retval = formData[datasource][rownum][fieldid + "__"];
            if (retval === undefined) {
                retval = formData[datasource][rownum][fieldid];
            }
            //if (retval === undefined) {
            //    retval = "";
            //}
        }

        return retval;
    };

    /**
     * Return formData rows that have been added, changed, or deleted. Non-touched rows are ignored.
     *
     * @returns {{}}
     */
    this.getClearedFormData = function () {
        var key,
            i,
            clearedData,
            rowstatus,
            rowNum;

        clearedData = { };

        for (key in formData) {
            if (formData.hasOwnProperty(key) && typeof formData[key] === "object") {

                for (i = 0; i < formData[key].length; i++) {
                    /*jslint nomen:true*/
                    rowstatus = formData[key][i].__rowstatus;
                    if (rowstatus === "A" || rowstatus === "E" || rowstatus === "D") {
                        if (clearedData[key] === undefined) {
                            clearedData[key] = [];
                        }
                        rowNum = clearedData[key].length;
                        clearedData[key][rowNum] = formData[key][i];
                        if (rowstatus === "A" && clearedData[key][rowNum].keyid1 === "*") {
                            clearedData[key][rowNum].keyid1 = "[keyid1]";
                        }
                    }
                }
            }
        }
        return clearedData;
    };

    /**
     * Get dataset row ids by keyid1, keyid2 and keyid3 values.
     *
     * @param {string} datasource - data source name
     * @param {boolean} virtualOnly - return only unsaved virtual rows
     * @param {string=} keyid1 - keyid 1
     * @param {string=} keyid2 - keyid 2
     * @param {string=} keyid3 - keyid 3
     * @returns {string}
     */
    this.getDatasetRowsByKeyids = function (datasource, virtualOnly, keyid1, keyid2, keyid3) {
        var rowids,
            i,
            rows;

        rowids = "";
        rows = self.getFormData(datasource);

        if (keyid1 === undefined || keyid1 === null || keyid1 === "(null)" || keyid1 === "*") {
            keyid1 = "[keyid1]";
        }
        if (keyid2 === undefined || keyid2 === null || keyid2 === "(null)") {
            keyid2 = "";
        }
        if (keyid3 === undefined || keyid3 === null || keyid3 === "(null)") {
            keyid3 = "";
        }

        for (i = 0; i < rows.length; i++) {
            /*jslint nomen:true*/
            if ((rows[i].keyid1 === keyid1 || keyid1 === "") && (rows[i].keyid2 === keyid2 || keyid2 === "") && (rows[i].keyid3 === keyid3 || keyid3 === "") && (!virtualOnly || rows[i].__virtual === "Y")) {
                if (rowids.length > 0) {
                    rowids += ";";
                }
                rowids += rows[i].__rowid;
            }
        }

        return rowids;
    };

    /**
     * Delete row from data source. This does not affect the HTML table which must be redrawn afterwards.
     *
     * @param {string} datasourceId - data source
     * @param {string} rowid - row id
     * @param {boolean} removeCompletely - if true, remove row from cache; if not, remove only new rows, otherwise mark them as deleted
     * @param {boolean} clearVirtualRows - if true, mark virtual rows to status X instead of deleting them
     */
    this.deleteRow = function (datasourceId, rowid, removeCompletely, clearVirtualRows) {
        var i,
            datasource,
            rowstatus,
            virtual;

        datasource = self.getFormData(datasourceId);
        if (!datasource) {
            return;
        }
        for (i = 0; i < datasource.length; i++) {
            /*jslint nomen:true*/
            if (datasource[i].__rowid === rowid) {
                rowstatus = datasource[i].__rowstatus;
                if (rowstatus === undefined) {
                    rowstatus = "";
                }
                virtual = (datasource[i].__virtual === "Y");
                /*
                if (removeCompletely) {
                    datasource.splice(i, 1);
                    self.setElementData(datasourceId, reindexArray(datasource));
                }
                else if (rowstatus === "A" || rowstatus === "V") {
                    if (markX) {
                        datasource[i].__rowstatus = "X";
                    }
                    else {
                        datasource.splice(i, 1);
                        self.setElementData(datasourceId, reindexArray(datasource));
                    }
                }
                */
                if (rowstatus === "A" || removeCompletely) {
                    datasource[i].__rowstatus = "X";
                } else if (virtual && clearVirtualRows) {
                    datasource[i].__rowstatus = "X";
                } else {
                    datasource[i].__rowstatus = "D";
                }
                break;
            }
        }
    };

    /**
     * Used by createIndex method.
     *
     * @param {object} tableRow - data row
     * @param {Array} columns - columns of the row that are used to construct the key
     * @returns {string}
     */
    function generateKey(tableRow, columns) {
        var i,
            key,
            keypart;

        key = "";
        for (i = 0; i < columns.length; i++) {
            if (i > 0) {
                key += ";";
            }
            if (columns[i].indexOf(":") !== -1) {
                keypart = columns[i].substring(columns[i].indexOf(":") + 1);
            }
            else {
                keypart = tableRow[columns[i]];
            }
            if (keypart !== null) {
                key += keypart;
            }
        }
        return key;
    }

    /**
     * Creates index from table. The "index" is an object where given table columns act as keys to rows.
     *
     * @param {Array} table - the data table
     * @param {Array} columns - the columns that are used to generate the key
     * @returns {object}
     */
    function createIndex(table, columns) {
        var i,
            index,
            key;

        index = { };
        if (table === null) {
            table = [ ];
        }
        for (i = 0; i < table.length; i++) {
            if (table[i].__rowstatus !== "X") {
                key = generateKey(table[i], columns);
                if (index[key] === undefined) {
                    index[key] = [];
                }
                index[key][index[key].length] = table[i];
            }
        }
        return index;
    }

    /**
     * Copies values from collection to another. Used by generateDatasetObjects function.
     *
     * @param {object} fromCollection - source
     * @param {object} toCollection - target
     */
    function copyCollectionValues(fromCollection, toCollection) {
        var key;

        for (key in fromCollection) {
            if (fromCollection.hasOwnProperty(key)) {
                toCollection[key] = fromCollection[key];
            }
        }
    }

    /**
     * Comparator function for rows; uses usersequence value
     *
     * @param {object} pl1 - object 1
     * @param {object} pl2 - object 2
     * @returns {number}
     */
    function usersequenceComparator(pl1, pl2) {
        var userseq1,
            userseq2;

        /*jslint nomen:true*/
        userseq1 = pl1.usersequence__;
        if (userseq1 === undefined) {
            userseq1 = pl1.usersequence;
        }
        userseq2 = pl2.usersequence__;
        if (userseq2 === undefined) {
            userseq2 = pl2.usersequence;
        }
        return userseq1 - userseq2;
    }


    /**
     * Generates tree-like object containing SDIWorkItem, SDIData, SDIDataApproval, and SDIDataItem data.
     *
     * Souce datasets may be passed as arguments. If they aren't, the data is fetched from datamanager.
     *
     * @param {string} baseLevel - sdidata or sdiworkitem
     * @param {boolean} includeVirtual - if true, include virtual rows even if they have been deleted
     * @param {Array=} workitemData
     * @param {Array=} sdidataData
     * @param {Array=} sdidataitemData
     * @param {Array=} sdidataapprovalData
     * @returns {Array}
     */
    this.generateDatasetObjects = function (baseLevel, includeVirtual, workitemData, sdidataData, sdidataitemData, sdidataapprovalData) {

        var i,
            j,
            k,
            sdidataGroup,
            sdiworkitemNum,
            sdidataNum,
            sdidataitemNum,
            sdidataapprovalNum,
            sdidataIndex,
            sdidataitemIndex,
            sdidataapprovalIndex,
            keyid1Selected,
            workitemRowspan,
            sdidatakey,
            sdidatas,
            sdidataRowspan,
            sdidataKey,
            sdidataitems,
            sdidataapprovals,
            sdidataitemRowId;

        sdidataGroup = [ ];

        if (workitemData === undefined && sdidataData === undefined && sdidataitemData === undefined && sdidataapprovalData === undefined) {
            if (baseLevel !== "sdidata") {
                workitemData = self.getFormData("sdiworkitem");
            }
            sdidataData = self.getFormData("sdidata");
            sdidataitemData = self.getFormData("sdidataitem");
            sdidataapprovalData = self.getFormData("sdidataapproval");
        }

        if (workitemData === undefined) {
            workitemData = [ ];
        }

        if (baseLevel === "sdidata") {
            workitemData = sdidataData;
        }

        workitemData.sort(usersequenceComparator);

        if (sdidataData === undefined || sdidataitemData === undefined) {
            return sdidataGroup;
        }


        sdidataIndex = createIndex(sdidataData, ["sdcid", "keyid1", "keyid2", "keyid3", "__parentworkitemid", "__parentworkiteminstance"]);
        sdidataapprovalIndex = createIndex(sdidataapprovalData, ["sdcid", "keyid1", "keyid2", "keyid3", "paramlistid", "paramlistversionid", "variantid", "dataset"]);
        sdidataitemIndex = createIndex(sdidataitemData, ["sdcid", "keyid1", "keyid2", "keyid3", "paramlistid", "paramlistversionid", "variantid", "dataset"]);

        for (i = 0; i < workitemData.length; i++) {
            keyid1Selected = dynamicmaint.getActiveKeyid();
            /*jslint nomen:true*/
            if ((includeVirtual || workitemData[i].__rowstatus !== "D") && workitemData[i].__rowstatus !== "X" && (keyid1Selected === "*" || keyid1Selected === "" || workitemData[i].keyid1 === keyid1Selected || baseLevel === "sdidata")) {
                sdiworkitemNum = sdidataGroup.length;
                sdidataGroup[sdiworkitemNum] = { };
                copyCollectionValues(workitemData[i], sdidataGroup[sdiworkitemNum]);
                workitemRowspan = 1;
                sdidataGroup[sdiworkitemNum].__sdidata = [ ];
                if (baseLevel === "sdidata") {
                    sdidatas = [];
                    sdidatas[0] = sdidataData[i];
                } else {
                    sdidatakey = generateKey(workitemData[i], ["sdcid", "keyid1", "keyid2", "keyid3", "workitemid", "workiteminstance"]);
                    sdidatas = sdidataIndex[sdidatakey];
                    if (sdidatas === undefined) {
                        sdidatas = [ ];
                    }
                }
                for (j = 0; j < sdidatas.length; j++) {
                    if ((includeVirtual || sdidatas[j].__rowstatus !== "D") && sdidatas[j].__rowstatus !== "X") {
                        sdidataNum = sdidataGroup[sdiworkitemNum].__sdidata.length;

                        sdidataGroup[sdiworkitemNum].__sdidata[sdidataNum] = { };
                        copyCollectionValues(sdidatas[j], sdidataGroup[sdiworkitemNum].__sdidata[sdidataNum]);
                        sdidataRowspan = 1;
                        if (j > 0) {
                            workitemRowspan += 1;
                        }
                        sdidataGroup[sdiworkitemNum].__sdidata[sdidataNum].__sdidataitem = [ ];
                        sdidataKey = generateKey(sdidatas[j], ["sdcid", "keyid1", "keyid2", "keyid3", "paramlistid", "paramlistversionid", "variantid", "dataset"]);
                        sdidataitems = sdidataitemIndex[sdidataKey];
                        if (sdidataitems === undefined) {
                            sdidataitems = [ ];
                        }
                        for (k = 0; k < sdidataitems.length; k++) {
                            sdidataitemRowId = sdidataitems[k].__rowid;
                            //sdidataitemRowNum = sdidataitems[i].__rownum;
                            //self.setFormData("sdidataitem", sdidataitemRowNum, "__parentrowid", sdidatas[j].__rowid);
                            if ((includeVirtual || sdidataitems[k].__rowstatus !== "D") && sdidataitems[k].__rowstatus !== "X") {
                                sdidataitemNum = sdidataGroup[sdiworkitemNum].__sdidata[sdidataNum].__sdidataitem.length;

                                sdidataGroup[sdiworkitemNum].__sdidata[sdidataNum].__sdidataitem[sdidataitemNum] = { };
                                copyCollectionValues(sdidataitems[k], sdidataGroup[sdiworkitemNum].__sdidata[sdidataNum].__sdidataitem[sdidataitemNum]);
                                if (k > 0) {
                                    sdidataRowspan += 1;
                                    workitemRowspan += 1;
                                }
                            }
                        }
                        sdidataGroup[sdiworkitemNum].__sdidata[sdidataNum].__rowspan = sdidataRowspan;

                        sdidataapprovals = sdidataapprovalIndex[sdidataKey];
                        if (sdidataapprovals === undefined) {
                            sdidataapprovals = [ ];
                        }
                        sdidataGroup[sdiworkitemNum].__sdidata[sdidataNum].__sdidataapproval = [ ];
                        for (k = 0; k < sdidataapprovals.length; k++) {
                            if ((includeVirtual || sdidataapprovals[k].__rowstatus !== "D") && sdidataapprovals[k].__rowstatus !== "X") {
                                sdidataapprovalNum = sdidataGroup[sdiworkitemNum].__sdidata[sdidataNum].__sdidataapproval.length;
                                sdidataGroup[sdiworkitemNum].__sdidata[sdidataNum].__sdidataapproval[sdidataapprovalNum] = { };
                                copyCollectionValues(sdidataapprovals[k], sdidataGroup[sdiworkitemNum].__sdidata[sdidataNum].__sdidataapproval[sdidataapprovalNum]);
                            }
                        }

                    }
                }
                sdidataGroup[sdiworkitemNum].__rowspan = workitemRowspan;
            }
        }

        return sdidataGroup;
    };

    /**
     * Delete dataset rows from cache.
     *
     * @param {string} baseLevel - sdidata or sdiworkitem
     * @param {string} rowids - comma-separated rows
     * @param {string=} sClearVirtualRows
     */
    this.removeDatasetRows = function (baseLevel, rowids, sClearVirtualRows) {
        var i,
            j,
            k,
            x,
            datasetGroup,
            arrRowids,
            sdiworkitemRowid,
            deleteThis,
            datasets,
            sdidataRowid,
            dataitems,
            sdidataitemRowid,
            clearVirtualRows;

        clearVirtualRows = (sClearVirtualRows === "Y");

        datasetGroup = self.generateDatasetObjects(baseLevel, clearVirtualRows);
        arrRowids = rowids.split(";");

        for (i = 0; i < datasetGroup.length; i++) {

            /*jslint nomen:true*/
            sdiworkitemRowid = datasetGroup[i].__rowid;

            deleteThis = false;
            for (x = 0; x < arrRowids.length; x += 1) {
                if (arrRowids[x] === sdiworkitemRowid) {
                    deleteThis = true;
                    break;
                }
            }
            if (deleteThis) {
                if (baseLevel !== "sdidata") {
                    self.deleteRow("sdiworkitem", sdiworkitemRowid, false, clearVirtualRows);
                }
                datasets = datasetGroup[i].__sdidata;
                if (datasets !== undefined) {
                    for (j = 0; j < datasets.length; j++) {
                        sdidataRowid = datasetGroup[i].__sdidata[j].__rowid;
                        self.deleteRow("sdidata", sdidataRowid, (baseLevel !== "sdidata"), clearVirtualRows);
                        dataitems = datasetGroup[i].__sdidata[j].__sdidataitem;
                        if (dataitems !== undefined) {
                            for (k = 0; k < dataitems.length; k += 1) {
                                sdidataitemRowid = datasetGroup[i].__sdidata[j].__sdidataitem[k].__rowid;
                                self.deleteRow("sdidataitem", sdidataitemRowid, true, clearVirtualRows);
                            }
                        }
                    }
                }
            }
        }

    };

    this.addEmptyRow = function(datasourceId) {
        var datasourcePrefix,
            index;

        datasourcePrefix = datasourceId;
        if (datasourcePrefix === "primary") {
            datasourcePrefix = "pr";
        }

        if (formData[datasourceId] === undefined) {
            formData[datasourceId] = [ ];
        }
        index = formData[datasourceId].length;

        formData[datasourceId][index] = {
            "__rowstatus" : "A",
            "__rowid" : datasourcePrefix + index
        };
        return index;
    };

    this.getElementRowCount = function (datasourceId) {
        var elementData,
            i,
            rowStatus,
            count;

        count = 0;

        elementData = self.getFormData(datasourceId);
        if (!elementData) {
            return 0;
        }

        for (i = 0; i < elementData.length; i++) {
            rowStatus = elementData[i].__rowstatus;
            if (rowStatus !== "D" && rowStatus !== "X") {
                count += 1;
            }
        }

        return count;
    };

    //noinspection JSUnusedGlobalSymbols
    /**
     * Clears the form, but keeps the parent data set.
     *
     * You can enter primary fields that should be preserved as arguments to this function.
     */
    /*
     this.clearKeepParent = function () {
     var elementid,
     i,
     j,
     field,
     parentlinkcol1,
     parentlinkcol2,
     originalFields;

     if (editmultiple) {
     return;
     }
     if (dataChanged && !confirm(self.msg_you_have_unsaved_modifications_continue)) {
     return;
     }

     //clear all fields except parent data (and primary; it will be cleared later on)
     for (elementid in formData) {
     if (formData.hasOwnProperty(elementid)) {
     if (elementid !== "parent" && elementid !== "primary") {
     formData[elementid] = [ ];
     }
     }
     }

     parentlinkcol1 = "requestid";
     parentlinkcol2 = "";

     originalFields = [];
     for (field in formData["primary"][0]) {
     if (formData["primary"][0].hasOwnProperty(field)) {
     if (field.indexOf("__") === -1) {
     originalFields.push(field);
     }
     }
     }

     for (i = 0; i < originalFields.length; i++) {
     field = originalFields[i];

     //you can define which fields should be preserved
     for (j = 0; i < arguments.length; j++) {
     if (arguments[j] === field) {
     formData["primary"][0][field + "__"] = formData["primary"][0][field];
     }
     }
     if (field === parentlinkcol1 || field === parentlinkcol2) {
     formData["primary"][0][field + "__"] = formData["primary"][0][field];
     }
     delete formData["primary"][0][field];
     }
     jslint nomen:true
     formData["primary"][0].__rowstatus = "A";

     self.clearRset();
     pagemode = "add";
     dataChanged = false;
     keyid1Selected = "*";
     keyid2Selected = "";
     keyid3Selected = "";
     self.repaint(false);
     };   */

};
