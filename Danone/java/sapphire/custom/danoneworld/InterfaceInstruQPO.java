package sapphire.custom.danoneworld;

import java.io.BufferedReader;
import java.io.File;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.channels.FileChannel;

import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.TimeZone;
import com.labvantage.opal.util.OpalUtil;
import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.StringUtil;
import sapphire.xml.PropertyList;

/**
 * <B>Description:</B> Import CSV File in order to integrate analyse result in the system (it's a task)
 * @author fraber
 * <BR>SPLIMS LabVantage
 * @version  InterfaceInstruQPO.java
 * <BR> Creation: 2012/05/25
 * <BR> Modification:
 */
public class InterfaceInstruQPO extends BaseAction {

    private QueryProcessor qp;
    private ActionProcessor ap;

    private String sVariableFolderName="InstrumentIn";
    private String sVariableFromEmail="InstrumInterfaceMail";
    private String sSeparator=";";
    private File fDirIN=null;
    private String sDirLog=null;
    private String sDirArchive=null;
    private String sDirError=null;
    private String sCurrentFile=null;

    private String sFromMail="";

    private DataSet dsOneFileInfo=null;
    private DataSet dsDataToUpdate=null;

    private  ArrayList<String> alBatchSiteKO=new ArrayList<String>();
    private ArrayList<String> alProductKO=new ArrayList<String>();


	private Boolean bErrorFound=false;
	private StringBuffer sbLogError=null;
	private DataSet dsLineError=null;
	private String [] sErrorMsgTab={
								"Line [LINE_NUMBER]: Analysis result [ANALYSIS_CODE] could not be integrated because the Sample ID [SAMPLE_CODE] was not found in BAMBOO (instrument [INSTRUMENT_NAME]).",
								"Line [LINE_NUMBER]: Analysis result for [ANALYSIS_CODE] could not be integrated because this Analysis was not found in BAMBOO for [SAMPLE_CODE_OR_BATCH_CODE] (instrument [INSTRUMENT_NAME]).",
								"Line [LINE_NUMBER]: Analysis result for [ANALYSIS_CODE] could not be integrated because this Analysis is ambiguous in BAMBOO for [SAMPLE_CODE_OR_BATCH_CODE] (instrument [INSTRUMENT_NAME]).",
								"Line [LINE_NUMBER]: Analysis result [ANALYSIS_CODE] could not be integrated because a Batch for the key Batch site/Product ERP Code/Production date [FIELD_2_3_4] was not found in BAMBOO (instrument [INSTRUMENT_NAME]).",
								"Line [LINE_NUMBER]: Analysis result [ANALYSIS_CODE] could not be integrated because a Batch for the key Batch site/Product ERP Code/Production Order ID [FIELD_2_4_5] was not found in BAMBOO (instrument [INSTRUMENT_NAME])."
								};

	public void processAction(PropertyList properties) throws SapphireException{

		try{

			Logger.logInfo("InterfaceInstruQPO", "Action InterfaceInstruQPO Start...");
			qp = getQueryProcessor();
	        ap = getActionProcessor();

	        setEmailFrom();
	        String [] sFilesPathToImport = getFilesPath();
	        if( sFilesPathToImport == null ){
	        	//No file to import
	        	return;
	        }

			Logger.logInfo("InterfaceInstruQPO", new StringBuffer("***NB files to import").append(sFilesPathToImport.length).toString());

			//checkAllFileStructure(sFilesPathToImport);
			createDataSetFileInfo();

			for(int i=0;i<sFilesPathToImport.length;i++){

				Logger.logInfo("InterfaceInstruQPO", new StringBuffer("******START File  ").append(sFilesPathToImport[i]).toString());

				sCurrentFile = sFilesPathToImport[i];

				cleanDataInDataSetFileInfo();

				readFileData(sFilesPathToImport[i]);

				searchAndSetSecurityDepartment();

				searchAndSetProductid();

				processIntegrationData();

				updateInfoInDataBase();

				if(bErrorFound){
					createLogErrorFile();
				}

				moveFileToArchiveDir(sCurrentFile);

				Logger.logInfo("InterfaceInstruQPO", new StringBuffer("******END File  ").append(sFilesPathToImport[i]).toString());
			}

			Logger.logInfo("InterfaceInstruQPO", "Action InterfaceInstruQPO END...");

		}
    	catch (Exception e) {
            Logger.logError("InterfaceInstruQPO",(new StringBuffer("Exception - ").append(e.getMessage())).toString());
            throw new SapphireException((new StringBuffer("Exception - ").append(e.getMessage())).toString());
    	}

	}

	/**
	 * Set String sVariableFromEmail whith the value of Variable
	 * @throws SapphireException
	 */
	private void setEmailFrom() throws SapphireException {

    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.setEmailFrom Start...");

    	DataSet dsVariables = qp.getSqlDataSet(
                new StringBuilder("SELECT u_variablesid, value ")
                .append("FROM u_variables ")
                .append("WHERE u_variablesid = '").append(sVariableFromEmail).append("'  ").toString());
        Logger.logInfo("InterfaceInstruQPO", "******dsVariables sVariableFromEmail...");
        dsVariables.showData();

    	if(dsVariables.getRowCount()>0){
    		sFromMail=dsVariables.getValue(0,"value","");
        	if(sFromMail.equals("")){
        		throw new SapphireException(new StringBuffer("Please, set variable \"").append(sVariableFromEmail).append("\"").toString());
        	}
    	}else{
    		throw new SapphireException(new StringBuffer("Please, create variable \"").append(sVariableFromEmail).append("\"").toString());
    	}

    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.setEmailFrom END...");
	}
    /**
     * Get a list of files to process and set File directory "Error, Log, In, Archive".
     * @return An array of String of full files pathes.
     * @throws SapphireException When exception occurs.
     */
    private String[] getFilesPath() throws SapphireException {
    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.getFilesPath Start...");

        DataSet dsVariables = qp.getSqlDataSet(
                new StringBuilder("SELECT u_variablesid, value ")
                .append("FROM u_variables ")
                .append("WHERE u_variablesid = '").append(sVariableFolderName).append("'  ").toString());
        Logger.logInfo("InterfaceInstruQPO", "******dsVariables sVariableFolderName...");
        dsVariables.showData();

        if(dsVariables.getRowCount()>0){
        	String sDir=dsVariables.getValue(0,"value","");
        	if(sDir.equals("")){
        		throw new SapphireException(new StringBuffer("Please, set variable \"").append(sVariableFolderName).append("\"").toString());
        	}

        	sDirArchive=new StringBuilder(sDir).append(File.separatorChar).append("ARCHIVE").toString();
        	File fDirArchive=new File(new StringBuilder(sDir).append(File.separatorChar).append("ARCHIVE").toString());
        	if(!fDirArchive.isDirectory()){
        		throw new SapphireException(new StringBuffer("Error, the folder \"").append(fDirArchive.getAbsolutePath()).append("\" doesn't exist.").toString());
        	}

        	sDirLog=new StringBuilder(sDir).append(File.separatorChar).append("LOG").toString();
        	File fDirLog=new File(new StringBuilder(sDir).append(File.separatorChar).append("LOG").toString());
        	if(!fDirLog.isDirectory()){
        		throw new SapphireException(new StringBuffer("Error, the folder \"").append(fDirLog.getAbsolutePath()).append("\" doesn't exist.").toString());
        	}

        	sDirError=new StringBuilder(sDir).append(File.separatorChar).append("ERROR").toString();
        	File fDirError=new File(new StringBuilder(sDir).append(File.separatorChar).append("ERROR").toString());
        	if(!fDirError.isDirectory()){
        		throw new SapphireException(new StringBuffer("Error, the folder \"").append(fDirError.getAbsolutePath()).append("\" doesn't exist.").toString());
        	}

        	fDirIN=new File(new StringBuilder(sDir).append(File.separatorChar).append("IN").toString());
        	if(fDirIN.isDirectory()){
        		String [] sTabToReturn = fDirIN.list();
        		if(sTabToReturn.length==0){
        			Logger.logDebug("INTERFACEINSTRUQPO", new StringBuffer("No file in folder \"").append(fDirIN.getAbsolutePath()).append("\"."));
        			return null;
        		}
        		//file need to be imported in alphabetic order
        		DataSet dsFile=new DataSet();
                dsFile.addColumn("filename",DataSet.STRING);
                int iRow=0;
                for(int i=0;i<sTabToReturn.length ;i++){
                	iRow=dsFile.addRow();
                	dsFile.setString(iRow,"filename", sTabToReturn[i]);
                }
                dsFile.sort("filename");
                for(int i=0 ; i<dsFile.getRowCount(); i++){
                    sTabToReturn [i] = new StringBuilder(fDirIN.getAbsolutePath()).append(File.separatorChar).append(dsFile.getString(i,"filename","")).toString();
                }

                Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.getFilesPath END...");
                return sTabToReturn;
        	}else{
        		throw new SapphireException(new StringBuffer("Error, the folder \"").append(fDirIN.getAbsolutePath()).append("\" doesn't exist.").toString());
        	}

        }else{
        	throw new SapphireException(new StringBuffer("Please, create variable \"").append(sVariableFolderName).append("\"").toString());
        }

    }

