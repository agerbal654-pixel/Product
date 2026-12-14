package com.labvantage.pso.my_project.attachmenthandler;

import com.aspose.pdf.Document;
import com.aspose.pdf.TextAbsorber;
import com.labvantage.sapphire.instrument.csv.CSVParser;
import com.labvantage.sapphire.modules.sdms.util.ResultDataGrid;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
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

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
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
public class ICPMS2 extends BaseAttachmentHandler {
    static final String LABVANTAGE_SVN_ID = "$$Rev: $";
    private static final String PROPERTY_ID = "ICPMS_Import_Driver";

    StringBuilder instrufieldQuery = new StringBuilder();
    SafeSQL safeSQL = new SafeSQL();
    //String regex = "^S-(\\d{6})-(\\d{5})\\s+([A-Z]{2,3})\\s+(\\d+)$";
    String regex = "(?i)^S-\\d{6}-\\d{5}\\s+(ISS|ESS|CS)\\s+\\d+$|^S-\\d{6}-\\d{5}\\s+STD\\s*3$";
    String Calregex = "(?i)^cal\\s+std\\s+3$";
    String Unknownregex = "^S-\\d{6}-\\d{5}$";
    DataSet notExistReplicate = new DataSet();
    DataSet combineDS = new DataSet();
    HashMap<String, String> EnterTexthm = new HashMap<>();
    String qcBatchId = "";
    String calSample = "";
    DataSet calSTDDs = new DataSet();
    DataSet unknownSampleDS = new DataSet();
    int replicate;
    DataSet QCbatchDb;
    DataSet QCParamdb;
    String Calibration;
    String Controls;


    @Override
    public void handleData(List<Attachment> list, PropertyList propertyList) throws SapphireException {

        PropertyList pl = new PropertyList();
        DataSet lvReadInputFileData = new DataSet();
        logMessage("Handle Date method is executting");
        for (Attachment lvAttachment : list) {
            logMessage("Processing file for 'SDMS' driver with property ID: " + PROPERTY_ID + ". File name: " + lvAttachment.getFilename());
            String dataCapturedId = lvAttachment.getKeyId1();
            //Attachment attachment = list.get(index);
            String filePath = lvAttachment.getFilename();
            String fileName = lvAttachment.getSourceFilename();
            int index = fileName.lastIndexOf(".");
            String fileType = fileName.substring(index + 1);

            logger.info("Starting parsing for file: " + fileName);
            logMessage("Parsing starts for file: " + fileName);
            if ("pdf".equalsIgnoreCase(fileType)) {
                String batchid = "";
                String sourceFilename = lvAttachment.getSourceFilename().trim();
                if (sourceFilename.startsWith("Q")) {
                    batchid = sourceFilename.substring(sourceFilename.indexOf("Q"), 13).trim();
                    QCbatchDb = checkValidBatchid(batchid,sourceFilename);
                    processRawData(lvAttachment.getInputStream(), sourceFilename, batchid, filePath, connectionInfo);
                }
            } else if ("csv".equalsIgnoreCase(fileType))
                lvReadInputFileData = readInputFileData(lvAttachment, propertyList);
            else
                throw new SapphireException("No files to parse....");


            logger.info("Completed parsing for file: " + fileName);
            logMessage("Parsing ends for file: " + fileName);

        }
        if (QCParamdb != null && QCParamdb.getRowCount() > 0)
            setCalibandAutotune();
        // String instrumentId = getInstrumentId(dataCapturedId);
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
        if (lvReadInputFileData != null && lvReadInputFileData.getRowCount() > 0) {
            // DataSet lvReadInputFileData = readInputFileData(lvAttachment, propertyList, instrumentId); //Creating DataSet from the input file
            DataSet CALSTDDSinFile = createCalDataSet(lvReadInputFileData);
            String sampleId = Arrays.stream(lvReadInputFileData.getColumnValues("sampleID", ";").split(";")).filter(s -> !s.isEmpty()).distinct().collect(Collectors.joining(";"));
            logger.info("Samples in the file is/are : " + sampleId);
            qcBatchId = lvReadInputFileData.getValue(0, "Batch Name").trim();
            qcBatchId = qcBatchId.substring(qcBatchId.indexOf("Q"), 13).trim();
            logger.info("Batch in the file is : " + qcBatchId);
            DataSet lvDataSetRequiredData = getRequiredValuesfromDatabase(sampleId, propertyList, qcBatchId); // Fetching dataset from the Lims
            DataSet lvfinalDataSet = getFinalDataSet(lvReadInputFileData, lvDataSetRequiredData, fetchInstrumentFieldIdDS, sampleId, CALSTDDSinFile); //creating final dataset
            ResultDataGrid sampleResultDataGrid = createResultGrid(lvfinalDataSet, pl, this.getConnectionProcessor().getConnectionInfo(this.getConnectionId()));
            logger.info(sampleResultDataGrid.toString() + "\nGoing to save now .......\n" + sampleResultDataGrid.getDataSet().toJSONString());
            sampleResultDataGrid.save();

            setOperator(combineDS);
        }


    }

