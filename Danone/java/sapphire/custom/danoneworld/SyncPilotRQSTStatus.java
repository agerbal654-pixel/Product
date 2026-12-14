package sapphire.custom.danoneworld;

import java.util.ArrayList;
import java.util.HashMap;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

/**
 * <p>Title:  Synchronize pilot request status</p>
 *
 * @version <BR>Company: SPLIMS
 * 			<BR>$Author: ddelautre $
 *          <BR>$Source: /extra/CVS/profserv/DanoneWorld/java/sapphire/custom/danoneworld/SyncPilotRQSTStatus.java,v $
 *          <BR>$version: 1.0 $
 *          <BR>$Date: 2021/08/04 14:08:49 $
 */
public class SyncPilotRQSTStatus extends BaseAction{

	private QueryProcessor qp;
	private ActionProcessor ap;

	private DataSet dsOnePilotRequestData;

	private String sClassName = this.getClass().getSimpleName();


	@SuppressWarnings("unchecked")
	public void processAction(PropertyList props) throws SapphireException{
		try{

			Logger.logInfo(sClassName, "Action SyncPilotRQSTStatus Start...");

			qp = this.getQueryProcessor();
			ap = this.getActionProcessor();

			String sPilotRequestIds = props.get("keyid1") == null ? "" : (String) props.get("keyid1");

			StringBuilder sbSql = new StringBuilder();
			sbSql.append(" select ");
			sbSql.append(" u_pilotrequest.u_pilotrequestid, ");
			sbSql.append(" u_pilotrequest.status pilotrequest_status, ");
			sbSql.append(" u_pilotrequest.pilotrequestsent, ");
			sbSql.append(" u_pilotrequest.injectionflag, ");
			sbSql.append(" u_pilotrequest.blowingflag, ");
			sbSql.append(" u_pilotrequest.capflag, ");
			sbSql.append(" u_pilotrequest.bottleflag, ");
			sbSql.append(" u_pilotrequest.palletflag, ");
			sbSql.append(" u_pilotrequest.expeditionflag, ");
			
			sbSql.append(" u_pilotrequest.PILOTREQUESTDESC, ");
			sbSql.append(" u_pilotrequest.BRAND, ");
			sbSql.append(" u_pilotrequest.UDRIVECODE, ");
			sbSql.append(" u_pilotrequest.COUNTRY, ");
			sbSql.append(" u_pilotrequest.NECK, ");
			sbSql.append(" u_pilotrequest.neckcomment, ");
			sbSql.append(" u_pilotrequest.VOLUME, ");
			sbSql.append(" u_pilotrequest.WEIGHT, ");
			sbSql.append(" u_pilotrequest.TESTOBJECTIVE, ");
			sbSql.append(" u_pilotrequest.MATERIAL, ");

			sbSql.append(" u_injctiontrial.u_injctiontrialid, ");
			sbSql.append(" u_injctiontrial.status injctiontrial_status, ");
			sbSql.append(" u_injctiontrial.stackingreference, ");
			sbSql.append(" u_injctiontrial.stackingcomment, ");
			sbSql.append(" u_injctiontrial.packagingtype, ");

			sbSql.append(" u_blowingtrial.u_blowingtrialid, ");
			sbSql.append(" u_blowingtrial.status blowingtrial_status, ");

			sbSql.append(" u_captrial.u_captrialid, ");
			sbSql.append(" u_captrial.status captrial_status, ");

			sbSql.append(" u_bottletrial.u_bottletrialid, ");
			sbSql.append(" u_bottletrial.status bottletrial_status, ");

			sbSql.append(" u_pallettrial.u_pallettrialid, ");
			sbSql.append(" u_pallettrial.status pallettrial_status, ");

			sbSql.append(" u_expetrial.u_expetrialid, ");
			sbSql.append(" u_expetrial.status expetrial_status, ");

			sbSql.append(" s_request.s_requestid, ");
			sbSql.append(" (case  When s_request.requeststatus = 'Initial' then 'Draft' When s_request.requeststatus = 'Confirmed' then 'To Do' When s_request.requeststatus = 'InProgress' then 'In Progress' When s_request.requeststatus = 'Completed' then 'Completed' else s_request.requeststatus end) requeststatus  ");

			sbSql.append(" from u_pilotrequest ");

			sbSql.append(" left join u_injctiontrial on u_injctiontrial.pilotrequestid = u_pilotrequest.u_pilotrequestid ");
			sbSql.append(" left join u_blowingtrial on u_blowingtrial.pilotrequestid = u_pilotrequest.u_pilotrequestid ");
			sbSql.append(" left join u_captrial on u_captrial.pilotrequestid = u_pilotrequest.u_pilotrequestid ");
			sbSql.append(" left join u_bottletrial on u_bottletrial.pilotrequestid = u_pilotrequest.u_pilotrequestid ");
			sbSql.append(" left join u_pallettrial on u_pallettrial.pilotrequestid = u_pilotrequest.u_pilotrequestid ");
			sbSql.append(" left join u_expetrial on u_expetrial.pilotrequestid = u_pilotrequest.u_pilotrequestid ");
			sbSql.append(" left join s_request on s_request.u_pilotrequestid = u_pilotrequest.u_pilotrequestid ");

			sbSql.append(" where u_pilotrequest.u_pilotrequestid in ('").append(sPilotRequestIds.replaceAll(";", "','")).append("') ");

			sbSql.append(" order by u_pilotrequest.u_pilotrequestid ");

			DataSet dsPilotRequestData = qp.getSqlDataSet(sbSql.toString());

			if(dsPilotRequestData.getRowCount() > 0){

			Logger.logInfo(sClassName,"********CUSTOM INFO : SyncPilotRQSTStatus.dsPilotRequestData : " +dsPilotRequestData.getRowCount());
			dsPilotRequestData.showData();

			ArrayList<DataSet> alAllPilotRequestData = dsPilotRequestData.getGroupedDataSets("u_pilotrequestid");

			for(int i = 0 ; i < alAllPilotRequestData.size() ; i++){

				String sNewPilotRequestStatus = "";

				dsOnePilotRequestData = alAllPilotRequestData.get(i);

				String sPilotRequestId = dsOnePilotRequestData.getValue(0, "u_pilotrequestid", "");
				String sPilotRequestStatus = dsOnePilotRequestData.getValue(0, "pilotrequest_status", "");
				String sPilotRequestSentFlag = dsOnePilotRequestData.getValue(0, "pilotrequestsent", "N");

				if(sPilotRequestSentFlag.equals("N")){
					sNewPilotRequestStatus = "Draft";
				}else{

					if(existAtLeastOneTrialWithStatus("Incomplete") && !existAtLeastOneTrialWithStatus("Completed") && !existAtLeastOneTrialWithStatus("In Progress")){
						sNewPilotRequestStatus = "Incomplete";
					}else{

						if(!existAtLeastOneTrialWithoutStatus("To Do") && existAtLeastOneTrialWithStatus("To Do")){
							sNewPilotRequestStatus = "To Do";
						}else{

							if(!existAtLeastOneTrialWithoutStatus("Completed") && existAtLeastOneTrialWithStatus("Completed")){
								sNewPilotRequestStatus = "Completed";
							}else{

								if(existAtLeastOneTrialWithStatus("In Progress") || existAtLeastOneTrialWithStatus("Completed")){
									sNewPilotRequestStatus = "In Progress";
								}
							}
						}
					}
				}

				Logger.logInfo(sClassName,"********CUSTOM INFO : Checking new status for pilot request : " +sPilotRequestId);
				Logger.logInfo(sClassName,"********CUSTOM INFO : Old status  : " +sPilotRequestStatus);
				Logger.logInfo(sClassName,"********CUSTOM INFO : New status : " +sNewPilotRequestStatus);
				
			
				if (sPilotRequestSentFlag.equals("Y")) {
					if (dsOnePilotRequestData.getValue(0, "PILOTREQUESTDESC","").equals("") ||
							dsOnePilotRequestData.getValue(0, "BRAND","").equals("") ||
							dsOnePilotRequestData.getValue(0, "UDRIVECODE","").equals("") ||
							dsOnePilotRequestData.getValue(0, "COUNTRY","").equals("") ||
							dsOnePilotRequestData.getValue(0, "VOLUME","").equals("") ||
							dsOnePilotRequestData.getValue(0, "WEIGHT","").equals("") ||
							dsOnePilotRequestData.getValue(0, "TESTOBJECTIVE","").equals("") ||
							dsOnePilotRequestData.getValue(0, "MATERIAL","").equals("") ||
							dsOnePilotRequestData.getValue(0, "NECK","").equals("") ||
							(dsOnePilotRequestData.getValue(0, "NECK","").equals("Other") && dsOnePilotRequestData.getValue(0, "neckcomment","").equals(""))
							
						) {
						
						sNewPilotRequestStatus = "Incomplete";
					}
				}
				
				Logger.logInfo(sClassName,"********CUSTOM INFO : New status after check: " +sNewPilotRequestStatus);

					if(!sNewPilotRequestStatus.equals("") && !sNewPilotRequestStatus.equals(sPilotRequestStatus)){

						ActionBlock ab = new ActionBlock();
						String ActionName = "EditPilotRequestStatus";
						ab.setAction(ActionName, "EditSDI", "1");
						ab.setActionProperty(ActionName, "sdcid","PilotRequest");
						ab.setActionProperty(ActionName, "keyid1", sPilotRequestId);
						ab.setActionProperty(ActionName, "status", sNewPilotRequestStatus);
						ab.setActionProperty(ActionName, "skipnextsync", "Y");
						ap.processActionBlock(ab);
					}
				

			}
		}
			Logger.logInfo(sClassName,"=================== END SyncPilotRQSTStatus ");

		}catch(Exception e) {
			Logger.logError((new StringBuilder("Exception - ").append(e.getMessage())).toString());
			throw new SapphireException((new StringBuffer("Exception - ").append(e.getMessage())).toString());
		}
	}