    /**
     * CreateDatSet to store split File Info
     * @throws SapphireException
     */
    private void createDataSetFileInfo() throws SapphireException {

    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.createDataSetFileInfo Start...");

    	dsOneFileInfo=new DataSet();
    	dsOneFileInfo.addColumn("line_number",DataSet.NUMBER);
    	dsOneFileInfo.addColumn("instrumentname",DataSet.STRING);
    	dsOneFileInfo.addColumn("batchsite",DataSet.STRING);
    	dsOneFileInfo.addColumn("product_erp",DataSet.STRING);
    	dsOneFileInfo.addColumn("batchdate",DataSet.STRING);
    	dsOneFileInfo.addColumn("productorderid",DataSet.STRING);
    	dsOneFileInfo.addColumn("sampleid",DataSet.STRING);
    	dsOneFileInfo.addColumn("samplingdate",DataSet.STRING);
    	dsOneFileInfo.addColumn("samplingtime",DataSet.STRING);
    	dsOneFileInfo.addColumn("paramlistid",DataSet.STRING);
    	dsOneFileInfo.addColumn("variant",DataSet.STRING);
    	dsOneFileInfo.addColumn("dataset",DataSet.STRING);
    	dsOneFileInfo.addColumn("paramid",DataSet.STRING);
    	dsOneFileInfo.addColumn("paramtype",DataSet.STRING);
    	dsOneFileInfo.addColumn("replicateid",DataSet.STRING);
    	dsOneFileInfo.addColumn("resultvalue",DataSet.STRING);
    	dsOneFileInfo.addColumn("securitydepartment",DataSet.STRING);
    	dsOneFileInfo.addColumn("timezone",DataSet.STRING);
    	dsOneFileInfo.addColumn("s_productid",DataSet.STRING);
    	dsOneFileInfo.addColumn("line_complete",DataSet.STRING);
    	dsOneFileInfo.addColumn("samplefrombatch",DataSet.STRING);


    	dsDataToUpdate=new DataSet();
    	dsDataToUpdate.addColumn("u_sampleing_dt",DataSet.STRING);
    	dsDataToUpdate.addColumn("u_sampleing_time",DataSet.STRING);
    	dsDataToUpdate.addColumn("keyid1",DataSet.STRING);
    	dsDataToUpdate.addColumn("paramlistid",DataSet.STRING);
    	dsDataToUpdate.addColumn("paramlistversionid",DataSet.STRING);
    	dsDataToUpdate.addColumn("variantid",DataSet.STRING);
    	dsDataToUpdate.addColumn("dataset",DataSet.STRING);
    	dsDataToUpdate.addColumn("paramid",DataSet.STRING);
    	dsDataToUpdate.addColumn("paramtype",DataSet.STRING);
    	dsDataToUpdate.addColumn("replicateid",DataSet.STRING);
    	dsDataToUpdate.addColumn("enteredtext",DataSet.STRING);

    	dsLineError=new DataSet();
    	dsLineError.addColumn("line_number",DataSet.NUMBER);
    	dsLineError.addColumn("line_info",DataSet.STRING);

    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.createDataSetFileInfo Start...");

    }

    /**
     * Clean data in DataSet dsOneFileInfo (whithout delete column name != function reset())
     * @throws SapphireException
     */
    private void cleanDataInDataSetFileInfo() throws SapphireException {
    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.cleanDataInDataSetFileInfo Start...");

    	while(dsOneFileInfo.getRowCount()!=0){
    		dsOneFileInfo.deleteRow(0);
    	}

    	while(dsDataToUpdate.getRowCount()!=0){
    		dsDataToUpdate.deleteRow(0);
    	}

    	while(dsLineError.getRowCount()!=0){
    		dsLineError.deleteRow(0);
    	}

    	bErrorFound=false;
    	sbLogError=new StringBuffer();

    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.cleanDataInDataSetFileInfo Start...");
    }

    /**
     * Read File and split data
     * @param sFileToImport path of file process
     * @throws SapphireException
     */
    private void readFileData(String sFileToImport) throws Exception {
    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.processFilePath Start...");
    	BufferedReader buffer = null;
    	try{
    	 FileReader file = new FileReader(sFileToImport);
    	 buffer = new BufferedReader(file);
    	 String sLine="";
    	 int iRow=0;
    	 int iLine=0;
    	 while ((sLine = buffer.readLine()) != null) {
    		 Logger.logInfo("InterfaceInstruQPO",new StringBuffer("**********CUSTOM SPLIMS INFO : ").append(sLine));
    		 iLine++;
    		 if(!sLine.equals("")){
    			 String []sLineSplit=StringUtil.split(sLine.trim(),sSeparator);
    			 if(sLineSplit.length!=15){
    				 Logger.logError("InterfaceInstruQPO2", new StringBuilder("\nError, Line ").append(iLine).append(" in file \"").append(sFileToImport).append("\" hasn't a good structure, impossible to split data correctly.").toString());
    				 generateErrorLog(-1,-1,new StringBuilder("Error, Line ").append(iLine).append(" in file \"").append(sFileToImport).append("\" hasn't a good structure, impossible to split data correctly.").toString(),sLine,iLine);
    				 //throw new SapphireException(new StringBuilder("Error, File \"").append(sFileToImport[).append("\" hasn't a good structure, impossible to split data correctly from each line. (First error on line \"").append((i+1)).append("\").").toString());
    			 }else{
    				 iRow=dsOneFileInfo.addRow();
    				 dsOneFileInfo.setNumber(iRow,"line_number",iLine);
    				 dsOneFileInfo.setString(iRow,"instrumentname",sLineSplit[0].trim());
    				 dsOneFileInfo.setString(iRow,"batchsite",sLineSplit[1].trim());
    				 dsOneFileInfo.setString(iRow,"product_erp",sLineSplit[2].trim());
    				 dsOneFileInfo.setString(iRow,"batchdate",sLineSplit[3].trim());
    				 dsOneFileInfo.setString(iRow,"productorderid",sLineSplit[4].trim());
    				 dsOneFileInfo.setString(iRow,"sampleid",sLineSplit[5].trim());
    				 dsOneFileInfo.setString(iRow,"samplingdate",sLineSplit[6].trim());
    				 dsOneFileInfo.setString(iRow,"samplingtime",sLineSplit[7].trim());
    				 dsOneFileInfo.setString(iRow,"paramlistid",sLineSplit[8].trim());
    				 dsOneFileInfo.setString(iRow,"variant",sLineSplit[9].trim());
    				 dsOneFileInfo.setString(iRow,"dataset",sLineSplit[10].trim());
    				 dsOneFileInfo.setString(iRow,"paramid",sLineSplit[11].trim());
    				 dsOneFileInfo.setString(iRow,"paramtype",sLineSplit[12].trim());
    				 dsOneFileInfo.setString(iRow,"replicateid",sLineSplit[13].trim());
    				 dsOneFileInfo.setString(iRow,"resultvalue",sLineSplit[14].trim());
    				 dsOneFileInfo.setString(iRow,"line_complete",sLine);
    			 }
    		 }

    	 }
    	 buffer.close();
    	}
    	catch(IOException ioe){
    		Logger.logError("InterfaceInstruQPO2", (new StringBuilder("IOException - ").append(ioe.getMessage())).toString());
    		throw new SapphireException(new StringBuffer("IOException- ").append(ioe.getMessage()).toString());
    	}finally{
    		if (buffer!=null){
				try{
					buffer.close();
				}
				catch(IOException ioefinally){
					Logger.logError("InterfaceInstruQPO2", (new StringBuilder("IOException finally - ").append(ioefinally.getMessage())).toString());
					throw new SapphireException((new StringBuffer("IOException finally - ").append(ioefinally.getMessage())).toString());
				}
			}
    	}
    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.processFilePath END...");
    }


