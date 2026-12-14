package sapphire.custom.danoneworld.rules;

import java.util.ArrayList;
import java.util.HashMap;

import com.labvantage.opal.util.OpalUtil;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.action.AddSDI;
import sapphire.action.AddSDIAttachment;
import sapphire.action.BaseSDCRules;
import sapphire.action.DeleteSDI;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SDIData;
import sapphire.xml.PropertyList;


public class PilotRequest extends BaseSDCRules{


	private String trialTemplate = "";
	private String newTrialId = "";
	private String newInjectionRefId = "";
	private String newRequestId = "";

	public boolean requiresBeforeEditImage(){
		return true;
	}

	public void preAdd(SDIData sdidata, PropertyList propertylist)throws SapphireException{
		Logger.logInfo( this.getClass().getSimpleName(), "RULES preAdd PilotRequest START..." );


		DataSet dsPrimary = sdidata.getDataset("primary");
		Logger.logDebug( this.getClass().getSimpleName(), "dsPrimary :"+dsPrimary.getRowCount() );
		Logger.logDebug( this.getClass().getSimpleName(), dsPrimary );

		for(int i=0;i<dsPrimary.getRowCount();i++){

			dsPrimary.setValue(i,"status","Draft");
			dsPrimary.setValue(i,"pilotrequestsent","N");
			dsPrimary.setValue(i,"copyattachment","Y");
			

			String pilotRequestId = dsPrimary.getString(i, "u_pilotrequestid", "");
			String CADFlag = dsPrimary.getString(i, "cadflag", "");
			String CAEFlag = dsPrimary.getString(i, "caeflag", "");
			String injectionFlag = dsPrimary.getString(i, "injectionflag", "");
			String blowingFlag = dsPrimary.getString(i, "blowingflag", "");
			String capFlag = dsPrimary.getString(i, "capflag", "");
			String bottleFlag = dsPrimary.getString(i, "bottleflag", "");
			String palletFlag = dsPrimary.getString(i, "palletflag", "");
			String expeditionFlag = dsPrimary.getString(i, "expeditionflag", "");
			String sDescription = dsPrimary.getString( i, "pilotrequestdesc","" );
			String printing3dflag = dsPrimary.getString( i, "printing3dflag","" );

			if (CADFlag.equals("Y")) {
				addTrial(pilotRequestId, "CAD", propertylist,sDescription);
			}
			if (CAEFlag.equals("Y")) {
				addTrial(pilotRequestId, "CAE", propertylist,sDescription);
			}
			if (injectionFlag.equals("Y")) {
				addTrial(pilotRequestId, "InjctionTrial", propertylist,sDescription);
			}

			if(printing3dflag.equals("Y")){
				addTrial(pilotRequestId, "Printing3D", propertylist,sDescription);
			}

			if (blowingFlag.equals("Y")) {
				addTrial(pilotRequestId, "BlowingTrial", propertylist, sDescription);
			}

			if (capFlag.equals("Y")) {
				addTrial(pilotRequestId, "CapTrial", propertylist, sDescription);
			}

			if (bottleFlag.equals("Y")) {
				addTrial(pilotRequestId, "BottleTrial", propertylist,sDescription);
			}

			if (palletFlag.equals("Y")) {
				addTrial(pilotRequestId, "PalletTrial", propertylist,sDescription);
			}

			if (expeditionFlag.equals("Y")) {
				addTrial(pilotRequestId, "ExpeTrial", propertylist,sDescription);
			}

			if (propertylist.getProperty("auditactivity").equals("Copy")) {
				addAttachmentToPilotRequest(propertylist.getProperty("templatekeyid1"), pilotRequestId);
			}


		}

		Logger.logInfo( this.getClass().getSimpleName(), "RULES preAdd PilotRequest END" );

	}

	public void postAdd(SDIData sdiData, PropertyList actionProps) throws SapphireException {
		Logger.logDebug( this.getClass().getSimpleName(), "RULES postAdd on PilotRequest START..." );
		DataSet dsPrimary = sdiData.getDataset("primary");
		for (int i = 0; i < dsPrimary.getRowCount();i++) {
			boolean analysisRequest = "Y".equals(dsPrimary.getString(i, "analysisrequestflag"));
			if(analysisRequest){
				addAnalysisRequest(dsPrimary.getValue(i, "u_pilotrequestid"));

				if (actionProps.getProperty("auditactivity").equals("Copy")) {
					addSamplesAndDatasetsFromAnalysisRequest(actionProps.getProperty("templatekeyid1"), dsPrimary.getValue(i, "u_pilotrequestid"));
				}

			}
		}
		Logger.logDebug( this.getClass().getSimpleName(), "RULES postAdd on PilotRequest END" );
	}

