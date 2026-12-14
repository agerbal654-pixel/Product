package sapphire.custom.danoneworld.rules;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseSDCRules;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SDIData;
import sapphire.xml.PropertyList;

public class LV_Incdt extends BaseSDCRules
{
	public QueryProcessor qp = null;
	public ActionProcessor ap = null;
	DataSet dsPrimary = null ;

	public void preAdd(SDIData sdidata, PropertyList propertylist) throws SapphireException{

		DataSet dsPrimary = sdidata.getDataset("primary");
		
		checkLinkedItem(dsPrimary);
		
		//MANTIS 25591 FRS_097
		if(!dsPrimary.isValidColumn("u_qnstatus")){
			dsPrimary.addColumn("u_qnstatus",DataSet.STRING);
		}
		if(!dsPrimary.isValidColumn("u_complaintquantity")){
			dsPrimary.addColumn("u_complaintquantity",DataSet.STRING);
		}
		if(!dsPrimary.isValidColumn("u_returnedquantity")){
			dsPrimary.addColumn("u_returnedquantity",DataSet.STRING);
		}
		for(int i=0;i<dsPrimary.getRowCount();i++){
			if(dsPrimary.getValue(i,"u_qnstatus","").equals("")){
				dsPrimary.setString(i,"u_qnstatus","10");
			}
			if(dsPrimary.getValue(i,"u_extracostflag","").equals("")){
				dsPrimary.setString(i,"u_extracostflag","ZNO");
			}
			if(!dsPrimary.getValue(i,"u_linkkeyid1","").equals("")){
				StringBuffer sbSQL = new StringBuffer("");
				sbSQL.append("SELECT s_batchid, u_quantity from s_batch where s_batchid='").append(dsPrimary.getValue(i,"u_linkkeyid1","")).append("' ");
				DataSet dsBatch=this.getQueryProcessor().getSqlDataSet(sbSQL.toString());
				if(dsBatch.getRowCount()>0){
					if(dsPrimary.getValue(i,"u_complaintquantity","").equals("")&&!dsBatch.getValue(0,"u_quantity","").equals("")){
						dsPrimary.setString(i,"u_complaintquantity",dsBatch.getValue(0,"u_quantity"));
					}
					if(dsPrimary.getValue(i,"u_returnedquantity","").equals("")&&!dsBatch.getValue(0,"u_quantity","").equals("")){
						dsPrimary.setString(i,"u_returnedquantity",dsBatch.getValue(0,"u_quantity"));
					}
				}
			}
		}
		
		setIncidentDescription(dsPrimary);
	}
	

	public void preEdit(SDIData sdidata, PropertyList propertylist) throws SapphireException{
		Logger.logInfo("Business rule LV_Incdt preEdit START");
		qp = getQueryProcessor();
		
		DataSet dsPrimary = sdidata.getDataset("primary");
		Logger.logDebug(this.getClass().getSimpleName(),"primary dataset inputting rule : ".concat(dsPrimary.toString()));

		DataSet dsBeforeEditImage = (getBeforeEditImage()).getDataset("primary");
		Logger.logDebug(this.getClass().getSimpleName(),"dsBeforeEditImage dataset : ".concat(dsBeforeEditImage.toString()));

		
		checkLinkedItem(dsPrimary);
		updateBatchInfoQualityQN(dsPrimary,dsBeforeEditImage);
		setDecisionByField(dsPrimary);
		sendMailWhenIncidentRejected(dsPrimary);
		
		Logger.logInfo("Business rule LV_Incdt preEdit END");
	}

	private void checkLinkedItem(DataSet dsPrimary){

		if(dsPrimary.isValidColumn("u_linkkeyid1")){
			if(!dsPrimary.isValidColumn("u_complaintquantity")){
				dsPrimary.addColumn("u_complaintquantity",DataSet.STRING);
			}
			if(!dsPrimary.isValidColumn("u_returnedquantity")){
				dsPrimary.addColumn("u_returnedquantity",DataSet.STRING);
			}
			for (int i = 0; i < dsPrimary.getRowCount(); i++) {
				String sOldLinkKeyId1 = getOldPrimaryValue(dsPrimary, i, "u_linkkeyid1");
				String sLinkKeyId1 = dsPrimary.getValue(i, "u_linkkeyid1", "");

				if(sLinkKeyId1.length() > 0
						&& !sLinkKeyId1.equals(sOldLinkKeyId1)
						&& dsPrimary.getValue(i, "u_linksdcid", "").length() == 0){
					dsPrimary.setString(i, "u_linksdcid", "Batch");
				}
			}
		}
	}
	
