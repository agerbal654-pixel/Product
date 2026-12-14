package sapphire.custom.danoneworld;

import java.io.File;
import java.util.ArrayList;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class ImportExternalLab extends BaseAction {

	private QueryProcessor qp;
	private ActionProcessor ap;
	private String sInputDir;
	private String sGlobalFromMail;

	public void processAction(PropertyList properties) throws SapphireException {

		Logger.logInfo("IMPORTEXTERNALLAB", "Action ImportExternalLab Start...");

		initVariables(properties);

		String [] sFilesPathToImport = getFilesPath(properties);

		for(int i=0 ; i < sFilesPathToImport.length ; i++){
	

			String actionName4 = new StringBuffer("ImportExternalLab2").toString();
			ActionBlock ab = new ActionBlock(); 
			ab.setAction(actionName4, "ImportExternalLab2", "1");
			ab.setActionProperty(actionName4, "file", sFilesPathToImport[i]);
			ab.setActionProperty(actionName4, "sglobalfrommail", sGlobalFromMail);
			ab.setActionProperty(actionName4, "sinputdir", sInputDir);
			ab.setActionProperty(actionName4, "fortest", properties.getProperty("fortest"));
			ap.processActionBlock(ab, true);
				
			properties.setProperty("msg", ab.getActionProperty(actionName4, "msg")); 
			

		}

		info("Action ImportExternalLab END");

	}

	/**
	 * Get a list (passed as parameter to the action, or retrieved from a default input folder) of files to process.
	 * @param properties PropertyList parameter of the action.
	 * @return An array of String of full files pathes.
	 * @throws SapphireException When exception occurs.
	 */
	private String[] getFilesPath(PropertyList properties) throws SapphireException {
		info("Procedure ImportExternalLab.getFilesPath START");

		String sUploadedFilePath = properties.getProperty("uploadedfiles", "");

		if(sUploadedFilePath.length() == 0){

			info("Action property 'uploadedfiles' empty. Retrieved files path from directory.");

			if(sInputDir == null)
				throw new SapphireException("Please, set variable 'ImportExternalLab'.");

			File sDirPath = new File(new StringBuilder(sInputDir).append(File.separatorChar).append("IN").toString());
			if(sDirPath.isDirectory()){
				String [] sTabToReturnTemp = sDirPath.list();
				
				ArrayList<String> alFileToImport = new ArrayList<String>();
				
				for(int i=0 ; i<sTabToReturnTemp.length ; i++){
					//sTabToReturn [i] = new StringBuilder(sDirPath.getAbsolutePath()).append(File.separatorChar).append(sTabToReturn [i]).toString();
					
			
					String sCurrentFileExtesion = sTabToReturnTemp[i].substring(sTabToReturnTemp[i].lastIndexOf(".")+1, sTabToReturnTemp[i].length());
					
					if(sCurrentFileExtesion.toLowerCase().equals("xml") || sCurrentFileExtesion.toLowerCase().equals("xls") || sCurrentFileExtesion.toLowerCase().equals("xlsx")){
						alFileToImport.add(new StringBuilder(sDirPath.getAbsolutePath()).append(File.separatorChar).append(sTabToReturnTemp [i]).toString());
					}
				}
				
				String[] sTabToReturn = new String[alFileToImport.size()];
				sTabToReturn = alFileToImport.toArray(sTabToReturn);
				
				return sTabToReturn;
			}
		}
		else{
			String [] sTabToReturn = {sUploadedFilePath};
			return sTabToReturn;
		}

		info("Procedure ImportExternalLab.getFilesPath END");
		return new String[0];
	}


	
	/**
	 * Init variables common to all workorders. Retrieve informations from database.
	 * @param properties
	 * @throws SapphireException
	 */
	private void initVariables(PropertyList properties) throws SapphireException {
		info("Procedure ImportExternalLab.initVariables START");
/*
		if(connectionInfo == null)
			connectionInfo = new ConnectionInfo(this.getConnectionProcessor().getSapphireConnection());
			*/

		qp = getQueryProcessor();
		ap = getActionProcessor();

		DataSet dsVariables = qp.getSqlDataSet(
				new StringBuilder("SELECT u_variablesid, value ")
				.append("FROM u_variables ")
				.append("WHERE u_variablesid IN ('ImportExternalLab', 'ExtLabWOFromMail') ").toString());
		info("Variables retrieved from database : ");
		dsVariables.showData();

		sInputDir = dsVariables.getValue(dsVariables.findRow("u_variablesid=ImportExternalLab"), "value", "");
		sGlobalFromMail = dsVariables.getValue(dsVariables.findRow("u_variablesid=ExtLabWOFromMail"), "value", "");
		//sGeneralCCMail = dsVariables.getValue(dsVariables.findRow("u_variablesid=ExtLabGeneralMail"), "value", "");

		if(sInputDir.length() == 0){
			info("Please, set variable 'ImportExternalLab'.");
		}
		if(sGlobalFromMail.length() == 0){
			throw new SapphireException("Please, set variable 'ExtLabWOFromMail'.");
		}


		info("Procedure ImportExternalLab.initVariables END");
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

	}


}

