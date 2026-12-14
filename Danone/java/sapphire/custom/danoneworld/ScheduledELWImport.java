package sapphire.custom.danoneworld;

import java.io.File;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Arrays;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.ConnectionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class ScheduledELWImport extends BaseAction {

	private QueryProcessor qp;
	private ActionProcessor ap;
	private String sInputDir;
	private String sGlobalFromMail;
	private String sGeneralCCMail;

	public void processAction(PropertyList properties) throws SapphireException {
		info("Action ImportExternalLab START");

		initVariables();

		String [] sFilesPathToImport = getFilesPath();
		info("Tableau : ", Arrays.deepToString(sFilesPathToImport));
		for(int i=0 ; i < sFilesPathToImport.length ; i++){
			String sAN = concat("Import_", i);
			ActionBlock ab = new ActionBlock();
			try{
				ab.setAction(sAN, "ImportExternalLab", "1");
				ab.setActionProperty(sAN, "uploadedfiles", sFilesPathToImport[i]);
				ap.processActionBlock(ab, true);
			}
			catch(Exception e){
				e.printStackTrace();
				String sMSG = ab.getActionProperty(sAN, "error_msg");
				String sStack = ab.getActionProperty(sAN, "error_stask");
				info("Getting error message from action : ", sMSG);
				sendMail(sFilesPathToImport[i], sMSG, sStack);
			}
		}
		info("Action ImportExternalLab END");
	}




	/**
	 * Use sapphire API to send mail
	 * @param sInputFilePath Input file processed by the action
	 * @param dsFileContent DataSet with the workorder id
	 * @param sLogFilePath The possible log file to link with the mail
	 * @throws Exception
	 */
	private void sendMail(String sFilePath, String sMSG, String sStackTrace) throws SapphireException {
		info("Procedure ImportExternalLab.sendMail START");

		String sAN = "SendMails";
		ActionBlock ab = new ActionBlock();
		ab.setAction(sAN, "SendMail", "1");
		ab.setActionProperty(sAN, "address", sGeneralCCMail);
		ab.setActionProperty(sAN, "from", sGlobalFromMail);
		ab.setActionProperty(sAN, "message", sStackTrace);
		ab.setActionProperty(sAN, "subject", sMSG);

		ap.processActionBlock(ab);

		info("Procedure ImportExternalLab.sendMail END");
	}



	/**
	 * Get a list (passed as parameter to the action, or retrieved from a default input folder) of files to process.
	 * @param properties PropertyList parameter of the action.
	 * @return An array of String of full files pathes.
	 * @throws Exception
	 */
	private String[] getFilesPath() throws SapphireException {
		info("Procedure ImportExternalLab.getFilesPath START");

		if(sInputDir == null)
			throw new SapphireException("Please, set variable 'ImportExternalLab'.");

		File sDirPath = new File(new StringBuilder(sInputDir).append(File.separatorChar).append("IN").toString());
		if(sDirPath.isDirectory()){
			String [] sTabToReturn = sDirPath.list();
			for(int i=0 ; i<sTabToReturn.length ; i++){
				sTabToReturn [i] = new StringBuilder(sDirPath.getAbsolutePath()).append(File.separatorChar).append(sTabToReturn [i]).toString();
			}
			return sTabToReturn;
		}
		else
			return new String[0];
	}


	/**
	 * Init variables common to all workorders. Retrieve informations from database.
	 * @throws SapphireException
	 */
	private void initVariables() throws SapphireException {
		info("Procedure ExportExternalLab.initVariables START");

		qp = getQueryProcessor();
		ap = getActionProcessor();

        DataSet dsVariables = qp.getSqlDataSet(
                new StringBuilder("SELECT u_variablesid, value ")
                .append("FROM u_variables ")
                .append("WHERE u_variablesid IN ('ImportExternalLab', 'ExtLabWOFromMail', 'ExtLabGeneralMail') ").toString());
        info("Variables retrieved from database : ", dsVariables);

        sInputDir = dsVariables.getValue(dsVariables.findRow("u_variablesid=ImportExternalLab"), "value", "");
        sGlobalFromMail = dsVariables.getValue(dsVariables.findRow("u_variablesid=ExtLabWOFromMail"), "value", "");
        sGeneralCCMail = dsVariables.getValue(dsVariables.findRow("u_variablesid=ExtLabGeneralMail"), "value", "");

		info("Procedure ExportExternalLab.initVariables END");
	}




	/**
	 * Write messages into sapphire.log
	 * @param Message to write
	 */
	private void info(Object o) {

		String msg = "";
		if (o == null)
			msg = "CUST_SPLIMS: NULL OBJECT";
		else
			msg = new StringBuilder("CUST_SPLIMS: ").append(o.toString()).toString();

		Logger.logInfo(msg);
		System.out.println(msg);

	}




	/**
	 * Wrapper for throwing sapphire exception.
	 * @param objects Array of object. toString method is called to get message.
	 * @throws SapphireException
	 */
	private void error(Object... objects) throws SapphireException {
		StringBuilder sb = new StringBuilder(200);
		for (int i = 0; i < objects.length; i++) {

			if (objects[i] == null) sb.append("NULL");
			else sb.append(objects[i].toString());

		}
		throw new SapphireException(sb.toString());
	}


	/**
	 * Write messages into sapphire.log
	 * @param Message to write
	 */
	private void info(Object... objects) {
		StringBuilder sb = new StringBuilder(100);
		for (int i = 0; i < objects.length; i++) {
			if (objects[i] == null)
				info(objects[i]);
			else if (objects[i] instanceof DataSet)
				if (((DataSet) objects[i]).getRowCount() == 0)
					sb.append("No row returned from the DataSet.");
				else
					sb.append('\n').append(objects[i].toString());
			else
				sb.append(objects[i].toString());
		}
		info(sb.toString());
	}





	/**
	 *
	 * Execute class on localhost.
	 * @param args
	 * @throws Exception
	 */
	public static void main(String[] args) throws Exception{

		ConnectionProcessor cp = null;
		String connectionid = "";

		try{

			System.out.println("***** CUST_INFO : Action StandAlone Strat...");

			//CONNEXION PARAMETERS
			String sRakFileName = "\\\\sapphire5\\ini\\DANONE_DEV.rak";  //Fichier RAK de connexion
			String sUserId = "rm";  //Id Utilisateur de connexion
			String sUserPass = "dba";  //Password Utilisateur de connexion
			String sJavaAction = "sapphire.custom.danoneworld.ScheduledELWImport";  //Action Java à exécuter

			//INPUT PROPERTIES
			PropertyList props = new PropertyList();


			//OPEN CONNEXION (No modification required)
			System.out.println("***** CUST_INFO : Open Connection...");

			File rakFile = new File(sRakFileName);
			cp = new ConnectionProcessor( rakFile );
			connectionid = cp.getConnectionid( rakFile, sUserId, sUserPass );

			if(connectionid == null || connectionid.length() == 0){
				System.out.println("***** CUST_INFO : Connection Error !!!");
				System.exit(1);
			}

			System.out.println("***** CUST_INFO : BaseAction Creation...");

			BaseAction action = (BaseAction) Class.forName(sJavaAction).newInstance() ;
			action.setConnectionId(connectionid);
			action.setRakFile(rakFile);

			System.out.println("***** CUST_INFO : Action StandAloneR5 Start...");

			action.processAction("StandAloneR5", "1", props);

			System.out.println("sortie de l'action : ");
			System.out.println(props.getProperty("output"));

			System.out.println("***** CUST_INFO : Action StandAloneR5 End.");

		}
		finally{
			cp.clearConnection(connectionid);
		}

	}



	/**
	 * Concat String values by calling Object.toString()
	 * @param objects to concat values from
	 */
	private static String concat(Object... objects) {
		StringBuilder sb = new StringBuilder(100);
		for (int i = 0; i < objects.length; i++) {
			if (objects[i] == null)
				sb.append("NULL OBJECT");
			else if (objects[i] instanceof DataSet)
				if (((DataSet) objects[i]).getRowCount() == 0)
					sb.append("No row returned from the DataSet.");
				else
					sb.append('\n').append(objects[i].toString());
			else
				sb.append(objects[i].toString());
		}
		return sb.toString();
	}

}