    /**
     * Search and set security Department with the field batchsite in the file (s_departmentid like ('%_Field#4')
     * @throws SapphireException
     */
    private void searchAndSetSecurityDepartment() throws SapphireException {
    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.searchAndSetSecurityDepartment START...");
    	StringBuffer sbSQL;
    	DataSet dsTMP=dsOneFileInfo.copy();
    	dsTMP.sort("batchsite");
    	ArrayList alTMP=dsTMP.getGroupedDataSets("batchsite");
    	for(int i=0;i<alTMP.size();i++){
    		DataSet dsOneBatchSite=(DataSet)alTMP.get(i);
    		Logger.logInfo("InterfaceInstruQPO","********dsOneBatchSite");
    		dsOneBatchSite.showData();

    		if(!dsOneBatchSite.getValue(0,"batchsite","").equals("")){
    			sbSQL=new StringBuffer();
    			sbSQL.append("Select departmentid, u_timezone FROM department ")
    			.append("WHERE departmentid like ('%-").append(dsOneBatchSite.getValue(0,"batchsite","")).append("') ")
    			.append(" AND department.u_type='Internal' and u_level='Site' ");
    			DataSet dsDepartment= qp.getSqlDataSet(sbSQL.toString());
    			Logger.logInfo("InterfaceInstruQPO","********dsDepartment");
    			dsDepartment.showData();
    			if(dsDepartment.getRowCount()>0){
    				for(int j=0;j<dsOneFileInfo.getRowCount();j++){
    					if(dsOneFileInfo.getValue(j,"batchsite","").equals(dsOneBatchSite.getValue(0,"batchsite",""))){
    						dsOneFileInfo.setString(j,"securitydepartment", dsDepartment.getString(0,"departmentid",""));
    						dsOneFileInfo.setString(j,"timezone", dsDepartment.getString(0,"u_timezone",""));
    					}
    				}
    			}else{
    				alBatchSiteKO.add(dsOneBatchSite.getValue(0,"batchsite",""));
    			}
    		}

    	}

    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.searchAndSetSecurityDepartment END...");
    }

    /**
    * Search and set Product ID with the field departmentsecurity and product ERP in the file (TABLE u_erpcode)
    * @throws SapphireException
    */
    private void searchAndSetProductid() throws SapphireException {
    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.searchAndSetProductid START...");
    	StringBuffer sbSQL;
    	DataSet dsTMP=dsOneFileInfo.copy();
    	dsTMP.sort("securitydepartment,product_erp");
    	ArrayList alTMP=dsTMP.getGroupedDataSets("securitydepartment,product_erp");
    	for(int i=0;i<alTMP.size();i++){
    		DataSet dsOneDepartERP=(DataSet)alTMP.get(i);
    		Logger.logInfo("InterfaceInstruQPO","********dsOneDepartERP");
    		dsOneDepartERP.showData();

    		if(!dsOneDepartERP.getValue(0,"securitydepartment","").equals("")&&!dsOneDepartERP.getValue(0,"product_erp","").equals("")){
    			sbSQL=new StringBuffer();
    			sbSQL.append("SELECT u_keyid1 FROM u_erpcode WHERE u_sdcid='Product' and u_status='Active' and u_keyid1 is not null ")
    			.append("AND u_departmentid='").append(dsOneDepartERP.getValue(0,"securitydepartment","")).append("' ")
    			.append("AND u_erpnumber='").append(dsOneDepartERP.getValue(0,"product_erp","")).append("' ");
    			DataSet dsProduct= qp.getSqlDataSet(sbSQL.toString());
    			Logger.logInfo("InterfaceInstruQPO","********dsProduct");
    			if(dsProduct.getRowCount()==1){
    				for(int j=0;j<dsOneFileInfo.getRowCount();j++){
    					if(dsOneFileInfo.getValue(j,"securitydepartment","").equals(dsOneDepartERP.getValue(0,"securitydepartment",""))
    							&&dsOneFileInfo.getValue(j,"product_erp","").equals(dsOneDepartERP.getValue(0,"product_erp",""))){
    						dsOneFileInfo.setString(j,"s_productid", dsProduct.getString(0,"u_keyid1",""));
    					}
    				}
    			}else{
    				alProductKO.add(new StringBuffer(dsOneDepartERP.getValue(0,"securitydepartment","")).append("@@@").append(dsOneDepartERP.getValue(0,"product_erp","")).toString());
    			}
    		}

    	}
    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.searchAndSetProductid END...");
    }


    /**
     * Treatement data in File (filled DataSet and generate Error)
     * @throws SapphireException
     */
    private void processIntegrationData() throws Exception {
    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.processIntegrationData START...");

    	for(int i=0;i<dsOneFileInfo.getRowCount();i++){
    		if(!dsOneFileInfo.getValue(i,"sampleid","").equals("")){
    			if(checkSampleExistance(dsOneFileInfo.getValue(i,"sampleid",""))){
    				getSDIDataItem(i,1);
    			}else{
    				Logger.logError("InterfaceInstruQPO", "****CUSTOM INFO : ERROR 1 SAMPLE NOT FOUND");
    				generateErrorLog(i,1,"","",dsOneFileInfo.getInt(i,"line_number",0));
    			}
    		}else if(!dsOneFileInfo.getValue(i,"batchdate","").equals("")){
    			if(checkAndGetBatchByField4(i)){
    				getSDIDataItem(i,2);
    			}else{
    				Logger.logError("InterfaceInstruQPO", "ERROR 4 BATCH NOT FOUND");
    				generateErrorLog(i,4,"","",dsOneFileInfo.getInt(i,"line_number",0));
    			}
    		}else if(!dsOneFileInfo.getValue(i,"productorderid","").equals("")){
    			if(checkAndGetBatchByField5(i)){
    				getSDIDataItem(i,3);
    			}else{
    				Logger.logError("InterfaceInstruQPO", "ERROR 5 BATCH NOT FOUND");
    				generateErrorLog(i,5,"","",dsOneFileInfo.getInt(i,"line_number",0));
    			}
    		}else{
    			Logger.logError("InterfaceInstruQPO", "ERROR ?? not specify");
    		}
    	}

    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.processIntegrationData END...");
    }

    /**
     *
     * @param sSampleID : S	ample code file in the file
     * @return true: the sample code is OK (exist in database and Sample status is different of ('Completed','Reviewed','Closed')
     * @throws SapphireException
     */
    private boolean checkSampleExistance(String sSampleID) throws Exception {
    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.checkSampleExistance START...");
    	boolean bSampleOk=false;
    	StringBuffer sbSQL=new StringBuffer();
    	sbSQL.append("SELECT s_sampleid FROM s_sample WHERE s_sampleid='").append(sSampleID).append("' and samplestatus not in ('Completed','Reviewed','Closed') ");
    	DataSet dsSample= qp.getSqlDataSet(sbSQL.toString());
		Logger.logInfo("InterfaceInstruQPO","********dsSample ");
		dsSample.showData();
		if(dsSample.getRowCount()>0){
			bSampleOk=true;
		}
    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.checkSampleExistance END...");
    	return bSampleOk;
    }


    /**
     * check if sample linked to batch exists and updates colomn "samplefrombatch" in DataSet dsOneFileInfo
     * Search for a batch matching with:
     * 		-	(S_BATCH – SECURTYDEPARTMENT) = BAMBOO Batch Site for Field #2,
     * 		-	(S_BATCH – S_PRODUCTID) = BAMBOO Product Code for Field #3,
     * 		-	(S_BATCH – CREATEDT) = Field #4 (without time).
     * Field4 is in User Time zone
     * @param index : index of DataSet dsOneFileInfo to update data found with the query on batch
     * @return true: the sample code is OK (exist in database and Sample status is different of ('Completed','Reviewed','Closed')
     * @throws SapphireException
     */
    private boolean checkAndGetBatchByField4(int index) throws Exception {
    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.checkAndGetBatchByField4 START...");
    	boolean bSampleOk=false;
    	DataSet dsSampleByBatchOK=new DataSet();
    	String sDateInFileWithHour=new StringBuffer(dsOneFileInfo.getValue(index,"batchdate","")).append("000000").toString();


    	StringBuffer sbSQL=new StringBuffer();
    	sbSQL.append("SELECT s_sample.s_sampleid, s_batch.createdt, to_char(s_batch.createdt,'dd/MM/yy HH24:MI:ss') as createdtchar  FROM s_batch ")
    	.append("JOIN s_sample ON s_sample.batchid=s_batch.s_batchid and samplestatus not in ('Completed','Reviewed','Closed') ")
    	.append("WHERE s_batch.securitydepartment='").append(dsOneFileInfo.getValue(index,"securitydepartment","")).append("' ")
    	.append("AND s_batch.productid='").append(dsOneFileInfo.getValue(index,"s_productid","")).append("' ")
    	.append("AND s_batch.createdt between to_date('").append(sDateInFileWithHour).append("','yyyyMMddHH24MIss')-1 and to_date('").append(sDateInFileWithHour).append("','yyyyMMddHH24MIss')+1 ");

    	DataSet dsSampleByBatch= qp.getSqlDataSet(sbSQL.toString());
		Logger.logInfo("InterfaceInstruQPO","********dsSampleByBatch Field 4");
		dsSampleByBatch.showData();
		if(dsSampleByBatch.getRowCount()>0){

			DateFormat dfFormatDate = new SimpleDateFormat("yyyyMMddHHmmss");
			Date dDateInFile=dfFormatDate.parse(sDateInFileWithHour);

			Calendar calDateInFile = Calendar.getInstance();
			calDateInFile.setTime(dDateInFile);

			for(int i=0;i<dsSampleByBatch.getRowCount();i++){
				if(compareDateTimezoneDependant(dsOneFileInfo.getValue(index,"timezone",""),calDateInFile,dsSampleByBatch.getCalendar(i,"createdt"))){
			 		Logger.logInfo("InterfaceInstruQPO","*****CUSTOM INFO Date OK");
			 		dsSampleByBatchOK.copyRow(dsSampleByBatch,i,1);
			 	}
			 	else{
			 		Logger.logInfo("InterfaceInstruQPO","*****CUSTOM INFO Date NOT OK");
			 	}
			}
    	}

		if(dsSampleByBatchOK.getRowCount()>0){
			dsOneFileInfo.setString(index,"samplefrombatch",dsSampleByBatchOK.getColumnValues("s_sampleid",";"));
			bSampleOk=true;
		}
    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.checkAndGetBatchByField4 END...");
    	return bSampleOk;
    }

