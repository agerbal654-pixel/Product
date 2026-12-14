package sapphire.custom.danoneworld.rules;

import java.util.ArrayList;
import java.util.HashMap;

import com.labvantage.opal.util.OpalUtil;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseSDCRules;
import sapphire.custom.danoneworld.util.CustomLogUtil;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SDIData;
import sapphire.xml.PropertyList;


public class Request extends BaseSDCRules{

	private ActionProcessor ap;
	private QueryProcessor qp;

	//PRE ADD BUSINESS RULE
	//Update securitydepartment at Request level with u_requester_site

	public void preAdd(SDIData sdidata, PropertyList propertylist)throws SapphireException{

		info("Business Rule preAdd on Request start...");
		info("Test Modification");
		qp = getQueryProcessor();

		DataSet dsPrimary = sdidata.getDataset("primary");
		info("dsPrimary");
		dsPrimary.showData();

		for(int i=0;i<dsPrimary.getRowCount();i++){

			//Shiva FRS_02
			String u_type = dsPrimary.getString(i, "u_type", "");
			if (!u_type.isEmpty())
				continue;

			String sRequestStatus = dsPrimary.getString(i, "requeststatus", "");

			//Workaround Mantis 21547 & 21509
			if (sRequestStatus.equals("Draft")) {
				if(!dsPrimary.isValidColumn("u_category") || (dsPrimary.isValidColumn("u_category") && dsPrimary.getValue(i, "u_category", "").equals("")) )
					dsPrimary.setValue(i, "requeststatus", "InProgress");
				else if (dsPrimary.isValidColumn("u_category") && !dsPrimary.getValue(i, "u_category", "").equals(""))
					dsPrimary.setValue(i, "requeststatus", "Confirmed");
			}

			String sRequesterContact = dsPrimary.getString(i, "u_requester_contact", "");
			String sRecipientSite = dsPrimary.getString(i, "u_recipient_site", "");

			DataSet dsRequesterInfo = qp.getSqlDataSet(
					new StringBuilder("SELECT u_site, u_user_cbu ")
							.append("FROM sysuser ")
							.append("WHERE sysuserid = '").append(sRequesterContact).append("' ").toString());
			info("dsRequesterInfo");
			dsRequesterInfo.showData();

			String sRequesterSite = dsRequesterInfo.getValue(0, "u_site", "");
			String sRequesterCBU = dsRequesterInfo.getValue(0, "u_user_cbu", "");

			/*---------------- Modified by Marc Couture 7/06/2011 --------------------*/
			if(dsPrimary.getString(i, "u_requester_cbu", "").length()==0){
				dsPrimary.setString(i, "u_requester_cbu", sRequesterCBU);
			}
			/*---------------- End of modification -----------------------------------*/

			//dsPrimary.setString(i, "u_requester_cbu", sRequesterCBU); //Removed by Marc Couture 7/06/2011
			if(dsPrimary.getString(i, "u_requester_site", "").length()==0){//If planned Request (schedulled), u_requester_contact is null, but u_requester_site must be keeped.
				dsPrimary.setString(i, "u_requester_site", sRequesterSite);
			}
			dsPrimary.setString(i, "securitydepartment", sRequesterSite);

			if( sRequestStatus.equals("Confirmed") ){
				String sVirtualDept = "";

				if(sRequesterSite.equals(sRecipientSite)){//Condition add by RM on 16/11/09
					sVirtualDept = sRecipientSite;
				}
				else{

					DataSet dsVirtualDept = qp.getSqlDataSet(
							new StringBuilder("SELECT departmentid AS departmentid ")
									.append("FROM department ")
									.append("WHERE u_requestersite = '").append(sRequesterSite).append("' ")
									.append("AND u_recipientsite = '").append(sRecipientSite).append("' ").toString());
					info("dsVirtualDept");
					dsVirtualDept.showData();

					sVirtualDept = dsVirtualDept.getString(0, "departmentid", "");

				}

				if( sVirtualDept.equals("") ){
					info(new StringBuilder("Virtual department between ").append(sRequesterSite).append(" and ").append(sRecipientSite).append(" doesn't exist.").toString());
					throwError("ERROR", TYPE_VALIDATION, new StringBuilder("Virtual department between ").append(sRequesterSite).append(" and ").append(sRecipientSite).append(" doesn't exist.").toString());
					return;
				}

				if( !dsPrimary.isValidColumn("securitydepartment") )
					dsPrimary.addColumn("securitydepartment", DataSet.STRING);
				dsPrimary.setString(i, "securitydepartment", sVirtualDept);

			}
			else if(!dsPrimary.getValue(i, "templateflag", "").equals("Y"))
				dsPrimary.setValue(i, "u_initial_date", "N"); //-> To have the same date than createdt
		}


		checkNewRequestStatusToSet(dsPrimary);

	}