	/**
	 * Add analysis request to the created PilotRequest. Default values used here are the same that if the request was created from the web page application.
	 * @param pilotRequestId the Pilot Request id to link with
	 * @throws ActionException
	 */
	private void addAnalysisRequest(String pilotRequestId) throws ActionException {
		Logger.logDebug( this.getClass().getSimpleName(), "Method addAnalysisRequest START..." );
		PropertyList pl = new PropertyList();
		pl.setProperty( AddSDI.PROPERTY_SDCID, "Request");
		pl.setProperty( AddSDI.PROPERTY_KEYID1, "(Auto)");
		pl.setProperty("priority", "Standard");
		pl.setProperty("requeststatus", "Initial");
		pl.setProperty("u_localtime", "n");
		pl.setProperty( "u_requester_contact", this.connectionInfo.getSysuserId());
		pl.setProperty( "u_recipient_site", "S-WW-5002");
		pl.setProperty( "u_initial_by", this.connectionInfo.getSysuserId());
		pl.setProperty( "u_requester_site", "W-FR-5008");
		pl.setProperty( "u_initial_date", "n");
		pl.setProperty( "u_workorder", "N");
		pl.setProperty( "createdt", "n");
		pl.setProperty( "u_category", "Service");
		pl.setProperty( "u_pilotrequestid", pilotRequestId);
		getActionProcessor().processAction( AddSDI.ID, AddSDI.VERSIONID, pl );

		newRequestId = pl.getProperty( AddSDI.RETURN_NEWKEYID1);

		Logger.logDebug( this.getClass().getSimpleName(), "Method addAnalysisRequest END" );

	}

	/**
	 *
	 * @param pilotRequestId; the PilotRequest
	 * @param sdc: Trial linked to the PilotRequest
	 * @param propertylist
	 * @throws ActionException
	 */

