package sapphire.custom.danoneworld.masterdata;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;

import sapphire.SapphireException;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class ExpMD_SDC extends BaseAction {

	private QueryProcessor qp = null;
	private String sImportId = "";
	private String sTableName = "";
	private String sSDCId = "";
	private DataSet dsSDCColumns = null;
	private DataSet dsSDCLinks = null;
	FileWriter fwUploadFile = null;
	BufferedWriter bwUploadFile = null;
	String sKeyid1Name = "";

	public void processAction(PropertyList props) throws SapphireException{

		Logger.logInfo("***** CUST_INFO: Action UploadMD_SDC_Export start...");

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

			getSDCId();
			dsSDCColumns = getSDCColumns();
			dsSDCLinks = getSDCLinks();

			sKeyid1Name = dsSDCColumns.getString(0, "columnid", "");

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

	protected void getSDCId() throws Exception{

		Logger.logInfo("ExpMD_SDC", "CUST_INFO: Function get SDCId start...");

		DataSet dsSDC = qp.getSqlDataSet((
				new StringBuffer("SELECT sdcid AS sdcid ")
				.append("FROM sdc ")
				.append("WHERE tableid = '")
				.append(sTableName)
				.append("'")).toString());
		Logger.logInfo("***** CUST_INFO: dsSDC =");
		dsSDC.showData();

		if ( dsSDC.getRowCount() == 1 )
			sSDCId = dsSDC.getString(0, "sdcid", "");

	}

	protected DataSet getSDCColumns() throws Exception{

		Logger.logInfo("UPLOADMD", "Function getSDCColumns start...");

		DataSet dsSDCColumns = qp.getSqlDataSet(
				(new StringBuffer("SELECT columnid AS columnid ")
				.append("FROM syscolumn ")
				.append("WHERE tableid = '").append(sTableName).append("' ")
				.append("ORDER BY columnsequence ")).toString());
		Logger.logInfo("***** CUST_INFO: dsSDCColumns =");
		dsSDCColumns.showData();

		return dsSDCColumns;

	}

	protected DataSet getSDCLinks() throws Exception{

		Logger.logInfo("UPLOADMD", "Function getSDCList start...");

		DataSet dsSDCLinks = qp.getSqlDataSet(
				(new StringBuffer("SELECT sdccolumnid AS columnid, linksdcid AS linksdcid, tableid AS linktableid, keygenerationrule AS keygenerationrule ")
				.append("FROM sdclink, sdc ")
				.append("WHERE sdclink.sdcid = '").append(sSDCId).append("' ")
				.append("AND linksdcid is not null ")
				.append("AND sdccolumnid is not null ")
				.append("AND sdclink.linksdcid = sdc.sdcid ")
				.append("AND linksdcid != 'RefType' ")
				.append("AND sdc.keygenerationrule is not null ").toString()));
		Logger.logInfo("***** CUST_INFO: dsSDCLinks =");
		dsSDCLinks.showData();

		return dsSDCLinks;

	}

	protected void writeFirstLine() throws Exception{

		Logger.logInfo("UPLOADMD", "Function writeFirstLine start...");

		StringBuffer sbLine = new StringBuffer();

		for(int j=0; j<dsSDCColumns.getRowCount(); j++){

			String sColumnName = dsSDCColumns.getString(j, "columnid", "");
			String sFilter = (new StringBuffer("columnid=").append(sColumnName)).toString();
			int iNoLine = dsSDCLinks.findRow(sFilter);

			if( iNoLine != -1 )
				sbLine.append((new StringBuffer(dsSDCLinks.getString(iNoLine, "linktableid", "")).append(".").append(sColumnName)).toString());
			else
				sbLine.append(sColumnName);
			sbLine.append(";");

		}

		fwUploadFile.write(sbLine.substring(0, sbLine.length()-1));

	}

	protected void writeData() throws Exception{

		Logger.logInfo("UPLOADMD", "Function writeData start...");

		String sKeyid1ColumnName = (new StringBuffer(sTableName).append(".").append(sKeyid1Name)).toString();

		//Get all data
		DataSet dsDataSapphire = null;
		StringBuffer sbSQL = new StringBuffer();

		if( sTableName.equalsIgnoreCase("spec") )
			sbSQL.append("SELECT * ")
			.append("FROM ").append(sTableName).append(", u_uploadmd ")
			.append("WHERE ").append(sKeyid1ColumnName).append(" = u_uploadmd.sapphirekeyid1 ")
			.append("AND u_uploadmd.importid = '").append(sImportId).append("' ")
			.append("AND u_uploadmd.tableid = '").append(sTableName).append("' ")
			.append("AND spec.specversionid = u_uploadmd.sapphirekeyid2 ")
			.append("ORDER BY spec.specid, spec.specversionid ");
		else
			sbSQL.append("SELECT * ")
			.append("FROM ").append(sTableName).append(", u_uploadmd ")
			.append("WHERE ").append(sKeyid1ColumnName).append(" = u_uploadmd.sapphirekeyid1 ")
			.append("AND u_uploadmd.importid = '").append(sImportId).append("' ")
			.append("AND u_uploadmd.tableid = '").append(sTableName).append("' ");
		dsDataSapphire = qp.getSqlDataSet(sbSQL.toString());
		dsDataSapphire.setLocale(new Locale("en"));
		Logger.logInfo("***** CUST_INFO: dsDataSapphire =");
		dsDataSapphire.showData();

		//Get uploadmd info
		DataSet dsDataExcel = qp.getSqlDataSet(
				(new StringBuffer("SELECT sapphirekeyid1 AS sapphirekeyid1, excelkeyid1 AS excelkeyid1, tableid AS tableid ")
				.append("FROM u_uploadmd ")
				.append("WHERE u_uploadmd.importid = '").append(sImportId).append("'")
				.append("AND tableid = '").append(sTableName).append("' ")).toString());
		Logger.logInfo("***** CUST_INFO: dsDataExcel =");
		dsDataExcel.showData();

		for(int j=0; j<dsDataSapphire.getRowCount(); j++){

			fwUploadFile.write("\n");

			String sSapphireId = dsDataSapphire.getValue(j, sKeyid1Name, "");

			HashMap<String, String> hmFilter = new HashMap<String, String>();
			hmFilter.put("sapphirekeyid1", sSapphireId);
			int iNoLine = dsDataExcel.findRow(hmFilter);

			if( iNoLine == -1 )
				throw new Exception((new StringBuffer("Sapphire Id = ")).append(sSapphireId).append(" not found in UPLOADMD!").toString());

			fwUploadFile.write(dsDataExcel.getValue(iNoLine, "excelkeyid1", ""));

			for(int k=1; k<dsSDCColumns.getRowCount(); k++){

				fwUploadFile.write(";");

				String sColumnName = dsSDCColumns.getValue(k, "columnid", "");
				String sColumnValue = dsDataSapphire.getValue(j, sColumnName, "");

				//Check for Excel Value
				String sFilter2 = (new StringBuffer("columnid=").append(sColumnName)).toString();
				int iNoLine2=  dsSDCLinks.findRow(sFilter2);
				if( iNoLine2 != -1 && !sColumnValue.equalsIgnoreCase("") ){
					//Get Excel Value
					DataSet dsExcelValue = qp.getSqlDataSet(
							(new StringBuffer("SELECT excelkeyid1 ")
							.append("FROM u_uploadmd ")
							.append("WHERE sapphirekeyid1 = '").append(sColumnValue).append("' ")
							.append("AND importid = '").append(sImportId).append("' ")
							.append("AND tableid = '").append(dsSDCLinks.getString(iNoLine2, "linktableid", "")).append("' ")).toString());
					if( dsExcelValue.getRowCount() != 1 ){
						String sErrmsg = (new StringBuffer("Error - ").append("Sapphire Id ").append(sColumnValue)
								.append(" not found for import ").append(sImportId).append(" on table ").append(dsSDCLinks.getString(iNoLine2, "linktableid", ""))).toString();
						Logger.logError("UploadMD_SDC_Exp", sErrmsg);
						throw new SapphireException(sErrmsg);

					}
					sColumnValue = dsExcelValue.getString(0, "excelkeyid1", "");
				}

				fwUploadFile.write(sColumnValue);

			}

		}

	}

}