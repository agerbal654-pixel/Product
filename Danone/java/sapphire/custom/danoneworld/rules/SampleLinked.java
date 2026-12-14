package sapphire.custom.danoneworld.rules;

import sapphire.SapphireException;
import sapphire.action.AddSDI;
import sapphire.action.BaseAction;
import sapphire.action.BaseSDCRules;
import sapphire.action.DeleteSDI;
import sapphire.util.*;
import sapphire.xml.PropertyList;


public class SampleLinked extends BaseSDCRules {


    public void preDelete(String rsetid, PropertyList actionProps)throws SapphireException {
        Logger.logInfo( this.getClass().getSimpleName(), "RULES SampleLinked preDelete START..." );
        DataSet dsDataSetLinked= getDataSetLinked(actionProps.getProperty("keyid1"));
        if (dsDataSetLinked.getRowCount()>0) {
            //Prerequirement dsAnalyseInfoCompo have same lenght
            PropertyList pl = new PropertyList();
            pl.setProperty(DeleteSDI.PROPERTY_SDCID, "DataSetLinked");
            pl.setProperty(DeleteSDI.PROPERTY_KEYID1, dsDataSetLinked.getColumnValues("u_datasetlinkedid", BaseAction.DEFAULT_SEPARATOR));
            getActionProcessor().processAction(DeleteSDI.ID, DeleteSDI.VERSIONID, pl);
        }

        Logger.logInfo( this.getClass().getSimpleName(), "RULES SampleLinked preDelete END" );

    }

    private DataSet getDataSetLinked(String sSampleLinkedID) {
        Logger.logInfo( this.getClass().getSimpleName(), "Method getDataSetLinked START..." );
        SafeSQL safeSQL = new SafeSQL();
        StringBuilder sbSQL = new StringBuilder();
        sbSQL.append("SELECT u_datasetlinked.u_datasetlinkedid, u_samplelinked.u_samplelinkedid ");
        sbSQL.append("FROM u_samplelinked ");
        sbSQL.append("INNER JOIN u_datasetlinked ON u_datasetlinked.u_keyid1from = u_samplelinked.sampleid AND u_datasetlinked.u_keyid1to= u_samplelinked.compositeid ");
        sbSQL.append("AND u_datasetlinked.u_sdcidfrom ='Sample' AND u_datasetlinked.u_sdcidto ='Sample' ");
        sbSQL.append("WHERE u_samplelinked.u_samplelinkedid IN (").append(safeSQL.addIn(sSampleLinkedID,BaseAction.DEFAULT_SEPARATOR)).append(") ");
        DataSet dsDataSetLinked = getQueryProcessor().getPreparedSqlDataSet(sbSQL.toString(),safeSQL.getValues());
        Logger.logDebug(this.getClass().getSimpleName(), "dsDataSetLinked:"+dsDataSetLinked.getRowCount());
        Logger.logDebug(this.getClass().getSimpleName(), dsDataSetLinked);
        Logger.logInfo( this.getClass().getSimpleName(), "Method getDataSetLinked END" );
        return dsDataSetLinked;
    }


}