	private void addTrial(String pilotRequestId, String sdc, PropertyList propertylist, String sDescription) throws ActionException {
		Logger.logDebug( this.getClass().getSimpleName(), "Method addTrial START..." );
		StringBuilder sbSQL = new StringBuilder();
		PropertyList pl = new PropertyList();
		//add trial
		pl.setProperty(AddSDI.PROPERTY_SDCID, sdc);
		pl.setProperty("pilotrequestid", pilotRequestId);
		pl.setProperty("status", "Draft");
		pl.setProperty( "mailsent", "N" );
		if (propertylist.getProperty("auditactivity").equals("Copy")) {
			trialTemplate = propertylist.getProperty("templatekeyid1") + "-" + sdc.substring(0, 3).toUpperCase();
			pl.setProperty(AddSDI.PROPERTY_TEMPLATEID, trialTemplate);

		}

		if(sdc.equals( "PalletTrial")){
			pl.setProperty( "pallettrialdesc", sDescription );
			pl.setProperty( "requesttype", "Internal" );
			pl.setProperty( "unit", "mm" );
			pl.setProperty( "testof", "Pallets" );
		}
		if (sdc.equals( "BlowingTrial" )) {
			pl.setProperty( "blowingtrialdesc", sDescription );
		}
		if (sdc.equals( "CAD" )) {
			pl.setProperty( "caddesc", sDescription );
		}
		if (sdc.equals( "CAE" )) {
			pl.setProperty( "caedesc", sDescription );
		}
		if (sdc.equals( "BottleTrial" )) {
			pl.setProperty( "bottletrialdesc", sDescription );
		}
		if (sdc.equals( "CapTrial" )) {
			pl.setProperty( "captrialdesc", sDescription );
		}
		if (sdc.equals( "ExpeTrial" )) {
			pl.setProperty( "expetrialdesc", sDescription );
		}
		if (sdc.equals( "InjctionTrial" )) {
			pl.setProperty( "injctiontrialdesc", sDescription );
		}

		if (sdc.equals( "Printing3D" )) {
			pl.setProperty( "printing3ddesc", sDescription );
		}
		
		getActionProcessor().processAction( AddSDI.ID, AddSDI.VERSIONID, pl );

		newTrialId = pl.getProperty( AddSDI.RETURN_NEWKEYID1);

		if (propertylist.getProperty("auditactivity").equals("Copy")) {

			//InjectionRef & InjRfMaterial
			if (sdc.equals("InjctionTrial")) {
				sbSQL = new StringBuilder();
				sbSQL.append("select * ");
				sbSQL.append("from u_injectionref ir ");
				sbSQL.append("where ir.injctiontrialid = '").append(trialTemplate).append("'");
				DataSet dsInjectionRef = this.getQueryProcessor().getSqlDataSet(sbSQL.toString());
				Logger.logDebug( this.getClass().getSimpleName(), "dsInjectionRef :"+dsInjectionRef.getRowCount() );
				Logger.logDebug( this.getClass().getSimpleName(), dsInjectionRef );

				if (dsInjectionRef.getRowCount() > 0) {

					for (int i = 0; i < dsInjectionRef.getRowCount(); i++) {
						pl = new PropertyList();

						
						pl.setProperty( AddSDI.PROPERTY_SDCID, "InjectionRef");
						pl.setProperty( AddSDI.PROPERTY_TEMPLATEID, dsInjectionRef.getValue(i, "u_injectionrefid"));
						pl.setProperty("injctiontrialid", newTrialId);
						getActionProcessor().processAction( AddSDI.ID, AddSDI.VERSIONID, pl );
						newInjectionRefId = pl.getProperty( AddSDI.RETURN_NEWKEYID1);
						
						sbSQL = new StringBuilder();
						sbSQL.append( "select * " );
						sbSQL.append( "from u_injrfmaterial irm " );
						sbSQL.append( "where irm.injectionrefid = '" ).append( dsInjectionRef.getValue( i, "u_injectionrefid" ) ).append( "'" );
						DataSet dsInjectionRefMaterial = this.getQueryProcessor().getSqlDataSet( sbSQL.toString() );
						Logger.logDebug( this.getClass().getSimpleName(), "dsInjectionRefMaterial :"+dsInjectionRefMaterial.getRowCount() );
						Logger.logDebug( this.getClass().getSimpleName(), dsInjectionRefMaterial );

						if (dsInjectionRefMaterial.getRowCount() > 0) {
							for (int ii = 0; ii < dsInjectionRefMaterial.getRowCount(); ii++) {
								pl = new PropertyList();
								pl.setProperty( AddSDI.PROPERTY_SDCID, "InjRfMaterial");
								pl.setProperty( AddSDI.PROPERTY_TEMPLATEID, dsInjectionRefMaterial.getValue(ii, "u_injrfmaterialid"));
								pl.setProperty("injectionrefid", newInjectionRefId);
								getActionProcessor().processAction( AddSDI.ID, AddSDI.VERSIONID, pl );

							}
							
						}

					}

				}


			}

			//BlowingRef
			if (sdc.equals("BlowingTrial")) {
				sbSQL = new StringBuilder();
				sbSQL.append( "select * " );
				sbSQL.append( "from u_blowingref br " );
				sbSQL.append( "where br.blowingtrialid = '" ).append( trialTemplate ).append( "'" );
				DataSet dsBlowingRef = this.getQueryProcessor().getSqlDataSet( sbSQL.toString() );
				Logger.logDebug( this.getClass().getSimpleName(), "dsBlowingRef :" + dsBlowingRef.getRowCount() );
				Logger.logDebug( this.getClass().getSimpleName(), dsBlowingRef );

				if (dsBlowingRef.getRowCount() > 0) {

					for (int j = 0; j < dsBlowingRef.getRowCount(); j++) {

						pl = new PropertyList();
						pl = new PropertyList();
						pl.setProperty( AddSDI.PROPERTY_SDCID, "BlowingRef");
						pl.setProperty( AddSDI.PROPERTY_TEMPLATEID, dsBlowingRef.getValue(j, "u_blowingrefid"));
						pl.setProperty("blowingtrialid", newTrialId);
						getActionProcessor().processAction( AddSDI.ID, AddSDI.VERSIONID, pl );
						

					}

				}

			}

		}

		Logger.logDebug( this.getClass().getSimpleName(), "Method addTrial END" );

	}

