package sapphire.custom.danoneworld.pallet;

import java.io.BufferedReader;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;


import com.labvantage.opal.util.OpalUtil;

import com.labvantage.sapphire.actions.sdi.AddSDI;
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
 * This action is used to import Pallet from Teckdan (TXT file) to Bamboo Database
 * @author fraber
 * @version 2015/08/04
 */
public class ImportPalletTekdan extends BaseAction {

	private QueryProcessor qp = null;
	private ActionProcessor ap = null;
	private DataSet dsFileInfo=null;
	private DataSet dsAddPallet=null;
	private BufferedReader brCurrentBufferReader=null;
	private FileReader frCurrentFileReader =null;
	private FileWriter fwErrorFileWriter = null;				//Error File Writer
	private BufferedWriter bwErrorBufferWriter = null;			//Error File Buffer Writer
	private FileWriter fwLogFileWriter = null;					//Log File Writer
	private BufferedWriter bwLogBufferWriter = null;			//Log File Buffer Writer
	private static boolean flag_execute=false;
	private File fCurrentFile=null;
	private String sDirectory="";
	private StringBuffer sbInfoToLog=null;
	private StringBuffer sbErrorLines=null;
	private String sEmailLogFrom=null;

	public void processAction(PropertyList props) throws SapphireException{

		Logger.logInfo("ImportPalletTekdan", "Action ImportPalletTekdan Begin...!");

		if(ImportPalletTekdan.flag_execute) {

			Logger.logInfo("ImportPalletTekdan","*************Task \"ImportPalletTekdan\" is already in progress.");
			setError(super.getTranslationProcessor().translate("Task \"ImportPalletTekdan\" is already in progress", connectionInfo.getLanguage()));
			throw new SapphireException(super.getTranslationProcessor().translate("Task \"ImportPalletTekdan\" is already in progress", connectionInfo.getLanguage()));

		}else{

			try{
				//update static variable
				ImportPalletTekdan.flag_execute=true;

				//Open Connexions
				ap = this.getActionProcessor();
				qp = this.getQueryProcessor();

				//Get input properties
				String sVariableId=props.getProperty("variableid","SSCCInterfaceIn");

				if( sVariableId.equals("") ){
					Logger.logError("ImportPalletTekdan","Input property is empty.");
					throw new SapphireException("ImportPalletTekdan","Input property is empty.");
				}

				//Get Variable info
				StringBuffer sbSQL = new StringBuffer();
				sbSQL.append("SELECT value FROM u_variables WHERE u_variablesid='").append(sVariableId).append("' ");
				DataSet dsVariables = qp.getSqlDataSet(sbSQL.toString());

				if(!(dsVariables.getRowCount()>0)){
					Logger.logError("ImportPalletTekdan",new StringBuffer("Variable \"").append(sVariableId).append("\" doesn't exist.").toString());
					throw new SapphireException("ImportPalletTekdan",new StringBuffer("Variable \"").append(sVariableId).append("\" doesn't exist.").toString());
				}
				else if(dsVariables.getValue(0,"value","").equals("")){
					Logger.logError("ImportPalletTekdan",new StringBuffer("Variable \"").append(sVariableId).append("\" is empty.").toString());
					throw new SapphireException("ImportPalletTekdan",new StringBuffer("Variable \"").append(sVariableId).append("\" is empty.").toString());
				}

				//Get Variable info
				sbSQL = new StringBuffer();
				sbSQL.append("SELECT value FROM u_variables WHERE u_variablesid='SCCInterfaceMail' ");
				DataSet dsVariablesMail = qp.getSqlDataSet(sbSQL.toString());

				if(!(dsVariablesMail.getRowCount()>0)){
					Logger.logError("ImportPalletTekdan",new StringBuffer("Variable \"SCCInterfaceMail\" doesn't exist.").toString());
					throw new SapphireException("ImportPalletTekdan",new StringBuffer("Variable \"SCCInterfaceMail\" doesn't exist.").toString());
				}
				else if(dsVariablesMail.getValue(0,"value","").equals("")){
					Logger.logError("ImportPalletTekdan",new StringBuffer("Variable \"SCCInterfaceMail\" is empty.").toString());
					throw new SapphireException("ImportPalletTekdan",new StringBuffer("Variable \"SCCInterfaceMail\" is empty.").toString());
				}
				sEmailLogFrom=dsVariablesMail.getValue(0,"value","");

				sDirectory=dsVariables.getValue(0,"value","");
				File fDirectory = new File(new StringBuffer(sDirectory).append(File.separator).append("IN").toString());
				if( !fDirectory.isDirectory() )
					throw new SapphireException("ImportPalletTekdan",new StringBuffer(sDirectory).append(File.separator).append("IN").append(" is not a directory!").toString());
				File[] alFilesToImport = fDirectory.listFiles();
				Arrays.sort(alFilesToImport);
				for(int iCmptFiles=0; iCmptFiles<alFilesToImport.length; iCmptFiles++){
					initialisationDataSet();
					sbInfoToLog=new StringBuffer();
					sbErrorLines=new StringBuffer();
					fCurrentFile = alFilesToImport[iCmptFiles];
					String sCurrentFileName = fCurrentFile.getAbsolutePath();

					Logger.logInfo("ImportPalletTekdan",new StringBuffer("File Treatment: ").append(sCurrentFileName).toString());
					if( !fCurrentFile.isFile() ){
						Logger.logError("ImportPalletTekdan",new StringBuffer(sCurrentFileName).append(" is not a file").toString());
						continue;
					}

					frCurrentFileReader = new FileReader(sCurrentFileName);
					brCurrentBufferReader = new BufferedReader(frCurrentFileReader);
					//Put all file info into DataSet dsCurrentFileInfo
					Boolean bError=getFileInfo();
					//Close File
					if( frCurrentFileReader != null)
						frCurrentFileReader.close();
					if( brCurrentBufferReader != null)
						brCurrentBufferReader.close();

					if(bError){
						manageError2(sCurrentFileName);
					}
					//TreatmentData
					bError=treatmentData();
					if(bError){
						manageError(sCurrentFileName);
					}
					addPalletInDataBase();

					//Move file in a subdirectory (
					String sDestination = null;
					/*if(bError){
						Logger.logInfo("ImportPalletTekdan","File "+fCurrentFile.getName()+" is going to be moved to subdirectory \"ERRORS\" ");
						sDestination = "ERRORS";
						movefile(fCurrentFile,new File(new StringBuffer(sDirectory).append(File.separator).append(sDestination).append(File.separator).toString()), true);
						fCurrentFile=null;
					}else{*/
						Logger.logInfo("ImportPalletTekdan","File "+fCurrentFile.getName()+" is going to be moved to subdirectory \"ARCHIVES\" ");
						sDestination = "ARCHIVES";
						movefile(fCurrentFile,new File(new StringBuffer(sDirectory).append(File.separator).append(sDestination).append(File.separator).toString()), true);
						fCurrentFile=null;
					//}

				}

			}
			catch (SapphireException e){
				Logger.logError("ImportPalletTekdan",(new StringBuffer("SapphireException - ").append(e.getMessage())).toString());
				setError("ImportPalletTekdan",new StringBuffer("SapphireException - ").append(e.getMessage()).toString());
				throw new SapphireException("ImportPalletTekdan",new StringBuffer("SapphireException - ").append(e.getMessage()).toString());
			}
			catch (IOException e){
				Logger.logError("ImportPalletTekdan",(new StringBuffer("IOException - ").append(e.getMessage())).toString());
				setError("ImportPalletTekdan",new StringBuffer("IOException - ").append(e.getMessage()).toString());
				throw new SapphireException("ImportPalletTekdan",new StringBuffer("IOException - ").append(e.getMessage()).toString());
			}
			catch (Exception e){
				Logger.logError("ImportPalletTekdan",(new StringBuffer("Exception - ").append(e.getMessage())).toString());
				setError("ImportPalletTekdan",new StringBuffer("Exception - ").append(e.getMessage()).toString());
				throw new SapphireException("ImportPalletTekdan",new StringBuffer("Exception - ").append(e.getMessage()).toString());
			}
			finally{
				ImportPalletTekdan.flag_execute=false;
				try{

					if( brCurrentBufferReader != null)
						brCurrentBufferReader.close();
					if( frCurrentFileReader != null)
						frCurrentFileReader.close();
					if( bwErrorBufferWriter != null)
						bwErrorBufferWriter.close();
					if( fwErrorFileWriter != null)
						fwErrorFileWriter.close();
					if( bwLogBufferWriter != null)
						bwLogBufferWriter.close();
					if( fwLogFileWriter != null )
						fwLogFileWriter.close();

				}
				catch(IOException e){
					Logger.logError("ImportPalletTekdan", new StringBuffer("IOException: ").append(e.getMessage()));
				}
			}
		}

	}
	/**
	 * Initialisation of used Dataset
	 * @throws Exception
	 */
	private void initialisationDataSet() throws Exception{
		Logger.logInfo("ImportPalletTekdan", "Procedure initialisationDataSet Begin...");

		dsFileInfo=new DataSet();
		dsFileInfo.addColumn("plantnb",DataSet.STRING);
		dsFileInfo.addColumn("ssccnumber",DataSet.STRING);
		dsFileInfo.addColumn("sapmaterialcode",DataSet.STRING);
		dsFileInfo.addColumn("dlc",DataSet.STRING);
		dsFileInfo.addColumn("quantity",DataSet.STRING);
		dsFileInfo.addColumn("r3reasoncode",DataSet.STRING);
		dsFileInfo.addColumn("workcenter",DataSet.STRING);
		dsFileInfo.addColumn("proddate",DataSet.STRING);
		dsFileInfo.addColumn("prodhour",DataSet.STRING);
		dsFileInfo.addColumn("prodordernumber",DataSet.STRING);
		dsFileInfo.addColumn("sapbatchnumber",DataSet.STRING);
		dsFileInfo.addColumn("counter",DataSet.STRING);
		dsFileInfo.addColumn("error",DataSet.STRING);
		dsFileInfo.addColumn("errormsg",DataSet.STRING);
		dsFileInfo.addColumn("errorline",DataSet.STRING);
		dsFileInfo.addColumn("errortype",DataSet.STRING);
		dsFileInfo.addColumn("line",DataSet.STRING);
		// for the STB Id's from tekdan file
		dsFileInfo.addColumn("stbid",DataSet.STRING);
		dsFileInfo.addColumn("spec_pallet_reasoncode",DataSet.STRING);//G-10789

		dsAddPallet=new DataSet();
		dsAddPallet.addColumn("u_palletid",DataSet.STRING);
		dsAddPallet.addColumn("palletdesc",DataSet.STRING);
		dsAddPallet.addColumn("batchid",DataSet.STRING);
		dsAddPallet.addColumn("status",DataSet.STRING);
		dsAddPallet.addColumn("ssccnumber",DataSet.STRING);
		dsAddPallet.addColumn("expirydt",DataSet.STRING);

		dsAddPallet.addColumn("productiondt",DataSet.STRING);
		dsAddPallet.addColumn("palletcounter",DataSet.STRING);
		dsAddPallet.addColumn("wcs_reason",DataSet.STRING);
		dsAddPallet.addColumn("quantity",DataSet.STRING);
		dsAddPallet.addColumn("workcenter",DataSet.STRING);
		dsAddPallet.addColumn("securitydepartment",DataSet.STRING);
		dsAddPallet.addColumn("securityuser",DataSet.STRING);
		dsAddPallet.addColumn("stbid",DataSet.STRING); // holds the STB ID's from file for each pallet
		dsAddPallet.addColumn("spec_pallet_reasoncode",DataSet.STRING);//G-10789

		Logger.logInfo("ImportPalletTekdan", "Procedure initialisationDataSet End...");

	}
	/**
	 * Split file info
	 * @return
	 * @throws Exception
	 */
	private boolean getFileInfo() throws Exception{
		Logger.logInfo("ImportPalletTekdan", "Procedure getFileInfo Begin...");
		boolean bError=false;
		String sCurrentLine="";
		while( (sCurrentLine = brCurrentBufferReader.readLine()) != null ){

			//READ LINES

			int iCurrentLineNumber = dsFileInfo.addRow();

			Logger.logDebug("ImportPalletTekdan",new StringBuffer("Line Treatment: ").append(sCurrentLine).toString());
			try{
				dsFileInfo.setString(iCurrentLineNumber, "line", sCurrentLine);
				dsFileInfo.setString(iCurrentLineNumber, "plantnb", sCurrentLine.substring(0,4).trim());
				dsFileInfo.setString(iCurrentLineNumber, "ssccnumber", sCurrentLine.substring(34,52).trim());
				String sSapmaterialcode=sCurrentLine.substring(52,60).trim();
				while(sSapmaterialcode.substring(0,1).equals("0")){
					sSapmaterialcode=sSapmaterialcode.substring(1);//,sSapmaterialcode.length());
				}
				dsFileInfo.setString(iCurrentLineNumber, "sapmaterialcode", sSapmaterialcode);
				dsFileInfo.setString(iCurrentLineNumber, "dlc", sCurrentLine.substring(74,82).trim());
				dsFileInfo.setString(iCurrentLineNumber, "quantity", sCurrentLine.substring(82,87).trim());
				dsFileInfo.setString(iCurrentLineNumber, "r3reasoncode", sCurrentLine.substring(95,99).trim());
				dsFileInfo.setString(iCurrentLineNumber, "workcenter", sCurrentLine.substring(99,107).trim());
				dsFileInfo.setString(iCurrentLineNumber, "proddate", sCurrentLine.substring(107,115).trim());
				dsFileInfo.setString(iCurrentLineNumber, "prodhour", sCurrentLine.substring(115,121).trim());
				String sProdOrderNumber = sCurrentLine.substring(121,131).trim();
				while(sProdOrderNumber.substring(0,1).equals("0")){
					sProdOrderNumber=sProdOrderNumber.substring(1);
				}
				dsFileInfo.setString(iCurrentLineNumber, "prodordernumber", sProdOrderNumber);
				dsFileInfo.setString(iCurrentLineNumber, "sapbatchnumber", sCurrentLine.substring(131,141).trim());
				dsFileInfo.setString(iCurrentLineNumber, "counter", sCurrentLine.substring(205,209).trim());
				//setting the field in dataset to the STB ID fetched from the tekdan file
				if(!sCurrentLine.substring(301,316).trim().isEmpty()){
					dsFileInfo.setString(iCurrentLineNumber, "stbid", sCurrentLine.substring(301,316).trim());
				}
				dsFileInfo.setString(iCurrentLineNumber,"spec_pallet_reasoncode",sCurrentLine.substring(316,319).trim());//G-10789
				Logger.logInfo("TESTTT",sCurrentLine.substring(316,319).trim());

			}catch(StringIndexOutOfBoundsException iobe){
				bError=true;
				dsFileInfo.setString(iCurrentLineNumber,"error", "Y");
				dsFileInfo.setString(iCurrentLineNumber,"errormsg", new StringBuffer("Exception : ").append(iobe.getMessage()).toString());
				dsFileInfo.setString(iCurrentLineNumber,"errorline",new StringBuffer("").append(iCurrentLineNumber+1).toString());
				dsFileInfo.setString(iCurrentLineNumber,"errortype","Exception");
			}

		}

		Logger.logInfo("ImportPalletTekdan", "Procedure getFileInfo End...");
		return bError;

	}

