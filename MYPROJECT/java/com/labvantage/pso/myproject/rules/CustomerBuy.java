package com.labvantage.pso.myproject.rules;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.action.AddSDI;
import sapphire.action.BaseSDCRules;
import sapphire.action.EditSDIDetail;
import sapphire.util.DataSet;
import sapphire.util.SDIData;
import sapphire.util.SafeSQL;
import sapphire.xml.PropertyList;
import com.labvantage.sapphire.actions.sdi.EditSDI;

public class CustomerBuy extends BaseSDCRules {
    public void postAddDetail(SDIData sdiData, PropertyList actionProps ) throws SapphireException {
//    public void processAction(PropertyList actionProps) throws SapphireException{
        logger.logInfo("Total items for customer");
        logger.logInfo("SDC Rules for total");

        DataSet CusRequestDetail = sdiData.getDataset(SDIData.getDatasetNameByTableName("u_productdetails"));
        int count = CusRequestDetail.getRowCount();
        System.out.println(count);

        String CusBId = CusRequestDetail.getValue(0,"u_customerbuyid"); // CB-00002
        logger.logInfo(CusBId);
        SafeSQL sf = new SafeSQL();
        String sql = "select * from u_productdetails where u_customerbuyid=" + sf.addVar(CusBId) + "";
        DataSet patReqData = getQueryProcessor().getPreparedSqlDataSet(sql, sf.getValues());

        String items = patReqData.getColumnValues("itemid", ",");
        String[] itemsid = items.split(",");
        String itemsq = patReqData.getColumnValues("itemquantity", ",");
        String[] itemq = itemsq.split(",");
        String itemsneed = patReqData.getColumnValues("itemneed", ",");
        String[] itemn = itemsneed.split(",");
        String details_id = patReqData.getColumnValues("products_detail_id", ",");
        String[] detail_id = details_id.split(",");

        PropertyList props = new PropertyList();
        props.setProperty(EditSDIDetail.PROPERTY_SDCID, "CustomerBuy");
        props.setProperty(EditSDIDetail.PROPERTY_LINKID, "u_productdetails_link");


        for(int i=0; i<count; i++) {
            String itemss = itemsid[itemsid.length-i-1];
            String quantity = itemq[itemsid.length-i-1];
            String need = itemn[itemsid.length-i-1];
            String detail = detail_id[itemsid.length-i-1];

            String left = Integer.toString(Integer.parseInt(quantity) - Integer.parseInt(need));
            sf.reset();
            String Sql = "update u_productdetails set itemquantity=" + sf.addVar(left) + " where products_detail_id=" + sf.addVar(detail) + "";
            int success = getQueryProcessor().execPreparedUpdate(Sql, sf.getValues());

            sf.reset();
            String s = "update u_grocery set itemquantity=" + sf.addVar(left) + " where u_groceryid=" + sf.addVar(itemss) + "";
            int success1 = getQueryProcessor().execPreparedUpdate(s, sf.getValues());

//            sf.reset();
//            String m="Total item left - "+left;
//            String st = "update u_grocery set itemstatement=" + sf.addVar(m) + " where u_groceryid=" + sf.addVar(itemss) + "";
//            int success2 = getQueryProcessor().execPreparedUpdate(st, sf.getValues());

            try {
                System.out.println(success);
                System.out.println(success1);
//                System.out.println(success2);
//                getActionProcessor().processAction(EditSDIDetail.ID, EditSDIDetail.VERSIONID, props);
            }
            catch (Exception ae) {
                logger.logInfo("Exception Caught");

            }
//        }

//            i++;

        }


    }
}
