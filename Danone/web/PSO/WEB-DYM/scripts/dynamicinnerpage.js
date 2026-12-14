/*
 * Copyright (c) 2013 Software Point Oy.  All rights reserved.
 *
 * Project: DYNAMICMAINT
 *
 * This software is the proprietary information of Software Point Oy.
 * Use is subject to license terms.
 */

/*global $, sapphire, dynamicmaint */

/**
 * @namespace Holds all DynamicMaintenance functionality
 */
var DYM = DYM || {};

/**
 * Inner page handling functionality
 *
 * $Author: amaire $
 * $Revision: 1.2 $
 * $Date: 2022/03/07 10:03:21 $
 *
 * @constructor
 */
DYM.InnerPage = function (varName, elementid) {
    "use strict";

    var self,
        firstLoad;

    self = this;
    firstLoad = false; //has this element already been loaded?

    this.isLoaded = function() {
        return firstLoad;
    };

    this.setDirty = function() {
        firstLoad = false;
    };

    /**
     * Repaints the element by refreshing the inner URL.
     */
    this.repaintElement = function () {
        var elementConfig,
            url,
            elementFrame,
            elementDiv;

        elementConfig = dynamicmaint.getFormConfig(elementid);
        url = elementConfig.url;
        url = url.replace("[sdcid]", dynamicmaint.getSdcid());
        url = url.replace("[keyid1]", dynamicmaint.getKeyid1());
        url = url.replace("[keyid2]", dynamicmaint.getKeyid2());
        url = url.replace("[keyid3]", dynamicmaint.getKeyid3());
        elementFrame = document.getElementById(elementid + "_frame");
        elementDiv = document.getElementById(elementid);

        if ($(elementDiv).is(":visible") || elementDiv.style.display === "block") {
            elementFrame.src = url;
            firstLoad = true;
            self.resizeFrame();
        }

    };

    this.resizeFrame = function() {
        var elementFrame,
            availableWidth,
            maintContainer,
            sdiNotes,
            sdiNotesWidth,
            availableHeight,
            minHeight,
            minWidth;

        elementFrame = document.getElementById(elementid + "_frame");
        maintContainer = document.getElementById("maint_container");

        minHeight = elementFrame.getAttribute("minheight") || 0;
        minWidth = elementFrame.getAttribute("minwidth") || 0;

        //calculate width
        availableWidth = (window.innerWidth || document.body.clientWidth) - maintContainer.offsetLeft - 2;

        sdiNotes = document.getElementById("sdinotes");
        if (sdiNotes) {
            if (sdiNotes.style.display !== "none") {
                sdiNotesWidth = 306;
                if (sapphire.browser.ie === true) {
                    sdiNotesWidth += dynamicmaint.getScrollBarWidth();
                }
            }
            else {
                sdiNotesWidth = 31;
            }
            availableWidth -= sdiNotesWidth;
        }

        availableWidth -= 20; //right side
        availableWidth -= 50; //possible maintdiv scrollbar - actually presence should be checked

        if (availableWidth > minWidth) {
            elementFrame.style.width = availableWidth + "px";
        }

        //calculate height - only if the element is in the bottom part
        if (elementFrame.parentElement.parentElement.parentElement.parentElement.parentElement.parentElement.id !== "bottom-component") {
            return;
        }

        availableHeight = (window.innerHeight || document.body.clientHeight);
        availableHeight -= dd_getOffsetTop(elementFrame);
        availableHeight -= 25;

        if (availableHeight > minHeight) {
            elementFrame.style.height = availableHeight + "px";
        }
    };

    sapphire.events.attachEvent(window, "resize", self.resizeFrame);

};
