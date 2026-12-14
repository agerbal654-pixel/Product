/**
 * Copyright (c) 2014 Software Point Oy. All rights reserved.
 *
 * This software is the proprietary information of Software Point Oy.
 * Use is subject to licence terms.
 *
 * Functionality for QC-method maintenance
 *
 * $Author: amaire $
 * $Revision: 1.2 $
 * $Date: 2022/03/02 07:27:38 $
 *
 * @author ltn
 *
 */
var SPC = SPC || {};

SPC.QCMethod = function () {

    "use strict";

    /*global sapphire*/
    /*global Sapphire*/
    /*global dataView*/
    /*global sdiSetRowUpdate*/
    /*global setChangesMade*/
    /*global $ */

    /**
     * Type definition for JSON parsed objects
     *
     * @typedef {object}
     * @property {object} maint_iframe
     */

    var that,
        sDataSetName,
        sWorkItemDataSetName,
        QCSAMPLETYPE_BLANK,
        QCSAMPLETYPE_CONTROL,
        QCSAMPLETYPE_DUPLICATE,
        QCSAMPLETYPE_SPIKE,
        qcSampleTypeColumn,
        positionTypeColumn,
        linkedToColumn,
        countColumn,
        startColumn,
        endColunn,
        everyColumn;

    that = this;

    sDataSetName = 'qcsampletypes';

    sWorkItemDataSetName = 's_qcmethod_workitem';

    QCSAMPLETYPE_BLANK = "BLANK";
    QCSAMPLETYPE_CONTROL = "CONTROL";
    QCSAMPLETYPE_DUPLICATE = "DUP";
    QCSAMPLETYPE_SPIKE = "SPIKE";


    qcSampleTypeColumn = "qcsampletype";
    positionTypeColumn = "positiontype";
    linkedToColumn = "linkedto";
    countColumn = "positioncount";
    startColumn = "positionstart";
    endColunn = "positionend";
    everyColumn = "positionevery";


    /**
     * onChange event to the uncertaintyfunction -element to change the image if there is a function attached.
     *
     * @param event jQuery-event
     */
    this.sampleTypeOnChange = function (event) {

        var $element,
            elemId,
            j,
            str,
            len;


        $element = $(event.target);

        elemId = $element.attr("id");


        str = sDataSetName;
        len = str.length;
        j = parseInt(elemId.substring(len, elemId.lastIndexOf("_")), 10);

        that.doRowChanges(j);


    };

    /**
     * onChange event to the uncertaintyfunction -element to change the image if there is a function attached.
     *
     * @param event jQuery-event
     */
    this.positionTypeOnChange = function (event) {

        var $element,
            elemId,
            j,
            str,
            len;


        $element = $(event.target);

        elemId = $element.attr("id");


        str = sDataSetName;
        len = str.length;
        j = parseInt(elemId.substring(len, elemId.lastIndexOf("_")), 10);

        that.doRowChanges(j);


    };


    /**
     * Hides unnecessary fields and marks fields as mandatory
     *
     *
     * @param rowNum {int} row number
     */
    this.doRowChanges = function (rowNum) {

        var $linkedto,
            $positiontype,
        //$count,
            $start,
            $end,
            $every,
            $applyToElem,
            $qcSampletTypeElem,
            $controlCardElem,
            $controlCardElemLookup,
            $actionCalc,
            qcSampleType;


        $linkedto = $("#" + sDataSetName + rowNum + "_" + linkedToColumn);
        $positiontype = $("#" + sDataSetName + rowNum + "_" + positionTypeColumn);
        //$count = $("#" + sDataSetName + rowNum + "_" + countColumn);
        $start = $("#" + sDataSetName + rowNum + "_" + startColumn);
        $end = $("#" + sDataSetName + rowNum + "_" + endColunn);
        $every = $("#" + sDataSetName + rowNum + "_" + everyColumn);
        $applyToElem = $("#" + sDataSetName + rowNum + "_" + "actionapply");
        $qcSampletTypeElem = $("#" + sDataSetName + rowNum + "_" + qcSampleTypeColumn);
        $controlCardElem = $("#" + sDataSetName + rowNum + "_spc_controlcardid");
        $controlCardElemLookup = $("#" + sDataSetName + rowNum + "_spc_controlcardid_img");
        $actionCalc = $("#" + sDataSetName + rowNum + "_actioncalc");

        qcSampleType = $qcSampletTypeElem.val().toUpperCase();

        if (qcSampleType === QCSAMPLETYPE_DUPLICATE || qcSampleType === QCSAMPLETYPE_SPIKE) {
            $linkedto.show();
            $linkedto.addClass("mandatoryfield");
            $applyToElem.val("QCApplyLinkTo");
            $controlCardElem.show();
            $controlCardElemLookup.show();
        } else {
            $linkedto.removeClass("mandatoryfield");
            $linkedto.hide();
            $controlCardElem.hide();
            $controlCardElemLookup.hide();
        }

        if (qcSampleType === QCSAMPLETYPE_CONTROL || qcSampleType === QCSAMPLETYPE_BLANK) {
            $applyToElem.val("QCApplyAction");
            that.actionApplyOnChangeByElement($applyToElem);
        } else {
            $applyToElem.val("QCApplyLinkTo");
            that.actionApplyOnChangeByElement($applyToElem);
        }

        if (qcSampleType === QCSAMPLETYPE_BLANK) {
            $actionCalc.val("QCCalcBlankSubtract");
        } else {
            $actionCalc.val("");
        }

        $start.hide();
        $end.hide();
        $every.hide();


        if ($positiontype.val() === "At" || $positiontype.val() === "At Absolute") {
            $start.show();
        } else if ($positiontype.val() === "First") {
            //all hidden


        } else if ($positiontype.val() === "Last") {
            //all hidden

        } else if ($positiontype.val() === "From End") {
            $start.show();

        } else if ($positiontype.val() === "Every" || $positiontype.val() === "Every Absolute Before" ||
            $positiontype.val() === "Every Absolute After" || $positiontype.val() === "Every Absolute Before & After" ||
            $positiontype.val() === "Random Anchored") {
            $start.show();
            $end.show();
            $every.show();

        } else if ($positiontype.val() === "Evenly Distributed" || $positiontype.val() === "Randomly Distributed") {
            $start.show();
            $end.show();
        }


    };

    /**
     * onChange event to the apply action -field to change items
     *
     * @param event jQuery-event
     */
    this.actionApplyOnChange = function (event) {

        var $element;

        $element = $(event.target);

        that.actionApplyOnChangeByElement($element);

    };


    /**
     * onChange event to the apply action -field (to be called by element id)
     *
     * @$element element where triggered
     */
    this.actionApplyOnChangeByElement = function ($element) {

        var elemId,
            j,
            str,
            len;

        elemId = $element.attr("id");

        str = sDataSetName;
        len = str.length;
        j = parseInt(elemId.substring(len, elemId.lastIndexOf("_")), 10);

        var $applyToElem = $("#" + sDataSetName + j + "_" + "actionapply");

        $element = $("#" + sDataSetName + j + "_" + "workitemid");

        if ($applyToElem.val() === "QCApplyLinkTo") {
            //Workitem id should not be mandatory. Instead it should normally be blank.
            //$element.addClass("mandatoryfield");
            $element.removeClass("mandatoryfield");
        } else {
            $element.removeClass("mandatoryfield");
        }


    };


    /**
     * Row add listener - adds onchange-events to fields and hides unnecessary fields
     *
     * @param sElementId
     * @param sFormId
     * @param sTableId
     * @param sDataSetName
     * @param sNewKeyValue
     * @param sRowIds
     */
    this.onRowAdd = function (sElementId, sFormId, sTableId, sDataSetName, sNewKeyValue, sRowIds) {


        var rowIds,
            i,
            j,
            nofRows,
            $element,
            iStartIdx,
            rows,
            k;

        if (sElementId === 'qcsampletypes') {
            rowIds = sRowIds.split(';');

            for (i = 0; i < rowIds.length; i = i + 1) {
                j = rowIds[i];

                $element = $("#" + sDataSetName + j + "_" + qcSampleTypeColumn);
                $element.on("change", function (event) {
                    that.sampleTypeOnChange(event);
                });
                $element = $("#" + sDataSetName + j + "_" + positionTypeColumn);
                $element.on("change", function (event) {
                    that.positionTypeOnChange(event);
                });

                $element = $("#" + sDataSetName + j + "_" + "actionapply");
                $element.on("change", function (event) {
                    that.actionApplyOnChange(event);
                });

                that.doRowChanges(j);

                $element.change();


                nofRows = sapphire.page.maint.getMaintFrame().dataView.getRowCount(sWorkItemDataSetName);

                if (nofRows === 1) {

                    iStartIdx = ('__' + sWorkItemDataSetName).length;
                    rows = dataView.getRows(sWorkItemDataSetName);

                    k = dataView.getRowId(sWorkItemDataSetName, rows[1], iStartIdx);


                    $("#" + sDataSetName + j + "_workitemid")
                        .val($("#" + sWorkItemDataSetName + k + "_workitemid").val());


                    $("#" + sDataSetName + j + "_workitemversionid")
                        .val($("#" + sWorkItemDataSetName + k + "_workitemversionid").val());

                }


            }


        }
    };


    var checkValue = function ($element, isOk) {
        if ($element.is(':hidden')) {
            $element.val("");
        } else {
            if ($element.val().length === 0) {
                isOk = false;
                $element.css("background", "#FF9933");
            } else {
                $element.css("background", "#FFFFFF");
            }
        }
        return isOk;
    };

    var emptyHiddenField = function ($element) {
        if ($element.is(':hidden')) {
            $element.val("");
        }
    };

    this.validate = function () {
        var $sampleType,
            $linkedto,
            $positiontype,
            $count,
            $start,
            $end,
            $every,
            $workitemId,
            rowCount,
            rows,
            iStartIdx,
            i,
            j,
            isOk;

        if (typeof dataView !== "object") {
            return true; // Page in add mode
        }

        //loop through all rows
        iStartIdx = ("__" + sDataSetName).length;
        rows = dataView.getRows(sDataSetName);

        rowCount = dataView.getRowCount(sDataSetName);

        isOk = true;


        if (typeof rows === "object") {
            for (i = 0; i < rowCount; i = i + 1) {
                j = dataView.getRowId(sDataSetName, rows[i + 1], iStartIdx);


                $sampleType = $("#" + sDataSetName + j + "_" + qcSampleTypeColumn);
                $linkedto = $("#" + sDataSetName + j + "_" + linkedToColumn);
                $positiontype = $("#" + sDataSetName + j + "_" + positionTypeColumn);
                $count = $("#" + sDataSetName + j + "_" + countColumn);
                $start = $("#" + sDataSetName + j + "_" + startColumn);
                $end = $("#" + sDataSetName + j + "_" + endColunn);
                $every = $("#" + sDataSetName + j + "_" + everyColumn);
                $workitemId = $("#" + sDataSetName + j + "_" + "workitemid");

                isOk = checkValue($sampleType, isOk);
                isOk = checkValue($positiontype, isOk);
                isOk = checkValue($linkedto, isOk);
                isOk = checkValue($every, isOk);
                if ($workitemId.hasClass("mandatoryfield")) {
                    isOk = checkValue($workitemId, isOk);
                }
                emptyHiddenField($start);
                emptyHiddenField($end);


            }
        }

        if (!isOk) {
            sapphire.alert(sapphire.translate("Fill in mandatory fields!"));
        }

        return isOk;


    };

    /**
     * Call ajax class to get an example of a QC method
     *
     * @param nofSamples number of samples
     * @param isLoaded  true if called again from the dialog showing example (the number of samples has been changed)
     */
    this.getExample = function (nofSamples, isLoaded) {

        var qcMethod,
            qcMethodVersionId,
            className,
            callback,
            callProperties,
            post,
            synchronous,
            errorCallback;


        if (sapphire.page.maint.getMaintFrame().getChangesMade() === true) {
            sapphire.alert("Save first!");
        } else {

            if (isLoaded === undefined) {
                isLoaded = false;
            }

            if (isLoaded === true) {
                callback = 'spcQcMethod.getQcMethodExampleCallBackReload';
            } else {
                callback = 'spcQcMethod.getQcMethodExampleCallBack';
            }

            qcMethod = sapphire.page.getKeyId1();
            qcMethodVersionId = sapphire.page.maint.getMaintFrame().sapphire.page.maint.getSelectedKeyId2();

            if (typeof nofSamples !== "number") {
                nofSamples = 10;
            }

            className = 'com.softwarepoint.spc.ajax.GetQcMethodExample';

            callProperties = {"qcmethodid": qcMethod, "qcmethodversionid": qcMethodVersionId, "nofsamples": nofSamples};
            post = true;
            synchronous = false;
            errorCallback = "";
            sapphire.ajax.callClass(className, callback, callProperties, post, synchronous, errorCallback);


        }


    };

    /**
     * Creates tabbed "LV-style" table as a jQuery-object
     *
     * @param {jQuery} $parent   - parent for the table
     * @param {string} tabTitle  - title for tab
     * @returns {*|jQuery}   - div to extend the contents
     */
    function createTabTable($parent, tabTitle) {

        var $table,
            $tbody,
            $tr,
            $tr2,
            $trHeadline,
            $td,
            $table2,
            $table3,
            $div2;

        $table = $("<table>", {"cellspacing": "0", "cellpadding": "0", "border": "0"})
            .appendTo($parent);
        $tbody = $("<tbody>").appendTo($table);
        $tr = $("<tr>").appendTo($tbody);
        $tr2 = $("<tr>").appendTo($tbody);

        $td = $("<td>").appendTo($tr);

        $table2 = $("<table>", {"cellspacing": "0", "cellpadding": "0", "border": "0", "width": "100%"})
            .appendTo($td);
        $tbody = $("<tbody>").appendTo($table2);
        $trHeadline = $("<tr>").appendTo($tbody);
        $td = $("<td>", {"width": "1%"}).appendTo($trHeadline);

        $table3 = $("<table>", {"cellspacing": "0", "cellpadding": "0", "border": "0", "width": "100%"})
            .appendTo($td);
        $tbody = $("<tbody>").appendTo($table3);
        $tr = $("<tr>").appendTo($tbody);
        $("<td>", {"class": "tab_standard_tab"})
            .css("white-space", "nowrap")
            .html(tabTitle).appendTo($tr);

        $("<td>", {"class": "tab_standard_spacer"})
            .html("&nbsp;").appendTo($trHeadline);

        $("<tr>").appendTo($tbody);
        $td = $("<td>", {"class": "tab_standard_body"})
            .appendTo($tr2);

        $div2 = $("<div>", {"id": "tab_paramid__expanded", "width": "100%"})
            .css("overflow", "auto")
            .css("display", "block")
            .appendTo($td);

        return $div2;

    }


    /**
     * Adds one row to the example table
     *
     * @param index
     * @param value
     * @param $table
     */
    this.processRow = function (index, value, $table) {

        var $cell, $row;

        $row = $("<tr>");
        $table.append($row);

        $cell = $("<td>", {"width": "50px", "class": "maintform_field"})
            .html(sapphire.translate(value["usersequence"]));
        $row.append($cell);

        $cell = $("<td>", {"width": "150px", "class": "maintform_field"})
            .html(sapphire.translate(value["qcsampletype"]));
        $row.append($cell);

        $cell = $("<td>", {"width": "150px", "class": "maintform_field"})
            .html(sapphire.translate(value["keyid1"]));
        $row.append($cell);

        $cell = $("<td>", {"width": "30px", "class": "maintform_field"})
            .html(sapphire.translate(value["linktoqcbatchitemid"]));
        $row.append($cell);


    };

    /**
     * Adds row titles to the table
     *
     * @param $table
     */
    this.addRowTitles = function ($table) {

        var $cell, $row;

        $row = $("<tr>");
        $table.append($row);

        $cell = $("<td>", {"width": "50px", "class": "maintform_fieldtitle"})
            .html(sapphire.translate("Sequence"));
        $row.append($cell);

        $cell = $("<td>", {"width": "150px", "class": "maintform_fieldtitle"})
            .html(sapphire.translate("QC Sample Type"));
        $row.append($cell);

        $cell = $("<td>", {"width": "150px", "class": "maintform_fieldtitle"})
            .html(sapphire.translate("Sample"));
        $row.append($cell);

        $cell = $("<td>", {"width": "150px", "class": "maintform_fieldtitle"})
            .html(sapphire.translate("Linked To"));
        $row.append($cell);


    };


    function createSampleGrid(qcDataSet, message, nofSamples) {

        var $tabTableContentDiv,
            $table,
            $cell,
            $row,
            $input,
            $div,
            $p;


//generate html for edit box
        $div = $("<div>", {"id": "qcsequence"})
            .css("font-size", "11px");

        $tabTableContentDiv = createTabTable($div, sapphire.translate("QC Sequence"));

        $table = $("<table>", {"class": "gridmaint_table", id: "spc_qcmethod_nofsamples_table"})
            .attr({"cellspacing": "0"})
            //         .css("width", "100%")
            .css("border-collapse", "collapse")
            .appendTo($tabTableContentDiv);

        //Number of samples
        $row = $("<tr>");
        $table.append($row);

        $cell = $("<td>", {"width": "150px", "class": "maintform_fieldtitle"})
            .html(sapphire.translate("Number of samples") + ":");
        $row.append($cell);

        $cell = $("<td>", {"width": "150px", "class": "maintform_field"});
        $input = $("<input>", {"id": "pr0_paramid", "type": "text"})
            .attr({"size": "10", "value": nofSamples})
            .on("change", function (event) {
                that.reloadExample(event);
            });

        $cell.append($input);
        $row.append($cell);

        $cell = $("<br>");
        $tabTableContentDiv.append($cell);

        if (message.length > 0) {

            $p = $("<p>").html(message);
            $p.appendTo($tabTableContentDiv);


        } else {
            $table = $("<table>", {"class": "gridmaint_table", id: "qcmethodexample" + "_table"})
                .attr({"cellspacing": "0"})
                .css("width", "100%")
                .css("border-collapse", "collapse")
                .appendTo($tabTableContentDiv);


            that.addRowTitles($table);

            $.each(qcDataSet.rows, function (index, value) {
                that.processRow(index, value, $table);
            });
        }


        return $div;
    }

    this.reloadExample = function (event) {

        var $element, $nofSamples;

        $element = $(event.target);

        $nofSamples = parseInt($element.val());


        if ($nofSamples > 0) {
            that.getExample($nofSamples, true);

        }

    };


    /**
     * Callback from the qc-method example
     *
     *
     * @param qcSequence
     * @param message
     * @param nofSamples
     */
    this.getQcMethodExampleCallBack = function (qcSequence, message, nofSamples) {

        var qcDataSet,
            html,
            $div,
            buttons,
            oDialog;

        qcDataSet = JSON.parse(qcSequence);

        $div = createSampleGrid(qcDataSet, message, nofSamples);

        html = '<div id="qcmethodexamplediv"></div>';

        //create translated buttons
        buttons = {};
        buttons[sapphire.translate("Ok")] = "this.close();";

        //noinspection JSUnusedAssignment
        oDialog = sapphire.ui.dialog.create(600, 400, sapphire.translate("Example"), html, buttons, true, true, true, 10, "");

        //attach generated popup content to div
        $("#qcmethodexamplediv", window.top.document).append($div);

    };


    /**
     * Callback from the qc-method example
     *
     *
     * @param qcSequence
     * @param message
     * @param nofSamples
     */
    this.getQcMethodExampleCallBackReload = function (qcSequence, message, nofSamples) {

        var qcDataSet,
            $mainDiv,
            $div;

        qcDataSet = JSON.parse(qcSequence);

        $div = createSampleGrid(qcDataSet, message, nofSamples);

        $mainDiv = $("<div>", {"id": "qcmethodexamplediv"});

        $mainDiv.append($div);

        $("#qcmethodexamplediv", window.top.document).replaceWith($mainDiv);

    };

    /**
     * attach events and hide fields on load, add listener to dataView
     *
     */
    this.doOnLoad = function () {

        var rowCount,
            rows,
            iStartIdx,
            i,
            j,
            $element;

        if (typeof dataView !== "object") {
            return; // Page in add mode
        }

        //loop through all rows
        iStartIdx = ("__" + sDataSetName).length;
        rows = dataView.getRows(sDataSetName);

        rowCount = dataView.getRowCount(sDataSetName);


        if (typeof rows === "object") {
            for (i = 0; i < rowCount; i = i + 1) {
                j = dataView.getRowId(sDataSetName, rows[i + 1], iStartIdx);

                $element = $("#" + sDataSetName + j + "_" + qcSampleTypeColumn);
                $element.on("change", function (event) {
                    that.sampleTypeOnChange(event);
                });

                $element = $("#" + sDataSetName + j + "_" + positionTypeColumn);
                $element.on("change", function (event) {
                    that.positionTypeOnChange(event);
                });


                $element = $("#" + sDataSetName + j + "_" + "actionapply");
                $element.on("change", function (event) {
                    that.actionApplyOnChange(event);
                });

                that.actionApplyOnChangeByElement($element);


                that.doRowChanges(j);
            }
        }

        //Only in edit/view
        if (typeof dataView === "object") {

            dataView.registerAddListener(that.onRowAdd, false);
        }

        setChangesMade(false);


    };


}
;


var spcQcMethod = new SPC.QCMethod();

function doOnLoad() {

    "use strict";

    setTimeout(spcQcMethod.doOnLoad, 1000);

}

sapphire.events.attachEvent(window, "onload", doOnLoad);

