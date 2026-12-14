package com.labvantage.pso.my_project.actions;

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SafeSQL;
import sapphire.xml.PropertyList;

public class UpdatedParameterTables extends BaseAction {

    public void processAction(PropertyList actionProps) throws SapphireException {
        try {
            Logger.logInfo("----- Updating Query Action Start -----");

            String securityDepartment = actionProps.getProperty("securitydepartment");
            String paramid = actionProps.getProperty("paramid");
            String newParamid = actionProps.getProperty("newparamid");

            Logger.logInfo(paramid, newParamid);

            if ((paramid == NULL || paramid.isEmpty()) || (newParamid == NULL || newParamid.isEmpty())
                    || (securityDepartment == NULL || securityDepartment.isEmpty())) {
                throw new SapphireException("Param Id or new Param Id or security department is empty or null");
            }

            logDataThatWillBeUpdated(securityDepartment, paramid, newParamid);

            String stUpdateParamtersQuery = "update pli \n"
                    + "set pli.paramid = '" + newParamid + "' \n"
                    + "from paramlistitem pli \n"
                    + "join paramlist pl \n"
                    + "on pl.paramlistid = pli.paramlistid \n"
                    + "and pl.paramlistversionid = pli.paramlistversionid \n"
                    + "and pl.variantid = pli.variantid \n"
                    + "where  pl.securitydepartment = '" + securityDepartment + "' \n"
                    + "and pli.paramid = '" + paramid + "' ; \n"
                    + " \n"
                    + "update plm \n"
                    + "set plm.paramid = '" + newParamid + "' \n"
                    + "from paramlimits plm \n"
                    + "join paramlist pl \n"
                    + "on pl.paramlistid = plm.paramlistid \n"
                    + "and pl.paramlistversionid = plm.paramlistversionid \n"
                    + "and pl.variantid = plm.variantid \n"
                    + "where  pl.securitydepartment = '" + securityDepartment + "' \n"
                    + "and plm.paramid = '" + paramid + "' ; \n"
                    + " \n"
                    + "update spi \n"
                    + "set spi.paramid = '" + newParamid + "' \n"
                    + "from specparamitems spi \n"
                    + "join spec sp \n"
                    + "on sp.specid = spi.specid \n"
                    + "and sp.specversionid = spi.specversionid \n"
                    + "where  sp.securitydepartment = '" + securityDepartment + "' \n"
                    + "and spi.paramid = '" + paramid + "' ; \n"
                    + " \n"
                    + "update spl \n"
                    + "set spl.paramid = '" + newParamid + "' \n"
                    + "from specparamlimits spl \n"
                    + "join spec sp \n"
                    + "on sp.specid = spl.specid \n"
                    + "and sp.specversionid = spl.specversionid \n"
                    + "where  sp.securitydepartment = '" + securityDepartment + "' \n"
                    + "and spl.paramid = '" + paramid + "' ; \n"
                    + " \n"
                    + "update  u_textspec \n"
                    + "set paramid = '" + newParamid + "' \n"
                    + "where paramid = '" + paramid + "' \n"
                    + "and securitydepartment = '" + securityDepartment + "' ; \n"
                    + " \n"
                    + "update rt \n"
                    + "set targetconcentrationparamid = '" + newParamid + "' \n"
                    + "from reagenttype rt \n"
                    + "join paramlist pl on rt.paramlistid = pl.paramlistid \n"
                    + "and rt.paramlistversionid = pl.paramlistversionid \n"
                    + "and rt.variantid = pl.variantid \n"
                    + "where rt.targetconcentrationparamid = '" + paramid + "' \n"
                    + "and pl.securitydepartment = '" + securityDepartment + "' ; \n"
                    + " \n"
                    + "update  spc_ccparamitem \n"
                    + "set paramid = '" + newParamid + "' \n"
                    + "from spc_ccparamitem spc\n"
                    + "join paramlist pl ON spc.paramlistid = pl.paramlistid \n"
                    + "and spc.paramlistversionid = pl.paramlistversionid \n"
                    + "and spc.variant = pl.variantid \n"
                    + "where spc.paramid = '" + paramid + "' \n"
                    + "and pl.securitydepartment = '" + securityDepartment + "' ; \n";

            Logger.logInfo("The Update Query is: \n" + stUpdateParamtersQuery);
            this.getQueryProcessor().execSQL(stUpdateParamtersQuery.toString());
            Logger.logInfo("Update/s successful");
        } catch (SapphireException e) {
            Logger.logInfo("Param Id or new Param Id is empty or null");
            throw new SapphireException(e.getMessage());
        } catch (Exception e) {
            Logger.logInfo("Exception occurred: " + e.getMessage());
            throw new SapphireException(e.getMessage());
        }
    }