	@Override
	public void postAdd(SDIData sdiData, PropertyList actionProps) throws SapphireException {
		info("Method postAdd START");

		DataSet dsPrimary = sdiData.getDataset("primary");

		syncPilotRequestStatus(dsPrimary);

		info("Method postAdd END");
	}

	//PRE EDIT BUSINESS RULE

	private void syncPilotRequestStatus(DataSet dsPrimary) throws ActionException {
		info("Method syncPilotRequestStatus START");

		if(dsPrimary.isValidColumn("u_pilotrequestid")){
			PropertyList pl = new PropertyList();
			pl.setProperty("keyid1", dsPrimary.getColumnValues("u_pilotrequestid", ";"));
			getActionProcessor().processAction("SyncPilotRQSTStatus", "1", pl);
		}
		else info("No pilot request linked.");

		info("Method syncPilotRequestStatus END");
	}

	/**
	 * When a new Request is createdt and is linked to a pilot request (refered as analysis request), the status must be 'Confirmed' if the flag u_pilotrequest.pilotrequestsent = 'Y' otherwise, the status must be set to 'Initial'
	 * See DataMat specfications.
	 * @param dsPrimary Primary DataSet
	 */
	private void checkNewRequestStatusToSet(DataSet dsPrimary) {
		info("Method checkNewRequestStatusToSet START");

		if(dsPrimary.isValidColumn("u_pilotrequestid")){
			DataSet dsAnalysisRequest = new DataSet();
			for (int i = 0; i < dsPrimary.getRowCount(); i++) {
				if(dsPrimary.getValue(i, "u_pilotrequestid", "").length() > 0){
					dsAnalysisRequest.copyRow(dsPrimary, i, 1);
				}
			}
			if(dsAnalysisRequest.getRowCount() > 0){
				DataSet dsSentFlagInfo = getQueryProcessor().getSqlDataSet(new StringBuilder("SELECT u_pilotrequestid, pilotrequestsent FROM u_pilotrequest WHERE u_pilotrequestid in ('").append(dsAnalysisRequest.getColumnValues("u_pilotrequestid", "','")).append("') ").toString());
				debug("Pilot request sent for current analysis requests created : ", dsSentFlagInfo);
				HashMap<String, String> hmPilReqStatus = new HashMap<String, String>();

				for (int i = 0; i < dsSentFlagInfo.getRowCount(); i++) {
					hmPilReqStatus.put(dsSentFlagInfo.getValue(i, "u_pilotrequestid"), "Y".equals(dsSentFlagInfo.getValue(i, "pilotrequestsent")) ? "Confirmed" : "Initial");
				}

				for (int i = 0; i < dsPrimary.getRowCount(); i++) {
					if(dsPrimary.getValue(i, "u_pilotrequestid", "").length() > 0){
						dsPrimary.setString(i, "requeststatus", hmPilReqStatus.get(dsPrimary.getValue(i, "u_pilotrequestid")));
					}
				}
			}
		}

		info("Method checkNewRequestStatusToSet END");
	}

