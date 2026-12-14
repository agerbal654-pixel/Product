package sapphire.custom.danoneworld.interfacesam;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import sapphire.SapphireException;
import sapphire.action.AddSDI;
import sapphire.action.BaseAction;
import sapphire.custom.danoneworld.util.ActionUtil;
import sapphire.custom.danoneworld.util.CustomLog;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.M18NUtil;
import sapphire.xml.PropertyList;

import com.labvantage.opal.util.OpalUtil;

/**
 * <p>Title:  Import Strain Samples</p>
 *
 * @version <BR>Company: SPLIMS LabVantage
 * 			<BR>$Author: amaire $
 *          <BR>$version: 1.0 $
 *          <BR>$Date: 2022/03/03 20:29:25 $
 */
public class ImportStrainSamples extends BaseAction{
	
	private String sClassName = this.getClass().getSimpleName();
	
	private String sStarBackupFolder = "";
	private String sLogsFolder = "";
	private int sSampleLimit = -1;
	
	private String __UploadedFiles = "";
	
	private String sStrainID_ColumnName = "Strain ID".toLowerCase();
	private String sBarcode_ColumnName = "Barcode".toLowerCase();
	private String sBatchNumber_ColumnName = "Batch Number".toLowerCase();
	
	private SimpleDateFormat sdf = new SimpleDateFormat("yymmddHHmmss");
	
