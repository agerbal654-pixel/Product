package sapphire.custom.danoneworld.ajax;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.servlet.AjaxResponse;
import sapphire.servlet.BaseAjaxRequest;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;

/**
 * @author mmaadallah Company: SPLIMS <BR>
 *         $Source: /sapphire/custom/danoneworld/ajax/SendMailtoLaboratory.java
 *         $version: 1.0 $Date: 28/05/2012 Description : allow user to send an
 *         email to the laboratories corresponding to the selected analyses.
 */

/**
 * 	LISTE DES PARAMETRES   						:
 * 	liste des analyse sous la forme 			:              	'analyses' : analyses > (paramlistid + ";" + paramlistversionid + ";"+ variantid + "@")
 * 	l'echantillants associer 					:				's_sampleid' : s_sampleid,
 * 	l'identifiants de l'utilisateur connecter 	:				'custsysuserid' : custsysuserid
 *
 */
public class SendMailtoLaboratory extends BaseAjaxRequest {

	private QueryProcessor qp;
	private ActionProcessor ap;
	private AjaxResponse ajaxResponse;
	private String retourMessage = "";


	public void processRequest(HttpServletRequest request,
			HttpServletResponse response, ServletContext servletContext)
			throws ServletException {

		try {

			Logger.logInfo("SendMailtoLaboratory","Action SendMailtoLaboratory starts .........");

			qp = this.getQueryProcessor();
			ap = this.getActionProcessor();
			DataSet dsSample = null;



			String sample_analyse = "";
			String mail_to = "";	// Liste des mails destinataires
			String mail_subject = ""; // sujet du mail a envoyé
			String mail_msg = ""; // contenu du mail

			String laboratory = "";	// liste des departements associer au echantillant selectionnée
			String recipientSite = "";
			StringBuffer sql = null;	// requetes SQL


			ajaxResponse = new AjaxResponse(request, response);

			String s_sampleid = ajaxResponse.getRequestParameter("s_sampleid","");
			logger.info("________SAMPLE >>>> " + s_sampleid);
			String custsysuserid = ajaxResponse.getRequestParameter("custsysuserid", "");
			logger.info("________USER   >>>> " + custsysuserid);
			String analyse = ajaxResponse.getRequestParameter("analyses", "");
			logger.info("________ANALYSES   >>>> " + analyse);


			String pl="" ; // paramList
			String plvid = "" ; //paramlistversionid
			String vid = "" ; // VarianteID

			String tab_analyses[] = analyse.split("@");
			for (int k = 0; k < tab_analyses.length; k++){
				String s_tab_analyses[] = tab_analyses[k].split(";");
				if (k==0){
					pl = pl.concat(s_tab_analyses[0]);
					plvid = plvid.concat(s_tab_analyses[1]);
					vid = vid.concat(s_tab_analyses[2]);
				}else{
					pl = pl.concat("','").concat(s_tab_analyses[0]);
					plvid = plvid.concat("','").concat(s_tab_analyses[1]);
					vid = vid.concat("','").concat(s_tab_analyses[2]);
				}


			}

			Logger.logInfo("SendMailtoLaboratory"," ********************************************* ");
			Logger.logInfo("SendMailtoLaboratory"," pl  -----> : " + pl);
			Logger.logInfo("SendMailtoLaboratory"," plvid -----> : " + plvid);
			Logger.logInfo("SendMailtoLaboratory"," vid -----> : " + vid);
			Logger.logInfo("SendMailtoLaboratory"," ********************************************* ");



				// recuperer tout les ( @mail / Sample / les departement ) des laboratoires associer a l'analyse
				sql = new StringBuffer();
				sql.append(" 	select address.EMAIL, u_analyticdept.departmentid,  department.departmentdesc from sdidata ");
				sql.append("	join u_analyticdept on u_analyticdept.u_keyid1 = sdidata.paramlistid and u_analyticdept.u_keyid2 = sdidata.paramlistversionid  ");
				sql.append(" 	and u_analyticdept.u_keyid3 = sdidata.variantid and u_analyticdept.u_sdcid = 'ParamList' ");
				sql.append("	join department on u_analyticdept.departmentid = department.DEPARTMENTID and department.U_LEVEL = 'Laboratory'");
				sql.append("	join sdiaddress on sdiaddress.KEYID1 = department.DEPARTMENTID and sdiaddress.sdcid = 'Department'");
				sql.append("	join address on sdiaddress.ADDRESSID = address.ADDRESSID and address.ADDRESSTYPE = 'Address'");
				sql.append("	where sdidata.keyid1 = '"); sql.append(s_sampleid);sql.append("' ");
				sql.append("	and  sdidata.PARAMLISTID in ('"); sql.append(pl);sql.append("') ");
				sql.append("	and  sdidata.PARAMLISTVERSIONID in ('");sql.append(plvid);sql.append("') ");
				sql.append("	and  sdidata.VARIANTID in ('");sql.append(vid);sql.append("')");


				dsSample = qp.getSqlDataSet(sql.toString());
				dsSample.showData();

				Logger.logInfo("SendMailtoLaboratory"," CUSTOM INFO : SendMailtoLaboratory.dsSample : " + dsSample.getRowCount());
				Logger.logInfo("SendMailtoLaboratory"," data set : Email  -----> : " + dsSample.getColumnValues("EMAIL", ";"));
				Logger.logInfo("SendMailtoLaboratory"," data set : U_departmentid -----> : " + dsSample.getColumnValues("departmentid", ";"));
				Logger.logInfo("SendMailtoLaboratory"," data set : Description Recipient Site -----> : " + dsSample.getColumnValues("departmentdesc", ";"));

				mail_to = suppDoub(dsSample , "EMAIL");
				laboratory = suppDoub(dsSample, "departmentid");
				recipientSite = suppDoub(dsSample, "departmentdesc");

				Logger.logInfo("SendMailtoLaboratory"," ********************************************* ");
				Logger.logInfo("SendMailtoLaboratory"," data set : Email  -----> : " + mail_to);
				Logger.logInfo("SendMailtoLaboratory"," data set : Laboratory -----> : " + laboratory);
				Logger.logInfo("SendMailtoLaboratory"," data set : S_sample -----> : " + s_sampleid);
				Logger.logInfo("SendMailtoLaboratory"," ********************************************* ");

				// Associate Analysis to Sample

				String[] plTab = pl.split(",");
				for (int i = 0 ; i<plTab.length ; i++){
					sample_analyse = sample_analyse.concat(s_sampleid)
							.concat("  -  ").concat(plTab[i]).concat("\n");
				}
				logger.logInfo(sample_analyse);

			/*

				// récupérer les valeurs uniques de la selection
				String[] unique_departement_id = laboratory.toString().split(";");
				String departmentlist = ""  ;
				for (int i = 0; i < unique_departement_id.length; i++) {
					if (!departmentlist.toString().contains(unique_departement_id[i])) {
						if (departmentlist.length() == 0)
							departmentlist = departmentlist.concat(unique_departement_id[i]);
						else
							departmentlist = departmentlist.concat(";").concat(unique_departement_id[i]);
					}
				}
				mail_to = mail_to.concat(";" + suppDoub(dsSample , "email").toString());*/
				mail_subject = recipientSite + " : Sample change notification";

				Logger.logInfo("SendMailtoLaboratory"," ********************************************* ");
				Logger.logInfo("SendMailtoLaboratory"," MAIL_TO  -----> : " + mail_to);
				Logger.logInfo("SendMailtoLaboratory"," MAIL_SUBJECT  -----> : " + mail_subject);
				Logger.logInfo("SendMailtoLaboratory"," ********************************************* ");




			// creation de mail message
			mail_msg = "Dear   \n"
					+ laboratory.toString()
					+ "\n \n	Please note that following samples have been modified \n \n"
					+ sample_analyse + "	\n \n Best Regards";
			Logger.logInfo("SendMailtoLaboratory"," MAIL_MSG  -----> : " + mail_msg);

			DataSet dsAddress = qp.getSqlDataSet(new StringBuilder(
					"SELECT email FROM sysuser  "
							+ "WHERE sysuserid = '").append(custsysuserid)
					.append("'").toString());
			dsAddress.showData();
			String mail_from = dsAddress.getColumnValues("email", ";");

			if ( mail_to.equals("") || mail_from.equals("")){
				retourMessage = "erreurTo_erreurFrom";
			}



			ActionBlock ab = new ActionBlock();
			String ActionName = "SendMail";
			ab.setAction(ActionName, "SendMail", "1");
			ab.setActionProperty(ActionName, "address", mail_to);// mail_to
			ab.setActionProperty(ActionName, "from",  mail_from); // mail_from
			ab.setActionProperty(ActionName, "message", mail_msg);
			ab.setActionProperty(ActionName, "subject", mail_subject);
			ap.processActionBlock(ab);

			ajaxResponse.addCallbackArgument("returnmessage", new String("success"));
			ajaxResponse.print();

			Logger.logInfo("SendMailtoLaboratory","=================== END SendMailtoLaboratory ");

		} catch (Exception e) {
			ajaxResponse.addCallbackArgument("returnmessage", retourMessage);
			ajaxResponse.print();
			Logger.logError((new StringBuilder("Exception - ").append(e
					.getMessage())).toString());
			try {
				throw new SapphireException(
						(new StringBuffer("Exception - ").append(e.getMessage()))
								.toString());
			} catch (SapphireException e1) {
				e1.printStackTrace();
			}

		}
	}



	private String suppDoub(DataSet ds , String nomcolumn){
		String[] all_ = ds.getColumnValues(nomcolumn, ";").split(";");
		String chaine_all = ""  ;
		for (int i = 0; i < all_.length; i++) {
			if (!chaine_all.contains(all_[i])) {
				if (chaine_all.length() == 0)
					chaine_all = chaine_all.concat(all_[i]);
				else
					chaine_all =  chaine_all.concat(";").concat(all_[i]);
			}
		}

		Logger.logInfo("SendMailtoLaboratory"," chaine_all  -----> : " + chaine_all);
		return chaine_all ;
	}
}
