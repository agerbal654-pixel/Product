package sapphire.custom.danoneworld;

import java.io.File;

import com.labvantage.opal.util.OpalUtil;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.action.BaseAction;
import sapphire.action.EditSDI;
import sapphire.custom.danoneworld.util.CustomLogUtil;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.StringUtil;
import sapphire.xml.PropertyList;

/**
 * Projet Danone World
 *
 * <B>Description:</B>
 * Action for:
 * 1. updating the status of the PilotRequest and the status of the linked trials
 * 2. generating the diffrent trial reports
 * 3. sending an email notification about each linked trial
 *
 * Page: PilotRequestList
 *
 * @author Bader HAMIDOUCHE
 * <BR>SPLIMS LabVantage
 * @version SendRequest.java
 * <BR> Creation: 11/18/2014
 */

public class SendRequest extends BaseAction{


	private ActionProcessor ap = null;

	private boolean pilotRequestFlag;
	private ActionBlock abmail;
	private ActionBlock abreport;

	private StringBuilder fullFileName;

	public void processAction(PropertyList properties) throws SapphireException{

		Logger.logInfo(this.getClass().getSimpleName(),"ACTION SendRequest START...");

		String keyid1 = properties.getProperty("keyid1");
		String sConfirmSent= properties.getProperty("confirmsent","N");
		ap = this.getActionProcessor();
		keyid1 = OpalUtil.getUniqueValues(keyid1, ";");


		String [] sTabPilotRequestId = StringUtil.split(keyid1, ";");

		for (int i = 0; i < sTabPilotRequestId.length; i++) {
			boolean bCancelAndReplace = false;
			boolean bSendMail = true;
			pilotRequestFlag = false;
			fullFileName = new StringBuilder();
			abmail = new ActionBlock();
			abreport = new ActionBlock();

			String pilotRequest = sTabPilotRequestId[i];

			StringBuilder sqlPilotRequest = new StringBuilder("");
			sqlPilotRequest.append("select PR.PILOTREQUESTDESC, PR.BRAND, PR.UDRIVECODE, PR.COUNTRY, PR.NECK, PR.VOLUME, PR.WEIGHT, PR.TESTOBJECTIVE, PR.MATERIAL, ");
			sqlPilotRequest.append("PR.CADFLAG, PR.CAEFLAG, PR.INJECTIONFLAG, PR.PRINTING3DFLAG, PR.BLOWINGFLAG, PR.CAPFLAG, PR.BOTTLEFLAG, PR.PALLETFLAG, PR.EXPEDITIONFLAG, PR.neckcomment, PR.pilotrequestsent ");
			sqlPilotRequest.append("from u_pilotrequest PR ");
			sqlPilotRequest.append("where PR.U_PILOTREQUESTID = '").append(pilotRequest).append("' ");

			DataSet dsPilotRequest = this.getQueryProcessor().getSqlDataSet(sqlPilotRequest.toString());
			Logger.logDebug( this.getClass().getSimpleName(), "dsPilotRequest :"+dsPilotRequest.getRowCount() );
			Logger.logDebug( this.getClass().getSimpleName(), dsPilotRequest );

			String requestStatus = "";

			if (dsPilotRequest.getRowCount() > 0) {
				if(sConfirmSent.equals( "Y" ) && dsPilotRequest.getValue( 0, "pilotrequestsent", "N" ).equals( "Y" )){
					bCancelAndReplace = true;
				}
				if(sConfirmSent.equals( "N" ) && dsPilotRequest.getValue( 0, "pilotrequestsent", "N" ).equals( "Y" )){
					bSendMail  = false;
				}

				//update CAD status & send email notification
				if (dsPilotRequest.getValue(0, "CADFLAG").equals("Y")) {
					Logger.logInfo("-----------------Update CAD Status-------------------");
					updateTrialCAD(pilotRequest);
					sendEmailNotification(pilotRequest, "DRPC CAD_CAE", 10,bCancelAndReplace, bSendMail);
				}

				//update CAE status & send email notification
				if (dsPilotRequest.getValue(0, "CAEFLAG").equals("Y")) {
					Logger.logInfo("-----------------Update CAE Status-------------------");
					updateTrialCAE(pilotRequest);
					sendEmailNotification(pilotRequest, "DRPC CAD_CAE", 12,bCancelAndReplace, bSendMail);
				}


				//update Injection status & send email notification
				if (dsPilotRequest.getValue(0, "INJECTIONFLAG").equals("Y")) {
					Logger.logInfo("-----------------Update Injection Status-------------------");
					updateTrialInjection(pilotRequest);
					sendEmailNotification(pilotRequest, "DRPCInjection", 1,bCancelAndReplace, bSendMail);
				}

				//update Blowing status & send email notification
				if (dsPilotRequest.getValue(0, "BLOWINGFLAG").equals("Y")) {
					updateTrialBlowing(pilotRequest);
					sendEmailNotification(pilotRequest, "DRPCBlowing", 2, bCancelAndReplace,bSendMail);
				}

				//update Cap status & send email notification
				if (dsPilotRequest.getValue(0, "CAPFLAG").equals("Y")) {
					updateTrialCap(pilotRequest);
					sendEmailNotification(pilotRequest, "DRPCCap", 3, bCancelAndReplace, bSendMail);
				}

				//update Bottle status & send email notification
				if (dsPilotRequest.getValue(0, "BOTTLEFLAG").equals("Y")) {
					updateTrialBottle(pilotRequest);
					sendEmailNotification(pilotRequest, "DRPCBottle", 4, bCancelAndReplace, bSendMail);
				}

				//update Pallet status & send email notification
				if (dsPilotRequest.getValue(0, "PALLETFLAG").equals("Y")) {
					updateTrialPallet(pilotRequest);
					sendEmailNotification(pilotRequest, "DRPCFilling/Pallet", 5, bCancelAndReplace, bSendMail);
				}

				//update Expedition status & send email notification
				if (dsPilotRequest.getValue(0, "EXPEDITIONFLAG").equals("Y")) {
					updateTrialExpedition(pilotRequest);
					sendEmailNotification(pilotRequest, "DRPCExpedition", 6, bCancelAndReplace, bSendMail);
				}

				if (dsPilotRequest.getValue(0, "PRINTING3DFLAG").equals("Y")) {
					updateTrialPrinting3d(pilotRequest);
					sendEmailNotification(pilotRequest, "DRPC3DPrinting", 7, bCancelAndReplace, bSendMail);
				}

				if (pilotRequestFlag ||
						dsPilotRequest.getValue(0, "PILOTREQUESTDESC","").equals("") ||
						dsPilotRequest.getValue(0, "BRAND","").equals("") ||
						dsPilotRequest.getValue(0, "UDRIVECODE","").equals("") ||
						dsPilotRequest.getValue(0, "COUNTRY","").equals("") ||
						dsPilotRequest.getValue(0, "VOLUME","").equals("") ||
						dsPilotRequest.getValue(0, "WEIGHT","").equals("") ||
						dsPilotRequest.getValue(0, "TESTOBJECTIVE","").equals("") ||
						dsPilotRequest.getValue(0, "MATERIAL","").equals("") ||
						dsPilotRequest.getValue(0, "NECK","").equals("") ||
						(dsPilotRequest.getValue(0, "NECK","").equals("Other") && dsPilotRequest.getValue(0, "neckcomment","").equals(""))

				)	{

					requestStatus = "Incomplete";

				} else {
					requestStatus = "To Do";
				}

				//update PilotRequest status


				Logger.logDebug( this.getClass().getSimpleName(), "Update PilotRequest Status START..." );
				PropertyList pl = new PropertyList();
				pl.setProperty( EditSDI.PROPERTY_SDCID, "PilotRequest" );
				pl.setProperty( EditSDI.PROPERTY_KEYID1, pilotRequest );
				pl.setProperty( "status", requestStatus );
				pl.setProperty( "pilotrequestsent", "Y" );
				getActionProcessor().processAction( EditSDI.ID, EditSDI.VERSIONID, pl );

				Logger.logDebug( this.getClass().getSimpleName(), "Update PilotRequest Status END " );
				// if added for Mantis 0023513
				if ( bSendMail ) {
					Logger.logDebug( this.getClass().getSimpleName(), "Mail must be sent" );
					ap.processActionBlock(abreport);
					ap.processActionBlock(abmail);
				}

			}


		}

		updateRequest(properties);

		Logger.logInfo("-----------------FIN ACTION : SendRequest-------------------");

	}

