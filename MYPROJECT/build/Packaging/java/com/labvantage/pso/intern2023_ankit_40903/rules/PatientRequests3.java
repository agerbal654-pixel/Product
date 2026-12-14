package com.labvantage.pso.intern2023_ankit_40903.rules;

import com.labvantage.sapphire.actions.sdi.EditSDI;
import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.action.BaseSDCRules;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SDIData;
import sapphire.util.SafeSQL;
import sapphire.xml.PropertyList;
public class PatientRequests3 extends BaseSDCRules{
//    public void preAddDetail(SDIData sdiData, PropertyList actionProps) throws SapphireException{
//        Logger.logInfo("SDCRule Starts");
//
//    }
    public void postAddDetail(SDIData sdiData, PropertyList actionProps ) throws SapphireException {
        logger.logInfo("TotalCost Patient");
        logger.logInfo("SDC Rules for totalcost");

        DataSet patRequestDetail = sdiData.getDataset(SDIData.getDatasetNameByTableName("u_patientrequest3_detail"));
        int count = patRequestDetail.getRowCount();
        System.out.println(count);

        int totalcost=0;
        String ReqId = patRequestDetail.getValue(0,"u_patientrequests3id");
        logger.logInfo(ReqId);
        SafeSQL sf = new SafeSQL();
        String strSQL = "select * from u_patientrequests3 where u_patientrequests3id=" + sf.addVar(ReqId) + "";
        DataSet patReqData = getQueryProcessor().getPreparedSqlDataSet(strSQL, sf.getValues());
        totalcost += Integer.parseInt(patReqData.getValue(0, "totalcost"));


        PropertyList incPl = new PropertyList();
        incPl.setProperty(EditSDI.PROPERTY_SDCID, "PatientRequests3");
        incPl.setProperty(EditSDI.PROPERTY_KEYID1, ReqId);

        if(count > 0) {
            for (int i = 0; i < patRequestDetail.size(); i++) {
                int test_cost = Integer.parseInt(patRequestDetail.getValue(i, "costtest"));
                totalcost += test_cost;
            }
            try {
                logger.logInfo("Inside try action");
                incPl.setProperty("totalcost", String.valueOf(totalcost));
                getActionProcessor().processAction(EditSDI.ID, EditSDI.VERSIONID, incPl);
            }
            catch (ActionException ae) {
                logger.logInfo("Exception Caught");
//                throw new SapphireException("Failure", SapphireException.TYPE_FAILURE, "Exception Occured in Patient Request");

            }
        }
//        }
//        else {
//            throw new SapphireException("Failure", SapphireException.TYPE_FAILURE, "Exception Occured in Patient Request");
//        }



    }
}