    /**
     * Compare date in file  and create date in database.
     * @param sTimeZoneDepartment String time zone of Department
     * @param calDateInFile Calendar Createdt in File (without Hour, min, second and millis)
     * @param calCreatedtSystem Calendar Createdt get by query (timezone system and with hour, min, second and millis)
     * @return
     * @throws Exception
     */
    private boolean compareDateTimezoneDependant(String sTimeZoneDepartment,Calendar calDateInFile,Calendar calCreatedtSystem) throws Exception {
    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.compareDateTimezoneDependant START...");

    	Logger.logInfo("InterfaceInstruQPO",new StringBuffer("*****CUSTOM INFO TimeZone ").append(sTimeZoneDepartment).toString());
    	Logger.logInfo("InterfaceInstruQPO",new StringBuffer("*****CUSTOM INFO calDateInFile ").append(calDateInFile.getTime()).toString());
    	Logger.logInfo("InterfaceInstruQPO",new StringBuffer("*****CUSTOM INFO calCreatedtSystem ").append(calCreatedtSystem.getTime()).toString());

    	boolean bDateEquals=false;
    	Calendar calOrigin=(Calendar) calCreatedtSystem.clone();

    	TimeZone tTimeZoneSystem=calDateInFile.getTimeZone();
    	Logger.logInfo("InterfaceInstruQPO",new StringBuffer("*****CUSTOM INFO TimeZone systeme ").append(tTimeZoneSystem.toString()).toString());
		int offsetSys=tTimeZoneSystem.getOffset(calDateInFile.getTimeInMillis());
		Logger.logInfo("InterfaceInstruQPO",new StringBuffer("*****CUSTOM INFO Offset System ").append(offsetSys).toString());


		TimeZone tTimeZoneDepartment=TimeZone.getTimeZone(sTimeZoneDepartment);
		Logger.logInfo("InterfaceInstruQPO",new StringBuffer("*****CUSTOM INFO TimeZone user ").append(tTimeZoneDepartment.toString()).toString());
		calCreatedtSystem.setTimeZone(tTimeZoneDepartment);
		int offsetUser=tTimeZoneDepartment.getOffset(calCreatedtSystem.getTimeInMillis());
		Logger.logInfo("InterfaceInstruQPO",new StringBuffer("*****CUSTOM INFO Offset user ").append(offsetUser).toString());

		int offset=offsetUser-offsetSys;

		Logger.logInfo("InterfaceInstruQPO",new StringBuffer("*****CUSTOM INFO Offset ").append(offset).toString());

		calOrigin.add(Calendar.MILLISECOND,offset);
		int iDAYs2 = calOrigin.get(Calendar.DAY_OF_MONTH);
		int iMonths2 = calOrigin.get(Calendar.MONTH);
		int iYears2 = calOrigin.get(Calendar.YEAR);

		Calendar calToCompare=Calendar.getInstance();
		calToCompare.set(iYears2,iMonths2,iDAYs2,0,0,0);
		calToCompare.set(Calendar.MILLISECOND,0);

		Logger.logInfo("InterfaceInstruQPO",new StringBuffer("*****CUSTOM INFO calCreatedtSystem after TimeZone without time (Hour/Min/second/Millis) ").append(calToCompare.getTime()).toString());
		if(calDateInFile.compareTo(calToCompare)==0){
			bDateEquals=true;
		}else{
			bDateEquals=false;
		}
		Logger.logInfo("InterfaceInstruQPO",new StringBuffer("*****CUSTOM INFO bDateEquals ").append(bDateEquals).toString());
		Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.compareDateTimezoneDependant END...");
    	return bDateEquals;


    }


    /**
     * check if sample linked to batch exists and updates colomn "samplefrombatch" in DataSet dsOneFileInfo
     * Search for a batch matching with:
     *	-	(S_BATCH – SECURTYDEPARTMENT) = BAMBOO Batch Site for Field #2,
     *	-	(S_BATCH – S_PRODUCTID) = BAMBOO Product Code for Field #3,
     *	-	(S_BATCH – U_WORKORDERID) = Field #5.
     *
     * @param index : index of DataSet dsOneFileInfo to update data found with the query on batch
     * @return true: the sample code is OK (exist in database and Sample status is different of ('Completed','Reviewed','Closed')
     * @throws SapphireException
     */
    private boolean checkAndGetBatchByField5(int index) throws Exception {
    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.checkAndGetBatchByField5 START...");
    	boolean bSampleOk=false;
    	StringBuffer sbSQL=new StringBuffer();
    	sbSQL.append("SELECT s_sample.s_sampleid FROM s_batch ")
    	.append("JOIN s_sample ON s_sample.batchid=s_batch.s_batchid and samplestatus not in ('Completed','Reviewed','Closed') ")
    	.append("WHERE s_batch.securitydepartment='").append(dsOneFileInfo.getValue(index,"securitydepartment","")).append("' ")
    	.append("AND s_batch.productid='").append(dsOneFileInfo.getValue(index,"s_productid","")).append("' ")
    	.append("AND s_batch.u_workorderid='").append(dsOneFileInfo.getValue(index,"productorderid","")).append("' ");
    	DataSet dsSampleByBatch= qp.getSqlDataSet(sbSQL.toString());
		Logger.logInfo("InterfaceInstruQPO","********dsSampleByBatch Field 5");
		dsSampleByBatch.showData();
		if(dsSampleByBatch.getRowCount()>0){
			dsOneFileInfo.setString(index,"samplefrombatch",dsSampleByBatch.getColumnValues("s_sampleid",";"));
			bSampleOk=true;
		}
    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.checkAndGetBatchByField5 END...");
    	return bSampleOk;
    }

    /**
     * get in table SDIDAtaItem the good information with the file info
     * @param index rowid in dataset dsOneFileInfo
     * @param step if step=1, samplecode is not empty, else if step=2 samplecode is empty and field#4 is not empty, else step=3 sample code is empty and field #5 is not empty
     * @throws SapphireException
     */
    private void getSDIDataItem(int index, int step) throws Exception {
    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.getSDIDataItem START...");

    	StringBuffer sbSQL=new StringBuffer();
    	sbSQL.append("SELECT sdii.keyid1, sdii.paramlistid, sdii.paramlistversionid, sdii.variantid, sdii.dataset, CAST(sdii.dataset AS NVARCHAR) as instance, ");
    	sbSQL.append("sdii.paramid, sdii.paramtype, sdii.replicateid, CAST(sdii.replicateid AS NVARCHAR) as paraminstance ");
    	sbSQL.append("FROM sdidataitem sdii JOIN sdidata sdi ON sdi.sdcid=sdii.sdcid and sdi.keyid1=sdii.keyid1  and sdi.paramlistid=sdii.paramlistid and sdi.paramlistversionid=sdii.paramlistversionid and sdi.variantid=sdii.variantid and sdi.dataset=sdii.dataset ");
    	sbSQL.append("WHERE sdii.sdcid='Sample' AND (sdii.enteredtext is null OR sdii.enteredtext='' or sdii.enteredtext='(null)') AND sdi.s_datasetstatus!='Cancelled' ");
    	if(step==1)
    		sbSQL.append("AND sdii.keyid1='").append(dsOneFileInfo.getValue(index,"sampleid","")).append("' ");
    	else
    		sbSQL.append("AND sdii.keyid1 in ('").append(dsOneFileInfo.getValue(index,"samplefrombatch","").replaceAll(";","','")).append("') ");

    	if(!dsOneFileInfo.getValue(index,"paramlistid","").equals("") || step!=1)
    		sbSQL.append("AND sdii.paramlistid='").append(dsOneFileInfo.getValue(index,"paramlistid","")).append("' ");

    	if(!dsOneFileInfo.getValue(index,"variant","").equals("") || step!=1)
    		sbSQL.append("AND sdii.variantid='").append(dsOneFileInfo.getValue(index,"variant","")).append("' ");

    	if(!dsOneFileInfo.getValue(index,"dataset","").equals(""))
    		sbSQL.append("AND sdii.dataset='").append(dsOneFileInfo.getValue(index,"dataset","")).append("' ");

    	if(!dsOneFileInfo.getValue(index,"paramid","").equals(""))
    		sbSQL.append("AND sdii.paramid='").append(dsOneFileInfo.getValue(index,"paramid","")).append("' ");

    	if(!dsOneFileInfo.getValue(index,"paramtype","").equals("") || step!=1)
    		sbSQL.append("AND sdii.paramtype='").append(dsOneFileInfo.getValue(index,"paramtype","")).append("' ");

    	if(!dsOneFileInfo.getValue(index,"replicateid","").equals("") || step!=1)
    		sbSQL.append("AND sdii.replicateid='").append(dsOneFileInfo.getValue(index,"replicateid","")).append("' ");

    	sbSQL.append("ORDER BY sdii.keyid1 ASC");
    	DataSet dsSDIDataItem= qp.getSqlDataSet(sbSQL.toString());
		Logger.logInfo("InterfaceInstruQPO","********dsSDIDataItem ");
		dsSDIDataItem.showData();

		if(dsSDIDataItem.getRowCount()>0){
			if(step==1){
				// sample code is not empty in the file
				if(dsSDIDataItem.getRowCount()==1){
					int iRowToUpdate=checkMultiSDIDataItemResult(dsSDIDataItem);
					if(iRowToUpdate!=-1){
						updateDataSetForAction(dsSDIDataItem,index,iRowToUpdate);
					}
					else{
						Logger.logError("InterfaceInstruQPO", "ERROR 2 Analysis not found");
						generateErrorLog(index,2,"","",dsOneFileInfo.getInt(index,"line_number",0));
					}
				}else{
					Logger.logError("InterfaceInstruQPO", "ERROR 3 Ambiguous Analysis");
					generateErrorLog(index,3,"","",dsOneFileInfo.getInt(index,"line_number",0));
				}
			}
			else if (step==2||step==3){
				// sample code is empty in the file and (field #4 is not empty or field #5 is not empty)
				int iRowToUpdate=checkMultiSDIDataItemResult(dsSDIDataItem);
				if(iRowToUpdate!=-1){
					updateDataSetForAction(dsSDIDataItem,index,iRowToUpdate);
				}else{
					Logger.logError("InterfaceInstruQPO", "ERROR 2 Analysis not found");
					generateErrorLog(index,2,"","",dsOneFileInfo.getInt(index,"line_number",0));
				}
			}

		}else{
			Logger.logError("InterfaceInstruQPO", "ERROR 2 Analysis not found");
			generateErrorLog(index,2,"","",dsOneFileInfo.getInt(index,"line_number",0));
		}
    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.getSDIDataItem END...");

    }