	/**
	 * When pilot request is sent, related analysis request must be set to Initial without conditions...
	 * @param properties action properties
	 * @throws ActionException
	 */
	private void updateRequest(PropertyList properties) throws ActionException {
		info("Method updateRequest START");

		DataSet dsRequestToEdit = getQueryProcessor().getSqlDataSet(new StringBuilder("SELECT s_requestid FROM s_request WHERE u_pilotrequestid IN ('").append(properties.getProperty("keyid1").replaceAll(";", "','")).append("')").toString());

		if(dsRequestToEdit.getRowCount() > 0){
			PropertyList pl = new PropertyList();
			pl.setProperty("sdcid", "Request");
			pl.setProperty("keyid1", dsRequestToEdit.getColumnValues("s_requestid", ";"));
			pl.setProperty("requeststatus", "Confirmed");
			pl.setProperty("propsmatch", "Y");
			getActionProcessor().processAction("EditSDI", "1", pl);
		}
		info("Method updateRequest END");
	}

	/**
	 *
	 * @param request
	 * @throws ActionException
	 */
	private void updateTrialInjection(String request) throws ActionException {

		Logger.logInfo("-----------------DEBUT METHODE : updateTrialInjection-------------------");

		StringBuilder sbQuery = new StringBuilder();
		sbQuery.append( "SELECT u_injctiontrialid " );
		sbQuery.append( "FROM u_injctiontrial " );
		sbQuery.append( "WHERE pilotrequestid IN ('").append(request.replaceAll(";","','")).append("') ") ;
		DataSet dsTemp = this.getQueryProcessor().getSqlDataSet(sbQuery.toString());

		PropertyList pl = new PropertyList();
		pl.setProperty("keyid1", dsTemp.getColumnValues("u_injctiontrialid", ";"));
		pl.setProperty("forceupdate", "Y");//Need here because the action check the pilotrequestsent flag, but here, the pilot request is not still edited...
		getActionProcessor().processAction("SyncInjTrialStatus", "1", pl);

		Logger.logInfo("-----------------FIN METHODE : updateTrialInjection-------------------");
	}

