package sapphire.custom.danoneworld;

import java.io.BufferedReader;

import java.io.File;
import java.io.FileReader;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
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
import sapphire.util.StringUtil;
import sapphire.xml.PropertyList;

public class DataImport extends BaseAction {

    QueryProcessor qp;
    ActionProcessor ap;

    private String sImportDataPath;
    private String sImportType;
    final static int TASK_OFFSET = 1;



    /**
     * Dataset containing informations on Event Template and Analysis which will be added on sample (used for check Alias and MasterParam and Limit))
     */
    private DataSet dsEventTmplInfo;

    /**
     * Dataset containing informations
     *  - on Event Template and Analysis which will be added on sample
     *  - on uploadfile and dataimport and index on alias in file;
     */
    private DataSet dsFileAndEventInfo;

    /**
     * DataSet containing all checking errors informations
     * option of all selected data import.
     */
    private DataSet dsErrorInfo;


    /**
     * Hold, for each dataimport option (key of the map) the lines (value of the map) of the file
     */
    private HashMap<String, ArrayList<String>> hmFilesInfo;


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

            if(dsErrorInfo.getRowCount()>0){
                setCheckingError();
            }

            @SuppressWarnings("unchecked")
            ArrayList<DataSet> alGroupedByDataImportId = dsDBDataImport.getGroupedDataSets("dataimportid");

