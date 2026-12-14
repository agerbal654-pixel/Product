package com.labvantage.pso.my_project.attachmenthandler;

import com.labvantage.sapphire.instrument.csv.CSVParser;
import com.labvantage.sapphire.modules.sdms.util.ResultDataGrid;
import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.action.BaseAction;
import sapphire.attachment.Attachment;
import sapphire.attachmenthandler.BaseAttachmentHandler;
import sapphire.util.ConnectionInfo;
import sapphire.util.DataSet;
import sapphire.util.ResultGridOptions;
import sapphire.util.SafeSQL;
import sapphire.xml.PropertyList;

import java.util.*;
import java.util.stream.Collectors;

/*
 * Copyright (c) 2025 LabVantage.  All rights reserved.
 * This software and documentation is the confidential and proprietary
 * information of LabVantage. ("Confidential Information").
 * You shall not disclose such Confidential Information and shall use
 * it only in accordance with the terms of the license agreement you
 * entered into with LabVantage.
 * If you are not authorized by LabVantage to utilize this
 * software and/or documentation, you must immediately discontinue any
 * further use or viewing of this software and documentation.
 * Violaters will be prosecuted to the fullest extent of the law by
 * LabVantage.
 *
 * Developed by LabVantage.
 * 265 Davidson Avenue
 * Somerset, NJ 08873
 *
 * $$Author: $
 * $$Date: $
 * $$Id: $
 * $$Rev: $
 * $$URL: $
 */
public class ICPMS1 extends BaseAttachmentHandler {
    static final String LABVANTAGE_SVN_ID = "$$Rev: $";
    private static final String PROPERTY_ID = "ICPMS_Import_Driver";

    StringBuilder instrufieldQuery = new StringBuilder();
    SafeSQL safeSQL = new SafeSQL();
    String regex = "^S-(\\d{6})-(\\d{5})\\s+([A-Z]{2,3})\\s+(\\d+)$";
    DataSet notExistReplicate = new DataSet();
    DataSet combineDS = new DataSet();
    HashMap<String, String> EnterTexthm = new HashMap<>();


    @Override
    public void handleData(List<Attachment> list, PropertyList propertyList) throws SapphireException {

        PropertyList pl = new PropertyList();
        logMessage("Handle Date method is executting");
        for (Attachment lvAttachment : list) {
            logMessage("Processing file for 'SDMS' driver with property ID: " + PROPERTY_ID + ". File name: " + lvAttachment.getFilename());
            String dataCapturedId = lvAttachment.getKeyId1();
             //String instrumentId = getInstrumentId(dataCapturedId);
           String instrumentId = "ICP_MS";
            propertyList.setProperty("InstrumentId", instrumentId);
            pl.setProperty("autoaddreplicate", String.valueOf(ResultGridOptions.AutoAddReplicate.ALWAYS));
            //pl.setProperty("autorelease","Y");
            logMessage("Data Import for Instrument " + instrumentId);
            instrufieldQuery.append("SELECT instfield.instrumentfieldid FROM instrumenttypefield instfield, instrument inst ");
            instrufieldQuery.append(" WHERE inst.instrumenttype = instfield.instrumenttypeid");
            instrufieldQuery.append(" AND inst.instrumentid = ").append(safeSQL.addVar(instrumentId)).append(" ");
            DataSet fetchInstrumentFieldIdDS = getQueryProcessor().getPreparedSqlDataSet(instrufieldQuery.toString(), safeSQL.getValues()); //Fetching Instrument field
            logger.info("fetchInstrumentFieldIdDS : " + fetchInstrumentFieldIdDS.toString());
            DataSet lvReadInputFileData = readInputFileData(lvAttachment, propertyList, instrumentId); //Creating DataSet from the input file
            String sampleId = Arrays.stream(lvReadInputFileData.getColumnValues("sampleid", ";").split(";")).filter(s -> !s.isEmpty()).distinct().collect(Collectors.joining(";"));
            DataSet lvDataSetRequiredData = getRequiredValuesfromDatabase(sampleId, propertyList); // Fetching dataset from the Lims
            DataSet lvfinalDataSet = getFinalDataSet(lvReadInputFileData, lvDataSetRequiredData, fetchInstrumentFieldIdDS, sampleId); //creating final dataset
            ResultDataGrid sampleResultDataGrid = createResultGrid(lvfinalDataSet, pl, this.getConnectionProcessor().getConnectionInfo(this.getConnectionId()));
            logger.info(sampleResultDataGrid.toString() + "\nGoing to save now .......\n" + sampleResultDataGrid.getDataSet().toJSONString());
            sampleResultDataGrid.save();

            setOperator(combineDS);


        }

    }

