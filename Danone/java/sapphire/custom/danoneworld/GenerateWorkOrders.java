package sapphire.custom.danoneworld;

import java.io.File;
import java.util.ArrayList;

import com.labvantage.sapphire.BaseCustom;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.ConnectionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

/**
 * Each time users click on "Generate Workorders" button:<br />
 * - The system checks that all analysis assigned to a sample linked to a selected request must be done in the same laboratory. The following error message could be display in the web application: "When using Workorder management, you must create one sample per External lab".<br />
 * - The system creates one workorder per request selected and per laboratory where analysis must be done. The following information are updated automatically by the system:<br />
 * <table>
 * <tr><th>Fields</th><th>Value</th></tr>
 * <tr><td><b>WorkOrder fields</b></td></tr>
 * <tr><td>WorkOrder Code</td><td>Managed by Sapphire</td></tr>
 * <tr><td>WorkOrder Status</td><td>"Initial"</td></tr>
 * <tr><td>Request Id</td><td>Current Request</td></tr>
 * <tr><td>Laboratory</td><td>Code	Current Laboratory</td></tr>
 * <tr><td>Created By</td><td>Current User</td></tr>
 * <tr><td>Created Date</td><td>Current Date</td></tr>
 * <tr><td><b>WorkOrder Items</b></td></tr>
 * <tr><td>WorkOrder Item Code</td>	<td>Managed by Sapphire</td></tr>
 * <tr><td>WorkOrder Code</td><td>Current WorkOrder</td></tr>
 * <tr><td>Sample Code</td><td>Current Sample</td></tr>
 * <tr><td>Analysis Code</td><td>Current Analysis Code</td></tr>
 * </table>
 * @author Rodolphe MIGNOT
 * @version 2 déc. 2011
 */
public class GenerateWorkOrders extends BaseAction {

	QueryProcessor qp;
	ActionProcessor ap;
	ArrayList<DataSet> alByRequest;
	String sSource;

	/**
	 * @param properties Contains:<br/>
	 * s_requestid Input request ids for which WorkOrders have to be generated.
	 */
	public void processAction(PropertyList properties) throws SapphireException {
		info("ACTION GenerateWorkOrders.processAction START");

		ap = getActionProcessor();
		qp = getQueryProcessor();

		String sRequestIds = properties.getProperty("keyid1", "");
		sSource = properties.getProperty("source", "");

		int ret = validateData(sRequestIds);
		if(ret == FAILURE)
			info("Action trigerred automatically from In Progress button, but request workorder flag is not checked.");
		else
			createWO();

		info("ACTION GenerateWorkOrders.processAction END");
	}

	private void createWO() throws ActionException {
		info("Procedure GenerateWorkOrders.createWO START");

		//For each request
		for (DataSet dsCurrentRequest : alByRequest) {

			String sCurRequest = dsCurrentRequest.getValue(0, "s_requestid");

			info("Processing request ", sCurRequest, " : ");

			//For each laboratory of a request
			dsCurrentRequest.sort("u_departmentid");
			ArrayList<DataSet> alByLaboratory = dsCurrentRequest.getGroupedDataSets("u_departmentid");
			for(DataSet dsCurrentLabo : alByLaboratory){

				String sCurrentLabo = dsCurrentLabo.getValue(0, "u_departmentid", "");

				info("Adding workorder for laboratory ", sCurrentLabo, " : ");
				ActionBlock ab = new ActionBlock();
				String sAN = "WOCreation_"+sCurrentLabo;
				ab.setAction(sAN, "AddSDI", "1");
				ab.setActionProperty(sAN, "sdcid", "WorkOrder");
				ab.setActionProperty(sAN, "status", "Initial");
				ab.setActionProperty(sAN, "requestid", sCurRequest);
				ab.setActionProperty(sAN, "laboratoryid", sCurrentLabo);
				ap.processActionBlock(ab);

				String sNewWorkOrderId = ab.getActionProperty(sAN, "newkeyid1");

				ActionBlock ab2 = new ActionBlock();
				sAN = "WOEdition_"+sCurrentLabo;
				ab2.setAction(sAN, "EditSDI", "1");
				ab2.setActionProperty(sAN, "sdcid", "WorkOrder");
				ab2.setActionProperty(sAN, "keyid1", sNewWorkOrderId);
				ab2.setActionProperty(sAN, "subject", sNewWorkOrderId);

				for(int i=0 ; i<dsCurrentLabo.getRowCount() ; i++){
					info("Creation of the work order item for sample ", dsCurrentLabo.getValue(i, "s_sampleid"));
					sAN = "WOItemCreation_"+i;
					ab2.setAction(sAN, "AddSDI", "1");
					ab2.setActionProperty(sAN, "sdcid", "WorkOrderItem");
					ab2.setActionProperty(sAN, "workorderid", sNewWorkOrderId);
					ab2.setActionProperty(sAN, "sampleid", dsCurrentLabo.getValue(i, "s_sampleid"));
					ab2.setActionProperty(sAN, "paramlisid", dsCurrentLabo.getValue(i, "paramlistid"));
					ab2.setActionProperty(sAN, "paramlistversionid", dsCurrentLabo.getValue(i, "paramlistversionid"));
					ab2.setActionProperty(sAN, "variantid", dsCurrentLabo.getValue(i, "variantid"));
					ab2.setActionProperty(sAN, "instanceid", dsCurrentLabo.getValue(i, "dataset"));
				}
				if(ab2.getActionCount() > 0)ap.processActionBlock(ab2);
			}
		}
		info("Procedure GenerateWorkOrders.createWO END");
	}

