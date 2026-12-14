package sapphire.custom.danoneworld.rules;

import java.util.HashMap;

import com.labvantage.opal.util.OpalUtil;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseSDCRules;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SDIData;
import sapphire.xml.PropertyList;


public class CapTrial extends BaseSDCRules{

	private ActionProcessor ap;
	private QueryProcessor qp;

	public boolean requiresBeforeEditImage(){
		return true;
	}

	public void preEdit(SDIData sdidata, PropertyList propertylist)throws SapphireException{

		info("Business Rule preEdit on CapTrial start...");

		qp = getQueryProcessor();
		ap = getActionProcessor();

		DataSet dsPrimary = sdidata.getDataset("primary");
		info("dsPrimary");
		dsPrimary.showData();

		DataSet dsPrimaryBefore = (getBeforeEditImage()).getDataset("primary");

		dsPrimary.sort("u_captrialid");
		dsPrimaryBefore.sort("u_captrialid");

		extendPrimaryColumns(dsPrimary, "STATUS;HOMOLOGATION;CAPTYPE;SUPPLIER;OTHER;OTHERCOMMENT");

		StringBuilder sbSql = new StringBuilder();
		sbSql.append(" select ");
		sbSql.append(" pr.u_pilotrequestid, ");
		sbSql.append(" pr.status pilotrequest_status, ");
		sbSql.append(" pr.pilotrequestsent, ");
		sbSql.append(" ct.u_captrialid ");
		sbSql.append(" from u_pilotrequest pr ");
		sbSql.append(" join u_captrial ct on ct.pilotrequestid = pr.u_pilotrequestid ");
		sbSql.append(" where ct.u_captrialid in ('").append(dsPrimary.getColumnValues("u_captrialid","','")).append("') ");

		DataSet dsPilotRequestInfos = qp.getSqlDataSet(sbSql.toString());

		info("CapTrial.preEdit.dsPilotRequestInfos : " +dsPilotRequestInfos.getRowCount());
		dsPilotRequestInfos.showData();

		for(int i = 0 ; i < dsPrimary.getRowCount() ; i++){

			String sCapTrialId = dsPrimary.getValue(i, "u_captrialid", "");
			String sHomologation = dsPrimary.getValue(i, "homologation", "");
			String sCapType = dsPrimary.getValue(i, "captype", "");
			String sCapStatus = dsPrimary.getValue(i, "status", "");

			String sHomologationBefore = dsPrimaryBefore.getValue(i, "homologation", "");
			String sCapTypeBefore = dsPrimaryBefore.getValue(i, "captype", "");
			String sCapStatusBefore = dsPrimaryBefore.getValue(i, "status", "");

			if(!sHomologationBefore.equals(sHomologation) || !sCapTypeBefore.equals(sCapType)){

				if (!(sCapTypeBefore.equals("") && sCapType.equals(""))){
					StringBuilder sbSQL = new StringBuilder();
					sbSQL.append(" select CT.U_CAPTESTID, CT.CAPTESTDESC, CT.QUANTITY, CT.PROTOCOLNUMBER, ISNULL(CH.HOMOLOGATION,'N') as homologationflag, CH.CAPTYPE, ISNULL(CTT.U_CAPTRIALID, 'NULL') as captrialid, CTT.USERSEQUENCE ");
					sbSQL.append(" from U_CAPTEST CT ");
					sbSQL.append(" left join U_CAPTYPEHOMOLO CH on CH.U_CAPTESTID = CT.U_CAPTESTID ");
					sbSQL.append(" left join U_CAPTRIAL_TEST CTT on CTT.U_CAPTESTID = CT.U_CAPTESTID and CTT.U_CAPTRIALID = '").append(sCapTrialId).append("' ").append("and CH.CAPTYPE='").append(sCapTypeBefore).append("' ");
					sbSQL.append(" where CTT.U_CAPTRIALID = '").append(sCapTrialId).append("' ").append("or CH.CAPTYPE='").append(sCapType).append("' ");
					sbSQL.append(" order by CT.U_CAPTESTID ");
					DataSet dsCapTestTo = qp.getSqlDataSet(sbSQL.toString());

					info("********CUST INFO: dsCapTestToAddOrDelete ");
					dsCapTestTo.showData();

					HashMap<String, String> hmFilter = new HashMap<String, String>();
					DataSet dsCapTestToDelete = new DataSet();
					DataSet dsCapTestToN= new DataSet();
					DataSet dsCapTestToEdit= new DataSet();
					DataSet dsCapTestToAdd= new DataSet();
					DataSet dsCapTestToY= new DataSet();

					//Cas ou le cape type n'était pas renseigné (donc aucun captest de lié au captrial avant) et que c'est une homologation
					if (sCapTypeBefore.equalsIgnoreCase("") && sHomologation.equalsIgnoreCase("Homologation")) {

						info("********CUST INFO: cas ou le captype était nul avant ");
						hmFilter.clear();
						hmFilter.put("homologationflag", "Y");
						dsCapTestToAdd=dsCapTestTo.getFilteredDataSet(hmFilter);
						dsCapTestToAdd.setSequence(0, dsCapTestToAdd.getRowCount(), "usersequence",1);

					}
					//Cas ou le cape type était renseigné et qu'il devient vide donc aucun captest ne doit resté lié au captrial
					else if (sCapType.equalsIgnoreCase("")){

						info("********CUST INFO: cas ou le captype deviens nul ");
						dsCapTestToDelete=dsCapTestTo;

					}

					else if (!sCapTypeBefore.equals(sCapType)){
						info("********CUST INFO: cas ou les captype sont différents et non nul car les cas ou l'un des deux est nul sont normalement traité dans les conditions précédentes ");
						if (sHomologation.equalsIgnoreCase("Homologation")){
							info("********CUST INFO: cas ou l'homologation est à Homologation ");

							hmFilter.clear();
							hmFilter.put("homologationflag", "Y");
							dsCapTestToY= dsCapTestTo.getFilteredDataSet(hmFilter);

							hmFilter.clear();
							hmFilter.put("homologationflag", "N");
							hmFilter.put("captrialid", sCapTrialId);
							dsCapTestToDelete = dsCapTestTo.getFilteredDataSet(hmFilter);

							if (dsCapTestToY.getRowCount()>0){

								hmFilter.clear();
								hmFilter.put("captype", sCapTypeBefore);
								hmFilter.put("captrialid", sCapTrialId);
								dsCapTestToDelete.copyRow(dsCapTestToY.getFilteredDataSet(hmFilter), -1, 1);

								hmFilter.clear();
								hmFilter.put("captype", sCapType);
								DataSet dsCapTestToAddOrEdit=dsCapTestToY.getFilteredDataSet(hmFilter);
								if (dsCapTestToAddOrEdit.getRowCount()>0){

									dsCapTestToAddOrEdit.sort("u_captestid");
									dsCapTestToAddOrEdit.setSequence(0, dsCapTestToAddOrEdit.getRowCount(), "usersequence",1);

									hmFilter.clear();
									hmFilter.put("captrialid", sCapTrialId);
									dsCapTestToEdit=dsCapTestToAddOrEdit.getFilteredDataSet(hmFilter);

									hmFilter.clear();
									hmFilter.put("captrialid", "NULL");
									dsCapTestToAdd=dsCapTestToAddOrEdit.getFilteredDataSet(hmFilter);

								}
							}
						}
						else{
							info("********CUST INFO: cas ou l'homologation est à Expertise ");
							hmFilter.clear();
							hmFilter.put("homologationflag", "Y");
							hmFilter.put("captrialid", sCapTrialId);
							dsCapTestToDelete = dsCapTestTo.getFilteredDataSet(hmFilter);

							hmFilter.clear();
							hmFilter.put("homologationflag", "N");
							hmFilter.put("captrialid", sCapTrialId);
							dsCapTestToN = dsCapTestTo.getFilteredDataSet(hmFilter);

							//A revoir car supprime les lignes qui doivent être modifiées.
							if (dsCapTestToN.getRowCount()>0){
								hmFilter.clear();
								hmFilter.put("captype", sCapTypeBefore);
								dsCapTestToDelete.copyRow(dsCapTestToN.getFilteredDataSet(hmFilter), -1, 1);

								hmFilter.clear();
								hmFilter.put("captype", sCapType);
								dsCapTestToEdit=dsCapTestToN.getFilteredDataSet(hmFilter);
								if (dsCapTestToEdit.getRowCount()>0){
									dsCapTestToEdit.sort("usersequence,u_captestid");
									dsCapTestToEdit.setSequence(0, dsCapTestToEdit.getRowCount(), "usersequence",1);

								}
							}
						}
					}
					else if (sCapTypeBefore.equals(sCapType)){
						info("********CUST INFO: cas ou le captype sont égaux et non nul et que l'homologation à changée ");

						if (sHomologation.equalsIgnoreCase("Homologation")){
							info("********CUST INFO: cas ou l'homologation est à Homologation ");

							hmFilter.clear();
							hmFilter.put("homologationflag", "N");
							hmFilter.put("captrialid", sCapTrialId);
							dsCapTestToDelete= dsCapTestTo.getFilteredDataSet(hmFilter);

							hmFilter.clear();
							hmFilter.put("homologationflag", "Y");
							hmFilter.put("captype", sCapType);
							dsCapTestToY= dsCapTestTo.getFilteredDataSet(hmFilter);

							if (dsCapTestToY.getRowCount()>0){

								dsCapTestToY.sort("u_captestid");
								dsCapTestToY.setSequence(0, dsCapTestToY.getRowCount(), "usersequence",1);

								hmFilter.clear();
								hmFilter.put("captrialid", sCapTrialId);
								dsCapTestToEdit=dsCapTestToY.getFilteredDataSet(hmFilter);

								hmFilter.clear();
								hmFilter.put("captrialid", "NULL");
								dsCapTestToAdd=dsCapTestToY.getFilteredDataSet(hmFilter);

							}
						}
						else {
							info("********CUST INFO: cas ou l'homologation est à Expertise ");

							hmFilter.clear();
							hmFilter.put("homologationflag", "Y");
							hmFilter.put("captrialid", sCapTrialId);
							dsCapTestToDelete= dsCapTestTo.getFilteredDataSet(hmFilter);

							hmFilter.clear();
							hmFilter.put("captrialid", sCapTrialId);
							hmFilter.put("homologationflag", "N");
							dsCapTestToEdit=dsCapTestTo.getFilteredDataSet(hmFilter);
							dsCapTestToEdit.setSequence(0, dsCapTestToEdit.getRowCount(), "usersequence",1);


						}
					}

					if (dsCapTestToDelete.getRowCount()>0){

						ActionBlock ab = new ActionBlock();

						try{

							String ActionName = "DeleteCapTest";
							ab.setAction(ActionName, "DeleteSDIDetail", "1");
							ab.setActionProperty(ActionName,"sdcid", "CapTrial");
							ab.setActionProperty(ActionName,"keyid1",sCapTrialId);
							ab.setActionProperty(ActionName,"linkid","u_captrial_test_link");
							ab.setActionProperty(ActionName,"u_captestid", dsCapTestToDelete.getColumnValues("u_captestid", ";"));
							ap.processActionBlock(ab);

						} catch(ActionException ae){
							exception(ae);
						}

					}
					if (dsCapTestToAdd.getRowCount()>0){

						ActionBlock ab = new ActionBlock();

						try{

							String ActionName = "AddCapTest";
							ab.setAction(ActionName, "AddSDIDetail", "1");
							ab.setActionProperty(ActionName,"sdcid", "CapTrial");
							ab.setActionProperty(ActionName,"keyid1",sCapTrialId);
							ab.setActionProperty(ActionName,"linkid","u_captrial_test_link");
							ab.setActionProperty(ActionName,"u_captestid", dsCapTestToAdd.getColumnValues("u_captestid", ";"));
							ab.setActionProperty(ActionName,"quantity", dsCapTestToAdd.getColumnValues("quantity", ";"));
							ab.setActionProperty(ActionName,"usersequence", dsCapTestToAdd.getColumnValues("usersequence", ";"));
							ap.processActionBlock(ab);

						} catch(ActionException ae){
							exception(ae);
						}

					}
					if (dsCapTestToEdit.getRowCount()>0){

						ActionBlock ab = new ActionBlock();

						try{

							String ActionName = "EditCapTest";
							ab.setAction(ActionName, "EditSDIDetail", "1");
							ab.setActionProperty(ActionName,"sdcid", "CapTrial");
							ab.setActionProperty(ActionName,"keyid1",sCapTrialId);
							ab.setActionProperty(ActionName,"linkid","u_captrial_test_link");
							ab.setActionProperty(ActionName,"u_captestid", dsCapTestToEdit.getColumnValues("u_captestid", ";"));
							ab.setActionProperty(ActionName,"quantity", dsCapTestToEdit.getColumnValues("quantity", ";"));
							ab.setActionProperty(ActionName,"usersequence", dsCapTestToEdit.getColumnValues("usersequence", ";"));
							ap.processActionBlock(ab);

						} catch(ActionException ae){
							exception(ae);
						}
					}
				}
			}

			if(!(sCapStatus.equals("In Progress") || sCapStatus.equals("Completed") || sCapStatus.equals("Cancelled") )){

				String sCapSupplier = dsPrimary.getValue(i, "SUPPLIER", "");
				String sCapOther = dsPrimary.getValue(i, "OTHER", "");
				String sCapOtherComment = dsPrimary.getValue(i, "OTHERCOMMENT", "");

				HashMap<String, String> hm = new HashMap<String, String>();
				hm.put("u_captrialid", sCapTrialId);

				int findrow = dsPilotRequestInfos.findRow(hm);

				if(findrow != -1){

					String sPilotRequestSentFlag = dsPilotRequestInfos.getValue(findrow, "pilotrequestsent", "");

					//update the status of trial

					if (sPilotRequestSentFlag.equals("Y")) {

						String capNewStatus = "";

						if (sCapType.equals("") ||
								sCapSupplier.equals("") ||
								(sCapOther.equals("Y") &&
										sCapOtherComment.equals(""))){

							capNewStatus = "Incomplete";

						} else {
							capNewStatus = "To Do";
						}

						if(!capNewStatus.equals("")){
							info("New Status : " +capNewStatus);
							dsPrimary.setValue(i, "status", capNewStatus);
						}
					}
				}
			}
		}

		info("Business Rule preEdit on CapTrial end");

	}

