package sapphire.custom.danoneworld;

/**
 * <p>Title: CreateNormeSpec</p>
 * <p>Description: Permet de creer une norme pour chaque parametre d'une spec.</p>
 * <p>Copyright: Copyright (c) 2010</p>
 * <p>Company: SPLIMS</p>
 * @author Laura DE ROOVER
 * @version 1.0
 */

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.AddSDI;
import sapphire.action.BaseAction;
import sapphire.action.DeleteSDI;
import sapphire.custom.danoneworld.util.ActionUtil;
import sapphire.custom.danoneworld.util.DataSetUtil;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

import java.util.HashMap;

public class CreateTextSpec extends BaseAction {

	private ActionProcessor action = null;
	private QueryProcessor query = null;

	public void processAction(PropertyList props) throws SapphireException{

		query = this.getQueryProcessor();
		action = this.getActionProcessor();

		try{

			Logger.logInfo("CreateTextSpec", "Action CreateNormeSpec Strat");

			//Recuperation des proprietes de l'action
			String specid = props.getProperty("specid");
			String specversionid = props.getProperty("specversionid");

			DataSet dsDataForDelete = new DataSet();
			DataSet dsDataForAdd = new DataSet();

			//Recherche des elements de la table TextSpec lies a cette specification
			StringBuffer sbSQL = new StringBuffer();
			sbSQL.append("SELECT u_textspecid, specid, specversionid, paramlistid, paramlistversionid, variantid, paramid, paramtype ");
			sbSQL.append("FROM u_textspec ");
			sbSQL.append("WHERE specid = '").append(specid).append("' and specversionid = '").append(specversionid).append("' ");
			DataSet dsNorme1 = query.getSqlDataSet(sbSQL.toString());
			Logger.logInfo("CreateTextSpec", "dsNorme1:");
			dsNorme1.showData();

			sbSQL = new StringBuffer();
			sbSQL.append("SELECT specid, specversionid, paramlistid, paramlistversionid, variantid, paramid, paramtype ");
			sbSQL.append("FROM specparamitems where specid = '").append(specid).append("' ");
			sbSQL.append("AND specversionid = '").append(specversionid).append("' ");
			DataSet dsParams1 = query.getSqlDataSet(sbSQL.toString());
			Logger.logInfo("CreateTextSpec", "dsParams1:");
			dsParams1.showData();

			if(dsNorme1.getRowCount() > 0){

				if(dsParams1.getRowCount() == 0){ //delete all
					dsDataForDelete.addColumnValues( "keyid1", DataSet.STRING,
							dsNorme1.getColumnValues( "u_textspecid", BaseAction.DEFAULT_SEPARATOR ),
							BaseAction.DEFAULT_SEPARATOR );
				}else{

					HashMap<String,String> hmFilter = new HashMap<>();
					dsDataForDelete.addColumn( "keyid1", DataSet.STRING );

					int nbRowsDsNorme1 = dsNorme1.getRowCount();
					for ( int i = 0; i < nbRowsDsNorme1; i++ ){
						hmFilter.clear();
						hmFilter.put( "paramlistid", dsNorme1.getString(i, "paramlistid", "") );
						hmFilter.put( "paramlistversionid", dsNorme1.getString(i, "paramlistversionid", "") );
						hmFilter.put( "variantid", dsNorme1.getString(i, "variantid", "") );
						hmFilter.put( "paramid", dsNorme1.getString(i, "paramid", "") );
						hmFilter.put( "paramtype", dsNorme1.getString(i, "paramtype", "") );
						DataSet dsFiltered = dsParams1.getFilteredDataSet( hmFilter );
						if(dsFiltered.getRowCount() == 0){
							int newRow = dsDataForDelete.addRow();
							dsDataForDelete.setValue( newRow, "keyid1", dsNorme1.getString(i, "u_textspecid", "") );
						}
					}
				}


				dsDataForDelete.showData();
				if(dsDataForDelete.getRowCount() > 0){
					PropertyList pl = new PropertyList();
					pl.setProperty( DeleteSDI.PROPERTY_SDCID, "TextSpec" );
					ActionUtil.processActionByBatch( DeleteSDI.ID, DeleteSDI.VERSIONID, dsDataForDelete, null, pl, this.getConnectionId(), -1, null, false, false, false);
				}

			}

			int nbColumnDsParams = dsParams1.getColumnCount();

			//Pour chaque parametre, recherche s'il existe un element dans la table NormeSpec
			//Si non creation de l'element
			if(dsParams1.getRowCount() > 0) {
				if(dsNorme1.getRowCount() == 0){// create all data
					for(int i = 0; i < nbColumnDsParams; i++){
						String columnId = dsParams1.getColumnId( i );
						dsDataForAdd.addColumnValues( columnId, DataSet.STRING,
								dsParams1.getColumnValues( columnId, BaseAction.DEFAULT_SEPARATOR ),
								BaseAction.DEFAULT_SEPARATOR );
					}
				}else{
					HashMap<String,String> hmFilter = new HashMap<>();
					for(int i = 0; i < nbColumnDsParams; i++){ // data set columns initiation
						String columnId = dsParams1.getColumnId( i );
						dsDataForAdd.addColumn( columnId, DataSet.STRING);
					}

					int nbRowsDsParams = dsParams1.getRowCount();
					for ( int i = 0; i < nbRowsDsParams; i++ ){
						hmFilter.clear();
						for(int j = 0; j < nbColumnDsParams; j++){ // init HashMap filter
							hmFilter.put( dsParams1.getColumnId(j), dsParams1.getValue(i, dsParams1.getColumnId(j), "") );
						}
						DataSet dsFiltered = dsNorme1.getFilteredDataSet( hmFilter );
						if(dsFiltered.getRowCount() == 0){
							int newRow = dsDataForAdd.addRow();
							for(int j = 0; j < nbColumnDsParams; j++) {
								dsDataForAdd.setValue(newRow, dsParams1.getColumnId(j), dsParams1.getValue( i, dsParams1.getColumnId(j), "" ));
							}
						}
					}
				}

				dsDataForAdd.showData();
				if(dsDataForAdd.getRowCount() > 0){
					PropertyList pl = new PropertyList();
					pl.setProperty( AddSDI.PROPERTY_SDCID, "TextSpec" );
					ActionUtil.processActionByBatch( AddSDI.ID, AddSDI.VERSIONID, dsDataForAdd, null, pl, this.getConnectionId(), -1, null, false, false, true);
				}
			}
		}
		catch(SapphireException e){
			Logger.logInfo("SapphireException "+e);
			e.getMessage();

		}
	}
}