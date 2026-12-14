package sapphire.custom.danoneworld.masterdata;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.StringUtil;
import sapphire.xml.PropertyList;

public class ImpMD_SDC extends BaseAction {

	private QueryProcessor qp = null;
	private ActionProcessor ap = null;
	private String sImportId = "";
	private String sTableName = "";
	private String sSDCId = "";
	boolean bIsAutoKey = false;
	boolean bIsSDC = false;
	FileReader frUploadFile = null;
	BufferedReader brUploadFile = null;

	public void processAction(PropertyList props) throws SapphireException{

		Logger.logInfo("ImpMD_SDC", "START...");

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

			String sFileName = fUploadFile.getName();

			//Get table name for file name
			getTableName(sFileName);

			//Check if table correspond to an SDC
			checkIsSDC(sTableName);

			//Open File
			FileReader frUploadFile = new FileReader(sFullFileName);
			BufferedReader brUploadFile = new BufferedReader(frUploadFile);

			readFile(brUploadFile);

		}
		catch (SapphireException e){
			Logger.logError("ImpMD_SDC", (new StringBuffer("SapphireException - ").append(e.getMessage())).toString());
			throw new SapphireException((new StringBuffer("SapphireException - ").append(e.getMessage())).toString());
		}
		catch (IOException e){
			Logger.logError("ImpMD_SDC", (new StringBuffer("IOException - ").append(e.getMessage())).toString());
			throw new SapphireException((new StringBuffer("IOException - ").append(e.getMessage())).toString());
		}
		catch (Exception e){
			Logger.logError("ImpMD_SDC", (new StringBuffer("Exception - ").append(e.getMessage())).toString());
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
				Logger.logError("ImpMD_SDC", (new StringBuffer("IOException (2) - ").append(e.getMessage())).toString());
				throw new SapphireException((new StringBuffer("IOException (2) - ").append(e.getMessage())).toString());
			}
		}

	}

	protected void getTableName(String sFileName) throws Exception{

		Logger.logInfo("ImpMD_SDC", "CUST_INFO: Function getTableName start...");

		String sPatternFileName = "([a-z_]*)([/.])([cC][sS][vV])";
		Pattern pPatternFilename = Pattern.compile(sPatternFileName);
		Matcher mMatcherFileName = pPatternFilename.matcher(sFileName);

		if ( !mMatcherFileName.matches() )
			new Exception("Error with file name " + sFileName);

		sTableName = mMatcherFileName.group(1).toLowerCase();

		Logger.logInfo((new StringBuffer("sTableName = ").append(sTableName)).toString());

	}

	protected void checkIsSDC(String sTableName) throws Exception{

		Logger.logInfo("ImpMD_SDC", "CUST_INFO: Function checkIsSDC start...");

		DataSet dsSDC = qp.getSqlDataSet((
				new StringBuffer("SELECT keygenerationrule AS keygenerationrule, sdcid AS sdcid ")
				.append("FROM sdc ")
				.append("WHERE tableid = '")
				.append(sTableName)
				.append("'")).toString());
		Logger.logInfo("***** CUST_INFO: dsSDC =");
		dsSDC.showData();

		if ( dsSDC.getRowCount() == 1 ){
			bIsSDC = true;
			sSDCId = dsSDC.getString(0, "sdcid", "");
			if( !dsSDC.getString(0, "keygenerationrule", "").equals("") )
				if( dsSDC.getString(0, "keygenerationrule", "").startsWith("A") )
					bIsAutoKey = true;
		}
		else{
			DataSet dsTable = qp.getSqlDataSet((
					new StringBuffer("SELECT tableid AS tableid ")
					.append("FROM systable ")
					.append("WHERE tableid = '")
					.append(sTableName)
					.append("'")).toString());
			Logger.logInfo("***** CUST_INFO: dsTable =");
			dsTable.showData();
			if( dsTable.getRowCount() == 0 )
				throw new SapphireException((new StringBuffer("Unknown table ").append(sTableName)).toString());
		}

	}

	protected void readFile(BufferedReader brUploadFile) throws Exception{

		Logger.logInfo("CUST_INFO: Function readFile start...");

		String sLine = brUploadFile.readLine();

		String [] alColumnNames = StringUtil.split(sLine, ";");
		int iNoColumns = alColumnNames.length;
		int iNoLine = 0;

		while( (sLine = brUploadFile.readLine()) != null){

			iNoLine++;

			Logger.logDebug((new StringBuffer("sLine ").append(iNoLine).append(" = ").append(sLine)).toString());

			String [] alColumnValues = StringUtil.split(sLine, ";");

			if( alColumnValues.length != iNoColumns){
				Logger.logError((new StringBuffer("Number of fields incorrect at line ").append(iNoLine)).toString());
				throw new SapphireException((new StringBuffer("Number of fields incorrect at line ").append(iNoLine)).toString());
			}

			//Insert new item
			ActionBlock ab = new ActionBlock();
			ab.setAction("insertItem", "AddSDI", "1");
			ab.setActionProperty("insertItem", "sdcid", sSDCId);

			if( !bIsAutoKey ){
				ab.setActionProperty("insertItem", "keyid1", alColumnValues[0]);
			}
			else if( sSDCId.equalsIgnoreCase("SpecSDC") && !alColumnValues[1].equalsIgnoreCase("1") ){

				//Search for Sapphire Id of Version 1
				DataSet dsSapphireIdv1 = qp.getSqlDataSet((
						new StringBuffer("SELECT sapphirekeyid1 AS sapphireid ")
						.append("FROM u_uploadmd ")
						.append("WHERE excelkeyid1 = '").append(alColumnValues[0]).append("' ")
						.append("AND excelkeyid2 = '1' ")
						.append("AND tableid = 'spec' ")
						.append("AND importid = '").append(sImportId).append("' ")).toString());
				Logger.logInfo("***** CUST_INFO: dsSapphireIdv1");
				dsSapphireIdv1.showData();
				if( dsSapphireIdv1.getRowCount() != 1 ){
					Logger.logError((new StringBuffer("Sapphire Id for ").append(alColumnValues[0]).append(" version 1 ").append(" not found")).toString());
					throw new SapphireException((new StringBuffer("Sapphire Id for ").append(alColumnValues[0]).append(" version 1 ").append(" not found")).toString());
				}

				String sSapphireId = dsSapphireIdv1.getString(0, "sapphireid", "");

				ab.setActionProperty("insertItem", "overrideautokey", "Y");
				ab.setActionProperty("insertItem", "keyid1", sSapphireId);

			}

			for(int i=1; i<iNoColumns; i++){
				if ( !alColumnValues[i].equals("") )
					if( alColumnNames[i].contains(".") ){
						Logger.logInfo("CUST_INFO: alColumnNames[i] = " + alColumnNames[i]);
						String sLinkTableName = alColumnNames[i].split("\\.")[0];
						String sLinkTablePKName = new StringBuffer(alColumnNames[i].split("\\.")[0]).append("ID").toString();
						DataSet dsLinkItem = qp.getSqlDataSet((
								new StringBuffer("SELECT ").append(sLinkTablePKName).append(" AS sapphireid ")
								.append("FROM ").append(sLinkTableName)
								.append(" WHERE ").append(sLinkTablePKName).append(" = '").append(alColumnValues[i]).append("'")).toString());
						Logger.logInfo("***** CUST_INFO: dsLinkItem =");
						dsLinkItem.showData();
						if( dsLinkItem.getRowCount() != 1 ){
							dsLinkItem = qp.getSqlDataSet((
									new StringBuffer("SELECT sapphirekeyid1 AS sapphireid ")
									.append("FROM u_uploadmd ")
									.append("WHERE tableid = '").append(sLinkTableName.toLowerCase()).append("' ")
									.append("AND excelkeyid1 = '").append(alColumnValues[i]).append("' ")
									.append("AND importid = '").append(sImportId).append("' ")).toString());
							Logger.logInfo("***** CUST_INFO: dsLinkItem =");
							dsLinkItem.showData();
						}
						if( dsLinkItem.getRowCount() != 1 ){
							Logger.logError((new StringBuffer("Value ").append(alColumnValues[i]).append(" for foreign key ").append(alColumnNames[i]).append(" not found")).toString());
							throw new SapphireException((new StringBuffer("Value ").append(alColumnValues[i]).append(" for foreign key ").append(alColumnNames[i]).append(" not found")).toString());
						}
						String sSapphireId = dsLinkItem.getString(0, "sapphireid", "");
						ab.setActionProperty("insertItem", alColumnNames[i].split("\\.")[1], sSapphireId);
					}
					else
						ab.setActionProperty("insertItem", alColumnNames[i], alColumnValues[i]);
			}

			ap.processActionBlock(ab);
			String sNewKeyid1 = (String) ab.getActionProperty("insertItem", "newkeyid1");
			Logger.logDebug((new StringBuffer("New keyid1 = ").append(sNewKeyid1)).toString());

			ab = new ActionBlock();
			ab.setAction("addUploadMD", "AddSDI", "1");
			ab.setActionProperty("addUploadMD", "sdcid", "UploadMD");
			ab.setActionProperty("addUploadMD", "importid", sImportId);
			ab.setActionProperty("addUploadMD", "tableid", sTableName);
			ab.setActionProperty("addUploadMD", "sapphirekeyid1", sNewKeyid1);
			ab.setActionProperty("addUploadMD", "excelkeyid1", alColumnValues[0]);
			if( sSDCId.equalsIgnoreCase("SpecSDC") ){
				ab.setActionProperty("addUploadMD", "sapphirekeyid2", alColumnValues[1]);
				ab.setActionProperty("addUploadMD", "excelkeyid2", alColumnValues[1]);
			}
			ap.processActionBlock(ab);

		}

	}

}