	/**
	 * Used to validate input data.<br />
	 * - Input requestid must not be null or empty.<br />
	 * - The system checks that all analysis assigned to a sample linked to a selected request must be done in the same laboratory. The following error message could be display in the web application: "When using Workorder management, you must create one sample per External lab".<br />
	 * @param sRequestIds Input request ids.
	 */
	private int validateData(String sRequestIds)throws SapphireException {
		info("Procedure GenerateWorkOrders.validateData START");
		if(sRequestIds == null || sRequestIds.length() == 0){
			throw new SapphireException("No requests were selected.");
		}

		//start Edit by TP mantis 0002403 et 0002402
		boolean bCanceled=false;
		DataSet dsRequestWOInfo = qp.getSqlDataSet(
				new StringBuilder("SELECT req.s_requestid, u_workorderid , status ")
				.append("FROM s_request req ")
				.append("JOIN u_workorder wo ON req.s_requestid=wo.requestid ")
				.append("WHERE  req.s_requestid IN ('").append(sRequestIds.replaceAll(";", "','")).append("') AND status <> 'Cancelled' ").toString());

		info("Workorder not Cancelled linked to selected requests : ");
		info(dsRequestWOInfo);
		if (dsRequestWOInfo.size()>0) {
			dsRequestWOInfo.showData();

			dsRequestWOInfo.sort("status");
			ArrayList<DataSet> alWOByStatus = dsRequestWOInfo.getGroupedDataSets("status");

			if (!(alWOByStatus.size()==1 && dsRequestWOInfo.getValue(0, "status", "").equals("Initial"))) {
				throw new SapphireException("At least one of requests or the request selected have (has) their workorder(s) to a status different that Initial or Cancelled");
			}
			else{
				bCanceled=true;
			}
		}
		// End Edit by TP mantis 0002403 et 0002402
		DataSet dsRequestInfo = qp.getSqlDataSet(
				new StringBuilder("SELECT req.s_requestid, sa.s_sampleid, sdi.paramlistid, sdi.paramlistversionid, sdi.variantid, sdi.dataset, sdi.u_departmentid ")
				.append("FROM s_request req ")
				.append("JOIN s_sample sa ON sa.requestid = req.s_requestid ")
				.append("JOIN sdidata sdi ON sdi.keyid1 = sa.s_sampleid ")
				.append("WHERE req.s_requestid IN ('").append(sRequestIds.replaceAll(";", "','")).append("') AND req.u_workorder = 'Y' ")
				.append("ORDER BY req.s_requestid, sa.s_sampleid ").toString());
		info("Analysis of samples linked to selected requests : ");
		info(dsRequestInfo);
		dsRequestInfo.showData();

		if(dsRequestInfo.getRowCount() == 0)
			if(sSource.equals("Automatic"))return FAILURE;
			else throw new SapphireException("No informations can be retrieved. Please verify analysis linked to the samples and flag 'Workorder' at request level.");

		//Group dataset by s_requestid
		alByRequest = dsRequestInfo.getGroupedDataSets("s_requestid");
		for (DataSet dsByRequest : alByRequest) {

			String sRefRequest = dsByRequest.getValue(0, "s_requestid", "");
			info("DataSet for request ", sRefRequest, " : ");
			info(dsByRequest);
			dsByRequest.showData();





			//Group dataset by s_sampleid
			ArrayList<DataSet> alBySample = dsByRequest.getGroupedDataSets("s_sampleid");
			for (DataSet dsBySample : alBySample) {

				String sRefSample = dsBySample.getValue(0, "s_sampleid", "");
				info("DataSet for sample ", sRefSample, " : ");
				info(dsBySample);
				dsBySample.showData();

				//Check laboratory equality for one sample
				String sRefLaboratory = dsBySample.getValue(0, "u_departmentid", "");
				for(int i=1 ; i < dsBySample.getRowCount() ; i++){
					String sCurLabo = dsBySample.getValue(i, "u_departmentid", "");
					if(!sRefLaboratory.equals(sCurLabo)){
						throw new SapphireException("When using Workorder management, you must create one sample per External lab.");
					}
				}
			}


		}

		// Start Edit by TP mantis 0002403 et 0002402
		if (bCanceled) {
			info("Cancel the workorder linked to the request ");
			ActionBlock ab = new ActionBlock();
			String sAN = "WOCancelled";
			ab.setAction(sAN, "EditSDI", "1");
			ab.setActionProperty(sAN, "sdcid", "WorkOrder");
			ab.setActionProperty(sAN, "keyid1",dsRequestWOInfo.getColumnValues("u_workorderid", ";"));
			ab.setActionProperty(sAN, "status", "Cancelled");
			ap.processActionBlock(ab);
		}
		// End Edit by TP mantis 0002403 et 0002402

		info("Procedure GenerateWorkOrders.validateData END");
		return SUCCESS;
	}

	/**
	 * @Description Write debug message in file sapphire.log
	 * @param String Message to write
	 */
	private void info(Object o) {

		String msg = "";
		if (o == null)
			msg = "CUST_SPLIMS: NULL OBJECT";
		else
			msg = new StringBuilder("CUST_SPLIMS: ").append(o.toString()).toString();

		Logger.logInfo(msg);
		//System.out.println(msg);

	}

	/**
	 * @Description Write debug message in file sapphire.log
	 * @param String Message to write
	 */
	private void info(Object... objects) {
		StringBuilder sb = new StringBuilder(100);
		for (int i = 0; i < objects.length; i++) {
			if (objects[i] == null)
				info(objects[i]);
			else if (objects[i] instanceof DataSet && ((DataSet) objects[i]).getRowCount() == 0) {
				sb.append("Aucune ligne retournée par la requete.");
			} else
				sb.append(objects[i].toString());
		}
		info(sb.toString());
	}

}