    private void setCalibandAutotune() {
        if (!QCParamdb.getValue(0, "keyid1").isBlank()) {
            PropertyList pl = new PropertyList();
            pl.setProperty("sdcid", "QCBatch");
            pl.setProperty("keyid1", QCParamdb.getColumnValues("keyid1", ";"));
            pl.setProperty("paramlistid", QCParamdb.getColumnValues("paramlistid", ";"));
            pl.setProperty("paramlistversionid", QCParamdb.getColumnValues("paramlistversionid", ";"));
            pl.setProperty("variantid", QCParamdb.getColumnValues("variantid", ";"));
            pl.setProperty("dataset", QCParamdb.getColumnValues("dataset", ";"));
            pl.setProperty("paramid", QCParamdb.getColumnValues("paramid", ";"));
            pl.setProperty("paramid", QCParamdb.getColumnValues("paramid", ";"));
            pl.setProperty("paramtype", QCParamdb.getColumnValues("paramtype", ";"));
            pl.setProperty("replicateid", QCParamdb.getColumnValues("replicateid", ";"));
            pl.setProperty("enteredtext", QCParamdb.getColumnValues("enteredtext", ";"));
            pl.setProperty("propsmatch", "Y");


            try {
                getActionProcessor().processAction("EnterDataItem", "1", pl);

            } catch (ActionException e) {
                e.printStackTrace();
            }
        }
    }


