package sapphire.custom.danoneworld;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

/**
 * ------------------------------------------------------
 * SendEmailNotificationAqualab
 * ------------------------------------------------------
 * 
 * One e-mail is sent for each selected request, to the email adress of the user
 * defined in the field Requester Contact at the request level.
 *
 * Title: SendEmailNotificationAqualab Company: SPLIMS
 * 
 * @author Said MOJEMMI
 * @version 1.0 Copyright: Copyright (c) 2016
 * @throws SapphireException
 */

public class SendEmailAqualab extends BaseAction {

	private QueryProcessor qp = null;
	private ActionProcessor ap = null;

	public void processAction(PropertyList properties) throws SapphireException {
		Logger.logInfo("-----------------DEBUT ACTION : SendEmailNotificationAqualab-------------------");
		try {
			qp = this.getQueryProcessor();
			ap = this.getActionProcessor();

			String sRequestids = properties.getProperty("keyid1");
			
			/** Les variables globales*/
			
			String sRequestTab[] = sRequestids.split(";");
			String sBodyOfTheEmail = "";
			String sSampleDetails = "";
			String shader = "";
			String sfooter = "";
			String messageSuccess="Email(s) sent with success";
			String sTo = "";
			String sObject = "";
			
			/**
			 * ------------------------------------------------------
			 *  One e-mail is sent for each selected request.
			 * ------------------------------------------------------
			 */
			for(int i = 0 ; i<sRequestTab.length ; i++){
					
				String sRequestid = sRequestTab[i];
				/**
				 * ------------------------------------------------------
				 *  get Email address of the user defined in s_request u_requester_contact.
				 * ------------------------------------------------------
				 */
				StringBuilder sbEmail = new StringBuilder();
				sbEmail.append("SELECT u.email, req.notes, u_requester_contact ");
				sbEmail.append("FROM s_request req ");
				sbEmail.append("JOIN sysuser u ");
				sbEmail.append("ON u.sysuserid        = req.u_requester_contact ");
				sbEmail.append("WHERE req.s_requestid = '");
				sbEmail.append(sRequestid);
				sbEmail.append("'");
				DataSet dsEmail = qp.getSqlDataSet(sbEmail.toString());
				
				String sEmail = dsEmail.getValue(0, "email", "");
				String sNotes = dsEmail.getValue(0, "notes", "");
				String sRequesterContact = dsEmail.getValue(0, "u_requester_contact", "");				
				
				if(!sEmail.equals("")){
					/**
					 * ------------------------------------------------------
					 *  get body of the email.
					 * ------------------------------------------------------
					 */
					StringBuilder sbSampleDetails = new StringBuilder();
					sbSampleDetails.append("SELECT s.s_sampleid, ");
					sbSampleDetails.append("  s.sampledesc, ");
					sbSampleDetails.append("  s.physicalcondition, ");
					sbSampleDetails.append("  s.receiveddt, ");
					sbSampleDetails.append("  s.u_sampling_notes ");
					sbSampleDetails.append("FROM s_request req ");
					sbSampleDetails.append("JOIN s_sample s ");
					sbSampleDetails.append("ON s.requestid        = req.s_requestid ");
					sbSampleDetails.append("WHERE req.s_requestid ='");
					sbSampleDetails.append(sRequestid);
					sbSampleDetails.append("'");
					DataSet dsSampleDetails = qp.getSqlDataSet(sbSampleDetails.toString());
		
					for (int j = 0; j < dsSampleDetails.getRowCount(); j++) {
						
						String SampleID       = dsSampleDetails.getString(j, "s_sampleid", "");
						String Description    = dsSampleDetails.getString(j, "sampledesc", "");
						String PhysicalStatus = dsSampleDetails.getString(j, "physicalcondition", "");
						//String ReceivedDate   = dsSampleDetails.getValue(j, "receiveddt", "");
						
						String ReceivedDate = formatDate(dsSampleDetails.getCalendar(j, "receiveddt"), "dd/MM/yy");
						
						Logger.logInfo("---- ReceivedDate : "+ReceivedDate);
						
						
						String SamplingNotes  = dsSampleDetails.getString(j, "u_sampling_notes", "");
		
						
						sSampleDetails = sSampleDetails + "<tr>" + "<td>" + SampleID       + "</td>" + 
																   "<td>" + Description    + "</td>" +
																   "<td>" + PhysicalStatus + "</td>" + 
																   "<td>" + ReceivedDate   + "</td>" +
																   "<td>" + SamplingNotes  + "</td>" +
														  "</tr>";
					}
		
					shader  = 	"Dear customer,<br /><br />" + 
								"Your request has been well received at Aqualab and registered as " + sRequestid + ".<br /><br />"+
								"Please find in the table below the details of all the samples received. <br /><br />" +
								"Request notes : " +sNotes+"<br />";
		
					sfooter = "If you have any question concerning this request, please contact us at aqualab.reception@danone.com mentioning the Request ID given above." + "<br /><br />Best regards,<br>Aqualab";
		
					sBodyOfTheEmail = shader + 
									  "<table border=\"1\" style=\"width:100%;border-collapse: collapse;\">" + 
									  	"<tr>" + 
									  		"<th>Sample ID</th>" + 
									  		"<th>Description</th> " + 
									  		"<th>Physical Status</th> " + 
									  		"<th>Received date</th> "+ 
									  		"<th>Sampling Notes</th> " + 
									  	"</tr>" + sSampleDetails + "</table><br />" + sfooter;

					/**
					 * ------------------------------------------------------
					 *  Sende Mail
					 * ------------------------------------------------------
					 */			
					if(sEmail.length()==0){
						setError(new StringBuilder("No Email address was found for ").append(sRequesterContact).toString());
						throw new SapphireException();
					}
		
					sObject = "Aqualab "+ sRequestid +" received";
					sTo = sEmail;
					String sFrom = "aqualab.reception@danone.com";
					
					String ActionName = "SendEmail";
					ActionBlock abSM = new ActionBlock();
					abSM.setAction(ActionName, "SendMail", "1");
					abSM.setActionProperty(ActionName, "address", sTo);
					abSM.setActionProperty(ActionName, "from", sFrom);
					abSM.setActionProperty(ActionName, "message", sBodyOfTheEmail);
					abSM.setActionProperty(ActionName, "subject", sObject);
					abSM.setActionProperty(ActionName, "mailformat", "html");
					ap.processActionBlock(abSM);
					

					/**
					 * ------------------------------------------------------
					 * mise à jour la notified date quand en clic sur le nouveau bouton "Email Notification"
					 * ------------------------------------------------------
					 */		
					
					String ActionName1 = "EditNotifiedDate";
					ActionBlock abEditNotifiedDate = new ActionBlock();
					abEditNotifiedDate.setAction(ActionName1, "EditSDI", "1");
					abEditNotifiedDate.setActionProperty(ActionName1, "sdcid", "Request");
					abEditNotifiedDate.setActionProperty(ActionName1, "keyid1", sRequestid);
					abEditNotifiedDate.setActionProperty(ActionName1, "u_notified_date", "N");
		
					ap.processActionBlock(abEditNotifiedDate);
					
		
					properties.setProperty("message", messageSuccess);
			}else{
				setError("E-mail notification", TYPE_FAILURE, "The requester contact " + sRequesterContact + " for the request " + sRequestid + " has not addresses. <br />");
			}

			}
		} catch (Exception e) {
			Logger.logError("SendEmailNotification", (new StringBuffer("Exception - ").append(e.getMessage())).toString());
			throw new SapphireException((new StringBuffer("Exception - ").append(e.getMessage())).toString());
		}

		Logger.logInfo("-----------------FIN ACTION : SendEmailNotificationAqualab-------------------");

	}
	
	
	/**
	 * ------------------------------------------------------
	 * formating Date
	 * ------------------------------------------------------
	 */	
	
	private String formatDate(Calendar cal, String format) {

	    SimpleDateFormat sdf = new SimpleDateFormat(format);

	    if (cal != null) {
	      return sdf.format(cal.getTime());
	    } else
	      return "";

	  }


}

//END OF FILE
