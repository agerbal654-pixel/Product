package com.labvantage.pso.my_project.actions;

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.action.EditSDI;
import sapphire.xml.PropertyList;

public class StatusUpdated extends BaseAction {
    public void processAction(PropertyList properties) throws SapphireException {
        logger.info("Updating status to InProgress");
        PropertyList propertyList = new PropertyList();
        propertyList.setProperty(EditSDI.PROPERTY_SDCID, propertyList.getProperty("sdcid"));
        propertyList.setProperty(EditSDI.PROPERTY_KEYID1, propertyList.getProperty("keyid1"));
        propertyList.setProperty("samplestatus", "InProgress");

        try{
            getActionProcessor().processAction(EditSDI.ID, EditSDI.VERSIONID, propertyList);
        }
        catch (SapphireException e){
           throw new SapphireException("Exception");
        }


    }

}
