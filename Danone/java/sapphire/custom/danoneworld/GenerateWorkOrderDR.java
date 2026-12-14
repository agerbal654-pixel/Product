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
 * Copy of GenerateWorkOrders for the Danone Research project
 *
 * @author Ars�neGaud�
 * @version 2 d�c. 2016
 */
public class GenerateWorkOrderDR extends BaseAction {

	QueryProcessor qp;
	ActionProcessor ap;
	ArrayList<DataSet> alByRequest;
	String sSource;
	//double atb= 0; //Mantis 23624
	String Acurrency="";


	/**
	 * @param properties
	 *            Contains:<br/>
	 *            s_requestid Input request ids for which WorkOrders have to be
	 *            generated.
	 */
	public void processAction(PropertyList properties) throws SapphireException {
		info("ACTION GenerateWorkOrderDR.processAction START");

		ap = getActionProcessor();
		qp = getQueryProcessor();
		String sRequestIds = properties.getProperty("keyid1", "");
		sSource = properties.getProperty("source", "");

		int ret = validateData(sRequestIds);
		if (ret == FAILURE)
			info("Action trigerred automatically from In Progress button, but request workorder flag is not checked.");
		else
			createWO();

		info("ACTION GenerateWorkOrderDR.processAction END");
	}

	//Mantis 0023680 : Type double changed to float
	private void createWO() throws ActionException,SapphireException {
		info("Procedure GenerateWorkOrderDR.createWO START");

		// For each request
		for (DataSet dsCurrentRequest : alByRequest) {

			String sCurRequest = dsCurrentRequest.getValue(0, "s_requestid");
			float atb=0;
			info("Procedure GenerateWorkOrderDR.returnAmountToBill START");

			String sRefRequest = dsCurrentRequest.getValue(0, "s_requestid", "");
			info("DataSet for request ", sRefRequest, " : ");
			info(dsCurrentRequest);
			dsCurrentRequest.showData();

			// Group dataset by s_sampleid
			ArrayList<DataSet> alBySample = dsCurrentRequest
					.getGroupedDataSets("s_sampleid");
			for (DataSet dsBySample : alBySample) {

				String sRefSample = dsBySample.getValue(0, "s_sampleid", "");
				info("DataSet for sample ", sRefSample, " : ");
				info(dsBySample);
				dsBySample.showData();
				Acurrency=dsBySample.getValue(0, "currency", "");
				/*Price //Mantis 23624
				float price=0;
				float totalPrice=0;
				for (int i = 0; i < dsBySample.getRowCount(); i++) {
					String pp=dsBySample.getValue(i, "price").replace(",",".");
					if(pp.length()==0){
						price=0;
					}else{
						price = Float.parseFloat(pp); //dsBySample.getDouble(i, "price");
					}

					totalPrice=totalPrice+price;
				}
				atb=atb+totalPrice;
				*/
				// Check laboratory equality for one sample
				String sRefLaboratory = dsBySample.getValue(0,
						"u_departmentid", "");
				for (int i = 1; i < dsBySample.getRowCount(); i++) {
					String sCurLabo = dsBySample.getValue(i, "u_departmentid",
							"");
					if (!sRefLaboratory.equals(sCurLabo)) {
						throw new ActionException(
								"When using Workorder management, you must create one sample per External lab.");
					}
				}
			}


			/*Mantis 23624
			try {
				atb+=returnAmountToBillWI(sCurRequest);
			}
			catch(SapphireException e){
				throw new SapphireException(e);
			}
			*///

			info("Processing request ", sCurRequest, " : ");

			// Building the cc_email for the WO
			String sCurRequestNotes = dsCurrentRequest.getValue(0, "notes");
			String sCurRequesterMail = dsCurrentRequest.getValue(0, "reqemail");
			String sCurBackUpMail = dsCurrentRequest.getValue(0, "backupemail");

			if (sCurBackUpMail.equals("") || sCurBackUpMail == null) {
				sCurBackUpMail = "";
			} else {
				sCurBackUpMail = ";" + sCurBackUpMail;
			}

			if (sCurRequesterMail.equals("") || sCurRequesterMail == null) {
				sCurRequesterMail = "";
			} else {
				sCurRequesterMail = sCurRequesterMail;
			}

			// For each laboratory of a request
			dsCurrentRequest.sort("u_recipient_site");
			ArrayList<DataSet> alByLaboratory = dsCurrentRequest
					.getGroupedDataSets("u_recipient_site");
			for (DataSet dsCurrentLabo : alByLaboratory) {

				String sCurrentLabo = dsCurrentLabo.getValue(0,
						"u_recipient_site", "");

				info("Adding workorder for laboratory ", sCurrentLabo, " : ");
				ActionBlock ab = new ActionBlock();
				String sAN = "WOCreation_" + sCurrentLabo;
				ab.setAction(sAN, "AddSDI", "1");
				ab.setActionProperty(sAN, "sdcid", "WorkOrder");
				ab.setActionProperty(sAN, "status", "Initial");
				ab.setActionProperty(sAN, "requestid", sCurRequest);
				ab.setActionProperty(sAN, "laboratoryid", sCurrentLabo);
				ab.setActionProperty(sAN, "cc_email", sCurRequesterMail + sCurBackUpMail); //"compte.gpuma@danone.com" + sCurRequesterMail + sCurBackUpMail) : Mantis 23465
				ab.setActionProperty(sAN, "notes", sCurRequestNotes);
				ab.setActionProperty(sAN, "u_currency", Acurrency);
				//ab.setActionProperty(sAN, "u_amounttobill", Float.toString(atb));//Mantis 23624
				ap.processActionBlock(ab);

				String sNewWorkOrderId = ab.getActionProperty(sAN, "newkeyid1");
				
				String sLaboDesc = getLaboratoryDesc(sCurrentLabo);
				String sSubject = sCurrentLabo.equals("") ? sNewWorkOrderId : (new StringBuffer(sNewWorkOrderId).append(": ").append(sLaboDesc).toString());

				ActionBlock ab2 = new ActionBlock();
				sAN = "WOEdition_" + sCurrentLabo;
				ab2.setAction(sAN, "EditSDI", "1");
				ab2.setActionProperty(sAN, "sdcid", "WorkOrder");
				ab2.setActionProperty(sAN, "keyid1", sNewWorkOrderId);
				ab2.setActionProperty(sAN, "subject", sSubject);

				for (int i = 0; i < dsCurrentLabo.getRowCount(); i++) {
					info("Creation of the work order item for sample ",
							dsCurrentLabo.getValue(i, "s_sampleid"));
					sAN = "WOItemCreation_" + i;
					ab2.setAction(sAN, "AddSDI", "1");
					ab2.setActionProperty(sAN, "sdcid", "WorkOrderItem");
					ab2.setActionProperty(sAN, "workorderid", sNewWorkOrderId);
					ab2.setActionProperty(sAN, "sampleid",
							dsCurrentLabo.getValue(i, "s_sampleid"));
					ab2.setActionProperty(sAN, "paramlisid",
							dsCurrentLabo.getValue(i, "paramlistid"));
					ab2.setActionProperty(sAN, "paramlistversionid",
							dsCurrentLabo.getValue(i, "paramlistversionid"));
					ab2.setActionProperty(sAN, "variantid",
							dsCurrentLabo.getValue(i, "variantid"));
					ab2.setActionProperty(sAN, "instanceid",
							dsCurrentLabo.getValue(i, "dataset"));
				}
				if (ab2.getActionCount() > 0)
					ap.processActionBlock(ab2);
			}
		}
		info("Procedure GenerateWorkOrderDR.createWO END");
	}