    private void setOperator(DataSet combineDS) {
        PropertyList pl3 = new PropertyList();

        if(null!=combineDS &&combineDS.getRowCount()!=0) {

        pl3.setProperty("sdcid", "Sample");
        pl3.setProperty("keyid1", combineDS.getColumnValues("keyid1", ";"));
        pl3.setProperty("paramlistid", combineDS.getColumnValues("paramlistid", ";"));
        pl3.setProperty("paramlistversionid", combineDS.getColumnValues("paramlistversionid", ";"));
        pl3.setProperty("variantid", combineDS.getColumnValues("variantid", ";"));
        pl3.setProperty("dataset", combineDS.getColumnValues("dataset", ";"));
        pl3.setProperty("paramid", combineDS.getColumnValues("paramid", ";"));
        pl3.setProperty("paramtype", combineDS.getColumnValues("paramtype", ";"));
        //pl3.setProperty("datatypes", dsExtDataSet.getColumnValues("datatypes", ";"));
        pl3.setProperty("replicateid", combineDS.getColumnValues("replicateid", ";"));
        pl3.setProperty("propsmatch", "Y");
        pl3.setProperty("s_analystid", combineDS.getColumnValues("s_analystid", ";"));

        }

        try {
            getActionProcessor().processAction( "EditDataItem", "1", pl3 );

         }
        catch ( ActionException e ) {
            e.printStackTrace();
        }

}


    private String getInstrumentId(String dataCaptureID) {
        String sql = " select instrumentid from datacapture where datacaptureid = '" + dataCaptureID + "'";
        logger.debug("sql is " + sql);
        DataSet dsInstrumnet = getQueryProcessor().getSqlDataSet(sql.toString());
        if (dsInstrumnet != null && dsInstrumnet.getRowCount() > 0) {
            return dsInstrumnet.getValue(0, "instrumentid");
        }
        return "";
    }

    private DataSet readInputFileData(Attachment attachment, PropertyList pl, String instrumentid) throws SapphireException {
        logger.info(" Inside the readInput File Data Method");
        CSVParser csvParser = new CSVParser();
        DataSet csvDataDS = csvParser.parseCSVStream(attachment.getInputStream());
        logger.info("CVSDateDS : " + csvDataDS.toString());


        csvDataDS.addColumn("sampleid", DataSet.STRING);
        csvDataDS.addColumn("paramType", DataSet.STRING);
        csvDataDS.addColumn("replicate", DataSet.NUMBER);


        int rows = csvDataDS.getRowCount();
        String sampleNameArr[] = new String[rows];

        String sampleName = "";
        for (int i = 0; i < rows; i++) {
            //sampleName = csvDataDS.getValue(i, "Sample Name");
            sampleName=csvDataDS.getValue(i,"Sample Name");
            if (sampleName.matches(regex)) {
                sampleNameArr = sampleName.split("\\s+");

                csvDataDS.setString(i, "sampleid", sampleNameArr[0]);
                csvDataDS.setString(i, "paramType", sampleNameArr[1]);
                csvDataDS.setNumber(i, "replicate", sampleNameArr[2]);
            }
        }
        logger.info("CVSDateDS after adding 3 columns : " + csvDataDS.toString());

        return csvDataDS;
    }


