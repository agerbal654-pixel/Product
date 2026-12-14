package sapphire.custom.danoneworld;

import java.util.ArrayList;
import java.util.HashMap;

import sapphire.SapphireException;
import sapphire.action.AddSDI;
import sapphire.action.BaseAction;
import sapphire.action.EditSDI;
import sapphire.util.*;
import sapphire.xml.PropertyList;

import javax.xml.crypto.Data;


/**
 * <B>Description:</B>
 * Link new Sample(s) to Composite Sample and update Remark COA and Description
 * And check analysis (and laboratory) linked to selected samples
 * <BR>SPLIMS LabVantage
 *
 * @version LinkSampleToComposit.java
 * <BR> Creation: 2011/03/24
 * <BR> Modification:
 */
public class LinkSampleToComposit extends BaseAction {

    String PROPERTY_U_SDCIDFROM = "u_sdcidfrom";
    String PROPERTY_U_KEYID1FROM = "u_keyid1from";
    String PROPERTY_U_PARAMLISTIDFROM ="u_paramlistidfrom";
    String PROPERTY_U_PARAMLISTVERSIONIDFROM = "u_paramlistversionidfrom";
    String PROPERTY_U_VARIANTIDFROM = "u_variantidfrom";
    String PROPERTY_U_DATASETFROM = "u_datasetfrom";
    String PROPERTY_U_SDIDATAIDFROM = "u_sdidataidfrom";
    String PROPERTY_U_SDCIDTO = "u_sdcidto";
    String PROPERTY_U_KEYID1TO = "u_keyid1to";
    String PROPERTY_U_PARAMLISTIDTO = "u_paramlistidto";
    String PROPERTY_U_PARAMLISTVERSIONIDTO = "u_paramlistversionidto";
    String PROPERTY_U_VARIANTIDTO = "u_variantidto";
    String PROPERTY_U_DATASETTO = "u_datasetto";
    String PROPERTY_U_SDIDATAIDTO = "u_sdidataidto";

    public void processAction(PropertyList props) throws SapphireException {

        Logger.logInfo(this.getClass().getSimpleName(), "ACTION LinkSampleToComposit START...");
        try {
            //get input parameter
            String sSamples = props.getProperty("sampleids", "");
            String sComposite = props.getProperty("compositeid", "");

            if (sSamples == null || sSamples.length() <= 0) {
                throw new SapphireException("Sample ID not found.");
            }
            if (sComposite == null || sComposite.length() <= 0) {
                throw new SapphireException("Composite ID not found.");
            }

            DataSet dsAllAnalyse = getAllInfo(sComposite, sSamples);
            checkAnalyseOnNewSample(dsAllAnalyse, sComposite, sSamples);
            addSampleToComposite(sComposite, sSamples);

            updateComposite(dsAllAnalyse, sComposite, sSamples);


        } catch (SapphireException sapph_e) {
            Logger.logError(this.getClass().getSimpleName(), (new StringBuffer("SapphireException - ").append(sapph_e.getMessage())).toString());
            throw new SapphireException((new StringBuffer("SapphireException - ").append(sapph_e.getMessage())).toString());
        } catch (Exception e) {
            Logger.logError(this.getClass().getSimpleName(), (new StringBuffer("Exception - ").append(e.getMessage())).toString());
            throw new SapphireException((new StringBuffer("Exception - ").append(e.getMessage())).toString());
        }

        Logger.logInfo(this.getClass().getSimpleName(), "ACTION LinkSampleToComposit END");
    }