	/**
	 *
	 * @param copyFrom: copy from this PilotRequest
	 * @param copyTo: the new PilotRequest
	 * @throws ActionException
	 */
	private void addAttachmentToPilotRequest(String copyFrom, String copyTo) throws ActionException {
		Logger.logDebug( this.getClass().getSimpleName(), "Method addAttachmentToPilotRequest START..." );
		StringBuilder sbSQL = new StringBuilder();
		sbSQL.append("select * ");
		sbSQL.append("from SDIAttachment ");
		sbSQL.append("where sdcid = 'PilotRequest' and keyid1 = '").append(copyFrom).append("'");
		DataSet dsAttach = this.getQueryProcessor().getSqlDataSet(sbSQL.toString());
		Logger.logDebug( this.getClass().getSimpleName(), "dsAttach :"+dsAttach.getRowCount() );
		Logger.logDebug( this.getClass().getSimpleName(), dsAttach );
		if (dsAttach.getRowCount() > 0) {

			for (int i = 0; i < dsAttach.getRowCount(); i++) {
				PropertyList pl = new PropertyList();
				pl.setProperty( AddSDIAttachment.PROPERTY_SDCID, "PilotRequest" );
				pl.setProperty( AddSDIAttachment.PROPERTY_KEYID1, copyTo );
				pl.setProperty( AddSDIAttachment.PROPERTY_FILENAME, dsAttach.getString( i, "filename" ) );
				pl.setProperty( AddSDIAttachment.PROPERTY_TYPE, "R" );
				pl.setProperty( AddSDIAttachment.PROPERTY_DESCRIPTION, dsAttach.getString( i, "attachmentdesc" ) );
				pl.setProperty( "attachmentclass", dsAttach.getString( i, "attachmentclass" ) );
				getActionProcessor().processAction( AddSDIAttachment.ID, AddSDIAttachment.VERSIONID, pl );

			}



		}

		Logger.logDebug( this.getClass().getSimpleName(), "Method addAttachmentToPilotRequest END" );

	}

	/**
	 *
	 * @param //property
	 * @param pilotRequestId
	 * @throws ActionException
	 */
	private void addSamplesAndDatasetsFromAnalysisRequest(String copyFrom, String pilotRequestId) throws ActionException {
		Logger.logDebug( this.getClass().getSimpleName(), "Method addSamplesAndDatasetsFromAnalysisRequest START..." );

		//add samples
		StringBuilder sbSQL = new StringBuilder();
		sbSQL.append("select R.S_REQUESTID, S.S_SAMPLEID ");
		sbSQL.append("from s_request R ");
		sbSQL.append("left join u_pilotrequest pr on pr.u_pilotrequestid = r.u_pilotrequestid ");
		sbSQL.append("left join s_sample s on S.REQUESTID = R.S_REQUESTID ");
		sbSQL.append("where pr.u_pilotrequestid = '").append(copyFrom).append("'");
		DataSet dsSample = this.getQueryProcessor().getSqlDataSet(sbSQL.toString());
		Logger.logDebug( this.getClass().getSimpleName(), "dsSample :"+dsSample );
		Logger.logDebug( this.getClass().getSimpleName(), dsSample );
		Logger.logDebug( this.getClass().getSimpleName(), "newRequestId :"+newRequestId );

		if (dsSample.getRowCount() > 0) {

			for (int i = 0; i < dsSample.getRowCount(); i++) {
				PropertyList pl = new PropertyList();
				pl.setProperty( AddSDI.PROPERTY_SDCID, "Sample" );
				pl.setProperty( AddSDI.PROPERTY_TEMPLATEID, dsSample.getString( i, "S_SAMPLEID" ) );
				pl.setProperty( "requestid", newRequestId );
				getActionProcessor().processAction( AddSDI.ID, AddSDI.VERSIONID, pl );

			}

		}

		Logger.logDebug( this.getClass().getSimpleName(), "Method addSamplesAndDatasetsFromAnalysisRequest END" );

	}

