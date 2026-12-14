package sapphire.custom.danoneworld.masterdata;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class UploadMD_Export extends BaseAction {

	private ActionProcessor ap = null;
	private QueryProcessor qp = null;
	FileReader frUploadFile = null;
	StringBuffer sbActionMsg = new StringBuffer();

	public void processAction(PropertyList props) throws SapphireException{

		Logger.logInfo("UploadMD_Export", "START");

		try{

			//Get input properties
			String sPathName = props.getProperty("pathname");
			String sImportId = props.getProperty("importid");
			String sPathTalendFiles = props.getProperty("pathtalendfiles");

			//Open Connexions
			ap = this.getActionProcessor();
			qp = this.getQueryProcessor();

			File fUploadFile = new File(sPathName);

			if( !fUploadFile.isDirectory() ){
				Logger.logError("UploadMD_Export", (new StringBuffer(sPathName).append(" is not a directory")).toString());
				throw new SapphireException((new StringBuffer(sPathName).append(" is not a directory")).toString());
			}

			StringBuffer sbSql = new StringBuffer();
			sbSql.append("SELECT distinct tableid AS tableid ")
			.append("FROM u_uploadmd ")
			.append("WHERE importid = '").append(sImportId).append("' ");
			DataSet dsTableIds = qp.getSqlDataSet(sbSql.toString());
			Logger.logInfo("***** CUST_INFO: dsTableIds =");
			dsTableIds.showData();

			if( dsTableIds.findRow("tableid=spec") != -1 ){
				int iNoLine = 0;
				iNoLine = dsTableIds.addRow();
				dsTableIds.setString(iNoLine, "tableid", "speclimittype");
				iNoLine = dsTableIds.addRow();
				dsTableIds.setString(iNoLine, "tableid", "specparamitems");
				iNoLine = dsTableIds.addRow();
				dsTableIds.setString(iNoLine, "tableid", "specparamlimits");

			}
			if( dsTableIds.findRow("tableid=paramlist") != -1 ){
				int iNoLine = 0;
				iNoLine = dsTableIds.addRow();
				dsTableIds.setString(iNoLine, "tableid", "paramlistitem");
				iNoLine = dsTableIds.addRow();
				dsTableIds.setString(iNoLine, "tableid", "paramlimits");
			}
			if( dsTableIds.findRow("tableid=workitem") != -1 ){
				int iNoLine = 0;
				iNoLine = dsTableIds.addRow();
				dsTableIds.setString(iNoLine, "tableid", "workitemitem");
			}
			if( dsTableIds.findRow("tableid=sysuser") != -1 ){
				int iNoLine = 0;
				iNoLine = dsTableIds.addRow();
				dsTableIds.setString(iNoLine, "tableid", "departmentsysuser");
			}

			for(int i=0; i<dsTableIds.getRowCount(); i++){

				String sTableId = dsTableIds.getString(i, "tableid", "");

				Logger.logInfo("UploadMD_Export", (new StringBuffer("Export table ").append(sTableId)).toString());

				String sActionName = getActionName(sTableId);

				ActionBlock ab = new ActionBlock();
				ab.setAction("exportdata", sActionName, "1");

				sbActionMsg.append((new StringBuffer("Table ").append(sTableId).append(" ")).toString());

				if( sActionName.equalsIgnoreCase("ExpMD_SDC")
						|| sActionName.equalsIgnoreCase("ExpMD_erpcode")
						|| sActionName.equalsIgnoreCase("ExpMD_sdispec")
						|| sActionName.equalsIgnoreCase("ExpMD_sdiaddress") ){
					ab.setActionProperty("exportdata", "pathname", sPathName);
					ab.setActionProperty("exportdata", "importid", sImportId);
					ab.setActionProperty("exportdata", "tablename", sTableId);

				}

				else{

					String sTalendScript = (new StringBuffer(sPathTalendFiles).append(File.separator).append("Export_").append(sTableId).append(File.separator)).toString();
					String sTalendProps = (new StringBuffer(sPathTalendFiles).append(File.separator).append("Default.properties")).toString();
					ab.setActionProperty("exportdata", "filetalend", sTalendScript);
					ab.setActionProperty("exportdata", "Localcontext", sTalendProps);
					ab.setActionProperty("exportdata", "importid", sImportId);
					ab.setActionProperty("exportdata", "filename", sPathName);

				}

				ap.processActionBlock(ab, true);
				sbActionMsg.append("<FONT Color='Green'>Pass</FONT><BR>");

			}

			props.setProperty("message", sbActionMsg.toString());

		}

		catch (SapphireException e){
			sbActionMsg.append("<FONT Color='Red'> Fail! </FONT><BR>SapphireException - ").append(e.getMessage());
			Logger.logError(sbActionMsg.toString());
			props.setProperty("message", sbActionMsg.toString());
			throw new SapphireException(sbActionMsg.toString());
		}
		catch (IOException e){
			sbActionMsg.append("<FONT Color='Red'> Fail! </FONT><BR>IOException - ").append(e.getMessage());
			Logger.logError(sbActionMsg.toString());
			props.setProperty("message", sbActionMsg.toString());
			throw new SapphireException(sbActionMsg.toString());
		}
		catch (Exception e){
			sbActionMsg.append("<FONT Color='Red'> Fail! </FONT><BR>Exception - ").append(e.getMessage());
			Logger.logError(sbActionMsg.toString());
			props.setProperty("message", sbActionMsg.toString());
			throw new SapphireException(sbActionMsg.toString());
		}
		finally{
			try{
				if( frUploadFile != null )
					frUploadFile.close();
			}
			catch(IOException e){
				sbActionMsg.append("IOException (2) - ").append(e.getMessage());
				Logger.logError(sbActionMsg.toString());
				props.setProperty("message", sbActionMsg.toString());
				throw new SapphireException(sbActionMsg.toString());
			}
		}

	}

	protected String getActionName(String sTableId) throws Exception{

		Logger.logInfo("UploadMD_Import", "Function getActionName");

		String sActionName = "";

		HashMap<String, String> hmActionName = new HashMap<String, String>();
		hmActionName.put("sdiaddress", "ExpMD_sdiaddress");
		hmActionName.put("departmentsysuser", "Export_Departmentsys");
		hmActionName.put("reftype", "Export_Reftype");
		hmActionName.put("refvalue", "Export_Refvalue");
		hmActionName.put("u_productu_ingredient", "Export_prod_ingredie");
		hmActionName.put("u_productu_claim", "Export_prod_claim");
		hmActionName.put("u_erpcode", "ExpMD_erpcode");
		hmActionName.put("paramlist", "Export_Paramlist");
		hmActionName.put("paramlistitem", "Export_Paramlistitem");
		hmActionName.put("paramlimits", "Export_Paramlimits");
		hmActionName.put("workitem", "Export_Workitem");
		hmActionName.put("workitemitem", "Export_Workitemitem");
		hmActionName.put("sdispec", "ExpMD_sdispec");
		hmActionName.put("speclimittype", "Export_Speclimittype");
		hmActionName.put("specparamitems", "Export_Specparamitem");
		hmActionName.put("specparamlimits", "Export_Specparamlim");
		hmActionName.put("transmaster", "Export_Transmaster");
		hmActionName.put("translanguage", "Export_Translanguage");
		//hmActionName.put("spec", "Export_Spec");

		if( hmActionName.containsKey(sTableId) )
			sActionName = hmActionName.get(sTableId);
		else
			sActionName = "ExpMD_SDC";
		return sActionName;

	}

}