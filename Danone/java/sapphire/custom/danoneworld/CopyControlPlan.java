package sapphire.custom.danoneworld;

import java.util.HashMap;

import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;

public class CopyControlPlan extends BaseAction{
    QueryProcessor qp;
    ActionProcessor ap;

    public int processAction(String actionid, String actionversionid, HashMap properties)    {
        qp = getQueryProcessor();
        ap = getActionProcessor();
        String keyid1 = (String)properties.get("keyid1");
        String newcpid = (String)properties.get("newcpid");
        String an = "CopyControlPlan";
        ActionBlock ab = new ActionBlock();
        try
        {
            ab.setAction(an, "AddSDI", "1");
            ab.setActionProperty(an, "sdcid", "Plan");
            ab.setActionProperty(an, "keyid1", newcpid);
            ab.setActionProperty(an, "templateid", keyid1);
            ab.setActionProperty(an, "overrideautokey", "Y");
            ab.setActionProperty(an, "planstatus", "In Preparation");
            ap.processActionBlock(ab);

            DataSet dsPlanItem = qp.getSqlDataSet(
            		new StringBuilder("SELECT   u_planitemid ")
            		.append("FROM   u_planitem  ")
            		.append("WHERE   planid = '")
            		.append(keyid1).append("' ").toString());

            if(dsPlanItem.getRowCount() != 0)
            {
                ActionBlock ab2 = new ActionBlock();
                for(int i = 0; i < dsPlanItem.getRowCount(); i++)
                {
                    String ActionName = new StringBuilder("AddCPItem").append(i).toString();
                    ab2.setAction(ActionName, "AddSDI", "1");
                    ab2.setActionProperty(ActionName, "sdcid", "PlanItem");
                    ab2.setActionProperty(ActionName, "templateid", dsPlanItem.getValue(i, "u_planitemid", ""));
                    ab2.setActionProperty(ActionName, "planid", newcpid);
                    ab2.setActionProperty(ActionName, "batch_cmpt", "0");
                    ab2.setActionProperty(ActionName, "last_execution", "(null)");
                }

                ap.processActionBlock(ab2);
            }
        }
        catch(ActionException e)
        {
            e.printStackTrace();
            setError("CloseSample", "FAILURE", e.getMessage());
            return FAILURE;
        }
        return SUCCESS;
    }

}