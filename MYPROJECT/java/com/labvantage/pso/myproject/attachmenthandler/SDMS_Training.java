package com.labvantage.pso.myproject.attachmenthandler;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.action.EnterDataItem;
import sapphire.action.SyncSDIDataSetStatus;
import sapphire.action.SyncSDIWIStatus;
import sapphire.action.UpdateDatasetStatus;
import sapphire.attachment.Attachment;
import sapphire.attachmenthandler.BaseAttachmentHandler;
import sapphire.util.DataSet;
import sapphire.util.SafeSQL;
import sapphire.util.StringUtil;
import sapphire.xml.PropertyList;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.*;

public class SDMS_Training extends BaseAttachmentHandler{
    private String sampleidcolumn = "";
    public void handleData(List<Attachment> attachments, PropertyList propertyList) throws SapphireException {
        sampleidcolumn = propertyList.getProperty("sampleidcolumn", "");
        for (int i = 0; i < attachments.size(); i++) {
            Attachment attachment = attachments.get(i);
            logger.info("File Name ===> " + attachment.getFilename());
            try {
                DataSet readFileDS = startReadFile(attachment, sampleidcolumn);
                DataSet AliasSampleDS = getNecessaryValues(readFileDS);
                DataSet combinedDS = combineValues(AliasSampleDS, readFileDS);
                doDataEntryOperation(combinedDS, attachment.getKeyId1());
            }
            catch (Exception e) {
                throw new SapphireException("Error :: " + attachment.getFilename() + e.getMessage());
            }
        }

    }

    private void doDataEntryOperation(DataSet readFileDS, String keyId1) throws ActionException {
        PropertyList plEditDataItem = new PropertyList();
        plEditDataItem.setProperty(EnterDataItem.PROPERTY_SDCID, "Sample");
        plEditDataItem.setProperty(EnterDataItem.PROPERTY_KEYID1, readFileDS.getColumnValues("s_sampleid", ";"));
        plEditDataItem.setProperty(EnterDataItem.PROPERTY_PARAMLISTID, readFileDS.getColumnValues("paramlistid", ";"));
        plEditDataItem.setProperty(EnterDataItem.PROPERTY_PARAMLISTVERSIONID, readFileDS.getColumnValues("paramlistversionid", ";"));
        plEditDataItem.setProperty(EnterDataItem.PROPERTY_VARIANTID, readFileDS.getColumnValues("variantid", ";"));
        plEditDataItem.setProperty(EnterDataItem.PROPERTY_DATASET, readFileDS.getColumnValues("dataset", ";"));
        plEditDataItem.setProperty(EnterDataItem.PROPERTY_PARAMID, readFileDS.getColumnValues("paramid", ";"));
        plEditDataItem.setProperty(EnterDataItem.PROPERTY_PARAMTYPE, readFileDS.getColumnValues("paramtype", ";"));
        plEditDataItem.setProperty(EnterDataItem.PROPERTY_REPLICATEID, readFileDS.getColumnValues("replicateid", ";"));
        plEditDataItem.setProperty(EnterDataItem.PROPERTY_ENTEREDTEXT, readFileDS.getColumnValues("displayvalue", ";").replaceAll("\"", ""));
        plEditDataItem.setProperty(EnterDataItem.PROPERTY_AUDITREASON, "SDMS Instrument- Spectra Run");
        plEditDataItem.setProperty(EnterDataItem.PROPERTY_AUDITACTIVITY, "SDMS Instrument- Spectra Run");
        plEditDataItem.setProperty("datacaptureid", StringUtil.repeat(keyId1, readFileDS.getRowCount(), ";"));
        plEditDataItem.setProperty(EnterDataItem.PROPERTY_PROPSMATCH, "Y");

        getActionProcessor().processAction(EnterDataItem.ID, EnterDataItem.VERSIONID, plEditDataItem);

        PropertyList plUpdateDataSetStatus = new PropertyList();
        plUpdateDataSetStatus.setProperty(UpdateDatasetStatus.PROPERTY_SDCID, "Sample");
        plUpdateDataSetStatus.setProperty(UpdateDatasetStatus.PROPERTY_KEYID1, readFileDS.getColumnValues("s_sampleid", ";"));

        getActionProcessor().processAction(UpdateDatasetStatus.ID, UpdateDatasetStatus.VERSIONID, plUpdateDataSetStatus);

        getActionProcessor().processAction(SyncSDIDataSetStatus.ID, SyncSDIDataSetStatus.VERSIONID, plUpdateDataSetStatus);

        getActionProcessor().processAction(SyncSDIWIStatus.ID, SyncSDIWIStatus.VERSIONID, plUpdateDataSetStatus);

    }