	public void preEdit(SDIData sdidata, PropertyList propertylist)throws SapphireException{

		info("Business Rule preEdit on Request start...");
		info("Test Modification");
		qp = getQueryProcessor();
		ap = getActionProcessor();

		DataSet dsPrimary = sdidata.getDataset("primary");
		info("dsPrimary");
		dsPrimary.showData();

		for(int i=0;i<dsPrimary.getRowCount();i++){

			String sRequestId = dsPrimary.getValue(i, "s_requestid", "");
			String sNewStatus = dsPrimary.getValue(i, "requeststatus", "");

			DataSet dsRequestInfo = qp.getSqlDataSet(
					new StringBuilder("SELECT u_recipient_site, u_requester_site, requeststatus AS requeststatus ")
							.append("FROM s_request ")
							.append("WHERE s_requestid = '").append(sRequestId).append("' ").toString());
			info("dsRequestInfo");
			dsRequestInfo.showData();

			String sRecipientSite = dsRequestInfo.getValue(0, "u_recipient_site", "");
			String sRequesterSite = dsRequestInfo.getValue(0, "u_requester_site", "");

			if( dsPrimary.isValidColumn("u_recipient_site") )
				sRecipientSite = dsPrimary.getString(i, "u_recipient_site", "");
			if( dsPrimary.isValidColumn("u_requester_site") )
				sRequesterSite = dsPrimary.getString(i, "u_requester_site", "");
			String sOldStatus = dsRequestInfo.getValue(0, "requeststatus");

			info("u_recipient_site",sRecipientSite);
			info("u_requester_site",sRequesterSite);
			info("sOldStatus",sOldStatus);
			info("sNewStatus",sNewStatus);

			if( sOldStatus.equals(sNewStatus) )
				continue;

			if( sNewStatus.equalsIgnoreCase("Closed") && !sOldStatus.equalsIgnoreCase("InProgress") && !sOldStatus.equalsIgnoreCase("Completed") ){
				throwError("ERROR", TYPE_VALIDATION, "Only Request at statut <cite>InProgress</cite> or <cite>Completed</cite> can be closed.<br>One or more selected request haven't these status.");
				return;
			}
			else if( sNewStatus.equalsIgnoreCase("Confirmed") && sRecipientSite.equals("")){
				throwError("ERROR", TYPE_VALIDATION, "The field <cite>Recipient Site</cite> of the selected request(s) must be fill in.");
				return;
			}

			//Update status of samples linked to the request

			if( ( sNewStatus.equalsIgnoreCase("Cancelled") && ( sOldStatus.equalsIgnoreCase("Initial") || sOldStatus.equalsIgnoreCase("Planned") ) )
					|| ( sNewStatus.equalsIgnoreCase("Confirmed") && ( sOldStatus.equalsIgnoreCase("Planned") || sOldStatus.equalsIgnoreCase("Initial") ) ) ){

				if( sNewStatus.equals("Confirmed") ){

					String sVirtualDept = "";

					if(sRequesterSite.equals(sRecipientSite)){//Condition add by RM on 16/11/09
						sVirtualDept = sRecipientSite;
					}
					else{
						//Get virtual lab
						DataSet dsVirtualDept = qp.getSqlDataSet(
								new StringBuilder("SELECT departmentid AS departmentid ")
										.append("FROM department ")
										.append("WHERE u_requestersite = '").append(sRequesterSite).append("' ")
										.append("AND u_recipientsite = '").append(sRecipientSite).append("' ").toString());
						info("dsVirtualDept");
						dsVirtualDept.showData();

						sVirtualDept = dsVirtualDept.getString(0, "departmentid", "");
					}
					if( sVirtualDept.equals("") ){
						info(new StringBuilder("Virtual department between ").append(sRequesterSite).append(" and ").append(sRecipientSite).append(" doesn't exist.").toString());
						throwError("ERROR", TYPE_VALIDATION, new StringBuilder("Virtual department between ").append(sRequesterSite).append(" and ").append(sRecipientSite).append(" doesn't exist.").toString());
						return;
					}

					DataSet dsSamples = qp.getSqlDataSet(
							new StringBuilder("SELECT s_sampleid  AS sampleid, samplestatus AS samplestatus ")
									.append("FROM s_sample ")
									.append("WHERE requestid = '").append(sRequestId).append("' ")
									.append("AND samplestatus IN ('Planned','Initial') ").toString());
					dsSamples.showData();

					ActionBlock ab = new ActionBlock();

					for(int j=0; j<dsSamples.getRowCount(); j++){

						String sActionName = new StringBuilder("editSample").append(j).toString();
						ab.setAction(sActionName, "EditSDI", "1");
						ab.setActionProperty(sActionName, "sdcid", "Sample");
						ab.setActionProperty(sActionName, "keyid1", dsSamples.getString(j, "sampleid", ""));
						ab.setActionProperty(sActionName, "samplestatus", "Initial");
						ab.setActionProperty(sActionName, "securitydepartment", sVirtualDept);

					}

					if( ab.getActionCount() != 0 )
						ap.processActionBlock(ab);

					if( !dsPrimary.isValidColumn("securitydepartment") )
						dsPrimary.addColumn("securitydepartment", DataSet.STRING);
					dsPrimary.setString(i, "securitydepartment", sVirtualDept);

				}

				else if( sNewStatus.equals("Cancelled") && sOldStatus.equalsIgnoreCase("Planned") ){

					DataSet dsSamples = qp.getSqlDataSet(
							new StringBuilder("SELECT s_sampleid  AS sampleid, samplestatus AS samplestatus ")
									.append("FROM s_sample ")
									.append("WHERE requestid = '").append(sRequestId).append("' ").toString());
					dsSamples.showData();

					ActionBlock ab = new ActionBlock();

					for(int j=0; j<dsSamples.getRowCount(); j++){

						String sActionName = new StringBuilder("editSample").append(j).toString();
						ab.setAction(sActionName, "EditSDI", "1");
						ab.setActionProperty(sActionName, "sdcid", "Sample");
						ab.setActionProperty(sActionName, "keyid1", dsSamples.getString(j, "sampleid", ""));
						ab.setActionProperty(sActionName, "samplestatus", "Cancelled");
						ab.setActionProperty(sActionName, "u_cancelled_date", "N");
						ab.setActionProperty(sActionName, "u_cancelled_by", connectionInfo.getSysuserId());

					}

					if( ab.getActionCount() != 0 )
						ap.processActionBlock(ab);

				}

			}

		}

		requestConfirmationRule(dsPrimary);

		info("dsPrimary");
		dsPrimary.showData();
		info("END Business Rule Request preEdit...");

	}

