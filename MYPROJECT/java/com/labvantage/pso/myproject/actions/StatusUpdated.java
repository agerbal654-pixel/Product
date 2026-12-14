package com.labvantage.pso.myproject.actions;

import com.labvantage.sapphire.actions.sdi.EditSDI;
import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SafeSQL;
import sapphire.xml.PropertyList;

import static sun.net.www.http.HttpClient.logger;

public class StatusUpdated extends BaseAction {
    public void processAction(PropertyList actionProps) throws SapphireException {
        Logger.logInfo("Updating status");
//
        SafeSQL sf = new SafeSQL();
        PropertyList props = new PropertyList();

        String sqlForSampleId = "select count(collectedsample) as sampleCount, count(workitemid) as testCount " +
                "from u_patientrequest3_detail where u_patientrequests3id=" + sf.addVar(actionProps.getProperty("keyid1")) + "";
        DataSet ds = getQueryProcessor().getPreparedSqlDataSet(sqlForSampleId, sf.getValues());

        if (ds != null && ds.getRowCount() > 0) {
            String sampleCount = ds.getValue(0, "sampleCount");
            String testCount = ds.getValue(0, "testCount");
            int sampleCountInt = Integer.parseInt(sampleCount);
            int totalTestCount = Integer.parseInt(testCount);

            if (sampleCountInt == totalTestCount) {
                PropertyList requestStatusPl = new PropertyList();
                requestStatusPl.setProperty(EditSDI.PROPERTY_SDCID, actionProps.getProperty("sdcid"));
                requestStatusPl.setProperty(EditSDI.PROPERTY_KEYID1, actionProps.getProperty("keyid1"));
                requestStatusPl.setProperty("status", "InProgress");
                try {
                    getActionProcessor().processAction(EditSDI.ID, EditSDI.VERSIONID, requestStatusPl);
                }
                catch (SapphireException e) {
                    logger.logInfo(e.getMessage());
                }
            }
        }




    }
}