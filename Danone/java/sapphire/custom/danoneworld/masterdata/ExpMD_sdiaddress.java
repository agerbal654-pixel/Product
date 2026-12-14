package sapphire.custom.danoneworld.masterdata;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Locale;

import sapphire.SapphireException;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class ExpMD_sdiaddress extends BaseAction {

	private QueryProcessor qp = null;
	private String sImportId = "";
	private String sTableName = "";
	FileWriter fwUploadFile = null;
	BufferedWriter bwUploadFile = null;
	String sKeyid1Name = "";

	public void processAction(PropertyList props) throws SapphireException{

		Logger.logInfo("UPLOADMD", "Action ExpMD_sdispec start...");

		try{

			//Open Connexions
			qp = this.getQueryProcessor();

			//Get input properties
			String sPathName = props.getProperty("pathname");
			sImportId = props.getProperty("importid");
			sTableName = props.getProperty("tablename");
			File fUploadFile = new File(sPathName);

			if( !fUploadFile.isDirectory() ){
				Logger.logError((new StringBuffer(sPathName).append(" is not a directory")).toString());
				throw new SapphireException((new StringBuffer(sPathName).append(" is not a directory")).toString());
			}

			String sFullFileName = (new StringBuffer(sPathName).append(File.separator).append(sTableName).append(".csv")).toString();

			//Open File
			fwUploadFile = new FileWriter(sFullFileName);
			bwUploadFile = new BufferedWriter(fwUploadFile);

			//Write first line with columns name
			writeFirstLine();

			//Write Data
			writeData();

		}
		catch (IOException e){
			Logger.logError((new StringBuffer("IOException - ").append(e.getMessage())).toString());
			setError((new StringBuffer("IOException - ").append(e.getMessage())).toString());
			throw new SapphireException((new StringBuffer("IOException - ").append(e.getMessage())).toString());
		}
		catch (Exception e){
			Logger.logError((new StringBuffer("Exception - ").append(e.getMessage())).toString());
			setError((new StringBuffer("Exception - ").append(e.getMessage())).toString());
			throw new SapphireException((new StringBuffer("Exception - ").append(e.getMessage())).toString());
		}
		finally{
			try{
				if( fwUploadFile != null )
					fwUploadFile.close();
				if( bwUploadFile != null )
					bwUploadFile.close();
			}
			catch(IOException e){
				Logger.logError((new StringBuffer("IOException (2) - ").append(e.getMessage())).toString());
				setError((new StringBuffer("IOException (2) - ").append(e.getMessage())).toString());
				throw new SapphireException((new StringBuffer("IOException (2) - ").append(e.getMessage())).toString());
			}
		}

	}

	protected void writeFirstLine() throws Exception{

		Logger.logInfo("UPLOADMD", "Function writeFirstLine start...");

		StringBuffer sbFristline = new StringBuffer("SDCID;KEYID1;KEYID2;KEYID3;ADDRESSID;ADDRESSTYPE;CONTACTFUNCTION;USERSEQUENCE;AUDITSEQUENCE;AUDITDEFERFLAG;")
		.append("CREATEDT;CREATEBY;CREATETOOL;FUNCTIONDT");

		fwUploadFile.write(sbFristline.toString());
		fwUploadFile.write("\n");

	}

	protected void writeData() throws Exception{

		Logger.logInfo("UPLOADMD", "Function writeData start...");

		DataSet dsSDISpecUpload = qp.getSqlDataSet(
				(new StringBuffer("SELECT * ")
				.append("FROM u_uploadmd ")
				.append("WHERE importid = '").append(sImportId).append("' ")
				.append("AND tableid = 'sdiaddress' ")).toString());
		Logger.logInfo("UPLOADMD", "dsSDISpecUpload:");
		dsSDISpecUpload.setLocale(new Locale("en"));
		dsSDISpecUpload.showData();

		DataSet dsSDIAddress = qp.getSqlDataSet(
				(new StringBuffer("SELECT * ")
				.append("FROM sdiaddress ")
				.append("WHERE 1=2 ")).toString());
		Logger.logInfo("UPLOADMD", "dsSDIAddress:");
		dsSDIAddress.setLocale(new Locale("en"));
		dsSDIAddress.showData();

		for(int i=0; i<dsSDISpecUpload.getRowCount(); i++){

			//String sExcelKeyId = getExcelKeyid(dsSDISpecUpload.getString(i, "sapphirekeyid1", ""), dsSDISpecUpload.getString(i, "sapphirekeyid2", ""));
			String sExcelKeyId = dsSDISpecUpload.getString(i, "sapphirekeyid2", "");
			if (checkSapphireKeyid(dsSDISpecUpload.getString(i, "sapphirekeyid1", ""), sExcelKeyId)){
				dsSDIAddress.addRow();
				dsSDIAddress.setString(i, "keyid1", sExcelKeyId);
				dsSDIAddress.setString(i, "sdcid", dsSDISpecUpload.getString(i, "sapphirekeyid1", ""));
				dsSDIAddress.setString(i, "addressid", dsSDISpecUpload.getString(i, "excelkeyid1", ""));
				dsSDIAddress.setString(i, "addresstype", "Contact");
				dsSDIAddress.setString(i, "contactfunction", "Standard");

				StringBuffer sbLine = new StringBuffer();
				for(int j=0;j<dsSDIAddress.getColumnCount(); j++)
					sbLine.append(";").append(dsSDIAddress.getString(i, dsSDIAddress.getColumnId(j), ""));

				fwUploadFile.write(sbLine.toString().substring(1));
				fwUploadFile.write("\n");
			}
		}

	}

	//The function is no longer used because it does not give the right information
	protected String getExcelKeyid(String sSDCId, String sSapphireId) throws Exception{

		Logger.logInfo("UPLOADMD", "Function getExcelKeyid start...");

		StringBuffer sbSql = new StringBuffer();
		sbSql.append("SELECT excelkeyid1 AS excelkeyid1 FROM u_uploadmd WHERE ");
		if( sSDCId.equalsIgnoreCase("User") )
			sbSql.append("tableid = 'sysuser' ");
		if( sSDCId.equalsIgnoreCase("SupplierSite") )
			sbSql.append("tableid = 'u_suppliersite' ");
		if( sSDCId.equalsIgnoreCase("Department") )
			sbSql.append("tableid = 'department' ");
		sbSql.append("AND sapphirekeyid1 = '").append(sSapphireId).append("' ");
		DataSet dsExcelKeyid = qp.getSqlDataSet(sbSql.toString());
		Logger.logInfo("UPLOADMD", "dsExcelKeyid:");
		dsExcelKeyid.showData();

		if( dsExcelKeyid.getRowCount() != 1){
			StringBuffer sbMessage = (new StringBuffer("Excel Id not found for Sapphire Id")).append(sSapphireId);
			setError(sbMessage.toString());
			throw new SapphireException(sbMessage.toString());
		}

		return dsExcelKeyid.getString(0, "excelkeyid1", "");

	}

	protected boolean checkSapphireKeyid(String sSDCId, String sSapphireId) throws Exception{

		Logger.logInfo("UPLOADMD", "Function checkSapphireKeyid start...");

		StringBuffer sbSql = new StringBuffer();
		sbSql.append("SELECT sapphirekeyid1 AS sapphirekeyid1 FROM u_uploadmd WHERE ");
		if( sSDCId.equalsIgnoreCase("User") )
			sbSql.append("tableid = 'sysuser' ");
		if( sSDCId.equalsIgnoreCase("SupplierSite") )
			sbSql.append("tableid = 'u_suppliersite' ");
		if( sSDCId.equalsIgnoreCase("Department") )
			sbSql.append("tableid = 'department' ");
		sbSql.append("AND excelkeyid1 = '").append(sSapphireId).append("' ");
		DataSet dsExcelKeyid = qp.getSqlDataSet(sbSql.toString());
		Logger.logInfo("UPLOADMD", new StringBuffer("sapphirekeyid1 for excelkeyid1").append(sSapphireId).append(": "));
		dsExcelKeyid.showData();

		if( dsExcelKeyid.getRowCount() != 1){
			StringBuffer sbMessage = (new StringBuffer("Sapphire Id not found for Excel Id")).append(sSapphireId);
			setError(sbMessage.toString());
			throw new SapphireException(sbMessage.toString());
		}

		return true;

	}

}