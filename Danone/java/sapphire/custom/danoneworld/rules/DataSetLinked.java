package sapphire.custom.danoneworld.rules;

import sapphire.SapphireException;
import sapphire.action.AddSDI;
import sapphire.action.BaseAction;
import sapphire.action.BaseSDCRules;
import sapphire.action.DeleteSDI;
import sapphire.util.*;
import sapphire.xml.PropertyList;


public class DataSetLinked extends BaseSDCRules {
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

    /**
     * RULE FOR PREADD
     * Requirement : X analysis FROM for 1 analysis TO
     * @param sdidata
     * @param propertylist
     * @throws SapphireException
     */
    public void preAdd(SDIData sdidata, PropertyList propertylist)throws SapphireException {
        Logger.logInfo( this.getClass().getSimpleName(), "RULES DataSetLinked preAdd START..." );
        DataSet dsPrimary = sdidata.getDataset("primary");
        Logger.logDebug(this.getClass().getSimpleName(), "dsPrimary :"+dsPrimary.getRowCount());
        Logger.logDebug(this.getClass().getSimpleName(), dsPrimary);

        if(!dsPrimary.isValidColumn(PROPERTY_U_SDIDATAIDTO)){
            dsPrimary.addColumn(PROPERTY_U_SDIDATAIDTO, DataSet.STRING);
        }
        if (dsPrimary.getValue(0,PROPERTY_U_SDIDATAIDTO,BaseAction.NULL).equals(BaseAction.NULL)) {
            // Action AddComposite add a SDI without u_sdidataidto (mandatory on query filter)
            String sSDIDataID = getAnalyseInfo(dsPrimary);
            Logger.logDebug(this.getClass().getSimpleName(), "sSDIData :" + sSDIDataID);
            for (int i = 0; i < dsPrimary.getRowCount(); i++) {
                dsPrimary.setValue(i, PROPERTY_U_SDIDATAIDTO, sSDIDataID);
            }
            Logger.logDebug(this.getClass().getSimpleName(), "dsPrimary After :" + dsPrimary.getRowCount());
            Logger.logDebug(this.getClass().getSimpleName(), dsPrimary);
            Logger.logInfo(this.getClass().getSimpleName(), "RULES DataSetLinked preAdd END");
        }
    }

    /**
     * Return sdidataid missing during Add DataSetLinked
     * @param dsPrimary
     * @return
     */
    private String getAnalyseInfo(DataSet dsPrimary) {
        Logger.logInfo(this.getClass().getSimpleName(),"Method getAnalyseInfo START...");
        String sParamListID = dsPrimary.getValue(0,PROPERTY_U_PARAMLISTIDFROM);
        String sParamListVersionID = dsPrimary.getValue(0,PROPERTY_U_PARAMLISTVERSIONIDFROM);
        String sVariant = dsPrimary.getValue(0,PROPERTY_U_VARIANTIDFROM);
        String sDataSet = dsPrimary.getValue(0,PROPERTY_U_DATASETFROM);
        String sSample = dsPrimary.getValue(0, PROPERTY_U_KEYID1TO);

        SafeSQL safeSQL = new SafeSQL();
        StringBuilder sbSQL = new StringBuilder();
        sbSQL.append("SELECT sdidata.keyid1, sdidata.paramlistid, sdidata.paramlistversionid, sdidata.variantid, ");
        sbSQL.append("sdidata.dataset, sdidata.sdidataid ");
        sbSQL.append("FROM sdidata ");
        sbSQL.append("WHERE sdidata.keyid1 =").append(safeSQL.addVar(sSample)).append(" ");
        sbSQL.append("AND sdidata.paramlistid =").append(safeSQL.addVar(sParamListID)).append(" ");
        sbSQL.append("AND sdidata.paramlistversionid =").append(safeSQL.addVar(sParamListVersionID)).append(" ");
        sbSQL.append("AND sdidata.variantid =").append(safeSQL.addVar(sVariant)).append(" ");
        sbSQL.append("AND sdidata.dataset =").append(safeSQL.addVar(sDataSet)).append(" ");
        return getQueryProcessor().getPreparedSqlDataSet(sbSQL.toString(),safeSQL.getValues()).getValue(0,"sdidataid");

    }




}
