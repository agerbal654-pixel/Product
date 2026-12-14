package sapphire.custom.danoneworld.rules;



import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.action.BaseSDCRules;
import sapphire.util.DataSet;
import sapphire.util.SDIData;
import sapphire.xml.PropertyList;


public class InjRfMaterial extends BaseSDCRules{


	@Override
	public void postAdd(SDIData sdiData, PropertyList actionProps) throws SapphireException {

		info("Method postAdd START");

		checkStatus(sdiData);

		info("Method postAdd END");
	}


	@Override
	public void postEdit(SDIData sdiData, PropertyList actionProps) throws SapphireException {
		info("Method postEdit START");

		checkStatus(sdiData);

		info("Method postEdit END");
	}

	@Override
	public void preDelete(String rsetid, PropertyList actionProps) throws SapphireException {
		info("Method preDelete START");

		/*if(actionProps.getProperty("keyid1").indexOf(';')>-1)
			throw new SapphireException(getTranslationProcessor().translate("Please, select only one Injection Reference."));*/

		DataSet dsInjection = getQueryProcessor().getSqlDataSet(new StringBuilder(200)
		.append("select distinct u_injectionref.injctiontrialid ")
		.append("from u_injrfmaterial ")
		.append("JOIN u_injectionref ON u_injectionref.u_injectionrefid=u_injrfmaterial.injectionrefid ")
		.append("where u_injrfmaterialid in ('").append(actionProps.getProperty("keyid1").replaceAll(";", "','")).append("') order by injctiontrialid ").toString());

		info("============dsInjection :");
		dsInjection.showData();


		if(dsInjection.getRowCount() > 0){

			actionProps.setProperty("injctiontrialid", dsInjection.getColumnValues("injctiontrialid", ";"));

		}

		info("Method preDelete END");
	}

	@Override
	public void postDelete(String rsetid, PropertyList actionProps) throws SapphireException {
		info("Method postDelete START");

		//the status of the injection trial must be updated
		syncInjTrialStatus(actionProps.getProperty("injctiontrialid", ""));

		info("Method postDelete END");
	}


	private void checkStatus(SDIData sdiData) throws ActionException {
		info("Method checkStatus START");

		SDIData sdidataBefore = getBeforeEditImage();

		if(sdidataBefore != null){//null in Add
			DataSet dsBeforImage = sdidataBefore.getDataset("primary");

			dsBeforImage.sort("u_injrfmaterialid");
		}

		DataSet dsPrimary = sdiData.getDataset("primary");
		dsPrimary.sort("u_injrfmaterialid");

		DataSet dsToSyncInjRfMaterial = new DataSet();
		int ilastRow;
		for (int i = 0; i < dsPrimary.getRowCount(); i++){
			if(dsPrimary.isValidColumn("dosage") && hasPrimaryValueChanged(dsPrimary, i, "dosage")
					|| dsPrimary.isValidColumn("injrfmaterialdesc") && hasPrimaryValueChanged(dsPrimary, i, "injrfmaterialdesc")){

				ilastRow = dsToSyncInjRfMaterial.addRow();
				dsToSyncInjRfMaterial.setString(ilastRow, "u_injrfmaterialid", dsPrimary.getValue(i, "u_injrfmaterialid"));
			}
		}

		if(dsToSyncInjRfMaterial.getRowCount()>0){

			DataSet dsInjection = getQueryProcessor().getSqlDataSet(new StringBuilder(200)
			.append("select distinct u_injectionref.injctiontrialid ")
			.append("from u_injrfmaterial ")
			.append("JOIN u_injectionref ON u_injectionref.u_injectionrefid=u_injrfmaterial.injectionrefid ")
			.append("where u_injrfmaterialid in ('").append(dsToSyncInjRfMaterial.getColumnValues("u_injrfmaterialid",";").replaceAll(";", "','")).append("') order by injctiontrialid ").toString());
			info("============dsInjection :");
			dsInjection.showData();

			if(dsInjection.getRowCount() > 0){
				syncInjTrialStatus(dsInjection.getColumnValues("injctiontrialid", ";"));
			}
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