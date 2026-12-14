package sapphire.custom.danoneworld.masterdata;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.StringUtil;
import sapphire.xml.PropertyList;

public class ImpMD_sdiaddress extends BaseAction {

	private QueryProcessor qp = null;
	private ActionProcessor ap = null;
	private String sImportId = "";
	private String sTableName = "sdiaddress";
	FileReader frUploadFile = null;
	BufferedReader brUploadFile = null;

	public void processAction(PropertyList props) throws SapphireException{

		Logger.logInfo("ImportMD_sdiadress", "START...");

		try{

			//Open Connexions
			qp = this.getQueryProcessor();
			ap = this.getActionProcessor();

			//Get input properties
			String sFullFileName = props.getProperty("fullfilename");
			sImportId = props.getProperty("importid");

			File fUploadFile = new File(sFullFileName);

			if( !fUploadFile.isFile() ){
				Logger.logError((new StringBuffer(sFullFileName).append(" is not found")).toString());
				throw new SapphireException((new StringBuffer(sFullFileName).append(" is not found")).toString());
			}

			//Open File
			FileReader frUploadFile = new FileReader(sFullFileName);
			BufferedReader brUploadFile = new BufferedReader(frUploadFile);

			readFile(brUploadFile);

		}
		catch (IOException e){
			Logger.logError((new StringBuffer("IOException - ").append(e.getMessage())).toString());
			throw new SapphireException((new StringBuffer("IOException - ").append(e.getMessage())).toString());
		}
		catch (Exception e){
			Logger.logError((new StringBuffer("Exception - ").append(e.getMessage())).toString());
			throw new SapphireException((new StringBuffer("Exception - ").append(e.getMessage())).toString());
		}
		finally{
			try{
				if( frUploadFile != null )
					frUploadFile.close();
				if( brUploadFile != null )
					brUploadFile.close();
			}
			catch(IOException e){
				Logger.logError((new StringBuffer("IOException (2) - ").append(e.getMessage())).toString());
				throw new SapphireException((new StringBuffer("IOException (2) - ").append(e.getMessage())).toString());
			}
		}

	}

	protected void readFile(BufferedReader brUploadFile) throws Exception{

		Logger.logInfo("CUST_INFO: Function readFile start...");

		String sLine = brUploadFile.readLine();

		//Read first line
		String [] alColumnNames = StringUtil.split(sLine, ";");
		int iNoColumns = alColumnNames.length;
		int iNoLine = 0;

		//Find sdcid column
		int noSDCId = -1;
		int noKeyid1 = -1;
		int noAddressId = -1;
		int noAddressType = -1;
		int noAddressFct = -1;
		for(int i=0; i<alColumnNames.length; i++){
			if( alColumnNames[i].equalsIgnoreCase("sdcid") )
				noSDCId = i;
			if( alColumnNames[i].equalsIgnoreCase("keyid1") )
				noKeyid1 = i;
			if( alColumnNames[i].equalsIgnoreCase("addressid") )
				noAddressId = i;
			if( alColumnNames[i].equalsIgnoreCase("addresstype") )
				noAddressType = i;
			if( alColumnNames[i].equalsIgnoreCase("contactfunction") )
				noAddressFct = i;

		}
		if( noSDCId == -1 || noKeyid1 == -1 || noAddressId == -1 || noAddressType == -1 || noAddressFct == -1 ){
			Logger.logError((new StringBuffer("Column SDCID, KEYID1, ADDRESSID, ADDRESSTYPE or CONTACTFONCTION not found")).toString());
			throw new SapphireException((new StringBuffer("Column SDCID, KEYID1, ADDRESSID, ADDRESSTYPE or CONTACTFONCTION not found")).toString());
		}

		while( (sLine = brUploadFile.readLine()) != null){

			iNoLine++;

			Logger.logDebug((new StringBuffer("sLine ").append(iNoLine).append(" = ").append(sLine)).toString());

			String [] alColumnValues = StringUtil.split(sLine, ";");

			String sLinkSDCId = alColumnValues[noSDCId];
			String sLinkKeyid1 = alColumnValues[noKeyid1];
			String sLinkAddressId = alColumnValues[noAddressId];
			String sLinkAddressType = alColumnValues[noAddressType];
			String sLinkAddressFct = alColumnValues[noAddressFct];

			if( alColumnValues.length != iNoColumns){
				Logger.logError((new StringBuffer("Number of fields incorrect at line ").append(iNoLine)).toString());
				throw new SapphireException((new StringBuffer("Number of fields incorrect at line ").append(iNoLine)).toString());
			}

			//Get Sapphire Keyid1
			String sLinkSapphireId = getSapphireKeyid(sLinkSDCId, sLinkKeyid1);

			ActionBlock ab = new ActionBlock();
			ab.setAction("insertItem", "AddSDIAddress", "1");
			ab.setActionProperty("insertItem", "sdcid", sLinkSDCId);
			ab.setActionProperty("insertItem", "keyid1", sLinkSapphireId);
			ab.setActionProperty("insertItem", "addressid", sLinkAddressId);
			ab.setActionProperty("insertItem", "addresstype", sLinkAddressType);
			ab.setActionProperty("insertItem", "contactfunction", sLinkAddressFct);
			ab.setAction("addUploadMD", "AddSDI", "1");
			ab.setActionProperty("addUploadMD", "sdcid", "UploadMD");
			ab.setActionProperty("addUploadMD", "importid", sImportId);
			ab.setActionProperty("addUploadMD", "tableid", sTableName);
			ab.setActionProperty("addUploadMD", "sapphirekeyid1", sLinkSDCId); //Used to store SDCId
			ab.setActionProperty("addUploadMD", "sapphirekeyid2", sLinkKeyid1); //Used to store Sapphire Keyid 1
			ab.setActionProperty("addUploadMD", "excelkeyid1", alColumnValues[noAddressId]); //Used to store Address Id

			ap.processActionBlock(ab);

		}

	}

