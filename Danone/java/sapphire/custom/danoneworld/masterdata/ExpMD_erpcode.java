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

public class ExpMD_erpcode extends BaseAction {

	private QueryProcessor qp = null;
	private String sImportId = "";
	private String sTableName = "";
	FileWriter fwUploadFile = null;
	BufferedWriter bwUploadFile = null;
	String sKeyid1Name = "";

	public void processAction(PropertyList props) throws SapphireException{

		Logger.logInfo("UPLOADMD", "Action ExpMD_erpcode start...");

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

		StringBuffer sbFristline = new StringBuffer("U_ERPCODEID;ERPCODEDESC;USERSEQUENCE;AUDITSEQUENCE;AUDITDEFERFLAG;TRACELOGID;TEMPLATEFLAG;NOTES;")
		.append("CREATEDT;CREATEBY;CREATETOOL;MODDT;MODBY;MODTOOL;U_SDCID;U_KEYID1;U_KEYID2;U_KEYID3;U_DEPARTMENTID;U_ERPNUMBER;U_STATUS");

		fwUploadFile.write(sbFristline.toString());
		fwUploadFile.write("\n");

	}

	protected void writeData() throws Exception{

		Logger.logInfo("UPLOADMD", "Function writeData start...");

		DataSet dsERPCodeUpload = qp.getSqlDataSet(
				(new StringBuffer("SELECT * ")
				.append("FROM u_uploadmd ")
				.append("WHERE importid = '").append(sImportId).append("' ")
				.append("AND tableid = 'u_erpcode' ")).toString());
		Logger.logInfo("UPLOADMD", "dsERPCodeUpload:");
		dsERPCodeUpload.setLocale(new Locale("en"));
		dsERPCodeUpload.showData();

		DataSet dsERPCode = qp.getSqlDataSet(
				(new StringBuffer("SELECT * ")
				.append("FROM u_erpcode ")
				.append("WHERE u_erpcodeid IN ('").append(dsERPCodeUpload.getColumnValues("sapphirekeyid1", "','")).append("')")).toString());
		Logger.logInfo("UPLOADMD", "dsERPCode:");
		dsERPCode.setLocale(new Locale("en"));
		dsERPCode.showData();

		for(int i=0; i<dsERPCodeUpload.getRowCount(); i++){

			String sExcelKeyId = getExcelKeyid(dsERPCode.getString(i, "u_sdcid", ""), dsERPCode.getString(i, "u_keyid1", ""));

			dsERPCode.addRow();
			dsERPCode.setString(i, "u_keyid1", sExcelKeyId);

			StringBuffer sbLine = new StringBuffer();
			for(int j=0;j<dsERPCode.getColumnCount(); j++)
				sbLine.append(";").append(dsERPCode.getValue(i, dsERPCode.getColumnId(j), ""));

			fwUploadFile.write(sbLine.toString().substring(1));
			fwUploadFile.write("\n");

		}

	}

	protected String getExcelKeyid(String sSDCId, String sSapphireId) throws Exception{

		Logger.logInfo("UPLOADMD", "Function getExcelKeyid start...");

		//Check if sSapphireId exists in u_uploadmd table
		StringBuffer sbSql = new StringBuffer();
		sbSql.append("SELECT excelkeyid1 AS excelkeyid1 ")
		.append("FROM u_uploadmd ")
		.append("WHERE importid = '").append(sImportId).append("' ");
		if( sSDCId.equals("Product") )
			sbSql.append("AND tableid = 's_product' ");
		if( sSDCId.equals("Supplier") )
			sbSql.append("AND tableid = 'u_supplier' ");
		if( sSDCId.equals("SupplierSite") )
			sbSql.append("AND tableid = 'u_suppliersite' ");
		if( sSDCId.equalsIgnoreCase("Department") )
			sbSql.append("tableid = 'department' ");
		sbSql.append("AND sapphirekeyid1 = '").append(sSapphireId).append("' ");
		DataSet dsExcelKeyId = qp.getSqlDataSet(sbSql.toString());
		Logger.logInfo("UPLOADMD", "dsExcelKeyId:");
		dsExcelKeyId.showData();

		if( dsExcelKeyId.getRowCount() == 1 )
			return dsExcelKeyId.getString(0, "excelkeyid1", "");

		return sSapphireId;

	}

}