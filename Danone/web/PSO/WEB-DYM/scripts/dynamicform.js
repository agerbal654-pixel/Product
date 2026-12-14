/*
 * Copyright (c) 2013 Software Point Oy.  All rights reserved.
 *
 * Project: DYNAMICMAINT
 *
 * This software is the proprietary information of Software Point Oy.
 * Use is subject to license terms.
 */

/*global top, event, sapphire, $, dynamicmaint, dynamicgrid, dynamicmultimaint, columnManager, sdiNotes, showProcessingDiv, hideProcessingDiv, dd_getOffsetLeft, dd_getOffsetTop */

/**
 * @namespace Holds all DynamicMaintenance functionality
 */
var DYM = DYM || {};

/**
 * Type definition for JSON parsed objects
 *
 * @typedef {object}
 * @property {string} buttonid
 * @property {string} javascript
 * @property {number} titlewidth
 * @property {number} x
 * @property {number} y
 * @property {string} columnid
 * @property {string} columntype
 * @property {string} readonlyrule
 * @property {string} hiderule
 * @property {string} datasource
 * @property {string} defaultvalue
 * @property {string} translate
 * @property {string} datatype
 * @property {object} buttons
 * @property {string} dynamiclookup
 * @property {string} isparentcolumn
 * @property {string} __lockedby
 * @property {string} datatype
 * @property {string} buttonid
 * @property {number} titlewidth
 * @property {string} keepwithprevious
 * @property {number} titlewidth
 * @property {object} attributeprops
 * @property {string} link
 * @property {string} editlink
 * @property {string} tooltip
 * @property {string} keepwithprevious
 * @property {string} attributeid
 * @property {string} attributeinstance
 * @property {string} addnew
 * @property {string} groupid
 * @property {string} isparentcolumn
 *
 *
 * @typedef {lookup}
 * @property {string} dynamiclookup
 *
 */


/**
 * JavaScript file for DynamicMaint form element.
 *
 * $Author: amaire $
 * $Revision: 1.2 $
 * $Date: 2022/03/07 10:03:21 $
 *
 * @class DynamicMaint class
 * @param {string} varName - Variable name for internal ajax calls. This must equal the variable name which was used
 * when creating a new instance of this class
 * @param {string} elementId - Element ID
 */