	private boolean existAtLeastOneTrialWithStatus(String status){

		Logger.logInfo(sClassName,"********CUSTOM INFO : START METHOD existAtLeastOneTrialWithStatus()... ");

		boolean returnvalue ;

		HashMap<String, String> hm1 = new HashMap<String, String>();
		hm1.put("injctiontrial_status", status);

		HashMap<String, String> hm2 = new HashMap<String, String>();
		hm2.put("blowingtrial_status", status);

		HashMap<String, String> hm3 = new HashMap<String, String>();
		hm3.put("captrial_status", status);

		HashMap<String, String> hm4 = new HashMap<String, String>();
		hm4.put("bottletrial_status", status);

		HashMap<String, String> hm5 = new HashMap<String, String>();
		hm5.put("pallettrial_status", status);

		HashMap<String, String> hm6 = new HashMap<String, String>();
		hm6.put("expetrial_status", status);

		HashMap<String, String> hm7 = new HashMap<String, String>();
		hm7.put("requeststatus", status);

		if(dsOnePilotRequestData.findRow(hm1) != -1
				|| dsOnePilotRequestData.findRow(hm2) != -1
				|| dsOnePilotRequestData.findRow(hm3) != -1
				|| dsOnePilotRequestData.findRow(hm4) != -1
				|| dsOnePilotRequestData.findRow(hm5) != -1
				|| dsOnePilotRequestData.findRow(hm6) != -1
				|| dsOnePilotRequestData.findRow(hm7) != -1
		){
			returnvalue = true;
		}else
			returnvalue = false;

		Logger.logInfo(sClassName,"********CUSTOM INFO : exist at least one trial with status "+status+" ? : "+returnvalue);

		Logger.logInfo(sClassName,"********CUSTOM INFO : END METHOD existAtLeastOneTrialWithStatus(). ");

		return returnvalue;
	}