    /**
     * Get info on composite and sample selected
     * @param sComposite : Composite Sample ID
     * @param sSamples : Sample ID selected
     * @return DataSet of Analysis
     * @throws SapphireException
     */
    private DataSet getAllInfo(String sComposite, String sSamples) throws SapphireException {
        Logger.logInfo(this.getClass().getSimpleName(), "ACTION Method getAllInfo START...");
        SafeSQL safeSQL = new SafeSQL();


        StringBuffer sbSQL = new StringBuffer();
        sbSQL.append("SELECT sdidata.keyid1, sdidata.paramlistid, sdidata.paramlistversionid, sdidata.variantid, ");
        sbSQL.append("CAST(sdidata.dataset AS NVARCHAR) sdataset, sdidata.u_departmentid, sdidata.sdidataid, ");
        sbSQL.append("s_sample.s_sampleid,  s_sample.u_remarks_coa, s_sample.sampledesc, 'Y' samplecomposite, ");
        sbSQL.append("(SELECT count(u_samplelinked.u_samplelinkedid) FROM u_samplelinked WHERE u_samplelinked.compositeid=s_sample.s_sampleid) nbsample ");
        sbSQL.append("FROM sdidata JOIN s_sample ON sdidata.sdcid='Sample' and s_sample.s_sampleid=sdidata.keyid1 ");
        sbSQL.append("WHERE sdidata.sdcid='Sample' ");
        sbSQL.append("AND sdidata.keyid1 IN (").append(safeSQL.addIn(sComposite, BaseAction.DEFAULT_SEPARATOR)).append(") ");
        sbSQL.append("UNION ");
        sbSQL.append("SELECT sdidata.keyid1, sdidata.paramlistid, sdidata.paramlistversionid, sdidata.variantid, ");
        sbSQL.append("CAST(sdidata.dataset AS NVARCHAR) sdataset, sdidata.u_departmentid, sdidata.sdidataid, ");
        sbSQL.append("s_sample.s_sampleid,  s_sample.u_remarks_coa, s_sample.sampledesc, 'N' samplecomposite, ");
        sbSQL.append("-1 nbsample ");
        sbSQL.append("FROM sdidata JOIN s_sample ON sdidata.sdcid='Sample' and s_sample.s_sampleid=sdidata.keyid1 ");
        sbSQL.append("WHERE sdidata.sdcid='Sample' ");
        sbSQL.append("AND sdidata.keyid1 IN (").append(safeSQL.addIn(sSamples, BaseAction.DEFAULT_SEPARATOR)).append(") ");
        DataSet dsAllInfo = this.getQueryProcessor().getPreparedSqlDataSet(sbSQL.toString(), safeSQL.getValues());
        Logger.logDebug(this.getClass().getSimpleName(), "dsAllInfo :" + dsAllInfo.getRowCount());
        Logger.logDebug(this.getClass().getSimpleName(), dsAllInfo);

        Logger.logInfo(this.getClass().getSimpleName(), "ACTION Method getAllInfo END");
        return dsAllInfo;

    }