	/**
	 *
	 * @param request
	 * @throws ActionException
	 */
	private void updateTrialBlowing(String request) throws ActionException {

		Logger.logInfo("-----------------DEBUT METHODE : updateTrialBlowing-------------------");

		ap = this.getActionProcessor();

		StringBuilder sqlBlowing = new StringBuilder("");
		sqlBlowing.append("select BLO.U_BLOWINGTRIALID, BLO.BLOWINGMACHINE, BLO.COLOR, BLO.BRIMFULLVOLUME, BLO.FILLINGLEVEL ");
		sqlBlowing.append("from u_blowingtrial BLO ");
		sqlBlowing.append("where BLO.PILOTREQUESTID = '").append(request).append("' and BLO.STATUS not in ('In Progress', 'Completed')");

		DataSet dsBlowing = this.getQueryProcessor().getSqlDataSet(sqlBlowing.toString());
		dsBlowing.showData();

		String blowingStatus = "";

		if (dsBlowing.getRowCount() > 0) {

			if (dsBlowing.getValue(0, "BLOWINGMACHINE").equals("") ||
					dsBlowing.getValue(0, "COLOR").equals("") ||
					dsBlowing.getValue(0, "BRIMFULLVOLUME").equals("") ||
					dsBlowing.getValue(0, "FILLINGLEVEL").equals("")) {

				blowingStatus = "Incomplete";
				pilotRequestFlag = true;

			} else {
				blowingStatus = "To Do";
			}

			String actionName = "updateBlowing";
			ActionBlock ab = new ActionBlock();
			ab.setAction(actionName, "EditSDI", "1");
			ab.setActionProperty(actionName,"sdcid", "BlowingTrial");
			ab.setActionProperty(actionName,"keyid1", dsBlowing.getValue(0, "U_BLOWINGTRIALID"));
			ab.setActionProperty(actionName,"status", blowingStatus);
			ap.processActionBlock(ab);

		}

		Logger.logInfo("-----------------FIN METHODE : updateTrialBlowing-------------------");

	}

	/**
	 *
	 * @param request
	 * @throws ActionException
	 */
	private void updateTrialCap(String request) throws ActionException {

		Logger.logInfo("-----------------DEBUT METHODE : updateTrialCap-------------------");

		ap = this.getActionProcessor();

		StringBuilder sqlCap = new StringBuilder("");
		sqlCap.append("select CAP.U_CAPTRIALID, CAP.CAPTYPE, CAP.SUPPLIER, CAP.OTHER, CAP.OTHERCOMMENT ");
		sqlCap.append("from u_CapTrial CAP ");
		sqlCap.append("where CAP.PILOTREQUESTID = '").append(request).append("' and CAP.STATUS not in ('In Progress', 'Completed')");

		DataSet dsCap = this.getQueryProcessor().getSqlDataSet(sqlCap.toString());
		dsCap.showData();

		String capStatus = "";

		if (dsCap.getRowCount() > 0) {

			if (dsCap.getValue(0, "CAPTYPE").equals("") ||
					dsCap.getValue(0, "SUPPLIER").equals("") ||
					(dsCap.getValue(0, "OTHER").equals("Y") &&
							dsCap.getValue(0, "OTHERCOMMENT").equals(""))) {

				capStatus = "Incomplete";
				pilotRequestFlag = true;

			} else {
				capStatus = "To Do";
			}

			String actionName = "updateCap";
			ActionBlock ab = new ActionBlock();
			ab.setAction(actionName, "EditSDI", "1");
			ab.setActionProperty(actionName,"sdcid", "CapTrial");
			ab.setActionProperty(actionName,"keyid1", dsCap.getValue(0, "U_CAPTRIALID"));
			ab.setActionProperty(actionName,"status", capStatus);
			ap.processActionBlock(ab);

		}

		Logger.logInfo("-----------------FIN METHODE : updateTrialCap-------------------");

	}

