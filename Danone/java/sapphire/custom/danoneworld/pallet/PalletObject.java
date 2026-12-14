package sapphire.custom.danoneworld.pallet;

import java.util.ArrayList;
import java.util.HashMap;

import com.labvantage.opal.util.OpalUtil;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.action.BaseSDCRules;
import sapphire.custom.danoneworld.rules.Batch;
import sapphire.custom.danoneworld.rules.Pallet;
import sapphire.custom.danoneworld.util.StringUtil;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SafeSQL;
import sapphire.xml.PropertyList;


public class PalletObject extends CustomBaseAction {

    private DataSet palletsInfo;

    private final StringBuilder palletsId = new StringBuilder();
    private final StringBuilder palletsStatus = new StringBuilder();

    public PalletObject( ActionProcessor ap, QueryProcessor qp ) {
        super( ap, qp );
    }

    //Called from Sample.postEdit if sample is linked to a pallet
    public void manageAnalyticalstatus( String palletsId ) throws ActionException {
        Logger.logInfo( this.getClass().getSimpleName(), "Method manageAnalyticalstatus START..." );
        initPalletDataset( palletsId );

        ArrayList<DataSet> byPallet = palletsInfo.getGroupedDataSets( "u_palletid" );
        for ( DataSet currentPallet : byPallet ) {
            String palletid = currentPallet.getValue( 0, "u_palletid" );
            Logger.logInfo( "Dataset Passed to checkAWD and CheckIP method : " + currentPallet );
            if ( checkForAwaitingDecision( currentPallet ) && !currentPallet.getValue( 0, "analyticalstatus" ).equals( Pallet.CLOSED ) && !currentPallet.getValue( 0, "analyticalstatus" ).equals( Pallet.AWAITING_DECISION ) ) {
                queuePalletForEdition( palletid, Pallet.AWAITING_DECISION );
            }
            else if ( checkForInProgress( currentPallet ) ) {
                queuePalletForEdition( palletid, Pallet.IN_PROGRESS );
            }

        }

        editPallet();
    }


    //Called from Batch.postEdit. Only the Closed status can be set from Batch rule. Here is the reason why a special method is designed.
    public void checkForPalletsToClose( DataSet dsBatchPrimary, BaseSDCRules rule ) throws ActionException {

        ArrayList<String> batchesApproved = new ArrayList<String>();

        for ( int i = 0; i < dsBatchPrimary.getRowCount(); i++ ) {
            if ( dsBatchPrimary.getValue( i, "batchstatus", "" ).equals( Batch.APPROVED ) && rule.hasPrimaryValueChanged( dsBatchPrimary, i, "batchstatus" ) ) {
                batchesApproved.add( dsBatchPrimary.getValue( i, "s_batchid" ) );
            }
        }
        if ( batchesApproved.size() > 0 ) {

            triggerPalletConformityCheckForGivenBatches( batchesApproved );

            String palletToClose = getLinkedPallets( batchesApproved );

            queuePalletForEdition( palletToClose, Pallet.CLOSED );
        }

        editPallet();

    }


    private void triggerPalletConformityCheckForGivenBatches( ArrayList<String> batchesApproved ) throws ActionException {
        PropertyList pl = new PropertyList();
        pl.setProperty( "onlyupdatepalletconformity", "Y" );
        pl.setProperty( "keyid1", OpalUtil.toDelimitedString( batchesApproved, ";" ) );
        ap.processAction( "SyncBatchConformity", "1", pl );
    }

    private void queuePalletForEdition( String palletid, String palletStatus ) {

        palletsId.append( palletid ).append( ';' );
        palletsStatus.append( palletStatus ).append( ';' );

    }


    private String getLinkedPallets( ArrayList<String> batchToCheck ) {

        DataSet palletsId = qp.getSqlDataSet( concat( "select distinct u_palletid from u_pallet where batchid = '", OpalUtil.toDelimitedString( batchToCheck, "','" ), "' and analyticalstatus='I' " ) );

        return palletsId.getColumnValues( "u_palletid", ";" );
    }

    //Refactor for BAMBOO-372
    private boolean checkForAwaitingDecision( DataSet currentPallet ) {
        Logger.logDebug( this.getClass().getSimpleName(), "Method checkForAwaitingDecision START..." );
        boolean updateToAD = true;
        boolean hasRelevant = false;

        for ( int i = 0; i < currentPallet.getRowCount(); i++ ) {
            //Loggers for BAMBOO-372
            String relevant = currentPallet.getValue( i, "u_relevant", "" );
            Logger.logInfo( "PalletObject.checkForAwaitingDecision", "u_relevant = " + relevant );

            String datasetstatus = currentPallet.getValue( i, "s_datasetstatus", "" );
            Logger.logInfo( "PalletObject.checkForAwaitingDecision", "s_datasetstatus = " + datasetstatus );

            if ( relevant.equals( "Y" ) ) {
                hasRelevant = true; // At least one is relevant
                Logger.logInfo( "PalletObject.checkForAwaitingDecision", "At least one with u_relevant='Y',  hasRelevant = " + hasRelevant );
                //If at least one dataset is not Completed then return false
                if ( !datasetstatus.equals( "Completed" ) && !datasetstatus.equals( "Cancelled" ) ) {
                    updateToAD = false;
                    Logger.logInfo( "PalletObject.checkForAwaitingDecision", "At least one with u_relevant='Y' AND s_datasetstatus!='Completed' OR s_datasetstatus!='Cancelled' ,  updateToAD = " + updateToAD );
                }
            }
        }
        // If no rows with u_relevant='Y', return false
        if ( !hasRelevant ) {
            updateToAD = false;
            Logger.logInfo( "PalletObject.checkForAwaitingDecision", "No rows with u_relevant='Y',  updateToAD = " + updateToAD );
        }
        Logger.logInfo( "PalletObject.checkForAwaitingDecision", "Final result for updateToAD = " + updateToAD );
        Logger.logDebug( this.getClass().getSimpleName(), "Method checkForAwaitingDecision END..." );
        return updateToAD;
    }

