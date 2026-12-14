package sapphire.custom.danoneworld.datafiletemplate;

import com.labvantage.opal.util.OpalUtil;
import sapphire.SapphireException;

import sapphire.action.*;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SafeSQL;
import sapphire.util.StringUtil;
import sapphire.xml.PropertyList;

import java.util.HashMap;

public class DataFile_ELN_Worklist extends BaseAction {

    public void processAction(PropertyList props) throws SapphireException {
        Logger.logInfo(this.getClass().getSimpleName(),"ACTION DataFile_ELN_Worklist START...");
        String[] stSampleIDs = StringUtil.split(props.getProperty("s_sampleid"),BaseAction.DEFAULT_SEPARATOR);
        String sQCBatchID = props.getProperty("s_qcbatchid");
        String[] stParamIDs = StringUtil.split(props.getProperty("paramid"),BaseAction.DEFAULT_SEPARATOR);
        String[] stResults = StringUtil.split(props.getProperty("results"),BaseAction.DEFAULT_SEPARATOR);
        String[] stDataset = StringUtil.split(props.getProperty("dataset"),BaseAction.DEFAULT_SEPARATOR);
        String[] stVariantIds= StringUtil.split(props.getProperty("variantid"),BaseAction.DEFAULT_SEPARATOR);
        String[] stParamListIDs= StringUtil.split(props.getProperty("paramlistid"),BaseAction.DEFAULT_SEPARATOR);

        DataSet dsOnDataFile = new DataSet();
        dsOnDataFile.addColumn("paramlistid", DataSet.STRING);
        dsOnDataFile.addColumn("sdcid",DataSet.STRING);
        dsOnDataFile.addColumn("variantid", DataSet.STRING);
        dsOnDataFile.addColumn("dataset", DataSet.STRING);
        dsOnDataFile.addColumn("paramid", DataSet.STRING);
        dsOnDataFile.addColumn("result", DataSet.STRING);
        dsOnDataFile.addColumn("s_sampleid",DataSet.STRING);


        SafeSQL safeSQL = new SafeSQL();
        StringBuilder sbQuery= new StringBuilder();
        sbQuery.append("SELECT sdi.paramlistid, sdi.sdcid, sdi.keyid1, sdi.paramlistversionid, sdi.variantid, sdi.replicateid, CAST(sdi.dataset AS NVARCHAR) dataset, sdi.paramid, sdi.paramtype ");
        sbQuery.append("FROM sdidataitem sdi ");
        sbQuery.append("JOIN sdidata sd on sd.sdcid = sdi.sdcid AND sd.keyid1 = sdi.keyid1 AND sd.paramlistid = sdi.paramlistid ");
        sbQuery.append("AND sd.paramlistversionid = sdi.paramlistversionid AND sd.variantid = sdi.variantid ");
        sbQuery.append("AND sd.dataset = sdi.dataset ");
        sbQuery.append("WHERE sdi.sdcid = 'Sample' AND sd.s_qcbatchid = ").append(safeSQL.addVar(sQCBatchID)).append(" ");
        if(stSampleIDs.length != 0) {
            //Populate FIRST dsOnDataFile
            int iFirstRow = dsOnDataFile.addRow();
            dsOnDataFile.setValue(iFirstRow,"s_sampleid",stSampleIDs[0]);
            dsOnDataFile.setValue(iFirstRow,"paramlistid",stParamListIDs[0]);
            dsOnDataFile.setValue(iFirstRow,"paramid",stParamIDs[0]);
            dsOnDataFile.setValue(iFirstRow,"variantid",stVariantIds[0]);
            dsOnDataFile.setValue(iFirstRow,"dataset",stDataset[0]);
            dsOnDataFile.setValue(iFirstRow,"result",stResults[0]);
            dsOnDataFile.setValue(iFirstRow,"sdcid","Sample");


            //START ALL ANALYSIS
            sbQuery.append("AND ( ");
            // START FIRST ANALYSIS
            sbQuery.append("(sdi.keyid1 = ").append(safeSQL.addVar(stSampleIDs[0])).append(" ");
            sbQuery.append("AND sdi.paramid = ").append(safeSQL.addVar(stParamIDs[0])).append(" ");
            sbQuery.append("AND sdi.dataset = ").append(safeSQL.addVar(stDataset[0])).append(" ");
            sbQuery.append("AND sdi.variantid = ").append(safeSQL.addVar(stVariantIds[0])).append(" ");
            sbQuery.append("AND sdi.paramlistid = ").append(safeSQL.addVar(stParamListIDs[0])).append(" ");
            sbQuery.append(" )");
            // END FIRST ANALYSIS
            for(int k=1 ; k<stSampleIDs.length ; k++){
                // Populate Other dsOnDataFile
                int iLine = dsOnDataFile.addRow();
                dsOnDataFile.setValue(iLine,"s_sampleid",stSampleIDs[k]);
                dsOnDataFile.setValue(iLine,"paramlistid",stParamListIDs[k]);
                dsOnDataFile.setValue(iLine,"paramid",stParamIDs[k]);
                dsOnDataFile.setValue(iLine,"variantid",stVariantIds[k]);
                dsOnDataFile.setValue(iLine,"dataset",stDataset[k]);
                dsOnDataFile.setValue(iLine,"result",stResults[k]);
                dsOnDataFile.setValue(iLine,"sdcid","Sample");

                sbQuery.append("OR (sdi.keyid1 = ").append(safeSQL.addVar(stSampleIDs[k])).append(" ");
                sbQuery.append("AND sdi.paramid = ").append(safeSQL.addVar(stParamIDs[k])).append(" ");
                sbQuery.append("AND sdi.dataset = ").append(safeSQL.addVar(stDataset[k])).append(" ");
                sbQuery.append("AND sdi.variantid = ").append(safeSQL.addVar(stVariantIds[k])).append(" ");
                sbQuery.append("AND sdi.paramlistid = ").append(safeSQL.addVar(stParamListIDs[k])).append(" ");
                sbQuery.append(" )");
            }
            //END ALL ANALYSIS
            sbQuery.append(") ");

        }
        DataSet dsAllAnalysis = getQueryProcessor().getPreparedSqlDataSet(sbQuery.toString(),safeSQL.getValues());
        Logger.logDebug(this.getClass().getSimpleName(),"dsAllAnalysis :"+dsAllAnalysis.getRowCount());
        Logger.logDebug(this.getClass().getSimpleName(),dsAllAnalysis);

        Logger.logDebug(this.getClass().getSimpleName(),"dsOnDataFile :"+dsOnDataFile.getRowCount());
        Logger.logDebug(this.getClass().getSimpleName(),dsOnDataFile);

        dsOnDataFile.addColumn("paramlistversionid",DataSet.STRING);
        dsOnDataFile.addColumn("replicateid",DataSet.NUMBER);
        dsOnDataFile.addColumn("paramtype",DataSet.STRING);

        for (int i = 0; i < dsOnDataFile.getRowCount(); i++) {
            HashMap hmFilter = new HashMap();
            hmFilter.put("keyid1",dsOnDataFile.getValue(i,"s_sampleid"));
            hmFilter.put("paramid",dsOnDataFile.getValue(i,"paramid"));
            hmFilter.put("paramlistid",dsOnDataFile.getValue(i,"paramlistid"));
            hmFilter.put("variantid",dsOnDataFile.getValue(i,"variantid"));
            hmFilter.put("dataset",dsOnDataFile.getValue(i,"dataset"));

            DataSet dsAnalysisFiltered = dsAllAnalysis.getFilteredDataSet(hmFilter);
            Logger.logDebug(this.getClass().getSimpleName(),"dsAnalysisFiltered :"+dsAnalysisFiltered.getRowCount());
            Logger.logDebug(this.getClass().getSimpleName(),dsAnalysisFiltered);

            if(dsAnalysisFiltered.getRowCount()==0){
                StringBuilder sbMessage = new StringBuilder();
                sbMessage.append(getTranslationProcessor().translate("No analysis found, Sample "));
                sbMessage.append(dsOnDataFile.getValue(i,"s_sampleid"));
                sbMessage.append(getTranslationProcessor().translate(",  DataSet "));
                sbMessage.append(dsOnDataFile.getValue(i,"dataset"));
                sbMessage.append(getTranslationProcessor().translate(", Method "));
                sbMessage.append(dsOnDataFile.getValue(i,"variantid"));
                sbMessage.append(getTranslationProcessor().translate(", Analysis "));
                sbMessage.append(dsOnDataFile.getValue(i,"paramlistid"));
                sbMessage.append(getTranslationProcessor().translate(", Parameter "));
                sbMessage.append(dsOnDataFile.getValue(i,"paramid"));
                throw new SapphireException(sbMessage.toString());
            }
            else if(dsAnalysisFiltered.getRowCount()>1){
                StringBuilder sbMessage = new StringBuilder();
                sbMessage.append(getTranslationProcessor().translate("Multiple analysis found, Sample "));
                sbMessage.append(dsOnDataFile.getValue(i,"s_sampleid"));
                sbMessage.append(getTranslationProcessor().translate(",  DataSet "));
                sbMessage.append(dsOnDataFile.getValue(i,"dataset"));
                sbMessage.append(getTranslationProcessor().translate(", Method "));
                sbMessage.append(dsOnDataFile.getValue(i,"variantid"));
                sbMessage.append(getTranslationProcessor().translate(", Analysis "));
                sbMessage.append(dsOnDataFile.getValue(i,"paramlistid"));
                sbMessage.append(getTranslationProcessor().translate(", Parameter "));
                sbMessage.append(dsOnDataFile.getValue(i,"paramid"));
                throw new SapphireException(sbMessage.toString());
            }else{
                Logger.logDebug(this.getClass().getSimpleName(),"Update result and missing information");
                dsOnDataFile.setValue(i,"paramlistversionid",dsAnalysisFiltered.getValue(0,"paramlistversionid"));
                dsOnDataFile.setValue(i,"replicateid",dsAnalysisFiltered.getValue(0,"replicateid"));
                dsOnDataFile.setValue(i,"paramtype",dsAnalysisFiltered.getValue(0,"paramtype"));
            }

        }
        Logger.logDebug(this.getClass().getSimpleName(),"dsOnDataFile Updated :"+dsOnDataFile.getRowCount());
        Logger.logDebug(this.getClass().getSimpleName(),dsOnDataFile);
        if(dsOnDataFile.getRowCount()>0){
            PropertyList pl = new PropertyList();
            pl.setProperty(EnterDataItem.PROPERTY_SDCID,"Sample");
            pl.setProperty(EnterDataItem.PROPERTY_KEYID1,dsOnDataFile.getColumnValues("s_sampleid",BaseAction.DEFAULT_SEPARATOR));
            pl.setProperty(EnterDataItem.PROPERTY_PARAMLISTID,dsOnDataFile.getColumnValues("paramlistid",BaseAction.DEFAULT_SEPARATOR));
            pl.setProperty(EnterDataItem.PROPERTY_PARAMLISTVERSIONID,dsOnDataFile.getColumnValues("paramlistversionid",BaseAction.DEFAULT_SEPARATOR));
            pl.setProperty(EnterDataItem.PROPERTY_PARAMID,dsOnDataFile.getColumnValues("paramid",BaseAction.DEFAULT_SEPARATOR));
            pl.setProperty(EnterDataItem.PROPERTY_PARAMTYPE,dsOnDataFile.getColumnValues("paramtype",BaseAction.DEFAULT_SEPARATOR));
            pl.setProperty(EnterDataItem.PROPERTY_REPLICATEID,dsOnDataFile.getColumnValues("replicateid",BaseAction.DEFAULT_SEPARATOR));
            pl.setProperty(EnterDataItem.PROPERTY_VARIANTID,dsOnDataFile.getColumnValues("variantid",BaseAction.DEFAULT_SEPARATOR));
            pl.setProperty(EnterDataItem.PROPERTY_ENTEREDTEXT,dsOnDataFile.getColumnValues("result",BaseAction.DEFAULT_SEPARATOR));
            pl.setProperty(EnterDataItem.PROPERTY_DATASET,dsOnDataFile.getColumnValues("dataset",BaseAction.DEFAULT_SEPARATOR));
            pl.setProperty(EnterDataItem.PROPERTY_PROPSMATCH,BaseAction.YES);
            getActionProcessor().processAction(EnterDataItem.ID,EnterDataItem.VERSIONID,pl);

            String sSampleUnique = OpalUtil.getUniqueValues(dsOnDataFile.getColumnValues("s_sampleid",BaseAction.DEFAULT_SEPARATOR),BaseAction.DEFAULT_SEPARATOR);
            pl = new PropertyList();
            pl.setProperty(UpdateDatasetStatus.PROPERTY_SDCID,"Sample");
            pl.setProperty(UpdateDatasetStatus.PROPERTY_KEYID1,sSampleUnique);
            getActionProcessor().processAction(UpdateDatasetStatus.ID,UpdateDatasetStatus.VERSIONID,pl);

            pl = new PropertyList();
            pl.setProperty(SyncSDIDataSetStatus.PROPERTY_SDCID,"Sample");
            pl.setProperty(SyncSDIDataSetStatus.PROPERTY_KEYID1,sSampleUnique);
            getActionProcessor().processAction(SyncSDIDataSetStatus.ID,SyncSDIDataSetStatus.VERSIONID,pl);


            pl = new PropertyList();
            pl.setProperty(SyncSDIWIStatus.PROPERTY_SDCID,"Sample");
            pl.setProperty(SyncSDIWIStatus.PROPERTY_KEYID1,sSampleUnique);
            getActionProcessor().processAction(SyncSDIWIStatus.ID,SyncSDIWIStatus.VERSIONID,pl);

            pl = new PropertyList();
            pl.setProperty("qcbatchid",sQCBatchID);
            getActionProcessor().processAction("UpdateQCBatchStatus", "1", pl);

        }

        Logger.logInfo(this.getClass().getSimpleName(),"ACTION DataFile_ELN_Worklist END");
    }
}
