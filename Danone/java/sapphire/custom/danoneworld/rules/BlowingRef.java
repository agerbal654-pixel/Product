package sapphire.custom.danoneworld.rules;

import java.util.HashMap;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.action.BaseSDCRules;
import sapphire.util.DataSet;
import sapphire.util.SDIData;
import sapphire.xml.PropertyList;


public class BlowingRef extends BaseSDCRules{

	private String blowingRefId = "";

	public void preAdd(SDIData sdidata, PropertyList propertylist) throws SapphireException{

		info("Business Rule preAdd on BlowingRef start...");

		DataSet dsPrimary = sdidata.getDataset("primary");
		info("dsPrimary");
		dsPrimary.showData();


		blowingRefId = (String)propertylist.getProperty("blowingrefid");
		info("blowingRefId:" + blowingRefId);

		for(int i=0;i<dsPrimary.getRowCount();i++){

			dsPrimary.setString(i, "blowingrefid", dsPrimary.getValue(i, "u_blowingrefid"));

		}

		info("Business Rule preAdd on BlowingRef end");

	}


	@Override
	public void preDelete(String rsetid, PropertyList actionProps) throws SapphireException {
		info("Method preDelete START");

		DataSet sdBlowingref = getQueryProcessor().getSqlDataSet(new StringBuilder(200)
		.append("select u_blowingrefid, usersequence, linkedinjectionref, blowingtrialid, blowingrefid ")
		.append("from u_blowingref where u_blowingrefid in ('").append(actionProps.getProperty("keyid1").replaceAll(";", "','"))
		.append("') order by u_blowingrefid ").toString());

		info("============sdBlowingref :");
		sdBlowingref.showData();


		if(sdBlowingref.getValue(0, "blowingrefid").length() > 0){

			actionProps.setProperty("blowingtrialid", sdBlowingref.getColumnValues("blowingtrialid", ";"));

			//setNewParentInjection(actionProps.getProperty("keyid1"));

		}

		info("Method preDelete END");
	}


	@Override
	public void postDelete(String rsetid, PropertyList actionProps) throws SapphireException {
		info("Method postDelete START");

		DataSet dsNew = new DataSet();
		dsNew.addRow();
		dsNew.setString(0, "blowingtrialid", actionProps.getProperty("blowingtrialid"));	//Filled in preDelete !

		//Blowing references must be updated if one is deleted
		sortBlowingRef(dsNew);

		//the status of the injection trial must be updated
		//syncInjTrialStatus(actionProps.getProperty("injctiontrialid", ""));

		info("Method postDelete END");
	}


	/**
	 * For a same adjuvant, the adjuvant code must not be displayed on each lines, only on the first line. So a fictive 'relationship' is introduced between adjuvant and must be updated each time the adjuvant are added or modified.
	 * @author rmignot
	 * @version 5 janv. 2015
	 * @param sInjectionRef
	 * @throws ActionException
	 */
	/*
	private void setNewParentInjection(String sInjectionRef) throws ActionException {
		info("Method setNewParentInjection START");

		DataSet dsChildInjection = getQueryProcessor().getSqlDataSet(new StringBuilder(200)
		.append("select u_injectionrefid, usersequence, materialreference, injctiontrialid, adjuvant, parent_injection from u_InjectionRef where parent_injection IN ('").append(sInjectionRef.replaceAll(";", "','")).append("') order by u_injectionrefid ").toString());

		info("============dsChildInjection :");
		dsChildInjection.showData();

		if(dsChildInjection.getRowCount() > 0){//If at least one child exists
			//Replace all child injection with new Parent Injection reference
			for (int i = 0; i < dsChildInjection.getRowCount(); i++){
				dsChildInjection.setString(i, "parent_injection", dsChildInjection.getValue(i, "u_injectionrefid"));

			//Fill new parent_injection 'adjuvant' field with it's key (only for display)
			dsChildInjection.setString(i, "adjuvant", dsChildInjection.getValue(i, "u_injectionrefid"));
			dsChildInjection.setString(i, "parent_injection", "");
			}

			//Edit
			PropertyList pl = new PropertyList();
			pl.setProperty("sdcid", "InjectionRef");
			pl.setProperty("keyid1", dsChildInjection.getColumnValues("u_injectionrefid", ";"));
			pl.setProperty("parent_injection", dsChildInjection.getColumnValues("parent_injection", ";"));
			pl.setProperty("adjuvant", dsChildInjection.getColumnValues("adjuvant", ";"));
			getActionProcessor().processAction("EditSDI", "1", pl);
		}

		info("Method setNewParentInjection END");
	}
	*/

	@Override
	public void postAdd(SDIData sdiData, PropertyList actionProps) throws SapphireException {
		info("Method postAdd START");

		sortBlowingRef(sdiData.getDataset("primary"));

		//checkStatus(sdiData);

		info("Method postAdd END");
	}