    private DataSet getRequiredValuesfromDatabase(String sampleId, PropertyList propertyList) throws SapphireException {
        logMessage(" Getting Required Database Value from lv database ");
//        String queryToGetParamDetails =
//                "select sd.keyid1,sd.keyid2,sd.keyid3,sd.sdcid,di.instrumentfieldid, di.paramlistid, di.paramlistversionid, di.variantid, di.paramid, di.paramtype,CAST( di.dataset as varchar) dataset, " +
//                        " CAST( di.replicateid as varchar) replicateid,di.enteredtext,ISNULL(CAST(di.s_analystid AS varchar), '(null)') AS s_analystid from  sdidataitem di  join sdidata sd on sd.sdcid = di.sdcid and sd.keyid1 = di.keyid1 "+
//                        "and sd.keyid2 = di.keyid2 and  sd.keyid3 = di.keyid3 and sd.paramlistid = di.paramlistid "+
//                        "and sd.paramlistversionid = di.paramlistversionid and sd.variantid = di.variantid "+
//                        "and sd.dataset = di.dataset left join sdiworkitem wi on wi.workitemid = sd.sourceworkitemid " +
//                        "and wi.workiteminstance = sd.sourceworkiteminstance and wi.keyid1 = sd.keyid1 " +
//                        "and wi.keyid2 = sd.keyid2  and wi.keyid3 = sd.keyid3 and wi.sdcid = sd.sdcid " +
//                        "join paramlist pl on sd.paramlistid = pl.paramlistid and sd.paramlistversionid = pl.paramlistversionid " +
//                        "and sd.variantid = pl.variantid join instrument i on i.instrumenttype = pl.s_instrumenttype " +
//                        "and (i.instrumentmodelid = pl.s_instrumentmodel or  pl.s_instrumentmodel is null) " +
//                        "where di.sdcid = 'Sample' " +
//                        "and di.keyid1 in ('" + sampleId.replaceAll(BaseAction.DEFAULT_SEPARATOR, "','") + "') "+
//                        "and i.instrumentid= '"+ propertyList.getProperty("InstrumentId") + "' and di.instrumentfieldid is not null " ;

        String queryToGetParamDetails =
                "select CAST(di.dataset AS varchar) AS dataset,sd.s_qcbatchid ,sd.keyid1,sd.keyid2,sd.keyid3,sd.sdcid,di.instrumentfieldid, di.paramlistid, di.paramlistversionid, di.variantid, di.paramid, di.paramtype, " +
                 "CAST(di.replicateid AS varchar) AS replicateid,di.s_analystid,di.enteredtext AS enteredtext from  sdidataitem di  join sdidata sd on sd.sdcid = di.sdcid and sd.keyid1 = di.keyid1  "+
                       "and sd.keyid2 = di.keyid2 and  sd.keyid3 = di.keyid3 and sd.paramlistid = di.paramlistid "+
                        "and sd.paramlistversionid = di.paramlistversionid and sd.variantid = di.variantid "+
                        "and sd.dataset = di.dataset left join sdiworkitem wi on wi.workitemid = sd.sourceworkitemid " +
                        "and wi.workiteminstance = sd.sourceworkiteminstance and wi.keyid1 = sd.keyid1 " +
                       "and wi.keyid2 = sd.keyid2  and wi.keyid3 = sd.keyid3 and wi.sdcid = sd.sdcid " +
                       "join paramlist pl on sd.paramlistid = pl.paramlistid and sd.paramlistversionid = pl.paramlistversionid " +
                       "and sd.variantid = pl.variantid join instrument i on i.instrumenttype = pl.s_instrumenttype " +
                        "and (i.instrumentmodelid = pl.s_instrumentmodel or  pl.s_instrumentmodel is null) " +
                        "where di.sdcid = 'Sample' " +
                        "and di.keyid1 in ('" + sampleId.replaceAll(BaseAction.DEFAULT_SEPARATOR, "','") + "') "+
                       "and i.instrumentid= '"+ propertyList.getProperty("InstrumentId") + "' and di.instrumentfieldid is not null "+
                        " and di.dataset = ( SELECT MAX(dataset) FROM sdidataitem WHERE sdcid = 'Sample' AND keyid1 = di.keyid1 )";

                DataSet dbDataSet = this.getQueryProcessor().getSqlDataSet(queryToGetParamDetails);


        if (null != dbDataSet && dbDataSet.getRowCount() != 0) {
            logger.info(" Getting Data From DataBase :: " + dbDataSet.toJSONString());
            return dbDataSet;
        } else {
            throw new SapphireException("\n\t"+sampleId + " provided in the file, are not present in the application...");
        }
    }