	@Override
	public void postEdit(SDIData sdiData, PropertyList actionProps) throws SapphireException {
		info("Method postEdit START");

		DataSet dsPrimary = sdiData.getDataset("primary");
		if(dsPrimary.isValidColumn("requeststatus")){
			ArrayList<String> alPilotToSync = new ArrayList<String>();
			DataSet dsBefore = getBeforeEditImage().getDataset("primary");
			for (int j = 0; j < dsPrimary.getRowCount(); j++) {
				if(dsBefore.getValue(j, "u_pilotrequestid", "").length() > 0
						&& hasPrimaryValueChanged(dsPrimary, j, "requeststatus") && !"Cancelled".equals(dsPrimary.getValue(j, "requeststatus"))){
					alPilotToSync.add(dsBefore.getValue(j, "u_pilotrequestid"));
				}
			}

			if(alPilotToSync.size() > 0){
				PropertyList pl = new PropertyList();
				pl.setProperty("SyncPilotRQSTStatus", "1");
				pl.setProperty("keyid1", OpalUtil.toDelimitedString(alPilotToSync, ";"));
				getActionProcessor().processAction("SyncPilotRQSTStatus", "1", pl);
			}
		}

		info("Method postEdit END");
	}


	/**
	 * When a request status is updated to �Confirmed� 
	 * and if recipient site is a regional lab (organization with the type �Regional�), 
	 * update the �Review required flag� field (reviewrequiredflag) to �Y� 
	 * for all samples linked to the current request.
	 *
	 * See document : 190318_FDS_DANONE_BASTA_1.11.docx (FRS_50, Request Confirmation rule)
	 * @param dsPrimaryResquest
	 * @throws SapphireException
	 */
	public void requestConfirmationRule ( DataSet dsPrimaryResquest ) throws SapphireException {
		Logger.logInfo("Method requestConfirmationRule START");

		if(dsPrimaryResquest.isValidColumn( "requeststatus" )) {
			StringBuilder sbRequest = new StringBuilder("");
			String sRequestid = "";
			String sOldStatus = "";
			String sCurrentStatus = "";


			for (int i=0; i<dsPrimaryResquest.getRowCount(); i++) {

				sRequestid = dsPrimaryResquest.getValue(i, "s_requestid", "");
				sOldStatus = getOldPrimaryValue(dsPrimaryResquest, i, "requeststatus");
				sCurrentStatus = dsPrimaryResquest.getValue(i, "requeststatus", "");

				if (sCurrentStatus.equals("Confirmed") && !sOldStatus.equals(sCurrentStatus)) {
					sbRequest.append(dsPrimaryResquest.getValue(i, "s_requestid", "")).append(";");
				}
			}

			if(sbRequest.length() > 0) {
				sRequestid = sbRequest.substring(0, (sbRequest.lastIndexOf(";")));

				StringBuilder sbSQLSampleToUpdate = new StringBuilder("SELECT s_request.s_requestid,  ")
						.append("department.departmentid, department.u_type,  ")
						.append("s_sample.s_sampleid, s_sample.reviewrequiredflag ")
						.append("FROM s_request ")
						.append("JOIN department ON s_request.u_recipient_site = department.departmentid ")
						.append("AND department.u_type = 'Regional' ")
						.append("JOIN s_sample ON s_sample.requestid = s_request.s_requestid ")
						.append("WHERE s_request.s_requestid IN ('").append(sRequestid.replaceAll(";","','")).append("') ")
						.append("AND ISNULL(s_sample.reviewrequiredflag, 'N') != 'Y' ");

				DataSet sbSampleToUpdate = this.getQueryProcessor().getSqlDataSet(sbSQLSampleToUpdate.toString());

				Logger.logDebug( this.getClass().getSimpleName(), new StringBuffer("sbSampleToUpdate: ").append(sbSampleToUpdate.getRowCount()));
				Logger.logDebug( this.getClass().getSimpleName(), sbSampleToUpdate );

				if(sbSampleToUpdate.getRowCount() > 0) {
					String sSampleids = sbSampleToUpdate.getColumnValues("s_sampleid", ";");

					Logger.logInfo(new StringBuffer("Setting reviewrequiredflag to 'Y' of the following samples: ").append(sSampleids).toString());

					PropertyList plUpdateSamplereviewreqFlag = new PropertyList();
					plUpdateSamplereviewreqFlag.setProperty("sdcid", "Sample");
					plUpdateSamplereviewreqFlag.setProperty("keyid1", sSampleids);
					plUpdateSamplereviewreqFlag.setProperty("reviewrequiredflag", "Y");
					this.getActionProcessor().processAction("EditSDI", "1", plUpdateSamplereviewreqFlag);
				}
			}
		}
		Logger.logInfo("Method requestConfirmationRule END");
	}

	@Override
	public boolean requiresBeforeEditImage() {return true;}

	private final void info(String msg){
		logger.info(new StringBuilder("******* CUST-INFO : ").append(msg).toString());
	}

	private final void info(String title, String msg){
		logger.info(new StringBuilder("******* CUST-INFO : ").append(title).append(" = ").append(msg).toString());
	}

	private void debug(Object ...objects){
		CustomLogUtil.debug(this.getClass().getSimpleName(), objects);
	}
}