	public void postEdit(SDIData sdiData, PropertyList actionProps)	throws SapphireException {

		info("Business Rule postEdit on CapTrial start...");

		qp = getQueryProcessor();
		ap = getActionProcessor();

		DataSet dsPrimary = sdiData.getDataset("primary");
		info("dsPrimary");
		dsPrimary.showData();

		DataSet dsPrimaryBefore = (getBeforeEditImage()).getDataset("primary");

		dsPrimary.sort("u_captrialid");
		dsPrimaryBefore.sort("u_captrialid");

		extendPrimaryColumns(dsPrimary, "status;pilotrequestid");

		String sPilotRequestListToSynchronize = "";

		for(int i = 0 ; i < dsPrimary.getRowCount() ; i++){

			String sPilotRequestId = dsPrimary.getValue(i, "pilotrequestid", "");

			String sStatus = dsPrimary.getValue(i, "status", "");
			String sStatusBefore = dsPrimaryBefore.getValue(i, "status", "");

			if(!sStatus.equals(sStatusBefore))
				sPilotRequestListToSynchronize = sPilotRequestListToSynchronize.equals("") ? sPilotRequestId : sPilotRequestListToSynchronize+";"+sPilotRequestId;

		}

		if(!sPilotRequestListToSynchronize.equals("")){

			sPilotRequestListToSynchronize = OpalUtil.getUniqueValues(sPilotRequestListToSynchronize, ";");

			ActionBlock ab = new ActionBlock();
			String ActionName = "SyncPilotRQSTStatus";
			ab.setAction(ActionName, "SyncPilotRQSTStatus", "1");
			ab.setActionProperty(ActionName, "keyid1", sPilotRequestListToSynchronize);
			ap.processActionBlock(ab);
		}

		info("Business Rule postEdit on CapTrial end.");

	}

