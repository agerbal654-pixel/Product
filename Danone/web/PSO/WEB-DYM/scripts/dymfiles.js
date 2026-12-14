/*
 * Copyright (c) 2013 Software Point Oy.  All rights reserved.
 *
 * Project: DYNAMICMAINT
 *
 * This software is the proprietary information of Software Point Oy.
 * Use is subject to license terms.
 */

/*global sapphire,fileElement */

/**
 * @namespace Holds all DynamicMaintenance functionality
 */
var DYM = sapphire.page.getTop().DYM || {};

DYM.Files = function (varName, elementid) {
    "use strict";
    var files = {};
    var oFileElement;
    if (fileElement !== undefined) {
        oFileElement = fileElement;
    } else {
        oFileElement = sapphire.page.getTop().fileElement;
    }
    files.getId = function () {
        return varName;
    };
    files.modifyRefreshCallback = function () {
        if (oFileElement.refreshCallbackLV === undefined) {
            oFileElement.refreshCallbackLV = oFileElement.refreshCallback;
        }
        oFileElement.refreshCallback = function (elementid, html, script, data) {
            oFileElement.refreshCallbackLV(elementid, html, script, data);
            var attachmentClass = oFileElement.elements[elementid].attachmentclass;
            var titleNum = document.getElementById("attachment_tabtitle");
            if (titleNum) {
                titleNum.innerHTML = " (" + oFileElement.data.rows.filter(function (event) {
                    // noinspection JSLint
                    return (event.__rowstatus === "I" || event.__rowstatus === "S") && (attachmentClass === "" || event.attachmentclass === attachmentClass);
                }).length + ")";
            }
        };
    };
    files.repaintElement = function (keyid1, keyid2, keyid3) {
        if (oFileElement !== undefined) {
            oFileElement.keyid1 = keyid1;
            oFileElement.keyid2 = keyid2;
            oFileElement.keyid3 = keyid3;
            oFileElement.refresh(elementid, true);
            if (oFileElement.changeLV === undefined) {
                oFileElement.changeLV = oFileElement.change;
                oFileElement.change = function (elementid, event, el) {
                    oFileElement.changeLV(elementid, event, el);
                    sapphire.page.getTop().dynamicmaint.setDataChanged(true);
                };
            }
            oFileElement.setChanges = function () {
                sapphire.page.getTop().dynamicmaint.setDataChanged(true);
            };
        }
    };
    return files;
};