	/**
	 * Populated dsAddPallet with Data from File
	 * @return
	 * @throws Exception
	 */
	private boolean treatmentData() throws Exception{

		Logger.logInfo("ImportPalletTekdan", "Procedure treatmentData Begin...");

		boolean bError=false;
		HashMap<String,String> hmFilter=null;
		int iRow=0;
		DataSet dsBatches=getBatchInfo();

		for(int i=0;i<dsFileInfo.getRowCount();i++){
			hmFilter=new HashMap<String,String>();
			hmFilter.put("u_erp_code", dsFileInfo.getValue(i, "sapbatchnumber", "") );
			hmFilter.put("u_erpnumber", dsFileInfo.getValue(i, "sapmaterialcode", "") );
			hmFilter.put("u_workorderid", dsFileInfo.getValue(i, "prodordernumber", "") );

			DataSet dsOneBatch=dsBatches.getFilteredDataSet(hmFilter);

			if(dsOneBatch.getRowCount()>0){
				iRow=dsAddPallet.addRow();
				dsAddPallet.setString(iRow,"palletdesc",new StringBuffer("Auto (").append(dsFileInfo.getValue(i,"ssccnumber","")).append(")").toString());
				dsAddPallet.setString(iRow,"batchid",dsOneBatch.getValue(0,"s_batchid",""));
				dsAddPallet.setString(iRow,"status","I");
				dsAddPallet.setString(iRow,"ssccnumber",dsFileInfo.getValue(i,"ssccnumber",""));
				if( !dsFileInfo.getString(i, "dlc", "").equals("") ){
					String sDLC = getLocalDate(TimeZone.getTimeZone(dsOneBatch.getString(0, "u_timezone", "Europe/Paris" )),
							dsFileInfo.getString(i, "dlc", "" ), "000000");
					dsAddPallet.setString(iRow, "expirydt", sDLC);
				}
				if(!dsFileInfo.getString(i, "proddate", "").equals("")){
					String sProductDate = getLocalDate(TimeZone.getTimeZone(dsOneBatch.getString(0, "u_timezone", "Europe/Paris" )),
							dsFileInfo.getString(i, "proddate", "" ), dsFileInfo.getString(i, "prodhour", "000000" ));
					dsAddPallet.setString(iRow, "productiondt", sProductDate);
				}

				dsAddPallet.setString(iRow,"palletcounter",dsFileInfo.getValue(i,"counter",""));
				dsAddPallet.setString(iRow,"wcs_reason",dsFileInfo.getValue(i,"r3reasoncode",""));
				dsAddPallet.setString(iRow,"quantity",dsFileInfo.getValue(i,"quantity",""));
				dsAddPallet.setString(iRow,"workcenter",dsFileInfo.getValue(i,"workcenter",""));
				dsAddPallet.setString(iRow,"securitydepartment",dsOneBatch.getValue(0,"securitydepartment",""));
				dsAddPallet.setString(iRow,"securityuser",dsOneBatch.getValue(0,"securityuser",""));
				if(!dsFileInfo.getValue(i,"stbid").isEmpty()){
					dsAddPallet.setString(iRow,"stbid",dsFileInfo.getValue(i,"stbid"));
				}
				dsAddPallet.setString(iRow,"spec_pallet_reasoncode",dsFileInfo.getValue(i,"spec_pallet_reasoncode",""));//G-10789
				Logger.logInfo("TESTTTT",dsFileInfo.getValue(i,"spec_pallet_reasoncode",""));

			}else{
				bError=true;
				dsFileInfo.setString(i, "error", "Y");
				dsFileInfo.setString(i, "errormsg", new StringBuffer("No batch found for SAP Batch Number \"").append(dsFileInfo.getValue(i,"sapbatchnumber","")).append("\" (associated to product ERP code \"").append(dsFileInfo.getValue(i,"sapmaterialcode","")).append("\").").toString());
				dsFileInfo.setString(i, "errorline",new StringBuffer("").append(i+1).toString());
				dsFileInfo.setString(i, "errortype","Batch not found");
				Logger.logInfo("ImportPalletTekdan", new StringBuffer("******CUSTOM INFO (Error): No batch found for SAP Batch Number \"").append(dsFileInfo.getValue(i,"sapbatchnumber","")).append("\" (associated to product ERP code \"").append(dsFileInfo.getValue(i,"sapmaterialcode","")).append("\").").toString());
			}


		}




		Logger.logInfo("ImportPalletTekdan", "Procedure treatmentData End...");
		return bError;
	}