	/**
	 * Order the injections references of a trial injection for correct display
	 * @param dsPrimary
	 * @throws ActionException
	 */
	private void sortBlowingRef(DataSet dsPrimary) throws ActionException {

		info("Method sortBlowingRef START");

		if(dsPrimary.isValidColumn("blowingtrialid")){
			DataSet dsBlo = getQueryProcessor().getSqlDataSet(
						new StringBuilder("SELECT blowingrefid, u_blowingrefid, blowingtrialid FROM u_blowingref WHERE blowingtrialid IN ('")
								.append(dsPrimary.getColumnValues("blowingtrialid", "','").replaceAll(";", "','")).append("') ")
								.append("order by CONVERT(int,RIGHT (u_blowingrefid, CHARINDEX('-',REVERSE(u_blowingrefid))-1)) ").toString());

			info("============== dsBlo :");
			dsBlo.showData();

			//Get only parent adjuvant
			int usersequence = 1;
			HashMap<String, String> hmFilter = new HashMap<String, String>();
			DataSet dsSorted = new DataSet();
			int suffix = 1;

			for (int i = 0; i < dsBlo.getRowCount(); i++){

				if(dsBlo.getValue(i, "blowingrefid", "").length() > 0){

					//Set usersequence for parent injection
					int lastRow = dsSorted.addRow();
					dsSorted.setString(lastRow, "keyid1", dsBlo.getValue(i, "u_blowingrefid"));
					dsSorted.setString(lastRow, "usersequence", Integer.toString(usersequence++));
					dsSorted.setString(lastRow, "blowingrefid", new StringBuilder(dsBlo.getValue(i, "blowingtrialid")).append( '-').append(suffix++).toString());


					//Search for child injection
					/*
					hmFilter.put("parent_injection", dsBlo.getValue(i, "u_injectionrefid"));
					DataSet dsForCurrentParentInjection = dsBlo.getFilteredDataSet(hmFilter);

					for (int j = 0; j < dsForCurrentParentInjection.getRowCount(); j++){
						lastRow = dsSorted.addRow();
						dsSorted.setString(lastRow, "keyid1", dsForCurrentParentInjection.getValue(j, "u_injectionrefid"));
						dsSorted.setString(lastRow, "usersequence", Integer.toString(usersequence++));
					}
					*/
				}
			}

			info("============== dsSorted :");
			dsSorted.showData();

			if(dsSorted.getRowCount() > 0){
				PropertyList pl = new PropertyList();
				pl.setProperty("sdcid", "BlowingRef");
				pl.setProperty("keyid1", dsSorted.getColumnValues("keyid1", ";"));
				pl.setProperty("blowingrefid", dsSorted.getColumnValues("blowingrefid", ";"));
				pl.setProperty("usersequence", dsSorted.getColumnValues("usersequence", ";"));
				getActionProcessor().processAction("EditSDI", "1", pl);
			}

		}

		info("Method sortBlowingRef END");
	}

	/*
	@Override
	public void postEdit(SDIData sdiData, PropertyList actionProps) throws SapphireException {
		info("Method postEdit START");

		checkStatus(sdiData);

		info("Method postEdit END");
	}
	*/

	/*
	private void checkStatus(SDIData sdiData) throws ActionException {
		info("Method checkStatus START");

		SDIData sdidataBefore = getBeforeEditImage();

		if(sdidataBefore != null){//null in Add
			DataSet dsBeforImage = sdidataBefore.getDataset("primary");

			dsBeforImage.sort("u_injectionrefid");
		}

		DataSet dsPrimary = sdiData.getDataset("primary");
		dsPrimary.sort("u_injectionrefid");

		DataSet dsToSync = new DataSet();
		int ilastRow;
		for (int i = 0; i < dsPrimary.getRowCount(); i++){
			if(dsPrimary.isValidColumn("materialreference") && hasPrimaryValueChanged(dsPrimary, i, "materialreference")
					|| dsPrimary.isValidColumn("received") && hasPrimaryValueChanged(dsPrimary, i, "received")
					|| dsPrimary.isValidColumn("quantityforprod") && hasPrimaryValueChanged(dsPrimary, i, "quantityforprod")
					|| dsPrimary.isValidColumn("quantityformaterial") && hasPrimaryValueChanged(dsPrimary, i, "quantityformaterial")
					|| dsPrimary.isValidColumn("quantityforparts") && hasPrimaryValueChanged(dsPrimary, i, "quantityforparts")
					|| dsPrimary.isValidColumn("samplingpoint") && hasPrimaryValueChanged(dsPrimary, i, "samplingpoint")
					|| dsPrimary.isValidColumn("dosage") && hasPrimaryValueChanged(dsPrimary, i, "dosage")){

				ilastRow = dsToSync.addRow();
				dsToSync.setString(ilastRow, "keyid1", dsPrimary.getValue(i, "injctiontrialid"));
			}
		}

		if(dsToSync.getRowCount() > 0){
			syncInjTrialStatus(dsToSync.getColumnValues("keyid1", ";"));
		}

		info("Method checkStatus END");
	}
	*/

	@Override
	public boolean requiresBeforeEditImage() {
		return true;
	}

	/*
	private void syncInjTrialStatus(String keyid1) throws ActionException{
		PropertyList pl = new PropertyList();
		pl.setProperty("keyid1", keyid1);
		getActionProcessor().processAction("SyncInjTrialStatus", "1", pl);
	}
	*/

	private void info(Object  o) {
		logger.info(this.getClass().getSimpleName(), o.toString());
	}

}