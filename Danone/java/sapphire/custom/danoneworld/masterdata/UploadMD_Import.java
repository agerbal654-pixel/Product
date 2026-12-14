package sapphire.custom.danoneworld.masterdata;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class UploadMD_Import extends BaseAction {

	private ActionProcessor ap = null;
	FileReader frUploadFile = null;
	StringBuffer sbActionMsg = new StringBuffer();

	public void processAction(PropertyList props) throws SapphireException{

		Logger.logInfo("UploadMD_Import", "START");

		try{

			//Get input properties
			String sPathName = props.getProperty("pathname");
			String sImportId = props.getProperty("importid");
			String sTableIds = props.getProperty("tableids");
			String sPathTalendFiles = props.getProperty("pathtalendfiles");

			//Open Connexions
			ap = this.getActionProcessor();

			File fUploadFile = new File(sPathName);

			if( !fUploadFile.isDirectory() ){
				Logger.logError((new StringBuffer(sPathName).append(" is not a directory")).toString());
				throw new SapphireException((new StringBuffer(sPathName).append(" is not a directory")).toString());
			}

			String [] alTableIds = sTableIds.split(";");

			for(int i=0; i<alTableIds.length; i++){

				String sTableId = alTableIds[i];

				Logger.logInfo("UploadMD_Import", (new StringBuffer("Import table ").append(sTableId)).toString());

				sbActionMsg.append("Import table ").append(sTableId).append(" : ");

				String sActionName = getActionName(sTableId);

				ActionBlock ab = new ActionBlock();
				ab.setAction("importdata", sActionName, "1");

				if( sActionName.equalsIgnoreCase("ImpMD_SDC")

						|| sActionName.equalsIgnoreCase("UploadMD_erpcode")
						|| sActionName.equalsIgnoreCase("UploadMD_sdispec")
						|| sActionName.equalsIgnoreCase("UploadMD_sdiaddress")
						|| sActionName.equalsIgnoreCase("UploadMD_erpcode") ){

					String sFullPathName = (new StringBuffer(sPathName).append(File.separator).append(sTableId).append(".csv")).toString();
					ab.setActionProperty("importdata", "fullfilename", sFullPathName);
					ab.setActionProperty("importdata", "importid", sImportId);

				}

				else{

					String sTalendScript = (new StringBuffer(sPathTalendFiles).append(File.separator).append("Import_").append(sTableId).append(File.separator)).toString();
					String sTalendProps = (new StringBuffer(sPathTalendFiles).append(File.separator).append("Default.properties")).toString();
					ab.setActionProperty("importdata", "filetalend", sTalendScript);
					ab.setActionProperty("importdata", "Localcontext", sTalendProps);
					ab.setActionProperty("importdata", "importid", sImportId);
					ab.setActionProperty("importdata", "filename", sPathName);

				}

				ap.processActionBlock(ab, true);
				sbActionMsg.append("<FONT Color='Green'> Pass </FONT><BR>");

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
		hmActionName.put("sdiaddress", "UploadMD_sdiaddress");
		hmActionName.put("departmentsysuser", "UploadMD_Departments");
		hmActionName.put("reftype", "UploadMD_Reftype");
		hmActionName.put("refvalue", "UploadMD_Refvalue");
		hmActionName.put("u_productu_ingredient", "UploadMD_prod_ingre");
		hmActionName.put("u_productu_claim", "UploadMD_prod_claim");
		hmActionName.put("u_erpcode", "UploadMD_erpcode");
		hmActionName.put("paramlist", "UploadMD_Paramlist");
		hmActionName.put("paramlistitem", "UploadMD_Paramitem");
		hmActionName.put("paramlimits", "UploadMD_Paramlimits");
		hmActionName.put("workitem", "UploadMD_Workitem");
		hmActionName.put("workitemitem", "UploadMD_Workitemite");
		hmActionName.put("sdispec", "UploadMD_sdispec");
		hmActionName.put("speclimittype", "UploadMD_Speclimitty");
		hmActionName.put("specparamitems", "UploadMD_Specparamit");
		hmActionName.put("specparamlimits", "UploadMD_Specparlim");
		hmActionName.put("transmaster", "UploadMD_Transmaster");
		hmActionName.put("translanguage", "UploadMD_Translangua");

		if( hmActionName.containsKey(sTableId) )
			sActionName = hmActionName.get(sTableId);
		else
			sActionName = "ImpMD_SDC";
		return sActionName;

	}

}