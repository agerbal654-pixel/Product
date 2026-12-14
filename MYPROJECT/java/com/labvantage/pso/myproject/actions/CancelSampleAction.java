package com.labvantage.pso.myproject.actions;

import com.labvantage.sapphire.actions.sdi.EditSDI;
import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SafeSQL;
import sapphire.xml.PropertyList;

public class CancelSampleAction extends BaseAction {
    public void processAction( PropertyList properties) throws SapphireException {
        Logger.logInfo("Beginning of Action Class");
        PropertyList cancelSamplePL = new PropertyList();
        String status = properties.getProperty("samplestatus"); // Cancelled
        cancelSamplePL.setProperty(EditSDI.PROPERTY_SDCID, properties.getProperty("sdcid"));
        cancelSamplePL.setProperty(EditSDI.PROPERTY_KEYID1, properties.getProperty("keyid1"));
        cancelSamplePL.setProperty("samplestatus", status); //Cancelled

        Logger.logInfo("End of Action Class");
        try {
            getActionProcessor().processAction(EditSDI.ID, EditSDI.VERSIONID, cancelSamplePL);
        }
        catch ( ActionException ae) {
            Logger.logInfo("Exception caught while author a book from : " + getClass().getSimpleName());
        }

    }
}