    private void checkingDS(DataSet dbDataSet, String sampleid) throws SapphireException{
        logger.info("Checking dataset in Lims, already pasred or not...");
        HashMap<String,String> sampleHm=new HashMap<>();
        sampleHm.put("keyid1",sampleid);
        DataSet filterDbDataSet = dbDataSet.getFilteredDataSet(sampleHm);

        EnterTexthm.put("enteredtext",null);
        ArrayList<DataSet> groupBySDIDataSet=filterDbDataSet.getGroupedDataSets("dataset");

        boolean dsflag=true;

        for(DataSet eachDataSet : groupBySDIDataSet){

            if(eachDataSet.getRowCount() != eachDataSet.getFilteredDataSet(EnterTexthm).getRowCount())
            {
                dsflag=false;
            }
            else{
                dsflag=true;
            }

        }

        if(!dsflag){
            throw new SapphireException("\n\t For the sampleid: " +sampleid +" data entry has already done... Please create new dataset");
        }

    }


    private DataSet getFinalDataSet(DataSet lvReadInputFileData, DataSet lvDataSetRequiredData, DataSet fetchInstrumentFieldIdDS, String sampleId) throws SapphireException {
        combineDS = lvDataSetRequiredData.copy();
      //combineDs.addColumn("CPSMean",DataSet.STRING);

    for(int i=0 ;i<fetchInstrumentFieldIdDS.getRowCount();i++){
        HashMap<String,String> hm =new HashMap<>();

        //HashMap<String,Integer>hm2= new HashMap<>();


        String instrumentField = fetchInstrumentFieldIdDS.getValue(i,"instrumentfieldid");
        instrumentField=CheckfieldLengthInvaildChar(instrumentField); //method check length and remove Instrument field's invaild character
        String instrumentFieldid[]= instrumentField.split("_");

        String analyte=instrumentFieldid[0];
        boolean Analyteflag=CheckAnlalytes(analyte); //Checking 30 analytes list
        if(Analyteflag==false) continue;



        String paramtype=instrumentFieldid[1];
        String paramInFile=instrumentFieldid[2];

        hm.put("Analyte",analyte);
        hm.put("paramType",paramtype);

        ArrayList<DataSet> groupedDSBySampleid = new ArrayList<>();
        groupedDSBySampleid = lvReadInputFileData.getGroupedDataSets("sampleid");

        for (DataSet ds : groupedDSBySampleid) {
            logger.info("Ds -> " + ds.toString());

            String sampleidinDS = ds.getValue(0,"sampleid");
            checkingDS(lvDataSetRequiredData,sampleidinDS);// checking dataset in lims, sample is already pasred or not

            //adding for Cal STD 3
           // AddCalSTD(combineDS,ds,sampleidinDS,analyte);

            hm.put("sampleid",sampleidinDS);
            String sampleNameinDS = ds.getValue(0, "Sample Name");

             if(sampleNameinDS.matches(regex)){
              DataSet filteredBySampleAnalyteParamtype=ds.getFilteredDataSet(hm);

                 if (null != filteredBySampleAnalyteParamtype && filteredBySampleAnalyteParamtype.getRowCount() != 0) {
                     logger.info(" Filtered Dataset By Sample Analyte Paramtype: " + filteredBySampleAnalyteParamtype.toString());



                         AddReplicate(filteredBySampleAnalyteParamtype,hm,paramInFile,instrumentField);   // if the replicate will not in the lims then it will add to it from file

                 }

             }

        }

 hm.clear();

    }

    return combineDS;
    }


//Cal STD 3
   /* private void AddCalSTD(DataSet combineDS, DataSet ds, String sampleidinDS, String analyte) {
        String qcbatchid =ds.getValue(0,"Batch Name");
        String sampleName=ds.getValue(0,"Sample Name");
        HashMap<String, String> calHm = new HashMap<>();
        calHm.put("Batch Name",qcbatchid);
        calHm.put("Sample Name",sampleName);
        calHm.put("Analyte",analyte);

        DataSet CalDs= ds.getFilteredDataSet(calHm);
        if (null != CalDs && CalDs.getRowCount() != 0){
        int row = combineDS.addRow();
        combineDS.setValue(row, "keyid1", sampleidinDS);
        combineDS.setValue(row, "sdcid", "Sample");
        //combineDS.setValue(row, "paramid", filteredBySampleAnalyteParamtype.getValue(0, "paramid"));
        combineDS.setValue(row, "paramid",sampleName);
        combineDS.setValue(row, "paramlistid",hm1.get("paramlistid"));
        combineDS.setValue(row, "paramlistversionid", paramversionid);
        combineDS.setValue(row, "variantid", variantid);
        combineDS.setValue(row, "replicateid",replicate);
        combineDS.setValue(row, "paramtype", hm1.get("paramtype"));
        combineDS.setValue(row, "enteredtext", cpsmeanValue);
        combineDS.setValue(row, "instrumentfieldid", instrumnrtfieldId);
        // resultDataSet.setValue(row, "datacaptureid", dataCaptureID);
        combineDS.setValue(row, "dataset", dataset);
        combineDS.setValue(row,"s_analystid",operator);
    }



    }
*/

