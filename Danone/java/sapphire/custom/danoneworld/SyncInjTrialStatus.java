package sapphire.custom.danoneworld;

import java.util.ArrayList;

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.xml.PropertyList;

/**
 * Edit the status of injection trial regarding the value of the fields to take into consideration at trial and injection reference levels
 * The pilot request must have been already sent, or the forceupdate flag must be to 'Y' (trigger for example from SendRequest action)
 * @author rmignot
 * @version 5 janv. 2015
 */
public class SyncInjTrialStatus extends BaseAction {

	public void processAction(PropertyList props) throws SapphireException {
		info("Action SyncInjTrialStatus START");

		String sInjectionTrialId = props.getProperty("keyid1");

		DataSet ds = getQueryProcessor().getSqlDataSet(new StringBuilder(400)
		.append("select pilotrequestid, pr.pilotrequestsent, it.u_injctiontrialid, stackingreference, packagingtype, stackingcomment, irm.u_injrfmaterialid, ")
		.append("ir.u_injectionrefid, irm.injrfmaterialdesc as materialreference, irm.received, quantityforprod, quantityformaterial, quantityforparts, samplingpoint, irm.dosage, adjuvant ")
		.append("from u_injctiontrial it ")
		.append("join u_pilotrequest pr on pr.u_pilotrequestid = it.pilotrequestid ")
		.append("left join u_injectionref ir on it.u_injctiontrialid = ir.injctiontrialid ")
		.append("left join u_injrfmaterial irm on irm.injectionrefid = ir.u_injectionrefid ")
		.append("where it.u_injctiontrialid in ('").append(sInjectionTrialId.replaceAll(";", "','")).append("') and it.status not in ('In Progress', 'Completed') ")//Once in progress or completed, the status of the pilot request must not be changed
		.append("order by it.u_injctiontrialid ").toString());
		debug("Injection trial and injection reference details : ".concat(ds.toString()));

		DataSet dsToEdit = new DataSet();

		int iLastRow;
		@SuppressWarnings("unchecked")
		ArrayList<DataSet> alByInjectionTrial = ds.getGroupedDataSets("u_injctiontrialid");
		for (DataSet dataSet : alByInjectionTrial){

			String sStatus = null;

			if("Y".equals(dataSet.getValue(0, "pilotrequestsent", "N")) || "Y".equals(props.getProperty("forceupdate"))){//Trials must be evaluated ONLY if pilot request was already sent...
				if(dataSet.getRowCount() == 1
						&& dataSet.getValue(0, "u_injectionrefid").length() == 0
						&& !"Incomplete".equals(dataSet.getValue(0, "status", ""))){//If no injectionref exist
					sStatus = "Incomplete";
				}
				else{
					for (int i = 0; i < dataSet.getRowCount(); i++){
						if((dataSet.getValue(i, "stackingreference", "").length() == 0
								|| dataSet.getValue(i, "packagingtype", "").length() == 0
								||"Other".equals(dataSet.getValue(i, "stackingreference")) && dataSet.getValue(i, "stackingcomment", "").length() == 0
								|| dataSet.getValue(i, "materialreference", "").length() == 0
								//|| "N".equals(dataSet.getValue(i, "received", "N"))
								|| dataSet.getValue(i, "quantityforprod", "").length() == 0
								|| dataSet.getValue(i, "quantityformaterial", "").length() == 0
								|| dataSet.getValue(i, "quantityforparts", "").length() == 0
								|| dataSet.getValue(i, "samplingpoint", "").length() == 0
								|| dataSet.getValue(i, "dosage", "").length() == 0) && dataSet.getValue(i, "adjuvant", "").length() != 0){

							if(!"Incomplete".equals(dataSet.getValue(i, "status", ""))){
								sStatus = "Incomplete";
								break;
							}

						}
						else if(!"To Do".equals(dataSet.getValue(i, "status", ""))){
							sStatus = "To Do";
						}
					}
				}
				if(sStatus != null){

					iLastRow = dsToEdit.addRow();
					dsToEdit.setString(iLastRow, "status", sStatus);
					dsToEdit.setString(iLastRow, "keyid1",  dataSet.getValue(0, "u_injctiontrialid", ""));
					dsToEdit.setString(iLastRow, "pilotrequestid",  dataSet.getValue(0, "pilotrequestid", ""));

				}
			}
		}

		if(dsToEdit.getRowCount() > 0){
			PropertyList pl = new PropertyList();
			pl.setProperty("sdcid", "InjctionTrial");
			pl.setProperty("keyid1", dsToEdit.getColumnValues("keyid1", ";"));
			pl.setProperty("status", dsToEdit.getColumnValues("status", ";"));
			getActionProcessor().processAction("EditSDI", "1", pl);
		}


		//Execute synchronization of pilot request
		PropertyList pl = new PropertyList();
		pl.setProperty("keyid1", dsToEdit.getColumnValues("pilotrequestid", "pilotrequestid"));
		getActionProcessor().processAction("SyncPilotRQSTStatus", "1", pl);



		info("Action SyncInjTrialStatus END");
	}



	private void info(Object  o) {
		logger.info(this.getClass().getSimpleName(), o.toString());
	}

	private void debug(Object... o) {
		logger.info(this.getClass().getSimpleName(), o.toString());
	}

}