	public void postEdit(SDIData sdidata, PropertyList propertylist)throws SapphireException{
		Logger.logInfo( this.getClass().getSimpleName(), "RULES postEdit on PilotRequest START..." );

		DataSet dsPrimary = sdidata.getDataset("primary");
		Logger.logDebug( this.getClass().getSimpleName(), "dsPrimary :"+dsPrimary.getRowCount() );
		Logger.logDebug( this.getClass().getSimpleName(), dsPrimary );

		DataSet dsPrimaryBefore = (getBeforeEditImage()).getDataset("primary");
		Logger.logDebug( this.getClass().getSimpleName(), "dsPrimaryBefore :"+dsPrimaryBefore.getRowCount() );
		Logger.logDebug( this.getClass().getSimpleName(), dsPrimaryBefore );

		for(int i=0;i<dsPrimary.getRowCount();i++){

			String pilotRequestId = dsPrimary.getValue(i, "u_pilotrequestid", "");
			StringBuilder sbSQL = new StringBuilder();
			sbSQL.append("select pr.cadflag, pr.caeflag, pr.pilotrequestsent, pr.injectionflag, pr.blowingflag, ");
			sbSQL.append("pr.capflag, pr.palletflag, pr.bottleflag, pr.expeditionflag ");
			sbSQL.append("  from u_pilotrequest pr  ");
			sbSQL.append("  left join u_injctiontrial inj on inj.pilotrequestid = pr.u_pilotrequestid ");
			sbSQL.append("  left join u_blowingtrial blo on blo.pilotrequestid = pr.u_pilotrequestid ");
			sbSQL.append("  left join u_captrial cap on cap.pilotrequestid = pr.u_pilotrequestid ");
			sbSQL.append("  left join u_bottletrial bot on bot.pilotrequestid = pr.u_pilotrequestid ");
			sbSQL.append("  left join u_pallettrial pal on pal.pilotrequestid = pr.u_pilotrequestid ");
			sbSQL.append("  left join u_cad cd on cd.pilotrequestid = pr.u_pilotrequestid ");
			sbSQL.append("  left join u_cae ce on ce.pilotrequestid = pr.u_pilotrequestid ");
			sbSQL.append("  left join u_expetrial expe on expe.pilotrequestid = pr.u_pilotrequestid ");
			sbSQL.append(" where pr.u_pilotrequestid = '").append(pilotRequestId).append("' ");
			DataSet dsPilotRequestWorkFlow = this.getQueryProcessor().getSqlDataSet(sbSQL.toString());
			Logger.logDebug( this.getClass().getSimpleName(), "dsPilotRequestWorkFlow :"+dsPilotRequestWorkFlow.getRowCount() );
			Logger.logDebug( this.getClass().getSimpleName(), dsPilotRequestWorkFlow );
			if (dsPilotRequestWorkFlow.getRowCount() > 0) {
				HashMap<String, String> hmFilter = new HashMap<>();
				hmFilter.put( "u_pilotrequestid", pilotRequestId );
				DataSet dsPrimaryFilter = dsPrimary.getFilteredDataSet( hmFilter );
				Logger.logDebug( this.getClass().getSimpleName(), "dsPrimaryFilter :"+dsPrimaryFilter.getRowCount() );
				Logger.logDebug( this.getClass().getSimpleName(), dsPrimaryFilter );
				DataSet dsBeforeFilter = dsPrimaryBefore.getFilteredDataSet( hmFilter );
				Logger.logDebug( this.getClass().getSimpleName(), "dsPrimaryBefore :"+dsPrimaryBefore );
				Logger.logDebug( this.getClass().getSimpleName(), dsBeforeFilter );
				//delete trials that are unchecked
				checkTrialToDelete(dsPilotRequestWorkFlow, dsBeforeFilter, pilotRequestId);

				//add trials that are checked
				checkTrialToAdd(dsPrimaryFilter, dsBeforeFilter , pilotRequestId);

			}



		}

		String sSkipNextSync = propertylist.getProperty("skipnextsync") == null ? "" : (String) propertylist.getProperty("skipnextsync");
		Logger.logDebug( this.getClass().getSimpleName(), "sSkipNextSync :"+sSkipNextSync );

		if(!sSkipNextSync.equals("Y")){
			PropertyList pl = new PropertyList();
			pl.setProperty( "keyid1", OpalUtil.getUniqueValues(dsPrimary.getColumnValues("u_pilotrequestid", ";"), ";"));
			getActionProcessor().processAction( "SyncPilotRQSTStatus", "1", pl );
		}

		checkAnalysisRequestToDeleteOrAdd(dsPrimary);

		Logger.logInfo( this.getClass().getSimpleName(), "RULES postEdit on PilotRequest END" );
	}


