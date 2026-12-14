package sapphire.custom.danoneworld.rules;

import java.util.HashMap;

import com.labvantage.opal.util.OpalUtil;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseSDCRules;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SDIData;
import sapphire.xml.PropertyList;


public class BottleTrial extends BaseSDCRules{

	private ActionProcessor ap;
	private QueryProcessor qp;

	public boolean requiresBeforeEditImage(){
		return true;
	}

	public void preEdit(SDIData sdidata, PropertyList propertylist)throws SapphireException{

		info("Business Rule preEdit on BottleTrial start...");

		qp = getQueryProcessor();
		ap = getActionProcessor();

		DataSet dsPrimary = sdidata.getDataset("primary");
		info("dsPrimary");
		dsPrimary.showData();

		DataSet dsPrimaryBefore = (getBeforeEditImage()).getDataset("primary");

		dsPrimary.sort("u_bottletrialid");
		dsPrimaryBefore.sort("u_bottletrialid");

		StringBuilder sbSql = new StringBuilder();
		sbSql.append(" select ");
		sbSql.append(" pr.u_pilotrequestid, ");
		sbSql.append(" pr.status pilotrequest_status, ");
		sbSql.append(" pr.pilotrequestsent, ");
		sbSql.append(" bt.u_bottletrialid ");
		sbSql.append(" from u_pilotrequest pr ");
		sbSql.append(" join u_bottletrial bt on bt.pilotrequestid = pr.u_pilotrequestid ");
		sbSql.append(" where bt.u_bottletrialid in ('").append(dsPrimary.getColumnValues("u_bottletrialid","','")).append("') ");

		DataSet dsPilotRequestInfos = qp.getSqlDataSet(sbSql.toString());

		info("BottleTrial.preEdit.dsPilotRequestInfos : " +dsPilotRequestInfos.getRowCount());
		dsPilotRequestInfos.showData();

		for(int i = 0 ; i < dsPrimary.getRowCount() ; i++){

			String sBottleTrialId = dsPrimary.getValue(i, "u_bottletrialid", "");

			String sBottleStatus = dsPrimary.getValue(i, "status", "");
			String sBottleStatusBefore = dsPrimaryBefore.getValue(i, "status", "");

			if(!(sBottleStatus.equals("In Progress") || sBottleStatus.equals("Completed") || sBottleStatus.equals("Cancelled") )){

				HashMap<String, String> hm = new HashMap<String, String>();
				hm.put("u_bottletrialid", sBottleTrialId);

				int findrow = dsPilotRequestInfos.findRow(hm);

				if(findrow != -1){

					String sPilotRequestSentFlag = dsPilotRequestInfos.getValue(findrow, "pilotrequestsent", "");

					//update the status of trial

					if (sPilotRequestSentFlag.equals("Y")) {

						String bottleNewStatus = "To Do";

							info("New Status : " +bottleNewStatus);
							dsPrimary.setValue(i, "status", bottleNewStatus);

					}
				}
			}
		}

		info("Business Rule preEdit on BottleTrial end");

	}

	public void postEdit(SDIData sdiData, PropertyList actionProps)	throws SapphireException {

		info("Business Rule postEdit on BottleTrial start...");

		qp = getQueryProcessor();
		ap = getActionProcessor();

		DataSet dsPrimary = sdiData.getDataset("primary");
		info("dsPrimary");
		dsPrimary.showData();

		DataSet dsPrimaryBefore = (getBeforeEditImage()).getDataset("primary");

		dsPrimary.sort("u_bottletrialid");
		dsPrimaryBefore.sort("u_bottletrialid");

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

		info("Business Rule postEdit on BottleTrial end.");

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

	public void preAddDetail(SDIData sdidata, PropertyList propertylist) throws SapphireException {

		Logger.logInfo("BottleTest BUSINESS RULE", "Method preAdd on BottleTest Start...");

		DataSet dsPrimary = sdidata.getDataset("u_bottletrial_test");
		String message=new String();

		for (int i=0;i<dsPrimary.getRowCount();i++){
			String testid=dsPrimary.getValue(i,"u_bottletestid","");
			String testidLower=dsPrimary.getValue(i,"u_bottletestid","").toLowerCase();

			if(testidLower.contains("other")){
				String bottleothertest=dsPrimary.getValue(i,"bottleothertest","vide");
				if (bottleothertest.equals("vide")){
					message=message+testid+" : You didn't enter an Other description.\n";
				}
			}
			else{
				String bottleothertest=dsPrimary.getValue(i,"bottleothertest","vide");
				if (!bottleothertest.equals("vide")){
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

		DataSet dsPrimary = sdidata.getDataset("u_bottletrial_test");
		String message=new String();

		if (dsPrimary.isValidColumn("bottleothertest")){

			for (int i=0;i<dsPrimary.getRowCount();i++){
				String testid=dsPrimary.getValue(i,"u_bottletestid","");
				String testidLower=dsPrimary.getValue(i,"u_bottletestid","").toLowerCase();
				String bottleothertest=dsPrimary.getValue(i,"bottleothertest","vide");

				if(testidLower.contains("other")){
					if (bottleothertest.equals("vide")){
						message=message+testid+" : You didn't enter an Other description.\n";
					}
				}
				else{
					if (!bottleothertest.equals("vide")){
						message=message+testid+" : You entered an Other Description.\n";
					}
				}
			}
		}
		if (!message.equals("")){
			throw new SapphireException(message);
		}
	}

	private final void info(String msg){
		logger.info(new StringBuilder("******* CUST-INFO : ").append(msg).toString());
	}
}