	private void updateBatchInfoQualityQN(DataSet dsPrimary, DataSet dsBeforeEditImage) {
		Logger.logInfo(this.getClass().getSimpleName(), "Methode updateBatchInfoQualityQN START");
		if(dsPrimary.isValidColumn("u_linkkeyid1")){
			for(int i=0;i<dsPrimary.getRowCount();i++){
				if(!dsPrimary.getValue(i,"u_linkkeyid1","").equals(dsBeforeEditImage.getValue(i,"u_linkkeyid1",""))){
					StringBuffer sbSQL = new StringBuffer("");
					sbSQL.append("SELECT s_batchid, u_quantity from s_batch where s_batchid='").append(dsPrimary.getValue(i,"u_linkkeyid1","")).append("' ");
					DataSet dsBatch=this.getQueryProcessor().getSqlDataSet(sbSQL.toString());
					if(dsBatch.getRowCount()>0){
						if(dsPrimary.getValue(i,"u_complaintquantity","").equals("")&&!dsBatch.getValue(0,"u_quantity","").equals("")){
							dsPrimary.setString(i,"u_complaintquantity",dsBatch.getValue(0,"u_quantity"));
						}
						if(dsPrimary.getValue(i,"u_returnedquantity","").equals("")&&!dsBatch.getValue(0,"u_quantity","").equals("")){
							dsPrimary.setString(i,"u_returnedquantity",dsBatch.getValue(0,"u_quantity"));
						}
					}
				}
			}
		}
		Logger.logInfo(this.getClass().getSimpleName(), "Methode updateBatchInfoQualityQN END");
	}
	@Override
	public boolean requiresBeforeEditImage() {
		return true;
	}
	
