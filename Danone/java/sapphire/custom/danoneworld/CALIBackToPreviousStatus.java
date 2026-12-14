package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.action.BaseAction;

import sapphire.action.EditSDI;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SafeSQL;
import sapphire.xml.PropertyList;

/**
 * See FRS 151120_FDS_DANONE_UTRECHT_V12.3.docx
 * FRS_47
 */
public class CALIBackToPreviousStatus extends BaseAction {
    public void processAction(PropertyList props) throws SapphireException {
        Logger.logInfo(this.getClass().getSimpleName(),"ACTION CALIBackToPreviousStatus START...");
        String[] stSampleID=props.getProperty("sampleid").split(BaseAction.DEFAULT_SEPARATOR);
        String[] sCALIStatus=props.getProperty("u_cali_status").split(BaseAction.DEFAULT_SEPARATOR);
        DataSet dsSampleUpdate = new DataSet();
        dsSampleUpdate.addColumn("s_sampleid",DataSet.STRING);
        dsSampleUpdate.addColumn("u_cali_status",DataSet.STRING);
        for (int i = 0; i < stSampleID.length; i++) {
            SafeSQL safeSQL = new SafeSQL();
            StringBuilder sbSQL = new StringBuilder();
            sbSQL.append("SELECT u_cali_status ");
            sbSQL.append("FROM a_s_sample ");
            sbSQL.append("WHERE s_sampleid =").append(safeSQL.addVar(stSampleID[i])).append(" ");
            sbSQL.append("AND u_cali_status !=").append(safeSQL.addVar(sCALIStatus[i])).append(" ");
            sbSQL.append("ORDER BY auditsequence desc");
            DataSet dsLastStatus = this.getQueryProcessor().getPreparedSqlDataSet(sbSQL.toString(),safeSQL.getValues());
            Logger.logDebug(this.getClass().getSimpleName(),"dsLastStatus :"+dsLastStatus.getRowCount());
            Logger.logDebug(this.getClass().getSimpleName(),dsLastStatus);

            if (dsLastStatus.getRowCount()==0){
                throw new SapphireException(getTranslationProcessor().translate("No Status found for the Sample ID :")+stSampleID[i]);
            }else{
                int iRow = dsSampleUpdate.addRow();
                dsSampleUpdate.setValue(iRow,"s_sampleid", stSampleID[i]);
                dsSampleUpdate.setValue(iRow,"u_cali_status", dsLastStatus.getString(0,"u_cali_status"));
            }
        }
        Logger.logDebug(this.getClass().getSimpleName(),"dsSampleUpdate :"+dsSampleUpdate.getRowCount());
        Logger.logDebug(this.getClass().getSimpleName(),dsSampleUpdate);
        if(dsSampleUpdate.getRowCount()>0){
            PropertyList pl = new PropertyList();
            pl.setProperty(EditSDI.PROPERTY_SDCID,"Sample");
            pl.setProperty(EditSDI.PROPERTY_KEYID1,dsSampleUpdate.getColumnValues("s_sampleid", BaseAction.DEFAULT_SEPARATOR));
            pl.setProperty("u_cali_status",dsSampleUpdate.getColumnValues("u_cali_status", BaseAction.DEFAULT_SEPARATOR));
            getActionProcessor().processAction(EditSDI.ID,EditSDI.VERSIONID,pl);
        }

        Logger.logInfo(this.getClass().getSimpleName(),"ACTION CALIBackToPreviousStatus END");


    }
}
