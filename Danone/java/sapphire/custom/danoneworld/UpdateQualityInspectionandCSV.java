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
Date: 5/7/2024 $
Source: /extra/CVS/profserv/DanoneWorld/java/sapphire/custom/danoneworld/UpdateQualityInspectionandCSV $
Revision: $
Id: UpdateQualityInspectionandCSV $
*/

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.action.EditSDIDetail;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SafeSQL;
import sapphire.xml.PropertyList;

public class UpdateQualityInspectionandCSV extends BaseAction {

    public void processAction(PropertyList properties) throws SapphireException{
        logger.logInfo("************ ACTION UpdateQualityInspectionandCSV START **********************");

        //Getting input properties
        String incidentid = properties.getProperty("keyid1");
        String incidentReasonCode = properties.getProperty("u_reasoncode");
        String operation= properties.getProperty("operation");
        String palletid = properties.getProperty("palletid");
        SafeSQL sf = new SafeSQL();

        if(operation.equalsIgnoreCase("Block")){
            blockPallets(incidentid);  //Block Pallets Operation on the Incident Edit Page
        } else if (operation.equalsIgnoreCase("UnBlock")) {
//            String reasonCode = "select u_reasoncode from incident where incidentid= " + sf.addVar(incidentid);
//            DataSet reasonCodeDS = this.getQueryProcessor().getPreparedSqlDataSet(reasonCode, sf.getValues());
            //incidentReasonCode= reasonCodeDS.getValue(0,"u_reasoncode");
            unBlockPallets(incidentid, palletid);  //Unblock Pallets Operation on the Linked Pallet List Page
        }

        //Creating propertylist for CSVExportIncidentPalletGaurdian Action
        PropertyList csvExportPL = new PropertyList();
        csvExportPL.setProperty("keyid1", incidentid);
        csvExportPL.setProperty("u_reasoncode", incidentReasonCode);
        csvExportPL.setProperty("operation",operation);
        csvExportPL.setProperty("palletid",palletid);
        try{
            this.getActionProcessor().processAction("CSVExportIncidentPalletGaurdian", "1",csvExportPL);
        }catch (SapphireException e) {
            Logger.logError("ExportPalletGuardian", e.getMessage());
            throw new SapphireException("ExportPalletGuardian", e.getMessage());
        }

    }

    //Performing unblock operation
    private void unBlockPallets(String incidentid, String palletid) {
        String[] Palletids = palletid.split(";", -1);
        PropertyList incPl = new PropertyList();
        incPl.setProperty(EditSDIDetail.PROPERTY_SDCID, "LV_Incdt");
        incPl.setProperty(EditSDIDetail.PROPERTY_KEYID1, incidentid);
        incPl.setProperty(EditSDIDetail.PROPERTY_LINKID, "LV_Incdt_Pallet_15");
        incPl.setProperty("u_qualityinspection","N");

        if (Palletids.length > 0) {
            for (int i = 0; i < Palletids.length; i++) {
                String palletID = Palletids[i];
                incPl.setProperty("u_palletid", palletID);
                try{
                    this.getActionProcessor().processAction(EditSDIDetail.ID, EditSDIDetail.VERSIONID,incPl); //Unblocking pallets, QI= No
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }

    //Performing block operation
    private void blockPallets(String incidentid){

        PropertyList incPl = new PropertyList();
        SafeSQL sf = new SafeSQL();

        String palletIDs = "select u_palletid from incidentu_pallet where incidentid= " + sf.addVar(incidentid);
        DataSet palletIDsDS = this.getQueryProcessor().getPreparedSqlDataSet(palletIDs, sf.getValues());

        incPl.setProperty(EditSDIDetail.PROPERTY_SDCID, "LV_Incdt");
        incPl.setProperty(EditSDIDetail.PROPERTY_KEYID1, incidentid);
        incPl.setProperty(EditSDIDetail.PROPERTY_LINKID, "LV_Incdt_Pallet_15");
        incPl.setProperty("u_qualityinspection","Y");

        if (palletIDsDS.getRowCount() > 0) {
            for (int i = 0; i < palletIDsDS.getRowCount(); i++) {
                String palletID = palletIDsDS.getValue(i, "u_palletid");
                incPl.setProperty("u_palletid", palletID);
                try{
                    this.getActionProcessor().processAction(EditSDIDetail.ID, EditSDIDetail.VERSIONID,incPl); //blocking pallets, QI= Yes
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }
}
