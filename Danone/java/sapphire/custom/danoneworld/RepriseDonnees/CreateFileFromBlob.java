package sapphire.custom.danoneworld.RepriseDonnees;


import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Blob;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Calendar;

//import oracle.jdbc.driver.OracleDriver;
import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.Logger;
import sapphire.util.M18NUtil;
import sapphire.xml.PropertyList;


public class CreateFileFromBlob extends BaseAction {

	M18NUtil mn;
	private boolean timezone=true;

	private QueryProcessor qp;
	private ActionProcessor action;

	private FileWriter fw;
	private BufferedWriter bw;

	public void processAction(PropertyList props) throws SapphireException{
		try {
			Logger.logInfo("CreateFileFromBlob","----------------- ACTION CreateFileFromBlob Will Not Work ----------------");
			// Deactivated during the transfer from oracle to sql server
			/*qp = this.getQueryProcessor();
			action = this.getActionProcessor();

			Calendar cal = Calendar.getInstance();
			mn = new M18NUtil(connectionInfo);
			String cdateCurrentString = mn.format(cal,timezone);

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

			//Creation logfile which contain setError
			File logFile = new File(path+"LogCreateFileFromBlob.txt");
			fw = new FileWriter(logFile, true);
        	bw = new BufferedWriter(fw);

        	String logMessage = "";

			// Driver Initialisation
			try {
				DriverManager.registerDriver(new OracleDriver());
			}
			catch (SQLException e) {
				throw new SapphireException((new StringBuffer("Exception - ").append(e.getMessage())).toString());
			}


			String connString = "jdbc:oracle:thin:@" + server + ":" + port + ":"
			+ SID;
			Logger.logInfo("CreateFileFromBlob","*********** CUST-INFO : CONNECTION STRING : " + connString);

			// Open connection
			try {
				conn = DriverManager.getConnection(connString, user, password);
			}
			catch (SQLException e) {
				throw new SapphireException((new StringBuffer("Exception - Error during open connection :  ").append(e.getMessage())).toString());
			}
			Logger.logInfo("CreateFileFromBlob","*********** CUST-INFO : CONNECTION STRING conn OK");

			// Statement creation
			try {
				stat = conn.createStatement();
			}
			catch (SQLException e) {
				throw new SapphireException((new StringBuffer("Exception - Error during statement creation :  ").append(e.getMessage())).toString());
			}
			Logger.logInfo("CreateFileFromBlob","*********** CUST-INFO : CONNECTION statement OK");

			*//*boolean keyidfound=true;
			if (!keyid1.equals("")){
			StringBuffer sqlKeyID=new StringBuffer();
			sqlKeyID.append("select KEYID1 from ").append(SDCID).append(" ");
			sqlKeyID.append("where keyid1 in ('").append(keyid1.replace(";","','")).append("') ");
				if (qp.getSqlDataSet(sqlKeyID.toString()).getRowCount()!=keyid1.split(";").length){
					keyidfound=false;}
			}

			if(keyidfound){*//*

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
				Logger.logInfo("CreateFileFromBlob","SQL STRING : " + sql.toString());


				// Query execution
				try {
					rsAttachment = stat.executeQuery(sql.toString());
				}
				catch (SQLException e) {
					throw new SapphireException((new StringBuffer("Exception - Error during query execution: ").append(e.getMessage())).toString());
				}
				Logger.logInfo("CreateFileFromBlob","*********** CUST-INFO : CONNECTION query execution OK");

				*//*ActionBlock addAttachment = new ActionBlock();
				String actionName="AddSDIAttachment";*//*

				String attachmentKeyID="";
				String attachementdesc="";
				String attachmentKeyIDFile="";
				String attachementdescFile="";
				while (rsAttachment.next ()){
					attachmentKeyID=rsAttachment.getString("KEYID1");//recupere le keyid1 pour mettre dans le titre du fichier cree
					attachementdesc=rsAttachment.getString("attachmentdesc");

					if (!rsAttachment.getString("TYPEFLAG").equals("R")) {
						Blob img=null ;
						byte[] imgData = null ;
						img = rsAttachment.getBlob("ATTACHMENT");
						imgData = img.getBytes(1,(int)img.length());
						try {
							String search="/";
							String search2="\\";
							String search3="=>";
							String charnew="_";
							//if (attachmentKeyID.contains("/") || attachmentKeyID.contains("\\")){
								Logger.logInfo("CreateFileFromBlob","attachmentKeyID before : " + attachmentKeyID);
								attachmentKeyIDFile=attachmentKeyID.replace(search, charnew);
								attachmentKeyIDFile=attachmentKeyIDFile.replace(search2, charnew);
								attachmentKeyIDFile=attachmentKeyIDFile.replace(search3, charnew);
								Logger.logInfo("CreateFileFromBlob","attachmentKeyID after replace: " + attachmentKeyIDFile);
							*//*}
							if (attachementdesc.contains("/") || attachementdesc.contains("\\")){
							*//*	Logger.logInfo("CreateFileFromBlob","attachementdesc before : " + attachementdesc);
								attachementdescFile=attachementdesc.replace(search, charnew);
								attachementdescFile=attachementdescFile.replace(search2, charnew);
								attachementdescFile=attachementdescFile.replace(search3, charnew);
								Logger.logInfo("CreateFileFromBlob","attachementdesc after replace: " + attachementdescFile);
							//}
							java.io.File fichier = new File(path+rsAttachment.getString("SDCID")+"/"+attachmentKeyIDFile+"_"+attachementdescFile);

							if (!fichier.exists()){
								FileOutputStream f= new FileOutputStream(fichier);

								for (int i = 0; i < imgData.length; i++) {
									f.write((int)imgData[i]);
								}
								f.close();

								Logger.logInfo("CreateFileFromBlob","******CUSTOM INFO: addAttachments : "+rsAttachment.getRow()+ " =>  fichier.getAbsolutePath(): "+fichier.getAbsolutePath()+" ****************** ");

								*//*
								ActionBlock addAttachment = new ActionBlock();
								String actionName= "addAttachments"+rsAttachment.getRow();
								//actionName = "addAttachments"+rsAttachment.getRow();
								addAttachment.setAction(actionName, "AddSDIAttachment", "1");
								addAttachment.setActionProperty(actionName, "sdcid", SDCID);
								addAttachment.setActionProperty(actionName, "keyid1", attachmentKeyID);
								addAttachment.setActionProperty(actionName, "filename", fichier.getAbsolutePath());
								addAttachment.setActionProperty(actionName, "type", "R");
								addAttachment.setActionProperty(actionName, "description",attachementdesc);
								Logger.logInfo("CreateFileFromBlob","******CUSTOM INFO: addAttachments : "+rsAttachment.getRow()+ " =>  fichier.getAbsolutePath(): "+fichier.getAbsolutePath()+" ****************** ");

								action.processActionBlock(addAttachment);
								Logger.logInfo("CreateFileFromBlob","******CUSTOM INFO: addAttachments END ****************** ");

								*//*
							}
							else{
								Logger.logInfo("CreateFileFromBlob","*********** CUST-INFO : file "+ fichier.getAbsolutePath() +" already exists.");
								logMessage = cdateCurrentString + " : The FilePath "+ fichier.getAbsolutePath() +" already exists.";
								bw.write(logMessage);
								bw.newLine();

							}
						}
						catch(IOException e){
							throw new SapphireException((new StringBuffer("Exception - erreur lors de la lecture du fichier ").append(e.getMessage())).toString());
						}
					}
					*//*
					else {
						Logger.logInfo("CreateFileFromBlob","----------------- No AddSDIAttachment (but CopySDIAttahcment) does for attachment number "+rsAttachment.getString("ATTACHMENTNUM")+" of SDCID - keyid1 : "+SDCID+ "_"+attachmentKeyID+"----------------");

						ActionBlock addAttachment = new ActionBlock();
						String actionName= "addAttachments"+rsAttachment.getRow();

						//actionName = "addAttachments"+rsAttachment.getRow();
						addAttachment.setAction(actionName, "AddSDIAttachment", "1");
						addAttachment.setActionProperty(actionName, "sdcid", SDCID);
						addAttachment.setActionProperty(actionName, "keyid1", attachmentKeyID);
						addAttachment.setActionProperty(actionName, "filename", rsAttachment.getString("FILENAME"));
						addAttachment.setActionProperty(actionName, "type", "R");
						addAttachment.setActionProperty(actionName, "description",attachementdesc);
						Logger.logInfo("CreateFileFromBlob","******CUSTOM INFO: addAttachments : "+rsAttachment.getRow()+ " =>  fichier.getAbsolutePath(): "+rsAttachment.getString("FILENAME")+" ****************** ");

						action.processActionBlock(addAttachment);
						Logger.logInfo("CreateFileFromBlob","******CUSTOM INFO: addAttachments END ****************** ");

					}
					*//*
				}

				*//*if(addAttachment.getActionCount() >0){
					action.processActionBlock(addAttachment);
				}
				Logger.logInfo("CreateFileFromBlob","******CUSTOM INFO: addAttachments END ****************** ");
				*//*

				rsAttachment.close();
				stat.close();

			*//*}
			else{
				Logger.logInfo("CreateFileFromBlob","------Keyid1 not exists on current database : " + keyid1);
	        	setError("CreateFileFromBlob", TYPE_FAILURE, "Keyid1 not exists on current database : " + keyid1);
			}*//*

			Logger.logInfo("CreateFileFromBlob","----------------- ACTION CreateFileFromBlob END ----------------");
*/
		} catch (Exception e) {
			throw new SapphireException((new StringBuffer("Exception - ").append(e.getMessage())).toString());
		}
		finally{
			if(bw != null){
				try {
					bw.flush();
					bw.close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}
	}

}