	@SuppressWarnings("unchecked")
	public void processAction(PropertyList props) throws SapphireException{
		
		try{
			
			Logger.logInfo(sClassName, "Action ImportStrainSamples Start...");
			
			__UploadedFiles = props.get("uploadedfiles") == null ? "" : (String) props.get("uploadedfiles");
			String alertflag = props.get("alertflag") == null || ((String) props.get("alertflag")).equals("") ? "N" : (String) props.get("alertflag");
			
			init();
			
			String sSTARImportID = "";
			int iAllSampleCount = 0;
			String sSampleIds = "";
			
			for(int i = 0 ; i < __UploadedFiles.split(";").length ; i++){
				
				File fSTARFile = new File(__UploadedFiles.split(";")[i]);
				
				if(!fSTARFile.getName().toLowerCase().endsWith(".csv"))
					throw new SapphireException("File: "+fSTARFile.getName()+" - Only CSV files are supported.");
				
				int iIterationSampleCount = 0;
				
				String sLogFileAbsolutePath = sLogsFolder + File.separator + sdf.format(new Date()) + "_" + connectionInfo.getSysuserId() + "_STARImportID_" + fSTARFile.getName()+".log";
				
				CustomLog.LogFilepath = sLogFileAbsolutePath;
				CustomLog.TagLog = "[ImportStrainSamples]";
				CustomLog.SeparateErrorFileLogFlag = false;
				
				CustomLog.LogInfo("Start importing STAR file: "+fSTARFile.getName(), true);
				
				DataSet dsData = getDataSetFromCSVFile(fSTARFile);
				
				// Check sample limit
				
				if(sSampleLimit != -1 && dsData.getRowCount() > sSampleLimit)
					throw new SapphireException("File: "+fSTARFile.getName()+" - The number of lines exceed the limit of "+sSampleLimit+" authorized to import.");
				
				if(!dsData.isValidColumn(sStrainID_ColumnName) || 
						!dsData.isValidColumn(sBarcode_ColumnName) ||
						!dsData.isValidColumn(sBatchNumber_ColumnName)){
					
					throw new SapphireException("File: "+fSTARFile.getName()+" - Column 'Strain ID' and/or 'Barcode' and/or 'Batch Number' not found in the file.");
					
				}
				
				// Check mandatory information
				
				HashMap<String, String> hm = new HashMap<String, String>();
				hm.put(sStrainID_ColumnName, "");
				
				DataSet ds1 = dsData.getFilteredDataSet(hm);
				
				hm = new HashMap<String, String>();
				hm.put(sBarcode_ColumnName, "");
				
				DataSet ds2 = dsData.getFilteredDataSet(hm);
				
				hm = new HashMap<String, String>();
				hm.put(sBatchNumber_ColumnName, "");
				
				DataSet ds3 = dsData.getFilteredDataSet(hm);
				
				if(ds1.getRowCount() > 0 || ds2.getRowCount() > 0 || ds3.getRowCount() > 0){
					
					String sLinesInError = ds1.getRowCount() > 0 ? ";"+ds1.getColumnValues("row", ";") : "";
					sLinesInError += ds2.getRowCount() == 0 ? "" : sLinesInError + ";" + ds2.getColumnValues("row", ";");
					sLinesInError += ds3.getRowCount() == 0 ? "" : sLinesInError + ";" + ds3.getColumnValues("row", ";");
					
					sLinesInError = sLinesInError.substring(1);
					
					throw new SapphireException("File: "+fSTARFile.getName()+" - One of the information in the CSV file (Strain ID, Barcode and Batch Number) is empty. Lines in error: "+OpalUtil.getUniqueValues(sLinesInError, ";"));
				}
				
				// Check Strains
				
				String sStrainList = OpalUtil.getUniqueValues(dsData.getColumnValues(sStrainID_ColumnName, ";"), ";");
				
				StringBuilder sql = new StringBuilder();
				sql.append("select u_strainid from u_strain where u_strainid in ('").append(sStrainList.replaceAll(";", "','")).append("')");
				DataSet dsLIMSStrain = getQueryProcessor().getSqlDataSet( sql.toString() );
				
				if(dsLIMSStrain.getRowCount() != sStrainList.split(";").length){
					
					String sStrainsNotMatching = "";
					String sLinesInError = "";
					
					for(int j = 0 ; j < sStrainList.split(";").length ; j++){
						
						hm = new HashMap<String, String>();
						hm.put("u_strainid", sStrainList.split(";")[j]);
						
						int findrow = dsLIMSStrain.findRow(hm);
						
						if(findrow == -1)
							sStrainsNotMatching = sStrainsNotMatching.equals("") ? sStrainList.split(";")[j] : sStrainsNotMatching+";"+sStrainList.split(";")[j];
					}
										
					for(int j = 0 ; j < sStrainsNotMatching.split(";").length ; j++){
												
						hm = new HashMap<String, String>();
						hm.put(sStrainID_ColumnName, sStrainsNotMatching.split(";")[j]);
						
						DataSet ds = dsData.getFilteredDataSet(hm);
						
						if(ds.getRowCount() > 0)
							sLinesInError = sLinesInError.equals("") ? ds.getColumnValues("row", ";") : sLinesInError+";"+ds.getColumnValues("row", ";");
							
					}
					
					throw new SapphireException("File: "+fSTARFile.getName()+" - Strain ID in the CSV file not found in SHIVA. Lines in error: "+sLinesInError.replaceAll(";", ", ")+". Strains ID(s): "+sStrainsNotMatching.replaceAll(";", ", "));
				}
				
				// Check Batch number format
				
				String sBatchNumber = OpalUtil.getUniqueValues(dsData.getColumnValues(sBatchNumber_ColumnName, ";"), ";");
				
				String sInvalidBatchNumbers = "";
				String sLinesInError = "";
				
				for(int j = 0 ; j < sBatchNumber.split(";").length ; j++){
					
					if(!isValidBatchNumber(sBatchNumber.split(";")[j])){
						
						sInvalidBatchNumbers = sInvalidBatchNumbers.equals("") ? sBatchNumber.split(";")[j] : sInvalidBatchNumbers+";"+sBatchNumber.split(";")[j];
						
						hm = new HashMap<String, String>();
						hm.put(sBatchNumber_ColumnName, sBatchNumber.split(";")[j]);
						
						DataSet ds = dsData.getFilteredDataSet(hm);
						
						if(ds.getRowCount() > 0)
							sLinesInError = sLinesInError.equals("") ? ds.getColumnValues("row", ";") : sLinesInError+";"+ds.getColumnValues("row", ";");
							
					}
				}
				
				if(!sInvalidBatchNumbers.equals(""))
					throw new SapphireException("File: "+fSTARFile.getName()+" - Invalid format of Batch Number. Lines in error: "+sLinesInError.replaceAll(";", ", ")+". Batch number(s): "+sInvalidBatchNumbers.replaceAll(";", ", "));
				
				// Check duplicate barcodes
				
				String sBarCodeList = OpalUtil.getUniqueValues(dsData.getColumnValues(sBarcode_ColumnName, ";"), ";");
				
				sql = new StringBuilder();
				sql.append("select distinct u_barcode from s_sample where u_barcode in ('").append(sBarCodeList.replaceAll(";", "','")).append("')");
				DataSet dsLIMSBarCode = getQueryProcessor().getSqlDataSet( sql.toString() );
				
				String sDuplicatedBarcodes = "";
				sLinesInError = "";
				
				// duplicate barcodes in DB
				
				if(dsLIMSBarCode.getRowCount() > 0){
					
					for(int j = 0 ; j < dsLIMSBarCode.getRowCount() ; j++){
						
						String sLIMSBarcode = dsLIMSBarCode.getValue(j, "u_barcode", "");
						
						hm = new HashMap<String, String>();
						hm.put(sBarcode_ColumnName, sLIMSBarcode);
						
						DataSet ds = dsData.getFilteredDataSet(hm);
						
						if(ds.getRowCount() > 0 && !sDuplicatedBarcodes.contains(sLIMSBarcode)){
							sDuplicatedBarcodes = sDuplicatedBarcodes.equals("") ? sLIMSBarcode : sDuplicatedBarcodes + ";" + sLIMSBarcode;
							sLinesInError = sLinesInError.equals("") ? ds.getColumnValues("row", ";") : sLinesInError + ";" + ds.getColumnValues("row", ";");
						}
					}
				}
				
				if(!sDuplicatedBarcodes.equals(""))
					throw new SapphireException("File: "+fSTARFile.getName()+" - Duplicate barcodes between the CSV file and the database. Lines in error: "+sLinesInError.replaceAll(";", ", ")+". Barcode(s): "+sDuplicatedBarcodes.replaceAll(";", ", "));
				
				// duplicate barcodes in file
				
				for(int j = 0 ; j < dsData.getRowCount() ; j++){
					
					String sFileBarcode = dsData.getValue(j, sBarcode_ColumnName, "");
					
					hm = new HashMap<String, String>();
					hm.put(sBarcode_ColumnName, sFileBarcode);
					
					DataSet ds = dsData.getFilteredDataSet(hm);
					
					if(ds.getRowCount() > 1 && !sDuplicatedBarcodes.contains(sFileBarcode)){
						sDuplicatedBarcodes = sDuplicatedBarcodes.equals("") ? sFileBarcode : sDuplicatedBarcodes + ";" + sFileBarcode;
						sLinesInError = sLinesInError.equals("") ? ds.getColumnValues("row", ";") : sLinesInError + ";" + ds.getColumnValues("row", ";");
					}
				}
				
				if(!sDuplicatedBarcodes.equals(""))
					throw new SapphireException("File: "+fSTARFile.getName()+" - Duplicate barcodes in the CSV file. Lines in error: "+sLinesInError.replaceAll(";", ", ")+". Barcode(s): "+sDuplicatedBarcodes.replaceAll(";", ", "));
				
				// STAR Import Creation
				
				CustomLog.LogInfo("Creating STAR Import ID...", true);
				
				PropertyList pl = new PropertyList();
				pl.setProperty( "sdcid", "STARImport" );
				getActionProcessor().processAction( "AddSDI", "1", pl );
				
				sSTARImportID = pl.getProperty("newkeyid1");
				
				CustomLog.LogInfo("Created STAR Import ID: "+sSTARImportID, true);
				
				if(sSTARImportID.equals(""))
					throw new SapphireException("File: "+fSTARFile.getName()+" - Enable to create the STAR Import ID.");
				
				String sDestLogFile = sLogsFolder + File.separator + sdf.format(new Date()) + "_" + connectionInfo.getSysuserId() + "_"+sSTARImportID+"_" + fSTARFile.getName()+".log";
				
				new File(CustomLog.LogFilepath).renameTo(new File(sDestLogFile));
				
				CustomLog.LogFilepath = sDestLogFile;
				
				CustomLog.LogInfo("Creating STAR samples...", true);

				DataSet dsAddSample = new DataSet();
				dsAddSample.addColumn( "u_strainid", DataSet.STRING );
				dsAddSample.addColumn( "u_barcode", DataSet.STRING );
				dsAddSample.addColumn( "u_batch_number", DataSet.STRING );
				dsAddSample.addColumn( "u_shivasamplesource", DataSet.STRING );
				dsAddSample.addColumn( "u_status", DataSet.STRING );
				dsAddSample.addColumn( "u_starflag", DataSet.STRING );
				dsAddSample.addColumn( "u_starimportid", DataSet.STRING );
				dsAddSample.addColumn( "u_samplerequestorderflag", DataSet.STRING );
				dsAddSample.addColumn( "u_type", DataSet.STRING );

				for(int j = 0 ; j < dsData.getRowCount() ; j++){
					int newRow = dsAddSample.addRow();
					dsAddSample.setValue( newRow, "u_strainid", dsData.getValue( j, sStrainID_ColumnName, "" ));
					dsAddSample.setValue( newRow, "u_barcode", dsData.getValue( j, sBarcode_ColumnName, "" ));
					dsAddSample.setValue( newRow, "u_batch_number", getFormatedDate(dsData.getValue(j, sBatchNumber_ColumnName, "")));
					dsAddSample.setValue( newRow, "u_shivasamplesource", "S" );
					dsAddSample.setValue( newRow, "u_status", "Available" );
					dsAddSample.setValue( newRow, "u_starflag", "Y");
					dsAddSample.setValue( newRow, "u_starimportid", sSTARImportID );
					dsAddSample.setValue( newRow, "u_samplerequestorderflag", "N" );
					dsAddSample.setValue( newRow, "u_type", "Shiva" );
				}

				if(dsAddSample.getRowCount() > 0) {
					pl = new PropertyList();
					pl.setProperty( "sdcid", "Sample" );
					pl.setProperty( "propsmatch", "Y" );
					//pl.setProperty( "copies", dsAddSample.getRowCount()+"" );

					PropertyList returnPL = ActionUtil.processActionByBatch( AddSDI.ID, AddSDI.VERSIONID, dsAddSample,
							null, pl, connectionInfo.getConnectionId(), 500, null, false, false, true);

					String sSampleID = returnPL.getProperty( "newkeyid1", "" );
					String[] stSampleId = sSampleID.split( BaseAction.DEFAULT_SEPARATOR );

					for(int j = 0; j < dsData.getRowCount() && j < stSampleId.length; j++){
						CustomLog.LogInfo("Line "+dsData.getValue(j, "row", "")+". Created sample: "+stSampleId[j], true);
					}

					iIterationSampleCount += dsData.getRowCount();
					iAllSampleCount += dsData.getRowCount();

					sSampleIds = sSampleIds.equals("") ? sSampleID : sSampleIds + ";" + sSampleID;
				}
				
				// Archive file
				String sDesFile = sStarBackupFolder + File.separator + sdf.format(new Date()) + "_" + connectionInfo.getSysuserId() + "_" + sSTARImportID + "_" + fSTARFile.getName();
				
				CustomLog.LogInfo("Archiving STAR file into: "+sDesFile, true);
				
				boolean result = fSTARFile.renameTo(new File(sDesFile));
				
				if(!result)
					throw new SapphireException("File: "+fSTARFile.getName()+" - Enable to move STAR file into the STAR BACKUP Folder: "+sStarBackupFolder);
				
				// Alert User
				if(alertflag.equalsIgnoreCase("Y") || alertflag.equalsIgnoreCase("Yes")){
					
					CustomLog.LogInfo("Interface SAM Notification to "+connectionInfo.getSysuserId(), true);
					
					pl = new PropertyList();
					pl.setProperty( "source", "InterfaceSAM");
					pl.setProperty( "user", connectionInfo.getSysuserId());
					pl.setProperty( "description", "Interface SAM Notification");
					pl.setProperty( "body", "Interface SAM: Strain Samples Import is completed. File name: "+fSTARFile.getName()+". STAR Import ID: "+sSTARImportID+". "+iIterationSampleCount+" samples would be created.");
					getActionProcessor().processAction( "SendBulletin", "1", pl );
					
				}
				
				if(!sSTARImportID.equals("")){
					
					pl = new PropertyList();
					pl.setProperty( "sdcid", "STARImport");
					pl.setProperty( "keyid1", sSTARImportID);
					pl.setProperty( "filename", sDesFile);
					pl.setProperty( "type", "R");
					pl.setProperty( "description", sSTARImportID+": Strain Samples Import ("+iIterationSampleCount+" samples)");
					getActionProcessor().processAction( "AddSDIAttachment", "1", pl );
				}
			}			
						
			CustomLog.LogInfo("Sample Count: "+iAllSampleCount, true);
			CustomLog.LogInfo("Sample Ids: "+sSampleIds, true);
			
			props.put("successfulemessage", "Operation Successful<script>top.postImportStrainSamples('"+iAllSampleCount+"', '"+sSampleIds+"');</script>");
			
			Logger.logInfo(sClassName,"END action ImportStrainSamples.");
			
		}catch(Exception e) {
			String message = (new StringBuilder("Exception - ").append(e.getMessage())).toString();
			CustomLog.LogError(message, false);
			throw new SapphireException(message);
		}finally{
			CustomLog.LogInfo("End of Strain Samples Import.", true);
		}
	}
	
