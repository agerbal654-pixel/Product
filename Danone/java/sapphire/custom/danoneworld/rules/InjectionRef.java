package sapphire.custom.danoneworld.rules;

import java.util.HashMap;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.action.BaseSDCRules;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.SDIData;
import sapphire.xml.PropertyList;


public class InjectionRef extends BaseSDCRules{

	private String injectionRefId = "";

	public void preAdd(SDIData sdidata, PropertyList propertylist) throws SapphireException{

		info("Business Rule preAdd on InjectionRef start...");

		DataSet dsPrimary = sdidata.getDataset("primary");
		info("dsPrimary");
		dsPrimary.showData();


		injectionRefId = (String)propertylist.getProperty("adjuvant");
		info("injectionRefId:" + injectionRefId);

		for(int i=0;i<dsPrimary.getRowCount();i++){

			if(dsPrimary.getValue(i, "parent_injection", "").length() == 0){
				dsPrimary.setString(i, "adjuvant", dsPrimary.getValue(i, "u_injectionrefid"));
			}

		}

		info("Business Rule preAdd on InjectionRef end");

	}

	@Override
	public void preDelete(String rsetid, PropertyList actionProps) throws SapphireException {
		info("Method preDelete START");

		/*if(actionProps.getProperty("keyid1").indexOf(';')>-1)
			throw new SapphireException(getTranslationProcessor().translate("Please, select only one Injection Reference."));*/

		String sInjectionRefIds =actionProps.getProperty("keyid1");
		StringBuffer sbSQL=new StringBuffer("SELECT u_injrfmaterialid FROM u_injrfmaterial ")
		.append("WHERE u_injrfmaterial.injectionrefid in ('").append(sInjectionRefIds.replaceAll(";","','")).append("') ");
		DataSet dsInjRfMaterial = getQueryProcessor().getSqlDataSet(sbSQL.toString());

		dsInjRfMaterial.showData();

		if(dsInjRfMaterial.getRowCount()>0){
			ActionBlock ab = new ActionBlock();
			String ActionName = "DeleteMaterialInj";

			ab.setAction(ActionName,"DeleteSDI","1");
			ab.setActionProperty(ActionName,"sdcid","InjRfMaterial");
			ab.setActionProperty(ActionName,"keyid1",dsInjRfMaterial.getColumnValues("u_injrfmaterialid",";"));
			getActionProcessor().processActionBlock(ab);
		}

		DataSet dsInjection = getQueryProcessor().getSqlDataSet(new StringBuilder(200)
		.append("select u_injectionrefid, usersequence, materialreference, injctiontrialid, adjuvant, parent_injection from u_InjectionRef where u_InjectionRefid in ('").append(actionProps.getProperty("keyid1").replaceAll(";", "','")).append("') order by u_InjectionRefid ").toString());

		info("============dsInjection :");
		dsInjection.showData();


		if(dsInjection.getValue(0, "adjuvant").length() > 0){

			actionProps.setProperty("injctiontrialid", dsInjection.getColumnValues("injctiontrialid", ";"));

			setNewParentInjection(actionProps.getProperty("keyid1"));

		}

		info("Method preDelete END");
	}

	@Override
	public void postDelete(String rsetid, PropertyList actionProps) throws SapphireException {
		info("Method postDelete START");

		DataSet dsNew = new DataSet();
		dsNew.addRow();
		dsNew.setString(0, "injctiontrialid", actionProps.getProperty("injctiontrialid"));//Filled in preDelete !

		//Injection references must be updated if one is deleted
		sortInjectionRef(dsNew);

		//the status of the injection trial must be updated
		syncInjTrialStatus(actionProps.getProperty("injctiontrialid", ""));

		info("Method postDelete END");
	}


	/**
	 * For a same adjuvant, the adjuvant code must not be displayed on each lines, only on the first line. So a fictive 'relationship' is introduced between adjuvant and must be updated each time the adjuvant are added or modified.
	 * @author rmignot
	 * @version 5 janv. 2015
	 * @param sInjectionRef
	 * @throws ActionException
	 */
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

