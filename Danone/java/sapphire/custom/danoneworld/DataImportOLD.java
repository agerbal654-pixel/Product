package sapphire.custom.danoneworld;

import java.io.BufferedReader;

import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.HashMap;
import com.labvantage.opal.util.OpalUtil;
import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class DataImportOLD extends BaseAction {

	QueryProcessor qp;
	ActionProcessor ap;

	private String sImportDataPath;
	private String sImportType;
	final static int TASK_OFFSET = 1;

	/**
	 * DataSet containing all final informations to pass to DataIntegration (All Data) or Telesurveillance (Filtered Data) of all data import
	 * option of all selected data import.
	 */
	private DataSet dsInfoToSubmit;

	/**
	 * Hold, for each dataimport option (key of the map) the corresponding full file path (value of the map)
	 */
	private HashMap<String, String> hmDataImportFilePath = new HashMap<String, String>();

	/**
	 * Hold, for each dataimport option (key of the map) the lines (value of the map) of the file
	 */
	private HashMap<String, ArrayList<String>> hmFilesContent;

	public void processAction(PropertyList props) throws SapphireException {

		Logger.logDebug("DATAIMPORT", "Action DataImport Start...");

		qp = this.getQueryProcessor();
		ap = this.getActionProcessor();

		try{

			//Get Input Properties
			String sDataImportId = props.getProperty("dataimportid", "");
			sImportType = props.getProperty("importtype", "");

			//Check Inputs Properties
			validateInput(sDataImportId);

			//Get ImportDataDir variable value
			initGlobalVariables();

			//Get DataImportOpt data
			DataSet dsDBDataImport = getDataImportInformations(sDataImportId);

			@SuppressWarnings("unchecked")
			ArrayList<DataSet> alGroupedByDataImportId = dsDBDataImport.getGroupedDataSets("dataimportid");

			for (DataSet dsCurrentDataImport : alGroupedByDataImportId) {

				//For each Data Import selected

				//Init Variables
				initDataImportLevelVariables();

				//Add more lines regarding files
				updateDSDataImport(dsCurrentDataImport);

				//Create events
				DataSet dsEvent = createEventFromTemplates(dsCurrentDataImport);

				//Get news events data
				DataSet dsFinalEvent = getEventInfo(dsEvent);

				if( dsFinalEvent.getRowCount() == 0 ){
					Logger.logError("DATAIMPORT", "Fail to get new events infos! This issue could be link to a problem with alias definition.");
					throw new SapphireException("Fail to get new events infos! This issue could be linked to alias definition.");
				}

				hmFilesContent = checkFileExistance(dsEvent);

				buildDSInfoToSubmit(dsFinalEvent, hmFilesContent);

				Logger.logInfo("DATAIMPORT", "dsInfoToSubmit");
				dsInfoToSubmit.showData();

				//checkParamsAliases(dsFinalEvent, hmFilesContent);

				//Add Task into HYDRE ToDoList or execute DataIntegration action
				executeActions(props);

				updateDataImportStatus();

				//Launch Next Task
				ActionBlock ab = new ActionBlock();
				ab.setAction("LaunchNextTask", "RunHYDREToDoList", "1");
				ap.processActionBlock(ab);

			}

		}
		catch(Exception e){
			e.printStackTrace();
			throw new SapphireException(e);
		}

		Logger.logInfo("DATAIMPORT", "Action DataImport End.");

	}

	/**
	 * Check input conditions.
	 * @param sDataImportId Identifier of Data Import items.
	 * @param sImportType Import type (All Data or Filtered Data).
	 * @throws SapphireException If validation fails.
	 */
	private void validateInput(String sDataImportId) throws SapphireException {

		Logger.logInfo("DataImport", "Procedure validateInput Start...");

		if(sDataImportId.length() == 0)error("'dataimportid' property can't be empty.");
		if(sImportType.length() == 0)error("'importtype' property can't be empty.");

		Logger.logInfo("DataImport", "Procedure DataImport.validateInput End");

	}

	/**
	 * Init global variables and check global variables definitions.
	 * @throws SapphireException
	 * @throws Exception
	 */
	private void initGlobalVariables() throws SapphireException, Exception{

		Logger.logInfo("DataImport", "Procedure initGlobalVariables Start...");

		DataSet dsTemp = qp.getSqlDataSet(
				new StringBuilder("SELECT var.value ")
				.append("FROM u_variables var ")
				.append("WHERE var.u_variablesid = 'ImportDataDir' ")
				.toString());
		info("Data input directory : ", dsTemp);
		dsTemp.showData();

		sImportDataPath = dsTemp.getValue(0, "value", "");
		if(OpalUtil.isSapphireNull(sImportDataPath))
			error("Variable 'ImportDataDir' can't be empty.");

		Logger.logInfo("DataImport", "Procedure initGlobalVariables End.");

	}

	/**
	 * Get informations from database about DataItem needed by Telesurveillance and DataIntegrations actions.
	 * @param sDataImportId List of DataImport item id
	 * @return
	 * @throws SapphireException
	 */
	private DataSet getDataImportInformations(String sDataImportId) throws SapphireException{

		Logger.logInfo("DataImport", "Procedure getDataImportInformations Start...");

		DataSet dsDataImport = qp.getSqlDataSet(new StringBuilder("SELECT diopt.u_dataimportoptid, diopt.samplepointid, diopt.eventid, diopt.epsilon, ")
		.append("diopt.masterparam, diopt.dataimportmethod, diopt.dataimportid, di.dataimportstatus ")
		.append("FROM u_dataimport di ")
		.append("JOIN u_dataimportopt diopt ON di.u_dataimportid = diopt.dataimportid ")
		.append("WHERE di.u_dataimportid IN ('").append(sDataImportId.replaceAll(";", "','")).append("') ")
		.append("ORDER BY diopt.dataimportid, diopt.u_dataimportoptid ").toString());

		info("Informations about dataimport options : ", dsDataImport);

		for(int i=0 ; i<dsDataImport.getRowCount() ; i++){
			String sStatus = dsDataImport.getValue(i, "dataimportstatus", "");
			if(!sStatus.equals("Initial"))
				error("Only one data import at Initial status can be selected");
		}

		Logger.logInfo("DataImport", "Procedure getDataImportInformations End.");

		return dsDataImport;
	}

	/**
	 * Init variables for each DataImport treated.
	 */
	private void initDataImportLevelVariables(){


		Logger.logInfo("DataImport", "Method initDataImportLevelVariables Start...");

		dsInfoToSubmit = new DataSet();

		Logger.logInfo("DataImport", "Method initDataImportLevelVariables End.");

	}

	private void updateDSDataImport(DataSet dsCurrentDataImport) throws Exception{

		Logger.logInfo("DATAIMPORT", "Method updateDSDataImport Start...");

		//Add a column to store file to import
		dsCurrentDataImport.addColumn("uploadfile", DataSet.STRING);

		//Error message
		StringBuffer sbFileNotFoundMsg = new StringBuffer();

		for(int i=dsCurrentDataImport.getRowCount()-1; i>=0; i--){

			String sControlPointId = dsCurrentDataImport.getValue(i, "samplepointid", "");
			String sEventId = dsCurrentDataImport.getValue(i, "eventid", "");

			StringBuffer sbBeginFileName = new StringBuffer().append(sControlPointId).append("_").append(sEventId);

			File[] fFileDir = new File(sImportDataPath).listFiles();

			boolean bFileFound = false;

			for(int j=0 ; j<fFileDir.length ; j++){

				if( fFileDir[j].getName().startsWith(sbBeginFileName.toString()) ){

					if( bFileFound ){
						//A file has already been found so add a line
						dsCurrentDataImport.copyRow(i, 1);
						dsCurrentDataImport.setString(dsCurrentDataImport.getRowCount()-1, "uploadfile", fFileDir[j].getAbsolutePath());
					}
					else{
						//First file found
						bFileFound = true;
						dsCurrentDataImport.setString(i, "uploadfile", fFileDir[j].getAbsolutePath());
					}

				}

			}

			if(!bFileFound) sbFileNotFoundMsg.append("File ").append(sbBeginFileName).append("XXXX.csv not found.</br>");

		}

		if( sbFileNotFoundMsg.length() > 0 )
			error(sbFileNotFoundMsg.toString());

		dsCurrentDataImport.sort("u_dataimportoptid");
		Logger.logInfo("DATAIMPORT", "DSDataImport:");
		dsCurrentDataImport.showData();

		Logger.logInfo("DATAIMPORT", "Method updateDSDataImport End.");

	}

	/**
	 * Edit DataImport status to Done.
	 * @throws ActionException
	 */
	private void updateDataImportStatus() throws ActionException {

		Logger.logInfo("DataImport", "Method updateDataImportStatus Start...");

		ActionBlock ab = new ActionBlock();
		String sAN = "EditDataImportStatus";
		ab.setAction(sAN, "EditSDI", "1");
		ab.setActionProperty(sAN, "sdcid", "DataImport");
		ab.setActionProperty(sAN, "keyid1", dsInfoToSubmit.getValue(0, "dataimportid", ""));
		ab.setActionProperty(sAN, "dataimportstatus", "Done");

		ap.processActionBlock(ab);

		Logger.logInfo("DataImport", "Procedure DataImport.updateDataImportStatus END");

	}

	/**
	 * Depending on selected button on the page, either Telesurveillance (DataFiltered) or DataIntegration (AllData) is triggered.
	 * In all cases, if AllData with interactive method or DataFiltered are selected, above actions are trigerred directly in background.
	 * If AllData with batch option is selected, DataIntegration is called and manage itself the background. In this last case, HTML informations are retrieved from this action.
	 * @param props Input action properties.
	 * @throws Exception
	 */
	private void executeActions(PropertyList props) throws Exception {

		Logger.logInfo("DataImport", "Method executeActions Start...");

		@SuppressWarnings("unchecked")
		ArrayList<DataSet> alDSGroupedByDIOptionsId = dsInfoToSubmit.getGroupedDataSets("u_eventid");
		StringBuilder sbOutput = new StringBuilder(5000);

		for(DataSet dsCurrentDIOption : alDSGroupedByDIOptionsId){

			dsCurrentDIOption.sort("paramid");

			//Multiple
			String sPLId = dsCurrentDIOption.getColumnValues("paramlistid", ";");
			String sPLVersionId = dsCurrentDIOption.getColumnValues("paramlistversionid", ";");
			String sVariantId = dsCurrentDIOption.getColumnValues("variantid", ";");
			String sDataSet = dsCurrentDIOption.getColumnValues("dataset", ";");
			String sParamId = dsCurrentDIOption.getColumnValues("paramid", ";");
			String sParamAlias = dsCurrentDIOption.getColumnValues("aliasid", ";");
			String sSampleId = dsCurrentDIOption.getColumnValues("s_sampleid", ";");
			String sParamType = dsCurrentDIOption.getColumnValues("paramtype", ";");
			String sDataType = dsCurrentDIOption.getColumnValues("datatypes", ";");

			//Single
			String sSamplePointid = dsCurrentDIOption.getValue(0, "samplepointid", "");
			String sDecimalSeparator = dsCurrentDIOption.getValue(0, "decimal_separator", "");
			String sDateFormat = dsCurrentDIOption.getValue(0, "date_format", "");
			String sHourFormat = dsCurrentDIOption.getValue(0, "hour_format", "");
			String sAllDataOrganizationPath = dsCurrentDIOption.getValue(0, "u_dataintdirect", "");
			String sFilteredDataOrganizationPath = dsCurrentDIOption.getValue(0, "u_telesurvdirect", "");
			String sImport = "Y";
			String sImportMethod = dsCurrentDIOption.getValue(0, "dataimportmethod", "");
			String sEventid = dsCurrentDIOption.getValue(0, "u_eventid", "");
			String sFileSeparator = dsCurrentDIOption.getValue(0, "csvfile_separator", "");
			sFileSeparator = sFileSeparator.equals(";") ? "semicolon" : sFileSeparator.equals(",") ? "," : "";
			String sUploadedFile = hmDataImportFilePath.get(sEventid);
			String sEpsilon = dsCurrentDIOption.getValue(0, "epsilon", "");
			String sMasterParam = dsCurrentDIOption.getValue(0, "masterparam", "");

			ActionBlock abToRun = new ActionBlock();
			String sNewTaskId = "";
			String sActionToRun = "";

			try{

				//DataSet for Task properties
				DataSet dsTaskProperties = new DataSet();
				dsTaskProperties.addColumn("taskpropid", DataSet.CLOB);
				dsTaskProperties.addColumn("taskpropvalue", DataSet.CLOB);
				dsTaskProperties.addColumn("hydretodolistid", DataSet.STRING);
				int iNewLine = 0;

				if( sImportType.equals("datafiltered") ){

					//DATAFILTERED

					Logger.logDebug("DATAIMPORT", "Import Type = datafiltered");

					//Create Task in HYDRE ToDoList
					abToRun.setAction("AddHydreToDoList", "AddSDI", "1");
					abToRun.setActionProperty("AddHydreToDoList", "sdcid", "HYDREToDoList");
					abToRun.setActionProperty("AddHydreToDoList", "hydretodoliststatus", "W");
					ap.processActionBlock(abToRun);
					sNewTaskId = abToRun.getActionProperty("AddHydreToDoList", "newkeyid1");
					Logger.logDebug("DataImport", (new StringBuffer()).append("New HYDRE ToDoList Id = ").append(sNewTaskId).toString());

					abToRun = new ActionBlock();

					sActionToRun = "AddHYDREToDoList";

					dsTaskProperties.addRow();
					dsTaskProperties.setString(0, "taskpropid", "actionid");
					dsTaskProperties.setString(0, "taskpropvalue", "TeleSurveillance_v2");
					dsTaskProperties.addRow();
					dsTaskProperties.setString(1, "taskpropid", "post_pathorganization");
					dsTaskProperties.setString(1, "taskpropvalue", sFilteredDataOrganizationPath);
					dsTaskProperties.addRow();
					dsTaskProperties.setString(2, "taskpropid", "post_lineselect");
					dsTaskProperties.setString(2, "taskpropvalue", getLineInDS(dsCurrentDIOption, sMasterParam));
					dsTaskProperties.addRow();
					dsTaskProperties.setString(3, "taskpropid", "post_importmethod");
					dsTaskProperties.setString(3, "taskpropvalue", "Interactive Integration");
					dsTaskProperties.addRow();
					dsTaskProperties.setString(4, "taskpropid", "post_userdataimport");
					dsTaskProperties.setString(4, "taskpropvalue", connectionInfo.getSysuserId());
					if(sEpsilon.length() > 0){
						iNewLine = dsTaskProperties.addRow();
						dsTaskProperties.setString(iNewLine, "taskpropid", "post_epsilon");
						dsTaskProperties.setString(iNewLine, "taskpropvalue", sEpsilon);
					}
					else
						error("When using Data Filtered, epsilon value must be defined.");

				}

				else if( sImportType.equals("alldata") ){

					//ALLDATA

					Logger.logDebug("DATAIMPORT", "Import Type = alldata");

					if(sImportMethod.length() == 0)
						error("When using All Data, Import Method must be defined for each import option.");

					else if(sImportMethod.equals("Interactive Integration")){

						Logger.logDebug("DATAIMPORT", "Import Type = alldata - Interactive Integration");

						//Create Task in HYDRE ToDoList
						abToRun.setAction("AddHydreToDoList", "AddSDI", "1");
						abToRun.setActionProperty("AddHydreToDoList", "sdcid", "HYDREToDoList");
						abToRun.setActionProperty("AddHydreToDoList", "hydretodoliststatus", "W");
						ap.processActionBlock(abToRun);
						sNewTaskId = abToRun.getActionProperty("AddHydreToDoList", "newkeyid1");
						if( Logger.isDebugEnabled() )
							Logger.logInfo("DATAIMPORT", (new StringBuffer()).append("New HYDRE ToDoList Id = ").append(sNewTaskId).toString());

						abToRun = new ActionBlock();

						sActionToRun = "AddHYDREToDoList";

						dsTaskProperties.addRow();
						dsTaskProperties.setString(0, "taskpropid", "actionid");
						dsTaskProperties.setString(0, "taskpropvalue", "DataIntegration_v2");
						dsTaskProperties.addRow();
						dsTaskProperties.setString(1, "taskpropid", "post_importmethod");
						dsTaskProperties.setString(1, "taskpropvalue", "Interactive Integration");
						dsTaskProperties.addRow();
						dsTaskProperties.setString(2, "taskpropid", "post_userdataimport");
						dsTaskProperties.setString(2, "taskpropvalue", connectionInfo.getSysuserId());
						iNewLine = dsTaskProperties.addRow();
						dsTaskProperties.setString(iNewLine, "taskpropid", "post_offset");
						dsTaskProperties.setString(iNewLine, "taskpropvalue", "0");

					}

					else{

						Logger.logInfo("DATAIMPORT", "Import Type = alldata - None Interactive Integration");
						iNewLine = dsTaskProperties.addRow();
						dsTaskProperties.setString(iNewLine, "taskpropid", "post_offset");
						dsTaskProperties.setString(iNewLine, "taskpropvalue", "0");
						sActionToRun = "DataIntegration";

					}

					iNewLine = dsTaskProperties.addRow();
					dsTaskProperties.setString(iNewLine, "taskpropid", "post_pathorganization");
					dsTaskProperties.setString(iNewLine, "taskpropvalue", sAllDataOrganizationPath);
					iNewLine = dsTaskProperties.addRow();
					dsTaskProperties.setString(iNewLine, "taskpropid", "post_importmethod");
					dsTaskProperties.setString(iNewLine, "taskpropvalue", sImportMethod);

				}

				else
					error("'importtype' property must have 'datafiltered' or 'alldata' value");

				iNewLine = dsTaskProperties.addRow();
				dsTaskProperties.setString(iNewLine, "taskpropid", "post_eventid");
				dsTaskProperties.setString(iNewLine, "taskpropvalue", sEventid);
				iNewLine = dsTaskProperties.addRow();
				dsTaskProperties.setString(iNewLine, "taskpropid", "post_samplepointid");
				dsTaskProperties.setString(iNewLine, "taskpropvalue", sSamplePointid);
				iNewLine = dsTaskProperties.addRow();
				dsTaskProperties.setString(iNewLine, "taskpropid", "post_keyid1");
				dsTaskProperties.setString(iNewLine, "taskpropvalue", sSampleId);
				iNewLine = dsTaskProperties.addRow();
				dsTaskProperties.setString(iNewLine, "taskpropid", "post_paramlistid");
				dsTaskProperties.setString(iNewLine, "taskpropvalue", sPLId);
				iNewLine = dsTaskProperties.addRow();
				dsTaskProperties.setString(iNewLine, "taskpropid", "post_paramlistversionid");
				dsTaskProperties.setString(iNewLine, "taskpropvalue", sPLVersionId);
				iNewLine = dsTaskProperties.addRow();
				dsTaskProperties.setString(iNewLine, "taskpropid", "post_variantid");
				dsTaskProperties.setString(iNewLine, "taskpropvalue", sVariantId);;
				iNewLine = dsTaskProperties.addRow();
				dsTaskProperties.setString(iNewLine, "taskpropid", "post_dataset");
				dsTaskProperties.setString(iNewLine, "taskpropvalue", sDataSet);
				iNewLine = dsTaskProperties.addRow();
				dsTaskProperties.setString(iNewLine, "taskpropid", "post_paramid");
				dsTaskProperties.setString(iNewLine, "taskpropvalue", sParamId);
				iNewLine = dsTaskProperties.addRow();
				dsTaskProperties.setString(iNewLine, "taskpropid", "post_paramtype");
				dsTaskProperties.setString(iNewLine, "taskpropvalue", sParamType);
				iNewLine = dsTaskProperties.addRow();
				dsTaskProperties.setString(iNewLine, "taskpropid", "post_paraminfile");
				dsTaskProperties.setString(iNewLine, "taskpropvalue", sParamAlias);
				iNewLine = dsTaskProperties.addRow();
				dsTaskProperties.setString(iNewLine, "taskpropid", "post_import");
				dsTaskProperties.setString(iNewLine, "taskpropvalue", sImport);
				iNewLine = dsTaskProperties.addRow();
				dsTaskProperties.setString(iNewLine, "taskpropid", "post_uploadfile");
				dsTaskProperties.setString(iNewLine, "taskpropvalue", sUploadedFile);
				iNewLine = dsTaskProperties.addRow();
				dsTaskProperties.setString(iNewLine, "taskpropid", "post_csvfile_separator");
				dsTaskProperties.setString(iNewLine, "taskpropvalue", sFileSeparator);
				iNewLine = dsTaskProperties.addRow();
				dsTaskProperties.setString(iNewLine, "taskpropid", "post_decimal_separator");
				dsTaskProperties.setString(iNewLine, "taskpropvalue", sDecimalSeparator);
				iNewLine = dsTaskProperties.addRow();
				dsTaskProperties.setString(iNewLine, "taskpropid", "post_date_format");
				dsTaskProperties.setString(iNewLine, "taskpropvalue", sDateFormat);
				iNewLine = dsTaskProperties.addRow();
				dsTaskProperties.setString(iNewLine, "taskpropid", "post_hour_format");
				dsTaskProperties.setString(iNewLine, "taskpropvalue", sHourFormat);
				iNewLine = dsTaskProperties.addRow();
				dsTaskProperties.setString(iNewLine, "taskpropid", "post_datatypes");
				dsTaskProperties.setString(iNewLine, "taskpropvalue", sDataType);
				iNewLine = dsTaskProperties.addRow();
				dsTaskProperties.setString(iNewLine, "taskpropid", "post_usertimezone");
				dsTaskProperties.setString(iNewLine, "taskpropvalue", connectionInfo.getTimeZone());

				//Run AddSDI to add HYDREToDoList properties or DataIntegration action
				abToRun = buildActionBlock(sActionToRun, dsTaskProperties, sNewTaskId);
				ap.processActionBlock(abToRun);

			}
			catch(SapphireException se){
				se.printStackTrace();
				String sMSG = abToRun.getActionProperty(sActionToRun, "exception_msg");
				if(sMSG.length() == 0)
					sMSG = se.getMessage();
				throw new SapphireException(sMSG);
			}

			if(sImportType.equals("alldata") && !sImportMethod.equals("Interactive Integration")){

				String sOutputHTML = abToRun.getActionProperty(sActionToRun, "data_import_out_html");
				sbOutput.append(sOutputHTML);

			}
			else{

				StringBuilder sOutputHTML = buildHTMLOutput(sEventid, sUploadedFile);
				sbOutput.append(sOutputHTML);

			}

		}

		props.setProperty("out_html", sbOutput.toString());

		Logger.logInfo("DataImport", "Procedure executeActions End.");

	}

	/**
	 * Build the right ActionAction depending on if the system needs to inserts items in HYDRETDLProp SDC or execute DataIntergation action
	 * @param sActionToRun Action to execute (DataIntergration or AddSDI to insert items into HYDRETDLProp SDC)
	 * @param dsTaskProperties DataSet of properties for the action that needs to be run
	 * @param sNewTaskId New HYDREDoToList Id (used only for AddSDI actions)
	 * @return ActionBlock that will be executed
	 * @throws Exception
	 */
	protected static ActionBlock buildActionBlock(String sActionToRun, DataSet dsTaskProperties, String sNewTaskId) throws Exception{

		Logger.logInfo("DATAIMPORT", "Method buildActionBlock Strat...");

		ActionBlock ab = new ActionBlock();

		Logger.logInfo("DATAIMPORT", "sActionToRun = " + sActionToRun);

		if( sActionToRun.equalsIgnoreCase("AddHYDREToDoList") ){

			for(int i=0; i<dsTaskProperties.getRowCount(); i++){
				StringBuffer sbActionName = new StringBuffer("AddHYDREDoToList_").append(i);
				ab.setAction(sbActionName.toString(), "AddSDI", "1");
				ab.setActionProperty(sbActionName.toString(), "sdcid", "HYDRETDLProp");
				ab.setActionProperty(sbActionName.toString(), "taskpropid", dsTaskProperties.getString(i, "taskpropid", ""));
				ab.setActionProperty(sbActionName.toString(), "taskpropvalue", dsTaskProperties.getString(i, "taskpropvalue", ""));
				ab.setActionProperty(sbActionName.toString(), "hydretodolistid", sNewTaskId);
			}

		}
		else{

			ab.setAction(sActionToRun, "DataIntegration_v2", "1");

			if( Logger.isDebugEnabled() ){
				Logger.logDebug("DATAIMPORT", "dsTaskProperties:");
				dsTaskProperties.showData();
			}

			for(int i=0; i<dsTaskProperties.getRowCount(); i++)
				ab.setActionProperty(sActionToRun, dsTaskProperties.getClob(i, "taskpropid", ""), dsTaskProperties.getClob(i, "taskpropvalue", ""));

		}

		return ab;

	}

	/**
	 * Get the line of a DataSet where a parameter is found.
	 * Used because the Telesurveillance action get the line into the DataSet (order by param id) where master param is and not the column position into the file.
	 * @param dsCurrentDIOption The DataSet to search into.
	 * @param sMasterParam The parameter to search for.
	 * @return The line number.
	 * @throws SapphireException
	 */
	private String getLineInDS(DataSet dsCurrentDIOption, String sMasterParam) throws SapphireException {
		info("Procedure getLineInDS Start...");

		if(sMasterParam == null || sMasterParam.length() == 0)
			error("When using Data Filtered, master parameter must be defined for each import option.");

		HashMap<String, String> hmSearchedParam = new HashMap<String, String>();
		hmSearchedParam.put("paramid", sMasterParam);
		String sLineInDS = Integer.toString(dsCurrentDIOption.findRow(hmSearchedParam));

		if(sLineInDS.equals("-1"))
			error("Alias for master parameter ", sMasterParam, " has not been found in the file.");

		info("Procedure getLineInDS End.");

		return sLineInDS;

	}

	/**
	 * Get informations about items linked to Event (Samples, ParamList, Parameter, ...)
	 * @param dsEvent DataSet containing DataImport Information (Event, epsilon, control point, ...)
	 * @return DataSet with retrieved informations merged with dsEvent DataSet.
	 */
	private DataSet getEventInfo(DataSet dsEvent){

		Logger.logInfo("DataImport", "Method getEventInfo Start...");

		//Get informations (analysis, paramid, paramalias, ...) of event issued from event templates
		DataSet dsEventInfo = qp.getSqlDataSet(new StringBuilder("SELECT DECODE(ev.csvfile_separator, 'comma', ',', 'semicolon', ';', '' ) AS csvfile_separator, ev.decimal_separator, ")
		.append("sa.s_sampleid, ev.date_format, ev.hour_format, ")
		.append("sdi.paramlistid, sdi.paramlistversionid, sdi.variantid, CAST(sdi.dataset AS NVARCHAR) AS dataset, sdi.u_departmentid,  ")
		.append("pli.paramid, pli.paramtype, pli.datatypes, ")
		.append("dpt.u_dataintdirect, dpt.u_telesurvdirect, ")
		.append("sym.aliasid, ev.u_eventid  ")
		.append("FROM u_event ev ")
		.append("JOIN s_sample sa ON sa.u_eventid = ev.u_eventid  ")
		.append("LEFT JOIN sdidata sdi ON sdi.keyid1 = sa.s_sampleid AND sdi.sdcid='Sample'  ")
		.append("JOIN department dpt ON dpt.departmentid = ev.securitydepartment ")
		.append("JOIN paramlistitem pli ON sdi.paramlistid = pli.paramlistid AND sdi.paramlistversionid = pli.paramlistversionid AND sdi.variantid = pli.variantid  ")
		.append("LEFT JOIN sdialias sym ON sym.sdcid='Param' AND sym.keyid1 = pli.paramid AND sym.aliastype =  sdi.u_departmentid  ")
		.append("WHERE ev.u_eventid IN ('").append(dsEvent.getColumnValues("neweventid", "','")).append("') ")
		.append("AND pli.datatypes != 'NC' ")
		.append("ORDER BY ev.u_eventid, sa.s_sampleid, Pli.paramlistid, Pli.paramlistversionid, Pli.variantid, Pli.paramid, Pli.paramtype, Pli.datatypes ").toString());
		//Merge informations defined at dataimport option level and event issued from event templates define at dataimport level.
		HashMap<String, String> hmFilter = new HashMap<String, String>();

		for(int i=0 ; i<dsEvent.getRowCount() ; i++){

			String sFinalEventId =  dsEvent.getValue(i, "neweventid", "");
			hmFilter.put("u_eventid", sFinalEventId);

			DataSet dsFilteredByEvent = dsEventInfo.getFilteredDataSet(hmFilter);

			dsEventInfo.addColumn("dataimportid", DataSet.STRING);
			dsEventInfo.addColumn("dataimportmethod", DataSet.STRING);
			dsEventInfo.addColumn("masterparam", DataSet.STRING);
			dsEventInfo.addColumn("u_dataimportoptid", DataSet.STRING);
			dsEventInfo.addColumn("epsilon", DataSet.STRING);
			dsEventInfo.addColumn("samplepointid", DataSet.STRING);
			dsEventInfo.addColumn("templateeventid", DataSet.STRING);

			String [] sColId = {"dataimportid", "dataimportmethod", "masterparam", "u_dataimportoptid", "epsilon", "samplepointid"};
			for(int j=0 ; j<sColId.length ; j++){
				dsFilteredByEvent.setString(-1, sColId[j], dsEvent.getValue(i, sColId[j], ""));
			}

			dsFilteredByEvent.setString(-1, "templateeventid", dsEvent.getValue(i, "eventid", ""));

		}

		dsEventInfo.sort("dataimportid, u_eventid, u_dataimportoptid, samplepointid");
		Logger.logInfo("DATAIMPORT", "dsEventInfo:");
		dsEventInfo.showData();

		Logger.logInfo("DATAIMPORT", "Procedure getEventInfo End.");

		return dsEventInfo;

	}

	/**
	 * Create events for each DataItem option. These events will be passed to the DataIntegration and Telesurveillance action.
	 * @param dsCurrentDataImport DataSet containing DataImport option information.
	 * @return dsCurrentDataImport DataSet with the new column 'neweventid' containing newly created eventid.
	 * @throws SapphireException
	 */
	private DataSet createEventFromTemplates(DataSet dsCurrentDataImport) throws SapphireException {

		Logger.logInfo("DataImport", "Procedure createEventTemplates Start...");

		DataSet dsEvent = new DataSet();

		if(dsCurrentDataImport.getRowCount() == 0)
			error("No DataImport options have been found.");

		//Create Event from template
		ActionBlock ab = new ActionBlock();
		for(int i=0 ; i<dsCurrentDataImport.getRowCount() ; i++){
			String sEventId = dsCurrentDataImport.getValue(i, "eventid", "");
			String sControlPointId = dsCurrentDataImport.getValue(i, "samplepointid", "");
			String sAN = concat("AddEventFromTemplate_", i, '_', sEventId, '_', sControlPointId);
			ab.setAction(sAN, "AddEventByTemplate", "1");
			ab.setActionProperty(sAN, "eventtemplateid", sEventId);
			ab.setActionProperty(sAN, "point", sControlPointId);
		}
		ap.processActionBlock(ab);

		//Create DataSet with new events data
		for(int i=0 ; i<dsCurrentDataImport.getRowCount() ; i++){
			String sEventId = dsCurrentDataImport.getValue(i, "eventid", "");
			String sControlPointId = dsCurrentDataImport.getValue(i, "samplepointid", "");
			String sAN = concat("AddEventFromTemplate_", i, '_', sEventId, "_", sControlPointId);
			String [] sNewEvent = ab.getActionProperty(sAN, "neweventid").split(";");
			for(int j=0 ; j<sNewEvent.length ; j++){
				dsEvent.copyRow(dsCurrentDataImport, i, 1);
				int iLastRow = dsEvent.getRowCount() - 1;
				dsEvent.setString(iLastRow, "neweventid", sNewEvent[j]);
			}
		}

		info("DataSet with new Events : ", dsEvent);

		Logger.logInfo("DataImport", "Procedure createEventTemplates End.");

		return dsEvent;

	}

	/**
	 * Check if DataBase Alias exist in the file and build the DataSet dsInfoToSubmit used to execute actions
	 * @param dsFinalEvent DataSet with new event info
	 * @param hmFiles HashMap (EventId, File Content)
	 * @throws SapphireException
	 */
	private void buildDSInfoToSubmit(DataSet dsFinalEvent, HashMap<String, ArrayList<String>> hmFiles) throws SapphireException {

		Logger.logInfo("DATAIMPORT", "Method buildDSInfoToSubmit Start...");

		for(int i=0; i<dsFinalEvent.getRowCount(); i++){

			String sEventId = dsFinalEvent.getString(i, "u_eventid", "");
			String sAliasId = dsFinalEvent.getString(i, "aliasid", "");
			String sParamId = dsFinalEvent.getString(i, "paramid", "");
			ArrayList<String> alFileContent = hmFiles.get(sEventId);
			String sCSVFileSepartor = dsFinalEvent.getString(i, "csvfile_separator", "");
			String[] sRowValue = alFileContent.get(0).split(sCSVFileSepartor);
			Logger.logDebug("DATAIMPORT", (new StringBuffer("sEventId = ")).append(sEventId));
			Logger.logDebug("DATAIMPORT", (new StringBuffer("sAliasId = ")).append(sAliasId));
			Logger.logDebug("DATAIMPORT", (new StringBuffer("Fisrt line = ")).append(sRowValue));

			if( sAliasId.equalsIgnoreCase("") ){
				Logger.logDebug("DATAIMPORT", (new StringBuffer("No Alias found in database for parameter ")).append(sAliasId).append(sParamId).append("!"));
				throw new SapphireException((new StringBuffer("No Alias found in database for parameter ")).append(sAliasId).append(sParamId).append("!").toString());
			}

			boolean bParamExist = false;
			int iColPosition = 0;
			for(int j=0; j<sRowValue.length; j++){
				Logger.logDebug("DATAIMPORT", (new StringBuffer("sRowValue[j] = ")).append(sRowValue[j]));
				if( sRowValue[j].equals(sAliasId) ){
					bParamExist = true;
					iColPosition = j;
					break;
				}
			}
			if( bParamExist ){
				Logger.logDebug("DATAIMPORT", (new StringBuffer("Alias ")).append(sAliasId).append(" found at position ").append(iColPosition));
				dsInfoToSubmit.copyRow(dsFinalEvent, i, 1);
				int iLastRowAdded = dsInfoToSubmit.getRowCount()-1;
				dsInfoToSubmit.setString(iLastRowAdded, "colpositioninfile", Integer.toString(iColPosition));
			}
			else{
				Logger.logDebug("DATAIMPORT", (new StringBuffer("Alias ")).append(sAliasId).append(" not found!"));
				throw new SapphireException((new StringBuffer("Alias ")).append(sAliasId).append(" not found in the file for Event ").append(sEventId).append("!").toString());
			}

		}

		Logger.logInfo("DATAIMMPORT", "Method setParamsNotPresent End.");

	}


	/**
	 * Check existence of files for which name must correspond to "Control point code" + "_" + "Event template code" + ".csv" found for each DataImportOptions
	 * Each DataImportOptions must have a corresponding file.
	 * The method also parse files and store file's content into an HashMap (one entry by file).
	 * @param dsDataImport DataSet containing DataImport informations
	 * @return HashMap<String, ArrayList<String>> : Key = u_dataimportoptid (unique id for couple Control point code/Event template code), value = ArrayList with as many String as lines found in the files
	 * @throws Exception
	 */
	private HashMap<String, ArrayList<String>> checkFileExistance(DataSet dsEvent) throws Exception {

		Logger.logInfo("DATAIMPORT", "Method checkFileExistance Start...");

		HashMap<String, ArrayList<String>> hmFiles = new HashMap<String, ArrayList<String>>();

		for(int i=0; i<dsEvent.getRowCount(); i++){

			String sEventId = dsEvent.getString(i, "neweventid", "");
			String sFileName = dsEvent.getString(i, "uploadfile", "");

			FileReader fr = new FileReader(sFileName);
			BufferedReader buffer = new BufferedReader(fr);
			ArrayList<String> alLines;
			try{
				alLines = new ArrayList<String>();
				String sLine = "";
				while ((sLine = buffer.readLine()) != null) {
					Logger.logDebug("DATAIMPORT", new StringBuffer("Informations read: ").append(sLine));
					alLines.add(sLine);
				}
			}
			finally{
				if(buffer != null)
					buffer.close();
				if(fr != null)
					fr.close();
			}

			hmFiles.put(sEventId, alLines);
			hmDataImportFilePath.put(sEventId, sFileName);

		}


		Logger.logDebug("DATAIMPORT", "hmDataImportFilePath:");
		Logger.logDebug("DATAIMPORT", hmDataImportFilePath);

		Logger.logInfo("DATAIMPORT", "Method checkFileExistance End.");

		return hmFiles;

	}

	/**
	 * Write messages into sapphire.log
	 * @param Message to write
	 */
	private static void info(Object o) {

		String msg = "";
		if (o == null)
			msg = "CUST_SPLIMS: NULL OBJECT";
		else
			msg = new StringBuilder("CUST_SPLIMS: ").append(o.toString()).toString();

		Logger.logInfo(msg);
		System.out.println(msg);

	}

	/**
	 * Write messages into sapphire.log
	 * @param Message to write
	 */
	private static void info(Object... objects) {
		info(concat(objects));
	}


	/**
	 * Concat String values by calling Object.toString()
	 * @param objects to concat values from
	 */
	private static String concat(Object... objects) {
		StringBuilder sb = new StringBuilder(100);
		for (int i = 0; i < objects.length; i++) {
			if (objects[i] == null)
				sb.append("NULL OBJECT");
			else if (objects[i] instanceof DataSet)
				if (((DataSet) objects[i]).getRowCount() == 0)
					sb.append("No row returned from the DataSet.");
				else
					sb.append('\n').append(objects[i].toString());
			else
				sb.append(objects[i].toString());
		}
		return sb.toString();
	}

	/**
	 * Wrapper for throwing sapphire exception.
	 * @param objects Array of object. toString method is called to get message.
	 * @throws SapphireException
	 */
	private static void error(Object... objects) throws SapphireException {
		StringBuilder sb = new StringBuilder(200);
		for (int i = 0; i < objects.length; i++) {
			if (objects[i] == null)
				sb.append("NULL");
			else
				sb.append(objects[i].toString());
		}
		throw new SapphireException(sb.toString());
	}

	/**
	 * Generate HTML code in case of Interactive Method
	 * @param sEventid Event Id
	 * @param sUploadedFile Uploaded file
	 * @return HTML code to display
	 * @throws Exception
	 */
	private StringBuilder buildHTMLOutput(String sEventid, String sUploadedFile) throws Exception{

		Logger.logInfo("DATAIMPORT", "Method buildHTMLOutput Start...");

		StringBuilder sHTML=new StringBuilder();

		sHTML.append("<center><table border=\"1\" cellpadding=\"5\" cellspacing=\"2\" frame=\"border\" bgcolor=\"gainsboro\" WIDTH=\"600\" >");

		sHTML.append("<tr BGCOLOR=\"darkgray\">");

		sHTML.append("<th>");
		sHTML.append("Date");
		sHTML.append("</th>");

		sHTML.append("<th>");
		sHTML.append("Event ID");
		sHTML.append("</th>");

		sHTML.append("<th>");
		sHTML.append("FileName");
		sHTML.append("</th>");

		sHTML.append("</tr>");

		sHTML.append("<tr>");
		//Date
		sHTML.append("<td valign=MIDDLE align=MIDDLE WIDTH=\"20%\"><b>");
		sHTML.append("N/A");
		sHTML.append("</b></td>");
		//Event
		sHTML.append("<td valign=MIDDLE align=MIDDLE WIDTH=\"30%\"><b>");
		sHTML.append(sEventid);
		sHTML.append("</b></td>");
		//File Name
		sHTML.append("<td valign=MIDDLE align=MIDDLE WIDTH=\"50%\"><b>");
		sHTML.append(sUploadedFile);
		sHTML.append("</b></td>");

		sHTML.append("</tr>");

		sHTML.append("</table></center>");
		return sHTML;

	}


}

