package sapphire.custom.danoneworld;

import java.util.HashMap;

import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;

public class CancelBatch extends BaseAction{

	QueryProcessor qp;
	ActionProcessor ap;

	public int processAction(String actionid, String actionversionid, HashMap properties) {

		//Init variables
		String sBatchId = (String)properties.get("keyid1");
		qp = this.getQueryProcessor();
		ap=this.getActionProcessor();
		String sUserId = connectionInfo.getSysuserId();
		String sAuditreason= properties.get("auditreason") == null ? "" : (String) properties.get("auditreason");
		//String sUserId = "rm";

		String [] tabBatchId = sBatchId.split(";");
		try{
			ActionBlock ab = new ActionBlock();
			for(int i=0;i<tabBatchId.length;i++){

				DataSet dsLinkedSample = qp.getSqlDataSet(
						new StringBuilder("SELECT   s_sampleid ")
						.append("  FROM   s_sample ")
						.append(" WHERE   batchid = '").append(tabBatchId[i]).append("' ").toString());

				String sLinkedSample = dsLinkedSample.getColumnValues("s_sampleid", ";");

				//Cancel Request
				String ActionName = new StringBuilder("CancelRequest").append(i).toString();
				ab.setAction(ActionName, "EditSDI", "1");
				ab.setActionProperty(ActionName, "sdcid", "Batch");
				ab.setActionProperty(ActionName, "keyid1", tabBatchId[i]);
				ab.setActionProperty(ActionName, "batchstatus", "C");
	            if(!sAuditreason.equals("")){
	            	ab.setActionProperty(ActionName,"auditreason", sAuditreason);
				}

				if(sLinkedSample.length()!=0){
					//Cancel Samples
					String ActionName2 = new StringBuilder("CancelSamples").append(i).toString();
					ab.setAction(ActionName2, "EditSDI", "1");
					ab.setActionProperty(ActionName2, "sdcid", "Sample");
					ab.setActionProperty(ActionName2, "keyid1", sLinkedSample);
					ab.setActionProperty(ActionName2, "samplestatus", "Cancelled");
					ab.setActionProperty(ActionName2, "u_cancelled_by", sUserId);
					ab.setActionProperty(ActionName2, "u_cancelled_date", "N");
		            if(!sAuditreason.equals("")){
		            	ab.setActionProperty(ActionName,"auditreason", sAuditreason);
					}
				}
			}

			ap.processActionBlock(ab);
		}
		catch(ActionException ae){
			ae.printStackTrace();
			System.out.println(ae.getMessage());
			setError("EditBatchStatus", TYPE_FAILURE, new StringBuilder("Error during edition of batch ").append(sBatchId).append(".<br>Error : ").append(ae.getMessage()).toString());
			return FAILURE;
		}

		return SUCCESS;
	}
}
