/*
 * Copyright (c) 2013 Software Point Oy.  All rights reserved.
 *
 * Project: DYNAMICMAINT
 *
 * This software is the proprietary information of Software Point Oy.
 * Use is subject to license terms.
 */

/*global GridHandler, dynamicmaint, sapphire */

/**
 * Grid handler function. Extends LabVantage grid handling functionality.
 *
 * $Author: amaire $
 * $Revision: 1.2 $
 * $Date: 2022/03/07 10:03:21 $
 */
function DMGridHandler() {

    "use strict";

    /**
     * Type definition for JSON parsed objects
     *
     * @typedef {object}
     * @property {string} columnid
     * @property {string} columntype
     * @property {object} fields
     */

    /*
    function divOption(id, text, func) {
        var optionDiv = document.createElement("div");
        optionDiv.className = "menu";
        optionDiv.id = id;
        optionDiv.innerHTML = sapphire.translate(text);
        sapphire.events.attachEvent(optionDiv, "onclick", func);
        sapphire.events.attachEvent(optionDiv, "onmouseover", function() {
            optionDiv.className = "menuselected";
        });
        sapphire.events.attachEvent(optionDiv, "onmouseout", function() {
            optionDiv.className = "menu";
        });
        return optionDiv;
    }

    function menuSeparator() {
        var separator = document.createElement("div");
        separator.className = "menusep1";
        return separator;
    }

    function createContextDiv(elementId, lookupConfig) {
        var contextDiv,
            contextDivFrame,
            menuShadowDiv,
            i,
            option;

        contextDiv = document.createElement("div");
        contextDiv.id = elementId + "menu1";
        contextDiv.selectblockerid = elementId + "menu1selectblocker";
        contextDiv.style.position = "absolute";
        contextDiv.style.display = "none";

        contextDivFrame = document.createElement("iframe");
        contextDivFrame.id = elementId + "menu1selectblocker";
        contextDivFrame.frameborder = "0";
        contextDivFrame.width = "100px";
        contextDivFrame.style.position = "relative";
        contextDivFrame.style.top = "0px";
        contextDivFrame.style.left = "0px";
        contextDivFrame.src = "WEB-CORE/blank.html";
        contextDiv.appendChild(contextDivFrame);

        menuShadowDiv = document.createElement("div");
        menuShadowDiv.id = elementId + "menu1shadow";
        menuShadowDiv.className = "menushadow";
        menuShadowDiv.style.position = "absolute";
        menuShadowDiv.style.top = "5px";
        menuShadowDiv.style.left = "5px";
        contextDiv.appendChild(menuShadowDiv);

        if (sapphire.browser.ie) {
            contextDiv.appendChild(divOption(elementId + "cut", "Cut", contextDiv.handler.cut()));
            contextDiv.appendChild(divOption(elementId + "copy", "Copy", contextDiv.handler.copy()));
            contextDiv.appendChild(divOption(elementId + "paste", "Paste", contextDiv.handler.paste()));
            contextDiv.appendChild(menuSeparator());
        }

        for (i = 0; i < lookupConfig.length; i++) {
            option = divOption();
            contextDiv.appendChild(option);
        }
    }
    */

    function isNumber(n) {
        return !isNaN(parseFloat(n)) && isFinite(n);
    }

    /**
     * Initializes multi-maint page grid handler.
     *
     * @param {string} elementid - element id
     * @param {object} elementConfig - configuration
     * @param {object} primaryData - primary SDI data
     */
    this.initMultiMaintHandler = function (elementid, elementConfig, primaryData) {
        var cells,
            columns,
            i,
            j,
            columnid,
            columnType,
            handler;

        cells = [];
        columns = elementConfig.columns;

        for (i = 0; i < primaryData.length; i++) {
            cells[i] = [ ];
            for (j = 0; j < columns.length; j++) {
                columnid = columns[j].columnid;
                columnType = columns[j].columntype;
                if (columnType !== "hidden" && columnType !== "readonly") {
                    cells[i][cells[i].length] = "mm" + i + "_" + columnid;
                }
            }
        }

        handler = new GridHandler(cells, elementid + "menu1", elementid, -1, -1, elementid + "menu1shadow", elementid + "menu1selectblocker");
        dynamicmaint.addGridHandler(elementid, handler);
    };

    /**
     * Returns row number.
     *
     * @param {object} inputelement
     * @return {number} row number
     */
    this.getRowNum = function (inputelement) {
        var retval,
            id;

        retval = 0;
        if (inputelement) {
            id = inputelement.id; //should be pr[rownum]_[columnid]
            if (id.startsWith("mm") && id.indexOf("_") !== -1) {
                retval = Number(id.substring(2, id.indexOf("_")));
            }
        }
        return retval;
    };

    /**
     * Pad given number with n zeros.
     *
     * @param {number} number - the number
     * @param {number} digits - pad to how many digits
     * @returns {string} - formatted value
     */
    function padDigits(number, digits) {
        var retval = String(number);
        while (retval.length < digits) {
            retval = "0" + retval;
        }
        return retval;

        //return new Array(Math.max(digits - String(number).length + 1, 0)).join("0") + number;
    }

    /**
     * Format date to given format.
     *
     * @param {Date} date - date to be formatted
     * @param {string} dateformat - date format
     * @returns {string} formatted date
     */
    function formatDate(date, dateformat) {
        var retval,
            hour;

        retval = dateformat;
        retval = retval.replace("yyyy", String(date.getFullYear()));
        retval = retval.replace("yy", (String(date.getFullYear())).substring(2, 4));
        retval = retval.replace("MM", padDigits(date.getMonth() + 1, 2));
        retval = retval.replace("M", String(date.getMonth() + 1));
        retval = retval.replace("dd", padDigits(date.getDate(), 2));
        retval = retval.replace("d", String(date.getDate()));
        retval = retval.replace("HH", String(date.getHours()));
        retval = retval.replace("H", String(date.getHours()));
        if (retval.indexOf("h") !== -1) {
            hour = Number(date.getHours());
            if (hour > 12) {
                hour -= 12;
                retval = retval.replace("a", "PM");
            } else {
                retval = retval.replace("a", "AM");
            }
            retval = retval.replace("h", String(hour));
        }
        retval = retval.replace("mm", String(padDigits(date.getMinutes(), 2)));

        return retval;
    }

    function parseDate(timestamp, format) {
        var dateArr,
            dateStr,
            timeStr,
            separator,
            arrFormat,
            arrDate,
            year,
            month,
            day,
            i,
            hour,
            minute,
            arrTime,
            timeFormat,
            tempArr;

        dateStr = timestamp;
        timeStr = '';
        if (timestamp.indexOf(' ') !== -1) {
            dateArr = timestamp.split(" ");
            dateStr = dateArr[0];
            timeStr = dateArr[1];
            if (dateArr.length > 2) {
                timeStr += (" " + dateArr[2]);
            }
        }

        if (format.indexOf(" ") !== -1) {
            tempArr = format.split(" ");
            timeFormat = tempArr[1];
            format = tempArr[0];
        }

        separator = "";
        if (format.indexOf('. ') !== -1) {
            separator = ". ";
        } else if (format.indexOf(".") !== -1) {
            separator = ".";
        } else if (format.indexOf("/") !== -1) {
            separator = "/";
        } else if (format.indexOf("-") !== -1) {
            separator = "-";
        }
        arrFormat = format.split(separator);
        arrDate = dateStr.split(separator);
        year = 0;
        month = 0;
        day = 0;

        for (i = 0; i < arrFormat.length; i++) {
            if (arrFormat[i] === "d" || arrFormat[i] === "dd") {
                day = Number(arrDate[i]);
            } else if (arrFormat[i] === "M" || arrFormat[i] === "MM") {
                month = Number(arrDate[i]);
            } else if (arrFormat[i] === "yyyy") {
                year = Number(arrDate[i]);
            } else if (arrFormat[i] === "yy") {
                year = 2000 + Number(arrDate[i]);
            }
        }
        hour = 0;
        minute = 0;

        if (timeStr !== "" && timeStr !== "12:00 AM") {
            arrTime = timeStr.split(":");
            hour = Number(arrTime[0]);
            if (arrTime[1].endsWith("AM")) {
                arrTime[1] = arrTime[1].substring(0, arrTime[1].length - 3);
            }
            if (arrTime[1].endsWith("PM")) {
                arrTime[1] = arrTime[1].substring(0, arrTime[1].length - 3);
                hour += 12;
            }
            minute = Number(arrTime[1]);
        }
        return new Date(year, month - 1, day, hour, minute);
    }

    function increaseValue(originalValue, increaseBy) {
        var retval,
            numpart,
            numpartFinished,
            decimalSeparatorDetected,
            numpartLength,
            isDecimal,
            numDecimals,
            i,
            c;

        retval = "";
        numpart = "";
        numpartFinished = false;
        decimalSeparatorDetected = false;
        numpartLength = 0;
        isDecimal = false;
        numDecimals = 0;

        if (increaseBy.indexOf(".") !== -1) {
            isDecimal = true;
        }

        //parse numeric part
        for (i = originalValue.length - 1; i >= 0; i--) {
            c = originalValue.charAt(i);
            if ((isNumber(c) || (c === "." && !decimalSeparatorDetected && isDecimal && numpartLength > 0)) && !numpartFinished) {
                numpart = c + numpart;
                numpartLength += 1;
                if (c === ".") {
                    decimalSeparatorDetected = true;
                }
                if (!decimalSeparatorDetected) {
                    numDecimals += 1;
                }
            } else {
                if (numpartLength > 0) {
                    if (isDecimal) {
                        numpart = (parseFloat(numpart) + parseFloat(increaseBy)).toFixed(numDecimals);
                        retval = numpart + retval;
                    } else {
                        numpart = (parseInt(numpart, 10) + parseInt(increaseBy, 10));
                        retval = padDigits(Number(numpart), numpartLength) + retval;
                    }
                    numpartFinished = true;
                    numpartLength = 0;
                }
                retval = c + retval;
            }
        }
        if (numpartLength > 0) {
            if (isDecimal) {
                numpart = (parseFloat(numpart) + parseFloat(increaseBy)).toFixed(numDecimals);
                retval = numpart + retval;  //  "" + numpart + retval
            } else {
                numpart = (parseInt(numpart, 10) + parseInt(increaseBy, 10));
                retval = padDigits(Number(numpart), numpartLength) + retval;
            }
        }

        return retval;
    }

    function parseTimeComponent(increaseBy) {
        var numpart,
            isTimeComponent,
            isHour,
            i,
            c;

        numpart = "";
        isTimeComponent = false;
        isHour = false;

        for (i = increaseBy.length - 1; i >= 0; i--) {
            c = increaseBy.charAt(i);
            if (isNumber(c) && isTimeComponent) {
                numpart = c + numpart; //"" + c + numpart
            } else if (c === 'm') {
                isTimeComponent = true;
            } else if (c === 'h') {
                isTimeComponent = true;
                isHour = true;
            } else if (c !== ' ') {
                isTimeComponent = false;
            }
        }
        if (isHour && numpart !== "") {
            numpart = parseInt(numpart, 10) * 60;
        }

        return numpart;
    }

    function parseDateComponent(increaseBy) {
        var numpart,
            isDateComponent,
            i,
            c;

        numpart = "";
        isDateComponent = true;

        for (i = increaseBy.length - 1; i >= 0; i--) {
            c = increaseBy.charAt(i);
            if (isNumber(c) && isDateComponent) {
                numpart = c + numpart;
            } else if (c === 'd') {
                isDateComponent = true;
            } else if (c !== ' ') {
                isDateComponent = false;
            }
        }
        return numpart;
    }

    function increaseDateValue(originalValue, increaseBy) {
        var daysToAdd,
            minutesToAdd,
            dateformat,
            originalDate,
            dateMillis;

        daysToAdd = parseDateComponent(increaseBy);
        minutesToAdd = parseTimeComponent(increaseBy);

        dateformat = dynamicmaint.getFormConfig("dateformat");
        if (originalValue.indexOf(" ") !== -1) {
            dateformat = dynamicmaint.getFormConfig("datetimeformat");
        }

        if (originalValue === "" || dateformat === undefined) {
            return originalValue;
        }


        originalDate = parseDate(originalValue, dateformat);

        dateMillis = originalDate.getTime();
        if (daysToAdd !== "") {
            dateMillis += (daysToAdd * 24 * 60 * 60 * 1000);
        }
        if (minutesToAdd !== "") {
            dateMillis += (minutesToAdd * 60 * 1000);
        }

        return formatDate(new Date(dateMillis), dateformat);
    }

    //noinspection JSUnusedGlobalSymbols
    /**
     * Increase value by given entry.
     *
     * @param {object} elementidIn - source element
     */
    this.increaseDown = function (elementidIn) {
        var title,
            prompt,
            defaultvalue,
            dialogObject;

        title = sapphire.translate("Increase by");
        prompt = sapphire.translate("Increase by");
        defaultvalue = "1";
        dialogObject = sapphire.ui.dialog.prompt(title, prompt, defaultvalue, "dmgridhandler.increaseDownCallback");
        dialogObject.elementid = elementidIn;
    };

    this.increaseDownCallback = function (dialogObject, increaseBy) {
        var elementid,
            elementFunc,
            handler,
            col,
            row,
            start,
            end,
            startelement,
            isDate,
            value,
            element;

        elementid = dialogObject.elementid;
        handler = dynamicmaint.getGridHandler(elementid);
        if (handler === undefined) {
            elementFunc = window[dynamicmaint.getFormConfig(elementid).jsfunc];
            handler = elementFunc.getGridHandler();
        }

        start = Number(handler.selectstartcol);
        end = Number(handler.selectendcol);
        if (start > end) {
            start = handler.selectendcol;
            end = handler.selectstartcol;
        }

        for (col = start; col >= 0 && col <= end; col += 1) {
            startelement = handler.cells[handler.selectstartrow][col];
            isDate = (startelement.id.endsWith("dt") || startelement.id.endsWith("date"));

            if (increaseBy === null || increaseBy === "") {
                return;
            }
            if (!isDate && !isNumber(increaseBy)) {
                sapphire.alert(sapphire.translate("Invalid number"));
                return;
            }
            if (startelement !== undefined) {
                value = startelement.value;
                for (row = handler.selectstartrow + 1; row <= handler.selectendrow; row += 1) {
                    element = handler.cells[row][col];
                    if (element !== undefined && handler.fillCheck(element, startelement, 'down')) {
                        if (isDate) {
                            value = increaseDateValue(value, increaseBy);
                        } else {
                            value = increaseValue(value, increaseBy);
                        }
                        handler.setValue(element, value);
                        if (element.type === 'checkbox') {
                            element.checked = startelement.checked;
                            sapphire.events.fireEvent(element, 'change');
                        }
                    }
                }
            }
        }
    };
}

var dmgridhandler = new DMGridHandler();