	//valeur par défaut du champ 'homologation'
	public void preAdd(SDIData sdidata, PropertyList propertylist)throws SapphireException{

		info("Business Rule preAdd on CapTrial start...");

		qp = this.getQueryProcessor();
		ap = this.getActionProcessor();

		DataSet dsPrimary = sdidata.getDataset("primary");
		info("dsPrimary");
		dsPrimary.showData();

		if(!dsPrimary.isValidColumn("homologation")){
			dsPrimary.addColumn("homologation", DataSet.STRING);
			dsPrimary.setValue(0, "homologation", "Homologation");
		}


		info("Business Rule preAdd on CapTrial end");

	}

	/**
	 *
	 * @param capTrial
	 * @param capType
	 * @throws ActionException
	 */
	private void addTestsToPerform(String capTrial, String capType, int usersequence) throws ActionException {

		info("Method addTestsToPerform start...");

		StringBuilder sbSQL = new StringBuilder();
		sbSQL.append(" SELECT DISTINCT CT.U_CAPTESTID, CT.CAPTESTDESC, CT.QUANTITY, CT.PROTOCOLNUMBER ");
		sbSQL.append(" FROM U_CAPTEST CT ");
		sbSQL.append(" JOIN U_CAPTYPEHOMOLO CH ON CH.U_CAPTESTID = CT.U_CAPTESTID ");
		sbSQL.append(" WHERE CH.CAPTYPE = '").append(capType).append("' ");
		sbSQL.append(" AND CH.HOMOLOGATION = 'Y' ");
		sbSQL.append(" AND CH.U_CAPTESTID NOT IN (");
		sbSQL.append(" SELECT CTT.U_CAPTESTID  ");
		sbSQL.append(" FROM U_CAPTRIAL_TEST CTT ");
		sbSQL.append(" WHERE CTT.U_CAPTRIALID = '").append(capTrial).append("') ");

		DataSet dsCapTestToAdd = qp.getSqlDataSet(sbSQL.toString());

		info("********CUST INFO: dsCapTestToAdd ");
		dsCapTestToAdd.showData();

		ActionBlock ab = new ActionBlock();

		for (int i = 0 ; i < dsCapTestToAdd.getRowCount() ; i++) {

			try{

				String ActionName = "AddCapTest"+i;
				ab.setAction(ActionName, "AddSDIDetail", "1");
				ab.setActionProperty(ActionName,"sdcid", "CapTrial");
				ab.setActionProperty(ActionName,"keyid1",capTrial);
				ab.setActionProperty(ActionName,"linkid","u_captrial_test_link");
				ab.setActionProperty(ActionName,"u_captestid", dsCapTestToAdd.getValue(i, "U_CAPTESTID"));
				ab.setActionProperty(ActionName,"quantity", dsCapTestToAdd.getValue(i, "QUANTITY"));
				ab.setActionProperty(ActionName,"usersequence", Integer.toString(i+1+usersequence));

			} catch(ActionException ae){
				exception(ae);
			}
		}

		if(ab.getActionCount() > 0)
			ap.processActionBlock(ab);

		info("Method addTestsToPerform end...");

	}


