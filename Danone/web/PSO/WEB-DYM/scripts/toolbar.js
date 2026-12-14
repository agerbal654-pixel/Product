/*
 * Copyright (c) 2013 Software Point Oy.  All rights reserved.
 *
 * Project: DYNAMICMAINT
 *
 * This software is the proprietary information of Software Point Oy.
 * Use is subject to license terms.
 */

/*global $, sapphire, dynamicmaint, top, dd_getOffsetLeft, dd_getOffsetTop */

/**
 * @namespace Holds all DynamicMaintenance functionality
 */
var DYM = DYM || {};

//this makes IDE auto-correction happy
if (sapphire.ui === undefined) {
    sapphire.ui = new SapphireUI();
}

/**
 * DynamicMaint toolbar handling functionality
 *
 * $Author: amaire $
 * $Revision: 1.2 $
 * $Date: 2022/03/07 10:03:21 $
 *
 * @param {string} showNavigationButtons - if yes, show VCR navigation buttons
 * @param {boolean} editMultiple - if true, this is a multi-edit page
 * @param {boolean} navigatorMode - if true, the page is inside navigator
 * @param {string} toolbarDisplayStyle - the display style
 * @param {boolean} versionNavigation - if true, navigate through SDI versions instead of different SDIs
 * @param {object} buttonRules - button rules as JSON object
 * @param {string} titleIn - page title (may contains objects that need substitution)
 * @param {string} sdcId - sdc id (may be used in substitution)
 * @constructor
 */
