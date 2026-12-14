/**
 * Copyright (c) 2013 Software Point Oy. All rights reserved.
 *
 * This software is the proprietary information of Software Point Oy.
 * Use is subject to licence terms.
 */

/**
 * JavaScript file for SPC sample templates.
 *
 * $Author: amaire $
 * $Revision: 1.2 $
 * $Date: 2022/03/02 07:27:38 $
 *
 * User: het
 * Date: 18.9.2013
 */

/*global sapphire, getSelectedIds, top */

/**
 * @namespace Holds all SPC functionality
 */
var SPC = SPC || {};

/**
 * Add new control card for sample template. Lets user select a control card from a lookup and adds the selected control
 * card(s) to SPC_SDIControlCard.
 */
SPC.addSDIControlCard = function () {

    "use strict";

    sapphire.ui.dialog.confirm("Add Control Card", "This operation will save the maintenance page. Do you want to continue?", "SPC.addSDIControlCardConfirmCb", true, {OK: true, Cancel: false});
};

/**
 * Private callback function for add SDI control card confirm. Continue by showing a lookup if user confirmed the page
 * save.
 *
 * @param  {object} dialog - Dialog object (confirm)
 * @param {boolean} confirm - true if user permitted page save after operation is done, otherwise false
 */
SPC.addSDIControlCardConfirmCb = function (dialog, confirm) {

    "use strict";

    var lookupURL;

    if (confirm === true) {

        lookupURL = "rc?command=page&page=SPC_ControlCardLookup&lookupcallback=SPC.addSDIControlCardLookupCb";

        sapphire.lookup.open(lookupURL, "ControlCardLookup");
    }
};

/**
 * Private callback function for add SDI control card lookup. Adds the selected control cards to sample template by
 * using AJAX.
 *
 * @param {string} controlCardIds - selection result
 */
SPC.addSDIControlCardLookupCb = function (controlCardIds) {

    "use strict";

    var sampleTemplateId;

    controlCardIds = decodeURIComponent(controlCardIds);
    sampleTemplateId = getSelectedIds();

    sapphire.ajax.callClass("com.softwarepoint.spc.ajax.AddSampleTemplateControlCard", "SPC.addSDIControlCardAddCb", {sampletemplateid: sampleTemplateId, controlcardid: controlCardIds}, true, false);
};

/**
 * Private callback function for AddSampleTemplateControlCard ajax. Save the maint page for reloading the detail element
 * containing the newly added control card(s).
 */
SPC.addSDIControlCardAddCb = function () {

    "use strict";

    // Save and reload the page
    top.sapphire.page.maint.save();
};