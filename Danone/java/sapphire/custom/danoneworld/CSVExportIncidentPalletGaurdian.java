package sapphire.custom.danoneworld;
/*
* Copyright (c) 2010 LabVantage. All rights reserved.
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
* Description:
*
* @author puja.agarwal
* @version Author: puja.agarwal $
Date: 5/9/2024 $
Source: /extra/CVS/profserv/DanoneWorld/java/sapphire/custom/danoneworld/CSVExportIncidentPalletGaurdian $
Revision: $
Id: CSVExportIncidentPalletGaurdian $
*/

import sapphire.SapphireException;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SafeSQL;
import sapphire.xml.PropertyList;

import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class CSVExportIncidentPalletGaurdian extends BaseAction {

    private PrintStream psFile = null;
    private QueryProcessor query;

    private StringBuffer sbFileData = new StringBuffer();

    private DataSet dsPalletInfo;

    public void processAction(PropertyList props) throws SapphireException {

        Logger.logInfo("CSVExportIncidentPalletGaurdian", "----------------- ACTION CSVExportIncidentPalletGaurdian START ----------------");
        try {
            query = this.getQueryProcessor();

            String sSeparator = ";";

            //Get Input Properties
            String incidentId = props.getProperty("keyid1", "");
            String incidentReasonCode = props.getProperty("u_reasoncode");
            String operation = props.getProperty("operation");
            String palletid = props.getProperty("palletid");
            String sVariableid = props.getProperty("variableid", "SSCCInterfaceOut");
            String sFlow = props.getProperty("flow", "Usage decision");
            
            Logger.logInfo("Printing Props: "+props.toJSONString());

            String sFilePath = getDirectory(sVariableid);
            Logger.logInfo("File Path: "+sFilePath);

            if (operation.equalsIgnoreCase("Block")) {
                Logger.logInfo("Calling csvBlock.....");
                csvBlock(incidentId, sSeparator, incidentReasonCode);  // CSV for Block Pallets Operation on the Incident Edit Page
            } else if (operation.equalsIgnoreCase("UnBlock")) {
                Logger.logInfo("Calling csvUnBlock.....");
                csvUnBlock(incidentId, sSeparator, incidentReasonCode, palletid);
            }

            if (sFlow.equals("Usage decision")) {
                String sFileData = sbFileData.toString().replaceAll("@#FLOW#@", sFlow);
                Date dt = new Date();
                SimpleDateFormat fmt = new SimpleDateFormat("yyyyMMddHHmmss");
                StringBuffer sbFileName = new StringBuffer("BAMBOO_STATUS_SSCC_").append(dsPalletInfo.getValue(0, "plantcode", "")).append("_").append(fmt.format(dt)).append(".csv");
                Logger.logInfo("ExportPalletGuardian", new StringBuffer("******CUSTOM INFO : sbFileName ").append(sbFileName).toString());
                String sFilePathComplet = new StringBuffer(sFilePath.toString()).append(File.separator).append(sbFileName).toString();
                psFile = new PrintStream(new FileOutputStream(sFilePathComplet));

                psFile.print(sFileData);

                psFile.close();
            }
            Logger.logInfo("CSVExportIncidentPalletGaurdian", "----------------- ACTION CSVExportIncidentPalletGaurdian END ----------------");
        } catch (java.io.FileNotFoundException fnfe) {
            Logger.logError("ExportPalletGuardian", "Export directory is not found.");
            throw new SapphireException("ExportPalletGuardian", "Export directory is not found.");
        } catch (SapphireException sapph_e) {
            Logger.logError("ExportPalletGuardian", sapph_e.getMessage());
            throw new SapphireException("ExportPalletGuardian", sapph_e.getMessage());
        } catch (Exception e) {
            Logger.logError("ExportPalletGuardian", e.getMessage());
            throw new SapphireException("ExportPalletGuardian", e.getMessage());
        } finally {
            if (psFile != null) {
                try {
                    psFile.close();
                } catch (Exception ioefinally) {
                    Logger.logError("ExportPalletGuardian", (new StringBuilder("IOException - ").append(ioefinally.getMessage())).toString());
                    throw new SapphireException("ExportPalletGuardian", (new StringBuffer("IOException - ").append(ioefinally.getMessage())).toString());
                }
            }
        }
    }

    //CSV generation for pallets blocked
    private void csvBlock(String incidentId, String sSeparator, String incidentReasonCode) throws SapphireException {
        SafeSQL sf = new SafeSQL();
        String palletIDsQuery = "select u_palletid from incidentu_pallet where incidentid= " + sf.addVar(incidentId);
        DataSet palletIDsDS = this.getQueryProcessor().getPreparedSqlDataSet(palletIDsQuery, sf.getValues());
        Logger.logInfo("palletIDsDS: "+palletIDsDS.toString());

        if (palletIDsDS.isEmpty() || palletIDsDS.getRowCount() == 0) {
            Logger.logError("ExportPalletGuardian", "No pallets found!");
            throw new SapphireException("ExportPalletGuardian", "No pallets found!");
        }
        else {
            String palletsIDs = palletIDsDS.getColumnValues("u_palletid", ";");
            sf.reset();

//            if (palletIDsDS.getRowCount() > 0) {
//                for (int i = 0; i < palletIDsDS.getRowCount(); i++) {
//                    String palletID = palletIDsDS.getValue(i, "u_palletid");
//                    palletsIDs = palletsIDs + "','" + palletID;
//                }
//            }
//            palletsIDs = palletsIDs.substring(3);

            StringBuffer sbSQL = new StringBuffer("SELECT u_pallet.u_palletid, u_pallet.ssccnumber, u_erpcode.u_erpnumber ,s_batch.securitydepartment,\n" +
                    "u_pallet.gradevalue, u_pallet.decisionremarks, u_pallet.workcenter, u_pallet.bagnumber\n" +
                    "FROM u_pallet JOIN s_batch ON u_pallet.batchid=s_batch.s_batchid\n" +
                    "JOIN u_erpcode ON u_erpcode.u_sdcid='Product' and u_erpcode.u_keyid1=s_batch.productid \n" +
                    "AND u_erpcode.u_status='Active' and u_erpcode.u_departmentid=s_batch.securitydepartment\n" +
                    "WHERE u_pallet.u_palletid in (" + sf.addIn(palletsIDs, ";") + ")\n" +
                    "order by  u_pallet.u_palletid");

            DataSet dsAllPalletInfo = query.getPreparedSqlDataSet(sbSQL.toString(), sf.getValues());
            Logger.logInfo("dsAllPalletInfo: "+dsAllPalletInfo.toString());

            if (dsAllPalletInfo.isEmpty() || dsAllPalletInfo.getRowCount() == 0) {
                Logger.logError("ExportPalletGuardian", "No data found to write to the CSV file!");
                throw new SapphireException("ExportPalletGuardian", "No data found to write to the CSV file!");
            }

            Logger.logInfo("ExportPalletGuardian", "******CUSTOM INFO : dsAllPalletInfo");
            dsAllPalletInfo.showData();
            dsAllPalletInfo.addColumn("plantcode", DataSet.STRING);
            for (int i = 0; i < dsAllPalletInfo.getRowCount(); i++) {
                dsAllPalletInfo.setString(i, "plantcode", dsAllPalletInfo.getValue(i, "securitydepartment", "").substring(dsAllPalletInfo.getValue(i, "securitydepartment", "").lastIndexOf("-") + 1, dsAllPalletInfo.getValue(i, "securitydepartment", "").length()));
            }
            dsAllPalletInfo.sort("plantcode,u_palletid");
            ArrayList alPalletByPlantCode = dsAllPalletInfo.getGroupedDataSets("plantcode");
            for (int j = 0; j < alPalletByPlantCode.size(); j++) {
                dsPalletInfo = (DataSet) alPalletByPlantCode.get(j);


                //for BlockPallet operation
                for (int i = 0; i < dsPalletInfo.getRowCount(); i++) {
                    sbFileData.append("BAMBOO").append(sSeparator)
                            .append("@#FLOW#@").append(sSeparator)
                            .append(dsPalletInfo.getValue(i, "ssccnumber", "")).append(sSeparator)
                            .append(dsPalletInfo.getValue(i, "u_erpnumber", "")).append(sSeparator)
                            .append(dsPalletInfo.getValue(i, "plantcode", "")).append(sSeparator)
                            .append("4").append(sSeparator)
                            .append(incidentReasonCode).append(sSeparator)
                            .append(dsPalletInfo.getValue(i, "gradevalue", "")).append(sSeparator)
                            .append(dsPalletInfo.getValue(i, "decisionremarks", "")).append(sSeparator)
                            .append(dsPalletInfo.getValue(i, "bagnumber", "")).append(sSeparator)
                            .append(dsPalletInfo.getValue(i, "workcenter", "")).append("\r\n");
                }
            }
        }

    }

    //CSV generation for pallets unblocked
    private void csvUnBlock(String incidentId, String sSeparator, String incidentReasonCode, String palletid) throws SapphireException {

          SafeSQL safeSql = new SafeSQL();
//        String[] Palletids = palletid.split(";", -1);
//        String palletsIDs = "";
//
//        if (Palletids.length > 0) {
//            for (int i = 0; i < Palletids.length; i++) {
//                String palletID = Palletids[i];
//                palletsIDs = palletsIDs + "','" + palletID;
//            }
//        }
//        palletsIDs = palletsIDs.substring(3);

        StringBuffer sbSQL = new StringBuffer("SELECT u_pallet.u_palletid, u_pallet.ssccnumber, u_erpcode.u_erpnumber ,s_batch.securitydepartment,\n" +
                "u_pallet.gradevalue, u_pallet.decisionremarks, u_pallet.workcenter, u_pallet.bagnumber\n" +
                "FROM u_pallet JOIN s_batch ON u_pallet.batchid=s_batch.s_batchid\n" +
                "JOIN u_erpcode ON u_erpcode.u_sdcid='Product' and u_erpcode.u_keyid1=s_batch.productid \n" +
                "AND u_erpcode.u_status='Active' and u_erpcode.u_departmentid=s_batch.securitydepartment\n" +
                "WHERE u_pallet.u_palletid in (" + safeSql.addIn(palletid, ";") + ")\n" +
                "order by  u_pallet.u_palletid");

        DataSet dsAllPalletInfo = query.getPreparedSqlDataSet(sbSQL.toString(), safeSql.getValues());
        Logger.logInfo("dsAllPalletInfo: "+dsAllPalletInfo.toString());

        if (dsAllPalletInfo.isEmpty() || dsAllPalletInfo.getRowCount() == 0) {
            Logger.logError("ExportPalletGuardian", "No data found to write to the CSV file!");
            throw new SapphireException("ExportPalletGuardian", "No data found to write to the CSV file!");
        }

        Logger.logInfo("ExportPalletGuardian", "******CUSTOM INFO : dsAllPalletInfo");

        dsAllPalletInfo.showData();

        dsAllPalletInfo.addColumn("plantcode", DataSet.STRING);
        for (int i = 0; i < dsAllPalletInfo.getRowCount(); i++) {
            dsAllPalletInfo.setString(i, "plantcode", dsAllPalletInfo.getValue(i, "securitydepartment", "").substring(dsAllPalletInfo.getValue(i, "securitydepartment", "").lastIndexOf("-") + 1, dsAllPalletInfo.getValue(i, "securitydepartment", "").length()));
        }
        dsAllPalletInfo.sort("plantcode,u_palletid");
        ArrayList alPalletByPlantCode = dsAllPalletInfo.getGroupedDataSets("plantcode");
        for (int j = 0; j < alPalletByPlantCode.size(); j++) {
            dsPalletInfo = (DataSet) alPalletByPlantCode.get(j);

            //for BlockPallet operation
            for (int i = 0; i < dsPalletInfo.getRowCount(); i++) {
                sbFileData.append("BAMBOO").append(sSeparator)
                        .append("@#FLOW#@").append(sSeparator)
                        .append(dsPalletInfo.getValue(i, "ssccnumber", "")).append(sSeparator)
                        .append(dsPalletInfo.getValue(i, "u_erpnumber", "")).append(sSeparator)
                        .append(dsPalletInfo.getValue(i, "plantcode", "")).append(sSeparator)
                        .append("5").append(sSeparator)
                        .append(incidentReasonCode).append(sSeparator)
                        .append(dsPalletInfo.getValue(i, "gradevalue", "")).append(sSeparator)
                        .append(dsPalletInfo.getValue(i, "decisionremarks", "")).append(sSeparator)
                        .append(dsPalletInfo.getValue(i, "bagnumber", "")).append(sSeparator)
                        .append(dsPalletInfo.getValue(i, "workcenter", "")).append("\r\n");
            }
        }
    }

    // method to get the directory toh write csv
    private String getDirectory(String sFileRef) throws SapphireException {
        Logger.logInfo("ExportPalletGuardian", "----------------- ACTION ExportPalletGuardian method getDirectory START ----------------");

        String sFilePath = "";
        StringBuffer sbSQL = new StringBuffer("SELECT value FROM u_variables ")
                .append("WHERE u_variablesid='").append(sFileRef).append("'");
        DataSet dsVarFile = query.getSqlDataSet(sbSQL.toString());
        Logger.logInfo("ExportPalletGuardian", "******CUSTOM INFO : dsVarFile");
        dsVarFile.showData();

        if (dsVarFile.getRowCount() > 0) {
            if (dsVarFile.getValue(0, "value", "").equals("")) {
                Logger.logError("ExportPalletGuardian", new StringBuffer("Variable \"").append(sFileRef).append("\" is empty.").toString());
                throw new SapphireException(new StringBuffer("Variable \"").append(sFileRef).append("\" is empty.").toString());
            }

            sFilePath = dsVarFile.getValue(0, "value", "");

            File fDirectory = new File(sFilePath);
            if (!fDirectory.isDirectory()) {
                Logger.logError("ExportPalletGuardian", new StringBuffer(sFilePath).append(" is not a directory!").toString());
                throw new SapphireException("ExportPalletGuardian", new StringBuffer(sFilePath).append(" is not a directory!").toString());
            }
        } else {
            Logger.logError("ExportPalletGuardian", (new StringBuffer("Variable \"").append(sFileRef).append("\" doesn't exist.")).toString());
            throw new SapphireException((new StringBuffer("Variable \"").append(sFileRef).append("\" doesn't exist.")).toString());

        }
        Logger.logInfo("ExportPalletGuardian", "----------------- ACTION ExportPalletGuardian method getDirectory END ----------------");
        return sFilePath;
    }

}