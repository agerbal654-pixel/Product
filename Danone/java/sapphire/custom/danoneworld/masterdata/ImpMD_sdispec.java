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

public class ImpMD_sdispec extends BaseAction {

	private QueryProcessor qp = null;
	private ActionProcessor ap = null;
	private String sImportId = "";
	private String sTableName = "sdispec";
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
		int noSpecId = -1;
		int noSpecVersionId = -1;
		for(int i=0; i<alColumnNames.length; i++){
			if( alColumnNames[i].equalsIgnoreCase("sdcid") )
				noSDCId = i;
			if( alColumnNames[i].equalsIgnoreCase("keyid1") )
				noKeyid1 = i;
			if( alColumnNames[i].equalsIgnoreCase("specid") )
				noSpecId = i;
			if( alColumnNames[i].equalsIgnoreCase("specversionid") )
				noSpecVersionId = i;
		}
		if( noSDCId == -1 || noKeyid1 == -1 || noSpecId == -1 || noSpecVersionId == -1 ){
			Logger.logError((new StringBuffer("Column SDCID, KEYID1, SPECID or SPECVERSONID not found")).toString());
			throw new SapphireException((new StringBuffer("Column SDCID, KEYID1, SPECID or SPECVERSONID not found")).toString());
		}

		while( (sLine = brUploadFile.readLine()) != null){

			iNoLine++;

			Logger.logDebug((new StringBuffer("sLine ").append(iNoLine).append(" = ").append(sLine)).toString());

			String [] alColumnValues = StringUtil.split(sLine, ";");

			String sLinkSDCId = alColumnValues[noSDCId];
			String sLinkKeyid1 = alColumnValues[noKeyid1];
			String sLinkSpecId = alColumnValues[noSpecId];
			String sLinkSpecVersionId = alColumnValues[noSpecVersionId];

			if( alColumnValues.length != iNoColumns){
				Logger.logError((new StringBuffer("Number of fields incorrect at line ").append(iNoLine)).toString());
				throw new SapphireException((new StringBuffer("Number of fields incorrect at line ").append(iNoLine)).toString());
			}

			//Get Sapphire Keyid1
			String sLinkSapphireId = getSapphireKeyid(sLinkSDCId, sLinkKeyid1);

			//Get Sapphire Spec Keyid1
			String sLinkSapphireSpecId = getSapphireSpecId(sLinkSpecId, sLinkSpecVersionId);

			ActionBlock ab = new ActionBlock();
			ab.setAction("insertItem", "AddSDISpec", "1");
			ab.setActionProperty("insertItem", "sdcid", sLinkSDCId);
			ab.setActionProperty("insertItem", "keyid1", sLinkSapphireId);
			ab.setActionProperty("insertItem", "specid", sLinkSapphireSpecId);
			ab.setActionProperty("insertItem", "specversionid", sLinkSpecVersionId);
			ab.setAction("addUploadMD", "AddSDI", "1");
			ab.setActionProperty("addUploadMD", "sdcid", "UploadMD");
			ab.setActionProperty("addUploadMD", "importid", sImportId);
			ab.setActionProperty("addUploadMD", "tableid", sTableName);
			ab.setActionProperty("addUploadMD", "sapphirekeyid1", sLinkSDCId); //Used to store SDCId
			ab.setActionProperty("addUploadMD", "sapphirekeyid2", sLinkSapphireId); //Used to store Sapphire Keyid 1
			ab.setActionProperty("addUploadMD", "excelkeyid1", sLinkSapphireSpecId); //Used to store Sapphire Spec Id
			ab.setActionProperty("addUploadMD", "excelkeyid2", sLinkSpecVersionId); //Used to store Sapphire Spec version Id
			ap.processActionBlock(ab);

		}

	}

	protected String getSapphireKeyid(String sLinkSDCId, String sLinkKeyid1) throws Exception{

		String sSapphireKeyid = "";

		//Check if keyid1 exists in database
		StringBuffer sbSql = new StringBuffer();
		if( sLinkSDCId.equals("Product") )
			sbSql.append("SELECT s_productid AS sapphirekeyid1 ")
			.append("FROM s_product ")
			.append("WHERE s_productid = '").append(sLinkKeyid1).append("' ");
		if( sLinkSDCId.equals("SamplePoint") )
			sbSql.append("SELECT s_samplepointid AS sapphirekeyid1 ")
		    .append("FROM s_samplepoint ")
			.append("WHERE s_samplepointid = '").append(sLinkKeyid1).append("' ");
		DataSet dsSapphireId = qp.getSqlDataSet(sbSql.toString());
		Logger.logInfo("***** CUST_INFO: dsSapphireId =");
		dsSapphireId.showData();

		if( dsSapphireId.getRowCount() == 0 ){

			//The keyid1 doesn't exist.
			//Get Sapphire keyid1 from the excel keyid1
			sbSql = new StringBuffer();
			sbSql.append("SELECT sapphirekeyid1 AS sapphirekeyid1 ")
			.append("FROM u_uploadmd ");
			if( sLinkSDCId.equals("Product") )
				sbSql.append("WHERE tableid = 's_product' ");
			if( sLinkSDCId.equals("SamplePoint") )
				sbSql.append("WHERE tableid = 's_samplepoint' ");
			sbSql.append("AND excelkeyid1 = '").append(sLinkKeyid1).append("' " )
			.append("AND importid = '").append(sImportId).append("' ");
			dsSapphireId = qp.getSqlDataSet(sbSql.toString());
			Logger.logInfo("***** CUST_INFO: dsSapphireId =");
			dsSapphireId.showData();

		}

		if( dsSapphireId.getRowCount() !=1 ){
			Logger.logError((new StringBuffer("Failed to find Sapphire Id in UPLOADMD table!")).toString());
			throw new SapphireException((new StringBuffer("Failed to find Sapphire Id in UPLOADMD table!")).toString());
		}

		sSapphireKeyid = dsSapphireId.getString(0, "sapphirekeyid1", "");
		return sSapphireKeyid;

	}

	protected String getSapphireSpecId(String sLinkSpecId, String sLinkSpecVersionId) throws Exception{

		String sSapphireSpecId = "";

		//Check if Spec Id exists in database
		StringBuffer sbSql = new StringBuffer();
		sbSql.append("SELECT specid AS sapphirekeyid1, specversionid AS sapphirekeyid2 ")
		.append("FROM spec ")
		.append("WHERE specid = '").append(sLinkSpecId).append("' ")
		.append("AND specversionid = '").append(sLinkSpecVersionId).append("' ");
		DataSet dsSapphireSpecId = qp.getSqlDataSet(sbSql.toString());
		Logger.logInfo("***** CUST_INFO: dsSapphireSpecId =");
		dsSapphireSpecId.showData();

		if( dsSapphireSpecId.getRowCount() == 0 ){

			//Spec doesn't exist.
			//Get Specid from the excel specid
			sbSql = new StringBuffer();
			sbSql.append("SELECT sapphirekeyid1 AS sapphirekeyid1, sapphirekeyid2 AS sapphirekeyid2 ")
			.append("FROM u_uploadmd ")
			.append("WHERE tableid = 'spec' ")
			.append("AND excelkeyid1 = '").append(sLinkSpecId).append("' " )
			.append("AND excelkeyid2 = '").append(sLinkSpecVersionId).append("' " )
			.append("AND importid = '").append(sImportId).append("' ");
			dsSapphireSpecId = qp.getSqlDataSet(sbSql.toString());
			Logger.logInfo("***** CUST_INFO: dsSapphireSpecId =");
			dsSapphireSpecId.showData();

		}

		if( dsSapphireSpecId.getRowCount() !=1 ){
			Logger.logError((new StringBuffer("Failed to find Spec Id!")).toString());
			throw new SapphireException((new StringBuffer("Failed to find Spec Id!")).toString());
		}

		sSapphireSpecId = dsSapphireSpecId.getString(0, "sapphirekeyid1", "");
		return sSapphireSpecId;

	}

}