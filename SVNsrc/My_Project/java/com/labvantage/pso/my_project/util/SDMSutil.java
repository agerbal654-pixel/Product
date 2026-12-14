/*
 * Copyright (c) ${YEAR} LabVantage.  All rights reserved.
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
 * $$Author: suman.das $
 * $$Date: 2025-09-10 13:53:05 +0530 (Wed, 10 Sep 2025) $
 * $$Id: SDMSutil.java 14337 2025-09-10 08:23:05Z suman.das $
 * $$Rev: 14337 $
 * $$URL: https://172.25.4.110/svn/PSO/Internal/Widoa_12093/trunk/widoa_sdms/com/labvantage/pso/widoa/sdms/util/SDMSutil.java $
 */
package com.labvantage.pso.my_project.util;

import sapphire.SapphireException;
import sapphire.accessor.QueryProcessor;
import sapphire.util.*;
import sapphire.xml.PropertyList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

/**
 * Description: This is Util Class for all SDMS Drivers.
 */
public class SDMSutil {

    public static final String LABVANTAGE_SVN_ID = "$$Rev: 14337 $";
    /**
     * This method is used to perform dataentry based on the inputs present in the attachment handler.
     *
     * @param properties
     * @param connectionInfo
     * @return resultgrid
     */
    public static ResultDataGrid createResultGrid(DataSet combineddataset, PropertyList properties, ConnectionInfo connectionInfo) {

        Logger.logInfo("\n\tInside create Result Grid Method!!!!!");
        com.labvantage.sapphire.modules.sdms.util.ResultDataGrid resultGrid = new com.labvantage.sapphire.modules.sdms.util.ResultDataGrid(connectionInfo);
        ResultGridOptions resultGridOptions = new ResultGridOptions();
        resultGridOptions.setSdcId("Sample");
        resultGridOptions.setAutoAddSDI(properties.getProperty("autoaddsdi").equals("") ?
                ResultGridOptions.AutoAddSDI.NEVER : ResultGridOptions.AutoAddSDI.valueOf(properties.getProperty("autoaddsdi").toUpperCase()));
        resultGridOptions.setAutoAddWorkItem(properties.getProperty("autoaddsdiworkitem").equals("") ?
                ResultGridOptions.AutoAddWorkItem.NEVER : ResultGridOptions.AutoAddWorkItem.valueOf(properties.getProperty("autoaddsdiworkitem").toUpperCase()));
        resultGridOptions.setAutoAddDataset(properties.getProperty("autoadddataset").equals("") ?
                ResultGridOptions.AutoAddDataSet.NEVER : ResultGridOptions.AutoAddDataSet.valueOf(properties.getProperty("autoadddataset").toUpperCase()));
        resultGridOptions.setAutoAddReplicate(properties.getProperty("autoaddreplicate").equals("") ?
                ResultGridOptions.AutoAddReplicate.NEVER : ResultGridOptions.AutoAddReplicate.valueOf(properties.getProperty("autoaddreplicate").toUpperCase()));
        resultGridOptions.setAutoAddParameter(properties.getProperty("autoaddparameter").equals("") ?
                ResultGridOptions.AutoAddParameter.NEVER : ResultGridOptions.AutoAddParameter.valueOf(properties.getProperty("autoaddparameter").toUpperCase()));
        resultGridOptions.setReleaseHandlingRule(properties.getProperty("releasehandlingrule").equals("") ?
                ResultGridOptions.ReleaseHandlingRule.ERROR : ResultGridOptions.ReleaseHandlingRule.valueOf(properties.getProperty("releasehandlingrule").toUpperCase()));
        resultGridOptions.setAutoRelease("Y".equalsIgnoreCase(properties.getProperty("autorelease")));
        resultGridOptions.setDefaultDataSet(properties.getProperty("defaultdataset").equals("") ?
                ResultGridOptions.DefaultDataSet.FIRST_AVAILABLE : ResultGridOptions.DefaultDataSet.valueOfDefaultDataSet(properties.getProperty("defaultdataset")));
        resultGridOptions.setDefaultReplicateId(properties.getProperty("defaultreplicate").equals("") ?
                ResultGridOptions.DefaultReplicateId.FIRST_AVAILABLE : ResultGridOptions.DefaultReplicateId.valueOfDefaultReplicateId(properties.getProperty("defaultreplicate")));
        resultGridOptions.setApplyLock(false); // need to stop sending aplylock as false to allow data entry for multiple Tests at the same time.
        Logger.logDebug("ApplyLock has been set to false in ResultGridOptions.");
        resultGridOptions.setMissingDataErrorHandling(properties.getProperty("missingdataerrorhandling").equals("") ?
                ResultGridOptions.MissingDataErrorHandling.IGNORE : ResultGridOptions.MissingDataErrorHandling.valueOf(properties.getProperty("missingdataerrorhandling").toUpperCase()));
        PropertyList enterdataitemprops = new PropertyList();
        enterdataitemprops.setProperty("calculatemodifieddatasetsonly", properties.getProperty("calculatemodifieddatasetsonly"));
        HashMap<ResultDataGrid.CoreColumns, String> resultFields = new HashMap<com.labvantage.sapphire.modules.sdms.util.ResultDataGrid.CoreColumns, String>();
        HashMap<String, String> additionalFields = new HashMap<String, String>();
        for (int i = 0; i < combineddataset.getRowCount(); ++i) {
            resultFields.put(com.labvantage.sapphire.modules.sdms.util.ResultDataGrid.CoreColumns.SDCID, "Sample");
            resultFields.put(com.labvantage.sapphire.modules.sdms.util.ResultDataGrid.CoreColumns.KEYID1, combineddataset.getValue(i, "keyid1"));
            resultFields.put(com.labvantage.sapphire.modules.sdms.util.ResultDataGrid.CoreColumns.PARAMLISTID, combineddataset.getValue(i, "paramlistid"));
            resultFields.put(com.labvantage.sapphire.modules.sdms.util.ResultDataGrid.CoreColumns.PARAMLISTVERSIONID, combineddataset.getValue(i, "paramlistversionid"));
            resultFields.put(com.labvantage.sapphire.modules.sdms.util.ResultDataGrid.CoreColumns.VARIANTID, combineddataset.getValue(i, "variantid"));
            resultFields.put(com.labvantage.sapphire.modules.sdms.util.ResultDataGrid.CoreColumns.DATASET, combineddataset.getValue(i, "dataset"));
            resultFields.put(com.labvantage.sapphire.modules.sdms.util.ResultDataGrid.CoreColumns.REPLICATEID, combineddataset.getValue(i, "replicateid"));
            resultFields.put(com.labvantage.sapphire.modules.sdms.util.ResultDataGrid.CoreColumns.PARAMID, combineddataset.getValue(i, "paramid"));
            resultFields.put(com.labvantage.sapphire.modules.sdms.util.ResultDataGrid.CoreColumns.PARAMTYPE, combineddataset.getValue(i, "paramtype"));
            resultFields.put(com.labvantage.sapphire.modules.sdms.util.ResultDataGrid.CoreColumns.VALUE, combineddataset.getValue(i, "enteredtext"));
            resultGrid.addResult(resultFields, additionalFields);
            Logger.logInfo("\n\tEntering Data into Samples is done successfully!!!");
            resultFields.clear();
            additionalFields.clear();
        }
        resultGridOptions.setEnterDataItemProperties(enterdataitemprops);
        resultGrid.setOptions(resultGridOptions);
        Logger.logInfo("\n\tSuccessfully Executed create Result Grid Method!!!!!");
        Logger.logInfo(resultGrid.toString());
        return resultGrid;
    }

}