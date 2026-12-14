package sapphire.custom.danoneworld;

import java.util.ArrayList;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;

import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class SendMailtoLabRequest extends BaseAction {

	private QueryProcessor qp;
	private ActionProcessor ap;

	public void processAction(PropertyList properties) throws SapphireException {
		Logger.logInfo("-----------------DEBUT ACTION : SendEmailNotifSample-------------------");

		qp = this.getQueryProcessor();
		ap = this.getActionProcessor();

		String mail_from = "";
		String mail_to = "";
		String mail_subject = "";
		String mail_message = "";

		try {
///WARNING!!!! in this action the samples selected must belong to the same request.
			String[] all_sample = properties.getProperty("selectedsample")
					.split(";");
			Logger.logInfo("----------------------------------------------");
			Logger.logInfo(">> properties.getProperty(selectedsample) : ",
					properties.getProperty("selectedsample").toString());
			//Logger.logInfo(">> all_sample : ", all_sample);
			Logger.logInfo("----------------------------------------------");
			/*DataSet dsRequest = qp
					.getSqlDataSet(new StringBuilder(
							"select s_sample.requestid , s_request.U_CONFIRMED_DATE from s_sample join s_request ")
							.append("on s_sample.REQUESTID = s_request.S_REQUESTID where s_sample.s_sampleid = '")
							.append(all_sample[0]).append("'").toString());
			dsRequest.showData();
			Logger.logInfo("----------------------------------------------");
			Logger.logInfo(">> dsRequest : ", dsRequest);
			Logger.logInfo("----------------------------------------------");
			String requestid = dsRequest.getColumnValues("requestid", ";");*/
			String userid = connectionInfo.getSysuserId();
			Logger.logInfo("----------------------------------------------");
			Logger.logInfo(">> userid : ", userid);
			Logger.logInfo("----------------------------------------------");

			String sample = "";
			for (int i = 0; i < all_sample.length; i++) {
				if ((!sample.contains(all_sample[i])) && (i == 0)) {
					sample = sample.concat("('").concat(all_sample[i]);
				} else if ((!sample.contains(all_sample[i])) && (i != 0)) {
					sample = sample.concat("','").concat(all_sample[i]);
				}
			}
			sample = sample.concat("') ");

			ArrayList<DataSet> ds_groupe = new ArrayList();
			DataSet dsSample = qp
					.getSqlDataSet(new StringBuilder(
							"select address.EMAIL , s_request.S_REQUESTID ,lv_rset.userdate('[%connectionid%]', s_request.u_confirmed_date) as u_confirmed_date , s_sample.S_SAMPLEID , ")
							.append("	 lv_rset.userdate('[%connectionid%]', s_sample.DUEDT) as duedt , s_sample.SAMPLEDESC , paramlist.PARAMLISTID , sdidata.U_DEPARTMENTID , department.u_level")
							.append("	from  s_request  , s_sample , paramlist , sdidata , department , address , sdiaddress")
							.append("	where sdiaddress.sdcid='Department' and department.DEPARTMENTID =  sdiaddress.KEYID1 and sdiaddress.addressid = address.addressid and")
							.append("	sdiaddress.addresstype = ADDRESS.ADDRESSTYPE and s_request.S_REQUESTID = s_sample.REQUESTID  and s_sample.S_SAMPLEID = sdidata.KEYID1 and ")
							.append("	sdidata.SDCID = 'Sample' and paramlist.PARAMLISTID = sdidata.PARAMLISTID and paramlist.VARIANTID = sdidata.VARIANTID and sdiaddress.ADDRESSTYPE = 'Address' and  ")
							.append("	paramlist.PARAMLISTVERSIONID = sdidata.PARAMLISTVERSIONID and sdidata.U_DEPARTMENTID = department.DEPARTMENTID ")
							.append("   and s_sample.S_SAMPLEID in ").append(sample).toString());
			
			Logger.logInfo("----------------------------------------------");
			Logger.logInfo(">> dsSample : ");
			dsSample.showData();
			Logger.logInfo("----------------------------------------------");
			String requestid = dsSample.getValue(0,"S_REQUESTID", "null");
			

			DataSet dsAddress = qp.getSqlDataSet(new StringBuilder(
					"SELECT email FROM sysuser  ")
					.append("WHERE sysuserid = '").append(userid).append("'")
					.toString());
			dsAddress.showData();

			// mail from
			String[] all_emailfrom = dsAddress.getColumnValues("email", ";")
					.split(";");
			String emailfrom = "";
			for (int i = 0; i < all_emailfrom.length; i++) {
				if (!emailfrom.toString().contains(all_emailfrom[i])) {
					if (emailfrom.length() == 0)
						emailfrom = emailfrom.concat(all_emailfrom[i]);
					else
						emailfrom = emailfrom.concat(";").concat(
								all_emailfrom[i]);
				}
			}
			mail_from = emailfrom;
			//mail_from = "";
			Logger.logInfo("mail from > " + emailfrom);

			// mail to
			String[] all_emailto = dsSample.getColumnValues("email", ";")
					.split(";");
			String emailto = "";
			for (int i = 0; i < all_emailto.length; i++) {
				if (!emailto.toString().contains(all_emailto[i])) {
					if (emailto.length() == 0)
						emailto = emailto.concat(all_emailto[i]);
					else
						emailto = emailto.concat(";").concat(all_emailto[i]);
				}
			}

			mail_to = emailto;//mail_to = "";
			Logger.logInfo("mail_to > " + mail_to);

			// verification mail from et mail to

			if (mail_to.equals("")) {
				setError("message",new StringBuilder("No destination email address was found").toString());
				Logger.logError(new StringBuilder("No destination email address was found").toString());
				
			} else if (mail_from.equals("")) {
				
				setError("message",new StringBuilder("No Send email address was found").toString());
				Logger.logError(new StringBuilder("No Send email address was found").toString());
				
			} else {

				// sample
				String[] all_listSample = dsSample.getColumnValues(
						"s_sampleid", ";").split(";");
				String listesample = "";
				for (int i = 0; i < all_listSample.length; i++) {
					if (!listesample.toString().contains(all_listSample[i])) {
						if (listesample.length() == 0)
							listesample = listesample.concat(all_listSample[i]);
						else
							listesample = listesample.concat(";").concat(
									all_listSample[i]);
					}
				}
				String[] listSampleSansDoub = listesample.split(";");
				Logger.logInfo("liste simple sans doub > " + listesample);

				// sample desc
				String[] all_DescSample = dsSample.getColumnValues(
						"sampledesc", ";").split(";");
				String DescSample = "";
				for (int i = 0; i < all_DescSample.length; i++) {
					if (!DescSample.toString().contains(all_DescSample[i])) {
						if (DescSample.length() == 0)
							DescSample = DescSample.concat(all_DescSample[i]);
						else
							DescSample = DescSample.concat(";").concat(
									all_DescSample[i]);
					}
				}
				String[] listDescSampleSansDoub = DescSample.split(";");
				Logger.logInfo("liste des samples descriptions > " + DescSample);

				/*/ due date
				String[] all_duedt = dsSample.getColumnValues("duedt", ";")
						.split(";");
				String duedt = "";
				Logger.logInfo("liste des due date  > " + duedt);
				for (int i = 0; i < all_duedt.length; i++) {
					if (!duedt.contains(all_duedt[i])) {
						if (duedt.length() == 0)
							duedt = duedt.concat(all_duedt[i]);
						else
							duedt = duedt.concat(";").concat(all_duedt[i]);
					}
				}
				Logger.logInfo("liste des due date apres boucle 1   > " + duedt);
				if (duedt.length() == 0) {
					duedt = "";
					for (int i = 0; i < all_listSample.length; i++) {
						if (duedt.length() == 0) {
							duedt = duedt.concat("no value");
						} else {
							duedt = duedt.concat(";").concat("no value");
						}
					}
					Logger.logInfo("liste des due date apres boucle 2   > "
							+ duedt);
				}
				String[] listDuedtSampleSansDoub = duedt.split(";");
				Logger.logInfo("liste des due date  > " + duedt);*/

				// confirmed date
				String confirmeddate = dsSample.getValue(0,"u_confirmed_date");
				Logger.logInfo("liste des ConfirmedDate > " + confirmeddate);

				// details sample
				String detail_sample = "";
				ArrayList<DataSet> dsgroupe = new ArrayList<DataSet>();
				dsSample.sort("s_sampleid");
				dsgroupe = dsSample.getGroupedDataSets("s_sampleid");

				for (int i = 0; i < dsgroupe.size(); i++) {
					detail_sample = detail_sample
							.concat(" \n")
							.concat(dsgroupe.get(i).getValue(0, "s_sampleid"))
							.concat(" - ")
							.concat(dsgroupe.get(i).getValue(0, "sampledesc"," "))
							.concat(" - ")
							.concat(dsgroupe.get(i).getValue(0, "duedt", " "));
				}
				Logger.logInfo("liste detail_sample  > " + detail_sample);

				// laboratoire
				String[] all_laboratories = dsSample.getColumnValues(
						"u_departmentid", ";").split(";");
				String laboratories = "";
				for (int i = 0; i < all_laboratories.length; i++) {
					if (!laboratories.toString().contains(all_laboratories[i])) {
						if (laboratories.length() == 0)
							laboratories = laboratories
									.concat(all_laboratories[i]);
						else
							laboratories = laboratories.concat(";").concat(
									all_laboratories[i]);
					}
				}
				Logger.logInfo("liste des laboratoires  > " + laboratories);

				// mail message
				ds_groupe = dsSample.getGroupedDataSets("s_sampleid");
				logger.info("liste des dataset " + ds_groupe.toString());

				for (int i = 0; i < ds_groupe.size(); i++) {
					logger.info("---------------------- ");
					ds_groupe.get(i).showData();

					logger.info("--------------------------- ");
				}

				mail_message = "Dear \n\n "
						.concat(laboratories)
						.concat("\n\n")
						.concat(" This request ")
						.concat(requestid)
						.concat(" has been confirmed on ")
						.concat(confirmeddate
								+ "  \n \n Related samples have been sent.\n\n")
						.concat(detail_sample).concat("\n\n Best regards,");
				Logger.logInfo("le message  a envoyer   > " + mail_message);

				// mail subject
				mail_subject = requestid.concat(" Confirmation");
				Logger.logInfo("le mail_subject   > " + mail_subject);

				String ActionName = "SendEmail";
				ActionBlock ab0 = new ActionBlock();
				ab0.setAction(ActionName, "SendMail", "1");
				ab0.setActionProperty(ActionName, "address", mail_to); // mail_to
				ab0.setActionProperty(ActionName, "from", mail_from); // mail_from
				ab0.setActionProperty(ActionName, "message", mail_message);
				ab0.setActionProperty(ActionName, "subject", mail_subject);
				ap.processActionBlock(ab0);
			}

		} catch (Exception e) {
			logger.info(e.getMessage());
		}

		Logger.logInfo("-----------------FIN ACTION : SendEmailNotifSample-------------------");

	}

	/*
	 * private String suppDoub(DataSet ds , String nomcolumn){ String[] all_ =
	 * ds.getColumnValues(nomcolumn, ";").split(";"); String chaine_all = "" ;
	 * for (int i = 0; i < all_.length; i++) { if
	 * (!chaine_all.toString().contains(all_[i])) { if (chaine_all.length() ==
	 * 0) chaine_all = chaine_all.concat(all_[i]); else chaine_all =
	 * chaine_all.concat(";").concat(all_[i]); } }
	 * Logger.logInfo("Chaine all : " + chaine_all); return chaine_all ; }
	 */

}
