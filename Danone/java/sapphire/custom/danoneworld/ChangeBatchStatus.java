package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class ChangeBatchStatus extends BaseAction{

	QueryProcessor qp;
	ActionProcessor ap;

	public void processAction(PropertyList props) throws SapphireException{

		Logger.logInfo("******CUST INFO : Action ChangeBatchStatus starts...");


		//OPEN CONNEXIONS
		ap = this.getActionProcessor();
		qp = this.getQueryProcessor();

		String[] alBatchIds = props.getProperty("keyid1").split(";");
		String sBatchStatus = props.getProperty("newstatus");

		DataSet dsBatch = new DataSet();
		dsBatch.addColumn("sdcid", DataSet.STRING);
		dsBatch.addColumn("batchid", DataSet.STRING);
		dsBatch.addColumn("usedid", DataSet.STRING);
		dsBatch.addColumn("newstatus", DataSet.STRING);
		dsBatch.addColumn("newstatusdate", DataSet.STRING);

		for( int i=0; i<alBatchIds.length; i++){

			dsBatch.addRow();
			dsBatch.setString(i, "sdcid", "Batch");
			dsBatch.setString(i, "batchid", alBatchIds[i]);
			dsBatch.setString(i, "usedid", connectionInfo.getSysuserId());
			dsBatch.setString(i, "newstatus", sBatchStatus);
			dsBatch.setString(i, "newstatusdate", "N");
		}

		ActionBlock ab = new ActionBlock();
		ab.setAction("editBatchStatus", "EditSDI", "1");
		ab.setActionProperty("editBatchStatus", "sdcid", "Batch");
		ab.setActionProperty("editBatchStatus", "keyid1", dsBatch.getColumnValues("batchid", ";"));
		ab.setActionProperty("editBatchStatus", "batchstatus", dsBatch.getColumnValues("newstatus", ";"));
		ab.setActionProperty("editBatchStatus", "U_DECISION_BY", dsBatch.getColumnValues("usedid", ";"));
		ab.setActionProperty("editBatchStatus", "U_DECISION_DATE", dsBatch.getColumnValues("newstatusdate", ";"));
		ap.processActionBlock(ab);
	}
}