	/**
	 * LIMS Batch Id for Local ERP number equals the field "SAPBatchNumber" + associated to good product ERP Code (field "SAPMaterialCode")
	 * AND -
	 * - U_ERP_CODE.SITE = Batch Site (S_BATCH - SECURITYDEPARTMENT)
	 * - u_ERP_CODE.STATUS = �Active�
	 *
	 * @return
	 * @throws SapphireException
	 */
	private DataSet getBatchInfo() throws SapphireException{
		Logger.logInfo("ImportPalletTekdan", "Procedure getBatchInfo Begin...");

		StringBuffer sbSQL=new StringBuffer("SELECT ba.s_batchid, ba.securitydepartment, ba.securityuser, ba.u_erp_code, erp.u_erpnumber, dpt.u_timezone, ba.u_workorderid ")
		.append("FROM s_batch ba ")
		.append("JOIN u_erpcode erp ON erp.u_sdcid='Product' AND erp.u_keyid1= ba.productid AND erp.u_status='Active' AND ba.securitydepartment=erp.u_departmentid ")
		.append("LEFT JOIN department dpt ON dpt.departmentid=ba.securitydepartment ")
		.append("WHERE ba.u_erp_code IN ('").append(OpalUtil.getUniqueValues(dsFileInfo.getColumnValues("sapbatchnumber",";"),";").replaceAll(";","','")).append("') ")
		.append("AND erp.u_erpnumber IN ('").append(OpalUtil.getUniqueValues(dsFileInfo.getColumnValues("sapmaterialcode",";"),";").replaceAll(";","','")).append("') ")
		.append("AND ba.u_workorderid IN ('").append(OpalUtil.getUniqueValues(dsFileInfo.getColumnValues("prodordernumber",";"),";").replaceAll(";","','")).append("') ");

		DataSet dsBatchInfo=qp.getSqlDataSet(sbSQL.toString());
		Logger.logInfo("****CUSTOM INFO : DataSet dsBatchInfo");
		dsBatchInfo.showData();

		Logger.logInfo("ImportPalletTekdan", "Procedure getBatchInfo End...");
		return dsBatchInfo;
	}

