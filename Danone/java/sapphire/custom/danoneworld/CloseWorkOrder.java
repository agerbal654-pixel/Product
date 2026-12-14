package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.xml.PropertyList;

public class CloseWorkOrder extends BaseAction {

	QueryProcessor qp;
	ActionProcessor ap;

	public void processAction(PropertyList props) throws SapphireException{

		message("Action CloseWorkOrder START...");

		//OPEN CONNEXIONS
		ap = this.getActionProcessor();
		qp = this.getQueryProcessor();

		String sWOId = props.getProperty("keyid1", "");

		ActionBlock ab1 = new ActionBlock();
		String an1 = "ECloseWorkOrder";
		ab1.setAction(an1, "EditSDI", "1");
		ab1.setActionProperty(an1, "sdcid", "WorkOrder" );
		ab1.setActionProperty(an1, "keyid1", sWOId );
		ab1.setActionProperty(an1, "workorder_status", "Closed" );
		ap.processActionBlock(ab1);

		DataSet dsBatch = qp.getSqlDataSet(new StringBuilder("SELECT s_batchid FROM s_batch WHERE u_workorderid='").append(sWOId).append("' AND batchstatus NOT IN ('A','C','R') ").toString());

		if(dsBatch.getRowCount()!=0){
			ActionBlock ab = new ActionBlock();
			String an = "ECloseWorkOrder";
			ab.setAction(an, "EditSDI", "1");
			ab.setActionProperty(an, "sdcid", "Batch" );
			ab.setActionProperty(an, "keyid1", dsBatch.getColumnValues("s_batchid", ";") );
			ab.setActionProperty(an, "batchstatus", "C" );
			ap.processActionBlock(ab);
		}
	}

	final void message(String msg) {
		logger.info(new StringBuilder("***** CUST_INFO : ").append(msg).toString());
	}
}
