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

public class ExpMD_sdispec extends BaseAction {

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

		StringBuffer sbFristline = new StringBuffer("SDCID;KEYID1;KEYID2;KEYID3;SPECID;SPECVERSIONID;DECHECKFLAG;CONDITION;WAIVEDFLAG;GRAPHIC;")
		.append("GRAPHICCOLOR;USERSEQUENCE;AUDITSEQUENCE;AUDITDEFERFLAG;CREATEDT;CREATEBY;CREATETOOL;MODDT;MODBY;MODTOOL;TRACELOGID");

		fwUploadFile.write(sbFristline.toString());
		fwUploadFile.write("\n");

	}

	protected void writeData() throws Exception{

		Logger.logInfo("UPLOADMD", "Function writeData start...");

		DataSet dsSDISpecUpload = qp.getSqlDataSet(
				(new StringBuffer("SELECT * ")
				.append("FROM u_uploadmd ")
				.append("WHERE importid = '").append(sImportId).append("' ")
				.append("AND tableid = 'sdispec' ")).toString());
		Logger.logInfo("UPLOADMD", "dsSDISpecUpload:");
		dsSDISpecUpload.setLocale(new Locale("en"));
		dsSDISpecUpload.showData();

		DataSet dsSDISpec = qp.getSqlDataSet(
				(new StringBuffer("SELECT * ")
				.append("FROM sdispec ")
				.append("WHERE 1=2 ")).toString());
		Logger.logInfo("UPLOADMD", "dsSDISpec:");
		dsSDISpec.setLocale(new Locale("en"));
		dsSDISpec.showData();

		for(int i=0; i<dsSDISpecUpload.getRowCount(); i++){

			String sExcelKeyId = getExcelKeyid(dsSDISpecUpload.getString(i, "sapphirekeyid1", ""), dsSDISpecUpload.getString(i, "sapphirekeyid2", ""));
			String sExcelSpecId = getExcelKeyid("spec", dsSDISpecUpload.getString(i, "excelkeyid1", ""));
			String sExcelSpecVersionId = dsSDISpecUpload.getValue(i, "excelkeyid2", "");

			dsSDISpec.addRow();
			dsSDISpec.setString(i, "sdcid", dsSDISpecUpload.getString(i, "sapphirekeyid1", ""));
			dsSDISpec.setString(i, "keyid1", sExcelKeyId);
			dsSDISpec.setString(i, "specid", sExcelSpecId);
			dsSDISpec.setString(i, "specversionid", sExcelSpecVersionId);
			Logger.logInfo("UPLOADMD", "dsSDISpec:");
			dsSDISpec.showData();

			StringBuffer sbLine = new StringBuffer();
			for(int j=0;j<dsSDISpec.getColumnCount(); j++){
				Logger.logInfo("UPLOADMD", dsSDISpec.getColumnId(j));
				sbLine.append(";").append(dsSDISpec.getValue(i, dsSDISpec.getColumnId(j), ""));
			}

			fwUploadFile.write(sbLine.toString().substring(1));
			fwUploadFile.write("\n");

		}

	}

	protected String getExcelKeyid(String sSDCId, String sSapphireId) throws Exception{

		Logger.logInfo("UPLOADMD", "Function getExcelKeyid start...");

		StringBuffer sbSql = new StringBuffer();
		sbSql.append("SELECT excelkeyid1 AS excelkeyid1 FROM u_uploadmd WHERE ");
		if( sSDCId.equalsIgnoreCase("Product") )
			sbSql.append("tableid = 's_product' ");
		if( sSDCId.equalsIgnoreCase("SamplePoint") )
			sbSql.append("tableid = 's_samplepoint' ");
		if( sSDCId.equalsIgnoreCase("spec") ){
			sbSql.append("tableid = 'spec' ");
			sbSql.append("AND sapphirekeyid2 = '1' ");
		}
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


}