	/**
	 * Add Pallets with data found in one file. And update paramter "Weight" with Quantity+KG
	 * @throws SapphireException
	 */
	private void addPalletInDataBase() throws SapphireException{
		Logger.logInfo("ImportPalletTekdan", "Procedure getSampleAnalysisCheckWeight Begin...");
		HashMap<String,String> hmFilter=null;
		String sActionName="";
		String[] sNewPalletIds;
		if(dsAddPallet.getRowCount()>0){
			//G-10789, G-10903
			String existingPallet=checkExistingPallet(dsAddPallet.getColumnValues("ssccnumber",";"));
			if (existingPallet.equals("empty")){
				sActionName="AddPallet";
				ActionBlock abAddPallet=new ActionBlock();
				abAddPallet.setAction(sActionName, "AddSDI", "1");
				abAddPallet.setActionProperty(sActionName, "sdcid", "Pallet");
				abAddPallet.setActionProperty(sActionName, "palletdesc", dsAddPallet.getColumnValues("palletdesc",";"));
				abAddPallet.setActionProperty(sActionName, "batchid", dsAddPallet.getColumnValues("batchid",";"));
				abAddPallet.setActionProperty(sActionName, "analyticalstatus", dsAddPallet.getColumnValues("status",";"));
				abAddPallet.setActionProperty(sActionName, "ssccnumber", dsAddPallet.getColumnValues("ssccnumber",";"));
				abAddPallet.setActionProperty(sActionName, "expirydt", dsAddPallet.getColumnValues("expirydt",";"));
				abAddPallet.setActionProperty(sActionName, "productiondt", dsAddPallet.getColumnValues("productiondt",";"));
				abAddPallet.setActionProperty(sActionName, "palletcounter", dsAddPallet.getColumnValues("palletcounter",";"));
				abAddPallet.setActionProperty(sActionName, "wcs_reason", dsAddPallet.getColumnValues("wcs_reason",";"));
				abAddPallet.setActionProperty(sActionName, "quantity", dsAddPallet.getColumnValues("quantity",";"));
				abAddPallet.setActionProperty(sActionName, "workcenter", dsAddPallet.getColumnValues("workcenter",";"));
				abAddPallet.setActionProperty(sActionName, "securitydepartment", dsAddPallet.getColumnValues("securitydepartment",";"));
				abAddPallet.setActionProperty(sActionName, "securityuser", dsAddPallet.getColumnValues("securityuser",";"));
				abAddPallet.setActionProperty(sActionName, "spec_pallet_reasoncode",dsAddPallet.getColumnValues("spec_pallet_reasoncode", ";"));//G-10789
				abAddPallet.setActionProperty(sActionName, "copies", new StringBuffer("").append(dsAddPallet.getRowCount()).toString());
				ap.processActionBlock(abAddPallet,true);

				sNewPalletIds=StringUtil.split(abAddPallet.getActionProperty(sActionName, "newkeyid1"),";");

		        for(int i=0;i<sNewPalletIds.length;i++){
		        	dsAddPallet.setString(i,"u_palletid",sNewPalletIds[i]);
		        }
			}
			else{
				sActionName="EditPallet";
				ActionBlock abEditPallet=new ActionBlock();
				abEditPallet.setAction(sActionName, "EditSDI", "1");
				abEditPallet.setActionProperty(sActionName, "sdcid", "Pallet");
				abEditPallet.setActionProperty(sActionName, "keyid1", existingPallet);
				abEditPallet.setActionProperty(sActionName, "palletdesc", dsAddPallet.getColumnValues("palletdesc",";"));
				abEditPallet.setActionProperty(sActionName, "batchid", dsAddPallet.getColumnValues("batchid",";"));
				abEditPallet.setActionProperty(sActionName, "analyticalstatus", dsAddPallet.getColumnValues("status",";"));
				//abEditPallet.setActionProperty(sActionName, "ssccnumber", dsAddPallet.getColumnValues("ssccnumber",";"));
				abEditPallet.setActionProperty(sActionName, "expirydt", dsAddPallet.getColumnValues("expirydt",";"));
				abEditPallet.setActionProperty(sActionName, "productiondt", dsAddPallet.getColumnValues("productiondt",";"));
				abEditPallet.setActionProperty(sActionName, "palletcounter", dsAddPallet.getColumnValues("palletcounter",";"));
				abEditPallet.setActionProperty(sActionName, "wcs_reason", dsAddPallet.getColumnValues("wcs_reason",";"));
				abEditPallet.setActionProperty(sActionName, "quantity", dsAddPallet.getColumnValues("quantity",";"));
				abEditPallet.setActionProperty(sActionName, "workcenter", dsAddPallet.getColumnValues("workcenter",";"));
				abEditPallet.setActionProperty(sActionName, "securitydepartment", dsAddPallet.getColumnValues("securitydepartment",";"));
				abEditPallet.setActionProperty(sActionName, "securityuser", dsAddPallet.getColumnValues("securityuser",";"));
				abEditPallet.setActionProperty(sActionName, "spec_pallet_reasoncode",dsAddPallet.getColumnValues("spec_pallet_reasoncode", ";"));//G-10789
				//abEditPallet.setActionProperty(sActionName, "copies", new StringBuffer("").append(dsAddPallet.getRowCount()).toString());
				ap.processActionBlock(abEditPallet,true);

				sNewPalletIds=StringUtil.split(abEditPallet.getActionProperty(sActionName, "keyid1"),";");

		        for(int i=0;i<sNewPalletIds.length;i++){
		        	dsAddPallet.setString(i,"u_palletid",sNewPalletIds[i]);
		        }
			}

	        DataSet dsSampleAnalysis=getSampleAnalysisCheckWeight();
			for(int i=0;i<dsSampleAnalysis.getRowCount();i++){
				hmFilter=new HashMap<String,String>();
				hmFilter.put("u_palletid",dsSampleAnalysis.getValue(i,"u_palletid","") );
				DataSet dsOnePallet=dsAddPallet.getFilteredDataSet(hmFilter);
				if(dsOnePallet.getRowCount()>0){
					dsSampleAnalysis.setString(i,"enteredtext",new StringBuffer("").append(dsOnePallet.getValue(0,"quantity","")).append(" kg").toString());
				}
			}

			if(dsSampleAnalysis.getRowCount()>0){
				sActionName="EnterDataItemSample";
				ActionBlock abEditAnalysisPallet=new ActionBlock();
				abEditAnalysisPallet.setAction(sActionName, "EnterDataItem", "1");
				abEditAnalysisPallet.setActionProperty(sActionName, "sdcid", "Sample");
				abEditAnalysisPallet.setActionProperty(sActionName, "keyid1", dsSampleAnalysis.getColumnValues("keyid1",";"));
				abEditAnalysisPallet.setActionProperty(sActionName, "paramlistid", dsSampleAnalysis.getColumnValues("paramlistid",";"));
				abEditAnalysisPallet.setActionProperty(sActionName, "paramlistversionid", dsSampleAnalysis.getColumnValues("paramlistversionid",";"));
				abEditAnalysisPallet.setActionProperty(sActionName, "variantid", dsSampleAnalysis.getColumnValues("variantid",";"));
				abEditAnalysisPallet.setActionProperty(sActionName, "dataset", dsSampleAnalysis.getColumnValues("dataset",";"));
				abEditAnalysisPallet.setActionProperty(sActionName, "paramid", dsSampleAnalysis.getColumnValues("paramid",";"));
				abEditAnalysisPallet.setActionProperty(sActionName, "paramtype", dsSampleAnalysis.getColumnValues("paramtype",";"));
				abEditAnalysisPallet.setActionProperty(sActionName, "replicateid", dsSampleAnalysis.getColumnValues("replicateid",";"));
				abEditAnalysisPallet.setActionProperty(sActionName, "enteredtext", dsSampleAnalysis.getColumnValues("enteredtext",";"));
				abEditAnalysisPallet.setActionProperty(sActionName, "propsmatch", "Y");
				ap.processActionBlock(abEditAnalysisPallet,true);



//				Release SDIDATAITEM
				ActionBlock ReleaseSDII= new ActionBlock();

				ReleaseSDII.setAction("ReleaseSDII", "ReleaseDataItem", "1");
				ReleaseSDII.setActionProperty("ReleaseSDII", "sdcid", "Sample");
				ReleaseSDII.setActionProperty("ReleaseSDII", "keyid1", dsSampleAnalysis.getColumnValues("keyid1",";"));
				ReleaseSDII.setActionProperty("ReleaseSDII", "paramlistid", dsSampleAnalysis.getColumnValues("paramlistid",";"));
				ReleaseSDII.setActionProperty("ReleaseSDII", "paramlistversionid", dsSampleAnalysis.getColumnValues("paramlistversionid",";"));
				ReleaseSDII.setActionProperty("ReleaseSDII", "variantid", dsSampleAnalysis.getColumnValues("variantid",";"));
				ReleaseSDII.setActionProperty("ReleaseSDII", "dataset", dsSampleAnalysis.getColumnValues("dataset",";"));
				ReleaseSDII.setActionProperty("ReleaseSDII", "paramid", dsSampleAnalysis.getColumnValues("paramid",";"));
				ReleaseSDII.setActionProperty("ReleaseSDII", "paramtype", dsSampleAnalysis.getColumnValues("paramtype",";"));
				ReleaseSDII.setActionProperty("ReleaseSDII", "replicateid", dsSampleAnalysis.getColumnValues("replicateid",";"));
				ReleaseSDII.setActionProperty("ReleaseSDII", "propsmatch", "Y");
				ap.processActionBlock(ReleaseSDII,true);

				//Process UpdateDatasetStatus Action
				PropertyList pl = new PropertyList();
				pl.setProperty("sdcid", "Sample");
				pl.setProperty("keyid1", OpalUtil.getUniqueValues(dsSampleAnalysis.getColumnValues("keyid1",";"),";"));
				pl.setProperty("eventnotify", "Y");
				ap.processAction("UpdateDatasetStatus", "1", pl,true);

				//Process SyncSDIDataSetStatus Action
				pl = new PropertyList();
				pl.setProperty("sdcid", "Sample");
				pl.setProperty("keyid1", OpalUtil.getUniqueValues(dsSampleAnalysis.getColumnValues("keyid1",";"),";"));
				ap.processAction("SyncSDIDataSetStatus", "1", pl,true);

			}
			// creating a string with all the pallet ids semicolon separated to be used in action later
			StringBuilder sbPalletID = new StringBuilder();
			for(int k=0;k<sNewPalletIds.length;k++){
				//sbPalletID.append(sNewPalletIds[k]).append(";");
				if(!dsAddPallet.getValue(k,"stbid").isEmpty()){
					checkStbAssociationPallet(dsAddPallet.getValue(k,"stbid"),sNewPalletIds[k], dsAddPallet.getValue(k,"batchid"));
					Logger.logInfo(dsAddPallet.getValue(k,"batchid"));
				}
				else continue;
			}
			//sbPalletID.deleteCharAt(sbPalletID.length()-1);
		}

		Logger.logInfo("ImportPalletTekdan", "Procedure getSampleAnalysisCheckWeight End...");
	}