    private void logDataThatWillBeUpdated(String securityDepartment, String paramid, String newParamid) {

        SafeSQL safeSql = new SafeSQL();
        String stParamlistItem = "select pli. paramlistid, pli. paramlistversionid, \n"
                + "pli.variantid, pli.paramid, \n"
                + "pli. paramtype \n"
                + "from paramlistitem pli \n"
                + "join paramlist pl \n"
                + "on pl.paramlistid = pli.paramlistid \n"
                + "and pl.paramlistversionid = pli.paramlistversionid \n"
                + "and pl.variantid = pli.variantid \n"
                + "where  pl.securitydepartment = " + safeSql.addVar(securityDepartment) + " \n"
                + "and pli.paramid = " + safeSql.addVar(paramid) + ";";

        DataSet dsParamlistItem = this.getQueryProcessor().getPreparedSqlDataSet(stParamlistItem, safeSql.getValues());
        safeSql.reset();

        String stParamLimits = "select plm. paramlistid, plm. paramlistversionid, \n"
                + "plm.variantid, plm.paramid, \n"
                + "plm. paramtype,\n"
                + "plm.limittypeid \n"
                + "from paramlimits plm \n"
                + "join paramlist pl \n"
                + "on pl.paramlistid = plm.paramlistid \n"
                + "and pl.paramlistversionid = plm.paramlistversionid \n"
                + "and pl.variantid = plm.variantid \n"
                + "where  pl.securitydepartment = " + safeSql.addVar(securityDepartment) + " \n"
                + "and plm.paramid = " + safeSql.addVar(paramid) + ";";

        DataSet dsParamLimits = this.getQueryProcessor().getPreparedSqlDataSet(stParamLimits, safeSql.getValues());
        safeSql.reset();

        String stSpecParamItems = "select spi.specid, spi.specversionid, spi.paramlistid, \n"
                + "spi.paramlistversionid, spi.variantid, spi.paramid, spi.paramtype \n"
                + "from specparamitems spi \n"
                + "join spec sp \n"
                + "on sp.specid = spi.specid \n"
                + "and sp.specversionid = spi.specversionid \n"
                + "where  sp.securitydepartment = " + safeSql.addVar(securityDepartment) + " \n"
                + "and spi.paramid = " + safeSql.addVar(paramid) + " ;";

        DataSet dsSpecParamItems = this.getQueryProcessor().getPreparedSqlDataSet(stSpecParamItems, safeSql.getValues());
        safeSql.reset();

        String stSpecParamLimits = "select spl.specid, spl.specversionid, spl.paramlistid, \n"
                + "spl.paramlistversionid, spl.variantid, spl.paramid, spl.paramtype, \n"
                + "spl.limittypesequence \n"
                + "from specparamlimits spl \n"
                + "join spec sp \n"
                + "on sp.specid = spl.specid \n"
                + "and sp.specversionid = spl.specversionid \n"
                + "where  sp.securitydepartment = " + safeSql.addVar(securityDepartment) + " \n"
                + "and spl.paramid = " + safeSql.addVar(paramid) + " ;";

        DataSet dsSpecParamLimits = this.getQueryProcessor().getPreparedSqlDataSet(stSpecParamLimits, safeSql.getValues());
        safeSql.reset();

        String stTextSpec = "select u_textspecid \n"
                + "from u_textspec \n"
                + "where paramid = " + safeSql.addVar(paramid) + " and securitydepartment = " + safeSql.addVar(securityDepartment) + " \n"
                + ";";

        DataSet dsTextSpec = this.getQueryProcessor().getPreparedSqlDataSet(stTextSpec, safeSql.getValues());
        safeSql.reset();

        String stReagentType = "select rt.reagenttypeid, rt.reagenttypeversionid \n"
                + "from reagenttype rt \n"
                + "join paramlist pl on rt.paramlistid = pl.paramlistid \n"
                + "and rt.paramlistversionid = pl.paramlistversionid \n"
                + "and rt.variantid = pl.variantid \n"
                + "where rt.targetconcentrationparamid = " + safeSql.addVar(paramid) + " \n"
                + "and pl.securitydepartment = " + safeSql.addVar(securityDepartment) + ";";

        DataSet dsReagentType = this.getQueryProcessor().getPreparedSqlDataSet(stReagentType, safeSql.getValues());
        safeSql.reset();

        String stSpecCCParamItem = "select spc.spc_ccparamitemid, spc.spc_ccparamitemversionid \n"
                + "from spc_ccparamitem spc \n"
                + "join paramlist pl on spc.paramlistid = pl.paramlistid \n"
                + "and spc.paramlistversionid = pl.paramlistversionid \n"
                + "and spc.variantid = pl.variantid \n"
                + "where spc.paramid = " + safeSql.addVar(paramid) + " \n"
                + "and pl.securitydepartment = " + safeSql.addVar(securityDepartment) + ";";

        DataSet dsSpecCCParamItem = this.getQueryProcessor().getPreparedSqlDataSet(stSpecCCParamItem, safeSql.getValues());
        safeSql.reset();

        Logger.logInfo("Param Id '" + paramid + "' will be updated to new Param Id '" + newParamid + "'");

        Logger.logInfo("Before Update: \n");
        Logger.logInfo("The following rows will be updated in the table paramlistitem: \n" + dsParamlistItem.toString());
        Logger.logInfo("The following rows will be updated in the table paramlimits: \n" + dsParamLimits.toString());
        Logger.logInfo("The following rows will be updated in the table specparamitems: \n" + dsSpecParamItems.toString());
        Logger.logInfo("The following rows will be updated in the table specparamlimits: \n" + dsSpecParamLimits.toString());
        Logger.logInfo("The following rows will be updated in the table u_textspec: \n" + dsTextSpec.toString());
        Logger.logInfo("The following rows will be updated in the table reagenttype: \n" + dsReagentType.toString());
        Logger.logInfo("The following rows will be updated in the table spc_ccparamitem: \n" + dsSpecCCParamItem.toString());

    }
}
