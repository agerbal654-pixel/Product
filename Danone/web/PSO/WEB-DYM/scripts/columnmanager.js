/*
 * Copyright (c) 2013 Software Point Oy.  All rights reserved.
 *
 * Project: DYNAMICMAINT
 *
 * This software is the proprietary information of Software Point Oy.
 * Use is subject to license terms.
 */

/*global sapphire, $, dynamicmaint, dd_inputKeyUp, dd_inputKeyPress, dd_toggleDropDown, dd_dropdownvalues, refdisplayvalues, showSuggestion */

/**
 * Helper function that paints various input fields to grid elements (grid, datasetgrid, multimaint).
 *
 * $Author: amaire $
 * $Revision: 1.2 $
 * $Date: 2022/03/07 10:03:21 $
 */
function ColumnManager() {

    "use strict";

    /**
     * Type definition for JSON parsed objects
     *
     * @typedef {object}
     * @property {string} sdcid
     * @property {Array} columns
     * @property {string} columnid
     * @property {string} translate
     * @property {number} inputsize
     * @property {number} columnwidth
     * @property {string} mandatory
     * @property {string} dateonly
     * @property {string} pkflag
     * @property {string} pseudo
     * @property {string} lookuppage
     * @property {string} translate
     * @property {string} link
     * @property {string} linktarget
     * @property {string} lookupsdcid
     * @property {string} iseditable
     * @property {string} displayvalue
     * @property {string|undefined} defaultvalue
     * @property {object} events
     * @property {string|undefined} javascript
     * @property {string} calcexcludeflag
     * @property {string} calcexcludeflag__
     * @property {string} func
     * @property {string} maptocolumn
     * @property {object} notifycolumns
     * @property {string} checkbox_y
     * @property {string} checkbox_n
     * @property {string} dynamiclookup
     */

    var self,
        datasource,
        rownum,
        idPrefix,
        inputColumnTemplate,
        readonlyColumnTemplate,
        dateLookupColumnTemplate,
        lookupColumnTemplate,
        dataentryColumnTemplate,
        templatesCreated,
        richTextFields;

    self = this;
    datasource = "";
    rownum = 0;
    idPrefix = "";
    templatesCreated = false;
    richTextFields = [];

    var endsWith = function (str, suffix) {
        return str.indexOf(suffix, str.length - suffix.length) !== -1;
    };

    /**
     * Initializes column manager.
     *
     * @param {number} rownumIn - row number
     * @param {string} datasourceIn - data source (is used as prefix if prefix is not given)
     * @param {string=} idPrefixIn - id prefix of the field
     */
    this.init = function (rownumIn, datasourceIn, idPrefixIn) {
        rownum = rownumIn;
        datasource = datasourceIn;
        if (idPrefixIn !== undefined) {
            idPrefix = idPrefixIn;
        }
        else {
            if (datasource === "primary") {
                idPrefix = "mm";
            }
            else {
                idPrefix = datasource;
            }
        }
    };

    function repositionDropDown(fieldObj) {
        var dropdowndiv;
        var multiMaintScrollOffsetLeft;
        var multiMaintScrollOffsetTop;;

        dropdowndiv = document.getElementById("dd_div");
        if (dropdowndiv && dropdowndiv.style.display === "block") {

            multiMaintScrollOffsetLeft = 0;
            multiMaintScrollOffsetTop = 0;

            dropdowndiv.parentNode.removeChild(dropdowndiv);
            document.getElementById("maint_div").style.position = "relative";
            document.getElementById("maint_div").appendChild(dropdowndiv);

            if (dynamicmaint.isMultiEdit()) {
                multiMaintScrollOffsetLeft = $(fieldObj).parentsUntil($(".scrollgrid_Table")).last().parentsUntil($("div")).parent().scrollLeft();
                multiMaintScrollOffsetTop = $(fieldObj).parentsUntil($(".scrollgrid_Table")).last().parentsUntil($("div")).parent().scrollTop();
            }

            dd_offsetAjust.offset = document.getElementById("maint_div");
            dropdowndiv.style.left = (dd_getOffsetLeft(fieldObj, dropdowndiv)  - multiMaintScrollOffsetLeft  + 2) + "px";
            dropdowndiv.style.top = (dd_getOffsetTop(fieldObj, dropdowndiv) - multiMaintScrollOffsetTop + fieldObj.offsetHeight + 1) + "px";
            dd_offsetAjust.offset = null;
        }
    }

    /**
     *
     * @param columnid
     * @param lookupPage
     * @param lookupColCollection
     * @param lookupSdc
     * @param currIdPrefix
     * @param currDatasource
     * @param currRow
     * @param object
     * @returns {function}
     */
    function createLookupLink(columnid, lookupPage, lookupColCollection, lookupSdc, currIdPrefix, currDatasource, currRow, object) {
        var lookupFunc,
            formfields,
            lookupfields,
            lookupColumn,
            i,
            lColumnid,
            mode,
            maptocolumn,
            olupd,
            origRestrictiveWhere,
            primaryData,
            parentData,
            origLookupPage,
            relcols,
            relvals,
            relcolCnt,
            relval;

        if ((lookupPage !== undefined && lookupPage !== "") && (lookupColCollection === undefined || lookupColCollection === null || lookupColCollection.length == 0)) {
            //if no lookup collection is defined, use the old way
            lookupPage = dynamicmaint.replaceVar(lookupPage, dynamicmaint.getFormData('primary')[dynamicmaint.getActiveRow()]);
            lookupFunc = function () {
                sapphire.lookup.sdi.openPage(currIdPrefix + currRow + "_" + columnid, '', lookupPage);
                return false;
            }
        }
        else if (lookupColCollection === undefined || lookupColCollection.length === 0) { //if no page and collection is defined, build lookup page on the fly just using SDC id

            olupd = window["oLUPD_" + currIdPrefix + "_" + columnid];
            if (olupd && olupd.columns.length > 0) {
                olupd.layout = {
                    "objectname": "WEB-OPAL/layouts/popup/popuplayout.jsp",
                    "applicationtitle": "LabVantage",
                    "stylesheet": "WEB-OPAL/stylesheets/opal.css"
                };
                olupd.columns[0].link = {"href": "javascript:parent.accept('[keycolid1]');"};
                lookupFunc = function () {
                    sapphire.lookup.sdi.open(currIdPrefix + currRow + "_" + columnid, lookupSdc, '', 'N', '', '', '', '', currIdPrefix, String(currRow),
                        columnid, 'rc?command=file&file=WEB-OPAL/pagetypes/list/maintenance_list.jsp', 'keycolid1', false, olupd);
                }
            } else {
                lookupFunc = function() {
                    sapphire.alert(sapphire.translate("No lookup page defined."));
                }
            }
        }
        else { //but if there is the collection, then build the link using it

            relcols = "";
            relvals = "";
            relcolCnt = 0;
            formfields = "";
            lookupfields = "";
            primaryData = dynamicmaint.getFormData(currDatasource);
            for (i = 0; i < lookupColCollection.length; i++) {
                lookupColumn = lookupColCollection[i];
                lColumnid = lookupColumn.columnid;
                mode = lookupColumn.mode;
                maptocolumn = lookupColumn.maptocolumn || lookupColumn.mapfieldid; //first value from dym config, latter if olupd is used
                if (maptocolumn === undefined) {
                    maptocolumn = "";
                }

                if (maptocolumn.length > 0) {
                    relcols = relcols + ";" + maptocolumn;
                    relval = dynamicmaint.getFormValue(maptocolumn, currDatasource, currRow);
                    if (relvals === undefined) {
                        relvals = "";
                    }
                    relvals = relvals + ";" + relval;
                    relcolCnt = relcolCnt + 1;
                }


                if (mode !== "Hidden Only") {
                    if (formfields !== "") {
                        formfields += ";";
                        lookupfields += ";";
                    }
                    if (maptocolumn !== "") {
                        formfields += (currIdPrefix + currRow + "_" + maptocolumn);
                    }
                    lookupfields += lColumnid;
                }
            }
            if (relcols.length > 1) {
                object.dataset.relcols = relcols.substring(1);
            }
            if (relvals.length > 1) {
                object.dataset.relvals = relvals.substring(1);
            }
            
            lookupPage = dynamicmaint.replaceVar(lookupPage, dynamicmaint.getFormData('primary')[dynamicmaint.getActiveRow()]);
            lookupFunc = function () {

                //update olupd for possible variable substitution
                olupd = window["oLUPD_" + currIdPrefix + "_" + columnid];
                if (olupd === undefined) {
                    olupd = {};
                }
                origRestrictiveWhere = olupd.restrictivewhere;
                origLookupPage = lookupPage;

                if (origRestrictiveWhere !== undefined && origRestrictiveWhere !== "" && origRestrictiveWhere.indexOf("[") !== -1) {
                    primaryData = dynamicmaint.getFormData(currDatasource);
                    parentData = dynamicmaint.getFormData("parent");

                    if (parentData !== undefined && parentData.length > 0) {
                        olupd.restrictivewhere = dynamicmaint.replaceVar(origRestrictiveWhere, primaryData[currRow], parentData[0]);
                        lookupPage = dynamicmaint.replaceVar(lookupPage, primaryData[currRow], parentData[0]);
                    }
                    else {
                        olupd.restrictivewhere = dynamicmaint.replaceVar(origRestrictiveWhere, primaryData[currRow]);
                        lookupPage = dynamicmaint.replaceVar(lookupPage, primaryData[currRow]);
                    }
                }

                sapphire.lookup.sdi.open(formfields, lookupSdc, '', 'N', '', '', '', '',
                    currIdPrefix, String(currRow), columnid, lookupPage, lookupfields, false, olupd);

                //update olupd back
                olupd.restrictivewhere = origRestrictiveWhere;
                lookupPage = origLookupPage;

                return false;
            }
        }
        return lookupFunc;
    }

    /**
     * Attach user-configured events to data input field.
     *
     * @param {Object} obj - the field
     * @param {string} ev - event type (onclick, onchange, etc.)
     * @param {string} eventStr - JavaScript to be evaluated
     */
    function attachSingleEvent(obj, ev, eventStr) {
        var func;

        func = function () {
            try {
                if (sapphire.util.dom.getAttribute(obj, "islocked") === "Y") {
                    return;
                }
                /*jslint evil:true */
                eval(eventStr);
            } catch (err) {
                sapphire.alert("Error executing: " + eventStr);
            }
        };
        if (func !== null) {
            sapphire.events.attachEvent(obj, ev, func);
        }
    }

    /**
     * Attach user-configured events to data input field.
     *
     * @param {Object} obj - the field
     * @param {Object} events - events collection
     */
    function attachEvents(obj, events) {
        var ev,
            eventType,
            eventStr;

        if (events === null) {
            return;
        }
        for (ev in events) {
            if (events.hasOwnProperty(ev)) {
                eventType = events[ev].eventtype;
                eventStr = events[ev].javascript;
                if (eventType !== undefined && eventStr !== undefined) {
                    eventType = eventType.toLowerCase();
                    attachSingleEvent(obj, eventType, eventStr);
                }
            }
        }
    }

    function attachRefreshDropdownEvent(obj, columnid, dropdownSql, datasource, datarow) {
        var selectedValue,
            columnObj;

        sapphire.events.attachEvent(obj, "onchange", function () {
            columnObj = document.getElementById(columnid);
            if (columnObj) {
                selectedValue = columnObj.value;
                setTimeout(function () {
                    dynamicmaint.refreshDropdownList(columnid, dropdownSql, datasource, datarow, selectedValue);
                }, 0);
            }
        });
    }

    function attachNotifyEvents(obj, notifyColumns) {
        var i,
            columnid,
            func,
            expression;

        for (i = 0; i < notifyColumns.length; i++) {
            columnid = idPrefix + rownum + "_" + notifyColumns[i].columnid;
            func = notifyColumns[i].func;
            expression = notifyColumns[i].expression;
            if (func === "refreshdropdown") {
                attachRefreshDropdownEvent(obj, columnid, expression, datasource, rownum);
                //} else if (func === "hiderule") {
                //    attachHideColumnEvent(obj, columnid, expression, datasource, rownum);
                //} else if (func === "readonlyrule") {
                //    attachReadOnlyColumnEvent(obj, columnid, expression, datasource, rownum)
            }
        }
    }

    /**
     * Creates hidden element.
     *
     * @param {string} fieldid - column id
     * @param {string} value - current value
     * @param {object} events - events collection
     * @param {boolean=} skipOnchangeEvent - if true, do not add on change event
     * @returns {HTMLElement}
     */
    this.hiddenColumnObj = function (fieldid, value, events, skipOnchangeEvent) {
        var currRow,
            currDatasource,
            obj;

        currRow = rownum;
        currDatasource = datasource;

        obj = document.createElement("input");
        obj.type = "hidden";
        obj.id = idPrefix + rownum + "_" + fieldid;
        obj.value = value;
        obj.onchange = function () {
        }; //need this to make LV's filldown etc. work.



        if (!skipOnchangeEvent) {
            sapphire.events.attachEvent(obj, "onchange", function () {
                dynamicmaint.onChange(obj, currRow, currDatasource);
            });
        }

        attachEvents(obj, events);

        return obj;
    };

    this.initReadonlyColumnObj = function () {
        var obj;

        readonlyColumnTemplate = document.createDocumentFragment();

        obj = document.createElement("span");
        obj.overflow = "hidden";
        obj.style.display = "inline-block";
        obj.style.whiteSpace = "nowrap";
        obj.style.marginLeft = "2px";
        obj.tabIndex = 0;

        readonlyColumnTemplate.appendChild(obj);
    };

    /**
     * Creates read only column object.
     *
     * @param {string} fieldid - column id
     * @param {string|undefined} value - current value
     * @param {number|undefined} columnWidth - column width
     * @param {string|undefined} url - link url
     * @param {string|undefined} linktarget - link target
     * @param {string} datasource - data source
     * @param {string} datarowId - data row id
     * @param {object} events - events
     * @returns {Node}
     */
    this.readonlyColumnObj = function (fieldid, value, columnWidth, url, linktarget, datasource, datarowId, events) {
        var obj;

        obj = readonlyColumnTemplate.cloneNode(true).firstChild;
        obj.id = idPrefix + rownum + "_" + fieldid;
        obj.innerHTML = value;
        obj.style.fontWeight = "normal";
        if (url !== undefined && url !== "") {
            obj.style.color = "blue";
            obj.style.textDecoration = "underline";
            obj.style.cursor = "pointer";
            sapphire.events.attachEvent(obj, "onclick", function () {
                dynamicmaint.openFormLink(event, url, linktarget, datasource, datarowId);
            });
            sapphire.events.attachEvent(obj, "onmouseover", function () {
                obj.style.color = "red";
            });
            sapphire.events.attachEvent(obj, "onmouseout", function () {
                obj.style.color = "blue";
            });
        }

        attachEvents(obj, events);

        return obj;
    };

    /**
     * Initializes input object.
     */
    this.initInputColumnObj = function () {
        var obj;

        inputColumnTemplate = document.createDocumentFragment();

        obj = document.createElement("input");
        obj.type = "text";
        if (dynamicmaint.getLayoutStyle() === "lv71") {
            obj.className = "input_field";
        }

        inputColumnTemplate.appendChild(obj);
    };

    /**
     * Creates input object.
     *
     * @param {string} fieldid
     * @param {string} value
     * @param {number|undefined} inputsize
     * @param {boolean} isReadonly
     * @param {boolean} isMandatory
     * @param {number} tabIndex
     * @param {number} maxlength
     * @param {object} events
     * @returns {Node}
     */
    this.inputColumnObj = function (fieldid, value, inputsize, isReadonly, isMandatory, tabIndex, maxlength, events) {
        var currRow,
            currDataSource,
            obj;

        currRow = rownum;
        currDataSource = datasource;

        obj = inputColumnTemplate.cloneNode(true).firstChild;

        obj.id = idPrefix + rownum + "_" + fieldid;
        obj.tabIndex = tabIndex;
        obj.value = value;
        if (inputsize !== undefined && inputsize !== "" && inputsize !== "0") {
            obj.size = inputsize;
        }
        if (maxlength !== null) {
            obj.maxLength = maxlength;
        }

        if (isReadonly) {
            obj.readOnly = true;
            obj.className = "lockedfield";
        }
        else if (isMandatory) {
            obj.className = "mandatoryfield";
        }

        obj.onchange = function () {
        }; //need this to make LV's filldown etc. work.


        sapphire.events.attachEvent(obj, "onkeydown", function () {
            dynamicmaint.keyDown(event);
        });
        sapphire.events.attachEvent(obj, "onchange", function () {
            dynamicmaint.onChange(obj, currRow, currDataSource);
        });
        //sapphire.events.attachEvent(obj, "ondblclick", function () {
        //    if (!obj.readOnly) {
        //        dynamicmaint.openPopupNotes(obj);
        //    }
        //});

        attachEvents(obj, events);

        return obj;
    };

    this.initRichText = function() {

        var i;
        if (richTextFields.length > 0) {

            for(i = 0; i < richTextFields.length; i = i + 1) {
                eval("__" + richTextFields[i] + "_init();");
            }
        }
    };


    /**
     * Creates input object.
     *
     * @param {string} fieldid
     * @param {string} value
     * @param {number|undefined} inputsize
     * @param {boolean} isReadonly
     * @param {boolean} isMandatory
     * @param {number} tabIndex
     * @param {number} maxlength
     * @param {object} events
     * @returns {Node}
     */
    this.richTextColumnObj = function  (columnid, value, inputsize, height, tabIndex, isReadonly, isMandatory, maxlength, events) {
        var currRow,
            currDataSource,
            obj,
        div;

        if (height === undefined) {
            height = 3;
        }
        if (inputsize === undefined) {
            inputsize = 80;
        }


        obj = document.createElement("textarea");
        obj.id = idPrefix + rownum + "_" + columnid;
        obj.name = idPrefix + rownum + "_" + columnid;
        obj.cols = inputsize;
        obj.rows = height;
        obj.tabIndex = tabIndex;
        if (maxlength !== null) {
            obj.maxLength = maxlength;
        }
        obj.style.resize = "none";
        obj.className = "htmleditor_textarea";
        if (isReadonly) {
            obj.readOnly = true;
        }
        else if (isMandatory) {
            obj.className = "htmleditor_textarea";
        }

        $(obj).on("change",function () {
            dynamicmaint.onChange(obj, currRow, currDataSource);
        });


        attachEvents(obj, events);

        richTextFields.push(obj.id);

        return obj;

    };

    /**
     * Creates input object.
     *
     * @param {string} fieldid
     * @param {string} value
     * @param {number|undefined} inputsize
     * @param {boolean} isReadonly
     * @param {boolean} isMandatory
     * @param {number} tabIndex
     * @param {number} maxlength
     * @param {object} events
     * @returns {Node}
     */
    this.passwordColumnObj = function (fieldid, value, inputsize, isReadonly, isMandatory, tabIndex, maxlength, events) {
        var currRow,
            currDataSource,
            obj;

        currRow = rownum;
        currDataSource = datasource;

        obj = document.createElement("input");
        obj.type = "password";
        if (dynamicmaint.getLayoutStyle() === "lv71") {
            obj.className = "input_field";
        }

        obj.id = idPrefix + rownum + "_" + fieldid;
        obj.tabIndex = tabIndex;
        obj.value = value;
        if (inputsize !== undefined && inputsize !== "") {
            obj.size = inputsize;
        }
        if (maxlength !== null) {
            obj.maxLength = maxlength;
        }

        if (isReadonly) {
            obj.readOnly = true;
            obj.className = "lockedfield";
        }
        else if (isMandatory) {
            obj.className = "mandatoryfield";
        }

        obj.onchange = function () {
        }; //need this to make LV's filldown etc. work.



        sapphire.events.attachEvent(obj, "onkeydown", function () {
            dynamicmaint.keyDown(event);
        });
        sapphire.events.attachEvent(obj, "onchange", function () {
            dynamicmaint.onChange(obj, currRow, currDataSource);
        });

        attachEvents(obj, events);

        return obj;
    };

    this.textAreaObj = function (columnid, value, inputsize, height, tabIndex, isReadonly, isMandatory, maxlength, events) {
        var currRow,
            currDataSource,
            obj;

        if (height === undefined) {
            height = 3;
        }
        if (inputsize === undefined) {
            inputsize = 80;
        }

        obj = document.createElement("textarea");
        obj.id = idPrefix + rownum + "_" + columnid;
        obj.cols = inputsize;
        obj.rows = height;
        obj.tabIndex = tabIndex;
        if (maxlength !== null) {
            obj.maxLength = maxlength;
        }
        obj.style.resize = "none";
        if (isReadonly) {
            obj.readOnly = true;
            obj.className = "lockedfield";
        }
        else if (isMandatory) {
            obj.className = "mandatoryfield";
        }


        sapphire.events.attachEvent(obj, "onkeydown", function () {
            dynamicmaint.keyDown(event);
        });
        sapphire.events.attachEvent(obj, "onchange", function () {
            dynamicmaint.onChange(obj, currRow, currDataSource);
        });
        attachEvents(obj, events);

        return obj;
    };

    /**
     * Initializes dataentry object.
     */
    this.initDataentryColumnObj = function () {
        var table,
            row,
            col1,
            obj;

        dataentryColumnTemplate = document.createDocumentFragment();

        table = document.createElement("table");
        table.cellPadding = 0;
        table.cellSpacing = 0;
        row = table.insertRow(0);
        col1 = row.insertCell(0);
        row.insertCell(1);

        obj = document.createElement("input");
        obj.type = "text";
        if (dynamicmaint.getLayoutStyle() === "lv71") {
            obj.className = "input_field";
        }

        col1.appendChild(obj);

        dataentryColumnTemplate.appendChild(table);
    };

    /**
     * Creates dataentry object (input box + possible dropdown or date lookup icon wrapped in HTML table).
     *
     * @param {object} dataRow - sdidataitem row
     * @param {string|undefined} value - current value
     * @param {number} inputsize - input size
     * @param {boolean} isReadonly - is read only?
     * @param {string} elementid - element id
     * @param {number} tabIndex - tab index
     * @param {string} datasetstatus - is the dataset cancelled?
     * @param {boolean} isLocked - true if page is in readonly mode
     * @param {DYM.DataSetGrid} jsFunc - the data entry function object
     * @param {string} popupTrigger - popup trigger (double-click, ctrl+double-click, nothing)
     * @returns {HTMLElement}
     */
    this.dataentryColumnObj = function (dataRow, value, inputsize, isReadonly, elementid, tabIndex, datasetstatus, isLocked, jsFunc, popupTrigger) {

        var currentRow,
            currentDatasource,
            currentIdPrefix,
            isReleased,
            datatypes,
            editStyleFlag,
            valuestatus,
            mandatoryflag,
            reftypeid,
            displayformat,
            defaultvalue,
            calcexcludeflag,
            dataitemid,
            cssClass,
            table,
            row,
            col1,
            col2,
            obj,
            dateonly,
            btn,
            btnImg,
            imageTitle,
            link,
            img,
            displayWidthPx,
            onClickFunc,
            i,
            origArray,
            ddDiv;

        currentRow = rownum;
        currentDatasource = datasource;
        currentIdPrefix = idPrefix;

        if (dataRow.releasedflag__ !== undefined && dataRow.releasedflag__ !== null) {
            isReleased = (dataRow.releasedflag__ === "Y");
        } else {
            isReleased = (dataRow.releasedflag === "Y");
        }
        datatypes = dataRow.datatypes || "";
        editStyleFlag = dataRow.editstyleflag || "D";
        valuestatus = dataRow.valuestatus || "";
        reftypeid = dataRow.entryreftypeid || "";
        displayformat = dataRow.displayformat || "";
        calcexcludeflag = dataRow.calcexcludeflag__;
        if (calcexcludeflag === undefined) {
            calcexcludeflag = dataRow.calcexcludeflag;
        }
        if (calcexcludeflag === undefined) {
            calcexcludeflag = "";
        }
        mandatoryflag = dataRow.mandatoryflag__;
        if (mandatoryflag === undefined) {
            mandatoryflag = dataRow.mandatoryflag;
        }
        if (mandatoryflag === undefined) {
            mandatoryflag = "Y";
        }
        defaultvalue = dataRow.defaultvalue;
        displayWidthPx = dataRow.displaywidth;
        if (displayWidthPx === undefined || displayWidthPx === 0 || displayWidthPx === "0") {
            displayWidthPx = "";
        }

        if (valuestatus !== "") {
            cssClass = "dataentrycell_error";
        } else if (calcexcludeflag === "Y") {
            cssClass = "dataentrycell_outlier";
        } else if (datatypes === "NC" || datatypes === "TC" || datatypes === "DC" || datatypes === "OC") {
            cssClass = "dataentrycell_calc";
        } else if (mandatoryflag === "Y") {
            cssClass = "dataentrycell_mandatory";
        } else {
            cssClass = "dataentrycell";
        }
        // bgcolor should be rgb(240, 128, 128) if rejected

        dataitemid = dataRow.sdcid + ";" + dataRow.keyid1 + ";" + dataRow.keyid2 + ";" + dataRow.keyid3 + ";" +
        dataRow.paramlistid + ";" + dataRow.paramlistversionid + ";" + dataRow.variantid + ";" + dataRow.dataset + ";" +
        dataRow.paramid + ";" + dataRow.paramtype + ";" + dataRow.replicateid;

        table = dataentryColumnTemplate.cloneNode(true).firstChild;
        row = table.firstChild.firstChild;
        col1 = row.firstChild;
        col2 = col1.nextSibling;

        obj = col1.firstChild;

        obj.id = currentIdPrefix + currentRow + "_displayvalue";
        obj.className = cssClass;
        obj.title = sapphire.translate(valuestatus);
        obj.size = inputsize;
        if (isReleased) {
            obj.style.fontStyle = "italic";
            obj.style.paddingRight = "2px";
            obj.style.setProperty("font-family", "Arial, sans-serif", "important");
        }
        if (datasetstatus === "Cancelled") {
            obj.style.textDecoration = "line-through";
        }
        if (value === undefined || value === null) {
            value = "";
        }
        if (value === "" && valuestatus === "" && !isReleased && defaultvalue !== undefined && defaultvalue !== "") {
            value = defaultvalue;
            obj.style.color = "grey";
        }
        obj.style.borderStyle = "solid";
        obj.style.borderColor = "lightgray";
        obj.style.borderWidth = "1px";
        obj.style.padding = "1px";
        obj.maxlength = 255;
        if (valuestatus === "" && (datatypes === "N" || datatypes === "NC")) {
            obj.style.textAlign = "right";
        }
        sapphire.util.dom.setAttribute(obj, "dataitemid", dataitemid);
        obj.value = value;
        if (displayWidthPx !== "") {
            obj.style.width = displayWidthPx + "px";
        }

        obj.onchange = function () {
        }; //need this to make LV's filldown etc. work.

        if (isReadonly || isReleased || datatypes === "NC" || datatypes === "V" || datatypes === "S" || datatypes === "TC" || datatypes === "DC" || datatypes === "OC") {
            obj.readOnly = true;
        }
        if (isReadonly || isReleased || datatypes === "NC" || datatypes === "TC" || datatypes === "DC" || datatypes === "OC") {
            sapphire.util.dom.setAttribute(obj, "released", "Y");
        } else {
            sapphire.util.dom.setAttribute(obj, "released", "N");
        }
        if (datatypes !== "V") {
            sapphire.util.dom.setAttribute(obj, "edit", "lookup");
        }
        if (isLocked) {
            sapphire.util.dom.setAttribute(obj, "locked", "Y");
        }

        sapphire.events.attachEvent(obj, "onchange", function () {
            dynamicmaint.onChange(obj, currentRow, currentDatasource);
            jsFunc.liveSpecLimitCheck(currentDatasource + currentRow);
            //dynamicdatasetgrid.updateCalculatedParam();
            obj.style.color = "black";
            if (datatypes === "V") {
                for (i = 0; i < dd_dropdownvalues[reftypeid].length; i++) {
                    if (obj.value === dd_dropdownvalues[reftypeid][i]) {
                        obj.value = refdisplayvalues[reftypeid][i];
                    }
                }
            }
        });

        if (datatypes === "D" || datatypes === "O") {
            dateonly = (datatypes === "O" ? "Y" : "N");
            if (displayformat === undefined) {
                displayformat = "";
            }
            sapphire.events.attachEvent(obj, "onchange", function () {
                dynamicmaint.datetimeEntered(obj, dateonly, displayformat, currentDatasource, currentRow, "displayvalue");
            });
        }

        if (popupTrigger === "ctrl+double-click") {
            sapphire.events.attachEvent(obj, "ondblclick", function () {
                if (event.ctrlKey) {
                    if (sapphire.browser.ie || sapphire.browser.edge) {
                        window.setTimeout(function () {
                            // check if processingDiv is active (means that loading of the popup frame failed)
                            if (top.modernLayout.loader._to != null || top.$("#ws_loading").is(":visible")) {
                                top.hideProcessingDiv();
                                for (var i = 0; i < top.frames.length; i++) {
                                    if (top.frames[i].location.href.indexOf("CRL_DataEntryOnePLstA") != -1) {
                                        top.frames[i].location.reload();
                                    }
                                }
                            }
                        }, 7500);
                    }
                    jsFunc.popupDataentry(obj);
                }
            });
        } else if (popupTrigger !== "nothing") {
            sapphire.events.attachEvent(obj, "ondblclick", function () {
                if (sapphire.browser.ie || sapphire.browser.edge) {
                    window.setTimeout(function () {
                        // check if processingDiv is active (means that loading of the popup frame failed)
                        if (top.modernLayout.loader._to != null || top.$("#ws_loading").is(":visible")) {
                            top.hideProcessingDiv();
                            for (var i = 0; i < top.frames.length; i++) {
                                if (top.frames[i].location.href.indexOf("CRL_DataEntryOnePLstA") != -1) {
                                    top.frames[i].location.reload();
                                }
                            }
                        }
                    }, 7500);
                }
                jsFunc.popupDataentry(obj);
            });
        }

        sapphire.events.attachEvent(obj, "onfocus", function () {
            jsFunc.setSelectedDataItem(dataitemid);
        });

        col1.appendChild(obj);

        if ((datatypes === "R" || datatypes === "V" || (datatypes === "S" && editStyleFlag === "D")) && !isReadonly) {
            if (reftypeid !== "") {
                sapphire.util.dom.setAttribute(obj, "dropdownid", reftypeid);
            } else {
                sapphire.util.dom.setAttribute(obj, "dropdownid", dataRow.paramlistid + ";" + dataRow.paramlistversionid + ";" + dataRow.variantid + ";" + dataRow.paramid + ";" + dataRow.paramtype);
            }
            sapphire.events.attachEvent(obj, "onkeyup", function () {
                if (sapphire.util.dom.getAttribute(obj, "released") !== "Y") {
                    dd_inputKeyUp(obj);
                    repositionDropDown(obj);
                }
            });
            sapphire.events.attachEvent(obj, "onkeypress", function () {
                //dd_inputKeyPress(obj);
                if (sapphire.util.dom.getAttribute(obj, "released") !== "Y") {
                    ddDiv = document.getElementById("dd_div");
                    origArray = dd_dropdownvalues[reftypeid];
                    if (datatypes === "V") {
                        dd_dropdownvalues[reftypeid] = refdisplayvalues[reftypeid];
                    }
                    if (event.keyCode == 32 && event.ctrlKey) {
                        dd_showDropDown(obj.id, ddDiv);
                    }
                    else if (obj.readOnly) {
                        obj.value = String.fromCharCode(event.keyCode);
                        dd_showDropDown(obj.id, ddDiv);
                    }
                    if (datatypes === "V") {
                        dd_dropdownvalues[reftypeid] = origArray;
                    }
                    repositionDropDown(obj);
                    ddDiv.focus();
                }
            });
        }

        sapphire.events.attachEvent(obj, "onkeydown", function () {
            var key;
            dynamicmaint.ignoreBackspace(event);
            if (window.event) {
                key = window.event.keyCode;
            } else {
                key = event.which;
            }
            if (key > 47 && !obj.readOnly) {
                dynamicmaint.setDataChanged(true);
            }
        });

        if (datatypes === "R" || datatypes === "V" || (datatypes === "S" && editStyleFlag === "D")) {
            btn = document.createElement("button");
            if (!sapphire.browser.ie) {
                btn.type = "button";
            }
            btn.tabIndex = -1;
            btn.id = currentIdPrefix + rownum + "_displayvalue_img";
            btn.className = "downbutton";
            if (isReadonly || isReleased) {
                btn.disabled = true;
            }

            sapphire.events.attachEvent(btn, "onclick", function () {
                if (sapphire.util.dom.getAttribute(obj, "released") !== "Y") {
                    origArray = dd_dropdownvalues[reftypeid];
                    if (datatypes === "V") {
                        dd_dropdownvalues[reftypeid] = refdisplayvalues[reftypeid];
                    }
                    dd_toggleDropDown(currentIdPrefix + currentRow + "_displayvalue");
                    repositionDropDown(obj);
                    if (datatypes === "V") {
                        dd_dropdownvalues[reftypeid] = origArray;
                    }
                    return false;
                }
            });

            btnImg = document.createElement("img");
            btnImg.src = "WEB-CORE/elements/images/down.gif";
            btn.appendChild(btnImg);

            col2.appendChild(btn);

            if (reftypeid !== "") {
                dynamicmaint.loadDropdownValues(reftypeid, "", "Y");
            } else {
                dynamicmaint.loadSdcDropdownValues(dataRow.paramlistid, dataRow.paramlistversionid, dataRow.variantid, dataRow.paramid, dataRow.paramtype);
            }
        }

        if (datatypes === "S" && editStyleFlag === "L") {

            link = document.createElement("a");
            link.style.cursor = "hand";
            link.tabIndex = 0;

            img = document.createElement("img");
            if (dynamicmaint.getLayoutStyle() === "lv71") {
                img.src = "WEB-CORE/imageref/flat/32/flat_black_external_lookup1.svg";
                img.className = "lookup_img";
            } else {
                img.src = "WEB-CORE/elements/images/lookup.gif";
            }
            img.border = 0;
            link.appendChild(img);

            if (!isReadonly && !isReleased) {

                onClickFunc = createLookupLink("displayvalue", dataRow.weblookupurl, undefined, dataRow.entrysdcid, idPrefix, currentDatasource, currentRow);

                sapphire.events.attachEvent(link, "onclick", onClickFunc);
                img.id = idPrefix + currentRow + "_displayvalue_lookup";

            }

            col1.appendChild(obj);
            col2.appendChild(link);
        }

        if (datatypes === "D" || datatypes === "O") {
            imageTitle = sapphire.translate("Lookup date");
            link = document.createElement("a");
            link.id = currentIdPrefix + currentRow + "_displayvalue_img";
            link.href = "#";
            link.title = imageTitle;
            link.tabIndex = 0;
            if (!isReadonly && !isReleased) {
                sapphire.events.attachEvent(link, "onclick", function () {
                    sapphire.lookup.date.open(currentIdPrefix + currentRow + '_displayvalue', '', currentIdPrefix, currentRow, "displayvalue", '');
                    return false;
                });
            }
            img = document.createElement("img");
            img.id = currentIdPrefix + rownum + "_displayvalue_lookup";
            img.title = imageTitle;
            img.border = 0;
            img.src = "WEB-CORE/elements/images/lookup_date.gif";
            link.appendChild(img);

            col2.appendChild(link);
        }

        return table;
    };

    /**
     * Creates a lookup object (input box + lookup icon wrapped in HTML table).
     */
    this.initLookupColumn = function () {
        var table,
            row,
            col1,
            col2,
            obj,
            linkSpan,
            link,
            linkImg;

        lookupColumnTemplate = document.createDocumentFragment();

        table = document.createElement("table");
        table.cellPadding = 0;
        table.cellSpacing = 0;
        row = table.insertRow(0);
        col1 = row.insertCell(0);
        col2 = row.insertCell(1);

        obj = document.createElement("input");
        obj.type = "text";
        obj.readOnly = true;
        sapphire.util.dom.setAttribute(obj, "edit", "lookup"); //this is required so that fill down works
        if (dynamicmaint.getLayoutStyle() === "lv71") {
            obj.className = "input_field";
        }

        linkSpan = document.createElement("span");
        linkSpan.style.width = "22px";
        link = document.createElement("a");
        linkSpan.appendChild(link);
        link.style.cursor = "hand";
        link.tabIndex = 0;

        linkImg = document.createElement("img");
        if (dynamicmaint.getLayoutStyle() === "lv71") {
            linkImg.src = "WEB-CORE/imageref/flat/32/flat_black_external_lookup1.svg";
            linkImg.className = "lookup_img";
        } else {
            linkImg.src = "WEB-CORE/elements/images/lookup.gif";
        }
        linkImg.border = 0;
        link.appendChild(linkImg);

        col1.appendChild(obj);
        col2.appendChild(linkSpan);

        lookupColumnTemplate.appendChild(table);
    };

    /**
     * Creates a lookup object (input box + lookup icon wrapped in HTML table).
     *
     * @param {string} fieldid - column id
     * @param {string} value - current value
     * @param {number|undefined} inputsize - input size
     * @param {boolean} isReadOnly - is read-only?
     * @param {boolean} isMandatory - is mandatory?
     * @param {boolean} dynamicLookup - is dynamic?
     * @param {string} lookupPage - lookup page URL
     * @param {string} elementid - element id
     * @param {number} tabIndex - tab index
     * @param {boolean} skipOnchangeEvent - if true, do not add standard dynamicmaint.onChange event
     * @param {object=} events - events collection
     * @param {object=} lookupColCollection - lookup columns
     * @param {string=} lookupSdc
     * @param writablelookup defines whether the lookup object is writable (non fk-link)
     * @returns {ChildNode}
     */
    this.lookupColumnObj = function (fieldid, value, inputsize, isReadOnly, isMandatory, dynamicLookup, lookupPage, elementid, tabIndex, skipOnchangeEvent, events, lookupColCollection, lookupSdc, writablelookup) {
        var lookupProps,
            currRow,
            currDatasource,
            table,
            row,
            col1,
            col2,
            obj,
            link,
            onClickFunc,
            linkImg,
            currIdPrefix,
            parentRow;

        if (!templatesCreated) {
            createTemplates();
        }

        try {
            lookupProps = window["oLUPD_" + idPrefix + "_" + fieldid];
            if (lookupProps !== undefined) {
                lookupSdc = lookupProps.sdcid;
            }
        } catch (err) {
        }

        currRow = rownum;
        currDatasource = datasource;
        currIdPrefix = idPrefix;

        table = lookupColumnTemplate.cloneNode(true).firstChild;
        row = table.firstChild.firstChild;
        col1 = row.firstChild;
        col2 = col1.nextSibling;

        obj = col1.firstChild;
        obj.id = idPrefix + rownum + "_" + fieldid;
        obj.value = value;
        sapphire.util.dom.setAttribute(obj, "edit", "lookup"); //this is required so that fill down works
        sapphire.util.dom.setAttribute(obj, "islocked", (isReadOnly ? "Y" : "N"));
        obj.tabIndex = (isReadOnly ? -tabIndex : tabIndex);
        if (inputsize !== undefined && inputsize !== "") {
            obj.size = inputsize;
        }

        if (dynamicLookup) {
            obj.style.borderWidth = "1px";
            obj.style.borderStyle = "solid";
            obj.style.borderColor = "green";
            obj.style.padding = "1px";
        }

        obj.onchange = function () {
        }; //need this to make LV's filldown etc. work.

        if (writablelookup === true) {
            obj.readOnly = false;
        }


        if (!skipOnchangeEvent) {
            sapphire.events.attachEvent(obj, "onchange", function () {
                if (sapphire.util.dom.getAttribute(obj, "islocked") === "Y") {
                    return;
                }
                dynamicmaint.onChange(obj, currRow, currDatasource);
            });
        }
        sapphire.events.attachEvent(obj, "onkeydown", function () {
            if (sapphire.util.dom.getAttribute(obj, "islocked") === "Y") {
                return;
            }
            dynamicmaint.keyDown(event);
        });
        if (dynamicLookup) {
            sapphire.events.attachEvent(obj, "onkeypress", function () {
                //update olupd for possible variable substitution
                var origRestrictiveWhere,
                    primaryData,
                    parentData;

                if (sapphire.util.dom.getAttribute(obj, "islocked") === "Y") {
                    return;
                }

                if (lookupProps.restrictivewhere === undefined && lookupProps.extendedwhere !== undefined) {
                    lookupProps.restrictivewhere = lookupProps.extendedwhere;
                }
                origRestrictiveWhere = lookupProps.restrictivewhere;
                if (origRestrictiveWhere !== undefined && origRestrictiveWhere !== "" && origRestrictiveWhere.indexOf("[") !== -1) {
                    primaryData = dynamicmaint.getFormData(currDatasource);
                    parentData = dynamicmaint.getFormData("parent");

                    if (parentData !== undefined && parentData.length > 0) {
                        parentRow = dynamicmaint.findParentRow(currRow);
                        lookupProps.restrictivewhere = dynamicmaint.replaceVar(origRestrictiveWhere, primaryData[currRow], parentData[parentRow]);
                    }
                    else {
                        lookupProps.restrictivewhere = dynamicmaint.replaceVar(origRestrictiveWhere, primaryData[currRow]);
                    }
                }

                showSuggestion();

                //update olupd back
                lookupProps.restrictivewhere = origRestrictiveWhere;
            });
        }

        attachEvents(obj, events);

        link = col2.firstChild.firstChild;
        onClickFunc = createLookupLink(fieldid, lookupPage, lookupColCollection, lookupSdc, currIdPrefix, currDatasource, currRow, obj);

        sapphire.events.attachEvent(link, "onclick", onClickFunc);
        linkImg = link.firstChild;
        linkImg.id = idPrefix + currRow + "_" + fieldid + "_lookup";

        if (isReadOnly) {
            linkImg.style.display = "none";
            obj.className = "lockedfield";
            //obj.backgroundColor = "Gainsboro";
        }
        else {
            linkImg.style.display = "inline";
            if (isMandatory) {
                obj.className = "mandatoryfield";
            }
        }

        return table;
    };

    this.initDateLookupColumn = function () {
        var table,
            row,
            col1,
            col2,
            obj,
            linkSpan,
            link,
            linkImg;

        dateLookupColumnTemplate = document.createDocumentFragment();

        table = document.createElement("table");
        table.cellPadding = 0;
        table.cellSpacing = 0;
        row = table.insertRow(0);
        col1 = row.insertCell(0);
        col2 = row.insertCell(1);

        obj = document.createElement("input");
        obj.type = "text";
        if (dynamicmaint.getLayoutStyle() === "lv71") {
            obj.className = "input_field";
        }

        linkSpan = document.createElement("span");
        linkSpan.style.width = "22px";
        link = document.createElement("a");
        link.style.cursor = "hand";
        link.tabIndex = 0;
        link.href = "#";
        linkSpan.appendChild(link);

        linkImg = document.createElement("img");
        linkImg.border = 0;
        linkImg.src = "WEB-CORE/elements/images/lookup_date.gif";
        if (dynamicmaint.getLayoutStyle() === "lv71") {
            linkImg.src = "WEB-CORE/imageref/flat/32/flat_black_calendar2.svg";
            linkImg.className = "datelookup_img";
        } else {
            linkImg.src = "WEB-CORE/elements/images/lookup_date.gif";
        }
        link.appendChild(linkImg);

        col1.appendChild(obj);
        col2.appendChild(linkSpan);

        dateLookupColumnTemplate.appendChild(table);
    };

    /**
     * Creates date lookup object (input box + calendar icon wrapped in HTML table).
     *
     * @param {string} fieldid - column id
     * @param {string} value - current value
     * @param {number|undefined} inputsize - input size
     * @param {boolean} isReadonly - is read-only?
     * @param {boolean} isMandatory - is mandatory?
     * @param {number} tabIndex - tab index
     * @param {string} dateonly - date only (Y/N)?
     * @param {object} events - events collection
     * @returns {Node}
     */
    this.datelookupColumnObj = function (fieldid, value, inputsize, isReadonly, isMandatory, tabIndex, dateonly, events) {
        var imageTitle,
            currRow,
            currDatasource,
            currIdPrefix,
            table,
            row,
            col1,
            col2,
            obj,
            link,
            linkImg;

        imageTitle = sapphire.translate("Lookup date");
        currRow = rownum;
        currDatasource = datasource;
        currIdPrefix = idPrefix;

        table = dateLookupColumnTemplate.cloneNode(true).firstChild;
        row = table.firstChild.firstChild;
        col1 = row.firstChild;
        col2 = col1.nextSibling;

        obj = col1.firstChild;
        obj.id = idPrefix + rownum + "_" + fieldid;
        obj.tabIndex = (isReadonly ? -tabIndex : tabIndex);

        obj.value = value;
        if (inputsize !== undefined && inputsize !== "") {
            obj.size = inputsize;
        }
        obj.onchange = function () {
        }; //need this to make LV's filldown etc. work.



        obj.readOnly = isReadonly;

        sapphire.events.attachEvent(obj, "onkeydown", function () {
            dynamicmaint.keyDown(event);
        });
        sapphire.events.attachEvent(obj, "onchange", function () {
            dynamicmaint.onChange(obj, currRow, currDatasource);
            dynamicmaint.datetimeEntered(obj, dateonly, null, currDatasource, currRow, fieldid);
        });

        attachEvents(obj, events);

        link = col2.firstChild.firstChild;
        link.id = idPrefix + rownum + "_" + fieldid + "_img";
        link.title = imageTitle;
        sapphire.events.attachEvent(link, "onclick", function () {
            sapphire.lookup.date.open(currIdPrefix + currRow + "_" + fieldid, '', currIdPrefix, currRow, fieldid, '');
            return false;
        });
        linkImg = link.firstChild;
        linkImg.id = idPrefix + rownum + "_" + fieldid + "_lookup";
        linkImg.title = imageTitle;

        if (isReadonly) {
            linkImg.style.display = "none";
            obj.className = "lockedfield";
            //obj.backgroundColor = "Gainsboro";
        }
        else {
            linkImg.style.display = "inline";
            if (isMandatory) {
                obj.className = "mandatoryfield";
            }
        }

        return table;
    };

    /**
     * Creates dropdown combo object.
     *
     * @param {string} fieldid - column id
     * @param {string} value - current value
     * @param {number} inputsize - input size
     * @param {boolean} isMandatory - is mandatory?
     * @param {number} tabIndex - tab index
     * @param {string} reftypeid - reference type id
     * @param {string} dropdownsql - dropdown sql
     * @param {boolean} isEditable - is editable?
     * @param {number} maxlength - maximum length
     * @param {object} events - events collection
     * @returns {Node}
     */
    this.dropdownComboObj = function (fieldid, value, inputsize, isMandatory, tabIndex, reftypeid, dropdownsql, isEditable, maxlength, events, translate) {
        var currRow,
            currDatasource,
            currIdPrefix,
            currFieldId,
            table,
            row,
            col1,
            col2,
            obj,
            dropdownid,
            dataDependentValues,
            btn,
            img;

        currRow = rownum;
        currDatasource = datasource;
        currIdPrefix = idPrefix;

        currFieldId = idPrefix + rownum + "_" + fieldid;

        table = document.createElement("table");
        table.cellPadding = 0;
        table.cellSpacing = 0;
        row = table.insertRow(0);
        col1 = row.insertCell(0);
        col2 = row.insertCell(1);

        obj = document.createElement("input");
        obj.type = "text";
        if (dynamicmaint.getLayoutStyle() === "lv71") {
            obj.className = "input_field";
        }
        obj.tabIndex = tabIndex;
        obj.size = inputsize;
        obj.id = currFieldId;
        obj.maxlength = maxlength;
        obj.value = value;
        dropdownid = "";
        dataDependentValues = false;
        obj.onchange = function () {
        }; //need this to make LV's filldown etc. work.
        if (isMandatory) {
            obj.className = "mandatoryfield";
        }

        if (reftypeid !== undefined && reftypeid !== "") {
            dropdownid = reftypeid;
        }
        else if (dropdownsql !== "") {
            if (dropdownsql.indexOf("[") !== -1) { //use distinct dropdownid for each row
                dropdownid = currFieldId;
                dataDependentValues = true;
            }
            else { //use common dropdownid for all rows, since the contents do not depend on data
                dropdownid = datasource + "_" + fieldid;
            }
        }
        sapphire.util.dom.setAttribute(obj, "dropdownid", dropdownid);
        sapphire.util.dom.setAttribute(obj, "edit", "lookup");


        sapphire.events.attachEvent(obj, "onchange", function () {
            dynamicmaint.onChange(obj, currRow, currDatasource);
        });

        if (!isEditable) {
            obj.readOnly = true;
        }
        sapphire.events.attachEvent(obj, "onkeyup", function () {
            dd_inputKeyUp(obj);
        });
        sapphire.events.attachEvent(obj, "onkeypress", function () {
            //dd_inputKeyPress(obj);
            var ddDiv = document.getElementById("dd_div");
            if (event.keyCode == 32 && event.ctrlKey) {
                dd_showDropDown(obj.id, ddDiv);

            }
            repositionDropDown(obj);
            ddDiv.focus();
        });

        attachEvents(obj, events);

        btn = document.createElement("button");
        if (!sapphire.browser.ie) {
            btn.type = "button";
        }
        btn.style.display = "inline";
        btn.id = idPrefix + rownum + "_" + fieldid + "_img";
        btn.className = "downbutton";
        sapphire.events.attachEvent(btn, "onclick", function () {
            dd_toggleDropDown(currFieldId);
            repositionDropDown(obj);
        });

        img = document.createElement("img");
        img.src = "WEB-CORE/elements/images/down.gif";
        btn.appendChild(img);

        col1.appendChild(obj);
        col2.appendChild(btn);

        if (dataDependentValues) {
            setTimeout(function () {
                dynamicmaint.refreshDropdownList(currFieldId, dropdownsql, currDatasource, currRow, value, translate); //kku changed currIdPrefix to currDatasource
            }, 1000);
        }
        else {
            dynamicmaint.loadDropdownValues(dropdownid, dropdownsql, translate);
        }

        return table;
    };

    /**
     * Creates dropdown list object.
     *
     * @param {string} fieldid - column id
     * @param {string} value - current value
     * @param {boolean} isReadonly - is read-only?
     * @param {boolean} isMandatory - is mandatory?
     * @param {number} tabIndex - tab index
     * @param {string} reftypeid - reference type id
     * @param {string} dropdownsql - drop down sql
     * @param {string} displayValueArg - display value argument
     * @param {string} translate - if true, display values are translated (Y/N)
     * @param {object} events - events collection
     * @returns {Node}
     */
    this.dropdownListObj = function (fieldid, value, isReadonly, isMandatory, tabIndex, reftypeid, dropdownsql, displayValueArg, translate, events) {
        var currRow,
            currFieldId,
            currDatasource,
            i,
            obj,
            displayValue,
            arrDisplayValues,
            arrDisplayValue,
            option;

        currRow = rownum;
        currFieldId = idPrefix + rownum + "_" + fieldid;
        currDatasource = datasource;

        obj = document.createElement("select");
        obj.id = currFieldId;
        obj.tabIndex = (isReadonly ? -tabIndex : tabIndex);
        obj.onchange = function () {
        }; //need this to make LV's filldown etc. work.

        if (isReadonly) {
            obj.readOnly = true;
            obj.disabled = true;
            obj.className = "lockedfield";
            obj.style.fontStyle = "normal";
            obj.style.color = "black";
        } else {
            obj.readOnly = false;
            obj.disabled = false;

            if (isMandatory) {
                obj.className = "mandatoryfield";
            }
        }

        if (translate === "Y") {
            sapphire.util.dom.setAttribute(obj, "translate", "Y");
        }

        if (reftypeid !== "" && dd_dropdownvalues[reftypeid] !== undefined) {
            obj.length = 1;
            obj.options[0].value = "";
            for (i = 0; i < dd_dropdownvalues[reftypeid].length; i++) {
                option = document.createElement("option");
                obj.add(option);
                option.value = dd_dropdownvalues[reftypeid][i];
                displayValue = refdisplayvalues[reftypeid][i];
                if (displayValue === undefined || displayValue === "") {
                    displayValue = dd_dropdownvalues[reftypeid][i];
                }
                if (translate === "Y") {
                    option.text = sapphire.translate(displayValue);
                } else {
                    option.text = displayValue;
                }
                if (dd_dropdownvalues[reftypeid][i] === value) {
                    option.selected = true;
                }
            }

            if (obj.value !== value && value !== undefined && value !== "") { //if the value is not in the list, add it
                option = document.createElement("option");
                obj.add(option);
                option.value = value;
                option.text = "?-" + value + "-?";
                option.selected = true;
            }
        }

        if (displayValueArg !== undefined && displayValueArg !== "") {
            obj.length = 1;
            obj.options[0].value = "";
            arrDisplayValues = displayValueArg.split(";");
            for (i = 0; i < arrDisplayValues.length; i++) {
                arrDisplayValue = arrDisplayValues[i].split("=");
                option = document.createElement("option");
                obj.add(option);
                option.value = arrDisplayValue[0];
                if (arrDisplayValue.length > 1) {
                    displayValue = arrDisplayValue[1];
                } else {
                    displayValue = arrDisplayValues[0];
                }
                if (displayValue === undefined || displayValue === "") {
                    displayValue = dd_dropdownvalues[reftypeid][i];
                }
                if (translate === "Y") {
                    option.text = sapphire.translate(displayValue);
                } else {
                    option.text = displayValue;
                }
                if (arrDisplayValue[0] === value) {
                    option.selected = true;
                }
            }

            if (obj.value !== value && value !== undefined && value !== "") { //if the value is not in the list, add it
                option = document.createElement("option");
                obj.add(option);
                option.value = value;
                option.text = "?-" + value + "-?";
                option.selected = true;
            }
        }


        sapphire.events.attachEvent(obj, "onchange", function () {
            dynamicmaint.onChange(obj, currRow, currDatasource);
        });

        attachEvents(obj, events);


        return obj;
    };

    /**
     * Creates checkbox object.
     *
     * @param {string} fieldid - column id
     * @param {string} value - current value
     * @param {number} tabIndex - tab index
     * @param {string} checkboxY - value when checked
     * @param {string} checkboxN - value when unchecked
     * @param {boolean} isReadonly - if true, checkbox is disabled
     * @param {boolean} isMandatory - is this mandatory field?
     * @param {object} events - events collection
     * @returns {HTMLElement}
     */
    this.checkboxObj = function (fieldid, value, tabIndex, checkboxY, checkboxN, isReadonly, isMandatory, events) {
        var currRow,
            currFieldId,
            currDataSource,
            obj;

        currRow = rownum;
        currFieldId = idPrefix + rownum + "_" + fieldid;
        currDataSource = datasource;

        obj = document.createElement("input");
        obj.type = "checkbox";
        obj.id = currFieldId;
        obj.tabIndex = tabIndex;
        obj.checked = (value === checkboxY);
        obj.defaultChecked = (value === checkboxY);
        if (isMandatory) {
            obj.className = "mandatoryfield";
        }

        if (isReadonly) {
            obj.readOnly = true;
            obj.disabled = true;
        }
        //else {

        sapphire.events.attachEvent(obj, "onchange", function () {
            dynamicmaint.onChange(obj, currRow, currDataSource, checkboxY, checkboxN);
        });

        attachEvents(obj, events);

        //}

        return obj;
    };

    /**
     * Changes readonly field's value according to actual data.
     * Works like LabVantage's "display value" functionality (1=a;2=b etc.)
     *
     * @param {string} value - the actual value
     * @param {string}displayvalue - the display value rule
     * @param {Object} elementData - row data
     * @returns {string} transformed value
     */
    function parseDisplayValue(value, displayvalue, elementData) {
        var retval,
            i,
            arrDisplayValue,
            id,
            val;

        retval = value;

        arrDisplayValue = displayvalue.split(";");
        for (i = 0; i < arrDisplayValue.length; i++) {
            id = arrDisplayValue[i].substring(0, arrDisplayValue[i].indexOf("="));
            val = arrDisplayValue[i].substring(arrDisplayValue[i].indexOf("=") + 1);
            if (value === id || id === "*") {
                val = dynamicmaint.replaceVar(val, elementData);
                retval = val;
                break;
            }
        }

        return retval;
    }

    /**
     * Format value depending on field configuration: pseudo, displayvalue, translation, and date format.
     *
     * @param {string|undefined} value - original value
     * @param {string} columntype - column type
     * @param {string|undefined} pseudo - the "pseudo" rule (<img src='[sampletype]'>)
     * @param {string|undefined} translate - translate (Y/N)
     * @param {string|undefined} dateonly - "Smart", "Dateonly", or "Datetime"
     * @param {string|undefined} displayvalue - "display value" rule (1=<img ...>;2=<img ...>)
     * @param {Object} dataRow - Data row
     * @param {string} columnId - column id (if it ends with "dt" or "date", consider this as a date field)
     * @param refTypeId RefType for displayicon
     * @returns {string} formatted value
     */
    this.formatValue = function (value, columntype, pseudo, translate, dateonly, displayvalue, dataRow, columnId, refTypeId) {
        if (value === undefined) {
            value = "";
        }
        if (pseudo === undefined) {
            pseudo = "";
        }
        if (translate === undefined) {
            translate = "N";
        }
        if (dateonly === undefined || dateonly === "") {
            dateonly = "Smart";
        }
        if (displayvalue === undefined) {
            displayvalue = "";
        }

        if ((columntype === "readonly" || columntype === "newitemlookup") && pseudo !== null && pseudo !== "") {
            value = dynamicmaint.replaceVar(pseudo, dataRow);
        }

        if (columntype === "readonly" && displayvalue !== null && displayvalue !== "") {
            value = parseDisplayValue(value, displayvalue, dataRow);
        }

        if (columntype === "readonly" && value !== "" && translate === "Y") {
            value = sapphire.translate(value);
        }

        if (columntype === "displayicon" && refTypeId !== undefined && refTypeId !== "" && refdisplayicons[refTypeId][dd_dropdownvalues[refTypeId].indexOf(value)] !== undefined) {
            var transvalue;
            if (translate !== undefined && translate === "Y") {
                transvalue = sapphire.translate(value)
            } else {
                transvalue = value;
            }
            var imageUrl = refdisplayicons[refTypeId][dd_dropdownvalues[refTypeId].indexOf(value)];
            value = "<img src=" + imageUrl + "border=0 id=spec_[rowid] title='" + transvalue + "' alt=''/> " + transvalue;
        }

        if (typeof(value) !== "number" && (columntype === "datelookup" || endsWith(columnId, "dt") || endsWith(columnId, "date")) && ((dateonly === "Dateonly" && value.indexOf(" ") !== -1)
            || (dateonly === "Smart" && (value.endsWith(" 00:00") || value.endsWith(" 0:00") || value.endsWith(" 12:00 AM"))))) {
            value = value.substring(0, value.indexOf(" "));
        }

        return value;
    };

    /**
     * Creates copy of an object.
     *
     * @param {{}} obj - source object
     * @returns {{}}
     */
    function clone(obj) {
        return JSON.parse(JSON.stringify(obj));
    }

    /**
     * Fetches the display value based on the reftype value.
     *
     * @param {string} value - value to be converted
     * @param {string} refTypeId - reference type
     * @param {string} displayValueProp - display value property
     * @param {string} translate - "Y" if value should be translated
     */
    function getRefTypeValue(value, refTypeId, displayValueProp, translate) {
        var refValues,
            refDisplayValues,
            i,
            arrDisplayValues,
            arrKeyValue;

        refValues = dd_dropdownvalues[refTypeId];
        refDisplayValues = refdisplayvalues[refTypeId];
        if (refValues !== undefined) {
            for (i = 0; i < refValues.length; i++) {
                if (value === refValues[i] && refDisplayValues.length > i && refDisplayValues[i] !== "") {
                    value = refDisplayValues[i];
                    break;
                }
            }
        }
        if (displayValueProp !== undefined && displayValueProp !== "") {
            arrDisplayValues = displayValueProp.split(";");
            for (i = 0; i < arrDisplayValues.length; i++) {
                arrKeyValue = arrDisplayValues[i].split("=");
                if (value === arrKeyValue[0] && arrKeyValue.length === 2 && arrKeyValue[1] !== "") {
                    value = arrKeyValue[1];
                    break;
                }
            }
        }

        if (translate === "Y") {
            value = sapphire.translate(value);
        }

        return value;
    }

    /**
     * Creates any column object.
     *
     * @param {string} elementid - element id
     * @param {object} columnProps - column properties
     * @param {object} rowData - row data
     * @param {jQuery|Node} parentObj - parent object
     * @param {number} tabIndex - tab index property
     * @param {boolean} isReadonly
     * @param {string=} columnid
     * @param {boolean=} isForm - true if this is form element
     * @param {boolean=} isGrid - true if this is grid element
     * @param {boolean=} isRowReadOnly - true if the row is read only and cannot be changed into input
     */
    this.createObject = function (elementid, columnProps, rowData, parentObj, tabIndex, isReadonly, columnid, isForm, isGrid, isRowReadOnly) {
        var obj,
            ev,
            columntype,
            inputsize,
            columnwidth,
            mandatory,
            dateonly,
            pkflag,
            maxlength,
            displayvalue,
            pseudo,
            lookupPage,
            translate,
            link,
            linkTarget,
            reftypeid,
            dropdownsql,
            isEditable,
            defaultvalue,
            events,
            value,
            attributeDataType,
            isMandatory,
            readOnlyRule,
            notifyColumns,
            lookupColCollection,
            lookupSdc,
            dynamicLookup,
            height,
            checkboxY,
            checkboxN,
            canChangeToInput,
            isFromTemplate,
            isPrimaryTemplate,
            overrideTemplateValue;

        if (!templatesCreated) {
            createTemplates();
        }

        if (isForm === undefined) {
            isForm = false;
        }

        if (isGrid === undefined) {
            isGrid = false;
        }

        if (isRowReadOnly === undefined) {
            isRowReadOnly = false;
        }

        parentObj = $(parentObj);

        if (columnid === undefined) {
            columnid = columnProps.columnid;
        }
        columntype = columnProps.columntype;
        inputsize = columnProps.inputsize;
        height = columnProps.height;
        columnwidth = columnProps.columnwidth;
        mandatory = columnProps.mandatory;
        dateonly = columnProps.dateonly;
        pkflag = columnProps.pkflag;
        maxlength = columnProps.maxlength;
        displayvalue = columnProps.displayvalue;
        pseudo = columnProps.pseudo;
        if (columnProps.lookup) {
            lookupPage = columnProps.lookup.lookuppage;
            lookupSdc = columnProps.lookup.lookupsdcid;
            lookupColCollection = columnProps.lookup.lookupcolumns;
            dynamicLookup = columnProps.lookup.dynamiclookup === "Y";
        }
        else {
            lookupPage = columnProps.lookuppage;
            dynamicLookup = columnProps.dynamiclookup === "Y";
        }
        translate = columnProps.translate;
        link = columnProps.link;
        linkTarget = columnProps.linktarget;
        reftypeid = columnProps.reftypeid;
        dropdownsql = columnProps.dropdownsql;
        isEditable = columnProps.iseditable === "Y";
        defaultvalue = columnProps.defaultvalue;
        readOnlyRule = columnProps.readonlyrule;
        notifyColumns = columnProps.notifycolumns;
        checkboxY = columnProps.checkbox_y;
        checkboxN = columnProps.checkbox_n;
        overrideTemplateValue = columnProps.overridetemplatevalue === "Y";

        events = {};
        if (columnProps.events !== undefined && columnProps.events.length > 0) {
            events = clone(columnProps.events);
        }

        value = rowData[columnid + "__"];
        if (value === undefined) {
            if (rowData.attributeid) {
                value = rowData.value;
            } else if (translate === "Y" && columntype !== "dropdownlist") {
                value = rowData[columnid + "__trans"];
            } else {
                value = rowData[columnid];
            }
        }
        if (value === undefined || value === "(null)") {
            value = "";
        }

        isPrimaryTemplate = (rowData.__primarytemplate !== undefined &&  rowData.__primarytemplate === "Y");

        isFromTemplate = (rowData.templateid__ !== undefined &&  rowData.templateid__ !== "")
            ||  ((rowData.__simpletemplateid__ !== undefined &&  rowData.__simpletemplateid__ !== ""))
            || isPrimaryTemplate ;

        /*jslint nomen: true*/
        if (!isFromTemplate && rowData.__rowstatus === "A" && defaultvalue !== undefined && defaultvalue !== "") {
            value = defaultvalue;
        }

        if((isFromTemplate || isPrimaryTemplate) && overrideTemplateValue) {
            value = defaultvalue;
        }

        isMandatory = (pkflag === "Y" || mandatory === "Y");
        value = self.formatValue(value, columntype, pseudo, "N", dateonly, displayvalue, rowData, columnid, columnProps.reftypeid);


        if(isPrimaryTemplate && overrideTemplateValue) {
            value = defaultvalue;
            rowData[columnid + "__"] = value;
        }


        if (value === "[parentkeyid1]") {
            value = "*";
        }

        if (checkboxY === undefined) {
            checkboxY = "Y";
        }
        if (checkboxN === undefined) {
            checkboxN = "N";
        }

        //on grid and forms the inputs can have a readonly rule which can make the columns
        //inputs again. On Forms they can always change to inputs, but
        //as grids are drawn on SDI change, the grid fields can be drawn as read only
        //if the element or row is read only.
        canChangeToInput = !isRowReadOnly && (isForm || isGrid);

        if (readOnlyRule !== undefined && readOnlyRule !== "" && columntype !== "hidden") {
            /*jslint evil:true*/
            try {
                if (eval(dynamicmaint.replaceVar(readOnlyRule, rowData))) {
                    //columntype = "readonly";
                    isReadonly = true;
                }
            } catch (err) {
                //do nothing
            }
        } else {
            if (isGrid && canChangeToInput) {
                canChangeToInput = false;
            } 
        }

        rowData.rownum = rownum;
        for (ev in events) {
            if (events.hasOwnProperty(ev) && events[ev].javascript) {
                events[ev].javascript = events[ev].javascript.replace(/\[rownum\]/g, String(rownum));
                events[ev].javascript = dynamicmaint.replaceVar(events[ev].javascript, rowData);
            }
        }

        if (columntype === "hidden") {
            obj = self.hiddenColumnObj(columnid, value, events);
        }
        else if (columntype === "input" && (!isReadonly || canChangeToInput)) {
            obj = self.inputColumnObj(columnid, value, inputsize, isReadonly, isMandatory, tabIndex, maxlength, events);
        }
        else if (columntype === "password" && (!isReadonly || canChangeToInput)) {
            obj = self.passwordColumnObj(columnid, value, inputsize, isReadonly, isMandatory, tabIndex, maxlength, events);
        }
        else if (columntype === "datelookup" && (!isReadonly || canChangeToInput)) {
            obj = self.datelookupColumnObj(columnid, value, inputsize, isReadonly, isMandatory, tabIndex, dateonly, events);
        }
        else if (columntype === "lookup" && (!isReadonly || canChangeToInput)) {
            obj = self.lookupColumnObj(columnid, value, inputsize, isReadonly, isMandatory, dynamicLookup, lookupPage, elementid, tabIndex, false, events, lookupColCollection, lookupSdc, columnProps.readonlylookup === "N");
        }
        else if (columntype === "dropdownlist" && (!isReadonly || canChangeToInput)) {
            obj = self.dropdownListObj(columnid, value, isReadonly, isMandatory, tabIndex, reftypeid, dropdownsql, displayvalue, translate, events);
        }
        else if (columntype === "dropdowncombo" && (!isReadonly || canChangeToInput)) {
            obj = self.dropdownComboObj(columnid, value, inputsize, isMandatory, tabIndex, reftypeid, dropdownsql, isEditable, maxlength, events, translate);
        }
        else if (columntype === "formattedtext" && (!isReadonly || canChangeToInput)) {
            obj = self.richTextColumnObj(columnid, value, inputsize, height, tabIndex, isReadonly, isMandatory, maxlength, events);
        }
        else if (columntype === "checkbox") {
            if (!isForm) {
                parentObj.css("textAlign", "center");
            }
            obj = self.checkboxObj(columnid, value, tabIndex, checkboxY, checkboxN, isReadonly, isMandatory, events);
        }
        else if (columntype === "textarea") {
            obj = self.textAreaObj(columnid, value, inputsize, height, tabIndex, isReadonly, isMandatory, maxlength, events);
        }
        else { //readonly column
            if ((canChangeToInput && !(isGrid && pkflag === "Y")) && columnProps.displayvalue === undefined && columnProps.pseudo === undefined) {
                obj = self.inputColumnObj(columnid, value, inputsize, isReadonly, isMandatory, -1, maxlength, events);
                obj.readOnly = true;
                obj.style.border = "none";
                obj.style.paddingLeft = "1px";
                obj.style.paddingRight = "1px";
                obj.style.paddingTop = "2px";
                obj.style.paddingBottom = "2px";
                obj.style.outline = "none";
                obj.style.marginBottom = "2px";
                obj.tabIndex = 0;
            }
            else {
                    //read-only dropdown list on grid->show display value instead of key
                    if (columntype === "dropdownlist") {
                        value = getRefTypeValue(value, reftypeid, displayvalue, translate);
                    }
                    if (columntype === "password") {
                        value = "******";
                    }
                    obj = self.readonlyColumnObj(columnid, value, columnwidth, link, linkTarget, datasource, rowData.__rowid, events);
                }
        }

        if (parentObj.length > 0) {
            parentObj.append(obj);
        }

        if (notifyColumns !== undefined && !isReadonly) {
            if (columntype === "lookup" || columntype === "datelookup" || columntype === "dropdowncombo") {
                attachNotifyEvents(obj.firstChild.firstChild.firstChild.firstChild, notifyColumns);
            }
            else {
                attachNotifyEvents(obj, notifyColumns);
            }
        }

        if ((columntype === "dropdownlist")
            && (dropdownsql !== undefined && dropdownsql !== "")
            && ((!dynamicmaint.isMultiEdit() && canChangeToInput && dropdownsql.indexOf("[") === -1) || ((isForm && dynamicmaint.isMultiEdit()) || (!isForm && !isReadonly)))) {
            dynamicmaint.refreshDropdownList(obj.id, dropdownsql, datasource, rownum, value);
        }

        return obj;
    };

    function createTemplates() {
        self.initInputColumnObj();
        self.initReadonlyColumnObj();
        self.initDateLookupColumn();
        self.initLookupColumn();
        self.initDataentryColumnObj();
        templatesCreated = true;
    }

    /**
     * Sets value to single field.
     *
     * @param {object} field - field properties from FormConfig
     * @param {boolean} elementIsReadonly - is the whole element readonly
     * @param {boolean=} isGrid - is the element a dynamicgrid
     * @param {boolean=} isMultiMaint - is the element a dynamicmultimaint
     * @param {number=} row - the row number, optional
     * @param {object=} rowdata - rowdata for the row to be repainted
     * @param {boolean=} changeonly - whether the repaint is due a readonly/hide rule change
     */
    this.repaintField = function (field, elementIsReadonly, isGrid, isMultiMaint, row, rowdata, changeonly) {
        var fieldId,
            fieldtype,
            hiderule,
            readonlyrule,
            currDatasource,
            translate,
            defaultvalue,
            dropdownsql,
            mandatory,
            dynamiclookup,
            dateonly,
            pseudo,
            displayvalue,
            titlewidth,
            pkflag,
            isParentColumn,
            attributeProps,
            attributeInstance,
            currRownum,
            origRownum,
            pagemode,
            fieldObj,
            fieldlockedby,
            parentData,
            parentLockedDiv,
            hideByRule,
            readonlyByRule,
            value,
            attributeDataType,
            formData,
            elementData,
            titleObj,
            lookupImg,
            isTemplate,
            attributeAddRule,
            option,
            prefix,
            richTextEditor;

        fieldId = field.columnid;
        fieldtype = field.columntype;
        hiderule = field.hiderule;
        readonlyrule = field.readonlyrule;
        currDatasource = field.datasource;
        translate = field.translate;
        defaultvalue = field.defaultvalue;
        dropdownsql = field.dropdownsql;
        mandatory = field.mandatory;
        dynamiclookup = field.dynamiclookup;
        if (field.lookup !== undefined) {
            dynamiclookup = field.lookup.dynamiclookup;
        }
        dateonly = field.dateonly;
        pseudo = field.pseudo;
        displayvalue = field.displayvalue;
        titlewidth = field.titlewidth;
        pkflag = field.pkflag;
        isParentColumn = field.isparentcolumn;
        attributeProps = field.attributeprops;

        if (changeonly === undefined) {
            changeonly = false;
        }

        if (attributeProps !== undefined) {
            attributeInstance = attributeProps.attributeinstance;
            if (attributeInstance === undefined || attributeInstance === "") {
                attributeInstance = 1;
            }
            attributeAddRule = attributeProps.addnew;
            if (attributeAddRule === undefined || attributeAddRule === "") {
                attributeAddRule = "Optional";
            }
        }

        if (isGrid === undefined) {
            isGrid = false;
        }

        if (isMultiMaint === undefined) {
            isMultiMaint = false;
        }

        if (row === undefined) {
            origRownum = dynamicmaint.getActiveRow();
            currRownum = origRownum;
        }
         else {
            currRownum = row;
            origRownum = row;
        }
        pagemode = dynamicmaint.getPageMode();
        hideByRule = false;

        if (currDatasource === "parent") {
            //find the correct parent row for this row
            currRownum = dynamicmaint.findParentRow(currRownum);
        }

        //get field value from correct data source
        if (currDatasource === "attribute") {
            currRownum = dynamicmaint.findAttributeRow(dynamicmaint.getKeyid1(), dynamicmaint.getKeyid2(), dynamicmaint.getKeyid3(), fieldId, attributeInstance, (attributeAddRule === "Force"), defaultvalue, origRownum);
            value = dynamicmaint.getFormValue("value__", currDatasource, currRownum);
            if (value === undefined) {
                attributeDataType = field.datatype;
                value = dynamicmaint.getFormValue("value", currDatasource, currRownum);
                if (value === undefined) {
                    value = "";
                }
            }
            if (currRownum === -1 && attributeAddRule === "Never") {
                hideByRule = true;
            }
        }
        else {
            if (translate === "Y" && fieldtype !== "dropdownlist") {
                value = dynamicmaint.getFormValue(fieldId + "__trans", currDatasource, currRownum);
                translate = "N";
            } else {
                value = dynamicmaint.getFormValue(fieldId, currDatasource, currRownum);
            }
            if (value === undefined) {
                value = "";
            }
        }

        if (isGrid && currDatasource !== undefined) {
            prefix = currDatasource + origRownum + "_";
        }
        else if (isMultiMaint) {
            prefix = "mm" + origRownum + "_";
        } else {
            prefix = "pr0_";
        }

        var objectId = prefix + fieldId;
        fieldObj = document.getElementById(objectId);

        if (!fieldObj) {
            return;
        }

        formData = dynamicmaint.getFormData();
        if (formData[currDatasource] === undefined) {
            formData[currDatasource] = [ ];
        }

        isTemplate = dynamicmaint.isSaveAsTemplate() || dynamicmaint.getFormValue("templateflag", currDatasource, currRownum) === "Y";

        elementData = formData[currDatasource];

        //find data source for field
        /*
         if (elementData[rownum] === undefined && pagemode === "add" && datasource !== "attribute") {
         formData[datasource][rownum] = { };
         elementData[rownum].__rowstatus = "A";
         }
         */

        if (isParentColumn === "Y") {
            parentData = dynamicmaint.getFormData("parent");
            if (parentData !== undefined && parentData.length > 0) {
                fieldlockedby = parentData[0].__lockedby;
                if (fieldlockedby === undefined) {
                    fieldlockedby = "";
                }
                parentLockedDiv = document.getElementById("lockeddiv_parent");
                if (parentLockedDiv) {
                    if (fieldlockedby !== "") {
                        parentLockedDiv.innerHTML = "<img title='" + dynamicmaint.msg_lockedby + " " + fieldlockedby + "' src='WEB-CORE/elements/images/locked.gif'/>";
                    }
                    else {
                        parentLockedDiv.innerHTML = "";
                    }
                }
            }
            else {
                if (pagemode !== "add") {
                    fieldlockedby = " ";
                }
            }
        } else {
            fieldlockedby = dynamicmaint.getFormValue("__lockedby", "primary", dynamicmaint.getActiveRow());
        }

        if (fieldlockedby === undefined) {
            fieldlockedby = "";
        }

        if (!hideByRule) {
            hideByRule = dynamicmaint.evalRule(hiderule);
        }
        if (currDatasource !== "primary" && currDatasource !== "parent" && currDatasource !== "attribute") {

            if (readonlyrule !== undefined && readonlyrule !== "" && fieldtype !== "hidden") {
                /*jslint evil:true*/
                try {
                    if (eval(dynamicmaint.replaceVar(readonlyrule, rowdata))) {
                        //columntype = "readonly";
                        readonlyByRule = true;
                    }
                } catch (err) {
                    //do nothing
                }
            }
        } else {
            readonlyByRule = dynamicmaint.evalRule(readonlyrule);
        }

        if (fieldtype === "formattedtext") {

            if (!changeonly) {
                richTextEditor = htmlEditor.getEditor(objectId);
                richTextEditor.setContent(value);
            }

            if (hideByRule) {
                fieldObj.parentElement.parentElement.style.visibility = "hidden";
            } else {
                fieldObj.parentElement.parentElement.style.visibility = "";
            }


        } else {

            if (fieldtype === "hidden" || hideByRule) {
                fieldObj.style.display = "none";
            }
            else {
                fieldObj.style.display = "inline";
            }

            titleObj = document.getElementById(objectId + "_title");
            if (titleObj) {
                if (fieldtype === "hidden" || hideByRule) {
                    titleObj.style.display = "none";
                }
                else if (titlewidth !== "0") {
                    titleObj.style.display = ""; //previously block
                }
            }

            //either normal or date lookup image
            lookupImg = document.getElementById(objectId + "_lookup");

            if (fieldtype === "dropdowncombo") {
                lookupImg = document.getElementById(objectId + "_img");
            }

            if (fieldtype === "formattedtext") {

                richTextEditor = htmlEditor.getEditor(objectId);
                richTextEditor.setContent(value);

            }
            else {

                fieldObj.className = "maint_standardfield";
                if (mandatory === "Y" && dynamicmaint.getLayoutStyle() !== "lv71") {
                    fieldObj.className = "mandatoryfield";
                }
                if (pkflag === "Y" && isTemplate) {
                    fieldObj.className = "maint_standardfield_template";
                }

            }

        }

        //check if field is editable
        if (((pagemode === "edit" && pkflag !== "Y") || pagemode === "add") && fieldlockedby === "" && !elementIsReadonly && !readonlyByRule) {
            if (fieldtype !== "readonly" && fieldtype !== "lookup") {
                fieldObj.readOnly = false;
            }
            if (fieldtype === "dropdownlist" || dynamiclookup === "Y") {
                sapphire.util.dom.setAttribute(fieldObj, "islocked", "N");
                fieldObj.disabled = false;
            }
            if (fieldtype === "checkbox") {
                fieldObj.disabled = false;
            }
            if (lookupImg) {
                if (hideByRule) {
                    lookupImg.style.display = "none";
                }
                else {
                    lookupImg.style.display = "inline";
                }
            }
            if (fieldObj.tabIndex < 0) {
                fieldObj.tabIndex = -fieldObj.tabIndex;
            }
            //fieldObj.style.border = "";

            if (fieldtype === "formattedtext") {
                htmlEditor.edit(objectId);
            }

        }
        else { //  field is read-only
            fieldObj.readOnly = true;
            if ((fieldlockedby !== "" || readonlyByRule) && fieldtype !== "checkbox") {
                fieldObj.className = "lockedfield";
            }
            if ((fieldlockedby !== "" || readonlyByRule || elementIsReadonly) && fieldtype === "dropdownlist") {
                fieldObj.className = "lockedfield";
            }
            if (pkflag === "Y") {
                if (isTemplate) {
                    fieldObj.className = "maint_readonlyfield_template";
                }
                else {
                    fieldObj.className = "maint_readonlyfield";
                }
            }
            if (dynamiclookup === "Y") {
                sapphire.util.dom.setAttribute(fieldObj, "islocked", "Y");
            }
            //if (fieldtype === "dropdownlist" || dynamiclookup === "Y") {
            //   setTimeout(function () {
            //        createModalCover(fieldObj)
            //    }, 0);
            //}
            if (fieldtype === "dropdownlist") {
                fieldObj.disabled = true;
                fieldObj.style.fontStyle = "normal";
                fieldObj.style.color = "black";
            }
            if (fieldtype === "checkbox") {
                fieldObj.disabled = true;
            }

            if (lookupImg) {
                lookupImg.style.display = "none";
            }
            if (fieldObj.tabIndex > 0) {
                fieldObj.tabIndex = -fieldObj.tabIndex;
            }

            if (fieldtype === "formattedtext") {
                htmlEditor.view(objectId);
            }

            //fieldObj.style.border = "none";
        }

        value = columnManager.formatValue(value, fieldtype, pseudo, translate, dateonly, displayvalue, elementData[currRownum], fieldId, field.reftypeid);

        if (fieldObj.tagName === "SPAN") {
            fieldObj.innerHTML = value;
        }
        else if (fieldObj.type === "checkbox") {
            fieldObj.checked = (value === "Y");
        }
        else {
            fieldObj.value = value;
        }

        if (fieldtype === "dropdownlist") {
            if (dropdownsql !== undefined && dropdownsql.indexOf("[") !== -1) {
                dynamicmaint.refreshDropdownList(fieldObj.id, dropdownsql, currDatasource, currRownum, value);
            } else if (fieldObj.value !== value) { //if the value is not in the list, add it
                option = document.createElement("option");
                fieldObj.add(option);
                option.value = value;
                option.text = "?-" + value + "-?";
                option.selected = true;
            }
        }
    };


}

var columnManager = new ColumnManager();