	/**
	 * Used to validate input data.<br />
	 * - Input requestid must not be null or empty.<br />
	 * - The system checks that all analysis assigned to a sample linked to a
	 * selected request must be done in the same laboratory. The following error
	 * message could be display in the web application:
	 * "When using Workorder management, you must create one sample per External lab"
	 * .<br />
	 *
	 * @param sRequestIds
	 *            Input request ids.
	 */
	private int validateData(String sRequestIds) throws SapphireException {
		info("Procedure GenerateWorkOrderDR.validateData START");
		if (sRequestIds == null || sRequestIds.length() == 0) {
			throw new SapphireException("No requests were selected.");
		}

		DataSet dsRequestInfo = qp
		.getSqlDataSet(new StringBuilder(
				"SELECT req.s_requestid, sa.s_sampleid, sdi.paramlistid, sdi.paramlistversionid, sdi.variantid, sdi.dataset, sdi.u_departmentid, req.u_recipient_site, req.notes, us.email reqemail, bu.email backupemail, adpt.price, adpt.currency ")
				.append("FROM s_request req ")
				.append("JOIN s_sample sa ON sa.requestid = req.s_requestid ")
				.append("JOIN sdidata sdi ON sdi.keyid1 = sa.s_sampleid ")
				.append("LEFT JOIN u_analyticdept adpt ON adpt.u_sdcid = 'ParamList' AND adpt.u_keyid1 = sdi.paramlistid AND adpt.u_keyid2 = sdi.paramlistversionid AND adpt.u_keyid3 = sdi.variantid AND adpt.departmentid = req.u_recipient_site ")
				.append("LEFT JOIN sysuser us ON us.sysuserid = req.u_requester_contact ")
				.append("LEFT JOIN sysuser bu ON bu.sysuserid = req.u_backupcontact ")
				.append("WHERE req.s_requestid in ('")
				.append(sRequestIds.replaceAll(";","','"))
				.append("') AND sdi.sdcid in ('DataSet', 'Sample', 'SDIWorkItem') AND req.u_workorder = 'Y' ")
				.append("ORDER BY req.s_requestid, sa.s_sampleid ")
				.toString());
		info("Analysis of samples linked to selected requests : ");
		info(dsRequestInfo);
		dsRequestInfo.showData();

		// Group dataset by s_requestid
		alByRequest = dsRequestInfo.getGroupedDataSets("s_requestid");

		// start Edit by TP mantis 0002403 et 0002402
		boolean bCanceled = false;
		DataSet dsRequestWOInfo = qp.getSqlDataSet(new StringBuilder(
				"SELECT req.s_requestid, u_workorderid , status ")
				.append("FROM s_request req ")
				.append("JOIN u_workorder wo ON req.s_requestid=wo.requestid ")
				.append("WHERE  req.s_requestid IN ('")
				.append(sRequestIds.replaceAll(";", "','"))
				.append("') AND status <> 'Cancelled' ").toString());

		info("Workorder not Cancelled linked to selected requests : ");
		info(dsRequestWOInfo);
		if (dsRequestWOInfo.size() > 0) {
			dsRequestWOInfo.showData();

			dsRequestWOInfo.sort("status");
			ArrayList<DataSet> alWOByStatus = dsRequestWOInfo
					.getGroupedDataSets("status");

			if (!(alWOByStatus.size() == 1 && dsRequestWOInfo.getValue(0,
					"status", "").equals("Initial"))) {
				throw new SapphireException(
						"At least one of requests or the request selected have (has) their workorder(s) to a status different that Initial or Cancelled");
			} else {
				bCanceled = true;
			}
		}
		// End Edit by TP mantis 0002403 et 0002402


		// Start Edit by TP mantis 0002403 et 0002402
		if (bCanceled) {
			info("Cancel the workorder linked to the request ");
			ActionBlock ab = new ActionBlock();
			String sAN = "WOCancelled";
			ab.setAction(sAN, "EditSDI", "1");
			ab.setActionProperty(sAN, "sdcid", "WorkOrder");
			ab.setActionProperty(sAN, "keyid1",
					dsRequestWOInfo.getColumnValues("u_workorderid", ";"));
			ab.setActionProperty(sAN, "status", "Cancelled");
			ap.processActionBlock(ab);
		}
		// End Edit by TP mantis 0002403 et 0002402
		info("Procedure GenerateWorkOrderDR.validateData END");
		return SUCCESS;
	}