	/**
	 * Delete request link to PilotRequest if the flag analysisrequestflag change to "N" or add an analysis request if the flag change to "Y"
	 * @param dsPrimary Primary DataSet
	 * @throws ActionException
	 */
	private void checkAnalysisRequestToDeleteOrAdd(DataSet dsPrimary) throws ActionException {
		Logger.logDebug( this.getClass().getSimpleName(), "Method checkAnalysisRequestToDeleteOrAdd START..." );

		if(dsPrimary.isValidColumn("analysisrequestflag")){
			ArrayList<String> alPilotRequest = new ArrayList<String>();
			for (int i = 0; i < dsPrimary.getRowCount(); i++) {
				if(hasPrimaryValueChanged(dsPrimary, i, "analysisrequestflag")){
					if("Y".equals(dsPrimary.getValue(i, "analysisrequestflag"))){
						addAnalysisRequest(dsPrimary.getValue(i, "u_pilotrequestid"));
					}
					else if("N".equals(dsPrimary.getValue(i, "analysisrequestflag"))){
						alPilotRequest.add(dsPrimary.getValue(i, "u_pilotrequestid"));

					}
				}
			}

			if (alPilotRequest.size() > 0) {
				StringBuilder sbSQL = new StringBuilder();
				sbSQL.append( "SELECT s_requestid " );
				sbSQL.append( "FROM s_request " );
				sbSQL.append( "WHERE u_pilotrequestid IN ('" ).append( OpalUtil.toDelimitedString( alPilotRequest, "','" ) ).append( "') " );

				DataSet dsAnalysisRequest = getQueryProcessor().getSqlDataSet( sbSQL.toString() );
				Logger.logDebug( this.getClass().getSimpleName(), "dsAnalysisRequest :" + dsAnalysisRequest.getRowCount() );
				if (dsAnalysisRequest.getRowCount() > 0) {
					PropertyList pl = new PropertyList();
					pl.setProperty( "sdcid", "Request" );
					pl.setProperty( "keyid1", dsAnalysisRequest.getColumnValues( "s_requestid", ";" ) );
					getActionProcessor().processAction( "DeleteSDI", "1", pl );
				}

			}
		}
		Logger.logDebug( this.getClass().getSimpleName(), "Method checkAnalysisRequestToDeleteOrAdd END" );
	}


	/**
	 *
	 * @param dsPilotRequestWorkFlow
	 * @param pilotRequest
	 * @throws ActionException
	 */
	private void checkTrialToDelete(DataSet dsPilotRequestWorkFlow, DataSet dsBefore, String pilotRequest) throws ActionException {
		Logger.logDebug( this.getClass().getSimpleName(), "Method checkTrialToDelete START..." );

		if (dsPilotRequestWorkFlow.getValue(0, "INJECTIONFLAG","N").equals("N")
				&& !dsPilotRequestWorkFlow.getValue(0, "INJECTIONFLAG","N").equals(dsBefore.getValue(0, "INJECTIONFLAG","N"))) {
			deleteTrial("InjctionTrial", pilotRequest + "-INJ");
		}

		if (dsPilotRequestWorkFlow.getValue(0, "BLOWINGFLAG","N").equals("N")
				&& !dsPilotRequestWorkFlow.getValue(0, "BLOWINGFLAG","N").equals(dsBefore.getValue(0, "BLOWINGFLAG","N"))) {
			deleteTrial("BlowingTrial", pilotRequest + "-BLO");
		}
		if (dsPilotRequestWorkFlow.getValue(0, "CAPFLAG","N").equals("N")
				&& !dsPilotRequestWorkFlow.getValue(0, "CAPFLAG","N").equals(dsBefore.getValue(0, "CAPFLAG","N"))) {
			deleteTrial("CapTrial", pilotRequest + "-CAP");
		}
		if (dsPilotRequestWorkFlow.getValue(0, "CADFLAG","N").equals("N")
				&& !dsPilotRequestWorkFlow.getValue(0, "CADFLAG","N").equals(dsBefore.getValue(0, "CADFLAG","N"))) {
			deleteTrial("CAD", pilotRequest + "-CAD");
		}if (dsPilotRequestWorkFlow.getValue(0, "CAEFLAG","N").equals("N")
				&& !dsPilotRequestWorkFlow.getValue(0, "CAEFLAG","N").equals(dsBefore.getValue(0, "CAEFLAG","N"))) {
			deleteTrial("CAE", pilotRequest + "-CAE");
		}
		if (dsPilotRequestWorkFlow.getValue(0, "BOTTLEFLAG","N").equals("N")
				&& !dsPilotRequestWorkFlow.getValue(0, "BOTTLEFLAG","N").equals(dsBefore.getValue(0, "BOTTLEFLAG","N"))) {
			deleteTrial("BottleTrial", pilotRequest + "-BOT");
		}
		if (dsPilotRequestWorkFlow.getValue(0, "PALLETFLAG","N").equals("N")
				&& !dsPilotRequestWorkFlow.getValue(0, "PALLETFLAG","N").equals(dsBefore.getValue(0, "PALLETFLAG","N"))) {
			deleteTrial("PalletTrial", pilotRequest + "-PAL");
		}
		if (dsPilotRequestWorkFlow.getValue(0, "EXPEDITIONFLAG","N").equals("N")
				&& !dsPilotRequestWorkFlow.getValue(0, "EXPEDITIONFLAG","N").equals(dsBefore.getValue(0, "EXPEDITIONFLAG","N"))) {
			deleteTrial("ExpeTrial", pilotRequest + "-EXP");
		}
		Logger.logDebug( this.getClass().getSimpleName(), "Method checkTrialToDelete END" );
	}

