package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.action.AddSDI;
import sapphire.action.BaseAction;
import sapphire.action.EditSDI;
import sapphire.action.SendMail;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SafeSQL;
import sapphire.util.StringUtil;
import sapphire.xml.PropertyList;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class ImportProductsFromSAP extends BaseAction {


	public static final String DEFAULT_SECURITYUSERID = "BS";
	private File fCurrentFile = null; // Current File
	private String sCurrentFileName = ""; // Current File Name
	private String sDeptFromFileName =  ""; // Current File Name
	private String sDirectory = "";
	private FileReader frCurrentFileReader = null; // Current File Reader
	private BufferedReader brCurrentBufferReader = null; // Current File Buffer Reader
	private DataSet dsCurrentFileInfo = null; // Data with all file data
	private ArrayList<String> alProductTypes = null;
	private ArrayList<String> alCBUvalues = null;
	private FileWriter fwErrorFileWriter = null; // Error File Writer
	private BufferedWriter bwErrorBufferWriter = null; // Error File Buffer Writer
	private FileWriter fwLogFileWriter = null; // Log File Writer
	private BufferedWriter bwLogBufferWriter = null; // Error File Buffer Writer
	private String sCurrentLine = null; // Current File Line
	private StringBuffer sbErrorMessage = null; // StringBuffer for Error Message
	private StringBuffer sbErrorLines = null; // StringBuffer for Lines in error
	
	private String sEmailLogFrom = "";
	public static boolean flag_execute = false;
	public static boolean bDepartmentNotFoundError = false;
	public static boolean bDepartmentAmbiguousError = false;
	public static boolean bMailEmpty = false;
	private String sBambooDept =  "";


	public void processAction(PropertyList props) throws SapphireException {


		Logger.logInfo(this.getClass().getSimpleName(),"Action ImportProductsFromSAP START....");

		if (ImportProductsFromSAP.flag_execute) {
			Logger.logInfo(this.getClass().getSimpleName(), "This task ImportProductsFromSAP is already running");
			setError(getTranslationProcessor().translate("This task ImportProductsFromSAP is already running", connectionInfo.getLanguage()));
			throw new SapphireException(getTranslationProcessor().translate("This task ImportProductsFromSAP is already running", connectionInfo.getLanguage()));
		} else {
			Logger.logInfo(this.getClass().getSimpleName(), "Execution of the action ImportProductsFromSAP START...");
			try {
				ImportProductsFromSAP.flag_execute = true;

				// INPUT PROPERTIES
				HashMap<String, String> hmVariables = getVariables();
				sDirectory = hmVariables.get("SAPInterfaceProductIn");
				sEmailLogFrom = hmVariables.get("SAPInterfaceMail");

				File fInDirectory = new File(sDirectory + File.separator+"IN");
				File[] alFilesToImport = fInDirectory.listFiles();
				Arrays.sort(alFilesToImport);
				for (int iCmptFiles = 0; iCmptFiles < alFilesToImport.length; iCmptFiles++) {

					sbErrorMessage = new StringBuffer();
					sbErrorLines = new StringBuffer();
					fCurrentFile = alFilesToImport[iCmptFiles];
					sCurrentFileName = fCurrentFile.getAbsolutePath();
					Logger.logInfo( this.getClass().getSimpleName(), "File Treatment : "+sCurrentFileName );
					if (!fCurrentFile.isFile()) {
						Logger.logInfo( this.getClass().getSimpleName(), sCurrentFileName+" is not a file" );
						continue;
					}

					frCurrentFileReader = new FileReader(sCurrentFileName);
					brCurrentBufferReader = new BufferedReader(frCurrentFileReader);

					alProductTypes = new ArrayList(Arrays.asList(getRefTypeValues("ProductType").split(";")));
					alCBUvalues = new ArrayList(Arrays.asList(getRefTypeValues("CBUBatchCodinglogic").split(";")));

					sDeptFromFileName = getDepartmentNameFromFile(fCurrentFile);
					// Put all file info into DataSet dsCurrentFileInfo
					dsCurrentFileInfo = getFileInfo(brCurrentBufferReader);

					// Close File
					if (frCurrentFileReader != null)
						frCurrentFileReader.close();
					if (brCurrentBufferReader != null)
						brCurrentBufferReader.close();

					manageProducts(dsCurrentFileInfo);

				}

			}

			catch (SapphireException e) {
				Logger.logError(this.getClass().getSimpleName(), "SapphireException: " +e.getMessage());
				throw new SapphireException(e.getMessage());
			} catch (Exception e) {
				Logger.logError(this.getClass().getSimpleName(), "Exception: " + e.getMessage());
				throw new SapphireException(e.getMessage());
			}

			finally {
				ImportProductsFromSAP.flag_execute = false;
				try {

					if (brCurrentBufferReader != null)
						brCurrentBufferReader.close();
					if (frCurrentFileReader != null)
						frCurrentFileReader.close();
					if (bwErrorBufferWriter != null)
						bwErrorBufferWriter.close();
					if (fwErrorFileWriter != null)
						fwErrorFileWriter.close();
					if (bwLogBufferWriter != null)
						bwLogBufferWriter.close();
					if (fwLogFileWriter != null)
						fwLogFileWriter.close();
				} catch (IOException e) {
					Logger.logError(this.getClass().getSimpleName(), "IOException: " + e.getMessage());
				}
			}

		}

	}
	
	private String getDepartmentNameFromFile(File fCurrentFile) {
		Logger.logInfo( this.getClass().getSimpleName(), "Method getDepartmentNameFromFile START..." );
        String fileName = fCurrentFile.getName();
        
        if (fileName != null) {
			int beginIndex = fileName.toUpperCase().indexOf("_BAMBOO_MAT_")+ 12;
			int endIndex = fileName.toUpperCase().indexOf(".CSV");

			if ( beginIndex != -1 &&  endIndex != -1) {
				Logger.logInfo( this.getClass().getSimpleName(), fileName.substring(beginIndex,endIndex));
				return fileName.substring(beginIndex,endIndex);
			}
		}
		return "";
	}

	private void manageProducts(DataSet dsCurrentFileInfo) throws Exception {
		Logger.logInfo( this.getClass().getSimpleName(), "Method manageProducts START..." );
		if (dsCurrentFileInfo.getRowCount() > 0) {

			for (int i = 0; i < dsCurrentFileInfo.getRowCount(); i++) {
				String statusLine = dsCurrentFileInfo.getString(i, "status_line","");
				
				if (statusLine.equals("") && !bDepartmentAmbiguousError && !bDepartmentNotFoundError) {
					Logger.logDebug(this.getClass().getSimpleName(), "Line "+i +" no error");
					String sProductId = dsCurrentFileInfo.getString(i, "s_productid");
					String sProductDesc = dsCurrentFileInfo.getString(i, "productdesc",BaseAction.NULL);
					String sERPCode = dsCurrentFileInfo.getString(i, "u_erpnumber",BaseAction.NULL);
					String sProductType = dsCurrentFileInfo.getString(i, "u_producttype");
					String sCBUBatchCodingLogicFlag = dsCurrentFileInfo.getString(i, "u_cbubatchcodinglogicflag",BaseAction.NULL);

					if (doesProductExists(sProductId)) {
						Logger.logDebug(this.getClass().getSimpleName(), "Edit Product");
						//Update
						PropertyList plUpdate = new PropertyList();
						plUpdate.setProperty(EditSDI.PROPERTY_SDCID, "Product");
						plUpdate.setProperty(EditSDI.PROPERTY_KEYID1, sProductId);
						plUpdate.setProperty(EditSDI.PROPERTY_KEYID2, "1");
						plUpdate.setProperty("productdesc", sProductDesc);
						plUpdate.setProperty("u_erpcode", sERPCode);
						plUpdate.setProperty("u_producttype", sProductType);
						plUpdate.setProperty("u_cbubatchcodinglogicflag", sCBUBatchCodingLogicFlag);
						getActionProcessor().processAction(EditSDI.ID, EditSDI.VERSIONID, plUpdate);
						
						if (!doesERPExistsForProduct(sERPCode,sProductId)) {
							Logger.logDebug(this.getClass().getSimpleName(), "Add ERP");
							PropertyList plCreateERP = new PropertyList();
							plCreateERP.setProperty(AddSDI.PROPERTY_SDCID, "ERPCode");
							plCreateERP.setProperty("u_sdcid", "Product");
							plCreateERP.setProperty("u_keyid1", sProductId);
							plCreateERP.setProperty("u_erpnumber", sERPCode);
							plCreateERP.setProperty("erpcodedesc", sProductDesc);
							plCreateERP.setProperty("u_status", "Active");
							plCreateERP.setProperty("is_guardian_managed", "N");
							plCreateERP.setProperty("u_departmentid",sBambooDept);
							plCreateERP.setProperty("securitydepartment",sBambooDept);
							plCreateERP.setProperty("securityuser", DEFAULT_SECURITYUSERID);
							getActionProcessor().processAction(AddSDI.ID, AddSDI.VERSIONID, plCreateERP);
						}
						
					}else {
						Logger.logDebug( this.getClass().getSimpleName(), "New Product " );
						//Create
						PropertyList plUpdate = new PropertyList();
						plUpdate.setProperty(AddSDI.PROPERTY_SDCID, "Product");
						plUpdate.setProperty(AddSDI.PROPERTY_KEYID1, sProductId);
						plUpdate.setProperty(AddSDI.PROPERTY_KEYID2, "1");
						plUpdate.setProperty("productdesc", sProductDesc);
						plUpdate.setProperty("u_erpcode", sERPCode);
						plUpdate.setProperty("u_producttype", sProductType);
						plUpdate.setProperty("u_cbubatchcodinglogicflag", sCBUBatchCodingLogicFlag);
						plUpdate.setProperty("productstage", "Active");
						getActionProcessor().processAction(AddSDI.ID, AddSDI.VERSIONID, plUpdate);

						Logger.logDebug( this.getClass().getSimpleName(), "Add ERPCode" );
						PropertyList plCreateERP = new PropertyList();
						plCreateERP.setProperty(AddSDI.PROPERTY_SDCID, "ERPCode");
						plCreateERP.setProperty("u_sdcid", "Product");
						plCreateERP.setProperty("u_keyid1", sProductId);
						plCreateERP.setProperty("u_erpnumber", sERPCode);
						plCreateERP.setProperty("erpcodedesc", sProductDesc);
						plCreateERP.setProperty("u_status", "Active");
						plCreateERP.setProperty("is_guardian_managed", "N");
						plCreateERP.setProperty("u_departmentid",sBambooDept);
						plCreateERP.setProperty("securitydepartment",sBambooDept);
						plCreateERP.setProperty("securityuser", DEFAULT_SECURITYUSERID);
						getActionProcessor().processAction(AddSDI.ID, AddSDI.VERSIONID, plCreateERP);
					}
				}else {
					manageErrorLines(i, dsCurrentFileInfo.getString(i, "status_line", ""));
					continue;
				}
			}

		}
		Logger.logDebug(this.getClass().getSimpleName(),"sbErrorLines.length :"+sbErrorLines.length() );
		if (sbErrorLines.length() != 0 ) {
			if (bMailEmpty) {
				sbErrorMessage.append("\n");
				sbErrorMessage.append("System can not sent a mail because the Organization ID corresponding to SAP code ");
				sbErrorMessage.append(sDeptFromFileName);
				sbErrorMessage.append(" have not a Support mail.");
				sbErrorMessage.append("\n");
			}
			manageErrorFiles(fCurrentFile);
		}
		// Move Current file
		Logger.logDebug(this.getClass().getSimpleName(),"Move File to "+sDirectory + File.separator + "ARCHIVE" + File.separator + fCurrentFile.getName() );
		File fArchiveFile = new File(sDirectory + File.separator + "ARCHIVE" + File.separator + fCurrentFile.getName());
		if(fArchiveFile.exists() ){
			fArchiveFile.delete();
		}
		fCurrentFile.renameTo(fArchiveFile);

		Logger.logInfo( this.getClass().getSimpleName(), "Method manageProducts END" );

	}


	private boolean doesERPExistsForProduct(String sERPcode, String sProductId) {
		Logger.logInfo(this.getClass().getSimpleName(),"Method doesERPExistsForProduct START..." );
		SafeSQL safeSQL = new SafeSQL();
		StringBuilder sbQuery = new StringBuilder();
		sbQuery.append("select u_erpcodeid ");
		sbQuery.append("from u_erpcode ");
		sbQuery.append("where u_sdcid = 'Product' ");
		sbQuery.append("and u_keyid1 = ").append(safeSQL.addVar(sProductId)).append(" and u_erpnumber = ").append(safeSQL.addVar(sERPcode)).append(" ");
		sbQuery.append("and u_departmentid = ").append(safeSQL.addVar(sBambooDept)).append(" ");
		sbQuery.append("ORDER BY u_erpcodeid ");
		DataSet dsEPRCodeProd = getQueryProcessor().getPreparedSqlDataSet(sbQuery.toString(), safeSQL.getValues());
		Logger.logDebug(this.getClass().getSimpleName(), "dsEPRCodeProd :"+dsEPRCodeProd.getRowCount());
		Logger.logDebug(this.getClass().getSimpleName(), dsEPRCodeProd);
		Logger.logInfo(this.getClass().getSimpleName(),"Method doesERPExistsForProduct END" );
		return dsEPRCodeProd.getRowCount() > 0;
	}

	private boolean doesProductExists(String sProductId) {
		Logger.logInfo( this.getClass().getSimpleName(), "Method doesProductExists START..." );
		SafeSQL safeSQL = new SafeSQL();
		StringBuilder sbQuery = new StringBuilder();
		sbQuery.append("SELECT s_productid from s_product where s_productid = ").append(safeSQL.addVar(sProductId)).append(" ");
		sbQuery.append("ORDER BY s_productid ");
		DataSet dsProduct = getQueryProcessor().getPreparedSqlDataSet(sbQuery.toString(), safeSQL.getValues());
		Logger.logDebug(this.getClass().getSimpleName(), "dsProduct :"+dsProduct.getRowCount());
		Logger.logDebug(this.getClass().getSimpleName(), dsProduct);

		Logger.logInfo(this.getClass().getSimpleName(), "Method doesProductExists START...");
		return dsProduct.getRowCount() > 0;

	}

	/**
	 * Managed by ZF
	 * 
	 * @param brCurrentBufferReader
	 * @return
	 * @throws Exception
	 */
	private DataSet getFileInfo(BufferedReader brCurrentBufferReader) throws Exception {
		Logger.logInfo( this.getClass().getSimpleName(), "Method getFileInfo START..." );

		int iCurrentLineNumber = 0;

		manageErrorDepartment();
		DataSet dsFileInfo = new DataSet();
		dsFileInfo.addColumn("s_productid", DataSet.STRING);
		dsFileInfo.addColumn("productdesc", DataSet.STRING);
		dsFileInfo.addColumn("u_erpnumber", DataSet.STRING);
		dsFileInfo.addColumn("u_producttype", DataSet.STRING);
		dsFileInfo.addColumn("u_cbubatchcodinglogicflag", DataSet.STRING);
		dsFileInfo.addColumn("productstage", DataSet.STRING);
		dsFileInfo.addColumn("status_line", DataSet.STRING);
		dsFileInfo.addColumn("line", DataSet.STRING);

		while ((sCurrentLine = brCurrentBufferReader.readLine()) != null) {
			iCurrentLineNumber = dsFileInfo.addRow();
			Logger.logDebug(this.getClass().getSimpleName(), "Line Treatment : "+sCurrentLine);

			String[] alCurrentLine = StringUtil.split(sCurrentLine, ";");
			dsFileInfo.setString(iCurrentLineNumber, "s_productid", alCurrentLine[0]);
			dsFileInfo.setString(iCurrentLineNumber, "productdesc", alCurrentLine[1]);
			dsFileInfo.setString(iCurrentLineNumber, "u_erpnumber", alCurrentLine[2]);
			dsFileInfo.setString(iCurrentLineNumber, "u_producttype", alCurrentLine[3]);
			dsFileInfo.setString(iCurrentLineNumber, "u_cbubatchcodinglogicflag", alCurrentLine[4]);
			dsFileInfo.setString(iCurrentLineNumber, "productstage", "Active");

			if(bDepartmentAmbiguousError){
				Logger.logError(this.getClass().getSimpleName(), "Error at line " + iCurrentLineNumber +". Ambiguous Department !");
				dsFileInfo.setString(iCurrentLineNumber, "status_line", "DepartmentAmbiguousError");
				dsFileInfo.setString(iCurrentLineNumber, "line", sCurrentLine);
				continue;
			}
			if(bDepartmentNotFoundError){
				Logger.logError(this.getClass().getSimpleName(), "Error at line " + iCurrentLineNumber +". Department not Found!");
				dsFileInfo.setString(iCurrentLineNumber, "status_line", "bDepartmentNotFoundError");
				dsFileInfo.setString(iCurrentLineNumber, "line", sCurrentLine);
				continue;
			}
			if (alCurrentLine.length != 5) {
				Logger.logError(this.getClass().getSimpleName(), "Error at line " + iCurrentLineNumber +". Wrong Number of file !");
				dsFileInfo.setString(iCurrentLineNumber, "status_line", "NumberOfFieldsError");
				dsFileInfo.setString(iCurrentLineNumber, "line", sCurrentLine);
				continue;
			}

			if (!alProductTypes.contains(alCurrentLine[3])) {
				Logger.logError(this.getClass().getSimpleName(), "Error at line " + iCurrentLineNumber +". Wrong product type !");
				dsFileInfo.setString(iCurrentLineNumber, "status_line", "ProductTypeError");
				dsFileInfo.setString(iCurrentLineNumber, "line", sCurrentLine);
				continue;
			}
			if(!alCurrentLine[4].equals("")) {
				if (!alCBUvalues.contains(alCurrentLine[4])) {
					Logger.logError(this.getClass().getSimpleName(), "Error at line " + iCurrentLineNumber + ". Wrong CBUBatchCodingLogic !");
					dsFileInfo.setString(iCurrentLineNumber, "status_line", "CBUBatchCodingLogicError");
					dsFileInfo.setString(iCurrentLineNumber, "line", sCurrentLine);
					continue;
				}
			}

			dsFileInfo.setString(iCurrentLineNumber, "status_line", "");

			
		}
		Logger.logInfo( this.getClass().getSimpleName(), "Method getFileInfo END" );
		return dsFileInfo;

	}

	private String getRefTypeValues(String sRefId) {
		Logger.logInfo( this.getClass().getSimpleName(), "Method getRefTypeValues START..." );
		Logger.logDebug(this.getClass().getSimpleName(), "sRefId :"+sRefId);
		SafeSQL safeSQL = new SafeSQL();
		StringBuilder sbQuery = new StringBuilder();
		sbQuery.append("SELECT refvalueid from refvalue where reftypeid = ").append(safeSQL.addVar(sRefId)).append(" ORDER BY refvalueid ");
		DataSet dsRefType = getQueryProcessor().getPreparedSqlDataSet(sbQuery.toString(),safeSQL.getValues());
		Logger.logDebug(this.getClass().getSimpleName(), "dsReftype :"+dsRefType.getRowCount());
		Logger.logDebug(this.getClass().getSimpleName(), dsRefType);

		Logger.logInfo( this.getClass().getSimpleName(), "Method getRefTypeValues END" );
		return dsRefType.getColumnValues("refvalueid", ";");
	}


	private void manageErrorDepartment() throws Exception {
		Logger.logInfo(this.getClass().getSimpleName(),"Method manageErrorDepartment START..." );
		bDepartmentNotFoundError = false;
		bDepartmentAmbiguousError = false;
		bMailEmpty = false;
		DataSet dsDepartment = getDepartment();

		if (dsDepartment.getRowCount() == 0) {
			bDepartmentNotFoundError = true;
			bMailEmpty = true;
		} else if (dsDepartment.getRowCount() > 1){
			bDepartmentAmbiguousError = true;
			bMailEmpty = true;
		}else{
			sBambooDept = dsDepartment.getValue(0,"departmentid");
			DataSet dsMailInfo = getEmailInfo();
			if (dsMailInfo.getRowCount()==0){
				bMailEmpty = true;
			}
		}

		Logger.logInfo(this.getClass().getSimpleName(),"Method manageErrorDepartment END" );
	}



	private void manageErrorLines(int iDSLine, String sErrorType) {
		Logger.logInfo( this.getClass().getSimpleName(), "Method manageErrorLines START..." );

		if (bDepartmentAmbiguousError) {
			sbErrorMessage.append("Product could not be integrated because the Organization ID corresponding to SAP code ");
			sbErrorMessage.append(sDeptFromFileName);
			sbErrorMessage.append(" was ambiguous in BAMBOO.");
			sbErrorMessage.append("\n");
		}else if (bDepartmentNotFoundError) {
			sbErrorMessage.append("Product could not be integrated because the Organization ID corresponding to SAP code ");
			sbErrorMessage.append(sDeptFromFileName);
			sbErrorMessage.append(" was not found in BAMBOO.");
			sbErrorMessage.append("\n");
		}else if (sErrorType.equalsIgnoreCase("NumberOfFieldsError")) {
			sbErrorMessage.append("Line ");
			sbErrorMessage.append(iDSLine);
			sbErrorMessage.append(" - Could not be integrated because the number of fields is not correct!");
			sbErrorMessage.append("\n");
		} else if (sErrorType.equalsIgnoreCase("ProductTypeError")){
			sbErrorMessage.append("Product ");
			sbErrorMessage.append(dsCurrentFileInfo.getString(iDSLine, "s_productid"));
			sbErrorMessage.append(" could not be integrated because the Product Type corresponding to SAP code ");
			sbErrorMessage.append(dsCurrentFileInfo.getString(iDSLine, "u_producttype"));
			sbErrorMessage.append(" was not found in BAMBOO");
			sbErrorMessage.append("\n");
		}else if (sErrorType.equalsIgnoreCase("CBUBatchCodingLogicError")) {
			sbErrorMessage.append("Product ");
			sbErrorMessage.append(dsCurrentFileInfo.getString(iDSLine, "s_productid"));
			sbErrorMessage.append(" could not be integrated because the CBU Batch Coding logic corresponding to SAP code ");
			sbErrorMessage.append(dsCurrentFileInfo.getString(iDSLine, "u_cbubatchcodinglogicflag"));
			sbErrorMessage.append(" was not found in BAMBOO");
			sbErrorMessage.append("\n");
		}else {
			sbErrorMessage.append("Error at Line ");
			sbErrorMessage.append(iDSLine);
			sbErrorMessage.append(": ");
			sbErrorMessage.append(sErrorType);
			sbErrorMessage.append("\n");
		}

		sbErrorLines.append(dsCurrentFileInfo.getString(iDSLine, "line", ""));
		sbErrorLines.append("\n");

	}

	
	/***
	 * 
	 * Managed by ZF
	 * 
	 * @return
	 * @throws Exception
	 */
	private HashMap<String, String> getVariables() throws Exception {
		Logger.logInfo( this.getClass().getSimpleName(), "Method getVariables START..." );

		HashMap<String, String> hmVariables = new HashMap<String, String>();

		// Search Facility Point Code Bamboo in database
		StringBuilder sbSQL = new StringBuilder();
		sbSQL.append("SELECT u_variablesid as variableid, value AS variablevalue ");
		sbSQL.append("FROM u_variables ");
		sbSQL.append("WHERE u_variablesid IN ('SAPInterfaceProductIn', 'SAPInterfaceMail') ");
		sbSQL.append("ORDER BY variableid ");
		DataSet dsDirectoryId = this.getQueryProcessor().getSqlDataSet(sbSQL.toString());

		if (dsDirectoryId.getRowCount() != 2)
			throw new Exception("Variables SAPInterfaceIn and/or SAPInterfaceMail not found");

		for (int i = 0; i < dsDirectoryId.getRowCount(); i++)
			hmVariables.put(dsDirectoryId.getString(i, "variableid", ""), dsDirectoryId.getString(i, "variablevalue", ""));

		String sDirectory = hmVariables.get("SAPInterfaceProductIn");
		File fDirectory = new File(sDirectory);

		if (!fDirectory.isDirectory())
			throw new Exception( fDirectory + getTranslationProcessor().translate(" is not a directory!",connectionInfo.getLanguage()));

		StringBuffer sbDirectoryIn = new StringBuffer(sDirectory).append(File.separator).append("IN");
		File fDirectoryIn = new File(sbDirectoryIn.toString());
		if (!fDirectoryIn.isDirectory())
			throw new Exception(sbDirectoryIn + getTranslationProcessor().translate(" is not a directory!",connectionInfo.getLanguage()));

		StringBuffer sbDirectoryArchive = new StringBuffer(sDirectory).append(File.separator).append("ARCHIVE");
		File fDirectoryArchive = new File(sbDirectoryArchive.toString());
		if (!fDirectoryArchive.isDirectory())
			throw new Exception(sbDirectoryArchive +getTranslationProcessor().translate(" is not a directory!",connectionInfo.getLanguage()));

		StringBuffer sbDirectoryLog = new StringBuffer(sDirectory).append(File.separator).append("LOG");
		File fDirectoryLog = new File(sbDirectoryLog.toString());
		if (!fDirectoryLog.isDirectory())
			throw new Exception(sbDirectoryLog + getTranslationProcessor().translate(" is not a directory!",connectionInfo.getLanguage()));

		StringBuffer sbDirectoryError = new StringBuffer(sDirectory).append(File.separator).append("ERROR");
		File fDirectoryError = new File(sbDirectoryLog.toString());
		if (!fDirectoryError.isDirectory())
			throw new Exception(sbDirectoryError + getTranslationProcessor().translate(" is not a directory!",connectionInfo.getLanguage()));

		Logger.logInfo( this.getClass().getSimpleName(), "Method getVariables END" );
		return hmVariables;

	}



	private void manageErrorFiles(File fCurrentFile) throws Exception {
		Logger.logInfo( this.getClass().getSimpleName(), "Method manageErrorFiles START ..." );

		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmssSSS");
		Date gcSystemDate = new Date();
		String sDateFormated = sdf.format(gcSystemDate);

		String sPattern = "(.*)(_BAMBOO_MAT_)(.*)(\\.CSV)";
		Pattern pPattern = Pattern.compile(sPattern, Pattern.CASE_INSENSITIVE);
		Matcher mMatcher = pPattern.matcher(fCurrentFile.getName());

		StringBuffer sbErrorFileName = new StringBuffer();
		sbErrorFileName.append(new File(fCurrentFile.getParent()).getParent());
		sbErrorFileName.append(File.separator).append("ERROR").append(File.separator);
		sbErrorFileName.append(sDateFormated);
		sbErrorFileName.append("_BAMBOO_MAT_ERROR_");
		if (mMatcher.matches())
			sbErrorFileName.append(mMatcher.group(3));
		sbErrorFileName.append(".CSV");

		StringBuffer sbLogFileName = new StringBuffer();
		sbLogFileName.append(new File(fCurrentFile.getParent()).getParent());
		sbLogFileName.append(File.separator).append("LOG").append(File.separator);
		sbLogFileName.append(sDateFormated);
		sbLogFileName.append("_BAMBOO_MAT_ERROR_");
		if (mMatcher.matches())
			sbLogFileName.append(mMatcher.group(3));
		sbLogFileName.append(".LOG");

		try {
			fwErrorFileWriter = new FileWriter(new File(sbErrorFileName.toString()), true);
			bwErrorBufferWriter = new BufferedWriter(fwErrorFileWriter);
			bwErrorBufferWriter.write(sbErrorLines.toString());

			fwLogFileWriter = new FileWriter(new File(sbLogFileName.toString()));
			bwLogBufferWriter = new BufferedWriter(fwLogFileWriter);
			bwLogBufferWriter.write(sbErrorMessage.toString());


			bwErrorBufferWriter.close();
			fwErrorFileWriter.close();
			bwLogBufferWriter.close();
			fwLogFileWriter.close();
		} catch (Exception e) {
			Logger.logError("",e.getMessage());
		}

		// Send Mail

		StringBuffer sbMessage = new StringBuffer();
		sbMessage.append("BAMBOO Key Users,\n");
		sbMessage.append("Please find enclosed the log and the Excel file containing the errors encountered during Product integration from SAP.\n");
		sbMessage.append("Best Regards,\n");
		sbMessage.append("BAMBOO Team");

		StringBuffer sbEmailAttachment = new StringBuffer();
		sbEmailAttachment.append(sbLogFileName).append(";").append(sbErrorFileName);
		if(!bMailEmpty){
			DataSet dsEmailInfo = getEmailInfo();
			StringBuffer sbObject = new StringBuffer();
			sbObject.append("BAMBOO: Anomalies in Product integration from SAP / ").append(dsEmailInfo.getString(0, "departmentdesc"));
			Logger.logDebug(this.getClass().getSimpleName(), "It is finished");
			PropertyList pl = new PropertyList();
			pl.setProperty(SendMail.PROPERTY_ADDRESS, dsEmailInfo.getColumnValues("mail", BaseAction.DEFAULT_SEPARATOR));
			pl.setProperty(SendMail.PROPERTY_FROM, sEmailLogFrom);
			pl.setProperty(SendMail.PROPERTY_MESSAGE, sbMessage.toString());
			pl.setProperty(SendMail.PROPERTY_SUBJECT, sbObject.toString());
			pl.setProperty(SendMail.PROPERTY_FILENAME, sbEmailAttachment.toString());
			getActionProcessor().processAction(SendMail.ID, SendMail.VERSIONID, pl);
		}

	}

	/**
	 * Return the list of email addresses for Department to error email
	 *
	 * @return
	 */
	private DataSet getDepartment() {
		Logger.logInfo(this.getClass().getSimpleName(),"Method getDepartment START..." );
		SafeSQL safeSQL = new SafeSQL();
		StringBuilder sbSQL = new StringBuilder();
		sbSQL.append("SELECT department.departmentid ");
		sbSQL.append("FROM department ");
		sbSQL.append("WHERE department.departmentid LIKE ").append(safeSQL.addVar("%-"+sDeptFromFileName)).append(" ");
		sbSQL.append("AND department.u_level ='Site' AND department.u_type = 'Internal' AND department.activeflag= 'Y' ");
		sbSQL.append("ORDER BY department.departmentid desc ");
		DataSet dsDepartment = this.getQueryProcessor().getPreparedSqlDataSet(sbSQL.toString(), safeSQL.getValues());
		Logger.logDebug(this.getClass().getSimpleName(), "dsDepartment :"+dsDepartment.getRowCount());
		Logger.logDebug(this.getClass().getSimpleName(), dsDepartment);

		Logger.logInfo( this.getClass().getSimpleName(), "Method getDepartment END" );
		return dsDepartment;
	}
	/**
	 * Return the list of email addresses for Department to error email
	 *
	 * @return
	 */
	private DataSet getEmailInfo() throws Exception {
		Logger.logInfo( this.getClass().getSimpleName(), "Method getEmailInfo START..." );
		SafeSQL safeSQL = new SafeSQL();
		StringBuilder sbSQL = new StringBuilder();
		sbSQL.append("SELECT address.email as mail, departmentid as departmentid, departmentdesc as departmentdesc ");
		sbSQL.append("FROM department ");
		sbSQL.append("INNER JOIN sdiaddress ON sdiaddress.keyid1 = department.departmentid AND sdiaddress.sdcid = 'Department' ");
		sbSQL.append("INNER join address ON sdiaddress.addressid = address.addressid AND sdiaddress.addresstype = address.addresstype AND address.addresstype = 'Support' ");
		sbSQL.append("WHERE department.departmentid =").append(safeSQL.addVar(sBambooDept)).append(" ");
		sbSQL.append("AND address.email IS NOT NULL ");
		sbSQL.append("ORDER BY mail ");
		DataSet dsEmailInfo = this.getQueryProcessor().getPreparedSqlDataSet(sbSQL.toString(), safeSQL.getValues());
		Logger.logDebug(this.getClass().getSimpleName(), "dsEmailInfo :"+dsEmailInfo.getRowCount());
		Logger.logDebug(this.getClass().getSimpleName(), dsEmailInfo);

		Logger.logInfo( this.getClass().getSimpleName(), "Method getEmailInfo END" );
		return dsEmailInfo;
	}

}
