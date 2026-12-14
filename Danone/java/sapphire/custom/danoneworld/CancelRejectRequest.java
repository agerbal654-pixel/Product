package sapphire.custom.danoneworld;

import java.util.HashMap;

import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;

public class CancelRejectRequest extends BaseAction{

	QueryProcessor qp;
	ActionProcessor ap;

	public int processAction(String actionid, String actionversionid, HashMap properties) {

		//Init variables
		String sRequestid = (String)properties.get("keyid1");
		String sRemarks = (String)properties.get("remark");
		String sStatus = (String)properties.get("status");
		qp = this.getQueryProcessor();
		ap=this.getActionProcessor();
		String sUserId = connectionInfo.getSysuserId();
		//String sUserId = "rm";

		String [] tabSRequestid = sRequestid.split(";");
		try{
			ActionBlock ab = new ActionBlock();
			for(int i=0;i<tabSRequestid.length;i++){

				DataSet dsLinkedSample = qp.getSqlDataSet(
						new StringBuilder("SELECT   s_sampleid ")
						.append("  FROM   s_sample ")
						.append(" WHERE   requestid = '").append(tabSRequestid[i]).append("' ")
						.append("   AND samplestatus <> 'Closed' ").toString());

				String sLinkedSample = dsLinkedSample.getColumnValues("s_sampleid", ";");

				if(sStatus.equalsIgnoreCase("Cancelled")){

					//Cancel Request
					String ActionName = new StringBuilder("CancelRequest").append(i).toString();
					ab.setAction(ActionName, "EditSDI", "1");
					ab.setActionProperty(ActionName, "sdcid", "Request");
					ab.setActionProperty(ActionName, "keyid1", tabSRequestid[i]);
					ab.setActionProperty(ActionName, "requeststatus", sStatus);
					ab.setActionProperty(ActionName, "u_cancelled_date", "N");
					ab.setActionProperty(ActionName, "u_cancelled_by", sUserId);
					ab.setActionProperty(ActionName, "u_cancelled_remarks", sRemarks);

				}
				else if(sStatus.equalsIgnoreCase("Rejected")){

					//Reject request
					String ActionName = new StringBuilder("Rejection").append(i).toString();
					ab.setAction(ActionName, "EditSDI", "1");
					ab.setActionProperty(ActionName, "sdcid", "Request");
					ab.setActionProperty(ActionName, "keyid1", tabSRequestid[i]);
					ab.setActionProperty(ActionName, "requeststatus", sStatus);
					ab.setActionProperty(ActionName, "u_rejected_date", "N");
					ab.setActionProperty(ActionName, "u_rejected_by", sUserId);
					ab.setActionProperty(ActionName, "u_rejected_remarks", sRemarks);

				}

				if( dsLinkedSample.getRowCount() != 0 ){
					//Cancel Samples
					String ActionName2 = new StringBuilder("CancelSamples").append(i).toString();
					ab.setAction(ActionName2, "EditSDI", "1");
					ab.setActionProperty(ActionName2, "sdcid", "Sample");
					ab.setActionProperty(ActionName2, "keyid1", sLinkedSample);
					ab.setActionProperty(ActionName2, "samplestatus", "Cancelled");
					ab.setActionProperty(ActionName2, "u_cancelled_by", sUserId);
					ab.setActionProperty(ActionName2, "u_cancelled_date", "N");
				}

			}

			ap.processActionBlock(ab);
		}
		catch(ActionException ae){
			ae.printStackTrace();
			System.out.println(ae.getMessage());
			setError("EditRequestStatus", TYPE_FAILURE, new StringBuilder("Error during edition of request ").append(sRequestid).append(".<br>Error : ").append(ae.getMessage()).toString());
			return FAILURE;
		}

		return SUCCESS;
	}
}