	/**
	 *
	 * @param //dsPilotRequestBefore
	 * @param dsBefore
	 * @param pilotRequest
	 * @throws ActionException
	 */
	private void checkTrialToAdd(DataSet primary, DataSet dsBefore, String pilotRequest) throws ActionException {
		Logger.logDebug( this.getClass().getSimpleName(), "Method checkTrialToAdd START..." );
		Logger.logDebug( this.getClass().getSimpleName(), "primary :"+primary.getRowCount() );
		Logger.logDebug( this.getClass().getSimpleName(), primary );
		Logger.logDebug( this.getClass().getSimpleName(), "dsBefore :"+dsBefore.getRowCount() );
		Logger.logDebug( this.getClass().getSimpleName(), dsBefore );

		boolean bPilotRequestSent=false;
		String sDescription = "";
		if(primary.isValidColumn( "pilotrequestdesc" )){
			sDescription = primary.getString( 0, "pilotrequestdesc" ,"");
		}else{
			sDescription = dsBefore.getString( 0, "pilotrequestdesc", "" );
		}
		//For trial with 
		if (dsBefore.getValue(0, "PILOTREQUESTSENT").equals("Y"))  bPilotRequestSent=true;


		if (primary.getValue(0, "INJECTIONFLAG").equals("Y")
				&& !dsBefore.getValue(0, "INJECTIONFLAG").equals("Y")) {
			addTrialAfter("InjctionTrial", pilotRequest, bPilotRequestSent, sDescription,true);
		}

		if (primary.getValue(0, "BLOWINGFLAG").equals("Y")
				&& !dsBefore.getValue(0, "BLOWINGFLAG").equals("Y")) {
			addTrialAfter("BlowingTrial", pilotRequest, bPilotRequestSent,sDescription, true);
		}

		if (primary.getValue(0, "CAPFLAG").equals("Y")
				&& !dsBefore.getValue(0, "CAPFLAG").equals("Y")) {
			addTrialAfter("CapTrial", pilotRequest, bPilotRequestSent, sDescription, true);
		}

		if (primary.getValue(0, "BOTTLEFLAG").equals("Y")
				&& !dsBefore.getValue(0, "BOTTLEFLAG").equals("Y")) {

			addTrialAfter("BottleTrial", pilotRequest, bPilotRequestSent, sDescription, false);
		}
		if (primary.getValue(0, "CADFLAG").equals("Y")
				&& !dsBefore.getValue(0, "CADFLAG").equals("Y")) {
			addTrialAfter("CAD", pilotRequest, bPilotRequestSent, sDescription,true);
		}
		if (primary.getValue(0, "CAEFLAG").equals("Y")
				&& !dsBefore.getValue(0, "CAEFLAG").equals("Y")) {
			addTrialAfter("CAE", pilotRequest, bPilotRequestSent, sDescription,true);
		}

		if (primary.getValue(0, "PALLETFLAG").equals("Y")
				&& !dsBefore.getValue(0, "PALLETFLAG").equals("Y")) {
			addTrialAfter("PalletTrial", pilotRequest, bPilotRequestSent, sDescription, true);
		}

		if (primary.getValue(0, "EXPEDITIONFLAG").equals("Y")
				&& !dsBefore.getValue(0, "EXPEDITIONFLAG").equals("Y")) {
			addTrialAfter("ExpeTrial", pilotRequest, bPilotRequestSent, sDescription, true);
		}

		Logger.logDebug( this.getClass().getSimpleName(), "Method checkTrialToAdd START..." );
	}


