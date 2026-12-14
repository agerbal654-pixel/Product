/*global sapphire, dynamicmaint */

function DataLoader() {

    "use strict";

    function repaintDatasetElements(elementIds, focusFieldId, sdiworkitem, sdidata, sdidataitem, sdidataapproval) {
        var i,
            elementIdArr,
            elementId,
            elementConfig,
            elementType,
            jsFuncName,
            innerTable;

        elementIdArr = elementIds.split(";");
        for (i = 0; i < elementIdArr.length; i++) {
            elementId = elementIdArr[i];
            elementConfig = dynamicmaint.getFormConfig(elementId);
            elementType = elementConfig.type;
            jsFuncName = elementConfig.jsfunc;

            if (elementType === "datasetgrid") {
                window[jsFuncName].addNewDatasetRows(sdiworkitem, sdidata, sdidataitem, sdidataapproval);
                innerTable = document.getElementById(elementId + "_tablediv");
                if (innerTable) {
                    innerTable.scrollTop = innerTable.scrollHeight;
                }

            } else if (elementType === "grid") {
                window[jsFuncName].repaintGrid();
                innerTable = document.getElementById(elementId + "_tablediv");
                if (innerTable) {
                    innerTable.scrollTop = innerTable.scrollHeight;
                }

            } else if (elementType === "multimaint") {
                window[jsFuncName].repaintGrid(focusFieldId);
            }

        }
    }

    function repaintElements(elementIds, focusFieldId) {
        var elementConfig,
            elementType,
            jsFuncName,
            innerTable,
            elementIdArr,
            elementId,
            i;

        elementIdArr = elementIds.split(";");
        for (i = 0; i < elementIdArr.length; i++) {
            elementId = elementIdArr[i];
            elementConfig = dynamicmaint.getFormConfig(elementId);
            elementType = elementConfig.type;
            jsFuncName = elementConfig.jsfunc;

            if (elementType === "grid") {
                window[jsFuncName].repaintGrid(elementId);
                innerTable = document.getElementById(elementId + "_tablediv");
                innerTable.scrollTop = innerTable.scrollHeight;
            }
            else if (elementType === "multimaint") {
                window[jsFuncName].repaintGrid(focusFieldId);
            }
        }
    }

    /**
     * When category id is entered, add a new column.
     *
     * @param {string} elementid - element to be repainted
     * @param {string} detailSDC - detail SDC id
     * @param {object} lookupField1 - input field (for detail keyid1)
     * @param {object|undefined} lookupField2 - input field2 (for detail keyid2)
     * @param {object|undefined} lookupField3 - input field3 (for detail keyid3)
     * @param {string} datasetName - data set into which the fetched data is appended
     * @param {string} keyid1 - keyid 1
     * @param {string=} keyid2 - keyid 2
     * @param {string=} keyid3 - keyid 3
     */
    this.detailKeyEntered = function (elementid, detailSDC, lookupField1, lookupField2, lookupField3, datasetName, keyid1, keyid2, keyid3) {
        var props,
            detailKeyid;

        detailKeyid = lookupField1.value;
        if (lookupField2) {
            detailKeyid += "|" + lookupField2.value;
        }
        if (lookupField3) {
            detailKeyid += "|" + lookupField3.value;
        }

        props = {
            "detailsdcid" : detailSDC,
            "detailkeyid" : detailKeyid,
            "sdcid": dynamicmaint.getSdcid(),
            "keyid1": keyid1,
            "keyid2": keyid2,
            "keyid3": keyid3,
            "pageid": sapphire.page.name,
            "elementId": elementid,
            "focusFieldId": lookupField1.id,
            "datasetName": datasetName
        };
        sapphire.ajax.callClass(dynamicmaint.getAjaxPackage() + ".SearchDetailSDI",
            "dataLoader.searchDetailCallback", props, true);
        lookupField1.value = "";
        lookupField1.focus();
    };

    /**
     * Add SDI categories to grid.
     *
     * @param {Array} data - detail data that was found with given id
     * @param {Array} headerData - detail header data that was found with given id
     * @param {Object} callbackArgs - arguments sent to AJAX function
     */
    this.searchDetailCallback = function (data, headerData, callbackArgs) {
        var elementId,
            focusFieldId,
            datasetName;

        if (data.length === 0) {
            return;
        }

        elementId = callbackArgs.elementId;
        focusFieldId = callbackArgs.focusFieldId;
        datasetName = callbackArgs.datasetName;

        //First update usersequence and rowstatus to lines.
        dynamicmaint.updateUsersequence(data, datasetName, true);

        //add new rows to form data
        dynamicmaint.addRowsToFormData(data, datasetName);

        //find appropriate element and redraw it
        repaintElements(elementId, focusFieldId);

        dynamicmaint.setDataChanged(true);
    };

    /**
     * When control card id is entered, fetch the data.
     *
     * @param {string} elementId - element to be repainted
     * @param {object} lookup - input field
     * @param {string} keyid1 - keyid 1
     * @param {string=} keyid2 - keyid 2
     * @param {string=} keyid3 - keyid 3
     */
    this.controlCardEntered = function (elementId, lookup, keyid1, keyid2, keyid3) {
        var props;

        props = {
            "sdcid": dynamicmaint.getSdcid(),
            "controlcardid": lookup.value,
            "elementid": elementId,
            "keyid1": keyid1,
            "keyid2": keyid2,
            "keyid3": keyid3,
            "pageid": sapphire.page.name,
            "focusfieldid": lookup.id
        };
        sapphire.ajax.callClass(dynamicmaint.getAjaxPackage() + ".SearchControlCard",
            "dataLoader.controlCardEnteredCallback", props, true);
        lookup.value = "";
        lookup.focus();
    };

    /**
     * Add SDI categories to grid.
     *
     * @param {Array} controlCard - control card that was found with given id
     * @param {string} elementId - element id
     * @param {string} focusFieldId - focus field
     */
    this.controlCardEnteredCallback = function (controlCard, elementId, focusFieldId) {

        if (controlCard.length === 0) {
            return;
        }

        //First update usersequence and rowstatus to lines.
        dynamicmaint.updateUsersequence(controlCard, "sdicontrolcard", true);

        //add new rows to form data
        dynamicmaint.addRowsToFormData(controlCard, "sdicontrolcard");

        //find appropriate element and redraw it
        repaintElements(elementId, focusFieldId);

        dynamicmaint.setDataChanged(true);
    };

    /**
     * When address id is entered, add a new column.
     *
     * @param {string} elementid - element to be repainted
     * @param {object} lookup - lookup object containing address id
     * @param {string} addresstype - entered address type
     * @param {string} keyid1 - keyid 1
     * @param {string=} keyid2 - keyid 2
     * @param {string=} keyid3 - keyid 3
     */
    this.addressEntered = function (elementid, lookup, addresstype, keyid1, keyid2, keyid3) {
        var props;

        props = {
            "sdcid": dynamicmaint.getSdcid(),
            "addressid": lookup.value,
            "addresstype": addresstype,
            "elementid": elementid,
            "keyid1": keyid1,
            "keyid2": keyid2,
            "keyid3": keyid3,
            "pageid": sapphire.page.name,
            "focusfieldid": lookup.id
        };
        sapphire.ajax.callClass(dynamicmaint.getAjaxPackage() + ".SearchAddress",
                "dataLoader.addressEnteredCallback", props, true);
        lookup.value = "";
        lookup.focus();
    };

    /**
     * Add SDI categories to grid.
     *
     * @param {Array} address - sdi address dataset containing addressid and addresstype that was found with given id
     * @param {string} elementId - element id
     * @param {string} focusFieldId - focus field
     */
    this.addressEnteredCallback = function (address, elementId, focusFieldId) {

        if (address.length === 0) {
            return;
        }

        //First update usersequence and rowstatus to lines.
        dynamicmaint.updateUsersequence(address, "sdiaddress", true);

        //add new rows to form data
        dynamicmaint.addRowsToFormData(address, "sdiaddress");

        //find appropriate element and redraw it
        repaintElements(elementId, focusFieldId);
        dynamicmaint.setDataChanged(true);
    };


    /**
     * When specification id is entered, add a new column.
     *
     * @param {string} elementid - element to be repainted
     * @param {object} inputField - primary key field
     * @param {object} inputField2 - primary key 2 field
     * @param {string} keyid1 - keyid 1
     * @param {string=} keyid2 - keyid 2
     * @param {string=} keyid3 - keyid 3
     */
    this.specEntered = function (elementid, inputField, inputField2, keyid1, keyid2, keyid3) {
        var specId,
            props;

        specId = inputField.value;
        if (inputField2) {
            specId += "|" + inputField2.value;
            inputField2.value = "";
        }

        props = {
            "specid": specId,
            "elementid": elementid,
            "keyid1": keyid1,
            "keyid2": keyid2,
            "keyid3": keyid3,
            "pageid": sapphire.page.name,
            "focusfieldid": inputField.id
        };
        sapphire.ajax.callClass(dynamicmaint.getAjaxPackage() + ".SearchSpec",
                "dataLoader.specEnteredCallback", props, true);
        inputField.value = "";
        inputField.focus();
    };

    /**
     * Add SDI specs to grid.
     *
     * @param {Array} sdispec - sdi spec(s) that were found with given id
     * @param {string} elementId - element id
     * @param {string} focusFieldId - focus field
     */
    this.specEnteredCallback = function (sdispec, elementId, focusFieldId) {

        if (sdispec.length === 0) {
            return;
        }

        //First update usersequence and rowstatus to lines.
        dynamicmaint.updateUsersequence(sdispec, "sdispec", true);

        //add new rows to form data
        dynamicmaint.addRowsToFormData(sdispec, "sdispec");

        //find appropriate element and redraw it
        repaintElements(elementId, focusFieldId);

        dynamicmaint.setDataChanged(true);
    };

    /**
     * When role id is entered, add a new column.
     *
     * @param {string} elementid - element to be repainted
     * @param {object} lookup - lookup object
     * @param {string} keyid1 - keyid 1
     * @param {string=} keyid2 - keyid 2
     * @param {string=} keyid3 - keyid 3
     */
    this.roleEntered = function (elementid, lookup, keyid1, keyid2, keyid3) {
        var props;

        props = {
            "roleid": lookup.value,
            "elementid": elementid,
            "keyid1": keyid1,
            "keyid2": keyid2,
            "keyid3": keyid3,
            "pageid": sapphire.page.name,
            "focusfieldid": lookup.id
        };
        sapphire.ajax.callClass(dynamicmaint.getAjaxPackage() + ".SearchRole",
                "dataLoader.roleEnteredCallback", props, true);
        lookup.value = "";
        lookup.focus();
    };

    /**
     * Add SDI roles to grid.
     *
     * @param {Array} sdirole - sdi spec(s) that were found with given id
     * @param {string} elementId - element id
     * @param {string} focusFieldId - focus field
     */
    this.roleEnteredCallback = function (sdirole, elementId, focusFieldId) {

        if (sdirole.length === 0) {
            return;
        }

        //First update usersequence and rowstatus to lines.
        dynamicmaint.updateUsersequence(sdirole, "sdirole", true);

        //add new rows to form data
        dynamicmaint.addRowsToFormData(sdirole, "sdirole");

        //find appropriate element and redraw it
        repaintElements(elementId, focusFieldId);

        dynamicmaint.setDataChanged(true);
    };

    /**
     * When category id is entered, add a new column.
     *
     * @param {string} elementid - element to be repainted
     * @param {object} lookup - input field
     * @param {string} keyid1 - keyid 1
     * @param {string=} keyid2 - keyid 2
     * @param {string=} keyid3 - keyid 3
     */
    this.categoryEntered = function (elementid, lookup, keyid1, keyid2, keyid3) {
        var props;

        props = {
            "sdcid": dynamicmaint.getSdcid(),
            "categoryid": lookup.value,
            "elementid": elementid,
            "keyid1": keyid1,
            "keyid2": keyid2,
            "keyid3": keyid3,
            "pageid": sapphire.page.name,
            "focusfieldid": lookup.id
        };
        sapphire.ajax.callClass(dynamicmaint.getAjaxPackage() + ".SearchCategory",
                "dataLoader.categoryEnteredCallback", props, true);
        lookup.value = "";
        lookup.focus();
    };

    /**
     * Add SDI categories to grid.
     *
     * @param {Array} category - sdi category that was found with given id
     * @param {string} elementId - element id
     * @param {string} focusFieldId - focus field
     */
    this.categoryEnteredCallback = function (category, elementId, focusFieldId) {

        if (category.length === 0) {
            return;
        }

        //First update usersequence and rowstatus to lines.
        dynamicmaint.updateUsersequence(category, "category", true);

        //add new rows to form data
        dynamicmaint.addRowsToFormData(category, "category");

        //find appropriate element and redraw it
        repaintElements(elementId, focusFieldId);

        dynamicmaint.setDataChanged(true);
    };

    /**
     * Function to call when workitem is selected from lookup list or via DynamicLookup.
     *
     * @param {string} datasetelementid - sdidata grid element id
     * @param {Object} inputField - input field where workitem id is entered
     * @param {Object} inputField2 - input field where workitem version id is entered
     * @param {string} keyid1 - keyid1 field
     * @param {string=} keyid2 - keyid2 field
     * @param {string=} keyid3 - keyid3 field
     */
    this.workitemEntered = function (datasetelementid, inputField, inputField2, keyid1, keyid2, keyid3, applyworkitem) {
        var props,
            workitemid;

        if (applyworkitem === undefined) {
            applyworkitem = "";
        }

        workitemid = inputField.value;
        if (inputField2) {
            workitemid += "|" + inputField2.value;
            inputField2.value = "";
        }

        props = {
            "workitemid": workitemid,
            "elementid": datasetelementid,
            "keyid1": keyid1,
            "keyid2": keyid2,
            "keyid3": keyid3,
            "pageid": sapphire.page.name,
            "focusfieldid": inputField.id,
            "applyworkitem": applyworkitem
        };
        sapphire.ajax.callClass(dynamicmaint.getAjaxPackage() + ".SearchSdidataGroup",
            "dataLoader.addDatasetsCallback", props, true);
        inputField.value = "";
        inputField.focus();
    };

    /**
     * Function to call when workitem is selected from lookup list or via DynamicLookup.
     *
     * @param {string} datasetelementid - sdidata grid element id
     * @param {Object} inputField - input field where paramlist id is entered
     * @param {Object} inputField2 - input field where paramlist version id is entered
     * @param {Object} inputField3 - input field where variant id is entered
     * @param {string} keyid1 - keyid1 field
     * @param {string=} keyid2 - keyid2 field
     * @param {string=} keyid3 - keyid3 field
     */
    this.paramlistEntered = function (datasetelementid, inputField, inputField2, inputField3, keyid1, keyid2, keyid3) {
        var props,
            paramlistid;

        paramlistid = inputField.value;
        if (inputField2 && inputField3) {
            paramlistid += ("|" + inputField2.value + "|" + inputField3.value);
            inputField2.value = "";
            inputField3.value = "";
        }

        props = {
            "paramlistid": paramlistid,
            "elementid": datasetelementid,
            "keyid1": keyid1,
            "keyid2": keyid2,
            "keyid3": keyid3,
            "pageid": sapphire.page.name,
            "focusfieldid": inputField.id
        };

        sapphire.ajax.callClass(dynamicmaint.getAjaxPackage() + ".SearchSdidataGroup",
            "dataLoader.addDatasetsCallback", props, true);
        inputField.value = "";
        inputField.focus();
    };

    /**
     * Update __rowid and dataset fields to given sdidata rows.
     *
     * @param {Array} sdidata - new sdidata rows fetched with AJAX
     * @param {boolean} ignoreduplicates - when "Y", set dataset to 0 and update rowstatus to X, if same dataset already exists
     */
    function updateDataset(sdidata, ignoreduplicates) {
        var i,
            j,
            datasource,
            keyid1,
            keyid2,
            keyid3,
            paramlistid,
            paramlistversionid,
            variantid,
            maxDataset,
            prevMaxDataset,
            prevData,
            forceNewFlag,
            datasetAdd;

        datasource = "sdidata";

        prevData = dynamicmaint.getFormData(datasource);
        if (prevData === undefined) {
            prevData = [ ];
        }

        //datasetNumberCache = { };

        for (i = 0; i < sdidata.length; i++) {
            keyid1 = sdidata[i].keyid1;
            keyid2 = sdidata[i].keyid2;
            keyid3 = sdidata[i].keyid3;
            paramlistid = sdidata[i].paramlistid;
            paramlistversionid = sdidata[i].paramlistversionid;
            variantid = sdidata[i].variantid;
            forceNewFlag = sdidata[i].forcenewflag;
            datasetAdd = Number(sdidata[i].__dataset);
            maxDataset = 0;
            //if (datasetNumberCache[keyid1 + keyid2 + keyid3 + paramlistid + paramlistversionid + variantid] !== undefined) {
            //    maxDataset = datasetNumberCache[keyid1 + keyid2 + keyid3 + paramlistid + paramlistversionid + variantid];
            //} else {
            for (j = 0; j < prevData.length; j++) {
                if (prevData[j].keyid1 === keyid1 && prevData[j].keyid2 === keyid2 && prevData[j].keyid3 === keyid3 &&
                    prevData[j].paramlistid === paramlistid && prevData[j].paramlistversionid === paramlistversionid && prevData[j].variantid === variantid
                    && prevData[j].__rowstatus !== "X") {
                    prevMaxDataset = Number(prevData[j].dataset);
                    if (prevMaxDataset > maxDataset) {
                        maxDataset = prevMaxDataset;
                    }
                }
            }
            //}
            maxDataset += 1;
            if (datasetAdd !== undefined && !isNaN(datasetAdd)) {
                maxDataset += Number(datasetAdd);
            }

            sdidata[i].dataset = maxDataset;

            if (maxDataset > 1 && (ignoreduplicates || forceNewFlag === "N")) {
                sdidata[i].dataset = 0;
                /*jslint nomen:true*/
                sdidata[i].__rowstatus = "X";
            }
        }
    }

    /**
     * Get next workitem instance number.
     *
     * @param {Array} sdiworkitem - array of new SDIWorkItem or SDIData rows, with workiteminstance missing
     * @param {string} workitemField - either "workitemid" or "sourceworkitemid"
     * @param {string} instanceField - either "workiteminstance" or "sourceworkiteminstance"
     * @param {string} parentInstanceField - "__parentworkiteminstance" or null
     * @param {boolean} ignoreduplicates - if true, and instance > 1, set row status to X (non-visible).
     */
    function updateWorkitemInstance(sdiworkitem, workitemField, instanceField, parentInstanceField, ignoreduplicates) {
        var i,
            j,
            datasource,
            keyid1,
            keyid2,
            keyid3,
            workitemid,
            maxWorkiteminstance,
            prevMaxWorkiteminstance,
            prevData,
            instanceAdd;

        datasource = "sdiworkitem";

        prevData = dynamicmaint.getFormData(datasource);
        if (prevData === undefined) {
            prevData = [ ];
        }

        for (i = sdiworkitem.length - 1; i >= 0; i--) {
            keyid1 = sdiworkitem[i].keyid1;
            keyid2 = sdiworkitem[i].keyid2;
            keyid3 = sdiworkitem[i].keyid3;
            workitemid = sdiworkitem[i][workitemField];
            instanceAdd = sdiworkitem[i].__workiteminstance;
            //var workitemversionid = sdiworkitem[i].workitemversionid;

            maxWorkiteminstance = 0;
            if (instanceAdd !== undefined && !isNaN(instanceAdd)) {
                maxWorkiteminstance += Number(instanceAdd);
            }

            for (j = 0; j < prevData.length; j++) {
                if (prevData[j].keyid1 === keyid1 && prevData[j].keyid2 === keyid2 && prevData[j].keyid3 === keyid3 && prevData[j].workitemid === workitemid && prevData[j].__rowstatus !== "X") {
                    //if (prevData[j].__rowstatus === "D" && ignoreduplicates) {
                    //a previous row has been deleted - use the same usersequence
                    //    prevData[j].__rowstatus = "";
                    //}
                    prevMaxWorkiteminstance = Number(prevData[j].workiteminstance);
                    if (prevMaxWorkiteminstance > maxWorkiteminstance) {
                        maxWorkiteminstance = prevMaxWorkiteminstance;
                    }
                }
            }

            maxWorkiteminstance += 1;
            sdiworkitem[i][instanceField] = maxWorkiteminstance;
            sdiworkitem[i][parentInstanceField] = maxWorkiteminstance;
            if (maxWorkiteminstance > 1 && ignoreduplicates) {
                sdiworkitem.splice(i, 1);
            }
        }
    }

    /**
     * Callback function that adds data sets to form config and repaints data set grid element. It may be fired
     * when user has entered Workitem id, Paramlist id, or entered Product or Test set.
     *
     * If product was entered and it has default test set, the test set is updated to test set field.
     *
     * @param {object} data - data collection
     * @param {string} elementIds - dataset grid element id
     * @param {string} focusFieldId - set focus to this field after page refresh
     * @param {string} testSetId - default test set
     * @param {string} testSetIdField - test set field
     * @param {string} ignoreDuplicates - if "Y", the dataset is not added, if it is already in element data.
     */
    this.addDatasetsCallback = function (data, elementIds, focusFieldId, testSetId, testSetIdField, ignoreDuplicates) {
        var sdiWorkItemData,
            sdiDataData,
            sdiApprovalData,
            sdiDataItemData,
            sdiSpecData,
            workItemRowsAdded,
            sdidataRowsAdded,
            testSetField,
            rowNum;

        sdiWorkItemData = data.sdiworkitem;
        sdiDataData = data.sdidata;
        sdiApprovalData = data.sdidataapproval;
        sdiDataItemData = data.sdidataitem;
        sdiSpecData = data.sdispec;

        rowNum = dynamicmaint.getActiveRow();

        workItemRowsAdded = sdiWorkItemData.length > 0;
        sdidataRowsAdded = false;
        if (!workItemRowsAdded) {
            sdidataRowsAdded = sdiDataData.length > 0;
        }

        if (!workItemRowsAdded && !sdidataRowsAdded && sdiSpecData.length === 0) {
            return;
        }

        //First update usersequence and rowstatus to lines.
        dynamicmaint.updateUsersequence(sdiWorkItemData, "sdiworkitem", workItemRowsAdded);
        dynamicmaint.updateUsersequence(sdiDataData, "sdidata", sdidataRowsAdded);
        dynamicmaint.updateUsersequence(sdiApprovalData, "sdidataapproval", false);
        dynamicmaint.updateUsersequence(sdiDataItemData, "sdidataitem", false);
        dynamicmaint.updateUsersequence(sdiSpecData, "sdispec", true);

        //update dataset and workiteminstance fields
        updateWorkitemInstance(sdiWorkItemData, "workitemid", "workiteminstance", null, (ignoreDuplicates === "Y"));
        updateWorkitemInstance(sdiDataData, "sourceworkitemid", "sourceworkiteminstance", "__parentworkiteminstance", (ignoreDuplicates === "Y"));
        updateDataset(sdiDataData, (ignoreDuplicates === "Y"));
        updateDataset(sdiApprovalData, (ignoreDuplicates === "Y"));
        updateDataset(sdiDataItemData, (ignoreDuplicates === "Y"));

        //add new rows to form data
        dynamicmaint.addRowsToFormData(sdiWorkItemData, "sdiworkitem");
        dynamicmaint.addRowsToFormData(sdiDataData, "sdidata");
        dynamicmaint.addRowsToFormData(sdiApprovalData, "sdidataapproval");
        dynamicmaint.addRowsToFormData(sdiDataItemData, "sdidataitem");
        dynamicmaint.addRowsToFormData(sdiSpecData, "sdispec");

        //find appropriate element(s) and redraw
        repaintDatasetElements(elementIds, focusFieldId, sdiWorkItemData, sdiDataData, sdiDataItemData, sdiApprovalData);

        //update testset id
        if (testSetId !== "") {
            testSetField = document.getElementById(testSetIdField);
            if (testSetIdField.startsWith("pr0_")) {
                testSetIdField = testSetIdField.substring(4);
            } else if (dynamicmaint.isMultiEdit() && testSetIdField.startsWith("mm")) {
                rowNum = testSetIdField.substring(2, testSetIdField.indexOf("_") );
                testSetIdField = testSetIdField.substring(testSetIdField.indexOf("_") + 1);
            }
            dynamicmaint.setChangedData("primary", rowNum, testSetIdField, testSetId);
            if (testSetField) {
                testSetField.value = testSetId;
                //no event trigger because it will possibly result an endless loop!
            }
        }

        dynamicmaint.setDataChanged(true);
    };

}

var dataLoader = new DataLoader();