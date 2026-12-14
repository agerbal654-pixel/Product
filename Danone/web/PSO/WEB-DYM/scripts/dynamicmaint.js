/*
 * Copyright (c) 2013 Software Point Oy.  All rights reserved.
 *
 * Project: DYNAMICMAINT
 *
 * This software is the proprietary information of Software Point Oy.
 * Use is subject to license terms.
 */

/*global $, top, SDINotes, openWindow, navigatorframe, dd_dropdownvalues, refdisplayvalues, navigateTo, sapphire, columnmanager, sdiNotes, navigatorframe, showProcessingDiv, hideProcessingDiv, getUnsavedJSONString, GridHandler, Toolbar, getButtonEsigMode, setButtonEsigMode, dd_getOffsetTop, postClear, postLoad */

/**
 * @namespace Holds all DynamicMaintenance functionality
 */
var DYM = DYM || {};

//this makes IDE auto-correction happy
if (sapphire.ui === undefined) {
    sapphire.ui = new SapphireUI();
}

/**
 * JavaScript file for DynamicMaint. This is the base function handling reload, repaint, save, etc. functions.
 *
 * $Author: amaire $
 * $Revision: 1.2 $
 * $Date: 2022/03/07 10:03:21 $
 */
function DynamicMaint() {

    "use strict";

    /**
     * Type definition for JSON parsed objects
     *
     * @typedef {object}
     * @property {SDINotes} sdiNotes
     * @property {string} columntype
     * @property {object} fields
     * @property {string} elementtype
     * @property {function} jsfunc
     * @property {string} hiderule
     * @property {string} gridtype
     * @property {string} value__
     * @property {string} datatype
     * @property {string} textvalue
     * @property {number} numericvalue
     * @property {string} datevalue
     * @property {string} clobvalue
     * @property {[]} sdiworkitem
     * @property {[]} sdidata
     * @property {[]} sdispec
     * @property {[]} sdidataapproval
     * @property {string} attachmentdesc
     * @property {string} reporteventdesc
     * @property {string} forcenewflag
     * @property {string} propertyid
     * @property {string} propertyvalue
     * @property {input} formdata
     * @property {input} esigreason
     * @property {input} newitemcount
     * @property {input} releaseonsave
     * @property {input} applytemplateworkitem
     * @property {input} overridetemplatevalue
     *
     * @typedef {SDINotes}
     * @property {function} loadPrimaryNotes
     * @property {function} getUnsavedJSONString
     * @property {function} clearUnsavedNotes
     * @property {function} setCurrentSDI
     * @property {function} clearNotes
     *
     * @typedef {parent}
     * @property {object} navigatorframe
     * @property {object} pageframe
     */

    var self,
        dataChanged,
        formConfig,
        formData,
        gridhandlers,
        keyid1Selected,
        keyid2Selected,
        keyid3Selected,
        esigreason,
        auditsignedflag,
        auditactivity,
        focusFieldId,
        lockedby,
        templateid,
        defaultmode,
        pageMode,
        sdcid,
        keyid1All,
        keyid2all,
        keyid3all,
        secondaryKeyid1,
        secondaryKeyid2,
        secondaryKeyid3,
        firstfieldadd,
        firstfieldedit,
        listpageid,
        editmultiple,
        optionalView,
        saveAsTemplate,
        activeRow,
        sdiNotesLoaded,
        reloadInProgress,
        pingInProgress,
        activeKeyid,
        scrollBarWidth,
        toolbarFunc,
        versionNavigation,
        ddAjaxCache,
        ddAjaxElementCache,
        ddAjaxElementLastCallSql,
        resizeTimer,
        elementResizeTimer,
        allowKeyid1Search,
        originalEsigMode,
        releasesMade,
        unreleasesMade,
        parentlinkid,
        templateSelectorEnabled,
        phraseLookupPage,
        templateLookupPage,
        templateLookupTitle,
        addParent,
        keyColumns,
        parentKeyColumns,
        ajaxPackage,
        layoutStyle,
        loadWithCurrentVersion,
        applyTemplateWorkItem,
        simpleTemplateMode,
        parentFieldsChanged,
        multimaintElementId;

    self = this;
    dataChanged = false;
    formConfig = {};
    formData = new DYM.DataManager();
    gridhandlers = {};
    keyid1Selected = "";
    keyid2Selected = "";
    keyid3Selected = "";
    esigreason = "";
    auditactivity = "";
    auditsignedflag = "";
    focusFieldId = "";
    lockedby = "";
    templateid = "";

    defaultmode = "";
    pageMode = "";
    sdcid = "";
    keyid1All = "";
    keyid2all = "";
    keyid3all = "";
    secondaryKeyid1 = "";
    secondaryKeyid2 = "";
    secondaryKeyid3 = "";
    firstfieldadd = "";
    firstfieldedit = "";
    listpageid = "";
    editmultiple = false;
    optionalView = "";
    saveAsTemplate = "";
    activeRow = 0;
    sdiNotesLoaded = false;
    activeKeyid = "";
    scrollBarWidth = 0;
    ddAjaxCache = {};
    ddAjaxElementCache = {};
    ddAjaxElementLastCallSql = {};
    allowKeyid1Search = false;
    releasesMade = false;
    unreleasesMade = false;
    templateSelectorEnabled = false;
    phraseLookupPage = "CRL_Phrase2Lookup";
    addParent = false;
    ajaxPackage = "com.softwarepoint.dym.ajaxrequest";
    layoutStyle = "lv7";
    applyTemplateWorkItem = "";
    simpleTemplateMode = "";
    parentFieldsChanged = [];

    this.msg_lockedby = sapphire.translate("Locked by");
    this.msg_mandatory_field_not_filled = sapphire.translate("Mandatory field not filled.");
    this.msg_no_list_page_defined = sapphire.translate("No list page defined.");
    this.msg_you_have_unsaved_modifications_continue = sapphire.translate("You have unsaved modifications. Do you want to continue?");
    this.msg_do_you_want_to_delete_selected_items = sapphire.translate("Do you want to delete selected item(s)?");
    this.msg_select_template = sapphire.translate("Select template");
    this.msg_invalid_number = sapphire.translate("Invalid number");
    this.msg_number_is_over_maximum = sapphire.translate("Number is over maximum.");
    this.msg_save_first = sapphire.translate("Save first.");
    this.title_attachments = sapphire.translate("Attachments");
    this.msg_page_reload_error = sapphire.translate("Error in page reload");
    this.msg_page_reload_warning = sapphire.translate("Page reload warning: some data was not reloaded correctly.");
    this.msg_dataentry_page_not_defined = sapphire.translate("Data entry page is not defined.");
    this.msg_reload_timeout = sapphire.translate("Reload timeout");
    this.msg_ping_timeout = sapphire.translate("Server is not responding. The connection may be broken. Refresh the page.");
    this.msg_select_row_first = sapphire.translate("Select row(s) first.");
    this.msg_save_notes = sapphire.translate("Save notes");
    this.msg_sdc_not_defined = sapphire.translate("SDC not defined.");
    this.msg_sdi_not_found = sapphire.translate("Item was not found with given key, or you do not have access right to it.");
    this.msg_all_data_will_be_saved_proceed = sapphire.translate("All data will be saved. Proceed?");
    //this.msg_link_field_is_empty = sapphire.translate("Link field is empty");
    this.title_ok = sapphire.translate("OK");
    this.title_save = sapphire.translate("Save");
    this.title_cancel = sapphire.translate("Cancel");
    this.title_navigator = sapphire.translate("Navigator");
    this.title_refresh = sapphire.translate("Refresh");
    this.title_number_of_items = sapphire.translate("Number of items");
    this.title_close = sapphire.translate("Close");
    this.title_phrase_lookup = sapphire.translate("Phrase lookup");
    this.title_dataentry = sapphire.translate("Data entry");
    this.title_reviewed_by = sapphire.translate("Reviewed by");

    sapphire.events.attachEvent(window, "resize", function () {
        clearTimeout(resizeTimer);
        resizeTimer = setTimeout(function () {
            self.updateMaintDivHeight();
        }, 100);
    });

    /**
     * Initialize browser-dependent scrollbar width.
     *
     * @returns {number} width in pixels
     */
    function initScrollBarWidth() {
        var $outer = $('<div>').css({visibility: 'hidden', width: 100, overflow: 'scroll'}).appendTo('body'),
            widthWithScroll = $('<div>').css({width: '100%'}).appendTo($outer).outerWidth();
        $outer.remove();
        return 100 - widthWithScroll;
    }

    /**
     * Get browser-dependent scrollbar width in pixels.
     *
     * @returns {number}
     */
    this.getScrollBarWidth = function () {
        return scrollBarWidth;
    };

    /**
     * Get ajax package.
     *
     * @returns {string} ajax function package
     */
    this.getAjaxPackage = function () {
        return ajaxPackage;
    };

    /**
     * Set layout style (lv7 or lv71).
     *
     * @param layoutStyleIn
     */
    this.setLayoutStyle = function (layoutStyleIn) {
        layoutStyle = layoutStyleIn;
    };

    /**
     * Get layout style (lv7 or lv71).
     *
     * @returns {string} ajax function package
     */
    this.getLayoutStyle = function () {
        return layoutStyle;
    };

    this.pingServer = function () {
        sapphire.ajax.callClass(ajaxPackage + ".PingServer",
            "dynamicmaint.pingServerCB", {}, true);

        pingInProgress = setTimeout(checkPingOK, 10000);
    };

    /**
     * Callback function for pingServer.
     */
    this.pingServerCB = function () {
        clearTimeout(pingInProgress);
        setTimeout(self.pingServer, 60000);
    };

    /**
     * Initializes page variables. The call is generated as part of the JSP page and is called when page is opened for the first time.
     *
     * @param {Object} pageConfig - the page type configuration + url parameters
     */
    this.init = function (pageConfig) {
        //sdcidIn, keyid1allIn, keyid2allIn, keyid3allIn, firstfieldaddIn, firstfieldeditIn, listpageidIn, optionalViewIn, saveastemplateIn, templateIdIn, showNavigationButtons, toolbarDisplayStyle, versionNavigationIn, allowKeyid1SearchIn, parentLinkIdIn, addParentIn, buttonRulesIn, templateSelectorEnabledIn, titleIn, phraseLookupPageIn
        var elementConfig,
            elementtype,
            elementid,
            elementFunc,
            showNavigationButtons,
            navigatorMode,
            toolbarConfig;

        defaultmode = pageConfig.defaultmode || "";
        pageMode = pageConfig.mode.toLowerCase();
        sdcid = pageConfig.sdcid || "";
        keyid1All = pageConfig.keyid1 || "";
        keyid2all = pageConfig.keyid2 || "";
        keyid3all = pageConfig.keyid3 || "";
        secondaryKeyid1 = pageConfig.secondarykeyid1 || "";
        secondaryKeyid2 = pageConfig.secondarykeyid2 || "";
        secondaryKeyid3 = pageConfig.secondarykeyid3 || "";
        firstfieldadd = pageConfig.firstfieldadd || "";
        firstfieldedit = pageConfig.firstfieldedit || "";
        listpageid = pageConfig.returntolistpage || "";
        optionalView = pageConfig.optionalview || "";
        saveAsTemplate = pageConfig.saveastemplate || "";
        toolbarConfig = pageConfig.toolbar;
        if (toolbarConfig) {
            showNavigationButtons = pageConfig.toolbar.shownavigationbuttons || "N";
            versionNavigation = pageConfig.toolbar.versionnavigation || "N";
        } else {
            showNavigationButtons = "N";
            versionNavigation = "N";
        }
        allowKeyid1Search = pageConfig.allowkeyid1search || "Y";
        parentlinkid = pageConfig.parent.parentlinkfield || "";
        addParent = ((pageConfig.parent.useparent === "Y" || pageConfig.parent.useparent === undefined) && pageConfig.parent.addparent === "Y");
        templateid = pageConfig.templateid || "";
        templateSelectorEnabled = (pageConfig.templateselector.enable === "Y");
        phraseLookupPage = pageConfig.phraselookup || "";
        keyColumns = pageConfig.keycolumns || "";
        parentKeyColumns = pageConfig.parentkeycolumns || "";
        if (pageConfig.templateselector) {
            templateLookupPage = pageConfig.templateselector.lookuppage || "";
            templateLookupTitle = pageConfig.templateselector.title || dynamicmaint.msg_select_template;
        }
        applyTemplateWorkItem = pageConfig.templateselector.applytemplateworkitems || "Y";
        simpleTemplateMode = pageConfig.templateselector.usesimpletemplate || "Y";
        layoutStyle = pageConfig.layoutstyle || "lv7";

        if (keyid1All === "") {
            pageMode = "add";
        }
        if (editmultiple) {
            activeKeyid = "###";
        }

        for (elementid in formConfig) {
            if (formConfig.hasOwnProperty(elementid)) {
                elementConfig = formConfig[elementid];
                elementtype = elementConfig.type;
                elementFunc = window[elementConfig.jsfunc];

                if (elementtype === "form") {
                    elementFunc.initForm();
                }
            }
        }

        scrollBarWidth = initScrollBarWidth();

        //true if we are in navigator; otherwise false
        navigatorMode = (parent.navigatorframe !== undefined);

        toolbarFunc = new DYM.Toolbar(showNavigationButtons, editmultiple, navigatorMode, (pageConfig.toolbardisplaystyle || ""), (versionNavigation === "Y"), pageConfig.buttons, (pageConfig.pagetitle || ""), sdcid);
        toolbarFunc.displayVCR();
        if (navigatorMode) {
            toolbarFunc.hideNavigatorButtons();
        }

        originalEsigMode = getButtonEsigMode("save");
        if (originalEsigMode === null) {
            originalEsigMode = "N";
        }

        self.pingServer();
    };

    /**
     * Is this a multi-SDI edit page?
     *
     * @returns {boolean} true or false
     */
    this.isMultiEdit = function () {
        return editmultiple;
    };

    /**
     * Is the form in "save as template" mode?
     *
     * @returns {boolean}
     */
    this.isSaveAsTemplate = function () {
        return saveAsTemplate === "Y";
    };

    /**
     * Is template selector enabled?
     *
     * @returns {boolean}
     */
    this.isTemplateSelectorEnabled = function () {
        return templateSelectorEnabled;
    };

    /**
     * Is in add parent mode?
     *
     * @returns {boolean}
     */
    this.isAddParent = function() {
        return addParent;
    };

    /**
     * Return config value of "allow keyid1 search". Default is true.
     *
     * @returns {boolean}
     */
    this.checkAllowKeyid1Search = function () {
        return allowKeyid1Search;
    };

    this.getKeyColumns = function () {
        return keyColumns;
    };


    this.getParentKeyColumns = function () {
        return parentKeyColumns;
    };

    //noinspection JSUnusedGlobalSymbols
    /**
     * Add element configuration collection to formConfig object. This function is called when the page is loaded.
     *
     * @param {string} elementid - element id
     * @param {object} props - property collection
     */
    this.addFormConfig = function (elementid, props) {
        var elementType;

        formConfig[elementid] = props;
        elementType = props.type;
        if (elementType === "multimaint") {
            editmultiple = true;
            multimaintElementId = elementid;
        }
    };

    /**
     * Add a new grid handler to handler cache.
     *
     * @param {string} handlerid - handler id
     * @param {GridHandler} handler - handler object
     */
    this.addGridHandler = function (handlerid, handler) {
        gridhandlers[handlerid] = handler;
    };

    /**
     * Returns a grid handler object from handler cache.
     *
     * @param {string} handlerid - handler id
     * @returns {GridHandler} grid handler
     */
    this.getGridHandler = function (handlerid) {
        return gridhandlers[handlerid];
    };

    /**
     * Save the field that has focus.
     *
     * @param {string} focusFieldIdIn - the focus field's id
     */
    this.setFocusFieldId = function (focusFieldIdIn) {
        focusFieldId = focusFieldIdIn;
    };

    /**
     * Returns active row. If the page is in form mode, the row is always 0. In multimaint mode, this
     * is the row that has been clicked; the information of the row is shown on the form/grid elements below.
     * The row is basically the rownum in the "primary" dataset that is updated.
     *
     * @returns {number}
     */
    this.getActiveRow = function () {
        return activeRow;
    };

    /**
     * Sets active row number (=the one that is selected from multimaint grid).
     *
     * @param {number} activeRowIn - the new active row.
     */
    this.setActiveRow = function (activeRowIn) {
        activeRow = activeRowIn;
    };

    /**
     * Set active keyid (the one selected from multimaint grid).
     *
     * @param {string} keyid - active key id
     */
    this.setActiveKeyid = function (keyid) {
        activeKeyid = keyid;
    };

    /**
     * Return active keyid. It is the one that is selected from multimaint grid.
     *
     * @returns {string} - active keyid
     */
    this.getActiveKeyid = function () {
        return activeKeyid;
    };

    /**
     * Set active SDI. This is done when user returns from dataentry or navigator. This is NOT the active
     * row that was clicked on multimaint grid.
     *
     * @param {string} activesdi - active SDI
     */
    this.setActiveSDI = function (activesdi) {
        var temp,
            arr;

        if (editmultiple) {
            window[self.getFormConfig("dynamicmultimaint").jsfunc].setSelectedIds(activesdi);
        }
        else {
            if (activesdi.indexOf(";") !== -1) {
                temp = activesdi.split(";");
                activesdi = temp[0];
            }
            if (activesdi !== null && activesdi !== "" && keyid1All.indexOf(activesdi) !== -1) {
                keyid1Selected = activesdi;
            }
            else {
                arr = keyid1All.split(";");
                keyid1Selected = arr[0];
            }
        }

        if (listpageid === "") {
            listpageid = decodeURIComponent(sapphire.cookie.getCookieCrumb("dynamicmaintlistpage"));
        }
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
        formData.setFormData(datasource, rownum, fieldid, value);
    };

    /**
     * Set new value to a field.
     *
     * @param {string} datasource
     * @param {number} rownum
     * @param {string} fieldid
     * @param {string} value
     * @param {boolean=} markChanged - if true, mark data changed. Default is true.
     */
    this.setChangedData = function (datasource, rownum, fieldid, value, markChanged) {
        formData.setChangedData(datasource, rownum, fieldid, value);
        if (markChanged === undefined || markChanged) {
            self.setDataChanged(true);
        }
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
        formData.setChangedDataByRowId(datasource, rowid, fieldid, value);
        self.setDataChanged(true);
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
        return formData.getFormValue(fieldid, datasource, rownum);
    };

    this.deleteRow = function (datasourceId, rowid, removeCompletely) {
        formData.deleteRow(datasourceId, rowid, removeCompletely, false);
    };

    /**
     * Set value to primary form and display it, if the field is visible.
     *
     * @param {string} fieldid - field id
     * @param {string} value - new value
     * @param {string=} datasource - datasource (default is primary)
     * @param {number=} rownum - row number in data table (default is active row, usually 0)
     * @param {boolean=} isreference - if this is a reference update from parent, then true (only when updating parent values), default = false
     */
    this.setFormValue = function (fieldid, value, datasource, rownum, isreference) {

        var formfieldid,
            field,
            refRownum,
            refField,
            arrRefRownum,
            i;

        if (datasource === undefined) {
            datasource = "primary";
        }
        if (rownum === undefined) {
            rownum = activeRow;
        }
        if (isreference === undefined) {
            isreference = false;
        }

        formfieldid = fieldid;

        if (fieldid.startsWith("pr0_")) {
            fieldid = fieldid.substring(4);
        }
        else {
            if (editmultiple && datasource === "primary" || datasource === "parent") {
                formfieldid = "mm" + rownum + "_" + fieldid;
            }
            else {
                formfieldid = (datasource === "primary" || datasource === "parent" ? "pr" : datasource) + rownum + "_" + fieldid;
            }
        }

        if (formData.updateValue(datasource, rownum, fieldid, value)) {
            self.setDataChanged(true);
        }

        field = document.getElementById(formfieldid);
        if (field) {
            var eventFired = false;
            //field is visible, so let's update the value
            if (field.tagName === "SPAN") {
                field.innerHTML = value;
            }
            else if (field.type === "checkbox") {
                field.checked = (value === "Y");
                sapphire.events.fireEvent(field, "onchange");
                eventFired = true;
            }
            else {
                field.value = value;
            }
            if (!eventFired && field.onchange) { //note that readonly fields do not have this event
                sapphire.events.fireEvent(field, "onchange");
            }
        }

        if (!isreference) {
            if (editmultiple && datasource === "parent") {
                arrRefRownum = self.findPrimaryRowsWithSameParent(rownum);
                for (i = 0; i < arrRefRownum.length; i = i + 1) {
                    self.setFormValue(fieldid, value, datasource, arrRefRownum[i], true);
                }
            }
        }
    };

    //noinspection JSUnusedGlobalSymbols
    /**
     * Set value to grid element.
     *
     * @param {string} elementid - element id
     * @param {string} fieldid - field id
     * @param {number} rownum - row number
     * @param {string|number} value - the value to be updated;
     */
    this.setGridValue = function (elementid, fieldid, rownum, value) {
        var field = document.getElementById(elementid + rownum + "_" + fieldid);
        if (field) {
            field.value = value;
            sapphire.events.fireEvent(field, "onchange");
        }
    };

    /**
     * Return element configuration.
     *
     * @param {string=} elementid - the element id. If empty, return the whole configuration object.
     * @returns {object|string|undefined} element data collection
     */
    this.getFormConfig = function (elementid) {
        var retval;
        if (elementid === undefined) {
            retval = formConfig;
        }
        else {
            retval = formConfig[elementid];
        }
        return retval;
    };

    /**
     * Return form data collection.
     *
     * @param {string=} elementid - the data collection. If this is empty, return full form data collection.
     * @returns {object|Array|undefined} form or element data collection.
     */
    this.getFormData = function (elementid) {
        return formData.getFormData(elementid);
    };

    /**
     * Returns SDC id.
     *
     * @returns {string} SDC id
     */
    this.getSdcid = function () {
        return sdcid;
    };

    /**
     * Return keyid1 that is active.
     *
     * Note that on form mode, only one SDI is active; in grid mode, the active keyid1 may vary depending on which multimaint row has focus.
     *
     * @returns {string} keyid1
     */
    this.getKeyid1 = function () {
        var retval;
        if (!editmultiple) {
            retval = keyid1Selected;
        } else {
            retval = keyid1All;
        }
        return retval;
    };

    /**
     * Return keyid2 that is active.
     *
     * Note that on form mode, only one SDI is active; in grid mode, the active keyid1 may vary depending on which multimaint row has focus.
     *
     * @returns {string} keyid2
     */
    this.getKeyid2 = function () {
        var retval;
        if (!editmultiple) {
            retval = keyid2Selected;
        } else {
            retval = keyid2all;
        }
        return retval;
    };

    /**
     * Return keyid3 that is active.
     *
     * Note that on form mode, only one SDI is active; in grid mode, the active keyid1 may vary depending on which multimaint row has focus.
     *
     * @returns {string} keyid3
     */
    this.getKeyid3 = function () {
        var retval;
        if (!editmultiple) {
            retval = keyid3Selected;
        } else {
            retval = keyid3all;
        }
        return retval;
    };


    /**
     * Get selected keyid1, or keyid1|keyid2, or keyid1|keyid2|keyid3.
     *
     * @returns {string}
     */
    this.getSelectedIds = function () {
        var retval;
        if (!editmultiple) {
            retval = keyid1Selected;
            if (keyid2Selected !== "") {
                retval += "|" + keyid2Selected;
            }
            if (keyid3Selected !== "") {
                retval += "|" + keyid3Selected;
            }
        } else {
            retval = window[self.getFormConfig("dynamicmultimaint").jsfunc].getSelectedIds();
        }
        return retval;
    };

    /**
     * Set selected keyid1 (the active one on single SDI maintenance form).
     *
     * @param {string} keyid - selected keyid1, or keyid1|keyid2, or keyid1|keyid2|keyid3.
     */
    this.setSelectedKeyid = function (keyid) {
        var arrKeyid;

        arrKeyid = keyid.split("|");
        keyid1Selected = arrKeyid[0];
        if (arrKeyid.length > 1) {
            keyid2Selected = arrKeyid[1];
        } else {
            keyid2Selected = "";
        }
        if (arrKeyid.length > 2) {
            keyid3Selected = arrKeyid[2];
        } else {
            keyid3Selected = "";
        }

    };


    /**
     * Get Selected Column Values
     * This function is for compatibility with LV Maintenance Page framework
     *
     * @param sColumnId  separated list of column values, separated with column delimiter
     * @param sRowDelim  row delimiter
     * @param sColDelim  column delimiter
     */
    this.getSelectedColumnValue = function(sColumnId, sRowDelim, sColDelim) {

        var val;
        var iLength;
        var saCols;
        var iIndex;

        if (typeof (sColDelim) == 'undefined') {
            sColDelim = ';';
        }
        if (typeof (sRowDelim) == 'undefined') {
            sRowDelim = '%3B';
        }

        var retval = '';

        if (!editmultiple) {
            saCols = sColumnId.toLowerCase().split(';');
            iLength = saCols.length;
            for (iIndex = 0; iIndex < iLength; iIndex++) {
                if (saCols[iIndex] == 'keyid1') {
                    retval = appendString(retval, keyid1Selected, sColDelim);
                }
                else if (saCols[iIndex] == 'keyid2') {
                    retval = appendString(retval, keyid2Selected, sColDelim);
                }
                else if (saCols[iIndex] == 'keyid3') {
                    retval = appendString(retval, keyid3Selected, sColDelim);
                }
                else {
                    val = dynamicmaint.getFormValue(saCols[iIndex]);
                    if (val === undefined) {
                        val = "";
                    }
                    retval = appendString(retval, val , sColDelim);
                }
            }
        }
        else {
            throw new Error("Not implemented for multimaint");
            //retval = window[self.getFormConfig("dynamicmultimaint").jsfunc].getSelectedColumnValue();
        }
        return retval.replaceAll( '#blank#', '' );
    };

    function appendString(sString, sAppend, sDelim) {
        if (sString.length == 0) {
            return sAppend.length > 0 ? sAppend : '#blank#';
        }
        else {
            if (sString == '#blank#') {
                sString = '';
            }
            return sString + sDelim + sAppend;
        }
    }



    /**
     * Returns list page id where we can return to.
     *
     * @returns {string} list page id
     */
    this.getListpageid = function () {
        return listpageid;
    };

    /**
     * Returns page mode (add, edit, view, locked, auditview).
     *
     * @returns {string} page mode.
     */
    this.getPageMode = function () {
        return pageMode;
    };

    /**
     * Sets the internal value if data is saved. If true, Save button is enabled.
     *
     * @param {boolean|null} isChanged - true or false
     */
    this.setDataChanged = function (isChanged) {
        if (isChanged === null) {
            isChanged = true;
        }

        if (isChanged) {
            dataChanged = true;
            toolbarFunc.disableButton('save', false);
            toolbarFunc.setSavePending(true);
        }
        else {
            dataChanged = false;
            toolbarFunc.disableButton('save', true);
            toolbarFunc.setSavePending(false);
        }
    };

    /**
     * Validate fields.
     *
     * @param {string} datasourceIn - element id
     * @param {Array} fields - fields to be validated
     */
    function validate(datasourceIn, fields) {
        var i,
            columnid,
            validationString,
            datasource,
            datarows,
            numrows,
            mandatory,
            col,
            columnType,
            rownum,
            errorMsg,
            tempMsg;

        errorMsg = "";

        if (fields === undefined) {
            fields = [];
        }
        for (i = 0; i < fields.length; i++) {
            columnid = fields[i].columnid;
            validationString = fields[i].validation;
            datasource = datasourceIn;
            if (datasource === undefined) {
                datasource = fields[i].datasource;
            }
            if (datasource === undefined) {
                datasource = "primary";
            }
            datarows = formData.getFormData(datasource);
            if (datarows === undefined) {
                datarows = [];
            }
            numrows = datarows.length;
            if (datasource === "primary") {
                if (self.isMultiEdit()) {
                    datasource = "mm";
                } else {
                    datasource = "pr";
                }
            }

            mandatory = fields[i].mandatory;
            columnType = fields[i].columntype;
            if (columnType !== "readonly" && columnType !== "hidden") {
                for (rownum = 0; rownum < numrows; rownum += 1) {

                    col = document.getElementById(datasource + String(rownum) + "_" + columnid);
                    if (col && col.style.display !== "none") { //hidden by rule
                        if (mandatory === "Y" && col.value === "") {
                            col.className = "validationfail";
                            col.focus();
                            errorMsg += self.msg_mandatory_field_not_filled + "\n";
                        } else if (validationString !== undefined && validationString !== "") {
                            tempMsg = validateField(datasource + String(rownum) + "_" + columnid, validationString, col, mandatory === "Y");
                            if (tempMsg.indexOf("|") !== -1) {
                                col.className = "validationfail";
                                col.focus();
                                errorMsg += tempMsg.substring(tempMsg.indexOf("|") + 1) + "\n";
                            }
                        }
                    }
                }
            }

        }
        return errorMsg;
    }

    /**
     * Do validations and return false if something failed, otherwise true
     *
     * @return {Boolean} - true if all ok, otherwise false
     */
    this.preSave = function () {
        var validationOK,
            elementid,
            fields,
            datasource,
            tempMsg,
            errorMsg;

        validationOK = true;

        errorMsg = "";

        for (elementid in formConfig) {
            if (formConfig.hasOwnProperty(elementid)) {
                fields = formConfig[elementid].columns;
                datasource = formConfig[elementid].datasource;
                if (fields !== undefined) {
                    errorMsg += validate(datasource, fields);
                }

                //validate multimaint detail fields
                if (formConfig[elementid].detailcollection !== undefined && formConfig[elementid].detailcollection.detailcolumns !== undefined) {
                    fields = formConfig[elementid].detailcollection.detailcolumns;
                    datasource = formConfig[elementid].detailcollection.detailcollectionitem;
                    if (datasource === undefined || datasource === "") {
                        datasource = "many2many";
                    }

                    errorMsg += validate(datasource, fields);
                }

            }
        }

        if (errorMsg !== "") {
            sapphire.alert(errorMsg);
            validationOK = false;
        }

        //check that all SDINotes fields are closed
        if (validationOK && $(".gwt-TextArea").length > 0) {
            validationOK = false;
            sapphire.alert(self.msg_save_notes);
        }

        return validationOK;
    };

    /**
     * Returns configuration value telling if entered results should be released.
     *
     * @return {string} "Y" or "N"
     */
    function doReleaseOnSave() {
        var retval,
            elementConfig;

        retval = "N";
        elementConfig = self.getFormConfig("dynamicdatasetgrid");
        if (elementConfig !== undefined) {
            retval = elementConfig.releaseonsave;
        }
        return retval;
    }

    function applyWorkItem() {
        var retval,
            element,
            elements,
            elementConfig;

        retval = "Y";
        elements = self.getFormConfig();
        for (element in elements) {
            if (elements.hasOwnProperty(element)) {
                elementConfig = elements[element];
                if (elementConfig.type === "multimaint") {
                    retval = elementConfig.detailcollection.applyworkitem || "Y";
                } else if (elementConfig.type === "grid") {
                    retval = elementConfig.applyworkitem || "Y";
                }
            }
        }

        return retval;
    }




    /**
     * This function is called if save operation takes more than 55 seconds.
     */
    function checkReloadOK() {
        var bodyElem;

        bodyElem = document.getElementById("pagebody");
        if (!bodyElem) {
            bodyElem = document.getElementById("layoutbody");
        }

        hideProcessingDiv();
        sapphire.ui.modalCover.remove("dynamicmaint_modalcover", bodyElem);
        self.showMessage("Information", "Reload", self.msg_reload_timeout, true, 0);
    }

    function checkPingOK() {
        self.showMessage("Information", "Ping", self.msg_ping_timeout, true, 0);
    }

    /**
     * Save data to database.
     *
     * Data is saved by submitting "savedata" form.
     *
     * @param {number=} newItemCount - number of items
     */
    this.save = function (newItemCount) {
        var clearedFormData,
            bodyElem,
            modalCover,
            saveForm;

        if (!self.preSave()) {
            return;
        }

        if (newItemCount === undefined) {
            newItemCount = 1;
        }

        clearedFormData = formData.getClearedFormData();

        if (typeof(fileElement) != 'undefined') {
            clearedFormData.attachment = fileElement.data;
        } else if (typeof(sapphire.page.getTop().fileElement) != 'undefined') {
            clearedFormData.attachment = sapphire.page.getTop().fileElement.data;
        }
        //the SDINote component save only works correctly in standalone mode
        //if (document.getElementById("sdinotes") && window.sdiNotes) {
        //    clearedFormData.sdinotes = top.sdiNotes.getUnsavedJSONString();
        //}


        bodyElem = document.getElementById("pagebody");
        if (!bodyElem) {
            bodyElem = document.getElementById("layoutbody");
        }
        modalCover = sapphire.ui.modalCover.create("dynamicmaint_modalcover", bodyElem, 10);
        sapphire.ui.modalCover.show(modalCover);
        showProcessingDiv();

        saveForm = document.forms["savedata"];

        saveForm.formdata.value = JSON.stringify(clearedFormData);
        saveForm.esigreason.value = esigreason;
        saveForm.auditactivity.value = auditactivity;
        saveForm.auditsignedflag.value = auditsignedflag;
        saveForm.auditactivity.value = auditactivity;
        saveForm.newitemcount.value = newItemCount;
        saveForm.releaseonsave.value = doReleaseOnSave();
        saveForm.applyworkitem.value = applyWorkItem();
        saveForm.applytemplateworkitem.value = applyTemplateWorkItem;
        saveForm.pageid.value = sapphire.page.name;
        saveForm.submit();
    };

    //noinspection JSUnusedGlobalSymbols
    /**
     * Callback function to be called after saving data.
     *
     * @param {string} returncode - return code (OK or FAILURE)
     * @param {string} msg - in case of failure, message to be shown
     * @param {string} newkeyid1 - primary keyid1(s) that have been saved
     * @param {string} newkeyid2 - primary keyid2(s) that have been saved
     * @param {string} newkeyid3 - primary keyid3(s) that have been saved
     */
    this.saveCallback = function (returncode, msg, newkeyid1, newkeyid2, newkeyid3) {
        var i,
            bodyElem,
            newkeyid1Arr,
            newkeyid2Arr,
            newkeyid3Arr;

        bodyElem = document.getElementById("pagebody");
        if (!bodyElem) {
            bodyElem = document.getElementById("layoutbody");
        }

        if (returncode !== "OK" && returncode !== "WARNING") {
            hideProcessingDiv();
            sapphire.ui.modalCover.remove("dynamicmaint_modalcover", bodyElem);
            self.showMessage("Information", "Save", msg, true, 0);
            return;
        }

        dataChanged = false;
        pageMode = "edit";
        esigreason = "";
        auditsignedflag = "";
        auditactivity = "";

        if (newkeyid1.indexOf(";") !== -1 && !editmultiple) {
            keyid1All = newkeyid1;
            keyid1Selected = (newkeyid1.split(";"))[0];
            if (newkeyid2 !== null && newkeyid2 !== "") {
                keyid2all = newkeyid2;
                keyid2Selected = (newkeyid2.split(";"))[0];
            }
            else {
                keyid2all = "";
                keyid2Selected = "";
            }
            if (newkeyid3 !== null && newkeyid3 !== "") {
                keyid3all = newkeyid3;
                keyid3Selected = (newkeyid3.split(";"))[0];
            }
            else {
                keyid3all = "";
                keyid3Selected = "";
            }
            self.clearRset();
            if (self.openOptionalView()) {
                return;
            }
        }

        if (newkeyid1 !== undefined && newkeyid1 !== "" && newkeyid1 !== keyid1Selected) {
            newkeyid1Arr = newkeyid1.split(";");
            for (i = 0; i < newkeyid1Arr.length; i++) {
                if (keyid1All.indexOf(newkeyid1Arr[i]) === -1) {
                    if (keyid1All !== "") {
                        keyid1All += ";";
                    }
                    keyid1All += newkeyid1Arr[i];
                    keyid1Selected = newkeyid1Arr[i];
                }
            }
        }

        if (newkeyid2 !== undefined && newkeyid2 !== "" && newkeyid2 !== keyid2Selected) {
            newkeyid2Arr = newkeyid2.split(";");
            for (i = 0; i < newkeyid2Arr.length; i++) {
                if (keyid2all.indexOf(newkeyid2Arr[i]) === -1) {
                    if (keyid2all !== "") {
                        keyid2all += ";";
                    }
                    keyid2all += newkeyid2Arr[i];
                    keyid2Selected = newkeyid2Arr[i];
                }
            }
        }

        if (newkeyid3 !== undefined && newkeyid3 !== "" && newkeyid3 !== keyid3Selected) {
            newkeyid3Arr = newkeyid3.split(";");
            for (i = 0; i < newkeyid3Arr.length; i++) {
                if (keyid3all.indexOf(newkeyid3Arr[i]) === -1) {
                    if (keyid3all !== "") {
                        keyid3all += ";";
                    }
                    keyid3all += newkeyid3Arr[i];
                    keyid3Selected = newkeyid3Arr[i];
                }
            }
        }

        formData.clear();
        //clear ajax cache - if data was changed, all sql queries must be performed again
        ddAjaxCache = {};

        self.reload();
        self.refreshNavigatorList();
    };

    /**
     * Clears form data and sets form to add mode.
     */
    this.clear = function () {
        var elementid,
            elementType,
            elementFunc,
            elementConfig,
            gridType;



        if (dataChanged && !confirm(self.msg_you_have_unsaved_modifications_continue)) {
            return;
        }

        formData.clear();
        self.clearRset();
        pageMode = "add";
        dataChanged = false;
        keyid1Selected = "*";
        keyid1All = "";
        keyid2all = "";
        keyid3all = "";

        for (elementid in formConfig) {
            if (formConfig.hasOwnProperty(elementid)) {
                elementConfig = formConfig[elementid];
                elementType = elementConfig.type;
                gridType = elementConfig.gridtype;
                elementFunc = window[elementConfig.jsfunc];

                if (elementType === "grid") {
                    elementFunc.clearTable();
                }

            }
        }
        if (typeof(fileElement) != 'undefined') {
            fileElement.keyid1 = '';
            fileElement.refresh('attachment', true);
        } else if (typeof(sapphire.page.getTop().fileElement) != 'undefined') {
            sapphire.page.getTop().fileElement.keyid1 = '';
            sapphire.page.getTop().fileElement.refresh('attachment', true);
        }
        self.addPrimaryRow();
    };

    this.addOneOrManyPrimaryRows = function () {

        if (event !== undefined && event.ctrlKey) {
            sapphire.ui.dialog.prompt("How many new rows", "Copies", "1", "sapphire.page.getTop().dynamicmaint.addOneOrManyPrimaryRows_Cb", true);

        }
        else {
            self.addPrimaryRow();
        }

    }

    this.addOneOrManyPrimaryRows_Cb = function (prompt, numCopies) {

        self.addPrimaryRow(undefined, undefined, numCopies);

    }


    /**
     * If we are in multiedit mode, add a new row to primary dataset and repaint multimaint element.
     * @param {boolean=} useparent, if true, activate the parent adding functionality
     * @param {number=} primaryrow, if null and useparent = true, then adds a new parent
     * and links it to the new primary. If not null, link the primary to already created parent
     * @param {number=} numCopies number of copies to add, default = 1
     */
    this.addPrimaryRow = function (useparent, primaryrow, numCopies) {
        var primaryIndex,
            parentIndex,
            parentId,
            addparent,
            keyCols,
            parentKeyId1,
            parentKeyCol1,
            elementConfig,
            fields,
            defaultvalue,
            datasource,
            fieldId,
            i,
            row,
            j;
        if (useparent === undefined) {
            useparent = self.isAddParent();
        }

        if (numCopies === undefined) {
            numCopies = 1;
        }

        addparent = false;

        for (j = 0; j < numCopies; j = j + 1) {
            primaryIndex = formData.addEmptyRow("primary");
            if (editmultiple && useparent) {



                if (primaryrow === undefined) {
                    parentIndex = formData.addEmptyRow("parent");
                    parentId = "parent" + parentIndex;
                    addparent = true;
                    formData.setFormData("parent", parentIndex, "__parent", parentId);
                    formData.setFormData("parent", parentIndex, "__firstprimaryrow", "pr" + primaryIndex);
                }
                else {
                    parentId = self.getFormValue("__parent", "primary", primaryrow);
                    parentIndex = parentId.substring(6);
                    keyCols = (self.getParentKeyColumns() ? self.getParentKeyColumns().split(";") : "");

                    parentKeyCol1 = keyCols[0];
                    parentKeyId1 = self.getFormValue(parentKeyCol1, "parent", parentIndex);

                    self.setFormValue(parentlinkid, parentKeyId1, "primary", primaryIndex );
                    //formData.setFormData("primary", primaryIndex, parentlinkid, parentKeyId1);


                }

                formData.setFormData("primary", primaryIndex, "__parent", parentId);
            }

            if (editmultiple) {
                elementConfig = dynamicmaint.getFormConfig(multimaintElementId);
                fields = elementConfig.columns;

                for (i = 0; i < fields.length; i = i + 1) {
                    fieldId = fields[i].columnid;
                    defaultvalue = fields[i].defaultvalue;
                    datasource = fields[i].datasource;
                    row = primaryIndex;
                    if (defaultvalue !== undefined && defaultvalue !== "") {

                        if (datasource === "parent") {
                            //find the correct parent row for this row
                            row = self.findParentRow(row);
                        }
                        dynamicmaint.setChangedData(datasource, row, fieldId, defaultvalue, true);

                    }
                }
            }
        }


        self.repaint(false);
        self.setDataChanged(true);
    };




    /**
     * Update all grid elements' widths.
     */
    this.updateGridWidths = function () {
        var elementid,
            elementType,
            elementFunc;

        for (elementid in formConfig) {
            if (formConfig.hasOwnProperty(elementid)) {
                elementType = formConfig[elementid].type;
                elementFunc = window[formConfig[elementid].jsfunc];
                if (elementType === "grid" || elementType === "datasetgrid") {
                    elementFunc.resizeGridWidth();
                    elementFunc.resizeGridHeight();
                }
                if (elementType === "multimaint") {
                    elementFunc.resizeGrid();
                }
            }
        }
    };

    this.updateMaintDivHeight = function () {
        var maintDiv,
            availableHeight;

        maintDiv = document.getElementById('maint_div');
        availableHeight = (window.innerHeight || document.body.clientHeight);
        availableHeight -= dd_getOffsetTop(maintDiv);
        availableHeight -= 20; // status bar height
        //maintDiv.style.height = availableHeight + "px";

        try {
            if (top.sdiNotes) {
                $(".search_maintable").css({"height": "", "overflow": "visible"});
                top.sdiNotes.refresh();
            }
        } catch (err) {
        }
    };

    /**
     * Initialize SDI Notes element.
     */
    function initSDINotes() {
        var j,
            elems2,
            src;

        if (!top.sdiNotes) {
            setTimeout(initSDINotes, 1000);
            return;
        }

        $(".search_maintable").css({"height": "", "overflow": "visible"});

        elems2 = document.getElementsByTagName("img");
        for (j = 0; j < elems2.length; j++) {
            if (elems2[j].className === 'gwt-Image' && (elems2[j].src.endsWith("WEB-CORE/imageref/finance_business_and_trade/office/notes/16/note_add.png"))) {
                /*
                 sapphire.events.attachEvent(elems2[j], "onclick", function() {
                 if (pageMode === "add") {
                 sapphire.alert(self.msg_save_first);
                 top.sdiNotes.clearNotes();
                 }
                 });
                 */

                //sapphire.events.attachEvent(elems2[j], "onclick", self.setDataChanged);
            }
        }

        //kill the panel showing "no notes" message
        /*
         $.each($(".gwt-HTML"), function (i, divObj) {
         var z = $(divObj).css('z-index');
         if (z === "1000" || z === 1000) {
         $(divObj).css("display", "none");
         updateGridWidths();
         }
         });
         */

        //add event that closes the notes element
        $.each($(".gwt-Image"), function (i, imgObj) {
            src = $(imgObj).prop('src');
            if (src.endsWith("WEB-CORE/elements/advancedsearch/images/opensearchbar.gif")) {
                $(imgObj).on("click", self.hideNotes);
            }
        });

    }

    this.hideNotes = function () {
        if ($(".gwt-TextArea").length > 0) {
            sapphire.alert(self.msg_save_notes);
            return;
        }

        $("#sdinotes").css({"display": "none"});
        $("#sdinotes_expand").css("display", "block");
        $("#notesdiv").css({"overflow-y": "hidden"});
        $(".search_maintable").css({"height": "", "overflow": "none"});
        /*
         if (formData["sdinotes"] !== undefined && formData["sdinotes"].length > 0) {
         $("#notespresent").html("<!--suppress ALL --><img src='WEB-CORE/imageref/basic_application_icons/text_and_documents/documents/16/document_view.png'>");
         } else {
         $("#notespresent").html("");
         }
         */
        self.updateGridWidths();
    };

    /**
     * Refresh SDI Notes.
     */
    function refreshSDINotes() {
        var keyid1,
            keyid2,
            keyid3,
            sdiNotesFunc,
            sdiNotesDiv,
            keyCols;

        keyid1 = self.getKeyid1();
        if (keyid1 === "*") {
            keyid1 = "";
        }
        if (keyid1.indexOf(";") !== -1) {
            keyid1 = activeKeyid;
        }

        sdiNotesFunc = top.sdiNotes;
        sdiNotesDiv = document.getElementById("sdinotes");

        if (!sdiNotesFunc || !sdiNotesDiv || sdiNotesDiv.innerHTML === "" || sdiNotesDiv.innerHTML === "<div></div>") {
            setTimeout(refreshSDINotes, 500);
            return;
        }

        if (!sdiNotesLoaded) {
            initSDINotes();
        }
        sdiNotesLoaded = true;

        if (keyid1.indexOf(";") === -1 && keyid1 !== "") {
            keyCols = (self.getKeyColumns() ? self.getKeyColumns().split(";") : "");
            if (keyCols.length > 2) {
                keyid3 = self.getFormValue(keyCols[2], "primary", self.getActiveRow());
            } else {
                keyid3 = "";
            }
            if (keyCols.length > 1) {
                keyid2 = self.getFormValue(keyCols[1], "primary", self.getActiveRow());
            } else {
                keyid2 = "";
            }
            //top.sdiNotes.clearNotes();
            sdiNotesFunc.clearUnsavedNotes();
            sdiNotesFunc.setCurrentSDI(sdcid, keyid1, keyid2, keyid3);
            sdiNotesFunc.loadPrimaryNotes(sdcid, keyid1, keyid2, keyid3);
            self.updateGridWidths();
        }
        else {
            sdiNotesFunc.clearNotes();
            sdiNotesFunc.clearUnsavedNotes();
            sdiNotesFunc.refresh();
        }
    }

    //noinspection JSUnusedGlobalSymbols
    /**
     * Show SDI Notes panel.
     */
    this.showNotes = function () {
        $("#sdinotes_expand").css("display", "none");
        $("#sdinotes").css({"display": "block"});
        $(".search_maintable").css({"height": "", "overflow": "visible"});
        refreshSDINotes();
        self.updateGridWidths();
    };

    /**
     * This function is overridden by custom configuration.
     */
    this.postClear = function () {
    };

    /**
     * This function is overridden by custom configuration.
     */
    this.postLoad = function () {
    };

    /**
     * Repaints form elements (dynamicmaint, dynamicmultimaint, dynamicgrid and dynamicdatasetgrid).
     * The function loops each element and repaints the element separately.
     *
     * @param {boolean} ignoreMultimaint - if true, multimaint element is not updated.
     */
    this.repaint = function (ignoreMultimaint) {
        var elementid,
            sdiNotesDiv,
            firstFieldElement,
            elementFunc,
            elementConfig,
            elementType,
            gridType,
            sdidataitemData,
            sdiworkitemData,
            hasResults,
            versionField,
            maxVersion,
            currentCurrentversion,
            versionStatus,
            thisVersion,
            editForm,
            i;

        for (elementid in formConfig) {
            if (formConfig.hasOwnProperty(elementid)) {
                elementConfig = formConfig[elementid];
                elementType = elementConfig.type;
                gridType = elementConfig.gridtype;
                elementFunc = window[elementConfig.jsfunc];

                if (elementType === "form") {
                    elementFunc.repaintForm();
                }

                if (elementType === "grid") {
                    if (elementConfig.linktype.startsWith("ajax:")) {
                        loadAjaxData(elementConfig.linktype, elementFunc);
                    } else {
                        elementFunc.repaintGrid(elementid);
                    }
                }

                if (elementType === "datasetgrid") {
                    elementFunc.repaintDatasetGrid(null);
                }

                if (elementType === "multimaint" && !ignoreMultimaint) {
                    elementFunc.repaintGrid();
                }

                if (elementType === "innerpage") {
                    elementFunc.setDirty();
                    elementFunc.repaintElement();
                }
                if (elementType === "attachment") {
                    elementFunc.repaintElement(keyid1Selected, keyid2Selected, keyid3Selected);
                }
            }
        }

        //repaint sdinotes if necessary
        sdiNotesDiv = document.getElementById("sdinotes");
        if (sdiNotesDiv && sdiNotesDiv.style.display !== "none") {
            try {
                refreshSDINotes();
            } catch (err) { //the SDINotes div was probably loaded partially - let's retry
                setTimeout(refreshSDINotes, 500);
            }
        }

        if (document.getElementById("dd_div").style.display !== "none") {
            document.getElementById("dd_div").style.display = "none";
        }

        if (!ignoreMultimaint) {
            if (pageMode === "add") {
                firstFieldElement = document.getElementById(firstfieldadd);
                if (!firstFieldElement) {
                    firstFieldElement = document.getElementById("pr0_" + firstfieldadd);
                }
            }
            else if (pageMode === "edit") {
                firstFieldElement = document.getElementById(firstfieldedit);
                if (!firstFieldElement) {
                    firstFieldElement = document.getElementById("pr0_" + firstfieldedit);
                }
            }

            //Do not move cursor to first free element on multi-maintenance grid, since the field is
            //the field where to enter test id. That field may be hidden, and setting focus to it
            //will make the header unsynchronize its position with the underlying table.
            //Need to resolve this later.
            if ((!firstFieldElement || firstFieldElement.type === "hidden" || firstFieldElement.tabIndex <= 0) && !editmultiple) {
                editForm = document.getElementById("sdiedit");
                for (i = 0; i < editForm.length; i++) {
                    if (!editForm[i].readonly && editForm[i].type !== "hidden" && editForm[i].disabled !== true && editForm[i].style.display !== 'none' && editForm[i].tabIndex > 0) {
                        editForm[i].focus();
                        break;
                    }
                }
            }

            if (firstFieldElement && firstFieldElement.type !== "hidden" && firstFieldElement.tabIndex > 0) {
                firstFieldElement.focus();
            }
        }

        function updateAdvancedToolbar() {

            var toolbar = $("#advancedtoolbar");
            if (toolbar.children().length > 0)  {

                //update itemindex/number of items text
                maxVersion = Number(formData.getFormValue("__maxversion", "primary", 0));
                currentCurrentversion = Number(formData.getFormValue("__currentversion", "primary", 0));
                versionStatus = formData.getFormValue("versionstatus", "primary", 0);
                thisVersion = 1;
                if (versionNavigation === "Y" && !isNaN(maxVersion)) {
                    versionField = keyColumns.split(";")[1];
                    thisVersion = Number(formData.getFormValue(versionField, "primary", 0));
                    toolbarFunc.updateToolbarVersionNumber(thisVersion, maxVersion, currentCurrentversion, versionStatus);
                }
                else {
                    toolbarFunc.updateToolbarSelectedItem(keyid1All, keyid1Selected, pageMode);
                }

                toolbarFunc.updateTitle(keyid1Selected, keyid2Selected, keyid3Selected, pageMode);

                self.refreshAttachments();

                if (!ignoreMultimaint) {
                    if (pageMode !== "add") {
                        toolbarFunc.disableButton('save', true);
                    }
                    else {
                        toolbarFunc.disableButton('save', false);
                    }
                    toolbarFunc.setSavePending(false);
                    dataChanged = false;

                    sdidataitemData = formData.getFormData("sdidataitem");
                    sdiworkitemData = formData.getFormData("sdiworkitem");
                    hasResults = (sdidataitemData !== undefined && sdidataitemData.length > 0) || (sdiworkitemData !== undefined && sdiworkitemData.length > 0);

                    toolbarFunc.showHideButtons(keyid1All, keyid1Selected, thisVersion, maxVersion, pageMode, hasResults);

                    setButtonEsigMode(originalEsigMode, "save");
                    self.setReleasesMade(false);
                    self.setUnreleasesMade(false);
                }
            } else {
                setTimeout(function () {
                    updateAdvancedToolbar();
                }, 100);
            }

        }



        updateAdvancedToolbar();


        if (typeof(window["userNotify"]) === "function") {
            try {
                eval("userNotify()");
            } catch (err) {
            }
        }

        if (pageMode === "add") {
            self.postClear();
        } else {
            self.postLoad();
        }

    };

    //noinspection JSUnusedGlobalSymbols
    /**
     * Template has been selected, reload form.
     *
     * @param {string} templateidSelected - selected template
     */
    this.templateSelected = function (templateidSelected) {
        templateid = templateidSelected;
        if (templateid === "") {
            self.clear();
        } else {
            self.reload();
        }
    };

    //noinspection JSUnusedGlobalSymbols
    /**
     * Calls ajax that loads template list.
     */
    this.openTemplateList = function () {
        var props;

        if (templateLookupPage !== undefined && templateLookupPage !== "") {
            self.openTemplateListCB();
        } else {
            props = {
                "pageid": sapphire.page.name
            };
            sapphire.ajax.callClass(ajaxPackage + ".GetTemplateList",
                "dynamicmaint.openTemplateListCB", props);
        }

    };

    //noinspection JSUnusedGlobalSymbols
    /**
     * Open list of templates in a prompt window.
     *
     * @param {[]=} templateList
     */
    this.openTemplateListCB = function (templateList) {
        var i,
            html,
            btnOk,
            btnCancel,
            buttons,
            dialog,
            cellDiv,
            olupd,
            lookupTable;

        btnOk = self.title_ok;
        btnCancel = self.title_cancel;
        buttons = {};
        //sapphire.ui.dialog.close(top.sapphire.ui.dialog.dialogCount-1)

        if (templateList === undefined) { //use DYM dialog to show dynamic lookup
            buttons[btnOk] = "dynamicmaint.templateSelected(document.getElementById('templateselector0_templateselector').value);DYM.Dialog.close();";
            buttons[btnCancel] = "DYM.Dialog.close();";

            html = "<table><tr><td>" + templateLookupTitle + "</td><td><div id='templateselectordiv'></div></td></tr></table>";
            dialog = new DYM.Dialog();
            dialog.open(document.body, 400, 200, templateLookupTitle, html, buttons);

            cellDiv = document.getElementById("templateselectordiv");
            olupd = window["oLUPD_templateselector_templateselector"];

            columnManager.init(0, "templateselector", "templateselector");
            lookupTable = columnManager.lookupColumnObj("templateselector", "", 20, false, false, true, templateLookupPage, "templateselector", 1, true, undefined, olupd.columns);
            cellDiv.appendChild(lookupTable);
            document.getElementById("templateselector0_templateselector").focus();

        } else { //use standard dialog to show dropdown list
            buttons[btnOk] = "dynamicmaint.templateSelected(document.getElementById('templateselector0_templateselector').value);dynamicmaint.hideErrorDiv();";
            buttons[btnCancel] = "dynamicmaint.hideErrorDiv();";

            html = "<table>";
            html += "<tr>";
            html += "<td>" + templateLookupTitle + "</td><td><select id='templateselector0_templateselector'>";
            html += "<option value=''></option>";
            for (i = 0; i < templateList.length; i++) {
                html += "<option value='" + templateList[i].templateid + "'>" + templateList[i].templateid + "</option>";
            }
            html += "</select></td>";
            html += "</tr>";
            html += "</table>";

            //noinspection JSCheckFunctionSignatures
            sapphire.ui.dialog.create(300, 120, templateLookupTitle, html, buttons, true, true, true);
            setTimeout(function () {
                document.getElementById("templateselector0_templateselector").focus();
            }, 500);
        }

    };

    /**
     * Refreshes a dropdown list when the content depends on other data on the form.
     * (This may be used only when data is fetched with dropdown sql.)
     * The actual refresh is done with callback function.
     *
     * @param {string} elementid - dropdown element id
     * @param {string=} dropdownsql - dropdown sql (optional)
     * @param {string=} datasource - element data collection id (optional)
     * @param {number=} datarow - data row number (optional)
     * @param {string=} selectedValue - the active value
     * @param {string|undefined} translate - translate (Y/N)
     */
    this.refreshDropdownList = function (elementid, dropdownsql, datasource, datarow, selectedValue, translate) {
        var i,
            element,
            columnid,
            idPrefix,
            numPart,
            lastChar,
            elementConfig,
            fields,
            fieldid,
            formelementid,
            datacollection,
            props;

        element = document.getElementById(elementid);
        if (!element) {
            return;
        }

        if (translate === undefined || translate.length === 0) {
            translate = sapphire.util.dom.getAttribute(element, "translate");
            if (translate === undefined) {
                translate = "N";
            }
        }

        columnid = elementid;

        if (datarow === undefined) {
            datarow = 0;
            if ((elementid.startsWith("pr") || elementid.startsWith("mm")) && elementid.indexOf("_") !== -1) {
                datasource = "primary";
                datarow = Number(elementid.substring(2, elementid.indexOf("_")));
                columnid = elementid.substring(elementid.indexOf("_") + 1);
            }
            else {
                idPrefix = elementid.substring(0, elementid.indexOf("_"));
                numPart = "";
                lastChar = idPrefix.substring(idPrefix.length - 1, idPrefix.length);
                while (!isNaN(Number(lastChar))) {
                    numPart = lastChar + numPart;
                    idPrefix = idPrefix.substring(0, idPrefix.length - 1);
                    lastChar = idPrefix.substring(idPrefix.length - 1, idPrefix.length);
                }
                datarow = Number(numPart);
                datasource = idPrefix;
                columnid = elementid.substring(elementid.indexOf("_") + 1);
            }
        }
        if (datasource === "mm") {
            datasource = "primary";
        }

        //If dropdownsql is not defined, we need to get it from formconfig. Unfortunately we need to go through all fields.
        if (dropdownsql === undefined || datasource === undefined) {
            for (formelementid in formConfig) {
                if (formConfig.hasOwnProperty(formelementid)) {
                    elementConfig = formConfig[formelementid];
                    fields = elementConfig.columns;

                    if (fields !== undefined) {
                        for (i = 0; i < fields.length; i++) {
                            fieldid = fields[i].columnid;
                            if (fieldid === columnid) {
                                dropdownsql = fields[i].dropdownsql;
                                if (fields[i].datasource !== undefined) {
                                    datasource = fields[i].datasource;
                                }
                                break;
                            }
                        }
                        if (dropdownsql !== undefined) {
                            break;
                        }
                    }
                }
            }
        }

        if (formData.getFormData(datasource) !== undefined) {
            datacollection = formData.getFormData(datasource)[datarow];
        }
        if (formData.getFormData("parent") !== undefined && formData.getFormData("parent").length > 0) {
            dropdownsql = self.replaceVar(dropdownsql, datacollection, formData.getFormData("parent")[0]);
        } else {
            dropdownsql = self.replaceVar(dropdownsql, datacollection);
        }

        ddAjaxElementLastCallSql[elementid] = dropdownsql;

        if (ddAjaxCache[dropdownsql] === undefined) { //data is fetched for the first time
            ddAjaxCache[dropdownsql] = [];
            ddAjaxCache[dropdownsql][0] = "(loading)";
            ddAjaxCache[dropdownsql][1] = elementid;
            ddAjaxElementCache[elementid] = [];

            props = {
                "dropdownsql": dropdownsql,
                "elementid": elementid,
                "selectedvalue": selectedValue,
                "pageid": sapphire.page.name,
                "translate": translate
            };
            sapphire.ajax.callClass(ajaxPackage + ".GetOptionList",
                "dynamicmaint.refreshDropdownListCallback", props);

        }
        else if (ddAjaxCache[dropdownsql][0] === "(loading)") { //data is currently being fetched - add current element to cache
            ddAjaxElementCache[ddAjaxCache[dropdownsql][1]].push({
                "elementid": elementid,
                "selectedvalue": selectedValue
            });
        }
        else { //data has been fetched previously and cached
            self.refreshDropdownListCallback(ddAjaxCache[dropdownsql], elementid, selectedValue, dropdownsql);
        }

    };

    /**
     * Callback function for refreshDropdownList(). Actually updates the list (if list element) or updates the dropdown content list.
     *
     * @param {Array} optionlist - option list as string
     * @param {string} elementid - dropdown list element (SELECT) id
     * @param {string} selectedValue - value that should be selected
     */
    this.refreshDropdownListCallback = function (optionlist, elementid, selectedValue, dropdownsql) {
        var i,
            listelement,
            colvalue,
            coldisplayvalue,
            cachedSql,
            cachedElement,
            cachedElementValue,
            doTranslate,
            option,
            originalValue;

        listelement = document.getElementById(elementid);
        if (!listelement) {
            return;
        }

        if (typeof dropdownsql === "object") {
            dropdownsql = dropdownsql.dropdownsql;
        }

        originalValue = listelement.value;
        if ((selectedValue === undefined || selectedValue === "") && originalValue !== undefined && originalValue !== "") {
            selectedValue = originalValue;
        }

        for (cachedSql in ddAjaxCache) {
            if (ddAjaxCache.hasOwnProperty(cachedSql)) {
                if (ddAjaxCache[cachedSql][1] === elementid && cachedSql === dropdownsql) {
                    ddAjaxCache[cachedSql] = optionlist;
                    break;
                }
            }
        }

        if (ddAjaxElementCache[elementid] !== undefined) {
            for (i = 0; i < ddAjaxElementCache[elementid].length; i++) {
                cachedElement = ddAjaxElementCache[elementid][i].elementid;
                cachedElementValue = ddAjaxElementCache[elementid][i].selectedvalue;
                if (cachedElement !== elementid) {
                    self.refreshDropdownListCallback(optionlist, cachedElement, cachedElementValue, dropdownsql);
                }
            }
            delete ddAjaxElementCache[elementid];
        }

        if( ddAjaxElementLastCallSql[elementid] !== dropdownsql) {
            console.log("refreshDropdownListCallback not the latest one called. The response: " + dropdownsql + " the latest in queue:" + ddAjaxElementLastCallSql[elementid]);
            return;
        }

        if (listelement.type === "text") {
            self.loadReftypeDropdownValuesCallback(optionlist, elementid);
        } else {
            listelement.length = 0;
            doTranslate = (sapphire.util.dom.getAttribute(listelement, "translate") === "Y");
            for (i = 0; i < optionlist.length; i++) {
                option = document.createElement("option");
                listelement.add(option);
                colvalue = optionlist[i].key;
                coldisplayvalue = optionlist[i].value;
                if (coldisplayvalue === undefined || coldisplayvalue === "") {
                    coldisplayvalue = colvalue;
                }
                option.value = colvalue;
                option.text = coldisplayvalue;
                if (colvalue === selectedValue) {
                    option.selected = true;
                }
            }

            if (listelement.value !== selectedValue) { //if the value is not in the list, add it
                option = document.createElement("option");
                option.value = selectedValue;
                option.text = "?-" + selectedValue + "-?";
                option.selected = true;
                listelement.add(option);
            }
        }

        clearTimeout(elementResizeTimer);
        elementResizeTimer = setTimeout(function () {
            self.updateGridWidths();
        }, 10);
    };

    /**
     * Loads reftype dropdown list values and passes them to callback function.
     * By default, use dropdownsql. If it is not present, use reftypeid.
     *
     * @param {string} reftypeid - reftype
     * @param {string} dropdownsql - dropdown sql
     * @param {string|undefined} translate - translate (Y/N)
     */
    this.loadDropdownValues = function (reftypeid, dropdownsql, translate) {
        var props;

        if (translate === undefined || translate.length === 0) {
            translate = "N";
        }

        if (dd_dropdownvalues[reftypeid] === undefined) {
            dd_dropdownvalues[reftypeid] = [];
            props = {
                "reftypeid": reftypeid,
                "dropdownsql": dropdownsql,
                "pageid": sapphire.page.name,
                "translate": translate
            };
            sapphire.ajax.callClass(ajaxPackage + ".GetOptionList",
                "dynamicmaint.loadReftypeDropdownValuesCallback", props);
        }
    };

    this.loadSdcDropdownValues = function (paramlistid, paramlistversionid, variantid, paramid, paramtype) {
        var props,
            reftypeid;

        reftypeid = paramlistid + ";" + paramlistversionid + ";" + variantid + ";" + paramid + ";" + paramtype;

        if (dd_dropdownvalues[reftypeid] === undefined) {
            dd_dropdownvalues[reftypeid] = [];
            props = {
                "paramlistid": paramlistid,
                "paramlistversionid": paramlistversionid,
                "variantid": variantid,
                "paramid": paramid,
                "paramtype": paramtype
            };
            sapphire.ajax.callClass(ajaxPackage + ".GetDataSetSDCList",
                "dynamicmaint.loadReftypeDropdownValuesCallback", props);
        }
    };

    /**
     * Updates dropdowncombo values to cache.
     *
     * @param {Array} optionlist - option values
     * @param {string} reftypeid - reference type id
     */
    this.loadReftypeDropdownValuesCallback = function (optionlist, reftypeid) {
        var i;

        dd_dropdownvalues[reftypeid] = [];
        refdisplayvalues[reftypeid] = [];

        for (i = 0; i < optionlist.length; i++) {
            if (optionlist[i].key === "") {
                optionlist[i].key = "(none)";
            }
            dd_dropdownvalues[reftypeid][i] = optionlist[i].key;
            refdisplayvalues[reftypeid][i] = optionlist[i].value;
        }
    };

    /**
     * Returns true if field should be hidden or marked as readonly.
     *
     * The rule is a JavaScript string that is parsed with eval() function.
     * It may contain dynamic parameters such as [s_productid] that are replaced with actual data values.
     *
     * @param {string} rule - rule
     */
    this.evalRule = function (rule) {
        var retval,
            parent,
            primary,
            rowValues,
            columnid,
            attributes,
            i,
            attributeValue,
            attributeDataType;

        //replace values in rule. First collect all values to rowValues object.
        rowValues = {};
        parent = formData.getFormData("parent");
        if (parent !== undefined && parent.length > 0) {
            for (columnid in parent[0]) {
                if (parent[0].hasOwnProperty(columnid)) {
                    rowValues[columnid] = parent[0][columnid];
                }
            }
        }
        primary = formData.getFormData("primary");
        if (primary.length > 0) {
            for (columnid in primary[activeRow]) {
                if (primary[activeRow].hasOwnProperty(columnid)) {
                    rowValues[columnid] = primary[activeRow][columnid];
                }
            }
        }
        attributes = formData.getFormData("attribute");
        for (i = 0; i < attributes.length; i++) {
            /*jslint nomen:true*/
            attributeValue = attributes[i].value__;
            if (attributeValue === undefined) {
                attributeDataType = attributes[i].datatype;
                if (attributeDataType === "S" || attributeDataType === "T") {
                    attributeValue = attributes[i].textvalue;
                }
                else if (attributeDataType === "N" || attributeDataType === "R") { // integer or decimal
                    attributeValue = attributes[i].numericvalue;
                }
                else if (attributeDataType === "D") {
                    attributeValue = attributes[i].datevalue;
                }
                else if (attributeDataType === "C") {
                    attributeValue = attributes[i].clobvalue;
                }
            }

            rowValues[attributes[i].attributeid] = attributeValue;
        }

        if (rule === undefined || rule === "") {
            retval = false;
        }
        else {
            try {
                rule = self.replaceVar(rule, rowValues);
                /*jslint evil:true*/
                retval = eval(rule);
            } catch (err) {
                retval = false;
            }
        }

        return retval;
    };

    /**
     * Replaces each occurrence of [variable] with "variable value".
     *
     * @param {string|undefined} text - text containing variables in brackets, like "'[productid]'=='milk'"
     * @param {object|undefined} data - map containing key/value pairs, like {"productid" : "milk"}
     * @param {object=} data2 - another map containing key/value pairs
     * @return {string} text with replacements, like 'milk'=='milk'
     */
    this.replaceVar = function (text, data, data2) {
        var retval;

        if (text === null || text === "" || text === undefined) {
            return "";
        }
        text = text.replace(/\[currentuser\]/g, sapphire.connection.sysUserId);

        if (data === null || data === undefined) {
            return text;
        }
        return text.replace(/\[(\w*)\]/g, function (m, key) {
            retval = "";
            if (data.hasOwnProperty(key + "__")) {
                retval = data[key + "__"];
            }
            else if (data2 !== undefined && data2.hasOwnProperty(key + "__")) {
                retval = data2[key + "__"];
            }
            else if (data.hasOwnProperty(key)) {
                retval = data[key];
            }
            else if (data2 !== undefined && data2.hasOwnProperty(key)) {
                retval = data2[key];
            }
            return retval;
        });
    };

    //noinspection JSUnusedGlobalSymbols
    /**
     * This is a wrapper function for productEnteredCall to bybass the issue when using fill-down on multimaint mode
     * the productid field is updated after updating the productversionid field which typically contains the call to this function.
     *
     * @param {Object} productidField - product id field
     * @param {Object} productversionidField - product version id field
     * @param {Object} testsetField - test set field
     * @param {string} datasetelementid - the element that shows data sets
     * @param {string} specelementid - the element that shows specifications
     * @param {string=} keyid1 - keyid 1
     * @param {string=} keyid2 - keyid 2
     * @param {string=} keyid3 - keyid 3
     */
    this.productEntered = function (productidField, productversionidField, testsetField, datasetelementid, specelementid, keyid1, keyid2, keyid3) {

        if (editmultiple) {
            window.setTimeout(function () {
                self.productEnteredCall(productidField, productversionidField, testsetField, datasetelementid, specelementid, keyid1, keyid2, keyid3);
            }, 10);
        } else {
            self.productEnteredCall(productidField, productversionidField, testsetField, datasetelementid, specelementid, keyid1, keyid2, keyid3);
        }

    };

    //noinspection JSUnusedGlobalSymbols
    /**
     * This function is called when product or testset is entered or changed. It removes specifications and non-saved tests;
     * then it fetches new specs and tests that are linked to given product (and possible test set).
     *
     * The data is populated with addDatasetsCallback() function.
     *
     * @param {Object} productidField - product id field
     * @param {Object} productversionidField - product version id field
     * @param {Object} testsetField - test set field
     * @param {string} datasetelementid - the element that shows data sets
     * @param {string} specelementid - the element that shows specifications
     * @param {string=} keyid1 - keyid 1
     * @param {string=} keyid2 - keyid 2
     * @param {string=} keyid3 - keyid 3
     */
    this.productEnteredCall = function (productidField, productversionidField, testsetField, datasetelementid, specelementid, keyid1, keyid2, keyid3) {
        var i,
            productid,
            productversionid,
            testsetid,
            testsetFieldId,
            rowids,
            rowid,
            props,
            specData;

        productid = productidField.value;
        productversionid = 1;
        if (productversionidField) {
            productversionid = productversionidField.value;
        }
        testsetid = "";
        testsetFieldId = "";
        if (testsetField) {
            testsetid = testsetField.value;
            testsetFieldId = testsetField.id;
        }

        //first remove unsaved dataset rows
        //if (!editmultiple) {
        //datasetGridFunc = window[self.getFormConfig(datasetelementid).jsfunc];
        rowids = formData.getDatasetRowsByKeyids("sdiworkitem", true, keyid1, keyid2, keyid3);
        formData.removeDatasetRows("sdiworkitem", rowids, "Y");
        if (datasetelementid === "dynamicdatasetgrid") {
            window[self.getFormConfig(datasetelementid).jsfunc].repaintDatasetGrid();
        }
        //}

        //then remove all specs, even the saved ones (don't mark as deleted, because business rule will delete them anyway)
        specData = formData.getFormData("sdispec");
        if (specData !== undefined) {
            for (i = 0; i < specData.length; i++) {
                if ((keyid1 === "*" || keyid1 === "" || keyid1 === undefined || specData[i].keyid1 === keyid1) && (keyid2 === undefined || specData[i].keyid2 === keyid2) && (keyid3 === undefined || specData[i].keyid3 === keyid3)) {

                    specData[i].__rowstatus = "X";

                    //delete row from html table
                    rowid = specData.__rowid;
                    if (document.getElementById(rowid)) {
                        document.getElementById(specelementid).deleteRow(document.getElementById(rowid).rowIndex);
                    }
                }
            }
            formData.setElementData("sdispec", specData);
        }

        props = {
            "mastersdcid": "Product",
            "masterkeyid1": productid,
            "masterkeyid2": productversionid,
            "testsetid": testsetid,
            "testsetidfield": testsetFieldId,
            "elementid": datasetelementid + ((specelementid === undefined || specelementid === "") ? "" : (";" + specelementid)),
            "pageid": sapphire.page.name,
            "ignoreduplicates": "Y",
            "keyid1": keyid1,
            "keyid2": keyid2,
            "keyid3": keyid3
        };
        sapphire.ajax.callClass(ajaxPackage + ".SearchSdidataGroup",
            "dataLoader.addDatasetsCallback", props);
    };

    /**
     * Insert usersequence to rows.
     *
     * @param {Array} datasource - the rows to be updated
     * @param {string} datasourceName - the collection to be queried for maximum usersequence
     * @param {boolean} markAdded  - if true, set row status to "A"
     */
    this.updateUsersequence = function (datasource, datasourceName, markAdded) {
        var i,
            maxrownum,
            maxUsersequence,
            tempUsersequence,
            prevData;

        prevData = formData.getFormData(datasourceName);
        if (prevData === undefined) {
            maxrownum = 0;
        }
        else {
            maxrownum = prevData.length;
        }

        maxUsersequence = 0;
        if (markAdded && prevData !== undefined) {
            for (i = 0; i < prevData.length; i++) {
                if (prevData[i].__rowstatus !== "X") {
                    tempUsersequence = Number(prevData[i].usersequence);
                    if (!isNaN(tempUsersequence) && tempUsersequence > maxUsersequence) {
                        maxUsersequence = tempUsersequence;
                    }
                }
            }
        }

        /*jslint nomen:true*/
        for (i = 0; i < datasource.length; i++) {
            datasource[i].sdcid = sdcid;
            if (markAdded) {
                if (datasource[i].__virtual !== "Y") {
                    datasource[i].__rowstatus = "A";
                }
                maxUsersequence += 1;
                /*jslint nomen:true*/
                datasource[i].usersequence__ = maxUsersequence;
                datasource[i].usersequence = maxUsersequence;
            }
            datasource[i].__rowid = datasourceName + maxrownum;
            maxrownum += 1;
        }
    };

    /**
     * Adds rows from an object array (usually fetched with AJAX) to given data collection.
     *
     * @param {Array} fromArray - source array
     * @param {string} datasourceid - data source id
     */
    this.addRowsToFormData = function (fromArray, datasourceid) {
        formData.addRowsToFormData(fromArray, datasourceid);
    };

    /**
     * Reloads grid data with custom ajax.
     *
     * @param {string} linkType
     * @param {object} elementFunc
     */
    function loadAjaxData(linkType, elementFunc) {
        var ajaxClass,
            propsStr,
            propsArr,
            propId,
            propValue,
            i,
            props;

        props = {};

        ajaxClass = linkType.substring(5, linkType.indexOf("|"));
        propsStr = linkType.substring(linkType.indexOf("|") + 1);
        propsArr = JSON.parse(propsStr);
        for (i = 0; i < propsArr.length; i++) {
            propId = propsArr[i].propertyid;
            propValue = propsArr[i].propertyvalue;
            if (propId !== undefined && propId !== "") {
                if (propValue === undefined) {
                    propValue = "";
                }
                props[propId] = propValue;
            }
        }

        props.sdcid = sdcid;
        props.keyid1 = self.getKeyid1();
        props.keyid2 = self.getKeyid2();
        props.keyid3 = self.getKeyid3();

        if (ajaxClass !== "") {
            sapphire.ajax.callClass(ajaxClass,
                elementFunc.getId() + '.loadDataCallback', props, true);
        }
    }

    /**
     * Return to list page.
     */
    this.cancelAndReturnToList = function () {
        if (listpageid === "") {
            sapphire.alert(self.msg_no_list_page_defined);
        }
        else {
            if(confirmChangesMade()){
                dataChanged = false;
                self.clearRset();
                sapphire.page.navigate(listpageid);
            }
        }
    };

    /**
     * Reload SDI data from the database.
     */
    this.reload = function () {
        var arrKeyid1,
            arrKeyid2,
            arrKeyid3,
            props,
            bodyElem,
            modalCover;

        self.clearRset();

        if (templateid === "") {
            if (keyid1Selected === "") {
                if (keyid1All === "") {
                    self.clear();
                    return;
                }
                arrKeyid1 = keyid1All.split(";");
                keyid1Selected = arrKeyid1[0];
                arrKeyid2 = keyid2all.split(";");
                keyid2Selected = arrKeyid2[0];
                arrKeyid3 = keyid3all.split(";");
                keyid3Selected = arrKeyid3[0];
            }

            if (keyid1Selected === "") {
                self.clear();
                return;
            }
        }

        if (sdcid === "") {
            sapphire.alert(self.msg_sdc_not_defined);
            return;
        }

        if (keyid2Selected === "C") {
            loadWithCurrentVersion = true;
        } else if( loadWithCurrentVersion === true) {
            keyid2Selected = "C";
        }


        props = {
            "sdcid": sdcid,
            "keyid1": (editmultiple ? keyid1All : keyid1Selected),
            "keyid2": (editmultiple ? keyid2all : keyid2Selected),
            "keyid3": (editmultiple ? keyid3all : keyid3Selected),
            "secondarykeyid1": secondaryKeyid1,
            "secondarykeyid2": secondaryKeyid2,
            "secondarykeyid3": secondaryKeyid3,
            "templateid": templateid,
            "simpletemplate": simpleTemplateMode,
            "pageid": sapphire.page.name,
            "mode": pageMode,
            "requestdata": sapphire.page.request.data
        };

        bodyElem = document.getElementById("pagebody");
        if (!bodyElem) {
            bodyElem = document.getElementById("layoutbody");
        }
        modalCover = sapphire.ui.modalCover.create("dynamicmaint_modalcover", bodyElem, 10);
        sapphire.ui.modalCover.show(modalCover);
        showProcessingDiv();

        sapphire.ajax.callClass(ajaxPackage + ".LoadSDI",
            "dynamicmaint.reloadCallback", props);

        reloadInProgress = setTimeout(checkReloadOK, 55000);

        auditactivity = "";
        auditsignedflag = "";
        esigreason = "";
    };

    /**
     * Callback function for data reload. Updates formdata object and rset list.
     *
     * @param {Object} loadedData - form data that was fetched
     * @param {string} returncode - "OK", "ERROR" or "WARNING"
     * @param {string} newLockedby - another user who has locked the primary SDI (or empty string if current user has the lock)
     * @param {string} newRsetid - rset id of current user
     * @param {string} loadedkeyid2 - loaded keyid2 if on versioned SDC and loaded with Current version
     */
    this.reloadCallback = function (loadedData, returncode, newLockedby, newRsetid, loadedkeyid2) {
        var key,
            bodyElem,
            versionStatus;

        clearTimeout(reloadInProgress);

        bodyElem = document.getElementById("pagebody");
        if (!bodyElem) {
            bodyElem = document.getElementById("layoutbody");
        }
        sapphire.ui.modalCover.remove("dynamicmaint_modalcover", bodyElem);
        hideProcessingDiv();

        if (returncode === "ERROR") {
            self.showMessage("ERROR", "ERROR", self.msg_page_reload_error, true, 0);
            return;
        }

        if (returncode === "NOTFOUND") {
            self.showMessage("NOTFOUND", "NOTFOUND", self.msg_sdi_not_found, true, 0);
            if (keyid1All.startsWith(keyid1Selected)) {
                keyid1All = keyid1All.substring(keyid1Selected.length);
                if (keyid1All.startsWith(";")) {
                    keyid1All = keyid1All.substring(1);
                }
            } else {
                keyid1All = keyid1All.replace(";" + keyid1Selected, "");
            }
            keyid1Selected = keyid1All.split(";")[0];
            if (keyid1Selected === "") {
                pageMode = "add";
            } else {
                pageMode = "view";
            }
            //return;
        }

        if (returncode !== "NOTFOUND") {
            for (key in loadedData) {
                if (loadedData.hasOwnProperty(key)) {
                    formData.setElementData(key, loadedData[key]);
                }
            }
            if (templateid !== "") {
                pageMode = "add";
                templateid = "";
            } else {
                /*jslint nomen:true*/
                window.__rsetlist = newRsetid;
            }
        }

        if (returncode === "WARNING") {
            self.showMessage("WARNING", "WARNING", self.msg_page_reload_warning, false, 0);
        }

        if (versionNavigation) {
            versionStatus = formData.getFormValue("versionstatus");
            if (keyid2Selected == "C") {
                keyid2Selected = loadedkeyid2;
                loadWithCurrentVersion = true;
            }
        }

        dataChanged = false;
        self.repaint(false);
    };

    /**
     * Find correct row number for attributes collection.
     *
     * @param {string} keyid1 - keyid 1
     * @param {string} keyid2 - keyid 2
     * @param {string} keyid3 - keyid 3
     * @param {string} fieldId - the field that contains the attribute. Its id should be the attribute id.
     * @param {number} attributeInstance - attribute instance (default is 1).
     * @param {boolean} addNew - if true, the attribute is added to collection, if it is not there already
     * @param {string=} defaultValue - if a new row is added, set this as value
     * @returns {number} the collection row
     */
    this.findAttributeRow = function (keyid1, keyid2, keyid3, fieldId, attributeInstance, addNew, defaultValue) {
        var attributeId,
            i,
            rowNum,
            attributes,
            newAttribute;

        rowNum = -1;

        attributeId = fieldId;
        attributeId = attributeId.replace(/pr\d*_(.*)/, "$1");
        attributeId = attributeId.replace(/mm\d*_(.*)/, "$1");
        attributes = formData.getFormData("attribute");

        if (keyid1 === "*") {
            keyid1 = "[keyid1]";
        }
        if (attributes === undefined) {
            attributes = [];
            formData.setElementData("attribute", attributes);
        }
        for (i = 0; i < attributes.length; i++) {
            if (attributes[i].keyid1 === keyid1 &&
                (attributes[i].keyid2 == keyid2 || attributes[i].keyid2 === undefined || attributes[i].keyid2 === "(null)") &&
                (attributes[i].keyid3 == keyid3 || attributes[i].keyid3 === undefined || attributes[i].keyid3 === "(null)") &&
                attributes[i].attributeid === attributeId &&
                (attributes[i].attributeinstance === String(attributeInstance) || attributes[i].attributeinstance === Number(attributeInstance))) {
                rowNum = i;
                break;
            }
        }
        if (rowNum === -1) {
            rowNum = attributes.length;
            newAttribute = {};
            newAttribute.keyid1 = keyid1;
            newAttribute.keyid2 = keyid2;
            newAttribute.keyid3 = keyid3;
            newAttribute.attributeid = attributeId;
            newAttribute.attributeinstance = attributeInstance;
            /*jslint nomen:true*/
            newAttribute.__rowid = "attribute" + rowNum;
            newAttribute.__rowstatus = addNew || defaultValue !== "" ? "A" : "X";
            if (defaultValue !== undefined) {
                newAttribute.value__ = defaultValue;
            }
            formData.setElementRow("attribute", rowNum, newAttribute);
        }

        return rowNum;
    };

    /**
     * Find correct parent row based on __parent field on primary
     *
     * @param {number} primaryRowNum primary row
     * @returns {number} row number in parent dataset
     */
    this.findParentRow = function (primaryRowNum) {
        var rowNum, parentParentId, parentData, i, primaryParentId, found;

        primaryParentId = formData.getFormValue("__parent", "primary", primaryRowNum);

        parentData = formData.getFormData("parent");
        found = false;

        for (i = 0; i < parentData.length; i = i + 1) {

            parentParentId = parentData[i].__parent;

            if (parentParentId !== undefined && primaryParentId === parentParentId) {
                rowNum = i;
                found = true;
                break;
            }


        }

        if (!found) {
            rowNum = 0;
        }
        return rowNum;


    };

    /**
     * Find primary rows based on __parent field on parent
     *
     * @param primaryRowNum primary row
     * @returns [] row numbers in primary dataset
     */
    this.findPrimaryRowsWithSameParent = function (primaryRowNum) {
        var rowNum, primaryData, parentId, i, primaryParentId, found, arrRowNum;

        parentId = formData.getFormValue("__parent", "parent", primaryRowNum);

        primaryData = formData.getFormData("primary");
        arrRowNum = [];

        for (i = 0; i < primaryData.length; i = i + 1) {
            if (i !== primaryRowNum) {

                primaryParentId = primaryData[i].__parent;

                if (parentId !== undefined && primaryParentId !== undefined && primaryParentId === parentId) {
                    arrRowNum.push(i);
                }
            }


        }


        return arrRowNum;


    };


    /**
     * Check if fields need to be hidden or set to read-only after a value in any field has changed.
     */
    this.repaintChangedFields = function (row, datasource) {
        var formConfig,
            elementid,
            i,
            readonlyrule,
            hiderule,
            elementConfig,
            fields,
            elementIsReadonly,
            elementFunc;

        formConfig = self.getFormConfig();

        for (elementid in formConfig) {
            if (formConfig.hasOwnProperty(elementid)) {
                elementConfig = formConfig[elementid];
                fields = elementConfig.columns;
                if (fields === undefined) {
                    fields = [];
                }
                elementIsReadonly = self.evalRule(elementConfig.readonlyrule);
                for (i = 0; i < fields.length; i++) {
                    readonlyrule = fields[i].readonlyrule;
                    hiderule = fields[i].hiderule;
                    if ((readonlyrule !== undefined && readonlyrule !== "") || (hiderule !== undefined && hiderule !== "")) {
                        elementFunc = window[elementid + "JS"];
                        if (elementFunc && elementFunc.repaintFormField) {
                            elementFunc.repaintFormField(fields[i], elementIsReadonly, true);
                        }
                        if (elementFunc && elementFunc.repaintGridField) {
                            elementFunc.repaintGridField(fields[i], elementIsReadonly, row, datasource);
                        }
                    }
                }
            }
        }
    };

    /*
 * THIS PART IS REQUIRED FOR LV 8.3.0 and 8.3.1, should be removed for DYM 0840
 * START
 */
    function checkRelCols(field) {
        if (sapphire.util.dom.getAttribute(field, "edit") === "lookup") {
            if (field.dataset !== undefined && field.dataset.relcols !== undefined && field.dataset.relvals !== undefined) {
                var relcols = field.dataset.relcols.split(";");
                var oldvals = field.dataset.relvals
                var oldRelvals = oldvals.split(";");
                var relvalsArr = [];
                var oldVal;
                var newVal;
                var relvals;

                relvals = "";
                var oi = (field.id.substr( 0, field.id.indexOf('_') ) + '_');


                for ( var i = 0; i < relcols.length; i++ ){
                    var relcol = relcols[i];
                    oldVal = oldRelvals[i];
                    newVal = "";
                    if ( !field.id.endsWith('_' + relcol)) {
                        // ignore this el
                        var sid = oi + relcol;
                        var f2 = document.getElementById(sid);
                        if (f2 !== null){
                            newVal = f2.value;
                        }
                    } else {
                        newVal = field.value;
                    }
                    if (relvals.length > 0) {
                        relvals = relvals + ";";
                    }
                    relvals = relvals + newVal;
                }
                if (oldvals !== relvals) {
                    field.dataset.relvals = relvals;
                }
            }
        }
    }
    /*
 * END
 */

    /**
     * Run possible validations, save changed value to cache and run show/hide functions
     *
     * @param {Object} field - the element whose value just changed
     * @param {number=} row - the row (if primary, this is 0)
     * @param {string=} datasource - the formData element
     * @param {string=} checkboxY Checked value of checkbox, default "Y"
     * @param {string=} checkboxN Non-checked value of checkbox, default "N"
     * @param {number=} attributeInstance - attribute instance, default is 1
     * @param {boolean=} isCheck - whether the change comes from dynamic lookup utility function to validate dynamic lookups working with DYM
     */
    this.onChange = function (field, row, datasource, checkboxY, checkboxN, attributeInstance, isCheck) {
        var keyid1,
            keyid2,
            keyid3,
            value,
            fieldid,
            attributeid,
            originalRownum;

        fieldid = field.id;
        if (field.type === "checkbox") {
            if (checkboxY === undefined || checkboxY === "") {
                checkboxY = "Y";
            }
            if (checkboxN === undefined || checkboxN === "") {
                checkboxN = "N";
            }
            value = field.checked ? checkboxY : checkboxN;
        }
        else {
            value = field.value;
        }

        if(isCheck === undefined) {
            isCheck = false;
        }

        if (row === undefined) {
            row = self.getActiveRow();
        }

        originalRownum = row;

        if (datasource === undefined && (fieldid.startsWith("pr") || fieldid.startsWith("mm"))) {
            datasource = "primary";
        }

        if (datasource === "parent") {
            //find the correct parent row for this row
            row = self.findParentRow(row);
        }

        if (datasource === "attribute") { //need to find correct row - or create one
            attributeid = fieldid;
            if (attributeInstance === undefined) {
                attributeInstance = 1;
            }
            keyid1 = self.getKeyid1();
            keyid2 = self.getKeyid2();
            keyid3 = self.getKeyid3();
            if (keyid1.split(";", -1).length > originalRownum) {
                keyid1 = keyid1.split(";", -1)[originalRownum];
            }
            if (typeof keyid2 === "string" && keyid2.split(";", -1).length > originalRownum) {
                keyid2 = keyid2.split(";", -1)[originalRownum];
            }
            if (typeof keyid3 === "string" && keyid3.split(";", -1).length > originalRownum) {
                keyid3 = keyid3.split(";", -1)[originalRownum];
            }
            if (keyid1 === "") {
                keyid1 = "[keyid1#" + row + "]";
            }
            if (keyid1 === "*") {
                keyid1 = "[keyid1]";
            }
            row = self.findAttributeRow(keyid1, keyid2, keyid3, attributeid, attributeInstance, true);
            //Just set the changed value to "value" field. Save operation will put that into text, numeric, or date field.
            fieldid = "value";
        }
        else {
            fieldid = fieldid.substring(fieldid.indexOf("_") + 1);
        }

        /*
         * THIS PART IS REQUIRED FOR LV 8.3.0 and 8.3.1, should be removed for DYM 0840
         * START
         */
        if (sapphire.util.dom.getAttribute(field, "edit") === "lookup") {
            window.setTimeout(function () {
                checkRelCols(field)
            }, 10);
        }
        /*
         * END
         */

        //Fix DYM with Dynamic Lookup and not readonly Fields
        if (!isCheck && !field.readOnly && sapphire.util.dom.getAttribute(field, "edit") === "lookup" && (sapphire.util.dom.getAttribute(field, "insuggestmode") === "Y")) {
            window.setTimeout(function () {
                validateDynamicLookupChangeOnReadOnlyFields(value, field, row, datasource, checkboxY, checkboxN, attributeInstance)
            }, 500);
        }

        //special treatment for results -> they are entered to "enteredtext" field but "displayvalue" is shown
        if (datasource === "sdidataitem" && fieldid === "displayvalue") {
            fieldid = "enteredtext";
        }

        formData.setChangedData(datasource, row, fieldid, value);


        if (editmultiple && datasource === "parent" ) {
            changeParentValue(fieldid, value, originalRownum)
        }



        self.repaintChangedFields(row, datasource);
        self.setDataChanged(true);
    };

    /*
     * Utility function to make sure that the dynamic lookup works correctly on fields that are not readonly with DYM
     */
    function validateDynamicLookupChangeOnReadOnlyFields(oldvalue, field, row, datasource, checkboxY, checkboxN, attributeInstance) {

        var currValue;
        
        currValue = field.value;
        if (currValue !== oldvalue) {
            self.onChange(field, row, datasource, checkboxY, checkboxN, attributeInstance, false);
        }
    }


        /**
     * Utility function to change parent value so that it is updated also to
     * other primary rows. Uses a static variable array to keep track of columns already in process
     * so that no recursion is done.
     * @param fieldid Field ID
     * @param value  new Value
     * @param originalRownum The original row where the change has already been made.
     */
    function changeParentValue(fieldid, value, originalRownum) {
        var i, arrRefRownum;

        if (parentFieldsChanged.indexOf(fieldid) < 0) {
            parentFieldsChanged.push(fieldid);

            arrRefRownum = self.findPrimaryRowsWithSameParent(originalRownum);
            for (i = 0; i < arrRefRownum.length; i = i + 1) {
                self.setFormValue(fieldid, value, "parent", arrRefRownum[i], true);
            }

            parentFieldsChanged.splice(parentFieldsChanged.indexOf(fieldid, 1));

        }
    };

    //noinspection JSUnusedGlobalSymbols
    /**
     * Switches between View and Edit mode.
     */
    this.switchViewEditMode = function () {
        if (pageMode === "edit") {
            if (dataChanged) {
                if (!confirm(self.msg_you_have_unsaved_modifications_continue)) {
                    return;
                }
            }
            pageMode = "view";
            self.reload();
        }
        else if (pageMode === "view") {
            pageMode = "edit";
            self.reload();
        }
    };

    /**
     * Has data on form been changed?
     *
     * @returns {boolean} true, if data was changed by user
     */
    this.getChangesMade = function () {
        return dataChanged;
    };

    /**
     * Performs VCR button functionality.
     *
     * @param {string} where - next, prev, first, last
     */
    function moveToSDI(where) {
        var i,
            arrKeyid1,
            index;

        if (keyid1Selected !== "") {

            if (keyid1All === null || keyid1All === "") {
                return;
            }

            if ((pageMode === "add" || pageMode === "edit") && dataChanged) {
                if (!confirm(self.msg_you_have_unsaved_modifications_continue)) {
                    return;
                }
            }

            arrKeyid1 = keyid1All.split(";");
            index = -1;

            if (where === "next") {
                for (i = 0; i < arrKeyid1.length - 1; i++) {
                    if (arrKeyid1[i] === keyid1Selected) {
                        index = i + 1;
                        break;
                    }
                }
            }
            if (where === "prev") {
                for (i = 1; i < arrKeyid1.length; i++) {
                    if (arrKeyid1[i] === keyid1Selected) {
                        index = i - 1;
                        break;
                    }
                }
                if (index === -1 && pageMode === "add" && keyid1All !== "") {
                    index = arrKeyid1.length - 1;
                }
            }
            if (where === "first") {
                index = 0;
            }
            if (where === "last") {
                index = arrKeyid1.length - 1;
            }

            if (index === -1) {
                return;
            }

            if (pageMode === "add" && defaultmode !== "add") {
                pageMode = defaultmode;
            } else if (keyid1All !== "") { // returning back from *2/2 should open the first item in edit mode
                pageMode = "edit";
            }

            keyid1Selected = arrKeyid1[index];
        }

        formData.clear();

        self.clearRset();
        self.clearPreviousRset();
        self.reload();
    }

    /**
     * Loads next SDI to form.
     */
    this.next = function () {
        moveToSDI("next");
    };

    /**
     * Loads previous SDI to form.
     */
    this.prev = function () {
        moveToSDI("prev");
    };

    /**
     * Loads first SDI to form.
     */
    this.first = function () {
        moveToSDI("first");
    };

    /**
     * Loads last SDI to form.
     */
    this.last = function () {
        moveToSDI("last");
    };

    /**
     * Performs VCR button functionality.
     *
     * @param {string} where - next, prev, first, last
     */
    function moveToVersion(where) {
        var versionField,
            maxVersion,
            thisVersion,
            newVersion,
            currentCurrentversion;

        if (keyid1Selected !== "") {

            if (keyid1All === null || keyid1All === "") {
                return;
            }

            if ((pageMode === "add" || pageMode === "edit") && dataChanged) {
                if (!confirm(self.msg_you_have_unsaved_modifications_continue)) {
                    return;
                }
            }

            maxVersion = Number(formData.getFormValue("__maxversion", "primary", 0));
            if (isNaN(maxVersion)) {
                return;
            }
            versionField = keyColumns.split(";")[1];
            thisVersion = Number(formData.getFormValue(versionField, "primary", 0));
            currentCurrentversion = Number(formData.getFormValue("__currentversion", "primary", 0));

            if (where === "next" && thisVersion < maxVersion) {
                newVersion = thisVersion + 1;
            }
            if (where === "prev" && thisVersion > 1) {
                newVersion = thisVersion - 1;
            }
            if (where === "first") {
                newVersion = 1;
            }
            if (where === "last") {
                newVersion = maxVersion;
            }

            if (newVersion === currentCurrentversion) {
                loadWithCurrentVersion = true;
            } else {
                loadWithCurrentVersion = false;

            }

            keyid1All = keyid1Selected;
            //keyid2all = newVersion;
            keyid2Selected = newVersion;
        }

        formData.clear();

        self.clearRset();
        self.clearPreviousRset();
        self.reload();
    }

    /**
     * Loads next SDI version to form.
     */
    this.nextVersion = function () {
        moveToVersion("next");
    };

    /**
     * Loads previous SDI version to form.
     */
    this.prevVersion = function () {
        moveToVersion("prev");
    };

    /**
     * Loads first SDI version to form.
     */
    this.firstVersion = function () {
        moveToVersion("first");
    };

    /**
     * Loads last SDI version to form.
     */
    this.lastVersion = function () {
        moveToVersion("last");
    };

    /**
     * Updates esig reason.
     *
     * @param {string} reason - esig reason entered by user
     * @param {string} operation - esig audit activity
     * @param {string} signedflag  - esig signed flag
     */
    this.setESigReason = function (reason, operation, signedflag) {
        esigreason = reason;
        if (operation !== undefined && operation.length > 0) {
            auditactivity = operation;
        }

        if (signedflag !== undefined && signedflag.length > 0) {
            auditsignedflag = signedflag;
        }

        //set esigreason to submitdata
        var form = document.forms.submitdata;
        if (form) {
            if (form.action_auditreason === undefined) {
                addField(form, "hidden", "action_auditreason", reason, "action_auditreason");
            } else {
                form.action_auditreason.value = reason;
            }

            if (signedflag !== undefined && signedflag.length > 0) {
                if (form.action_auditsignedflag === undefined) {
                    addField(form, "hidden", "action_auditsignedflag", signedflag, "action_auditsignedflag");
                } else {
                    form.action_auditsignedflag.value = signedflag;
                }
            }

            if (operation !== undefined && operation.length > 0) {
                if (form.action_auditactivity === undefined) {
                    addField(form, "hidden", "action_auditactivity", operation, "action_auditactivity");
                } else {
                    form.action_auditactivity.value = operation;
                }
            }

        }
        setEsigReasonIntoExtraProps("submitdata", reason, operation, signedflag)
    };

    function setEsigReasonIntoExtraProps(formName, reason, operation, signedflag){

        var objForm = document.getElementById(formName);

        try{
            if (objForm){

                if (!objForm.__pr_extraprops){
                    addField (objForm, 'hidden', '__pr_extraprops', '', '__pr_extraprops')
                }

                if (objForm.__pr_extraprops.value == ""){
                    objForm.__pr_extraprops.value = "auditreason=" + reason;
                }
                else{
                    //unwind the props
                    var arrProps = new Array();
                    var extraProps = objForm.__pr_extraprops.value;

                    if (extraProps.indexOf(";")>=0){//has more than one name value pair
                        arrProps = extraProps.split(";");
                    }
                    else{
                        arrProps.push(extraProps);
                    }

                    for (var i=0; i<arrProps.length; i++){
                        var prop = arrProps[i];
                        if (prop.indexOf("auditreason")>=0){
                            //got the auditreason
                            arrProps.splice(i,1);
                        }
                    }

                    //replace the auditreason
                    arrProps.push("auditreason=" + reason);

                    //rewind the props
                    extraProps = "";
                    for (var i=0; i<arrProps.length; i++){
                        extraProps += ";" + arrProps[i];
                    }
                    //extraProps = extraProps.substr(1);

                    objForm.__pr_extraprops.value = extraProps;
                }

                if (objForm.__pr_extraprops.value == ""){
                    objForm.__pr_extraprops.value = "auditsignedflag=" + signedflag;
                }
                else{
                    objForm.__pr_extraprops.value = objForm.__pr_extraprops.value + ";auditsignedflag=" + signedflag;
                }
            }
        }
        catch(err){
            top.showMessage(top.exceptionCaughtMsg + " " + err.message);
        }

    }

    /**
     * Handles keyboard event.
     * <list>
     * <li>On shift-space, fill standard phrase to active field.
     * <li>On ctrl-shift-space, open standard phrase register.
     * <li>On readonly fields, digest backspace (it would otherwise send user back to previous page).
     * </list>
     *
     * @param {object} event
     */
    this.keyDown = function (event) {
        var i,
            key,
            isShift,
            isCtrl,
            source,
            tempPhraseEl,
            el,
            activeField;

        if (window.event) {
            key = window.event.keyCode;
            isShift = window.event.shiftKey;
            isCtrl = window.event.ctrlKey;
        } else {
            key = event.which;
            isShift = event.shiftKey;
            isCtrl = event.ctrlKey;
        }

        if (event.srcElement) {
            source = event.srcElement;
        }
        else {
            source = event.target;
        }


        if (key === 46 || key === 8) {  //delete & backspace
            if (source.readOnly && sapphire.util.dom.getAttribute(source, "edit") === "lookup") { //clear lookup
                source.value = "";
                sapphire.ui.util.cancelEvent(event);
                sapphire.events.fireEvent(source, "onchange");
            }
        }

        if (isShift && !source.readOnly && key === 32) { //shift + space loads standard phrase

            if (isCtrl) { //shift + ctrl + space opens phrase register
                activeField = source;

                //We need to create temporary field where the ids are read, and then call
                //ajax when the value of the field changes. Why? Because possible line feed
                //in the phrase text is not filled in correctly when using "accept" function.
                tempPhraseEl = document.getElementById("temp_phrase");
                if (tempPhraseEl) {
                    tempPhraseEl.parentNode.removeChild(tempPhraseEl);
                }

                el = document.createElement("input");
                el.id = "temp_phrase";
                el.type = "hidden";

                sapphire.events.attachEvent(el, "onchange", function () {
                    var arr = el.value.split(";");
                    for (i = 0; i < arr.length; i++) {
                        if (arr[i] !== "") {
                            if (activeField.value !== "") {
                                activeField.value = activeField.value + "\n";
                            }
                            if (activeField.value !== "") {
                                activeField.value = activeField.value + " ";
                            }
                            activeField.value = activeField.value + arr[i];
                            self.loadStandardPhrase(activeField);
                            activeField.blur();
                        }
                    }
                });
                document.getElementById("sdiedit").appendChild(el);

                self.lookupPhrase("temp_phrase");
            }
            else {
                self.loadStandardPhrase(source);
            }
            sapphire.ui.util.cancelEvent(event);

        }

        //typing number or character code fires onchange event
        if (key > 47 && !source.readOnly) {
            self.setDataChanged(true);
        }

    };

    /**
     * Selects part of the text in the field (this is used to highlight the standard phrase that was fetched into the field).
     *
     * @param {object} field - the field
     * @param {number} start - start position
     * @param {number} end - end position
     */
    function createSelection(field, start, end) {
        if (field.createTextRange) {
            var selRange = field.createTextRange();
            selRange.collapse(true);
            selRange.moveStart('character', start);
            selRange.moveEnd('character', end);
            selRange.select();
        }
        else if (field.setSelectionRange) {
            field.setSelectionRange(start, end);
        }
        else if (field.selectionStart) {
            field.selectionStart = start;
            field.selectionEnd = end;
        }
        field.focus();
    }

    /**
     * Marks current rsets to be deleted. The next page that is loaded actually clears the locks.
     *
     * For this to work, we need to have variable "__rsetlist" available.
     * It's currently on the DynamicMain.jsp page.
     */
    this.clearRset = function () {
        sapphire.connection.releaseLock("Y");
    };

    /**
     * Clears the previous rsets that were marked for deletion.
     */
    this.clearPreviousRset = function () {
        var sCookieValue,
            props;

        sCookieValue = sapphire.cookie.getCookieCrumb("rsetlist");
        if (sCookieValue !== null && sCookieValue.length > 0) {
            props = {
                "rsetid": sCookieValue
            };
            sapphire.ajax.callClass(ajaxPackage + ".ReleaseLock",
                "dynamicmaint.clearPreviousRsetCallback", props, true);
        }
    };

    /**
     * Dummy function.
     */
    this.clearPreviousRsetCallback = function () {
        //dummy function
    };

    /**
     * Loads standard phrase using AJAX.
     *
     * @param {object} field - field element to be updated.
     */
    this.loadStandardPhrase = function (field) {
        var props;

        props = {
            "text": field.value,
            "fieldid": field.id
        };
        sapphire.ajax.callClass(ajaxPackage + ".SearchPhrase",
            "dynamicmaint.loadStandardPhraseCallback", props, true, true);
    };

    /**
     * Callback function for loading a standard phrase. Fills the phrase text to active field.
     *
     * @param {string} phraseid - phrase id
     * @param {string} phrasetext - text
     * @param {object} callProps - original function call properties
     */
    this.loadStandardPhraseCallback = function (phraseid, phrasetext, callProps) {
        var oldText,
            numChars,
            numLFs,
            startPos,
            fieldId,
            activeField;

        fieldId = callProps.fieldid;
        activeField = document.getElementById(fieldId);

        oldText = activeField.value;
        numChars = phrasetext.length;
        activeField.value = oldText.substring(0, oldText.length - phraseid.length) + phrasetext;
        //no need to do this - onchange event will take care of maxlength
        //var maxlength = sapphire.util.getAttribute(activeField, "maxlength");
        //if (activeField.value.length > maxlength) {
        //    activeField.value = activeField.value.substring(0, maxlength);
        //}
        numLFs = (oldText.match(/\n/g) || []).length;
        startPos = oldText.length - phraseid.length - numLFs - 1;
        if (oldText.length > 0) {
            startPos += 1;
        }

        sapphire.events.fireEvent(activeField, "onchange");

        createSelection(activeField, startPos, numChars + startPos);
    };

    /**
     * This function is called when a date field is updated. The date is validated using AJAX.
     *
     * @param {Object} field - field element
     * @param {string} dateonly - whether to show date only, or both date and time components (Y/N)
     * @param {string|null} dateformat - date format
     * @param {string} datasource - data source name
     * @param {number} rownum - row number
     * @param {string} columnid - column id
     */
    this.datetimeEntered = function (field, dateonly, dateformat, datasource, rownum, columnid) {
        var value,
            props;

        value = field.value;
        if (value === "") {
            return;
        }
        if (dateformat === null) {
            dateformat = "";
        }
        props = {
            "fieldid": field.id, "value": value, "dateonly": dateonly, "dateformat": dateformat,
            "datasource": datasource, "rownum": rownum, "columnid": columnid
        };
        sapphire.ajax.callClass(ajaxPackage + ".ParseDateTime",
            "dynamicmaint.datetimeEnteredCallback", props);
    };

    /**
     * Put the formatted date value to field.
     *
     * @param {string} fieldid - visible field id
     * @param {string} value - the formatted value
     * @param {string} datasource - data source name
     * @param {number} rownum - row number
     * @param {string} columnid - column id
     */
    this.datetimeEnteredCallback = function (fieldid, value, datasource, rownum, columnid) {
        document.getElementById(fieldid).value = value;
        formData.setChangedData(datasource, rownum, columnid, value);
        if (datasource === "sdidataitem" && columnid === "displayvalue") {
            formData.setChangedData(datasource, rownum, "enteredtext", value);
        }
    };

    /**
     * Save current items and list page into cookie. This must be done when opening navigator or data entry page,
     * because the ids are lost otherwise.
     */
    function setSessionCookie() {
        if (listpageid.startsWith("rc?command=page&page=")) {
            listpageid = listpageid.substring(21);
        }
        sapphire.cookie.setCookieCrumb("dynamicmaintsdcid", encodeURIComponent(sdcid));
        sapphire.cookie.setCookieCrumb("dynamicmaintitems", encodeURIComponent(keyid1All));
        sapphire.cookie.setCookieCrumb("dynamicmaintlistpage", encodeURIComponent(listpageid));
        sapphire.cookie.setCookieCrumb("activesdi", encodeURIComponent(keyid1Selected));
    }

    //noinspection JSUnusedGlobalSymbols
    /**
     * Open navigator using given node.
     *
     * @param {string} navigatorPolicyNode - node in navigator policy
     */
    this.openNavigator = function (navigatorPolicyNode) {
        var returnpageid,
            navigatorframe,
            page,
            cachedSdcid,
            cachedKeyids,
            listpage,
            url;

        //which navigator node to use
        if (navigatorPolicyNode === undefined || navigatorPolicyNode === "") {
            navigatorPolicyNode = "CRL_Sample Comp Custom";
        }

        returnpageid = listpageid;

        if (returnpageid.startsWith("rc?command=page&page=")) {
            returnpageid = returnpageid.substring(21);
        }

        //navigatorframe = parent.parent.navigatorframe; SMR-
        //navigatorframe = top.document.getElementById("navigatorpagelayout");
        navigatorframe = parent.navigatorframe;
        if (!navigatorframe) {
            if (returnpageid === "") {
                sapphire.alert(self.msg_no_list_page_defined);
                return;
            }

            setSessionCookie();
            self.clearRset();

            sapphire.navigator.setTitle(self.title_navigator);
            sapphire.navigator.open(navigatorPolicyNode, returnpageid, sdcid, keyid1All);
        }
        else {
            page = sapphire.page.name;

            cachedSdcid = decodeURIComponent(sapphire.cookie.getCookieCrumb("dynamicmaintsdcid"));
            cachedKeyids = decodeURIComponent(sapphire.cookie.getCookieCrumb("dynamicmaintitems"));
            listpage = decodeURIComponent(sapphire.cookie.getCookieCrumb("dynamicmaintlistpage"));

            if (listpage === "" && returnpageid !== "") {
                listpage = returnpageid;
            }

            if (cachedKeyids.indexOf(self.getKeyid1()) === -1 || cachedSdcid !== sdcid) {
                cachedKeyids = self.getKeyid1();
            }

            url = "rc?command=page&page=" + page +
            "&sdcid=" + sdcid +
            "&keyid1=" + cachedKeyids +
            "&activesdi=" + keyid1Selected +
            "&returntolistpage=" + encodeURIComponent(listpage);
            self.clearRset();
            parent.navigateTo(url, "top");
        }

    };

    /**
     * After saving (and possibly adding new tests), click on Navigator's "refresh" button
     * programmatically to display new and hide deleted tests.
     *
     */
    this.refreshNavigatorList = function () {
        var i,
            navigatorframe,
            refreshButtonTitle,
            arr;

        navigatorframe = parent.parent.navigatorframe;
        if (!navigatorframe) {
            return;
        }

        refreshButtonTitle = self.title_refresh;

        arr = navigatorframe.document.getElementsByTagName("div");
        for (i = 0; i < arr.length; i++) {
            if (arr[i].title === refreshButtonTitle && arr[i].className === 'gwt_toolbar_bg') {
                //the action is disabled for now, because it may refresh wrong node
                //sapphire.events.fireEvent(arr[i], "onclick");
                break;
            }
        }
    };

    /**
     * Shows popup message.
     *
     * @param {string} title - title
     * @param {string} operation - operation title
     * @param {string} message - message
     * @param {boolean} error - is this an error message
     * @param {number} timeInMillis - how many milliseconds the message is visible (0=forever)
     * @param {boolean} decode - should the message be decoded
     */
    this.showMessage = function (title, operation, message, error, timeInMillis, decode) {
        var color,
            bgColor,
            html;

        if (timeInMillis === undefined) {
            if (error) {
                timeInMillis = 0;
            }
            else {
                timeInMillis = 1000;
            }
        }

        if (decode === undefined) {
            decode = false;
        }

        if (decode) {
            message = decodeURIComponent(message);
        }

        color = "green";
        bgColor = "#c8ffc8";

        if (error) {
            color = "red";
            bgColor = "#FAEBD7";
        }

        html = "";
        html += "    <table width='600px' border=0 cellpadding=2 cellspacing=0 id='__ruleErrorTable'>";
        html += "        <tr>";
        html += "            <td style='border:1px solid " + color + ";background:" + bgColor + ";' valign='top'>";
        html += "            <table cellpadding=2 cellspacing=0 border=0 width='100%'>";
        html += "                <tr><td valign='top'><span style='color:" + color + ";font-weight:bold;'> " + title + " </span></td>";

        html += "            </tr>";
        html += "            </table>";
        html += "        </td></tr>";

        html += "        <tr><td style='border:1px solid " + color + ";background:white;height:120px;' valign='top'>";
        html += "            <div style='width:594px;height:100%;overflow:auto;'>";
        html += "            <table cellpadding=2 cellspacing=0 border=0 width='100%'>";
        html += "                <tr><td valign='top' NOWRAP><span style='color:" + color + ";font-weight:bold;'>" + operation + "</span></td>";
        html += "                    <td valign='top'>" + message + "</td></tr>";
        html += "            </table>";
        html += "            </div>";
        html += "        </td></tr>";
        html += "    </table>";

        if (timeInMillis > 0) {
            setTimeout(function () {
                self.hideErrorDiv();
            }, timeInMillis);
        }

        //width 624, height 180, title, html, buttons {}, resizable true, showInnerContainer false, modal true, padding 0
        //noinspection JSCheckFunctionSignatures
        sapphire.ui.dialog.create(624, 180, title, html, {}, true, false, true, 0);
    };

    /**
     * Hides error div.
     */
    this.hideErrorDiv = function () {
        var dialognum;

        dialognum = top.sapphire.ui.dialog.dialogCount - 1;
        sapphire.ui.dialog.close(dialognum);
    };

    //noinspection JSUnusedGlobalSymbols
    /**
     * Opens data entry page. The page is opened to active window and thus the DynamicMaint page is closed.
     *
     * @param {string=} dataentrypage - data entry page id. If not defined, use "DataEntry".
     */
    this.openDataEntry = function (dataentrypage) {
        var activekeyid1,
            returnpage;

        //Horrible things happen when we navigate away in navigator frame. A large blank area appears between the
        //navigator toolbar and the data entry grid. We could use "top.navigateTo" but that would lose
        //the focus from the navigator view. Or we could use "parent.navigatorframe.navigateTo()" function
        //which works correctly - but when we return to the form, it opens incorrectly.
        if (parent.navigatorframe) {
            return;
        }

        if (dataentrypage === undefined || dataentrypage === "") {
            dataentrypage = "DataEntry";
        }

        if (!dataentrypage.startsWith("rc?command")) {
            dataentrypage = "rc?command=page&page=" + dataentrypage;
        }

        activekeyid1 = keyid1Selected;
        if (editmultiple) {
            activekeyid1 = window[self.getFormConfig("dynamicmultimaint").jsfunc].getSelectedIds();
        }
        if (activekeyid1 === "" || activekeyid1 === "*") {
            if (editmultiple) {
                sapphire.alert(self.msg_select_row_first);
            }
            else {
                sapphire.alert(self.msg_save_first);
            }
            return;
        }

        returnpage = encodeURIComponent("rc?command=page&page=" + sapphire.page.name +
        "&keyid1=" + keyid1All +
        "&activesdi=" + activekeyid1 +
        "&mode=" + pageMode +
        "&returntolistpage=" + encodeURIComponent(listpageid));

        self.clearRset();

        navigateTo(dataentrypage +
        '&sdcid=' + sdcid +
        '&keyid1=' + activekeyid1 +
        '&returntolistpage=' + returnpage);
    };

    /**
     * Opens "optional" view (defined in page configuration): In form mode, open grid view, and vice versa.
     *
     * @returns {boolean} false if optional view is not defined (and page cannot be opened), otherwise true
     */
    this.openOptionalView = function () {
        if (optionalView === null || optionalView === "") {
            return false;
        }

        self.clearRset();
        navigateTo(optionalView +
        '&sdcid=' + sdcid +
        '&keyid1=' + keyid1All +
        '&returntolistpage=' + encodeURIComponent(listpageid) +
        '&activesdi=' + keyid1Selected +
        '&mode=' + pageMode);
        return true;
    };

    //noinspection JSUnusedGlobalSymbols
    /**
     * Asks how many samples should be added. The number may not exceed maxItemCount (if not provided, default value is 100).
     *
     * @param {number=} maxItemCount
     */
    this.saveMultiple = function (maxItemCount) {
        var dialogObject = sapphire.ui.dialog.prompt(self.title_number_of_items, self.title_number_of_items + ":", "1", "dynamicmaint.saveMultipleCallback");
        sapphire.util.dom.setAttribute(dialogObject, "maxitemcount", maxItemCount);
    };

    //noinspection JSUnusedGlobalSymbols
    /**
     * Callback function for "save multiple" prompt. Calls save with given argument.
     *
     * @param {object} dialogObject
     * @param {string} entry
     */
    this.saveMultipleCallback = function (dialogObject, entry) {
        var maxItemCount,
            nMaxItemCount,
            nEntry;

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
                sapphire.alert(self.msg_invalid_number);
                return;
            }
            if (nEntry > nMaxItemCount) {
                sapphire.alert(self.msg_number_is_over_maximum + " (" + nMaxItemCount + ")");
                return;
            }

            self.save(nEntry);
        }
    };

    //noinspection JSUnusedGlobalSymbols
    /**
     * Shows SDI's attachments in popup dialog. This is called from toolbar button.
     *
     * @param {string} pageid - the attachment page (if not defined, use "SDIAttachmentMaint")
     */
    this.showAttachments = function (pageid) {
        var closeText,
            closeFunction,
            buttons,
            url,
            dialog,
            x;

        if (pageMode === "add") {
            sapphire.alert(self.msg_save_first);
            return;
        }

        if (pageid === undefined) {
            pageid = "SDIAttachmentMaint";
        }

        closeText = self.title_close;
        closeFunction = "this.close();sapphire.page.getTop().dynamicmaint.refreshAttachments();";
        buttons = {};
        buttons[closeText] = closeFunction;

        url = "rc?command=page&page=" + pageid + "&sdcid=" + sdcid + "&keyid1=" + keyid1Selected + "&mode="+pageMode;
        //width 1100, height 620
        dialog = sapphire.ui.dialog.open(self.title_attachments, url, true, 1100, 620, buttons, null, true);
        x = dialog.ownerDocument.getElementById('dlgClose' + (top.sapphire.ui.dialog.dialogCount - 1));
        if (x) {
            x.onclick = function () {
                var dialogNum = top.sapphire.ui.dialog.dialogCount - 1;
                sapphire.ui.dialog.close(dialogNum);
                self.refreshAttachments();
            };
        }
    };

    //noinspection JSUnusedGlobalSymbols
    /**
     * Opens a dialog showing text area that allow user to modify notes.
     *
     * @param {object} element - INPUT or TEXTAREA element that originated the popup
     */
    this.openPopupNotes = function (element) {
        var dialogNum,
            phraseText,
            phraseFunction,
            okText,
            okFunction,
            cancelText,
            cancelFunction,
            buttons,
            maxlength,
            dialog,
            html;

        dialogNum = top.sapphire.ui.dialog.dialogCount;

        phraseText = self.title_phrase_lookup;
        phraseFunction = "sapphire.page.getTop().dynamicmaint.lookupPhrase('phraseid')";
        okText = self.title_close;
        okFunction = "var text = document.getElementById('textarea').value;parent.document.getElementById('" + element.id + "').value=text;" +
        "top.sapphire.events.fireEvent(parent.document.getElementById('" + element.id + "'), 'onChange');" +
        "sapphire.ui.dialog.close(" + dialogNum + ");";
        cancelText = self.title_cancel;
        cancelFunction = "sapphire.ui.dialog.close(" + dialogNum + ");";
        buttons = {};
        buttons[phraseText] = phraseFunction;
        buttons[okText] = okFunction;
        buttons[cancelText] = cancelFunction;

        maxlength = sapphire.util.dom.getAttribute(element, "maxlength");

        html = "";
        html += "<textarea id='textarea' cols=100 rows=15 style='resize: none;'>";
        html += element.value;
        html += "</textarea>";
        html += "<input id='phraseid' type='hidden' onChange='" +
        "var el=document.getElementById(\"textarea\");" +
        "var arr = this.value.split(\";\");" +
        "for(var i = 0; i < arr.length; i += 1){" +
        "  if (arr[i] !== \"\") {" +
        "    if (el.value !== \"\") el.value=el.value+\"\\n\"; " +
        "    el.value=el.value+\" \"+arr[i];" +
        "    sapphire.page.getTop().dynamicmaint.loadStandardPhrase(el);" +
        "    el.blur();" + //this must be done in case user has selected multiple phrases; otherwise next phrase will replace current one
        "  }" +
        "}" +
        "'>";
        //width 644, height 292, title, html, buttons, resizable true, showInnerContainer true, modal true
        //noinspection JSCheckFunctionSignatures
        dialog = sapphire.ui.dialog.create(644, 292, "", html, buttons, true, true, true);
    };

    /**
     * Opens lookup page for looking up a phrase.
     *
     * @param {string} fieldid - field into which the phrase should be saved.
     */
    this.lookupPhrase = function (fieldid) {
        if (phraseLookupPage === "") {
            return;
        }

        if (!phraseLookupPage.startsWith("rc?command=page")) {
            phraseLookupPage = "rc?command=page&page=" + phraseLookupPage;
        }
        sapphire.lookup.sdi.openPage(fieldid, "", phraseLookupPage);
    };

    //noinspection JSUnusedGlobalSymbols
    /**
     * Set tab selected (and unselect the other tab(s) in the same tabgroup).
     * This function is called when a tab is clicked, or when the page is opened for the first time.
     *
     * @param {string} tabgroupid - tab group id
     * @param {string} elementid - tab contents (DIV element) to be shown
     * @param {boolean=} lv71Layout - true if this page has LV7.1+ layout
     */
    this.selectTab = function (tabgroupid, elementid, lv71Layout) {
        var i,
            elementConfig,
            elementType,
            tabgroups,
            tabgroup,
            tabheader,
            element,
            elementFunc;

        //hide other elements of the tabgroup
        tabgroups = self.getFormConfig("tabgroups");
        tabgroup = tabgroups[tabgroupid];

        for (i = 0; i < tabgroup.length; i++) {
            self.unSelectTab(tabgroup[i], lv71Layout);
        }

        //then show the selected one
        tabheader = document.getElementById(elementid + "_tabheader");
        if (tabheader) {
            sapphire.util.dom.setAttribute(tabheader, 'selected', 'Y');
            if (lv71Layout) {
                tabheader.className = "tab_modernstandard _tab_selected";
                tabheader.firstChild.className = "tab_text _selected";
            } else {
                tabheader.className = "tab_standard_tab_selected";
            }
        }
        element = document.getElementById(elementid);
        if (element) {
            element.style.display = "block";
        }

        elementConfig = self.getFormConfig(elementid);
        elementType = elementConfig.type;
        elementFunc = window[elementConfig.jsfunc];

        //if form, repaint to make sure that modal covers are at the right place
        if (elementType === "form") {
            elementFunc.repaintForm();
        }

        //if grid, resize the contents
        if (elementType === "grid" || elementType === "datasetgrid") {
            if (elementType === "grid") {
                elementFunc.deferredRepaint();
            }
            elementFunc.resizeGridWidth();
            elementFunc.resizeGridHeight();
        }

        //if inner frame, refresh contents
        if (elementType === "innerpage") {
            if (!elementFunc.isLoaded()) {
                elementFunc.repaintElement();
            }
        }

        //if multimaint, resize the contents
        if (elementType === "multimaint") {
            elementFunc.resizeGrid();
        }

    };

    /**
     * Unselect given tab.
     *
     * @param {string} elementid - element to be hidden (should be the id of the DIV)
     * @param {boolean=} lv71Layout - if true, use LV 7.1+ layout
     */
    this.unSelectTab = function (elementid, lv71Layout) {
        var tabHeader,
            element;

        tabHeader = document.getElementById(elementid + "_tabheader");
        if (tabHeader) {
            sapphire.util.dom.setAttribute(tabHeader, 'selected', 'N');
            if (lv71Layout) {
                tabHeader.className = "tab_modernstandard _tab_unselected";
                tabHeader.firstChild.className = "tab_text";
            } else {
                tabHeader.className = "tab_standard_tab_unselected";
            }
        }
        element = document.getElementById(elementid);
        if (element) {
            element.style.display = "none";
        }
    };

    /**
     * Returns row number by row id.
     *
     * @param {string} datasourceId - data sourcr id
     * @param {string} rowid - row id
     * @returns {number} row number
     */
    function getRowNumber(datasourceId, rowid) {
        var i,
            retval,
            datasource;

        retval = -1;
        datasource = formData.getFormData(datasourceId);
        if (datasource !== undefined) {
            for (i = 0; i < datasource.length; i++) {
                /*jslint nomen:true*/
                if (rowid === datasource[i].__rowid) {
                    retval = i;
                    break;
                }
            }
        }
        return retval;
    }

    /**
     * Returns row data by row id.
     *
     * @param {string} datasourceId - data source id
     * @param {string} rowid - row id
     * @returns {Object} row data
     */
    this.getRowData = function (datasourceId, rowid) {
        var i,
            retval,
            datasource;

        datasource = formData.getFormData(datasourceId);
        if (datasource !== undefined) {
            for (i = 0; i < datasource.length; i++) {
                /*jslint nomen:true*/
                if (rowid === datasource[i].__rowid) {
                    retval = datasource[i];
                    break;
                }
            }
        }
        return retval;
    };

    /**
     * Open a new page from link. Usually a View page for foreign key link, possibly also Edit page.
     *
     * @param {Event} event - the click event
     * @param {string} url - URL to be opened. It may contain values to be replaced, like [s_sampleid].
     * @param {string} target - "top" (same window) or "blank" (new window).
     * @param {string=} datasource - data source name (optional).
     * @param {string=} datarowId - data row number (optional).
     */
    this.openFormLink = function (event, url, target, datasource, datarowId) {
        var elementData,
            datarowNum,
            releaseLock;

        sapphire.ui.util.cancelEvent(event);

        if (datasource !== undefined && datasource !== "") {
            elementData = formData.getFormData(datasource);
        }
        else {
            elementData = formData.getFormData("primary");
            if (url.indexOf("[" + parentlinkid + "_") !== -1) {
                elementData = formData.getFormData("parent");
            }
        }

        if (datarowId !== undefined && datarowId !== "") {
            datarowNum = getRowNumber(datasource, datarowId);
        }

        if (datarowNum === undefined) {
            datarowNum = activeRow;
        }

        if (elementData !== undefined && elementData.length > 0 && datarowNum !== -1) {
            url = self.replaceVar(url, elementData[datarowNum]);
        }

        if (url.indexOf("=&") !== -1 || url.substring(url.length - 1, url.length) === "=") { //some keyid is missing
            //sapphire.alert(self.msg_link_field_is_empty);
            return;
        }

        if (target === "top") {
            releaseLock = "N";
            //noinspection JSLint
            if (!url.toLowerCase().startsWith("javascript:")) {
                releaseLock = "Y";
                if (listpageid !== "") {
                    url += "&returntolistpage=" + encodeURIComponent(listpageid);
                }
            }
            //horrible things happen when we navigate away in navigator frame
            if (!parent.navigatorframe) {
                navigateTo(url, releaseLock);
            }
        }
        else {
            openWindow(url, "__blank");
        }
    };

    /**
     * Returns row value by rowid.
     *
     * @param {string} datasourceid - data source id
     * @param {string} rowid - __rowid property (not row number!)
     * @param {string} columnid - column id
     * @returns {string}
     */
    this.getRowValue = function (datasourceid, rowid, columnid) {
        var i,
            retval,
            datasource;

        datasource = formData.getFormData(datasourceid);
        if (datasource !== undefined) {
            for (i = 0; i < datasource.length; i++) {
                /*jslint nomen:true*/
                if (rowid === datasource[i].__rowid) {
                    retval = datasource[i][columnid + "__"];
                    if (retval === undefined) {
                        retval = datasource[i][columnid];
                    }
                    if (retval === undefined) {
                        retval = "";
                    }
                    break;
                }
            }
        }
        return retval;
    };

    //noinspection JSUnusedGlobalSymbols
    /**
     * Opens search page. The SDIs selected from the page will be opened to current form.
     *
     * @param {string} searchpage - the search page
     */
    this.searchSDIs = function (searchpage) {
        if (!searchpage.startsWith("rc?command=page")) {
            searchpage = "rc?command=page&page=" + searchpage;
        }
        sapphire.lookup.sdi.openPage("sdiselection", "", searchpage);
    };

    /**
     * Load SDIs that were selected from lookup page.
     */
    this.loadSDIs = function () {
        var inputfield = document.getElementById("sdiselection");

        if (!inputfield || inputfield.value === "") {
            return;
        }

        if (editmultiple) { //replace all with selected value
            keyid1All = inputfield.value;
            keyid1Selected = keyid1All.split(";")[0];
        } else {  //add selected value to the end of list
            if (keyid1All !== "") {
                keyid1All += ";";
            }
            keyid1All += inputfield.value;
            keyid1Selected = inputfield.value.split(";")[0];
        }

        inputfield.value = "";

        pageMode = "edit";
        self.clearPreviousRset();
        self.reload();
    };

    /**
     * Refreshes attachment list.
     */
    this.refreshAttachments = function () {
        var props = {
            "sdcid": self.getSdcid(),
            "keyid1": keyid1Selected,
            "keyid2": keyid2Selected,
            "keyid3": keyid3Selected
        };
        sapphire.ajax.callClass(ajaxPackage + ".GetAttachments",
            "dynamicmaint.refreshAttachmentsCallback", props, true);
    };

    this.refreshAttachmentsCallback = function (attachments) {
        formData.setElementData("sdiattachment", attachments);
        toolbarFunc.showAttachmentCount(attachments);
    };

    this.setElementData = function (dataSourceName, data) {
        formData.setElementData(dataSourceName, data);
    };

    this.getElementRowCount = function (elementId) {
        var datasource,
            elementConfig;

        elementConfig = self.getFormConfig(elementId);
        if (elementConfig !== undefined) {
            datasource = elementConfig.datasource;
        } else {
            datasource = elementId;
        }

        return formData.getElementRowCount(datasource);
    };

    //noinspection JSUnusedGlobalSymbols
    /**
     * Show or hide element, if it is the only element in the tab group.
     *
     * @param {string} elementId - element id
     * @param {boolean} lv71Layout - true if LV 7.1+ layout
     */
    this.showHideForm = function (elementId, lv71Layout) {
        var formDiv,
            showFormDiv,
            img;

        formDiv = document.getElementById(elementId);
        showFormDiv = document.getElementById(elementId + "_hidden");
        img = document.getElementById("tab_" + elementId + "_img");

        if (!formDiv || !showFormDiv) {
            return;
        }

        if (formDiv.style.display === "none") {
            formDiv.style.display = "block";
            showFormDiv.style.display = "none";
            if (lv71Layout) {
                img.src = "WEB-CORE/elements/images/flat_black_angle_up_arrow.svg";
            } else {
                img.src = "WEB-CORE/elements/images/minus.gif";
            }
        }
        else if (formDiv.style.display === "block" || formDiv.style.display === "") {
            formDiv.style.display = "none";
            showFormDiv.style.display = "block";
            if (lv71Layout) {
                img.src = "WEB-CORE/elements/images/flat_black_angle_down_arrow.svg";
            } else {
                img.src = "WEB-CORE/elements/images/plus.gif";
            }
        }

        self.updateGridWidths();
    };


    /**
     * Generates tree-like object containing SDIWorkItem, SDIData, SDIDataApproval, and SDIDataItem data.
     *
     * Souce datasets may be passed as arguments. If they aren't, the data is fetched from datamanager.
     *
     * @param {string} baseLevel - sdidata or sdiworkitem
     * @param {Array=} workitemData
     * @param {Array=} sdidataData
     * @param {Array=} sdidataitemData
     * @param {Array=} sdidataapprovalData
     * @returns {Array}
     */
    this.generateDatasetObjects = function (baseLevel, workitemData, sdidataData, sdidataitemData, sdidataapprovalData) {
        return formData.generateDatasetObjects(baseLevel, false, workitemData, sdidataData, sdidataitemData, sdidataapprovalData);
    };

    /**
     * Delete dataset rows from cache.
     *
     * @param {string} baseLevel - sdidata or sdiworkitem
     * @param {string} rowids - comma-separated rows
     */
    this.removeDatasetRows = function (baseLevel, rowids) {
        formData.removeDatasetRows(baseLevel, rowids);
    };

    //noinspection JSUnusedGlobalSymbols
    this.setReleasesMade = function (newValue) {
        releasesMade = newValue;
    };

    //noinspection JSUnusedGlobalSymbols
    this.setUnreleasesMade = function (newValue) {
        unreleasesMade = newValue;
    };

    //noinspection JSUnusedGlobalSymbols
    this.getReleasesMade = function () {
        return releasesMade;
    };

    //noinspection JSUnusedGlobalSymbols
    this.getUnreleasesMade = function () {
        return unreleasesMade;
    };

    /**
     * If keyboard event is "backspace", it is cancelled.
     *
     * When a field is marked as readonly, this function should be tied to it, because otherwise
     * the backspace is treated as "go to previous page" command.
     *
     * @param {object} event - the keyboard event
     */
    this.ignoreBackspace = function (event) {
        var key,
            sourceElement;

        if (window.event) {
            key = window.event.keyCode;
            sourceElement = window.event.srcElement;
        }
        else {
            key = event.which;
            sourceElement = event.srcElement;
        }

        if (sourceElement.readOnly && key === 8) {  //backspace
            sapphire.ui.util.cancelEvent(event);
        }
    };

    //noinspection JSUnusedGlobalSymbols
    this.reloadSqlDataSet = function (elementId) {
        var props = {
            "elementid": elementId,
            "pageid": sapphire.page.name,
            "sdcid": sdcid,
            "keyid1": keyid1Selected,
            "keyid2": keyid2Selected,
            "keyid3": keyid3Selected
        };

        sapphire.ajax.callClass(ajaxPackage + ".ReloadSqlDataSet",
            "dynamicmaint.reloadSqlDataSetCallback", props);
    };

    this.reloadSqlDataSetCallback = function (dataset, callProps) {
        var elementId,
            elementConfig,
            elementFunc;

        elementId = callProps.elementid;
        elementConfig = formConfig[elementId];
        elementFunc = window[elementConfig.jsfunc];

        formData.setElementData(elementId, dataset);
        elementFunc.repaintGrid();
    };

    this.reloadParentCallback = function (dataset) {
        var elementId,
            elementConfig,
            elementType,
            elementFunc;

        formData.setElementData("parent", dataset);

        for (elementId in formConfig) {
            if (formConfig.hasOwnProperty(elementId)) {
                elementConfig = formConfig[elementId];
                elementType = elementConfig.type;
                elementFunc = window[elementConfig.jsfunc];

                if (elementType === "form") {
                    elementFunc.repaintForm();
                }
            }
        }

    };
}