    private DataSet combineValues(DataSet aliasSampleDS, DataSet readFileDS) {
        HashMap<String, String> filter = new HashMap<>();
        if (!aliasSampleDS.isValidColumn("displayvalue")) {
            aliasSampleDS.addColumn("displayvalue", DataSet.STRING);
        }

        for (int i = 0; i < aliasSampleDS.getRowCount(); i++) {
            filter.put("s_sampleid", aliasSampleDS.getValue(i, "s_sampleid"));
            filter.put("paramid", aliasSampleDS.getValue(i, "paramid"));

            int row1 = readFileDS.findRow(filter);
            if (row1 >= 0) {
                aliasSampleDS.setValue(i, "displayvalue", readFileDS.getValue(row1, "displayvalue"));
            }
        }

        logger.info(aliasSampleDS.toString());

        return aliasSampleDS;
    }

    private DataSet getNecessaryValues(DataSet readFileDS) throws SapphireException {
        DataSet sampleInfoDS = new DataSet();

        try {
            if (readFileDS.getRowCount() > 0) {
                String sampleid = readFileDS.getColumnValues("s_sampleid", ";");
                logger.debug(sampleid);
                Set<String> sampleIDsSET = new HashSet<>(Arrays.asList(sampleid.split(";", -1)));
                logger.debug(sampleIDsSET.toString());
                SafeSQL lvSafeSQL = new SafeSQL();

                StringBuffer sbSQL = new StringBuffer("select s_sample.s_sampleid,  displayvalue,paramlistid, paramid,  paramlistversionid,  variantid, max(dataset) dataset,  paramtype, max(replicateid) replicateid from sdidataitem, s_sample where sdidataitem.sdcid='Sample' and sdidataitem.keyid2='(null)' and sdidataitem.keyid3='(null)'  and   sdidataitem.keyid1 = s_sample.s_sampleid and s_sample.s_sampleid in (").append(lvSafeSQL.addIn(sampleIDsSET));
                sbSQL.append(")  group by paramlistid,paramlistversionid , variantid, paramtype, s_sample.s_sampleid, sdidataitem.paramid,  displayvalue");
                sampleInfoDS = getQueryProcessor().getPreparedSqlDataSet(sbSQL.toString(), lvSafeSQL.getValues());

                lvSafeSQL.reset();
            }
        }
        catch (Exception e) {
            throw new SapphireException("Error :: " + e.getMessage());
        }

        return sampleInfoDS;
    }

    private DataSet startReadFile(Attachment attachment, String sampleidcolumn) throws SapphireException {
        logger.info("Inside startReadFile method");
        DataSet resultSet = null;

        try {
            String line2 = "";
            List<String> splittedValues = null;
            List<String> splittedheaders = null;

            InputStream inputStream2 = new FileInputStream(attachment.getFilename());
            InputStreamReader inputStreamReader2 = new InputStreamReader(inputStream2);
            BufferedReader bufferedReader2 = new BufferedReader(inputStreamReader2);

            HashMap<String, String> paramMap = new HashMap<>();
            DataSet paramDisplayValueDS = new DataSet();

            paramDisplayValueDS.addColumn("s_sampleid", DataSet.STRING);
            paramDisplayValueDS.addColumn("paramid", DataSet.STRING);
            paramDisplayValueDS.addColumn("displayvalue", DataSet.STRING);

            while ((line2 = bufferedReader2.readLine()) != null) {
                if (line2.contains(sampleidcolumn)) {
                    //line2 = line2.replaceAll("Result", "Results").replaceAll("pgtaiypresent", "PGTai Y Present").replaceAll("Sample Message", "Messages").replaceAll("ParentalQC", "Parental QC").replaceAll("Number Reads Aligned", "Number Read Pairs Aligned");

                    //line2.replaceAll("","");
                    splittedheaders = Arrays.asList(line2.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1));
                    logger.info("Headers are ===> " + splittedheaders.toString());
                    continue;
                }

                splittedValues = Arrays.asList(line2.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1));
                logger.info("Values are ===> " + splittedValues.toString());
                String sampleid = splittedValues.get(splittedheaders.indexOf(sampleidcolumn));
                logger.debug(sampleid);

                for (int i = 0; i < splittedheaders.size(); i++) {
                    if (splittedheaders.get(i).equals(sampleidcolumn)) {
                        continue;
                    }

                    paramMap.put(splittedheaders.get(i), splittedValues.get(i));
                }

                logger.debug(paramMap.toString());
                for (String key : paramMap.keySet()) {
                    int rownum = paramDisplayValueDS.addRow();

                    paramDisplayValueDS.setValue(rownum, "s_sampleid", sampleid);
                    paramDisplayValueDS.setValue(rownum, "paramid", key);
                    paramDisplayValueDS.setValue(rownum, "displayvalue", paramMap.get(key));
                }
            }

            logger.info(paramDisplayValueDS.toString());
            resultSet = paramDisplayValueDS;

        }
        catch (Exception e) {
            throw new SapphireException("Error :: " + attachment.getFilename() + e.getMessage());
        }

        return resultSet;

    }

}