    private String CheckfieldLengthInvaildChar(String instrumentField) {
          String validField =  instrumentField.replaceAll("[µμ?`~|^\\\\\\[\\]\\{\\}\",]", "");;

        if (validField.length() > 40) {
            validField = validField.substring(0, 39);
        }
        return validField;
    }

    private void AddReplicate(DataSet filteredBySampleAnalyteParamtype, HashMap<String, String> hm,String paramInfile, String instrumentField) {
        HashMap<String, String> hm1 = new HashMap<>();
        String param = "";
        String dataset = "";
        String variantid = "";
        String paramlistid = "";
        String paramversionid = "";
        String paramtype = "";


        HashMap<String, String> intrumentHM = new HashMap<>();
        intrumentHM.put("instrumentfieldid", instrumentField);

        DataSet paramDetailDB = combineDS.getFilteredDataSet(intrumentHM);

        if (paramDetailDB.getRowCount() > 0) {
            paramversionid = paramDetailDB.getValue(0, "paramlistversionid");
            variantid = paramDetailDB.getValue(0, "variantid");
            dataset = paramDetailDB.getValue(0, "dataset");
            param = paramDetailDB.getValue(0, "paramid");
            paramtype = paramDetailDB.getValue(0, "paramtype");
            paramlistid = paramDetailDB.getValue(0, "paramlistid");

            hm1.put("paramlistid", paramlistid);
            hm1.put("paramtype", paramtype);
            hm1.put("keyid1", filteredBySampleAnalyteParamtype.getValue(0, "sampleid"));
            hm1.put("paramid", param);
            hm1.put("dataset", dataset);

            DataSet alreadyPresentDs = combineDS.getFilteredDataSet(hm1);


        for (int i = 0; i < filteredBySampleAnalyteParamtype.getRowCount(); i++) {
            String replicate = filteredBySampleAnalyteParamtype.getValue(i, "replicate");
            String paramValue = filteredBySampleAnalyteParamtype.getValue(i, paramInfile);
            String operator = filteredBySampleAnalyteParamtype.getValue(i, "Operator");
            hm1.put("replicateid", replicate);
            // int indx1 = combineDS.findRow(hm1);
            int indx = alreadyPresentDs.findRow(hm1);

            if (indx < 0) {
                int row = combineDS.addRow();
                combineDS.setValue(row, "keyid1", filteredBySampleAnalyteParamtype.getValue(0, "sampleid"));
                combineDS.setValue(row, "sdcid", "Sample");
                //combineDS.setValue(row, "paramid", filteredBySampleAnalyteParamtype.getValue(0, "paramid"));
                combineDS.setValue(row, "paramid", param);
                combineDS.setValue(row, "paramlistid", paramlistid);
                combineDS.setValue(row, "paramlistversionid", paramversionid);
                combineDS.setValue(row, "variantid", variantid);
                combineDS.setValue(row, "replicateid", replicate);
                combineDS.setValue(row, "paramtype", paramtype);
                combineDS.setValue(row, "enteredtext", paramValue);
                //        combineDS.setValue(row, "displayvalue", cpsmeanValue);
//                resultDataSet.setValue(row, "enteredvalue", Result.replaceAll("[^\\d.]", ""));
//                resultDataSet.setValue(row, "enteredoperator", Result.replaceAll("[\\d.]", "").trim());
//                resultDataSet.setValue(row, "displayunits", resultDS.getValue(i, "Unit", ""));
                combineDS.setValue(row, "instrumentfieldid", instrumentField);
                // resultDataSet.setValue(row, "datacaptureid", dataCaptureID);
                combineDS.setValue(row, "dataset", dataset);
                combineDS.setValue(row, "s_analystid", operator);
            } else {
                int indx1 = combineDS.findRow(hm1);
                combineDS.setValue(indx1, "enteredtext", paramValue);
                combineDS.setValue(indx1, "s_analystid", operator);

            }

        }
    }

    }

