package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.ConfigurationProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;
import sapphire.xml.PropertyValue;

import java.util.Arrays;
import java.util.List;

/**
 * Action for sending an email notification about a workorder CAPA
 *
 * @author Sandra MAIGNE
 * @version 2014/06/03
 */

public class SendMailNotifWOcapa extends BaseAction {

	private QueryProcessor qp = null;
	private ActionProcessor ap = null;

	@Override
	public void processAction(PropertyList properties) throws SapphireException {
		Logger.logInfo("SendMailNotifWOcapa", "Action SendMailNotifWOcapa Start");

		try {
			qp = this.getQueryProcessor();
			ap = this.getActionProcessor();



			/* By IA - 27/01/2016 Bug 13740 */
			ConfigurationProcessor cp = new ConfigurationProcessor(getConnectionId());

			PropertyList plConfig = cp.getPolicy("BAMBOOPolicy", "Email");


			PropertyValue pvDpt = plConfig.getPropertyValue("dpt");
			Logger.logInfo("PolicyDepartment: " + pvDpt);
			PropertyValue pvSubject = plConfig.getPropertyValue("object");
			PropertyValue pvBody = plConfig.getPropertyValue("body");

			/**/


			String sWorkOrdersid = properties.getProperty("keyid1");
			String sMode = properties.getProperty("mode");
			Logger.logInfo("sWorkOrderid: " + sWorkOrdersid + " sMode : " + sMode);

			String tWorkOrders[] = sWorkOrdersid.split(";");

			String sSenderMail =
					qp.getSqlDataSet(
							new StringBuilder("SELECT email FROM sysuser WHERE sysuserid='").append(connectionInfo.getSysuserId()).append("' ").toString()).getValue(
									0, "email", "");

			String sDpt = connectionInfo.getDefaultDepartment();
			Logger.logInfo("userDepartment: " + sDpt);

			if (sSenderMail.equals("")) {
				setError("E-mail notification", TYPE_FAILURE,
						new StringBuilder("No Email address was found for ").append(connectionInfo.getSysuserName()).toString());
			}

			/* By IA - 27/01/2016 Bug 13740 */
			// lg(" sDpt == " + sDpt);
			// lg(" pvDpt.value == " + pvDpt.value);
			// lg(" sSenderMail == " + sSenderMail);
			// lg(" plConfig == " + plConfig.toJSONString());
			// lg(" pl == " + properties.toJSONString());


			/**/



			for (int i = 0; i < tWorkOrders.length; i++) {

				boolean bSendMail= true;
				DataSet dsWOInfo =
						qp.getSqlDataSet(new StringBuilder("SELECT sourcesdcid, sourcekeyid1, assignedto, messagetext, workorderdesc,duedt ,su.email  ").append(
								" FROM workorder  wo left join sysuser su on wo.assignedto=su.sysuserid ").append(" where workorderid='").append(tWorkOrders[i]).append(
										"' ").toString());
				Logger.logInfo("dsWOInfo.showData() : ");
				dsWOInfo.showData();

				String sAdresseTo = dsWOInfo.getValue(0, "email", "");
				String sSourceWO = dsWOInfo.getValue(0, "sourcesdcid", "");
				String sCC = "";

				if (sAdresseTo.equals("")) {
					setError("E-mail notification", TYPE_FAILURE, "The user assigned to workorder " + tWorkOrders[i] + " has not email");
					bSendMail=false;
					return;
				}

				StringBuilder sbSubject = new StringBuilder("");
				StringBuilder sbMessage = new StringBuilder("");


				/* START By IA - 27/01/2016 Bug 13740 */
				if (pvDpt.value != null && Arrays.asList(pvDpt.value.split(";")).contains(sDpt)) {
						// Special Message for BambooPolicy DPT
						lg(" BambooPolicy message triggered! ");
						String SubjectTemplate = pvSubject.value;
						SubjectTemplate = SubjectTemplate.replaceAll("\\[workorderid\\]", tWorkOrders[i]);

						String BodyTemplate = pvBody.value;
						BodyTemplate = BodyTemplate.replaceAll("\\[workorderid\\]", tWorkOrders[i]);
						BodyTemplate = BodyTemplate.replaceAll("\\[workorderdesc\\]", dsWOInfo.getValue(0, "workorderdesc"));
						BodyTemplate = BodyTemplate.replaceAll("\\[duedt\\]", dsWOInfo.getValue(0, "duedt"));

						if (sSourceWO.equals("LV_Incdt")) {

							BodyTemplate = BodyTemplate.replaceAll("\\[incidentid\\]", dsWOInfo.getValue(0, "sourcekeyid1"));


							// Bring incident info
							StringBuilder sbSQL = new StringBuilder("");
							sbSQL.append(" SELECT ic.createby, ");
							sbSQL.append("  ic.u_incidentdescription, ");
							sbSQL.append("  su.email ");
							sbSQL.append("FROM incident ic ");
							sbSQL.append("LEFT JOIN sysuser su ");
							sbSQL.append("ON ic.createby   = su.sysuserid ");
							sbSQL.append("WHERE incidentid = '");
							sbSQL.append(dsWOInfo.getValue(0, "sourcekeyid1"));
							sbSQL.append("' ");
							DataSet dsSQL = qp.getSqlDataSet(sbSQL.toString());
							dsSQL.showData();

							BodyTemplate = BodyTemplate.replaceAll("\\[incidentdesc\\]", dsSQL.getValue(0, "u_incidentdescription"));


							sCC = dsSQL.getValue(0, "email");

						} else {

							StringBuilder sb = new StringBuilder();
							sb.append("No email sent because BambooPolicy is in effect & Workorder ");
							sb.append(tWorkOrders[i]);
							sb.append(" is not linked to an incident.");
							bSendMail=false;
							setError(sb.toString());

						}



						sbSubject = new StringBuilder(SubjectTemplate);
						sbMessage = new StringBuilder(BodyTemplate);

					
				}
				/* END By IA - 27/01/2016 Bug 13740 */
				else {
					// Old Message
					// Beginning of the message
					lg(" OLD MAIL");

					if (sMode.equals("Add")) {
						sbSubject.append("Creation of the ");
					}
					sbSubject.append("Workorder ").append(tWorkOrders[i]);

					if (sSourceWO.equals("LV_Incdt")) {
						sbSubject.append(" on the incident ").append(dsWOInfo.getValue(0, "sourcekeyid1", ""));
					} else if (sSourceWO.equals("LV_ActionPlan")) {
						// START FRS_BAMBOO_Lot2&3_Final.docx FRS_18 
						StringBuffer sbSQLActionPlanIncident = new StringBuffer();
						sbSQLActionPlanIncident.append(" select incidentid ");
						sbSQLActionPlanIncident.append(" from actionplan ");
						sbSQLActionPlanIncident.append(" where actionplanid='").append(dsWOInfo.getValue(0, "sourcekeyid1", "")).append("' ");
						DataSet dsSQLActionPlanIncident = qp.getSqlDataSet(sbSQLActionPlanIncident.toString());
						dsSQLActionPlanIncident.showData();
						String sAPIncidentId = dsSQLActionPlanIncident.getValue(0, "incidentid", "");

						sbSubject.append(" on the action plan ").append(dsWOInfo.getValue(0, "sourcekeyid1", ""));

						if(!sAPIncidentId.equals("")){
							sbSubject.append(" (incident ").append(sAPIncidentId).append(")");
						}else{
							sbSubject.append(" (no incident found)");
						}

						// END FRS_BAMBOO_Lot2&3_Final.docx FRS_18 
					} else {
						Logger.logInfo("No email send because Workorder is not linked to an action plan or an incident.");
						bSendMail=false;
					}

					sbMessage = new StringBuilder("The Workorder ").append(tWorkOrders[i]).append(" has been assigned to you. \n\r\n\r");
					sbMessage.append("Description of the Workorder : ").append(dsWOInfo.getValue(0, "messagetext", ""));



				}

				   if (bSendMail){

					lg(" sAdresseTo == " + sAdresseTo);
					lg(" sSenderMail == " + sSenderMail);
					lg(" sCC == " + sCC);
					lg(" sbMessage == " + sbMessage);
					lg(" sbSubject == " + sbSubject);


					String ActionName = "SendEmail";
					ActionBlock ab = new ActionBlock();
					ab.setAction(ActionName, "SendMail", "1");
					ab.setActionProperty(ActionName, "address", sAdresseTo);
					ab.setActionProperty(ActionName, "from", sSenderMail);
					ab.setActionProperty(ActionName, "cc", sCC);
					ab.setActionProperty(ActionName, "message", sbMessage.toString());
					ab.setActionProperty(ActionName, "subject", sbSubject.toString());
					ap.processActionBlock(ab);
				}

			}

			properties.setProperty("message", "An email has been sent for the workorder " + sWorkOrdersid + ". ");

		} catch (SapphireException sapph_e) {
			Logger.logError("SendMailNotifWOcapa", (new StringBuffer("SapphireException - ").append(sapph_e.getMessage())).toString());
			throw new SapphireException((new StringBuffer("SapphireException - ").append(sapph_e.getMessage())).toString());
		} catch (Exception e) {
			Logger.logError("SendMailNotifWOcapa", (new StringBuffer("Exception - ").append(e.getMessage())).toString());
			throw new SapphireException((new StringBuffer("Exception - ").append(e.getMessage())).toString());
		}

		Logger.logInfo("SendMailNotifWOcapa", "Action SendMailNotifWOcapa End");
	}

	public void lg(String msg) {
		Logger.logInfo(" SendMailNotifWOcapa.java ", msg);
	}

}
