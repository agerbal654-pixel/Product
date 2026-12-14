package sapphire.custom.danoneworld;

import com.labvantage.sapphire.actions.storage.MoveStorageUnit;

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class EditBoxLocation2 extends BaseAction {
	
	
	@Override
	public void processAction(PropertyList properties) throws SapphireException {
				
		String sBoxid = properties.getProperty("boxid", ""); 
		String sShelf = properties.getProperty("shelfposition", ""); 
		
		
		Logger.logInfo("ZF : BOX ID " +sBoxid);
		Logger.logInfo("ZF : BOX ID " +sShelf);
		
		Logger.logInfo( this.getClass().getSimpleName(), "Method processAction START");
		boolean relocatebox  = properties.getProperty("relocatebox ") != null;
		if (relocatebox){
			Logger.logInfo("ZF : start ...");
		
			StringBuilder sbTypeQuery = new StringBuilder();
			sbTypeQuery.append("SELECT ");
			sbTypeQuery.append("	storageunitid ");
			sbTypeQuery.append("FROM ");
			sbTypeQuery.append("	storageunit ");
			sbTypeQuery.append("WHERE ");
			sbTypeQuery.append("	linkkeyid1 = '").append(sBoxid).append("'");
			DataSet ds= getQueryProcessor().getSqlDataSet(sbTypeQuery.toString());

			Logger.logInfo("ZF : Dataset" + sbTypeQuery.toString());
			
			String storageunitid = ds.getString(0, "storageunitid") ;

			PropertyList plMove = new PropertyList();
			
			plMove.setProperty(MoveStorageUnit.PROPERTY_STORAGEUNITID, storageunitid);
			plMove.setProperty(MoveStorageUnit.PROPERTY_PARENTID, sShelf);
			
			getActionProcessor().processAction(MoveStorageUnit.ID, MoveStorageUnit.VERSIONID, plMove);

		}
		Logger.logInfo( this.getClass().getSimpleName(), "Method processAction END");
	} 
}