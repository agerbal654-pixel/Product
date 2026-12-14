package sapphire.custom.danoneworld.rules;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.ConfigurationProcessor;
import sapphire.action.BaseAction;
import sapphire.action.BaseSDCRules;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SDIData;
import sapphire.xml.PropertyList;
import sapphire.xml.PropertyValue;


public class WorkOrderSDC extends BaseSDCRules {

  private ActionProcessor ap;

  @Override
  public void preEdit(SDIData sdiData, PropertyList actionProps) throws SapphireException {

    Logger.logInfo("BUSINESS RULE", "WorkOrderSDC preEdit Business Rule Start....");

    DataSet dsPrimary = sdiData.getDataset("primary");
    if (Logger.isDebugEnabled()) {
      Logger.logInfo("BUSINESS RULE", "dsPrimary:");
      dsPrimary.showData();
    }

    if (dsPrimary.isValidColumn("workorderstatus")) {

      for (int i = 0; i < dsPrimary.getRowCount(); i++) {

        if (hasPrimaryValueChanged(dsPrimary, i, "workorderstatus") && dsPrimary.getString(i, "workorderstatus", "").equals("Complete")){
          // Incident has been marked as Completed
          dsPrimary.setString(i, "u_completedby", connectionInfo.getSysuserId());
          
          // Send Email notification on workorder completion 
          if (getOldPrimaryValue(dsPrimary, i, "workordertype").equals ("CAPA")){
        	  sendMailOnCompleted(dsPrimary.getString(i, "workorderid", ""));
          }

        }else{
          // Incident has not been marked as Completed
          dsPrimary.setString(i, "u_completedby", getOldPrimaryValue(dsPrimary, i, "u_completedby"));
        }
      }

    }

    if (Logger.isDebugEnabled()) {
      Logger.logDebug("BUSINESS RULE", "dsPrimary:");
      dsPrimary.showData();
    }

  }


  @Override
  public void postEdit(SDIData sdidata, PropertyList actionProps) throws SapphireException {

    Logger.logInfo("BUSINESS RULE", "WorkOrderSDC postEdit Business Rule Start....");

    // lg("POST sdiData.toJSONString() == " + sdidata.toJSONString());


    DataSet dsPrimary = sdidata.getDataset("primary");
    lg(" dsPrimary == ");
    dsPrimary.showData();

    if (dsPrimary.isValidColumn("assignedto")) {

      for (int i = 0; i < dsPrimary.getRowCount(); i++) {

        if (hasPrimaryValueChanged(dsPrimary, i, "assignedto")) {
          lg(" Assigned Person changed, Sending another Mail... ");

          sendMailOnCreation(dsPrimary.getColumnValues("workorderid", ";"));
        }
      }

    }


    Logger.logInfo("BUSINESS RULE", "WorkOrderSDC postEdit Business Rule End....");
  }


  @Override
  public void postAdd(SDIData sdiData, PropertyList actionProps) throws SapphireException {
    Logger.logInfo("RULE WorkOrderSDC", "WorkOrderSDC postAdd Business Rule Start...");
    ap = getActionProcessor();

    DataSet dsPrimary = sdiData.getDataset("primary");
    if (Logger.isDebugEnabled()) {
      Logger.logInfo("RULE WorkOrderSDC", "dsPrimary:");
      dsPrimary.showData();
    }

    String templateid = actionProps.getProperty("templateid");
    Logger.logInfo("RULE WorkOrderSDC", " ---------- templateid: " + templateid);
    String sTemplateFlag = actionProps.getProperty("templateflag","");
    if (!sTemplateFlag.equals(BaseAction.YES)) {

          if (templateid.equals("") && dsPrimary.isValidColumn("workordertype") && dsPrimary.getString(0, "workordertype", "").equals("CAPA")) { // else no mail must be sent
              // Workorder has been created at Pending status
              sendMailOnCreation(dsPrimary.getColumnValues("workorderid", ";"));
          } else {
              Logger.logInfo("RULE WorkOrderSDC", " No mail sent because workorder has been created by copy.");
          }
      }
    Logger.logInfo("RULE WorkOrderSDC", "WorkOrderSDC postAdd Business Rule End...");
  }

  @Override
  public boolean requiresBeforeEditImage() {
    return true;
  }


