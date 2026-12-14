package com.labvantage.pso.my_project.actions;

import sapphire.SapphireException;
import sapphire.action.AddSDI;
import sapphire.action.AddSDIWorkItem;
import sapphire.action.BaseAction;
import sapphire.util.SafeSQL;
import sapphire.xml.PropertyList;

public class CollectSample extends BaseAction {
    @Override
    public void processAction(PropertyList actionProps) throws SapphireException {
        logger.info("Collect Samples Action");
        try {
            String[] workitemid = actionProps.getProperty("workitemid").split(";");
            String[] workversonid = actionProps.getProperty("workitemversionid").split(";");

            String keydi1 = actionProps.getProperty("keyid1");
            String templateid = actionProps.getProperty("sampletemplate");

            PropertyList propertyList = new PropertyList();
            propertyList.setProperty(AddSDI.PROPERTY_KEYID1, "Sample");
            propertyList.setProperty(AddSDI.PROPERTY_TEMPLATEID, templateid);
            getActionProcessor().processAction(AddSDI.ID, AddSDI.VERSIONID, propertyList);
            String newsampleids = propertyList.getProperty("newkeyid1");

            SafeSQL safeSQL = new SafeSQL();
            for(int i=0; i<workitemid.length; i++){
                String query = "update u_requesttest set collectedsampleid = '" + newsampleids
                        + "' where u_personrequestid=" + keydi1 + " and workitemid=(" + safeSQL.addVar(workitemid[i])+ ") ";

                int updated = getQueryProcessor().execPreparedUpdate(query, safeSQL.getValues());
                if(updated != 1)
                    throw new SapphireException("Sql query is not updated");

                safeSQL.reset();
                propertyList.clear();

                propertyList.setProperty(AddSDIWorkItem.PROPERTY_SDCID, "Sample");
                propertyList.setProperty(AddSDIWorkItem.PROPERTY_KEYID1, newsampleids);
                propertyList.setProperty(AddSDIWorkItem.PROPERTY_WORKITEMID, workitemid[i]);
                propertyList.setProperty(AddSDIWorkItem.PROPERTY_WORKITEMVERSIONID, workversonid[i]);
                getActionProcessor().processAction(AddSDIWorkItem.ID, AddSDIWorkItem.VERSIONID, propertyList);

                propertyList.clear();
            }
        }
        catch (Exception e){
            throw new SapphireException("Failed to collect samples: " + e.getMessage());
        }


    }
}