	private String checkExistingPallet(String ssccnumber) {
		String sql = "select u_palletid from u_pallet where ssccnumber='"+ssccnumber+"'";
		DataSet dsValue=qp.getSqlDataSet(sql);

		if (!dsValue.getValue(0,"u_palletid","empty").equals("empty")){
			return dsValue.getValue(0,"u_palletid");
		}
		return "empty";
	}
	//method to extract unique STB's and check them in DB. If not present then create and associate with Pallet
	//the same method will be linking STB IDs directly to batch (if it doesn't exist) mantis 20870

	private void checkStbAssociationPallet(String stbFromPallet, String palletID, String batchID) throws SapphireException {
		//String stbid = dsPalletInfoFromFile.getString(0,"stbid");
		String stbID[] = stbFromPallet.split("-"); //all STB ID coming from Tekdan for one line
		stbID = new HashSet<String>(Arrays.asList(stbID)).toArray(new String[0]); // storing unique STB ID's to array
		StringBuilder sbSql = new StringBuilder();
		sbSql.append("SELECT u_stbid from u_stb where u_stbid in (");
		for(int i=0;i<stbID.length;i++){
			sbSql.append("'").append(stbID[i]).append("'").append(",");
		}
		sbSql.deleteCharAt(sbSql.toString().length()-1);
		sbSql.append(")");
		DataSet stbInfo = qp.getSqlDataSet(sbSql.toString()); // Dataset for STB's present in LIMS
		if(stbInfo.getRowCount()<stbID.length){
			String alreadyCreatedSTB[] = new String [stbInfo.getRowCount()];
			for(int j=0;j<stbInfo.getRowCount();j++){
				alreadyCreatedSTB[j] = stbInfo.getString(j,"u_stbid");
			}
			ArrayList<String> allSTB = new ArrayList<String>(Arrays.asList(stbID));
			ArrayList<String> createdSTB = new ArrayList<String>(Arrays.asList(alreadyCreatedSTB));
			allSTB.removeAll(createdSTB); // extracting STB's that are not created from all the unique STB's
			PropertyList plSTB = new PropertyList();
			plSTB.setProperty("sdcid","STB");
			plSTB.setProperty("u_stbdesc","");
			StringBuilder stb = new StringBuilder();
			for(String s:allSTB){
				stb.append(s).append(";"); // semicolon separated STB ID's not present in LIMS
			}
			stb.deleteCharAt(stb.length()-1);
			plSTB.setProperty("keyid1",stb.toString());
			plSTB.setProperty("overrideautokey","Y");
			ap.processAction(AddSDI.ID,AddSDI.VERSION,plSTB); // creating STB's not present in LIMS
		}
		StringBuilder sbSTB = new StringBuilder();
		for(int k=0;k<stbID.length;k++){
			sbSTB.append(stbID[k]).append(";");
		}
		sbSTB.deleteCharAt(sbSTB.length()-1); // all the unique STB's semicolon separated
		PropertyList plSTBtoPallet = new PropertyList();
		plSTBtoPallet.setProperty("sdcid","SDISTB");
		plSTBtoPallet.setProperty("u_sdcid","Pallet");
		plSTBtoPallet.setProperty("copies",new StringBuffer("").append(stbID.length).toString());
		plSTBtoPallet.setProperty("u_keyid1",palletID);
		plSTBtoPallet.setProperty("u_stbid",sbSTB.toString());
		ap.processAction(AddSDI.ID,AddSDI.VERSION,plSTBtoPallet); // Add the STB to pallets in the SDISTB SDC

		//association of STB IDs to Batch - start (mantis 20870)
		StringBuilder sbSql1 = new StringBuilder();
		sbSql1.append("SELECT distinct u_stbid from u_sdistb where u_sdcid = 'Batch' and u_keyid1 ='");
		sbSql1.append(batchID);
		sbSql1.append("'");
		DataSet stbInfo1 = qp.getSqlDataSet(sbSql1.toString()); // Dataset for STB's already associated to the batch
		Logger.logInfo("STBs associated already to Batch:");
		stbInfo1.showData();
		if(stbInfo1.getRowCount()>0)
		{
		String alreadyAssocSTB[] = new String [stbInfo1.getRowCount()];
		for(int j=0;j<stbInfo1.getRowCount();j++){
			alreadyAssocSTB[j] = stbInfo1.getString(j,"u_stbid");
			}
		ArrayList<String> allSTB1 = new ArrayList<String>(Arrays.asList(stbID)); //all STB from one line for each pallet
		ArrayList<String> associatedSTB = new ArrayList<String>(Arrays.asList(alreadyAssocSTB)); //STB IDs already associated to the batch
		allSTB1.removeAll(associatedSTB); // extracting STB's that are not associated to the Batch yet
		StringBuilder sbSTB1 = new StringBuilder();
		for(String s:allSTB1){
			sbSTB1.append(s).append(";");// semicolon separated STB ID's not present in Batch
		}


		if(sbSTB1 != null && sbSTB1.length() != 0) // if statement add by R. AHMED (Mantis 0021345)
		{
			sbSTB1.deleteCharAt(sbSTB1.length()-1); // all the unique STB's semicolon separated
			Logger.logInfo("sbSTB1:"+ sbSTB1.toString());
			PropertyList plSTBtoBatch = new PropertyList();
			plSTBtoBatch.setProperty("sdcid","SDISTB");
			plSTBtoBatch.setProperty("u_sdcid","Batch");
			plSTBtoBatch.setProperty("copies",new StringBuffer("").append(allSTB1.size()).toString());
			plSTBtoBatch.setProperty("u_keyid1",batchID);
			plSTBtoBatch.setProperty("u_stbid",sbSTB1.toString());
			ap.processAction(AddSDI.ID,AddSDI.VERSION,plSTBtoBatch); // Add the STB to Batch in the SDISTB SDC
		}else{
			Logger.logInfo("There is no STB to add.");
		}

		}
		else
		{
			ArrayList<String> allSTB1 = new ArrayList<String>(Arrays.asList(stbID)); //all STB from one line for each pallet
			StringBuilder sbSTB1 = new StringBuilder();
			for(String s:allSTB1){
				sbSTB1.append(s).append(";");// semicolon separated STB ID's not present in Batch
			}
			//sbSTB1.deleteCharAt(sbSTB.length()-1); // all the unique STB's semicolon separated
			PropertyList plSTBtoBatch = new PropertyList();
			plSTBtoBatch.setProperty("sdcid","SDISTB");
			plSTBtoBatch.setProperty("u_sdcid","Batch");
			plSTBtoBatch.setProperty("copies",new StringBuffer("").append(allSTB1.size()).toString());
			plSTBtoBatch.setProperty("u_keyid1",batchID);
			plSTBtoBatch.setProperty("u_stbid",sbSTB1.toString());
			ap.processAction(AddSDI.ID,AddSDI.VERSION,plSTBtoBatch); // Add the STB to Batch in the SDISTB SDC

		}
		//association of STB IDs to Batch - end (mantis 20870)
	}