  private void sendMailOnCreation(String workorderid) throws ActionException {
    Logger.logInfo("Procedure WorkOrderSDC.sendMailOnCreation START");
    ap = getActionProcessor();

    String ActionName = "SendMailNotifWOcapa";
    ActionBlock ab = new ActionBlock();
    ab.setAction(ActionName, "SendMailNotifWOcapa", "1");
    ab.setActionProperty(ActionName, "keyid1", workorderid);
    ab.setActionProperty(ActionName, "mode", "Add");
    ap.processActionBlock(ab);

    Logger.logInfo("Procedure WorkOrderSDC.sendMailOnCreation END");
  }
  
  /**
   * Email notification on workorder completion (FRS_BAMBOO_Lot2&3 - FRS_22)
   * @param workorderid
   * @throws SapphireException
   */
  private void sendMailOnCompleted(String workorderid) throws SapphireException {
	  Logger.logInfo("Procedure WorkOrderSDC.sendMailOnCompleted START");
	  
	  ConfigurationProcessor cp = new ConfigurationProcessor(getConnectionId());
	  PropertyList plConfig = cp.getPolicy("BAMBOOPolicy", "EmailCompletion");
	  
	  PropertyValue pvDpt = plConfig.getPropertyValue("dpt");
	  PropertyValue pvSubject = plConfig.getPropertyValue("object");
	  PropertyValue pvBody = plConfig.getPropertyValue("body");
	  

	  // find the incident ID  associated to the corresponding workorder
	  // And retrieve descriptions of workorder and incident
	  StringBuffer sbSqlInfoIcdWo = new StringBuffer();
	  sbSqlInfoIcdWo.append(" SELECT incident.incidentid, incident.u_incidentdescription, workorder.workorderdesc ");
	  sbSqlInfoIcdWo.append(" FROM workorder ");
	  sbSqlInfoIcdWo.append(" JOIN incident ON workorder.sourcesdcid = 'LV_Incdt' ");
	  sbSqlInfoIcdWo.append(" AND workorder.sourcekeyid1 = incident.incidentid ");
	  sbSqlInfoIcdWo.append(" AND workorderid='").append(workorderid).append("' ");
	  sbSqlInfoIcdWo.append(" UNION ");
	  sbSqlInfoIcdWo.append(" SELECT incident.incidentid, incident.u_incidentdescription, workorder.workorderdesc ");
	  sbSqlInfoIcdWo.append(" FROM workorder ");
	  sbSqlInfoIcdWo.append(" JOIN actionplan ON workorder.sourcesdcid = 'LV_ActionPlan' ");
	  sbSqlInfoIcdWo.append(" AND workorder.sourcekeyid1 = actionplan.actionplanid ");
	  sbSqlInfoIcdWo.append(" JOIN incident ON actionplan.incidentid = incident.incidentid ");
	  sbSqlInfoIcdWo.append(" AND workorderid='").append(workorderid).append("' ");
	  
	  DataSet dsSqlInfoIcdWo = this.getQueryProcessor().getSqlDataSet(sbSqlInfoIcdWo.toString());
	  if(dsSqlInfoIcdWo.getRowCount() == 0){ Logger.logInfo("No incident found"); }
	  
	  if(dsSqlInfoIcdWo.getRowCount() > 0){
		  Logger.logInfo(new StringBuffer("Incident linked to the workorder ").append(workorderid).append(" was found.").toString());
		  dsSqlInfoIcdWo.showData();
		  
		  // find all distinct users who have approved the incident (reviewedby of sdiapprovalstep SDIAPPROVALSTEP table)
		  // and which default user is part of Bamboo policy EmailCompletion
		  StringBuffer sbSqlUsersToNotify = new StringBuffer();
		  sbSqlUsersToNotify.append(" SELECT DISTINCT(sdiapprovalstep.reviewedby) AS userstonotify, sysuser.email ");
		  sbSqlUsersToNotify.append(" FROM sdiapprovalstep ");
		  sbSqlUsersToNotify.append(" JOIN sysuser ");
		  sbSqlUsersToNotify.append(" ON sdiapprovalstep.reviewedby = sysuser.sysuserid ");
		  sbSqlUsersToNotify.append(" AND sysuser.defaultdepartment IN ('").append(pvDpt.value.replaceAll(";", "','")).append("')");
		  sbSqlUsersToNotify.append(" WHERE sdiapprovalstep.sdcid = 'LV_Incdt' AND sdiapprovalstep.keyid1='").append(dsSqlInfoIcdWo.getValue(0, "incidentid", "")).append("' ");
		  sbSqlUsersToNotify.append(" AND sdiapprovalstep.approvalstep = 'Approve' ");
		  sbSqlUsersToNotify.append(" AND sdiapprovalstep.reviewedby IS NOT NULL ");
		  sbSqlUsersToNotify.append(" AND sysuser.email IS NOT NULL ");
		  
		  DataSet dsUsersToNotify = this.getQueryProcessor().getSqlDataSet(sbSqlUsersToNotify.toString());
		  Logger.logInfo("dsUsersToNotify: ");
		  dsUsersToNotify.showData();	if(dsUsersToNotify.getRowCount() == 0){ Logger.logInfo("No results"); }
		  
		  if(dsUsersToNotify.getRowCount() > 0){
			  Logger.logInfo(new StringBuffer("Users to notify : ").append(dsUsersToNotify.getColumnValues("userstonotify", ";")).toString());
			  
			  String sAdresseTo = dsUsersToNotify.getColumnValues("email", ";");
			  Logger.logInfo(new StringBuffer("Emails: ").append(dsUsersToNotify.getColumnValues("sAdresseTo", ";")).toString());
			  
			  String sSubject = pvSubject.value;
			  sSubject = sSubject.replaceAll("\\[workorderid\\]", workorderid);
			  
			  
			  
			  String sMessage = pvBody.value;
			  sMessage = sMessage.replaceAll("\\[workorderid\\]", workorderid);
			  sMessage = sMessage.replaceAll("\\[workorderdesc\\]", dsSqlInfoIcdWo.getValue(0, "workorderdesc"));
			  sMessage = sMessage.replaceAll("\\[incidentid\\]", dsSqlInfoIcdWo.getValue(0, "incidentid"));
			  sMessage = sMessage.replaceAll("\\[incidentdesc\\]", dsSqlInfoIcdWo.getValue(0, "u_incidentdescription"));
			  
			  StringBuffer sbSenderMail = new StringBuffer();
			  sbSenderMail.append(" SELECT email AS senderEmail ");
			  sbSenderMail.append(" FROM sysuser  ");
			  sbSenderMail.append(" WHERE sysuserid  = '").append(connectionInfo.getSysuserId()).append("'");
			  sbSenderMail.append(" AND email IS NOT NULL");
			  DataSet dsSenderMail = this.getQueryProcessor().getSqlDataSet(sbSenderMail.toString());
	      	  
	      	  Logger.logInfo("dsSenderMail: ");
	      	  dsSenderMail.showData();	if(dsSenderMail.getRowCount() == 0){ Logger.logInfo("No results"); }
	      	  
	      	  String sSenderMail = dsSenderMail.getColumnValues("senderEmail", ";");
	      	  
	      	  if (sSenderMail.equals("")) {
	      		Logger.logInfo(new StringBuilder("No Email address was found for ").append(connectionInfo.getSysuserName()).toString());
	      		throw new SapphireException(new StringBuilder("No Email address was found for ").append(connectionInfo.getSysuserName()).toString());
              }
	          
			  String ActionName = "SendEmail";
			  ActionBlock ab = new ActionBlock();
			  ab.setAction(ActionName, "SendMail", "1");
			  ab.setActionProperty(ActionName, "address", sAdresseTo);
			  ab.setActionProperty(ActionName, "from", sSenderMail);
			  ab.setActionProperty(ActionName, "message", sMessage);
			  ab.setActionProperty(ActionName, "subject", sSubject);
			  this.getActionProcessor().processActionBlock(ab);
			  
			  Logger.logInfo("Notification sents.");
			  
		  }else{
			  Logger.logInfo("There is no user to notify.");
		  }
	  }
	  
	  Logger.logInfo("Procedure WorkOrderSDC.sendMailOnCompleted END");
  }



  public void lg(String msg) {
    Logger.logInfo(" WorkOrderSDC.java ", msg);
  }

}