DYM.Form = function (varName, elementId) {

    "use strict";

    var self = this;

    /**
     * Get function id.
     *
     * @returns {string} function id
     */
    this.getId = function () {
        return varName;
    };

    function generateTitle(trElem, field) {
        var tdElem,
            link,
            editLink,
            linktarget;

        tdElem = trElem.insertCell(-1);
        tdElem.id = "pr0_" + field.columnid + "_title";
        tdElem.className = "maintform_fieldtitle";
        if (field.isparentcolumn === "Y") {
            tdElem.style.backgroundColor = "darkseagreen";
        }
        tdElem.style.boxSizing = "border-box";
        tdElem.style.whiteSpace = "nowrap";
        tdElem.style.padding = "4px";
        tdElem.innerHTML = field.title;
        if (dynamicmaint.getLayoutStyle() === "lv71" && field.mandatory === "Y") {
            tdElem.innerHTML += " <span style='color:red'>*</span>";
        }
        tdElem.title = (field.tooltip === undefined ? "" : field.tooltip);

        link = field.link;
        editLink = field.editlink;

        if (link !== undefined || editLink !== undefined) {
            linktarget = field.linktarget;
            if (linktarget === undefined) {
                linktarget = "blank";
            }
            tdElem.style.color = "blue";
            tdElem.style.textDecoration = "underline";
            tdElem.style.cursor = "pointer";

            if (link !== undefined) {
                sapphire.events.attachEvent(tdElem, "onclick", function () {
                    dynamicmaint.openFormLink(event, link, linktarget);
                });
            }
            if (editLink !== undefined) {
                sapphire.events.attachEvent(tdElem, "onclick", function () {
                    dynamicmaint.openFormLink(event, editLink, linktarget);
                });
            }
            sapphire.events.attachEvent(tdElem, "onmouseover", function () {
                tdElem.style.color = "red";
            });
            sapphire.events.attachEvent(tdElem, "onmouseout", function () {
                tdElem.style.color = "blue";
            });

        }

        return tdElem;
    }

    /**
     * Sets value to single field.
     *
     * @param {object} field - field properties from FormConfig
     * @param {boolean} elementIsReadonly - is the whole element readonly
     * @param {boolean} changeonly - if the repaint is due to change in readonly/hide rule affected fields
     */
    this.repaintFormField = function (field, elementIsReadonly, changeonly) {
        columnManager.repaintField(field, elementIsReadonly, false, false, undefined, undefined, changeonly);
    };

    /**
     * Add a button onto form.
     *
     * @param {object} buttonContainer - the container DIV for the button
     * @param {object} buttonConfig - configuration of the button
     */
    function generateButton(buttonContainer, buttonConfig) {
        var buttonId,
            buttonTitle,
            buttonFunction,
            button,
            image,
            textDiv;

        buttonId = buttonConfig.buttonid;
        buttonFunction = buttonConfig.javascript;
        buttonTitle = buttonConfig.title;

        button = document.createElement("button");
        if (!sapphire.browser.ie) {
            button.type = "button";
        }
        buttonContainer.appendChild(button);
        button.id = buttonId;
        button.title = (buttonConfig.tooltip === undefined ? "" : buttonConfig.tooltip);
        if (buttonConfig.image !== undefined) {
            image = document.createElement("img");
            image.src = buttonConfig.image;
            button.appendChild(image);
        }
        textDiv = document.createElement("div");
        textDiv.innerHTML = buttonTitle;
        button.appendChild(textDiv);
        button.onclick = function () {
            try {
                /*jslint evil:true*/
                eval(buttonFunction);
            } catch (err) {
            }
            return false;
        };
    }

    /**
     * Print all configured buttons onto form.
     */
    function generateButtons() {
        var i,
            elementConfig,
            buttonConfigCollection,
            buttonContainer;

        elementConfig = dynamicmaint.getFormConfig(elementId);
        buttonConfigCollection = elementConfig.buttons;

        if (buttonConfigCollection === undefined || buttonConfigCollection.length === 0) {
            return;
        }

        buttonContainer = document.createElement("div");
        buttonContainer.style.marginTop = "10px";
        buttonContainer.style.marginLeft = "3px";
        buttonContainer.style.marginBottom = "3px";
        document.getElementById(elementId).appendChild(buttonContainer);

        for (i = 0; i < buttonConfigCollection.length; i++) {
            generateButton(buttonContainer, buttonConfigCollection[i]);
        }
    }

    this.resizeForm = function () {
        var elementConfig,
            fields,
            i,
            maxX,
            maxY,
            field,
            elementDiv;

        elementConfig = dynamicmaint.getFormConfig(elementId);
        fields = elementConfig.columns;

        maxX = 0;
        maxY = 0;

        for (i = 0; i < fields.length; i++) {
            field = document.getElementById("pr0_" + fields[i].columnid);
            if (field) {
                maxX = Math.max(maxX, Number(fields[i].x) + field.offsetWidth);
                maxY = Math.max(maxY, Number(fields[i].y) + field.offsetHeight);
            }
        }

        maxX += 25;
        maxY += 20;

        elementDiv = document.getElementById(elementId);
        if (maxX > elementDiv.style.width) {
            elementDiv.style.width = maxX;
        }
        if (maxY > elementDiv.style.height) {
            elementDiv.style.height = maxY;
        }
    };

    /**
     * Repaints dynamicform element. The actual fields are not repainted, only the data is updated.
     */
    this.repaintForm = function () {
        var elementConfig,
            elementIsReadonly,
            fields,
            i,
            lockedby,
            lockedDiv,
            fieldId,
            value,
            rownum,
            defaultvalue,
            templateId,
            isTemplate,
            oldvalue,
            overrideTemplateValue,
            datasource,
            pagemode,
            attributeProps,
            attributeInstance;

        elementConfig = dynamicmaint.getFormConfig(elementId);
        elementIsReadonly = dynamicmaint.evalRule(elementConfig.readonlyrule);
        fields = elementConfig.columns;

        pagemode = dynamicmaint.getPageMode();
        for (i = 0; i < fields.length; i++) {
            fieldId = fields[i].columnid;
            defaultvalue = fields[i].defaultvalue;
            datasource = fields[i].datasource;
            overrideTemplateValue = fields[i].overridetemplatevalue === "Y";

            attributeProps = fields[i].attributeprops;

            if (attributeProps !== undefined) {
                attributeInstance = attributeProps.attributeinstance;
                if (attributeInstance === undefined || attributeInstance === "") {
                    attributeInstance = 1;
                }
            }

            rownum = dynamicmaint.getActiveRow();

            if (pagemode === "add" && defaultvalue !== undefined && defaultvalue !== "") {
                value = defaultvalue;
                if (datasource === "attribute" && rownum === -1) {
                    rownum = dynamicmaint.findAttributeRow(dynamicmaint.getKeyid1(), dynamicmaint.getKeyid2(), dynamicmaint.getKeyid3(), fieldId, attributeInstance, true);
                }

                oldvalue = dynamicmaint.getFormValue(fieldId, datasource, rownum);
                templateId = dynamicmaint.getFormValue("templateid", datasource, rownum);

                isTemplate = templateId !== undefined && templateId !== "";

                if (!isTemplate || (overrideTemplateValue && isTemplate) || oldvalue === "") {
                    dynamicmaint.setChangedData(datasource, rownum, fieldId, value, false);
                }
            }
        }

        for (i = 0; i < fields.length; i++) {
            self.repaintFormField(fields[i], elementIsReadonly, false);
        }

        lockedDiv = document.getElementById("lockeddiv");
        if (lockedDiv) {
            rownum = dynamicmaint.getActiveRow();
            lockedby = dynamicmaint.getFormValue("__lockedby", "primary", rownum) || "";

            if (lockedby !== "") {
                lockedDiv.innerHTML = "<img title='" + dynamicmaint.msg_lockedby + " " + lockedby + "' src='WEB-CORE/elements/images/locked.gif'/>";
            }
            else if (dynamicmaint.getPageMode() === "add" && dynamicmaint.isTemplateSelectorEnabled()) {
                lockedDiv.innerHTML = "<!--suppress HtmlUnknownTarget --><a href='JavaScript:dynamicmaint.openTemplateList();'>" +
                    "<img border=0 title='" + dynamicmaint.msg_select_template + "' src='WEB-CORE/images/png/AddPage.png'/>" +
                    "</a>";
            }
            else {
                lockedDiv.innerHTML = "";
            }
        }
    };

    function getCoordinates(colspan, columnCount, currX, currY, reserved) {
        var coordinates;

        coordinates = { };
        if (colspan === undefined) {
            colspan = 1;
        }
        coordinates.x = currX + colspan;
        coordinates.y = currY;

        if (reserved !== undefined && reserved[currY] !== undefined) {
            coordinates.x += reserved[currY];
        }

        if (coordinates.x >= columnCount) {
            coordinates.x = colspan - 1;
            coordinates.y = currY + 1;
        }

        return coordinates;
    }

    function hasUngroupedFields(fields) {
        var i,
            retval;

        retval = false;

        for (i = 0; i < fields.length; i++) {
            if (fields[i].groupid === "" || fields[i].groupid === undefined) {
                retval = true;
            }
        }

        return retval;
    }

    //noinspection JSUnusedGlobalSymbols
    /**
     * Generate form DOM model and print form fields. This is called from Java element.
     */
    this.generateForm = function () {
        var elementConfig,
            columnGroups,
            columnGroupNum,
            columnGroup,
            mainTable,
            groupId,
            groupVisible,
            title,
            colspan,
            rowspan,
            coordinates,
            currX,
            currY,
            columnCount,
            trElem,
            tdElem,
            fieldsetElement,
            legend,
            reservedGridElements,
            i,
            tabIndex,
            colspanOk,
            safetyCounter;

        tabIndex = 0;
        elementConfig = dynamicmaint.getFormConfig(elementId);
        columnGroups = elementConfig.columngroups;
        if (columnGroups !== undefined && columnGroups.length > 0) {
            mainTable = document.createElement("table");
            mainTable.id = elementId + "_maintable";
            document.getElementById(elementId + "_formdiv").appendChild(mainTable);
            mainTable.cellPadding = 0;
            mainTable.cellSpacing = 0;
            trElem = mainTable.insertRow(-1);
            reservedGridElements = { };

            currX = -1;
            currY = 0;
            columnCount = Number(elementConfig.columncount);
            for (columnGroupNum in columnGroups) {
                if (columnGroups.hasOwnProperty(columnGroupNum)) {
                    columnGroup = columnGroups[columnGroupNum];
                    groupId = columnGroup.groupid;
                    title = columnGroup.title;
                    groupVisible = columnGroup.show;
                    colspan = Number(columnGroup.colspan);
                    rowspan = Number(columnGroup.rowspan);
                    if (groupVisible !== "N") {
                        if (colspan === undefined || isNaN(colspan)) {
                            colspan = columnCount;
                        }
                        if (rowspan === undefined || isNaN(rowspan)) {
                            rowspan = 1;
                        }
                        if (rowspan > 1) {
                            for (i = 1; i < rowspan; i++) {
                                reservedGridElements[currY + i] = colspan;
                            }
                        }
                        coordinates = getCoordinates(colspan, columnCount, currX, currY, reservedGridElements);
                        if (coordinates.y > currY) {
                            trElem = mainTable.insertRow(-1);
                            trElem.style.height = "50px";
                        }
                        currX = coordinates.x;
                        currY = coordinates.y;

                        tdElem = trElem.insertCell(-1);
                        tdElem.colSpan = colspan;
                        tdElem.rowSpan = rowspan;
                        tdElem.style.verticalAlign = "top";
                        fieldsetElement = document.createElement("fieldset");
                        fieldsetElement.id = groupId + "_fieldset";
                        fieldsetElement.style.marginRight = "5px";
                        fieldsetElement.style.marginBottom = "5px";
                        if (title !== undefined && title !== "") {
                            legend = document.createElement("legend");
                            legend.style.fontWeight = "bold";
                            legend.innerHTML = title;
                            fieldsetElement.appendChild(legend);
                        }
                        tdElem.appendChild(fieldsetElement);
                        tabIndex = self.generateFormFields(tabIndex, fieldsetElement, groupId, colspan);
                    }
                }
            }

            //If IE, fix colspan issues. At least one "first" column in the table must have colspan=1.
            //If not, reduce all colspan values by one.
            if (sapphire.browser.ie) {
                colspanOk = false;
                safetyCounter = 0;
                for (i = 0; i < mainTable.rows.length; i++) {
                    if (mainTable.rows[i].firstChild.colSpan === undefined || mainTable.rows[i].firstChild.colSpan === 1) {
                        colspanOk = true;
                    }
                }

                while (!colspanOk && safetyCounter < 20) {
                    for (i = 0; i < mainTable.rows.length; i++) {
                        if (mainTable.rows[i].firstChild.colSpan = mainTable.rows[i].firstChild.colSpan - 1) {
                            colspanOk = true;
                        }
                    }

                    for (i = 0; i < mainTable.rows.length; i++) {
                        if (mainTable.rows[i].firstChild.colSpan === undefined || mainTable.rows[i].firstChild.colSpan === 1) {
                            colspanOk = true;
                        }
                    }
                    safetyCounter += 1;
                }
            }

            //print ungrouped fields to the end
            if (hasUngroupedFields(elementConfig.columns)) {
                trElem = mainTable.insertRow(-1);
                tdElem = trElem.insertCell(-1);
                tdElem.colSpan = elementConfig.columncount;
                self.generateFormFields(tabIndex, tdElem, "", elementConfig.columncount);
            }
        } else {
            self.generateFormFields(tabIndex);
        }

    };

    function attachSearchEvent(fieldObj) {
        var searchField,
            parentDiv;

        parentDiv = fieldObj.parentNode;
        while (parentDiv.tagName !== "SPAN" && parentDiv.tagName !== "DIV") {
            parentDiv = parentDiv.parentNode;
        }
        searchField = document.createElement("input");
        searchField.id = fieldObj.id + "_search";
        searchField.size = fieldObj.size;
        searchField.style.position = "absolute";
        searchField.style.background = "darkgrey";
        searchField.style.color = "yellow";
        searchField.style.zIndex = 100;
        searchField.style.display = "none";
        document.body.appendChild(searchField);

        //opens the field on shift + doubleclick
        sapphire.events.attachEvent(fieldObj, "ondblclick", function (evt) {
            if (!dynamicmaint.checkAllowKeyid1Search()) {
                return;
            }
            evt = evt || window.event;
            if (!evt.shiftKey) {
                return;
            }
            //do not open if we're in navigator
            if (parent.parent.navigatorframe) {
                return;
            }
            //do not open in add mode (there will be problems if the item is not found)
            //if (dynamicmaint.getPageMode() === "add") {
            //    return;
            //}
            var rect = fieldObj.getBoundingClientRect();
            searchField.style.left = rect.left - 1 + "px";
            searchField.style.top = rect.top - 1 + "px";
            searchField.style.display = "inline";
            searchField.focus();
        });
        sapphire.events.attachEvent(searchField, "onchange", function () {
            document.getElementById("sdiselection").value = searchField.value;
            searchField.value = "";
            searchField.style.display = "none";
            dynamicmaint.loadSDIs();
        });
        sapphire.events.attachEvent(searchField, "onblur", function () {
            searchField.value = "";
            searchField.style.display = "none";
        });
        sapphire.events.attachEvent(searchField, "onkeydown", function (evt) {
            evt = evt || window.event;
            if (evt.keyCode === 27) { //esc
                searchField.value = "";
                searchField.style.display = "none";
            }
            if (evt.keyCode === 13) { //enter
                document.getElementById("sdiselection").value = searchField.value;
                searchField.value = "";
                searchField.style.display = "none";
                dynamicmaint.loadSDIs();
            }
        });
    }

    function attachParentFieldChangedEvent(fieldObj) {
        sapphire.events.attachEvent(fieldObj, "onchange", function () {
            var props = {
                "parentkeyid1": fieldObj.value,
                "parentkeyid2": fieldObj.value,
                "pageid": sapphire.page.name
            };
            sapphire.ajax.callClass(dynamicmaint.getAjaxPackage() + ".ReloadParent",
                "dynamicmaint.reloadParentCallback", props);
        });
    }

    /**
     * Generate form element fields.
     *
     * @param {number} tabIndex - tab index of the field
     * @param {Node=} parentElement - the element into which the column table is added
     * @param {string=} groupId - element group id (used to filter columns)
     * @param {number=} columnCount
     */
    this.generateFormFields = function (tabIndex, parentElement, groupId, columnCount) {
        var elementConfig,
            fields,
            i,
            pagemode,
            fieldId,
            pseudo,
            fieldGroupId,
            datasource,
            pkFlag,
            elementData,
            activeRow,
            rowData,
            rowLockedBy,
            isReadonly,
            currX,
            currY,
            coordinates,
            trElem,
            tdElem,
            tdDiv,
            tableElem,
            colspan,
            primaryLockPrinted,
            parentLockPrinted,
            fieldObj;

        elementConfig = dynamicmaint.getFormConfig(elementId);
        if (parentElement === undefined) {
            parentElement = document.getElementById(elementId + "_formdiv");
        }

        fields = elementConfig.columns;
        pagemode = dynamicmaint.getPageMode();
        currX = -1;
        currY = 0;
        if (columnCount === undefined) {
            columnCount = elementConfig.columncount;
        }

        //parentElement.innerHTML = "";

        tableElem = document.createElement("table");
        tableElem.cellPadding = 3;
        tableElem.cellSpacing = 0;
        tableElem.style.borderCollapse = "collapse";
        parentElement.appendChild(tableElem);
        trElem = tableElem.insertRow(-1);

        primaryLockPrinted = false;
        parentLockPrinted = false;

        for (i = 0; i < fields.length; i++) {
            fieldId = fields[i].columnid;
            pseudo = fields[i].pseudo;
            fieldGroupId = fields[i].groupid;
            datasource = fields[i].datasource;
            pkFlag = fields[i].pkflag;
            elementData = dynamicmaint.getFormData(datasource);
            activeRow = dynamicmaint.getActiveRow();
            rowData = elementData[activeRow];
            if (rowData === undefined) {
                rowData = {};
            }

            if (fieldGroupId === undefined) {
                fieldGroupId = "";
            }

            if ((fieldGroupId === groupId || groupId === undefined) && ((fieldId !== undefined && fieldId !== "") || (pseudo !== undefined && pseudo !== ""))) {

                if (fields[i].columntype !== "hidden") {

                    if (fields[i].columntype !== "readonly") {
                        tabIndex += 1;
                    }

                    //draw new table cell (and possibly line), except if the field should be placed to the same cell with the previous one
                    if (fields[i].keepwithprevious !== "Y" || tdElem === undefined) {

                        //get coordinates
                        colspan = Number(fields[i].colspan);
                        if (isNaN(colspan) || colspan < 1) {
                            colspan = 1;
                        }
                        coordinates = getCoordinates(colspan, columnCount, currX, currY);
                        if (coordinates.y > currY) {
                            trElem = tableElem.insertRow(-1);
                        }
                        currX = coordinates.x;
                        currY = coordinates.y;

                        //draw title
                        if (Number(fields[i].titlewidth) !== 0) {
                            tdElem = generateTitle(trElem, fields[i]);
                        }

                        //draw field
                        tdElem = trElem.insertCell(-1);
                        tdElem.style.whiteSpace = "nowrap";
                        tdElem.style.boxSizing = "border-box";
                        tdElem.style.paddingRight = "10px";
                        tdElem.style.paddingBottom = "1px";
                        tdElem.colSpan = (colspan * 2 - 1);
                        if (Number(fields[i].titlewidth) === 0) {
                            tdElem.colSpan += 1;
                        }
                    }

                    tdDiv = document.createElement("span"); //previously div
                    tdDiv.style.float = "left";
                    tdElem.appendChild(tdDiv);

                    /*jslint nomen:true*/
                    rowLockedBy = rowData.__lockedby;
                    if (rowLockedBy === undefined) {
                        rowLockedBy = "";
                    }
                    isReadonly = ((pagemode !== "add" && pagemode !== "edit" && pagemode !== "") || rowLockedBy !== "" || (pagemode === "edit" && pkFlag === "Y"));

                    columnManager.init(0, datasource, "pr");
                    fieldObj = columnManager.createObject(elementId, fields[i], rowData, tdDiv, tabIndex, isReadonly, fieldId, true);
                    if (Number(fields[i].titlewidth) !== 0 || fields[i].keepwithprevious === "Y") {
                        fieldObj.title = (fields[i].tooltip === undefined ? "" : fields[i].tooltip);
                    }


                    if (pkFlag === "Y") {
                        if (fields[i].isparentcolumn === "N" && !primaryLockPrinted) {
                            tdDiv = document.createElement("span");
                            tdDiv.id = "lockeddiv";
                            tdDiv.style.width = "20px";
                            tdElem.appendChild(tdDiv);
                            primaryLockPrinted = true;
                            attachSearchEvent(fieldObj);
                        }
                        if (fields[i].isparentcolumn === "Y" && !parentLockPrinted) {
                            tdDiv = document.createElement("span");
                            tdDiv.id = "lockeddiv_parent";
                            tdDiv.style.width = "20px";
                            tdElem.appendChild(tdDiv);
                            parentLockPrinted = true;

                            //Attach modify event to field. If parent's primary key is changed, reload parent data.
                            if (fieldObj.style.display !== "none" && !fieldObj.readonly) {
                                attachParentFieldChangedEvent(fieldObj);
                            }
                        }
                    }
                }
                else { //hidden field
                    columnManager.init(0, datasource, "pr");
                    columnManager.createObject(elementId, fields[i], rowData, parentElement, 0, true);
                }
            }
        }

        columnManager.initRichText();

        return tabIndex;
    };

    /**
     * Generate buttons onto the form.
     * (Later on, the fields could be generated using this function instead of creating in the Java code.)
     */
    this.initForm = function () {
        //generateForm();

        //generateButtons();
        //printHideIcon();
        //self.resizeForm();
    };

};