	/**
	 * Get Sample link to the new Pallet with Analysis "Check Weight" and parameter "Weight"
	 * @return
	 * @throws SapphireException
	 */
	private DataSet getSampleAnalysisCheckWeight() throws SapphireException{
		Logger.logInfo("ImportPalletTekdan", "Procedure getSampleAnalysisCheckWeight Begin...");

		StringBuffer sbSQL=new StringBuffer("SELECT s_sample.u_palletid, sdidataitem.keyid1, sdidataitem.paramlistid , sdidataitem.paramlistversionid, ")
		.append("sdidataitem.variantid, sdidataitem.dataset,sdidataitem.paramid, sdidataitem.paramtype, sdidataitem.replicateid , sdidataitem.enteredtext ")
		.append("FROM s_sample ")
		.append("JOIN sdidata ON sdidata.sdcid='Sample' AND s_sample.s_sampleid=sdidata.keyid1 AND sdidata.paramlistid='Check Weight' ")
		.append("JOIN sdidataitem ON sdidata.sdcid=sdidataitem.sdcid AND sdidata.keyid1=sdidataitem.keyid1 ")
		.append("AND sdidata.paramlistid=sdidataitem.paramlistid AND sdidata.paramlistversionid=sdidataitem.paramlistversionid ")
		.append("AND sdidata.variantid=sdidataitem.variantid AND sdidata.dataset=sdidataitem.dataset ")
		.append("AND sdidataitem.paramid='Weight' ")
		.append("WHERE s_sample.u_palletid in ('").append(dsAddPallet.getColumnValues("u_palletid",";").replaceAll(";","','")).append("') ");

		DataSet dsSampleAnalysis=qp.getSqlDataSet(sbSQL.toString());
		Logger.logInfo("****CUSTOM INFO : DataSet dsSampleAnalysis");
		dsSampleAnalysis.showData();

		Logger.logInfo("ImportPalletTekdan", "Procedure getSampleAnalysisCheckWeight End...");
		return dsSampleAnalysis;
	}

