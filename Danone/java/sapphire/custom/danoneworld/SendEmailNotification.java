package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

/**
 * Projet Danone SAB
 *
 * <B>Description:</B> Action for sending an email notification about a request
 *
 * Page: RequestManageList
 *
 * @author Marc COUTURE
 * <BR>SPLIMS LabVantage
 * @version SendEmailNotification.java
 * <BR> Creation: 05/23/2011
 */

public class SendEmailNotification extends BaseAction{

	private QueryProcessor qp = null;
	private ActionProcessor ap = null;

	public void processAction(PropertyList properties) throws SapphireException{
		Logger.logInfo("-----------------DEBUT ACTION : SendEmailNotification-------------------");
		try{
			String sRequestids = properties.getProperty("keyid1");
			String requesters = properties.getProperty("requester");
			String recipientSiteDesc = "";
			String adresses = "";
			String messageSuccess="Email(s) sent with success";
			String receptionDate;

			qp = this.getQueryProcessor();
			ap = this.getActionProcessor();

			Logger.logInfo("keyid1: "+ sRequestids);
			Logger.logInfo("requester: "+ requesters);

			String sRequestTab[] = sRequestids.split(";");
			String requestersTab[] = requesters.split(";");
			String sSampleTab[];
			String sSampleRemarksTab[];
			String sSampleStatusTab[];
			String sSampleAcceptedTab[];
			String sSampleRejectedTab[];

			for(int i = 0 ; i<sRequestTab.length ; i++){
				//Get emails from the requester contact linked to the request
				DataSet dsAddress = qp.getSqlDataSet(new StringBuilder(
						"SELECT ad.email " +
						"FROM address ad " +
						"JOIN sdiaddress sad " +
						"ON ad.addressid = sad.addressid " +
				"WHERE sad.keyid1 = '").append(requestersTab[i]).append("' " +
				"AND sdcid = 'User'").toString());
				dsAddress.showData();

				adresses = dsAddress.getColumnValues("email", ";");
				Logger.logInfo("adresses: "+ adresses);

				if(!adresses.equals("")){
					//Get the recipient site description and in progress date linked to the request
					DataSet dsRequest = qp.getSqlDataSet(new StringBuilder (
							"SELECT d.departmentdesc, to_char(r.u_inprogress_date,'MM/dd/YYYY') as dateprogress " +
							"FROM department d " +
							"JOIN s_request r " +
							"ON d.departmentid = r.u_recipient_site " +
					"WHERE r.s_requestid = '").append(sRequestTab[i]).append("'").toString());
					dsRequest.showData();

					recipientSiteDesc = dsRequest.getString(0, "departmentdesc", "");
					receptionDate = dsRequest.getValue(0, "dateprogress", "").replaceAll("\\s", "");
					Logger.logInfo("recipientSiteDesc: "+ recipientSiteDesc);
					Logger.logInfo("receptionDate: "+ receptionDate);

					//Get sample ID and sample status from samples linked to the request
					DataSet dsSample = qp.getSqlDataSet(new StringBuilder(
							"SELECT s_sampleid,samplestatus " +
							"FROM s_sample " +
					"WHERE requestid ='").append(sRequestTab[i]).append("'").toString());
					dsSample.showData();

					sSampleTab = new String[dsSample.getRowCount()];
					sSampleStatusTab = new String[dsSample.getRowCount()];
					sSampleRemarksTab = new String[dsSample.getRowCount()];
					sSampleAcceptedTab = new String[dsSample.getRowCount()];
					sSampleRejectedTab = new String[dsSample.getRowCount()];

					int k=0,l=0;

					//Search if the sample is rejected or not
					for(int j = 0;j<dsSample.getRowCount();j++){
						sSampleTab[j] = dsSample.getString(j, "s_sampleid", "");
						sSampleStatusTab[j] = dsSample.getString(j, "samplestatus", "");
						if(sSampleStatusTab[j].equals("Cancelled")){
							sSampleRejectedTab[k] = sSampleTab[j];
							//Get the reason why this sample is rejected
							DataSet dsSampleRemarks = qp.getSqlDataSet(new StringBuilder(
									"SELECT reason " +
									"FROM tracelog " +
									"WHERE sdcid = 'Sample' " +
							"AND keyid1 ='").append(sSampleTab[j]).append("'").toString());
							sSampleRemarksTab[k] = dsSampleRemarks.getString(0, "reason", "");
							if(sSampleRemarksTab[k].equals(""))
								sSampleRemarksTab[k] = "No Cancelled Remarks";
							k++;
						}
						else {
							sSampleAcceptedTab[l] = sSampleTab[j];
							l++;
						}
					}

					Logger.logInfo("k: "+ k);
					Logger.logInfo("l: "+ l);

					//Beginning of the message
					StringBuilder corps = new StringBuilder("REQUEST ACKNOWLEDGEMENT\r\n\r\n" +
							"Dear requester,\r\n\r\n" +
					"Your request ").append(sRequestTab[i]).append(" was well received by the ").append(recipientSiteDesc).append(" on ").append(receptionDate).append(".\r\n\r\n" +
					"Your request is accepted for samples ");

					for(int m = 0;m<l;m++){
						if(m == 0)
							corps.append(sSampleAcceptedTab[m]);
						else
							corps.append(", " + sSampleAcceptedTab[m]);
					}
					if (k!=0){
						corps.append(".\r\n\r\n" +
						"Your request is rejected for samples for the following reasons:\r\n");

						for(int n = 0;n<k;n++){
							corps.append(sSampleRejectedTab[n] + " : " + sSampleRemarksTab[n] + "\r\n");
						}
					}
					else corps.append(".\r\n" );

					corps.append(
							"\r\nPlease contact us for additional information.\r\n\r\n" +
							"Best regards,\r\n" +
					"The ").append(recipientSiteDesc).append(" Team");
					//End of the message

					String sSenderMail = qp.getSqlDataSet(
							new StringBuilder("SELECT email FROM sysuser WHERE sysuserid='")
							.append(connectionInfo.getSysuserId()).append("' ").toString()
					)
					.getValue(0, "email", "");
					if(sSenderMail.length()==0){
						setError(new StringBuilder("No Email address was found for ").append(connectionInfo.getSysuserName()).toString());
						throw new SapphireException();
					}

					String ActionName = "SendEmail";
					ActionBlock ab0 = new ActionBlock();
					ab0.setAction(ActionName, "SendMail", "1");
					ab0.setActionProperty(ActionName, "address", adresses);
					ab0.setActionProperty(ActionName, "from", sSenderMail);
					ab0.setActionProperty(ActionName, "message", corps.toString());
					ab0.setActionProperty(ActionName, "subject", new StringBuilder(recipientSiteDesc + " REQUEST ACKNOWLEDGEMENT").toString());
					ap.processActionBlock(ab0);

					properties.setProperty("message", messageSuccess);
				}
				else{
					setError("E-mail notification", TYPE_FAILURE, "The requester contact " + requestersTab[i] + " for the request " + sRequestTab[i] + " has not addresses. </br>");
				}
			}

		}catch (SapphireException sapph_e){
			Logger.logError("SendEmailNotification",(new StringBuffer("SapphireException - ").append(sapph_e.getMessage())).toString());
			throw new SapphireException((new StringBuffer("SapphireException - ").append(sapph_e.getMessage())).toString());
		}catch (Exception e) {
			Logger.logError("SendEmailNotification",(new StringBuffer("Exception - ").append(e.getMessage())).toString());
			throw new SapphireException((new StringBuffer("Exception - ").append(e.getMessage())).toString());
		}

		Logger.logInfo("-----------------FIN ACTION : SendEmailNotification-------------------");
	}
}
