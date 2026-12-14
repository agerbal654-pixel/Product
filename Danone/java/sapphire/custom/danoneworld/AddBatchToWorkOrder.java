package sapphire.custom.danoneworld;

import java.util.HashMap;

import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;

public class AddBatchToWorkOrder extends BaseAction {

	QueryProcessor qp;

	ActionProcessor ap;

	public int processAction(String actionid, String actionversionid, HashMap properties){

		info("----------------- ACTION AddBatchToWorkOrder START ----------------");

		ap = this.getActionProcessor();
		qp = this.getQueryProcessor();
		String batchid = properties.get("keyid1")==null?"":(String)properties.get("batchid");

		if(batchid.length()==0){
			error("Unable to get batch id.");
			return FAILURE;
		}

		//Get information about selected well
		DataSet dsWorkOrder=qp.getSqlDataSet(
				new StringBuilder("SELECT u_workorderid FROM s_batch WHERE s_batchid='").append(batchid).append("' ").toString());
		info("********CUST INFO: dsWorkOrder ");
		dsWorkOrder.showData();

		int nbRow = dsWorkOrder.getRowCount();
		if(nbRow==0){
			error("Unable to get Purchase Order Id.");
			return FAILURE;
		}

		ActionBlock ab=new ActionBlock();
		String newkeyid1 = "";
		try{
			String ActionName = "AddBatch";
			ab.setAction(ActionName, "AddSDI", "1");
			ab.setActionProperty(ActionName,"sdcid", "Batch");
			ab.setActionProperty(ActionName,"u_workorderid",dsWorkOrder.getValue(0, "u_workorderid", ""));
			ab.setActionProperty(ActionName,"batchstatus", "O");
			ap.processActionBlock(ab);

			newkeyid1 = ab.getActionProperty("AddBatch", "newkeyid1");

			ActionBlock ab2 = new ActionBlock();
			ab2.setAction("executeControlPlan", "ExecuteControlPlan", "1");
			ab2.setActionProperty("executeControlPlan", "keyid1", newkeyid1);
			ap.processActionBlock(ab2);

		}
		catch(ActionException ae){
			exception(ae);
			return FAILURE;
		}

		properties.put("newkeyid1", newkeyid1);

		info("----------------- ACTION AddBatchToWorkOrder END ----------------");
		return SUCCESS;
	}

	private void error(String msg) {
		info(msg);
		setError(msg);
	}

	private void exception(Exception e) {
		info(e.getMessage());
		e.printStackTrace();
		setError(e.getMessage());
	}

	/**
	 * @Description Ecriture d'un message pour le debugage de l'action dans le fichier jaguar.log
	 * @param String msg le message
	 */
	private void info(String msg) {
		logger.info(new StringBuilder("***** CUST_INFO : ").append(msg).toString());
	}

}
