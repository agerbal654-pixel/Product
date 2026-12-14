/**
 * Copyright (c) 2019 Software Point Oy. All rights reserved.
 *
 * This software is the proprietary information of Software Point Oy.
 * Use is subject to licence terms.
 */

/**
 * JavaScript file for use in page SPC_CCParamItemSetup
 *
 * $Author: amaire $
 * $Revision: 1.1 $
 * $Date: 2022/03/02 07:27:38 $
 *
 * User: mbl
 * Date: 24.9.2019
 */
var SPC = SPC || {};

SPC.CCParamItemSetup = function () {
    /**
     * Helper function for renaming dataset fields before running save.
     * If sdcid, keyid1, keyid2, keyid3 are present when saving, the OOB actions for modifying details behave badly
     */
    this.renameKeyFieldsInTrainingDataBeforeSave = function () {
        var trainingdata = dynamicmaint.getFormData('trainingdata');
        for (var i = 0; i < trainingdata.length; i++) {
            trainingdata[i].__sdcid = trainingdata[i].sdcid;
            trainingdata[i].__keyid1 = trainingdata[i].keyid1;
            trainingdata[i].__keyid2 = trainingdata[i].keyid2;
            trainingdata[i].__keyid3 = trainingdata[i].keyid3;
            delete trainingdata[i].sdcid;
            delete trainingdata[i].keyid1;
            delete trainingdata[i].keyid2;
            delete trainingdata[i].keyid3;
        }
        return true;
    }
};
var spcCCParamItemSetup = new SPC.CCParamItemSetup();