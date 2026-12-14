package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.action.BaseAction;
import sapphire.util.ConnectionInfo;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;
import static sapphire.custom.danoneworld.util.StringUtil.concat;

public class SendTrialMailNotif extends BaseAction {

	public void processAction(PropertyList properties) throws SapphireException {
		Logger.logInfo( this.getClass().getSimpleName(), "Method processAction START");

		String [] sdcid = properties.getProperty("sdcid").split(";");
		String [] keyid1 = properties.getProperty("keyid1").split(";");
		String [] status = properties.getProperty("status").split(";");
		String [] stMailSent = properties.getProperty("mailsent").split(";");
		

		if(connectionInfo == null)
			connectionInfo = new ConnectionInfo(this.getConnectionProcessor().getSapphireConnection());
		String sCurentUser = connectionInfo.getSysuserId();
		Logger.logInfo( this.getClass().getSimpleName(), " CurrentUser == " + sCurentUser);

		PropertyList plOneItem = new PropertyList();
		for (int i = 0; i < keyid1.length; i++) {

			plOneItem.setProperty("sdcid", sdcid[0]);
			plOneItem.setProperty("keyid1", keyid1[i]);
			plOneItem.setProperty("status", status[i]);
			plOneItem.setProperty( "mailsent", stMailSent[i] );
			plOneItem.setProperty("currentuser", sCurentUser);
			processOneItem(plOneItem);
		}

		Logger.logInfo( this.getClass().getSimpleName(), "Method processAction END");
	}


	private void processOneItem(PropertyList properties) throws ActionException {

		String sdcid = properties.getProperty("sdcid");
		String keyid1 = properties.getProperty("keyid1");
		String status = properties.getProperty("status");
		String currentuser = properties.getProperty("currentuser");
		String sMailSent = properties.getProperty( "mailsent" );

		DataSet dsPilotRequestData = getPilotRequestData(sdcid, keyid1);

		DataSet dsRequester = getSysUserData(dsPilotRequestData.getValue(0, "createby"));

		DataSet dsUser = new DataSet();
		if (sdcid.equals("Request")) dsUser = getSysUserData(dsPilotRequestData.getValue(0, "modby"));
		else dsUser = getSysUserData(currentuser);

		String cc = getQueryProcessor().getSqlDataSet("select email from sysuser su join sysuserrole sr on sr.sysuserid=su.sysuserid where sr.roleid='DRPCPilotResponsible' and email is not null ").getColumnValues("email", ";");
		String from = dsUser.getValue(0, "email");
		String to = dsRequester.getValue(0, "email");
		String files = getFilesName(sdcid, keyid1);
		String body = getBody(keyid1, dsUser ,dsPilotRequestData,files); //Add "files" for Mantis 16849
		String subject = "";
		if (sMailSent.equals( "Y" )){
			subject = "Annule et Remplace ";
		}
		PropertyList pl = new PropertyList();
		pl.setProperty("to", to);
		pl.setProperty("from", from);
		pl.setProperty("cc", cc);
		pl.setProperty("subject", subject + concat(dsPilotRequestData.getValue(0, "udrivecode", ""), " - ", keyid1, " - ", status));
		pl.setProperty("message", body);
		pl.setProperty("filename", files);
		getActionProcessor().processAction("SendMail", "1", pl);
	}


	private String getBody(String keyid1, DataSet dsCurrentUser, DataSet dsPilotRequestId, String files) {
		Logger.logInfo( this.getClass().getSimpleName(), "Method getBody START");

		//Add this part for Mantis 16849
		String body="";
		if (files.equals("")){
			body = "Bonjour,\r\n\r\nL'essai {Trial ID} li\u00e9 \u00e0 la demande {Pilot Request ID} vient d'\u00eatre compl\u00e9t\u00e9.\r\n\r\nCordialement.\r\n{First Name Last Name of curent user}";
		}
		else if(files.indexOf(";")<0){
			body = "Bonjour,\r\n\r\nL'essai {Trial ID} li\u00e9 \u00e0 la demande {Pilot Request ID} vient d'\u00eatre compl\u00e9t\u00e9.\r\n\r\nVeuillez trouver le fichier r\u00e9sultat de cet essai ci-joint.\r\n\r\nCordialement.\r\n{First Name Last Name of curent user}";
		}
		else{
			body = "Bonjour,\r\n\r\nL'essai {Trial ID} li\u00e9 \u00e0 la demande {Pilot Request ID} vient d'\u00eatre compl\u00e9t\u00e9.\r\n\r\nVeuillez trouver les fichiers r\u00e9sultats de cet essai ci-joint.\r\n\r\nCordialement.\r\n{First Name Last Name of curent user}";
		}
		//

		//String body = "Bonjour,\r\n\r\nL'essai {Trial ID} li\u00e9 \u00e0 la demande {Pilot Request ID} vient d'\u00eatre compl\u00e9t\u00e9.\r\n\r\nVeuillez trouver les fichiers r\u00e9sultats de cet essai ci-joint.\r\n\r\nCordialement.\r\n{First Name Last Name of curent user}";
		body = body.replace("{Trial ID}", keyid1);
		body = body.replace("{Pilot Request ID}", dsPilotRequestId.getValue(0, "u_pilotrequestid"));
		body = body.replace("{First Name Last Name of curent user}", dsCurrentUser.getValue(0, "sysuserdesc"));

		Logger.logInfo( this.getClass().getSimpleName(), "Method getBody END");
		return body;
	}

	private String getFilesName(String sdcid, String keyid1) {
		Logger.logInfo( this.getClass().getSimpleName(), "Method getFilesName START");

		DataSet dsFilesName = getQueryProcessor().getSqlDataSet(concat("select filename from sdiattachment where sdcid = '", sdcid, "' and keyid1='", keyid1, "' and filename is not null and attachmentclass = 'Results' "));

		Logger.logInfo( this.getClass().getSimpleName(), "Method getFilesName END");
		return dsFilesName.getColumnValues("filename", ";");
	}

	private DataSet getPilotRequestData(String sdcid, String keyid1) {
		Logger.logInfo( this.getClass().getSimpleName(), "Method getPilotRequestData START");

		String tableid = "", pilotRequestCol = "";

		if(sdcid.equals("Request")){
			tableid = "s_request";
			pilotRequestCol = "u_pilotrequestid";
		}
		else{
			tableid = concat("u_", sdcid.toLowerCase());
			pilotRequestCol = "pilotrequestid";
		}

		String pkColId = concat(tableid, "id");

		DataSet dsSubject = getQueryProcessor().getSqlDataSet(concat("select pr.udrivecode, pr.createby, pr.u_pilotrequestid, jt.modby from u_pilotrequest pr ",
				"join ", tableid, " jt on jt.", pilotRequestCol, " = pr.u_pilotrequestid ",
				"where jt.",pkColId," = '", keyid1, "' "));

		Logger.logInfo( this.getClass().getSimpleName(), "Method getPilotRequestData END");
		return dsSubject;
	}

	private DataSet getSysUserData(String user) {
		Logger.logInfo( this.getClass().getSimpleName(), "Method getToValue START");

		DataSet dsUserData = getQueryProcessor().getSqlDataSet(concat("select sysuserid, sysuserdesc, email from sysuser where sysuserid = '",user, "' "));

		Logger.logInfo( this.getClass().getSimpleName(), "Method getToValue END");
		return dsUserData;
	}

}