    /**
     * check the oldest SDIDATAItem sample to update (and not already in the dataset dsDataToUpdate)
     * @param dsSDIDataItem
     * @return
     * @throws SapphireException
     */
    private int checkMultiSDIDataItemResult(DataSet dsSDIDataItem) throws Exception {
    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.checkMultiSDIDataItemResult START...");

    	int iRowToUpdate=-1;
    	int iTmp=-1;
    	HashMap<String,String> hmFindRow=null;
    	for(int i=0;i<dsSDIDataItem.getRowCount();i++){

    		hmFindRow=new HashMap<String,String>();
    		hmFindRow.put("keyid1",dsSDIDataItem.getValue(i,"keyid1",""));
    		hmFindRow.put("paramlistid",dsSDIDataItem.getValue(i,"paramlistid",""));
    		hmFindRow.put("paramlistversionid",dsSDIDataItem.getValue(i,"paramlistversionid",""));
    		hmFindRow.put("variantid",dsSDIDataItem.getValue(i,"variantid",""));
    		hmFindRow.put("dataset",dsSDIDataItem.getValue(i,"instance",""));
    		hmFindRow.put("paramid",dsSDIDataItem.getValue(i,"paramid",""));
    		hmFindRow.put("paramtype",dsSDIDataItem.getValue(i,"paramtype",""));
    		hmFindRow.put("replicateid",dsSDIDataItem.getValue(i,"paraminstance",""));

    		iTmp=dsDataToUpdate.findRow(hmFindRow);

    		if(iTmp==-1){
    			iRowToUpdate=i;
    			Logger.logInfo("InterfaceInstruQPO",new StringBuffer("****CUST INFO : iRowToUpdate = ").append(iRowToUpdate).toString());
    			break;
    		}
    	}
    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.checkMultiSDIDataItemResult END...");
    	return iRowToUpdate;
    }


    /**
     * Update a DataSet with the value to update in database (this dataset will be clean after each file)
     * @param dsSDIDataItem DataSet on Sdidataitem : line need to be updated
     * @param indexInDSFileInfo : index in DataSet dsOneFileInfo : data of sample date and sampling time
     * @throws SapphireException
     */
    private void updateDataSetForAction(DataSet dsSDIDataItem, int indexInDSFileInfo, int iRowToUpdate) throws Exception {
    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.updateDataSetForAction START...");

    	int iRowData=dsDataToUpdate.addRow();

    	dsDataToUpdate.setString(iRowData,"u_sampleing_dt",dsOneFileInfo.getValue(indexInDSFileInfo,"samplingdate",""));
    	dsDataToUpdate.setString(iRowData,"u_sampleing_time",dsOneFileInfo.getValue(indexInDSFileInfo,"samplingtime",""));
    	dsDataToUpdate.setString(iRowData,"keyid1",dsSDIDataItem.getValue(iRowToUpdate,"keyid1",""));
    	dsDataToUpdate.setString(iRowData,"paramlistid",dsSDIDataItem.getValue(iRowToUpdate,"paramlistid",""));
    	dsDataToUpdate.setString(iRowData,"paramlistversionid",dsSDIDataItem.getValue(iRowToUpdate,"paramlistversionid",""));
    	dsDataToUpdate.setString(iRowData,"variantid",dsSDIDataItem.getValue(iRowToUpdate,"variantid",""));
    	dsDataToUpdate.setString(iRowData,"dataset",dsSDIDataItem.getValue(iRowToUpdate,"dataset",""));
    	dsDataToUpdate.setString(iRowData,"paramid",dsSDIDataItem.getValue(iRowToUpdate,"paramid",""));
    	dsDataToUpdate.setString(iRowData,"paramtype",dsSDIDataItem.getValue(iRowToUpdate,"paramtype",""));
    	dsDataToUpdate.setString(iRowData,"replicateid",dsSDIDataItem.getValue(iRowToUpdate,"replicateid",""));
    	dsDataToUpdate.setString(iRowData,"enteredtext",dsOneFileInfo.getValue(indexInDSFileInfo,"resultvalue",""));

    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.updateDataSetForAction END...");
    }

    /**
     * Filled a StringBuffer with all information for Log File and Error File
     * @param indexInDSFileInfo : index row of line error
     * @param iNumError : number of error (cf specification)
     * @throws SapphireException
     */
    private void generateErrorLog(int indexInDSFileInfo, int iNumError, String sOtherMsg, String sLine, int linenumber) throws Exception {
    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.generateErrorLog START...");

    	bErrorFound=true;

     	if(sOtherMsg.equals("")){

    		int iRow=dsLineError.addRow();
        	dsLineError.setNumber(iRow,"line_number",linenumber);
        	dsLineError.setString(iRow,"line_info",dsOneFileInfo.getValue(indexInDSFileInfo,"line_complete",""));
        	Logger.logError("InterfaceInstruQPO", new StringBuffer(" Error line ").append(linenumber).append(" = ").append(dsOneFileInfo.getValue(indexInDSFileInfo,"line_complete","")).toString());

        	String sLineLog=sErrorMsgTab[iNumError-1];
    		sLineLog=sLineLog.replace("[LINE_NUMBER]",dsOneFileInfo.getValue(indexInDSFileInfo,"line_number",""));
    		sLineLog=sLineLog.replace("[ANALYSIS_CODE]",new StringBuffer(dsOneFileInfo.getValue(indexInDSFileInfo,"paramlistid","")).append("/ ").append(dsOneFileInfo.getValue(indexInDSFileInfo,"variant","")).append("/ ").append(dsOneFileInfo.getValue(indexInDSFileInfo,"paramid","")).toString());
    		sLineLog=sLineLog.replace("[INSTRUMENT_NAME]",dsOneFileInfo.getValue(indexInDSFileInfo,"instrumentname",""));
    		if(iNumError==1){
    			sLineLog=sLineLog.replace("[SAMPLE_CODE]",dsOneFileInfo.getValue(indexInDSFileInfo,"sampleid",""));

    		}else if (iNumError==2){
    			//A CORRIGER POUR BATCHCODE
    			if(!dsOneFileInfo.getValue(indexInDSFileInfo,"sampleid","").equals("")){
    				sLineLog=sLineLog.replace("[SAMPLE_CODE_OR_BATCH_CODE]",dsOneFileInfo.getValue(indexInDSFileInfo,"sampleid",""));
    			}
    			else{
    				sLineLog=sLineLog.replace("[SAMPLE_CODE_OR_BATCH_CODE]",dsOneFileInfo.getValue(indexInDSFileInfo,"samplefrombatch",""));
    			}
    		}else if (iNumError==3){
    			sLineLog=sLineLog.replace("[SAMPLE_CODE_OR_BATCH_CODE]",dsOneFileInfo.getValue(indexInDSFileInfo,"sampleid",""));

    		}else if (iNumError==4){
    			sLineLog=sLineLog.replace("[FIELD_2_3_4]",new StringBuffer(dsOneFileInfo.getValue(indexInDSFileInfo,"batchsite","")).append("/ ").append(dsOneFileInfo.getValue(indexInDSFileInfo,"product_erp","")).append("/ ").append(dsOneFileInfo.getValue(indexInDSFileInfo,"batchdate","")).toString());

    		}else if (iNumError==5){
    			sLineLog=sLineLog.replace("[FIELD_2_4_5]",new StringBuffer(dsOneFileInfo.getValue(indexInDSFileInfo,"batchsite","")).append("/ ").append(dsOneFileInfo.getValue(indexInDSFileInfo,"product_erp","")).append("/ ").append(dsOneFileInfo.getValue(indexInDSFileInfo,"productorderid","")).toString());

    		}

    		Logger.logError("InterfaceInstruQPO", new StringBuffer(" Error Log = ").append(sLineLog).toString());
    		sbLogError.append(sLineLog).append("\n");
    	}else{
    		if(linenumber!=-1){
    			int iRow=dsLineError.addRow();
    			dsLineError.setNumber(iRow,"line_number",linenumber);
    			dsLineError.setString(iRow,"line_info",sLine);
    			Logger.logError("InterfaceInstruQPO", new StringBuffer(" Error line ").append(linenumber).append(" = ").append(sLine).toString());
    		}
        	Logger.logError("InterfaceInstruQPO", new StringBuffer(" Error line  = ").append(sLine).toString());
        	Logger.logError("InterfaceInstruQPO", new StringBuffer(" Error Log = ").append(sOtherMsg).toString());
    		sbLogError.append(sOtherMsg).append("\n");
    	}

    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.generateErrorLog END...");
    }