    /**
     * Analyse must be on the same as Composite and link to the same department
     * If true, add a SDI in DataSetLinked
     * @param dsAllData : All analysis
     * @param sComposite : Sample id of Composite
     * @param sSamples : Sample id selected
     * @throws SapphireException
     */
    private void checkAnalyseOnNewSample(DataSet dsAllData, String sComposite, String sSamples) throws SapphireException {
        Logger.logInfo(this.getClass().getSimpleName(), "ACTION Method checkAnalyseOnNewSample START...");

        //check department
        for (int i = 1; i < dsAllData.getRowCount(); i++) {
            if (!dsAllData.getValue(0, "u_departmentid", "").equals(dsAllData.getValue(i, "u_departmentid", ""))) {
                throw new SapphireException("Selected samples are not planned to be performed in the same laboratory.");
            }
        }

        HashMap<String, String> hmFilter = new HashMap<String, String>();
        hmFilter.put("s_sampleid", sComposite);
        DataSet dsComposite = dsAllData.getFilteredDataSet(hmFilter);
        dsComposite.sort("paramlistid,paramlistversionid,variantid,sdataset");
        Logger.logDebug(this.getClass().getSimpleName(),"dsComposite :"+dsComposite.getRowCount() );
        Logger.logDebug(this.getClass().getSimpleName(),dsComposite );
        ArrayList alAnalysisOnComposite = dsComposite.getGroupedDataSets("paramlistid,paramlistversionid,variantid,sdataset");

        //check	analyse on all seledted sample
        String[] sSampleTab = StringUtil.split(sSamples, BaseAction.DEFAULT_SEPARATOR);
        DataSet dsNewDataSetLinked = new DataSet();
        dsNewDataSetLinked.addColumn(PROPERTY_U_PARAMLISTIDTO, DataSet.STRING);
        dsNewDataSetLinked.addColumn(PROPERTY_U_PARAMLISTIDFROM, DataSet.STRING);
        dsNewDataSetLinked.addColumn(PROPERTY_U_PARAMLISTVERSIONIDTO, DataSet.STRING);
        dsNewDataSetLinked.addColumn(PROPERTY_U_PARAMLISTVERSIONIDFROM, DataSet.STRING);
        dsNewDataSetLinked.addColumn(PROPERTY_U_VARIANTIDTO, DataSet.STRING);
        dsNewDataSetLinked.addColumn(PROPERTY_U_VARIANTIDFROM, DataSet.STRING);
        dsNewDataSetLinked.addColumn(PROPERTY_U_KEYID1TO, DataSet.STRING);
        dsNewDataSetLinked.addColumn(PROPERTY_U_KEYID1FROM, DataSet.STRING);
        dsNewDataSetLinked.addColumn(PROPERTY_U_DATASETTO, DataSet.STRING);
        dsNewDataSetLinked.addColumn(PROPERTY_U_DATASETFROM, DataSet.STRING);
        dsNewDataSetLinked.addColumn(PROPERTY_U_SDIDATAIDFROM, DataSet.STRING);
        dsNewDataSetLinked.addColumn(PROPERTY_U_SDIDATAIDTO,DataSet.STRING);
        for (int i = 0; i < alAnalysisOnComposite.size(); i++) {
            DataSet dsOneAnalyseCompo = (DataSet) alAnalysisOnComposite.get(i);
            Logger.logDebug(this.getClass().getSimpleName(),"dsOneAnalyseCompo :"+dsOneAnalyseCompo.getRowCount() );
            Logger.logDebug(this.getClass().getSimpleName(),dsOneAnalyseCompo );

            for (int j = 0; j < sSampleTab.length; j++) {
                hmFilter = new HashMap<String, String>();
                hmFilter.put("s_sampleid", sSampleTab[j]);
                hmFilter.put("paramlistid", dsOneAnalyseCompo.getValue(0, "paramlistid", ""));
                hmFilter.put("paramlistversionid", dsOneAnalyseCompo.getValue(0, "paramlistversionid", ""));
                hmFilter.put("variantid", dsOneAnalyseCompo.getValue(0, "variantid", ""));
                hmFilter.put("sdataset", dsOneAnalyseCompo.getValue(0, "sdataset", ""));
                DataSet dsNewSample = dsAllData.getFilteredDataSet(hmFilter);
                Logger.logDebug(this.getClass().getSimpleName(),"dsNewSample :"+dsNewSample.getRowCount() );
                Logger.logDebug(this.getClass().getSimpleName(),dsNewSample );
                if (!(dsNewSample.getRowCount() > 0)) {
                    throw new SapphireException("Selected samples have not the same analyses than the composite sample.");
                }else{
                    Logger.logDebug(this.getClass().getSimpleName(),"New Line on DataSet" );
                    int iLine = dsNewDataSetLinked.addRow();
                    dsNewDataSetLinked.setValue(iLine,PROPERTY_U_KEYID1FROM, sSampleTab[j]);
                    dsNewDataSetLinked.setValue(iLine,PROPERTY_U_KEYID1TO, sComposite);
                    dsNewDataSetLinked.setValue(iLine,PROPERTY_U_PARAMLISTIDFROM, dsOneAnalyseCompo.getValue(0, "paramlistid"));
                    dsNewDataSetLinked.setValue(iLine,PROPERTY_U_PARAMLISTIDTO, dsOneAnalyseCompo.getValue(0, "paramlistid"));
                    dsNewDataSetLinked.setValue(iLine,PROPERTY_U_PARAMLISTVERSIONIDFROM, dsOneAnalyseCompo.getValue(0, "paramlistversionid") );
                    dsNewDataSetLinked.setValue(iLine,PROPERTY_U_PARAMLISTVERSIONIDTO, dsOneAnalyseCompo.getValue(0, "paramlistversionid") );
                    dsNewDataSetLinked.setValue(iLine,PROPERTY_U_VARIANTIDFROM, dsOneAnalyseCompo.getValue(0, "variantid") );
                    dsNewDataSetLinked.setValue(iLine,PROPERTY_U_VARIANTIDTO, dsOneAnalyseCompo.getValue(0, "variantid") );
                    dsNewDataSetLinked.setValue(iLine,PROPERTY_U_DATASETFROM, dsOneAnalyseCompo.getValue(0, "sdataset") );
                    dsNewDataSetLinked.setValue(iLine,PROPERTY_U_DATASETTO, dsOneAnalyseCompo.getValue(0, "sdataset") );
                    dsNewDataSetLinked.setValue(iLine,PROPERTY_U_SDIDATAIDFROM,dsNewSample.getValue(0, "sdidataid"));
                    dsNewDataSetLinked.setValue(iLine,PROPERTY_U_SDIDATAIDTO,dsOneAnalyseCompo.getValue(0, "sdidataid"));
                    Logger.logDebug(this.getClass().getSimpleName(),"Current dsNewDataSetLinked" );
                    Logger.logDebug(this.getClass().getSimpleName(),dsNewDataSetLinked );
                }
            }

        }
        Logger.logDebug(this.getClass().getSimpleName(),"dsNewDataSetLinked :"+dsNewDataSetLinked.getRowCount() );
        Logger.logDebug(this.getClass().getSimpleName(),dsNewDataSetLinked );
        if(dsNewDataSetLinked.getRowCount()>0) {
            Logger.logDebug(this.getClass().getSimpleName(),"Create New DataSetLinked" );
            PropertyList pl = new PropertyList();
            pl = new PropertyList();
            pl.setProperty(AddSDI.PROPERTY_SDCID, "DataSetLinked");
            pl.setProperty(PROPERTY_U_SDCIDFROM, StringUtil.repeat("Sample", dsNewDataSetLinked.getRowCount(), BaseAction.DEFAULT_SEPARATOR));
            pl.setProperty(PROPERTY_U_KEYID1FROM, dsNewDataSetLinked.getColumnValues(PROPERTY_U_KEYID1FROM, BaseAction.DEFAULT_SEPARATOR));
            pl.setProperty(PROPERTY_U_PARAMLISTIDFROM, dsNewDataSetLinked.getColumnValues(PROPERTY_U_PARAMLISTIDFROM, BaseAction.DEFAULT_SEPARATOR));
            pl.setProperty(PROPERTY_U_PARAMLISTVERSIONIDFROM, dsNewDataSetLinked.getColumnValues(PROPERTY_U_PARAMLISTVERSIONIDFROM, BaseAction.DEFAULT_SEPARATOR));
            pl.setProperty(PROPERTY_U_VARIANTIDFROM, dsNewDataSetLinked.getColumnValues(PROPERTY_U_VARIANTIDFROM, BaseAction.DEFAULT_SEPARATOR));
            pl.setProperty(PROPERTY_U_DATASETFROM, dsNewDataSetLinked.getColumnValues(PROPERTY_U_DATASETFROM, BaseAction.DEFAULT_SEPARATOR));
            pl.setProperty(PROPERTY_U_SDIDATAIDFROM, dsNewDataSetLinked.getColumnValues(PROPERTY_U_SDIDATAIDFROM, BaseAction.DEFAULT_SEPARATOR));
            pl.setProperty(PROPERTY_U_SDCIDTO, StringUtil.repeat("Sample", dsNewDataSetLinked.getRowCount(), BaseAction.DEFAULT_SEPARATOR));
            pl.setProperty(PROPERTY_U_KEYID1TO, dsNewDataSetLinked.getColumnValues(PROPERTY_U_KEYID1TO, BaseAction.DEFAULT_SEPARATOR));
            pl.setProperty(PROPERTY_U_PARAMLISTIDTO, dsNewDataSetLinked.getColumnValues(PROPERTY_U_PARAMLISTIDTO, BaseAction.DEFAULT_SEPARATOR));
            pl.setProperty(PROPERTY_U_PARAMLISTVERSIONIDTO, dsNewDataSetLinked.getColumnValues(PROPERTY_U_PARAMLISTVERSIONIDTO, BaseAction.DEFAULT_SEPARATOR));
            pl.setProperty(PROPERTY_U_VARIANTIDTO, dsNewDataSetLinked.getColumnValues(PROPERTY_U_VARIANTIDTO, BaseAction.DEFAULT_SEPARATOR));
            pl.setProperty(PROPERTY_U_DATASETTO, dsNewDataSetLinked.getColumnValues(PROPERTY_U_DATASETTO, BaseAction.DEFAULT_SEPARATOR));
            pl.setProperty(PROPERTY_U_SDIDATAIDTO, dsNewDataSetLinked.getColumnValues(PROPERTY_U_SDIDATAIDTO, BaseAction.DEFAULT_SEPARATOR));
            pl.setProperty(AddSDI.PROPERTY_KEYID1, StringUtil.repeat(BaseAction.NULL, dsNewDataSetLinked.getRowCount(), BaseAction.DEFAULT_SEPARATOR));
            pl.setProperty(AddSDI.PROPERTY_OVERRIDEAUTOKEY, BaseAction.NO);
            pl.setProperty(AddSDI.PROPERTY_COPIES, Integer.toString(dsNewDataSetLinked.getRowCount()));
            getActionProcessor().processAction(AddSDI.ID, AddSDI.VERSIONID, pl);
        }
        Logger.logInfo(this.getClass().getSimpleName(), "ACTION Method checkAnalyseOnNewSample END");

    }


