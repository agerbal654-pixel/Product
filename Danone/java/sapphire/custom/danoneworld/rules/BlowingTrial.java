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


public class BlowingTrial extends BaseSDCRules{

	private ActionProcessor ap;
	private QueryProcessor qp;

	public boolean requiresBeforeEditImage(){
		return true;
	}

	public void preEdit(SDIData sdidata, PropertyList propertylist)throws SapphireException{

		info("Business Rule preEdit on BlowingTrial start...");

		qp = getQueryProcessor();
		ap = getActionProcessor();

		DataSet dsPrimary = sdidata.getDataset("primary");
		info("dsPrimary");
		dsPrimary.showData();

		DataSet dsPrimaryBefore = (getBeforeEditImage()).getDataset("primary");

		dsPrimary.sort("u_blowingtrialid");
		dsPrimaryBefore.sort("u_blowingtrialid");

		extendPrimaryColumns(dsPrimary, "STATUS;BLOWINGMACHINE;COLOR;BRIMFULLVOLUME;FILLINGLEVEL");

		StringBuilder sbSql = new StringBuilder();
		sbSql.append(" select ");
		sbSql.append(" pr.u_pilotrequestid, ");
		sbSql.append(" pr.status pilotrequest_status, ");
		sbSql.append(" pr.pilotrequestsent, ");
		sbSql.append(" bt.u_blowingtrialid ");
		sbSql.append(" from u_pilotrequest pr ");
		sbSql.append(" join u_blowingtrial bt on bt.pilotrequestid = pr.u_pilotrequestid ");
		sbSql.append(" where bt.u_blowingtrialid in ('").append(dsPrimary.getColumnValues("u_blowingtrialid","','")).append("') ");

		DataSet dsPilotRequestInfos = qp.getSqlDataSet(sbSql.toString());

		info("BlowingTrial.preEdit.dsPilotRequestInfos : " +dsPilotRequestInfos.getRowCount());
		dsPilotRequestInfos.showData();

		for(int i = 0 ; i < dsPrimary.getRowCount() ; i++){

			String sBlowingTrialId = dsPrimary.getValue(i, "u_blowingtrialid", "");
			String sBlowingStatus = dsPrimary.getValue(i, "status", "");

			String sBlowingStatusBefore = dsPrimaryBefore.getValue(i, "status", "");
			
			if(!(sBlowingStatus.equals("In Progress") || sBlowingStatus.equals("Completed") || sBlowingStatus.equals("Cancelled") )){

				String sBlowingMachine = dsPrimary.getValue(i, "BLOWINGMACHINE", "");
				String sBlowingColor = dsPrimary.getValue(i, "COLOR", "");
				String sBlowingBrimFullVolume = dsPrimary.getValue(i, "BRIMFULLVOLUME", "");
				String sBlowingFillingLevel = dsPrimary.getValue(i, "FILLINGLEVEL", "");

				HashMap<String, String> hm = new HashMap<String, String>();
				hm.put("u_blowingtrialid", sBlowingTrialId);

				int findrow = dsPilotRequestInfos.findRow(hm);

				if(findrow != -1){
					
					String sPilotRequestSentFlag = dsPilotRequestInfos.getValue(findrow, "pilotrequestsent", "");

					//update the status of trial

					if (sPilotRequestSentFlag.equals("Y")) {
						
						String blowingNewStatus = "";

						if (sBlowingMachine.equals("") ||
								sBlowingColor.equals("") ||
								sBlowingBrimFullVolume.equals("") ||
								sBlowingFillingLevel.equals("")) {

							blowingNewStatus = "Incomplete";

						} else {

							blowingNewStatus = "To Do";
						}

						if(!blowingNewStatus.equals("")){
							info("New Status : " +blowingNewStatus);
							dsPrimary.setValue(i, "status", blowingNewStatus);
						}
					}
				}
			}
		}
		
		info("Business Rule preEdit on BlowingTrial end");

	}
	
	
	public void postEdit(SDIData sdiData, PropertyList actionProps)	throws SapphireException {
		
		info("Business Rule postEdit on BlowingTrial start...");
		
		qp = getQueryProcessor();
		ap = getActionProcessor();

		DataSet dsPrimary = sdiData.getDataset("primary");
		info("dsPrimary");
		dsPrimary.showData();

		DataSet dsPrimaryBefore = (getBeforeEditImage()).getDataset("primary");

		dsPrimary.sort("u_blowingtrialid");
		dsPrimaryBefore.sort("u_blowingtrialid");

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
		
		info("Business Rule postEdit on BlowingTrial end.");
		
	}
	
	//valeur par défaut des champs 'autocontrol ', 'internalexternal'
	public void preAdd(SDIData sdidata, PropertyList propertylist)throws SapphireException{

		info("Business Rule preAdd on BlowingTrial start...");

		DataSet dsPrimary = sdidata.getDataset("primary");
		info("dsPrimary");
		dsPrimary.showData();

		if(!dsPrimary.isValidColumn("internalexternal")){
			dsPrimary.addColumn("internalexternal", DataSet.STRING);
			dsPrimary.setValue(0, "internalexternal", "Internal");
		}

		if(!dsPrimary.isValidColumn("autocontrol")){
			dsPrimary.addColumn("autocontrol", DataSet.STRING);
			dsPrimary.setValue(0, "autocontrol", "Y");
		}

		info("Business Rule preAdd on BlowingTrial end");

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

					if (sColumn.equals("BRIMFULLVOLUME") || sColumn.equals("FILLINGLEVEL") ){
						primary.addColumn(sColumn, DataSet.NUMBER);
					} else {
						primary.addColumn(sColumn, DataSet.STRING);
					}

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

}