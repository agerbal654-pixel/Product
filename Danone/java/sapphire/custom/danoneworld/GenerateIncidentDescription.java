package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.StringUtil;
import sapphire.xml.PropertyList;

import java.util.HashMap;

public class GenerateIncidentDescription extends BaseAction
{
    public QueryProcessor qp = null;
    public ActionProcessor ap = null;

    public int processAction(String actionid, String actionversionid, HashMap properties)
    {

        Logger.logInfo("GenerateIncidentDescription","----------------- ACTION GenerateIncidentDescription START ----------------");

        ap = this.getActionProcessor();
        qp = this.getQueryProcessor();
        ActionBlock ab=new ActionBlock();
        StringBuffer sbSQL=new StringBuffer();

        //get input parameter
        String incidentID = properties.get("incidentID")==null?"":(String)properties.get("incidentID");

        if (incidentID == null || incidentID.length() <= 0)
        {
            return FAILURE;
        }

        sbSQL=new StringBuffer();
        sbSQL.append("SELECT U_INCIDENTDESCRIPTION FROM INCIDENT WHERE INCIDENTID='")
                    .append(incidentID)
                    .append("'");

        DataSet dsIncidents=qp.getSqlDataSet(sbSQL.toString());
        dsIncidents.showData();

        String incidentDescription= dsIncidents.getValue(0, "U_INCIDENTDESCRIPTION","" );
        Logger.logInfo("UpdateIncidentDescription","******CUSTOM INFO: Incident DESC = "+incidentDescription);
        String newIncidentDescription = "";

        if (!incidentDescription.startsWith(incidentID+"-"))
        {
            newIncidentDescription= incidentID+ "-" + incidentDescription;
        }
        else
        {
            newIncidentDescription= incidentDescription;
        }


        Logger.logInfo("UpdateIncidentDescription","******CUSTOM INFO: EDIT Incident incident ID = "+incidentID);
        Logger.logInfo("UpdateIncidentDescription","******CUSTOM INFO: OLD Incident Description = "+incidentDescription);
        Logger.logInfo("UpdateIncidentDescription","******CUSTOM INFO: NEW Incident Description = "+newIncidentDescription);

        try
        {
            PropertyList pl = new PropertyList();
            pl.setProperty("sdcid", "LV_Incdt");
            pl.setProperty("keyid1",incidentID);
            pl.setProperty("u_incidentdescription", newIncidentDescription);
            getActionProcessor().processAction("EditSDI", "1", pl);
        } catch (ActionException e)
        {
            logger.info("***** CUST_INFO : ERROR in RevertRequestsStatusesToInProgress");
            setError(new StringBuilder("Impossible to change the request status.").append(e.getMessage()).toString());
            return FAILURE;
        }

        Logger.logInfo("GenerateIncidentDescription","----------------- ACTION GenerateIncidentDescription END ----------------");
        return SUCCESS;
    }
}