    /**
     * Each time a line in an integrated file named AAAAMMJJHHMM_BAMBOO_INSTRUMENT_XXXX.CSV generates an error, the system:
     *	-	Cancels all modifications already done for the line,
     *	-	Copies the line in \ERROR\AAAAMMJJHHMM_BAMBOO_INSTRUMENT_ERROR_XXXX.CSV file with AAAAMMJJHHMM = Date of integrated file name,
     *	-	Generates an error message in \LOG\AAAAMMJJHHMM_BAMBOO_INSTRUMENT_ERROR_XXXX.LOG file with AAAAMMJJHHMM = Date of integrated file name.
     * All info for Log file is contained into StringBuffer: sbLogError
     * All info of Error File is contained into StringBuffer: sbLineError
     *
     * Call sendMailError Method
     *
     * @throws SapphireException
     */
    private void createLogErrorFile() throws Exception {
    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.createLogErrorFile START...");

    	DateFormat dfFileNameDate = new SimpleDateFormat("yyyyMMddHHmm");
    	File file = new File(sCurrentFile);

    	String sFileNameWithoutDate=file.getName().substring(12);
    	Logger.logInfo("InterfaceInstruQPO", new StringBuffer("****CUSTOM INFO : sFileNameWithoutDate = ").append(sFileNameWithoutDate).toString());
    	String sFileNameWithoutDateAndExtension=sFileNameWithoutDate.substring(0,sFileNameWithoutDate.length()-4);
    	Logger.logInfo("InterfaceInstruQPO", new StringBuffer("****CUSTOM INFO : sFileNameWithoutDateAndExtension = ").append(sFileNameWithoutDateAndExtension).toString());

    	String sErrorName= new StringBuffer(dfFileNameDate.format(new Date())).append(sFileNameWithoutDate).toString();
    	Logger.logInfo("InterfaceInstruQPO", new StringBuffer("****CUSTOM INFO : sErrorName = ").append(sErrorName).toString());

    	String sLogName = new StringBuffer(dfFileNameDate.format(new Date())).append(sFileNameWithoutDateAndExtension).append(".log").toString();
    	Logger.logInfo("InterfaceInstruQPO", new StringBuffer("****CUSTOM INFO : sLogName = ").append(sLogName).toString());

    	FileWriter fw = null;

        try{
        	Logger.logInfo("InterfaceInstruQPO", "****CUSTOM INFO : Write LOG FILE...");
            fw = new FileWriter(new StringBuffer(sDirLog).append(File.separator).append(sLogName).toString());
            fw.write(sbLogError.toString());
        }
        finally{
            if(fw != null) fw.close();
        }

        try{
        	Logger.logInfo("InterfaceInstruQPO", "****CUSTOM INFO : Write ERROR FILE...");
        	StringBuffer sbLineError=new StringBuffer();
        	dsLineError.sort("line_number");
        	for(int i=0;i<dsLineError.getRowCount();i++){
        		sbLineError.append(dsLineError.getValue(i,"line_info",""));
        		if(i<(dsLineError.getRowCount()-1)){
        			sbLineError.append("\n");
        		}
        	}
        	fw = new FileWriter(new StringBuffer(sDirError).append(File.separator).append(sErrorName).toString());
            fw.write(sbLineError.toString());
        }
        finally{
            if(fw != null) fw.close();
        }

        sendMailError(new StringBuffer(sDirLog).append(File.separator).append(sLogName).toString(),new StringBuffer(sDirError).append(File.separator).append(sErrorName).toString());

    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.createLogErrorFile END...");
    }
    /**
     * Send Email with Error and Log File to Batch Site
     * @param sLogFile full path of log file
     * @param sErrorLog full path of error file
     * @throws Exception
     */
    private void sendMailError(String sLogFile, String sErrorLog) throws Exception {
    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.sendMailError START...");

    	String sObject="Anomalies in Analyses results integration from Instrument / [XXX]";

    	String sContent=new StringBuffer("Dear BAMBOO Key Users,\n")
    	.append("Please find enclosed the log and the Excel file containing the errors encountered during Analyses results integration from Instrument [YYY]\n")
    	.append("Best Regards,\n")
    	.append("BAMBOO Team").toString();

    	String sAttach=new StringBuffer(sLogFile).append(";").append(sErrorLog).toString();

    	String sAllSecurityDepartment=OpalUtil.getUniqueValues(dsOneFileInfo.getColumnValues("securitydepartment",";"),";");

    	StringBuffer sbSQL=new StringBuffer();
		sbSQL.append("Select department.departmentid, department.departmentdesc, address.email  ");
		sbSQL.append("From Department  ");
		sbSQL.append("Join Sdiaddress On Sdiaddress.Keyid1=Department.Departmentid And Sdiaddress.Sdcid='Department' And Sdiaddress.Addresstype='Support'  ");
		sbSQL.append("JOIN address ON Sdiaddress.addressid=address.addressid and address.addresstype=sdiaddress.addresstype ");
		sbSQL.append("WHERE departmentid in ('").append(sAllSecurityDepartment.replaceAll(";","','")).append("') ");
		DataSet dsDepartment= qp.getSqlDataSet(sbSQL.toString());
		Logger.logInfo("InterfaceInstruQPO", "****CUSTOM INFO : dsDepartment ");
		dsDepartment.showData();

		if(dsDepartment.getRowCount()>0){
			ActionBlock ab=new ActionBlock();
			for(int i=0;i<dsDepartment.getRowCount();i++){
				StringBuffer sbActionName = new StringBuffer("SendMail_").append(i);
				ab.setAction(sbActionName.toString(), "SendMail", "1");
				ab.setActionProperty(sbActionName.toString(), "address", dsDepartment.getValue(i,"email",""));
				ab.setActionProperty(sbActionName.toString(), "from", sFromMail);
				ab.setActionProperty(sbActionName.toString(), "subject", sObject.replace("[XXX]",dsDepartment.getValue(i,"departmentdesc","")));
				ab.setActionProperty(sbActionName.toString(), "filename", sAttach);
				ab.setActionProperty(sbActionName.toString(), "message", sContent.replace("[YYY]",dsOneFileInfo.getValue(0,"instrumentname","")) );
			}
			if(ab.getActionCount()>0){
				ap.processActionBlock(ab);
			}
		}else{
			Logger.logError("InterfaceInstruQPO2", new StringBuilder("Error, no email has been found to send error and log file (the imported file is ").append(sCurrentFile).toString());
			generateErrorLog(-1,-1,new StringBuilder("Error, no mail address has been found to send error file and log file (the imported file is ").append(sCurrentFile).append(").").toString(),"",-1);
		}

		Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.sendMailError END...");
    }

