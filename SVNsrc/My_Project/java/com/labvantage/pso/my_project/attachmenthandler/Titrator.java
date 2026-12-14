package com.labvantage.pso.my_project.attachmenthandler;


import com.labvantage.pso.my_project.dao.SDMSDao;
import com.labvantage.pso.my_project.util.SDMSutil;
import com.labvantage.sapphire.modules.sdms.util.ResultDataGrid;
import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.attachment.Attachment;
import sapphire.attachmenthandler.BaseAttachmentHandler;
import sapphire.util.DataSet;
import sapphire.util.SafeSQL;
import sapphire.xml.PropertyList;
import java.io.*;
import java.util.*;
import java.io.InputStream;
import java.util.List;
import java.util.stream.Collectors;

/*
 * Copyright (c) 2026 LabVantage.  All rights reserved.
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
public class Titrator extends BaseAttachmentHandler {
    static final String LABVANTAGE_SVN_ID = "$$Rev: $";
    public static final String FIELD_SEPARATOR_SEMICOLON = ";";
    public static final String FIELD_ID1Value = "ID1.Value";
    public static final String FIELD_RS03Name = "RS03.Name";
    public static final String FIELD_RS04Name = "RS04.Name";
    public static final String FIELD_RS03Value = "RS03.Value";
    public static final String FIELD_RS04Value = "RS04.Value";
    DataSet combineDS = new DataSet();
    DataSet dbDataSetNumber = new DataSet();
    StringBuilder instrufieldQuery = new StringBuilder();
    SafeSQL safeSQL = new SafeSQL();
    String regex = "(?i)^S-\\d{6}-\\d{5}$";
    String instrumentId = "", datacaptureId = "";

    @Override
    public void handleData(List<Attachment> list, PropertyList propertyList) throws SapphireException {
        logMessage("handleData() is executing!!!");
        DataSet resultSet = new DataSet();

        for (Attachment lvAttachment : list) {
            datacaptureId = lvAttachment.getKeyId1();
            instrumentId = SDMSDao.getInstrumentId(datacaptureId, getQueryProcessor());
            //instrumentId="TitratorSDMS";
            String fileName = lvAttachment.getSourceFilename();
            String fileType = fileName.substring(fileName.lastIndexOf(".") + 1);
            propertyList.setProperty("InstrumentId", instrumentId);
            if ("csv".equalsIgnoreCase(fileType)) {
            resultSet = processRawData(lvAttachment.getInputStream(), instrumentId, lvAttachment.getSourceFilename()); //creating final dataset for dateEntry
            logMessage("File - " + fileName + " parsed...");
             } else
                  throw new SapphireException("No files to parse....");

            ResultDataGrid sampleResultDataGrid = (ResultDataGrid) SDMSutil.createResultGrid(resultSet, propertyList, this.getConnectionProcessor().getConnectionInfo(this.getConnectionId()));
             logger.info(sampleResultDataGrid.toString() + "\nGoing to save now .......\n" + sampleResultDataGrid.getDataSet().toJSONString());
             sampleResultDataGrid.save();
            logMessage("Data is updated in LIMS successfully!!!");
            logMessage("handleData() is executed successfully!!!");
        }
    }

    private DataSet processRawData(InputStream inputStream, String instrumentId, String sourceFilename) throws SapphireException {
        //Result set
        DataSet rawDataSet = new DataSet();
        DataSet resultSet = new DataSet();
        //add columns to result dataset
        rawDataSet.addColumn("sampleid", DataSet.STRING);
        rawDataSet.addColumn("phparam", DataSet.STRING);
        rawDataSet.addColumn("phvalue", DataSet.STRING);
        rawDataSet.addColumn("conparam", DataSet.STRING);
        rawDataSet.addColumn("convalue", DataSet.STRING);

        String[] headerTitles = null;
        String[] splittedValues = null;
        String line = "";
        int countrow = 0;
        boolean headerfound = false;
        BufferedReader bufferedReader = null;
        int indexofsampleid = 0, indexofphparam = 0, indexofphvalue = 0, indexofconparam = 0, indexofconvalue = 0;
        /*Start of File Reading Code Block*/
        //Get the instrument model mapping
        try {
//            XSSFWorkbook wb = new XSSFWorkbook(inputStream);
//            XSSFSheet ws = wb.getSheetAt(0);
//            Iterator<Row> ir = ws.iterator();
//            while (ir.hasNext()) {
//                Row row = ir.next();
//                Iterator<Cell> ic = row.cellIterator();
//                while (ic.hasNext()) {
//                    Cell cell = ic.next();
//                    value = cell.getStringCellValue();
            InputStreamReader inputStreamReader = new InputStreamReader(inputStream, "UTF-8");
            bufferedReader = new BufferedReader(inputStreamReader);
            //Reading the raw file
            while ((line = bufferedReader.readLine()) != null) {
                if (!line.isBlank()) {
                        if (line.toLowerCase().startsWith("id1")) {
                            countrow++;
                            headerfound = true;
                            headerTitles = line.split(FIELD_SEPARATOR_SEMICOLON);
                            indexofsampleid = SDMSDao.findIndexOfField(headerTitles, FIELD_ID1Value);
                            indexofphparam =  SDMSDao.findIndexOfField(headerTitles, FIELD_RS03Name);
                            indexofphvalue =  SDMSDao.findIndexOfField(headerTitles, FIELD_RS03Value);
                            indexofconparam = SDMSDao.findIndexOfField(headerTitles, FIELD_RS04Name);
                            indexofconvalue = SDMSDao.findIndexOfField(headerTitles, FIELD_RS04Value);
                        } else if (headerfound) {
                            countrow++;
                            splittedValues = line.split(FIELD_SEPARATOR_SEMICOLON);

                            String sampleid = splittedValues[indexofsampleid].replaceAll("\\s+", "");
                            ;
                            String ph = splittedValues[indexofphparam].replaceAll("\\s+", "");
                            String phvalue = splittedValues[indexofphvalue].replaceAll("\\s+", "");
                            String conductivity = splittedValues[indexofconparam].replaceAll("\\s+", "");
                            String convalue = splittedValues[indexofconvalue].replaceAll("\\s+", "");
                            if (!sampleid.isBlank()) {
                                int rowNum1 = rawDataSet.addRow();
                                rawDataSet.setValue(rowNum1, "sampleid", sampleid);
                                rawDataSet.setValue(rowNum1, "phparam", ph);
                                rawDataSet.setValue(rowNum1, "phvalue", phvalue);
                                rawDataSet.setValue(rowNum1, "conparam", conductivity);
                                rawDataSet.setValue(rowNum1, "convalue", convalue);
                            }

                        } else {
                            countrow++;
                        }
                    }
                //logMessage("Row = " + cell.getRowIndex() + ", Cell = " + cell.getColumnIndex() + ", Value = " + value);
                }



        if (rawDataSet.getRowCount() > 0 && rawDataSet != null) {
                rawDataSet.sort("sampleid");
                logger.info("Raw DataSet : \n" + rawDataSet.toString());
                HashMap<String, String> instrumentfieldhm = new HashMap<>();

                String sampleId = Arrays.stream(rawDataSet.getColumnValues("sampleid", ";").split(";")).filter(s -> !s.isEmpty()).distinct().collect(Collectors.joining(";"));
                DataSet lvDataSetRequiredData = SDMSDao.getRequiredValuesfromDatabase(sampleId, instrumentId,this.getQueryProcessor()); //getting value from database
              logger.info(" Getting Data From DataBase :: " + lvDataSetRequiredData.toString());
                getMissingValues(sampleId, lvDataSetRequiredData.getColumnValues("keyid1", ";"));//Identifying which sample ids are not present in database

                if(lvDataSetRequiredData.getRowCount()>0 && lvDataSetRequiredData != null){
                    for(int indx=0 ; indx < lvDataSetRequiredData.getRowCount() ; indx++ )
                    instrumentfieldhm.put(lvDataSetRequiredData.getValue(indx,"instrumentfieldid"),lvDataSetRequiredData.getValue(indx,"paramid"));
                }

            String datesetNumbersql = "select CAST(dataset AS varchar) AS dataset,keyid1,sdcid,paramlistid,paramlistversionid,variantid,s_datasetstatus,case when s_datasetstatus = 'Initial' then 'Y'else 'N'end as dsavailable from sdidata where keyid1 in ('" + sampleId.replaceAll(BaseAction.DEFAULT_SEPARATOR, "','") + "') ";
            dbDataSetNumber = this.getQueryProcessor().getSqlDataSet(datesetNumbersql);
            logger.info(" Getting dbDataSetNumber From DataBase :: " + dbDataSetNumber.toString());


               //Fetching instrumentfields
                logMessage("Data Import for Instrument " + instrumentId);
                DataSet fetchInstrumentFieldIdDS=SDMSDao.getInstrumentFields(instrumentId,this.getQueryProcessor());
                logger.info("fetchInstrumentFieldIdDS : " + fetchInstrumentFieldIdDS.toString());

                resultSet = getFinalDataSet(rawDataSet, lvDataSetRequiredData, instrumentfieldhm); //creating final dataset
                logger.info("Final DataSet: \n"+resultSet.toString());
            }
    }
        catch(Exception e) {
            e.printStackTrace();
        }
        return resultSet;
    }

    private DataSet getFinalDataSet(DataSet lvReadInputFileData, DataSet lvDataSetRequiredData, HashMap<String,String> fetchInstrumentFieldIdDS) throws SapphireException {
        logger.info("getFinalDataSet method ...");
        combineDS = lvDataSetRequiredData.copy();
        logger.info("Before entering the value in combineDS : " + combineDS);
        HashMap<String, String> hm = new HashMap<>();


            List<DataSet> groupedDSBySampleid = new ArrayList<>();
            groupedDSBySampleid = lvReadInputFileData.getGroupedDataSets("sampleid");

            for (DataSet ds : groupedDSBySampleid) {
                String Sampleid = ds.getValue(0, "sampleid");
                hm.put("sampleid", Sampleid);
                HashMap<String, String> hm1 = new HashMap<>();
                hm1.put("keyid1", Sampleid);
                //hm1.put("instrumentfieldid", instrumentField);
                DataSet elemnetDs = lvDataSetRequiredData.getFilteredDataSet(hm1);
                if (elemnetDs.getRowCount() > 0) {
                    if (!Sampleid.matches(regex)) break;
                    else ParseValue(fetchInstrumentFieldIdDS, ds.getFilteredDataSet(hm), elemnetDs, hm1,Sampleid);
                }
            }

        return combineDS;
    }

    private void ParseValue(HashMap<String, String> hmIns, DataSet ds, DataSet elemnetDs, HashMap<String, String> hm1,String SampleID) {
        logger.info("Parsing the value......");
        logger.info("Rows present in file for element label: \n" + ds.toString());
        logger.info("Rows present in Lims for element label: \n" + elemnetDs.toString());
        String paramlistid = elemnetDs.getValue(0, "paramlistid");
        String Paramversionid = elemnetDs.getValue(0, "paramlistversionid");
        String variantid = elemnetDs.getValue(0, "variantid");
        HashMap<String,String>dshm=new HashMap<>();
        int datasetCount = 1;

        int replicate=1;


        for (int i = 0; i < ds.getRowCount(); i++) {

            while(true){
                dshm.put("keyid1",SampleID);
                dshm.put("dataset",String.valueOf(datasetCount));
                int dsindex =dbDataSetNumber.findRow(dshm);
            if(dsindex>=0){
                dshm.put("dsavailable","Y");
                int dsindex2=dbDataSetNumber.findRow(dshm);
                if(dsindex2>=0) {
                    datasetCount =Integer.parseInt(dbDataSetNumber.getValue(dsindex, "dataset"));
                    dbDataSetNumber.setValue(dsindex2,"dsavailable","N");
                    break;
                }
                else{
                    datasetCount++;
                }
            }
            else{
                break;
            }
             dshm.clear();
            }

            hm1.put("dataset", String.valueOf(datasetCount));
            hm1.put("replicateid",String.valueOf(replicate));

            for (Map.Entry<String, String> entry : hmIns.entrySet()) {
                String instrumentfield = entry.getKey();
                String param = entry.getValue();
                String paramValue="";
                if(instrumentfield.equalsIgnoreCase("RS03.Value")) {
                    paramValue=ds.getValue(i,"phvalue");
                }
                if(instrumentfield.equalsIgnoreCase("RS04.Value")) {
                    paramValue=ds.getValue(i,"convalue");
                }
                hm1.put("instrumentfieldid",instrumentfield);
                hm1.put("paramid", param);
                logger.info("Sampleid " + elemnetDs.getValue(0, "keyid1") + " Param : " + param + " ParamValue: " + paramValue);

                int indx = elemnetDs.findRow(hm1);
                if (indx >= 0) {
                    int indx1 = combineDS.findRow(hm1);
                    combineDS.setValue(indx1, "enteredtext", paramValue);
                    combineDS.setValue(indx1,"datacaptureid",datacaptureId);
                    combineDS.setValue(indx1,"instrumentid",instrumentId);
                } else {
                    int row = combineDS.addRow();
                    combineDS.setValue(row, "keyid1", elemnetDs.getValue(0, "keyid1"));
                    combineDS.setValue(row, "sdcid", "Sample");
                    combineDS.setValue(row, "paramid", param);
                    combineDS.setValue(row, "paramlistid", paramlistid);
                    combineDS.setValue(row, "paramlistversionid", Paramversionid);
                    combineDS.setValue(row, "variantid", variantid);
                    combineDS.setValue(row, "replicateid", String.valueOf(replicate));
                    combineDS.setValue(row, "enteredtext", paramValue);
                    combineDS.setValue(row, "dataset", String.valueOf(datasetCount));
                    combineDS.setValue(row,"datacaptureid",datacaptureId);
                    combineDS.setValue(row,"instrumentid",instrumentId);
                    combineDS.setValue(row,"instrumentfieldid",instrumentfield);
                }
            }
            replicate++;

        }
    }


    public void getMissingValues(String str1, String str2) {
        logger.info("Under the getMissingValues method for sampleids");
        List<String> list1 = Arrays.asList(str1.split(";"));
        List<String> list2 = Arrays.asList(str2.split(";"));
        List<String> missing = new ArrayList<>();
        for (String s : list1) {
            if (!list2.contains(s)) {
                missing.add(s);
            }
        }
        if (missing.size() > 0)
            logMessage("SampleID(s) " + String.join(", ", missing) + " not found…");
    }
}