DYM.Toolbar = function (showNavigationButtons, editMultiple, navigatorMode, toolbarDisplayStyle, versionNavigation, buttonRules, titleIn, sdcId) {

    "use strict";

    var self = this;
    if (buttonRules === undefined) {
        buttonRules = {};
    }


    /**
     * Adds arrow button on top of save button in case data has changed.
     *
     * @param {boolean} showIcon - if true, add arrow icon, otherwise remove it
     */
    this.setSavePending = function ( showIcon ) {
        var btn;

        btn = sapphire.ui.button.createSaveButton( "Save", null, window );
        if ( btn !== undefined && btn !== null ) {
            btn.change( showIcon );
        }
    };

    /**
     * Add a new button group to AdvancedToolbar and add VCR buttons to it.
     */
    this.displayVCR = function () {
        var $toolbar,
            button;


        if (showNavigationButtons !== "Y" || editMultiple || navigatorMode) {
            return;
        }

        $toolbar = $("#advancedtoolbar_buttontoolbar");
        if ($toolbar.length === 0) {
            return;
        }

        //keyboard shortcuts
        sapphire.events.attachEvent(document.body, "onkeydown", function (event) {
            var key, isCtrl;

            if (window.event) {
                key = window.event.keyCode;
                isCtrl = window.event.ctrlKey;
            }
            else {
                key = event.which;
                isCtrl = event.ctrlKey;
            }

            if (isCtrl) {
                if (key === 36) { //home -> first
                    button = document.getElementById("vcrFirst");
                    if (button && !sapphire.ui.button.getDisabled(button)) {
                        dynamicmaint.first();
                    }
                } else if (key === 37) { //left arrow -> prev
                    button = document.getElementById("vcrPrev");
                    if (button && !sapphire.ui.button.getDisabled(button)) {
                        dynamicmaint.prev();
                    }
                } else if (key === 39) { //right arrow -> next
                    button = document.getElementById("vcrNext");
                    if (button && !sapphire.ui.button.getDisabled(button)) {
                        dynamicmaint.next();
                    }
                } else if (key === 35) { //end -> last
                    button = document.getElementById("vcrLast");
                    if (button && !sapphire.ui.button.getDisabled(button)) {
                        dynamicmaint.last();
                    }
                }
            }
        });

    };

    /**
     * Updates "current item / number of items" text to toolbar
     *
     * @param {string} html - text to be put into toolbar
     */
    this.updateToolbar = function (html) {
        var mainTable,
            tbodyElem,
            trElem,
            tdElem,
            innerTable,
            innerTr,
            innerTd,
            title;

        mainTable = document.getElementById("selectedindex");
        if (!mainTable) {
            return;
        }

        tbodyElem = document.createElement("tbody");
        trElem = document.createElement("tr");
        tbodyElem.appendChild(trElem);
        tdElem = document.createElement("td");
        title = "";

        innerTable = document.createElement("table");
        innerTable.style.height = "30px";
        innerTable.style.width = "60px";
        innerTable.style.fontSize = "14px";
        innerTable.style.fontWeight = "bold";
        innerTable.title = title;
        innerTr = innerTable.insertRow(0);
        innerTd = innerTr.insertCell(0);
        innerTd.align = "center";

        innerTd.innerHTML = html;

        tdElem.appendChild(innerTable);
        trElem.appendChild(tdElem);
        mainTable.replaceChild(tbodyElem, mainTable.firstChild);
    };

    /**
     * Updates "current item / number of items" text to toolbar
     *
     * @param {string} keyid1All - all keyids
     * @param {string} keyid1Selected - selected keyid
     * @param {string} pageMode - page mode
     */
    this.updateToolbarSelectedItem = function (keyid1All, keyid1Selected, pageMode) {
        var arr,
            index,
            numberOfItems,
            i,
            html;

        arr = keyid1All.split(";");
        index = 0;
        numberOfItems = 0;
        if (keyid1All !== "") {
            numberOfItems = arr.length;
            for (i = 0; i < numberOfItems; i++) {
                if (keyid1Selected === arr[i]) {
                    index = (i + 1);
                }
            }
        }

        html = "";
        if (pageMode === "add") {
            numberOfItems += 1;
            index = numberOfItems;
            html += "*";
        }
        html += index + "/" + numberOfItems;
        //    setTimeout(function() {self.updateToolbar(html)}, 500);
        self.updateToolbar(html);
    };

    this.updateToolbarVersionNumber = function (thisVersion, maxVersion, currentVersion, versionStatus) {
        var html = "v." + thisVersion + "/" + maxVersion;
        if (thisVersion === currentVersion) {
            html = "<span style='color:green'>" + html + "</span>";
        }
        else if ( versionStatus.length > 0 && versionStatus !== "P") {
            html = "<span style='color:red'>" + html + "</span>";
        }
            

        self.updateToolbar(html);
    };

    /**
     * Disables or enables an AdvancedToolbar button.
     *
     * @param {string} buttonId - button id
     * @param {boolean} disable - true to disable, false to enable
     */
    this.disableButton = function (buttonId, disable) {
        var button;

        button = document.getElementById(buttonId);
        if (button) {
            sapphire.ui.button.setDisabled(button, disable);
        }
    };

    /**
     * Hides an AdvancedToolbar button.
     *
     * This is used for example when Navigator view is opened and we don't want to show the VCR buttons.
     *
     * @param {string} buttonId - button id
     * @param {boolean} doHide - true to hide, false to display
     */
    this.hideButton = function (buttonId, doHide) {
        var button;

        button = document.getElementById(buttonId);
        if (!button) {
            return;
        }

        if (doHide) {
            button.firstChild.style.display = 'none';
        }
        else {
            button.firstChild.style.display = '';
        }
    };

    function showHideNextPrevButtons(pageMode, keyid1Selected, keyid1All) {
        var i,
            index,
            keyids,
            arrKeyid1;

        index = -1;
        keyids = keyid1All;
        if (pageMode === "add") {
            if (keyid1All !== "") {
                keyids += ";";
            }
            keyids += "*";
        }
        arrKeyid1 = keyids.split(";");

        if (keyid1Selected !== "") {
            for (i = 0; i < arrKeyid1.length; i++) {
                if (arrKeyid1[i] === keyid1Selected) {
                    index = i;
                    break;
                }
            }
        }

        if (index === 0 || index === -1) {
            self.disableButton('vcrPrev', true);
            self.disableButton('vcrFirst', true);
            /*when pressing goto last/first button it gets disabled correctly, but then LV code enables it again)
             proof-of-concept code to disable buttons again, but this does not yet work properly if multiple
             buttons are pressed before this disabling happens - wrong buttons might get disabled */
    //        setTimeout(function() {self.disableButton('vcrPrev', true)}, 2000);
    //        setTimeout(function() {self.disableButton('vcrFirst', true)}, 2000);
        }
        else {
            self.disableButton('vcrPrev', false);
            self.disableButton('vcrFirst', false);
        }
        if (index === arrKeyid1.length - 1 || index === -1) {
            self.disableButton('vcrNext', true);
            self.disableButton('vcrLast', true);
            /*when pressing goto last/first button it gets disabled correctly, but then LV code enables it again)
             proof-of-concept code to disable buttons again, but this does not yet work properly if multiple
             buttons are pressed before this disabling happens - wrong buttons might get disabled */
     //       setTimeout(function() {self.disableButton('vcrNext', true)}, 2000);
     //       setTimeout(function() {self.disableButton('vcrLast', true)}, 2000);
        }
        else {
            self.disableButton('vcrNext', false);
            self.disableButton('vcrLast', false);
        }

    }

    function showHideNextPrevVersionButtons(currVersion, maxVersion) {
        if (currVersion === 1) {
            self.disableButton('vcrPrev', true);
            self.disableButton('vcrFirst', true);
            /*when pressing goto last/first button it gets disabled correctly, but then LV code enables it again)
             proof-of-concept code to disable buttons again, but this does not yet work properly if multiple
             buttons are pressed before this disabling happens - wrong buttons might get disabled */
   //         setTimeout(function() {self.disableButton('vcrPrev', true)}, 2000);
   //         setTimeout(function() {self.disableButton('vcrFirst', true)}, 2000);
        }
        else {
            self.disableButton('vcrPrev', false);
            self.disableButton('vcrFirst', false);
        }
        if (currVersion === maxVersion) {
            self.disableButton('vcrNext', true);
            self.disableButton('vcrLast', true);
            /*when pressing goto last/first button it gets disabled correctly, but then LV code enables it again)
             proof-of-concept code to disable buttons again, but this does not yet work properly if multiple
             buttons are pressed before this disabling happens - wrong buttons might get disabled */
      //      setTimeout(function() {self.disableButton('vcrNext', true)}, 2000);
      //      setTimeout(function() {self.disableButton('vcrLast', true)}, 2000);
        }
        else {
            self.disableButton('vcrNext', false);
            self.disableButton('vcrLast', false);
        }
    }

    /**
     * Enables or disables VCR buttons if necessary (for example "next" button is disabled if last SDI is selected)
     */
    this.showHideButtons = function (keyid1All, keyid1Selected, currVersion, maxVersion, pageMode, hasResults) {

        var i,
            j,
            buttonRuleConfig,
            buttonId,
            operation,
            mode,
            ruleApplied;

        if (showNavigationButtons !== "Y" || editMultiple || navigatorMode) {
            self.hideButton("vcrPrev", true);
            self.hideButton("vcrNext", true);
            self.hideButton("vcrFirst", true);
            self.hideButton("vcrLast", true);
        }


        if (versionNavigation) {
            showHideNextPrevVersionButtons(currVersion, maxVersion);
        }
        else {
            showHideNextPrevButtons(pageMode, keyid1Selected, keyid1All);
        }

        for (i = 0; i < buttonRules.length; i++) {
            buttonId = buttonRules[i].buttonid;
            ruleApplied = false;
            if (buttonId !== undefined && buttonId !== "") {
                buttonRuleConfig = buttonRules[i].operations;
                for (j = 0; j < buttonRuleConfig.length; j++) {
                    operation = buttonRuleConfig[j].operation;
                    mode = buttonRuleConfig[j].mode;
                    if (pageMode === mode || (mode === "navigator" && navigatorMode)) {
                        if (operation === "disable") {
                            self.disableButton(buttonId, true);
                            ruleApplied = true;
                        } else if (operation === "hide") {
                            self.hideButton(buttonId, true);
                            ruleApplied = true;
                        }
                    }
                }
            }
            if (!ruleApplied) {
                self.hideButton(buttonId, false);
                self.disableButton(buttonId, false);
            }
        }

        //(pageMode === "edit") &&
        if (hasResults) {
            self.disableButton('dataentry', false);
        }
        else {
            self.disableButton('dataentry', true);
        }

        self.showAttachmentCount();
        self.showReportCount();
    };

    this.hideNavigatorButtons = function () {
        var i,
            j,
            buttonRuleConfig,
            buttonId,
            operation,
            mode,
            ruleApplied;

        for (i = 0; i < buttonRules.length; i++) {
            buttonId = buttonRules[i].buttonid;
            buttonRuleConfig = buttonRules[i].operations;
            ruleApplied = false;
            if (buttonId !== undefined && buttonId !== "") {
                for (j = 0; j < buttonRuleConfig.length; j++) {
                    operation = buttonRuleConfig[j].operation;
                    mode = buttonRuleConfig[j].mode;
                    if (mode === "navigator") {
                        if (operation === "disable") {
                            self.disableButton(buttonId, true);
                            ruleApplied = true;
                        } else if (operation === "hide") {
                            self.hideButton(buttonId, true);
                            ruleApplied = true;
                        }
                    }
                }
            }
            if (!ruleApplied) {
                self.hideButton(buttonId, false);
                self.disableButton(buttonId, false);
            }
        }

        /*
         self.hideButton("add", true);
         self.hideButton("savemultiple", true);
         self.hideButton("clear", true);
         self.hideButton("returntolist", true);
         self.hideButton("dataentry", true);
         self.hideButton("optionalview", true);
         self.hideButton("optionalviewsingle", true);
         */

        //Fix for Chrome. Popup dataentry page doesn't open otherwise.
        top.showProcessingDiv = function () {
        };
        top.hideProcessingDiv = function () {
        };
    };

    /**
     * Draw round area (Chrome) or box (IE) on top of given icon image, showing the number of
     * attachment or reports
     *
     * @param {object} button - the image icon
     * @param {string|number} value - the value to be printed to box, for example attachment count
     * @param {string} title - the popup title of the box
     * @param {string} divId - the id of the div object
     */
    function drawTitleOnIcon(button, value, title, divId) {
        var num,
            realImg;

        realImg = $(button).find(".gwt-Image");

        num = document.createElement("div");
        num.id = divId;
        num.innerHTML = value;
        num.style.width = '18px';
        num.style.height = '18px';
        num.style.position = 'relative';
        num.style.backgroundColor = 'red';
        num.style.borderColor = 'red';
        num.style.borderWidth = '2px';
        num.style.borderStyle = 'solid';
        num.style.fontWeight = 'bold';
        num.style.cursor = 'pointer';
        num.style.textAlign = 'center';
        num.style.borderRadius = '4px';
        num.title = title;


        realImg.css("display", 'none');
        $(realImg).parent().append(num);
    }

    /**
     * Creates a DIV that shows the number of attachments in the lower right corner of the AdvancedToolbar Attachment button.
     */
    this.showAttachmentCount = function (attachments) {
        var i,
            button,
            prevElement,
            title,
            divId,
            img;

        button = document.getElementById("attachments");
        if (!button) {
            return;
        }

        //set the toolbar image visible again by default
        img = $(button).find(".gwt-Image");
        img.css("display", "");

        divId = "attachmentcount_div";
        prevElement = document.getElementById(divId);
        if (prevElement) {
            prevElement.parentNode.removeChild(prevElement);
        }

        if (attachments === undefined || attachments.length === 0) {
            return;
        }

        title = "";
        for (i = 0; i < attachments.length; i++) {
            if (title.length > 0) {
                title += "\n";
            }
            title += attachments[i].attachmentdesc;
        }
        drawTitleOnIcon(button, attachments.length, title, divId);
    };

    /**
     * Creates a DIV that shows the number of reports in the lower right corner of the AdvancedToolbar "reports" button.
     */
    this.showReportCount = function (reportEvents) {
        var i,
            button,
            prevElement,
            title,
            divId,
            img;

        button = document.getElementById("reports");

        if (!button) {
            return;
        }

        //set the toolbar image visible again by default
        img = $(button).find(".gwt-Image");
        img.css("display", "");

        divId = "reportcount_div";
        prevElement = document.getElementById(divId);
        if (prevElement) {
            prevElement.parentNode.removeChild(prevElement);
        }

        if (reportEvents === undefined || reportEvents.length === 0) {
            return;
        }

        title = "";
        for (i = 0; i < reportEvents.length; i++) {
            if (title.length > 0) {
                title += "\n";
            }
            title += reportEvents[i].reporteventdesc;
        }
        drawTitleOnIcon(button, reportEvents.length, title, divId);
    };

    this.updateTitle = function(keyid1, keyid2, keyid3, pageMode) {
        var titleElem,
            title,
            oldTitle,
            valueCollection;

        valueCollection = {
            "sdcid" : sdcId,
            "keyid1" : keyid1,
            "keyid2" : keyid2,
            "keyid3" : keyid3,
            "pagemode" : pageMode,
            "mode" : pageMode
        };

        title = dynamicmaint.replaceVar(titleIn, valueCollection);

        titleElem = document.getElementById("ribbon_pagetitle");
        oldTitle = titleElem.innerHTML;

        if (titleElem && title !== titleIn && oldTitle.length > 0) {
            titleElem.innerHTML = title;
        }

        document.title = title.replaceAll("<br>", " ");
        if (top.modernLayout) {
            top.modernLayout.navigation.updateTitle(document.title);
        }

    }

};