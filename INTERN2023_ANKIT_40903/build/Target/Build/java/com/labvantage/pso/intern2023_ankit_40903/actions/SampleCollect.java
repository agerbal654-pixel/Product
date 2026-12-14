package com.labvantage.pso.intern2023_ankit_40903.actions;
import sapphire.SapphireException;
import sapphire.action.AddSDI;
import sapphire.action.AddSDIWorkItem;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SafeSQL;
import sapphire.xml.PropertyList;
import com.labvantage.sapphire.actions.sdi.EditSDI;

public class SampleCollect extends BaseAction {
    @Override
    public void processAction(PropertyList actionProps) throws SapphireException {
        Logger.logInfo("Starting Collect Sample Action.");

        String[] workid = actionProps.getProperty("workitemid").split(";");
        String[] workVersionid = actionProps.getProperty("workitemversion").split(";");

        SafeSQL sf = new SafeSQL();
        PropertyList props = new PropertyList();

        try {
//
            props.setProperty(AddSDI.PROPERTY_SDCID, "Sample");
            props.setProperty(AddSDI.PROPERTY_TEMPLATEID, actionProps.getProperty("templateid"));
            getActionProcessor().processAction(AddSDI.ID, AddSDI.VERSIONID, props);
            String newSampleKeyIds = props.getProperty("newkeyid1");
//
            for (int i = 0; i < workid.length; i++) {
                String mySql = "update u_patientrequest3_detail set collectedsample='" + newSampleKeyIds
                        + "' where u_patientrequests3id=" + sf.addVar(actionProps.getProperty("keyid1")) + " and workitemid=("+sf.addVar(workid[i])+")";

                int success = getQueryProcessor().execPreparedUpdate(mySql, sf.getValues());
                sf.reset();
                props.clear();
//
                props.setProperty(AddSDIWorkItem.PROPERTY_SDCID, "Sample");
                props.setProperty(AddSDIWorkItem.PROPERTY_KEYID1, newSampleKeyIds);
                props.setProperty(AddSDIWorkItem.PROPERTY_WORKITEMID, workid[i]);
                props.setProperty(AddSDIWorkItem.PROPERTY_WORKITEMVERSIONID, workVersionid[i]);
                getActionProcessor().processAction(AddSDIWorkItem.ID, AddSDIWorkItem.VERSIONID, props);
                props.clear();

            }
        } catch (SapphireException se) {
            Logger.logError("Failed to Collect Sample", se.getMessage());
        }

    }

}


