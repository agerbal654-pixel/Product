package com.labvantage.pso.my_project.actions;

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.xml.PropertyList;

public class ActionPlan extends BaseAction {
    @Override
    public void processAction(PropertyList properties) throws SapphireException {
        System.out.println("Action Plan - Started");

    }
}
