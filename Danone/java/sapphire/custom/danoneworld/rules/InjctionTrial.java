package sapphire.custom.danoneworld.rules;

import java.util.HashMap;

import sapphire.SapphireException;
import sapphire.action.BaseSDCRules;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SDIData;
import sapphire.xml.PropertyList;

import com.labvantage.opal.util.OpalUtil;


public class InjctionTrial extends BaseSDCRules{

	public boolean requiresBeforeEditImage(){
		return true;
	}


	public void postEdit(SDIData sdiData, PropertyList actionProps)	throws SapphireException {

		info("Business Rule postEdit on InjectionTrial start...");

		syncInjctionTrial(sdiData);

		info("Business Rule postEdit on InjectionTrial end.");

	}

	//valeur par défaut du champ 'Packaging Type'
	public void preAdd(SDIData sdidata, PropertyList propertylist)throws SapphireException{

		info("Business Rule preAdd on InjectionTrial start...");

		DataSet dsPrimary = sdidata.getDataset("primary");
		info("dsPrimary");
		dsPrimary.showData();

		if(!dsPrimary.isValidColumn("packagingtype")){
			dsPrimary.addColumn("packagingtype", DataSet.STRING);
			dsPrimary.setValue(0, "packagingtype", "Plastic Pan + Simple Cover");
		}

		info("Business Rule preAdd on InjectionTrial end");

	}


	/**
	 * Call the SyncInjTrialStatus action only if fields that are involved in status evaluation are modified.
	 * @author rmignot
	 * @version 5 janv. 2015
	 * @param sdiData
	 * @throws SapphireException 
	 */
	private void syncInjctionTrial(SDIData sdiData) throws SapphireException{
		
		info("Business Rule postEdit on syncInjctionTrial start...");
		
		DataSet dsBeforImage = getBeforeEditImage().getDataset("primary");
		
		dsBeforImage.sort("u_injctiontrialid");
		
		DataSet dsPrimary = sdiData.getDataset("primary");
		dsPrimary.sort("u_injctiontrialid");
		
		DataSet dsToSync = new DataSet();
		int ilastRow;
		for (int i = 0; i < dsPrimary.getRowCount(); i++){
			if(dsPrimary.isValidColumn("stackingreference") && hasPrimaryValueChanged(dsPrimary, i, "stackingreference")
					|| dsPrimary.isValidColumn("stackingcomment") && hasPrimaryValueChanged(dsPrimary, i, "stackingcomment")
					|| dsPrimary.isValidColumn("packagingtype") && hasPrimaryValueChanged(dsPrimary, i, "packagingtype")){

				ilastRow = dsToSync.addRow();
				dsToSync.setString(ilastRow, "keyid1", dsPrimary.getValue(i, "u_injctiontrialid"));
			}
		}
		
		if(dsToSync.getRowCount() > 0){
			PropertyList pl = new PropertyList();
			pl.setProperty("keyid1", dsToSync.getColumnValues("keyid1", ";"));
			getActionProcessor().processAction("SyncInjTrialStatus", "1", pl);
		}else{
			
			dsPrimary.sort("u_injctiontrialid");
			dsBeforImage.sort("u_injctiontrialid");
			
			extendPrimaryColumns(dsPrimary, "status;pilotrequestid");
			
			String sPilotRequestListToSynchronize = "";

			for(int i = 0 ; i < dsPrimary.getRowCount() ; i++){

				String sPilotRequestId = dsPrimary.getValue(i, "pilotrequestid", "");

				String sStatus = dsPrimary.getValue(i, "status", "");
				String sStatusBefore = dsBeforImage.getValue(i, "status", "");
				
				if(!sStatus.equals(sStatusBefore))
					sPilotRequestListToSynchronize = sPilotRequestListToSynchronize.equals("") ? sPilotRequestId : sPilotRequestListToSynchronize+";"+sPilotRequestId;

			}

			if(!sPilotRequestListToSynchronize.equals("")){

				sPilotRequestListToSynchronize = OpalUtil.getUniqueValues(sPilotRequestListToSynchronize, ";");

				ActionBlock ab = new ActionBlock();
				String ActionName = "SyncPilotRQSTStatus";
				ab.setAction(ActionName, "SyncPilotRQSTStatus", "1");
				ab.setActionProperty(ActionName, "keyid1", sPilotRequestListToSynchronize);
				getActionProcessor().processActionBlock(ab);
			}
			
		}
		
		info("Business Rule postEdit on syncInjctionTrial end");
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
		Logger.logInfo(new StringBuilder("******* CUST-INFO : ").append(msg).toString());
	}

}