	protected String getSapphireKeyid(String sLinkSDCId, String sLinkKeyid1) throws Exception{

		String sSapphireKeyid = "";

		//Check if keyid1 exists in database
		StringBuffer sbSql = new StringBuffer();
		if( sLinkSDCId.equals("SupplierSite") )
			sbSql.append("SELECT u_suppliersiteid AS sapphirekeyid1 ")
			.append("FROM u_suppliersite ")
			.append("WHERE u_suppliersiteid = '").append(sLinkKeyid1).append("' ");
		if( sLinkSDCId.equals("User") )
			sbSql.append("SELECT sysuserid AS sapphirekeyid1 ")
		    .append("FROM sysuser ")
			.append("WHERE sysuserid = '").append(sLinkKeyid1).append("' ");
		if( sLinkSDCId.equals("Department") )
			sbSql.append("SELECT departmentid AS sapphirekeyid1 ")
		    .append("FROM department ")
			.append("WHERE departmentid = '").append(sLinkKeyid1).append("' ");
		DataSet dsSapphireId = qp.getSqlDataSet(sbSql.toString());
		Logger.logInfo("***** CUST_INFO: dsSapphireId =");
		dsSapphireId.showData();

		if( dsSapphireId.getRowCount() == 0 ){

			//The keyid1 doesn't exist.
			//Get Sapphire keyid1 from the excel keyid1
			sbSql = new StringBuffer();
			sbSql.append("SELECT sapphirekeyid1 AS sapphirekeyid1 ")
			.append("FROM u_uploadmd ");
			if( sLinkSDCId.equals("SupplierSite") )
				sbSql.append("WHERE tableid = 'u_suppliersite' ");
			if( sLinkSDCId.equals("User") )
				sbSql.append("WHERE tableid = 'sysuser' ");
			if( sLinkSDCId.equals("Department") )
				sbSql.append("WHERE tableid = 'department' ");
			sbSql.append("AND excelkeyid1 = '").append(sLinkKeyid1).append("' " )
			.append("AND importid = '").append(sImportId).append("' ");
			dsSapphireId = qp.getSqlDataSet(sbSql.toString());
			Logger.logInfo("***** CUST_INFO: dsSapphireId =");
			dsSapphireId.showData();

		}

		if( dsSapphireId.getRowCount() !=1 ){
			Logger.logError((new StringBuffer("Failed to find Sapphire Id!")).toString());
			throw new SapphireException((new StringBuffer("Failed to find Sapphire Id!")).toString());
		}

		sSapphireKeyid = dsSapphireId.getString(0, "sapphirekeyid1", "");
		return sSapphireKeyid;

	}

}