	/**
	 *
	 * @param capTrial
	 * @param capType
	 * @throws ActionException
	 */
	private int deleteTestsToPerform(String capTrial, String capType, boolean flagHomologation) throws ActionException {

		info("Method deleteTestsToPerform start...");

		int usersequence=0;

		StringBuilder sbSql = new StringBuilder("");
		sbSql.append(" SELECT DISTINCT CT.U_CAPTESTID, CH.HOMOLOGATION ");
		sbSql.append(" FROM U_CAPTEST CT ");
		sbSql.append(" JOIN U_CAPTYPEHOMOLO CH ON CH.U_CAPTESTID = CT.U_CAPTESTID ");
		sbSql.append(" JOIN U_CAPTRIAL_TEST CTT ON CTT.U_CAPTESTID = CT.U_CAPTESTID ");
		sbSql.append(" WHERE CTT.U_CAPTRIALID = '").append(capTrial).append("' ");
		sbSql.append(" AND (CH.CAPTYPE != '").append(capType).append("' ");

		if (flagHomologation) {
			sbSql.append(" OR (CH.HOMOLOGATION is not null AND CH.HOMOLOGATION = 'Y')) ");
		} else {
			sbSql.append(" OR CH.HOMOLOGATION is null OR CH.HOMOLOGATION = 'N') ");
		}

		DataSet dsCapTestToRemove = qp.getSqlDataSet(sbSql.toString());

		info("********CUST INFO: dsCapTestToRemove ");
		dsCapTestToRemove.showData();

		ActionBlock ab = new ActionBlock();

		for (int i = 0; i < dsCapTestToRemove.getRowCount(); i++) {

			try{
				String ActionName = "DeleteCapTest"+i;
				ab.setAction(ActionName, "DeleteSDIDetail", "1");
				ab.setActionProperty(ActionName,"sdcid", "CapTrial");
				ab.setActionProperty(ActionName,"keyid1",capTrial);
				ab.setActionProperty(ActionName,"linkid","u_captrial_test_link");
				ab.setActionProperty(ActionName,"u_captestid", dsCapTestToRemove.getValue(i, "U_CAPTESTID"));

			} catch(ActionException ae){
				exception(ae);
			}
		}

		if(ab.getActionCount() > 0)
			ap.processActionBlock(ab);

		info("Method deleteTestsToPerform end...");

		return usersequence;

	}

