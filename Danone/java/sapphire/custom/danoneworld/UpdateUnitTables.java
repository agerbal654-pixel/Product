package sapphire.custom.danoneworld;

import com.labvantage.sapphire.actions.sdi.EditSDI;
import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.action.AddOrEditSDI;
import sapphire.action.AddSDI;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SafeSQL;
import sapphire.xml.PropertyList;

public class UpdateUnitTables extends BaseAction {
    public void processAction(PropertyList actionProps) throws SapphireException {
        try {
            Logger.logInfo("----- Updating Query Action Start -----");

            String unitsid = actionProps.getProperty("unitsid");
            String newUnitsid = actionProps.getProperty("newunitsid");
            String unitsDesc = actionProps.getProperty("unitsdesc");
            String newUnitsDesc = actionProps.getProperty("newunitsdesc");

            Logger.logInfo("Unit Id: " + unitsid + " changes to New Unit Id: " + newUnitsid);
            Logger.logInfo("Unit Desc: " + unitsDesc + " changes to New Unit Desc: " + newUnitsDesc);

            if ((unitsid == NULL || unitsid.isEmpty()) || (newUnitsid == NULL || newUnitsid.isEmpty())) {
                throw new SapphireException("Units Id or new Units Id is empty or null");
            }

            createUnitInTable(unitsid, newUnitsid, newUnitsDesc);
            updateUnits(unitsid, newUnitsid);

        }
        catch (SapphireException e) {
            Logger.logInfo("Unit Id or new Unit Id is empty or null");
            throw new SapphireException(e.getMessage());
        }
        catch (Exception e) {
            Logger.logInfo("Exception occurred: " + e.getMessage());
            throw new SapphireException(e.getMessage());
        }
    }

    private void createUnitInTable(String unitsid, String newUnitsid, String newUnitsDesc) throws SapphireException {
        if(unitsid.equalsIgnoreCase(newUnitsid)){
            Logger.logInfo("The new Unit Id already exists.");
        }
        else{
            Logger.logInfo("The new Unit Id does not exists.");
        }

        PropertyList prop = new PropertyList();
        prop.setProperty(AddOrEditSDI.PROPERTY_SDCID, "Units");
        prop.setProperty(AddOrEditSDI.PROPERTY_KEYID1, newUnitsid);
        prop.setProperty("unitsdesc", newUnitsDesc);
        getActionProcessor().processAction(AddOrEditSDI.ID, AddOrEditSDI.VERSIONID, prop);
    }

