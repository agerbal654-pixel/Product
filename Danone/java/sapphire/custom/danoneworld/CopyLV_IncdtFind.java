package sapphire.custom.danoneworld;

import sapphire.xml.PropertyList;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;

/**
 * Action to copy action plan linked to incident finding selected
 * @author Sandra MAIGNE
 * @version 2014/06/04
 */

public class CopyLV_IncdtFind extends BaseAction{


	private QueryProcessor query;
	private ActionProcessor action;

	 public void processAction(PropertyList props) throws SapphireException{
		 try{

			 Logger.logInfo("CopyLV_IncdtFind", "Action CopyLV_IncdtFind Start");

			 query= this.getQueryProcessor();
 		 	 action = this.getActionProcessor();

 			//proprieties of LV_IncdtFind
             String sIncdtFind = props.get("templateid").toString();
             String sdcid = props.get("sdcid").toString();
             String numcopies=(String)props.get("copies");

             if (sIncdtFind  == null || sIncdtFind.length() <= 0) {
				 throw new SapphireException((new StringBuffer("Incident Finding can not be found or more than one Incident Finding is found").toString()));
			 }

             //Copy of Incident Finding selected
			 String actionName="CopyIncdtF";
			 ActionBlock copyIncdtF=new ActionBlock();
			 copyIncdtF.setAction(actionName, "AddSDI", "1");
			 copyIncdtF.setActionProperty(actionName, "sdcid", sdcid);
			 copyIncdtF.setActionProperty(actionName, "templateid", sIncdtFind);
			 copyIncdtF.setActionProperty(actionName, "copies", numcopies );
			 //no statut defined on Incident Finding, so no modification with Initial status

			 action.processActionBlock(copyIncdtF);

			 String sNewIncdtFindID = copyIncdtF.getActionProperty(actionName, "newkeyid1");

			 String[] tabNewKeyid1 = sNewIncdtFindID.split(";");

			 //copy action plan element=
			 StringBuffer sqlBuffer = new StringBuffer();

			 sqlBuffer.append(" SELECT actionplanid FROM actionplan ");
			 sqlBuffer.append(" WHERE incidentfindid = '").append(sIncdtFind).append("' ");

			 DataSet dsActionPlan=query.getSqlDataSet(sqlBuffer.toString());
			 Logger.logInfo("********CUSTOM INFO : CopyLV_IncdtFind.dsActionPlan " +dsActionPlan.getRowCount());

			 if(dsActionPlan.getRowCount()>0){
				 for(int k=0;k<tabNewKeyid1.length;k++){

					 ActionBlock addActionPlan = new ActionBlock();
					 for(int m=0; m<dsActionPlan.getRowCount(); m++){

						 String sActionplanid = dsActionPlan.getString(m, "actionplanid");
						 Logger.logInfo("=================== Custom INFO:  sActionplanid: " + sActionplanid);
						 actionName="AddActionPlan"+m;

						 addActionPlan.setAction(actionName, "AddSDI", "1");
						 addActionPlan.setActionProperty(actionName, "sdcid", "LV_ActionPlan");
						 addActionPlan.setActionProperty(actionName, "templateid", sActionplanid);
						 addActionPlan.setActionProperty(actionName, "copies", "1");
						 addActionPlan.setActionProperty(actionName, "incidentfindid", tabNewKeyid1[k]);
						 addActionPlan.setActionProperty(actionName, "actionplanstatus", "Initial");
						 //workorder linked to action plan are copied by rule defined on action plan SDC

					 }
					 if (addActionPlan.getActionCount() >0){
						 action.processActionBlock(addActionPlan);
					 }
				 }
			 }

			 Logger.logInfo("CopyLV_IncdtFind", "Action CopyLV_IncdtFind End");
		 }
		 catch(Exception e) {
			 Logger.logError((new StringBuilder("Exception - ").append(e.getMessage())).toString());
			 setError("ACTION Erreur","Erreur CopyLV_IncdtFind.");
			 throw new SapphireException((new StringBuffer("Exception - ").append(e.getMessage())).toString());
		 }
	 }
}