	/**
	 * Extends primary columns
	 * @param primary : primary dataset
	 * @param columnlist : column list to add to primary (separated by semicolon)
	 * @throws SapphireException
	 */
	public void extendPrimaryColumns(DataSet primary, String columnlist)throws SapphireException{

		Logger.logInfo("******* CUST-INFO : extendPrimaryColumns start...");
		Logger.logInfo(new StringBuilder("Requested columns : ").append(columnlist).toString());

		DataSet dsPrimaryBefore = (getBeforeEditImage()).getDataset("primary");

		PropertyList props = this.getSdcProps();

		String keycolid1 = props.getProperty("keycolid1") == null ? "" : (String) props.getProperty("keycolid1");
		String keycolid2 = props.getProperty("keycolid2") == null ? "" : (String) props.getProperty("keycolid2");
		String keycolid3 = props.getProperty("keycolid3") == null ? "" : (String) props.getProperty("keycolid3");

		String tmpcolumnlist = "";

		for(int i = 0 ; i < columnlist.split(";").length ; i++){

			String sRequestedColumn = columnlist.split(";")[i].trim();

			if(dsPrimaryBefore.isValidColumn(sRequestedColumn))
				tmpcolumnlist = tmpcolumnlist.equals("") ? sRequestedColumn : tmpcolumnlist+";"+sRequestedColumn;
		}

		Logger.logInfo(new StringBuilder("Retained columns : ").append(tmpcolumnlist).toString());

		if(!tmpcolumnlist.equals("")){

			columnlist = tmpcolumnlist;

			for(int i = 0 ; i < columnlist.split(";").length ; i++){

				String sColumn = columnlist.split(";")[i];

				if(!primary.isValidColumn(sColumn)){

					primary.addColumn(sColumn, DataSet.STRING);

					for(int j = 0 ; j < primary.getRowCount() ; j++){

						HashMap<String, String> hm = new HashMap<String, String>();
						hm.put(keycolid1, primary.getValue(j, keycolid1, ""));
						if(!keycolid2.equals(""))
							hm.put(keycolid2, primary.getValue(j, keycolid2, ""));
						if(!keycolid3.equals(""))
							hm.put(keycolid3, primary.getValue(j, keycolid3, ""));

						int findrow = dsPrimaryBefore.findRow(hm);

						if(findrow != -1){

							primary.setValue(j, sColumn, dsPrimaryBefore.getValue(findrow, sColumn, ""));

						}
					}
				}
			}
		}

		Logger.logInfo("******* CUST-INFO : extendPrimaryColumns end.");
	}

