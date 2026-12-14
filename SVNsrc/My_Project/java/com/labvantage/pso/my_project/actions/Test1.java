package com.labvantage.pso.my_project.actions;/*
 * Copyright (c) 2025 LabVantage.  All rights reserved.
 * This software and documentation is the confidential and proprietary
 * information of LabVantage. ("Confidential Information").
 * You shall not disclose such Confidential Information and shall use
 * it only in accordance with the terms of the license agreement you
 * entered into with LabVantage.
 * If you are not authorized by LabVantage to utilize this
 * software and/or documentation, you must immediately discontinue any
 * further use or viewing of this software and documentation.
 * Violaters will be prosecuted to the fullest extent of the law by
 * LabVantage.
 *
 * Developed by LabVantage.
 * 265 Davidson Avenue
 * Somerset, NJ 08873
 *
 * $$Author: $
 * $$Date: $
 * $$Id: $
 * $$Rev: $
 * $$URL: $
 */

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.action.BaseAction;
import sapphire.xml.PropertyList;

public class Test1 extends BaseAction {
    public void processAction(PropertyList props)  throws SapphireException{

        logger.info("****Test Action Starts****");

        PropertyList pl1 = new PropertyList();

        pl1.setProperty("description", "bulletin of test1");
        pl1.setProperty("body", "bulletin of test1");
        pl1.setProperty("source", "admin");
        pl1.setProperty("user", "admin");

        try{
            getActionProcessor().processAction("SendBulletin", "1", pl1);
        }
        catch (ActionException e) {
            throw new SapphireException("Error Occurred, Reason : " + e.getMessage());
        }

    }
}