            for (DataSet dsCurrentDataImport : alGroupedByDataImportId) {

                //For each Data Import selected

                //Init Variables
              //  initDataImportLevelVariables();

                //Add more lines regarding files
                updateDSDataImport(dsCurrentDataImport);
                if(dsErrorInfo.getRowCount()>0){
                    setCheckingError();
                }

                if(getEventsTmplInfo(dsCurrentDataImport)){
                    setCheckingError();
                }

                hmFilesInfo=getFileInfo(dsCurrentDataImport);


                if(checkNbColumnIntegrity(dsCurrentDataImport)){
                    setCheckingError();
                }

                if(sImportType.equals("datafiltered")){
                    if(checkMasterParam(dsCurrentDataImport)){
                        setCheckingError();
                    }
                }

                if(checkAliasParam(dsCurrentDataImport)){
                    setCheckingError();
                }


                if(checkDateHourFormat(dsCurrentDataImport)){
                    setCheckingError();
                }

                if(checkNumericFormatAndLimit(dsCurrentDataImport)){
                    setCheckingError();
                }


                createEventFromTemplates();

                String sbOutput=addHydreToDoList();
                props.setProperty("out_html", sbOutput.toString());


            }


        }
        catch(SapphireException e){
            e.printStackTrace();
            throw new SapphireException("DATAIMPORT",e.getMessage());
        }catch(Exception e){
            e.printStackTrace();
            throw new SapphireException("DATAIMPORT",e.getMessage());
        }

        Logger.logInfo("DATAIMPORT", "Action DataImport End.");

    }

    /**
     * Set Error Message and set an Exception
     * @throws SapphireException
     */
    private void setCheckingError() throws SapphireException {
        Logger.logInfo("DataImport", "Procedure setCheckingError Start...");

        if(dsErrorInfo.getRowCount()>0){
            StringBuffer sbErrorMsg=new StringBuffer("<B>Checking failed...</B><BR>");
            dsErrorInfo.sort("type");
            ArrayList AlTypeError=dsErrorInfo.getGroupedDataSets("type");


            for(int i=0;i<AlTypeError.size();i++){
                @SuppressWarnings("unused")
                DataSet dsOneTypeError=(DataSet)AlTypeError.get(i);
                sbErrorMsg.append("<BR>");
                sbErrorMsg.append("<CENTER><TABLE BORDER=\"1\" BORDERCOLOR=\"black\" cellpadding=\"5\" cellspacing=\"2\" WIDTH=\"600\" >");
                sbErrorMsg.append("<TR>");
                sbErrorMsg.append("<TH valign=MIDDLE align=LEFT BGCOLOR=\"darkgray\"><B>Error Type</B></TH>");
                sbErrorMsg.append("<TD valign=MIDDLE align=CENTER BGCOLOR=\"darkgray\"><B>").append(dsOneTypeError.getValue(0,"type")).append("</B></TD>");
                sbErrorMsg.append("</TR>");
                for(int j=0;j<dsOneTypeError.getRowCount();j++){
                    //sbErrorMsg.append("<BR>");
                	sbErrorMsg.append("<TR><TH COLSPAN=2 BGCOLOR=\"darkgray\"></TH>");
                    sbErrorMsg.append("<TR><TH valign=MIDDLE align=LEFT BGCOLOR=\"darkgray\"><B>Filename</B></TH><TD valign=MIDDLE align=LEFT>").append(dsOneTypeError.getValue(j,"filename")).append("</TD>");
                    sbErrorMsg.append("<TR><TH valign=MIDDLE align=LEFT BGCOLOR=\"darkgray\"><B>Info</B></TH><TD valign=MIDDLE align=LEFT>").append(dsOneTypeError.getValue(j,"errormsg")).append("</TD>");
                }
                sbErrorMsg.append("</TABLE></CENTER>");
            }
            sbErrorMsg.append("<BR>");

            Logger.logInfo("DataImport", new StringBuffer("sbErrorMsg = ").append(sbErrorMsg).toString());
            throw new SapphireException(sbErrorMsg.toString());
        }

        Logger.logInfo("DataImport", "Procedure setCheckingError End...");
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

        dsErrorInfo=new DataSet();
        dsErrorInfo.addColumn("filename",DataSet.STRING);
        dsErrorInfo.addColumn("dataimportid",DataSet.STRING);
        dsErrorInfo.addColumn("dataimportoptid",DataSet.STRING);
        dsErrorInfo.addColumn("type",DataSet.STRING);
        dsErrorInfo.addColumn("errormsg",DataSet.STRING);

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
            if(!sStatus.equals("Initial")){
                error("Only one data import at Initial status can be selected");
            }
            if(sImportType.equals("datafiltered")){
                if(dsDataImport.getValue(i,"epsilon","").equals("")||dsDataImport.getValue(i,"masterparam","").equals("")){
                    int iRow=dsErrorInfo.addRow();
                    dsErrorInfo.setString(iRow, "filename",new StringBuffer(dsDataImport.getValue(i,"samplepointid","")).append("_").append(dsDataImport.getValue(i,"eventid","")).append("XXXX.csv").toString());
                    dsErrorInfo.setString(iRow, "dataimportid",dsDataImport.getValue(i,"dataimportid",""));
                    dsErrorInfo.setString(iRow, "dataimportoptid",dsDataImport.getValue(i,"u_dataimportoptid",""));
                    dsErrorInfo.setString(iRow, "type","Mandatory Fields");
                    dsErrorInfo.setString(iRow, "errormsg","Epsilon or/and Master Param is/are missing");
                }
            }
        }



        Logger.logInfo("DataImport", "Procedure getDataImportInformations End.");

        return dsDataImport;
    }



    private void updateDSDataImport(DataSet dsCurrentDataImport) throws Exception{

        Logger.logInfo("DATAIMPORT", "Method updateDSDataImport Start...");

        //Add a column to store file to import
        dsCurrentDataImport.addColumn("uploadfile", DataSet.STRING);



        for(int i=dsCurrentDataImport.getRowCount()-1; i>=0; i--){

            String sControlPointId = dsCurrentDataImport.getValue(i, "samplepointid", "");
            String sEventId = dsCurrentDataImport.getValue(i, "eventid", "");

            StringBuffer sbBeginFileName = new StringBuffer().append(sControlPointId).append("_").append(sEventId);

            File[] fFileDir = new File(sImportDataPath).listFiles();

            boolean bFileFound = false;
            boolean bMorethanOneFile=false;
            for(int j=0 ; j<fFileDir.length ; j++){

                if( fFileDir[j].getName().startsWith(sbBeginFileName.toString()) ){

                    if( bFileFound ){
                        //A file has already been found so add a line
                    	bMorethanOneFile=true;
                    	Logger.logInfo("DATAIMPORT", new StringBuffer("More than One File has been found for file ").append(sbBeginFileName).append("XXXX.csv").toString());
                        //dsCurrentDataImport.copyRow(i, 1);
                        //dsCurrentDataImport.setString(dsCurrentDataImport.getRowCount()-1, "uploadfile", fFileDir[j].getAbsolutePath());
                    }
                    else{
                        //First file found
                        bFileFound = true;
                        dsCurrentDataImport.setString(i, "uploadfile", fFileDir[j].getAbsolutePath());
                    }

                }

            }
            if(!bFileFound) {
                int iRow=dsErrorInfo.addRow();
                dsErrorInfo.setString(iRow, "filename",new StringBuffer(sbBeginFileName).append("XXXX.csv").toString());
                dsErrorInfo.setString(iRow, "dataimportid",dsCurrentDataImport.getValue(i,"dataimportid",""));
                dsErrorInfo.setString(iRow, "dataimportoptid",dsCurrentDataImport.getValue(i,"u_dataimportoptid",""));
                dsErrorInfo.setString(iRow, "type","Presence of one file");
                dsErrorInfo.setString(iRow, "errormsg",new StringBuffer("No file found on Data Repository (").append(sImportDataPath).append(").").toString());
            }else if(bMorethanOneFile){
            	int iRow=dsErrorInfo.addRow();
                dsErrorInfo.setString(iRow, "filename",new StringBuffer(sbBeginFileName).append("XXXX.csv").toString());
                dsErrorInfo.setString(iRow, "dataimportid",dsCurrentDataImport.getValue(i,"dataimportid",""));
                dsErrorInfo.setString(iRow, "dataimportoptid",dsCurrentDataImport.getValue(i,"u_dataimportoptid",""));
                dsErrorInfo.setString(iRow, "type","Presence of one file");
                dsErrorInfo.setString(iRow, "errormsg",new StringBuffer("More than one file has been found on Data Repository (").append(sImportDataPath).append(").").toString());
            }


        }

        dsCurrentDataImport.sort("u_dataimportoptid");
        Logger.logInfo("DATAIMPORT", "DSDataImport:");
        dsCurrentDataImport.showData();

        Logger.logInfo("DATAIMPORT", "Method updateDSDataImport End.");

    }

    private boolean getEventsTmplInfo(DataSet dsCurrentDataImport) throws Exception {
        Logger.logInfo("DataImport", "Method getEventsTmplInfo Start...");
        boolean bErrorFound=false;
        dsEventTmplInfo=new DataSet();
        String sDistinctEventTmp=OpalUtil.getUniqueValues(dsCurrentDataImport.getColumnValues("eventid",";"),";");


        StringBuilder sbSQL = new StringBuilder("SELECT ev.u_eventid, DECODE(ev.csvfile_separator, 'comma', ',', 'semicolon', ';', '' ) AS csvfile_separator, ev.decimal_separator, ")
        .append("ev.date_format, ev.hour_format, ")
        .append("s.s_sampleid, sd.paramlistid, sd.paramlistversionid, sd.variantid, sd.dataset, CAST(sd.dataset AS NVARCHAR) instance, sd.u_departmentid ")
        .append("FROM u_event ev ")
        .append("JOIN u_requestsample rs ON rs.u_eventid=ev.u_eventid ")
        .append("JOIN s_sample s ON s.s_sampleid=rs.s_sampleid ")
        .append("JOIN sdidata sd ON sd.sdcid='Sample' and sd.keyid1=s.s_sampleid ")
        .append("WHERE ev.u_eventid in ('").append(sDistinctEventTmp.replaceAll(";","','")).append("') ")
        .append("ORDER BY ev.u_eventid, s_sampleid, sd.paramlistid, sd.variantid, sd.paramlistversionid, sd.dataset ");
        DataSet dsEventTmplInfo1 = qp.getSqlDataSet(sbSQL.toString());

        Logger.logInfo("DataImport","***CUSTOM INFO dsEventTmplInfo1 ");
        dsEventTmplInfo1.showData();

        //get Analyse Info (must be Active and version max in all Active Paramlist)
        String sDistinctParamlistids=OpalUtil.getUniqueValues(dsEventTmplInfo1.getColumnValues("paramlistid",";"),";");
        sbSQL = new StringBuilder("SELECT max(p1.paramlistversionid) versionid, p1.paramlistid, p1.variantid, p1.securitydepartment ")
        .append("FROM paramlist p1 ")
        .append("WHERE p1.paramlistid IN ('").append(sDistinctParamlistids.replaceAll(";","','")).append("') ")
        //.append("AND p1.securitydepartment='").append(connectionInfo.getDefaultDepartment()).append("' ")
        .append("AND p1.versionstatus='A' ")
        .append("GROUP BY p1.paramlistid, p1.variantid, p1.securitydepartment ");
        DataSet dsParamListActiveInfo = qp.getSqlDataSet(sbSQL.toString());

        Logger.logInfo("DataImport","***CUSTOM INFO dsParamListActiveInfo ");
        dsParamListActiveInfo.showData();

        //get Alias and Limit Info
        sbSQL = new StringBuilder("SELECT paramlistitem.paramlistid, paramlistitem.paramlistversionid, paramlistitem.variantid, ")
        .append("paramlistitem.paramid, paramlistitem.paramtype, paramlistitem.datatypes, ")
        .append("sym.aliastype, sym.aliasid, ")
        .append("paramlimits.limittypeid, paramlimits.operator, paramlimits.value1, paramlimits.value2 ")//, p1.securitydepartment, p1.paramlistid, p1.variantid, p1.securitydepartment ")
        .append("FROM paramlistitem ")
        .append("LEFT JOIN sdialias sym ON sym.sdcid='Param' AND sym.keyid1 = paramlistitem.paramid ")//AND sym.aliastype =  sdi.u_departmentid ")
        .append("LEFT JOIN paramlimits ON paramlimits.paramlistid=paramlistitem.paramlistid and paramlimits.paramlistversionid=paramlistitem.paramlistversionid AND paramlimits.variantid=paramlistitem.variantid ")
        .append("AND paramlimits.paramid=paramlistitem.paramid AND paramlimits.paramtype=paramlistitem.paramtype ")
        .append("WHERE paramlistitem.paramlistid IN ('").append(sDistinctParamlistids.replaceAll(";","','")).append("') ")
        .append("ORDER BY paramlistitem.paramlistid, paramlistitem.paramlistversionid, paramlistitem.variantid ");
        DataSet dsParamAlias = qp.getSqlDataSet(sbSQL.toString());
        Logger.logInfo("DataImport","***CUSTOM INFO dsParamAlias ");
        dsParamAlias.showData();

        HashMap<String,String> hmFilter=null;

        for(int i=0;i<dsEventTmplInfo1.getRowCount();i++){
        	Logger.logDebug("DataImport",new StringBuffer("****CUSTOM INFO: dsEventTmplInfo1 ").append(i).append(" et row =").append(dsEventTmplInfo1.getRowCount()).toString());
        	hmFilter=new HashMap<String,String>();
            hmFilter.put("paramlistid",dsEventTmplInfo1.getValue(i,"paramlistid",""));
            hmFilter.put("variantid",dsEventTmplInfo1.getValue(i,"variantid",""));
            Logger.logDebug("DataImport",new StringBuffer("****CUSTOM INFO: Search Active version for paramlistid= ").append(dsEventTmplInfo1.getValue(i,"paramlistid","")).append(" and variantid ").append(dsEventTmplInfo1.getValue(i,"variantid","")).toString());
            DataSet dsOneVersionActive=dsParamListActiveInfo.getFilteredDataSet(hmFilter);
            if(dsOneVersionActive.getRowCount()>0){
            	dsEventTmplInfo1.setString(i,"paramlistversionid",dsOneVersionActive.getValue(0,"versionid",""));
                Logger.logDebug("DataImport",new StringBuffer("****CUSTOM INFO: paramlistversionid = ").append(dsOneVersionActive.getValue(0,"versionid","")).toString());
                if(dsEventTmplInfo1.getValue(i,"u_departmentid","").equals("")){
                	getDepartmentAnalyse(i,dsEventTmplInfo1,dsCurrentDataImport);
                }

                hmFilter.put("paramlistversionid",dsEventTmplInfo1.getValue(i,"paramlistversionid",""));
                Logger.logDebug("DataImport",new StringBuffer("****CUSTOM INFO: hmFilter before dsOneParamList").append(hmFilter.toString()).toString());
                DataSet dsOneParamList=dsParamAlias.getFilteredDataSet(hmFilter);


                for(int j=0;j<dsOneParamList.getRowCount();j++){
                    if(dsOneParamList.getValue(j,"aliasid","").equals("")){
                        bErrorFound=true;
                        int iRowError=dsErrorInfo.addRow();
                        dsErrorInfo.setString(iRowError, "filename","NA");
                        dsErrorInfo.setString(iRowError, "dataimportid","NA");
                        dsErrorInfo.setString(iRowError, "dataimportoptid","NA");
                        dsErrorInfo.setString(iRowError, "eventtemplateid",dsEventTmplInfo.getValue(i,"u_eventid",""));
                        dsErrorInfo.setString(iRowError, "type","Alias");
                        dsErrorInfo.setString(iRowError, "errormsg",new StringBuffer("No alias defined on parameter \"").append(dsOneParamList.getValue(j,"paramid","")).append("\" = > Please contact the administrator.").toString());

                    }else{

                    	if(dsOneParamList.getValue(j,"aliastype","").equals(dsEventTmplInfo1.getValue(i,"u_departmentid",""))){
                    		dsEventTmplInfo.copyRow(dsEventTmplInfo1,i,1);
                    		int iCurrentRow=dsEventTmplInfo.getRowCount()-1;
                            /*if(bNeedToAddARow){
                                dsEventTmplInfo.copyRow(iCurrentRow,1);
                                iCurrentRow=dsEventTmplInfo.getRowCount()-1;
                            }
                            bNeedToAddARow=true;*/
                            dsEventTmplInfo.setString(iCurrentRow,"paramid",dsOneParamList.getValue(j,"paramid",""));
                            dsEventTmplInfo.setString(iCurrentRow,"paramtype",dsOneParamList.getValue(j,"paramtype",""));
                            dsEventTmplInfo.setString(iCurrentRow,"datatypes",dsOneParamList.getValue(j,"datatypes",""));
                            dsEventTmplInfo.setString(iCurrentRow,"aliasid",dsOneParamList.getValue(j,"aliasid",""));
                            dsEventTmplInfo.setString(iCurrentRow,"limittypeid",dsOneParamList.getValue(j,"limittypeid",""));
                            dsEventTmplInfo.setString(iCurrentRow,"operator",dsOneParamList.getValue(j,"operator",""));
                            dsEventTmplInfo.setString(iCurrentRow,"value1",dsOneParamList.getValue(j,"value1",""));
                            dsEventTmplInfo.setString(iCurrentRow,"value2",dsOneParamList.getValue(j,"value2",""));
                        }
                    }
                }


            }else{
                bErrorFound=true;
                int iRowError=dsErrorInfo.addRow();
                dsErrorInfo.setString(iRowError, "filename","NA");
                dsErrorInfo.setString(iRowError, "dataimportid","NA");
                dsErrorInfo.setString(iRowError, "dataimportoptid","NA");
                dsErrorInfo.setString(iRowError, "eventtemplateid",dsEventTmplInfo.getValue(i,"u_eventid",""));
                dsErrorInfo.setString(iRowError, "type","Analyse Active Version");
                dsErrorInfo.setString(iRowError, "errormsg",new StringBuffer("Analyse \"").append(dsEventTmplInfo1.getValue(i,"paramlistid","")).append("\" (variant\"").append(dsEventTmplInfo1.getValue(i,"variantid","")).append("\") in Active version doesn't exist in database.").toString());
            }


        }
        dsEventTmplInfo.sort("u_eventid,s_sampleid,paramlistid, paramlistversionid,variantid,paramid,paramtype");
        Logger.logInfo("DataImport","***CUSTOM INFO dsEventTmplInfo with parameter (limit and Alias And Active Version) ");
        dsEventTmplInfo.showData();



        Logger.logInfo("DataImport", "Method getEventsTmplInfo End...");
        return bErrorFound;
    }

    /**
     * Update field u_departmentid in DataSet dsEventTmplInfo
     * Do same as done in Rules Sample method preAddDataSet : search department in u_cbudept with the securitydepartment of Samplepoint
     * @param iCurrentRow
     * @param dsEventTmplInfo
     * @param dsCurrentDataImport
     * @throws Exception
     */
    private void getDepartmentAnalyse(int iCurrentRow, DataSet dsEventTmplInfo,DataSet dsCurrentDataImport ) throws Exception{
    	Logger.logInfo("DataImport", "Method getDepartmentAnalyse Start...");
    	HashMap<String,String> hmFilter=new HashMap<String,String>();
    	hmFilter.put("eventid",dsEventTmplInfo.getValue(iCurrentRow,"u_eventid",""));
    	DataSet dsSamplePoint=dsCurrentDataImport.getFilteredDataSet(hmFilter);

    	String sSQL=new StringBuilder("SELECT u_cbudept.departmentid ")
		.append("FROM u_cbudept ")
		.append("WHERE u_cbudept.u_sdcid = 'ParamList' ")
		.append("AND u_cbudept.u_keyid1 = '").append(dsEventTmplInfo.getValue(iCurrentRow,"paramlistid","")).append("' ")
		.append("AND u_cbudept.u_keyid2 = '").append(dsEventTmplInfo.getValue(iCurrentRow,"paramlistversionid","")).append("' ")
		.append("AND u_cbudept.u_keyid3 = '").append(dsEventTmplInfo.getValue(iCurrentRow,"variantid","")).append("' ")
		.append("AND u_cbudept.cbu in (select securitydepartment from s_samplepoint ")
		.append("where s_samplepointid = '").append(dsSamplePoint.getString(0, "samplepointid")).append("') ").toString();
    	DataSet dsDefaultLabo = qp.getSqlDataSet(sSQL);
    	dsDefaultLabo.showData();
		if(dsDefaultLabo.getRowCount()!=0){
			dsEventTmplInfo.setString(iCurrentRow, "u_departmentid", dsDefaultLabo.getValue(0, "departmentid", ""));
		}

    	Logger.logInfo("DataImport", "Method getDepartmentAnalyse End...");
    }

    /**
     * Read Files
     * Return Files Info in a HashMap
     * @param sFilename
     * @throws ActionException
     */
    private HashMap<String, ArrayList<String>> getFileInfo(DataSet dsCurrentDataImport) throws Exception {

        Logger.logInfo("DataImport", "Method getFileInfo Start...");

        HashMap<String, ArrayList<String>> hmFiles=new HashMap<String, ArrayList<String>>();

        for(int i=0; i<dsCurrentDataImport.getRowCount(); i++){

            String sDataImportOptID = dsCurrentDataImport.getString(i, "u_dataimportoptid", "");
            String sFileName = dsCurrentDataImport.getString(i, "uploadfile", "");
            Logger.logDebug("DATAIMPORT",new StringBuffer("*****CUSTOM INFO: sDataImportOptID=").append(sDataImportOptID).toString());
            Logger.logDebug("DATAIMPORT",new StringBuffer("*****CUSTOM INFO: sFileName=").append(sFileName).toString());

            FileReader fr = new FileReader(sFileName);
            BufferedReader buffer = new BufferedReader(fr);
            ArrayList<String> alLines;
            String sLine;

            try{
                alLines = new ArrayList<String>();
                sLine = "";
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

            hmFiles.put(sFileName, alLines);
            //hmDataImportFilePath.put(sEventId, sFileName);

        }

        Logger.logInfo("DataImport", "Method getFileInfo END...");

        return hmFiles;
    }

    /**
     * Check for each file "All lines must have the same number of columns in one file"
     * @param dsCurrentDataImport
     * @param hmFilesInfo
     * @param dsEventInfo
     * @return
     * @throws Exception
     */
    private boolean checkNbColumnIntegrity(DataSet dsCurrentDataImport) throws Exception{
        Logger.logInfo("DataImport", "Method checkIntegrity START...");
        boolean bErrorFound=false;
        for(int iRow=0;iRow<dsCurrentDataImport.getRowCount();iRow++){
            //size of line must be the same:
            String sUploadFile=dsCurrentDataImport.getValue(iRow,"uploadfile","");
            String sEventid=dsCurrentDataImport.getValue(iRow,"eventid","");
            String sCSVFileSeparator=dsEventTmplInfo.getValue(dsEventTmplInfo.findRow(new StringBuffer("u_eventid=").append(sEventid).toString()),"csvfile_separator",";");
            if( sCSVFileSeparator.equals("comma") || sCSVFileSeparator.equals(",")){
                sCSVFileSeparator=",";
            }
            else if( sCSVFileSeparator.equals("semicolon") || sCSVFileSeparator.equals(";") ){
                sCSVFileSeparator=";";
            }

            ArrayList<String> alCurrentFileInfo=hmFilesInfo.get(sUploadFile);
            int nbColumnOK=-1;
            StringBuffer sbLineError=new StringBuffer("");
            for(int i=0;i<alCurrentFileInfo.size();i++){
                String sOneLine=alCurrentFileInfo.get(i);
                if(i==0){
                    nbColumnOK=StringUtil.split(sOneLine,sCSVFileSeparator).length;
                }else{
                    if(StringUtil.split(sOneLine,sCSVFileSeparator).length!=nbColumnOK){
                        Logger.logInfo("DataImport", new StringBuffer("****CUSTOM INFO: ERROR nbcolumns in line = ").append(i).toString());;
                        sbLineError.append(";").append((i+1));
                    }
                }
            }
            if(sbLineError.length()>0){
                bErrorFound=true;
                int iRowError=dsErrorInfo.addRow();
                dsErrorInfo.setString(iRowError, "filename",sUploadFile);
                dsErrorInfo.setString(iRowError, "dataimportid",dsCurrentDataImport.getValue(iRow,"dataimportid",""));
                dsErrorInfo.setString(iRowError, "dataimportoptid",dsCurrentDataImport.getValue(iRow,"u_dataimportoptid",""));
                dsErrorInfo.setString(iRowError, "type","Size of the file : All lines must have the same number of columns");
                dsErrorInfo.setString(iRowError, "errormsg",new StringBuffer("Extra or less Column in line \"").append(sbLineError.toString().substring(1)).append("\".").toString());
            }
        }

        Logger.logInfo("DataImport",new StringBuffer("****CUSTOM INFO: ERROR bErrorFound = ").append(bErrorFound).toString());
        Logger.logInfo("DataImport", "Method checkIntegrity END...");
        return bErrorFound;
    }

    /**
     * Check if MasterParam defined on dataimportopt is present in the file and in analyse linked to the event template
     * @param dsCurrentDataImport
     * @param hmFilesInfo
     * @param dsEventInfo
     * @return
     * @throws Exception
     */
    private boolean checkMasterParam(DataSet dsCurrentDataImport) throws Exception{
        Logger.logInfo("DataImport", "Method checkMasterParam START...");
        boolean bErrorFound=false;


        for(int iRow=0;iRow<dsCurrentDataImport.getRowCount();iRow++){
            //Master Param must exits in File and On Analyse on Sample linked to Event Template
            String sMasterParam=dsCurrentDataImport.getValue(iRow,"masterparam","");
            String sEventTmplID=dsCurrentDataImport.getValue(iRow,"eventid","");
            String sUploadFile=dsCurrentDataImport.getValue(iRow,"uploadfile","");

            HashMap<String, String> hmFilter = new HashMap<String, String>();
            hmFilter.put("paramid", sMasterParam);
            hmFilter.put("u_eventid", sEventTmplID);
            DataSet dsMasterParamInfo=dsEventTmplInfo.getFilteredDataSet(hmFilter);

            if(!(dsMasterParamInfo.getRowCount()>0)){
                bErrorFound=true;
                int iRowError=dsErrorInfo.addRow();
                dsErrorInfo.setString(iRowError, "filename",sUploadFile);
                dsErrorInfo.setString(iRowError, "dataimportid",dsCurrentDataImport.getValue(iRow,"dataimportid",""));
                dsErrorInfo.setString(iRowError, "dataimportoptid",dsCurrentDataImport.getValue(iRow,"u_dataimportoptid",""));
                dsErrorInfo.setString(iRowError, "type","Master Param");
                dsErrorInfo.setString(iRowError, "errormsg",new StringBuffer("Master Param  \"").append(sMasterParam).append("\" isn't present in analyses linked to the event template \"").append(sEventTmplID).append("\".").toString());
            }else{
                //get AliasId present In file (first line in the file)
                String sCSVFileSeparator=dsMasterParamInfo.getValue(0,"csvfile_separator",";");
                if( sCSVFileSeparator.equals("comma") || sCSVFileSeparator.equals(",")){
                    sCSVFileSeparator=",";
                }
                else if( sCSVFileSeparator.equals("semicolon") || sCSVFileSeparator.equals(";") ){
                    sCSVFileSeparator=";";
                }

                String []sFirstLineColumnName=StringUtil.split(hmFilesInfo.get(sUploadFile).get(0),sCSVFileSeparator);
                boolean bAliasFound=false;
                for(int j=0;j<sFirstLineColumnName.length;j++){
                    hmFilter = new HashMap<String, String>();
                    hmFilter.put("aliasid",sFirstLineColumnName[j]);
                    DataSet dsAliasid=dsMasterParamInfo.getFilteredDataSet(hmFilter);
                    if(dsAliasid.getRowCount()>0){
                        bAliasFound=true;
                        break;
                    }
                }
                if(!bAliasFound){
                    bErrorFound=true;
                    int iRowError=dsErrorInfo.addRow();
                    dsErrorInfo.setString(iRowError, "filename",sUploadFile);
                    dsErrorInfo.setString(iRowError, "dataimportid",dsCurrentDataImport.getValue(iRow,"dataimportid",""));
                    dsErrorInfo.setString(iRowError, "dataimportoptid",dsCurrentDataImport.getValue(iRow,"u_dataimportoptid",""));
                    dsErrorInfo.setString(iRowError, "type","Master Param");
                    dsErrorInfo.setString(iRowError, "errormsg",new StringBuffer("Master Param  \"").append(sMasterParam).append("\" don’t match with any column.").toString());
                }
            }
        }

        Logger.logInfo("DataImport",new StringBuffer("****CUSTOM INFO: ERROR bErrorFound = ").append(bErrorFound).toString());
        Logger.logInfo("DataImport", "Method checkMasterParam END...");

        return bErrorFound;
    }

    /**
     * Check if Alias ID (name of column in file) is an alias ID defined in analyse linked to the event template
     * @param dsCurrentDataImport
     * @param hmFilesInfo
     * @param dsEventInfo
     * @return
     * @throws Exception
     */
    private boolean checkAliasParam(DataSet dsCurrentDataImport) throws Exception{
        Logger.logInfo("DataImport", "Method checkAliasParam START...");
        boolean bErrorFound=false;

        dsFileAndEventInfo=new DataSet();
        for(int iRow=0;iRow<dsCurrentDataImport.getRowCount();iRow++){


            String sEventTmplID=dsCurrentDataImport.getValue(iRow,"eventid","");
            String sUploadFile=dsCurrentDataImport.getValue(iRow,"uploadfile","");

            HashMap<String, String> hmFilter = new HashMap<String, String>();
            hmFilter.put("u_eventid", sEventTmplID);
            DataSet dsCurrentEventInfo=dsEventTmplInfo.getFilteredDataSet(hmFilter);

            if(!(dsCurrentEventInfo.getRowCount()>0)){
                bErrorFound=true;
                int iRowError=dsErrorInfo.addRow();
                dsErrorInfo.setString(iRowError, "filename",sUploadFile);
                dsErrorInfo.setString(iRowError, "dataimportid",dsCurrentDataImport.getValue(iRow,"dataimportid",""));
                dsErrorInfo.setString(iRowError, "dataimportoptid",dsCurrentDataImport.getValue(iRow,"u_dataimportoptid",""));
                dsErrorInfo.setString(iRowError, "type","Alias");
                dsErrorInfo.setString(iRowError, "errormsg",new StringBuffer("No analyse linked to the event template \"").append(sEventTmplID).append("\".").toString());
            }else{
                //get AliasId present In file (first line in the file )
                String sCSVFileSeparator=dsCurrentEventInfo.getValue(0,"csvfile_separator",";");
                if( sCSVFileSeparator.equals("comma") || sCSVFileSeparator.equals(",")){
                    sCSVFileSeparator=",";
                }
                else if( sCSVFileSeparator.equals("semicolon") || sCSVFileSeparator.equals(";") ){
                    sCSVFileSeparator=";";
                }

                String []sFirstLineColumnName=StringUtil.split(hmFilesInfo.get(sUploadFile).get(0),sCSVFileSeparator);


                for(int j=0;j<dsCurrentEventInfo.getRowCount();j++){
                    boolean bAliasFound=false;
                    String sParamid=dsCurrentEventInfo.getValue(j,"paramid","");
                    String sAliasid=dsCurrentEventInfo.getValue(j,"aliasid","");

                    int iColPosition = 0;
                    for(int k=0; k<sFirstLineColumnName.length; k++){
                        if( sFirstLineColumnName[k].trim().equals(sAliasid) ){
                            bAliasFound = true;
                            //iColPosition = j;
                            iColPosition = k;
                            break;
                        }
                    }
                    if(bAliasFound){
                        dsFileAndEventInfo.copyRow(dsCurrentEventInfo, j, 1);
                        int iLastRowAdded = dsFileAndEventInfo.getRowCount()-1;

                        dsFileAndEventInfo.setNumber(iLastRowAdded, "colpositioninfile", iColPosition);
                        dsFileAndEventInfo.setString(iLastRowAdded, "uploadfile",sUploadFile);
                        dsFileAndEventInfo.setString(iLastRowAdded, "u_dataimportoptid",dsCurrentDataImport.getValue(iRow,"u_dataimportoptid",""));
                        dsFileAndEventInfo.setString(iLastRowAdded, "dataimportid",dsCurrentDataImport.getValue(iRow,"dataimportid",""));
                        dsFileAndEventInfo.setString(iLastRowAdded, "masterparam",dsCurrentDataImport.getValue(iRow,"masterparam",""));
                        dsFileAndEventInfo.setString(iLastRowAdded, "epsilon",dsCurrentDataImport.getValue(iRow,"epsilon",""));
                        dsFileAndEventInfo.setString(iLastRowAdded, "eventid",dsCurrentDataImport.getValue(iRow,"eventid",""));
                        dsFileAndEventInfo.setString(iLastRowAdded, "dataimportmethod",dsCurrentDataImport.getValue(iRow,"dataimportmethod",""));
                        dsFileAndEventInfo.setString(iLastRowAdded, "samplepointid",dsCurrentDataImport.getValue(iRow,"samplepointid",""));
                    }else{
                        bErrorFound=true;
                        int iRowError=dsErrorInfo.addRow();
                        dsErrorInfo.setString(iRowError, "filename",sUploadFile);
                        dsErrorInfo.setString(iRowError, "dataimportid",dsCurrentDataImport.getValue(iRow,"dataimportid",""));
                        dsErrorInfo.setString(iRowError, "dataimportoptid",dsCurrentDataImport.getValue(iRow,"u_dataimportoptid",""));
                        dsErrorInfo.setString(iRowError, "type","Alias");
                        dsErrorInfo.setString(iRowError, "errormsg",new StringBuffer("No Alias found for parameter \"").append(sParamid).append("\" in file => Please contact the administrator.").toString());
                    }
                }
            }

        }
        Logger.logInfo("DataImport","***************CUSTOM INFO: dsFileAndEventInfo");
        dsFileAndEventInfo.showData();
        Logger.logInfo("DataImport",new StringBuffer("****CUSTOM INFO: ERROR bErrorFound = ").append(bErrorFound).toString());
        Logger.logInfo("DataImport", "Method checkAliasParam END...");

        return bErrorFound;


    }


    /**
     * Check if Date and Hour Format in File :
     * format must be the same as defined on Event Template
     * and Date must be > 1940
     * @param dsCurrentDataImport
     * @param hmFilesInfo
     * @param dsEventInfo
     * @return
     * @throws Exception
     */
    private boolean checkDateHourFormat(DataSet dsCurrentDataImport) throws Exception{
        Logger.logInfo("DataImport", "Method checkDateHourFormat START...");
        boolean bErrorFound=false;

        for(int iRow=0;iRow<dsCurrentDataImport.getRowCount();iRow++){


            String sEventTmplID=dsCurrentDataImport.getValue(iRow,"eventid","");
            String sUploadFile=dsCurrentDataImport.getValue(iRow,"uploadfile","");

            HashMap<String, String> hmFilter = new HashMap<String, String>();
            hmFilter.put("u_eventid", sEventTmplID);
            DataSet dsCurrentEventInfo=dsEventTmplInfo.getFilteredDataSet(hmFilter);

            if(dsCurrentEventInfo.getRowCount()>0){

                String sCSVFileSeparator=dsCurrentEventInfo.getValue(0,"csvfile_separator",";");
                if( sCSVFileSeparator.equals("comma") || sCSVFileSeparator.equals(",")){
                    sCSVFileSeparator=",";
                }
                else if( sCSVFileSeparator.equals("semicolon") || sCSVFileSeparator.equals(";") ){
                    sCSVFileSeparator=";";
                }
                String sDateFormat=dsCurrentEventInfo.getValue(0,"date_format","");
                String sHourFormat=dsCurrentEventInfo.getValue(0,"hour_format","");
                boolean formatOK=true;
                try{
                	@SuppressWarnings("unused")
					SimpleDateFormat sdf= new SimpleDateFormat(new StringBuffer(sDateFormat.toString()).append(" ").append(sHourFormat).toString());
                }catch(NullPointerException npe){
                    bErrorFound=true;
                    formatOK=false;
                    int iRowError=dsErrorInfo.addRow();
                    dsErrorInfo.setString(iRowError, "filename",sUploadFile);
                    dsErrorInfo.setString(iRowError, "dataimportid",dsCurrentDataImport.getValue(iRow,"dataimportid",""));
                    dsErrorInfo.setString(iRowError, "dataimportoptid",dsCurrentDataImport.getValue(iRow,"u_dataimportoptid",""));
                    dsErrorInfo.setString(iRowError, "type","Date and Hour format");
                    dsErrorInfo.setString(iRowError, "errormsg",new StringBuffer("Date and Hour Format \"").append(sDateFormat.toString()).append(" ").append(sHourFormat).append("\" defined on Event template \"").append(sEventTmplID).append("\" is invalid.").toString());

                }catch(IllegalArgumentException iae){
                    bErrorFound=true;
                    formatOK=false;
                    int iRowError=dsErrorInfo.addRow();
                    dsErrorInfo.setString(iRowError, "filename",sUploadFile);
                    dsErrorInfo.setString(iRowError, "dataimportid",dsCurrentDataImport.getValue(iRow,"dataimportid",""));
                    dsErrorInfo.setString(iRowError, "dataimportoptid",dsCurrentDataImport.getValue(iRow,"u_dataimportoptid",""));
                    dsErrorInfo.setString(iRowError, "type","Date and Hour format");
                    dsErrorInfo.setString(iRowError, "errormsg",new StringBuffer("Date and Hour Format \"").append(sDateFormat.toString()).append(" ").append(sHourFormat).append("\" defined on Event template \"").append(sEventTmplID).append("\" is invalid.").toString());
                }
                if(formatOK){
                	StringBuffer sbNumLinesKO=new StringBuffer();
                	StringBuffer sbNumLinesINF1940=new StringBuffer();
                    ArrayList<String> alLineOfUploadFile=hmFilesInfo.get(sUploadFile);

                    for(int j=1;j<alLineOfUploadFile.size();j++){

                    	String [] slineTab=StringUtil.split(alLineOfUploadFile.get(j),sCSVFileSeparator);

                        if(slineTab[0].trim().equals("")||slineTab[1].trim().equals("")){
                        	sbNumLinesKO.append(";").append(j);
                        }else{
                        	String sDateInfile=new StringBuffer(slineTab[0].trim()).append(" ").append(slineTab[1].trim()).toString();

                        	try{
                            	SimpleDateFormat sf=new SimpleDateFormat(new StringBuffer(sDateFormat.toString()).append(" ").append(sHourFormat).toString());
                            	sf.setLenient(false);
                            	Date dtDate=sf.parse(sDateInfile);
                            	if(dtDate==null){
                            		sbNumLinesKO.append(";").append((j+1));
                            	}else{
                            		Calendar cal = Calendar.getInstance();
                   	    		 	cal.setTime(dtDate);
                   	    		 	int iYear=cal.get(Calendar.YEAR);

                   	    		 	if(iYear<1940){
                   	    		 		sbNumLinesINF1940.append(";").append((j+1));
                   	    		 	}
                            	}
                            }catch(ParseException pe){
                            	sbNumLinesKO.append(";").append((j+1));
                            }catch(Exception e){
                            	sbNumLinesKO.append(";").append((j+1));
                            }
                        }
                    }
                    if(sbNumLinesKO.length()>0){
                    	bErrorFound=true;
                    	int iRowError=dsErrorInfo.addRow();
                    	dsErrorInfo.setString(iRowError, "filename",sUploadFile);
                    	dsErrorInfo.setString(iRowError, "dataimportid",dsCurrentDataImport.getValue(iRow,"dataimportid",""));
                    	dsErrorInfo.setString(iRowError, "dataimportoptid",dsCurrentDataImport.getValue(iRow,"u_dataimportoptid",""));
                    	dsErrorInfo.setString(iRowError, "type","Date and Hour format");
                    	dsErrorInfo.setString(iRowError, "errormsg",new StringBuffer("Wrong date format detected in line \"").append(sbNumLinesKO.toString().substring(1)).append("\". Date and hour format defined on Event template is \"").append(sDateFormat.toString()).append(" ").append(sHourFormat).append("\".").toString());
                    }
                    if(sbNumLinesINF1940.length()>0){
                    	bErrorFound=true;
                	    int iRowError=dsErrorInfo.addRow();
                	    dsErrorInfo.setString(iRowError, "filename",sUploadFile);
                	    dsErrorInfo.setString(iRowError, "dataimportid",dsCurrentDataImport.getValue(iRow,"dataimportid",""));
                	    dsErrorInfo.setString(iRowError, "dataimportoptid",dsCurrentDataImport.getValue(iRow,"u_dataimportoptid",""));
                	    dsErrorInfo.setString(iRowError, "type","Date and Hour format");
                	    dsErrorInfo.setString(iRowError, "errormsg",new StringBuffer("Date < 1940 detected in line \"").append(sbNumLinesINF1940.toString().substring(1)).append("\".").toString());
                    }
                }
            }
        }

        Logger.logInfo("DataImport",new StringBuffer("****CUSTOM INFO: ERROR bErrorFound = ").append(bErrorFound).toString());
        Logger.logInfo("DataImport", "Method checkDateHourFormat END...");

        return bErrorFound;

    }

    /**
     *
     * @param dsCurrentDataImport
     * @param hmFilesInfo
     * @param dsEventInfo
     * @return
     * @throws Exception
     */
    private boolean checkNumericFormatAndLimit(DataSet dsCurrentDataImport) throws Exception{
        Logger.logInfo("DataImport", "Method checkNumericFormatAndLimit START...");
        boolean bErrorFound=false;

        dsFileAndEventInfo.sort("uploadfile,u_dataimportoptid,u_eventid,paramlistid,paramlistversionid,variantid,dataset,paramid,paramtype,aliasid,limittypeid");
        ArrayList alOneUploadFile=dsFileAndEventInfo.getGroupedDataSets("uploadfile");

        for(int iRow=0;iRow<alOneUploadFile.size();iRow++){

        	DataSet dsOneUploadFile=(DataSet) alOneUploadFile.get(iRow);
        	StringBuffer sbNumericKOmsg=new StringBuffer();
        	StringBuffer sbLimitKO=new StringBuffer();

        	for(int i=0;i<dsOneUploadFile.getRowCount();i++){
        		if(dsOneUploadFile.getValue(i,"datatypes","").equals("N")||dsOneUploadFile.getValue(i,"datatypes","").equals("NC")){

        			String sCSVFileSeparator=dsOneUploadFile.getValue(i,"csvfile_separator",";");
        			if( sCSVFileSeparator.equals("comma") || sCSVFileSeparator.equals(",")){
        				sCSVFileSeparator=",";
        			}
        			else if( sCSVFileSeparator.equals("semicolon") || sCSVFileSeparator.equals(";") ){
        				sCSVFileSeparator=";";
        			}

        			ArrayList<String> alLineOfUploadFile=hmFilesInfo.get(dsOneUploadFile.getValue(i,"uploadfile",""));
        			int iColInFile=dsOneUploadFile.getInt(i,"colpositioninfile",-1);
        			double dValue=-111111111.0;

        			if(iColInFile>-1){
        				//loop on each line in File
        				StringBuffer sbNumLinesKO=new StringBuffer();


        				for(int j=1;j<alLineOfUploadFile.size();j++){
        					boolean bLineNumericKO=false;

        					String [] slineTab=StringUtil.split(alLineOfUploadFile.get(j),sCSVFileSeparator);
        					String sValue=slineTab[iColInFile].trim();
        					 Logger.logInfo("DataImport",new StringBuffer("sValue = ").append(sValue).toString());

        					if(!sValue.equals("")&&sValue!=null){
        						if(sValue.startsWith("<=")||sValue.startsWith(">=")){
        							sValue=sValue.substring(2).trim();
        						}else if(sValue.startsWith("<")||sValue.startsWith(">")){
        							sValue=sValue.substring(1).trim();
        						}

        						try{
        							dValue = Double.parseDouble(sValue.replaceAll(",","."));
        						}
        						catch(NumberFormatException nfe){
        							Logger.logInfo("DataImport",new StringBuffer("ERROR  sValue = ").append(sValue).append(" exception=").append("e.getMessage()").toString());
        							bLineNumericKO=true;
        							sbNumLinesKO.append(";").append((j+1));
        						}
        						//check Limit
        						if(!bLineNumericKO&&!dsOneUploadFile.getValue(i,"limittypeid","").equals("")){
        							checkParamLimit(dsOneUploadFile,i,dValue,j,sbLimitKO);
        						}
        					}

        				}
        				if(sbNumLinesKO.length()>0){
        					sbNumericKOmsg.append(" - In line(s) \"").append(sbNumLinesKO.substring(1)).append("\", value of parameter \"").append(dsOneUploadFile.getValue(i,"paramid","")).append(" (Alias: ").append(dsOneUploadFile.getValue(i,"aliasid","")).append(")\" isn't a numeric format.<BR>");
        				}
        			}

        		}

        	}
        	if(sbNumericKOmsg.length()>0){
        		bErrorFound=true;
        		int iRowError=dsErrorInfo.addRow();
        		dsErrorInfo.setString(iRowError, "filename",dsOneUploadFile.getValue(0,"uploadfile",""));
        		dsErrorInfo.setString(iRowError, "dataimportid",dsOneUploadFile.getValue(0,"dataimportid",""));
        		dsErrorInfo.setString(iRowError, "dataimportoptid",dsOneUploadFile.getValue(0,"u_dataimportoptid",""));
        		dsErrorInfo.setString(iRowError, "type","Numeric Format");
        		dsErrorInfo.setString(iRowError, "errormsg",sbNumericKOmsg.toString());

        	}
        	if(sbLimitKO.length()>0){
        		bErrorFound=true;
        		int iRowError=dsErrorInfo.addRow();
        		dsErrorInfo.setString(iRowError, "filename",dsOneUploadFile.getValue(0,"uploadfile",""));
        		dsErrorInfo.setString(iRowError, "dataimportid",dsOneUploadFile.getValue(0,"dataimportid",""));
        		dsErrorInfo.setString(iRowError, "dataimportoptid",dsOneUploadFile.getValue(0,"u_dataimportoptid",""));
        		dsErrorInfo.setString(iRowError, "type","Data out of limit");
        		dsErrorInfo.setString(iRowError, "errormsg",sbLimitKO.toString());
        	}
        }


        Logger.logInfo("DataImport",new StringBuffer("****CUSTOM INFO: ERROR bErrorFound = ").append(bErrorFound).toString());
        Logger.logInfo("DataImport", "Method checkNumericFormatAndLimit END...");

        return bErrorFound;

    }

    /**
     * Check Limit defined on Paramter with data in file.
     * @throws ActionException
     */
    private void checkParamLimit(DataSet dsLimitInfo,int iRowDataSet, double dValue,int iLineNumber, StringBuffer sbLimitKO) throws Exception {
    	Logger.logInfo("DataImport", "Method checkParamLimit START...");

    	String sOperator=dsLimitInfo.getValue(iRowDataSet,"operator","");
    	String sValue1=dsLimitInfo.getValue(iRowDataSet,"value1","");
    	String sValue2=dsLimitInfo.getValue(iRowDataSet,"value2","");
/*
    	Logger.logInfo("DataImport", "sOperator= "+sOperator);
    	Logger.logInfo("DataImport", "sValue1= "+sValue1);
    	Logger.logInfo("DataImport", "sValue2= "+sValue2);
*/
    	double dValue1;
    	double dValue2;

    	if(sOperator.equals(">")){

    			dValue1=Double.parseDouble(sValue1.replaceAll(",","."));
    			if(dValue>dValue1){
    				String sAliasId=dsLimitInfo.getValue(iRowDataSet,"aliasid","");
    				String sParameter=dsLimitInfo.getValue(iRowDataSet,"paramid","");
    				sbLimitKO.append(" - In line ").append((iLineNumber+1)).append(", Parameter \"").append(sParameter).append(" (Alias: ").append(sAliasId).append(")\" = ").append(dValue).append(" is out of limit (\">").append(sValue1).append(").<BR>");
    			}

    	}else if(sOperator.equals("<")){

    			dValue1=Double.parseDouble(sValue1.replaceAll(",","."));
    			if(dValue<dValue1){
    				String sAliasId=dsLimitInfo.getValue(iRowDataSet,"aliasid","");
    				String sParameter=dsLimitInfo.getValue(iRowDataSet,"paramid","");
    				sbLimitKO.append(" - In line ").append((iLineNumber+1)).append(", Parameter \"").append(sParameter).append(" (Alias: ").append(sAliasId).append(")\" = ").append(dValue).append(" is out of limit (\"<").append(sValue1).append("\").<BR>");
    			}

    	}else if(sOperator.equals(">=")){

    			dValue1=Double.parseDouble(sValue1.replaceAll(",","."));
    			if(dValue>=dValue1){
    				String sAliasId=dsLimitInfo.getValue(iRowDataSet,"aliasid","");
    				String sParameter=dsLimitInfo.getValue(iRowDataSet,"paramid","");
    				sbLimitKO.append(" - In line ").append((iLineNumber+1)).append(", Parameter \"").append(sParameter).append(" (Alias: ").append(sAliasId).append(")\" = ").append(dValue).append(" is out of limit (\">=").append(sValue1).append("\").<BR>");

    			}

    	}else if(sOperator.equals("<=")){

    			dValue1=Double.parseDouble(sValue1.replaceAll(",","."));
    			if(dValue<=dValue1){
    				String sAliasId=dsLimitInfo.getValue(iRowDataSet,"aliasid","");
    				String sParameter=dsLimitInfo.getValue(iRowDataSet,"paramid","");
    				sbLimitKO.append(" - In line ").append((iLineNumber+1)).append(", Parameter \"").append(sParameter).append(" (Alias: ").append(sAliasId).append(")\" = ").append(dValue).append(" is out of limit (\"<=").append(sValue1).append("\").<BR>");

    			}

    	}else if(sOperator.equals("=")){

    			dValue1=Double.parseDouble(sValue1.replaceAll(",","."));
    			if(dValue==dValue1){
    				String sAliasId=dsLimitInfo.getValue(iRowDataSet,"aliasid","");
    				String sParameter=dsLimitInfo.getValue(iRowDataSet,"paramid","");
    				sbLimitKO.append(" - In line ").append((iLineNumber+1)).append(", Parameter \"").append(sParameter).append(" (Alias: ").append(sAliasId).append(")\" = ").append(dValue).append(" is out of limit (\"=").append(sValue1).append("\").<BR>");
    			}

    	}else if(sOperator.equals("<>")){

    			dValue1=Double.parseDouble(sValue1.replaceAll(",","."));
    			if(dValue!=dValue1){
    				String sAliasId=dsLimitInfo.getValue(iRowDataSet,"aliasid","");
    				String sParameter=dsLimitInfo.getValue(iRowDataSet,"paramid","");
    				sbLimitKO.append(" - In line ").append((iLineNumber+1)).append(", Parameter \"").append(sParameter).append(" (Alias: ").append(sAliasId).append(")\" = ").append(dValue).append(" is out of limit (\"<>").append(sValue1).append("\").<BR>");
    			}

    	}else if(sOperator.equals("Inclusive Between")||sOperator.equals("IB")){

    			dValue1=Double.parseDouble(sValue1.replaceAll(",","."));
    			dValue2=Double.parseDouble(sValue2.replaceAll(",","."));
    			if(dValue>=dValue1&&dValue<=dValue2){
    				String sAliasId=dsLimitInfo.getValue(iRowDataSet,"aliasid","");
    				String sParameter=dsLimitInfo.getValue(iRowDataSet,"paramid","");
    				sbLimitKO.append(" - In line ").append((iLineNumber+1)).append(", Parameter \"").append(sParameter).append(" (Alias: ").append(sAliasId).append(")\" = ").append(dValue).append(" is out of limit (\"Inclusive Between ").append(sValue1).append(" and ").append(sValue2).append("\").<BR>");

    			}

    	}else if(sOperator.equals("Exclusive Between")||sOperator.equals("EB")){

    			dValue1=Double.parseDouble(sValue1.replaceAll(",","."));
    			dValue2=Double.parseDouble(sValue2.replaceAll(",","."));
    			if(dValue>dValue1&&dValue<dValue2){
    				String sAliasId=dsLimitInfo.getValue(iRowDataSet,"aliasid","");
    				String sParameter=dsLimitInfo.getValue(iRowDataSet,"paramid","");
    				sbLimitKO.append(" - In line ").append((iLineNumber+1)).append(", Parameter \"").append(sParameter).append(" (Alias: ").append(sAliasId).append(")\" = ").append(dValue).append(" is out of limit (\"Exclusive Between ").append(sValue1).append(" and ").append(sValue2).append("\").<BR>");

    			}

    	}else if(sOperator.equals("Inclusive Outside")||sOperator.equals("IO")){

    			dValue1=Double.parseDouble(sValue1.replaceAll(",","."));
    			dValue2=Double.parseDouble(sValue2.replaceAll(",","."));
    			if(!(dValue>=dValue1&&dValue<=dValue2)){
    				String sAliasId=dsLimitInfo.getValue(iRowDataSet,"aliasid","");
    				String sParameter=dsLimitInfo.getValue(iRowDataSet,"paramid","");
    				sbLimitKO.append(" - In line ").append((iLineNumber+1)).append(", Parameter \"").append(sParameter).append(" (Alias: ").append(sAliasId).append(")\" = ").append(dValue).append(" is out of limit (\"Inclusive Outside ").append(sValue1).append(" and ").append(sValue2).append("\").<BR>");

    			}

    	}else if(sOperator.equals("Exclusive Outside")||sOperator.equals("EO")){

    			dValue1=Double.parseDouble(sValue1.replaceAll(",","."));
    			dValue2=Double.parseDouble(sValue2.replaceAll(",","."));
    			if(!(dValue>dValue1&&dValue<dValue2)){
    				String sAliasId=dsLimitInfo.getValue(iRowDataSet,"aliasid","");
    				String sParameter=dsLimitInfo.getValue(iRowDataSet,"paramid","");
    				sbLimitKO.append(" - In line ").append((iLineNumber+1)).append(", Parameter \"").append(sParameter).append(" (Alias: ").append(sAliasId).append(")\" = ").append(dValue).append(" is out of limit (\"Exclusive Outside ").append(sValue1).append(" and ").append(sValue2).append("\").<BR>");

    			}

    	}else if(sOperator.equals("Not In")||sOperator.equals("NIN")||sOperator.equalsIgnoreCase("In")){
    		Logger.logInfo("DataImport", "****CUSTOM INFO operator IN, NIN et IN are not supported for verified data in DataImport...");
    	}


    	if(sbLimitKO.length()>0){
    		Logger.logInfo("DataImport", new StringBuffer("****CUSTOM INFO Error limit :").append(sbLimitKO).toString());
    	}

    	Logger.logInfo("DataImport", "Method checkParamLimit END...");

    }



    /**
     * Edit DataImport status to Verified.
     * @throws ActionException
     */
    /*private void updateDataImportStatus(String sDataImportids) throws ActionException {

        Logger.logInfo("DataImport", "Method updateDataImportStatus Start...");

        ActionBlock ab = new ActionBlock();
        String sAN = "EditDataImportStatus";
        ab.setAction(sAN, "EditSDI", "1");
        ab.setActionProperty(sAN, "sdcid", "DataImport");
        ab.setActionProperty(sAN, "keyid1", sDataImportids);
        ab.setActionProperty(sAN, "dataimportstatus", "Verified");
        ab.setActionProperty(sAN, "checkingdate", "N");
        ap.processActionBlock(ab);

        Logger.logInfo("DataImport", "Procedure DataImport.updateDataImportStatus END");

    }*/





    /**
     * Create events for each DataItem option. These events will be passed to the DataIntegration and Telesurveillance action.
     *
     * @throws Exception
     */
    private void createEventFromTemplates() throws Exception {

        Logger.logInfo("DataImport", "Procedure createEventTemplates Start...");


        dsFileAndEventInfo.sort("u_dataimportoptid");
        ArrayList alDataImportOpt=dsFileAndEventInfo.getGroupedDataSets("u_dataimportoptid");
        ActionBlock ab = new ActionBlock();
        for(int i=0;i<alDataImportOpt.size();i++){
        	@SuppressWarnings("unused")
			DataSet dsOneDataImportOpt=(DataSet)alDataImportOpt.get(i);
        	String sEventId = dsOneDataImportOpt.getValue(0, "u_eventid", "");
            String sControlPointId = dsOneDataImportOpt.getValue(0, "samplepointid", "");
            String sAN = new StringBuffer("AddEventFromTemplate_").append(i).append("_").append(sEventId).append("_").append(sControlPointId).toString();
            ab.setAction(sAN, "AddEventByTemplate", "1");
            ab.setActionProperty(sAN, "eventtemplateid", sEventId);
            ab.setActionProperty(sAN, "point", sControlPointId);
            ab.setActionProperty(sAN, "u_dataimportoptid", dsOneDataImportOpt.getValue(0, "u_dataimportoptid", "")); // porperty not used in Action "AddEventByTemplate"=> just used for update dsFileAndEventInfo with the new EventId
        }
        if(ab.getActionCount()>0){
        	ap.processActionBlock(ab);
        }

        HashMap<String,String> hmNewEvent=new HashMap<String,String>();

        for(int i=0;i<ab.getActionCount();i++){
        	String sDataImportOptId=ab.getActionProperty(i,"u_dataimportoptid");
        	String snewEventId=ab.getActionProperty(i,"neweventid");
        	hmNewEvent.put(sDataImportOptId,snewEventId);

        }

        for(int i=0;i<dsFileAndEventInfo.getRowCount();i++){
        	dsFileAndEventInfo.setString(i,"neweventid",hmNewEvent.get(dsFileAndEventInfo.getString(i,"u_dataimportoptid","")));
        }

        //get New Sample Info
        String sSQL=new StringBuffer("SELECT s_sample.s_sampleid, s_sample.u_eventid, sdidata.paramlistid, sdidata.paramlistversionid, sdidata.variantid, CAST(sdidata.dataset AS NVARCHAR) instance ")
        .append("FROM s_sample ")
        .append("JOIN sdidata ")
        .append("ON sdidata.sdcid='Sample' and sdidata.keyid1=s_sample.s_sampleid ")
        .append("WHERE s_sample.u_eventid in ('").append(OpalUtil.getUniqueValues(dsFileAndEventInfo.getColumnValues("neweventid",";"),";").replaceAll(";","','")).append("')").toString();
        DataSet dsNewEventInfo = qp.getSqlDataSet(sSQL);
        Logger.logInfo("DataImport","*********CUSTOM INFO : dsNewEventInfo");
        dsNewEventInfo.showData();

        HashMap<String,String> hmFilter=new HashMap<String,String>();
        for(int i=0;i<dsFileAndEventInfo.getRowCount();i++){
        	hmFilter.put("u_eventid", dsFileAndEventInfo.getValue(i,"neweventid",""));
        	hmFilter.put("paramlistid", dsFileAndEventInfo.getValue(i,"paramlistid",""));
        	hmFilter.put("paramlistversionid", dsFileAndEventInfo.getValue(i,"paramlistversionid",""));
        	hmFilter.put("variantid", dsFileAndEventInfo.getValue(i,"variantid",""));
        	hmFilter.put("instance", dsFileAndEventInfo.getValue(i,"instance",""));
        	DataSet dsOneSamplePL=dsNewEventInfo.getFilteredDataSet(hmFilter);
        	if(dsOneSamplePL.getRowCount()>0){
        		dsFileAndEventInfo.setString(i,"s_sampleid",dsOneSamplePL.getValue(0,"s_sampleid",""));
        	}
        }

        Logger.logInfo("DataImport", "Procedure createEventTemplates End.");
    }

    /**
     * Return Directory to pass to Action DataIntegration and Telesurveillance (field u_telesurvdirect or u_dataintdirect from default department of samplepoint)
     * @return
     * @throws Exception
     */
    private String getDirectoryBySamplePoint(String sSamplePointID) throws Exception{
    	Logger.logInfo("DataImport", "Method getDirectoryBySamplePoint Start...");
    	String sDirectory="";
    	StringBuffer sbSQL=new StringBuffer("SELECT department.u_telesurvdirect, department.u_dataintdirect FROM department JOIN s_samplepoint ON s_samplepoint.securitydepartment=department.departmentid WHERE s_samplepoint.s_samplepointid='").append(sSamplePointID).append("' ");
    	DataSet dsDepartment=qp.getSqlDataSet(sbSQL.toString());
    	if( sImportType.equals("datafiltered") ){
    		sDirectory=dsDepartment.getValue(0,"u_telesurvdirect","");
    	}else{
    		sDirectory=dsDepartment.getValue(0,"u_dataintdirect","");
    	}
    	Logger.logInfo("DataImport", "Method getDirectoryBySamplePoint End...");
    	return sDirectory;
    }

    /**
     * Depending on selected button on the page, either Telesurveillance (DataFiltered) or DataIntegration (AllData) is triggered.
     * In all cases, if AllData with interactive method or DataFiltered are selected, above actions are trigerred directly in background.
     * If AllData with batch option is selected, DataIntegration is called and manage itself the background. In this last case, HTML informations are retrieved from this action.
     * @param props Input action properties.
     * @throws Exception
     */
    @SuppressWarnings("unchecked")
	private String addHydreToDoList() throws Exception {

        Logger.logInfo("DataImport", "Method addHydreToDoList Start...");

        StringBuilder sbOutput = new StringBuilder();


        //DataSet for Task properties
        DataSet dsTaskProperties = new DataSet();
        dsTaskProperties.addColumn("taskpropid", DataSet.CLOB);
        dsTaskProperties.addColumn("taskpropvalue", DataSet.CLOB);
        dsTaskProperties.addColumn("hydretodolistid", DataSet.STRING);
        dsTaskProperties.addColumn("dataimportid", DataSet.STRING);
        dsTaskProperties.addColumn("dataimportoptid", DataSet.STRING);
        dsTaskProperties.addColumn("uploadfile", DataSet.STRING);
        dsTaskProperties.addColumn("hydretodoliststatus",DataSet.STRING);

        DataSet dsTask = new DataSet();
        dsTask.addColumn("dataimportid", DataSet.STRING);
        dsTask.addColumn("dataimportoptid", DataSet.STRING);
        dsTask.addColumn("uploadfile", DataSet.STRING);
        dsTask.addColumn("hydretodolistid", DataSet.STRING);
        dsTask.addColumn("splitfiletask", DataSet.STRING);
        dsTask.addColumn("hydretodoliststatus",DataSet.STRING);

        int iRow=-1;
        //StringBuffer used to stored multiple data in one props
        StringBuffer sPLId = null;
        StringBuffer sPLVersionId = null;
        StringBuffer sVariantId = null;
        StringBuffer sDataSet = null;
        StringBuffer sParamId = null;
        StringBuffer sParamAlias = null;
        StringBuffer sColpositioninfile=null;
        StringBuffer sSampleId = null;
        StringBuffer sParamType =null;
        StringBuffer sDataType = null;
        String sLineSelected=null;

        dsFileAndEventInfo.sort("dataimportid,u_dataimportoptid,uploadfile");
        @SuppressWarnings("unchecked")
        ArrayList<DataSet> alDSGroupedByDIOptionsId = dsFileAndEventInfo.getGroupedDataSets("dataimportid,u_dataimportoptid,uploadfile");
        for(int i=0;i<alDSGroupedByDIOptionsId.size();i++){

        	DataSet dsOneDataImportOpt=(DataSet) alDSGroupedByDIOptionsId.get(i);
        	dsOneDataImportOpt.sort("s_sampleid,paramlistid,paramlistversionid,variantid,instance,paramid,paramtype,datatypes");
        	ArrayList<DataSet>  alOneHydreTDLProps=dsOneDataImportOpt.getGroupedDataSets("s_sampleid,paramlistid,paramlistversionid,variantid,instance,paramid,paramtype,datatypes");


        	iRow=dsTask.addRow();
        	dsTask.setString(iRow,"dataimportid", dsOneDataImportOpt.getValue(0,"dataimportid",""));
            dsTask.setString(iRow,"dataimportoptid", dsOneDataImportOpt.getValue(0,"u_dataimportoptid",""));
            dsTask.setString(iRow,"uploadfile", dsOneDataImportOpt.getValue(0,"uploadfile",""));
            if(!dsOneDataImportOpt.getValue(0, "dataimportmethod", "Interactive Integration").equals("Interactive Integration")){
            	 dsTask.setString(iRow,"splitfiletask", "Y");
            }else{
            	dsTask.setString(iRow,"splitfiletask", sapphire.action.BaseAction.NULL);
            }
            dsTask.setString(iRow,"hydretodoliststatus","W");

        	//Multiple
            sPLId = new StringBuffer();
            sPLVersionId = new StringBuffer();
            sVariantId = new StringBuffer();
            sDataSet = new StringBuffer();
            sParamId = new StringBuffer();
            sParamAlias = new StringBuffer();
            sColpositioninfile = new StringBuffer();
            sSampleId = new StringBuffer();
            sParamType =new StringBuffer();
            sDataType = new StringBuffer();
            sLineSelected="";

        	for(int j=0;j<alOneHydreTDLProps.size();j++){
        		DataSet dsOneHydreTDLProps=(DataSet) alOneHydreTDLProps.get(j);
        		sPLId.append("@@").append(dsOneHydreTDLProps.getValue(0,"paramlistid",""));
                sPLVersionId.append("@@").append(dsOneHydreTDLProps.getValue(0,"paramlistversionid",""));
                sVariantId.append("@@").append(dsOneHydreTDLProps.getValue(0,"variantid",""));
                sDataSet.append("@@").append(dsOneHydreTDLProps.getValue(0,"dataset",""));
                sParamId.append("@@").append(dsOneHydreTDLProps.getValue(0,"paramid",""));
                sParamAlias.append("@@").append(dsOneHydreTDLProps.getValue(0,"aliasid",""));
                sColpositioninfile.append("@@").append(dsOneHydreTDLProps.getValue(0,"colpositioninfile",""));
                sSampleId.append("@@").append(dsOneHydreTDLProps.getValue(0,"s_sampleid",""));
                sParamType.append("@@").append(dsOneHydreTDLProps.getValue(0,"paramtype",""));
                sDataType.append("@@").append(dsOneHydreTDLProps.getValue(0,"datatypes",""));
                if(dsOneHydreTDLProps.getValue(0,"paramid","").equals(dsOneHydreTDLProps.getValue(0,"masterparam",""))){
                	sLineSelected=Integer.toString(j);//dsOneHydreTDLProps.getValue(0,"colpositioninfile","");
                }
        	}
        	/*
        	iRow=dsTaskProperties.addRow();
        	dsTaskProperties.setString(iRow,"uploadfile",dsOneDataImportOpt.getValue(0,"uploadfile",""));
        	dsTaskProperties.setString(iRow,"dataimportid",dsOneDataImportOpt.getValue(0,"dataimportid",""));
        	dsTaskProperties.setString(iRow,"dataimportoptid",dsOneDataImportOpt.getValue(0,"u_dataimportoptid",""));
			*/
        	if( sImportType.equals("datafiltered") ){
        		/*iRow=dsTaskProperties.addRow();
            	dsTaskProperties.setString(iRow,"uploadfile",dsOneDataImportOpt.getValue(0,"uploadfile",""));
            	dsTaskProperties.setString(iRow,"dataimportid",dsOneDataImportOpt.getValue(0,"dataimportid",""));
            	dsTaskProperties.setString(iRow,"dataimportoptid",dsOneDataImportOpt.getValue(0,"u_dataimportoptid",""));
            	*/
            	iRow=dsTaskProperties.addRow();
                dsTaskProperties.setString(iRow, "taskpropid", "actionid");
                dsTaskProperties.setString(iRow, "taskpropvalue", "TeleSurveillance_v2");

                iRow=dsTaskProperties.addRow();
        		dsTaskProperties.setString(iRow, "taskpropid", "actionversionid");
        		dsTaskProperties.setString(iRow, "taskpropvalue", "1");

                iRow=dsTaskProperties.addRow();
                dsTaskProperties.setString(iRow, "taskpropid", "post_lineselect");
                dsTaskProperties.setString(iRow, "taskpropvalue", sLineSelected);

                iRow=dsTaskProperties.addRow();
                dsTaskProperties.setString(iRow, "taskpropid", "post_importmethod");
                dsTaskProperties.setString(iRow, "taskpropvalue", "Interactive Integration");

                iRow=dsTaskProperties.addRow();
                dsTaskProperties.setString(iRow, "taskpropid", "post_epsilon");
                dsTaskProperties.setString(iRow, "taskpropvalue", dsOneDataImportOpt.getValue(0,"epsilon",""));


        	}
        	else if( sImportType.equals("alldata") ){

        		iRow=dsTaskProperties.addRow();
        		dsTaskProperties.setString(iRow, "taskpropid", "actionid");
        		dsTaskProperties.setString(iRow, "taskpropvalue", "DataIntegration_v2");

        		iRow=dsTaskProperties.addRow();
        		dsTaskProperties.setString(iRow, "taskpropid", "actionversionid");
        		dsTaskProperties.setString(iRow, "taskpropvalue", "1");

        		iRow=dsTaskProperties.addRow();
        		dsTaskProperties.setString(iRow, "taskpropid", "post_importmethod");
        		dsTaskProperties.setString(iRow, "taskpropvalue", dsOneDataImportOpt.getValue(0, "dataimportmethod", "Interactive Integration"));
        	}

        	 iRow=dsTaskProperties.addRow();
             dsTaskProperties.setString(iRow, "taskpropid", "post_userdataimport");
             dsTaskProperties.setString(iRow, "taskpropvalue", connectionInfo.getSysuserId());

             iRow=dsTaskProperties.addRow();
             dsTaskProperties.setString(iRow, "taskpropid", "post_offset");
             dsTaskProperties.setString(iRow, "taskpropvalue", "0");

             iRow= dsTaskProperties.addRow();
             dsTaskProperties.setString(iRow, "taskpropid", "post_pathorganization");
             dsTaskProperties.setString(iRow, "taskpropvalue", getDirectoryBySamplePoint(dsOneDataImportOpt.getValue(0,"samplepointid","")));

             iRow = dsTaskProperties.addRow();
             dsTaskProperties.setString(iRow, "taskpropid", "post_eventid");
             dsTaskProperties.setString(iRow, "taskpropvalue", dsOneDataImportOpt.getValue(0,"neweventid",""));
             iRow = dsTaskProperties.addRow();
             dsTaskProperties.setString(iRow, "taskpropid", "post_samplepointid");
             dsTaskProperties.setString(iRow, "taskpropvalue", dsOneDataImportOpt.getValue(0,"samplepointid",""));
             iRow = dsTaskProperties.addRow();
             dsTaskProperties.setString(iRow, "taskpropid", "post_keyid1");
             dsTaskProperties.setString(iRow, "taskpropvalue", sSampleId.toString().substring(2));
             iRow = dsTaskProperties.addRow();
             dsTaskProperties.setString(iRow, "taskpropid", "post_paramlistid");
             dsTaskProperties.setString(iRow, "taskpropvalue", sPLId.toString().substring(2));
             iRow = dsTaskProperties.addRow();
             dsTaskProperties.setString(iRow, "taskpropid", "post_paramlistversionid");
             dsTaskProperties.setString(iRow, "taskpropvalue", sPLVersionId.toString().substring(2));
             iRow = dsTaskProperties.addRow();
             dsTaskProperties.setString(iRow, "taskpropid", "post_variantid");
             dsTaskProperties.setString(iRow, "taskpropvalue", sVariantId.toString().substring(2));;
             iRow = dsTaskProperties.addRow();
             dsTaskProperties.setString(iRow, "taskpropid", "post_dataset");
             dsTaskProperties.setString(iRow, "taskpropvalue", sDataSet.toString().substring(2));
             iRow = dsTaskProperties.addRow();
             dsTaskProperties.setString(iRow, "taskpropid", "post_paramid");
             dsTaskProperties.setString(iRow, "taskpropvalue", sParamId.toString().substring(2));
             iRow = dsTaskProperties.addRow();
             dsTaskProperties.setString(iRow, "taskpropid", "post_paramtype");
             dsTaskProperties.setString(iRow, "taskpropvalue", sParamType.toString().substring(2));
             iRow = dsTaskProperties.addRow();
             dsTaskProperties.setString(iRow, "taskpropid", "post_datatypes");
             dsTaskProperties.setString(iRow, "taskpropvalue", sDataType.toString().substring(2));
             iRow = dsTaskProperties.addRow();
             dsTaskProperties.setString(iRow, "taskpropid", "post_paraminfile");
             dsTaskProperties.setString(iRow, "taskpropvalue", sParamAlias.toString().substring(2));

             iRow = dsTaskProperties.addRow();
             dsTaskProperties.setString(iRow, "taskpropid", "post_colpositioninfile");
             dsTaskProperties.setString(iRow, "taskpropvalue", sColpositioninfile.toString().substring(2));

             iRow = dsTaskProperties.addRow();
             dsTaskProperties.setString(iRow, "taskpropid", "post_import");
             dsTaskProperties.setString(iRow, "taskpropvalue", "Y");

             iRow = dsTaskProperties.addRow();
             dsTaskProperties.setString(iRow, "taskpropid", "post_uploadfile");
             dsTaskProperties.setString(iRow, "taskpropvalue", dsOneDataImportOpt.getValue(0,"uploadfile",""));

             iRow = dsTaskProperties.addRow();
             dsTaskProperties.setString(iRow, "taskpropid", "post_csvfile_separator");
             dsTaskProperties.setString(iRow, "taskpropvalue", dsOneDataImportOpt.getValue(0,"csvfile_separator",""));

             iRow = dsTaskProperties.addRow();
             dsTaskProperties.setString(iRow, "taskpropid", "post_decimal_separator");
             dsTaskProperties.setString(iRow, "taskpropvalue", dsOneDataImportOpt.getValue(0,"decimal_separator",""));

             iRow = dsTaskProperties.addRow();
             dsTaskProperties.setString(iRow, "taskpropid", "post_date_format");
             dsTaskProperties.setString(iRow, "taskpropvalue", dsOneDataImportOpt.getValue(0,"date_format",""));

             iRow = dsTaskProperties.addRow();
             dsTaskProperties.setString(iRow, "taskpropid", "post_hour_format");
             dsTaskProperties.setString(iRow, "taskpropvalue", dsOneDataImportOpt.getValue(0,"hour_format",""));

             iRow = dsTaskProperties.addRow();
             dsTaskProperties.setString(iRow, "taskpropid", "post_usertimezone");
             dsTaskProperties.setString(iRow, "taskpropvalue", connectionInfo.getTimeZone());


             for(int j=0;j<dsTaskProperties.getRowCount();j++){
            	 if(dsTaskProperties.getValue(j,"uploadfile","").equals("")){
            		 dsTaskProperties.setString(j,"uploadfile",dsOneDataImportOpt.getValue(0,"uploadfile",""));
                 	 dsTaskProperties.setString(j,"dataimportid",dsOneDataImportOpt.getValue(0,"dataimportid",""));
                 	 dsTaskProperties.setString(j,"dataimportoptid",dsOneDataImportOpt.getValue(0,"u_dataimportoptid",""));
                 	 dsTaskProperties.setString(j,"hydretodoliststatus","W");
            	 }
             }
             StringBuilder sOutputHTML = buildHTMLOutput(dsOneDataImportOpt.getValue(0,"neweventid",""), dsOneDataImportOpt.getValue(0,"uploadfile",""));
             sbOutput.append(sOutputHTML);
        }

        //Create HydreToDoList

        ActionBlock ab=new ActionBlock();
        ab.setAction("AddHydreToDoList", "AddSDI", "1");
        ab.setActionProperty("AddHydreToDoList", "sdcid", "HYDREToDoList");
        ab.setActionProperty("AddHydreToDoList", "dataimportid", dsTask.getColumnValues("dataimportid",";"));
        ab.setActionProperty("AddHydreToDoList", "dataimportoptid", dsTask.getColumnValues("dataimportoptid",";"));
        ab.setActionProperty("AddHydreToDoList", "hydretodoliststatus", dsTask.getColumnValues("hydretodoliststatus",";"));
        ab.setActionProperty("AddHydreToDoList", "splitfiletask",dsTask.getColumnValues("splitfiletask",";"));
        ab.setActionProperty("AddHydreToDoList", "copies", Integer.toString(dsTask.getRowCount()));
        ap.processActionBlock(ab);
        String [] sNewTaskId = StringUtil.split(ab.getActionProperty("AddHydreToDoList", "newkeyid1"),";");


        for(int i=0;i<sNewTaskId.length;i++){
        	dsTask.setString(i,"hydretodolistid",sNewTaskId[i]);
        }

        for(int i=0;i<dsTaskProperties.getRowCount();i++){
        	HashMap<String,String> hmFilter=new HashMap<String,String>();
        	hmFilter.put("dataimportid", dsTaskProperties.getString(i,"dataimportid",""));
        	hmFilter.put("dataimportoptid", dsTaskProperties.getString(i,"dataimportoptid",""));
        	hmFilter.put("uploadfile", dsTaskProperties.getString(i,"uploadfile",""));

        	dsTaskProperties.setString(i,"hydretodolistid",dsTask.getValue(dsTask.findRow(hmFilter),"hydretodolistid",""));
        }

        ab=new ActionBlock();
        ab.setAction("HYDRETDLProp", "AddSDI", "1");
        ab.setActionProperty("HYDRETDLProp", "sdcid", "HYDRETDLProp");
        ab.setActionProperty("HYDRETDLProp", "dataimportid", dsTaskProperties.getColumnValues("dataimportid",";"));
        ab.setActionProperty("HYDRETDLProp", "dataimportoptid", dsTaskProperties.getColumnValues("dataimportoptid",";"));
        ab.setActionProperty("HYDRETDLProp", "taskpropid", dsTaskProperties.getColumnValues("taskpropid", ";"));
        ab.setActionProperty("HYDRETDLProp", "taskpropvalue", dsTaskProperties.getColumnValues("taskpropvalue", ";"));
        ab.setActionProperty("HYDRETDLProp", "hydretodolistid", dsTaskProperties.getColumnValues( "hydretodolistid", ";"));
        ab.setActionProperty("HYDRETDLProp", "copies", Integer.toString(dsTaskProperties.getRowCount()));
        ap.processActionBlock(ab);


        //updateDataImportStatus(OpalUtil.getUniqueValues(dsTask.getColumnValues("dataimportid",";"),";"));

        //Launch Next Task
        ab = new ActionBlock();
        ab.setAction("LaunchNextTask", "RunHYDREToDoList", "1");
        ap.processActionBlock(ab);

        Logger.logInfo("DataImport", "Procedure executeActions End.");
        return sbOutput.toString();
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

