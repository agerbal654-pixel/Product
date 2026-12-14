package com.labvantage.pso.intern2023_ankit_40903.actions;

import sapphire.SapphireException;
import sapphire.action.AddSDI;
import sapphire.action.AddSDIWorkItem;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SDIData;
import sapphire.util.SafeSQL;
import sapphire.xml.PropertyList;

public class CollectSample extends BaseAction {
    @Override
    public void processAction(PropertyList actionProps) throws SapphireException{
        Logger.logInfo("Starting Collect Sample Action.");

        String ptid = actionProps.getProperty("keyid1");
        String str= actionProps.getProperty("sdcid");

        SafeSQL sf = new SafeSQL();
        String s1 =  actionProps.getProperty("u_patientrequests3id");
        String sql = "select * from u_patientrequest3_detail where u_patientrequests3id= " + sf.addVar(actionProps.getProperty("keyid1")) + "";
        DataSet patReqData = getQueryProcessor().getPreparedSqlDataSet(sql, sf.getValues());

        String work = patReqData.getColumnValues("workitemid", ";");
        String[] workid = work.split(";");
        String workv = patReqData.getColumnValues("workitemversion", ";");
        String[] workVersionid = workv.split(";");
        String tempid = actionProps.getProperty("templateid");

        PropertyList props = new PropertyList();

        Logger.logInfo(ptid);
        Logger.logInfo(tempid);


//            creating samples
            props.setProperty(AddSDI.PROPERTY_SDCID, "Sample");
            props.setProperty(AddSDI.PROPERTY_TEMPLATEID, tempid);
            getActionProcessor().processAction(AddSDI.ID, AddSDI.VERSIONID, props);
            String newSampleKeyId = props.getProperty("newkeyid1");

            Logger.logInfo(newSampleKeyId);
//
            for(int i=0; i<workid.length; i++) {
                System.out.println(workid[i]);

//
//               Creating SdiWorkitem
                props.setProperty(AddSDIWorkItem.PROPERTY_SDCID,"Sample");
                props.setProperty(AddSDIWorkItem.PROPERTY_KEYID1, newSampleKeyId);
                props.setProperty(AddSDIWorkItem.PROPERTY_WORKITEMID, workid[i]);
                props.setProperty(AddSDIWorkItem.PROPERTY_WORKITEMVERSIONID, workVersionid[i]);

                String mySql = "Update u_patientrequest3_detail Set collectedsample=" + props.getProperty("newkeyid1") + " where " +
                        "u_patientrequests3id=" +sf.addVar(actionProps.getProperty("keyid1"))+ "";


                int success = getQueryProcessor().execPreparedUpdate(mySql, sf.getValues());

                try {
                    getActionProcessor().processAction(AddSDIWorkItem.ID, AddSDIWorkItem.VERSIONID, props);
                }
                catch (SapphireException ae) {
                    logger.logInfo("Exception Caught while adding Test Method to Sample");
                }

//
        }
//        catch (Exception s){
//            Logger.logError("Failed to Collect Sample", s.getMessage());
//        }
    }
}