	/**
	 *
	 * @param request
	 * @throws ActionException
	 */
	private void updateTrialBottle(String request) throws ActionException {

		Logger.logInfo("-----------------DEBUT METHODE : updateTrialBottle-------------------");

		ap = this.getActionProcessor();

		StringBuilder sqlBottle = new StringBuilder("");
		sqlBottle.append("select BOT.U_BOTTLETRIALID ");
		sqlBottle.append("from u_BottleTrial BOT ");
		sqlBottle.append("where BOT.PILOTREQUESTID = '").append(request).append("' and BOT.STATUS not in ('In Progress', 'Completed')");

		DataSet dsBottle = this.getQueryProcessor().getSqlDataSet(sqlBottle.toString());
		dsBottle.showData();

		if (dsBottle.getRowCount() > 0) {

			String actionName = "updateBottle";
			ActionBlock ab = new ActionBlock();
			ab.setAction(actionName, "EditSDI", "1");
			ab.setActionProperty(actionName,"sdcid", "BottleTrial");
			ab.setActionProperty(actionName,"keyid1", dsBottle.getValue(0, "U_BOTTLETRIALID"));
			ab.setActionProperty(actionName,"status", "To Do");
			ap.processActionBlock(ab);

		}

		Logger.logInfo("-----------------FIN METHODE : updateTrialBottle-------------------");

	}

	/**
	 *
	 * @param request
	 * @throws ActionException
	 */
	private void updateTrialPallet(String request) throws ActionException {

		Logger.logInfo("-----------------DEBUT METHODE : updateTrialPallet-------------------");

		ap = this.getActionProcessor();

		StringBuilder sqlPallet = new StringBuilder("");
		sqlPallet.append("select PAL.U_PALLETTRIALID, PAL.THICKNESSWRAPPINGFILM, PAL.WIDTHWRAPPINGFILM, PAL.SHRINKWRAPFILM, ");
		sqlPallet.append("PAL.PALLETTYPETEST, PAL.CAPTYPE, PAL.REQUESTTYPE, PAL.FILLINGLEVEL, PAL.PALLETNUMBER ");
		sqlPallet.append("from u_PalletTrial PAL ");
		sqlPallet.append("where PAL.PILOTREQUESTID = '").append(request).append("' and PAL.STATUS not in ('In Progress', 'Completed')");

		DataSet dsPallet = this.getQueryProcessor().getSqlDataSet(sqlPallet.toString());
		dsPallet.showData();

		String palletStatus = "";

		if (dsPallet.getRowCount() > 0) {

			if ((dsPallet.getValue(0, "SHRINKWRAPFILM").equals("Y") &&
					(dsPallet.getValue(0, "THICKNESSWRAPPINGFILM").equals("") || dsPallet.getValue(0, "WIDTHWRAPPINGFILM").equals("")))
					|| dsPallet.getValue(0, "PALLETTYPETEST").equals("")
					|| dsPallet.getValue(0, "CAPTYPE").equals("")
					|| dsPallet.getValue(0, "REQUESTTYPE").equals("")
					|| dsPallet.getValue(0, "FILLINGLEVEL").equals("")
					|| dsPallet.getValue(0, "PALLETNUMBER").equals("")) {

				palletStatus = "Incomplete";
				pilotRequestFlag = true;

			} else {
				palletStatus = "To Do";
			}

			String actionName = "updateCap";
			ActionBlock ab = new ActionBlock();
			ab.setAction(actionName, "EditSDI", "1");
			ab.setActionProperty(actionName,"sdcid", "PalletTrial");
			ab.setActionProperty(actionName,"keyid1", dsPallet.getValue(0, "U_PALLETTRIALID"));
			ab.setActionProperty(actionName,"status", palletStatus);
			ap.processActionBlock(ab);

		}

		Logger.logInfo("-----------------FIN METHODE : updateTrialPallet-------------------");

	}

	/**
	 *
	 * @param request
	 * @throws ActionException
	 */
	private void updateTrialExpedition(String request) throws ActionException {

		Logger.logInfo("-----------------DEBUT METHODE : updateTrialPallet-------------------");

		ap = this.getActionProcessor();

		StringBuilder sqlExpedition = new StringBuilder("");
		sqlExpedition.append("select EX.U_EXPETRIALID, EX.CONTACTID ");
		sqlExpedition.append("from u_ExpeTrial EX ");
		sqlExpedition.append("where EX.PILOTREQUESTID = '").append(request).append("' and EX.STATUS not in ('In Progress', 'Completed')");

		DataSet dsExpedition = this.getQueryProcessor().getSqlDataSet(sqlExpedition.toString());
		dsExpedition.showData();

		String expeditionStatus = "";

		if (dsExpedition.getRowCount() > 0) {

			if (dsExpedition.getValue(0, "CONTACTID").equals("")) {

				expeditionStatus = "Incomplete";
				pilotRequestFlag = true;

			} else {
				expeditionStatus = "To Do";
			}

			String actionName = "updateExpedition";
			ActionBlock ab = new ActionBlock();
			ab.setAction(actionName, "EditSDI", "1");
			ab.setActionProperty(actionName,"sdcid", "ExpeTrial");
			ab.setActionProperty(actionName,"keyid1", dsExpedition.getValue(0, "U_EXPETRIALID"));
			ab.setActionProperty(actionName,"status", expeditionStatus);
			ap.processActionBlock(ab);

		}

		Logger.logInfo("-----------------FIN METHODE : updateTrialPallet-------------------");

	}

