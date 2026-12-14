package sapphire.custom.danoneworld.rules;

import java.util.HashMap;

import sapphire.SapphireException;

import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseSDCRules;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SDIData;
import sapphire.xml.PropertyList;

public class IntIn extends BaseSDCRules{

	ActionProcessor ap;
	QueryProcessor qp;

	public void preAdd(SDIData sdidata, PropertyList propertylist) throws SapphireException{

		Logger.logInfo("BUSINESSRULE", "IntIn preAdd Strat...");

		DataSet dsPrimary = sdidata.getDataset("primary");

		for(int i=0;i<dsPrimary.getRowCount();i++){
			if( dsPrimary.getString(i, "type", "").equals("R") 
					&& ( dsPrimary.getString(i, "eventtype", "").equals("01") || dsPrimary.getString(i, "eventtype", "").equals("02") ) )
				dsPrimary.setString(i, "stage", "Open");
		}

		Logger.logInfo("BUSINESSRULE", "IntIn preAdd End.");

	}

	public void preEdit(SDIData sdidata, PropertyList propertylist) throws SapphireException{

		Logger.logInfo("BUSINESSRULE", "IntIn preEdit Strat...");

		qp = this.getQueryProcessor();
		
		DataSet dsPrimary = sdidata.getDataset("primary");

		if( Logger.isDebugEnabled() ){
			Logger.logInfo("BUSINESSRULE", "dsPrimary");
			dsPrimary.showData();
		}
			
		if( !dsPrimary.isValidColumn("eventtype") )
			return;

		//Get IntIt information
		StringBuffer sbSQL = new StringBuffer();
		sbSQL.append("SELECT u_intinid AS u_intinid, type AS type, eventtype AS eventtype, stage AS stage ");
		sbSQL.append("FROM u_intin ");
		sbSQL.append("WHERE u_intinid in ('").append(dsPrimary.getColumnValues("u_intinid", "','")).append("') ");
		DataSet dsIntItInfo = qp.getSqlDataSet(sbSQL.toString());

		HashMap<String, String>  hmFilter = new HashMap<String, String>();
		hmFilter.put("type", "R");
		DataSet dsIntItReception = dsIntItInfo.getFilteredDataSet(hmFilter);
		
		if( dsIntItReception.getRowCount() == 0 )
			return;
		
		if( !dsPrimary.isValidColumn("stage") ){

			Logger.logInfo("BUSINESSRULE", "Update all columns");
			
			for(int i=0;i<dsPrimary.getRowCount(); i++){
				
				//Update all Stage Column values
				hmFilter.clear();
				hmFilter.put("u_intinid", dsPrimary.getString(i, "u_intinid", ""));
				DataSet dsIntItId = dsIntItInfo.getFilteredDataSet(hmFilter);
				if( dsIntItId.getString(0, "type", "").equals("R") )
					if( dsPrimary.getString(i, "eventtype", "").equals("01") || dsPrimary.getString(i, "eventtype", "").equals("02") )
						dsPrimary.setString(i, "stage", dsIntItId.getString(0, "stage", "Open"));
					else
						dsPrimary.setString(i, "stage", dsIntItId.getString(0, "stage", ""));
			}

		}
		else{

			Logger.logInfo("BUSINESSRULE", "Update R columns ");
			
			for(int i=0;i<dsPrimary.getRowCount(); i++){				
				hmFilter.clear();
				hmFilter.put("u_intinid", dsPrimary.getString(i, "u_intinid", ""));

				DataSet dsIntItId = dsIntItInfo.getFilteredDataSet(hmFilter);

				if( dsIntItId.getString(0, "type", "").equals("R") )
					if( dsPrimary.getString(i, "eventtype", "").equals("01") || dsPrimary.getString(i, "eventtype", "").equals("02") )
						dsPrimary.setString(i, "stage", dsIntItId.getString(0, "stage", "Open"));
					else
						dsPrimary.setString(i, "stage", "");
			}

		}
		
		if( Logger.isDebugEnabled() ){
			Logger.logInfo("BUSINESSRULE", "dsPrimary");
			dsPrimary.showData();
		}
			
		Logger.logInfo("BUSINESSRULE", "IntIn preEdit End.");

	}

}