    /**
     * ADD SAMPLE TO COMPOSITE
     *
     * @param sSamples : Sample Id Selected
     * @param sComposite : Composite Sample Id
     * @throws SapphireException
     */
    private void addSampleToComposite(String sComposite, String sSamples) throws SapphireException {
        Logger.logInfo(this.getClass().getSimpleName(), "ACTION Method addSampleToComposite START...");
        String[] sSampleTab = StringUtil.split(sSamples, BaseAction.DEFAULT_SEPARATOR);
        PropertyList pl = new PropertyList();
        pl.setProperty(AddSDI.PROPERTY_SDCID, "SampleLinked");
        pl.setProperty("sampleid", sSamples);
        pl.setProperty("compositeid", StringUtil.repeat(sComposite, sSampleTab.length, BaseAction.DEFAULT_SEPARATOR));
        pl.setProperty(AddSDI.PROPERTY_KEYID1, StringUtil.repeat(BaseAction.NULL, sSampleTab.length, BaseAction.DEFAULT_SEPARATOR));
        pl.setProperty(AddSDI.PROPERTY_OVERRIDEAUTOKEY, BaseAction.NO);
        pl.setProperty(AddSDI.PROPERTY_COPIES, Integer.toString(sSampleTab.length));
        getActionProcessor().processAction(AddSDI.ID, AddSDI.VERSIONID, pl);
        Logger.logInfo(this.getClass().getSimpleName(), "ACTION Method addSampleToComposite END");
    }