	private DataSet getDataSetFromCSVFile(File fDataFile) throws SapphireException {

		Logger.logInfo(sClassName,"START METHOD ImportStrainSamples.getDataSetFromCSVFile... ");

		CustomLog.LogInfo("Start parsing STAR file: "+fDataFile.getName(), true);
		
		DataSet dsFileData = new DataSet();
		dsFileData.addColumn("row", DataSet.NUMBER);

		BufferedReader br = null;

		try{

			InputStream ips = new FileInputStream(fDataFile.getAbsolutePath());
			InputStreamReader ipsr = new InputStreamReader(ips, "UTF-8");
			br = new BufferedReader(ipsr);

			String line ="";

			String HeaderLine = br.readLine();

			HeaderLine = HeaderLine.replaceAll("\"", "");

			for(int i = 0 ; i < HeaderLine.split(",").length ; i++){

				String columnid = HeaderLine.split(",")[i].trim();

				if(columnid.equals(""))
					columnid = "column_"+i;

				dsFileData.addColumn(columnid, DataSet.STRING);
			}
			
			int iLineNo = 1;
			
			while((line = br.readLine()) != null){
				
				iLineNo++;
				
				if(line.trim().equals(""))
					continue;
				
				line = " "+line.replaceAll("\"", "")+" ";
				
				if(line.split(",").length < HeaderLine.split(",").length)
					continue;
				
				int iRow = dsFileData.addRow();
				
				for(int i = 1 ; i < dsFileData.getColumnCount() ; i++){
					dsFileData.setValue(iRow, dsFileData.getColumnId(i), line.split(",")[i-1].trim());
					dsFileData.setValue(iRow, "row", ""+iLineNo);
				}
			}
			
		}catch(FileNotFoundException ex){
			String message = "Error ImportStrainSamples.getDataSetFromCSVFile.FileNotFoundException: "+ex.getMessage();
			CustomLog.LogError(message, false);
			throw new SapphireException(message);
		}catch(IOException ex){
			String message = "Error ImportStrainSamples.getDataSetFromCSVFile.IOException: "+ex.getMessage();
			CustomLog.LogError(message, false);
			throw new SapphireException(message);
		}finally{
			if(br != null)
				try {
					br.close();
				} catch (IOException e) {
				}
		}
		
		CustomLog.LogInfo("End parsing STAR file: "+fDataFile.getName(), true);
		CustomLog.LogInfo(dsFileData.getRowCount()+" lines extracted.", true);
		CustomLog.LogInfo("File Data", dsFileData, false);
		
		Logger.logInfo(sClassName,"END METHOD ImportStrainSamples.getDataSetFromCSVFile. "+dsFileData.getRowCount());

		return dsFileData;

	}

