function Utility() {
    
    /**
     * Description: setElementValueWithMapping sets the given fields in detailmaint element based on lookup page selection.
     * The source fields are available in 'mappingFields' parameter. If mappingFields is null, the 'returncolumnidlist'
     * of list element is considered as source fields for given detailmaint fields.
     *
     * @param elementId Detail element id
     * @param fields    semicolon delimited element field names.
     * @param fieldNo   index of the field, which will be filtered.
     * @param objStr    Object hierarchy string if needed. For example "parent.window.opener." or "maint_iframe."
     *                  or just "" to refer current page. "parent.window.opener." is a default value.
     * @param duplicateflag
     * @param mappingFields  list element fields in semicolon delimited string considered as destination field
     *                       for respective element field in fields parameter
     */
    this.setElementValueWithMapping = function (elementId, fields, fieldNo, objStr, duplicateflag, mappingFields) {
        if (objStr == null) {
            objStr = "parent.window.opener.";
        }
        if (duplicateflag == null) {
            duplicateflag = false;
        }
        var sReturnColList = list_iframe.getReturnColumnidList("list");

        var ids = getSelectedIdsInAllPages().split("%3B");
        var idsLength = ids.length;
        if (ids == "" || idsLength == 0) {
            top.showMessage(top.selectAtleastOneItemMsg);
            return false;
        }

        var fieldArr = fields.split(";");
        var mappingArr = mappingFields != null ? mappingFields.split(";") : null;
        var a2Array = eval(objStr + "a2_" + elementId);
        var c1Array = eval(objStr + "c1_" + elementId);
        try {
            var fieldArrLength = fieldArr.length;

            for (var i = 0; i < idsLength; i++) {
                var rowArr = ids[i].split("|");
                if (utility.validateElementValues(a2Array, elementId, fieldArr, fieldNo, rowArr, objStr, duplicateflag)) {
                    eval(objStr + "add" + elementId + "()");
                    var rowId = a2Array.length - 1;
                    if (mappingArr != null) {
                        for (var j = 0; j < fieldArrLength; j++) {
                            // Need to replace  parent.window.opener with objStr. Use 'eval'.
                            parent.window.opener.setColumnValue(elementId, rowId, fieldArr[j],
                                rowArr[list_iframe.getColumnIndexInColumnIdList(mappingArr[j], sReturnColList)]);
								

                                rowArr[list_iframe.getColumnIndexInColumnIdList(mappingArr[j], sReturnColList)];
                        }
                    }
                    else {
                        for (var j = 0; j < fieldArrLength; j++) {
                            try {
                                parent.window.opener.setColumnValue(elementId, rowId, fieldArr[j], rowArr[j]);

                            }
                            catch (err) {
                            }
                        }
                    }
                }
            }
        }
        catch (exp) {
        }
        window.close();
    }

    /**
     * Description: setElementValue sets the given fields in detailmaint element based on lookup page selection.
     *
     * @param elementId Detail element id
     * @param fields    semicolon delimited element field names.
     * @param fieldNo   index of the field, which will be filtered.
     * @param objStr    Object hierarchy string if needed. For example "parent.window.opener." or "maint_iframe."
     *                  or just "" to refer current page. "parent.window.opener." is a default value.
     * @deprecated
     */
    this.setElementValue = function (elementId, fields, fieldNo, objStr, duplicateflag) {

        utility.setElementValueWithMapping(elementId, fields, fieldNo, objStr, duplicateflag, null);
    }

    /**
     * Description: Checks for existance of given value in the fieldid of element. Returns false if found.
     *
     * @param a2Array records which already selected to the detailment.
     * @param elementId detail elementid
     * @param fieldId which will return from the popup list page
     * @param givenValue value based on which duplicate checking will happen.
     * @param objStr    Object hierarchy string if needed. For example "parent.window.opener." or "maint_iframe."
     *                  or just "" to refer current page. "parent.window.opener." is a default value.
     * @return boolean
     * @deprecated
     */
    this.isValidElementValue = function (a2Array, elementId, fieldId, givenValue, objStr) {
        if (objStr == null) {
            objStr = "parent.window.opener.";
        }
        var arrayLength = a2Array.length;
        for (var i = 0; i < arrayLength; i++) {
            eval("var value = " + objStr + "getColumnValue(elementId ,i, fieldId )");
            if (givenValue == value) {
                return false;
            }
        }
        return true;
    }

    /**
     * Description: Validates the values of selected row represented by rowArr and rowArrNo of a list element with fields
     * of element and returns false if already found.
     * @param a2Array records which already selected to the detailment.
     * @param elementId detail elementid
     * @param fieldArr which will return from the popup list page
     * @param fieldArrNo value based on which duplicate checking will happen.
     * @param rowArr value based on which duplicate checking will happen.
     * @param rowArrNo value based on which duplicate checking will happen.
     * @param objStr    Object hierarchy string if needed. For example "parent.window.opener." or "maint_iframe."
     *                  or just "" to refer current page. "parent.window.opener." is a default value.
     * @param duplicateflag
     * @return boolean
     */
    this.validateElementValues = function (a2Array, elementId, fieldArr, fieldArrNo, rowArr, objStr, duplicateflag) {
        if (objStr == null) {
            objStr = "parentWindowOpenerObj.";
        }
        var arrayLength = a2Array.length;
        var fieldNo = fieldArrNo;
        var arrayFieldNoLength = fieldNo.toString().indexOf(";") != -1 ? fieldNo.toString().split(";").length : 1;
        var givenValueString = "";
        var valueString = "";

        for (var k = 0; k < arrayFieldNoLength; k++) {
            givenValueString = givenValueString + ";" + rowArr[k];
        }

        for (var i = 0; i < arrayLength; i++) {
            valueString = "";
            for (var j = 0; j < arrayFieldNoLength; j++) {
                var fieldId = fieldArr[j];
                eval("var value = " + objStr + "getColumnValue(elementId ,i, fieldId )");
                valueString = valueString + ";" + value;
            }

            if (givenValueString.substring(1) == valueString.substring(1) && duplicateflag == false) {
                return false;
            }
        }
        return true;
    }

    /**
     *  setColumnValue function sets a column value in the detailmaintelement.
     *  @param  elementid       elementid
     *  @param  rowid           rowid in which the column value is to be set.
     *  @param  columnid        columnid in which the value is to be set.
     *  @param  value           new value which is to be set.
     *  @return errMsg          String containing error message if any.
     *                          zero length string if there are no errors.
     */

    this.setColumnValue = function (elementid, rowid, columnid, value, isOnload) {
        if (isOnload == undefined || isOnload == null || isOnload == '') {
            isOnload = false;
        }

        //alert('setColumnValue Row ' + rowid + ' column ' + columnid + ' value ' + value);
        var areInputsValid = true;
        var errMsg = "";
        if (typeof(elementid) == 'undefined' || elementid.trim().length == 0) {
            errMsg += 'ERROR: "elementid" not found.\n';
            areInputsValid = false;
        }
        if (typeof(rowid) == 'undefined') {
            errMsg += 'ERROR: "rowid" not found.\n';
            areInputsValid = false;
        }
        if (typeof(columnid) == 'undefined' || columnid.trim().length == 0) {
            errMsg += 'ERROR: "columnid" not found.\n';
            areInputsValid = false;
        }
        if (typeof(value) == 'undefined') {
            errMsg += 'ERROR: "value" not found.\n';
            areInputsValid = false;
        }
        if (!areInputsValid) {
            top.showMessage(top.columnValueCannotBeSetMsg + "\n"
                + errMsg);
            return errMsg;
        }

        var columnProps = getColumnProps(elementid, columnid);
        // EM Removed the check as hidden columns are not updated anymore
        // Avoid updating something in case the column is not present
        //if (columnProps != null) {
        if (columnProps != null && columnProps.length >= 5) {
            columnType = columnProps[4];
        }
        if (columnType.trim().length == 0) {
            columnType = "readonly";
        }

        if (columnType == "hidden") {
            eval('var c1array = c1_' + elementid);
            eval('var a2array = a2_' + elementid);
            var columnindex = getColumnIndex(elementid, columnid);
            a2array[rowid][columnindex] = value;
            if (!isOnload) {
                if (a2array[rowid][c1array.length] != 'N') {
                    a2array[rowid][c1array.length] = 'E';
                }
            }
            //setChangesMade_this(elementid);
        }
        else if (columnType == "readonly") {
            //alert('Mod readonly TBODY: ' + eval('top.document.maint_iframe.' + elementid + '.getElementsByTagName("TBODY").length') + " Rows: " + eval('top.document.maint_iframe.' + elementid + '.getElementsByTagName("TBODY")[0].rows.length'));
            eval('var c1array = c1_' + elementid);
            eval('var a2array = a2_' + elementid);
            // This doesn't work when rows are moved up and down. The name of the cell remains the same, but the number doesn't correspond to the row number anymore
            //var td = document.getElementById('cell_' + elementid + '_' + columnid + '_' + rowid);
            var cells = eval('top.document.maint_iframe.' + elementid + '.getElementsByTagName("TBODY")[0].rows[' + rowid + '].cells');
            var startInnerHTML = '';
            var endInnerHTML = '';
            var newInnerHTML = '';
            var thisCellContents
            for (var i = 1; i < cells.length; i++) {
                //thisCellContents = eval('top.document.maint_iframe.formulamaint.getElementsByTagName("TBODY")[0].rows[' + rowid + '].cells[' + i + ']');
                // Changed elementName to elementid
                thisCellContents = eval('top.document.maint_iframe.' + elementid + '.getElementsByTagName("TBODY")[0].rows[' + rowid + '].cells[' + i + ']');
                var thisCellId = thisCellContents.id;
                // Strip off the rownumber
                thisCellId = thisCellId.substr(0, thisCellId.lastIndexOf('_'));
                if (thisCellId == 'cell_' + elementid + '_' + columnid) {
                    var innerHTML = thisCellContents.innerHTML;
                    var posValue = innerHTML.indexOf('value=');
                    if (posValue >= 0) {
                        startInnerHTML = innerHTML.substr(0, posValue);
                        endInnerHTML = innerHTML.substr(innerHTML.indexOf(' ', posValue + 1));
                        newInnerHTML = startInnerHTML + ' value=' + value + ' ' + endInnerHTML;
                    } else {
                        newInnerHTML = value;
                    }
                    break;
                }
            }
            //alert('Updating Row ' + rowid + ' column ' + columnid + ' Old InnerHTML: ' + thisCellContents.innerHTML + ' New InnerHTML:' + newInnerHTML);
            thisCellContents.innerHTML = newInnerHTML;
            var columnindex = getColumnIndex(elementid, columnid);
            a2array[rowid][columnindex] = value;
            if (!isOnload) {
                if (a2array[rowid][c1array.length] != 'N') {
                    a2array[rowid][c1array.length] = 'E';
                }
            }
            //setChangesMade_this(elementid);
        }
        else {
            var cells = eval('top.document.maint_iframe.' + elementid + '.getElementsByTagName("TBODY")[0].rows[' + rowid + '].cells');
            var field;
            for (var i = 1; i < cells.length; i++) {
                //thisCellContents = eval('top.document.maint_iframe.formulamaint.getElementsByTagName("TBODY")[0].rows[' + rowid + '].cells[' + i + ']');
                //thisCellContents = eval('top.document.maint_iframe.' + ElementName + '.getElementsByTagName("TBODY")[0].rows[' + rowid + '].cells[' + i + ']');
                thisCellContents = eval('top.document.maint_iframe.' + elementid + '.getElementsByTagName("TBODY")[0].rows[' + rowid + '].cells[' + i + ']');
                var thisCellId = thisCellContents.id;
                // Strip off the rownumber
                thisCellId = thisCellId.substr(0, thisCellId.lastIndexOf('_'));
                if (thisCellId == 'cell_' + elementid + '_' + columnid) {
                    //alert('No Cell: ' + thisCellContents.id.substr(thisCellContents.id.indexOf("_") + 1) + ' ' + document.getElementById(thisCellContents.id.substr(thisCellContents.id.indexOf("_") + 1)));
                    //alert(thisCellContents + ' Id: ' +  thisCellContents.id);
                    field = document.getElementById(thisCellContents.id.substr(thisCellContents.id.indexOf("_") + 1));
                    break;
                }
            }
            //var field = document.getElementById(elementid + '_' + columnid + '_' + rowid);

            if (typeof(field) == 'undefined' || field == null) {
                //alert('undefined')
                top.showMessage(top.columnValueCannotBeSetMsg + "\n"
                    + elementid + '_' + columnid + '_' + rowid
                    + top.fieldNotFound);
                return errMsg;
            }
            if (columnType == 'dropdownlist' || columnType == 'dropdowncombo') {
                //alert('dropdownlist')
                /**
                 * Now dropdownlist and dropdowncombo fields are not html select elements, these are now html
                 * input fields, so need to change this functionality
                 * Author - Jitendra Rana
                 * Date - Aug 25, 2004
                 */
                field.value = value;
                //field.fireEvent('onchange');
                // Update the a2array
                eval('var c1array = c1_' + elementid);
                eval('var a2array = a2_' + elementid);
                var columnindex = getColumnIndex(elementid, columnid);
                a2array[rowid][columnindex] = value;
                if (!isOnload) {
                    if (a2array[rowid][c1array.length] != 'N') {
                        a2array[rowid][c1array.length] = 'E';
                    }
                }
            }
            else if (columnType == 'input' || columnType == 'lookup') {
                //alert('input ' + field.value)
                field.value = value;
                //field.fireEvent('onchange');
                // Update the a2array
                eval('var c1array = c1_' + elementid);
                eval('var a2array = a2_' + elementid);
                var columnindex = getColumnIndex(elementid, columnid);
                //alert('About to set value ' + value);
                a2array[rowid][columnindex] = value;
                //alert('Done setting value');
                if (!isOnload) {
                    if (a2array[rowid][c1array.length] != 'N') {
                        a2array[rowid][c1array.length] = 'E';
                    }
                }
            }
            else {
                top.showMessage(top.columnValueCannotBeSetForColumnTypeMsg + " "
                    + columnType);
            }
        }
        //}
        var columnType = "";
        return errMsg;
    }

}

if (typeof( utility ) == "undefined") {
    utility = new Utility();
}
sapphire.events.fireEvent( utility.HideButtons, "onload" );