	private final void info(String msg){
		logger.info(new StringBuilder("******* CUST-INFO : ").append(msg).toString());
	}

	private void exception(Exception e) {
		info(e.getMessage());
		e.printStackTrace();
	}

	public void preAddDetail(SDIData sdidata, PropertyList propertylist) throws SapphireException {

		Logger.logInfo("CapTest BUSINESS RULE", "Method preAdd on CapTest Start...");

		DataSet dsPrimary = sdidata.getDataset("u_captrial_test");
		String message=new String();

		for (int i=0;i<dsPrimary.getRowCount();i++){
			String testid=dsPrimary.getValue(i,"u_captestid","");
			String testidLower=dsPrimary.getValue(i,"u_captestid","").toLowerCase();

			if(testidLower.contains("other")){
				String capothertest=dsPrimary.getValue(i,"capothertest","vide");
				if (capothertest.equals("vide")){
					message=message+testid+" : You didn't entered an Other description.\n";
				}
			}
			else{
				String capothertest=dsPrimary.getValue(i,"capothertest","vide");
				if (!capothertest.equals("vide")){
					message=message+testid+" : You entered an Other Description.\n";
				}
			}
		}
		if (!message.equals("")){
			throw new SapphireException(message);
		}
	}

	public void preEditDetail(SDIData sdidata, PropertyList propertylist) throws SapphireException {

		Logger.logInfo("BATCH BUSINESS RULE", "Method preEdit on Batch Start...");

		DataSet dsPrimary = sdidata.getDataset("u_captrial_test");
		String message=new String();

		if (dsPrimary.isValidColumn("capothertest")){

			for (int i=0;i<dsPrimary.getRowCount();i++){
				String testid=dsPrimary.getValue(i,"u_captestid","");
				String testidLower=dsPrimary.getValue(i,"u_captestid","").toLowerCase();
				String capothertest=dsPrimary.getValue(i,"capothertest","vide");

				if(testidLower.contains("other")){
					if (capothertest.equals("vide")){
						message=message+testid+" : You didn't entered an Other description.\n";
					}
				}
				else{
					if (!capothertest.equals("vide")){
						message=message+testid+" : You entered an Other Description.\n";
					}
				}
			}
		}
		if (!message.equals("")){
			throw new SapphireException(message);
		}
	}

}



