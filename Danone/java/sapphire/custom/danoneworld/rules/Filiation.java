package sapphire.custom.danoneworld.rules;

import sapphire.SapphireException;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseSDCRules;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SDIData;
import sapphire.xml.PropertyList;

public class Filiation extends BaseSDCRules { 
	QueryProcessor qp;
	
	public void postAdd(SDIData sdiData, PropertyList actionProps) throws SapphireException {
		Logger.logInfo("FILIATION RULES","-------------START POSTADD FILIATION--------------");
		qp = getQueryProcessor();
		
		/*DataSet dsPrimary = sdiData.getDataset("primary");
		Logger.logInfo("FILIATION RULES","---------------------dsPrimary------------------");
		dsPrimary.showData();*/
		
		//check unique value on field parentstarterid and childstarterid
		StringBuffer sbSQL= new StringBuffer("");
		sbSQL.append(" select COUNT(f1.u_filiationid) As nb_non_unique from u_filiation f1, u_filiation f2");
		sbSQL.append(" where ");
		sbSQL.append(" f1.parentstarterid is not null");
		sbSQL.append(" and f1.childstarterid is not null");
		sbSQL.append(" and f2.parentstarterid is not null ");
		sbSQL.append(" and f2.childstarterid is not null");
		sbSQL.append(" and f1.parentstarterid=f2.parentstarterid");
		sbSQL.append(" and f1.childstarterid=f2.childstarterid");
		sbSQL.append(" and f1.u_filiationid<>f2.u_filiationid");
		DataSet dsCheckUnique=qp.getSqlDataSet(sbSQL.toString());
		Logger.logInfo("FILIATION RULES","---------------------dsCheckUnique------------------");
		dsCheckUnique.showData();
		
		if(dsCheckUnique.getInt(0,"nb_non_unique",0)>0){
			throw new SapphireException("Error a duplicate Filiation exists in the database.");
		}
		
		Logger.logInfo("FILIATION RULES","-------------START POSTADD FILIATION--------------");
	}
}

	