	/**
	 *
	 * @param request
	 * @throws ActionException
	 */
	private void updateTrialPrinting3d(String request) throws ActionException {

		Logger.logInfo("-----------------DEBUT METHODE : updateTrialPrinting3d-------------------");

		ap = this.getActionProcessor();

		StringBuilder sqlPrinting3d = new StringBuilder("");
		sqlPrinting3d.append("select P3D.U_PRINTING3DID, P3D.PRINTING3DMACHINE, P3D.NUMBEROFELEMENT, P3D.VOLUME ");
		sqlPrinting3d.append("from u_printing3d P3D ");
		sqlPrinting3d.append("where P3D.PILOTREQUESTID = '").append(request).append("' and P3D.STATUS not in ('In Progress', 'Completed')");

		DataSet dsPrinting3d = this.getQueryProcessor().getSqlDataSet(sqlPrinting3d.toString());
		dsPrinting3d.showData();

		String Printing3dStatus = "";

		if (dsPrinting3d.getRowCount() > 0) {

			if (dsPrinting3d.getValue(0, "PRINTING3DMACHINE").equals("") ||
					dsPrinting3d.getValue(0, "NUMBEROFELEMENT").equals("") ||
					dsPrinting3d.getValue(0, "VOLUME").equals("")) {

				Printing3dStatus = "Incomplete";
				pilotRequestFlag = true;

			} else {
				Printing3dStatus = "To Do";
			}

			String actionName = "updatePrinting3d";
			ActionBlock ab = new ActionBlock();
			ab.setAction(actionName, "EditSDI", "1");
			ab.setActionProperty(actionName,"sdcid", "Printing3D");
			ab.setActionProperty(actionName,"keyid1", dsPrinting3d.getValue(0, "U_PRINTING3DID"));
			ab.setActionProperty(actionName,"status", Printing3dStatus);
			ap.processActionBlock(ab);

		}

		Logger.logInfo("-----------------FIN METHODE : updateTrialPrinting3d-------------------");

	}

	/**
	 *
	 * @param request
	 * @throws ActionException
	 */
	private void updateTrialCAD(String request) throws ActionException {

		Logger.logInfo("-----------------DEBUT METHODE : updateTrialCAD-------------------");

		ap = this.getActionProcessor();

		StringBuilder sqlCad = new StringBuilder("");
		sqlCad.append("select U_CADID ");
		sqlCad.append("from u_cad ");
		sqlCad.append("where u_cad.PILOTREQUESTID = '").append(request).append("' and u_cad.STATUS not in ('In Progress', 'Completed')");

		DataSet dsCad = this.getQueryProcessor().getSqlDataSet(sqlCad.toString());
		dsCad.showData();

		if (dsCad.getRowCount() > 0) {

			String actionName = "updateCad";
			ActionBlock ab = new ActionBlock();
			ab.setAction(actionName, "EditSDI", "1");
			ab.setActionProperty(actionName,"sdcid", "CAD");
			ab.setActionProperty(actionName,"keyid1", dsCad.getValue(0, "U_CADID"));
			ab.setActionProperty(actionName,"status", "To Do");
			ap.processActionBlock(ab);

		}

		Logger.logInfo("-----------------FIN METHODE : updateTrialCAD-------------------");

	}

	/**
	 *
	 * @param request
	 * @throws ActionException
	 */
	private void updateTrialCAE(String request) throws ActionException {

		Logger.logInfo("-----------------DEBUT METHODE : updateTrialCAE-------------------");

		ap = this.getActionProcessor();

		StringBuilder sqlCae = new StringBuilder("");
		sqlCae.append("select U_CAEID ");
		sqlCae.append("from u_cae ");
		sqlCae.append("where u_cae.PILOTREQUESTID = '").append(request).append("' and u_cae.STATUS not in ('In Progress', 'Completed')");

		DataSet dsCae = this.getQueryProcessor().getSqlDataSet(sqlCae.toString());
		dsCae.showData();

		if (dsCae.getRowCount() > 0) {

			String actionName = "updateCae";
			ActionBlock ab = new ActionBlock();
			ab.setAction(actionName, "EditSDI", "1");
			ab.setActionProperty(actionName,"sdcid", "CAE");
			ab.setActionProperty(actionName,"keyid1", dsCae.getValue(0, "U_CAEID"));
			ab.setActionProperty(actionName,"status", "To Do");
			ap.processActionBlock(ab);

		}

		Logger.logInfo("-----------------FIN METHODE : updateTrialCAE-------------------");

	}

