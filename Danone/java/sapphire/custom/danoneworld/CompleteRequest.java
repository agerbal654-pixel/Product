package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

/**
 *
 * Permits to complete the previously selected requests.
 * 
 * @author wabboudi
 * @creation 2016/28/11
 * @page RequestList3
 * @FRS FRS_17 Danone Aladin
 *
 */

public class CompleteRequest extends BaseAction {

	QueryProcessor qp;
	ActionProcessor ap;

	public void processAction(PropertyList props) throws SapphireException {
		Logger.logInfo("CompletRequest Start...");

		// Init variables
		String sRequestid = props.getProperty("s_requestid");
		String[] tabRequestId = sRequestid.split(";");
		Logger.logInfo("sRequestid...=" + sRequestid);

		String sRequeststatus = props.getProperty("requeststatus");
		String[] tabRequestStatus = sRequeststatus.split(";");
		Logger.logInfo("sRequeststatus..=" + sRequeststatus);

		/* Variable for message error */
		StringBuilder sbMsgError = new StringBuilder("");

		String sUserId = connectionInfo.getSysuserId();

		for (int i = 0; i < tabRequestId.length; i++) {

			//Récupérer les WO
			DataSet dsRequest = this.getQueryProcessor().getSqlDataSet(
					new StringBuilder("SELECT  u_workorderid ")
							.append("  FROM   u_workorder ")
							.append(" WHERE   requestid = '")
							.append(tabRequestId[i]).append("' ").toString());
			String sLinkedWorkOrder = dsRequest.getColumnValues(
					"u_workorderid", ";");
			Logger.logInfo("sLinkedWorkOrder...=" + sLinkedWorkOrder);

			if (!tabRequestStatus[i].equals("InProgress")) {

				// afficher un msg d'erreur selon la status du request
				sbMsgError
						.append("<font color=\"red\"> <strong> Action failed: one of the selected requests ("
								+ tabRequestId[i]
								+ ") is not In Progress !</strong></font><br/>");
				Logger.logInfo("********sbMsgError.toString():"
						+ sbMsgError.toString());
				props.setProperty("msg", sbMsgError.toString());

			} else if (!sLinkedWorkOrder.equals("")) {

				// afficher un msg d'erreur selon le workorder
				sbMsgError
						.append("<font color=\"red\"> <strong> Action failed: one of the selected requests ("
								+ tabRequestId[i]
								+ ") is link to a WorkOrder !</strong> (WO: "
								+ dsRequest
										.getColumnValues("u_workorderid", ", ")
								+ ")</font><br/>");
				Logger.logInfo("********sbMsgError.toString():"
						+ sbMsgError.toString());
				props.setProperty("msg", sbMsgError.toString());

			} else {

				// Complete Request
				Logger.logInfo("Edit Request Start...");
				PropertyList pl1 = new PropertyList();
				pl1.setProperty("sdcid", "Request");
				pl1.setProperty("keyid1", tabRequestId[i]);
				pl1.setProperty("requeststatus", "Completed");
				getActionProcessor().processAction("EditSDI", "1", pl1);
				Logger.logInfo("Edit Request End...");

				// Récuperer les samples
				DataSet dsLinkedSample = this.getQueryProcessor()
						.getSqlDataSet(
								new StringBuilder(
										"SELECT   s_sampleid, samplestatus ")
										.append("  FROM   s_sample ")
										.append(" WHERE   requestid = '")
										.append(tabRequestId[i]).append("' ")
										.toString());
				String sLinkedSample = dsLinkedSample.getColumnValues(
						"s_sampleid", ";");
				String sLinkedSampleStatus = dsLinkedSample.getColumnValues(
						"samplestatus", ";");
				String[] tabSamplestatus = sLinkedSampleStatus.split(";");
				String[] tabSampleId = sLinkedSample.split(";");
				Logger.logInfo("sLinkedSample...=" + sLinkedSample);
				Logger.logInfo("sLinkedSampleStatus...=" + sLinkedSampleStatus);

				if (!tabSampleId[0].equals("")) {
					for (int t = 0; t < tabSampleId.length; t++) {
						if ((!tabSamplestatus[t].equals("Completed"))
								&& (!tabSamplestatus[t].equals("Cancelled"))) {
							// Complete Samples
							Logger.logInfo("Edit Sample Start...");
							PropertyList pl2 = new PropertyList();
							pl2.setProperty("sdcid", "Sample");
							pl2.setProperty("keyid1", tabSampleId[t]);
							pl2.setProperty("samplestatus", "Completed");
							pl2.setProperty("u_Completeled_by", sUserId);
							pl2.setProperty("u_Completeled_date", "N");
							getActionProcessor().processAction("EditSDI", "1",
									pl2);
						}
					}
				}

				// Message Operation succesful
				sbMsgError
						.append("<font color=\"green\"><strong>Operation Successful: Request "
								+ tabRequestId[i]
								+ " completed !</strong></font><br/>");
				Logger.logInfo("********sbMsgError.toString():"
						+ sbMsgError.toString());
				props.setProperty("msg", sbMsgError.toString());
			}
		}
	}
}
