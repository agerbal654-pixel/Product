/*
 * Copyright (c) 2013 Software Point Oy.  All rights reserved.
 *
 * Project: DYNAMICMAINT
 *
 * This software is the proprietary information of Software Point Oy.
 * Use is subject to license terms.
 */

/*global $, sapphire, dynamicmaint, dynamicgrid, dynamicdatasetgrid, columnManager, dmgridhandler, dd_getOffsetTop, dd_getOffsetLeft, GridHandler */

/**
 * @namespace Holds all DynamicMaintenance functionality
 */
var DYM = DYM || {};

/**
 * JavaScript file for DynamicMaint multi-SDI maintenance element ("flexi-grid").
 *
 * $Author: amaire $
 * $Revision: 1.2 $
 * $Date: 2022/03/07 10:03:21 $
 *
 * @class DynamicMaint class
 * @param varName {string} - Variable name for internal ajax calls. This must equal the variable name which was used
 * when creating a new instance of this class
 * @param elementId {string} - Element ID
 */
DYM.MultiMaint = function (varName, elementId) {

    "use strict";

    /**
     * Type definition for JSON parsed objects
     *
     * @typedef {object}
     * @property {string} value
     * @property {string} detaildisabled
     * @property {string} workitem_usersequence
     * @property {string} inputwidth
     * @property {string} fixedcolumns
     * @property {number} detailheaderwidth
     * @property {string} paramlist_paramlistdesc
     * @property {number} paramlist_usersequence
     * @property {string} detailheader
     * @property {object} detailcollection
     * @property {string} keycolumns
     * @property {string} detailreadonlyrule
     * @property {string} tooltip
     * @property {string} titletooltip
     * @property {string} fixedcolumnwidth
     * @property {string} workitemstatus
     * @property {string} datasetstatus
     * @property {string} __virtual
     * @property {string} __parent
     * @property {string} __firstprimaryrow
     * @property {string} detaillink
     * @property {string} headerstyle
     * @property {string} detailcollectionitem
     * @property {string} detailkeycolumns
     * @property {string} retrievemode
     * @property {object} detailcolumns
     * @property {object} secondarycolumns
     *
     * @typedef {Node}
     * @property {string} id
     * @property {string} value
     * @property {function} focus
     *
     */

    var self,
        resizeTimer,
        checkboxTemplate,
        disabledCheckboxTemplate,
        tdTemplate,
        lRowTemplate,
        rRowTemplate,
        detailIndex,
        formFunc,
        elementConfig,
        detailSDC,
        detailcollectiontype,//sdidata, sdiworkitem, ...
        detailCollection,  // collection of headers, i.e. all distinct workitem or paramlist ids
        detailKeyColumns,
        columnIndex; // the key columns of the secondary SDI, not the detail table

    self = this;
    formFunc = new DYM.Form("FormFunc" + elementId, elementId);
    elementConfig = dynamicmaint.getFormConfig(elementId);
    columnIndex = 0;

    $(window).resize(function () {
        clearTimeout(resizeTimer);
        resizeTimer = setTimeout(function () {
            self.resizeGrid();
        }, 100);
    });

    /**
     * Get function id.
     *
     * @returns {string} function id
     */
    this.getId = function () {
        return varName;
    };

    function initTdTemplate() {
        var td, div;
        tdTemplate = document.createDocumentFragment();
        td = document.createElement("td");
        td.className = 'maintform_field';
        div = document.createElement("div");
        td.appendChild(div);
        tdTemplate.appendChild(td);
    }

    initTdTemplate();

    this.repaintFormField = function (field, elementIsReadonly) {
        columnManager.repaintField(field, elementIsReadonly, false, true);
    };

    /**
     * Get selected ids, i.e. the rows that have been selected using checkbox.
     *
     * @returns {string} row ids
     */
    this.getSelectedIds = function () {
        var retval,
            i,
            cbs,
            cb;

        retval = "";

        cbs = document.getElementsByTagName("input");
        for (i = 0; i < cbs.length; i++) {
            cb = cbs[i];
            if ((cb.type === "checkbox" || cb.type === "radio") && (cb.name === elementId + "_selector" || sapphire.util.dom.getAttribute(cb, "submitName") === elementId + "_selector")) {
                if (cb.checked) {
                    if (retval !== "") {
                        retval += ";";
                    }
                    retval += cb.value;
                }
            }
        }
        return retval;
    };

    /**
     * Set the selected rows selected.
     *
     * @param {string} keyidlist - a semicomma-separated list of keyids.
     */
    this.setSelectedIds = function (keyidlist) {
        var cbs,
            arrKeyids,
            i,
            j,
            cb;

        cbs = document.getElementsByTagName("input");
        arrKeyids = keyidlist.split(";");
        for (i = 0; i < cbs.length; i++) {
            cb = cbs[i];
            if (cb.type === "checkbox" && (cb.name === elementId + "_selector" || sapphire.util.dom.getAttribute(cb, "submitName") === elementId + "_selector")) {
                for (j = 0; j < arrKeyids.length; j++) {
                    if (cb.value === arrKeyids[j]) {
                        cb.checked = true;
                    }
                }
            }
        }
    };

    /**
     * Marks all rows selected or unselected
     *
     * @param {boolean} select - whether to select all or not
     */
    this.selectAll = function (select) {
        var cbs,
            i,
            cb,
            rowId;

        cbs = document.getElementsByTagName("input");
        for (i = 0; i < cbs.length; i++) {
            cb = cbs[i];
            if (cb.type === "checkbox" && (cb.name === elementId + "_selector" || sapphire.util.dom.getAttribute(cb, "submitName") === elementId + "_selector")) {
                cb.checked = select;
                rowId = cb.id.substring(0, cb.id.length - 3);
                if (select) {
                    $("#" + rowId + "_l").addClass('row_selected_blue');
                    $("#" + rowId + "_r").addClass('row_selected_blue');
                } else {
                    $("#" + rowId + "_l").removeClass('row_selected_blue');
                    $("#" + rowId + "_r").removeClass('row_selected_blue');
                }
            }
        }
    };

    /**
     * Resizes the grid element.
     */
    this.resizeGrid = function () {
        var i,
            tr,
            tds,
            $tlTable,
            tlCols,
            $trTable,
            trCols,
            $blTable,
            blCols,
            $brTable,
            brCols,
            brCols2,
            headerCellWidth,
            cellWidth,
            cellWidth2,
            maxWidth,
            widthArray,
            blRows,
            brRows,
            selectWidth,
            trs,
            lHeight,
            rHeight,
            heightArray,
            $trTableContainer,
            $brTableContainer,
            $blTableContainer,
            availableWidth,
            trTableOffsetLeft,
            innerWidth,
            availableHeight,
            innerHeight,
            sdiNotes,
            sdiNotesWidth;

        //LEFT SIDE COLUMNS
        $tlTable = $("#" + elementId + "mainttl_t");
        $blTable = $("#" + elementId + "maintbl_t");

        if ($tlTable.length === 0) {
            setTimeout(function () {
                self.resizeGrid();
            }, 200);
            return;
        }

        tlCols = [];
        tr = $tlTable.get(0).firstChild.firstChild;
        tds = tr.children;
        for (i = 0; i < tds.length; i++) {
            tlCols[i] = tds[i].firstChild;
        }

        blCols = [];
        tr = $blTable.get(0).firstChild.firstChild;
        tds = tr.children;
        for (i = 0; i < tds.length; i++) {
            blCols[i] = tds[i].firstChild;
        }

        widthArray = [];

        //first loop all columns to get maximum size of table
        for (i = 0; i < tlCols.length; i++) {
            headerCellWidth = $(tlCols[i]).width();
            cellWidth = $(blCols[i]).width();
            if (blCols[i].firstChild !== undefined && blCols[i].firstChild.nodeName === "SELECT" && blCols[i].firstChild.offsetWidth > cellWidth) {
                cellWidth = blCols[i].firstChild.offsetWidth;
            }

            maxWidth = headerCellWidth;
            if (cellWidth > maxWidth) {
                maxWidth = cellWidth;
            }

            widthArray[i] = maxWidth;
        }
        //then set the correct size to each cell
        for (i = 0; i < tlCols.length; i++) {
            $(tlCols[i]).width(widthArray[i]);
            $(blCols[i]).width(widthArray[i]);
        }

        //RIGHT SIDE COLUMNS
        $trTable = $("#" + elementId + "mainttr_t");
        $brTable = $("#" + elementId + "maintbr_t");

        trCols = [];
        tr = $trTable.get(0).firstChild.firstChild;
        tds = tr.children;
        for (i = 0; i < tds.length; i++) {
            trCols[i] = tds[i].firstChild;
        }
        brCols = [];
        brCols2 = [];
        tr = $brTable.get(0).firstChild.firstChild;
        tds = tr.children;
        for (i = 0; i < tds.length; i++) {
            brCols[i] = tds[i].firstChild;
            brCols2[i] = brCols[i].nextSibling;
        }

        widthArray = [];

        //first loop all columns to get maximum size of table
        for (i = 0; i < trCols.length; i++) {
            headerCellWidth = $(trCols[i]).width();
            cellWidth = $(brCols[i]).width();
            if (brCols[i].firstChild !== undefined && brCols[i].firstChild.nodeName === "SELECT") {

                selectWidth = Math.max.apply(Math,$brTable.children().children().find('td.maintform_field:nth-child(' + (i+1) + ')').children().map(function(){
                    return $(this).width();
                }).get());
                if( selectWidth > cellWidth) {
                    cellWidth = selectWidth;
                }
            }
            cellWidth2 = 0;
            if (brCols2[i] !== undefined && brCols2[i] !== null) {
                cellWidth2 = $(brCols2[i]).width();
            }

            maxWidth = headerCellWidth;
            if (cellWidth > maxWidth) {
                maxWidth = cellWidth;
            }
            if (cellWidth2 > maxWidth) {
                maxWidth = cellWidth2;
            }

            widthArray[i] = maxWidth;
        }
        //then set the correct size to each cell
        for (i = 0; i < trCols.length; i++) {
            $(trCols[i]).width(widthArray[i]);
            $(brCols[i]).width(widthArray[i]);
        }

        //resize header row height
        lHeight = $tlTable.find("tr:first-child").height();
        rHeight = $trTable.find("tr:first-child").height();
        if (lHeight > rHeight) {
            $trTable.find("tr:first-child").height(lHeight);
        } else {
            $tlTable.find("tr:first-child").height(rHeight);
        }

        //resize grid row heights
        $trTableContainer = $("#" + elementId + "mainttr_div");
        $brTableContainer = $("#" + elementId + "maintbr_div");
        $blTableContainer = $("#" + elementId + "maintbl_div");

        //collect rows to variables
        blRows = [];
        trs = $blTable.get(0).firstChild.children;
        for (i = 0; i < trs.length; i++) {
            blRows[i] = trs[i];
        }
        brRows = [];
        trs = $brTable.get(0).firstChild.children;
        for (i = 0; i < trs.length; i++) {
            brRows[i] = trs[i];
        }

        //adjust height
        heightArray = [];
        for (i = 0; i < blRows.length; i++) {
            heightArray[i] = $(blRows[i]).height();
            if ($(brRows[i]).height() > heightArray[i]) {
                heightArray[i] = $(brRows[i]).height();
            }
        }

        //set the height
        for (i = 0; i < blRows.length; i++) {
            $(blRows[i]).height(heightArray[i]);
            $(brRows[i]).height(heightArray[i]);
        }

        //how much horizontal space can be used by the table element
        trTableOffsetLeft = $trTableContainer.offset().left;
        availableWidth = (window.innerWidth || document.body.clientWidth) - trTableOffsetLeft;

        sdiNotes = document.getElementById("sdinotes");
        if (sdiNotes) {
            if (sdiNotes.style.display !== "none") {
                sdiNotesWidth = 306;
                if (sapphire.browser.ie === true) {
                    sdiNotesWidth += dynamicmaint.getScrollBarWidth();
                }
            } else {
                sdiNotesWidth = 31;
                //sdiNotesWidth = 6;
            }
            //sdiNotesWidth = $sdiNotes.width() + 6 + dynamicmaint.getScrollBarWidth();
            availableWidth -= sdiNotesWidth;
        }

        availableWidth -= 15;

        innerWidth = $trTable.width();

        if (innerWidth > availableWidth - 20 - 20) { // extra -20 to prevent extra scrollbars
            $trTableContainer.width(availableWidth - 20).css("overflow-x", "hidden");
            $brTableContainer.width(availableWidth - 20).css("overflow-x", "scroll");
            $brTableContainer.on("scroll", function () {
                $trTableContainer.prop("scrollLeft", $brTableContainer.prop("scrollLeft"));
            });
            $blTableContainer.width($blTable.width).css("overflow-x", "scroll");
        } else {
            $trTableContainer.width(innerWidth).css("overflow-x", "hidden");
            $brTableContainer.width(innerWidth).css("overflow-x", "hidden");
            $blTableContainer.css("overflow-x", "hidden");
        }

        //how much vertical space can be used by the table element
        availableHeight = (window.innerHeight || document.body.clientHeight) - $brTableContainer.offset().top;
        if ($("#bottom-component").length > 0) {
            availableHeight -= 300;
        }
        innerHeight = $brTable.height();

        if (innerHeight > availableHeight - 12 - 20) { // extra -20 to prevent extra scrollbars
            $blTableContainer.height(availableHeight - 12).css("overflow-y", "hidden");
            $brTableContainer.height(availableHeight - 12).css("overflow-y", "scroll");
            $brTableContainer.on("scroll", function () {
                $blTableContainer.prop("scrollTop", $brTableContainer.prop("scrollTop"));
            });
            $blTableContainer.on('mousewheel', function (event) {
                var ev, delta, currPos;

                ev = event.originalEvent;

                delta = 0.0;
                if (ev.wheelDelta) {
                    delta = ev.wheelDelta / 60;
                } else if (ev.detail) {
                    delta = -ev.detail / 2;
                }
                currPos = $blTableContainer.prop("scrollTop");
                currPos = Number(currPos) - (delta * 10);
                $blTableContainer.prop("scrollTop", currPos);
                $brTableContainer.prop("scrollTop", currPos);
            });
            $trTableContainer.css("overflow-y", "scroll");
            if ($brTableContainer.css("overflow-x") === "hidden") {
                $trTableContainer.width($trTableContainer.width() + dynamicmaint.getScrollBarWidth());
                $brTableContainer.width($brTableContainer.width() + dynamicmaint.getScrollBarWidth());
            }
        } else {
            if ($brTableContainer.css("overflow-x") === "scroll") {
                innerHeight += dynamicmaint.getScrollBarWidth();
            }
            $blTableContainer.height(innerHeight).css("overflow-y", "hidden");
            $brTableContainer.height(innerHeight).css("overflow-y", "hidden");
            $trTableContainer.css("overflow-y", "hidden");
        }
    };


    /**
     * Add onclick event to detail header checkbox.
     *
     * @param {jQuery} cb - detail header checkbox
     * @param {number} i - detail header checkbox index
     */
    function addDetailColumnSelectedEvent(cb, i) {
        cb.on("click", function () {
            self.detailColumnSelected(cb, i);
        });
    }

    /**
     * Add onclick event to detail header move left button.
     *
     * @param {object} btn - detail header move button
     * @param {number} index - detail header checkbox index
     * @param {boolean} moveLeft - if true, left, otherwise right
     */
    function addMoveColumnEvent(btn, index, moveLeft) {
        sapphire.events.attachEvent(btn, "click", function () {
            var index2,
                primaryData,
                detailData,
                arrKeyColumns,
                keyCol1,
                keyCol2,
                keyCol3,
                keyid,
                detail1,
                detail2,
                i,
                userseq1,
                userseq2;

            if ((index === 0 && moveLeft) || (index === detailCollection.length - 1 && !moveLeft)) {
                return;
            }
            if (moveLeft) {
                index2 = index - 1;
            } else {
                index2 = index + 1;
            }

            arrKeyColumns = dynamicmaint.getKeyColumns().split(";");
            keyCol1 = arrKeyColumns[0];
            keyCol2 = "";
            keyCol3 = "";
            if (arrKeyColumns.length > 1) {
                keyCol2 = arrKeyColumns[1];
            }
            if (arrKeyColumns.length > 2) {
                keyCol3 = arrKeyColumns[2];
            }

            primaryData = dynamicmaint.getFormData("primary");
            detailData = dynamicmaint.getFormData(detailcollectiontype);

            for (i = 0; i < primaryData.length; i++) {
                keyid = primaryData[i][keyCol1];
                if (keyid === undefined) {
                    keyid = "[keyid1]"
                }

                if (keyCol2 !== "") {
                    keyid += "|" + primaryData[i][keyCol2];
                }
                if (keyCol3 !== "") {
                    keyid += "|" + primaryData[i][keyCol3];
                }
                userseq1 = detailCollection[index].usersequence;
                userseq2 = detailCollection[index2].usersequence;
                detail1 = itemHasDetail(keyid, detailCollection[index], detailData, detailcollectiontype);
                detail2 = itemHasDetail(keyid, detailCollection[index2], detailData, detailcollectiontype);
                if (detail1 !== null) {
                    detail1.usersequence = userseq2;
                    detail1.usersequence__ = userseq2;
                    if (detail1.__rowstatus === undefined || detail1.__rowstatus === "") {
                        detail1.__rowstatus = "E";
                    }
                }
                if (detail2 !== null) {
                    detail2.usersequence = userseq1;
                    detail2.usersequence__ = userseq1;
                    if (detail2.__rowstatus === undefined || detail2.__rowstatus === "") {
                        detail2.__rowstatus = "E";
                    }
                }
            }

            dynamicmaint.setDataChanged(true);
            self.repaintGrid();
        });
    }

    /**
     * Attach focus event to data row.
     *
     * @param {object} row - data row (tr element)
     * @param {string} keyid - key id(s), if multiple the separated by |
     * @param {number} rownum - row number
     */
    function attachRowFocusEvent(row, keyid, rownum) {
        sapphire.events.attachEvent(row, "onclick", function () {
            if (keyid !== dynamicmaint.getActiveKeyid()) {
                if ($("#bottom-component").length > 0 || document.getElementById("sdiNotes")) {
                    var $table = $("#" + elementId + "maintbl_t");
                    $table.find("> tbody > tr > td:first-child").css("background", "");
                    $table.find("> tbody > tr:nth-child(" + (rownum + 1) + ") >:first-child").css("background", "blue");
                }

                dynamicmaint.setSelectedKeyid(keyid);
                dynamicmaint.setActiveRow(rownum);
                dynamicmaint.setActiveKeyid(keyid);
                dynamicmaint.repaint(true);
            }
        });
    }

    function createDetailIndex(detailCollectionId, detailData) {
        var i,
            j,
            key,
            keyid1,
            keyid2,
            keyid3;

        detailIndex = {};

        for (i = 0; i < detailData.length; i++) {

            keyid1 = detailData[i].keyid1;
            keyid2 = detailData[i].keyid2;
            keyid3 = detailData[i].keyid3;

            if (keyid2 === "" || keyid2 === undefined || keyid2 === null) {
                keyid2 = "(null)";
            }

            if (keyid3 === "" || keyid3 === undefined || keyid3 === null) {
                keyid3 = "(null)";
            }

            key = keyid1 + ";" + keyid2 + ";" + keyid3;
            for (j = 0; j < detailKeyColumns.length; j++) {
                key += ";" + detailData[i][detailKeyColumns[j]];
            }
            if (detailCollectionId === "sdiworkitem") {
                key += ";" + detailData[i].workiteminstance;
            }
            if (detailCollectionId === "sdidata") {
                key += ";" + detailData[i].dataset;
            }

            if (detailIndex[key] === undefined) {
                detailIndex[key] = i;
            } else {
                //duplicate key - remove it because it will corrupt save operation
                if (detailData[detailIndex[key]].__rowstatus !== "X") {
                    detailData[i] = {};
                } else {
                    detailIndex[key] = i;
                }

            }
        }
    }

    function itemHasDetail(keyid, detailCollectionRow, detailData, detailCollectionId) {
        var retval,
            arrKeyids,
            keyid1,
            keyid2,
            keyid3,
            key,
            rowNum,
            i;

        arrKeyids = keyid.split("|");
        keyid1 = arrKeyids[0];
        keyid2 = (arrKeyids.length > 1 && detailCollectionId !== "category" && detailCollectionId !== "sdirole") ? arrKeyids[1] : "(null)";
        keyid3 = (arrKeyids.length > 2 && detailCollectionId !== "category" && detailCollectionId !== "sdirole") ? arrKeyids[2] : "(null)";

        retval = null;

        key = keyid1 + ";" + keyid2 + ";" + keyid3;
        for (i = 0; i < detailKeyColumns.length; i++) {
            key += ";" + detailCollectionRow[detailKeyColumns[i]];
        }
        if (detailCollectionId === "sdiworkitem") {
            key += ";" + detailCollectionRow.workiteminstance;
        }
        if (detailCollectionId === "sdidata") {
            key += ";" + detailCollectionRow.dataset;
        }

        rowNum = detailIndex[key];
        if (rowNum !== undefined) {
            retval = detailData[rowNum];
        }

        return retval;
    }

    /**
     * Generates HTML for top left table (fixed width and height).
     */
    function generateTlTable() {
        var i,
            $tlTable,
            $tbody,
            $row,
            $col,
            $cellDiv,
            columns,
            fixedcolumns,
            $cb,
            title,
            inputwidth,
            columnwidth,
            columntype,
            width;

        $tlTable = $("<table class='scrollgrid_Table'></table>").attr("id", elementId + "mainttl_t");
        $tbody = $("<tbody>");
        $tlTable.append($tbody);
        $row = $("<tr>");
        $tbody.append($row);

        //checkbox column - printed only when necessary
        if (elementConfig.rowselector !== "none") {
            $col = $("<td class='maintform_fieldtitle'></td>");
            $row.append($col);
            $cellDiv = $("<div>");
            $col.append($cellDiv);
            if (elementConfig.rowselector !== "radiobutton") {
                $cb = $("<input>", {type: "checkbox"})
                    .on("click", function () {
                        self.selectAll($cb.prop("checked"));
                    });
                $cellDiv.append($cb);
            }
        }

        //columns from configuration
        columns = elementConfig.columns;
        fixedcolumns = elementConfig.fixedcolumns;
        if (fixedcolumns > columns.length) {
            fixedcolumns = columns.length;
        }

        for (i = 0; i < fixedcolumns; i++) {
            title = columns[i].title;
            inputwidth = columns[i].inputwidth;
            columnwidth = columns[i].columnwidth || "100";
            columntype = columns[i].columntype;
            if (columntype !== "hidden") {
                width = "";
                if (columnwidth !== "") {
                    width = columnwidth + "px";
                } else {
                    width = inputwidth + "em";
                }

                $col = $("<td class='maintform_fieldtitle'></td>");
                if (columntype !== "readonly") {
                    $col.on("click", getSelectGridColumnFunc(columnIndex++) ) ;
                }
                if (columns[i].isparentcolumn === "Y") {
                    $col.css('background-color', "darkseagreen");
                }
                $row.append($col);
                $cellDiv = $("<div>").css("width", width);
                $cellDiv.html(title);
                $col.append($cellDiv);

            }
        }

        return $tlTable.get(0);
    }

    function getSelectGridColumnFunc(columnIndex) {
        return function () {
            dynamicmaint.getGridHandler(elementId).selectColumn(columnIndex);
        };
    }

    /**
     * This function is called when user has added a new secondary item.
     *
     * @param {object} ignore - the dialog object
     * @param {string} value - value entered by user
     */
    this.addNewSecondaryCallback = function (ignore, value) {
        var objArr,
            obj,
            detailObj,
            detailData,
            keyid1,
            keyid2,
            keyid3,
            arr1,
            arr2,
            arr3,
            i,
            detailKey,
            newRowNum;

        objArr = [];
        obj = {};
        obj[detailKeyColumns[0] + "__"] = value;
        if (detailKeyColumns.length > 1) {
            obj[detailKeyColumns[1] + "__"] = "1";
        }
        if (detailKeyColumns.length > 2) {
            obj[detailKeyColumns[2] + "__"] = "1";
        }
        obj.__rowstatus = "A";
        detailCollection[detailCollection.length] = obj;
        objArr[0] = obj;
        dynamicmaint.addRowsToFormData(objArr, "secondary");

        detailData = dynamicmaint.getFormData(detailcollectiontype);
        keyid1 = dynamicmaint.getKeyid1();
        keyid2 = dynamicmaint.getKeyid2();
        keyid3 = dynamicmaint.getKeyid3();
        arr1 = keyid1.split(";");
        arr2 = keyid2.split(";");
        arr3 = keyid3.split(";");
        for (i = 0; i < arr1.length; i++) {
            detailObj = {};
            detailObj.keyid1 = arr1[i];
            if (arr2.length > i && arr2[i] !== undefined && arr2[i] !== "") {
                detailObj.keyid2 = arr2[i];
            } else {
                detailObj.keyid2 = "(null)";
            }
            if (arr3.length > i && arr3[i] !== undefined && arr3[i] !== "") {
                detailObj.keyid3 = arr3[i];
            } else {
                detailObj.keyid3 = "(null)";
            }
            newRowNum = detailData.length;
            detailObj[detailKeyColumns[0]] = value;
            detailObj.__rowstatus = "A";
            detailObj.__rowid = detailcollectiontype + newRowNum;
            detailKey = keyid1 + ";" + keyid2 + ";" + keyid3 + ";" + value;
            if (detailKeyColumns.length > 1) {
                detailObj[detailKeyColumns[1]] = "1";
                detailKey += ";1";
            }
            if (detailKeyColumns.length > 2) {
                detailObj[detailKeyColumns[2]] = "1";
                detailKey += ";1";
            }
            if (detailSDC === "category") {
                detailObj.keyid2 = dynamicmaint.getSdcid();
            }

            detailData[newRowNum] = detailObj;
            detailIndex[detailKey] = newRowNum;
        }

        self.repaintGrid();

    };

    /**
     * Generates HTML for top right table (non-fixed headers + parameter list headers).
     *
     * @param {boolean} readonly - read only
     * @param {string} detailCollectionId - detail collection id, "sdiworkitem" or "sdidata"
     * @return {HTMLElement} inner table
     */
    function generateTrTable(readonly, detailCollectionId) {
        var i,
            $trTable,
            $row,
            $col,
            $tbody,
            $cellDiv,
            $cellDiv2,
            $headerTextDiv,
            fixedcolumns,
            detailheaderwidth,
            detailheaderheight,
            colnum,
            columns,
            $cb,
            title,
            titletooltip,
            columnwidth,
            columntype,
            inputsize,
            lookupPage,
            lookupTable,
            lookupField,
            lookupField2,
            lookupField3,
            detailcollectiontype,
            detailLink,
            detailReadOnlyRule,
            olupd,
            retrieveMode,
            addSecondary,
            btn,
            btnImg,
            headerStyle,
            headertext,
            rotation,
            headerData,
            key;

        fixedcolumns = elementConfig.fixedcolumns;
        detailheaderwidth = elementConfig.detailcollection.detailheaderwidth; //elementConfig.fixedcolumnwidth;
        detailheaderheight = elementConfig.detailcollection.detailheaderheight;
        detailcollectiontype = elementConfig.detailcollection.detailcollectionitem;
        headertext = elementConfig.detailcollection.detailheader;
        rotation = elementConfig.detailcollection.rotation;

        detailLink = elementConfig.detailcollection.detaillink;
        detailReadOnlyRule = elementConfig.detailcollection.readonlyrule;
        retrieveMode = elementConfig.detailcollection.retrievemode;

        headerStyle = "";
        if (rotation !== undefined && rotation !== "0") {
            if (sapphire.browser.ie && rotation === "90") {
                headerStyle += "style='writing-mode:tb; text-align: center; transform: rotate(" + rotation + "deg);'";  //tb-rl
            } else {
                headerStyle = "style='text-align: -webkit-center; -webkit-transform: rotate(" + rotation + "deg);-moz-transform: rotate(" + rotation + "deg);'";
            }
        }

        $trTable = $("<table class='scrollgrid_Table'></table>").attr("id", elementId + "mainttr_t");
        $row = $("<tr>").css("height", "30px");
        $tbody = $("<tbody>");
        $trTable.append($tbody);
        $tbody.append($row);




        //non-fixed columns from configuration

        colnum = 0;
        columns = elementConfig.columns;
        for (i = Number(fixedcolumns); i < columns.length; i++) {
            title = columns[i].title;
            columnwidth = columns[i].columnwidth;
            columntype = columns[i].columntype;
            titletooltip = columns[i].titletooltip;

            if (columntype !== "hidden") {
                $col = $("<td class='maintform_fieldtitle'></td>");
                if (columntype !== "readonly") {
                    $col.on("click", getSelectGridColumnFunc(columnIndex++) ) ;
                }
                if (columns[i].isparentcolumn === "Y") {
                    $col.css('background-color', "darkseagreen");
                }
                $row.append($col);
                $cellDiv = $("<div>");
                $col.append($cellDiv);
                if (columnwidth !== undefined && columnwidth !== "") {
                    $cellDiv.css("width", columnwidth + "px");
                }
                $cellDiv.html(title);
                if (titletooltip !== undefined && titletooltip !== "") {
                    $cellDiv.prop("title", titletooltip);
                }

                colnum += 1;
            }
        }

        if (detailReadOnlyRule !== undefined && detailReadOnlyRule !== "" && !readonly) {
            try {
                readonly = eval(detailReadOnlyRule);
            } catch (ignore) {
            }
        }

        //detail row selection column
        if (detailcollectiontype !== "(none)") {
            $col = $("<td class='maintform_fieldtitle'></td>");
            $row.append($col);
            $cellDiv = $("<div>");
            $col.append($cellDiv);
            $cellDiv.css("width", "20px");
        }

        //checkbox headers
        for (i = 0; i < detailCollection.length; i++) {
            $col = $("<td class='maintform_fieldtitle'></td>");
            if (columntype !== "readonly") {
                $col.on("click", getSelectGridColumnFunc(columnIndex++) ) ;
            }
            $row.append($col);
            $cellDiv = $("<div>");
            $col.append($cellDiv);
            if (detailheaderwidth === undefined || detailheaderwidth === "") {
                if (headerStyle !== "") {
                    detailheaderwidth = 40;
                } else {
                    detailheaderwidth = 80;
                }
            }
            $cellDiv.css("width", detailheaderwidth + "px");
            $cellDiv.css("overflow", "hidden");
            if (headerStyle !== "") {
                if (detailheaderheight === undefined || detailheaderheight === "") {
                    detailheaderheight = 80;
                }
                $cellDiv.css("height", detailheaderheight + "px");
            } else {
                $col.css({"text-align": "center", "vertical-align": "bottom"});
            }

            $headerTextDiv = $("<div " + headerStyle + ">");
            if ((!sapphire.browser.ie || sapphire.browser.isHtml5Avail()) && headerStyle !== "") {
                $headerTextDiv.css("position", "relative");
                $headerTextDiv.css("width", detailheaderheight + "px");
                $headerTextDiv.css("height", detailheaderwidth + "px");
                $headerTextDiv.css("left", ((Number(detailheaderwidth) - Number(detailheaderheight)) / 2) + "px");
                $headerTextDiv.css("top", ((Number(detailheaderheight) - Number(detailheaderwidth)) / 2) + "px");
            }
            $cellDiv.append($headerTextDiv);

            //Print title. Need to replace empty version fields with letter C (current)
            headerData = {};
            for (key in detailCollection[i]) {
                if (detailCollection[i].hasOwnProperty(key)) {
                    headerData[key] = detailCollection[i][key];
                }
            }
            if (headerData.workitemversionid === "" || headerData.workitemversionid === undefined) {
                headerData.workitemversionid = "C";
            }
            if (headerData.paramlistversionid === "" || headerData.paramlistversionid === undefined) {
                headerData.paramlistversionid = "C";
            }
            if (headerData.specversionid === "" || headerData.specversionid === undefined) {
                headerData.specversionid = "C";
            }
            $headerTextDiv.html(dynamicmaint.replaceVar(headertext, headerData));
            $headerTextDiv.prop("title", $headerTextDiv.html());

            $cellDiv2 = $("<div>");
            $col.append($cellDiv2);
            $cellDiv2.css("text-align", "center");

            //$cellDiv.append($("<br>"));

            if (!readonly) {

                //left arrow
                if (elementConfig.detailcollection.orderbuttons === "Y") {
                    btn = document.createElement("button");
                    btn.className = "downbutton";
                    btn.type = "button";
                    btn.title = sapphire.translate( "Move left" );
                    btn.style.width = "20px";
                    $cellDiv2.append(btn);
                    if (!sapphire.browser.ie) {
                        btn.type = "button";
                    }
                    btn.tabIndex = -1;

                    btnImg = document.createElement("img");
                    if (dynamicmaint.getLayoutStyle() === "lv71") {
                        btnImg.width = "14";
                        btnImg.height = "14";
                        btnImg.src="WEB-CORE/imageref/flat/16/flat_black_arrow1_left.svg";
                    } else {
                        btnImg.src = "WEB-CORE/imageref/basic_application_icons/arrows_and_navigation/standard_arrows/16/arrow_left_blue.png";
                    }
                    btnImg.border = 0;
                    btn.appendChild(btnImg);
                    addMoveColumnEvent(btn, i, true);
                }

                $cb = $("<input>", {type: "checkbox"});
                $cellDiv2.append($cb);
                addDetailColumnSelectedEvent($cb, i);

                //left arrow
                if (elementConfig.detailcollection.orderbuttons === "Y") {
                    btn = document.createElement("button");
                    btn.className = "downbutton";
                    btn.type = "button";
                    btn.title = sapphire.translate( "Move right" );
                    btn.style.width = "20px";
                    $cellDiv2.append(btn);
                    if (!sapphire.browser.ie) {
                        btn.type = "button";
                    }
                    btn.tabIndex = -1;

                    btnImg = document.createElement("img");
                    if (dynamicmaint.getLayoutStyle() === "lv71") {
                        btnImg.width = "14";
                        btnImg.height = "14";
                        btnImg.src="WEB-CORE/imageref/flat/16/flat_black_arrow1_right.svg";
                    } else {
                        btnImg.src = "WEB-CORE/imageref/basic_application_icons/arrows_and_navigation/standard_arrows/16/arrow_right_blue.png";
                    }
                    btn.appendChild(btnImg);
                    addMoveColumnEvent(btn, i, false);
                }
            }
            colnum += 1;
        }

        //extra column for new paramlist/workitem/spec/role/category selection
        addSecondary = elementConfig.detailcollection.addsecondary;

        if (!readonly && (retrieveMode !== "All SDIs" || addSecondary === "Y") && ((detailcollectiontype !== "(none)" && detailcollectiontype !== "sdidataitem") || (detailLink !== undefined && detailLink !== ""))) {
            $col = $("<td class='maintform_fieldtitle'></td>");
            $row.append($col);
            $cellDiv = $("<div>");
            $col.append($cellDiv);
            $cellDiv.css({"text-align": "center", "vertical-align": "bottom"});
            $cellDiv.css({"width": "90px"});

            if (retrieveMode !== "All SDIs") {

                columnManager.init(0, detailCollectionId, elementId);
                inputsize = 6;
                lookupPage = elementConfig.detailcollection.detaillookup.lookuppage;

                if (detailCollectionId === "sdidata") {
                    lookupTable = columnManager.lookupColumnObj("paramlistid", "", inputsize, false, false, true, lookupPage, elementId, 101, true, null, elementConfig.detailcollection.detaillookup.lookupcolumns);
                    lookupField2 = columnManager.hiddenColumnObj("paramlistversionid", "", null, true);
                    $cellDiv.append(lookupField2);
                    lookupField3 = columnManager.hiddenColumnObj("variantid", "", null, true);
                    $cellDiv.append(lookupField3);
                } else if (detailCollectionId === "sdiworkitem") {
                    lookupTable = columnManager.lookupColumnObj("workitemid", "", inputsize, false, false, true, lookupPage, elementId, 101, true, null, elementConfig.detailcollection.detaillookup.lookupcolumns);
                    try {
                        olupd = window["oLUPD_" + elementId + "_workitemid"];
                        if (olupd && olupd.columns && olupd.columns.length > 1) {
                            lookupField2 = columnManager.hiddenColumnObj("workitemversionid", "", null, true);
                            $cellDiv.append(lookupField2);
                        }
                    } catch (ignore) {
                    }
                } else if (detailCollectionId === "sdispec") {
                    lookupTable = columnManager.lookupColumnObj("specid", "", inputsize, false, false, true, lookupPage, elementId, 101, true, null, elementConfig.detailcollection.detaillookup.lookupcolumns);
                    try {
                        olupd = window["oLUPD_" + elementId + "_specid"];
                        if (olupd && olupd.columns && olupd.columns.length > 1) {
                            lookupField2 = columnManager.hiddenColumnObj("specversionid", "", null, true);
                            $cellDiv.append(lookupField2);
                        }
                    } catch (ignore) {
                    }
                } else if (detailCollectionId === "sdirole") {
                    lookupTable = columnManager.lookupColumnObj("roleid", "", inputsize, false, false, true, lookupPage, elementId, 101, true);
                } else {
                    lookupTable = columnManager.lookupColumnObj(detailCollectionId + "id", "", inputsize, false, false, true, lookupPage, elementId, 101, true, null, elementConfig.detailcollection.detaillookup.lookupcolumns);
                    if ( detailKeyColumns.length > 1 ) {
                        lookupField2 = columnManager.hiddenColumnObj( detailKeyColumns[1], "", null, true );
                        $cellDiv.append( lookupField2 );
                    }
                }

                lookupField = lookupTable.firstChild.firstChild.firstChild.firstChild; //tbody->tr->td->input
                sapphire.events.attachEvent(lookupField, "onchange", function () {
                    dynamicmaint.setFocusFieldId(lookupField.id);
                    if (detailCollectionId === "sdiworkitem") {
                        //wait some time so that all key fields get populated
                        setTimeout(function () {
                            dataLoader.workitemEntered(elementId, lookupField, lookupField2, getAllKeyid1(), dynamicmaint.getKeyid2());
                        }, 50);
                    }
                    if (detailCollectionId === "sdidata") {
                        //wait some time so that all key fields get populated
                        setTimeout(function () {
                            dataLoader.paramlistEntered(elementId, lookupField, lookupField2, lookupField3, getAllKeyid1(), dynamicmaint.getKeyid2());
                        }, 50);
                    }
                    if (detailCollectionId === "sdispec") {
                        setTimeout(function () {
                            dataLoader.specEntered(elementId, lookupField, lookupField2, getAllKeyid1(), dynamicmaint.getKeyid2());
                        }, 50);
                    }
                    if (detailCollectionId === "sdirole") {
                        dataLoader.roleEntered(elementId, lookupField, getAllKeyid1());
                    }
                    if (detailCollectionId === "category") {
                        dataLoader.categoryEntered(elementId, lookupField, getAllKeyid1());
                    }
                    if (detailCollectionId === elementId + "m2m") {
                        setTimeout( function () {
                            dataLoader.detailKeyEntered( elementId, detailSDC, lookupField, lookupField2, lookupField3, elementId + "m2m",
                                dynamicmaint.getKeyid1(), dynamicmaint.getKeyid2(), dynamicmaint.getKeyid3() );
                        }, 50 );
                    }
                    var objDiv = document.getElementById(elementId + "maintbr_div");
                    objDiv.scrollLeft = objDiv.scrollWidth;
                });
                $cellDiv.append(lookupTable);

            }

            if (addSecondary === "Y") {
                btn = document.createElement("button");
                $cellDiv.append(btn);
                if ( !(sapphire.browser.ie && sapphire.browser.version < 11) ) {
                    btn.type = "button";
                }
                btn.tabIndex = -1;
                btn.id = "addnewsecondary";

                btnImg = document.createElement("img");
                btnImg.src = "WEB-CORE/images/gif/Add.gif";
                btn.appendChild(btnImg);
                sapphire.events.attachEvent(btn, "onclick", function () {
                    //todo: translations
                    sapphire.ui.dialog.prompt(sapphire.translate("New Item"), sapphire.translate("Enter new item ID"), "", varName + ".addNewSecondaryCallback", true);
                });
            }

        }
        return $trTable.get(0);
    }

    function getAllKeyid1() {

        var keyid1, primaryData, j, dataRow, keyColumns, keyCol3, keyCol2, keyCol1, arrKeyColumns, keyids, rowId ,rowStatus;


        keyColumns = dynamicmaint.getKeyColumns();
        if (keyColumns === "") {
            keyColumns = "keyid1";
        }
        arrKeyColumns = keyColumns.split(";");
        keyCol1 = arrKeyColumns[0];
        keyCol2 = "";
        keyCol3 = "";
        if (arrKeyColumns.length > 1) {
            keyCol2 = arrKeyColumns[1];
        }
        if (arrKeyColumns.length > 2) {
            keyCol3 = arrKeyColumns[2];
        }

        keyids = "";


        primaryData = dynamicmaint.getFormData("primary");

        for (j = 0; j < primaryData.length; j++) {
            dataRow = primaryData[j];

            rowStatus = dataRow.__rowstatus;
            if (rowStatus === "X") {
                continue;
            }

            rowId = dataRow.__rowid;
            keyid1 = dataRow[keyCol1];

            if (keyid1 === undefined) {
                keyid1 = "[keyid1#" + rowId + "]";
            }

            if (keyids.length > 0) {
                keyids = keyids + ";";
            }
            keyids = keyids + keyid1;

        }


        return keyids;

    }

    function createBLRowTemplate(columns, fixedColumns) {
        var i,
            row,
            columntype,
            col;

        lRowTemplate = document.createDocumentFragment();
        row = document.createElement("tr");
        row.style.height = "30px";

        //checkbox column
        if (elementConfig.rowselector !== "none") {
            col = tdTemplate.cloneNode(true).firstChild;
            row.appendChild(col);
        }

        //fixed columns
        for (i = 0; i < Number(fixedColumns) && i < columns.length; i++) {
            columntype = columns[i].columntype;
            if (columntype !== "hidden") {
                col = tdTemplate.cloneNode(true).firstChild;
                row.appendChild(col);
            }
        }

        lRowTemplate.appendChild(row);
    }

    function attachRowSelectEvent(checkBox) {
        sapphire.events.attachEvent(checkBox, "click", function () {
            var rowId,
                elements,
                i;

            //unselect others if this is a radio button
            if (checkBox.type === "radio") {
                //thanks to IE, we need to get all inputs and see if name OR submitName attribute matches the column id
                elements = document.getElementsByTagName("input");
                for (i = 0; i < elements.length; i++) {
                    if (elements[i].name === checkBox.name || sapphire.util.dom.getAttribute(elements[i], "submitName") === checkBox.name) {
                        rowId = elements[i].id.substring(0, elements[i].id.length - 3);
                        $("#" + rowId + "_l").removeClass("row_selected_blue");
                        $("#" + rowId + "_r").removeClass("row_selected_blue");
                    }
                }
            }

            rowId = checkBox.id.substring(0, checkBox.id.length - 3);
            if (checkBox.checked) {
                $("#" + rowId + "_l").addClass("row_selected_blue");
                $("#" + rowId + "_r").addClass("row_selected_blue");
            } else {
                $("#" + rowId + "_l").removeClass("row_selected_blue");
                $("#" + rowId + "_r").removeClass("row_selected_blue");
            }
        });
    }

    /**
     * Generate bottom left table (with fixed columns).
     *
     * @param {object} parentDiv - parent div
     * @param {array} primaryData - primary data rows
     * @param {array} parentData - parent data rows
     */
    function generateBlTable(parentDiv, primaryData, parentData, attributeData) {
        var i,
            j,
            $blTable,
            $tbody,
            row,
            col,
            cellDiv,
            tabIndex,
            keyColumns,
            arrKeyColumns,
            keyCol1,
            keyCol2,
            keyCol3,
            columns,
            fixedColumns,
            dataRow,
            rowid,
            lockedBy,
            img,
            cb,
            isReadonly,
            attributeReadonly,
            columnid,
            columntype,
            events,
            ev,
            value,
            keyid,
            colnum,
            readOnlyRule,
            readOnlyByRule,
            isKeyCol,
            rowStatus,
            columnObj,
            primaryRowForParent,
            fieldDataRow,
            datasource;

        tabIndex = 0;

        columns = elementConfig.columns;
        fixedColumns = elementConfig.fixedcolumns;
        if (fixedColumns > columns.length) {
            fixedColumns = columns.length;
        }
        keyColumns = dynamicmaint.getKeyColumns();
        arrKeyColumns = keyColumns.split(";");
        keyCol1 = arrKeyColumns[0];
        keyCol2 = "";
        keyCol3 = "";
        if (arrKeyColumns.length > 1) {
            keyCol2 = arrKeyColumns[1];
        }
        if (arrKeyColumns.length > 2) {
            keyCol3 = arrKeyColumns[2];
        }

        $blTable = $("<table class='scrollgrid_Table'></table>").attr("id", elementId + "maintbl_t");
        $tbody = $("<tbody>");
        $blTable.append($tbody);
        parentDiv.appendChild($blTable.get(0));

        createBLRowTemplate(columns, fixedColumns);

        for (j = 0; j < primaryData.length; j++) {
            dataRow = primaryData[j];
            /*jslint nomen:true*/
            rowid = dataRow.__rowid;
            rowStatus = dataRow.__rowstatus;
            if (rowStatus === "X") {
                continue;
            }
            lockedBy = "";
            if (dataRow.__lockedby !== undefined) {
                lockedBy = dataRow.__lockedby;
            }
            readOnlyByRule = false;
            try {
                readOnlyRule = elementConfig.readonlyrule;
                if (readOnlyRule !== undefined && readOnlyRule.trim() !== "") {
                    readOnlyRule = dynamicmaint.replaceVar(readOnlyRule, dataRow);
                    readOnlyByRule = eval(readOnlyRule);
                }
            } catch (ignore) {
            }

            row = lRowTemplate.cloneNode(true).firstChild;
            row.id = rowid + "_l";
            $blTable.append(row);

            keyid = dataRow[keyCol1];
            if (keyid === undefined) {
                keyid = "[keyid1#" + rowid + "]";
            }
            if (keyCol2 !== "") {
                keyid += "|" + dataRow[keyCol2];
            }
            if (keyCol3 !== "") {
                keyid += "|" + dataRow[keyCol3];
            }

            attachRowFocusEvent(row, keyid || "", j);

            //checkbox column
            colnum = 0;
            if (elementConfig.rowselector !== "none") {
                colnum = 1;
                col = row.firstChild;
                cellDiv = col.firstChild;

                if (lockedBy !== "") {
                    img = document.createElement("img");
                    cellDiv.appendChild(img);
                    img.title = dynamicmaint.msg_lockedby + " " + lockedBy;
                    img.src = "WEB-CORE/elements/images/locked.gif";
                } else if (elementConfig.rowselector === "radiobutton") {
                    cb = document.createElement("input");
                    cb.type = "radio";
                    cellDiv.appendChild(cb);
                    cb.id = rowid + "_cb";
                    cb.name = elementId + "_selector";
                    cb.value = keyid;
                    attachRowSelectEvent(cb);
                } else {
                    cb = document.createElement("input");
                    cb.type = "checkbox";
                    cellDiv.appendChild(cb);
                    cb.id = rowid + "_cb";
                    cb.name = elementId + "_selector";
                    cb.value = keyid;
                    attachRowSelectEvent(cb);
                }
            }

            columnManager.init(j, "primary");

            isReadonly = ((dynamicmaint.getPageMode() !== "add" && dynamicmaint.getPageMode() !== "edit") || lockedBy !== "" || readOnlyByRule);

            for (i = 0; i < fixedColumns && i < columns.length; i++) {
                attributeReadonly = false;
                columntype = columns[i].columntype;

                datasource = columns[i].datasource;
                fieldDataRow = dataRow;
                if (datasource === "parent") {
                    fieldDataRow = parentData[dynamicmaint.findParentRow(j)];
                    primaryRowForParent = fieldDataRow.__firstprimaryrow;
                } else if (datasource === "attribute") {
                    columns[i].columnid = columns[i].attributeprops.attributeid;
                    fieldDataRow = attributeData[dynamicmaint.findAttributeRow(dataRow[keyCol1] === undefined ? "[keyid1#" + j + "]" : dataRow[keyCol1], dataRow[keyCol2], dataRow[keyCol3], columns[i].attributeprops.attributeid, columns[i].attributeprops.attributeinstance, columns[i].attributeprops.addnew === "Force", undefined)];
                    if (columns[i].attributeprops.addnew === "Never" && fieldDataRow.__rowstatus === "X") {
                        attributeReadonly = true;
                    }
                }

                columnManager.init(j, datasource, "mm");
                if (columntype === "hidden") {
                    columnid = columns[i].columnid;
                    value = fieldDataRow[columnid + "__"];
                    if (value === undefined) {
                        value = fieldDataRow[columnid];
                    }
                    events = JSON.parse(JSON.stringify(columns[i].events));
                    for (ev in events) {
                        if (events.hasOwnProperty(ev)) {
                            events[ev].javascript = events[ev].javascript.replace(/\[rownum\]/g, String(j));
                            events[ev].javascript = dynamicmaint.replaceVar(events[ev].javascript, fieldDataRow);
                        }
                    }
                    $("body").append(columnManager.hiddenColumnObj(columnid, value, events));
                } else {
                    col = row.childNodes[colnum];
                    cellDiv = col.firstChild;

                    isKeyCol = (columns[i].columnid === keyCol1 || columns[i].columnid === keyCol2 || columns[i].columnid === keyCol3) && fieldDataRow.__rowstatus !== "A";

                    columnObj = columnManager.createObject(elementId, columns[i], fieldDataRow, cellDiv, tabIndex, isReadonly || attributeReadonly, undefined, true);

                    if (elementConfig.rowselector === "none" && lockedBy !== "" && colnum === 0) {
                        img = document.createElement("img");
                        cellDiv.appendChild(img);
                        img.title = dynamicmaint.msg_lockedby + " " + lockedBy;
                        img.src = "WEB-CORE/elements/images/locked.gif";
                    }

                    if (datasource === "parent") {
                        //disable editing for parent columns if they are not on the first parent row,
                        //which is the only one editable.
                        if (primaryRowForParent !== dataRow["__rowid"]) {
                            columnObj.disabled = "true";
                        }
                    }

                    tabIndex += 1;
                    colnum += 1;
                }
            }
        }
    }

    function getCheckboxTemplate(checked, title, rowid, colNum, detailCollectionId) {
        var template, td, cellDiv, cb;

        template = checkboxTemplate.cloneNode(true);
        td = template.firstChild;
        cellDiv = td.firstChild;
        cb = cellDiv.firstChild;
        if (title !== null && title !== "") {
            td.title = title;
        }
        cb.checked = checked;
        cb.id = rowid + "_cb";
        cb.name = elementId + colNum;
        sapphire.events.attachEvent(cb, "onclick", function () {
            self.checkboxSelected(cb, detailCollectionId);
        });

        return template.firstChild;
    }

    function getDisabledCheckboxTemplate(checked, title, rowid, colNum) {
        var template, td, cellDiv, cb;

        template = disabledCheckboxTemplate.cloneNode(true);
        td = template.firstChild;
        cellDiv = td.firstChild;
        cb = cellDiv.firstChild;
        if (title !== null && title !== "") {
            td.title = title;
        }
        cb.checked = checked;
        cb.id = rowid + "_cb";
        cb.name = elementId + colNum;
        sapphire.events.attachEvent(cb, "onclick", function () {
            return false;
        });
        sapphire.events.attachEvent(cb, "onkeydown", function () {
            return false;
        });

        return template.firstChild;
    }

    function createBRRowTemplate(columns, fixedColumns) {
        var i,
            row,
            columntype,
            col;

        rRowTemplate = document.createDocumentFragment();
        row = document.createElement("tr");
        row.style.height = "30px";

        for (i = Number(fixedColumns); i < columns.length; i++) {
            columntype = columns[i].columntype;
            if (columntype !== "hidden") {
                col = tdTemplate.cloneNode(true).firstChild;
                row.appendChild(col);
            }
        }

        rRowTemplate.appendChild(row);
    }

    function createDetailCheckboxTemplate() {
        var $col, $cellDiv, $cb;

        //enabled checkbox

        checkboxTemplate = document.createDocumentFragment();
        $col = $("<td class='maintform_field'></td>", {"noWrap": true}).css("text-align", "center");
        $cellDiv = $("<div>");
        $col.append($cellDiv);
        $cb = $("<input type='checkbox'>");
        $cellDiv.append($cb);
        checkboxTemplate.appendChild($col.get(0));

        //disabled checkbox

        disabledCheckboxTemplate = document.createDocumentFragment();
        $col = $("<td class='maintform_field'></td>", {"noWrap": true}).css("text-align", "center");
        $cellDiv = $("<div>");
        $col.append($cellDiv);
        $cb = $("<input type='checkbox'>")
            .attr("locked", "Y")
            .prop("disabled", true);

        $cellDiv.append($cb);

        disabledCheckboxTemplate.appendChild($col.get(0));
    }

    /**
     * Creates detail checkboxes
     *
     * @param {object} detailCollection
     * @param {string} detailCollectionId
     * @param {object} detailData
     * @param {object} row
     * @param {string} keyid
     * @param {string} lockedBy
     * @param {boolean} isReadonly
     * @param {string} tooltip
     * @param {string} detaildisabled - detail disabled JS rule
     */
    function printDetailCheckboxes(detailCollection, detailCollectionId, detailData, row, keyid, lockedBy, isReadonly, tooltip, detaildisabled) {
        var i,
            j,
            detailLockedBy,
            detailRow,
            checked,
            rowid,
            col,
            cellDiv,
            rowstatus,
            disabled,
            newrownum,
            img,
            title,
            datasetstatus,
            checkbox,
            rowNum,
            arrKeyid,
            keyid1,
            keyid2,
            keyid3,
            extraColumnConfig,
            extraColumnId,
            extraColumnType,
            detailRowNum,
            headerDiv,
            detailKey,
            extraColumnDiv,
            extraColumnTable,
            tr,
            td,
            showStatusColors,
            styles,
            styleColumn,
            styleValue,
            styleBgColor;

        //row detail selection checkbox
        if (detailCollectionId !== "(none)") {
            col = tdTemplate.cloneNode(true).firstChild;
            col.className = "maintform_fieldtitle";
            row.appendChild(col);
            cellDiv = col.firstChild;
            checkbox = document.createElement("input");
            checkbox.type = "checkbox";
            cellDiv.appendChild(checkbox);
            rowNum = row.id.substring(2, row.id.length - 2);
            sapphire.events.attachEvent(checkbox, "onclick", function () {
                self.detailRowSelected(checkbox, rowNum);
            });
        }

        arrKeyid = keyid.split("|");
        keyid1 = arrKeyid[0];
        if (arrKeyid.length > 1) {
            keyid2 = arrKeyid[1];
        } else {
            keyid2 = "(null)";
        }
        if (arrKeyid.length > 2) {
            keyid3 = arrKeyid[2];
        } else {
            keyid3 = "(null)";
        }


        for (i = 0; i < detailCollection.length; i++) {
            detailLockedBy = "";

            checked = false;
            rowid = "";
            detailRow = itemHasDetail(keyid, detailCollection[i], detailData, detailCollectionId);
            if (detailRow !== null) {
                /*jslint nomen:true*/
                rowstatus = detailRow.__rowstatus;
                detailRow.usersequence = detailCollection[i].usersequence;
                detailRow.usersequence__ = detailCollection[i].usersequence;
                if (rowstatus !== "X" && rowstatus !== "D") {
                    checked = true;
                }
                /*jslint nomen:true*/
                if (detailRow.__lockedby !== undefined) {
                    detailLockedBy = detailRow.__lockedby;
                }
                rowid = detailRow.__rowid;
            } else { //If detail item is not present, add a row anyway with correct workitem id etc. and set status to X (virtual, not shown).
                //If the checkbox is checked by user later, we don't need to add a new row (actually we can't, because
                //we don't know the keys...), we just update the row status.
                newrownum = detailData.length;
                rowid = detailCollectionId + newrownum;
                detailData[newrownum] = {};
                detailData[newrownum].__rowid = rowid;
                detailData[newrownum].__rowstatus = "X";
                detailData[newrownum].sdcid = dynamicmaint.getSdcid();
                detailData[newrownum].keyid1 = keyid1;
                detailData[newrownum].usersequence = detailCollection[i].usersequence;
                detailData[newrownum].usersequence__ = detailCollection[i].usersequence;
                if (keyid2 !== "" && detailCollectionId !== "category" && detailCollectionId !== "role") {
                    detailData[newrownum].keyid2 = keyid2;
                }
                if (keyid3 !== "" && detailCollectionId !== "category" && detailCollectionId !== "role") {
                    detailData[newrownum].keyid3 = keyid3;
                }

                detailKey = keyid1 + ";" + keyid2 + ";" + keyid3;

                for (j = 0; j < detailKeyColumns.length; j++) {
                    detailData[newrownum][detailKeyColumns[j]] = detailCollection[i][detailKeyColumns[j]];
                    detailKey += ";" + detailCollection[i][detailKeyColumns[j]];
                }

                detailIndex[detailKey] = newrownum;

                detailRow = detailData[newrownum];
            }


            if (lockedBy === "" && detailLockedBy !== "") {
                col = tdTemplate.cloneNode(true).firstChild;
                cellDiv = col.firstChild;
                row.appendChild(col);

                if (tooltip !== undefined) {
                    col.title = dynamicmaint.replaceVar(tooltip, detailRow);
                }

                img = document.createElement("img");
                cellDiv.appendChild(img);
                img.title = dynamicmaint.msg_lockedby + " " + detailLockedBy;
                img.src = "WEB-CORE/elements/images/locked.gif";
            } else {
                disabled = false;
                /*jslint nomen:true*/
                if (detailRow.__rowstatus !== "A" && detailRow.__rowstatus !== "X" && detailRow.__virtual !== "Y" && detaildisabled !== undefined && detaildisabled !== "") {
                    disabled = dynamicmaint.evalRule(dynamicmaint.replaceVar(detaildisabled, detailRow));
                }

                title = dynamicmaint.replaceVar(tooltip, detailRow);

                if (isReadonly || detailLockedBy !== "" || disabled) {
                    col = getDisabledCheckboxTemplate(checked, title, rowid, i);
                } else {
                    col = getCheckboxTemplate(checked, title, rowid, i, detailCollectionId);
                }
                row.appendChild(col);
            }

            //print extra columns
            extraColumnConfig = elementConfig.detailcollection.detailcolumns;
            if (extraColumnConfig && extraColumnConfig.length > 0) {
                extraColumnDiv = document.createElement("div");
                extraColumnDiv.id = rowid + "_extradiv";
                col.appendChild(extraColumnDiv);

                if (checked) {
                    extraColumnDiv.style.display = "block";
                } else {
                    extraColumnDiv.style.display = "none";
                }

                extraColumnTable = document.createElement("table");
                extraColumnTable.cellpadding = 0;
                extraColumnTable.cellspacing = 0;
                extraColumnTable.style.cellPadding = 0;
                extraColumnTable.style.cellSpacing = 0;
                extraColumnTable.style.borderCollapse = "collapse";
                extraColumnTable.style.borderSpacing = 0;
                extraColumnDiv.appendChild(extraColumnTable);

                for (j = 0; j < extraColumnConfig.length; j++) {

                    extraColumnId = extraColumnConfig[j].columnid;
                    extraColumnType = extraColumnConfig[j].columntype;
                    if (extraColumnType === undefined || extraColumnType === "") {
                        extraColumnType = "hidden";
                    }
                    if (extraColumnType !== "hidden") {
                        tr = extraColumnTable.insertRow(-1);
                        td = tr.insertCell(0);
                        td.style.textAlign = "right";
                        detailRowNum = detailRow.__rowid.substring(detailCollectionId.length);
                        headerDiv = document.createElement("div");
                        headerDiv.innerHTML = (extraColumnConfig[j].title || "") + "&nbsp;";
                        td.appendChild(headerDiv);

                        td = tr.insertCell(1);
                        td.style.textAlign = "left";
                        columnManager.init(detailRowNum, detailCollectionId, detailCollectionId);

                        columnManager.createObject(elementId, extraColumnConfig[j], detailRow, td, 0, (isReadonly || detailLockedBy !== "" || disabled || lockedBy !== "" || detailLockedBy !== ""), extraColumnId, false);
                    }
                }
            }

            showStatusColors = true;
            if (elementConfig.detailcollection.styles !== undefined && elementConfig.detailcollection.styles.statuscolors === "N") {
                showStatusColors = false;
            }

            if (showStatusColors) {
                if (detailCollectionId === "sdidata") {
                    datasetstatus = detailRow.datasetstatus;
                    if (datasetstatus === "Completed") {
                        col.style.backgroundColor = "#CFE9CF";
                    }
                    if (datasetstatus === "Cancelled") {
                        col.style.backgroundColor = "#E9CFCF";
                    }
                    if (datasetstatus === "Released") {
                        col.style.backgroundColor = "#E9E9CF";
                    }
                }
                if (detailCollectionId === "sdiworkitem") {
                    datasetstatus = detailRow.workitemstatus;
                    if (datasetstatus === "Completed") {
                        col.style.backgroundColor = "#CFE9CF";
                    }
                    if (datasetstatus === "Cancelled") {
                        col.style.backgroundColor = "#E9CFCF";
                    }
                    if (datasetstatus === "Released") {
                        col.style.backgroundColor = "#E9E9CF";
                    }
                }
            }

            if (elementConfig.detailcollection.styles !== undefined && elementConfig.detailcollection.styles.styles !== undefined) {
                styles = elementConfig.detailcollection.styles.styles;
                for (j = 0; j < styles.length; j++) {
                    styleColumn = styles[j].columnid;
                    styleValue = styles[j].value;
                    styleBgColor = styles[j].backgroundcolor;
                    if (detailRow[styleColumn] === styleValue && styleBgColor !== undefined) {
                        col.style.backgroundColor = styleBgColor;
                    }
                }
            }
        }
    }

    /**
     * Create bottom right table.
     *
     * @param {object} parentDiv - parent div
     * @param {object} primaryData - primary data rows
     * @param {object} parentData - Parent data rows
     * @param {object} detailData - detail rows
     * @param {boolean} readonly - is the page read-only?
     * @param {string} detailCollectionId - detail collection datasource id
     */
    function generateBrTable(parentDiv, primaryData, parentData, attributeData, detailData, readonly, detailCollectionId) {
        var i,
            j,
            $brTable,
            $tbody,
            row,
            col,
            rowId,
            cellDiv,
            tabIndex,
            columns,
            fixedcolumns,
            tooltip,
            detaildisabled,
            keyColumns,
            arrKeyColumns,
            keyCol1,
            keyCol2,
            keyCol3,
            dataRow,
            lockedBy,
            isReadonly,
            columnid,
            columntype,
            value,
            events,
            ev,
            keyid,
            colNum,
            detailcollectiontype,
            detailLink,
            readOnlyRule,
            readOnlyByRule,
            detailReadOnlyRule,
            detailReadOnly,
            retrieveMode,
            addSecondary,
            primaryRowForParent,
            columnObj,
            rowStatus,
            attributeRowNum;

        tabIndex = 200;

        columns = elementConfig.columns;
        fixedcolumns = elementConfig.fixedcolumns;
        detailcollectiontype = elementConfig.detailcollection.detailcollectionitem;
        detailLink = elementConfig.detailcollection.detaillink;
        detailReadOnlyRule = elementConfig.detailcollection.readonlyrule;
        retrieveMode = elementConfig.detailcollection.retrievemode;

        if (detailReadOnlyRule !== undefined && detailReadOnlyRule !== "" && !readonly) {
            try {

                detailReadOnly = eval(detailReadOnlyRule);
            } catch (ignore) {
            }
        }

        keyColumns = dynamicmaint.getKeyColumns();
        if (keyColumns === "") {
            keyColumns = "keyid1";
        }
        arrKeyColumns = keyColumns.split(";");
        keyCol1 = arrKeyColumns[0];
        keyCol2 = "";
        keyCol3 = "";
        if (arrKeyColumns.length > 1) {
            keyCol2 = arrKeyColumns[1];
        }
        if (arrKeyColumns.length > 2) {
            keyCol3 = arrKeyColumns[2];
        }


        $brTable = $("<table class='scrollgrid_Table'></table>").attr("id", elementId + "maintbr_t");
        $tbody = $("<tbody>");
        $brTable.append($tbody);
        parentDiv.appendChild($brTable.get(0));

        createDetailCheckboxTemplate();
        createBRRowTemplate(columns, fixedcolumns);

        for (j = 0; j < primaryData.length; j++) {
            dataRow = primaryData[j];
            rowStatus = dataRow.__rowstatus;
            if (rowStatus === "X") {
                continue;
            }

            lockedBy = "";
            /*jslint nomen:true*/
            if (dataRow.__lockedby !== undefined) {
                lockedBy = dataRow.__lockedby;
            }
            readOnlyByRule = false;
            try {
                readOnlyRule = elementConfig.readonlyrule;

                if (readOnlyRule !== undefined && readOnlyRule.trim() !== "") {
                    readOnlyRule = dynamicmaint.replaceVar(readOnlyRule, dataRow);
                    readOnlyByRule = eval(readOnlyRule);
                }
            } catch (ignore) {
            }
            isReadonly = ((dynamicmaint.getPageMode() !== "add" && dynamicmaint.getPageMode() !== "edit") || lockedBy !== "" || readOnlyByRule);
            rowId = dataRow.__rowid;

            row = rRowTemplate.cloneNode(true).firstChild;
            row.id = rowId + "_r";
            $brTable.append(row);

            keyid = dataRow[keyCol1];
            if (keyid === undefined) {
                keyid = "[keyid1#" + rowId + "]";
            }

            if (keyCol2 !== "") {
                keyid += "|" + dataRow[keyCol2];
            }
            if (keyCol3 !== "") {
                keyid += "|" + dataRow[keyCol3];
            }
            attachRowFocusEvent(row, keyid || "", j);

            columnManager.init(j, "primary");


            //PRINT PRIMARY DATA (non-fixed cols)
            colNum = 0;
            for (i = Number(fixedcolumns); i < columns.length; i++) {
                columntype = columns[i].columntype;
                var datasource = columns[i].datasource;

                var fieldDataRow = dataRow;
                if (datasource === "parent") {
                    fieldDataRow = parentData[dynamicmaint.findParentRow(j)];
                    primaryRowForParent = fieldDataRow.__firstprimaryrow;
                } else if (datasource === "attribute") {
                    columns[i].columnid = columns[i].attributeprops.attributeid;
                    attributeRowNum = dynamicmaint.findAttributeRow(dataRow[keyCol1] === undefined ? "[keyid1#" + j + "]" : dataRow[keyCol1], dataRow[keyCol2], dataRow[keyCol3], columns[i].attributeprops.attributeid, columns[i].attributeprops.attributeinstance, columns[i].attributeprops.addnew === "Force", undefined)
                    fieldDataRow = attributeData[attributeRowNum];
                    if (columns[i].attributeprops.addnew === "Never") {
                        isReadonly = true;
                    }
                }

                columnManager.init(j, datasource, "mm");

                if (columntype === "hidden") {
                    columnid = columns[i].columnid;
                    value = dataRow[columnid + "__"];
                    if (value === undefined) {
                        value = fieldDataRow[columnid];
                    }
                    if (columns[i].events) {
                        events = JSON.parse(JSON.stringify(columns[i].events));
                        for (ev in events) {
                            if (events.hasOwnProperty(ev)) {
                                events[ev].javascript = events[ev].javascript.replace(/\[rownum\]/g, String(j));
                                events[ev].javascript = dynamicmaint.replaceVar(events[ev].javascript, fieldDataRow);
                            }
                        }
                    } else {
                        events = {};
                    }
                    $("body").append(columnManager.hiddenColumnObj(columnid, value, events));
                } else {
                    col = row.childNodes[colNum];
                    colNum += 1;
                    cellDiv = col.firstChild;
                    //$row.append(col);

                    columnObj = columnManager.createObject(elementId, columns[i], fieldDataRow, cellDiv, tabIndex, isReadonly,  undefined,true);
                    if (datasource === "parent") {
                        //disable editing for parent columns if they are not on the first parent row,
                        //which is the only one editable.
                        if (primaryRowForParent !== dataRow["__rowid"]) {
                            columnObj.disabled = "true";
                        }
                    }
                    tabIndex += 1;
                }
            }

            //PRINT CHECKBOXES
            tooltip = elementConfig.detailcollection.tooltip;
            detaildisabled = elementConfig.detailcollection.detaildisabled;
            addSecondary = elementConfig.detailcollection.addsecondary;
            printDetailCheckboxes(detailCollection, detailCollectionId, detailData, row, keyid, lockedBy, (isReadonly || detailReadOnly), tooltip, detaildisabled);

            //last empty column
            if (!detailReadOnly && (retrieveMode !== "All SDIs" || addSecondary === "Y") && !readonly && ((detailcollectiontype !== "(none)" && detailcollectiontype !== "sdidataitem") || (detailLink !== ""))) {
                col = tdTemplate.cloneNode(true).firstChild;
                cellDiv = col.firstChild;
                cellDiv.innerHTML = "&nbsp;";
                row.appendChild(col);
            }
        }
    }

    /**
     * Check if object array contains an object whose field values match to given object.
     *
     * @param {[]} array - the source array
     * @param {object} obj - object to be checked
     * @returns {number} - position of the object or -1 if object was not present
     */
    function arrayContainsObj(array, obj) {
        var i,
            j,
            retval,
            keys,
            arrayObj,
            objectEquals;

        retval = -1;
        keys = detailKeyColumns;
        if (detailcollectiontype === "sdidata") {
            keys[keys.length] = "dataset";
        }
        if (detailcollectiontype === "sdiworkitem") {
            keys[keys.length] = "workiteminstance";
        }
        for (i = 0; i < array.length; i++) {
            arrayObj = array[i];
            objectEquals = true;
            for (j = 0; j < keys.length; j++) {
                if (String(obj[detailKeyColumns[j]]) !== String(array[i][detailKeyColumns[j]])) {
                    objectEquals = false;
                }
            }

            if (objectEquals) {
                retval = i;
                break;
            }
        }
        return retval;

    }

    /**
     * Compares two detail objects.
     *
     * @param {object} obj1 - detail row 1
     * @param {object} obj2 - detail row 2
     * @returns {number}
     */
    function detailComparator(obj1, obj2) {
        var retval,
            userseq1,
            userseq2,
            keyCols,
            i,
            key1,
            key2;

        retval = 0;

        userseq1 = obj1.usersequence;
        userseq2 = obj2.usersequence;

        keyCols = detailKeyColumns;
        if (detailcollectiontype === "sdiworkitem") {
            keyCols[keyCols.length] = "workiteminstance";
        }
        if (detailcollectiontype === "sdidata") {
            keyCols[keyCols.length] = "dataset";
        }

        if (userseq1 !== undefined && userseq2 !== undefined && userseq1 - userseq2 !== 0) {
            retval = userseq1 - userseq2;
        } else {
            for (i = 0; i < keyCols.length; i++) {
                if (retval === 0) {
                    key1 = obj1[keyCols[i]];
                    key2 = obj2[keyCols[i]];
                    if (key1 !== undefined && key2 !== undefined && Number(key1.localeCompare(key2)) !== 0) {
                        retval = Number(key1.localeCompare(key2));
                    }
                }
            }
        }

        return retval;
    }

    /**
     * Checks if object is empty.
     *
     * @param {{}} obj
     * @returns {boolean}
     */
    function isEmpty(obj) {
        // null and undefined are "empty"
        if (obj === null || obj === undefined) return true;

        // Assume if it has a length property with a non-zero value
        // that that property is correct.
        if (obj.length > 0)    return false;
        if (obj.length === 0)  return true;

        // Otherwise, does it have any properties of its own?
        // Note that this doesn't handle
        // toString and valueOf enumeration bugs in IE < 9
        for (var key in obj) {
            if (obj.hasOwnProperty(key)) return false;
        }

        return true;
    }

    /**
     * Generates header information for the detail data.
     *
     * @returns {Array}
     */
    function getDetailCollection() {
        var i,
            j,
            details,
            keyCols,
            detailArr,
            usersequence,
            detailObj,
            extraColumnConfig,
            secondaryTableColumn;

        details = dynamicmaint.getFormData(detailcollectiontype);
        if (details === undefined) {
            details = [];
        }

        extraColumnConfig = elementConfig.detailcollection.secondarycolumns;

        keyCols = detailKeyColumns;
        if (detailcollectiontype === "sdiworkitem") {
            keyCols[keyCols.length] = "workiteminstance";
        }
        if (detailcollectiontype === "sdidata") {
            keyCols[keyCols.length] = "dataset";
        }

        detailArr = [];
        for (i = 0; i < details.length; i++) {
            usersequence = details[i].usersequence;

            detailObj = { };
            if (usersequence !== undefined) {
                detailObj.usersequence = usersequence;
            }

            for (j = 0; j < keyCols.length; j++) {
                if (details[i][keyCols[j]] !== undefined) {
                    detailObj[keyCols[j]] = details[i][keyCols[j]];
                }
            }
            if (extraColumnConfig) {
                for (j = 0; j < extraColumnConfig.length; j++) {
                    secondaryTableColumn = extraColumnConfig[j].columnid;
                    if (secondaryTableColumn) {
                        if (secondaryTableColumn.indexOf(")") !== -1) {
                            secondaryTableColumn = secondaryTableColumn.substring(secondaryTableColumn.lastIndexOf(")") + 1).trim();
                        }
                        detailObj[secondaryTableColumn] = details[i][secondaryTableColumn] || "";
                    }
                }
            }

            if (!isEmpty(detailObj) && arrayContainsObj(detailArr, detailObj) === -1) {
                detailArr.push(detailObj);
            }

        }
        detailArr.sort(detailComparator);

        //reset usersequence
        for (i = 0; i < detailArr.length; i++) {
            detailArr[i].usersequence = (i + 1);
        }

        return detailArr;
    }

    /**
     * Repaints multi-maint grid.
     *
     * @param {string=} focusFieldId
     */
    this.repaintGrid = function (focusFieldId) {

        var elementDiv,
            pagemode,
            readonly,
            detailLink,
            detailData,  // data set
            mainttopTable,
            toprow,
            tlCell,
            tlDiv,
            trCell,
            trDiv,
            bottomrow,
            blCell,
            blDiv,
            brCell,
            brDiv,
            focusfield,
            $trTableContainer,
            $brTableContainer,
            primaryData,
            parentData,
            attributeData,
            firstRow;

        pagemode = dynamicmaint.getPageMode();
        readonly = (pagemode !== "add" && pagemode !== "edit");
        columnIndex = 0;

        detailcollectiontype = elementConfig.detailcollection.detailcollectionitem;
        detailLink = elementConfig.detailcollection.detaillink;
        detailSDC = elementConfig.detailsdcid;
        if (elementConfig.detailkeycolumns !== undefined) {
            detailKeyColumns = elementConfig.detailkeycolumns.split(";");
        }

        if (detailLink !== undefined && detailLink !== "") {
            detailcollectiontype = elementId + "m2m";
        }
        //fetch distinct headers for the detail items
        detailCollection = getDetailCollection();

        detailData = dynamicmaint.getFormData(detailcollectiontype);

        createDetailIndex(detailcollectiontype, detailData);

        primaryData = dynamicmaint.getFormData("primary");
        if (primaryData === undefined) {
            primaryData = [];
        }
        if (detailData === undefined) {
            detailData = [];
        }

        parentData = dynamicmaint.getFormData("parent");
        if (parentData === undefined) {
            parentData = [];
        }

        attributeData = dynamicmaint.getFormData("attribute");
        if (attributeData === undefined) {
            attributeData = [];
        }


        mainttopTable = document.createElement("table");
        mainttopTable.id = elementId + "mainttop_t";
        mainttopTable.className = "scrollgrid_top_Table";
        //mainttopTable.style.marginLeft = '5px';
        mainttopTable.cellpadding = 1;
        mainttopTable.cellspacing = 0;
        elementDiv = document.getElementById(elementId);
        while (elementDiv.firstChild) {
            elementDiv.removeChild(elementDiv.firstChild);
        }
        elementDiv.appendChild(mainttopTable);

        toprow = mainttopTable.insertRow(-1);

        // top left table
        tlCell = toprow.insertCell(0);
        tlCell.id = elementId + "mainttop_tl_td";
        tlCell.className = "scrollgrid_Table maintform_fieldtitle_color";
        tlCell.height = "100%";
        //tlCell.width = "";
        tlDiv = document.createElement("div");
        tlCell.appendChild(tlDiv);
        tlDiv.id = elementId + "mainttl_div";
        tlDiv.className = "scrollgrid_topleft_Div";
        tlDiv.style.width = "100%";
        tlDiv.appendChild(generateTlTable());

        //top right table
        trCell = toprow.insertCell(1);
        trCell.id = elementId + "mainttop_tr_td";
        trCell.className = "scrollgrid_Table";
        trDiv = document.createElement("div");
        trCell.appendChild(trDiv);
        trDiv.id = elementId + "mainttr_div";
        trDiv.className = "scrollgrid_topright_Div";
        trDiv.appendChild(generateTrTable(readonly, detailcollectiontype));

        bottomrow = mainttopTable.insertRow(-1);
        bottomrow.id = elementId + "mainttop_r1";

        //bottom left table
        blCell = bottomrow.insertCell(0);
        blCell.id = elementId + "mainttop_bl_td";
        blCell.className = "scrollgrid_Table";
        blCell.style.verticalAlign = "top";
        blDiv = document.createElement("div");
        blCell.appendChild(blDiv);
        blDiv.id = elementId + "maintbl_div";
        blDiv.className = "scrollgrid_bottomLeft_Div";
        generateBlTable(blDiv, primaryData, parentData, attributeData);

        //bottom right table
        brCell = bottomrow.insertCell(1);
        brCell.id = elementId + "mainttop_br_td";
        brCell.className = "scrollgrid_Table";
        brDiv = document.createElement("div");
        brCell.appendChild(brDiv);
        brDiv.id = elementId + "maintbr_div";
        brDiv.className = "scrollgrid_bottomright_Div";
        generateBrTable(brDiv, primaryData, parentData, attributeData, detailData, readonly, detailcollectiontype);

        if (primaryData.length > 0) {
            self.resizeGrid();
            //we need to wait for a while because Chrome doesn't always load the images at this point; also dropdown lists may not be loaded
            setTimeout(function () {
                self.resizeGrid();
            }, 100);
        }

        $(window).resize(function () {
            clearTimeout(resizeTimer);
            resizeTimer = setTimeout(function () {
                self.resizeGrid();
            }, 100);
        });

        dmgridhandler.initMultiMaintHandler(elementId, elementConfig, primaryData);
        firstRow = blDiv.firstChild.firstChild.firstChild;
        sapphire.events.fireEvent(firstRow, "onclick");

        if (focusFieldId !== null && focusFieldId !== undefined && focusFieldId !== "") {
            focusfield = document.getElementById(focusFieldId);
            if (focusfield) { //move focus to lookup field and scroll to left so that lookup field is visible
                focusfield.focus();
                $trTableContainer = $("#" + elementId + "mainttr_div");
                $brTableContainer = $("#" + elementId + "maintbr_div");
                $brTableContainer.prop("scrollLeft", $brTableContainer.prop("scrollWidth"));
                $trTableContainer.prop("scrollLeft", $trTableContainer.prop("scrollWidth"));
            }
        }
    };

    /**
     * Checkbox in detail selection part has been clicked.
     *
     * @param {object} checkboxElement - the checkbox object
     * @param {string} datasourceName - the detail data source
     */
    this.checkboxSelected = function (checkboxElement, datasourceName) {
        var rowid,
            checked,
            row,
            rowstatus,
            extraDiv;

        rowid = checkboxElement.id; //id is rowid + "_cb";
        rowid = rowid.substring(0, rowid.length - 3);
        checked = checkboxElement.checked;

        row = dynamicmaint.getRowData(datasourceName, rowid);
        /*jslint nomen:true*/
        rowstatus = row.__rowstatus;
        if (checked) { //check unchecked -> new detail will be added
            if (rowstatus === "X") {
                if (row.__virtual === "Y") {
                    row.__rowstatus = "V";
                }
                row.__rowstatus = "A"; //add a new row
            } else if (rowstatus === "D") {
                row.__rowstatus = ""; //row has been deleted and re-added; clear row status
            }
        } else { //uncheck checked
            if (rowstatus === undefined || rowstatus === "" || row.__virtual === "Y") {
                row.__rowstatus = "D"; //saved detail row is marked as deleted
            } else if (rowstatus === "A") {
                row.__rowstatus = "X"; //row hasn't been saved; set back to non-existing
            }
        }

        extraDiv = document.getElementById(rowid + "_extradiv");
        if (extraDiv) {
            extraDiv.style.display = checked ? "block" : "none";
        }

        dynamicmaint.setDataChanged(true);
        clearTimeout(resizeTimer);
        resizeTimer = setTimeout(function () {
            self.resizeGrid();
        }, 20);
    };

    /**
     * Checkbox in the header of detail selection part has been clicked.
     *
     * @param {jQuery} headerCheckbox - checkbox object
     * @param {number} colnum - sequence of the column
     */
    this.detailColumnSelected = function (headerCheckbox, colnum) {
        var i,
            checked,
            isLocked,
            checkboxes;

        checked = headerCheckbox.prop("checked");
        //thanks to IE, we need to get all inputs and see if name OR submitName attribute matches the column id
        checkboxes = document.getElementsByTagName("input");
        for (i = 0; i < checkboxes.length; i++) {
            if (checkboxes[i].name === elementId + colnum || sapphire.util.dom.getAttribute(checkboxes[i], "submitName") === elementId + colnum) {
                isLocked = sapphire.util.dom.getAttribute(checkboxes[i], "locked");
                if (isLocked !== "Y") {
                    if(checked) {
                        if(!$(checkboxes[i]).prop("checked")) {
                            $(checkboxes[i]).trigger("click");
                        }
                    } else {
                        if($(checkboxes[i]).prop("checked")) {
                            $(checkboxes[i]).trigger("click");
                        }
                    }
                }
            }
        }
    };

    /**
     * Row detail selection checkbox has been clicked.
     *
     * @param {object} headerCheckbox - checkbox object
     * @param {string} rowNum - sequence of the column
     */
    this.detailRowSelected = function (headerCheckbox, rowNum) {
        var i,
            row,
            columns,
            cellDiv,
            checked,
            isLocked,
            checkbox,
            detailCollectionType;

        checked = headerCheckbox.checked;
        row = document.getElementById("pr" + rowNum + "_r");
        columns = row.children;
        detailCollectionType = elementConfig.detailcollection.detailcollectionitem;
        for (i = 0; i < columns.length; i++) {
            cellDiv = columns[i].firstChild;
            if (cellDiv) {
                checkbox = cellDiv.firstChild;
                if (checkbox && checkbox.type === "checkbox") {
                    isLocked = sapphire.util.dom.getAttribute(checkbox, "locked");
                    if ((checkbox.id.startsWith(elementId + "m2m") || checkbox.id.startsWith(detailCollectionType)) && isLocked !== "Y") {
                        if(checked) {
                            if(!$(checkbox).prop("checked")) {
                                $(checkbox).trigger("click");
                            }
                        } else {
                            if($(checkbox).prop("checked")) {
                                $(checkbox).trigger("click");
                            }
                        }
                    }
                }
            }
        }
    };

    /**
     * Copies new rows using properties from entered rows. New row's status will be "A".
     *
     * @param {Array} clearFields - these fields are not copied. For example you may want to skip detail key columns.
     */
    this.copySelectedPrimaryRow = function (clearFields) {

        var selectedRowsArr,
            i,
            cbs,
            cb,
            prompt;

        selectedRowsArr = getSelectedRowIds();

        if (selectedRowsArr.length > 1) {
            sapphire.alert(sapphire.translate("Select only one row!"));
            return;
        }
        else if (selectedRowsArr.length === 0) {
            sapphire.alert(sapphire.translate("No Row selected!"));
            return;
        }

        prompt = sapphire.ui.dialog.prompt("How many copies", "Copies", "1", "sapphire.page.getTop()." + elementConfig.jsfunc + ".copySelectedPrimaryRow_Cb", true);
        prompt.rowId = selectedRowsArr[0];
        prompt.clearFields = clearFields;
    };


    /**
     * Callback from dialog asking how many copies to take from a primary row.
     * At the moment only supports copying every primary to a new parent row.
     *
     * @param {Array} dialog dialog object
     * @param {number} nof number of copies
     */
    this.copySelectedPrimaryRow_Cb = function (dialog, nof) {
        var datasource,
            clearFields,
            rowId,
            i,
            newRow,
            oldParentRowId,
            parentDatasource,
            newParentRowId,
            parentRow,
            detailData;

        clearFields = dialog.clearFields;
        rowId = dialog.rowId;

        datasource = "primary";
        if (nof === undefined) {
            nof = 1;
        }
        if (isNaN(nof)) {
            sapphire.alert("Not a number");
            return;
        }


        try {
            for (i = 0; i < nof; i = i + 1) {
                newRow = copyRow(datasource, rowId, clearFields, true);

                if (dynamicmaint.isAddParent()) {
                    oldParentRowId = newRow.__parent;
                    parentDatasource = "parent";
                    parentRow = copyRow(parentDatasource, oldParentRowId, clearFields);
                    newParentRowId = parentRow.__rowid;
                    parentRow.__parent = newParentRowId;
                    newRow.__parent = newParentRowId;
                    parentRow.__firstprimaryrow = newRow.__rowid;
                    dynamicmaint.addRowsToFormData([parentRow], parentDatasource);
                }

                dynamicmaint.addRowsToFormData([newRow], datasource);



            }
            self.repaintGrid();

        } catch (err) {
            sapphire.alert(err);
        }


    };

    function copyRow(datasourceId, rowId, clearFields, copyDetails) {

        var elementData,
            originalRowCount,
            j,
            k,
            datasourcePrefix,
            newRow, arrKeyColumns, keyCol1, keyCol2, keyCol3, oldKeyId, keyColumns, oldKeyId1, oldRow, newRowId,
            newIndex, nofDetails,
            newKeyId1, i, detailData, newDetailRow, newDetailRows;

        elementData = dynamicmaint.getFormData(datasourceId);
        detailData = dynamicmaint.getFormData(detailcollectiontype);

        if (copyDetails === undefined) {
            copyDetails = false;
        }

        keyColumns = dynamicmaint.getKeyColumns();
        if (keyColumns === "") {
            keyColumns = "keyid1";
        }
        arrKeyColumns = keyColumns.split(";");
        keyCol1 = arrKeyColumns[0];
        keyCol2 = "";
        keyCol3 = "";
        if (arrKeyColumns.length > 1) {
            keyCol2 = arrKeyColumns[1];
        }
        if (arrKeyColumns.length > 2) {
            keyCol3 = arrKeyColumns[2];
        }


        datasourcePrefix = datasourceId;
        if (datasourcePrefix === "primary") {
            datasourcePrefix = "pr";
        }
        if (rowId !== "") {

            originalRowCount = elementData.length;
            nofDetails = detailCollection.length;
            newIndex = detailData.length;

            for (j = 0; j < originalRowCount; j++) {
                if (rowId === elementData[j].__rowid) {

                    oldRow = elementData[j];
                    if (oldRow.__rowstatus !== "A") {
                        throw "Only new rows can be copied!";
                    }
                    newRow = JSON.parse(JSON.stringify(oldRow));
                    newRow.__rowstatus = "A";
                    var newRowId = datasourcePrefix + elementData.length;
                    newRow.__rowid = newRowId;
                    //clear fields
                    if (clearFields !== undefined) {
                        for (k = 0; k < clearFields.length; k++) {
                            delete newRow[clearFields[k]];
                        }
                    }

                    if (copyDetails) {


                        oldKeyId = oldRow[keyCol1];

                        if (oldKeyId === undefined) {
                            oldKeyId = "[keyid1#" + rowId + "]";
                        }
                        if (keyCol2 !== "") {
                            oldKeyId += "|" + oldRow[keyCol2];
                        }
                        if (keyCol3 !== "") {
                            oldKeyId += "|" + oldRow[keyCol3];
                        }

                        newKeyId1 = "[keyid1#" + newRowId + "]";

                        newDetailRows = [];

                        for (i = 0; i < nofDetails; i++) {

                            var detailRow = itemHasDetail(oldKeyId, detailCollection[i], detailData, detailcollectiontype);
                            if (detailRow !== null) {
                                /*jslint nomen:true*/
                                newDetailRow = JSON.parse(JSON.stringify(detailRow));
                                newDetailRow.keyid1 = newKeyId1;
                                newDetailRow.__rowid = detailcollectiontype + newIndex;
                                newIndex = newIndex + 1;
                                newDetailRows.push(newDetailRow);
                            }

                        }

                    }

                }
            }

        }

        if (copyDetails) {
            dynamicmaint.addRowsToFormData(newDetailRows, detailcollectiontype);
        }
        return newRow;
    }

    function copySdiWorkItemRowS(copyFromKeyid1, copyToKeyid1) {

        var elementData,
            originalRowCount,
            j,
            k,
            datasourcePrefix,
            newRow;

        var datasourcePrefix = "sdiworkitem";
        elementData = dynamicmaint.getFormData(datasourcePrefix);


        if (copyFromKeyid1 !== "" && copyToKeyid1 !== "") {


            originalRowCount = elementData.length;

            for (j = 0; j < originalRowCount; j++) {
                if (copyFromKeyid1 === elementData[j].__keyid1) {

                    newRow = JSON.parse(JSON.stringify(elementData[j]));
                    newRow.__rowid = datasourcePrefix + elementData.length;
                    newRow.__keyid1 = copyToKeyid1;
                }
            }

        }

    }

    function removeRow(datasourceId, rowId) {

        var elementData,
            originalRowCount,
            j,
            k,
            detailData,
            newRow;

        elementData = dynamicmaint.getFormData(datasourceId);


        if (rowId !== "") {


            originalRowCount = elementData.length;

            for (j = 0; j < originalRowCount; j++) {
                if (rowId === elementData[j].__rowid) {
                    if (elementData[j].__rowstatus !== "A") {
                        throw "Only new rows can be removed! Use delete on list page to delete existing items!";
                    }
                    elementData[j].__rowstatus = "X";
                    return elementData[j];
                }
            }
            self.repaintGrid();
        }


    }

    function canRemoveParentRow(parentRowId, rowId) {

        var elementData,
            originalRowCount,
            j,
            parentUsed,
            canDelete;

        elementData = dynamicmaint.getFormData("primary");

        parentUsed = false;

        if (rowId !== "" && parentRowId !== "") {


            originalRowCount = elementData.length;

            for (j = 0; j < originalRowCount; j++) {
                if (parentRowId === elementData[j].__parent && rowId !== elementData[j].__rowid) {
                    if (elementData[j].__rowstatus !== "X") {
                        parentUsed = true;
                    }
                }
            }

        }

        canDelete = !parentUsed;
        return canDelete;

    }

    function getSelectedRowIds() {
        var i, cb, cbs, retval;
        retval = [];
        cbs = document.getElementsByTagName("input");
        for (i = 0; i < cbs.length; i++) {
            cb = cbs[i];
            if ((cb.type === "checkbox" || cb.type === "radio") && (cb.name === elementId + "_selector" || sapphire.util.dom.getAttribute(cb, "submitName") === elementId + "_selector")) {
                if (cb.checked) {

                    retval.push(cb.id.substring(0, cb.id.indexOf("_")));
                }
            }
        }
        return retval;
    }

    /**
     *  Removes selected primary rows (marks them as discarded, status = 'X'. Can be done only
     *  to new rows that have not yet been saved.
     *
     */
    this.removeSelectedNewPrimaryRows = function () {
        var datasource;


        var selectedRowsArr,
            i,
            j,
            keyCol1,
            arrKeyColumns,
            keyCol2,
            keyCol3,
            keyColumns,
            detailData,
            primary,
            detailRow,
            removedRow,
            oldParentRowId,
            rowId,
            keyid,
            rowFound;

        detailData = dynamicmaint.getFormData(detailcollectiontype);
        selectedRowsArr = getSelectedRowIds();

        if (selectedRowsArr.length === 0) {
            sapphire.alert(sapphire.translate("No Row selected!"));
            return;
        }

        datasource = "primary";
        var parentDatasource = "parent";


        keyColumns = dynamicmaint.getKeyColumns();
        if (keyColumns === "") {
            keyColumns = "keyid1";
        }
        arrKeyColumns = keyColumns.split(";");
        keyCol1 = arrKeyColumns[0];
        keyCol2 = "";
        keyCol3 = "";
        if (arrKeyColumns.length > 1) {
            keyCol2 = arrKeyColumns[1];
        }
        if (arrKeyColumns.length > 2) {
            keyCol3 = arrKeyColumns[2];
        }

        try {
            for (i = 0; i < selectedRowsArr.length; i = i + 1) {


                removedRow = removeRow(datasource, selectedRowsArr[i]);

                oldParentRowId = removedRow.__parent;
                rowId = removedRow.__rowid;


                //Remove details also!
                keyid = removedRow[keyCol1];
                if (keyid === undefined) {
                    keyid = "[keyid1#" + rowId + "]";
                }

                if (keyCol2 !== "") {
                    keyid += "|" + removedRow[keyCol2];
                }
                if (keyCol3 !== "") {
                    keyid += "|" + removedRow[keyCol3];
                }


                for (j = 0; j < detailCollection.length; j++) {

                    detailRow = itemHasDetail(keyid, detailCollection[j], detailData, detailcollectiontype);
                    if (detailRow !== null) {
                        /*jslint nomen:true*/
                        var rowstatus = detailRow.__rowstatus;
                        if (rowstatus !== "X") {
                            detailRow.__rowstatus = "X";
                        }

                    }
                }
                if (canRemoveParentRow(oldParentRowId, rowId)) {
                    removeRow(parentDatasource, oldParentRowId);
                }
            }

            primary = dynamicmaint.getFormData("primary");
            rowFound = false;
            for (j=0; j < primary.length; j = j + 1) {
                if (primary[j].__rowstatus !== "X") {
                    rowFound = true;
                }
            }
            if (!rowFound) {
                dynamicmaint.addPrimaryRow(dynamicmaint.isAddParent());
            }
            self.repaintGrid();

        }
        catch
            (err) {
            sapphire.alert(err);
        }


    };


};