	/*
	 *
	 * @param request
	 * @param userProfile
	 * @throws SapphireException
	 */
	private void sendEmailNotification(String request, String userProfile, int type, boolean bCancelAndReplace, boolean bSendMail) throws SapphireException{
		Logger.logInfo( this.getClass().getSimpleName(), "Method sendEmailNotification START..." );
		if (bSendMail){
			Logger.logDebug( this.getClass().getSimpleName(), "Mail must send" );
			String adresses = "";
			String cc = "";

			// adresses
			StringBuilder sbQuery = new StringBuilder();
			sbQuery.append( "SELECT DISTINCT SU.EMAIL " );
			sbQuery.append( "FROM sysuser SU " );
			sbQuery.append( "JOIN SYSUSERROLE SUR on SUR.SYSUSERID = SU.SYSUSERID " );
			sbQuery.append( "WHERE SUR.ROLEID = '" ).append( userProfile ).append( "' and SU.EMAIL is not null " );
			DataSet dsAddress = this.getQueryProcessor().getSqlDataSet( sbQuery.toString() );
			Logger.logDebug( this.getClass().getSimpleName(), "dsAddress :" + dsAddress.getRowCount() );
			Logger.logDebug( this.getClass().getSimpleName(), dsAddress );

			adresses = dsAddress.getColumnValues( "EMAIL", ";" );
			Logger.logInfo( "adresses: " + adresses );

			// cc
			sbQuery = new StringBuilder();
			sbQuery.append( "SELECT DISTINCT SU.EMAIL AS CC " );
			sbQuery.append( "FROM sysuser SU " );
			sbQuery.append( "JOIN SYSUSERROLE SUR on SUR.SYSUSERID = SU.SYSUSERID " );
			sbQuery.append( "WHERE SUR.ROLEID = '" ).append( "DRPCPilotResponsible" ).append( "' and SU.EMAIL is not null  " );
			DataSet dsCC = this.getQueryProcessor().getSqlDataSet( sbQuery.toString() );
			Logger.logDebug( this.getClass().getSimpleName(), "dsCC :" + dsCC.getRowCount() );
			Logger.logDebug( this.getClass().getSimpleName(), dsCC );

			cc = dsCC.getColumnValues( "CC", ";" );
			Logger.logInfo( "cc: " + cc );

			// get the suitable trial subject and generate the suitable trial report
			StringBuilder stringBuilderSubject = new StringBuilder();

			if (userProfile.equals( "DRPCInjection" )) {
				stringBuilderSubject.append( "SELECT INJ.U_INJCTIONTRIALID AS trial, INJ.INJCTIONTRIALDESC AS description, INJ.STATUS AS status, pr.udrivecode  " );
				stringBuilderSubject.append( "FROM u_injctiontrial inj join u_pilotrequest pr on pr.u_pilotrequestid = inj.pilotrequestid " );
				stringBuilderSubject.append( "WHERE INJ.PILOTREQUESTID = '" ).append( request ).append( "' " );

				generateReport( "InjectionTrial", request + "-INJ", type );
			}

			if (userProfile.equals( "DRPCBlowing" )) {
				stringBuilderSubject.append( "SELECT BLO.U_BLOWINGTRIALID AS trial, BLO.BLOWINGTRIALDESC AS description, BLO.STATUS AS status, pr.udrivecode  " ).append( "FROM U_blowingtrial BLO join u_pilotrequest pr on pr.u_pilotrequestid = blo.pilotrequestid " ).append( "WHERE BLO.PILOTREQUESTID = '" ).append( request ).append( "' " );

				generateReport( "BlowingTrial", request + "-BLO", type );
			}

			if (userProfile.equals( "DRPCCap" )) {
				stringBuilderSubject.append( "SELECT CAP.U_CAPTRIALID AS trial, CAP.CAPTRIALDESC AS description, CAP.STATUS AS status, pr.udrivecode  " ).append( "FROM u_CapTrial CAP join u_pilotrequest pr on pr.u_pilotrequestid = cap.pilotrequestid " ).append( "WHERE CAP.PILOTREQUESTID = '" ).append( request ).append( "' " );

				generateReport( "CapTrial", request + "-CAP", type );
			}

			if (userProfile.equals( "DRPCBottle" )) {
				stringBuilderSubject.append( "SELECT BOT.U_BOTTLETRIALID AS trial, BOT.BOTTLETRIALDESC AS description, BOT.STATUS AS status, pr.udrivecode  " ).append( "FROM u_BottleTrial BOT join u_pilotrequest pr on pr.u_pilotrequestid = bot.pilotrequestid " ).append( "WHERE BOT.PILOTREQUESTID = '" ).append( request ).append( "' " );

				generateReport( "BottleTrial", request + "-BOT", type );
			}

			if (userProfile.equals( "DRPCFilling/Pallet" )) {
				stringBuilderSubject.append( "SELECT PAL.U_PALLETTRIALID AS trial, PAL.PALLETTRIALDESC AS description, PAL.STATUS AS status, pr.udrivecode  " ).append( "FROM u_PalletTrial PAL join u_pilotrequest pr on pr.u_pilotrequestid = pal.pilotrequestid " ).append( "WHERE PAL.PILOTREQUESTID = '" ).append( request ).append( "' " );

				generateReport( "PalletTrial", request + "-PAL", type );
			}

			if (userProfile.equals( "DRPCExpedition" )) {
				stringBuilderSubject.append( "SELECT EX.U_EXPETRIALID AS trial, EX.EXPETRIALDESC AS description, EX.STATUS AS status, pr.udrivecode  " ).append( "FROM u_ExpeTrial EX  join u_pilotrequest pr on pr.u_pilotrequestid = ex.pilotrequestid " ).append( "WHERE EX.PILOTREQUESTID = '" ).append( request ).append( "' " );

				generateReport( "ExpeditionTrial", request + "-EXP", type );
			}

			if (userProfile.equals( "DRPC3DPrinting" )) {
				stringBuilderSubject.append( "SELECT P3D.U_PRINTING3DID AS trial, P3D.PRINTING3DDESC AS description, P3D.STATUS AS status, pr.udrivecode  " ).append( "FROM u_printing3d P3D  join u_pilotrequest pr on pr.u_pilotrequestid = P3D.pilotrequestid " ).append( "WHERE P3D.PILOTREQUESTID = '" ).append( request ).append( "' " );

				generateReport( "Printing3dTrial", request + "-PRI", type );
			}

			if (userProfile.equals( "DRPC CAD_CAE" ) && type==10) {
				stringBuilderSubject.append( "SELECT CAD.U_CADID AS trial, CAD.CADDESC AS description, CAD.STATUS AS status, pr.udrivecode  " ).append( "FROM u_cad CAD  join u_pilotrequest pr on pr.u_pilotrequestid = CAD.pilotrequestid " ).append( "WHERE CAD.PILOTREQUESTID = '" ).append( request ).append( "' " );

				generateReport( "CadTrial", request + "-CAD", type );
			}

			if (userProfile.equals( "DRPC CAD_CAE" ) && type==12) {
				stringBuilderSubject.append( "SELECT CAE.U_CAEID AS trial, CAE.CAEDESC AS description, CAE.STATUS AS status, pr.udrivecode  " ).append( "FROM u_cae CAE  join u_pilotrequest pr on pr.u_pilotrequestid = CAE.pilotrequestid " ).append( "WHERE CAE.PILOTREQUESTID = '" ).append( request ).append( "' " );
				type++;
				generateReport( "CaeTrial", request + "-CAE", type );
			}



			DataSet dsSubject = this.getQueryProcessor().getSqlDataSet( stringBuilderSubject.toString() );
			Logger.logDebug( this.getClass().getSimpleName(), "dsSubject :" + dsSubject.getRowCount() );
			Logger.logDebug( this.getClass().getSimpleName(), dsSubject );

			if (dsSubject.getRowCount() > 0) {

				StringBuilder subject = new StringBuilder();
				if (bCancelAndReplace) {
					subject.append( "Annule et remplace " );
				}
				subject.append( dsSubject.getColumnValues( "udrivecode", ";" ) + " - " + dsSubject.getColumnValues( "trial", ";" ) + " - " + dsSubject.getColumnValues( "status", ";" ) );
				Logger.logDebug( this.getClass().getSimpleName(), "subject :" + subject.toString() );

				if (!adresses.equals( "" )) {
					// Get information about the PilotRequest selected
					sbQuery = new StringBuilder();
					sbQuery.append( "SELECT PR.BRAND, PR.TESTOBJECTIVE, PR.UDRIVECODE, SU.SYSUSERDESC " );
					sbQuery.append( "FROM u_pilotrequest PR " );
					sbQuery.append( "LEFT JOIN sysuser su on SU.SYSUSERID = PR.CREATEBY " );
					sbQuery.append( "WHERE PR.U_PILOTREQUESTID = '" ).append( request ).append( "' " );
					DataSet dsRequest = this.getQueryProcessor().getSqlDataSet( sbQuery.toString() );
					Logger.logDebug( this.getClass().getSimpleName(), "dsRequest :" + dsRequest.getRowCount() );
					Logger.logDebug( this.getClass().getSimpleName(), dsRequest );

					// Beginning of the message
					StringBuilder corps = new StringBuilder();
					corps.append( "Bonjour,\n\n" ).append( "Une nouvelle demande est arriv�e au titre de :\n" );
					corps.append( "Project : " ).append( dsRequest.getValue( 0, "UDRIVECODE" ) ).append( "\n");
					corps.append( "Description : " ).append( dsSubject.getValue( 0, "description" ) ).append( "\n");
					corps.append( "Brand : " ).append( dsRequest.getValue( 0, "BRAND" ) ).append( "\n");
					corps.append( "Trial Status : " ).append( dsSubject.getValue( 0, "status" ) ).append( "\n");
					corps.append( "Test Objective : " ).append( dsRequest.getValue( 0, "TESTOBJECTIVE" ) ).append( "\n");
					corps.append( "Pour plus d'infos, cf. le fichier joint." ).append( "\n\n");
					corps.append( "Cordialement," ).append( "\n" );
					corps.append( dsRequest.getValue( 0, "SYSUSERDESC" ) );

					String sSenderMail = this.getQueryProcessor().getSqlDataSet( new StringBuilder( "SELECT email FROM sysuser WHERE sysuserid='" ).append( connectionInfo.getSysuserId() ).append( "' " ).toString() ).getValue( 0, "email", "" );

					if (sSenderMail.length() == 0) {
						setError( new StringBuilder( "No Email address was found for " ).append( connectionInfo.getSysuserName() ).toString() );
						throw new SapphireException();
					}

					String ActionName = "SendEmail" + type;

					abmail.setAction( ActionName, "SendMail", "1" );
					abmail.setActionProperty( ActionName, "from", sSenderMail );
					abmail.setActionProperty( ActionName, "address", adresses );
					abmail.setActionProperty( ActionName, "cc", cc );
					abmail.setActionProperty( ActionName, "message", corps.toString() );
					abmail.setActionProperty( ActionName, "subject", subject.toString() );
					abmail.setActionProperty( ActionName, "filename", fullFileName.toString() );

				} else {
					setError( "E-mail notification", TYPE_FAILURE, "The emails of users having a " + userProfile + " profile are not filled!" );
				}

			}

		} else {
			Logger.logInfo("----- No email notification to send -----");
		}
		Logger.logInfo(this.getClass().getSimpleName(),"Method sendEmailNotification END");

	}

