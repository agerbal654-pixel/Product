/**
 * @description : Action to TODO
 * 
 * @author jdelage
 * @creation
 * @version
 */
package sapphire.custom.danoneworld;

import java.util.HashMap;

import com.labvantage.sapphire.actions.sdi.EditSDIDetail;

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.custom.danoneworld.util.UnitUtil;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;
import sapphire.util.StringUtil;
/**
 * @author jdelage
 *
 */
public class ConvertUnitToContainer extends BaseAction {

	public void processAction( PropertyList props ) throws SapphireException {
		Logger.logInfo( this.getClass().getSimpleName(), "Action " + this.getClass().getSimpleName() + " START..." );
		String sContainerTypeId = props.getProperty( "containertypeid" );
		String sKeyid1 = props.getProperty( "keyid1" );
		String sQuantity = props.getProperty( "quantity" );
		String sQuantityUnits = props.getProperty( "quantityunits" );
		if (props.containsKey( "quantityfull" )) {
			String[] stQuantityFull = props.getProperty( "quantityfull" ).split( ";" );
			sQuantity = "";
			sQuantityUnits = "";
			for (int i = 0; i < stQuantityFull.length; i++) {
				sQuantity = sQuantity + ";" + stQuantityFull[ i ].split( " " )[ 0 ];
				sQuantityUnits = sQuantityUnits + ";" + stQuantityFull[ i ].split( " " )[ 1 ];
			}
			sQuantity = sQuantity.substring( 1 );
			sQuantityUnits = sQuantityUnits.substring( 1 );
		}
		String[] stContainerTypeId = sContainerTypeId.split( ";" );
		String[] stKeyid1 = sKeyid1.split( ";" );
		String[] stQuantity = sQuantity.split( ";" );
		String[] stQuantityUnits = sQuantityUnits.split( ";" );
		StringBuilder sbSQL = new StringBuilder();
		sbSQL.append( "SELECT containertypeid , sizevalue, sizeunits " );
		sbSQL.append( "FROM containertype " );
		sbSQL.append( "WHERE containertypeid IN ('" ).append( sContainerTypeId.replace( ";", "','" ) ).append( "') " );
		DataSet dsContainer = this.getQueryProcessor().getSqlDataSet( sbSQL.toString() );
		Logger.logDebug( this.getClass().getSimpleName(), "dsContainer :" + dsContainer.getRowCount() );
		Logger.logDebug( this.getClass().getSimpleName(), dsContainer );
		DataSet dsProps = new DataSet();
		dsProps.addColumn( "containerid", DataSet.STRING );
		dsProps.addColumn( "sizevalue", DataSet.STRING );
		dsProps.addColumn( "sizeunits", DataSet.STRING );
		dsProps.addColumn( "newquantity", DataSet.STRING);
		dsProps.addColumn( "keyid1", DataSet.STRING );
		HashMap<String, String> hmFilter ;
		for (int i = 0; i < stKeyid1.length; i++) {
			hmFilter = new HashMap<String, String>();
			hmFilter.put( "containertypeid", stContainerTypeId[i] );
			DataSet dsContainerFilter = dsContainer.getFilteredDataSet( hmFilter );
			Logger.logDebug( this.getClass().getSimpleName(), "dsContainerFilter :"+dsContainerFilter.getRowCount() );
			Logger.logDebug( this.getClass().getSimpleName(), dsContainerFilter );
			String sContainerSize = dsContainerFilter.getValue( 0, "sizevalue", "" );
			String sContainerUnits = dsContainerFilter.getValue( 0, "sizeunits", "" );
			Logger.logDebug( this.getClass().getSimpleName(), "stQuantityUnits :"+stQuantityUnits[i] );
			Logger.logDebug( this.getClass().getSimpleName(), "sContainerUnits :"+sContainerUnits );
			Double res = UnitUtil.covertToContainersFromUnitsWithoutRound( this.getQueryProcessor(), sContainerSize, sContainerUnits, stQuantity[ i ], stQuantityUnits[ i ] ) ;
			String sValue ="";
			Logger.logDebug( this.getClass().getSimpleName(), "res :"+res );
			if ((res % 1) == 0){//to delete .0
				sValue= Integer.toString(res.intValue());
			}else{
				sValue= Double.toString(res);
			}
			
			Logger.logDebug( this.getClass().getSimpleName(), "sValue:" + sValue );
			
			int iLine = dsProps.addRow();
			dsProps.setValue( iLine, "containerid", stContainerTypeId[i] );
			dsProps.setValue( iLine, "sizevalue", sContainerSize );
			dsProps.setValue( iLine, "sizeunits", sContainerUnits );
			dsProps.setValue( iLine, "newquantity", sValue);
			dsProps.setValue( iLine, "keyid1", stKeyid1[i] );
		}
		Logger.logDebug( this.getClass().getSimpleName(), "dsProps :"+dsProps.getRowCount() );
		Logger.logDebug( this.getClass().getSimpleName(), dsProps );
		
		PropertyList pl = new PropertyList();
		pl.setProperty( EditSDIDetail.PROPERTY_SDCID, props.getProperty( "sdcid" ) );
		pl.setProperty( "workorderid", dsProps.getColumnValues( "keyid1", ";" ) );
		pl.setProperty( "propertyid", sapphire.util.StringUtil.repeat( "quantity", dsProps.getRowCount(), ";" ));
		pl.setProperty( "linkid", props.getProperty( "linkid" ) );
		pl.setProperty( "propertyvalue", dsProps.getColumnValues( "newquantity", ";" ) );
		getActionProcessor().processAction( EditSDIDetail.ID, EditSDIDetail.VERSIONID, pl );
		
		Logger.logDebug( this.getClass().getSimpleName(), "Update Unit" );
		pl = new PropertyList();
		pl.setProperty( EditSDIDetail.PROPERTY_SDCID, props.getProperty( "sdcid" ) );
		pl.setProperty( "workorderid", dsProps.getColumnValues( "keyid1", ";" ) );
		pl.setProperty( "propertyid", StringUtil.repeat( "units", dsProps.getRowCount(), ";" ));
		pl.setProperty( "linkid", props.getProperty( "linkid" ) );
		pl.setProperty( "propertyvalue", StringUtil.repeat( "(Containers)", dsProps.getRowCount(), ";" ) );
		getActionProcessor().processAction( EditSDIDetail.ID, EditSDIDetail.VERSIONID, pl );

		props.setProperty( "newvalue", dsProps.getColumnValues( "newquantity", ";" ) );
		Logger.logInfo( this.getClass().getSimpleName(), "Action " + this.getClass().getSimpleName() + " END" );
	}
}