	/**
	 * 
	 * @param dsPrimary
	 * @throws SapphireException
	 */
	public void sendMailWhenIncidentRejected(DataSet dsPrimary) throws SapphireException{
		Logger.logInfo("Method sendMailWhenIncidentRejected START"); 
		
		if(dsPrimary.isValidColumn("incidentstatus")){
			StringBuffer sbIncidentMsg;
			String sFrom = getConnectionProcessor().getConfigProperty("com.labvantage.sapphire.server.emailfromaddress");
			
			for(int i=0; i<dsPrimary.getRowCount(); i++){
				if(hasPrimaryValueChanged(dsPrimary, i, "incidentstatus")){
					String currentIndtStatus = dsPrimary.getValue(i, "incidentstatus", "");
					String currentIndtID = dsPrimary.getValue(i, "incidentid", "");
					
					if(currentIndtStatus.equals("Rejected")){
						StringBuffer sbSQL = new StringBuffer();
						sbSQL.append(" SELECT ic.incidentid AS incdtid, ic.u_incidentdescription AS incdtdesc, ic.createby, CONCAT(ap.approvalstep, ': ', ap.notes) AS msgItem ");
						sbSQL.append(" FROM incident ic JOIN sdiapprovalstep ap  ");
						sbSQL.append(" ON ap.sdcid='LV_Incdt' AND ic.incidentid=ap.keyid1 ");
						sbSQL.append(" AND keyid1='").append(currentIndtID).append("' ");
						
						DataSet dsApprovalInfo=qp.getSqlDataSet(sbSQL.toString());
						
						if(dsApprovalInfo.getRowCount() > 0){
							String sCreateBy = dsApprovalInfo.getValue(0, "createby", "");
							String sIncdDesc = dsApprovalInfo.getValue(0, "incdtdesc", "");
							
							sbSQL = new StringBuffer();
							sbSQL.append(" SELECT email ");
							sbSQL.append(" FROM sysuser  ");
							sbSQL.append(" WHERE sysuserid = '").append(sCreateBy).append("'");
							sbSQL.append(" AND email is not null ");
							
							DataSet dsCreateByEmail=qp.getSqlDataSet(sbSQL.toString());
							
							if(dsCreateByEmail.getRowCount() > 0){
								String sCreateByEmail = dsCreateByEmail.getValue(0, "email", "");
								
								sbIncidentMsg = new StringBuffer();
								
								for(int j=0; j<dsApprovalInfo.getRowCount(); j++){
									sbIncidentMsg.append(dsApprovalInfo.getValue(j, "msgItem", "")).append("\n");
								}
								
								StringBuffer sbSubject = new StringBuffer();
								sbSubject.append("Rejection of your Incident ");
								sbSubject.append(currentIndtID).append(": ").append(sIncdDesc);
								
								StringBuffer sbContent = new StringBuffer();
								sbContent.append("Your incident ").append(currentIndtID).append(" has been rejected.");
								sbContent.append("\n\n").append(sbIncidentMsg);
								
								PropertyList plProps = new PropertyList();
								plProps.setProperty("from", sFrom);
								plProps.setProperty("address", sCreateByEmail);
								plProps.setProperty("subject", sbSubject.toString());
								plProps.setProperty("message", sbContent.toString());
								
								this.getActionProcessor().processAction("SendMail", "1", plProps);
							}
						}
						
					}
				}
			}
			
		}
		
		Logger.logInfo("Method sendMailWhenIncidentRejected END");
	}
	/**
	 * When for an incident, the 'u_recommendation' field is changed, the field 'u_decisionby' is set by the current user id
	 * @param dsPrimary
	 * @throws SapphireException
	 */
	public void setDecisionByField(DataSet dsPrimary) throws SapphireException{
		Logger.logInfo("Method setDecisionByField START");
		String sCurrentUser = connectionInfo.getSysuserId();
		
		if(dsPrimary.isValidColumn("u_recommendation")){
			if(!dsPrimary.isValidColumn("u_decisionby")){
				dsPrimary.addColumn("u_recommendation", DataSet.STRING);
			}
			for(int i=0; i<dsPrimary.getRowCount(); i++){
				if(hasPrimaryValueChanged(dsPrimary, i, "u_recommendation")){
					dsPrimary.setValue(i, "u_decisionby", sCurrentUser);
				}
			}
		}
		Logger.logInfo("Method setDecisionByField END"); 
	}

	
	/**
	 * Update u_incidentdescription with the value "<Incidentid> - "
	 * @param dsPrimary
	 * @throws SapphireException
	 */
	public void setIncidentDescription(DataSet dsPrimary) throws SapphireException{
		Logger.logInfo("RULE INCIDENT","----------------- ACTION setIncidentDescription START ----------------");

		for(int i=0;i<dsPrimary.getRowCount();i++){
			String incidentID = dsPrimary.getString(i, "incidentID", "");
			if (incidentID.equals("")){
				Logger.logError("BUSINESS RULE INCIDENT", "No incident was retrieved from incident ID: "+incidentID);
			}else{
				String incidentDescription = dsPrimary.getString(i, "u_incidentdescription", "");
				Logger.logInfo("BUSINESS RULE INCIDENT","******CUSTOM INFO: Incident DESC = "+incidentDescription);
				String newIncidentDescription = "";

				if (!incidentDescription.startsWith(incidentID+"-"))
				{
					newIncidentDescription=new StringBuffer("").append(incidentID).append("-").append(incidentDescription).toString();
				}
				else
				{
					newIncidentDescription= incidentDescription;
				}
				dsPrimary.setString(i, "u_incidentdescription", newIncidentDescription);
			}
		}
		

		Logger.logInfo("RULE INCIDENT","----------------- ACTION setIncidentDescription END ----------------");
	}

	@Override
	public void postEdit( SDIData sdiData, PropertyList actionProps ) throws SapphireException{
		Logger.logInfo("Business rule LV_Incdt postEdit START");
		DataSet dsPrimary = sdiData.getDataset( SDIData.PRIMARY );

		for(int i=0;i<dsPrimary.getRowCount();i++)
		{

			//When Incident status or recommendation has been updated -> callNotification API
			if(hasPrimaryValueChanged( dsPrimary,i,"incidentstatus" ) || hasPrimaryValueChanged( dsPrimary,i,"u_recommendation" ))
			{

				PropertyList input = new PropertyList();
				input.setProperty(  "incidentId",dsPrimary.getColumnValues( "incidentid",";"));
				logger.info( "incidentId=" + dsPrimary.getColumnValues( "incidentid",";") );

				getActionProcessor().processAction( "CallNotification","1",input );


			}
		}

	}
}