	private boolean existAtLeastOneTrialWithoutStatus(String status){

		Logger.logInfo(sClassName,"********CUSTOM INFO : START METHOD existAtLeastOneTrialWithOutStatus()... ");

		boolean returnvalue ;

		String sInjctionTrialId = dsOnePilotRequestData.getValue(0, "u_injctiontrialid", "");
		String sInjctionTrialStatus = dsOnePilotRequestData.getValue(0, "injctiontrial_status", "");

		String sBlowingTrialId = dsOnePilotRequestData.getValue(0, "u_blowingtrialid", "");
		String sBlowingTrialStatus = dsOnePilotRequestData.getValue(0, "blowingtrial_status", "");

		String sCapTrialId = dsOnePilotRequestData.getValue(0, "u_captrialid", "");
		String sCapTrialStatus = dsOnePilotRequestData.getValue(0, "captrial_status", "");

		String sBottleTrialId = dsOnePilotRequestData.getValue(0, "u_bottletrialid", "");
		String sBottleTrialStatus = dsOnePilotRequestData.getValue(0, "bottletrial_status", "");

		String sPalletTrialId = dsOnePilotRequestData.getValue(0, "u_pallettrialid", "");
		String sPalletTrialStatus = dsOnePilotRequestData.getValue(0, "pallettrial_status", "");

		String sExpeTrialId = dsOnePilotRequestData.getValue(0, "u_expetrialid", "");
		String sExpeTrialStatus = dsOnePilotRequestData.getValue(0, "expetrial_status", "");

		String sAnalysisRequestId = dsOnePilotRequestData.getValue(0, "s_requestid", "");
		String sAnalysisRequestStatus = dsOnePilotRequestData.getValue(0, "requeststatus", "");

		if((!sInjctionTrialId.equals("") && !sInjctionTrialStatus.equalsIgnoreCase(status))
				|| (!sBlowingTrialId.equals("") && !sBlowingTrialStatus.equalsIgnoreCase(status))
				|| (!sCapTrialId.equals("") && !sCapTrialStatus.equalsIgnoreCase(status))
				|| (!sBottleTrialId.equals("") && !sBottleTrialStatus.equalsIgnoreCase(status))
				|| (!sPalletTrialId.equals("") && !sPalletTrialStatus.equalsIgnoreCase(status))
				|| (!sExpeTrialId.equals("") && !sExpeTrialStatus.equalsIgnoreCase(status))
				|| (!sAnalysisRequestId.equals("") && !sAnalysisRequestStatus.equalsIgnoreCase(status))
		){
			returnvalue = true;
		}else
			returnvalue = false;

		Logger.logInfo(sClassName,"********CUSTOM INFO : exist at least one trial without status "+status+" ? : "+returnvalue);

		Logger.logInfo(sClassName,"********CUSTOM INFO : END METHOD existAtLeastOneTrialWithOutStatus(). ");

		return returnvalue;
	}

}