    /**
     * Update notes and Desc on composite
     * @param dsAllAnalyse : DataSet of Analysis (Composite and Sample selected)
     * @param sComposite : Composite Sample ID
     * @param sSamples : Sample ID selected
     * @throws SapphireException
     */
    private void updateComposite(DataSet dsAllAnalyse, String sComposite, String sSamples) throws SapphireException {
        Logger.logInfo(this.getClass().getSimpleName(), "ACTION Method updateComposite START...");

        HashMap<String, String> hmFilter = new HashMap<String, String>();
        hmFilter.put("s_sampleid", sComposite);
        DataSet dsComposite = dsAllAnalyse.getFilteredDataSet(hmFilter);

        String[] sSampleTab = StringUtil.split(sSamples, ";");
        int iNbNewSample = sSampleTab.length;

        //description
        StringBuffer sbDesc = new StringBuffer();
        sbDesc.append("Composite for ").append(dsComposite.getValue(0, "u_departmentid", "")).append(" (").append((dsComposite.getInt(0, "nbsample", 0) + iNbNewSample)).append(" samples)");


        //notes
        //the concatenation of the notes from all selected samples.
        //Sample Sample ID: note of the selected sample
        StringBuffer sbNotes = new StringBuffer(dsComposite.getValue(0, "u_remarks_coa", ""));
        if (!(sbNotes.toString().length() > 2000)) {
            for (int i = 0; i < sSampleTab.length; i++) {
                hmFilter = new HashMap<String, String>();
                hmFilter.put("s_sampleid", sSampleTab[i]);
                DataSet dsSample = dsAllAnalyse.getFilteredDataSet(hmFilter);
                if (dsSample.getRowCount() > 0) {
                    sbNotes.append("\n");
                    sbNotes.append("Sample ").append(dsSample.getValue(0, "s_sampleid", ""));
                    if (!dsSample.getValue(0, "u_remarks_coa", "").equals("")) {
                        sbNotes.append(": ").append(dsSample.getValue(0, "u_remarks_coa", ""));
                    }
                }
            }
        }


        //Creation Composite
        PropertyList pl = new PropertyList();
        pl.setProperty(EditSDI.PROPERTY_SDCID, "Sample");
        pl.setProperty(EditSDI.PROPERTY_KEYID1, sComposite);
        pl.setProperty("sampledesc", sbDesc.toString());
        if (sbNotes.toString().length() > 2000) {
            pl.setProperty("u_remarks_coa", sbNotes.toString().substring(0, 2000));
        } else {
            pl.setProperty("u_remarks_coa", sbNotes.toString());
        }

        Logger.logInfo(this.getClass().getSimpleName(), "ACTION Method updateComposite END");
    }

}