	/*
	 *
	 * @param reportId
	 * @param trial
	 * @return
	 * @throws SapphireException
	 */
	private void generateReport(String reportId, String trial, int type) throws SapphireException{

		Logger.logInfo("-----------------DEBUT METHODE : generateReport-------------------");

		ap = this.getActionProcessor();

		fullFileName = new StringBuilder("");
		StringBuilder sbQuery = new StringBuilder();
		sbQuery.append( "SELECT value, u_variablesid FROM u_variables WHERE u_variablesid = 'StockageRapport' " );
		DataSet dsReportPath = this.getQueryProcessor().getSqlDataSet(sbQuery.toString());
		dsReportPath.showData();

		String genPath = dsReportPath.getValue(0, "value", "");
		if(genPath.length() == 0) {
			throw new SapphireException(getTranslationProcessor().translate("Please, set variable GenerationPath."));
		}

		fullFileName.append(genPath).append(File.separator).append(reportId).append("_").append(trial).append(".pdf");

		String actionName = "GenerateReport"+type;


		abreport.setAction(actionName,"GenerateReport", "1");
		abreport.setActionProperty(actionName,"destination", "file");
		abreport.setActionProperty(actionName,"filename", fullFileName.toString());
		abreport.setActionProperty(actionName,"filetype", "PDF");
		abreport.setActionProperty(actionName,"reportid", reportId);
		abreport.setActionProperty(actionName,"reportversionid", "1");

		if (reportId.equals("BlowingTrial")) {
			abreport.setActionProperty(actionName,"blowingtrial", trial);
		}

		if (reportId.equals("CadTrial")) {
			abreport.setActionProperty(actionName,"cadtrial", trial);
		}

		if (reportId.equals("CaeTrial")) {
			abreport.setActionProperty(actionName,"caetrial", trial);
		}

		if (reportId.equals("InjectionTrial")) {
			abreport.setActionProperty(actionName,"injctiontrial", trial);
		}

		if (reportId.equals("CapTrial")) {
			abreport.setActionProperty(actionName,"captrial", trial);
		}

		if (reportId.equals("BottleTrial")) {
			abreport.setActionProperty(actionName,"bottletrial", trial);
		}

		if (reportId.equals("PalletTrial")) {
			abreport.setActionProperty(actionName,"pallettrial", trial);
		}

		if (reportId.equals("ExpeditionTrial")) {
			abreport.setActionProperty(actionName,"expetrial", trial);
		}
		if (reportId.equals("Printing3dTrial")) {
			abreport.setActionProperty(actionName,"printing3dtrial", trial);
		}
		
		//ap.processActionBlock(ab);

		Logger.logInfo("-----------------FIN METHODE : generateReport-------------------");

	}

	private void info(Object o){
		CustomLogUtil.info(this.getClass().getSimpleName(), o);
	}

}
