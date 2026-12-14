package com.labvantage.pso.my_project.dao;


/*
 * Copyright (c) 2024 LabVantage.  All rights reserved.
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
 * Description: This class is responsible for handling common Database query execution.
 *
 * $$Author:  $
 * $$Date:  $
 * $$Id:  $
 * $$Rev: $
 * $$URL:  $
 */

import sapphire.SapphireException;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.SafeSQL;

import java.util.*;

public class SDMSDao {

    /**
     * This method will get instrument id given the datacapture id

     * @param dataCaptureId        dataCapture Id
     * @return instrumentid
     */
    public static String getInstrumentId(String dataCaptureId, QueryProcessor queryProcessor) {
        SafeSQL safeSQL = new SafeSQL();
        String sqlGetInstrumnetId = "select instrumentid from datacapture where datacaptureid = " + safeSQL.addVar(dataCaptureId);
        DataSet dsGetInstrumnetId =  queryProcessor.getPreparedSqlDataSet(sqlGetInstrumnetId, safeSQL.getValues());
        if(dsGetInstrumnetId!= null && dsGetInstrumnetId.getRowCount() > 0) {
            return dsGetInstrumnetId.getValue(0, "instrumentid");
        }
        return "";
    }

    /**
     *  This method will return all the instrument fields under the instrument .
     * @param instrumentId  instrument Id
     * @return	map containing the instrument fields.
     */
    public static DataSet getInstrumentFields(String instrumentId, QueryProcessor queryProcessor){
        Map<String, String> instrumentFields = new HashMap<String, String>();
        SafeSQL safeSQL = new SafeSQL();
        String sqGetInstrumnetFields = "select instrumenttypefield.instrumentfieldid field from instrument " +
                "join instrumenttypefield on instrumenttypefield.instrumenttypeid = instrument.instrumenttype " +
                "where instrument.instrumentid = " +  safeSQL.addVar(instrumentId);
        DataSet dsGetInstrumnetFields =  queryProcessor.getPreparedSqlDataSet(sqGetInstrumnetFields, safeSQL.getValues());
        return dsGetInstrumnetFields;
    }

    /**
     *  This method will return index of the field .
     * @param headerTitles  header titles
     * @return	map containing the instrument fields.
     */

    public static int findIndexOfField(String[] headerTitles, String fieldStr) {
        int index = 0;
        int indexFound = 0;
        while (index < headerTitles.length) {
            if (headerTitles[index].trim().equals(fieldStr)) {
                indexFound = index;
                break;
            } else {
                index++;
            }
        }
        return indexFound;
    }

    /**
     * This method will execute database query to get the Data Item details for sample ids provided as input
     *
     * @param sampleId
     * @param instrumentid
     * @param queryProcessor
     * @return
     */
    public static DataSet getRequiredValuesfromDatabase(String sampleId, String instrumentid, QueryProcessor queryProcessor) throws SapphireException {
        String queryToGetParamDetails =
                "select distinct CAST(di.dataset AS varchar) AS dataset,sd.s_qcbatchid ,sd.keyid1,sd.keyid2,sd.keyid3,sd.sdcid,di.instrumentfieldid, di.paramlistid, di.paramlistversionid, di.variantid, di.paramid, di.paramtype, " +
                        "CAST(di.replicateid AS varchar) AS replicateid,di.datacaptureid,di.instrumentid,di.enteredtext AS enteredtext from  sdidataitem di  join sdidata sd on sd.sdcid = di.sdcid and sd.keyid1 = di.keyid1  " +
                        "and sd.keyid2 = di.keyid2 and  sd.keyid3 = di.keyid3 and sd.paramlistid = di.paramlistid " +
                        "and sd.paramlistversionid = di.paramlistversionid and sd.variantid = di.variantid " +
                        " left join sdiworkitem wi on wi.workitemid = sd.sourceworkitemid " +
                        "and wi.workiteminstance = sd.sourceworkiteminstance and wi.keyid1 = sd.keyid1 " +
                        "and wi.keyid2 = sd.keyid2  and wi.keyid3 = sd.keyid3 and wi.sdcid = sd.sdcid " +
                        "join paramlist pl on sd.paramlistid = pl.paramlistid and sd.paramlistversionid = pl.paramlistversionid " +
                        "and sd.variantid = pl.variantid join instrument i on i.instrumenttype = pl.s_instrumenttype " +
                        "and (i.instrumentmodelid = pl.s_instrumentmodel or  pl.s_instrumentmodel is null) " +
                        "where di.sdcid = 'Sample' " +
                        "and di.keyid1 in ('" + sampleId.replaceAll(BaseAction.DEFAULT_SEPARATOR, "','") + "') " +
                        "and i.instrumentid= '" + instrumentid + "' and di.instrumentfieldid is not null " +
                        "and sd.s_datasetstatus not in('Cancelled') ";

        DataSet dbDataSet = queryProcessor.getSqlDataSet(queryToGetParamDetails);

        if (null != dbDataSet && dbDataSet.getRowCount() != 0) {
            return dbDataSet;
        } else {
            throw new SapphireException("\n\t either sampleid " + sampleId + " or instrumentid " + instrumentid + " provided in the file, are not present in the application...");
        }
    }

}
