/*
 * Copyright (c) 2013 Software Point Oy.  All rights reserved.
 *
 * Project: DYNAMICMAINT
 *
 * This software is the proprietary information of Software Point Oy.
 * Use is subject to license terms.
 */

/*global confirm, sapphire, dynamicmaint */

/**
 * API functions to be called outside the DynamicMaint framework.
 *
 * $Author: amaire $
 * $Revision: 1.2 $
 * $Date: 2022/03/07 10:03:21 $
 */

//noinspection JSUnusedGlobalSymbols
/**
 * Closes popup window and refreshes the caller window.
 */
function closeAndRefreshPopup() {
    "use strict";

    var pagemode,
        dataChanged,
        winOpener,
        popupDialog;

    if ( window.opener !== undefined && window.opener !== null ){
        winOpener = window.opener;
    } else if ( window.frameElement !== undefined && window.frameElement !== null ){
        var iDN = top.sapphire.ui.dialog.getDialogNumber( window );
        if ( iDN !== undefined && iDN !== null ){
            popupDialog = top.sapphire.ui.dialog.getDialogObject( iDN );
            if ( popupDialog !== undefined && popupDialog !== null ){
                winOpener = popupDialog.opener;
            }
        }
        else {
            winOpener = window.parent;
        }
    }

    pagemode = dynamicmaint.getPageMode();
    dataChanged = dynamicmaint.getChangesMade();

    if ((pagemode === "add" || pagemode === "edit") && dataChanged) {
        if (!confirm(dynamicmaint.msg_you_have_unsaved_modifications_continue)) {
            return;
        }
    }
    dynamicmaint.clearRset();
    if (winOpener) {
        winOpener.refreshList();
    }

    if (popupDialog != null) {
        closePopupWindow(window.frameElement.name);
    } else {
        closePopupWindow();
    }
}

/**
 * Dynamic maintenance page API.
 *
 * @constructor
 */
