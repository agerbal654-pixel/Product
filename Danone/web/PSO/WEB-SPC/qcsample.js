/**
 * Copyright (c) 2014 Software Point Oy. All rights reserved.
 *
 * This software is the proprietary information of Software Point Oy.
 * Use is subject to licence terms.
 */

/**
 * JavaScript file for SPC samples.
 *
 * $Author: amaire $
 * $Revision: 1.2 $
 * $Date: 2022/03/02 07:27:38 $
 *
 * User: het
 * Date: 23.9.2014
 */

/*global sapphire */

//noinspection JSLint
/**
 * @namespace Holds all SPC functionality
 */
var SPC = SPC || {};

SPC.testSelectedCb = function (testId) {

    "use strict";

    var testSelection;

    testSelection = document.getElementById("dynamicdatasetgrid999_workitemid");

    if (testSelection !== null && testSelection !== undefined) {
        testSelection.value = testId;
        sapphire.events.fireEvent(testSelection, "onchange");
    }
};