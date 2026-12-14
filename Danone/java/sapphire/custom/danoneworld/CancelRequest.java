package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

/**
 * Permits to cancel the previously selected requests.
 * 
 * @author wabboudi
 * @creation 2016/11/29
 * @page RequestList3
 * @FRS FRS_17c Danone Aladin
 *
 */

public class CancelRequest extends BaseAction {

	QueryProcessor qp;
	ActionProcessor ap;

	public void processAction(PropertyList props) throws SapphireException {
		Logger.logInfo("CancelRequest Start...");

		// Init variables
		String sRequestid = props.getProperty("s_requestid", "");
		Logger.logInfo("sRequestid..." + sRequestid);
		String sRequeststatus = props.getProperty("requeststatus", "");
		Logger.logInfo("sRequeststatus.." + sRequeststatus);

		/* Variable for message error */
		StringBuilder sbMsgError = new StringBuilder("");

		String sUserId = connectionInfo.getSysuserId();
		String sAuditreason = props.getProperty("auditreason") == null ? ""
				: props.getProperty("auditreason");

		String[] tabRequestId = sRequestid.split(";");
		String[] tabRequestStatus = sRequeststatus.split(";");

		for (int i = 0; i < tabRequestId.length; i++) {

			// Récuperer les Requests

			DataSet dsRequest = this.getQueryProcessor().getSqlDataSet(
					new StringBuilder("SELECT  u_workorderid ")
							.append("  FROM   u_workorder ")
							.append(" WHERE   requestid = '")
							.append(tabRequestId[i]).append("' ").toString());

			String sLinkedWorkOrder = dsRequest.getColumnValues(
					"u_workorderid", ";");
			Logger.logInfo("sLinkedWorkOrder...=" + sLinkedWorkOrder);

			// afficher un msg d'erreur selon la status du request
			if (!tabRequestStatus[i].equals("InProgress")) {
				sbMsgError
						.append("<font color=\"red\"> <strong> Action failed: one of the selected requests (")
						.append(tabRequestId[i])
						.append(") is not In Progress !</strong></font><br/>");
				Logger.logInfo("********sbMsgError.toString():"
						+ sbMsgError.toString());
				props.setProperty("msg", sbMsgError.toString());

			}

			// afficher un msg d'erreur selon le workorder
			if (!dsRequest.getColumnValues("u_workorderid", ";").equals("")) {
				sbMsgError
						.append("<font color=\"red\"> <strong> Action failed: one of the selected requests (")
						.append(tabRequestId[i])
						.append(") is link to a WorkOrder !</strong></font><br/>");
				Logger.logInfo("********sbMsgError.toString():"
						+ sbMsgError.toString());
				props.setProperty("msg", sbMsgError.toString());

			}

			// Récuperer les samples
			DataSet dsLinkedSample = this.getQueryProcessor().getSqlDataSet(
					new StringBuilder("SELECT   s_sampleid ")
							.append("  FROM   s_sample ")
							.append(" WHERE   requestid = '")
							.append(tabRequestId[i]).append("' ").toString());

			String sLinkedSample = dsLinkedSample.getColumnValues("s_sampleid",
					";");
			String[] tabSampleId = sLinkedSample.split(";");
			Logger.logInfo("sLinkedSample...=" + sLinkedSample);

			// Récuperer les analyses
			DataSet dsLinkedAnalysis = this.getQueryProcessor().getSqlDataSet(
					new StringBuilder("SELECT  * ")
							.append("  FROM   sdidata ")
							.append(" WHERE   keyid1 IN ('")
							.append(dsLinkedSample.getColumnValues(
									"s_sampleid", "', '"))
							.append("') and sdcid = 'Sample' ").toString());

			String sLinkedAnalysis = dsLinkedAnalysis.getColumnValues(
					"paramlistid", ";");

			Logger.logInfo("sLinkedAnalysis...=" + sLinkedAnalysis);

			Logger.logInfo("Edit Status Start...");

			if (tabRequestStatus[i].equals("InProgress")
					&& sLinkedWorkOrder.equals("")) {
				Logger.logInfo("Edit Request Start...");

				// Cancel Request

				PropertyList pl1 = new PropertyList();
				pl1.setProperty("sdcid", "Request");
				pl1.setProperty("keyid1", tabRequestId[i]);

				pl1.setProperty("requeststatus", "Cancelled");
				if (!sAuditreason.equals("")) {
					pl1.setProperty("auditreason", sAuditreason);

				}

				getActionProcessor().processAction("EditSDI", "1", pl1);

				Logger.logInfo("sLinkedSample.length()"
						+ sLinkedSample.length());

				if (tabSampleId.length == 1 && tabSampleId[0].equals("")) {
					tabSampleId = new String[0];
				}
				for (int t = 0; t < tabSampleId.length; t++) {
					Logger.logInfo("Edit Sample Start...");

					// Cancel Samples

					PropertyList pl2 = new PropertyList();
					pl2.setProperty("sdcid", "Sample");
					pl2.setProperty("keyid1", tabSampleId[t]);

					pl2.setProperty("samplestatus", "Cancelled");
					pl2.setProperty("u_Canceleled_by", sUserId);

					pl2.setProperty("u_Canceleled_date", "N");
					if (!sAuditreason.equals("")) {
						pl2.setProperty("auditreason", sAuditreason);

					}
					getActionProcessor().processAction("EditSDI", "1", pl2);

					// Cancel Analysis

					Logger.logInfo("Edit Analysis Start...");

					PropertyList pl3 = new PropertyList();

					pl3.setProperty("sdcid", "DataSet");
					pl3.setProperty("keyid1", tabSampleId[t]);

					pl3.setProperty("keyid2",
							dsLinkedAnalysis.getColumnValues("keyid2", ";"));
					pl3.setProperty("keyid3",
							dsLinkedAnalysis.getColumnValues("keyid3", ";"));

					pl3.setProperty("propsmatch", "Y");
					pl3.setProperty("s_datasetstatus", "Cancelled");
					pl3.setProperty("u_cancelled_by", sUserId);
					pl3.setProperty("u_cancelled_date", "N");
					if (!sAuditreason.equals("")) {
						pl3.setProperty("auditreason", sAuditreason);

					}

					getActionProcessor().processAction("EditDataSet", "1", pl3);

				}

				sbMsgError
						.append("<font color=\"green\"> <strong> Action succsessful: ")
						.append(tabRequestId[i])
						.append(" is cancelled.</strong></font><br/>");
				props.setProperty("msg", sbMsgError.toString());
			}

		}

	}

}