    /**
     * Update SdidataItem, SDIDATA status and Sample
     * @throws Exception
     */
    private void updateInfoInDataBase() throws Exception {
    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.updateInfoInDataBase START...");
    	int iRow;
    	Logger.logInfo("InterfaceInstruQPO", "******CUSTOM INFO DataSet dsDataToUpdate final for enterDataItem");
    	dsDataToUpdate.showData();

    	if(dsDataToUpdate.getRowCount()>0){
    		enterDataItem();

    		//get unique Keyid1 in DataSet dsDataToUpdate
    		DataSet dsAllDistinctSample=new DataSet();
    		dsAllDistinctSample.addColumn("keyid1",DataSet.STRING);
    		iRow=0;
    		String sDistinctKeyid1=OpalUtil.getUniqueValues(dsDataToUpdate.getColumnValues("keyid1",";"),";");
    		Logger.logInfo("InterfaceInstruQPO",new StringBuffer("******CUSTOM INFO sDistinctKeyid1 = ").append(sDistinctKeyid1).toString());
    		String []sDistinctKeyid1Tab=StringUtil.split(sDistinctKeyid1,";");
    		for(int i=0;i<sDistinctKeyid1Tab.length;i++){
    			if(!sDistinctKeyid1Tab.equals("")&&sDistinctKeyid1Tab[i]!=null){
    				iRow=dsAllDistinctSample.addRow();
    				dsAllDistinctSample.setString(iRow,"keyid1",sDistinctKeyid1Tab[i]);
    			}
    		}
    		Logger.logInfo("InterfaceInstruQPO", "******CUSTOM INFO DataSet dsAllDistinctSample final for UpdateDataSetStatus");
    		dsAllDistinctSample.showData();
    		updateDataSetStatus(dsAllDistinctSample);
    		syncSDIDataSetStatus(dsAllDistinctSample);

    		//get unique Sample keyid1 (sample update must be the same order of the line in the file)
    		DataSet dsEditSample=new DataSet();
    		dsEditSample.addColumn("s_sampleid",DataSet.STRING);
    		dsEditSample.addColumn("samplingdate_file",DataSet.STRING);
    		dsEditSample.addColumn("samplingtime_file",DataSet.STRING);
    		dsEditSample.addColumn("u_sampling_dt",DataSet.DATE);
    		dsEditSample.addColumn("u_samplingtime",DataSet.STRING);

    		ArrayList<String> alSampleToUpdate=new ArrayList<String>();
    		iRow=0;
    		DateFormat dfFormatDate = new SimpleDateFormat("yyyyMMddHHmmss");
    		for(int i=dsDataToUpdate.getRowCount();i>0;i--){
    			if(!alSampleToUpdate.contains(dsDataToUpdate.getValue(i-1,"keyid1",""))){
    				alSampleToUpdate.add(dsDataToUpdate.getValue(i-1,"keyid1",""));
    				iRow=dsEditSample.addRow();
    				dsEditSample.setString(iRow,"s_sampleid",dsDataToUpdate.getValue(i-1,"keyid1",""));
    				dsEditSample.setString(iRow,"samplingdate_file",dsDataToUpdate.getValue(i-1,"u_sampleing_dt",""));
    				dsEditSample.setString(iRow,"samplingtime_file",dsDataToUpdate.getValue(i-1,"u_sampleing_time",""));

    				//format u_samplingtime column from  HHMMSS to HH:MM:SS
    				String sHHMMSS=dsEditSample.getValue(iRow,"samplingtime_file","");
    				if(sHHMMSS.length()==6){
    					String sHHMMSSformat=new StringBuffer(sHHMMSS.substring(0,2)).append(":").append(sHHMMSS.substring(2,4)).append(":").append(sHHMMSS.substring(4,6)).toString();
    					dsEditSample.setString(iRow,"u_samplingtime",sHHMMSSformat);
    				}
    				if(!dsEditSample.getValue(iRow,"samplingdate_file","").equals("")){
    					StringBuffer sbDate=new StringBuffer(dsEditSample.getValue(iRow,"samplingdate_file","")).append(dsEditSample.getValue(iRow,"samplingtime_file","000000"));
    					Date dtDateTmp = dfFormatDate.parse(sbDate.toString());
    					dsEditSample.setDate(iRow, "u_sampling_dt", new Timestamp(dtDateTmp.getTime()) );
    				}

    			}
    		}

    		Logger.logInfo("InterfaceInstruQPO", "******CUSTOM INFO DataSet dsEditSample ");
    		dsEditSample.showData();


    		updateSampleInfo(dsEditSample);
    	}
    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.updateInfoInDataBase END...");
    }

    /**
     * Launch Action EnterDataItem with info in DataSet dsDataToUpdate
     * @throws Exception
     */
    private void enterDataItem() throws Exception {
    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.enterDataItem START...");

    	int MaxParameterInAction=320; // limit 8000 character (approximately 21 by paramlist)
    	int tmp=dsDataToUpdate.getRowCount()/MaxParameterInAction;
    	int start=0;
    	int end=MaxParameterInAction;
    	for(int i=0;i<tmp;i++){
    		Logger.logInfo("InterfaceInstruQPO","******CUSTOM INFO enterDataItem : Start EnterDataItem  , start row="+start+" and end row="+end);
    		HashMap<String, String>  hmEditDataItem = new HashMap<String, String>();
    		hmEditDataItem.put("sdcid","Sample");
    		hmEditDataItem.put("keyid1",dsDataToUpdate.getColumnValues("keyid1",start,end,";"));
    		hmEditDataItem.put("paramlistid",dsDataToUpdate.getColumnValues("paramlistid",start,end,";"));
    		hmEditDataItem.put("paramlistversionid",dsDataToUpdate.getColumnValues("paramlistversionid",start,end,";"));
    		hmEditDataItem.put("variantid",dsDataToUpdate.getColumnValues("variantid",start,end,";"));
    		hmEditDataItem.put("dataset",dsDataToUpdate.getColumnValues("dataset",start,end,";"));
    		hmEditDataItem.put("paramid",dsDataToUpdate.getColumnValues("paramid",start,end,";"));
    		hmEditDataItem.put("paramtype",dsDataToUpdate.getColumnValues("paramtype",start,end,";"));
    		hmEditDataItem.put("replicateid",dsDataToUpdate.getColumnValues("replicateid",start,end,";"));
    		hmEditDataItem.put("enteredtext",dsDataToUpdate.getColumnValues("enteredtext",start,end,";"));
    		hmEditDataItem.put("propsmatch","Y");

    		ActionBlock abEditDataItem = new ActionBlock();
    		abEditDataItem.setAction("EnterDataItem","EnterDataItem","1",hmEditDataItem);
    		ap.processActionBlock(abEditDataItem);
    		Logger.logInfo("InterfaceInstruQPO","******CUSTOM INFO enterDataItem : End enterDataItem  , start row="+start+" and end row="+end);
    		start=start+MaxParameterInAction;
    		end=end+MaxParameterInAction;
    	}
    	if(MaxParameterInAction*tmp<dsDataToUpdate.getRowCount()){
    		start=MaxParameterInAction*tmp;
    		end=dsDataToUpdate.getRowCount();
    		Logger.logInfo("InterfaceInstruQPO","******CUSTOM INFO enterDataItem :  Start enterDataItem  , start row="+start+" and end row="+end);
    		HashMap<String, String>  hmEditDataItem = new HashMap<String, String>();
    		hmEditDataItem.put("sdcid","Sample");
    		hmEditDataItem.put("keyid1",dsDataToUpdate.getColumnValues("keyid1",start,end,";"));
    		hmEditDataItem.put("paramlistid",dsDataToUpdate.getColumnValues("paramlistid",start,end,";"));
    		hmEditDataItem.put("paramlistversionid",dsDataToUpdate.getColumnValues("paramlistversionid",start,end,";"));
    		hmEditDataItem.put("variantid",dsDataToUpdate.getColumnValues("variantid",start,end,";"));
    		hmEditDataItem.put("dataset",dsDataToUpdate.getColumnValues("dataset",start,end,";"));
    		hmEditDataItem.put("paramid",dsDataToUpdate.getColumnValues("paramid",start,end,";"));
    		hmEditDataItem.put("paramtype",dsDataToUpdate.getColumnValues("paramtype",start,end,";"));
    		hmEditDataItem.put("replicateid",dsDataToUpdate.getColumnValues("replicateid",start,end,";"));
    		hmEditDataItem.put("enteredtext",dsDataToUpdate.getColumnValues("enteredtext",start,end,";"));
    		hmEditDataItem.put("propsmatch","Y");

    		ActionBlock abEditDataItem = new ActionBlock();
    		abEditDataItem.setAction("EnterDataItem","EnterDataItem","1",hmEditDataItem);
    		ap.processActionBlock(abEditDataItem);
    		Logger.logInfo("InterfaceInstruQPO","******CUSTOM INFO enterDataItem :  END enterDataItem  , start row="+start+" and end row="+end);
    	}

    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.enterDataItem END...");
    }