	@Override
	public void postAdd(SDIData sdiData, PropertyList actionProps) throws SapphireException {
		info("Method postAdd START");

		sortInjectionRef(sdiData.getDataset("primary"));

		checkStatus(sdiData);

		info("Method postAdd END");
	}


	/**
	 * Order the injections references of a trial injection for correct display
	 * @author rmignot
	 * @version 5 janv. 2015
	 * @param dsPrimary
	 * @throws ActionException
	 */
	private void sortInjectionRef(DataSet dsPrimary) throws ActionException {
		info("Method sortInjectionRef START");

		if(dsPrimary.isValidColumn("injctiontrialid")){
			DataSet dsInj = getQueryProcessor().getSqlDataSet(new StringBuilder("SELECT adjuvant, u_injectionrefid, parent_injection, injctiontrialid FROM u_injectionref WHERE injctiontrialid IN ('").append(dsPrimary.getColumnValues("injctiontrialid", "','").replaceAll(";", "','")).append("') ")
					//.append("ORDER BY adjuvant nulls last, u_injectionrefid asc ").toString());
					.append("order by CONVERT(int,RIGHT (u_injectionrefid, CHARINDEX('-',REVERSE(u_injectionrefid))-1)) ").toString());

			info("============== dsInj :");
			dsInj.showData();

			//Get only parent adjuvant
			int usersequence = 1;
			HashMap<String, String> hmFilter = new HashMap<String, String>();
			DataSet dsSorted = new DataSet();
			int suffix = 1;

			for (int i = 0; i < dsInj.getRowCount(); i++){

				if(dsInj.getValue(i, "adjuvant", "").length() > 0){

					//Set usersequence for parent injection
					int lastRow = dsSorted.addRow();
					dsSorted.setString(lastRow, "keyid1", dsInj.getValue(i, "u_injectionrefid"));
					dsSorted.setString(lastRow, "usersequence", Integer.toString(usersequence++));
					dsSorted.setString(lastRow, "adjuvant", new StringBuilder(dsInj.getValue(i, "injctiontrialid")).append( '-').append(suffix++).toString());


					//Search for child injection
					hmFilter.put("parent_injection", dsInj.getValue(i, "u_injectionrefid"));
					DataSet dsForCurrentParentInjection = dsInj.getFilteredDataSet(hmFilter);

					for (int j = 0; j < dsForCurrentParentInjection.getRowCount(); j++){
						lastRow = dsSorted.addRow();
						dsSorted.setString(lastRow, "keyid1", dsForCurrentParentInjection.getValue(j, "u_injectionrefid"));
						dsSorted.setString(lastRow, "usersequence", Integer.toString(usersequence++));
					}
				}
			}

			info("============== dsSorted :");
			dsSorted.showData();

			if(dsSorted.getRowCount() > 0){
				PropertyList pl = new PropertyList();
				pl.setProperty("sdcid", "InjectionRef");
				pl.setProperty("keyid1", dsSorted.getColumnValues("keyid1", ";"));
				pl.setProperty("adjuvant", dsSorted.getColumnValues("adjuvant", ";"));
				pl.setProperty("usersequence", dsSorted.getColumnValues("usersequence", ";"));
				getActionProcessor().processAction("EditSDI", "1", pl);
			}

		}

		info("Method sortInjectionRef END");
	}

	@Override
	public void postEdit(SDIData sdiData, PropertyList actionProps) throws SapphireException {
		info("Method postEdit START");

		checkStatus(sdiData);

		info("Method postEdit END");
	}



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

	@Override
	public boolean requiresBeforeEditImage() {
		return true;
	}


	private void syncInjTrialStatus(String keyid1) throws ActionException{
		PropertyList pl = new PropertyList();
		pl.setProperty("keyid1", keyid1);
		getActionProcessor().processAction("SyncInjTrialStatus", "1", pl);
	}

	private void info(Object  o) {
		logger.info(this.getClass().getSimpleName(), o.toString());
	}

}