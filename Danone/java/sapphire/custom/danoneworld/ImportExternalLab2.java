package sapphire.custom.danoneworld;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.nio.channels.FileChannel;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFDateUtil;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import com.labvantage.opal.util.OpalUtil;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.ConnectionInfo;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class ImportExternalLab2 extends BaseAction {


	private ActionProcessor ap;


	private final String ERROR_1 = "No result imported! Workorder doesn't exist in the database";
	private final String ERROR_2 = "No result imported! Workorder status is not correct";
	private final String ERROR_2a = "No result imported! Result file empty";
	private final String ERROR_3 = "No result imported on sample %s Sample doesn't exist in the system";
	private final String ERROR_4 = "No result imported on sample %s Status is not correct";
	private final String ERROR_5 = "No result imported on Analysis %s-%s|%s|%s|%s Analysis doesn't exist";
	private final String ERROR_6 = "No result imported on Analysis %s-%s|%s|%s|%s Status is not correct";
	private final String ERROR_7 = "No result imported on parameter %s-%s|%s|%s|%s-%s|%s|%s Parameter doesn't exist";
	private final String ERROR_8 = "The result %s-%s|%s|%s|%s-%s|%s|%s could not be released! DataType is not correct (%s)";
	private final String ERROR_9 = "No result imported on sample %s - Ext Lab Analysis Ref: %s Analysis doesn't exist";
	private final String ERROR_10 = "No result imported on sample %s - Ext Lab Analysis Ref: %s, Ext Lab Param Ref %s - Replicate %s doesn't exist";
	private final String sXLDetailSheetName = "External Work Order Detail";
	private final String sXLMainSheetName = "External Work Order Main";


	private String sFilesPathToImport ;
	private String sFilesCopyPath;
	private String sInputDir;
	private String sGlobalFromMail;
	private DateFormat dfFileNameDate;
	private boolean testing;
	private StringBuilder sbInfoToLog = new StringBuilder(2000);
	private HSSFSheet mainSheet;
	private boolean isAqualabFile;
	private HSSFSheet detailSheet;
	private String workorderid;
	private boolean isGlobalFile;
	private boolean bisXML;

	public void processAction(PropertyList properties) throws SapphireException {

		Logger.logInfo(this.getClass().getSimpleName(), "Action ImportExternalLab2 Start...");


		try {

			ap = getActionProcessor();

			sFilesPathToImport = properties.getProperty("file");
			sInputDir = properties.getProperty("sinputdir");
			sGlobalFromMail = properties.getProperty("sglobalfrommail");
			testing =  "Y".equals(properties.getProperty("fortest"));
			dfFileNameDate = new SimpleDateFormat("yyyyMMddHHmm");


			if(connectionInfo == null)
				connectionInfo = new ConnectionInfo(this.getConnectionProcessor().getSapphireConnection());


			DataSet dsFileContent = processFilePath(sFilesPathToImport);

			if(dsFileContent == null)
				throw new SapphireException("Unable to get file content.");

			DataSet dsDBContent = null;
			StringBuilder msg = new StringBuilder();

			sbInfoToLog = new StringBuilder(2000);

			dsDBContent = getWorkOrderInformation();
			String laboratory = dsDBContent.getValue(0,"laboratoryid","");

			DataSet dsValidData = verifyData(dsDBContent, dsFileContent);

			if(dsValidData != null && dsValidData.getRowCount() != 0 ){

				updateResultInDB(dsValidData);

				DataSet dsValidDataItem = checkResultStatus(dsValidData);

				releaseDataItem(dsValidDataItem);

				syncStatus(dsValidDataItem);
			}



			String sLogFilePath = createLogFile();
			if (!OpalUtil.isSapphireNull(sbInfoToLog.toString())){
				Logger.logDebug(this.getClass().getSimpleName(),"sbInfoToLog :\n"+sbInfoToLog.toString());
				msg.append("An error occured while importing the results! Check the log file cited in the email for more information.");
				properties.setProperty("msg", msg.toString());
			}
			else {
				msg.append("Operation Successful");
				properties.setProperty("msg", msg.toString());
				Logger.logInfo("IMPORTEXTERNALLAB", msg.toString());
			}

			sendMail(sFilesPathToImport, dsFileContent, sLogFilePath, laboratory);

		} catch (Exception e) {
			e.printStackTrace();
			StringWriter sw = new StringWriter();
			PrintWriter pw = new PrintWriter(sw);
			e.printStackTrace(pw);
			properties.setProperty("error_msg", e.getMessage());
			properties.setProperty("error_stask", sw.toString());
			throw new SapphireException(e);
		}
		finally{

			try {
				copyFileToInput(sFilesPathToImport); // Mantis 24123
				addAttachment(sFilesCopyPath); // Mantis 24123
				moveFileToArchiveDir(sFilesPathToImport);
			} catch (IOException e) {
				throw new SapphireException(e);
			}
		}


		Logger.logInfo(this.getClass().getSimpleName(),"Action ImportExternalLab2 END");

	}


	/**
	 * Copy file to from IN to INPUT directory
	 * Mantis 24123
	 * @param filePath Full file path to copy.
	 * @throws IOException
	 * @throws SapphireException
	 */
	private void copyFileToInput(String filePath) throws IOException, SapphireException {

		Logger.logInfo("IMPORTEXTERNALLAB", "Method copyFileToInput Start...");

		if(testing)
			return;

		FileChannel in = null; // canal d'entr�e
		FileChannel out = null; // canal de sortie

		File fInput = new File(filePath);
		String sOutputPath = new StringBuilder(sInputDir)
				.append(File.separatorChar)
				.append("INPUT")
				.append(File.separatorChar)
				.append(fInput.getName()).toString();

		Logger.logInfo("IMPORTEXTERNALLAB", filePath);
		Logger.logInfo("IMPORTEXTERNALLAB", sOutputPath);

		try {
			in = new FileInputStream(filePath).getChannel();
			out = new FileOutputStream(sOutputPath).getChannel();
			out.transferFrom( in, 0, in.size() );
		}
		finally {
			if(in != null)
				in.close();

			if(out != null)
				out.close();
		}

		sFilesCopyPath = sOutputPath;


		Logger.logInfo("IMPORTEXTERNALLAB", "Method copyFileToInput End.");

	}

	/**
	 * Attached the imported file to the workorder
	 * Mantis 24123
	 * @param sFilesCopyPath

	 */
	private void addAttachment(String sFilesCopyPath) throws SapphireException{
		Logger.logInfo("IMPORTEXTERNALLAB", "Method addAttachment Start...");

		StringBuffer sbSQL = new StringBuffer();
		sbSQL.append("SELECT keyid1, filename, attachmentnum ");
		sbSQL.append("FROM sdiattachment ");
		sbSQL.append("WHERE sdcid = 'WorkOrder' ");
		sbSQL.append("AND keyid1 = '").append(workorderid).append("' ");
		sbSQL.append("AND filename = '").append(sFilesCopyPath).append("' ");
		DataSet dsAttachement = this.getQueryProcessor().getSqlDataSet(sbSQL.toString());

		if(dsAttachement.getRowCount()<=0){
			PropertyList plAddAttachment=new PropertyList();
			plAddAttachment.setProperty("sdcid", "WorkOrder");
			plAddAttachment.setProperty("keyid1", workorderid);
			plAddAttachment.setProperty("filename", sFilesCopyPath);
			plAddAttachment.setProperty("type", "R");
			plAddAttachment.setProperty("description", sFilesCopyPath.substring(sFilesCopyPath.lastIndexOf(File.separatorChar)+1));
			this.getActionProcessor().processAction("AddSDIAttachment","1",plAddAttachment);
		}else{
			// Sdi attachement is deleted and created in order to have the correct moddt value.
			PropertyList plDeleteAttachment=new PropertyList();
			plDeleteAttachment.setProperty("sdcid", "WorkOrder");
			plDeleteAttachment.setProperty("keyid1", workorderid);
			plDeleteAttachment.setProperty("attachmentnum", dsAttachement.getValue(0, "attachmentnum", ""));
			this.getActionProcessor().processAction("DeleteSDIAttachment","1",plDeleteAttachment);

			PropertyList plAddAttachment=new PropertyList();
			plAddAttachment.setProperty("sdcid", "WorkOrder");
			plAddAttachment.setProperty("keyid1", workorderid);
			plAddAttachment.setProperty("filename", sFilesCopyPath);
			plAddAttachment.setProperty("type", "R");
			plAddAttachment.setProperty("description", sFilesCopyPath.substring(sFilesCopyPath.lastIndexOf(File.separatorChar)+1));
			this.getActionProcessor().processAction("AddSDIAttachment","1",plAddAttachment);
		}

		Logger.logInfo("IMPORTEXTERNALLAB", "Method addAttachment End.");
	}

	/**
	 * Move a file to an archive directory (from IN to ARCHIVE)
	 * @param filePath Full file path to move.
	 * @throws IOException
	 * @throws SapphireException
	 */
	private void moveFileToArchiveDir(String filePath) throws IOException, SapphireException {

		Logger.logInfo("IMPORTEXTERNALLAB", "Method moveFileToArchiveDir Start...");

		if(testing)
			return;

		FileChannel in = null; // canal d'entr�e
		FileChannel out = null; // canal de sortie

		File fInput = new File(filePath);
		String sOutputPath = new StringBuilder(sInputDir)
				.append(File.separatorChar)
				.append("ARCHIVE")
				.append(File.separatorChar)
				.append(fInput.getName()).toString();

		Logger.logInfo("IMPORTEXTERNALLAB", filePath);
		Logger.logInfo("IMPORTEXTERNALLAB", sOutputPath);

		try {
			in = new FileInputStream(filePath).getChannel();
			out = new FileOutputStream(sOutputPath).getChannel();
			in.transferTo(0, in.size(), out);
		}
		finally {
			if(in != null)
				in.close();

			if(out != null)
				out.close();
		}

		if(!fInput.delete())
			throw new SapphireException(new StringBuilder("File ").append(filePath).append(" cannot be deleted.").toString());

		Logger.logInfo("IMPORTEXTERNALLAB", "Method moveFileToArchiveDir End.");

	}

	/**
	 * Create a log file regarding informations contained into sbInfoToLog variable
	 * File name format : AAAAMMJJHHMM_ELW-WORKORDERID.log
	 * @return Log file path
	 * @throws IOException
	 */
	private String createLogFile() throws IOException {
		Logger.logInfo(this.getClass().getSimpleName(),"Procedure ImportExternalLab.createLogFile START");

		String sLogFullPath = null;

		if(sbInfoToLog != null && sbInfoToLog.length() > 0){

			String sLogName = new StringBuilder(dfFileNameDate.format(new Date())).append("_ELW-").append(workorderid).append(".log").toString();
			String sLogDirPath = new StringBuilder(sInputDir).append(File.separatorChar).append("LOG").append(File.separatorChar).toString();

			sLogFullPath = new StringBuilder(sLogDirPath).append(sLogName).toString();
			FileWriter fw = null;

			try{
				fw = new FileWriter(sLogFullPath);
				fw.write(sbInfoToLog.toString());
			}
			finally{
				if(fw != null) fw.close();
			}

		}

		Logger.logInfo(this.getClass().getSimpleName(),"Procedure ImportExternalLab.createLogFile END");
		return sLogFullPath;
	}

	/**
	 * Use sapphire API to send mail
	 * @param sInputFilePath Input file processed by the action
	 * @param dsFileContent DataSet with the workorder id
	 * @param sLogFilePath The possible log file to link with the mail
	 * @throws Exception
	 */
	private void sendMail(String sInputFilePath, DataSet dsFileContent, String sLogFilePath, String laboratoryid) throws Exception {
		Logger.logInfo(this.getClass().getSimpleName(),"Procedure ImportExternalLab.sendMail START...");
		Logger.logDebug(this.getClass().getSimpleName(),"testing :"+testing);
		if(testing){
			Logger.logInfo(this.getClass().getSimpleName(),"Procedure ImportExternalLab.sendMail END");
			return;
		}


		String sFileName = sInputFilePath.substring(sInputFilePath.lastIndexOf(File.separatorChar)+1);
		StringBuilder sbSubject = new StringBuilder("File ").append( sFileName );
		String sAllFilesPath =  sInputFilePath;
		StringBuilder sMessage = new StringBuilder(sbSubject);
		if(sLogFilePath != null){
			sAllFilesPath = new StringBuilder(sInputFilePath).append(';').append(sLogFilePath).toString();
			sbSubject.append( " not imported" );
			sMessage.append( " not imported" );
		}else{
			sbSubject.append( " imported" );
			sMessage.append( " imported" );
		}

		if (laboratoryid.length()!=0){
			sbSubject.append( ". Laboratory "+laboratoryid+"." );
		}

		//Start Edit the action for ticket mantis 2405 the 24/04/2012
		ArrayList <String> aMails = getMailAddresses();
		//End Edit the action for ticket mantis 2405 the 24/04/2012


		String sAN = "SendMails";
		ActionBlock ab = new ActionBlock();
		ab.setAction(sAN, "SendMail", "1");

		if(aMails.get(0) != null && aMails.get(1) != null ){
			ab.setActionProperty(sAN, "address", aMails.get(0));
			ab.setActionProperty(sAN, "cc", aMails.get(1));
		}
		else if (aMails.get(0) != null && aMails.get(1) == null ){
			ab.setActionProperty(sAN, "address", aMails.get(0));

		}else {
			throw new SapphireException("Email Requester Contact isn't filled.");
		}


		//End Edit the action for ticket mantis 2405 the 24/04/2012
		ab.setActionProperty(sAN, "from", sGlobalFromMail);
		ab.setActionProperty(sAN, "message", sMessage.toString());
		ab.setActionProperty(sAN, "subject", sbSubject.toString());
		ab.setActionProperty(sAN, "filename", sAllFilesPath);

		ap.processActionBlock(ab);


		Logger.logInfo(this.getClass().getSimpleName(),"Procedure ImportExternalLab.sendMail END");
	}

	/**
	 * Get mails addresses related to a workorderid.
	 * @return Email address where send mail
	 * @throws SapphireException
	 */
	//Edit the action for ticket mantis 2405 the 24/04/2012 to return an array with return the cbu_support_email, requester_mail and cbu_mail
	private  ArrayList <String> getMailAddresses() throws SapphireException {
		Logger.logInfo(this.getClass().getSimpleName(),"Procedure ImportExternalLab.getMailAddresses START..");

		DataSet dsMails = this.getQueryProcessor().getSqlDataSet(new StringBuilder("SELECT wo.u_workorderid, req.s_requestid, requester_site.departmentid, ")
				.append("requester_site.u_email AS site_mail, sys.email AS requester_mail, addr.email AS site_support_email, sys2.email AS backup_mail ")
				.append("FROM u_workorder wo  ")
				.append("JOIN s_request req ON req.s_requestid = wo.requestid ")
				.append("LEFT JOIN department requester_site ON  requester_site.departmentid = req.u_requester_site ")
				.append("LEFT JOIN sysuser sys ON sys.sysuserid = req.u_requester_contact ")
				.append("LEFT JOIN sysuser sys2 ON sys2.sysuserid = req.u_backupcontact ")
				.append("LEFT JOIN sdiaddress  sdiaddr JOIN address addr  ON addr.addressid = sdiaddr.addressid AND addr.addresstype = sdiaddr.addresstype and addr.addresstype='Support' ON sdiaddr.sdcid = 'Department' AND sdiaddr.keyid1 = requester_site.departmentid ")
				.append("WHERE u_workorderid = '").append(workorderid).append("' ").toString());
		Logger.logInfo("IMPORTEXTERNALLAB", "Mails retrieved from database : ");
		Logger.logDebug(this.getClass().getSimpleName(),"dsMails :"+dsMails.getRowCount());
		Logger.logDebug(this.getClass().getSimpleName(),dsMails);

		String sRequesterMail = dsMails.getValue(0, "requester_mail", "");
		//String sRequesterCBUMail = dsMails.getValue(0, "site_mail", "");
		String sRequesterSiteMailSupport = dsMails.getValue(0, "site_support_email", "");

		String sBackup_mail = dsMails.getValue(0, "backup_mail", "");

		ArrayList <String> aRetMail= new ArrayList <String> (2);
		if(sRequesterMail.length()>0){
			aRetMail.add(0,sRequesterMail);
		}else{
			aRetMail.add(0,null);
		}
		if(sRequesterSiteMailSupport.length() > 0){
			if (sBackup_mail.length() > 0){
				aRetMail.add(1,sRequesterSiteMailSupport+";"+sBackup_mail);
			}
			else{
				aRetMail.add(1,sRequesterSiteMailSupport);
			}
		}else{
			if (sBackup_mail.length() > 0){
				aRetMail.add(1,sBackup_mail);
			}
			else{
				aRetMail.add(1,null);
			}
		}

		if(aRetMail.get(0)==null){
			throw new SapphireException("Email Requester Contact isn't filled.");
		}

		Logger.logInfo(this.getClass().getSimpleName(),"Procedure ImportExternalLab.getMailAddresses END");
		return aRetMail;
	}

	/**
	 * Release dataitem.
	 * @param dsValidDataItem DataSet containing only sdidataitem to released.
	 * @throws ActionException
	 */
	private void releaseDataItem(DataSet dsValidDataItem) throws ActionException {
		Logger.logInfo(this.getClass().getSimpleName(),"Procedure ImportExternalLab.releaseDataItem START");

		dsValidDataItem.sort("sampleid");
		ActionBlock ab = new ActionBlock();
		@SuppressWarnings("unchecked")
		ArrayList<DataSet> alGroupedBySample = dsValidDataItem.getGroupedDataSets("sampleid");
		for(DataSet dsBySample : alGroupedBySample){

			Logger.logInfo("IMPORTEXTERNALLAB", "DataSet ready to be released : ");
			dsBySample.showData();

			String sSampleId = dsBySample.getValue(0, "sampleid", "");
			String sAN = new StringBuilder("Release_").append(sSampleId).toString();
			ab.setAction(sAN, "ReleaseDataItem", "1");
			ab.setActionProperty(sAN, "sdcid", "Sample");
			ab.setActionProperty(sAN, "keyid1", dsBySample.getColumnValues("sampleid", ";"));
			ab.setActionProperty(sAN, "paramlistid", dsBySample.getColumnValues("paramlistid", ";"));
			ab.setActionProperty(sAN, "paramlistversionid", dsBySample.getColumnValues("paramlistversionid", ";"));
			ab.setActionProperty(sAN, "variantid", dsBySample.getColumnValues("variantid", ";"));
			ab.setActionProperty(sAN, "dataset", dsBySample.getColumnValues("dataset", ";"));
			ab.setActionProperty(sAN, "paramid", dsBySample.getColumnValues("paramid", ";"));
			ab.setActionProperty(sAN, "paramtype", dsBySample.getColumnValues("paramtype", ";"));
			ab.setActionProperty(sAN, "replicateid", dsBySample.getColumnValues("replicateid", ";"));
		}

		if(ab.getActionCount() > 0)
			ap.processActionBlock(ab);

		Logger.logInfo(this.getClass().getSimpleName(),"Procedure ImportExternalLab.releaseDataItem END");

	}

	/**
	 * Check the valuestatus column of the sdidataitem table. If the column is not empty, an error message is writen
	 * @param dsValidData DataSet with dataitems to validate
	 * @return A DataSet containing only valid parameter ready to be released
	 * @throws SapphireException
	 */
	private DataSet checkResultStatus(DataSet dsValidData) throws SapphireException {
		Logger.logInfo(this.getClass().getSimpleName(),"Procedure ImportExternalLab.checkResultStatus START");

		GetLargeSQLRequest glsr = new GetLargeSQLRequest(this.getQueryProcessor(), logger);
		glsr.setSSelectClause("keyid1 AS sampleid, paramlistid AS paramlistid, paramlistversionid AS paramlistversionid, variantid AS variantid, dataset as dataset, paramid AS paramid, paramtype AS paramtype, replicateid AS replicateid, enteredtext, datatypes, valuestatus AS paramstatus ");
		glsr.setSFromClause("sdidataitem ");

		DataSet dsTemp = new DataSet();
		GetLargeSQLRequest.populateDataSet(dsTemp, dsValidData.getColumnValues("sampleid", ";"), "keyid1");
		GetLargeSQLRequest.populateDataSet(dsTemp, dsValidData.getColumnValues("paramlistid", ";"), "paramlistid");
		GetLargeSQLRequest.populateDataSet(dsTemp, dsValidData.getColumnValues("paramlistversionid", ";"), "paramlistversionid");
		GetLargeSQLRequest.populateDataSet(dsTemp, dsValidData.getColumnValues("variantid", ";"), "variantid");
		GetLargeSQLRequest.populateDataSet(dsTemp, dsValidData.getColumnValues("dataset", ";"), "dataset");
		GetLargeSQLRequest.populateDataSet(dsTemp, dsValidData.getColumnValues("paramid", ";"), "paramid");
		GetLargeSQLRequest.populateDataSet(dsTemp, dsValidData.getColumnValues("paramtype", ";"), "paramtype");
		GetLargeSQLRequest.populateDataSet(dsTemp, dsValidData.getColumnValues("replicateid", ";"), "replicateid");
		Logger.logInfo("IMPORTEXTERNALLAB", "DataSet populated with sdidataitem PK : ");
		dsTemp.showData();

		DataSet dsParams = glsr.executeQuery(dsTemp);
		Logger.logInfo("IMPORTEXTERNALLAB", "DataItem with status : ");
		dsParams.showData();

		DataSet dsParamsToRelease = new DataSet();

		for(int i=0 ; i<dsParams.getRowCount() ; i++){
			if(dsParams.getValue(i, "paramstatus", "").length() == 0)
				dsParamsToRelease.copyRow(dsParams, i, 1);
			else
				buildError(ERROR_8,
						dsParams.getValue(i, "sampleid", ""),
						dsParams.getValue(i, "paramlistid", ""),
						dsParams.getValue(i, "paramlistversionid", ""),
						dsParams.getValue(i, "variantid", ""),
						dsParams.getValue(i, "dataset", ""),
						dsParams.getValue(i, "paramid", ""),
						dsParams.getValue(i, "paramtype", ""),
						dsParams.getValue(i, "replicateid", ""),
						dsParams.getValue(i, "paramstatus", ""));

		}

		//Set workorderid value
		dsParamsToRelease.setString(-1, "workorderid", dsValidData.getValue(0, "workorderid", ""));

		Logger.logInfo(this.getClass().getSimpleName(),"Procedure ImportExternalLab.checkResultStatus END");
		return dsParamsToRelease;
	}

	/**
	 * Update DataSets / Samples / WorkOrder status
	 * @param dsValidData DataSet containing sampleid column with sample id code to synchronize.
	 * @throws ActionException
	 */
	private void syncStatus(DataSet dsValidData) throws ActionException {
		Logger.logInfo(this.getClass().getSimpleName(),"Procedure ImportExternalLab.syncStatus START");

		ActionBlock ab = new ActionBlock();
		String sUniqueListOfSample = getUniqueValues(dsValidData, "sampleid");

		if(sUniqueListOfSample == null || sUniqueListOfSample.length() == 0){
			Logger.logInfo(this.getClass().getSimpleName(),"No Sample to synchronise.");
			return;
		}

		String sAN = "UpdateDSStatus";
		ab.setAction(sAN, "UpdateDatasetStatus", "1");
		ab.setActionProperty(sAN, "sdcid", "Sample");
		ab.setActionProperty(sAN, "keyid1", sUniqueListOfSample);

		sAN = "SyncSDIStatus";
		ab.setAction(sAN, "SyncSDIDataSetStatus", "1");
		ab.setActionProperty(sAN, "sdcid", "Sample");
		ab.setActionProperty(sAN, "keyid1", sUniqueListOfSample);

		sAN = "SyncSDIWIStatus";
		ab.setAction(sAN, "SyncSDIWIStatus", "1");
		ab.setActionProperty(sAN, "sdcid", "Sample");
		ab.setActionProperty(sAN, "keyid1", sUniqueListOfSample);

		sAN = "SyncWOStatus";
		ab.setAction(sAN, "SyncWOStatus", "1");
		ab.setActionProperty(sAN, "workorderid", dsValidData.getValue(0, "workorderid", ""));

		ap.processActionBlock(ab);

		Logger.logInfo(this.getClass().getSimpleName(),"Procedure ImportExternalLab.syncStatus END");
	}

	/**
	 * Enter dataitem results in the DB
	 * @param dsValidData DataSet containing only parameter PK to update
	 * @throws ActionException
	 */
	private void updateResultInDB(DataSet dsValidData) throws ActionException{
		Logger.logInfo(this.getClass().getSimpleName(), "Method updateResultInDB START...");

		Logger.logInfo(this.getClass().getSimpleName(), "isAqualabFile:"+isAqualabFile);

		Logger.logInfo(this.getClass().getSimpleName(), "isGlobalFile:"+isGlobalFile);


		ActionBlock ab = new ActionBlock();
		String sAN = "";

		dsValidData.sort("sampleid A, paramlistid A");

		@SuppressWarnings("unchecked")
		ArrayList<DataSet> alGroupedBySamplePL = dsValidData.getGroupedDataSets("sampleid,paramlistid");

		for(DataSet dsCurrent : alGroupedBySamplePL){

			sAN = new StringBuilder("EnterDI_").append(dsCurrent.getValue(0, "sampleid", "")).append('_').append(dsCurrent.getValue(0, "paramlistid", "")).toString();
			ab.setAction(sAN, "EnterDataItem", "1");
			ab.setActionProperty(sAN, "sdcid", "Sample");
			ab.setActionProperty(sAN, "keyid1", dsCurrent.getColumnValues("sampleid", ";"));
			ab.setActionProperty(sAN, "paramlistid", dsCurrent.getColumnValues("paramlistid", ";"));
			ab.setActionProperty(sAN, "paramlistversionid", dsCurrent.getColumnValues("paramlistversionid", ";"));
			ab.setActionProperty(sAN, "variantid", dsCurrent.getColumnValues("variantid", ";"));
			ab.setActionProperty(sAN, "dataset", dsCurrent.getColumnValues("dataset", ";"));
			ab.setActionProperty(sAN, "paramid", dsCurrent.getColumnValues("paramid", ";"));
			ab.setActionProperty(sAN, "paramtype", dsCurrent.getColumnValues("paramtype", ";"));
			ab.setActionProperty(sAN, "replicateid", dsCurrent.getColumnValues("replicateid", ";"));
			/*
			 * Start
			 * Add By maennami for the mantis 0010317
			 *
			 * */
			if(!isAqualabFile){
				ab.setActionProperty(sAN, "rule_samplefromaqualabfile", "N");
			}else{

				ab.setActionProperty(sAN, "rule_samplefromaqualabfile", "Y");
			}

			/*
			 * End
			 * */
			ab.setActionProperty(sAN, "enteredtext", dsCurrent.getColumnValues("result", ";"));
			ab.setActionProperty(sAN, "propsmatch", "Y");




			if(isAqualabFile){


				sAN = new StringBuilder("EditDI_").append(dsCurrent.getValue(0, "sampleid", "")).append('_').append(dsCurrent.getValue(0, "paramlistid", "")).toString();
				ab.setAction(sAN, "EditDataItem", "1");
				ab.setActionProperty(sAN, "sdcid", "Sample");
				ab.setActionProperty(sAN, "keyid1", dsCurrent.getColumnValues("sampleid", ";"));
				ab.setActionProperty(sAN, "paramlistid", dsCurrent.getColumnValues("paramlistid", ";"));
				ab.setActionProperty(sAN, "paramlistversionid", dsCurrent.getColumnValues("paramlistversionid", ";"));
				ab.setActionProperty(sAN, "variantid", dsCurrent.getColumnValues("variantid", ";"));
				ab.setActionProperty(sAN, "dataset", dsCurrent.getColumnValues("dataset", ";"));
				ab.setActionProperty(sAN, "paramid", dsCurrent.getColumnValues("paramid", ";"));
				ab.setActionProperty(sAN, "paramtype", dsCurrent.getColumnValues("paramtype", ";"));
				ab.setActionProperty(sAN, "replicateid", dsCurrent.getColumnValues("replicateid", ";"));
				ab.setActionProperty(sAN, "u_start_testing_dt", dsCurrent.getColumnValues("u_start_testing_dt", ";"));
				ab.setActionProperty(sAN, "u_cofrac", dsCurrent.getColumnValues("u_cofrac", ";"));
				ab.setActionProperty(sAN, "propsmatch", "Y");




			}

		}

		HashMap<String,String> hmSample = new HashMap<String, String>();
		for (int i = 0; i < dsValidData.getRowCount(); i++) {
			if(dsValidData.getCalendar(i, "u_extlab_receivedt") != null){
				hmSample.put(dsValidData.getValue(i, "sampleid", ""), dsValidData.getValue(i, "u_extlab_receivedt"));
			}
		}

		if(ab.getActionCount() > 0)
			this.getActionProcessor().processActionBlock(ab);

		if( hmSample.size() != 0 ){
			PropertyList pl = new PropertyList();
			pl.setProperty("sdcid", "Sample");
			pl.setProperty("keyid1", OpalUtil.toDelimitedString(hmSample.keySet(), ";"));
			pl.setProperty("u_extlab_receivedt", OpalUtil.toDelimitedString(hmSample.values(), ";"));
			getActionProcessor().processAction("EditSDI", "1", pl);
		}

		Logger.logInfo(this.getClass().getSimpleName(), "Method updateResultInDB END");

	}

	/**
	 * Get semi-colon list of value in DataSet without duplicate values
	 * @param dsValidData The input dataset
	 * @param sColumnid Columnid to extract values
	 * @return The string (semi-colon separated unique values)
	 */
	private String getUniqueValues(DataSet dsValidData, String sColumnid) {

		Logger.logInfo("IMPORTEXTERNALLAB",	"Method getUniqueValues Start...");

		StringBuilder sbRet = new StringBuilder(dsValidData.getRowCount() * 20);
		HashSet<String> hsSample = new HashSet<String>();

		for(int i = 0 ; i<dsValidData.getRowCount() ; i++){
			hsSample.add(dsValidData.getValue(i, sColumnid, ""));
		}

		String [] tab = hsSample.toArray(new String[0]);
		for (int i = 0; i < tab.length; i++) {
			sbRet.append(';').append(tab[i]);

		}
		String sRet = sbRet.length() > 0 ? sbRet.substring(1).toString() : sbRet.toString();


		Logger.logInfo("IMPORTEXTERNALLAB",	"Method getUniqueValues End.");

		return sRet;

	}

	/**
	 *
	 * <table>
	 * <th>Error</th><th>Error Message</th>
	 * <tr><td>1</td>	<td>No result imported! Workorder doesn�t exist in the database</td></tr>
	 * <tr><td>2</td>	<td>No result imported! Workorder status is not correct</td></tr>
	 * <tr><td>3</td>	<td>No result imported one sample <Sample Id>! Sample doesn�t exist in the system</td></tr>
	 * <tr><td>4</td>	<td>No result imported one sample <Sample Id>! Status is not correct</td></tr>
	 * <tr><td>5</td>	<td>No result imported one Analysis <Sample Id>-<Analysis Code>|<Analysis version>|<Analysis Method>|<dataset>! Analysis doesn�t exist</td></tr>
	 * <tr><td>6</td>	<td>No result imported one Analysis <Sample Id>-<Analysis Code>|<Analysis version>|<Analysis Method>|<dataset>! Status is not correct</td></tr>
	 * <tr><td>7</td>	<td>No result imported on parameter <Sample Id>-<Analysis Code>|<Analysis version>|<Analysis Method>|<dataset>-<paramid>|<paramtype>|<replicateid>! Status is not correct</td></tr>
	 * <tr><td>2a</td>	<td>No result imported! Result file empty.</td></tr>
	 * <tr><td>8</td>	<td>The result <Sample Code>-<Analysis Code>|<Version>|<Method>|<dataset>-<paramid>|<paramtype>|<replicateid> could not be released! DataType is not correct (<Sapphire parameter status>)</td></tr>
	 * </table>
	 * @param dsDBContent Correlated (with file) informations found in DB
	 * @param dsFileContent Formatted informations found in input file
	 * @return A dataset containing only no empty result analysis which passed validation
	 * @throws SapphireException
	 */
	private DataSet verifyData(DataSet dsDBContent, DataSet dsFileContent) throws SapphireException {
		Logger.logInfo(this.getClass().getSimpleName(),"Procedure ImportExternalLab.verifyData START...");

		boolean bDefaultValue=dsDBContent.isValidColumn("defaultvalue");

		Logger.logInfo(this.getClass().getSimpleName(), "dsFileContent :"+dsFileContent.getRowCount());
		Logger.logDebug(this.getClass().getSimpleName(),dsFileContent);

		DataSet dsValidData = buildEmptyDS();
		if(dsDBContent.getRowCount() == 0){
			buildError(ERROR_1);
			return null;
		}
		else{
			String sWOStatus = dsDBContent.getValue(0, "wo_status", "");
			Logger.logDebug(this.getClass().getSimpleName(),"sWOStatus :"+sWOStatus);
			if(!sWOStatus.equals("Sent to lab") && !sWOStatus.equals("In Progress") && !sWOStatus.equals("Invoiced")) {
				buildError(ERROR_2);
				Logger.logInfo(this.getClass().getSimpleName(),"Procedure ImportExternalLab.verifyData END");
				return null;
			}
			else if (dsFileContent.getRowCount() == 0){
				buildError(ERROR_2a);
				Logger.logInfo(this.getClass().getSimpleName(),"Procedure ImportExternalLab.verifyData END");
				return null;
			} else {
				HashMap<String, String> hmFilter2 = new HashMap<String, String>();
				hmFilter2.put("emptyresult", BaseAction.NO);
				DataSet  dsNotEmpty= dsFileContent.getFilteredDataSet(hmFilter2);
				Logger.logDebug(this.getClass().getSimpleName(),"dsNotEmpty :"+dsNotEmpty.getRowCount());
				Logger.logDebug(this.getClass().getSimpleName(),dsNotEmpty);
				if (dsNotEmpty.getRowCount() == 0) {
					buildError(ERROR_2a);
					Logger.logInfo(this.getClass().getSimpleName(),"Procedure ImportExternalLab.verifyData END");
					return null;
				} else {
					String sWOAltLabo = dsDBContent.getValue(0 ,"u_altlabworkorder",BaseAction.NO);
					Logger.logDebug(this.getClass().getSimpleName(),"sWOAltLabo :"+sWOAltLabo);
					if (!bisXML) {
						// Normal way
						Logger.logDebug(this.getClass().getSimpleName(),"It is not a XML");
						dsValidData = verifDataWithoutExtLab(dsDBContent, dsFileContent, bDefaultValue);
					}else if(bisXML && sWOAltLabo.equals(BaseAction.YES) ) {
						//Separate EXTLAB_ANALYSISREF and EXTLAB_ANALYSISREF empty or not
						Logger.logDebug(this.getClass().getSimpleName(),"XML and Alternative Lab");
						HashMap hmFilter = new HashMap();
						hmFilter.put("emptyextlabref", BaseAction.YES);
						DataSet dsFileContWithoutExtLab = dsFileContent.getFilteredDataSet(hmFilter);
						hmFilter = new HashMap();
						hmFilter.put("emptyextlabref", BaseAction.NO);
						DataSet dsFileContWithExtLab = dsFileContent.getFilteredDataSet(hmFilter);
						Logger.logDebug(this.getClass().getSimpleName(),"dsFileContWithoutExtLab :"+dsFileContWithoutExtLab.getRowCount());
						Logger.logDebug(this.getClass().getSimpleName(),dsFileContWithoutExtLab.getRowCount());
						Logger.logDebug(this.getClass().getSimpleName(),"dsFileContWithExtLab :"+dsFileContWithExtLab.getRowCount());
						Logger.logDebug(this.getClass().getSimpleName(),dsFileContWithExtLab);
						if(dsFileContWithoutExtLab.getRowCount()>0){
							DataSet dsValidDataWithoutExtLab = verifDataWithoutExtLab(dsDBContent, dsFileContWithoutExtLab, bDefaultValue);
							Logger.logDebug(this.getClass().getSimpleName(),"dsValidDataWithoutExtLab :"+dsValidDataWithoutExtLab.getRowCount());
							Logger.logDebug(this.getClass().getSimpleName(),dsValidDataWithoutExtLab);
							Logger.logDebug(this.getClass().getSimpleName(),"Transfer dsValidDataWithoutExtLab to dsValidData");
							dsValidData.copyRow(dsValidDataWithoutExtLab,-1,1);
							Logger.logDebug(this.getClass().getSimpleName(),"dsValidData UPDATED 1:"+dsValidData.getRowCount());
							Logger.logDebug(this.getClass().getSimpleName(),dsValidData);
						}
						if(dsFileContWithExtLab.getRowCount()>0){
							DataSet dsValidDataWithExtLab = verifDataWithExtLab(dsDBContent, dsFileContWithExtLab, bDefaultValue);
							Logger.logDebug(this.getClass().getSimpleName(),"dsValidDataWithExtLab :"+dsValidDataWithExtLab.getRowCount());
							Logger.logDebug(this.getClass().getSimpleName(),dsValidDataWithExtLab);
							Logger.logDebug(this.getClass().getSimpleName(),"Transfer dsValidDataWithExtLab to dsValidData");
							dsValidData.copyRow(dsValidDataWithExtLab,-1,1);
							Logger.logDebug(this.getClass().getSimpleName(),"dsValidData UPDATED 2:"+dsValidData.getRowCount());
							Logger.logDebug(this.getClass().getSimpleName(),dsValidData);
						}
					}else {
						// Normal way
						Logger.logDebug(this.getClass().getSimpleName(),"Other case");
						dsValidData = verifDataWithoutExtLab(dsDBContent, dsFileContent, bDefaultValue);
					}
				}
			}
		}
		Logger.logInfo(this.getClass().getSimpleName(), "dsValidData FINAL:"+dsValidData.getRowCount());
		Logger.logDebug(this.getClass().getSimpleName(),dsValidData);
		Logger.logInfo(this.getClass().getSimpleName(),"Procedure ImportExternalLab.verifyData END");
		return dsValidData;
	}

	private DataSet verifDataWithoutExtLab(DataSet dsDBContent, DataSet dsFileContent, boolean bDefaultValue) {
		Logger.logInfo(this.getClass().getSimpleName(),"Method verifDataWithoutExtLab START...");
		DataSet dsValidData= buildEmptyDS();
		dsFileContent.sort("sampleid A, paramlistid A, paramlistversionid A, variantid A, dataset A, paramid A, paramtype A, replicateid A");
		dsDBContent.sort("sampleid A, paramlistid A, paramlistversionid A, variantid A, dataset A, paramid A, paramtype A, replicateid A");


		Logger.logInfo(this.getClass().getSimpleName(), "dsFileContent sorted:");
		Logger.logDebug(dsFileContent);


		Logger.logInfo(this.getClass().getSimpleName(), "dsDBContent sorted:");
		Logger.logDebug(dsDBContent);

		@SuppressWarnings("unchecked")
		ArrayList<DataSet> alGroupedBySample = dsFileContent.getGroupedDataSets("sampleid");
		for (DataSet dsCurrentSampleInFile : alGroupedBySample) {

			String sCurrentSampleId = dsCurrentSampleInFile.getValue(0, "sampleid");
			HashMap<String, String> hmFilter = new HashMap<String, String>();
			hmFilter.put("sampleid", sCurrentSampleId);
			DataSet  dsCurrentSampleInDB= dsDBContent.getFilteredDataSet(hmFilter);

			if(dsCurrentSampleInDB.getRowCount() == 0){
				hmFilter.clear();
				hmFilter.put("emptyresult", "N");
				if (dsCurrentSampleInFile.findRow(hmFilter)>=0){
					buildError(ERROR_3, sCurrentSampleId);
				}
				continue;
			}
			String sCurrentSampleStatus = dsCurrentSampleInDB.getValue(0, "samplestatus", "");
			boolean bStopLoopsForSample=false;

			@SuppressWarnings("unchecked")
			ArrayList<DataSet> alGroupedByAnalysis = dsCurrentSampleInFile.getGroupedDataSets("paramlistid,paramlistversionid,variantid,dataset");
			for (DataSet dsFileByAnalysis : alGroupedByAnalysis) {

				String sPLId = dsFileByAnalysis.getValue(0, "paramlistid", "");
				String sPLVersionId = dsFileByAnalysis.getValue(0, "paramlistversionid", "");
				String sVariantId = dsFileByAnalysis.getValue(0, "variantid", "");
				String sDataSet = dsFileByAnalysis.getValue(0, "dataset", "");

				hmFilter.clear();
				hmFilter.put("paramlistid", sPLId);
				hmFilter.put("paramlistversionid", sPLVersionId);
				hmFilter.put("variantid", sVariantId);
				hmFilter.put("dataset", sDataSet);

				DataSet dsDBFilteredOnAnalysis = dsCurrentSampleInDB.getFilteredDataSet(hmFilter);

				if(dsDBFilteredOnAnalysis.getRowCount() == 0){
					hmFilter.clear();
					hmFilter.put("emptyresult", "N");
					if (dsFileByAnalysis.findRow(hmFilter)>=0){
						buildError(ERROR_5, sCurrentSampleId, sPLId, sPLVersionId, sVariantId, sDataSet);
					}
					continue;
				}
				String sPLStatus = dsDBFilteredOnAnalysis.getValue(0, "datasetstatus", "");

				for(int i=0 ; i < dsFileByAnalysis.getRowCount() ; i++){

					String sParamId = dsFileByAnalysis.getValue(i, "paramid", "");
					String sParamType = dsFileByAnalysis.getValue(i, "paramtype", "");
					String sReplicateId = dsFileByAnalysis.getValue(i, "replicateid", "");

					boolean bEmptyresultInFile=false;
					if (dsFileByAnalysis.getValue(i, "emptyresult", BaseAction.NO).equals(BaseAction.YES)) bEmptyresultInFile=true;

					hmFilter.clear();
					hmFilter.put("paramid", sParamId);
					hmFilter.put("paramtype", sParamType);
					hmFilter.put("replicateid", sReplicateId);

					int rowNum = dsDBFilteredOnAnalysis.findRow(hmFilter);

					if(rowNum == -1 && !bEmptyresultInFile)
						buildError(ERROR_7, sCurrentSampleId, sPLId, sPLVersionId, sVariantId, sDataSet,sParamId, sParamType, sReplicateId);
					else if (rowNum >=0){

						String sResultInDB = dsDBFilteredOnAnalysis.getValue(rowNum, "result", "");
						String sResultImport = dsFileByAnalysis.getValue(i, "result", "");
						if (bDefaultValue && bEmptyresultInFile)
							sResultImport = dsDBFilteredOnAnalysis.getValue(rowNum, "defaultvalue", "");

						if (sResultImport.length()>0){

							if (dsDBFilteredOnAnalysis.getValue(rowNum, "datatypes", "").equals("N"))
								sResultImport= new StringBuilder(sResultImport).append(' ').append(dsFileByAnalysis.getValue(i, "units", "")).toString().trim();

							if (!sResultInDB.equals(sResultImport)){
								if ((sCurrentSampleStatus.equals("Cancelled") || sCurrentSampleStatus.equals("Closed") || sCurrentSampleStatus.equals("Completed") || sCurrentSampleStatus.equals("Reviewed"))){
									buildError(ERROR_4, sCurrentSampleId);
									bStopLoopsForSample=true;
									break;
								}
								else if ((sPLStatus.equals("Cancelled") || sPLStatus.equals("Completed"))){
									buildError(ERROR_6, sCurrentSampleId, sPLId, sPLVersionId, sVariantId, sDataSet);
									break;
								}
								else {
									dsValidData.copyRow(dsFileByAnalysis, i, 1);
									if ((bDefaultValue && bEmptyresultInFile) || dsDBFilteredOnAnalysis.getValue(rowNum, "datatypes", "").equals("N"))
										dsValidData.setString(dsValidData.getRowCount() - 1,"result", sResultImport);
								}
							}
							else if (sResultInDB.equals(sResultImport) && dsDBFilteredOnAnalysis.getValue(rowNum, "releasedflag", "N").equals("N")){
								dsValidData.copyRow(dsFileByAnalysis, i, 1);
								dsValidData.setString(dsValidData.getRowCount() - 1,"result", sResultImport);
							}

						}

					}
				}
				if (bStopLoopsForSample) break;
			}
		}
		Logger.logInfo(this.getClass().getSimpleName(),"Method verifDataWithoutExtLab END");
		return dsValidData;
	}

	private DataSet verifDataWithExtLab(DataSet dsDBContent, DataSet dsFileContent, boolean bDefaultValue) {
		Logger.logInfo(this.getClass().getSimpleName(),"Method verifDataWithExtLab START...");
		DataSet dsValidData = buildEmptyDS();
		dsFileContent.sort("sampleid A, u_extlab_analysisref A,  u_extlab_paramref A, replicateid A");
		dsDBContent.sort("sampleid A, u_extlab_analysisref A,  u_extlab_paramref A, replicateid A");

		Logger.logInfo(this.getClass().getSimpleName(), "dsFileContent sorted:");
		Logger.logDebug(dsFileContent);


		Logger.logInfo(this.getClass().getSimpleName(), "dsDBContent sorted:");
		Logger.logDebug(dsDBContent);

		ArrayList<DataSet> alGroupedBySample = dsFileContent.getGroupedDataSets("sampleid");
		for (DataSet dsCurrentSampleInFile : alGroupedBySample) {
			Logger.logDebug(this.getClass().getSimpleName(),"New Sample Group #"+alGroupedBySample.indexOf(dsCurrentSampleInFile));

			String sCurrentSampleId = dsCurrentSampleInFile.getValue(0, "sampleid");
			Logger.logDebug(this.getClass().getSimpleName(),"sCurrentSampleId :"+sCurrentSampleId);
			HashMap<String, String> hmFilter = new HashMap<String, String>();
			hmFilter.put("sampleid", sCurrentSampleId);
			DataSet  dsCurrentSampleInDB= dsDBContent.getFilteredDataSet(hmFilter);
			Logger.logDebug(this.getClass().getSimpleName(),"dsCurrentSampleInDB :"+dsCurrentSampleInDB.getRowCount());
			Logger.logDebug(this.getClass().getSimpleName(),dsCurrentSampleInDB);

			if(dsCurrentSampleInDB.getRowCount() == 0){
				hmFilter.clear();
				hmFilter.put("emptyresult", "N");
				if (dsCurrentSampleInFile.findRow(hmFilter)>=0){
					buildError(ERROR_3, sCurrentSampleId);
				}
				continue;
			}
			String sCurrentSampleStatus = dsCurrentSampleInDB.getValue(0, "samplestatus", "");
			boolean bStopLoopsForSample=false;


			ArrayList<DataSet> alGroupedByAnalysis = dsCurrentSampleInFile.getGroupedDataSets("u_extlab_analysisref");
			for (DataSet dsFileByAnalysis : alGroupedByAnalysis) {
				Logger.logDebug(this.getClass().getSimpleName(),"dsFileByAnalysis:"+dsFileByAnalysis.getRowCount());
				Logger.logDebug(this.getClass().getSimpleName(),dsFileByAnalysis);
				String sExtLab_Analysis = dsFileByAnalysis.getValue(0, "u_extlab_analysisref", "");
				String sExtLab_Param = dsFileByAnalysis.getValue(0, "u_extlab_paramref", "");
				Logger.logDebug(this.getClass().getSimpleName(),"sExtLab_Analysis :"+sExtLab_Analysis);
				hmFilter.clear();
				hmFilter.put("u_extlab_analysisref", sExtLab_Analysis);

				DataSet dsDBFilteredOnAnalysis = dsCurrentSampleInDB.getFilteredDataSet(hmFilter);
				Logger.logDebug(this.getClass().getSimpleName(),"dsDBFilteredOnAnalysis :"+dsDBFilteredOnAnalysis.getRowCount());
				Logger.logDebug(this.getClass().getSimpleName(),dsDBFilteredOnAnalysis);

				if(dsDBFilteredOnAnalysis.getRowCount() == 0){
					hmFilter.clear();
					hmFilter.put("emptyresult", BaseAction.NO);
					if (dsFileByAnalysis.findRow(hmFilter)>=0){
						buildError(ERROR_9, sCurrentSampleId, sExtLab_Analysis);
					}
					continue;
				}
				String sPLStatus = dsDBFilteredOnAnalysis.getValue(0, "datasetstatus", "");

				for(int i=0 ; i < dsFileByAnalysis.getRowCount() ; i++){

					String sReplicateId = dsFileByAnalysis.getValue(i, "replicateid", "");

					boolean bEmptyresultInFile=false;
					if (dsFileByAnalysis.getValue(i, "emptyresult", BaseAction.NO).equals(BaseAction.YES)) bEmptyresultInFile=true;

					hmFilter.clear();
					hmFilter.put("replicateid", sReplicateId);
					hmFilter.put("u_extlab_paramref", sExtLab_Param);

					int rowNum = dsDBFilteredOnAnalysis.findRow(hmFilter);
					Logger.logDebug(this.getClass().getSimpleName(),"rowNum :"+rowNum);
					Logger.logDebug(this.getClass().getSimpleName(),"bEmptyresultInFile :"+bEmptyresultInFile);
					if(rowNum == -1 && !bEmptyresultInFile) {
						buildError(ERROR_10, sCurrentSampleId, sExtLab_Analysis, sExtLab_Param, sReplicateId);
					}else if (rowNum >=0){

						String sResultInDB = dsDBFilteredOnAnalysis.getValue(rowNum, "result", "");
						String sResultImport = dsFileByAnalysis.getValue(i, "result", "");
						if (bDefaultValue && bEmptyresultInFile) {
							sResultImport = dsDBFilteredOnAnalysis.getValue(rowNum, "defaultvalue", "");
						}
						if (sResultImport.length()>0){

							if (dsDBFilteredOnAnalysis.getValue(rowNum, "datatypes", "").equals("N"))
								sResultImport= new StringBuilder(sResultImport).append(' ').append(dsFileByAnalysis.getValue(i, "units", "")).toString().trim();

							if (!sResultInDB.equals(sResultImport)){
								Logger.logDebug(this.getClass().getSimpleName(),"Result different");
								if ((sCurrentSampleStatus.equals("Cancelled") || sCurrentSampleStatus.equals("Closed") || sCurrentSampleStatus.equals("Completed") || sCurrentSampleStatus.equals("Reviewed"))){
									buildError(ERROR_4, sCurrentSampleId);
									bStopLoopsForSample=true;
									break;
								}
								else if ((sPLStatus.equals("Cancelled") || sPLStatus.equals("Completed"))){
									String sPLId = dsDBFilteredOnAnalysis.getValue(0, "paramlistid", "");
									String sPLVersionId = dsDBFilteredOnAnalysis.getValue(0, "paramlistversionid", "");
									String sVariantId = dsDBFilteredOnAnalysis.getValue(0, "variantid", "");
									String sDataSet = dsDBFilteredOnAnalysis.getValue(0, "dataset", "");
									buildError(ERROR_6, sCurrentSampleId, sPLId, sPLVersionId, sVariantId, sDataSet);
									break;
								}
								else {
									dsValidData.copyRow(dsDBFilteredOnAnalysis, rowNum, 1);

									if ((bDefaultValue && bEmptyresultInFile) || dsDBFilteredOnAnalysis.getValue(rowNum, "datatypes", "").equals(BaseAction.NO))
										dsValidData.setString(dsValidData.getRowCount() - 1,"result", sResultImport);
								}
							}
							else if (sResultInDB.equals(sResultImport) && dsDBFilteredOnAnalysis.getValue(rowNum, "releasedflag", BaseAction.NO).equals(BaseAction.NO)){
								Logger.logDebug(this.getClass().getSimpleName(),"Same Result but not Released");
								dsValidData.copyRow(dsDBFilteredOnAnalysis, rowNum, 1);
								dsValidData.setString(dsValidData.getRowCount() - 1,"result", sResultImport);
							}

						}

					}
				}
				if (bStopLoopsForSample) break;
			}
		}
		Logger.logInfo(this.getClass().getSimpleName(),"Method verifDataWithExtLab END");
		return dsValidData;
	}
	/**
	 * Get workorder informations about workorder and analysis in database
	 * @return DataSet with informations (analysis pk, param items pk, statuses, ...)
	 */
	private DataSet getWorkOrderInformation() {
		Logger.logInfo(this.getClass().getSimpleName(),"Procedure ImportExternalLab.getWorkOrderInformation START...");
		Logger.logDebug(this.getClass().getSimpleName(),"isAqualabFile :"+isAqualabFile);
		Logger.logDebug(this.getClass().getSimpleName(),"bisXML :"+bisXML);
		Logger.logDebug(this.getClass().getSimpleName(),"isGlobalFile :"+isGlobalFile);
		StringBuilder sbSQL = new StringBuilder();
		sbSQL.append("SELECT wo.u_workorderid AS workorderid, wo.status AS wo_status, wo.laboratoryid as laboratoryid, woi.sampleid AS sampleid, sa.samplestatus AS samplestatus ");
		sbSQL.append(", sdi.s_datasetstatus AS datasetstatus, sdiwii.workitemid AS workitemid, sdiwii.workiteminstance AS workiteminstance ");
		sbSQL.append(", sdii.paramlistid AS paramlistid, sdii.paramlistversionid AS paramlistversionid, sdii.variantid AS variantid, CAST(sdii.dataset AS NVARCHAR) AS dataset ");
		sbSQL.append(", sdii.paramid AS paramid, sdii.paramtype AS paramtype, CAST(sdii.replicateid AS NVARCHAR) AS replicateid, sdii.displayunits AS displayunits, sdii.datatypes AS datatypes, sdii.enteredtext AS result, sdii.releasedflag ");
		if (!isAqualabFile) {
			sbSQL.append(", plia.defaultvalue AS defaultvalue");
		}
		if( isGlobalFile && bisXML) {
			// Columns for Not SmileExtLab and Not AquaLab and for XML file
			sbSQL.append(", pl.u_extlab_analysisref AS u_extlab_analysisref ");
			sbSQL.append(", pli.u_extlab_paramref AS u_extlab_paramref ");
			sbSQL.append(", d.u_altlabworkorder AS u_altlabworkorder ");
		}
		sbSQL.append(" FROM u_workorder wo");
		sbSQL.append(" LEFT JOIN u_workorderitem woi ON wo.u_workorderid = woi.workorderid");
		sbSQL.append(" LEFT JOIN s_sample sa ON sa.s_sampleid = woi.sampleid");
		sbSQL.append(" LEFT JOIN sdidata sdi ON sdi.sdcid = 'Sample' AND sdi.keyid1 = woi.sampleid AND sdi.paramlistid = woi.paramlisid AND sdi.paramlistversionid = woi.paramlistversionid AND sdi.variantid = woi.variantid AND sdi.dataset = woi.instanceid");
		sbSQL.append(" LEFT JOIN sdidataitem sdii ON sdii.sdcid = 'Sample' AND sdii.keyid1 = woi.sampleid AND sdii.paramlistid = woi.paramlisid AND sdii.paramlistversionid = woi.paramlistversionid AND sdii.variantid = woi.variantid AND sdii.dataset = woi.instanceid");

		if( isGlobalFile && bisXML) {
			// Columns for Not SmileExtLab and Not AquaLab and for XML file
			sbSQL.append(" INNER JOIN paramlist pl ON pl.paramlistid = sdi.paramlistid AND pl.paramlistversionid = sdi.paramlistversionid AND pl.variantid = sdi.variantid ");
			sbSQL.append(" INNER JOIN paramlistitem pli ON pli.paramid = sdii.paramid and pli.paramlistid = sdii.paramlistid  AND pli.paramlistversionid = sdii.paramlistversionid AND pli.variantid = sdii.variantid AND pli.paramtype = sdii.paramtype AND pli.paramid=sdii.paramid ");
			sbSQL.append(" INNER JOIN department d on wo.laboratoryid = d.departmentid ");
		}
		if (!isAqualabFile) {
			sbSQL.append(" LEFT JOIN paramlistitem plia ON plia.paramid = sdii.paramid and plia.paramlistid = sdii.paramlistid  AND plia.paramlistversionid = sdii.paramlistversionid AND plia.variantid = sdii.variantid AND plia.paramtype = sdii.paramtype AND plia.paramid=sdii.paramid");
		}
		sbSQL.append(" LEFT JOIN sdiworkitemitem sdiwii ON sdiwii.sdcid = 'Sample' AND sdiwii.keyid1 = sdii.keyid1 AND sdiwii.itemsdcid = 'ParamList' AND sdiwii.itemkeyid1 = sdii.paramlistid AND sdiwii.itemkeyid2 = sdii.paramlistversionid AND sdiwii.itemkeyid3 = sdii.variantid AND sdiwii.iteminstance = sdii.dataset");
		sbSQL.append(" WHERE wo.u_workorderid = '").append(workorderid).append("'  ");
		sbSQL.append(" ORDER BY wo.u_workorderid, woi.sampleid");

		DataSet dsTemp = this.getQueryProcessor().getSqlDataSet(sbSQL.toString());
		Logger.logDebug(this.getClass().getSimpleName(),"dsTemp :"+dsTemp.getRowCount());
		Logger.logDebug(this.getClass().getSimpleName(),dsTemp);
		Logger.logInfo(this.getClass().getSimpleName(),"Procedure ImportExternalLab.getWorkOrderInformation END");
		return dsTemp;

	}

	/**
	 * Wrapper for treating input files regarding extension (excel or xml)
	 * @param sFilePath File path designates the file to process
	 * @return A dataset with needed informations retrieved from the file
	 * @throws Exception
	 */
	private DataSet processFilePath(String sFilePath) throws Exception {

		Logger.logInfo(this.getClass().getSimpleName(), "Method processFilePath START...");

		File fCurrentFile = new File(sFilePath);

		if(!fCurrentFile.isFile()){
			Logger.logInfo(this.getClass().getSimpleName(), "Method processFilePath END");
			return null;
		}
		else{

			String sFileName = fCurrentFile.getName();
			int iLastPointIndex = sFileName.lastIndexOf(".");

			if(iLastPointIndex < 0) return null;
			else{
				String sExtension = sFileName.substring(iLastPointIndex).toLowerCase();
				if(sExtension.toLowerCase().equals(".xls") || sExtension.toLowerCase().equals(".xlsx")){
					bisXML = false;
					Logger.logInfo(this.getClass().getSimpleName(), "Method processFilePath END");
					return processXLSFile(sFilePath);
				}
				else if(sExtension.toLowerCase().equals(".xml")){
					bisXML = true;
					Logger.logInfo(this.getClass().getSimpleName(), "Method processFilePath END");
					return processXMLFile(sFilePath);
				}
				else {
					Logger.logInfo(this.getClass().getSimpleName(), "Method processFilePath END");
					return null;
				}
			}
		}
	}

	/**
	 * Extract informations from an xml file
	 * @param sFilePath Path where file is
	 * @return DataSet with all informations contained in the excel file
	 * @throws Exception
	 */
	private DataSet processXMLFile(String sFilePath) throws Exception {
		Logger.logInfo(this.getClass().getSimpleName(),"Procedure ImportExternalLab.processXMLFile START");

		DataSet dsRet = buildEmptyDS();
		File file = new File(sFilePath);
		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
		DocumentBuilder db = dbf.newDocumentBuilder();
		Document doc = db.parse(file);

		NodeList resultNodeList = doc.getElementsByTagName("RESULT");

		//For each RESULT node of the document
		for(int i=0 ; i	< resultNodeList.getLength() ; i++){
			Node resultNode = resultNodeList.item(i);
			NodeList childNodes = resultNode.getChildNodes();
			boolean bExtLabAnalysisExist = false;
			boolean bExtlabParamExist = false;
			int iLastRow= dsRet.addRow();
			String sDataItemResult="";
			for (int j = 0; j < childNodes.getLength(); j++) {

				Node nCurrentNode = childNodes.item(j);

				String sNodeName = childNodes.item(j).getNodeName();

				if("LIST".equals(sNodeName))
					dsRet.setString(iLastRow, "paramlistid", getNodeText(nCurrentNode, "").trim());

				else if("VERSION".equals(sNodeName))
					dsRet.setString(iLastRow, "paramlistversionid", getNodeText(nCurrentNode, "").trim());

				else if("REF_METHOD".equals(sNodeName))
					dsRet.setString(iLastRow, "variantid", getNodeText(nCurrentNode, "").trim());

				else if("DATASET".equals(sNodeName))
					dsRet.setString(iLastRow, "dataset", getNodeText(nCurrentNode, "").trim());

				else if("PARAMETER".equals(sNodeName))
					dsRet.setString(iLastRow, "paramid", getNodeText(nCurrentNode, "").trim());

				else if("PARAMTYPE".equals(sNodeName))
					dsRet.setString(iLastRow, "paramtype", getNodeText(nCurrentNode, "").trim());

				else if("REPLICATE".equals(sNodeName))
					dsRet.setString(iLastRow, "replicateid", getNodeText(nCurrentNode, "").trim());

				else if("VALUE".equals(sNodeName)){
					sDataItemResult=getNodeText(nCurrentNode, "").trim();
					dsRet.setString(iLastRow, "result", sDataItemResult);
					if(sDataItemResult.length() > 0) {
						dsRet.setValue(iLastRow, "emptyresult", "N");
					}
					else{
						dsRet.setValue(iLastRow, "emptyresult", "Y");
					}
				}
				else if("UNITS".equals(sNodeName)) {
					dsRet.setString(iLastRow, "units", getNodeText(nCurrentNode, "").trim());
				}
				else if("EXTLAB_ANALYSISREF".equals(sNodeName)) {
					bExtLabAnalysisExist = true;
					dsRet.setString(iLastRow, "u_extlab_analysisref", getNodeText(nCurrentNode, "").trim());
				}
				else if("EXTLAB_PARAMREF".equals(sNodeName)) {
					bExtlabParamExist = true;
					dsRet.setString(iLastRow, "u_extlab_paramref", getNodeText(nCurrentNode, "").trim());
				}


			}
			Logger.logDebug(this.getClass().getSimpleName(),"bExtLabAnalysisExist :"+bExtLabAnalysisExist);
			Logger.logDebug(this.getClass().getSimpleName(),"bExtlabParamExist :"+bExtlabParamExist);
			if (bExtLabAnalysisExist && bExtlabParamExist){
				if(!isGlobalFile){
					Logger.logDebug(this.getClass().getSimpleName(),"It is a Global File");
					isGlobalFile = true;
				}
				if( dsRet.getValue(iLastRow, "u_extlab_analysisref").equals("") && dsRet.getValue(iLastRow, "u_extlab_paramref").equals("")){
					Logger.logDebug(this.getClass().getSimpleName(),"Row :"+iLastRow+" - Empty Lab Ref");
					dsRet.setValue(iLastRow,"emptyextlabref",BaseAction.YES);
				}else{
					Logger.logDebug(this.getClass().getSimpleName(),"Row :"+iLastRow+" - NOT Empty Lab Ref");
					dsRet.setValue(iLastRow,"emptyextlabref",BaseAction.NO);
				}
			}

			//Get sampleid
			Node nSampleNode = resultNode.getParentNode();
			NodeList sampleChild = nSampleNode.getChildNodes();
			for(int j=0 ; j<sampleChild.getLength() ; j++){
				if(sampleChild.item(j).getNodeName().equals("SAMPLE_ID")){
					dsRet.setString(iLastRow, "sampleid", getNodeText(sampleChild.item(j), ""));
				}
			}


		}


		NodeList WOList = doc.getElementsByTagName("WO_NUMBER");
		Logger.logInfo(this.getClass().getSimpleName(),"WOList length = " + WOList.getLength());
		Node nWO = WOList.item(0);
		String WOId = getNodeText(nWO, "");
		Logger.logInfo(this.getClass().getSimpleName(),"WOId = " + WOId);
		dsRet.setString(-1, "workorderid", WOId);
		workorderid = WOId;
		Logger.logInfo(this.getClass().getSimpleName(),"Procedure ImportExternalLab.processXMLFile END");

		return dsRet;

	}

	/**
	 * Get the text containted into the CDATA node of a node
	 * @param nNode The parent node of the CDATA node
	 * @param sDefaultValue The default value if the node is null or it has not CDATA child node
	 * @return The string value of the CDATA section
	 */
	private String getNodeText(Node nNode, String sDefaultValue) {

		if(nNode == null)return sDefaultValue;

		NodeList childNodes = nNode.getChildNodes();
		for(int i=0 ; i<childNodes.getLength() ; i++){
			Node nCurrentNode = childNodes.item(i);
			if(nCurrentNode.getNodeType() != Node.CDATA_SECTION_NODE)continue;
			else{
				return nCurrentNode.getNodeValue();
			}
		}

		return sDefaultValue;
	}

	/**
	 * Extract informations from an excel file
	 * @param fCurrentFile Path where file is
	 * @return DataSet with all informations contained in the excel file
	 * @throws IOException
	 */
	private DataSet processXLSFile(String fCurrentFile) throws Exception {

		Logger.logInfo("IMPORTEXTERNALLAB", "Method processXLSFile Start...");

		DataSet dsToReturn = null;

		FileInputStream fis = null;
		try {
			fis = new FileInputStream(fCurrentFile);
			HSSFWorkbook workbook = new HSSFWorkbook(fis);
			detailSheet = workbook.getSheet(sXLDetailSheetName);
			mainSheet = workbook.getSheet(sXLMainSheetName);

			if(detailSheet != null){
				HashMap<String, Character> hmPositionSamples = getSampleList(detailSheet);
				Logger.logDebug(this.getClass().getSimpleName(),"isAqualabFile :"+isAqualabFile);
				Logger.logDebug(this.getClass().getSimpleName(),"isGlobalFile :"+isGlobalFile);
				if(isAqualabFile) {
					dsToReturn = buildAnalysisFromAqualabFile(hmPositionSamples);
				}
				else if (!isGlobalFile) {// For SMILE
					dsToReturn = buildAnalysisFromExcelSheetSMILE(detailSheet, hmPositionSamples);
				}
				else {
					dsToReturn = buildAnalysisFromExcelSheet(detailSheet, hmPositionSamples);
				}
				Logger.logInfo(this.getClass().getSimpleName(), "dsToReturn ="+dsToReturn.getRowCount());
				Logger.logDebug(this.getClass().getSimpleName(),dsToReturn);

				setWorkOrderId(detailSheet, dsToReturn);

			}
			else return null;

		}
		finally{
			fis.close();
		}
		Logger.logDebug( this.getClass().getSimpleName(), "dsToReturn Final :" +dsToReturn.getRowCount() );
		Logger.logDebug( this.getClass().getSimpleName(), dsToReturn );
		Logger.logInfo("IMPORTEXTERNALLAB", "Method processXLSFile End.");

		return dsToReturn;

	}

	/**
	 * For aqualab file, sdidataitem key must be retrieved from the main sheet as the key is not complete in the detail sheet
	 * @param hmPositionSamples
	 * @return A DataSet with sdidataitem key and results
	 * @throws Exception
	 */
	private DataSet buildAnalysisFromAqualabFile(HashMap<String, Character> hmPositionSamples) throws Exception {
		Logger.logInfo(this.getClass().getSimpleName(),"Method buildAnalysisFromAqualabFile START");

		DataSet dsResults = buildEmptyDS();

		int iCurrentRow = 32;
		char cUnitsCol = 'I';
		char cStartCol = 'B';
		char cWIIdCol = cStartCol;
		char cWIInstanceCol = ++cStartCol;//C
		char cAnalysisCol = ++cStartCol;//D
		char cVersionCol = ++cStartCol;//E
		char cDataSetCol = ++cStartCol;//F
		char cVariantCol = ++cStartCol;//G
		char cParameterCol = ++cStartCol;//H
		char cParamTypeCol = ++cStartCol;//I
		char cReplicateCol = ++cStartCol;//J

		String sParamId = getCellValue(mainSheet, iCurrentRow, cParameterCol);

		String sWIId = "";
		String sWIInstance = "";
		String sPLId = "";
		String sPLv = "";
		String sPLVariant = "";
		String sPLInstance = "";

		while(sParamId != null && sParamId.length() > 0){

			String sTempWIId = getCellValue(mainSheet, iCurrentRow, cWIIdCol);
			if(sTempWIId.length() != 0)
				sWIId = sTempWIId;

			String sTempWIIntance = getCellValue(mainSheet, iCurrentRow, cWIInstanceCol);
			if(sTempWIIntance.length() != 0)
				sWIInstance = sTempWIIntance;

			String sTempPLId = getCellValue(mainSheet, iCurrentRow, cAnalysisCol);
			if(sTempPLId.length() != 0)
				sPLId = sTempPLId;

			String sTempPLv = getCellValue(mainSheet, iCurrentRow, cVersionCol);
			if(sTempPLv.length() != 0)
				sPLv = sTempPLv;

			String sTempPLVariant = getCellValue(mainSheet, iCurrentRow, cVariantCol);
			if(sTempPLVariant.length() != 0)
				sPLVariant = sTempPLVariant;

			String sTempPLInstance = getCellValue(mainSheet, iCurrentRow, cDataSetCol);
			if(sTempPLInstance.length() != 0)
				sPLInstance = sTempPLInstance;

			//Regarding Danone's analysis naming convention, WoritemId can't be equal to any analysis id
			if(sWIId.equals(sPLId)){
				sWIId = "";
				sWIInstance = "";
			}

			int iCurrentResultRowInDetailSheet = iCurrentRow - 12;//12 == offset between main and detail sheet rows for result lines
			Set<String> key = hmPositionSamples.keySet();
			for (String sampleid : key) {

				char cCurrentSampleColumn = hmPositionSamples.get(sampleid);

				String sDataItemResult = getCellValue(detailSheet, iCurrentResultRowInDetailSheet, cCurrentSampleColumn);
				Date dStartTestingDate = getCellDate(detailSheet, iCurrentResultRowInDetailSheet, 'H');
				Date dExternalLabReceivedDt = getCellDate(detailSheet, 15, cCurrentSampleColumn);

				Logger.logInfo("IMPORTEXTERNALLAB", "dExternalLabReceivedDt = " + dExternalLabReceivedDt);
				Logger.logInfo("IMPORTEXTERNALLAB", "dStartTestingDate = " + dStartTestingDate);

				if(sDataItemResult.length() > 0){

					int iLastRow = dsResults.addRow();
					String sUnits = getCellValue(detailSheet, iCurrentResultRowInDetailSheet, cUnitsCol);
					dsResults.setValue(iLastRow, "workitemid", sWIId);
					dsResults.setValue(iLastRow, "workiteminstance", sWIInstance);
					dsResults.setValue(iLastRow, "paramlistid", sPLId);
					dsResults.setValue(iLastRow, "paramlistversionid", sPLv);
					dsResults.setValue(iLastRow, "variantid", sPLVariant);
					dsResults.setValue(iLastRow, "dataset", sPLInstance);
					dsResults.setValue(iLastRow, "paramid", getCellValue(mainSheet, iCurrentRow, cParameterCol));
					dsResults.setValue(iLastRow, "paramtype", getCellValue(mainSheet, iCurrentRow, cParamTypeCol));
					dsResults.setValue(iLastRow, "replicateid", getCellValue(mainSheet, iCurrentRow, cReplicateCol));
					dsResults.setValue(iLastRow, "result", sDataItemResult);
					dsResults.setValue(iLastRow, "units", sUnits);
					dsResults.setValue(iLastRow, "sampleid", sampleid);
					dsResults.setValue(iLastRow, "u_cofrac", getCellValue(detailSheet, iCurrentResultRowInDetailSheet, 'G'));
					if (dExternalLabReceivedDt != null)
						dsResults.setDate(iLastRow, "u_extlab_receivedt", dExternalLabReceivedDt.getTime());
					else
						dsResults.setDate(iLastRow, "u_extlab_receivedt", "");

					if (dStartTestingDate != null)
						dsResults.setDate(iLastRow, "u_start_testing_dt", dStartTestingDate.getTime());
					else
						dsResults.setDate(iLastRow, "u_start_testing_dt", "");

				}

			}

			iCurrentRow++;
			sParamId = getCellValue(mainSheet, iCurrentRow, cParameterCol);
		}

		Logger.logInfo(this.getClass().getSimpleName(),"Method buildAnalysisFromAqualabFile END");
		dsResults.setString(-1, "emptyresult", "N");
		return dsResults;

	}

	/**
	 * Set the workorder id in all row of a dataset
	 * @param sheet Excel sheet where search for work order number
	 * @param dsToReturn The input dataset with column "workorderid" filled with the workorder number.
	 */
	private void setWorkOrderId(HSSFSheet sheet, DataSet dsToReturn) {
		Logger.logInfo(this.getClass().getSimpleName(),"Procedure ImportExternalLab.setWorkOrderId START");

		int iWOIdRowNum = 7;
		char cWOIDColNum = 'C';

		String sWorkOrderId = getCellValue(mainSheet, iWOIdRowNum, cWOIDColNum);
		dsToReturn.setString(-1, "workorderid", sWorkOrderId);
		workorderid = sWorkOrderId;
		Logger.logDebug(this.getClass().getSimpleName(),"workorderid :"+workorderid);
		Logger.logInfo(this.getClass().getSimpleName(),"Procedure ImportExternalLab.setWorkOrderId END");
	}

	/**
	 * Build a data set containing data present in the sheet for SMILE
	 * @param sheet Sheet where results are defined.
	 * @param hmPositionSamples HashMap with  key = sample id, value = column number
	 * @return The dataset
	 */
	private DataSet buildAnalysisFromExcelSheetSMILE(HSSFSheet sheet, HashMap<String, Character> hmPositionSamples) {
		Logger.logInfo(this.getClass().getSimpleName(),"Method buildAnalysisFromExcelSheetSMILE START...");
		DataSet dsResults = buildEmptyDS();

		int iCurrentRow = 35; // Verifier avec SMILE
		char cUnitsCol = 'N';
		char cStartCol = 'B';
		char cWIIdCol = cStartCol;
		char cWIInstanceCol = ++cStartCol;//C
		char cAnalysisCol = ++cStartCol;//D
		char cVersionCol = ++cStartCol;//E
		char cDataSetCol = ++cStartCol;//F
		char cVariantCol = ++cStartCol;//G

		char cParameterCol = ++cStartCol;//H or I
		char cParamTypeCol = ++cStartCol;//I or J
		char cReplicateCol = ++cStartCol;//J or K


		String sParamId = getCellValue(sheet, iCurrentRow, cParameterCol);
		Logger.logDebug( this.getClass().getSimpleName(), "sParamId : "+sParamId );
		String sWIId = "";
		String sWIInstance = "";
		String sPLId = "";
		String sPLv = "";
		String sPLVariant = "";
		String sPLInstance = "";

		while(sParamId != null && sParamId.length() > 0){

			String sTempWIId = getCellValue(sheet, iCurrentRow, cWIIdCol);
			if(sTempWIId.length() != 0){
				sWIId = sTempWIId;
				Logger.logDebug( this.getClass().getSimpleName(), "New sWIId : "+sWIId );
			}
			String sTempWIIntance = getCellValue(sheet, iCurrentRow, cWIInstanceCol);
			if(sTempWIIntance.length() != 0)
				sWIInstance = sTempWIIntance;

			String sTempPLId = getCellValue(sheet, iCurrentRow, cAnalysisCol);
			if(sTempPLId.length() != 0)
				sPLId = sTempPLId;
			Logger.logDebug( this.getClass().getSimpleName(), "New sPLId : "+sPLId );
			String sTempPLv = getCellValue(sheet, iCurrentRow, cVersionCol);
			if(sTempPLv.length() != 0)
				sPLv = sTempPLv;

			String sTempPLVariant = getCellValue(sheet, iCurrentRow, cVariantCol);
			if(sTempPLVariant.length() != 0)
				sPLVariant = sTempPLVariant;

			String sTempPLInstance = getCellValue(sheet, iCurrentRow, cDataSetCol);
			if(sTempPLInstance.length() != 0)
				sPLInstance = sTempPLInstance;

			//Regarding Danone's analysis naming convention, WoritemId can't be equal to any analysis id
			if(sWIId.equals(sPLId)){
				Logger.logDebug( this.getClass().getSimpleName(), "sWIId equal to sPLId" );
				sWIId = "";
				sWIInstance = "";
			}

			Set<String> key = hmPositionSamples.keySet();
			for (String sampleid : key) {
				Logger.logDebug( this.getClass().getSimpleName(), "sampleid : "+sampleid );
				String sDataItemResult = getCellValue(sheet, iCurrentRow, hmPositionSamples.get(sampleid));
				Logger.logDebug( this.getClass().getSimpleName(), "sDataItemResult : "+sDataItemResult );

				int iLastRow = dsResults.addRow();
				String sUnits = getCellValue(sheet, iCurrentRow, cUnitsCol);
				dsResults.setValue(iLastRow, "workitemid", sWIId);
				dsResults.setValue(iLastRow, "workiteminstance", sWIInstance);
				dsResults.setValue(iLastRow, "paramlistid", sPLId);
				dsResults.setValue(iLastRow, "paramlistversionid", sPLv);
				dsResults.setValue(iLastRow, "variantid", sPLVariant);
				dsResults.setValue(iLastRow, "dataset", sPLInstance);
				dsResults.setValue(iLastRow, "paramid", getCellValue(sheet, iCurrentRow, cParameterCol));
				dsResults.setValue(iLastRow, "paramtype", getCellValue(sheet, iCurrentRow, cParamTypeCol));
				dsResults.setValue(iLastRow, "replicateid", getCellValue(sheet, iCurrentRow, cReplicateCol));
				dsResults.setValue(iLastRow, "result", sDataItemResult);
				if(sDataItemResult.length() > 0) {
					dsResults.setValue(iLastRow, "emptyresult", BaseAction.NO);
				}
				else {
					dsResults.setValue(iLastRow, "emptyresult", BaseAction.YES);
				}
				dsResults.setValue(iLastRow, "units", sUnits);
				dsResults.setValue(iLastRow, "sampleid", sampleid);
				dsResults.setValue(iLastRow,"emptyextlabref",BaseAction.YES);//Ext Lab is use for Global

			}

			iCurrentRow++;
			sParamId = getCellValue(sheet, iCurrentRow, cParameterCol);

		}

		Logger.logInfo(this.getClass().getSimpleName(),"Procedure buildAnalysisFromExcelSheetSMILE END");
		return dsResults;
	}

	/**
	 * Build a data set containing data present in the sheet for SMILE
	 * @param sheet Sheet where results are defined.
	 * @param hmPositionSamples HashMap with  key = sample id, value = column number
	 * @return The dataset
	 */
	private DataSet buildAnalysisFromExcelSheet(HSSFSheet sheet, HashMap<String, Character> hmPositionSamples) {
		Logger.logInfo(this.getClass().getSimpleName(),"Procedure buildAnalysisFromExcelSheet START...");
		DataSet dsResults = buildEmptyDS();


		int iCurrentRow = 35; // Verifier avec SMILE
		char cUnitsCol = 'N';
		char cStartCol = 'B';
		char cWIIdCol = cStartCol; //B
		char cWIInstanceCol = ++cStartCol; //C
		char cAnalysisCol = ++cStartCol; //D
		char cVersionCol = ++cStartCol; //E
		char cDataSetCol = ++cStartCol; //F
		char cVariantCol = ++cStartCol; //G
		char cExtLabAnalysisRefCol = ++cStartCol; //H
		char cParameterCol = ++cStartCol; //I
		char cParamTypeCol = ++cStartCol; //J
		char cReplicateCol = ++cStartCol; //K
		char cExtLabParamRefCol = ++cStartCol; //L

		String sParamId = getCellValue(sheet, iCurrentRow, cParameterCol);
		Logger.logDebug( this.getClass().getSimpleName(), "sParamId : "+sParamId );
		String sWIId = "";
		String sWIInstance = "";
		String sPLId = "";
		String sPLv = "";
		String sPLVariant = "";
		String sPLInstance = "";

		while(sParamId != null && sParamId.length() > 0){

			String sTempWIId = getCellValue(sheet, iCurrentRow, cWIIdCol);
			if(sTempWIId.length() != 0){
				sWIId = sTempWIId;
				Logger.logDebug( this.getClass().getSimpleName(), "New sWIId : "+sWIId );
			}
			String sTempWIIntance = getCellValue(sheet, iCurrentRow, cWIInstanceCol);
			if(sTempWIIntance.length() != 0)
				sWIInstance = sTempWIIntance;

			String sTempPLId = getCellValue(sheet, iCurrentRow, cAnalysisCol);
			if(sTempPLId.length() != 0)
				sPLId = sTempPLId;
			Logger.logDebug( this.getClass().getSimpleName(), "New sPLId : "+sPLId );
			String sTempPLv = getCellValue(sheet, iCurrentRow, cVersionCol);
			if(sTempPLv.length() != 0)
				sPLv = sTempPLv;

			String sTempPLVariant = getCellValue(sheet, iCurrentRow, cVariantCol);
			if(sTempPLVariant.length() != 0)
				sPLVariant = sTempPLVariant;

			String sTempPLInstance = getCellValue(sheet, iCurrentRow, cDataSetCol);
			if(sTempPLInstance.length() != 0)
				sPLInstance = sTempPLInstance;

			//Regarding Danone's analysis naming convention, WoritemId can't be equal to any analysis id
			if(sWIId.equals(sPLId)){
				Logger.logDebug( this.getClass().getSimpleName(), "sWIId equal to sPLId" );
				sWIId = "";
				sWIInstance = "";
			}

			Set<String> key = hmPositionSamples.keySet();
			for (String sampleid : key) {
				Logger.logDebug( this.getClass().getSimpleName(), "sampleid : "+sampleid );
				String sDataItemResult = getCellValue(sheet, iCurrentRow, hmPositionSamples.get(sampleid));
				Logger.logDebug( this.getClass().getSimpleName(), "sDataItemResult : "+sDataItemResult );

				int iLastRow = dsResults.addRow();
				String sUnits = getCellValue(sheet, iCurrentRow, cUnitsCol);
				dsResults.setValue(iLastRow, "workitemid", sWIId);
				dsResults.setValue(iLastRow, "workiteminstance", sWIInstance);
				dsResults.setValue(iLastRow, "paramlistid", sPLId);
				dsResults.setValue(iLastRow, "paramlistversionid", sPLv);
				dsResults.setValue(iLastRow, "variantid", sPLVariant);
				dsResults.setValue(iLastRow, "dataset", sPLInstance);
				dsResults.setValue(iLastRow, "paramid", getCellValue(sheet, iCurrentRow, cParameterCol));
				dsResults.setValue(iLastRow, "paramtype", getCellValue(sheet, iCurrentRow, cParamTypeCol));
				dsResults.setValue(iLastRow, "replicateid", getCellValue(sheet, iCurrentRow, cReplicateCol));
				dsResults.setValue(iLastRow, "result", sDataItemResult);
				if(sDataItemResult.length() > 0) {
					dsResults.setValue(iLastRow, "emptyresult", BaseAction.NO);
				}
				else{
					dsResults.setValue(iLastRow, "emptyresult", BaseAction.YES);
				}
				dsResults.setValue(iLastRow, "units", sUnits);
				dsResults.setValue(iLastRow, "sampleid", sampleid);
				// Extlab not used for excel import by default emptyresult is set to Yes
				dsResults.setValue(iLastRow,"u_extlab_analysisref", getCellValue(sheet,iCurrentRow,cExtLabAnalysisRefCol));
				dsResults.setValue(iLastRow,"u_extlab_paramref", getCellValue(sheet,iCurrentRow,cExtLabParamRefCol));
				dsResults.setValue(iLastRow, "emptyextlabref", BaseAction.YES);
			}

			iCurrentRow++;
			sParamId = getCellValue(sheet, iCurrentRow, cParameterCol);

		}

		Logger.logInfo(this.getClass().getSimpleName(),"Procedure buildAnalysisFromExcelSheet END");
		return dsResults;
	}

	/**
	 * Get an hashmap containing list of sample id presents in the file and columns where they appears.
	 * @param sheet Excel sheet where search for.
	 * @return HashMap : key = sample id, value = column number
	 * @throws ActionException
	 */
	private HashMap<String, Character> getSampleList(HSSFSheet sheet)  {

		Logger.logInfo(this.getClass().getSimpleName(),"Procedure ImportExternalLab.getSampleList START");

		HashMap<String, Character> hmSampleColumn = new HashMap<String, Character>();

		int iSampleRow = 19;
		char cFirstSampleCol = 'M';

		if("Reception Date in External Lab".equals(getCellValue(sheet, 15, 'I'))){
			isAqualabFile = true;
			iSampleRow = 17;
			cFirstSampleCol = 'J';
		}

		if("External Lab Analysis Ref".equals(getCellValue(sheet, 34, 'H'))){
			isGlobalFile = true;
			iSampleRow = 19;
			cFirstSampleCol = 'O';
		}

		String sCellValue = getCellValue(sheet, iSampleRow, cFirstSampleCol);

		while(sCellValue != null && sCellValue.length() != 0){
			Logger.logDebug( this.getClass().getSimpleName(), "Cell Sample Id adding: " + sCellValue);
			hmSampleColumn.put(sCellValue, cFirstSampleCol);
			cFirstSampleCol++;
			sCellValue = getCellValue(sheet, iSampleRow, cFirstSampleCol);

		}

		Logger.logInfo(this.getClass().getSimpleName(),"Procedure ImportExternalLab.getSampleList END");
		return hmSampleColumn;
	}

	private Date getCellDate(HSSFSheet sheet, int rownum, char cColumnNum){

		Date dReturnDate = null;

		HSSFRow row = sheet.getRow(rownum);
		if(row == null)
			dReturnDate = null;

		HSSFCell cell = row.getCell((short)(cColumnNum-65));
		if(cell == null)
			dReturnDate = null;

		if (cell.getCellType() == HSSFCell.CELL_TYPE_NUMERIC){
			if (HSSFDateUtil.isCellDateFormatted(cell)) {
				dReturnDate = cell.getDateCellValue();
			}
		}

		return dReturnDate;

	}


	/**
	 * Get excel cell value regarding cell type.
	 * @param sheet The sheet where the cell is.
	 * @param rownum The row number (0 - based)
	 * @param cColumnNum The column number
	 * @return The cell value
	 */
	private String getCellValue(HSSFSheet sheet, int rownum, char cColumnNum) {

		String value = "";
		HSSFRow row = sheet.getRow(rownum);
		if(row == null)return value;

		HSSFCell cell = row.getCell((short)(cColumnNum-65));
		if(cell == null) return value;

		switch (cell.getCellType()) {
			case HSSFCell.CELL_TYPE_NUMERIC:
				value = BigDecimal.valueOf(cell.getNumericCellValue()).toPlainString();
				break;

			case HSSFCell.CELL_TYPE_STRING:
				value = cell.getRichStringCellValue().getString().trim();
				break;

			case HSSFCell.CELL_TYPE_BLANK:
				value = "";
				break;

			case HSSFCell.CELL_TYPE_FORMULA:
				value = cell.getCellFormula();
				break;

			default:
				break;
		}

		return value;

	}



	/**
	 * Build an empty DataSet with columns defined for the PK of sdidataitem table.
	 * @return The empty dataset
	 */
	private DataSet buildEmptyDS(){

		DataSet dsResults = new DataSet(connectionInfo);
		dsResults.addColumn("workitemid", DataSet.STRING);
		dsResults.addColumn("workiteminstance", DataSet.STRING);
		dsResults.addColumn("paramlistid", DataSet.STRING);
		dsResults.addColumn("paramlistversionid", DataSet.STRING);
		dsResults.addColumn("variantid", DataSet.STRING);
		dsResults.addColumn("dataset", DataSet.STRING);
		dsResults.addColumn("paramid", DataSet.STRING);
		dsResults.addColumn("paramtype", DataSet.STRING);
		dsResults.addColumn("replicateid", DataSet.STRING);
		dsResults.addColumn("result", DataSet.STRING);
		dsResults.addColumn("units", DataSet.STRING);
		dsResults.addColumn("sampleid", DataSet.STRING);
		dsResults.addColumn("u_cofrac", DataSet.STRING);
		dsResults.addColumn("emptyresult", DataSet.STRING);
		dsResults.addColumn("u_extlab_analysisref", DataSet.STRING);
		dsResults.addColumn("u_extlab_paramref", DataSet.STRING);
		dsResults.addColumn("emptyextlabref", DataSet.STRING);
		return dsResults;
	}




	/**
	 * Append informations to the global variable sbInfoToLog. If the first object passed to the method is a predefined message (ERROR_1, ERROR_2, ...) then this message
	 * if filled with following informations.
	 * @param objects Array of objects to write to log.
	 */
	private void buildError(Object ... objects){

		Logger.logInfo(this.getClass().getSimpleName(), "Method buildError START...");

		if(objects[0] == ERROR_1
				|| objects[0] == ERROR_2
				|| objects[0] == ERROR_3
				|| objects[0] == ERROR_4
				|| objects[0] == ERROR_5
				|| objects[0] == ERROR_6
				|| objects[0] == ERROR_7
				|| objects[0] == ERROR_2a
				|| objects[0] == ERROR_8
				||objects[0] == ERROR_9
				||objects[0] ==ERROR_10){
			Object [] sTabArray = new String[objects.length - 1];

			for(int i=1 ; i<objects.length ; i++)
				sTabArray[i-1] = objects[i].toString();


			String sTemp = String.format(objects[0].toString(), sTabArray);

			sbInfoToLog.append(sTemp).append('\n');

			Logger.logInfo(this.getClass().getSimpleName(), "Method buildError END");

		}
	}

}