	/**
	 *
	 * @param sdc
	 * @param keyid1
	 * @throws ActionException
	 */
	private void deleteTrial(String sdc, String keyid1) throws ActionException {
		Logger.logDebug( this.getClass().getSimpleName(), "Method deleteTrial START..." );
		Logger.logDebug( this.getClass().getSimpleName(), "sdc :"+sdc );
		Logger.logDebug( this.getClass().getSimpleName(), "keyid1 :"+keyid1 );

		String actionName = "deleteTrial";
		ActionBlock ab = new ActionBlock();
		ab.setAction(actionName, "DeleteSDI", "1");
		PropertyList pl = new PropertyList();
		pl.setProperty( DeleteSDI.PROPERTY_SDCID, sdc);
		pl.setProperty( DeleteSDI.PROPERTY_KEYID1, keyid1);
		getActionProcessor().processAction( DeleteSDI.ID, DeleteSDI.VERSIONID, pl );
		Logger.logDebug( this.getClass().getSimpleName(), "Method deleteTrial END" );
	}

	/**
	 *
	 * @param sdc
	 * @param pilotRequest
	 * @throws ActionException
	 */
	private void addTrialAfter(String sdc, String pilotRequest, boolean bPilotRequestSent, String sDescription, boolean bRequireDataPopulated) throws ActionException {
		Logger.logDebug( this.getClass().getSimpleName(), "Method addTrialAfter START..." );
		Logger.logDebug( this.getClass().getSimpleName(), "sdc :"+sdc );
		Logger.logDebug( this.getClass().getSimpleName(), "keyid1 :"+pilotRequest );

		String trialStatus="";
		if (bPilotRequestSent){				
			if (bRequireDataPopulated) trialStatus="Incomplete";//for trials that require data mandatory populated to pass to status "To Do" when Pilotrequest is sent.
			else trialStatus="To Do";//for trials that don't require data mandatory populated to pass to status "To Do" when Pilotrequest is sent.
		}
		else trialStatus="Draft";


		PropertyList pl = new PropertyList();
		pl.setProperty( AddSDI.PROPERTY_SDCID, sdc);
		pl.setProperty("pilotrequestid", pilotRequest);
		pl.setProperty("status", trialStatus);

		if(sdc.equals( "PalletTrial")){
			pl.setProperty( "pallettrialdesc", sDescription );
			pl.setProperty( "requesttype", "Internal" );
			pl.setProperty( "unit", "mm" );
			pl.setProperty( "testof", "Pallets" );
		}
		if (sdc.equals( "BlowingTrial" )) {
			pl.setProperty( "blowingtrialdesc", sDescription );
		}
		if (sdc.equals( "BottleTrial" )) {
			pl.setProperty( "bottletrialdesc", sDescription );
		}
		if (sdc.equals( "CapTrial" )) {
			pl.setProperty( "captrialdesc", sDescription );
		}
		if (sdc.equals( "CAD" )) {
			pl.setProperty( "caddesc", sDescription );
		}
		if (sdc.equals( "CAE" )) {
			pl.setProperty( "caedesc", sDescription );
		}
		if (sdc.equals( "ExpeTrial" )) {
			pl.setProperty( "expetrialdesc", sDescription );
		}
		if (sdc.equals( "InjctionTrial" )) {
			pl.setProperty( "injctiontrialdesc", sDescription );
		}
				
		getActionProcessor().processAction( AddSDI.ID, AddSDI.VERSIONID, pl );

		Logger.logDebug( this.getClass().getSimpleName(), "Method addTrialAfter START..." );
	}


}
