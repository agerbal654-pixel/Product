package sapphire.custom.danoneworld.rules;

import sapphire.xml.PropertyList;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SDIData;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseSDCRules;

public class LV_ActionPlan extends BaseSDCRules{

	private QueryProcessor query;
	private ActionProcessor action;


	public void postAdd(SDIData sdiData, PropertyList actionProps) throws SapphireException {
		Logger.logInfo("RULE LV_ActionPlan", "Rules LV_ActionPlan Start");
        query = getQueryProcessor();
        action = getActionProcessor();

        DataSet dsPrimary = sdiData.getDataset("primary");
        Logger.logInfo("RULE LV_ActionPlan","dsPrimary showData(): ");
        dsPrimary.showData();

        String templateid= actionProps.getProperty("templateid");
		Logger.logInfo(" ---------- templateid: "+ templateid);

        for(int i=0;i<dsPrimary.getRowCount();i++){
            String sActionPlanID = dsPrimary.getValue(i,"actionplanid", ""); // contient le nom de la QCMethod cree par l action de copie

            if(!sActionPlanID.equals("")){
            	Logger.logInfo(" sActionPlanID: "+sActionPlanID );

	   			 //copy workorder element
	   			 StringBuffer sqlBuffer = new StringBuffer();

	   			 sqlBuffer.append(" SELECT workorderid FROM workorder ");
	   			 sqlBuffer.append(" WHERE sourcesdcid = 'LV_ActionPlan' AND sourcekeyid1 = '").append(templateid).append("' ");

	   			 DataSet dsActionPlan=query.getSqlDataSet(sqlBuffer.toString());
	   			 Logger.logInfo("********CUSTOM INFO : CopyLV_IncdtFind.dsActionPlan " +dsActionPlan.getRowCount());

	   			 if(dsActionPlan.getRowCount()>0){

	   				 String actionName="";
   					 ActionBlock addActionPlan = new ActionBlock();
   					 for(int m=0; m<dsActionPlan.getRowCount(); m++){

   						 String sWorkorderid = dsActionPlan.getString(m, "workorderid");
   						 Logger.logInfo("=================== Custom INFO:  sWorkorderid: " + sWorkorderid);
   						 actionName="AddActionPlan"+m;

   						 addActionPlan.setAction(actionName, "AddSDI", "1");
   						 addActionPlan.setActionProperty(actionName, "sdcid", "WorkOrderSDC");
   						 addActionPlan.setActionProperty(actionName, "templateid", sWorkorderid);
   						 addActionPlan.setActionProperty(actionName, "copies", "1");
   						 addActionPlan.setActionProperty(actionName, "sourcekeyid1", sActionPlanID);
   						 addActionPlan.setActionProperty(actionName, "workorderstatus", "Scheduled"); /*regarding onload on the page LV_WorkOrderPopMaint,
   						 if sourcesdcid= LV_ActionPlan --> initial status is equals to Scheduled, else if sourcesdcid= LV_Incident --> initial status is equals to Pending */
   						 addActionPlan.setActionProperty(actionName, "completedt", "(null)");
   						 //workorder linked to action plan are copied by rule defined on action plan SDC

   					 }
   					 if (addActionPlan.getActionCount() >0){
   						 action.processActionBlock(addActionPlan);
   					 }
	   			 }
            }

        }

        Logger.logInfo("RULE LV_ActionPlan", "Rules LV_ActionPlan End");
	 }

}
