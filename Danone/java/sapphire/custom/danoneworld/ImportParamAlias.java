package sapphire.custom.danoneworld;

import java.io.BufferedReader;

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

/**
 * This action is used to import Parameter Alias form a CSV file
 * @author dsoares
 * @version 2012/03/28
 */
public class ImportParamAlias extends BaseAction {

	private QueryProcessor qp = null;
	private ActionProcessor ap = null;

	public void processAction(PropertyList props) throws SapphireException{

		Logger.logInfo("ImportParamAlias", "Action ImportParamAlias Begin...");

		FileReader frFileToImport = null;
		BufferedReader brFileToImport = null;
		StringBuffer sbMSG = new StringBuffer();
		File fFileToImport = null;

		try{

			//Get input properties
			String sFileToImport = props.getProperty("uploadedfile");

			fFileToImport = new File(sFileToImport);

			if( !fFileToImport.isFile() ){
				Logger.logError((new StringBuffer(sFileToImport).append(" is not a file")).toString());
				throw new SapphireException((new StringBuffer(sFileToImport).append(" is not a file")).toString());
			}

			//Open file to import
			frFileToImport = new FileReader(sFileToImport);
			brFileToImport = new BufferedReader(frFileToImport);

			//Open Connexions
			ap = this.getActionProcessor();
			qp = this.getQueryProcessor();

			//Get all Param
			StringBuffer sbSQL = new StringBuffer();
			sbSQL.append("SELECT paramid as paramid ");
			sbSQL.append("FROM param ");
			DataSet dsParams = qp.getSqlDataSet(sbSQL.toString());

			//Get all Laboratories
			sbSQL = new StringBuffer();
			sbSQL.append("SELECT departmentid as departmentid ");
			sbSQL.append("FROM department ");
			DataSet dsDepartments = qp.getSqlDataSet(sbSQL.toString());

			//Read the first
			String sLine = brFileToImport.readLine();

			int iLineNum = 0;
			
			//Read and import other lines
			while( (sLine = brFileToImport.readLine()) != null){
				
				iLineNum++;
				String[] alLine = sLine.split(";");
				
				if( alLine.length != 3 ){
					StringBuffer sbLineError = new StringBuffer();
					sbLineError.append("Error line ").append(iLineNum).append("! Wrong number of fields");
					sbMSG.append("Error line ").append(iLineNum).append("! Wrong number of fields<BR>");
					Logger.logError("ImportParamAlias", sbLineError.toString());
					continue;
				}

				String sParam = alLine[0];
				String sAliasId = alLine[1];
				String sAliasType = alLine[2];

				//Check if Param exists
				HashMap<String, String> hmFilter = new HashMap<String, String>();
				hmFilter.put("paramid", sParam);
				int iFindRow = dsParams.findRow(hmFilter);		
				if( iFindRow == -1 ){
					StringBuffer sbLineError = new StringBuffer();
					sbLineError.append("Error line ").append(iLineNum).append("! Param doesn't exist<BR>");
					sbMSG.append("Error line ").append(iLineNum).append("! Param don't exist<BR>");
					Logger.logError("ImportParamAlias", sbLineError.toString());
					continue;
				}
				
				//Check if Department exists (Department = Alias Type = Laboratory)
				hmFilter.clear();
				hmFilter.put("departmentid", sAliasType);
				iFindRow = dsDepartments.findRow(hmFilter);
				if( iFindRow == -1 ){
					StringBuffer sbLineError = new StringBuffer();
					sbLineError.append("Error line ").append(iLineNum).append("! Laboratory doesn't exist<BR>");
					sbMSG.append("Error line ").append(iLineNum).append("! Laboratory doesn't exist<BR>");
					Logger.logError("ImportParamAlias", sbLineError.toString());
					continue;
				}

				//Check if alias already exist
				if( !checkAliasExists(sParam, sAliasId, sAliasType) ){
					StringBuffer sbLineError = new StringBuffer();
					sbLineError.append("Error line ").append(iLineNum).append("! Alias already exists<BR>");
					sbMSG.append("Error line ").append(iLineNum).append("! Alias already exists<BR>");
					Logger.logError("ImportParamAlias", sbLineError.toString());
					continue;
				}
				
				ActionBlock ab = new ActionBlock();
				ab.setAction("AddSDIAlias", "AddSDIAlias", "1");
				ab.setActionProperty("AddSDIAlias", "sdcid", "Param");
				ab.setActionProperty("AddSDIAlias", "keyid1", sParam);
				ab.setActionProperty("AddSDIAlias", "aliasid", sAliasId);
				ab.setActionProperty("AddSDIAlias", "aliastype", sAliasType);
				ap.processActionBlock(ab);
				
			}
			
			props.setProperty("msg", sbMSG.toString());
		
		}
		catch (SapphireException e){
			Logger.logError((new StringBuffer("SapphireException - ").append(e.getMessage())).toString());
			setError(sbMSG.append("SapphireException - ").append(e.getMessage()).toString());
			throw new SapphireException(sbMSG.append("SapphireException - ").append(e.getMessage()).toString());
		}
		catch (IOException e){
			Logger.logError((new StringBuffer("IOException - ").append(e.getMessage())).toString());
			setError(sbMSG.append("IOException - ").append(e.getMessage()).toString());
			throw new SapphireException(sbMSG.append("IOException - ").append(e.getMessage()).toString());
		}
		catch (Exception e){
			Logger.logError((new StringBuffer("Exception - ").append(e.getMessage())).toString());
			setError(sbMSG.append("Exception - ").append(e.getMessage()).toString());
			throw new SapphireException(sbMSG.append("Exception - ").append(e.getMessage()).toString());
		}
		finally{
			try{
				if( brFileToImport != null )
					brFileToImport.close();
				if( frFileToImport != null )
					frFileToImport.close();
				if( fFileToImport != null )
					fFileToImport.delete();
			}
			catch(IOException e){
				Logger.logError((new StringBuffer("IOException - ").append(e.getMessage())).toString());
				setError(sbMSG.append("IOException - ").append(e.getMessage()).toString());
				throw new SapphireException(sbMSG.append("IOException - ").append(e.getMessage()).toString());
			}
		}

	}
	
	/**
	 * Returns true if the alias (sdcid=Param, keyid1=sParam, aliasid=sAliasId, aliastype=sAliasType) already exists in the database
	 * @param sParam
	 * @param sAliasId
	 * @param sAliasType
	 * @return
	 * @throws Exception
	 */
	private boolean checkAliasExists(String sParam, String sAliasId, String sAliasType) throws Exception{
		
		Logger.logInfo("ImportParamAlias", "Procedure checkAliasExists Begin...");
		
		//Get all alias for parameters
		StringBuffer sbSQL = new StringBuffer();
		sbSQL.append("SELECT count(*) as nbalias ");
		sbSQL.append("FROM Sdialias ");
		sbSQL.append("WHERE sdcid = 'Param' ");
		sbSQL.append("AND keyid1 = '").append(sParam).append("' ");
		sbSQL.append("AND aliasid = '").append(sAliasId).append("' ");
		sbSQL.append("AND aliastype = '").append(sAliasType).append("' ");		
		DataSet dsParamAlias = qp.getSqlDataSet(sbSQL.toString());

		if( dsParamAlias.getInt(0, "nbalias") == 0)
			return true;
		else
			return false;
	}

}