    private boolean CheckAnlalytes(String analyte){

        Set<String> ANALYTE_SET = new HashSet<>(Set.of("BE","B","NA","MG","AL","SI","P","K","CA","TI","V","CR","MN","FE","CO",
                        "NI","CU","ZN","AS","SE","ZR","MO","AG","CD","SN","SB","BA","W","TL","PB"
                ));
        if (analyte == null) return false;

        return ANALYTE_SET.contains(analyte.toUpperCase());


    }

    private ResultDataGrid createResultGrid(DataSet resultSet, PropertyList properties, ConnectionInfo connectionInfo) {
        ResultDataGrid resultGrid = new ResultDataGrid(connectionInfo);
        ResultGridOptions resultGridOptions = new ResultGridOptions();
        resultGridOptions.setSdcId("Sample");
        resultGridOptions.setAutoAddSDI(properties.getProperty("autoaddsdi").equals("") ?
                ResultGridOptions.AutoAddSDI.NEVER : ResultGridOptions.AutoAddSDI.valueOf(properties.getProperty("autoaddsdi").toUpperCase()));
        resultGridOptions.setAutoAddWorkItem(properties.getProperty("autoaddsdiworkitem").equals("") ?
                ResultGridOptions.AutoAddWorkItem.NEVER : ResultGridOptions.AutoAddWorkItem.valueOf(properties.getProperty("autoaddsdiworkitem").toUpperCase()));
        resultGridOptions.setAutoAddDataset(ResultGridOptions.AutoAddDataSet.REMEASURE );
        // ResultGridOptions.AutoAddDataSet.NEVER : ResultGridOptions.AutoAddDataSet.valueOf(properties.getProperty("autoadddataset").toUpperCase()) );
        resultGridOptions.setAutoAddReplicate(properties.getProperty("autoaddreplicate").equals("") ?
                ResultGridOptions.AutoAddReplicate.NEVER : ResultGridOptions.AutoAddReplicate.valueOf(properties.getProperty("autoaddreplicate").toUpperCase()));
        resultGridOptions.setAutoAddParameter(properties.getProperty("autoaddparameter").equals("") ?
                ResultGridOptions.AutoAddParameter.NEVER : ResultGridOptions.AutoAddParameter.valueOf(properties.getProperty("autoaddparameter").toUpperCase()));
        /*resultGridOptions.setReleaseHandlingRule(properties.getProperty("releasehandlingrule").equals("") ?
                ResultGridOptions.ReleaseHandlingRule.ERROR : ResultGridOptions.ReleaseHandlingRule.valueOf(properties.getProperty("releasehandlingrule").toUpperCase()));*/
        resultGridOptions.setAutoRelease("N".equalsIgnoreCase(properties.getProperty("autorelease")));

       /* resultGridOptions.setDefaultDataSet(properties.getProperty("defaultdataset").equals("") ?
                ResultGridOptions.DefaultDataSet.FIRST_AVAILABLE : ResultGridOptions.DefaultDataSet.valueOfDefaultDataSet(properties.getProperty("defaultdataset")));*/
        resultGridOptions.setDefaultReplicateId(properties.getProperty("defaultreplicate").equals("") ?
                ResultGridOptions.DefaultReplicateId.FIRST_AVAILABLE : ResultGridOptions.DefaultReplicateId.valueOfDefaultReplicateId(properties.getProperty("defaultreplicate")));
        resultGridOptions.setApplyLock(false); // need to stop sending aplylock as false to allow data entry for multiple Tests at the same time.
        logger.debug("ApplyLock has been set to false in ResultGridOptions.");
        resultGridOptions.setMissingDataErrorHandling(properties.getProperty("missingdataerrorhandling").equals("") ?
                ResultGridOptions.MissingDataErrorHandling.IGNORE : ResultGridOptions.MissingDataErrorHandling.valueOf(properties.getProperty("missingdataerrorhandling").toUpperCase()));

        PropertyList enterdataitemprops = new PropertyList();
        enterdataitemprops.setProperty("calculatemodifieddatasetsonly", properties.getProperty("calculatemodifieddatasetsonly"));

        HashMap<sapphire.util.ResultDataGrid.CoreColumns, String> resultFields = new HashMap<sapphire.util.ResultDataGrid.CoreColumns, String>();
        HashMap<String, String> additionalFields = new HashMap<String, String>();
        //int resultGridIndex = -1;

        for (int i = 0; i < resultSet.getRowCount(); ++i) {
            resultFields.put(sapphire.util.ResultDataGrid.CoreColumns.SDCID, resultSet.getValue(i, "sdcid"));
            resultFields.put(sapphire.util.ResultDataGrid.CoreColumns.KEYID1, resultSet.getValue(i, "keyid1"));
            resultFields.put(sapphire.util.ResultDataGrid.CoreColumns.KEYID2, resultSet.getValue(i, "keyid2"));
            resultFields.put(sapphire.util.ResultDataGrid.CoreColumns.KEYID3, resultSet.getValue(i, "keyid3"));
            resultFields.put(sapphire.util.ResultDataGrid.CoreColumns.PARAMLISTID, resultSet.getValue(i, "paramlistid"));
            resultFields.put(sapphire.util.ResultDataGrid.CoreColumns.PARAMLISTVERSIONID, resultSet.getValue(i, "paramlistversionid"));
            resultFields.put(sapphire.util.ResultDataGrid.CoreColumns.VARIANTID, resultSet.getValue(i, "variantid"));
            resultFields.put(sapphire.util.ResultDataGrid.CoreColumns.DATASET, resultSet.getValue(i, "dataset"));
            resultFields.put(sapphire.util.ResultDataGrid.CoreColumns.REPLICATEID, resultSet.getValue(i, "replicateid"));
            resultFields.put(sapphire.util.ResultDataGrid.CoreColumns.PARAMID, resultSet.getValue(i, "paramid"));
            resultFields.put(sapphire.util.ResultDataGrid.CoreColumns.PARAMTYPE, resultSet.getValue(i, "paramtype"));
            resultFields.put(sapphire.util.ResultDataGrid.CoreColumns.VALUE, resultSet.getValue(i, "enteredtext"));

            additionalFields.put("instrumentid", resultSet.getValue(i, "instrumentid"));
            additionalFields.put("s_analystid",resultSet.getValue(i,"s_analystid"));

            resultGrid.addResult(resultFields, additionalFields);
            resultFields.clear();
            additionalFields.clear();
        }
        //add enterdataitem properties to resultgrid
        resultGridOptions.setEnterDataItemProperties(enterdataitemprops);
        resultGrid.setOptions(resultGridOptions);
        return resultGrid;
    }
}

