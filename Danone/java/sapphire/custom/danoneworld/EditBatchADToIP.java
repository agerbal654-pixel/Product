package sapphire.custom.danoneworld;

import com.labvantage.opal.util.OpalUtil;
import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.action.EditSDI;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SafeSQL;
import sapphire.util.StringUtil;
import sapphire.xml.PropertyList;

public class EditBatchADToIP extends BaseAction {
    public void processAction(PropertyList properties) throws SapphireException {
        Logger.logInfo(this.getClass().getSimpleName(),"Action EditBatchADToIP START..." );

        SafeSQL safeSQL = new SafeSQL();
        StringBuilder sbSQL = new StringBuilder();
        sbSQL.append("SELECT s_sample.s_sampleid, s_sample.batchid ");
        sbSQL.append("FROM s_sample ");
        sbSQL.append("INNER JOIN s_batch ON s_batch.s_batchid = s_sample.batchid ");
        sbSQL.append("WHERE s_sampleid IN(").append(safeSQL.addIn(properties.getProperty("keyid1", ""),BaseAction.DEFAULT_SEPARATOR)).append(") ");
        sbSQL.append("AND batchstatus = 'AD' ");
        sbSQL.append("ORDER BY batchid DESC ");
        DataSet dsBatchAD = getQueryProcessor().getPreparedSqlDataSet(sbSQL.toString(), safeSQL.getValues());
        Logger.logDebug(this.getClass().getSimpleName(),"dsBatchAD :"+dsBatchAD.getRowCount() );
        Logger.logDebug(this.getClass().getSimpleName(),dsBatchAD );
        if(dsBatchAD.getRowCount()>0){
            String sBatchIDUnique = OpalUtil.getUniqueValues(dsBatchAD.getColumnValues("batchid",BaseAction.DEFAULT_SEPARATOR),BaseAction.DEFAULT_SEPARATOR);
            String[] stBatch = sBatchIDUnique.split(BaseAction.DEFAULT_SEPARATOR);
            PropertyList pl = new PropertyList();
            pl.setProperty(EditSDI.PROPERTY_SDCID,"Batch");
            pl.setProperty(EditSDI.PROPERTY_KEYID1,sBatchIDUnique);
            pl.setProperty("batchstatus", StringUtil.repeat("IP", stBatch.length));
            getActionProcessor().processAction(EditSDI.ID,EditSDI.VERSIONID,pl);
        }
        Logger.logInfo(this.getClass().getSimpleName(),"Action EditBatchADToIP END" );
    }
}