    /**
     * Launch Action UpdateDataSetStatus
     * @param dsAllDistinctAnalysis
     * @throws Exception
     */
    private void updateDataSetStatus(DataSet dsAllDistinctSample ) throws Exception {
    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.updateDataSetStatus START...");

    	int MaxParameterInAction=320; // limit 8000 character (approximately 21 by keyid1)
    	int tmp=dsAllDistinctSample.getRowCount()/MaxParameterInAction;
    	int start=0;
    	int end=MaxParameterInAction;
    	for(int i=0;i<tmp;i++){
    		Logger.logInfo("InterfaceInstruQPO","******CUSTOM INFO updateDataSetStatus : Start updateDataSetStatus  , start row="+start+" and end row="+end);
    		HashMap<String, String>  hmUpdateDataSet = new HashMap<String, String>();
    		hmUpdateDataSet.put("sdcid","Sample");
    		hmUpdateDataSet.put("keyid1",dsAllDistinctSample.getColumnValues("keyid1",start,end,";"));


    		ActionBlock abUpdateDataSet = new ActionBlock();
    		abUpdateDataSet.setAction("UpdateDataSet","UpdateDataSetStatus","1",hmUpdateDataSet);
    		ap.processActionBlock(abUpdateDataSet);
    		Logger.logInfo("InterfaceInstruQPO","******CUSTOM INFO updateDataSetStatus : End updateDataSetStatus  , start row="+start+" and end row="+end);
    		start=start+MaxParameterInAction;
    		end=end+MaxParameterInAction;
    	}
    	if(MaxParameterInAction*tmp<dsAllDistinctSample.getRowCount()){
    		start=MaxParameterInAction*tmp;
    		end=dsAllDistinctSample.getRowCount();
    		Logger.logInfo("InterfaceInstruQPO","******CUSTOM INFO updateDataSetStatus:  Start updateDataSetStatus  , start row="+start+" and end row="+end);
    		HashMap<String, String>  hmUpdateDataSet = new HashMap<String, String>();
    		hmUpdateDataSet.put("sdcid","Sample");
    		hmUpdateDataSet.put("keyid1",dsAllDistinctSample.getColumnValues("keyid1",start,end,";"));


    		ActionBlock abUpdateDataSet = new ActionBlock();
    		abUpdateDataSet.setAction("UpdateDataSet","UpdateDataSetStatus","1",hmUpdateDataSet);
    		ap.processActionBlock(abUpdateDataSet);
    		Logger.logInfo("InterfaceInstruQPO","******CUSTOM INFO updateDataSetStatus :  END updateDataSetStatus  , start row="+start+" and end row="+end);
    	}

    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.updateDataSetStatus END...");
    }


    /**
     * Launch Action SyncSDIDataSetStatus
     * @param dsAllDistinctAnalysis
     * @throws Exception
     */
    private void syncSDIDataSetStatus(DataSet dsAllDistinctSample ) throws Exception {
    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.syncSDIDataSetStatus START...");

    	int MaxParameterInAction=320; // limit 8000 character (approximately 21 by keyid1)
    	int tmp=dsAllDistinctSample.getRowCount()/MaxParameterInAction;
    	int start=0;
    	int end=MaxParameterInAction;
    	for(int i=0;i<tmp;i++){
    		Logger.logInfo("InterfaceInstruQPO","******CUSTOM INFO syncSDIDataSetStatus : Start syncSDIDataSetStatus  , start row="+start+" and end row="+end);
    		HashMap<String, String>  hmSyncSample = new HashMap<String, String>();
    		hmSyncSample.put("sdcid","Sample");
    		hmSyncSample.put("keyid1",dsAllDistinctSample.getColumnValues("keyid1",start,end,";"));


    		ActionBlock abSyncSample = new ActionBlock();
    		abSyncSample.setAction("SyncSample","syncSDIDataSetStatus","1",hmSyncSample);
    		ap.processActionBlock(abSyncSample);
    		Logger.logInfo("InterfaceInstruQPO","******CUSTOM INFO syncSDIDataSetStatus : End syncSDIDataSetStatus  , start row="+start+" and end row="+end);
    		start=start+MaxParameterInAction;
    		end=end+MaxParameterInAction;
    	}
    	if(MaxParameterInAction*tmp<dsAllDistinctSample.getRowCount()){
    		start=MaxParameterInAction*tmp;
    		end=dsAllDistinctSample.getRowCount();
    		Logger.logInfo("InterfaceInstruQPO","******CUSTOM INFO syncSDIDataSetStatus:  Start syncSDIDataSetStatus  , start row="+start+" and end row="+end);
    		HashMap<String, String>  hmSyncSample = new HashMap<String, String>();
    		hmSyncSample.put("sdcid","Sample");
    		hmSyncSample.put("keyid1",dsAllDistinctSample.getColumnValues("keyid1",start,end,";"));


    		ActionBlock abSyncSample = new ActionBlock();
    		abSyncSample.setAction("SyncSample","syncSDIDataSetStatus","1",hmSyncSample);
    		ap.processActionBlock(abSyncSample);
    		Logger.logInfo("InterfaceInstruQPO","******CUSTOM INFO syncSDIDataSetStatus :  END syncSDIDataSetStatus  , start row="+start+" and end row="+end);
    	}

    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.syncSDIDataSetStatus END...");
    }

    /**
     * Launch Action EditSDI on Sample
     * @param dsEditSample info of sample to update
     * @throws Exception
     */
    private void updateSampleInfo(DataSet dsEditSample ) throws Exception {
    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.updateSampleInfo START...");

    	int MaxParameterInAction=320; // limit 8000 character (approximately 21 by keyid1)
    	int tmp=dsEditSample.getRowCount()/MaxParameterInAction;
    	int start=0;
    	int end=MaxParameterInAction;
    	for(int i=0;i<tmp;i++){
    		Logger.logInfo("InterfaceInstruQPO","******CUSTOM INFO updateSampleInfo : Start updateSampleInfo  , start row="+start+" and end row="+end);
    		HashMap<String, String>  hmUpdateSample = new HashMap<String, String>();
    		hmUpdateSample.put("sdcid","Sample");
    		hmUpdateSample.put("keyid1",dsEditSample.getColumnValues("s_sampleid",start,end,";"));
    		hmUpdateSample.put("u_sampling_dt",dsEditSample.getColumnValues("u_sampling_dt",start,end,";"));
    		hmUpdateSample.put("u_samplingtime",dsEditSample.getColumnValues("u_samplingtime",start,end,";"));

    		ActionBlock abUpdateSample = new ActionBlock();
    		abUpdateSample.setAction("EditSDI","EditSDI","1",hmUpdateSample);
    		ap.processActionBlock(abUpdateSample);
    		Logger.logInfo("InterfaceInstruQPO","******CUSTOM INFO updateSampleInfo : End updateSampleInfo  , start row="+start+" and end row="+end);
    		start=start+MaxParameterInAction;
    		end=end+MaxParameterInAction;
    	}
    	if(MaxParameterInAction*tmp<dsEditSample.getRowCount()){
    		start=MaxParameterInAction*tmp;
    		end=dsEditSample.getRowCount();
    		Logger.logInfo("InterfaceInstruQPO","******CUSTOM INFO updateSampleInfo:  Start updateSampleInfo  , start row="+start+" and end row="+end);
    		HashMap<String, String>  hmUpdateSample = new HashMap<String, String>();
    		hmUpdateSample.put("sdcid","Sample");
    		hmUpdateSample.put("keyid1",dsEditSample.getColumnValues("s_sampleid",start,end,";"));
    		hmUpdateSample.put("u_sampling_dt",dsEditSample.getColumnValues("u_sampling_dt",start,end,";"));
    		hmUpdateSample.put("u_samplingtime",dsEditSample.getColumnValues("u_samplingtime",start,end,";"));


    		ActionBlock abUpdateSample = new ActionBlock();
    		abUpdateSample.setAction("EditSDI","EditSDI","1",hmUpdateSample);
    		ap.processActionBlock(abUpdateSample);
    		Logger.logInfo("InterfaceInstruQPO","******CUSTOM INFO updateSampleInfo :  END updateSampleInfo  , start row="+start+" and end row="+end);
    	}

    	Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.updateSampleInfo END...");
    }



    /**
    * Move a file to an archive directory (from IN to ARCHIVE)
    * @param filePath Full file path to move.
    * @throws IOException
    * @throws SapphireException
    */
   private void moveFileToArchiveDir(String filePath) throws IOException, SapphireException {
	   Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.moveFileToArchiveDir START...");

       FileChannel in = null; // canal d'entrée
       FileChannel out = null; // canal de sortie

       File fInput = new File(filePath);
       String sOutputPath = new StringBuilder(sDirArchive)
       .append(File.separatorChar)
       .append(fInput.getName()).toString();

       Logger.logInfo("InterfaceInstruQPO", new StringBuffer("***CUSTOM INFO : Input file path : ").append(filePath).toString());
       Logger.logInfo("InterfaceInstruQPO",new StringBuffer("***CUSTOM INFO : Output file path : ").append(sOutputPath).toString());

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

       Logger.logInfo("InterfaceInstruQPO", "Method InterfaceInstruQPO.moveFileToArchiveDir END...");
   }

}
