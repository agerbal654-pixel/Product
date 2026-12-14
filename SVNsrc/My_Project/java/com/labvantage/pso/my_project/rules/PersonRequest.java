package com.labvantage.pso.my_project.rules;

import sapphire.action.EditSDI;
import sapphire.util.SafeSQL;
import sapphire.SapphireException;
import sapphire.action.BaseSDCRules;
import sapphire.util.DataSet;
import sapphire.util.SDIData;
import sapphire.xml.PropertyList;

public class PersonRequest extends BaseSDCRules {
    public void postAddDetail(SDIData sdiData, PropertyList actionProps) throws SapphireException {
        logger.info("Check Request Status & Total Cost calculation");

        try {
            DataSet dataSet = sdiData.getDataset(SDIData.getDatasetNameByTableName("u_requesttest"));
            if(dataSet == null || dataSet.getRowCount() == 0) {
                logger.info("No detail records found.");
                return;
            }

            int totalcount = dataSet.getRowCount();
            System.out.println(totalcount);

            String RequestId = dataSet.getValue(0, "u_personrequestid");
            SafeSQL safeSQL = new SafeSQL();

            // Check Request status
            String statusQuery = "select status from u_personrequest where u_personrequestid=" + safeSQL.addVar(RequestId) + "";
            DataSet statusDataSetRequest = getQueryProcessor().getPreparedSqlDataSet(statusQuery, safeSQL.getValues());
            String status = statusDataSetRequest.getValue(0, "status");

            if ("Accepted".equalsIgnoreCase(status)) {
                String SDCID = "PersonRequest";

                safeSQL.reset();
                String approvalQuery = "select sdcid, keyid1, approvaltypeid from sdiapproval " +
                        " where sdcid= " + safeSQL.addVar(SDCID) +
                        " and keyid1= " + safeSQL.addVar(RequestId) + "";
                DataSet approvalDS = getQueryProcessor().getPreparedSqlDataSet(approvalQuery, safeSQL.getValues());
                int totalRows = approvalDS.getRowCount();
                System.out.println(totalRows);

                if (totalRows > 0) {
                    PropertyList propertyList = new PropertyList();
                    propertyList.setProperty(EditSDI.PROPERTY_SDCID, "PersonRequest");
                    propertyList.setProperty(EditSDI.PROPERTY_KEYID1, RequestId);
                    propertyList.setProperty("status", "PendingApproval");

                    getActionProcessor().processAction(EditSDI.ID, EditSDI.VERSIONID, propertyList);
                    logger.info("PersonRequest " + RequestId + " status updated to PendingApproval.");
                }
            }


            // Calculate Total Cost
            safeSQL.reset();
            String query = "select totalcost from u_personrequest where u_personrequestid=" + safeSQL.addVar(RequestId) + "";
            DataSet dataSetRequest = getQueryProcessor().getPreparedSqlDataSet(query, safeSQL.getValues());
            int totalcost = Integer.parseInt(dataSetRequest.getValue(0, "totalcost"));

            PropertyList propertyList = new PropertyList();
            propertyList.setProperty(EditSDI.PROPERTY_SDCID, "PersonRequest");
            propertyList.setProperty(EditSDI.PROPERTY_KEYID1, RequestId);

            for (int i = 0; i < totalcount; i++) {
                totalcost += Integer.parseInt(dataSet.getValue(i, "costoftest"));
            }

            propertyList.setProperty("totalcost", String.valueOf(totalcost));
            getActionProcessor().processAction(EditSDI.ID, EditSDI.VERSIONID, propertyList);
        }
        catch (Exception e) {
            throw new SapphireException("Failure", SapphireException.TYPE_FAILURE, "Exception occurs in Person Request TotalCost");
        }
    }


    public void postAdd(SDIData sdiData, PropertyList actionProps) throws SapphireException {
        logger.info("Added Approval");

        try{
            DataSet dataSet = sdiData.getDataset(SDIData.getDatasetNameByTableName("sdiapproval"));
            if(dataSet == null || dataSet.getRowCount() == 0) {
                logger.info("No detail records found.");
                return;
            }

            String RequestId = dataSet.getValue(0, "u_personrequestid");

//            SafeSQL safeSQL = new SafeSQL();
//            String statusQuery = "select status from u_personrequest where u_personrequestid=" + safeSQL.addVar(RequestId) + "";
//            DataSet statusDataSetRequest = getQueryProcessor().getPreparedSqlDataSet(statusQuery, safeSQL.getValues());
//            String status = statusDataSetRequest.getValue(0, "status");
//            String countQuery = "select count(*) as countRows from sdiapproval  where sdcid='PersonRequest' and keyid1=" + safeSQL.addVar(RequestId) + "";
//            DataSet countDataSet = getQueryProcessor().getPreparedSqlDataSet(countQuery, safeSQL.getValues());
//            int rows = countDataSet.getRowCount();
//
//            if(rows>0){
//                PropertyList propertyList = new PropertyList();
//                propertyList.setProperty(EditSDI.PROPERTY_SDCID, "PersonRequest");
//                propertyList.setProperty(EditSDI.PROPERTY_KEYID1, RequestId);
//                propertyList.setProperty("status", "PendingApproval");
//
//                getActionProcessor().processAction(EditSDI.ID, EditSDI.VERSIONID, propertyList);
//                logger.info("PersonRequest " + RequestId + " status updated to PendingApproval.");
//
//            }



        }
        catch (Exception e) {
            throw new SapphireException("Failure", SapphireException.TYPE_FAILURE, "Exception occurs in Person Request TotalCost");
        }

    }


    public void preApprove(DataSet approve) throws SapphireException{

        System.out.println(approve.getValue(1, "approvaltypeid"));
        System.out.println(approve.getValue(1, "approvalstep"));


    }

    public void postApprove(DataSet approve) throws SapphireException{

        System.out.println(approve.getValue(1, "approvaltypeid"));
        System.out.println(approve.getValue(1, "approvalstep"));


    }






}
