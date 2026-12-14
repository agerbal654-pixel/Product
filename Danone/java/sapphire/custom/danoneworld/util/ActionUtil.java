package sapphire.custom.danoneworld.util;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.TranslationProcessor;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Set;

/**
 * Copyright (c) 2014 LABVANTAGE.  All rights reserved.
 * This software and documentation is the confidential and proprietary
 * information of LABVANTAGE. ("Confidential Information").
 * You shall not disclose such Confidential Information and shall use
 * it only in accordance with the terms of the license agreement you
 * entered into with LABVANTAGE.
 * <p>
 * If you are not authorized by LABVANTAGE to utilize this
 * software and/or documentation, you must immediately discontinue any
 * further use or viewing of this software and documentation.
 * Violators will be prosecuted to the fullest extent of the law by
 * LABVANTAGE.
 * <p>
 * Developed by LABVANTAGE.
 * 265 Davidson Avenue, Suite 220
 * Somerset, NJ, 08873
 * /**
 * Description: <Script description>
 *
 * @author amaire
 * @version 2022-03-03
 */
public class ActionUtil {

    static final String LABVANTAGE_CVS_ID = "$Revision: 1.1 $";


    public static PropertyList processActionByBatch( String actionId, String actionVersionId, DataSet ds, HashMap<String,String> columnMapping,
                                             PropertyList pl, String connectionId, int batchSize, ArrayList<String> blackList,
                                             boolean newTransaction, boolean processAsynchronous, boolean includeCopies) throws SapphireException {

        Logger.logInfo("ActionUtil-processActionByBatch", "Method processActionByBatch start.");

        final int BATCHSIZE_DEFAULT = 500;
        if(batchSize <= 0) batchSize = BATCHSIZE_DEFAULT;

        if(connectionId == null || connectionId.isEmpty()){
            throw new SapphireException(SapphireException.TYPE_VALIDATION, "Connection ID is mandatory");
        }

        TranslationProcessor tp = new TranslationProcessor( connectionId );
        ActionProcessor ap = new ActionProcessor( connectionId );

        if(actionId == null || actionId.isEmpty()){
            throw new SapphireException(SapphireException.TYPE_VALIDATION, tp.translate( "Action ID is mandatory" ));
        }
        if(actionVersionId == null || actionVersionId.isEmpty()){
            throw new SapphireException(SapphireException.TYPE_VALIDATION, tp.translate( "Action Version ID is mandatory" ));
        }

        if(ds == null || ds.getRowCount() <= 0){
            throw new SapphireException(SapphireException.TYPE_VALIDATION, tp.translate( "Data Set is mandatory" ));
        }

        if(pl == null){
            pl = new PropertyList();
        }

        int nbBlock = ds.getRowCount()/batchSize;
        int start = 0;
        int end = batchSize;

        PropertyList plReturn = new PropertyList();

        for(int i = 0; i < nbBlock ; i++){

            PropertyList plReturned = processActionByBatch(ds, pl, blackList, columnMapping, i, start, end, actionId, actionVersionId,
                    ap, newTransaction, processAsynchronous, includeCopies);

            mergePropertyList( plReturn, plReturned );

            start += batchSize;
            end += batchSize;
        }
        if(batchSize * nbBlock < ds.getRowCount()){
            start = batchSize * nbBlock;
            end = ds.getRowCount();

            PropertyList plReturned = processActionByBatch(ds, pl, blackList, columnMapping, nbBlock + 1, start, end, actionId, actionVersionId,
                    ap, newTransaction, processAsynchronous, includeCopies);

            mergePropertyList( plReturn, plReturned );

        }
        Logger.logDebug( "ActionUtil-processActionByBatch", "Full Properties returned: "+plReturn.toXMLString() );

        Logger.logInfo("ActionUtil-processActionByBatch", "Method processActionByBatch end.");
        return plReturn;
    }

    private static PropertyList processActionByBatch( DataSet ds, PropertyList pl, ArrayList<String> blackList, HashMap<String, String> columnMapping,
                                              int blockNumber, int startRow, int endRow, String actionId, String actionVersionId,
                                              ActionProcessor ap, boolean newTransaction, boolean processAsynchronous, boolean includeCopies ) throws ActionException {

        Logger.logDebug( "ActionUtil-processActionByBatch", String.format("Start Block %d, start row=%d and end row=%d", blockNumber, startRow, endRow) );

        PropertyList plReturn = new PropertyList();

        ArrayList<String> alActionProperties = new ArrayList<>();
        for(String propertyId : (Set<String>)pl.keySet()){
            Logger.logDebug( "ActionUtil-processActionByBatch", "Property:"+propertyId );
            alActionProperties.add( propertyId );
        }

        PropertyList plAction = pl.copy();
        for(int j = 0; j < ds.getColumnCount(); j++){
            String currentColumnId = ds.getColumnId( j );
            if(processColumn( currentColumnId, blackList )){
                plAction.setProperty(
                        getColumnId( columnMapping, currentColumnId ),
                        ds.getColumnValues( currentColumnId, startRow, endRow, BaseAction.DEFAULT_SEPARATOR ) );
                alActionProperties.add( getColumnId( columnMapping, currentColumnId ) );
            }else{
                Logger.logDebug( "ActionUtil-processActionByBatch", String.format( "Column '%s' ignored.", currentColumnId ) );
            }
        }
        if(includeCopies){
            plAction.setProperty( "copies", String.valueOf( endRow - startRow ) );
        }
        ap.processAction( actionId, actionVersionId, plAction, newTransaction, processAsynchronous );

        for(String propertyId : (Set<String>)plAction.keySet()){
            if(!alActionProperties.contains( propertyId )){
                plReturn.setProperty( propertyId, plAction.getProperty( propertyId, "" ) );
            }
        }

        Logger.logDebug( "ActionUtil-processActionByBatch", "Properties returned: "+plReturn.toXMLString() );
        return plReturn;
    }

    private static String getColumnId(HashMap<String,String> mapping, String columnId){

        if(columnId != null && !columnId.isEmpty() && mapping != null){
            return mapping.getOrDefault( columnId, columnId );
        }else{
            return columnId;
        }
    }

    private static boolean processColumn( String columnId, ArrayList<String> blackList ){
        if(columnId != null && !columnId.isEmpty()){
            if(blackList != null){
                return !blackList.contains( columnId );
            }else{
                return true;
            }
        }else{
            return false;
        }
    }

    private static PropertyList mergePropertyList(PropertyList pl1, PropertyList pl2){

        if(pl1 == null && pl2 != null){
            return pl2;
        }else if(pl1 != null && pl2 == null){
            return pl1;
        }else{
            for(String propertyId : (Set<String>)pl2.keySet()){
                if(pl1.getProperty( propertyId, null ) != null){
                    pl1.setProperty( propertyId, pl1.getProperty( propertyId ) + BaseAction.DEFAULT_SEPARATOR + pl2.getProperty( propertyId ) );
                }else{
                    pl1.setProperty( propertyId, pl2.getProperty( propertyId ) );
                }
            }
        }

        return pl1;
    }
}