function DMAPI() {
    "use strict";

    //noinspection JSUnusedGlobalSymbols
    this.api_desc = "Sapphire API for handling DynamicMaint page data.";

    this.getKeyid1 = function () {
        return dynamicmaint.getKeyid1();
    };

    this.getKeyid2 = function () {
        return dynamicmaint.getKeyid2();
    };

    this.getKeyid3 = function () {
        return dynamicmaint.getKeyid3();
    };

    /**
     * Returns value from field.
     *
     * @param {string} fieldid - field id
     * @param {string=} dataset - the data set (if left empty, defaults to "primary")
     * @param {number=} rownum - the row number (if left empty, defaults to active row; usually 0)
     * @returns {string|undefined}
     */
    this.getFormValue = function (fieldid, dataset, rownum) {
        var value = dynamicmaint.getFormValue(fieldid, dataset, rownum);
        if (value === undefined) {
            value = "";
        }
        return value;
    };

    /**
     * Set value to a field.
     *
     * @param {string} fieldid - field id
     * @param {string|number} value - value
     * @param {string=} dataset - data set (default is primary)
     * @param {number=} rownum - row number (default is active row, usually 0)
     */
    this.setFormValue = function (fieldid, value, dataset, rownum) {
        dynamicmaint.setFormValue(fieldid, value, dataset, rownum);
    };

    /**
     * Remove "columnid__" values and put them as "columnid" values.
     *
     * @param {Array} dataSet
     */
    var flushChangedValues = function (dataSet) {
        var i,
            row,
            columnId,
            changedDataSet;

        changedDataSet = [];

        for (i = 0; i < dataSet.length; i++) {
            row = dataSet[i];
            changedDataSet[i] = { };
            for (columnId in row) {
                if (row.hasOwnProperty(columnId)) {
                    if (columnId.substring(columnId.length - 2, columnId.length) === "__") {
                        changedDataSet[i][columnId.substring(0, columnId.length - 2)] = dataSet[i][columnId];
                    } else if (changedDataSet[i][columnId] === undefined) {
                        changedDataSet[i][columnId] = dataSet[i][columnId];
                    }
                }
            }
        }

        return changedDataSet;
    };

    /**
     * Returns form data.
     *
     * If datasource (for example "primary", "sdidata", etc) is provided, return
     *
     * @param {string=} datasource
     * @returns {object|array}
     */
    this.getFormData = function (datasource) {
        var ret,
            dataSet;

        if (datasource === undefined) {
            ret = dynamicmaint.getFormData();
            for (dataSet in ret) {
                if (ret.hasOwnProperty(dataSet)) {
                    ret[dataSet] = flushChangedValues(ret[dataSet]);
                }
            }
        } else {
            ret = flushChangedValues(dynamicmaint.getFormData(datasource));
        }

        return ret;
    };

    //noinspection JSUnusedGlobalSymbols
    /**
     * Checks if current user has given role.
     *
     * @param {string} matchRole - role to check
     * @returns {boolean} - true if user has given role
     */
    this.hasRole = function (matchRole) {
        var i,
            retval,
            roles;

        retval = false;
        roles = sapphire.connection.sysUserRoleList.split(";");
        for (i = 0; i < roles.length; i++) {
            if (roles[i] === matchRole) {
                retval = true;
                break;
            }
        }
        return retval;
    };

    /**
     * Reloads given dataset.
     */
    this.reloadDataSet = function () {
        dynamicmaint.reload();
    };

    /**
     * Is the form in "save as template" mode?
     *
     * @returns {boolean}
     */
    this.isTemplate = function () {
        return dynamicmaint.isSaveAsTemplate();
    };

    /**
     * Return dataset row number by keyid1..3.
     *
     * @param {string} keyid1
     * @param {string=} keyid2
     * @param {string=} keyid3
     * @returns {number}
     */
    this.getRowNumberByElementId = function (elementid, keyid1, keyid2, keyid3) {
        var retval,
            i,
            keycol1,
            keycol2,
            keycol3,
            primaryData,
            keyCols,
            arrKeyCols;

        keyCols = dynamicmaint.getFormConfig(elementid).keycolumns;
        if (keyCols === undefined) {
            keyCols = dynamicmaint.getKeyColumns();
            elementid = "primary";
        }
        arrKeyCols = keyCols.split(";");
        keycol1 = arrKeyCols[0];
        keycol2 = arrKeyCols.length > 1 ? arrKeyCols[1] : "";
        keycol3 = arrKeyCols.length > 2 ? arrKeyCols[2] : "";

        retval = -1;
        primaryData = dynamicmaint.getFormData(elementid);
        for (i = 0; i < primaryData.length; i++) {
            if (primaryData[i][keycol1] === keyid1 && (primaryData[i][keycol2] === keyid2 || keycol2 === "") && (primaryData[i][keycol3] === keyid3 || keycol3 === "")) {
                retval = i;
                break;
            }
        }
        return retval;
    };

    /**
     * Return dataset row number by keyid1..3.
     *
     * @param {string} keyid1
     * @param {string=} keyid2
     * @param {string=} keyid3
     * @returns {number}
     */
    this.getRowNumber = function (keyid1, keyid2, keyid3) {
        var retval,
            i,
            keycol1,
            keycol2,
            keycol3,
            primaryData,
            keyCols,
            arrKeyCols;

        keyCols = dynamicmaint.getFormConfig("keycolumns");
        arrKeyCols = keyCols.split(";");
        keycol1 = arrKeyCols[0];
        keycol2 = arrKeyCols.length > 1 ? arrKeyCols[1] : "";
        keycol3 = arrKeyCols.length > 2 ? arrKeyCols[2] : "";

        retval = -1;
        primaryData = dynamicmaint.getFormData("primary");
        for (i = 0; i < primaryData.length; i++) {
            if (primaryData[i][keycol1] === keyid1 && (primaryData[i][keycol2] === keyid2 || keycol2 === "") && (primaryData[i][keycol3] === keyid3 || keycol3 === "")) {
                retval = i;
                break;
            }
        }
        return retval;
    };
}

//this is for backwards compability
var dm = new DMAPI();

var sapphire = sapphire || new Sapphire();
sapphire.component = sapphire.component || {};
sapphire.component.dym = dm;