    private void updateUnits(String unitsid, String newUnitsid) throws SapphireException{

        if (unitsid.equalsIgnoreCase(newUnitsid)) {
            Logger.logInfo("Units Id and new Units Id are equal");
        }
        else {
            Logger.logInfo("Unit Id '" + unitsid + "' will be updated to new Unit Id '" + newUnitsid + "'");

            SafeSQL safeSql = new SafeSQL();
            String sqlParamListItem = "select pli.paramlistid, pli.paramlistversionid, \n" +
                    "pli.variantid, pli.paramid,\n" +
                    "pli.paramtype, pli.displayunits\n" +
                    "from paramlistitem pli \n" +
                    "where pli.displayunits = " + safeSql.addVar(unitsid) + " ;";
            DataSet dsParamListItem = this.getQueryProcessor().getPreparedSqlDataSet(sqlParamListItem, safeSql.getValues());
            safeSql.reset();

            String sqlParamLimits = "select plm.paramlistid, plm.paramlistversionid, \n" +
                    "plm.variantid, plm.paramid,\n" +
                    "plm.paramtype, plm.limittypeid, \n" +
                    "plm.unitsid\n" +
                    "from paramlimits plm\n" +
                    "where plm.unitsid = " + safeSql.addVar(unitsid) + " ;";
            DataSet dsParamLimits = this.getQueryProcessor().getPreparedSqlDataSet(sqlParamLimits, safeSql.getValues());
            safeSql.reset();

            String sqlSpecParamItems = "select spi.specid, spi.specversionid, \n" +
                    "spi.paramlistid, spi.paramlistversionid, \n" +
                    "spi.variantid, spi.paramid,\n" +
                    "spi.paramtype, spi.unitsid\n" +
                    "from specparamitems spi \n" +
                    "where spi.unitsid = " + safeSql.addVar(unitsid) + " ;";

            DataSet dsSpecParamItems = this.getQueryProcessor().getPreparedSqlDataSet(sqlSpecParamItems, safeSql.getValues());
            safeSql.reset();

            String sqlSpecParamLimits = "select spl.specid, spl.specversionid,\n" +
                    "spl.limittypesequence, \n" +
                    "spl.paramlistid, spl.paramlistversionid, \n" +
                    "spl.variantid, spl.paramid,\n" +
                    "spl.paramtype, spl.unitsid\n" +
                    "from specparamlimits spl \n" +
                    "where spl.unitsid = " + safeSql.addVar(unitsid) + " ;";

            DataSet dsSpecParamLimits = this.getQueryProcessor().getPreparedSqlDataSet(sqlSpecParamLimits, safeSql.getValues());
            safeSql.reset();

            String sqlUnitConversionUnitsId="select unitsid, tounits \n" +
                    "from unitconversion \n" +
                    "where unitsid = " + safeSql.addVar(unitsid) + ";";
            DataSet dsUnitConversionUnitsId = this.getQueryProcessor().getPreparedSqlDataSet(sqlUnitConversionUnitsId, safeSql.getValues());
            safeSql.reset();

            String sqlUnitConversionToUnits="select unitsid, tounits \n" +
                    "from unitconversion \n" +
                    "where tounits = " + safeSql.addVar(unitsid) + ";";
            DataSet dsUnitConversionToUnits = this.getQueryProcessor().getPreparedSqlDataSet(sqlUnitConversionToUnits, safeSql.getValues());
            safeSql.reset();

            Logger.logInfo("Before Update: \n");
            Logger.logInfo("In table paramlistitem, the following rows will be updated: \n" + dsParamListItem.toString()
                    + "\n" + "In table paramlimits, the following rows will be updated: \n " + dsParamLimits.toString()
                    + "\n" + "In table specparamlimits, the following rows will be updated: \n" + dsSpecParamItems.toString()
                    + "\n" + "In table specparamitems, the following rows will be updated: \n" + dsSpecParamLimits.toString()
                    + "\n" + "In table unitconversion for unitsid column, the following rows will be updated: \n" + dsUnitConversionUnitsId.toString()
                    + "\n" + "In table unitconversion for tounits column, the following rows will be updated: \n" + dsUnitConversionToUnits.toString());

            PropertyList prop = new PropertyList();
            if (dsParamListItem.getRowCount() > 0) {
                prop.setProperty("sdcid", "ParamList");
                prop.setProperty("keyid1", dsParamListItem.getColumnValues("paramlistid", ";"));
                prop.setProperty("keyid2", dsParamListItem.getColumnValues("paramlistversionid", ";"));
                prop.setProperty("keyid3", dsParamListItem.getColumnValues("variantid", ";"));
                prop.setProperty("paramid", dsParamListItem.getColumnValues("paramid", ";"));
                prop.setProperty("paramtype", dsParamListItem.getColumnValues("paramtype", ";"));
                prop.setProperty("linkid", "param list items");
                prop.setProperty("displayunits", newUnitsid);
                this.getActionProcessor().processAction("EditSDIDetail", "1", prop);
            }

            prop.clear();
            if (dsParamLimits.getRowCount() > 0) {
                prop.setProperty("sdcid", "ParamList");
                prop.setProperty("keyid1", dsParamLimits.getColumnValues("paramlistid", ";"));
                prop.setProperty("keyid2", dsParamLimits.getColumnValues("paramlistversionid", ";"));
                prop.setProperty("keyid3", dsParamLimits.getColumnValues("variantid", ";"));
                prop.setProperty("paramid", dsParamLimits.getColumnValues("paramid", ";"));
                prop.setProperty("paramtype", dsParamLimits.getColumnValues("paramtype", ";"));
                prop.setProperty("limittypeid", dsParamLimits.getColumnValues("limittypeid", ";"));
                prop.setProperty("linkid", "Item Limits");
                prop.setProperty("unitsid", newUnitsid);
                this.getActionProcessor().processAction("EditSDIDetail", "1", prop);
            }

            prop.clear();
            if (dsSpecParamItems.getRowCount() > 0) {
                prop.setProperty("sdcid", "SpecSDC");
                prop.setProperty("keyid1", dsSpecParamItems.getColumnValues("specid", ";"));
                prop.setProperty("keyid2", dsSpecParamItems.getColumnValues("specversionid", ";"));
                prop.setProperty("paramlistid",  dsSpecParamItems.getColumnValues("paramlistid", ";"));
                prop.setProperty("paramlistversionid", dsSpecParamItems.getColumnValues("paramlistversionid", ";"));
                prop.setProperty("variantid", dsSpecParamItems.getColumnValues("variantid", ";"));
                prop.setProperty("paramid", dsSpecParamItems.getColumnValues("paramid", ";"));
                prop.setProperty("paramtype", dsSpecParamItems.getColumnValues("paramtype", ";"));
                prop.setProperty("linkid", "Param Items");
                prop.setProperty("unitsid", newUnitsid);
                this.getActionProcessor().processAction("EditSDIDetail", "1", prop);
            }

            prop.clear();
            if (dsSpecParamLimits.getRowCount() > 0) {
                prop.setProperty("sdcid", "SpecSDC");
                prop.setProperty("keyid1", dsSpecParamLimits.getColumnValues("specid", ";"));
                prop.setProperty("keyid2", dsSpecParamLimits.getColumnValues("specversionid", ";"));
                prop.setProperty("paramlistid", dsSpecParamLimits.getColumnValues("paramlistid", ";"));
                prop.setProperty("paramlistversionid", dsSpecParamLimits.getColumnValues("paramlistversionid", ";"));
                prop.setProperty("variantid", dsSpecParamLimits.getColumnValues("variantid", ";"));
                prop.setProperty("paramid", dsSpecParamLimits.getColumnValues("paramid", ";"));
                prop.setProperty("paramtype", dsSpecParamLimits.getColumnValues("paramtype", ";"));
                prop.setProperty("limittypesequence", dsSpecParamLimits.getColumnValues("limittypesequence", ";"));
                prop.setProperty("linkid", "Param Limits");
                prop.setProperty("unitsid", newUnitsid);
                this.getActionProcessor().processAction("EditSDIDetail", "1", prop);
            }

            if(dsUnitConversionToUnits.getRowCount() > 0) {
                String stUpdateToUnitsConversionQuery = "update unitconversion \n" +
                        "set tounits='" + newUnitsid + "' \n" +
                        "where tounits = '" + unitsid + "'";

                Logger.logInfo("The Unit Conversion 'tounits' Update Query is: \n" + stUpdateToUnitsConversionQuery);
                this.getQueryProcessor().execSQL(stUpdateToUnitsConversionQuery);
                Logger.logInfo("Update/s successful for tounits");
            }

            if(dsUnitConversionUnitsId.getRowCount() > 0) {
                String stUpdateUnitIdConversionQuery = "update unitconversion \n" +
                        "set unitsid='" + newUnitsid + "' \n" +
                        "where unitsid = '" + unitsid + "'";

                Logger.logInfo("The Unit Conversion 'unitsid' Update Query is: \n" + stUpdateUnitIdConversionQuery);
                this.getQueryProcessor().execSQL(stUpdateUnitIdConversionQuery);
                Logger.logInfo("Update/s successful for unitsid");
            }

            Logger.logInfo("Update/s successful");
        }

    }

}