package sapphire.custom.danoneworld;

import com.labvantage.opal.util.OpalUtil;

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;

public class ChangeSampleStatus extends BaseAction {

	private QueryProcessor qp;
	private ActionProcessor ap;

	public void processAction(PropertyList props) throws SapphireException {
		Logger.logInfo("ChangeSampleStatus", "Action ChangeSampleStatus START");

		ap = this.getActionProcessor();
		qp = this.getQueryProcessor();

		String sampleid = props.getProperty("keyid1", "");
		String status = props.getProperty("samplestatus", "");

		ActionBlock ab = new ActionBlock();
		String sAN = "editSampleStatus";
		ab.setAction(sAN, "EditSDI", "1");
		ab.setActionProperty(sAN, "sdcid", "Sample");
		ab.setActionProperty(sAN, "keyid1", sampleid);
		ab.setActionProperty(sAN, "samplestatus", status);


		DataSet dsSampleInfo = qp.getSqlDataSet(new StringBuilder(200)
		.append("SELECT sa.batchid, wi.workorderid  ")
		.append("FROM s_sample sa  ")
		.append("LEFT JOIN u_workorderitem wi ON wi.sampleid = sa.s_sampleid  ")
		.append("WHERE sa.s_sampleid IN ('").append(sampleid.replaceAll(";", "','")).append("')  ").toString());
		Logger.logDebug("ChangeSampleStatus", "Bathes and workorders linked to selected samples : ");
		Logger.logDebug("ChangeSampleStatus", dsSampleInfo);

		String sBatchId = OpalUtil.getUniqueValues(dsSampleInfo.getColumnValues("batchid", "','"), "','");
		if(sBatchId.length()>0){

			sAN = "SyncSDIBatchStatus";
			ab.setAction(sAN, "SyncSDIBatchStatus", "1");
			ab.setActionProperty(sAN, "keyid1", sBatchId);

			sAN = "SyncBatchConformity";
			ab.setAction(sAN, "SyncBatchConformity", "1");
			ab.setActionProperty(sAN, "keyid1", sBatchId);
		}

		String sWorkOrderId = OpalUtil.getUniqueValues(dsSampleInfo.getColumnValues("workorderid", "','"), "','");
		if(sWorkOrderId.length()>0){

			sAN = "SyncWOStatus";
			ab.setAction(sAN, "SyncWOStatus", "1");
			ab.setActionProperty(sAN, "workorderid", sBatchId);

		}


		ap.processActionBlock(ab);

		Logger.logInfo("ChangeSampleStatus", "Action ChangeSampleStatus END");
	}

}


