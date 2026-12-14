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
 * @author Maadallah Mohamed	
 * <BR>	SPLIMS LabVantage
 * @version SendEmailRequestComp.java
 * <BR> Creation: 05/23/2011
 */

public class SendEmailRequestComp extends BaseAction{

	private QueryProcessor qp = null;
	private ActionProcessor ap = null;

	public void processAction(PropertyList properties) throws SapphireException{
		Logger.logInfo("-----------------DEBUT ACTION : SendEmailNotification-------------------");
		try{
			String sRequestids = properties.getProperty("keyid1");
			String requesters = properties.getProperty("requester");
			String requesterSiteDescription = "";
			String adresses = "";
			String messageSuccess="Email(s) sent with success";
			String requesterContact;
			String requestId = "";
			String requestCompletedDate = "" ;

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
						"SELECT address.email " +
						"FROM address  " +
						"JOIN sdiaddress  " +
						"ON address.addressid = sdiaddress.addressid " +
				"WHERE sdiaddress.ADDRESSTYPE = 'Address' and sdiaddress.keyid1 = '").append(requestersTab[i]).append("' " +
				"AND sdiaddress.sdcid = 'User'").toString());
				dsAddress.showData();

				adresses = dsAddress.getColumnValues("email", ";");
				Logger.logInfo("adresses: "+ adresses);

				if(!adresses.equals("")){
					//Get the recipient site description and in progress date linked to the request
					DataSet dsRequest = qp.getSqlDataSet(new StringBuilder (
							"select r.REQUESTERID , r.U_REQUESTER_SITE, d.DEPARTMENTDESC , lv_rset.userdate('[%connectionid%]', r.U_COMPLETED_DATE) as U_COMPLETED_DATE , r.U_REQUESTER_CONTACT " +
							"FROM s_request r, department d WHERE r.s_requestid = '").append(sRequestTab[i]).append("' and r.u_requester_site = d.departmentid ").toString());
					dsRequest.showData();

					requesterSiteDescription = dsRequest.getString(0, "DEPARTMENTDESC", "");
					requesterContact = dsRequest.getValue(0, "U_REQUESTER_CONTACT", "");
					requestId = dsRequest.getValue(0, "r.REQUESTERID", "");
					requestCompletedDate = dsRequest.getValue(0, "U_COMPLETED_DATE", "");
						
					Logger.logInfo("requesterSiteDescription: "+ requesterSiteDescription);
					Logger.logInfo("requesterContact: "+ requesterContact);
					Logger.logInfo("requestId: "+ requestId);
					Logger.logInfo("requestCompletedDate: "+ requestCompletedDate);



					int k=0,l=0;

					Logger.logInfo("k: "+ k);
					Logger.logInfo("l: "+ l);

					//Beginning of the message
					StringBuilder corps = 
							new StringBuilder("Dear \r").append(requesterContact).append("\n\n")
							.append("The Request ")
							.append(sRequestTab[i])
							.append(" has been completed ")
							.append(" on ").append(requestCompletedDate)
							.append(".\r\n\r\n You can check the results. ");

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
					ab0.setActionProperty(ActionName, "address", adresses); // adresses
					ab0.setActionProperty(ActionName, "from", sSenderMail); // sSenderMail
					ab0.setActionProperty(ActionName, "message", corps.toString());
					ab0.setActionProperty(ActionName, "subject", new StringBuilder(requesterSiteDescription + " Request Completion").toString());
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