    private void editPallet() throws ActionException {
        Logger.logInfo( this.getClass().getSimpleName(), "Method editPallet START..." );
        String palletsId = StringUtil.trimSemiColon( this.palletsId );
        String palletsStatus = StringUtil.trimSemiColon( this.palletsStatus );
        if ( palletsId.length() > 0 ) {
            Logger.logDebug( this.getClass().getSimpleName(), "Pallet must be edited" );
            PropertyList pl = new PropertyList();
            pl.setProperty( "sdcid", "Pallet" );
            pl.setProperty( "keyid1", palletsId );
            pl.setProperty( "analyticalstatus", palletsStatus );
            ap.processAction( "EditSDI", "1", pl );
        }
        Logger.logInfo( this.getClass().getSimpleName(), "Method editPallet END" );
    }

    //Refactor for BAMBOO-372
    public boolean checkForInProgress( DataSet currentPallet ) {
        Logger.logDebug( this.getClass().getSimpleName(), "Method checkForInProgress START..." );
        boolean updateToIP = false;
        boolean hasRelevant = false;

        String palletStatus = currentPallet.getValue( 0, "analyticalstatus", "" );
        Logger.logInfo( "PalletObject.checkForInProgress", "palletStatus = " + palletStatus );
        if ( palletStatus.equals( "I" ) ) {
            for ( int i = 0; i < currentPallet.getRowCount(); i++ ) {
                String relevant = currentPallet.getValue( i, "u_relevant", "" );
                // String samplesStatus = currentP.getColumnValues( "samplestatus", ";" );
                String samplesStatus = currentPallet.getValue( i, "samplestatus", "" );

                // Only consider rows where u_relevant='Y'
                if ( relevant.equals( "Y" ) ) {
                    hasRelevant = true;  // We have at least one relevant row
                    Logger.logInfo( "PalletObject.checkForInProgress", "At least one with u_relevant='Y',  hasRelevant = " + hasRelevant );
                    //at least one of following samplesStatuses set result to true
                    if ( samplesStatus.equals( "Received" ) || samplesStatus.equals( "InProgress" )
                            || samplesStatus.equals( "Completed" ) || samplesStatus.equals( "Closed" ) ) {
                        updateToIP = true;
                        Logger.logInfo( "PalletObject.checkForInProgress", "updateToIP = " + updateToIP );
                        break;
                    }
                }
            }

            // If no rows with u_relevant='Y', set result to false
            if ( !hasRelevant ) {
                updateToIP = false;
                Logger.logInfo( "PalletObject.checkForInProgress", "No rows with u_relevant='Y',  updateToIP = " + updateToIP );
            }
        }

        Logger.logInfo( "PalletObject.checkForInProgress", "Final result for updateToIP = " + updateToIP );
        Logger.logDebug( this.getClass().getSimpleName(), "Method checkForInProgress END..." );
        return updateToIP;
    }


    private void initPalletDataset( String palletid ) {
        Logger.logInfo( this.getClass().getSimpleName(), "Method initPalletDataset START..." );
        SafeSQL safeSQL = new SafeSQL();
        StringBuilder sbSQL = new StringBuilder();
        sbSQL.append( "SELECT sa.s_sampleid, sa.samplestatus, sa.u_palletid, pal.analyticalstatus, sdi.sdidataid, " );
        sbSQL.append( "sdi.u_relevant, sdi.s_datasetstatus  " );
        sbSQL.append( "FROM s_sample sa " );
        sbSQL.append( "JOIN u_pallet pal ON pal.u_palletid = sa.u_palletid " );
        sbSQL.append( "left join sdidata sdi on sdi.sdcid='Sample' and sdi.keyid1 = sa.s_sampleid ");//and sdi.u_relevant = 'Y' and sdi.s_datasetstatus != 'Cancelled' " );// modified for Bamboo-400
        sbSQL.append( "WHERE pal.u_palletid in (" ).append( safeSQL.addIn( palletid, BaseAction.DEFAULT_SEPARATOR ) ).append( ") " );
        //sbSQL.append( "AND sa.samplestatus != 'Cancelled' " ); // modified for Bamboo-400
        sbSQL.append( "ORDER BY u_palletid, s_sampleid " );
        palletsInfo = this.getQueryProcessor().getPreparedSqlDataSet( sbSQL.toString(), safeSQL.getValues() );
        Logger.logDebug( this.getClass().getSimpleName(), "palletsInfo :" + palletsInfo.getRowCount() );
        Logger.logDebug( this.getClass().getSimpleName(), palletsInfo );

        Logger.logInfo( this.getClass().getSimpleName(), "Method initPalletDataset END" );
    }

    @Override
    public void processAction() throws SapphireException {
    }

}