	/**
	 * @Description Write debug message in file sapphire.log
	 * @param String
	 *            Message to write
	 */
	private void info(Object o) {

		String msg = "";
		if (o == null)
			msg = "CUST_SPLIMS: NULL OBJECT";
		else
			msg = new StringBuilder("CUST_SPLIMS: ").append(o.toString())
					.toString();

		Logger.logInfo(msg);
		// System.out.println(msg);

	}

	/**
	 * @Description Write debug message in file sapphire.log
	 * @param String
	 *            Message to write
	 */
	private void info(Object... objects) {
		StringBuilder sb = new StringBuilder(100);
		for (int i = 0; i < objects.length; i++) {
			if (objects[i] == null)
				info(objects[i]);
			else if (objects[i] instanceof DataSet
					&& ((DataSet) objects[i]).getRowCount() == 0) {
				sb.append("Aucune ligne retourn�e par la requete.");
			} else
				sb.append(objects[i].toString());
		}
		info(sb.toString());
	}

	/*
	private String returnAmountToBill(String sRequest) throws SapphireException{
		info("Procedure GenerateWorkOrderDR.returnAmountToBill START");
		double atb=0;
		DataSet dsRequestInfo = qp
		.getSqlDataSet(new StringBuilder(
				"SELECT req.s_requestid, sa.s_sampleid, sdi.paramlistid, sdi.paramlistversionid, sdi.variantid, sdi.dataset, sdi.u_departmentid, req.u_recipient_site, req.notes, us.email reqemail, bu.email backupemail, adpt.price, adpt.currency ")
				.append("FROM s_request req ")
				.append("JOIN s_sample sa ON sa.requestid = req.s_requestid ")
				.append("JOIN sdidata sdi ON sdi.keyid1 = sa.s_sampleid ")
				.append("LEFT JOIN u_analyticdept adpt ON adpt.u_sdcid = 'ParamList' AND adpt.u_keyid1 = sdi.paramlistid AND adpt.u_keyid2 = sdi.paramlistversionid AND adpt.u_keyid3 = sdi.variantid AND adpt.departmentid = req.u_recipient_site ")
				.append("LEFT JOIN sysuser us ON us.sysuserid = req.u_requester_contact ")
				.append("LEFT JOIN sysuser bu ON bu.sysuserid = req.u_backupcontact ")
				.append("WHERE req.s_requestid = '")
				.append(sRequest)
				.append("' AND req.u_workorder = 'Y' ")
				.append("ORDER BY req.s_requestid, sa.s_sampleid ")
				.toString());
		info("Analysis of samples linked to selected requests : ");
		info(dsRequestInfo);
		dsRequestInfo.showData();

		// Group dataset by s_requestid
		alByRequest = dsRequestInfo.getGroupedDataSets("s_requestid");
		for (DataSet dsCurrentRequest : alByRequest) {

			String sRefRequest = dsCurrentRequest.getValue(0, "s_requestid", "");
			info("DataSet for request ", sRefRequest, " : ");
			info(dsCurrentRequest);
			dsCurrentRequest.showData();

			// Group dataset by s_sampleid
			ArrayList<DataSet> alBySample = dsCurrentRequest
					.getGroupedDataSets("s_sampleid");
			for (DataSet dsBySample : alBySample) {

				String sRefSample = dsBySample.getValue(0, "s_sampleid", "");
				info("DataSet for sample ", sRefSample, " : ");
				info(dsBySample);
				dsBySample.showData();
				Acurrency=dsBySample.getValue(0, "currency", "");
				//Price
				double price=0;
				double totalPrice=0;
				for (int i = 0; i < dsBySample.getRowCount(); i++) {
					String pp=dsBySample.getValue(i, "price");
					if(pp.length()==0){
						price=0;
					}else{
						price = dsBySample.getDouble(i, "price");

					}

					totalPrice=totalPrice+price;
				}
				atb=atb+totalPrice;
				// Check laboratory equality for one sample
				String sRefLaboratory = dsBySample.getValue(0,
						"u_departmentid", "");
				for (int i = 1; i < dsBySample.getRowCount(); i++) {
					String sCurLabo = dsBySample.getValue(i, "u_departmentid",
							"");
					if (!sRefLaboratory.equals(sCurLabo)) {
						throw new ActionException(
								"When using Workorder management, you must create one sample per External lab.");
					}
				}
			}
		}

		DataSet dsRequestInfoWorkItem = qp
		.getSqlDataSet(new StringBuilder(
				"SELECT req.s_requestid, sa.s_sampleid,sdwi.workitemid, sdwi.workiteminstance, adpt.price, adpt.currency ")
				.append("FROM s_request req ")
				.append("JOIN s_sample sa ON sa.requestid = req.s_requestid ")
				.append("LEFT JOIN sdiworkitem sdwi on sdwi.keyid1 = sa.s_sampleid ")
				.append("LEFT JOIN u_analyticdept adpt ON adpt.u_sdcid = 'WorkItem' AND adpt.u_keyid1 = sdwi.workitemid AND adpt.u_keyid2 = sdwi.workiteminstance AND adpt.departmentid = req.u_recipient_site ")
				.append("WHERE req.s_requestid = '")
				.append(sRequest)
				.append("' AND req.u_workorder = 'Y' ")
				.append("ORDER BY req.s_requestid, sa.s_sampleid ")
				.toString());
		info("Analysis of samples linked to selected requests : ");
		info(dsRequestInfoWorkItem);
		dsRequestInfoWorkItem.showData();

		// Group dataset by s_requestid
		alByRequest = dsRequestInfoWorkItem.getGroupedDataSets("s_requestid");
		for (DataSet dsCurrentRequest : alByRequest) {

			String sRefRequest = dsCurrentRequest.getValue(0, "s_requestid", "");
			info("DataSet for request ", sRefRequest, " : ");
			info(dsCurrentRequest);
			dsCurrentRequest.showData();

			// Group dataset by s_sampleid
			ArrayList<DataSet> alBySample = dsCurrentRequest
					.getGroupedDataSets("s_sampleid");
			for (DataSet dsBySample : alBySample) {

				String sRefSample = dsBySample.getValue(0, "s_sampleid", "");
				info("DataSet for sample ", sRefSample, " : ");
				info(dsBySample);
				dsBySample.showData();
				Acurrency=dsBySample.getValue(0, "currency", "");
				//Price
				double price=0;
				double totalPrice=0;
				for (int i = 0; i < dsBySample.getRowCount(); i++) {
					String pp=dsBySample.getValue(i, "price").replace(",",".");
					if(pp.length()==0){
						price=0;
					}else{
						price = dsBySample.getDouble(i, "price");

					}

					totalPrice=totalPrice+price;
				}
				atb=atb+totalPrice;
				// Check laboratory equality for one sample
				String sRefLaboratory = dsBySample.getValue(0,
						"u_departmentid", "");
				for (int i = 1; i < dsBySample.getRowCount(); i++) {
					String sCurLabo = dsBySample.getValue(i, "u_departmentid",
							"");
					if (!sRefLaboratory.equals(sCurLabo)) {
						throw new ActionException(
								"When using Workorder management, you must create one sample per External lab.");
					}
				}
			}
		}

		if (atb==0){
			return "";
		}
		else{
			return Double.toString(atb);
		}
	}
	*/