	/**
	 * Transforms a File date into a date corresponding to the Batch Site Timezone.
	 * @param tzBatchTimeZone Batch Site Timezone
	 * @param sDateDay File Date (Format YYYYMMDD)
	 * @param sDateTime File Hour (Format HHMMSSS)
	 * @return String corresponding to the date for Batch Site Timezone
	 * @throws Exception
	 */
	private String getLocalDate(TimeZone tzBatchTimeZone, String sDateDay, String sDateTime) throws Exception{

		Logger.logInfo("ImportPalletTekdan", "Procedure getLocalDate Start...");

		if( sDateDay.equals("") )
			return "";
		if( sDateTime.equals("") )
			sDateTime = "000000";

		int iYear = (new Integer(sDateDay.substring(0, 4))).intValue();
		int iMonth = (new Integer(sDateDay.substring(4, 6))).intValue()-1;
		int iDay = (new Integer(sDateDay.substring(6, 8))).intValue();
		int iHours = (new Integer(sDateTime.substring(0, 2))).intValue();
		int iMinutes = (new Integer(sDateTime.substring(2, 4))).intValue();
		int iSeconds = (new Integer(sDateTime.substring(4, 6))).intValue();
		int iMilSeconds = 0;

		Calendar gc = new GregorianCalendar(tzBatchTimeZone);
		gc.set(Calendar.YEAR, iYear);
		gc.set(Calendar.MONTH, iMonth);
		gc.set(Calendar.DAY_OF_MONTH, iDay);
		gc.set(Calendar.HOUR_OF_DAY, iHours);
		gc.set(Calendar.MINUTE, iMinutes);
		gc.set(Calendar.SECOND, iSeconds);
		gc.set(Calendar.MILLISECOND, iMilSeconds);
		//Add by FR ticket 0003894:
		int offsetDepart=tzBatchTimeZone.getOffset(gc.getTimeInMillis());
		Logger.logDebug("ImportPalletTekdan",new StringBuffer("*****CUSTOM INFO offsetDepart ").append(offsetDepart).toString());
		//END  by FR ticket 0003894:
		gc.setTimeZone(TimeZone.getDefault());

		DataSet dsLocalDate = new DataSet();
		dsLocalDate.addColumn("localdate", DataSet.DATE);
		dsLocalDate.addRow();
		dsLocalDate.setDate(0, "localdate", gc);

		dsLocalDate.setDateDisplayFormat("localdate", DateFormat.getDateTimeInstance(DateFormat.LONG, DateFormat.MEDIUM));
		Logger.logInfo("ImportPalletTekdan",new StringBuffer("Local Date = " ).append(dsLocalDate.getValue(0, "localdate")).toString());

		Logger.logInfo("ImportPalletTekdan", "Procedure getLocalDate End...");
		return dsLocalDate.getValue(0, "localdate");

	}


	/**
     * Move a file from source to destination
     * @param fFileSource : source file
     * @param fDestinationDirectory : folder destination
     * @param withprefix : use prefixe
     * @return file destination
     */
    private File movefile(File fFileSource,File fDestinationDirectory, boolean withprefix) throws SapphireException{
    	Logger.logInfo("ImportPalletTekdan", "Procedure movefile Start...");
        String sPrefix = "";

        if(withprefix){
            Date dt = new Date();
            SimpleDateFormat fmt = new SimpleDateFormat("yyyyMMddHHmmss");
            sPrefix=new StringBuffer("").append(fmt.format(dt)).append("_").toString();
        }

        File FileDest = new File(new StringBuffer(fDestinationDirectory.getAbsolutePath()).append(File.separator).append(sPrefix).append(fFileSource.getName()).toString());

        if(FileDest.exists() && !FileDest.equals(fFileSource))
            FileDest.delete();

        fFileSource.renameTo(FileDest);
        Logger.logInfo("ImportPalletTekdan", "Procedure movefile End...");
        return FileDest;
    }

