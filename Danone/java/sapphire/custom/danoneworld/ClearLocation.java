// Package
package sapphire.custom.danoneworld;

import java.util.ArrayList;
import java.util.Arrays;
// Imports
import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

/**
 * Action to Create Samples From another Sample
 * @author Alexandre MAIRE
 * @version 2016/01/11
*/
public class ClearLocation extends BaseAction{

	public void processAction(PropertyList props) throws SapphireException{
    	Logger.logInfo(this.getClass().getSimpleName(), "Action "+this.getClass().getSimpleName()+" START...");
		// Variables
        String sKeyId1 	= (String) props.getProperty("keyid1", "");

        StringBuilder sbQuery = new StringBuilder();
		sbQuery.append("select trackitemid\n");
		sbQuery.append("from trackitem\n");
		sbQuery.append("where linksdcid = 'Sample'\n");
		sbQuery.append("and linkkeyid1 in (").append(returnClauseInWithoutOracleLimit(sKeyId1, "linkkeyid1")).append(")\n");
		DataSet dsTI = this.getQueryProcessor().getSqlDataSet(sbQuery.toString());
		Logger.logInfo(this.getClass().getSimpleName(), "dsTI.showData "+dsTI.getRowCount());
		dsTI.showData();

		//if sample selected is at Expected status, the step below is lauched but not needed. Keep to not add some test.
		if(dsTI.getRowCount() > 0){
			String sActionName = "ClearLocation";
			ActionBlock ab = new ActionBlock();
			ab.setAction(sActionName, "EditTrackItem", "1");
			ab.setActionProperty(sActionName, "trackitemid", dsTI.getColumnValues("trackitemid", ";"));
			ab.setActionProperty(sActionName, "currentstorageunitid", sapphire.action.BaseAction.NULL);
			ab.setActionProperty(sActionName, "reservelocation", "N");

			sActionName = "UnReserveTrackItem";
			ab.setAction(sActionName, "UnReserveTrackItem", "1");
			ab.setActionProperty(sActionName, "trackitemid", dsTI.getColumnValues("trackitemid", ";"));

			this.getActionProcessor().processActionBlock(ab);
		}

		Logger.logInfo(this.getClass().getSimpleName(), "Action "+this.getClass().getSimpleName()+" END...");
	}
	
	
	private StringBuilder returnClauseInWithoutOracleLimit(String sKeyId1, String sColumnField  ) {
		//Logger.logDebug( "Method returnClauseInWithoutOracleLimit Start..." );
		ArrayList<String> alValues = new ArrayList<String>( Arrays.asList( sKeyId1.split( ";" ) ) );
		
		int blockAdd = 1000;
		int max_i=0;
		int nbRow = alValues.size();
		
		StringBuilder sbQMFor1000 = new StringBuilder("");		
		for ( int line = 0; line < nbRow ; line += blockAdd ){

			max_i = line + blockAdd;
			if ( ( line + blockAdd ) > nbRow ){
				max_i = nbRow;
			}
			
			if ( sbQMFor1000.length() > 0 ) { 
				sbQMFor1000.append( "or " ).append( sColumnField ).append( " in (" );
			}
			
			StringBuilder sbQMParam = new StringBuilder("");
			for (int i = line; i < max_i; i++) {
				sbQMParam.append( "'"+alValues.get(i)+"'," );
			}

			String sQM = sbQMParam.toString();
			if (!sQM.isEmpty()) {
				sQM = sQM.substring(0 ,sbQMParam.toString().length()-1 );
			}
			sbQMFor1000.append( sQM );
			
			if ( max_i < nbRow ){
				sbQMFor1000.append( ") " );
			}
		}

		//Logger.logDebug( "Method returnClauseInWithoutOracleLimit End." );
		return sbQMFor1000;
	}
	
}