	//	Mantis 23624
	private float returnAmountToBillWI(String sRequest) throws SapphireException{
		info("Procedure GenerateWorkOrderDR.returnAmountToBill START");
		float atb=0;

		DataSet dsRequestInfoWorkItem = qp
		.getSqlDataSet(new StringBuilder(
				"SELECT req.s_requestid, sa.s_sampleid,sdwi.workitemid, sdwi.workiteminstance, adpt.price, adpt.currency ")
				.append("FROM s_request req ")
				.append("JOIN s_sample sa ON sa.requestid = req.s_requestid ")
				.append("LEFT JOIN sdiworkitem sdwi on sdwi.keyid1 = sa.s_sampleid ")
				.append("LEFT JOIN u_analyticdept adpt ON adpt.u_sdcid = 'WorkItem' AND adpt.u_keyid1 = sdwi.workitemid AND adpt.u_keyid2 = sdwi.workiteminstance AND adpt.departmentid = req.u_recipient_site ")
				.append("WHERE req.s_requestid = '")
				.append(sRequest)
				.append("' AND req.u_workorder = 'Y' ")
				.append("ORDER BY req.s_requestid, sa.s_sampleid ")
				.toString());
		info("Analysis of samples linked to selected requests : ");
		info(dsRequestInfoWorkItem);
		dsRequestInfoWorkItem.showData();

		// Group dataset by s_requestid
		ArrayList<DataSet> alByRequestWI = dsRequestInfoWorkItem.getGroupedDataSets("s_requestid");
		for (DataSet dsCurrentRequest : alByRequestWI) {

			String sRefRequest = dsCurrentRequest.getValue(0, "s_requestid", "");
			info("DataSet for request ", sRefRequest, " : ");
			info(dsCurrentRequest);
			dsCurrentRequest.showData();

			// Group dataset by s_sampleid
			ArrayList<DataSet> alBySample = dsCurrentRequest
					.getGroupedDataSets("s_sampleid");
			for (DataSet dsBySample : alBySample) {

				String sRefSample = dsBySample.getValue(0, "s_sampleid", "");
				info("DataSet for sample ", sRefSample, " : ");
				info(dsBySample);
				dsBySample.showData();
				Acurrency=dsBySample.getValue(0, "currency", "");
				//Price
				float price=0;
				float totalPrice=0;
				for (int i = 0; i < dsBySample.getRowCount(); i++) {
					String pp=dsBySample.getValue(i, "price").replace(",",".");
					if(pp.length()==0){
						price=0;
					}else{
						price = Float.parseFloat(pp); //dsBySample.getDouble(i, "price");
					}

					totalPrice=totalPrice+price;
				}
				atb=atb+totalPrice;
				// Check laboratory equality for one sample
				String sRefLaboratory = dsBySample.getValue(0,
						"u_departmentid", "");
				for (int i = 1; i < dsBySample.getRowCount(); i++) {
					String sCurLabo = dsBySample.getValue(i, "u_departmentid",
							"");
					if (!sRefLaboratory.equals(sCurLabo)) {
						throw new ActionException(
								"When using Workorder management, you must create one sample per External lab.");
					}
				}
			}
		}
		return atb;
	}
	
	private String getLaboratoryDesc(String sLaboratory) throws SapphireException{
		info("Procedure GenerateWorkOrderDR.getLaboratoryDesc START");
		String sLaboDesc = "";
		
		StringBuffer sbSQL = new StringBuffer();
		sbSQL.append("SELECT departmentid, departmentdesc ");
		sbSQL.append("FROM department ");
		sbSQL.append("WHERE departmentid='").append(sLaboratory).append("' ");
		
		DataSet dsLabo = this.getQueryProcessor().getSqlDataSet(sbSQL.toString());
		
		if(dsLabo.getRowCount()>0){
			sLaboDesc = dsLabo.getString(0, "departmentdesc", "");
		}
		
		info("Procedure GenerateWorkOrderDR.getLaboratoryDesc END");
		return sLaboDesc;
	
	
	}
}