	private void init() throws SapphireException{

		Logger.logInfo(sClassName,"START METHOD ImportStrainSamples.init... ");

		PropertyList plPropList = this.getConfigurationProcessor().getPolicy("InterfaceSAM","Settings");

		sStarBackupFolder = plPropList.getProperty("starbackupfolderpath");
		sLogsFolder = plPropList.getProperty("logsfolderpath");
		sSampleLimit = plPropList.getProperty("samplelimit") == null || plPropList.getProperty("samplelimit").equals("") ? -1 : Integer.parseInt(plPropList.getProperty("samplelimit"));
		
		Logger.logInfo(sClassName, "ImportStrainSamples.init.STARBACKUPFOLDER: "+sStarBackupFolder);
		Logger.logInfo(sClassName, "ImportStrainSamples.init.LOGSFOLDER: "+sLogsFolder);
		Logger.logInfo(sClassName, "ImportStrainSamples.init.SAMPLELIMIT: "+sSampleLimit);
		
		if(!new File(sStarBackupFolder).exists())
			throw new SapphireException("Policy InterfaceSAM is not correctly configured. 'STAR BACKUP folder path' not found: "+sStarBackupFolder+". Please contact the administrator.");

		if(!new File(sLogsFolder).exists())
			throw new SapphireException("Policy InterfaceSAM is not correctly configured. 'LOGS folder path' not found: "+sLogsFolder+". Please contact the administrator.");
						
		Logger.logInfo(sClassName,"END METHOD ImportStrainSamples.init.");

	}
	
	private static boolean isValidBatchNumber(String input) {
		
		String patternStr = "(\\d{2})/(\\d{2})/(\\d{2})(\\s)(\\d{2})(:)(\\d{2})";

		Pattern pattern = Pattern.compile(patternStr);
		Matcher matcher = pattern.matcher(input);

		if(matcher.matches()){
			return true;
		}else{
			return false;
		}
	}
	
	private String getFormatedDate(String date) throws ParseException{
		
		if(date.equals("") || date.equals("00/00/00"))
			return "";
		
		M18NUtil m18N = new M18NUtil(connectionInfo);
		
		SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yy HH:mm");
		
		Date d = sdf.parse(date);
		
		Calendar calendar = Calendar.getInstance();
		
		calendar.setTime(d);
		
		return m18N.format(calendar);
		
	}
}