    /**
     * A file named  BAMBOO_CREATE_SSCC_YYYYMMDDHHMMSS.LOG will be generated in the subdirectory "logs" if an error has been encountered
     * @param sCurrentFileName
     * @throws Exception
     */
    private void manageError(String sCurrentFileName) throws Exception{
    	Logger.logInfo("ImportPalletTekdan", "Procedure manageError Start...");
    	String sPlantNbs="";
    	HashMap<String,String> hmFilter=new HashMap<String,String>();
    	hmFilter.put("error","Y");
    	DataSet dsFileError=dsFileInfo.getFilteredDataSet(hmFilter);
    	Logger.logInfo("ImportPalletTekdan", "dsFileError...");
    	dsFileError.showData();
    	if(dsFileError.getRowCount()>0){

    		//StringBuffer sbInfoToLog=new StringBuffer();
    		sbInfoToLog.append("FILE : ").append(sCurrentFileName).append("\n");
    		for(int i=0;i<dsFileError.getRowCount();i++){
    			sbInfoToLog.append("Error type \"").append(dsFileInfo.getValue(i, "errortype","")).append("\" at line \"").append(dsFileError.getValue(i,"errorline")).append("\" : ").append(dsFileError.getValue(i,"errormsg")).append("\n");
    			sbErrorLines.append(dsFileError.getValue(i,"line","")).append("\n");


    		}

    		sPlantNbs=OpalUtil.getUniqueValues(dsFileError.getColumnValues("plantnb", ";"), ";");

    		Logger.logInfo("ImportPalletTekdan",new StringBuffer("******CUSTOM INFO: sbInfoToLog : ").append(sbInfoToLog).toString());
    		Logger.logInfo("ImportPalletTekdan",new StringBuffer("******CUSTOM INFO: sbErrorLines : ").append(sbErrorLines).toString());
    		Date dt = new Date();
            // Mantis 29053 - Modified by CB
    		SimpleDateFormat fmt = new SimpleDateFormat("yyyyMMddHHmmssSSS");
            String sLogFileName=new StringBuffer("BAMBOO_CREATED_SSCC_").append(fmt.format(dt)).append(".log").toString();
            String sLogFullPath = new StringBuffer(sDirectory).append(File.separator).append("LOGS").append(File.separator).append(sLogFileName).toString();


            String sErrorFileName=new StringBuffer("BAMBOO_ERROR_SSCC_").append(fmt.format(dt)).append(".txt").toString();
            String sErrorFullPath = new StringBuffer(sDirectory).append(File.separator).append("ERRORS").append(File.separator).append(sErrorFileName).toString();



            fwErrorFileWriter = new FileWriter(new File(sErrorFullPath), true);
    		bwErrorBufferWriter = new BufferedWriter(fwErrorFileWriter);
    		bwErrorBufferWriter.write(sbErrorLines.toString());

    		fwLogFileWriter = new FileWriter(new File(sLogFullPath));
    		bwLogBufferWriter = new BufferedWriter(fwLogFileWriter);
    		bwLogBufferWriter.write(sbInfoToLog.toString());


    		bwErrorBufferWriter.close();
    		fwErrorFileWriter.close();
    		bwLogBufferWriter.close();
    		fwLogFileWriter.close();

    		StringBuffer sbMessage = new StringBuffer();
    		sbMessage.append("BAMBOO Key Users,\n");
    		sbMessage.append("Please find enclosed the log and the TXT file containing the errors encountered during Pallet integration from Tekdan.\n");
    		sbMessage.append("Best Regards,\n");
    		sbMessage.append("BAMBOO Team");

    		StringBuffer sbEmailAttachment = new StringBuffer();
    		sbEmailAttachment.append(sLogFullPath).append(";").append(sErrorFullPath);

    		DataSet dsEmailInfo = getEmailInfo(sPlantNbs);
    		dsEmailInfo.sort("departmentid");
    		@SuppressWarnings("unchecked")
    		ArrayList<DataSet> alEmailInfo = dsEmailInfo.getGroupedDataSets("departmentid");

    		for(int i=0; i<alEmailInfo.size(); i++){

    			StringBuffer sbObject = new StringBuffer();
    			sbObject.append("BAMBOO: Anomalies in Pallet integration from Tekdan / ").append(dsEmailInfo.getString(0, "departmentdesc"));

    			DataSet alOneEmailInfo = (DataSet) alEmailInfo.get(i);

    			Logger.logDebug("ImportPalletTekdan", new StringBuffer("address: ").append(alOneEmailInfo.getColumnValues("mail", ";")).toString());
    			Logger.logDebug("ImportPalletTekdan", new StringBuffer("from: ").append(sEmailLogFrom).toString());
    			Logger.logDebug("ImportPalletTekdan", new StringBuffer("message: ").append(sbMessage.toString()).toString());
    			Logger.logDebug("ImportPalletTekdan", new StringBuffer("subject: ").append(sbObject.toString()).toString());
    			Logger.logDebug("ImportPalletTekdan", new StringBuffer("filename: ").append(sbEmailAttachment.toString()).toString());


    			ActionBlock sendMail = new ActionBlock();
    			sendMail.setAction("sendMail", "SendMail", "1");
    			sendMail.setActionProperty("sendMail", "address", alOneEmailInfo.getColumnValues("mail", ";"));
    			sendMail.setActionProperty("sendMail", "from", sEmailLogFrom);
    			sendMail.setActionProperty("sendMail", "message", sbMessage.toString());
    			sendMail.setActionProperty("sendMail", "subject", sbObject.toString());
    			sendMail.setActionProperty("sendMail", "filename", sbEmailAttachment.toString());


    			ap.processActionBlock(sendMail, true);

    		}

    	}
    	Logger.logInfo("ImportPalletTekdan", "Procedure manageError End...");
    }

	private void manageError2(String sCurrentFileName) throws Exception{
		Logger.logInfo("ImportPalletTekdan", "Procedure manageError Start...");
		HashMap<String,String> hmFilter=new HashMap<String,String>();
		hmFilter.put("error","Y");
		DataSet dsFileError=dsFileInfo.getFilteredDataSet(hmFilter);
		Logger.logInfo("ImportPalletTekdan", "dsFileError...");
		dsFileError.showData();
		if(dsFileError.getRowCount()>0){
			//StringBuffer sbInfoToLog=new StringBuffer();
			sbInfoToLog.append("FILE : ").append(sCurrentFileName).append("\n");
			for(int i=0;i<dsFileError.getRowCount();i++){
				sbInfoToLog.append("Error type \"").append(dsFileInfo.getValue(i, "errortype",""))
						.append("\" at line \"")
						.append(dsFileError.getValue(i,"errorline")).append("\" : ")
						.append(dsFileError.getValue(i,"errormsg")).append("\n");
				sbErrorLines.append(dsFileError.getValue(i,"line","")).append("\n");
			}
		}
		Logger.logInfo("ImportPalletTekdan", "Procedure manageError End...");
	}




    /**
	 * Return the list of email addresses for Batch Site to error email
	 * @return
	 * @throws Exception
	 */
	private DataSet getEmailInfo(String sPlants) throws Exception{

		Logger.logInfo("ImportPalletTekdan","Method getEmailLogTo Start");
		DataSet dsEmailInfo=new DataSet();
		String[] sPlantTab=StringUtil.split(sPlants,";");
		for(int i=0;i<sPlantTab.length;i++){

			StringBuffer sbSQL = new StringBuffer();
			sbSQL.append("SELECT address.email as mail, departmentid as departmentid, departmentdesc as departmentdesc ");
			sbSQL.append("FROM address, sdiaddress, department ");
			sbSQL.append("WHERE sdiaddress.sdcid = 'Department' ");
			sbSQL.append("AND sdiaddress.keyid1 = department.departmentid ");
			sbSQL.append("AND department.departmentid like ('%-").append(sPlantTab[i]).append("') ");
			sbSQL.append("AND sdiaddress.addressid = address.addressid ");
			sbSQL.append("AND sdiaddress.addresstype = address.addresstype ");
			sbSQL.append("AND address.addresstype = 'Support' ");
			sbSQL.append("AND address.email is not null ");
			DataSet dsEmailInfoTmp = qp.getSqlDataSet(sbSQL.toString());

			for(int j=0;j<dsEmailInfoTmp.getRowCount();j++){
				dsEmailInfo.copyRow(dsEmailInfoTmp,j,1);
			}
		}
		if( Logger.isDebugEnabled() ){
			Logger.logInfo("ImportPalletTekdan","dsEmailInfo:");
			dsEmailInfo.showData();
		}
		Logger.logInfo("ImportPalletTekdan","Method getEmailLogTo End");
		return dsEmailInfo;


	}
}