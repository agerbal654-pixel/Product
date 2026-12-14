package com.labvantage.pso.myproject.actions;

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.util.Logger;
import sapphire.util.SafeSQL;
import sapphire.xml.PropertyList;

public class UpdatedTables extends BaseAction {
    public void processAction(PropertyList actionProps) throws SapphireException {
        Logger.logInfo("----- Updating Query Action Start -----");

        String paramid = actionProps.getProperty("paramid");
        String newParamid = actionProps.getProperty("newParamid");

        if(paramid == "" || newParamid == ""){
            Logger.logInfo("Paramid or newParamid is empty");
            return;
        }

        SafeSQL sf = new SafeSQL();
        StringBuilder stUpdateQuery = new StringBuilder();
        stUpdateQuery.append( "update paramlistitem set paramid ="+ sf.addVar(newParamid) + " where paramid = "+sf.addVar(paramid)+"; \n" );
        stUpdateQuery.append( "update paramlimits set paramid=" + sf.addVar(newParamid) + " where paramid = "+sf.addVar(paramid)+ "; \n");
        stUpdateQuery.append(" update specparamitems set paramid=" + sf.addVar(newParamid) + " where paramid = "+sf.addVar(paramid)+"; \n");
        stUpdateQuery.append( "update specparamlimits set paramid=" + sf.addVar(newParamid) + " where paramid = "+sf.addVar(paramid)+"; \n");
        stUpdateQuery.append( "update u_textspec set paramid=" + sf.addVar(newParamid) + " where paramid = "+sf.addVar(paramid)+"; \n");
        stUpdateQuery.append( "update reagenttype set targetconcentrationparamid = "+ sf.addVar(newParamid) + " where targetconcentrationparamid =" +sf.addVar(paramid)+"; \n");
        stUpdateQuery.append( "update spc_ccparamitem set paramid=" + sf.addVar(newParamid) + " where paramid = "+sf.addVar(paramid)+"; \n");
        stUpdateQuery.append( "update param set paramid=" + sf.addVar(newParamid) + " where paramid = "+sf.addVar(paramid)+"; \n");

        this.getQueryProcessor().execSQL( stUpdateQuery.toString() );


    }
}
