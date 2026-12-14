package sapphire.custom.danoneworld.RepriseDonnees;


import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

//import oracle.jdbc.driver.OracleDriver;
import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

/*Action created because of sapphire.SapphireException: Failed to get connection from DataSource */
public class AddFileFromBlob extends BaseAction {

	private QueryProcessor qp;
	private ActionProcessor action;

	public void processAction(PropertyList props) throws SapphireException{
		try {
			Logger.logInfo("AddFileFromBlob","----------------- ACTION AddFileFromBlob Will Not Work ----------------");
			//not used anymore at the time of the migration of to SQL serveur.
			/*qp = this.getQueryProcessor();
			action = this.getActionProcessor();


			Connection conn = null;
			Statement stat = null;
			ResultSet rsAttachment = null;

			String server = props.get("server").toString(); //"sandravmr6";
			String port = props.get("port").toString();// "1521";
			String SID = props.get("SID").toString(); //"lvso112";
			String user = props.get("user").toString(); //"shiva_dev";
			String password = props.get("password").toString();//"shv_dvpwd";
			String path = props.get("path").toString();//"C:/TEMP/"

			//Variable d entree de l action
			String SDCID = props.get("sdcid").toString();
			String keyid1 = props.getProperty("keyid1","").toString();
			String annee = props.getProperty("annee","").toString();

			// Driver Initialisation
			try {
				DriverManager.registerDriver(new OracleDriver());
			}
			catch (SQLException e) {
				throw new SapphireException((new StringBuffer("Exception - ").append(e.getMessage())).toString());
			}


			String connString = "jdbc:oracle:thin:@" + server + ":" + port + ":"
			+ SID;
			Logger.logInfo("AddFileFromBlob","*********** CUST-INFO : CONNECTION STRING : " + connString);

			// Open connection
			try {
				conn = DriverManager.getConnection(connString, user, password);
			}
			catch (SQLException e) {
				throw new SapphireException((new StringBuffer("Exception - Error during open connection :  ").append(e.getMessage())).toString());
			}
			Logger.logInfo("AddFileFromBlob","*********** CUST-INFO : CONNECTION STRING conn OK");

			// Statement creation
			try {
				stat = conn.createStatement();
			}
			catch (SQLException e) {
				throw new SapphireException((new StringBuffer("Exception - Error during statement creation :  ").append(e.getMessage())).toString());
			}
			Logger.logInfo("AddFileFromBlob","*********** CUST-INFO : CONNECTION statement OK");

			// Query creation
			StringBuffer sql=new StringBuffer();
			sql.append("select SDCID, KEYID1, KEYID2, KEYID3, ATTACHMENTNUM, attachmentdesc, FILENAME, OLECLASS, attachment, TYPEFLAG,CREATEDT, CREATEBY, CREATETOOL, MODDT,MODBY, MODTOOL\n");
			sql.append("from SDIATTACHMENT where sdcid='").append(SDCID).append("' ");
			if (!keyid1.equals("")){
				sql.append("and keyid1 in ('").append(keyid1.replace(";","','")).append("') ");
			}
			if (!annee.equals("")){
				sql.append("and to_char(createdt,'yyyy') in ('").append(annee.replace(";","','")).append("') ");
			}
			sql.append("order by ATTACHMENTNUM ");
			Logger.logInfo("AddFileFromBlob","SQL STRING : " + sql.toString());


			// Query execution
			try {
				rsAttachment = stat.executeQuery(sql.toString());
			}
			catch (SQLException e) {
				throw new SapphireException((new StringBuffer("Exception - Error during query execution: ").append(e.getMessage())).toString());
			}
			Logger.logInfo("AddFileFromBlob","*********** CUST-INFO : CONNECTION query execution OK");

			ActionBlock addAttachment = new ActionBlock();
			String actionName="AddSDIAttachment";

			String attachmentKeyID="";
			String attachementdesc="";
			String attachmentKeyIDFile="";
			String attachementdescFile="";
			while (rsAttachment.next ()){
				attachmentKeyID=rsAttachment.getString("KEYID1");//recupere le keyid1 pour mettre dans le titre du fichier cree
				attachementdesc=rsAttachment.getString("attachmentdesc");

				if (!rsAttachment.getString("TYPEFLAG").equals("R")) {

					String search="/";
					String search2="\\";
					String search3="=>";
					String charnew="_";

					Logger.logInfo("AddFileFromBlob","attachmentKeyID before : " + attachmentKeyID);
					attachmentKeyIDFile=attachmentKeyID.replace(search, charnew);
					attachmentKeyIDFile=attachmentKeyIDFile.replace(search2, charnew);
					attachmentKeyIDFile=attachmentKeyIDFile.replace(search3, charnew);
					Logger.logInfo("AddFileFromBlob","attachmentKeyID after replace: " + attachmentKeyIDFile);
					Logger.logInfo("AddFileFromBlob","attachementdesc before : " + attachementdesc);
					attachementdescFile=attachementdesc.replace(search, charnew);
					attachementdescFile=attachementdescFile.replace(search2, charnew);
					attachementdescFile=attachementdescFile.replace(search3, charnew);
					Logger.logInfo("AddFileFromBlob","attachementdesc after replace: " + attachementdescFile);

//					java.io.File fichier = new File(path+rsAttachment.getString("SDCID")+"/"+attachmentKeyIDFile+"_"+attachementdescFile);

					actionName = "addAttachments"+rsAttachment.getRow();
					addAttachment.setAction(actionName, "AddSDIAttachment", "1");
					addAttachment.setActionProperty(actionName, "sdcid", SDCID);
					addAttachment.setActionProperty(actionName, "keyid1", attachmentKeyID);
					addAttachment.setActionProperty(actionName, "filename", path+rsAttachment.getString("SDCID")+"/"+attachmentKeyIDFile+"_"+attachementdescFile);//fichier.getAbsolutePath());
					addAttachment.setActionProperty(actionName, "type", "R");
					addAttachment.setActionProperty(actionName, "description",attachementdesc);
					Logger.logInfo("AddFileFromBlob","******CUSTOM INFO: addAttachments : "+rsAttachment.getRow()+ " =>  fichier.getAbsolutePath(): "+ path+rsAttachment.getString("SDCID")+"/"+attachmentKeyIDFile+"_"+attachementdescFile+" ****************** ");
				}
				else {
					Logger.logInfo("AddFileFromBlob","----------------- No AddSDIAttachment (but CopySDIAttahcment) does for attachment number "+rsAttachment.getString("ATTACHMENTNUM")+" of SDCID - keyid1 : "+SDCID+ "_"+attachmentKeyID+"----------------");

					actionName = "addAttachments"+rsAttachment.getRow();
					addAttachment.setAction(actionName, "AddSDIAttachment", "1");
					addAttachment.setActionProperty(actionName, "sdcid", SDCID);
					addAttachment.setActionProperty(actionName, "keyid1", attachmentKeyID);
					addAttachment.setActionProperty(actionName, "filename", rsAttachment.getString("FILENAME"));
					addAttachment.setActionProperty(actionName, "type", "R");
					addAttachment.setActionProperty(actionName, "description",attachementdesc);
					Logger.logInfo("AddFileFromBlob","******CUSTOM INFO: addAttachments : "+rsAttachment.getRow()+ " =>  fichier.getAbsolutePath(): "+rsAttachment.getString("FILENAME")+" ****************** ");

				}
			}

			if(addAttachment.getActionCount() >0){
				action.processActionBlock(addAttachment);
			}
			Logger.logInfo("AddFileFromBlob","******CUSTOM INFO: addAttachments END ****************** ");

			rsAttachment.close();
			stat.close();
				*/
			Logger.logInfo("AddFileFromBlob","----------------- ACTION AddFileFromBlob END ----------------");

		} catch (Exception e) {
			throw new SapphireException((new StringBuffer("Exception - ").append(e.getMessage())).toString());
		}

	}

}
