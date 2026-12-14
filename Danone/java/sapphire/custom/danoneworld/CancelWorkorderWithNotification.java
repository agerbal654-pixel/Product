package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class CancelWorkorderWithNotification extends BaseAction {
	/**
	 * <p>Title:  CancelWorkorderWithNotification</p>
	 * <p>Description: cf. document "161110_FDS_BAMBOO_SMILE_2.0_V9.1.docx => FRS_026_b : button Cancel</p>
	 * <p>Action used to cancel a workorder:
	 * - Cancel the workorder<br
	 * - Update u_cancellationreason<br>
	 * - Send notification<br>
	 * </p>
	 * @version <BR>Company: SPLIMS
	 *			<BR>$Author: dsoares $
	 *			<BR>$Source: /extra/CVS/profserv/DanoneWorld/java/sapphire/custom/danoneworld/CancelWorkorderWithNotification.java,v $
	 *			<BR>$version: 1.0 $
	 *			<BR>$Date: 2021/07/30 07:14:18 $
	 */
	
	private String sKeyid1s;
	private String sCancellationReason;
	private DataSet dsWorkorderForNotification;
	
	public void processAction(PropertyList props) throws SapphireException{
		

		Logger.logInfo("CancelWorkorderWithNotification","ACTION CancelWorkorderWithNotification START2");
		
		try{
			sKeyid1s = props.getProperty("keyid1");
			sCancellationReason = props.getProperty("CancellationReason");
			
			createDsWorkorderForNotification();
			sendEmailNotification();
			cancellationOfWorkorder();
			
		}catch(Exception e){
			Logger.logError("CancelWorkorderWithNotification",new StringBuilder("Exception -> ").append(e.getMessage()).toString());
			throw new SapphireException("CancelWorkorderWithNotification",e.getMessage());
		}

		Logger.logInfo("CancelWorkorderWithNotification","ACTION CancelWorkorderWithNotification END");
	}
	
	/**
	 * Create a new dataset (dsWorkorderForNotification) for email notification
	 * @throws Exception
	 */
	private void createDsWorkorderForNotification() throws Exception{
		Logger.logInfo("CancelWorkorderWithNotification","ACTION CancelWorkorderWithNotification method createDsWorkorderForNotification START");
		
		
		StringBuffer sbSQL = new StringBuffer();
		sbSQL.append("SELECT u_workorderid, status, cc_email,  d.departmentid as laboratory, d.departmentdesc, d.u_email as laboratoryEmail, r.s_requestid, u.sysuserdesc ");
		sbSQL.append("FROM u_workorder w JOIN department d ON w.laboratoryid=d.departmentid ");
		sbSQL.append("JOIN s_request r ON w.requestid = r.s_requestid ");
		sbSQL.append("JOIN sysuser u ON r.u_requester_contact = u.sysuserid ");
		sbSQL.append("WHERE u_workorderid IN ('").append(sKeyid1s.replaceAll(";","','")).append("') ");
		
		dsWorkorderForNotification = getQueryProcessor().getSqlDataSet(sbSQL.toString());
		
		Logger.logInfo("dsWorkorderForNotification: ");dsWorkorderForNotification.showData();
		

		Logger.logInfo("CancelWorkorderWithNotification","dsWorkorderForNotification");
		dsWorkorderForNotification.showData();
		
		Logger.logInfo("CancelWorkorderWithNotification","************ ACTION CancelWorkorderWithNotification method createDsWorkorderForNotification END");
	}
	
	
	/**
	 * Method to sending email notification
	 * @throws Exception
	 */
	private void sendEmailNotification() throws Exception{
		Logger.logInfo("CancelWorkorderWithNotification","ACTION CancelWorkorderWithNotification method sendEmailNotification START");
		
		if(dsWorkorderForNotification.getRowCount()>0){
			for(int i=0; i<dsWorkorderForNotification.getRowCount();i++){
				String sCurrentStatuts=dsWorkorderForNotification.getString(i, "status", "");
				Logger.logInfo("sCurrentStatuts: "+sCurrentStatuts);
				if(sCurrentStatuts.equals("Sent to lab")){
					String sWorkorder = dsWorkorderForNotification.getString(i, "u_workorderid", "");
					String sRequesterdesc = dsWorkorderForNotification.getString(i, "sysuserdesc", "");
					String sMailFrom = this.getConnectionProcessor().getConfigProperty("com.labvantage.sapphire.server.emailfromaddress","noreply@labvantage.com");
					String sMailTo = dsWorkorderForNotification.getString(i, "laboratoryEmail", "");
					String sMailCc = dsWorkorderForNotification.getString(i, "cc_email", "");
					String sMailSubject = new StringBuffer("Annulation du WO ").append(sWorkorder).append(" - Cancellation of WO ").append(sWorkorder).toString();
					
					StringBuffer sbMailMessage = new StringBuffer();
					sbMailMessage.append("Bonjour, ");
					sbMailMessage.append("<br/><br/>");
					sbMailMessage.append("Le <u><b>").append(sWorkorder).append(" a été annulé</b></u> pour la raison suivante : ").append(sCancellationReason).append(". Merci de bien prendre en compte cette annulation.");
					sbMailMessage.append("<br/><br/>");
					sbMailMessage.append("Si des problèmes de facturation surviennent concernant ce Work Order, merci de prendre contact directement avec l'assistante du service Analytical Sciences et mettre la boîte <u>GPUMA en copie du mail.</u>");
					sbMailMessage.append("<br/><br/>");
					sbMailMessage.append("Dans le cas où l'annulation n'est pas possible, merci de contacter directement ").append(sRequesterdesc).append(", en incluant l'Analytical Outsourcing Manager et le compte <u>GPUMA en copie du mail.</u>");
					sbMailMessage.append("<br/><br/>");
					sbMailMessage.append("Bien cordialement,");
					sbMailMessage.append("<br/>");
					sbMailMessage.append(sRequesterdesc);
					sbMailMessage.append("<br/><br/>");
					sbMailMessage.append("----------------------------------------------------------------------------------");
					sbMailMessage.append("<br/><br/>");
					sbMailMessage.append("Hello, ");
					sbMailMessage.append("<br/><br/>");
					sbMailMessage.append("<u><b>").append(sWorkorder).append(" has been cancelled</b></u> for the following reason: ").append(sCancellationReason).append(". Thank you for taking this cancellation into account.");
					sbMailMessage.append("<br/><br/>");
					sbMailMessage.append("If billing problems occur concerning this Work Order, please contact directly the Analytical Sciences Assistant <u>including the GPUMA account</u> in copy of the email.");
					sbMailMessage.append("<br/><br/>");
					sbMailMessage.append("In case of the cancellation is not possible, thank you to contact directly ").append(sRequesterdesc).append(" and the Analytical Outsourcing Manager <u>including the GPUMA account</u> in copy of the email.");
					sbMailMessage.append("<br/><br/>");
					sbMailMessage.append("Best regards,");
					sbMailMessage.append("<br/>");
					sbMailMessage.append(sRequesterdesc);
					
					String sMailMessage = sbMailMessage.toString();
					
					PropertyList plSendMail=new PropertyList();
					plSendMail.setProperty("from", sMailFrom);
					plSendMail.setProperty("to", sMailTo);
					plSendMail.setProperty("cc", sMailCc);
					plSendMail.setProperty("subject", sMailSubject);
					plSendMail.setProperty("message", sMailMessage);
					plSendMail.setProperty("mailformat","html");
					this.getActionProcessor().processAction("SendMail","1",plSendMail);
				}
				
			}
		}
		
		Logger.logInfo("CancelWorkorderWithNotification","ACTION CancelWorkorderWithNotification method sendEmailNotification END");
	}
	
	/**
	 * Method to edit WorkOrder SDC
	 * set status to cancelled, and set cancellation reason
	 * @throws Exception
	 */
	private void cancellationOfWorkorder() throws Exception{
		Logger.logInfo("CancelWorkorderWithNotification","ACTION CancelWorkorderWithNotification method cancellationOfWorkorder START");
		
		PropertyList plCancellationWO = new PropertyList();
		plCancellationWO.setProperty("sdcid", "WorkOrder");
		plCancellationWO.setProperty("keyid1", sKeyid1s);
		plCancellationWO.setProperty("status", "Cancelled");
		plCancellationWO.setProperty("u_cancellationreason", sCancellationReason);
		plCancellationWO.setProperty("propsmatch", "N");
		this.getActionProcessor().processAction("EditSDI", "1", plCancellationWO);
		Logger.logInfo("CancelWorkorderWithNotification","ACTION CancelWorkorderWithNotification method cancellationOfWorkorder END");
	}

}
