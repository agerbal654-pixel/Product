package com.labvantage.pso.myproject.actions;

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SDIData;
import sapphire.util.SafeSQL;
import sapphire.xml.PropertyList;

public class TotalCostItems extends BaseAction {
    public void processAction(SDIData sdiData, PropertyList actionProps) throws SapphireException {
        logger.logInfo("TotalCost Items");
        logger.logInfo("Action for totalcost");

        DataSet CusRequestDetail = sdiData.getDataset(SDIData.getDatasetNameByTableName("u_productdetails"));
        int count = CusRequestDetail.getRowCount();
        logger.logInfo(Integer.toString(count));

        String keyid = actionProps.getProperty("keyid1");
        SafeSQL sf = new SafeSQL();
        String sql = "select * from u_productdetails where u_customerbuyid=" + sf.addVar(keyid) + "";
        logger.logInfo(sql);
        DataSet patReqData = getQueryProcessor().getPreparedSqlDataSet(sql, sf.getValues());

        String items = patReqData.getColumnValues("itemid", ",");
        String[] itemsid = items.split(",");
        String itemsq = patReqData.getColumnValues("itemcost", ",");
        String[] itemq = itemsq.split(",");
        String itemsneed = patReqData.getColumnValues("itemneed", ",");
        String[] itemn = itemsneed.split(",");
        String details_id = patReqData.getColumnValues("products_detail_id", ",");
        String[] detail_id = details_id.split(",");


        for(int i=0; i< itemsid.length; i++) {
            String need = itemn[i];
            String cost = itemq[i];


        }

    }
}
