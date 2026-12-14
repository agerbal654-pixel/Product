package sapphire.custom.danoneworld;


import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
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
 * <B>Description:</B> Action for sending an email notification about a sample
 * 						(One email sent per request)
 *
 * Page: RequestManageList
 *
 * @author Marc COUTURE
 * <BR>SPLIMS LabVantage
 * @version SendEmailNotifSample.java
 * <BR> Creation: 05/25/2011
 */

public class SendEmailNotifSample extends BaseAction{

	private QueryProcessor qp = null;
	private ActionProcessor ap = null;

	public void processAction(PropertyList properties) throws SapphireException{
		Logger.logInfo("-----------------DEBUT ACTION : SendEmailNotifSample-------------------");
		try{

			String sSampleids = properties.getProperty("keyid1");
			String adresses = "";
			String messageSuccess="Email(s) sent with success";
			String recipientSiteDesc = "";
			HashMap<String,String> hashMapRequesterContact = new HashMap<String,String>();
			HashMap<String,String> hashMapRequester = new HashMap<String,String>();
			String receiveddt = "",receiveddtTemp = "";
			HashMap<String,String> hashMapSampleStatus = new HashMap<String,String>();
			int p = 0;

			String sSampleTab[] = sSampleids.split(";");
			String sRequestTab[] = new String[sSampleTab.length];
			for(int j=0;j<sRequestTab.length;j++)
				sRequestTab[j] = "";

			qp = this.getQueryProcessor();
			ap = this.getActionProcessor();

			for(int i = 0;i<sSampleTab.length;i++){
				// Get requester contact, request ID and receiced date (format : MM/DD/YYYY) of the sample
				DataSet dsRequest = qp.getSqlDataSet(new StringBuilder(
						"SELECT r.u_requester_contact,r.s_requestid,to_char(s.receiveddt,'MM/dd/YYYY') as receivedDate,s.samplestatus " +
						"FROM s_request r " +
						"JOIN s_sample s " +
						"ON r.s_requestid = s.requestid " +
						"WHERE s.s_sampleid = '").append(sSampleTab[i]).append("'").toString());
				dsRequest.showData();

				String request = dsRequest.getString(0, "s_requestid", "");
				//Link the requester contact to his request
				hashMapRequesterContact.put(request, dsRequest.getString(0, "u_requester_contact", ""));
				Logger.logInfo("hashMapRequesterContact : " + hashMapRequesterContact.get(request));

				receiveddtTemp = dsRequest.getString(0, "receivedDate", "");
				if(!receiveddtTemp.equals("")){
					if(receiveddt.equals("")){
						receiveddt = receiveddtTemp;
					}
					else{
					  	String myFormatString = "MM/dd/yyyy";
					  	SimpleDateFormat df = new SimpleDateFormat(myFormatString);
						try {
							Date date1 = df.parse(receiveddt);
							Logger.logInfo("Date1 : " + date1);
							Date date2 = df.parse(receiveddtTemp);
							Logger.logInfo("Date2 : " + date2);
							if (date1.before(date2)){
								receiveddt = receiveddtTemp;
							}
						} catch (ParseException e) {
							e.printStackTrace();
						}
					}
				}
				//Link the sample status to their samples
				hashMapSampleStatus.put(sSampleTab[i], dsRequest.getString(0, "samplestatus", ""));

				//Get the number of differents requests
				if(!request.equals("")){
					hashMapRequester.put(sSampleTab[i], request);
					Logger.logInfo("hashMapRequester : " + hashMapRequester.get(sSampleTab[i]));
					boolean flag = false;
					for(int j = 0;j<sRequestTab.length;j++){
						if(sRequestTab[j].equals(request))
							flag = true;
					}
					if(flag == false){
						sRequestTab[p] = request;
						p++;
					}
				}
			}

			String sSampleRemarksTab[];
			String sSampleAcceptedTab[];
			String sSampleRejectedTab[];
			String sSampleAnalysesTab[];

			for(int i = 0 ; i<p ; i++){
				Logger.logInfo("hashMapRequesterContact : " + hashMapRequesterContact.get(sRequestTab[i]));
				//Get emails from the requester contact linked to the request
				DataSet dsAddress = qp.getSqlDataSet(new StringBuilder(
						"SELECT ad.email " +
						"FROM address ad " +
						"JOIN sdiaddress sad " +
						"ON ad.addressid = sad.addressid " +
						"WHERE sad.keyid1 = '").append(hashMapRequesterContact.get(sRequestTab[i])).append("' " +
						"AND sdcid = 'User'").toString());
				dsAddress.showData();

				adresses = dsAddress.getColumnValues("email", ";");
				Logger.logInfo("adresses: "+ adresses);

				if(!adresses.equals("")){
					//Get the recipient site description linked to the request
					DataSet dsRequest = qp.getSqlDataSet(new StringBuilder (
							"SELECT d.departmentdesc " +
							"FROM department d " +
							"JOIN s_request r " +
							"ON d.departmentid = r.u_recipient_site " +
							"WHERE r.s_requestid = '").append(sRequestTab[i]).append("'").toString());
					dsRequest.showData();

					recipientSiteDesc = dsRequest.getString(0, "departmentdesc", "");

					sSampleRemarksTab = new String[sSampleTab.length];
					sSampleAcceptedTab = new String[sSampleTab.length];
					sSampleRejectedTab = new String[sSampleTab.length];
					sSampleAnalysesTab = new String[sSampleTab.length];

					int k=0,l=0;

					/*Search if the sample is linked to the request,
				 	if yes, then, search if the sample is cancelled or if it is linked to analysis*/
					for(int j = 0;j<sSampleTab.length;j++){
						Logger.logInfo("hashMapRequester : "+hashMapRequester);
						Logger.logInfo("sSampleTab[j] : "+sSampleTab[j]);
						Logger.logInfo("sRequestTab[i] : "+sRequestTab[i]);
						if(hashMapRequester.get(sSampleTab[j]).equals(sRequestTab[i])){
							if(hashMapSampleStatus.get(sSampleTab[j]).equals("Cancelled")){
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
							else{
								sSampleAcceptedTab[l] = sSampleTab[j];
								//Get analysis linked to the sample
								DataSet dsSampleAnalyses = qp.getSqlDataSet(new StringBuilder(
										"SELECT paramlistid " +
										"FROM sdidata " +
										"WHERE sdcid = 'Sample' " +
										"AND keyid1 = '").append(sSampleTab[j]).append("'").toString());
								sSampleAnalysesTab[l] = dsSampleAnalyses.getColumnValues("paramlistid", ", ");
								Logger.logInfo("sSampleAnalysesTab[l] : " + sSampleAnalysesTab[l]);
								l++;
							}
						}
					}

					Logger.logInfo("k: "+ k);
					Logger.logInfo("l: "+ l);

					//Beginning of the message
					StringBuilder corps = new StringBuilder("SAMPLE ACKNOWLEDGEMENT\r\n\r\n" +
							"Dear requester,\r\n\r\n" +
							"Your samples ");

					for(int o = 0;o<l;o++){
						if(o == 0)
							corps.append(sSampleAcceptedTab[o]);
						else
							corps.append(", " + sSampleAcceptedTab[o]);
					}

					corps.append(" corresponding to your request ")
						.append(sRequestTab[i]).append(" were received on ")
						.append(receiveddt)
						.append(".\r\n");

					for(int m = 0;m<l;m++){

						if(!sSampleAnalysesTab[m].equals("")){
							if(m==0){
								corps.append("\r\n");
							}
							corps.append("Your samples ")
							.append(sSampleAcceptedTab[m])
							.append(" will be analyzed for ")
							.append(sSampleAnalysesTab[m])
							.append(".\r\n");
						}

					}

					if(sSampleRejectedTab[0] != null && !(sSampleRejectedTab[0].equals(""))){
						corps.append("\r\nUnfortunately we rejected samples for the following reasons:\r\n");

						for(int n = 0;n<k;n++){
							corps.append(sSampleRejectedTab[n] + " : " + sSampleRemarksTab[n] + "\r\n");
						}

					}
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
					ab0.setActionProperty(ActionName, "subject", new StringBuilder(recipientSiteDesc + " SAMPLE ACKNOWLEDGEMENT").toString());
					ap.processActionBlock(ab0);

					properties.setProperty("message", messageSuccess);
				}
				else{
					setError("E-mail notification", TYPE_FAILURE, "The requester contact " + hashMapRequesterContact.get(sRequestTab[i]) + " for the request " + sRequestTab[i] + " has not addresses. </br>");
				}
			}
		}
        catch (SapphireException sapph_e){
            Logger.logError("SendEmailNotifSample",(new StringBuffer("SapphireException - ").append(sapph_e.getMessage())).toString());
            throw new SapphireException((new StringBuffer("SapphireException - ").append(sapph_e.getMessage())).toString());
        }catch (Exception e) {
            Logger.logError("SendEmailNotifSample",(new StringBuffer("Exception - ").append(e.getMessage())).toString());
            throw new SapphireException((new StringBuffer("Exception - ").append(e.getMessage())).toString());
        }
		Logger.logInfo("-----------------FIN ACTION : SendEmailNotifSample-------------------");
	}
}
