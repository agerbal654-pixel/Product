package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.xml.PropertyList;

public class OpenBatch extends BaseAction {

	QueryProcessor qp;
	ActionProcessor ap;

	//public int processAction(String actionid, String actionversionid, HashMap properties) { //Removed By SM because of exception on batch rule is not displayed on sapphire application
	public void processAction(PropertyList properties) throws SapphireException { //Added By SM because of exception on batch rule is not displayed on sapphire application

		message("----------------- ACTION OpenBatch START ----------------");

		ap = this.getActionProcessor();
		qp = this.getQueryProcessor();
		String batchid = properties.get("keyid1")==null?"":(String)properties.get("keyid1");

		if(batchid.equalsIgnoreCase("")){
			error("Unable to get Batch Id.");
			//return FAILURE;//Removed By SM because new sign of fucntion
		}

		//Get information about selected well
		DataSet dsBatch=qp.getSqlDataSet(
				new StringBuilder("SELECT 1 ")
				.append("FROM s_batch ")
				.append("WHERE s_batchid IN ('").append(batchid.replaceAll(";", "','")).append("') ")
				.append("AND batchstatus <> 'P' ").toString());
		message("********CUST INFO: dsBatch ");
		dsBatch.showData();

		if(dsBatch.getRowCount()>0){
			error("One or more batch don't have the required <cite>Planned</cite> status.");
			//return FAILURE;//Removed By SM because new sign of fucntion
		}

		String ActionName="EditBatchStatus";
		ActionBlock ab=new ActionBlock();
		try{

			ab.setAction(ActionName,"EditSDI","1");
			ab.setActionProperty(ActionName,"sdcid","Batch");
			ab.setActionProperty(ActionName,"keyid1",batchid);
			ab.setActionProperty(ActionName,"batchstatus", "O");
			ap.processActionBlock(ab);

			message("Edition du batch terminé.");

			String[] alBatchId = batchid.split(";");

			for (int x=0; x<alBatchId.length; x++) {

				ActionBlock ab2 = new ActionBlock();
				ab2.setAction("executeControlPlan", "ExecuteControlPlan", "1");
				ab2.setActionProperty("executeControlPlan", "keyid1", alBatchId[x]);
				ap.processActionBlock(ab2);

				String newKeyId1 = ab2.getActionProperty("executeControlPlan", "newkeyid1")==null?"":ab2.getActionProperty("executeControlPlan", "newkeyid1");

				if(newKeyId1.length()==0)
					properties.setProperty("message", "No sample were created.");
				else{
					properties.setProperty("message", new StringBuilder("Sample(s) ").append(newKeyId1).append(" were created.").toString());
					ab2 = new ActionBlock();
					ab2.setAction("printAutoLabels", "PrintAutoLabels", "1");
					ab2.setActionProperty("printAutoLabels", "departmentid", "");
					ab2.setActionProperty("printAutoLabels", "newsampleids", newKeyId1);
					ab2.setActionProperty("printAutoLabels", "batchid", alBatchId[x]);
					ap.processActionBlock(ab2);
				}

			}

			ab = new ActionBlock();
			ab.setAction("SyncSDIBatchStatus", "SyncSDIBatchStatus", "1");
			ab.setActionProperty("SyncSDIBatchStatus", "keyid1", batchid);
			ap.processActionBlock(ab);

		}
		catch(ActionException ae){
			properties.setProperty("message", ab.getActionProperty("EditBatchStatus","msg"));
			exception(ae);
		}

		message("----------------- ACTION OpenBatch END ----------------");

	}

	private void error(String msg) {
		message(msg);
		setError(msg);
	}

	//Added By SM for get sapphire exception of batch rule
	private void exception(SapphireException e) {
		message(e.getMessage());
		e.printStackTrace();
		setError(e.getMessage());
	}//ENDAdded By SM for get sapphire exception of batch rule

	/**
	 * @Description Ecriture d'un message pour le debugage de l'action dans le fichier jaguar.log
	 * et dans le journal si la création de celui-ci à été réussie.
	 * @param String msg le message
	 */
	private void message(String msg) {
		logger.info(new StringBuilder("***** CUST_INFO : ").append(msg).toString());
	}

}