    private void processRawData(InputStream inputStream, String sourceFilename , String batchid, String filePath, com.labvantage.sapphire.services.ConnectionInfo connectionInfo) throws SapphireException {
        logger.info("Under ProcessRawData");
        String pdfPath = filePath;
        HashMap<String, String> hm = new HashMap<>();

        try (PDDocument doc = PDDocument.load(new File(pdfPath))) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text[] = stripper.getText(doc).split("\n");
            if(text.length >0) {
                String reportType = "";
                reportType = text[0].replace("\r", "").replace("\n", "");
                logger.info("Report Type : " + reportType);
                if (reportType != null && reportType.trim().toLowerCase().startsWith("tune check report")) {
                    processAutotunefile(text, hm, batchid);
                    logMessage("File - "+sourceFilename +" parsed and status - "+ Controls);
                }
                if (reportType != null && reportType.trim().toLowerCase().startsWith("calibration"))  {
                        processCalibratiobFile(text, hm, batchid);
                        logMessage("File - " + sourceFilename + " parsed and status - " + Calibration);
                }

            }


        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void processCalibratiobFile(String[] text, HashMap<String, String> hm, String batchid) {
        logger.info("Parsing Calibratiob File");
        Calibration="";
        hm.put("keyid1", batchid);
        hm.put("paramid", "Calibration");
        int indx = QCParamdb.findRow(hm);
        if (indx >= 0) {
            Calibration = QCParamdb.getValue(indx, "enteredtext");
        }
        String line = "";
        HashSet<Double> rValueHs = new HashSet<>();

        for (int i = 1; i < text.length; i++) {
            line = text[i].replace("\r", "").replace("\n", "");
            if (line.startsWith("R") && line.contains("=")) {
                Calibration = "Pass";
                String word[] = line.split("=");
                String key = word[0].trim();
                double value = 0.0;

                if (word.length > 1 && !word[1].trim().isEmpty()) {
                    value = Double.parseDouble(word[1].trim());
                }
                rValueHs.add(value);
            }

        }
        for (Double val : rValueHs) {
            if (val < 0.99) {
                Calibration = "Fail";
            } else {
                continue;
            }
        }

        if (indx >= 0) {
            QCParamdb.setValue(indx, "enteredtext", Calibration);

        }

        logger.info(" Calibration File Parsed, Calibration : "+ Calibration);
    }

    private void processAutotunefile(String text[], HashMap<String, String> hm, String batchid) {
        logger.info("Parsing Auto tune File");
        hm.put("keyid1", batchid);
        hm.put("paramid", "Controls");
        int indx = QCParamdb.findRow(hm);
        Controls="";
        String line = "";
        if (indx >= 0) {
             Controls = QCParamdb.getValue(indx, "enteredtext");
        }

        for (int i = 1; i < text.length; i++) {
            boolean failflag=false;
            line = text[i].replace("\r", "").replace("\n", "");
            String regex = "(?i)" +
                    "(Resp\\s*\\(Flag\\)|" +
                    "Resp\\s*Ratio\\s*\\(Flag\\)|" +
                    "RSD%\\s*\\(Flag\\)|" +
                    "Background\\s*\\(Flag\\)|" +
                    "Axis\\s*\\(Flag\\)|" +
                    "W-10%\\s*\\(Flag\\))";

            Pattern pattern = Pattern.compile(regex);
            Matcher matcher = pattern.matcher(line);

            if (matcher.find()) {
                Controls="Pass";

                int rows = i + 1;
                String tbrows = text[rows].replace("\r", "").replace("\n", "");
                while (tbrows.matches("^\\s*\\d.*")) {

                    if (tbrows != null && tbrows.toLowerCase().contains("fail")) {
                        Controls = "Fail";
                        failflag=true;
                        break;
                    }
                    rows++;
                    tbrows = text[rows].replace("\r", "").replace("\n", "");
                }
                i = rows - 1;

            }
            if(failflag){
                break;
            }

        }


        if (indx >= 0) {
            QCParamdb.setValue(indx, "enteredtext", Controls);

        }
        logger.info(" Auto tune File Parsed, Controls : "+ Controls);


    }

    private DataSet checkValidBatchid(String batchid, String sourceFilename ) throws SapphireException {

        SafeSQL sf = new SafeSQL();
        StringBuilder batchQuery = new StringBuilder();
        batchQuery.append("SELECT qc.s_qcbatchid, sdi.keyid1,sdi.paramlistid,sdi.paramlistversionid,sdi.variantid,CAST(sdi.dataset AS varchar) AS dataset,sdi.paramid,sdi.paramtype,CAST(sdi.replicateid AS varchar) AS replicateid,sdi.enteredtext FROM s_qcbatch qc ")
                .append("LEFT JOIN sdidataitem sdi ON qc.s_qcbatchid = sdi.keyid1 WHERE qc.qcbatchstatus <> 'cancelled' AND qc.s_qcbatchid ='").append(batchid).append("' ");
        batchQuery.append("AND (sdi.sdcid = 'QCBatch' OR sdi.sdcid IS NULL) ");

        DataSet dsBatch = getQueryProcessor().getSqlDataSet(batchQuery.toString());
        if (!(QCParamdb != null && QCParamdb.getRowCount() >= 0))
            QCParamdb = dsBatch.copy();

        if (!(dsBatch != null && dsBatch.getRowCount() > 0)) {

            throw new SapphireException("\n\t" + batchid + " ,invalid Batch Id...");
        }

        return dsBatch;
    }

    private DataSet createCalDataSet(DataSet lvReadInputFileData) throws SapphireException {

        logger.info("Creating dataset for CAL STD 3 samples");
        HashMap<String, String> calHm = new HashMap<>();
        HashMap<String, String> unknownHm = new HashMap<>();
        calHm.put("calstd", "CALSTD3");

        DataSet calDs = lvReadInputFileData.getFilteredDataSet(calHm);


        if (null != calDs && calDs.getRowCount() != 0) {
            qcBatchId = calDs.getValue(0, "Batch Name").trim();
            qcBatchId = qcBatchId.substring(qcBatchId.indexOf("Q"), 13).trim();
            String queryToGetBatchSamples = "select distinct s.s_sampleid,qc.batchitemtype from s_sample s inner join sdidata sd on s.s_sampleid=sd.keyid1  inner join  s_qcbatchitem qc " +
                    "on qc.s_qcbatchid = sd.s_qcbatchid and sd.S_QCBATCHITEMID = qc.S_QCBATCHITEMID where " +
                    "sd.sdcid='Sample' " +
                    "and  qc.s_qcbatchid ='" + qcBatchId + "' " +
                    "and qc.batchitemtype in('CAL STD3')";

            DataSet batchDataSet = this.getQueryProcessor().getSqlDataSet(queryToGetBatchSamples);
            if (null != batchDataSet && batchDataSet.getRowCount() != 0) {
                logger.info(" Getting Batch Data From DataBase :: " + batchDataSet.toJSONString());
                calSample = batchDataSet.getValue(0, "s_sampleid");
                createCalcDSforsamples(calSample);
                return calDs;

            } else {
                throw new SapphireException("\n\t" + qcBatchId + " provided in the file, is not present in the lims application...");
            }
        } else {
            return calDs;
        }
    }

    private void createCalcDSforsamples(String calSample) throws SapphireException {
        logger.info("Under createCalCDSforsamples method...");

        String calqueryfordataitem = " SELECT CAST(di.dataset AS varchar) AS dataset,di.keyid1,di.keyid2,di.keyid3,di.sdcid,di.instrumentfieldid,di.paramlistid, " +
                "di.paramlistversionid,di.variantid,di.paramid,di.paramtype,CAST(di.replicateid AS varchar) AS replicateid,s_analystid, " +
                "di.enteredtext FROM sdidataitem di " +
                "where di.keyid1='" + calSample + "' " +
                "and di.paramtype='STD' and di.sdcid='Sample' " +
                "and di.dataset = ( SELECT MAX(dataset) FROM sdidataitem WHERE sdcid = 'Sample' AND keyid1 = di.keyid1 )";
        ;

        calSTDDs = this.getQueryProcessor().getSqlDataSet(calqueryfordataitem);

        logger.info("createCalCDSforsamples--> : " + calSTDDs.toString());
        checkingDS(calSTDDs, calSample);


    }

    private void createUnknownDSforsamples(String UnSample) throws SapphireException {
        String unknownueryfordataitem = " SELECT CAST(di.dataset AS varchar) AS dataset,di.keyid1,di.keyid2,di.keyid3,di.sdcid,di.instrumentfieldid,di.paramlistid, " +
                "di.paramlistversionid,di.variantid,di.paramid,di.paramtype,CAST(di.replicateid AS varchar) AS replicateid,s_analystid, " +
                "di.enteredtext FROM sdidataitem di " +
                "where di.keyid1='" + UnSample + "' " +
                "and di.paramtype='STD' and di.sdcid='Sample' " +
                "and di.dataset = ( SELECT MAX(dataset) FROM sdidataitem WHERE sdcid = 'Sample' AND keyid1 = di.keyid1 )";
        ;

        unknownSampleDS = this.getQueryProcessor().getSqlDataSet(unknownueryfordataitem);

        checkingDS(unknownSampleDS, UnSample);


    }

    private void setOperator(DataSet combineDS) {

        logger.info("Setting Operator name....");
        PropertyList pl3 = new PropertyList();

        if (null != combineDS && combineDS.getRowCount() != 0) {

            pl3.setProperty("sdcid", "Sample");
            pl3.setProperty("keyid1", combineDS.getColumnValues("keyid1", ";"));
            pl3.setProperty("paramlistid", combineDS.getColumnValues("paramlistid", ";"));
            pl3.setProperty("paramlistversionid", combineDS.getColumnValues("paramlistversionid", ";"));
            pl3.setProperty("variantid", combineDS.getColumnValues("variantid", ";"));
            pl3.setProperty("dataset", combineDS.getColumnValues("dataset", ";"));
            pl3.setProperty("paramid", combineDS.getColumnValues("paramid", ";"));
            pl3.setProperty("paramid", combineDS.getColumnValues("paramid", ";"));
            pl3.setProperty("paramtype", combineDS.getColumnValues("paramtype", ";"));
            //pl3.setProperty("datatypes", dsExtDataSet.getColumnValues("datatypes", ";"));
            pl3.setProperty("replicateid", combineDS.getColumnValues("replicateid", ";"));
            pl3.setProperty("propsmatch", "Y");
            pl3.setProperty("s_analystid", combineDS.getColumnValues("s_analystid", ";"));

        }

        try {
            getActionProcessor().processAction("EditDataItem", "1", pl3);

        } catch (ActionException e) {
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

    private DataSet readInputFileData(Attachment attachment, PropertyList pl) throws SapphireException {
        logger.info(" Inside the readInput File Data Method");
        CSVParser csvParser = new CSVParser();
        DataSet csvDataDS = csvParser.parseCSVStream(attachment.getInputStream());
        logger.info("CVSDateDS : " + csvDataDS.toString());


        csvDataDS.addColumn("sampleID", DataSet.STRING);
        csvDataDS.addColumn("paramType", DataSet.STRING);
        csvDataDS.addColumn("codesample", DataSet.STRING);
        csvDataDS.addColumn("calstd", DataSet.STRING);
        csvDataDS.addColumn("unknownSample", DataSet.STRING);


        int rows = csvDataDS.getRowCount();
        String sampleNameArr[] = new String[rows];

        String sampleName = "";
        for (int i = 0; i < rows; i++) {
            //sampleName = csvDataDS.getValue(i, "Sample Name");
            sampleName = csvDataDS.getValue(i, "Sample Name");
            if (sampleName.matches(regex)) {
                sampleNameArr = sampleName.split("\\s+");
                csvDataDS.setString(i, "codesample", "CODESAMPLE");
                csvDataDS.setString(i, "sampleID", sampleNameArr[0]);
                csvDataDS.setString(i, "paramType", sampleNameArr[1]);
//                csvDataDS.setString(i, "calstd", "");
//                csvDataDS.setString(i, "unknownSample", "");
            }
//            if(sampleName.matches(Calregex)){
//                csvDataDS.setString(i, "sampleID", "");
//                csvDataDS.setString(i, "paramType", "");
//                csvDataDS.setString(i, "calstd", "CALSTD3");
//                csvDataDS.setString(i, "unknownSample", "");
//            }
            if (sampleName.matches(Unknownregex)) {
                csvDataDS.setString(i, "sampleID", sampleName);
//                csvDataDS.setString(i, "paramType", "");
//                csvDataDS.setString(i, "calstd", "");
                csvDataDS.setString(i, "unknownSample", "UNKNOWN");

            }

        }
        csvDataDS.sort("sampleID,Analyte");
        logger.info("CVSDateDS after adding 3 columns : " + csvDataDS.toString());

        return csvDataDS;
    }


    private DataSet getRequiredValuesfromDatabase(String sampleId, PropertyList propertyList, String qcBatchId) throws SapphireException {
        logMessage(" Getting Required Database Value from lv database ");

        String queryToGetParamDetails =
                "select CAST(di.dataset AS varchar) AS dataset,sd.s_qcbatchid ,sd.keyid1,sd.keyid2,sd.keyid3,sd.sdcid,di.instrumentfieldid, di.paramlistid, di.paramlistversionid, di.variantid, di.paramid, di.paramtype, " +
                        "CAST(di.replicateid AS varchar) AS replicateid,di.s_analystid,di.enteredtext AS enteredtext from  sdidataitem di  join sdidata sd on sd.sdcid = di.sdcid and sd.keyid1 = di.keyid1  " +
                        "and sd.keyid2 = di.keyid2 and  sd.keyid3 = di.keyid3 and sd.paramlistid = di.paramlistid " +
                        "and sd.paramlistversionid = di.paramlistversionid and sd.variantid = di.variantid " +
                        "and sd.dataset = di.dataset left join sdiworkitem wi on wi.workitemid = sd.sourceworkitemid " +
                        "and wi.workiteminstance = sd.sourceworkiteminstance and wi.keyid1 = sd.keyid1 " +
                        "and wi.keyid2 = sd.keyid2  and wi.keyid3 = sd.keyid3 and wi.sdcid = sd.sdcid " +
                        "join paramlist pl on sd.paramlistid = pl.paramlistid and sd.paramlistversionid = pl.paramlistversionid " +
                        "and sd.variantid = pl.variantid join instrument i on i.instrumenttype = pl.s_instrumenttype " +
                        "and (i.instrumentmodelid = pl.s_instrumentmodel or  pl.s_instrumentmodel is null) " +
                        "Inner join  s_qcbatchitem qc " +
                        "on qc.s_qcbatchid = sd.s_qcbatchid and sd.S_QCBATCHITEMID = qc.S_QCBATCHITEMID " +
                        "where di.sdcid = 'Sample' " +
                        "and di.keyid1 in ('" + sampleId.replaceAll(BaseAction.DEFAULT_SEPARATOR, "','") + "') " +
                        " and sd.s_qcbatchid= '" + qcBatchId + "' " + //and qc.batchitemtype='Unknown'"+
                        "and i.instrumentid= '" + propertyList.getProperty("InstrumentId") + "' and di.instrumentfieldid is not null " +
                        "and sd.s_datasetstatus not in('Cancelled') " +
                        "and di.dataset = ( SELECT MAX(dataset) FROM sdidataitem WHERE sdcid = 'Sample' AND keyid1 = di.keyid1 )";

        DataSet dbDataSet = this.getQueryProcessor().getSqlDataSet(queryToGetParamDetails);


        if (null != dbDataSet && dbDataSet.getRowCount() != 0) {
            logger.info(" Getting Data From DataBase :: " + dbDataSet.toJSONString());
            return dbDataSet;
        } else {
            throw new SapphireException("\n\t" + sampleId + " provided in the file, are not present in the application...");
        }


    }

    private void checkingDS(DataSet dbDataSet, String sampleid) throws SapphireException {
        logger.info("Checking dataset in Lims, already pasred or not...");
        HashMap<String, String> sampleHm = new HashMap<>();
        sampleHm.put("keyid1", sampleid);
        DataSet filterDbDataSet = dbDataSet.getFilteredDataSet(sampleHm);

        EnterTexthm.put("enteredtext", null);
        ArrayList<DataSet> groupBySDIDataSet = filterDbDataSet.getGroupedDataSets("dataset");

        boolean dsflag = true;

        for (DataSet eachDataSet : groupBySDIDataSet) {

            if (eachDataSet.getRowCount() != eachDataSet.getFilteredDataSet(EnterTexthm).getRowCount()) {
                dsflag = false;
            } else {
                dsflag = true;
            }

        }

        if (!dsflag) {
            throw new SapphireException(" No empty dataset available to parse the data!!..");
        }

    }


    private DataSet getFinalDataSet(DataSet lvReadInputFileData, DataSet lvDataSetRequiredData, DataSet fetchInstrumentFieldIdDS, String sampleId, DataSet CALSTDDSinFile) throws SapphireException {
        logger.info("getFinalDataSet method ...");
        combineDS = lvDataSetRequiredData.copy();
        logger.info("Before entering the value in combineDS : " + combineDS);
        HashMap<String, String> codeHM = new HashMap<>();
        codeHM.put("codesample", "CODESAMPLE");
        DataSet codeSampleDS = lvReadInputFileData.getFilteredDataSet(codeHM);
        logger.info("all sample with code in the file : " + codeSampleDS);
        HashMap<String, String> UnHM = new HashMap<>();
        UnHM.put("unknownSample", "UNKNOWN");
        DataSet unknownSampleDS = lvReadInputFileData.getFilteredDataSet(UnHM);
        logger.info("all unknown sample in the file : " + unknownSampleDS);

        for (int i = 0; i < fetchInstrumentFieldIdDS.getRowCount(); i++) {

            HashMap<String, String> hm = new HashMap<>();
            String instrumentField = fetchInstrumentFieldIdDS.getValue(i, "instrumentfieldid");
            logger.info("Itereting instrumnet field id : " + instrumentField);
            instrumentField = CheckfieldLengthInvaildChar(instrumentField); //method check length and remove Instrument field's invaild character
            String instrumentFieldid[] = instrumentField.split("_");
            String analyte = instrumentFieldid[0];
            boolean Analyteflag = CheckAnlalytes(analyte); //Checking 30 analytes list
            if (Analyteflag == false) continue;
            if (instrumentFieldid.length == 3) {
                String paramtype = instrumentFieldid[1];
                String paramInFile = instrumentFieldid[2];
                hm.put("Analyte", analyte);
                if (paramtype.equalsIgnoreCase("STD")) {
                    paramtype = paramtype + "3";
//                    logger.info("Add STD sample...");
//                    addCalSTDSample(CALSTDDSinFile, instrumentField, hm, paramInFile);
                }


                hm.put("paramType", paramtype);

                List<DataSet> groupedDSBySampleid = new ArrayList<>();
                groupedDSBySampleid = codeSampleDS.getGroupedDataSets("sampleID");
                boolean replicateflag = true;
                String replicateSample = "";
                for (DataSet ds : groupedDSBySampleid) {
                    logger.info("Ds -> " + ds.toString());

                    String sampleidinDS = ds.getValue(0, "sampleID");
                    logger.info("Parsing the sampleid : " + sampleidinDS);

                    checkingDS(lvDataSetRequiredData, sampleidinDS);// checking dataset in lims, sample is already pasred or not

                    String sampleNameinDS = ds.getValue(0, "Sample Name");
                    hm.put("sampleID", sampleidinDS);
                    if (sampleNameinDS.matches(regex)) {

                        DataSet filteredBySampleAnalyteParamtype = ds.getFilteredDataSet(hm);

                        if (null != filteredBySampleAnalyteParamtype && filteredBySampleAnalyteParamtype.getRowCount() != 0) {
                            logger.info(" Filtered Dataset By Sample Analyte Paramtype: " + filteredBySampleAnalyteParamtype.toString());


                            AddReplicate(filteredBySampleAnalyteParamtype, hm, paramInFile, instrumentField, sampleidinDS);   // if the replicate will not in the lims then it will add to it from file

                        }

                    }

                }

                hm.clear();

            } else if (instrumentFieldid.length == 2) {
                logger.info(" Unknown samples ");
                hm.put("Analyte", analyte);
                String paramInFile = instrumentFieldid[1];
                List<DataSet> groupedDSBySampleid = new ArrayList<>();
                groupedDSBySampleid = unknownSampleDS.getGroupedDataSets("sampleID");
                for (DataSet ds : groupedDSBySampleid) {
                    logger.info("Ds -> " + ds.toString());

                    String sampleidinDS = ds.getValue(0, "sampleID");
                    logger.info("Parsing for sampleid(Unknown) : " + sampleidinDS);
                    //checkingDS(lvDataSetRequiredData, sampleidinDS);// checking dataset in lims, sample is already pasred or not

                    String sampleNameinDS = ds.getValue(0, "Sample Name");
                    hm.put("sampleID", sampleidinDS);
                    if (sampleNameinDS.matches(Unknownregex)) {

                        DataSet filteredByUnSampleAnalyte = ds.getFilteredDataSet(hm);

                        if (null != filteredByUnSampleAnalyte && filteredByUnSampleAnalyte.getRowCount() != 0) {
                            logger.info(" Filtered Dataset By Sample Analyte (unknown): " + filteredByUnSampleAnalyte.toString());


                            AddReplicate(filteredByUnSampleAnalyte, hm, paramInFile, instrumentField, sampleidinDS);   // if the replicate will not in the lims then it will add to it from file

                        }
                    }
                }


            }
        }
        return combineDS;
    }

    private void addCalSTDSample(DataSet CALSTDDSinFile, String instrumentField, HashMap<String, String> analytHM, String paraminfile) {
        HashMap<String, String> instHm = new HashMap<>();
        instHm.put("instrumentfieldid", instrumentField);

        DataSet rowinFile = CALSTDDSinFile.getFilteredDataSet(analytHM);
        if (null != rowinFile && rowinFile.getRowCount() != 0) {

            String paramvalue = rowinFile.getValue(0, paraminfile);
            String operator = rowinFile.getValue(0, "Operator");
            DataSet rowinLims = calSTDDs.getFilteredDataSet(instHm);

            if (null != rowinLims && rowinLims.getRowCount() != 0) {

                int row = combineDS.addRow();
                combineDS.setValue(row, "keyid1", rowinLims.getValue(0, "keyid1"));
                combineDS.setValue(row, "sdcid", "Sample");
                //combineDS.setValue(row, "paramid", filteredBySampleAnalyteParamtype.getValue(0, "paramid"));
                combineDS.setValue(row, "paramid", rowinLims.getValue(0, "paramid"));
                combineDS.setValue(row, "paramlistid", rowinLims.getValue(0, "paramlistid"));
                combineDS.setValue(row, "paramlistversionid", rowinLims.getValue(0, "paramlistversionid"));
                combineDS.setValue(row, "variantid", rowinLims.getValue(0, "variantid"));
                combineDS.setValue(row, "replicateid", rowinLims.getValue(0, "replicateid"));
                combineDS.setValue(row, "paramtype", rowinLims.getValue(0, "paramtype"));
                combineDS.setValue(row, "enteredtext", paramvalue);
                combineDS.setValue(row, "instrumentfieldid", instrumentField);
                // resultDataSet.setValue(row, "datacaptureid", dataCaptureID);
                combineDS.setValue(row, "dataset", rowinLims.getValue(0, "dataset"));
                combineDS.setValue(row, "s_analystid", operator);
            }
        }
    }


    private String CheckfieldLengthInvaildChar(String instrumentField) {
        logger.info("checking length and invaild character of instrument field");
        String validField = instrumentField.replaceAll("[µμ?`~|^\\\\\\[\\]\\{\\}\",]", "");
        ;

        if (validField.length() > 40) {
            validField = validField.substring(0, 39);
        }
        return validField;
    }

    private void AddReplicate(DataSet filteredBySampleAnalyteParamtype, HashMap<String, String> hm, String paramInfile, String instrumentField, String sampleid) {
        logger.info("Adding replicate for sample id :" + sampleid + " and analyte :" + instrumentField);

        HashMap<String, String> hm1 = new HashMap<>();
        String param = "";
        String dataset = "";
        String variantid = "";
        String paramlistid = "";
        String paramversionid = "";
        String paramtype = "";


        HashMap<String, String> intrumentHM = new HashMap<>();
        intrumentHM.put("instrumentfieldid", instrumentField);
        intrumentHM.put("keyid1", sampleid);

        DataSet paramDetailDB = combineDS.getFilteredDataSet(intrumentHM);
        logger.info("dataset present in lims : " + paramDetailDB);

        if (paramDetailDB.getRowCount() > 0) {
            paramversionid = paramDetailDB.getValue(0, "paramlistversionid");
            variantid = paramDetailDB.getValue(0, "variantid");
            dataset = paramDetailDB.getValue(0, "dataset");
            param = paramDetailDB.getValue(0, "paramid");
            paramtype = paramDetailDB.getValue(0, "paramtype");
            paramlistid = paramDetailDB.getValue(0, "paramlistid");

            hm1.put("paramlistid", paramlistid);
            hm1.put("paramtype", paramtype);
            hm1.put("keyid1", filteredBySampleAnalyteParamtype.getValue(0, "sampleID"));
            hm1.put("paramid", param);
            hm1.put("dataset", dataset);

            DataSet alreadyPresentDs = combineDS.getFilteredDataSet(hm1);

            int replicate = 1;
            for (int i = 0; i < filteredBySampleAnalyteParamtype.getRowCount(); i++) {
                // String replicate = filteredBySampleAnalyteParamtype.getValue(i, "replicate");
                String analyte = filteredBySampleAnalyteParamtype.getValue(i, "Analyte");
                String tuneStep = filteredBySampleAnalyteParamtype.getValue(i, "Tune Step");
                if (analyte.equalsIgnoreCase("Sn") && !tuneStep.equalsIgnoreCase("1")) continue;
                logger.info("Replicate adding : " + replicate + " for paramtype :" + paramtype);

                String paramValue = filteredBySampleAnalyteParamtype.getValue(i, paramInfile);
                String operator = filteredBySampleAnalyteParamtype.getValue(i, "Operator");
                hm1.put("replicateid", String.valueOf(replicate));
                // int indx1 = combineDS.findRow(hm1);
                int indx = alreadyPresentDs.findRow(hm1);

                if (indx < 0) {

                    int row = combineDS.addRow();
                    combineDS.setValue(row, "keyid1", filteredBySampleAnalyteParamtype.getValue(0, "sampleID"));
                    combineDS.setValue(row, "sdcid", "Sample");
                    //combineDS.setValue(row, "paramid", filteredBySampleAnalyteParamtype.getValue(0, "paramid"));
                    combineDS.setValue(row, "paramid", param);
                    combineDS.setValue(row, "paramlistid", paramlistid);
                    combineDS.setValue(row, "paramlistversionid", paramversionid);
                    combineDS.setValue(row, "variantid", variantid);
                    //combineDS.setValue(row, "replicateid", replicate);
                    combineDS.setValue(row, "replicateid", String.valueOf(replicate));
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
                replicate++;

            }
        }

    }

    private boolean CheckAnlalytes(String analyte) {

        Set<String> ANALYTE_SET = new HashSet<>(Set.of("BE", "B", "NA", "MG", "AL", "SI", "P", "K", "CA", "TI", "V", "CR", "MN", "FE", "CO",
                "NI", "CU", "ZN", "AS", "SE", "ZR", "MO", "AG", "CD", "SN", "SB", "BA", "W", "TL", "PB"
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
        resultGridOptions.setAutoAddDataset(ResultGridOptions.AutoAddDataSet.REMEASURE);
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
            additionalFields.put("s_analystid", resultSet.getValue(i, "s_analystid"));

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

