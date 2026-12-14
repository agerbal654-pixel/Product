package com.labvantage.pso.my_project.actions;

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.xml.PropertyList;

public class SDCStatusUpdated extends BaseAction {
    @Override
    public void processAction(PropertyList actionProps) throws SapphireException {
        logger.info("Updating Status to " + actionProps.getProperty("status"));



    }
}
