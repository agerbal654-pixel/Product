package com.labvantage.pso.my_project.rules;

import com.labvantage.sapphire.PropertyList;
import sapphire.SapphireException;
import sapphire.action.BaseSDCRules;
import sapphire.action.EditSDI;
import sapphire.util.DataSet;
import sapphire.util.SDIData;
import sapphire.util.SafeSQL;

public class PersonRequest extends BaseSDCRules {
    public void postAddDetail(SDIData sdiData, PropertyList actionProps) throws SapphireException {
        logger.info("Total Cost calculation");

        try {
            DataSet dataSet = sdiData.getDataset(SDIData.getDatasetNameByTableName("u_requesttest"));
            int totalcount = dataSet.getRowCount();
            System.out.println(totalcount);

            String RequestId = dataSet.getValue(0, "u_personrequestid");
            SafeSQL safeSQL = new SafeSQL();
            String query = "select totalcost from u_personrequest where u_personrequestid=" + safeSQL.addVar(RequestId) + "";
            DataSet dataSetRequest = getQueryProcessor().getPreparedSqlDataSet(query, safeSQL.getValues());
            int totalcost = Integer.parseInt(dataSetRequest.getValue(0, "costoftest"));

            PropertyList propertyList = new PropertyList();
            propertyList.setProperty(EditSDI.PROPERTY_SDCID, "PersonRequest");
            propertyList.setProperty(EditSDI.PROPERTY_KEYID1, RequestId);

            for(int i=0; i<totalcount; i++){
                totalcost += Integer.parseInt(dataSet.getValue(i, "totalcost"));
            }

            propertyList.setProperty("totalcost", String.valueOf(totalcost));
            getActionProcessor().processAction(EditSDI.ID, EditSDI.VERSIONID, propertyList.getProperties());
        }
        catch (Exception e){
            throw new SapphireException("Failure", SapphireException.TYPE_FAILURE, "Exception occurs in Person Request TotalCost");
        }

    }
}
