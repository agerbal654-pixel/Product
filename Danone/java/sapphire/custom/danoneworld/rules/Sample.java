package sapphire.custom.danoneworld.rules;

import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.TimeZone;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.accessor.SequenceProcessor;
import sapphire.action.*;
import sapphire.custom.danoneworld.SyncWOStatus;
import sapphire.custom.danoneworld.pallet.PalletObject;
import sapphire.custom.danoneworld.util.ActionUtil;
import sapphire.custom.danoneworld.util.CustomLogUtil;
import sapphire.custom.danoneworld.util.DanoneUtil;
import sapphire.custom.danoneworld.util.StringUtil;
import sapphire.util.*;
import sapphire.xml.PropertyList;

import com.labvantage.opal.util.OpalUtil;

import javax.xml.crypto.Data;

public class Sample extends BaseSDCRules {

    private ActionProcessor ap;
    private final String sInSpecCondition = "Pass";
    private final String sToleranceCondition = "Tolerance";
    PropertyList pl;

    @Override
    public boolean requiresBeforeEditImage() {
        return true;
    }

    public void postAddKey( DataSet dsPrimary, PropertyList actionProps ) {
        info( "Business Rule postAddKey on Sample start..." );


        ap = getActionProcessor();

        Logger.logDebug( "primary dataset inputting rule : ".concat( dsPrimary.toString() ) );

        // Update sample status to initial if is empty

        // ********** KEY GENERATION
        String sUserTz = connectionInfo.getTimeZone();
        TimeZone tz = TimeZone.getDefault();
        if ( sUserTz != null ) {
            TimeZone.getTimeZone( sUserTz );
        }
        Date now = new Date();
        DateFormat df = new SimpleDateFormat( "yyMMdd" );
        df.setTimeZone( tz );
        String currentTime = df.format( now );
        SequenceProcessor sp = this.getSequenceProcessor();
        // ********** KEY GENERATION

        for ( int i = 0; i < dsPrimary.getRowCount(); i++ ) {

            if ( !dsPrimary.getValue( i, "templateflag", "" ).equals( "Y" )
                    && !dsPrimary.getValue( i, "createtool", "" ).equalsIgnoreCase( "DataMigration" ) ) {

                // key generation rule : S-yymmdd-00000
                StringBuilder sNewKeyid1 = new StringBuilder( 20 ).append( "S-" );
                int numSeq = 1;
                sNewKeyid1.append( currentTime ).append( "-" );
                numSeq = sp.getSequence( "sample", new StringBuilder( currentTime ).append( "-" ).toString(), 1, 1 );

                DecimalFormat df2 = new DecimalFormat( "000000000" );
                sNewKeyid1.append( df2.format( numSeq ) );

                String sOldKeyid1 = dsPrimary.getString( i, "s_sampleid", "" );
                dsPrimary.setString( i, "s_sampleid", sNewKeyid1.toString() );
                logger.info( "Old KeyId1", sOldKeyid1 );
                logger.info( "New KeyId1", sNewKeyid1.toString() );
            }
        }
        info( "Business Rule postAddKey on Sample end..." );
    }
    // PRE ADD BUSINESS RULE
    // Update sample security department

    @Override
    public void preAdd( SDIData sdidata, PropertyList propertylist ) throws SapphireException {

        info( "Business Rule preAdd on Sample start..." );

        ap = getActionProcessor();

        DataSet dsPrimary = sdidata.getDataset( "primary" );
        Logger.logDebug( "primary dataset inputting rule : ".concat( dsPrimary.toString() ) );

        DataSet dsPrimaryDataItem = sdidata.getDataset( "dataitem" );
        if ( dsPrimaryDataItem != null && dsPrimaryDataItem.getRowCount() > 0 ) {
            Logger.logDebug( "primary DataItem inputting rule : ".concat( dsPrimaryDataItem.toString() ) );
            String sTemplateid = propertylist.getProperty( "templateid", "" );
            info( "Template Sample: " + sTemplateid );

            if ( !"".equals( sTemplateid ) || !" ".equals( sTemplateid ) ) {
                dsPrimaryDataItem.setString( -1, "releasedflag", "N" );
            }
        }

        // Update sample status to initial if is empty

        for ( int i = 0; i < dsPrimary.getRowCount(); i++ ) {

            String sampleStatus = dsPrimary.getString( i, "samplestatus", "" );
            if ( sampleStatus.equals( "" ) ) {
                dsPrimary.setString( i, "samplestatus", "Initial" );
                dsPrimary.setDate( i, "u_initial_date", "N" );
                if ( !connectionInfo.getSysuserId().equalsIgnoreCase( "(System)" ) ) {
                    dsPrimary.setString( i, "u_initial_by", connectionInfo.getSysuserId() );
                }
            }
            if ( sampleStatus.equals( "Initial" ) ) {
                dsPrimary.setDate( i, "u_initial_date", "N" );
                if ( !connectionInfo.getSysuserId().equalsIgnoreCase( "(System)" ) ) {
                    dsPrimary.setString( i, "u_initial_by", connectionInfo.getSysuserId() );
                }
            }
        }

        for ( int i = 0; i < dsPrimary.getRowCount(); i++ ) {// ////////////////////// A OPTIMISER
            // ////////////////////////////

            String Eventid = dsPrimary.getString( i, "u_eventid", "" );

            if ( !Eventid.equals( "" ) && dsPrimary.getValue( i, "samplepointid", "" ).length() == 0 ) {

                // Get Events Info
                DataSet dsEventInfo =
                        this.getQueryProcessor().getSqlDataSet( new StringBuilder( "SELECT samplepointid, securitydepartment " ).append( "FROM u_event " ).append( "WHERE u_eventid = '" ).append(
                                Eventid ).append( "' " ).toString() );
                info( "dsEventsInfo" );
                dsEventInfo.showData();

                // Update security department with event's one
                // Update samplepointid with event's one
                String Samplepoint = dsEventInfo.getString( 0, "samplepointid", "" );
                String Organization = dsEventInfo.getString( 0, "securitydepartment", "" );

                dsPrimary.setString( i, "samplepointid", Samplepoint );
                dsPrimary.setString( i, "securitydepartment", Organization );

            }
        }

        // Get Requests Info
        DataSet dsRequestInfo =
                this.getQueryProcessor().getSqlDataSet( new StringBuilder( "SELECT s_requestid AS requestid, securitydepartment AS securitydepartment " ).append( "FROM s_request " ).append(
                        "WHERE " + DanoneUtil.formMultipleInWithOrForWhereClause( "s_requestid", DanoneUtil.getUniqueList( dsPrimary.getColumnValues( "requestid", ";" ), ";" ), 1000 ) ).toString() );

        info( "dsRequestInfo" );
        dsRequestInfo.showData();

        if ( dsRequestInfo.getRowCount() != 0 ) {

            // Update security department with request one
            // ActionBlock ab = new ActionBlock();
            for ( int i = 0; i < dsPrimary.getRowCount(); i++ ) {
                String sRequestId = dsPrimary.getString( i, "requestid", "" );
                int iNoLine = dsRequestInfo.findRow( "requestid", sRequestId );
                String sSecurityDepartment = dsRequestInfo.getString( iNoLine, "securitydepartment", "" );
                if ( sSecurityDepartment.length() != 0 ) {
                    dsPrimary.setString( i, "securitydepartment", sSecurityDepartment );
                }
            }

        }

        // Added by AM, UTRECHT Evolutions
        updateSecurityDept_CALI( dsPrimary );
        generateSubjectID( dsPrimary );

        DataSet dsDataSet = sdidata.getDataset( "dataset" );
        if ( dsDataSet != null ) {
            updateAnalyseDueDateAndLeadTime( dsDataSet, dsPrimary );
        }

		/*Added by AB for FRS_31
			Samples have the same restriction access as the linked study.
			For this, at sample creation, the security department of the study is copied to the security department of the sample if not done in the flow.
			All BASTA sample must be linked to a trackitem, so create and linked a trackitem for each new samples if not done in the flow.
		 */

        for ( int i = 0; i < dsPrimary.getRowCount(); i++ ) {
            String studyid = dsPrimary.getString( i, "studyid", "" );
            if ( !studyid.equals( "" ) ) {
                StringBuilder sbSDofStudy = new StringBuilder();
                sbSDofStudy.append( "SELECT securitydepartment " );
                sbSDofStudy.append( "FROM study " );
                sbSDofStudy.append( "WHERE STUDYID = '" ).append( studyid ).append( "'" );
                DataSet dsSDOfStudy = this.getQueryProcessor().getSqlDataSet( sbSDofStudy.toString() );
                String sSecurityDepartment = dsSDOfStudy.getString( 0, "securitydepartment", "" );

                dsPrimary.setString( i, "securitydepartment", sSecurityDepartment );
            }
        }

        /*	END OF FRS_31		 */
        info( "Business Rule preAdd on Sample END..." );
    }

    // POST ADD BUSINESS RULE
    // Add request recipient spec and sample point spec to sample and update request status and batch
    // status and conformity

    @Override
    public void postAdd( SDIData sdiData, PropertyList actionProps ) throws SapphireException {
        info( "Business Rule postAdd on Sample START..." );

        DataSet dsPrimary = sdiData.getDataset( "primary" );
        debug( "Primary DataSet inputting rule : ", dsPrimary );


        ap = getActionProcessor();

        /* By IA 04/01/2016 */
        // add product specs if there are any

        String sTemplateid = actionProps.getProperty( "templateid", "" );
        info( "Template Sample: " + sTemplateid );

        if ( ( !"".equals( sTemplateid ) || !" ".equals( sTemplateid ) )
                && !"Y".equals( actionProps.getProperty( "skipaddspecsfromproductsrule", "N" ) ) ) {
            addSpecificationsFromProducts( dsPrimary );
        }



        /**/
        addSpecificationsFromControlPoints( dsPrimary );

        revertCompletedRequestToInProgress( dsPrimary );

        updateBatchStatus( sdiData, false );

        updateBatchAnalytical( sdiData, false );

        updatePalletAnalytical( sdiData, false );

        addTrackItem( dsPrimary );

        editBatchtoInProgress( sdiData, actionProps );

        info( "Business Rule postAdd on Sample END..." );
    }

    private void editBatchtoInProgress( SDIData sdidata, PropertyList props ) throws SapphireException {
        Logger.logInfo( this.getClass().getSimpleName(), "Method checkForSampleswInitialStatus START..." );

        DataSet primary = sdidata.getDataset( "primary" );

        String samplesID = primary.getColumnValues( "s_sampleid", BaseAction.DEFAULT_SEPARATOR );

        SafeSQL safeSQL = new SafeSQL();
        StringBuilder sbSQL = new StringBuilder();
        sbSQL.append( "SELECT bh.s_batchid " );
        sbSQL.append( "FROM s_sample ss " );
        sbSQL.append( "INNER JOIN s_batch bh ON bh.s_batchid = ss.batchid " );
        sbSQL.append( "WHERE ss.s_sampleid IN (" ).append( safeSQL.addIn(
                samplesID,
                BaseAction.DEFAULT_SEPARATOR ) ).append( ") " );
        sbSQL.append( "AND bh.batchstatus IN ('A', 'AWD', 'AWC', 'R', 'C', 'S') " );
        DataSet dsBatchids = this.getQueryProcessor().getPreparedSqlDataSet( sbSQL.toString(), safeSQL.getValues() );
        Logger.logDebug( this.getClass().getSimpleName(), dsBatchids );

        String batchsID = dsBatchids.getColumnValues( "s_batchid", BaseAction.DEFAULT_SEPARATOR );

        if ( batchsID.length() != 0 ) {
            PropertyList editPl = new PropertyList();

            try {
                editPl.setProperty( EditSDI.PROPERTY_SDCID, "Batch" );
                editPl.setProperty( EditSDI.PROPERTY_KEYID1, batchsID );
                editPl.setProperty( "batchstatus", "IP" );

                getActionProcessor().processAction( EditSDI.ID, EditSDI.VERSIONID, editPl );
            }
            catch ( SapphireException e ) {
                Logger.logInfo( "Failed Editing Batch :Reason " + e.getMessage() );
                throw new SapphireException( e.getMessage() );
            }
        }

        Logger.logInfo( this.getClass().getSimpleName(), "Method checkForSampleswInitialStatus END." );

    }

    /**
     * Update column u_analysis_due_date on Analyses (link to the sample when create by a Template) and Update column u_theor_duedt and u_sample_leadtime (when sample is chreate from a template)
     *
     * @param dsDataSet
     * @throws SapphireException
     */
    private void updateAnalyseDueDateAndLeadTime( DataSet dsDataSet, DataSet dsPrimary ) throws SapphireException {
        info( "Business Rule on Sample method updateAnalyseDueDateAndLeadTime START..." );
        HashMap<String, String> hmFindRow = new HashMap<String, String>();
        M18NUtil m18n = new M18NUtil( connectionInfo );

        DataSet dsInfoLeadTime = new DataSet( connectionInfo );
        dsInfoLeadTime.addColumn( "s_sampleid", DataSet.STRING );
        dsInfoLeadTime.addColumn( "u_analysis_lead_time", DataSet.NUMBER );
        dsInfoLeadTime.addColumn( "u_theor_duedt", DataSet.DATE );
        dsInfoLeadTime.addColumn( "lineprimary", DataSet.NUMBER );
        dsInfoLeadTime.addColumn( "linedataset", DataSet.NUMBER );
        dsInfoLeadTime.addColumn( "u_relevant", DataSet.STRING );

        for ( int i = 0; i < dsDataSet.getRowCount(); i++ ) {

            StringBuffer sbSQL = new StringBuffer();
            sbSQL.append( "SELECT u_analysis_lead_time FROM paramlist " );
            sbSQL.append( "WHERE  paramlistid = '" ).append( dsDataSet.getValue( i, "paramlistid", "" ) ).append( "' " );
            sbSQL.append( "AND paramlistversionid= '" ).append( dsDataSet.getValue( i, "paramlistversionid", "" ) ).append( "' " );
            sbSQL.append( "AND variantid= '" ).append( dsDataSet.getValue( i, "variantid", "" ) ).append( "' " );
            sbSQL.append( "AND u_analysis_lead_time is not null " );
            DataSet dsParamList = this.getQueryProcessor().getSqlDataSet( sbSQL.toString() );

            if ( dsParamList.getRowCount() > 0 ) {
                hmFindRow = new HashMap<String, String>();
                hmFindRow.put( "s_sampleid", dsDataSet.getValue( i, "keyid1", "" ) );
                int iRow = dsPrimary.findRow( hmFindRow );
                if ( iRow > -1 ) {

                    Calendar receiveddt2 = null;
                    if ( dsPrimary.isValidColumn( "receiveddt" ) ) {
                        Calendar receiveddt = dsPrimary.getCalendar( iRow, "receiveddt" );
                        if ( receiveddt != null ) {
                            receiveddt2 = (Calendar)receiveddt.clone();
                        }
                    }
                    Calendar collectiondt2 = null;
                    if ( dsPrimary.isValidColumn( "collectiondt" ) ) {
                        Calendar collectiondt = dsPrimary.getCalendar( iRow, "collectiondt" );
                        if ( collectiondt != null ) {
                            collectiondt2 = (Calendar)collectiondt.clone();
                        }
                    }

                    if ( receiveddt2 != null ) {
                        receiveddt2.add( Calendar.DATE, dsParamList.getInt( 0, "u_analysis_lead_time", 0 ) );  // number of days to add
                        dsDataSet.setDate( i, "u_analysis_due_date", receiveddt2 );
                        int iRow2 = dsInfoLeadTime.addRow();
                        dsInfoLeadTime.setString( iRow2, "s_sampleid", dsPrimary.getString( iRow, "s_sampleid", "" ) );
                        dsInfoLeadTime.setNumber( iRow2, "u_analysis_lead_time", dsParamList.getInt( 0, "u_analysis_lead_time", 0 ) );
                        dsInfoLeadTime.setDate( iRow2, "u_theor_duedt", m18n.format( receiveddt2 ) );
                        dsInfoLeadTime.setNumber( iRow2, "lineprimary", iRow );
                        dsInfoLeadTime.setNumber( iRow2, "linedataset", i );
                        dsInfoLeadTime.setString( iRow2, "u_relevant", dsDataSet.getValue( i, "u_relevant", "" ) );


                    }
                    else if ( collectiondt2 != null ) {

                        collectiondt2.add( Calendar.DATE, dsParamList.getInt( 0, "u_analysis_lead_time", 0 ) );  // number of days to add
                        dsDataSet.setDate( i, "u_analysis_due_date", collectiondt2 );

                        int iRow2 = dsInfoLeadTime.addRow();
                        dsInfoLeadTime.setString( iRow2, "s_sampleid", dsPrimary.getString( iRow, "s_sampleid", "" ) );
                        dsInfoLeadTime.setNumber( iRow2, "u_analysis_lead_time", dsParamList.getInt( 0, "u_analysis_lead_time", 0 ) );
                        dsInfoLeadTime.setDate( iRow2, "u_theor_duedt", m18n.format( collectiondt2 ) );
                        dsInfoLeadTime.setNumber( iRow2, "lineprimary", iRow );
                        dsInfoLeadTime.setNumber( iRow2, "linedataset", i );
                        dsInfoLeadTime.setString( iRow2, "u_relevant", dsDataSet.getValue( i, "u_relevant", "" ) );

                    }

                }
            }

        }
        if ( dsInfoLeadTime.getRowCount() > 0 ) {

            HashMap<String, String> hmFilter = new HashMap<String, String>();
            hmFilter.put( "u_relevant", "Y" );

            dsInfoLeadTime.sort( "s_sampleid" );
            @SuppressWarnings("unchecked")
            ArrayList<DataSet> alGroupBySample = dsInfoLeadTime.getGroupedDataSets( "s_sampleid" );

            for ( int i = 0; i < alGroupBySample.size(); i++ ) {
                DataSet dsOneSampleLead = alGroupBySample.get( i );


                if ( dsOneSampleLead.getRowCount() > 0 ) {
                    dsOneSampleLead.sort( "u_analysis_lead_time D" );
                    dsPrimary.setDate( dsOneSampleLead.getInt( 0, "lineprimary" ), "u_theor_duedt", dsOneSampleLead.getCalendar( 0, "u_theor_duedt" ) );

                    DataSet dsOnlyRelevant = dsOneSampleLead.getFilteredDataSet( hmFilter );
                    dsOnlyRelevant.sort( "u_analysis_lead_time D" );
                    if ( dsOnlyRelevant.getRowCount() > 0 ) {
                        dsPrimary.setNumber( dsOnlyRelevant.getInt( 0, "lineprimary" ), "u_sample_leadtime", dsOnlyRelevant.getInt( 0, "u_analysis_lead_time" ) );
                    }

                }

            }
        }

        info( "Business Rule on Sample method updateAnalyseDueDateAndLeadTime END..." );
    }

    private void generateSubjectID( DataSet dsPrimary ) {

        Logger.logInfo( this.getClass().getSimpleName(), "Method generateSubjectID START" );
        Logger.logInfo( this.getClass().getSimpleName(), "dsPrimary.showData() : " + dsPrimary.getRowCount() );
        dsPrimary.showData();

        if ( dsPrimary.isValidColumn( "sstudyid" ) && dsPrimary.isValidColumn( "u_studysiteid" ) ) {

            Boolean continueGeneration = true;
            //subject id sent by data file import
            if ( dsPrimary.isValidColumn( "u_subjectid" ) ) {
                for ( int i = 0; i < dsPrimary.getRowCount(); i++ ) {
                    if ( dsPrimary.getValue( i, "u_subjectid", "" ).length() > 0 ) {
                        continueGeneration = false;
                        break;
                    }
                }
            }
            if ( continueGeneration ) {
                StringBuilder sbQuery = new StringBuilder();
                sbQuery.append( "SELECT s_studysite.s_studysiteid, s_studysite.sstudyid, department.departmentid, department.u_country, s_studysite.u_sitenumber\n" );
                sbQuery.append( "FROM S_STUDYSITE JOIN DEPARTMENT ON S_STUDYSITE.DEPARTMENTID = DEPARTMENT.DEPARTMENTID\n" );
                sbQuery.append( "WHERE S_STUDYSITE.S_STUDYSITEID IN ('" ).append(
                        OpalUtil.getUniqueValues( dsPrimary.getColumnValues( "u_studysiteid", "','" ), "','" ) ).append( "')\n" );
                sbQuery.append( "order by s_studysite.s_studysiteid\n" );
                DataSet dsSiteInfo = this.getQueryProcessor().getSqlDataSet( sbQuery.toString() );
                Logger.logInfo( this.getClass().getSimpleName(), "dsSiteInfo.showData() : " + dsSiteInfo.getRowCount() );
                dsSiteInfo.showData();

                if ( dsSiteInfo.getRowCount() > 0 ) {
                    HashMap<String, String> hmSiteSubjectID = new HashMap<String, String>();
                    for ( int i = 0; i < dsSiteInfo.getRowCount(); i++ ) {

                        String sStudyID = dsSiteInfo.getValue( i, "sstudyid", "" );
                        String sCountry = dsSiteInfo.getValue( i, "u_country", "" );
                        if ( sCountry.length() > 2 ) {
                            sCountry = sCountry.substring( 0, 2 );
                        }
                        String sSiteNumber = dsSiteInfo.getValue( i, "u_sitenumber", "" );
                        String sStudySiteID = dsSiteInfo.getValue( i, "s_studysiteid" );
                        hmSiteSubjectID.put( sStudySiteID,
                                this.generateSubjectId( this.getSequenceProcessor(), sStudyID, sCountry, sSiteNumber, sStudySiteID ) );

                    }
                    if ( !dsPrimary.isValidColumn( "u_subjectid" ) ) {
                        dsPrimary.addColumn( "u_subjectid", DataSet.STRING );
                    }
                    for ( int i = 0; i < dsPrimary.getRowCount(); i++ ) {
                        if ( dsPrimary.getValue( i, "sstudyid", "" ).length() > 0 && dsPrimary.getValue( i, "u_studysiteid", "" ).length() > 0 ) {
                            if ( hmSiteSubjectID.containsKey( dsPrimary.getValue( i, "u_studysiteid", "" ) ) ) {
                                dsPrimary.setString( i, "u_subjectid", hmSiteSubjectID.get( dsPrimary.getValue( i, "u_studysiteid", "" ) ) );
                            }
                        }
                    }
                }
            }
        }

        Logger.logInfo( this.getClass().getSimpleName(), "dsPrimary.showData() after treatement" );
        dsPrimary.showData();
        Logger.logInfo( this.getClass().getSimpleName(), "Method generateSubjectID END" );
    }

    public String generateSubjectId( SequenceProcessor sp, String sStudyID, String sCountry, String sSiteNumber, String sSiteID ) {
        String sSeparator = "-";
        StringBuilder seqQuery = new StringBuilder();

        seqQuery.append( "select max (u_subjectid) as subjectid \n" );
        seqQuery.append( " from s_sample sa\n" );
        seqQuery.append( " join s_studysite st on st.s_studysiteid = sa.u_studysiteid and st.sstudyid = sa.sstudyid\n" );
        seqQuery.append( " join department dep on dep.departmentid = st.departmentid\n" );
        seqQuery.append( " where st.sstudyid = '" );
        seqQuery.append( sStudyID );
        seqQuery.append( "'\n" );
        if ( sCountry == null || sCountry.isEmpty() ) {
            seqQuery.append( " and dep.u_country is null \n" );
        }
        else {
            seqQuery.append( " and dep.u_country = '" );
            seqQuery.append( sCountry );
            seqQuery.append( "'\n" );
        }
        seqQuery.append( " and sa.u_studysiteid = '" );
        seqQuery.append( sSiteID );
        seqQuery.append( "'\n" );
        DataSet dsSeq = this.getQueryProcessor().getSqlDataSet( seqQuery.toString() );

        String sSubjectID = dsSeq.getValue( 0, "subjectid" );

        Integer iSequence = 1;
        Integer iLastSeparator = sSubjectID.lastIndexOf( sSeparator );
        if ( sSubjectID != null && iLastSeparator > 0 && iLastSeparator < sSubjectID.length() ) {
            iSequence = Integer.parseInt( sSubjectID.substring( iLastSeparator + 1 ) ) + 1;
        }

        //Normally the customer cannot have more then 999 subjects in one study and site therefore we are formating 3 digits.
        String sSequence = String.format( "%03d", iSequence );
        return sStudyID + sSeparator + sCountry + sSeparator + sSiteNumber + sSeparator + sSequence;
    }


    /*
     * the organization of the study is copied to the organization of the sample and the default
     * organization of the creator is copied on the field "u_dpt_location"
     */
    private void updateSecurityDept_CALI( DataSet dsPrimary ) {

        Logger.logInfo( this.getClass().getSimpleName(), "Method updateSecurityDept_CALI START" );
        Logger.logInfo( this.getClass().getSimpleName(), "dsPrimary.showData() : " + dsPrimary.getRowCount() );
        dsPrimary.showData();

        if ( dsPrimary.isValidColumn( "sstudyid" ) ) {

            HashMap<String, String> hmMap = new HashMap<String, String>();

            StringBuilder sbQuery = new StringBuilder();
            sbQuery.append( "SELECT s_study.s_studyid, s_study.securitydepartment\n" );
            sbQuery.append( "FROM s_study\n" );
            sbQuery.append( "WHERE s_study.s_studyid IN ('" ).append( OpalUtil.getUniqueValues( dsPrimary.getColumnValues( "sstudyid", "','" ), "','" ) ).append(
                    "')\n" );
            DataSet dsSQL = this.getQueryProcessor().getSqlDataSet( sbQuery.toString() );
            Logger.logInfo( this.getClass().getSimpleName(), "dsSQL.showData() : " + dsSQL.getRowCount() );
            dsSQL.showData();

            for ( int i = 0; i < dsSQL.getRowCount(); i++ ) {
                hmMap.put( dsSQL.getValue( i, "s_studyid", "" ), dsSQL.getValue( i, "securitydepartment", "" ) );
            }

            for ( int i = 0; i < dsPrimary.getRowCount(); i++ ) {
                if ( dsPrimary.getValue( i, "sstudyid", "" ).length() > 0
                        && !dsPrimary.getValue( i, "securitydepartment", "" ).equals( hmMap.get( dsPrimary.getValue( i, "sstudyid", "" ) ) ) ) {
                    dsPrimary.setString( i, "securitydepartment", hmMap.get( dsPrimary.getValue( i, "sstudyid", "" ) ) );
                    if ( !dsPrimary.isValidColumn( "u_dpt_location" ) ) {
                        dsPrimary.addColumn( "u_dpt_location", DataSet.STRING );
                    }
                    dsPrimary.setString( i, "u_dpt_location", this.getConnectionInfo().getDefaultDepartment() );
                }
            }
        }

        Logger.logInfo( this.getClass().getSimpleName(), "dsPrimary.showData() after treatement" );
        dsPrimary.showData();
        Logger.logInfo( this.getClass().getSimpleName(), "Method updateSecurityDept_CALI END" );

    }


    private void revertCompletedRequestToInProgress( DataSet dsPrimary ) throws ActionException {
        Logger.logInfo( "Method revertCompletedRequestToInProgress START" );
        // Get Requests Info
        DataSet dsRequestInfo =
                this.getQueryProcessor().getSqlDataSet(
                        new StringBuilder( "SELECT s_requestid " ).append( "FROM s_request " ).append( "WHERE requeststatus = 'Completed' AND "
                                + DanoneUtil.formMultipleInWithOrForWhereClause( "s_requestid", DanoneUtil.getUniqueList( dsPrimary.getColumnValues( "requestid", ";" ), ";" ), 1000 ) ).toString() );


        debug( "Status of requests linked to added samples : ", dsRequestInfo );

        if ( dsRequestInfo.getRowCount() > 0 ) {
            PropertyList pl = new PropertyList();
            pl.setProperty( "sdcid", "Request" );
            pl.setProperty( "keyid1", dsRequestInfo.getColumnValues( "s_requestid", ";" ) );
            pl.setProperty( "requeststatus", "InProgress" );
            pl.setProperty( "u_completed_date", sapphire.action.BaseAction.NULL );
            pl.setProperty( "u_completed_by", sapphire.action.BaseAction.NULL );
            getActionProcessor().processAction( "EditSDI", "1", pl );
        }
        Logger.logInfo( "Method revertCompletedRequestToInProgress END" );
    }

    private void addSpecificationsFromProducts( DataSet dsPrimary ) throws ActionException {

        ap = getActionProcessor();

        // checking da ds
        dsPrimary.showData();

        // test case == S-100715-00026
        for ( int i = 0; i < dsPrimary.getRowCount(); i++ ) {

            String sSampleId = dsPrimary.getString( i, "s_sampleid", "" );
            String sProductId = dsPrimary.getString( i, "productid", "" );

            lg( " sProductId == " + sProductId );
            lg( " sSampleId == " + sSampleId );


            StringBuilder sbSQL = new StringBuilder();
            sbSQL.append( "select s_sampleid,productid,specid,specversionid from " );
            sbSQL.append( "sdispec inner join s_sample " );
            sbSQL.append( "on sdispec.sdcid = 'Sample' and sdispec.keyid1 = s_sample.s_sampleid " );
            sbSQL.append( "where s_sampleid = '" + sSampleId + "' " );
            DataSet dsTemplateSpecs = this.getQueryProcessor().getSqlDataSet( sbSQL.toString() );
            lg( " dsTemplateSpecs == " );
            dsTemplateSpecs.showData();


            sbSQL = new StringBuilder();
            sbSQL.append( "SELECT s_sample.s_sampleid, " );
            sbSQL.append( "  s_sample.productid, " );
            sbSQL.append( "  sdispec.specid, " );
            sbSQL.append( "  sdispec.specversionid " );
            sbSQL.append( "FROM sdispec " );
            sbSQL.append( "INNER JOIN s_product " );
            sbSQL.append( "ON sdispec.sdcid   = 'Product' " );
            sbSQL.append( "AND sdispec.keyid1 = s_product.s_productid " );
            sbSQL.append( "INNER JOIN s_sample " );
            sbSQL.append( "ON s_product.s_productid  = s_sample.productid " );
            sbSQL.append( "WHERE s_sample.s_sampleid = '" );
            sbSQL.append( sSampleId );
            sbSQL.append( "' " );
            sbSQL.append( "and s_sample.productid = '" );
            sbSQL.append( sProductId );
            sbSQL.append( "'" );
            DataSet dsProductSpecs = this.getQueryProcessor().getSqlDataSet( sbSQL.toString() );
            lg( " dsProductSpecs == " );
            dsProductSpecs.showData();

            // the only time we take the product specs are if it have them & template doesn't
            if ( dsProductSpecs.getRowCount() > 0 && dsTemplateSpecs.getRowCount() <= 0 ) {
                // lg(" APPLY Product Specs");
                // lg(" Product " + sProductId + " linked to Sample " + sSampleId + " has some specs!!");
                for ( int k = 0; k < dsProductSpecs.getRowCount(); k++ ) {
                    String specid = dsProductSpecs.getString( k, "specid", "" );
                    String specversionid = dsProductSpecs.getString( k, "specversionid", "" );
                    lg( " specid == " + specid );
                    lg( " specversionid == " + specversionid );

                    pl = new PropertyList();
                    pl.setProperty( "sdcid", "Sample" );
                    pl.setProperty( "keyid1", sSampleId );
                    pl.setProperty( "keyid2", "" );
                    pl.setProperty( "keyid3", "" );
                    pl.setProperty( "specid", specid );
                    pl.setProperty( "specversionid", specversionid );
                    ap.processAction( "AddSDISpec", "1", pl );
                }

            }


        }

    }

    private void addSpecificationsFromControlPoints( DataSet dsPrimary ) throws ActionException {

        // Get max version of spec for Control Points
        DataSet dsAllSamplePointSpec =
                this.getQueryProcessor().getSqlDataSet(
                        new StringBuilder( "SELECT sdis.keyid1 AS samplepointid, s.specid AS specid, s.securitydepartment AS securitydepartment, " ).append(
                                        "( SELECT MAX(s2.specversionid) " ).append( "  FROM spec s2 " ).append( "  WHERE s2.specid = s.specid " ).append(
                                        "  AND s2.securitydepartment = s.securitydepartment " ).append( "  AND s2.versionstatus = 'A') AS specversionid " ).append(
                                        "FROM sdispec sdis, spec s " ).append( "WHERE sdis.sdcid = 'SamplePoint' " ).append( "AND "
                                        + DanoneUtil.formMultipleInWithOrForWhereClause( "sdis.keyid1", DanoneUtil.getUniqueList( dsPrimary.getColumnValues( "samplepointid", ";" ), ";" ), 1000 ) )
                                .append( " AND s.versionstatus = 'A' " ).append( "AND s.specid = sdis.specid " ).toString() );

        debug( "Specifications linked to samples added : ", dsAllSamplePointSpec );

        DataSet dsSpecToAdd = new DataSet();
        for ( int i = 0; i < dsPrimary.getRowCount(); i++ ) {

            String sSampleId = dsPrimary.getString( i, "s_sampleid", "" );
            String sSamplePointId = dsPrimary.getString( i, "samplepointid", "" );

            if ( !sSamplePointId.equals( "" ) ) {

                // Add Spec for Sample Point
                HashMap<String, String> hmFilter = new HashMap<String, String>();
                hmFilter.put( "samplepointid", sSamplePointId );
                DataSet dsSamplePointSpec = dsAllSamplePointSpec.getFilteredDataSet( hmFilter );
                info( "dsSamplePointSpec " );
                dsSamplePointSpec.showData();

                for ( int j = 0; j < dsSamplePointSpec.getRowCount(); j++ ) {
                    if ( dsSamplePointSpec.getValue( j, "specversionid" ).equals( "" ) ) {
                        info( "No Active Spec found for Sample Point", sSamplePointId );
                        continue;
                    }
                    int lastRow = dsSpecToAdd.addRow();
                    dsSpecToAdd.setString( lastRow, "keyid1", sSampleId );
                    dsSpecToAdd.setString( lastRow, "specid", dsSamplePointSpec.getString( j, "specid", "" ) );
                    dsSpecToAdd.setString( lastRow, "specversionid", dsSamplePointSpec.getValue( j, "specversionid", "" ) );
                }

            }
        }
        if ( dsSpecToAdd.getRowCount() > 0 ) {
            PropertyList pl = new PropertyList();
            pl.setProperty( "sdcid", "Sample" );
            pl.setProperty( "keyid1", dsSpecToAdd.getColumnValues( "keyid1", ";" ) );
            pl.setProperty( "specid", dsSpecToAdd.getColumnValues( "specid", ";" ) );
            pl.setProperty( "specversionid", dsSpecToAdd.getColumnValues( "specversionid", ";" ) );
            getActionProcessor().processAction( "AddSDISpec", "1", pl );
        }
    }

    // PRE EDIT BUSINESS RULE
    // Check if a sample status could be updated automatically from Completed to Closed

    @Override
    public void preEdit( SDIData sdidata, PropertyList propertylist ) throws SapphireException {

        Logger.logInfo( this.getClass().getSimpleName(), "Business Rule preEdit on Sample start..." );

        ap = getActionProcessor();

        DataSet dsPrimary = sdidata.getDataset( "primary" );
        Logger.logDebug( this.getClass().getSimpleName(), "primary dataset inputting rule : ".concat( dsPrimary.toString() ) );

        DataSet dsBeforeEditImage = ( getBeforeEditImage() ).getDataset( "primary" );
        Logger.logDebug( this.getClass().getSimpleName(), "dsBeforeEditImage dataset : ".concat( dsBeforeEditImage.toString() ) );

        for ( int i = 0; i < dsPrimary.getRowCount(); i++ ) {

            String sSampleId = dsPrimary.getString( i, "s_sampleid", "" );
            String sOldSampleStatus = dsBeforeEditImage.getString( i, "samplestatus", "" );
            String sNewSampleStatus = dsPrimary.getString( i, "samplestatus", "" );
            String sBatchId = dsBeforeEditImage.getString( i, "batchid", "" );
            String sReviewFlag = dsBeforeEditImage.getString( i, "reviewrequiredflag", "N" );

            // Update date and by status sample
            if ( !sOldSampleStatus.equals( sNewSampleStatus ) ) {
                if ( sNewSampleStatus.equalsIgnoreCase( "InProgress" )
                        && ( sOldSampleStatus.equalsIgnoreCase( "Received" ) || sOldSampleStatus.equalsIgnoreCase( "Initial" ) ) ) {
                    if ( !dsPrimary.isValidColumn( "u_inprogress_date" ) ) {
                        dsPrimary.addColumn( "u_inprogress_date", DataSet.DATE );
                    }
                    if ( !dsPrimary.isValidColumn( "u_inprogress_by" ) ) {
                        dsPrimary.addColumn( "u_inprogress_by", DataSet.STRING );
                    }
                    dsPrimary.setDate( i, "u_inprogress_date", "N" );
                    if ( !connectionInfo.getSysuserId().equalsIgnoreCase( "(System)" ) ) {
                        dsPrimary.setString( i, "u_inprogress_by", connectionInfo.getSysuserId() );
                    }
                }
                if ( sNewSampleStatus.equalsIgnoreCase( "Completed" ) && sOldSampleStatus.equalsIgnoreCase( "InProgress" ) ) {
                    if ( !dsPrimary.isValidColumn( "u_completed_by" ) ) {
                        dsPrimary.addColumn( "u_completed_by", DataSet.STRING );
                    }
                    if ( !connectionInfo.getSysuserId().equalsIgnoreCase( "(System)" ) ) {
                        dsPrimary.setString( i, "u_completed_by", connectionInfo.getSysuserId() );
                    }
                }
                if ( sNewSampleStatus.equalsIgnoreCase( "Cancelled" ) ) {
                    if ( !dsPrimary.isValidColumn( "u_cancelled_by" ) ) {
                        dsPrimary.addColumn( "u_cancelled_by", DataSet.STRING );
                    }
                    if ( !connectionInfo.getSysuserId().equalsIgnoreCase( "(System)" ) ) {
                        dsPrimary.setString( i, "u_cancelled_by", connectionInfo.getSysuserId() );
                    }
                    if ( !dsPrimary.isValidColumn( "u_cancelled_date" ) ) {
                        dsPrimary.addColumn( "u_cancelled_date", DataSet.DATE );
                    }
                    dsPrimary.setDate( i, "u_cancelled_date", "N" );
                }
            }

            if ( !sOldSampleStatus.equals( sNewSampleStatus ) && sNewSampleStatus.equals( "Completed" ) && !sOldSampleStatus.equals( "Closed" ) ) {
                //Mantis 23213, prevent the status to come back to Closed after Closed -> Completed !sOldSampleStatus.equals("Closed")
                if ( sReviewFlag.equals( "N" ) ) {

                    if ( sBatchId.equals( "" ) ) {
                        dsPrimary.setString( i, "samplestatus", "Closed" );
                        if ( !dsPrimary.isValidColumn( "u_closed_date" ) ) {
                            dsPrimary.addColumn( "u_closed_date", DataSet.DATE );
                        }
                        if ( !dsPrimary.isValidColumn( "u_closed_by" ) ) {
                            dsPrimary.addColumn( "u_closed_by", DataSet.STRING );
                        }
                        dsPrimary.setDate( i, "u_closed_date", "N" );
                        if ( !connectionInfo.getSysuserId().equalsIgnoreCase( "(System)" ) ) {
                            dsPrimary.setString( i, "u_closed_by", connectionInfo.getSysuserId() );
                        }
                    }

                    else {

                        // Check if sample status could be updated automatically to closed


                        DataSet dsSDIDataItem =
                                this.getQueryProcessor().getSqlDataSet( new StringBuilder(
                                        "SELECT sdi.paramlistid AS paramlistid, CAST(sdi.paramlistversionid AS NVARCHAR) AS paramlistversionid, sdi.variantid AS variantid, " ).append(
                                        "CAST(sdi.dataset AS NVARCHAR) AS dataset, " ).append(
                                        "sdii.paramid AS paramid, sdii.paramtype AS paramtype, CAST(sdii.replicateid AS NVARCHAR) AS replicateid " ).append(
                                        "FROM sdidataitem sdii, sdidata sdi " ).append( "WHERE sdi.sdcid = 'Sample' " ).append( "AND sdi.paramlistid = sdii.paramlistid " ).append(
                                        "AND sdi.paramlistversionid = sdii.paramlistversionid " ).append( "AND sdi.variantid = sdii.variantid " ).append(
                                        "AND sdi.dataset = sdii.dataset " ).append( "AND sdi.keyid1 = '" ).append( sSampleId ).append( "' " ).append(
                                        "AND sdi.keyid1=sdii.keyid1 " ).append( "AND sdii.sdcid=sdi.sdcid " ).append( "AND sdi.u_relevant = 'Y'" ).toString() );
                        info( "dsSDIDataItem" );
                        dsSDIDataItem.showData();

                        DataSet dsSDIDataItemSpec =
                                this.getQueryProcessor().getSqlDataSet( new StringBuilder(
                                        "SELECT paramlistid AS paramlistid, CAST(paramlistversionid AS NVARCHAR) AS paramlistversionid, variantid AS variantid, CAST(dataset AS NVARCHAR) AS dataset, " ).append(
                                        "paramid AS paramid, paramtype AS paramtype, CAST(replicateid AS NVARCHAR) AS replicateid, condition AS condition " ).append(
                                        "FROM sdidataitemspec " ).append( "WHERE sdcid = 'Sample' " ).append( "AND keyid1 = '" ).append( sSampleId ).append( "' " ).toString() );
                        info( "dsSDIDataItemSpec" );
                        dsSDIDataItemSpec.showData();

                        boolean bCloseSample = true;

                        for ( int j = 0; j < dsSDIDataItem.getRowCount(); j++ ) {

                            HashMap<String, String> hmFilter = new HashMap<String, String>();
                            hmFilter.put( "paramlistid", dsSDIDataItem.getString( j, "paramlistid", "" ) );
                            hmFilter.put( "paramlistversionid", dsSDIDataItem.getValue( j, "paramlistversionid", "" ) );
                            hmFilter.put( "variantid", dsSDIDataItem.getValue( j, "variantid", "" ) );
                            hmFilter.put( "dataset", dsSDIDataItem.getValue( j, "dataset", "" ) );
                            hmFilter.put( "paramid", dsSDIDataItem.getValue( j, "paramid", "" ) );
                            hmFilter.put( "paramtype", dsSDIDataItem.getValue( j, "paramtype", "" ) );
                            hmFilter.put( "replicateid", dsSDIDataItem.getValue( j, "replicateid", "" ) );

                            DataSet dsSDIDataItemSpecExist = dsSDIDataItemSpec.getFilteredDataSet( hmFilter );

                            if ( dsSDIDataItemSpecExist.getRowCount() == 0 ) {
                                info( "Relevant result with no spec found for sample", sSampleId );
                                bCloseSample = false;
                            }
                            else {

                                for ( int k = 0; k < dsSDIDataItemSpecExist.getRowCount(); k++ ) {
                                    if ( dsSDIDataItemSpecExist.getString( k, "condition", "" ).equals( "" )
                                            || ( !dsSDIDataItemSpecExist.getString( k, "condition", "" ).equalsIgnoreCase( sInSpecCondition ) && !dsSDIDataItemSpecExist.getString(
                                            k, "condition", "" ).equalsIgnoreCase( sToleranceCondition ) ) ) {
                                        bCloseSample = false;
                                        break;
                                    }
                                }
                            }

                        }
                        Logger.logDebug( "bCloseSample = " + bCloseSample );
                        if ( bCloseSample ) {
                            dsPrimary.setString( i, "samplestatus", "Closed" );
                            if ( !dsPrimary.isValidColumn( "u_closed_date" ) ) {
                                dsPrimary.addColumn( "u_closed_date", DataSet.DATE );
                            }
                            if ( !dsPrimary.isValidColumn( "u_closed_by" ) ) {
                                dsPrimary.addColumn( "u_closed_by", DataSet.STRING );
                            }
                            dsPrimary.setDate( i, "u_closed_date", "N" );
                            if ( !connectionInfo.getSysuserId().equalsIgnoreCase( "(System)" ) ) {
                                dsPrimary.setString( i, "u_closed_by", connectionInfo.getSysuserId() );
                            }
                        }

                    }

                }

            }

        }
        receivedCALISample( dsBeforeEditImage, dsPrimary );

        //Project Estia G-10944
        updateAnalysisDueDate( dsBeforeEditImage, dsPrimary );

        info( "Business Rule preEdit on Sample END..." );
    }

    private void receivedCALISample( DataSet dsBeforePrimary, DataSet dsPrimary ) {
        Logger.logInfo( this.getClass().getSimpleName(), "Methode receivedCALISample START" );

        if ( dsPrimary.isValidColumn( "u_cali_status" ) ) {
            dsPrimary.sort( "s_sampleid" );
            dsBeforePrimary.sort( "s_sampleid" );
            for ( int i = 0; i < dsPrimary.getRowCount(); i++ ) {
                if ( dsPrimary.getValue( i, "u_cali_status", "" ).equals( "Received" )
                        && !dsPrimary.getValue( i, "u_cali_status", "" ).equals( dsBeforePrimary.getValue( i, "u_cali_status", "" ) ) ) {
                    if ( !dsPrimary.isValidColumn( "receiveddt" ) ) {
                        dsPrimary.addColumn( "receiveddt", DataSet.DATE );
                    }
                    dsPrimary.setDate( i, "receiveddt", "N" );
                }
            }
        }

        Logger.logInfo( this.getClass().getSimpleName(), "Methode receivedCALISample END" );
    }

    // POST EDIT BUSINESS RULE
    // Update request status and batch status and conformity

    @Override
    public void postEdit( SDIData sdidata, PropertyList actionProps ) throws SapphireException {

        info( "Business Rule postEdit on Sample START..." );

        ap = getActionProcessor();

        updateSamplesFields( sdidata );

        updateRequestStatus( sdidata );

        updateBatchStatus( sdidata, true );

        updatePalletAnalyticalStatus( sdidata );

        clearLocation( sdidata );

        //Project Estia G-10944
        updateBatchAnalytical( sdidata, true );

        updatePalletAnalytical( sdidata, true );
        /////

        // FRS_49a 190318_FDS_DANONE_BASTA_1.11.docx
        updateLaboratoryOfDatasets( sdidata );

        info( "Business Rule postEdit on Sample END..." );
    }


    /**
     * Update Analyse Due Date on Analyses linked to Sample when the Receivedt is updated (Project Estia G-10944)
     *
     * @param dsBeforeEditImage
     * @param dsPrimary
     * @throws SapphireException
     */
    private void updateAnalysisDueDate( DataSet dsBeforeEditImage, DataSet dsPrimary ) throws SapphireException {
        info( "Business Rule on Sample method updateAnalysisDueDate START..." );
        M18NUtil m18n = new M18NUtil( connectionInfo );
        if ( dsPrimary.isValidColumn( "receiveddt" ) ) {

            ArrayList<Calendar> alDueDate = new ArrayList<Calendar>();
            ArrayList<Integer> alRowUpdate = new ArrayList<Integer>();
            boolean atleastoneUpdated = false;

            for ( int i = 0; i < dsPrimary.getRowCount(); i++ ) {
                if ( !dsPrimary.getValue( i, "receiveddt", "" ).equals( "" ) && !dsBeforeEditImage.getValue( i, "receiveddt", "" ).equals( dsPrimary.getValue( i, "receiveddt", "" ) ) ) {
                    StringBuffer sbSQL = new StringBuffer();
                    sbSQL.append( "SELECT sdidata.keyid1, sdidata.paramlistid, sdidata.paramlistversionid, sdidata.variantid, sdidata.dataset, " );
                    sbSQL.append( "sdidata.u_relevant, paramlist.u_analysis_lead_time " );
                    sbSQL.append( "FROM sdidata " );
                    sbSQL.append( "JOIN paramlist ON paramlist.paramlistid=sdidata.paramlistid AND paramlist.paramlistversionid=sdidata.paramlistversionid AND paramlist.variantid=sdidata.variantid " );
                    sbSQL.append( "WHERE sdidata.sdcid='Sample' and sdidata.keyid1='" ).append( dsPrimary.getValue( i, "s_sampleid", "" ) ).append( "' " );
                    sbSQL.append( "AND paramlist.u_analysis_lead_time is not null " );
                    DataSet dsAnalyseToUpdate = this.getQueryProcessor().getSqlDataSet( sbSQL.toString() );

                    if ( dsAnalyseToUpdate.getRowCount() > 0 ) {

                        SimpleDateFormat sdf = new SimpleDateFormat( "dd/MM/yy" );

                        for ( int j = 0; j < dsAnalyseToUpdate.getRowCount(); j++ ) {
                            Calendar receiveddt2 = dsPrimary.getCalendar( i, "receiveddt" );
                            Calendar receiveddt = (Calendar)receiveddt2.clone();
                            int iAnalysisLeadTime = dsAnalyseToUpdate.getInt( j, "u_analysis_lead_time", 0 );
                            receiveddt.add( Calendar.DATE, iAnalysisLeadTime );

                            if ( dsAnalyseToUpdate.getValue( i, "u_relevant", "" ).equals( "Y" ) ) {
                                alDueDate.add( receiveddt );
                            }

                            PropertyList pl = new PropertyList();
                            pl.setProperty( "sdcid", "Sample" );
                            pl.setProperty( "keyid1", dsPrimary.getValue( i, "s_sampleid", "" ) );
                            pl.setProperty( "paramlistid", dsAnalyseToUpdate.getValue( j, "paramlistid", "" ) );
                            pl.setProperty( "paramlistversionid", dsAnalyseToUpdate.getValue( j, "paramlistversionid", "" ) );
                            pl.setProperty( "variantid", dsAnalyseToUpdate.getValue( j, "variantid", "" ) );
                            pl.setProperty( "dataset", dsAnalyseToUpdate.getValue( j, "dataset", "" ) );
                            pl.setProperty( "u_analysis_due_date", m18n.format( receiveddt ) );//sdf.format(receiveddt.getTime()));
                            this.getActionProcessor().processAction( "EditDataSet", "1", pl );
                        }


                        if ( alDueDate.size() > 0 ) {
                            //Update u_theor_duedt on Sample => Max u_analysis_due_date on Analyses linked to the Sample
                            Calendar cMAxDueDate = alDueDate.get( 0 );
                            for ( int j = 1; j < alDueDate.size(); j++ ) {
                                if ( cMAxDueDate.compareTo( alDueDate.get( j ) ) < 0 ) {
                                    cMAxDueDate = alDueDate.get( j );
                                }
                            }
                            dsPrimary.setDate( i, "u_theor_duedt", cMAxDueDate );//sdf.format(cMAxDueDate.getTime()));
                            alRowUpdate.add( i );
                            atleastoneUpdated = true;
                        }
                    }
                }
            }

            if ( atleastoneUpdated ) {
                for ( int i = 0; i < dsPrimary.getRowCount(); i++ ) {
                    if ( !alRowUpdate.contains( i ) ) {
                        dsPrimary.setDate( i, "u_theor_duedt", dsBeforeEditImage.getCalendar( i, "u_theor_duedt" ) );
                    }
                }
            }
        }

        info( "Business Rule on Sample method updateAnalysisDueDate END..." );
    }

    /**
     * G-10944 Project Estia
     *
     * @param sdidata
     * @throws SapphireException
     */
    private void updateBatchAnalytical( SDIData sdidata, boolean edit ) throws SapphireException {
        info( "Business Rule on Sample method updateBatchAnalytical START..." );

        DataSet primary = sdidata.getDataset( "primary" );
        primary.sort( "s_sampleid" );
        Logger.logDebug( "SAMPLE", new StringBuffer( "****CUSTOM INFO primary \n" ).append( primary ).toString() );
        StringBuffer sbBatchIds = new StringBuffer();

        if ( edit ) {
            DataSet primaryBefore = getBeforeEditImage().getDataset( "primary" );


            if ( primary.isValidColumn( "samplestatus" ) || primary.isValidColumn( "batchid" ) || primary.isValidColumn( "u_sample_leadtime" ) ) {

                for ( int i = 0; i < primary.getRowCount(); i++ ) {
                    if ( primary.getValue( i, "samplestatus", "" ).equals( "Cancelled" ) && !primaryBefore.getValue( i, "samplestatus", "" ).equals( "Cancelled" )
                            && !primary.getValue( i, "batchid", primaryBefore.getValue( i, "batchid", "" ) ).equals( "" ) ) {
                        if ( sbBatchIds.length() > 0 ) {
                            sbBatchIds.append( ";" );
                        }
                        sbBatchIds.append( primary.getValue( i, "batchid", primaryBefore.getValue( i, "batchid", "" ) ) );
                    }
                    else if ( hasPrimaryValueChanged( primary, i, "batchid" ) ) {
                        if ( !primary.getValue( i, "batchid", "" ).equals( "" ) ) {
                            if ( sbBatchIds.length() > 0 ) {
                                sbBatchIds.append( ";" );
                            }
                            sbBatchIds.append( primary.getValue( i, "batchid", "" ) );
                        }
                        if ( !primaryBefore.getValue( i, "batchid", "" ).equals( "" ) ) {
                            if ( sbBatchIds.length() > 0 ) {
                                sbBatchIds.append( ";" );
                            }
                            sbBatchIds.append( primaryBefore.getValue( i, "batchid", "" ) );
                        }
                    }
                    else if ( hasPrimaryValueChanged( primary, i, "u_sample_leadtime" ) && !primary.getValue( i, "batchid", primaryBefore.getValue( i, "batchid", "" ) ).equals( "" ) ) {
                        if ( sbBatchIds.length() > 0 ) {
                            sbBatchIds.append( ";" );
                        }
                        sbBatchIds.append( primary.getValue( i, "batchid", primaryBefore.getValue( i, "batchid", "" ) ) );
                    }
                }
            }
        }
        else {
            if ( primary.isValidColumn( "batchid" ) ) {

                for ( int i = 0; i < primary.getRowCount(); i++ ) {
                    if ( !primary.getValue( i, "batchid", "" ).equals( "" ) ) {
                        if ( sbBatchIds.length() > 0 ) {
                            sbBatchIds.append( ";" );
                        }
                        sbBatchIds.append( primary.getValue( i, "batchid", "" ) );
                    }
                }
            }
        }

        if ( sbBatchIds.length() > 0 ) {
            String[] sDistinctBatchIds = StringUtil.split( OpalUtil.getUniqueValues( sbBatchIds.toString(), ";" ), ";" );
            StringBuffer sbSQL;
            for ( int i = 0; i < sDistinctBatchIds.length; i++ ) {
                sbSQL = new StringBuffer();
                sbSQL.append( "select max(s.u_sample_leadtime) u_sample_leadtime FROM s_sample s " );
                sbSQL.append( "where batchid='" ).append( sDistinctBatchIds[i] ).append( "' and s.u_sample_leadtime is not null and s.samplestatus != 'Cancelled' " );
                DataSet dsSampleLeadTime = this.getQueryProcessor().getSqlDataSet( sbSQL.toString() );

                if ( !dsSampleLeadTime.getValue( 0, "u_sample_leadtime", "" ).equals( "" ) ) {
                    if ( checkUsageDecision( sDistinctBatchIds[i] ) ) {
                        PropertyList pl = new PropertyList();
                        pl.setProperty( "sdcid", "Batch" );
                        pl.setProperty( "keyid1", sDistinctBatchIds[i] );
                        pl.setProperty( "u_batch_analytical_leaddt", dsSampleLeadTime.getValue( 0, "u_sample_leadtime" ) );
                        this.getActionProcessor().processAction( "EditSDI", "1", pl );
                    }
                }
            }
        }
        info( "Business Rule on Sample method updateBatchAnalytical END..." );
    }

    /**
     * G-10944 Project Estia
     *
     * @param sdidata
     * @throws SapphireException
     */
    private void updatePalletAnalytical( SDIData sdidata, boolean edit ) throws SapphireException {
        info( "Business Rule on Sample method updatePalletAnalytical START..." );

        DataSet primary = sdidata.getDataset( "primary" );
        primary.sort( "s_sampleid" );
        //primaryBefore.sort("s_sampleid");
        primary.showData();
        StringBuffer sbPalletsIds = new StringBuffer();
        if ( edit ) {
            DataSet primaryBefore = getBeforeEditImage().getDataset( "primary" );

            if ( primary.isValidColumn( "samplestatus" ) || primary.isValidColumn( "u_palletid" ) || primary.isValidColumn( "u_sample_leadtime" ) ) {
                for ( int i = 0; i < primary.getRowCount(); i++ ) {
                    if ( primary.getValue( i, "samplestatus", "" ).equals( "Cancelled" ) && !primaryBefore.getValue( i, "samplestatus", "" ).equals( "Cancelled" ) ) {
                        if ( sbPalletsIds.length() > 0 ) {
                            sbPalletsIds.append( ";" );
                        }
                        sbPalletsIds.append( primary.getValue( i, "u_palletid", primaryBefore.getValue( i, "batchid", "" ) ) );
                    }
                    else if ( hasPrimaryValueChanged( primary, i, "u_palletid" ) ) {
                        if ( !primary.getValue( i, "u_palletid", "" ).equals( "" ) ) {
                            if ( sbPalletsIds.length() > 0 ) {
                                sbPalletsIds.append( ";" );
                            }
                            sbPalletsIds.append( primary.getValue( i, "u_palletid", "" ) );
                        }
                        if ( !primaryBefore.getValue( i, "u_palletid", "" ).equals( "" ) ) {
                            if ( sbPalletsIds.length() > 0 ) {
                                sbPalletsIds.append( ";" );
                            }
                            sbPalletsIds.append( primaryBefore.getValue( i, "u_palletid", "" ) );
                        }
                    }
                    else if ( hasPrimaryValueChanged( primary, i, "u_sample_leadtime" ) && !primary.getValue( i, "u_palletid", primaryBefore.getValue( i, "u_palletid", "" ) ).equals( "" ) ) {
                        if ( sbPalletsIds.length() > 0 ) {
                            sbPalletsIds.append( ";" );
                        }
                        sbPalletsIds.append( primary.getValue( i, "u_palletid", primaryBefore.getValue( i, "u_palletid", "" ) ) );
                    }
                }
            }
        }
        else {
            if ( primary.isValidColumn( "u_palletid" ) ) {
                for ( int i = 0; i < primary.getRowCount(); i++ ) {
                    if ( !primary.getValue( i, "u_palletid", "" ).equals( "" ) ) {
                        if ( sbPalletsIds.length() > 0 ) {
                            sbPalletsIds.append( ";" );
                        }
                        sbPalletsIds.append( primary.getValue( i, "u_palletid", "" ) );
                    }
                }
            }
        }
        if ( sbPalletsIds.length() > 0 ) {
            String[] sDistinctPalletIds = StringUtil.split( OpalUtil.getUniqueValues( sbPalletsIds.toString(), ";" ), ";" );
            StringBuffer sbSQL;
            for ( int i = 0; i < sDistinctPalletIds.length; i++ ) {
                sbSQL = new StringBuffer();
                sbSQL.append( "SELECT max(s.u_sample_leadtime) u_sample_leadtime FROM s_sample s " );
                sbSQL.append( "WHERE u_palletid='" ).append( sDistinctPalletIds[i] ).append( "' " );
                sbSQL.append( "AND s.u_sample_leadtime is not null AND s.samplestatus != 'Cancelled' " );
                DataSet dsSampleLeadTime = this.getQueryProcessor().getSqlDataSet( sbSQL.toString() );

                if ( dsSampleLeadTime.getRowCount() > 0 ) {
                    PropertyList pl = new PropertyList();
                    pl.setProperty( "sdcid", "Pallet" );
                    pl.setProperty( "keyid1", sDistinctPalletIds[i] );
                    pl.setProperty( "pallet_analytical_leaddt", dsSampleLeadTime.getValue( 0, "u_sample_leadtime" ) );
                    this.getActionProcessor().processAction( "EditSDI", "1", pl );
                }

            }
        }
        info( "Business Rule on Sample method updatePalletAnalytical END..." );

    }

    private boolean checkUsageDecision( String batchid ) {
        String sql = "select u_decision_date from s_batch where s_batchid='" + batchid + "'";
        DataSet dsSql = this.getQueryProcessor().getSqlDataSet( sql );

        String usagedescision = dsSql.getValue( 0, "u_decision_date", "" );

        return usagedescision.equals( "" );
    }

    /**
     * Evol UTRECHT When a sample is cancelled then clear location
     *
     * @param sdidata
     * @throws ActionException
     */
    private void clearLocation( SDIData sdidata ) throws ActionException {

        Logger.logInfo( this.getClass().getSimpleName(), "Method clearLocation START" );

        DataSet dsPrimary = sdidata.getDataset( "primary" );
        DataSet dsPrimaryBefore = getBeforeEditImage().getDataset( "primary" );

        if ( dsPrimary.getRowCount() > 0 ) {
            if ( dsPrimary.isValidColumn( "u_cali_status" ) ) {
                dsPrimary.sort( "s_sampleid" );
                dsPrimaryBefore.sort( "s_sampleid" );
                StringBuilder sbSampleCancelled = new StringBuilder();
                for ( int i = 0; i < dsPrimary.getRowCount(); i++ ) {
                    if ( !dsPrimary.getValue( i, "u_cali_status", "" ).equals( dsPrimaryBefore.getValue( i, "u_cali_status", "" ) )
                            && ( dsPrimary.getValue( i, "u_cali_status", "" ).equals( "Used" ) || dsPrimary.getValue( i, "u_cali_status", "" ).equals( "Disposed" ) ) ) {
                        sbSampleCancelled.append( ";" ).append( dsPrimary.getValue( i, "s_sampleid", "" ) );
                    }
                }

                if ( sbSampleCancelled.length() > 0 ) {
                    sbSampleCancelled = new StringBuilder( sbSampleCancelled.substring( 1 ) );

                    String sActionName = "ClearLocation";
                    ActionBlock ab = new ActionBlock();
                    ab.setAction( sActionName, "ClearLocation", "1" );
                    ab.setActionProperty( sActionName, "keyid1", sbSampleCancelled.toString() );
                    this.getActionProcessor().processActionBlock( ab );
                }
            }
        }

        Logger.logInfo( this.getClass().getSimpleName(), "Method clearLocation END" );

    }

    private void updatePalletAnalyticalStatus( SDIData sdidata ) throws ActionException {

        logger.info( "Method updatePalletAnalyticalStatus starts.." );

        DataSet primary = sdidata.getDataset( "primary" );
        DataSet primaryBefore = getBeforeEditImage().getDataset( "primary" );

        String palletAlreadyLinkedToSample = primaryBefore.getColumnValues( "u_palletid", ";" );
        String palletNewlyLinkedToSample = primary.getColumnValues( "u_palletid", ";" );

        primary.sort( "s_sampleid" );
        primaryBefore.sort( "s_sampleid" );

        if ( palletAlreadyLinkedToSample.length() > 0 && primary.isValidColumn( "samplestatus" ) // If
                // status
                // of
                // sample
                // of a
                // pallet
                // is
                // updated
                || palletNewlyLinkedToSample.length() > 0 ) {// If a sample is added to a pallet

            HashSet<String> palletListBefore = new HashSet<String>();
            HashSet<String> palletListNow = new HashSet<String>();
            boolean isValidColumnPalletid = primary.isValidColumn( "u_palletid" );
            for ( int i = 0; i < primary.getRowCount(); i++ ) {
                if ( hasPrimaryValueChanged( primary, i, "samplestatus" ) //&& (primaryBefore.getValue( i, "samplestatus", "" ).equals( "Initial" ) || (primaryBefore.getValue( i, "samplestatus", "" ).equals( "Received" ) ) //modified for bamboo-400
                        || isValidColumnPalletid ) { // modified for BAMBOO-398
                    String sPalletidBefore = primaryBefore.getValue( i, "u_palletid", "" );
                    if ( !sPalletidBefore.equals( "" ) ) palletListBefore.add( sPalletidBefore );

                    String sPalletidNow = "";
                    if ( isValidColumnPalletid ) {
                        sPalletidNow = primaryBefore.getValue( i, "u_palletid", "" );
                        if ( !sPalletidNow.equals( "" ) ) palletListNow.add( sPalletidNow );
                    }

                }

            }

            if ( palletListBefore.size() != 0 || palletListNow.size() != 0 ) {

                PalletObject pallet = new PalletObject( getActionProcessor(), this.getQueryProcessor() );

                String sBeforePalletList = "";
                String sNowPalletList = "";
                String sFullPalletList = "";
                if ( palletListBefore.size() != 0 ) {
                    sBeforePalletList = OpalUtil.toDelimitedString( palletListBefore, ";" );
                }
                if ( palletListNow.size() != 0 ) sNowPalletList = OpalUtil.toDelimitedString( palletListNow, ";" );

                sFullPalletList = StringUtil.concat( sBeforePalletList, ";", sNowPalletList );
                sFullPalletList = OpalUtil.getUniqueValues( sFullPalletList, ";" );

                logger.info( "Pallet list :" + sFullPalletList );

                if ( !sFullPalletList.equals( "" ) ) pallet.manageAnalyticalstatus( sFullPalletList );
            }
        }
        logger.info( "Method updatePalletAnalyticalStatus ends.." );
    }


    private void updateBatchStatus( SDIData sdidata, boolean edit ) throws ActionException {
        info( "Business Rule on Sample method updateBatchStatus START..." );

        DataSet primary = sdidata.getDataset( "primary" );
        primary.sort( "s_sampleid" );
        HashSet<String> batchList = new HashSet<String>();

        HashSet<String> batchListToInitialSample = new HashSet<String>();

        DataSet primaryBefore = new DataSet();

        if ( edit ) {
            primaryBefore = getBeforeEditImage().getDataset( "primary" );
            primaryBefore.sort( "s_sampleid" );

            for ( int i = 0; i < primary.getRowCount(); i++ ) {

                String batchid = primaryBefore.getValue( i, "batchid", "" );

                if ( hasPrimaryValueChanged( primary, i, "samplestatus" ) && !primary.getValue( i, "samplestatus", "" ).equals( "Cancelled" ) && batchid.length() > 0 ) {
                    batchList.add( batchid );
                }
            }
        }
        else {
            for ( int i = 0; i < primary.getRowCount(); i++ ) {
                String batchid = primary.getValue( i, "batchid", "" );
                if ( !primary.getValue( i, "samplestatus", "" ).equals( "Cancelled" ) && batchid.length() > 0 ) {
                    batchList.add( batchid );
                }
                //Mantis 26813
                if ( ( primary.getValue( i, "samplestatus", "" ).equals( "Initial" ) || primary.getValue( i, "samplestatus", "" ).equals( "Received" ) ) && batchid.length() > 0 ) {
                    batchListToInitialSample.add( batchid );
                }

            }
        }


        if ( batchList.size() != 0 ) {

            String batchid = OpalUtil.toDelimitedString( batchList, "','" );
            DataSet dsBatchInfo =
                    this.getQueryProcessor().getSqlDataSet( new StringBuilder(
                            "SELECT b.s_batchid AS batchid, b.batchstatus AS batchstatus, b.u_conformity AS conformity, s.s_sampleid AS sampleid, s.samplestatus AS samplestatus, " ).append(
                            "b.u_workorderid, b.u_productionstage AS productionstage " ).append( "FROM s_batch b, s_sample s " ).append( "WHERE b.s_batchid IN ('" ).append(
                            batchid ).append( "') " ).append( "AND b.s_batchid = s.batchid " ).append( "AND b.batchstatus <> 'C' " ).toString() );
            Logger.logInfo( "Sample", "RULES SAMPLE dsBatchInfo" );
            dsBatchInfo.showData();
            for ( String sBatchId : batchList ) {

                HashMap<String, String> hmFilter = new HashMap<String, String>();
                hmFilter.put( "batchid", sBatchId );
                DataSet dsBatchSample = dsBatchInfo.getFilteredDataSet( hmFilter );

                hmFilter.put( "samplestatus", "Received" );
                DataSet dsBatchSampleReceived = dsBatchSample.getFilteredDataSet( hmFilter );
                hmFilter.put( "samplestatus", "InProgress" );
                DataSet dsBatchSampleInProgress = dsBatchSample.getFilteredDataSet( hmFilter );
                hmFilter.put( "samplestatus", "Completed" );
                DataSet dsBatchSampleCompleted = dsBatchSample.getFilteredDataSet( hmFilter );
                hmFilter.put( "samplestatus", "Closed" );
                DataSet dsBatchSampleClosed = dsBatchSample.getFilteredDataSet( hmFilter );


                Logger.logInfo( "Sample", "RULES SAMPLE dsBatchSampleReceived " + dsBatchSampleReceived.getRowCount() );
                Logger.logInfo( "Sample", "RULES SAMPLE dsBatchSampleInProgress " + dsBatchSampleInProgress.getRowCount() );
                Logger.logInfo( "Sample", "RULES SAMPLE dsBatchSampleCompleted " + dsBatchSampleCompleted.getRowCount() );
                Logger.logInfo( "Sample", "RULES SAMPLE dsBatchSampleClosed " + dsBatchSampleClosed.getRowCount() );
                Logger.logInfo( "Sample", "RULES SAMPLE dsBatchSample " + dsBatchSample.getRowCount() );
                Logger.logInfo( "Sample", "RULES SAMPLE dsBatchSample batchstatus " + dsBatchSample.getValue( 0, "batchstatus", "" ) );
                if ( ( ( dsBatchSampleInProgress.getRowCount() + dsBatchSampleReceived.getRowCount() > 0 )
                        || ( dsBatchSampleCompleted.getRowCount() + dsBatchSampleClosed.getRowCount() > 0 && dsBatchSampleCompleted.getRowCount() + dsBatchSampleClosed.getRowCount() < dsBatchSample.getRowCount() ) )
                        && dsBatchSample.getValue( 0, "batchstatus", "" ).equals( "O" ) ) {
                    ActionBlock ab = new ActionBlock();
                    ab.setAction( "editBatch", "EditSDI", "1" );
                    ab.setActionProperty( "editBatch", "sdcid", "Batch" );
                    ab.setActionProperty( "editBatch", "keyid1", sBatchId );
                    ab.setActionProperty( "editBatch", "batchstatus", "IP" );
                    ap.processActionBlock( ab );
                }
            }
        }

        //Mantis 26813
        if ( !edit && batchListToInitialSample.size() != 0 ) {
            updateBatchStatusToInProgress( batchListToInitialSample );
        }
        info( "Business Rule on Sample method updateBatchStatus END..." );
    }

    /*Method created for Mantis 26813*/
    private void updateBatchStatusToInProgress( HashSet<String> batchListToInitialSample ) throws ActionException {
        info( "Business Rule on Sample method updateBatchStatusToInProgress START..." );

        String batchid = OpalUtil.toDelimitedString( batchListToInitialSample, "','" );

        DataSet dsBatchInfo =
                this.getQueryProcessor().getSqlDataSet( new StringBuilder(
                        "SELECT b.s_batchid AS batchid, b.batchstatus AS batchstatus " )
                        .append( "FROM s_batch b " ).append( "WHERE b.s_batchid IN ('" ).append(
                                batchid ).append( "') " ).append( "AND b.batchstatus = 'AD' " ).toString() );
        Logger.logInfo( "Sample", "RULES SAMPLE dsBatchInfo" );
        dsBatchInfo.showData();

        Logger.logInfo( "Sample", "RULES SAMPLE dsBatchInfo" );
        if ( dsBatchInfo.getRowCount() > 0 ) {
            PropertyList pl = new PropertyList();
            pl.setProperty( "sdcid", "Batch" );
            pl.setProperty( "keyid1", dsBatchInfo.getColumnValues( "batchid", ";" ) );
            pl.setProperty( "batchstatus", "IP" );
            getActionProcessor().processAction( "EditSDI", "1", pl );
        }
        Logger.logInfo( "Method updateBatchStatusToInProgress END" );

    }

    private void updateRequestStatus( SDIData sdidata ) throws ActionException {

        DataSet primary = sdidata.getDataset( "primary" );
        DataSet primaryBefore = getBeforeEditImage().getDataset( "primary" );

        HashSet<String> requestList = new HashSet<String>();

        for ( int i = 0; i < primary.getRowCount(); i++ ) {
            String requestid = primaryBefore.getValue( i, "requestid", "" );
            if ( hasPrimaryValueChanged( primary, i, "samplestatus" ) && !primary.getValue( i, "samplestatus", "" ).equals( "Cancelled" )
                    && requestid.length() > 0 ) {
                requestList.add( requestid );
            }
        }

        if ( requestList.size() != 0 ) {
            info( "Update request status" );

            String requestsId = OpalUtil.toDelimitedString( requestList, "','" );

            DataSet dsRequestInfo =
                    this.getQueryProcessor().getSqlDataSet( new StringBuilder(
                            "SELECT r.s_requestid AS requestid, r.requeststatus AS requeststatus, s.s_sampleid AS sampleid, s.samplestatus AS samplestatus " ).append(
                            "FROM s_request r, s_sample s " ).append( "WHERE r.s_requestid IN ('" ).append( requestsId ).append( "') " ).append(
                            "AND r.s_requestid = s.requestid " ).toString() );

            for ( String sRequestId : requestList ) {

                HashMap<String, String> hmFilter = new HashMap<String, String>();
                hmFilter.put( "requestid", sRequestId );
                DataSet dsRequestSample = dsRequestInfo.getFilteredDataSet( hmFilter );

                info( "Update request status DataSet dsRequestSample:" );
                dsRequestSample.showData();

                hmFilter.put( "samplestatus", "Completed" );
                DataSet dsRequestSampleCompleted = dsRequestSample.getFilteredDataSet( hmFilter );
                hmFilter.put( "samplestatus", "Cancelled" );
                DataSet dsRequestSampleCancelled = dsRequestSample.getFilteredDataSet( hmFilter );
                hmFilter.put( "samplestatus", "Closed" );
                DataSet dsRequestSampleClosed = dsRequestSample.getFilteredDataSet( hmFilter );
                hmFilter.put( "samplestatus", "Reviewed" );
                DataSet dsRequestSampleReviewed = dsRequestSample.getFilteredDataSet( hmFilter );

                // modification du If pour le ticket FR2180
                if ( ( dsRequestSampleCompleted.getRowCount() + dsRequestSampleCancelled.getRowCount() + dsRequestSampleClosed.getRowCount()
                        + dsRequestSampleReviewed.getRowCount() == dsRequestSample.getRowCount() )
                        && ( dsRequestSample.getString( 0, "requeststatus", "" ).equals( "Initial" )
                        || dsRequestSample.getString( 0, "requeststatus", "" ).equals( "Confirmed" )
                        || dsRequestSample.getString( 0, "requeststatus", "" ).equals( "InProgress" ) || dsRequestSample.getString( 0, "requeststatus", "" ).equals(
                        "Completed" ) ) ) {

                    info( "Update request status somme:" + dsRequestSampleCompleted.getRowCount() + dsRequestSampleCancelled.getRowCount()
                            + dsRequestSampleClosed.getRowCount() + dsRequestSampleReviewed.getRowCount() );
                    // All samples linked to the request are completed, closed, cancelled or reviewed
                    if ( !dsRequestSample.getString( 0, "requeststatus", "" ).equals( "Completed" )
                            && !dsRequestSample.getString( 0, "requeststatus", "" ).equals( "Closed" ) ) {
                        ActionBlock ab = new ActionBlock();
                        ab.setAction( "editRequestStatus", "EditSDI", "1" );
                        ab.setActionProperty( "editRequestStatus", "sdcid", "Request" );
                        ab.setActionProperty( "editRequestStatus", "keyid1", sRequestId );
                        ab.setActionProperty( "editRequestStatus", "requeststatus", "Completed" );
                        ab.setActionProperty( "editRequestStatus", "u_completed_date", "N" );
                        if ( !connectionInfo.getSysuserId().equalsIgnoreCase( "(System)" ) ) {
                            ab.setActionProperty( "editRequestStatus", "u_completed_by", connectionInfo.getSysuserId() );
                        }
                        ap.processActionBlock( ab );
                    }
                }
                else if ( dsRequestSample.getString( 0, "requeststatus", "" ).equals( "Completed" ) ) {

                    info( "Update request status retour:" );
                    // One of sample linked to the request is not completed, closed or cancelled
                    ActionBlock ab = new ActionBlock();
                    ab.setAction( "editRequestStatus", "EditSDI", "1" );
                    ab.setActionProperty( "editRequestStatus", "sdcid", "Request" );
                    ab.setActionProperty( "editRequestStatus", "keyid1", sRequestId );
                    ab.setActionProperty( "editRequestStatus", "requeststatus", "InProgress" );
                    ab.setActionProperty( "editRequestStatus", "u_completed_date", sapphire.action.BaseAction.NULL );
                    ab.setActionProperty( "editRequestStatus", "u_completed_by", sapphire.action.BaseAction.NULL );
                    ap.processActionBlock( ab );
                }

            }

        }
    }

    // PRE ADDDATASET BUSINESS RULE
    // Update departmentid at DataSet Level

    private void updateSamplesFields( SDIData sdidata ) throws SapphireException {

        DataSet primary = sdidata.getDataset( "primary" );
        DataSet primaryBefore = getBeforeEditImage().getDataset( "primary" );

        for ( int i = 0; i < primary.getRowCount(); i++ ) {

            String sNewSampleStatus = primary.getString( i, "samplestatus", "" );
            String sOldSampleStatus = primaryBefore.getString( i, "samplestatus", "" );

            if ( hasPrimaryValueChanged( primary, i, "samplestatus" ) ) {

                if ( sNewSampleStatus.equals( "Cancelled" ) ) {
                    continue;
                }

                if ( sNewSampleStatus.equalsIgnoreCase( "InProgress" ) && sOldSampleStatus.equalsIgnoreCase( "Completed" ) ) {
                    if ( !primary.isValidColumn( "completedt" ) ) {
                        primary.addColumn( "completedt", DataSet.DATE );
                    }
                    if ( !primary.isValidColumn( "u_completed_by" ) ) {
                        primary.addColumn( "u_completed_by", DataSet.STRING );
                    }
                    primary.setDate( i, "completedt", sapphire.action.BaseAction.NULL );
                    primary.setString( i, "u_completed_by", sapphire.action.BaseAction.NULL );
                }
                if ( sNewSampleStatus.equalsIgnoreCase( "InProgress" ) && sOldSampleStatus.equalsIgnoreCase( "Reviewed" ) ) {
                    if ( !primary.isValidColumn( "completedt" ) ) {
                        primary.addColumn( "completedt", DataSet.DATE );
                    }
                    if ( !primary.isValidColumn( "u_completed_by" ) ) {
                        primary.addColumn( "u_completed_by", DataSet.STRING );
                    }
                    primary.setDate( i, "completedt", sapphire.action.BaseAction.NULL );
                    primary.setString( i, "u_completed_by", sapphire.action.BaseAction.NULL );

                    if ( !primary.isValidColumn( "revieweddt" ) ) {
                        primary.addColumn( "revieweddt", DataSet.DATE );
                    }
                    if ( !primary.isValidColumn( "reviewedby" ) ) {
                        primary.addColumn( "reviewedby", DataSet.STRING );
                    }
                    primary.setDate( i, "revieweddt", sapphire.action.BaseAction.NULL );
                    primary.setString( i, "reviewedby", sapphire.action.BaseAction.NULL );

                }
            }
        }


    }

    @Override
    public void preAddDataSet( SDIData sdidata, PropertyList actionProps ) throws SapphireException {

        info( "Business Rule preAddDataSet on Sample START..." );

        // Set the field Department to the defaul department linked to the analysis assigned

        ap = getActionProcessor();

        DataSet dsPrimary = sdidata.getDataset( "dataset" );
        Logger.logDebug( "primary DataSet inputting rule : ".concat( dsPrimary.toString() ) );

        // Update u_printed flag
        DataSet dsPrimaryDataItem = sdidata.getDataset( "dataitem" );
        Logger.logDebug( "primary DataItem inputting rule : ".concat( dsPrimaryDataItem.toString() ) );

        if ( !dsPrimaryDataItem.equals( null ) ) {

            if ( !dsPrimaryDataItem.isValidColumn( "releasedflag" ) ) {
                dsPrimaryDataItem.addColumn( "releasedflag", DataSet.STRING );
                dsPrimaryDataItem.setString( -1, "releasedflag", "N" );
            }
            else if ( !dsPrimaryDataItem.getString( 0, "releasedflag", "" ).equals( "N" ) || !dsPrimaryDataItem.getString( 0, "releasedflag", "" ).equals( "Y" ) ) {
                dsPrimaryDataItem.setString( -1, "releasedflag", "N" );
            }
        }

        if ( !dsPrimaryDataItem.isValidColumn( "u_printed" ) ) {
            dsPrimaryDataItem.addColumn( "u_printed", DataSet.STRING );
            for ( int i = 0; i < dsPrimaryDataItem.getRowCount(); i++ )
                if ( !dsPrimaryDataItem.getString( i, "paramtype", "" ).equals( "Standard" ) ) {
                    dsPrimaryDataItem.setString( i, "u_printed", "Y" );
                }
        }

        /**
         * ------------------------------------------------------
         *  The COFRAC information of the parameters must be copied in the field "COFRAC ?" at result level
         * ------------------------------------------------------
         *  Add by smojemmi.
         */

        dsPrimaryDataItem.addColumn( "u_cofrac", DataSet.STRING );
        for ( int i = 0; i < dsPrimaryDataItem.getRowCount(); i++ ) {

            String sParamlistid = dsPrimaryDataItem.getValue( i, "paramlistid", "" );
            String sParamlistversionid = dsPrimaryDataItem.getValue( i, "paramlistversionid", "" );
            String sVariantid = dsPrimaryDataItem.getValue( i, "variantid", "" );
            String sParamid = dsPrimaryDataItem.getValue( i, "paramid", "" );
            String sParamtype = dsPrimaryDataItem.getValue( i, "paramtype", "" );

            StringBuilder sbParamlistitem = new StringBuilder();
            sbParamlistitem.append( "SELECT u_cofrac " );
            sbParamlistitem.append( "FROM paramlistitem " );
            sbParamlistitem.append( "WHERE PARAMLISTID     ='" );
            sbParamlistitem.append( sParamlistid ).append( "' " );
            sbParamlistitem.append( "AND PARAMLISTVERSIONID='" );
            sbParamlistitem.append( sParamlistversionid ).append( "' " );
            sbParamlistitem.append( "AND VARIANTID         ='" );
            sbParamlistitem.append( sVariantid ).append( "' " );

            sbParamlistitem.append( "AND paramid         ='" );
            sbParamlistitem.append( sParamid ).append( "' " );
            sbParamlistitem.append( "AND paramtype         ='" );
            sbParamlistitem.append( sParamtype ).append( "' " );

            DataSet dsParamlistitem = this.getQueryProcessor().getSqlDataSet( sbParamlistitem.toString() );

            String sCofrac = dsParamlistitem.getValue( 0, "u_cofrac", "" );

            dsPrimaryDataItem.setString( i, "u_cofrac", sCofrac );


        }

        //end

        /**
         * ------------------------------------------------------
         *  The u_qcshipmentflag information of the parameters or control plan must be copied in the field "u_qcshipmentflag ?" at sdidata level
         * ------------------------------------------------------
         *  Add by souravd. jira BAMBOO-48
         */
        if ( !dsPrimary.equals( null ) && dsPrimary.getRowCount() > 0 ) {
            Logger.logInfo( "Starting Check data for u_qcshipmentflag " );


            if ( dsPrimary.getRowCount() > 0 ) {
                if ( !dsPrimary.isValidColumn( "u_qcshipmentflag" ) ) {
                    dsPrimary.addColumn( "u_qcshipmentflag", DataSet.STRING );
                }
                for ( int k = 0; k < dsPrimary.size(); k++ ) {

                    String qcshipmentflag = dsPrimary.getValue( k, "u_qcshipmentflag", "" );

                    if ( qcshipmentflag.equalsIgnoreCase( "" ) ) {

                        String pparamid = dsPrimary.getValue( k, "PARAMLISTID" );
                        String pVersion = dsPrimary.getValue( k, "PARAMLISTVERSIONID" );
                        String pVarient = dsPrimary.getValue( k, "VARIANTID" );

                        StringBuffer sbSQL = new StringBuffer();
                        sbSQL.append( "SELECT u_qcshipmentflag FROM paramlist " );
                        sbSQL.append( "WHERE paramlistid='" ).append( pparamid ).append( "' and " );
                        sbSQL.append( "paramlistversionid='" ).append( pVersion ).append( "' and " );
                        sbSQL.append( "variantid='" ).append( pVarient ).append( "' " );
                        DataSet dsGetControlPlanDetails = this.getQueryProcessor().getSqlDataSet( sbSQL.toString() );
                        dsGetControlPlanDetails.showData();
                        String qcFlag = dsGetControlPlanDetails.getValue( 0, "U_QCSHIPMENTFLAG", "" );
                        Logger.logInfo( "qcFlag is : " + qcFlag );
                        dsPrimary.setString( k, "u_qcshipmentflag", qcFlag );
                        Logger.logInfo( "Add u_qcshipmentflag in dsPrimaryDataSet " );
                        dsPrimary.showData();

                    }
                }
            }

        }
        // End here BAMBOO-48


        for ( int i = 0; i < dsPrimary.getRowCount(); i++ ) {

            String keyid1 = dsPrimary.getValue( i, "keyid1", "" );
            String paramlistid = dsPrimary.getValue( i, "paramlistid", "" );
            String paramlistversionid = dsPrimary.getValue( i, "paramlistversionid", "" );
            String variantid = dsPrimary.getValue( i, "variantid", "" );

            if ( dsPrimary.getString( i, "u_departmentid", "" ).equals( "" ) ) {


                DataSet dsEventRequest =
                        this.getQueryProcessor().getSqlDataSet( new StringBuilder( "select u_eventid ,requestid from s_sample where s_sampleid = '" ).append( keyid1 ).append( "' " ).toString() );
                dsEventRequest.showData();
                String event = dsEventRequest.getString( 0, "u_eventid", "%EMPTY%" );
                String request = dsEventRequest.getString( 0, "requestid", "%EMPTY%" );

                if ( event.equals( "%EMPTY%" ) && !request.equals( "%EMPTY%" ) ) {

                    info( "***** Case where sampe is linked only to a request " );

                    DataSet dsDefaultLabo =
                            this.getQueryProcessor().getSqlDataSet( new StringBuilder( "SELECT departmentid  " )
                                    .append( "FROM u_cbudept dept JOIN s_request rq ON dept.cbu = rq.u_requester_site " )
                                    .append( "WHERE rq.s_requestid  = '" ).append( request ).append( "' " )
                                    .append( "AND dept.u_sdcid = 'ParamList' " )
                                    .append( "AND dept.u_keyid1 = '" ).append( paramlistid ).append( "' " )
                                    .append( "AND dept.u_keyid2 = '" ).append( paramlistversionid ).append( "' " )
                                    .append( "AND dept.u_keyid3 = '" ).append( variantid ).append( "' " )
                                    .append( "ORDER BY dept.usersequence " ).toString() );
                    if ( dsDefaultLabo.getRowCount() != 0 ) {
                        dsPrimary.setString( i, "u_departmentid", dsDefaultLabo.getValue( 0, "departmentid", "" ) );
                    }
                }
                else if ( !event.equals( "%EMPTY%" ) ) {
                    info( "***** Case where sampe is linked to an event " );

                    DataSet dsSamplePoint =
                            this.getQueryProcessor().getSqlDataSet( new StringBuilder( "select samplepointid from u_event where u_eventid ='" ).append( event ).append( "' " ).toString() );
                    dsSamplePoint.showData();
                    DataSet dsSite =
                            this.getQueryProcessor().getSqlDataSet( new StringBuilder( "select securitydepartment from s_samplepoint " + "where s_samplepointid = '" ).append(
                                    dsSamplePoint.getString( 0, "samplepointid" ) ).append( "' " ).toString() );
                    dsSite.showData();
                    DataSet dsDefaultLabo =
                            this.getQueryProcessor().getSqlDataSet( new StringBuilder( "SELECT departmentid " ).append( "FROM u_cbudept " ).append( "WHERE u_sdcid = 'ParamList' " ).append(
                                            "AND u_keyid1 = '" ).append( paramlistid ).append( "' " ).append( "AND u_keyid2 = '" ).append( paramlistversionid ).append( "' " ).append(
                                            "AND u_keyid3 = '" ).append( variantid ).append( "' " ).append( "AND cbu = '" ).append( dsSite.getString( 0, "securitydepartment", "" ) ).append( "' " )
                                    .toString() );
                    dsDefaultLabo.showData();
                    if ( dsDefaultLabo.getRowCount() != 0 ) {
                        dsPrimary.setString( i, "u_departmentid", dsDefaultLabo.getValue( 0, "departmentid", "" ) );
                    }
                }
                else {

                    info( "***** Other Case " );
                    DataSet dsDefaultLabo =
                            this.getQueryProcessor().getSqlDataSet( new StringBuilder( "SELECT departmentid " ).append( "FROM u_cbudept " ).append( "WHERE u_sdcid = 'ParamList' " ).append(
                                    "AND u_keyid1 = '" ).append( paramlistid ).append( "' " ).append( "AND u_keyid2 = '" ).append( paramlistversionid ).append( "' " ).append(
                                    "AND u_keyid3 = '" ).append( variantid ).append( "' " ).toString() );
                    dsDefaultLabo.showData();
                    if ( dsDefaultLabo.getRowCount() == 1 ) {
                        dsPrimary.setString( i, "u_departmentid", dsDefaultLabo.getValue( 0, "departmentid", "" ) );
                    }
                }

            }


            // G-10944 Project Estia

            DataSet dsSampleDt =
                    this.getQueryProcessor().getSqlDataSet( new StringBuilder( "select receiveddt, collectiondt from s_sample where s_sampleid = '" ).append( keyid1 ).append( "' " ).toString() );
            dsSampleDt.showData();

            Calendar receiveddt = dsSampleDt.getCalendar( 0, "receiveddt" );

            Calendar collectiondt = dsSampleDt.getCalendar( 0, "collectiondt" );


            DataSet dsParamList =
                    this.getQueryProcessor().getSqlDataSet( new StringBuilder( "select u_analysis_lead_time from paramlist where paramlistid = '" ).append( paramlistid ).append( "' and paramlistversionid= '" ).append( paramlistversionid ).append( "' and variantid='" ).append( variantid ).append( "' " ).toString() );
            dsParamList.showData();
            int u_analysis_lead_time = dsParamList.getInt( 0, "u_analysis_lead_time", 0 );

            String dt = "";
            if ( u_analysis_lead_time != 0 ) {
                if ( receiveddt != null ) {

                    receiveddt.add( Calendar.DATE, u_analysis_lead_time );  // number of days to add

                    dsPrimary.setDate( i, "u_analysis_due_date", receiveddt );
                }
                else if ( collectiondt != null ) {

                    collectiondt.add( Calendar.DATE, u_analysis_lead_time );  // number of days to add

                    dsPrimary.setDate( i, "u_analysis_due_date", collectiondt );
                }
            }
            Logger.logInfo( "Sample Rules", "Date to add:" + dt );
        }

        info( "***** Business Rule preAddDataSet on Sample END" );

    }

    // POST ADD DATASET BUSINESS RULE
    // Update u_printed flag at DataSet level

    /**
     * Update printed flag at DataSet level and change samplestatus into "InProgress" if it was
     * blocked.
     *
     * @throws
     * @throws Exception
     */
    @Override
    public void postAddDataSet( SDIData sdiData, PropertyList actionProps ) throws SapphireException {

        info( "Business Rule postAddDataSet on Sample START..." );
        StringBuffer sbSQL;

        ap = getActionProcessor();
        M18NUtil m18n = new M18NUtil( connectionInfo );
        DataSet dsPrimaryDataSet = sdiData.getDataset( "dataset" );
        Logger.logDebug( "dsPrimaryDataSet inputting rule".concat( dsPrimaryDataSet.toString() ) );
        if ( !dsPrimaryDataSet.equals( null ) && dsPrimaryDataSet.getRowCount() > 0 ) {
            //G-10944 Project Estia
            SimpleDateFormat sdf = new SimpleDateFormat( "dd/MM/yy HH:mm:ss" );

            String[] sDistinctSampleids = StringUtil.split( OpalUtil.getUniqueValues( dsPrimaryDataSet.getColumnValues( "keyid1", ";" ), ";" ), ";" );

            //BAMBOO-372
            StringBuffer sbKeyid1 = new StringBuffer();

            for ( int i = 0; i < sDistinctSampleids.length; i++ ) {
                sbSQL = new StringBuffer();
                sbSQL.append( "SELECT max(u_analysis_due_date) u_analysis_due_date FROM sdidata " );
                sbSQL.append( "WHERE sdcid='Sample' AND keyid1='" ).append( sDistinctSampleids[i] ).append( "' " );
                sbSQL.append( "AND u_analysis_due_date is not null " );
                DataSet dsAnalysisDueDate = this.getQueryProcessor().getSqlDataSet( sbSQL.toString() );

                sbSQL = new StringBuffer();
                sbSQL.append( "select max(pl.u_analysis_lead_time) u_analysis_lead_time " );
                sbSQL.append( "FROM paramlist pl JOIN sdidata sdi ON sdi.sdcid='Sample' AND pl.paramlistid=sdi.paramlistid AND pl.paramlistversionid=sdi.paramlistversionid AND pl.variantid=sdi.variantid " );
                sbSQL.append( "WHERE sdi.sdcid='Sample' and sdi.keyid1='" ).append( sDistinctSampleids[i] ).append( "' " );
                sbSQL.append( "AND sdi.u_relevant='Y' AND sdi.s_datasetstatus !='Cancelled' and pl.u_analysis_lead_time is not null " );
                //String sql2="select max(pl.u_analysis_lead_time) u_analysis_lead_time from paramlist pl, sdidata sdi where pl.paramlistid=sdi.paramlistid and pl.paramlistversionid=sdi.paramlistversionid and sdi.keyid1='"+dsPrimaryDataSet.getValue(i,"keyid1","")+"' and sdi.u_relevant='Y' and sdi.s_datasetstatus !='Cancelled'";
                DataSet dsAnalysisLeadTime = this.getQueryProcessor().getSqlDataSet( sbSQL.toString() );
                Logger.logDebug( "SAMPLE", new StringBuffer( "***CUSTOM INFO dsAnalysisLeadTime \n" ).append( dsAnalysisLeadTime ).toString() );

                String dtDueDate = sapphire.action.BaseAction.NULL;

                Logger.logDebug( "SAMPLE", new StringBuffer( "***CUSTOM INFO dsAnalysisLeadTime \n" ).append( dsAnalysisLeadTime ).toString() );

                Calendar cMaxAnalysisdutdt = null;
                if ( !dsAnalysisDueDate.getValue( 0, "u_analysis_due_date", "" ).equals( "" ) ) {
                    cMaxAnalysisdutdt = dsAnalysisDueDate.getCalendar( 0, "u_analysis_due_date" );

                    dtDueDate = sdf.format( cMaxAnalysisdutdt.getTime() );
                }

                PropertyList pl = new PropertyList();
                pl.setProperty( "sdcid", "Sample" );
                pl.setProperty( "keyid1", sDistinctSampleids[i] );
                if ( cMaxAnalysisdutdt != null ) {
                    pl.setProperty( "u_theor_duedt", m18n.format( cMaxAnalysisdutdt ) );//dtDueDate);
                }
                else {
                    pl.setProperty( "u_theor_duedt", sapphire.action.BaseAction.NULL );//dtDueDate);
                }
                if ( !dsAnalysisLeadTime.getValue( 0, "u_analysis_lead_time", "" ).equals( "" ) ) {
                    pl.setProperty( "u_sample_leadtime", dsAnalysisLeadTime.getValue( 0, "u_analysis_lead_time", "" ) );
                }
                else {
                    pl.setProperty( "u_sample_leadtime", sapphire.action.BaseAction.NULL );
                }
                this.getActionProcessor().processAction( "EditSDI", "1", pl );

                //BAMBOO-372
                if ( i > 0 ) {
                    sbKeyid1.append( "','" );
                }
                sbKeyid1.append( sDistinctSampleids[i] );
            }


            if ( !"Y".equals( actionProps.getProperty( "skippostadddatasetrule" ) ) ) {

                //DataSet dsPrimaryDataSet = sdiData.getDataset("dataset");
                //Logger.logDebug("dsPrimaryDataSet inputting rule".concat(dsPrimaryDataSet.toString()));

                ActionBlock ab = new ActionBlock();

                DataSet dsSampleStatus =
                        this.getQueryProcessor().getSqlDataSet( new StringBuilder( "SELECT s_sampleid AS sampleid, samplestatus AS samplestatus " ).append( "FROM s_sample " ).append(
                                "WHERE s_sampleid IN ('" ).append( dsPrimaryDataSet.getColumnValues( "keyid1", "','" ) ).append( "') " ).toString() );
                info( "dsSampleStatus" );
                dsSampleStatus.showData();

                for ( int i = 0; i < dsSampleStatus.getRowCount(); i++ ) {

                    String sSampleStatus = dsSampleStatus.getString( i, "samplestatus", "" );
                    if ( sSampleStatus.equalsIgnoreCase( "Completed" ) || sSampleStatus.equalsIgnoreCase( "Reviewed" ) || sSampleStatus.equalsIgnoreCase( "Closed" ) ) {
                        String sANESS = new StringBuilder( "editSampleStatus" ).append( i ).toString();
                        ab.setAction( sANESS, "EditSDI", "1" );
                        ab.setActionProperty( sANESS, "sdcid", "Sample" );
                        ab.setActionProperty( sANESS, "keyid1", dsSampleStatus.getString( i, "sampleid", "" ) );
                        ab.setActionProperty( sANESS, "samplestatus", "InProgress" );
                    }

                    Logger.logInfo( "Bloque de Mise a jour de SAMPLING DATE .... Debut" );

                    String sANESS = new StringBuilder( "editSamplingDate" ).append( i ).toString();
                    ab.setAction( sANESS, "EditSDI", "1" );
                    ab.setActionProperty( sANESS, "sdcid", "Sample" );
                    ab.setActionProperty( sANESS, "keyid1", dsSampleStatus.getString( i, "sampleid", "" ) );
                    ab.setActionProperty( sANESS, "u_sampling_dt", "N" );

                    Logger.logInfo( "Bloque de Mise a jour de SAMPLING DATE .... Fin" );

                }

                if ( ab.getActionCount() != 0 ) {
                    ap.processActionBlock( ab );
                }

            }
            else {
                info( "skippostadddatasetrule == 'Y' " );

            }

            //BAMBOO-372 - Update Pallet Analytucal Status if needed
            StringBuilder sbBSQL = new StringBuilder();
            sbBSQL.append( "SELECT DISTINCT batchid, u_palletid " );
            sbBSQL.append( "FROM s_sample WHERE s_sampleid IN ('" ).append( sbKeyid1 ).append( "') AND batchid IS NOT NULL " );
            DataSet dsBatchIds = this.getQueryProcessor().getSqlDataSet( sbBSQL.toString() );
            Logger.logDebug( this.getClass().getSimpleName(), "dsBatchIds :" + dsBatchIds.getRowCount() );
            Logger.logDebug( this.getClass().getSimpleName(), dsBatchIds );
            if ( dsBatchIds.getRowCount() > 0 ) {
                String sPalletIds = dsBatchIds.getColumnValues( "u_palletid", ";" );
                sPalletIds = OpalUtil.getUniqueValues( sPalletIds, ";" );
                if ( !sPalletIds.equals( null ) && !sPalletIds.equals( "" ) ) {
                    PalletObject pallet = new PalletObject( getActionProcessor(), this.getQueryProcessor() );
                    pallet.manageAnalyticalstatus( sPalletIds );
                }

            }


            info( "Business Rule postAddDataSet on Sample END..." );

        }

    }

    public void preEditSDIData( SDIData sdiData, PropertyList actionProps ) throws SapphireException {

        info( "Rule Sample Start (preEditSDIData)..." );

        DataSet dsPrimary = sdiData.getDataset( "dataset" );
        dsPrimary.sort( "keyid1,paramlistid,paramlistversionid,variantid,dataset" );
        DataSet dsBeforePrimary = getBeforeEditImage().getDataset( "dataset" );
        dsPrimary.sort( "keyid1,paramlistid,paramlistversionid,variantid,dataset" );

        //Remove value in column s_qcbatchid and s_qcbatchitem when remeasure (Issue LV: I000079146)
        if ( !actionProps.getProperty( "s_remeasureinstance", "" ).equals( "" ) ) {
            remeasureQCBatchRemoveAndUpdateReleasedFlag( dsPrimary, dsBeforePrimary );
        }


        //mantis 29017. We use only the first column of DataSet because when we do a remesure all SDI of DataSet are there flag to Y and before to empty Value
        if ( dsPrimary.isValidColumn( "s_remeasuredflag" ) ) {
            if ( dsPrimary.getValue( 0, "s_remeasuredflag", "" ).equals( "Y" ) && !dsPrimary.getValue( 0, "s_remeasuredflag", "" ).equals( dsBeforePrimary.getValue( 0, "s_remeasuredflag", "" ) ) ) {

                StringBuilder sbSQL = new StringBuilder();
                sbSQL.append( "select distinct b.s_batchid " );
                sbSQL.append( "from s_sample s, s_batch b " );
                sbSQL.append( "where s.batchid = b.s_batchid and b.batchstatus = 'AD' " );
                sbSQL.append( "and s.s_sampleid in ('" + StringUtil.replaceAll( dsPrimary.getColumnValues( "keyid1", ";" ), ";", "','" ) + "') " );
                DataSet dsBatchIds = this.getQueryProcessor().getSqlDataSet( sbSQL.toString() );

                if ( dsBatchIds.getRowCount() > 0 ) {
                    PropertyList plEditSDI = new PropertyList();
                    plEditSDI.setProperty( EditSDI.PROPERTY_SDCID, "Batch" );
                    plEditSDI.setProperty( EditSDI.PROPERTY_KEYID1, dsBatchIds.getColumnValues( "s_batchid", ";" ) );
                    plEditSDI.setProperty( "batchstatus", "IP" );

                    getActionProcessor().processAction( EditSDI.ID, EditSDI.VERSIONID, plEditSDI );
                }
            }
        }
        info( "Rule Sample End (preEditSDIData)." );
    }

    private void remeasureQCBatchRemove( DataSet primary, DataSet primaryBefore ) throws SapphireException {

        info( "Rule Sample  (preEditSDIData) method remeasureQCBatchRemove Start." );

        if ( primary.isValidColumn( "s_remeasureinstance" ) && primary.isValidColumn( "s_qcbatchid" ) && primary.isValidColumn( "s_qcbatchitemid" ) ) {
            for ( int i = 0; i < primary.getRowCount(); i++ ) {
                if ( !primary.getValue( i, "s_remeasureinstance", "" ).equals( "" )
                        && ( primary.getValue( i, "s_remeasuredflag", "" ).equals( "" ) || primary.getValue( i, "s_remeasuredflag", "" ).equals( primaryBefore.getValue( i, "s_remeasuredflag", "" ) ) )
                        && !primary.getValue( i, "s_qcbatchid", "" ).equals( "" )
                        && !primary.getValue( i, "s_qcbatchitemid", "" ).equals( "" ) ) {
                    primary.setString( i, "s_qcbatchitemid", "" );
                    primary.setString( i, "s_qcbatchid", "" );
                }
            }
        }

        info( "Rule Sample End (preEditSDIData) method remeasureQCBatchRemove End." );

    }

    private void remeasureQCBatchRemoveAndUpdateReleasedFlag( DataSet primary, DataSet primaryBefore ) throws SapphireException {

        info( "Rule Sample  (preEditSDIData) method remeasureQCBatchRemoveAndUpdateReleasedFlag Start." );

        if ( primary.isValidColumn( "s_remeasureinstance" ) ) {
            DataSet dsPrimaryDataItem = new DataSet();
            dsPrimaryDataItem.addColumn( "keyid1", DataSet.STRING );
            dsPrimaryDataItem.addColumn( "paramlistid", DataSet.STRING );
            dsPrimaryDataItem.addColumn( "paramlistversionid", DataSet.STRING );
            dsPrimaryDataItem.addColumn( "variant", DataSet.STRING );
            dsPrimaryDataItem.addColumn( "dataset", DataSet.STRING );

            for ( int i = 0; i < primary.getRowCount(); i++ ) {
                if ( !primary.getValue( i, "s_remeasureinstance", "" ).equals( "" )
                        && ( primary.getValue( i, "s_remeasuredflag", "" ).equals( "" ) || primary.getValue( i, "s_remeasuredflag", "" ).equals( primaryBefore.getValue( i, "s_remeasuredflag", "" ) ) ) ) {
                    if ( !primary.getValue( i, "s_qcbatchid", "" ).equals( "" ) && !primary.getValue( i, "s_qcbatchitemid", "" ).equals( "" ) ) {
                        primary.setString( i, "s_qcbatchitemid", "" );
                        primary.setString( i, "s_qcbatchid", "" );
                    }
                    int rownum = dsPrimaryDataItem.addRow();
                    dsPrimaryDataItem.setValue( rownum, "keyid1", primary.getValue( i, "keyid1", "" ) );
                    dsPrimaryDataItem.setValue( rownum, "paramlistid", primary.getValue( i, "paramlistid", "" ) );
                    dsPrimaryDataItem.setValue( rownum, "paramlistversionid", primary.getValue( i, "paramlistversionid", "" ) );
                    dsPrimaryDataItem.setValue( rownum, "variant", primary.getValue( i, "variant", "" ) );
                    dsPrimaryDataItem.setValue( rownum, "dataset", primary.getValue( i, "dataset", "" ) );
                }
            }

            PropertyList plUnReleased = new PropertyList();
            plUnReleased.setProperty( UnReleaseDataSet.PROPERTY_SDCID, "Sample" );
            plUnReleased.setProperty( UnReleaseDataSet.PROPERTY_KEYID1, dsPrimaryDataItem.getColumnValues( "keyid1", ";" ) );
            plUnReleased.setProperty( UnReleaseDataSet.PROPERTY_PARAMLISTID, dsPrimaryDataItem.getColumnValues( "paramlistid", ";" ) );
            plUnReleased.setProperty( UnReleaseDataSet.PROPERTY_PARAMLISTVERSIONID, dsPrimaryDataItem.getColumnValues( "paramlistversionid", ";" ) );
            plUnReleased.setProperty( UnReleaseDataSet.PROPERTY_VARIANTID, dsPrimaryDataItem.getColumnValues( "variant", ";" ) );
            plUnReleased.setProperty( UnReleaseDataSet.PROPERTY_DATASET, dsPrimaryDataItem.getColumnValues( "dataset", ";" ) );
            this.getActionProcessor().processAction( UnReleaseDataSet.ID, UnReleaseDataSet.VERSIONID, plUnReleased );
        }

        info( "Rule Sample End (preEditSDIData) method remeasureQCBatchRemoveAndUpdateReleasedFlag End." );

    }


    public void postEditSDIData( SDIData sdiData, PropertyList actionProps ) throws SapphireException {
        Logger.logInfo( this.getClass().getSimpleName(), "Method postEditSDIData START..." );
        ap = getActionProcessor();

        DataSet dsPrimaryDataSet = sdiData.getDataset( "dataset" );
        dsPrimaryDataSet.sort( "keyid1" );
        Logger.logDebug( "dsPrimaryDataSet inputting rule : " + dsPrimaryDataSet.getRowCount() );
        Logger.logDebug( this.getClass().getSimpleName(), dsPrimaryDataSet );

        DataSet dsBeforeEditImage = ( getBeforeEditImage() ).getDataset( "dataset" );
        Logger.logDebug( "dsBeforeEditImage :" + dsBeforeEditImage.getRowCount() );
        Logger.logDebug( this.getClass().getSimpleName(), dsBeforeEditImage );

        ArrayList alOneSample = dsPrimaryDataSet.getGroupedDataSets( "keyid1" );
        StringBuffer sbKeyid1 = new StringBuffer();
        for ( int i = 0; i < alOneSample.size(); i++ ) {
            DataSet dsOneSample = (DataSet)alOneSample.get( i );
            if ( i > 0 ) {
                sbKeyid1.append( "','" );
            }
            sbKeyid1.append( dsOneSample.getValue( 0, "keyid1", "" ) );
        }

        if ( dsPrimaryDataSet.isValidColumn( "S_DATASETSTATUS" ) ) {
            Logger.logDebug( this.getClass().getSimpleName(), "Column S_DATASETSTATUS exists" );

            boolean bCompletedAnalysisUpdate = false;
            boolean bCompletedQCshipment = false;

            //Check if batch conformity or status must be updated
            for ( int i = 0; i < dsPrimaryDataSet.getRowCount(); i++ ) {
                String sDataSetStatusCurrent = dsPrimaryDataSet.getString( i, "S_DATASETSTATUS", "" );
                String sDataSetStatusBefore = dsBeforeEditImage.getString( i, "S_DATASETSTATUS", "" );
                if ( dsBeforeEditImage.getString( i, "u_relevant", "" ).equals( "Y" )
                        //we consider that the flag u_relevant never changes when an analysis passes status to completed or Released or Dataentered
                        && ( ( sDataSetStatusCurrent.equals( "Completed" ) && !sDataSetStatusBefore.equals( "Completed" ) ) || ( !sDataSetStatusCurrent.equals( "Completed" ) && sDataSetStatusBefore.equals( "Completed" ) ) ) ) {
                    bCompletedAnalysisUpdate = true;
                }
                if ( dsBeforeEditImage.getString( i, "u_qcshipmentflag", "N" ).equals( "N" ) && ( sDataSetStatusCurrent.equals( "Completed" ) && !sDataSetStatusBefore.equals( "Completed" ) ) ) {
                    // we consider that the flag u_qcshipmentflag never changes when an analysis updates to completed
                    bCompletedQCshipment = true;
                }
            }
            Logger.logDebug( this.getClass().getSimpleName(), "bCompletedAnalysisUpdate Final:" + bCompletedAnalysisUpdate );
            Logger.logDebug( this.getClass().getSimpleName(), "bCompletedQCshipment Final :" + bCompletedQCshipment );
            if ( bCompletedAnalysisUpdate || bCompletedQCshipment ) {

                //Batch conformity or status must be updated
                StringBuilder sbSQL = new StringBuilder();
                sbSQL.append( "SELECT DISTINCT batchid, u_palletid " );
                sbSQL.append( "FROM s_sample WHERE s_sampleid IN ('" ).append( sbKeyid1 ).append( "') AND batchid IS NOT NULL " );
                DataSet dsBatchIds = this.getQueryProcessor().getSqlDataSet( sbSQL.toString() );
                Logger.logDebug( this.getClass().getSimpleName(), "dsBatchIds :" + dsBatchIds.getRowCount() );
                Logger.logDebug( this.getClass().getSimpleName(), dsBatchIds );
                if ( dsBatchIds.getRowCount() > 0 ) {

                    if ( bCompletedAnalysisUpdate ) {
                        String sPalletIds = dsBatchIds.getColumnValues( "u_palletid", ";" );
                        sPalletIds = OpalUtil.getUniqueValues( sPalletIds, ";" );
                        if ( !sPalletIds.equals( null ) && !sPalletIds.equals( "" ) ) {
                            PalletObject pallet = new PalletObject( getActionProcessor(), this.getQueryProcessor() );
                            pallet.manageAnalyticalstatus( sPalletIds );
                        }

                        String sBatchIds = dsBatchIds.getColumnValues( "batchid", ";" );
                        sBatchIds = OpalUtil.getUniqueValues( sBatchIds, ";" );
                        PropertyList plSyncBatch = new PropertyList();
                        plSyncBatch.put( "keyid1", sBatchIds );
                        this.getActionProcessor().processAction( "SyncSDIBatchStatus", "1", plSyncBatch );
                        this.getActionProcessor().processAction( "SyncBatchConformity", "1", plSyncBatch );
                    }
                    if ( bCompletedQCshipment ) {
                        String sBatchIds = OpalUtil.getUniqueValues( dsBatchIds.getColumnValues( "batchid", BaseAction.DEFAULT_SEPARATOR ), BaseAction.DEFAULT_SEPARATOR );
                        checkForAQS( sBatchIds );
                    }

                }

                Logger.logInfo( "SAMPLE RULE", "dsPrimaryDataSet after SyncSDIBatchStatus :" );
                Logger.logDebug( this.getClass().getSimpleName(), dsPrimaryDataSet );


            }

        }

        boolean bCondiction = false;
        for ( int i = 0; i < dsPrimaryDataSet.size(); i++ ) {
            if ( dsPrimaryDataSet.getRowCount() == dsBeforeEditImage.getRowCount() ) {
                String sCreatetool = dsBeforeEditImage.getString( i, "createtool", "" );
                String sModTool = dsBeforeEditImage.getString( i, "modtool", "" );
                String sStatus = dsPrimaryDataSet.getString( i, "s_datasetstatus", "" );
                if ( sCreatetool.equals( sModTool ) && sModTool.equals( "CopyDataSet" ) ) {
                    if ( sStatus.equals( "Initial" ) ) {
                        bCondiction = true;
                        break;
                    }
                }

            }
        }
        Logger.logDebug( this.getClass().getSimpleName(), "bCondiction :" + bCondiction );
        if ( bCondiction ) {
            SafeSQL safeSQL = new SafeSQL();
            StringBuilder sbSQL = new StringBuilder();
            sbSQL.append( "SELECT s_sampleid AS sampleid, samplestatus AS samplestatus " );
            sbSQL.append( "FROM s_sample " );
            sbSQL.append( "WHERE s_sampleid IN (" ).append( safeSQL.addIn( dsPrimaryDataSet.getColumnValues( "keyid1", BaseAction.DEFAULT_SEPARATOR ) ) ).append( ") " );
            DataSet dsSampleStatus = this.getQueryProcessor().getPreparedSqlDataSet( sbSQL.toString(), safeSQL.getValues() );
            Logger.logDebug( this.getClass().getSimpleName(), "dsSampleStatus :" + dsSampleStatus.getRowCount() );
            Logger.logDebug( this.getClass().getSimpleName(), dsSampleStatus );

            for ( int i = 0; i < dsPrimaryDataSet.size(); i++ ) {
                if ( dsPrimaryDataSet.getRowCount() == dsBeforeEditImage.getRowCount() ) {
                    String sCreatetool = dsBeforeEditImage.getString( i, "createtool", "" );
                    String sModTool = dsBeforeEditImage.getString( i, "modtool", "" );
                    String sStatus = dsPrimaryDataSet.getString( i, "s_datasetstatus", "" );
                    String sSampleid = dsPrimaryDataSet.getString( i, "keyid1", "" );


                    if ( sStatus.equals( "Initial" ) ) {
                        if ( sCreatetool.equals( sModTool ) && sModTool.equals( "CopyDataSet" ) ) {

                            HashMap<String, String> hmFilter = new HashMap<>();
                            hmFilter.put( "sampleid", sSampleid );
                            DataSet dsOneSample = dsSampleStatus.getFilteredDataSet( hmFilter );
                            Logger.logDebug( this.getClass().getSimpleName(), "dsOneSample :" + dsOneSample.getRowCount() );
                            Logger.logDebug( this.getClass().getSimpleName(), dsOneSample );

                            if ( dsOneSample.getRowCount() > 0 ) {
                                String sSampleStatus = dsOneSample.getString( 0, "samplestatus", "" );

                                if ( sSampleStatus.equalsIgnoreCase( "Completed" ) || sSampleStatus.equalsIgnoreCase( "Reviewed" )
                                        || sSampleStatus.equalsIgnoreCase( "Closed" ) ) {
                                    PropertyList pl = new PropertyList();
                                    pl.setProperty( EditSDI.PROPERTY_SDCID, "Sample" );
                                    pl.setProperty( EditSDI.PROPERTY_KEYID1, dsOneSample.getString( 0, "sampleid", "" ) );
                                    pl.setProperty( "samplestatus", "InProgress" );
                                    this.getActionProcessor().processAction( EditSDI.ID, EditSDI.VERSIONID, pl );
                                }

                            }

                        }

                    }

                }
            }
        }


        // G-10944 Project Estia
        StringBuffer sbSampleIds = new StringBuffer();
        for ( int i = 0; i < dsPrimaryDataSet.size(); i++ ) {
            String sDataSetStatus = dsPrimaryDataSet.getValue( i, "s_datasetstatus", "" );

            if ( ( ( sDataSetStatus.equals( "Cancelled" ) && !dsBeforeEditImage.getValue( i, "s_datasetstatus", "" ).equals( sDataSetStatus ) )
                    || ( dsPrimaryDataSet.isValidColumn( "u_relevant" ) && !dsBeforeEditImage.getValue( i, "u_relevant", "" ).equals( dsPrimaryDataSet.getValue( i, "u_relevant", "" ) ) ) )
                    && !dsPrimaryDataSet.getValue( i, "u_analysis_due_date", dsBeforeEditImage.getValue( i, "u_analysis_due_date", "" ) ).equals( "" ) ) {
                if ( sbSampleIds.length() > 0 ) {
                    sbSampleIds.append( ";" );
                }
                sbSampleIds.append( dsPrimaryDataSet.getValue( i, "keyid1", "" ) );
            }
        }
        if ( sbSampleIds.length() > 0 ) {
            Logger.logDebug( this.getClass().getSimpleName(), "Update u_theor_duedt , u_sample_leadtime START..." );
            String[] sDistinctSampleids = StringUtil.split( OpalUtil.getUniqueValues( sbSampleIds.toString(), ";" ), ";" );
            StringBuilder sbSQL;
            SimpleDateFormat sdf = new SimpleDateFormat( "dd/MM/yy HH:mm:ss" );
            for ( int i = 0; i < sDistinctSampleids.length; i++ ) {
                String sSampleId = sDistinctSampleids[i];
                Logger.logDebug( this.getClass().getSimpleName(), "sSampleId :" + sSampleId );
                sbSQL = new StringBuilder();
                sbSQL.append( "SELECT max(u_analysis_due_date) u_analysis_due_date FROM sdidata " );
                sbSQL.append( "WHERE sdcid='Sample' AND keyid1='" ).append( sSampleId ).append( "' " );
                sbSQL.append( "AND u_analysis_due_date is not null AND s_datasetstatus !='Cancelled' " );
                DataSet dsAnalysisDueDate = this.getQueryProcessor().getSqlDataSet( sbSQL.toString() );
                Logger.logDebug( this.getClass().getSimpleName(), "dsAnalysisDueDate :" + dsAnalysisDueDate );
                Logger.logDebug( this.getClass().getSimpleName(), dsAnalysisDueDate );

                sbSQL = new StringBuilder();
                sbSQL.append( "select max(pl.u_analysis_lead_time) u_analysis_lead_time " );
                sbSQL.append( "FROM paramlist pl JOIN sdidata sdi ON sdi.sdcid='Sample' AND pl.paramlistid=sdi.paramlistid AND pl.paramlistversionid=sdi.paramlistversionid AND pl.variantid=sdi.variantid " );
                sbSQL.append( "WHERE sdi.sdcid='Sample' and sdi.keyid1='" ).append( sSampleId ).append( "' " );
                sbSQL.append( "AND sdi.u_relevant='Y' AND sdi.s_datasetstatus !='Cancelled' and pl.u_analysis_lead_time is not null " );
                DataSet dsAnalysisLeadTime = this.getQueryProcessor().getSqlDataSet( sbSQL.toString() );
                Logger.logDebug( this.getClass().getSimpleName(), "dsAnalysisLeadTime :" + dsAnalysisLeadTime.getRowCount() );
                String dtDueDate = sapphire.action.BaseAction.NULL;

                if ( !dsAnalysisDueDate.getValue( 0, "u_analysis_due_date", "" ).equals( "" ) ) {
                    Calendar MaxAnalysisdutdt = dsAnalysisDueDate.getCalendar( 0, "u_analysis_due_date" );
                    dtDueDate = sdf.format( MaxAnalysisdutdt.getTime() );
                }

                PropertyList pl = new PropertyList();
                pl.setProperty( EditSDI.PROPERTY_SDCID, "Sample" );
                pl.setProperty( EditSDI.PROPERTY_KEYID1, sDistinctSampleids[i] );
                pl.setProperty( "u_theor_duedt", dtDueDate );
                if ( !dsAnalysisLeadTime.getValue( 0, "u_analysis_lead_time", "" ).equals( "" ) ) {
                    pl.setProperty( "u_sample_leadtime", dsAnalysisLeadTime.getValue( 0, "u_analysis_lead_time", "" ) );
                }
                else {
                    pl.setProperty( "u_sample_leadtime", sapphire.action.BaseAction.NULL );
                }
                this.getActionProcessor().processAction( EditSDI.ID, EditSDI.VERSIONID, pl );

            }
            Logger.logDebug( this.getClass().getSimpleName(), "Update u_theor_duedt , u_sample_leadtime END" );
        }

        for ( int i = 0; i < dsPrimaryDataSet.size(); i++ ) {
            if ( dsPrimaryDataSet.getRowCount() == dsBeforeEditImage.getRowCount() ) {
                String sQCBatchIDBefore = dsBeforeEditImage.getValue( i, "s_qcbatchid", "" );
                String sQCBatchID = dsPrimaryDataSet.getValue( i, "s_qcbatchid", "" );
                String sStatus = dsBeforeEditImage.getString( i, "s_datasetstatus", "" ); // car
                String sSampleid = dsPrimaryDataSet.getString( i, "keyid1", "" );

                if ( sStatus.equals( "Initial" ) ) {
                    Logger.logInfo( " ====== sQCBatchID : " + sQCBatchID + " ====== sQCBatchIDBefore : " + sQCBatchIDBefore );
                    if ( !sQCBatchID.equals( "" ) && sQCBatchIDBefore.equals( "" ) ) {
                        Logger.logInfo( "Bloque de Mise a jour de SAMPLING DATE .... Debut" );
                        PropertyList pl = new PropertyList();
                        pl.setProperty( EditSDI.PROPERTY_SDCID, "Sample" );
                        pl.setProperty( EditSDI.PROPERTY_KEYID1, sSampleid );
                        pl.setProperty( "u_sampling_dt", "N" );
                        this.getActionProcessor().processAction( EditSDI.ID, EditSDI.VERSIONID, pl );
                        Logger.logInfo( "Bloque de Mise a jour de SAMPLING DATE .... Fin" );
                    }
                }
            }
        }

        syncWorkOrderStatus( dsPrimaryDataSet );


        Logger.logInfo( this.getClass().getSimpleName(), "Method postEditSDIData End..." );

    }

    private void checkForAQS( String sBatchIds ) throws ActionException {
        Logger.logInfo( this.getClass().getSimpleName(), "Method checkForAQS START..." );
        SafeSQL safeSQL = new SafeSQL();
        StringBuilder sbSQL = new StringBuilder();
        sbSQL.append( "select s_batchid, u_erpcode.U_ERPNUMBER , u_erpcode.u_canbeqcshipped " );
        sbSQL.append( "from u_erpcode, s_product , s_batch " );
        sbSQL.append( "where u_erpcode.U_SDCID = 'Product' and " );
        sbSQL.append( "s_product.S_PRODUCTID = u_erpcode.U_KEYID1 " );
        sbSQL.append( "and s_batch.PRODUCTID = s_product.S_PRODUCTID " );
        sbSQL.append( "and u_erpcode.U_STATUS = 'Active' " );
        sbSQL.append( "and s_product.S_PRODUCTID = s_batch.productid " );
        sbSQL.append( "and u_erpcode.U_DEPARTMENTID = s_batch.securitydepartment " );
        sbSQL.append( "and s_batchid IN (" ).append( safeSQL.addIn( sBatchIds, BaseAction.DEFAULT_SEPARATOR ) ).append( ") " );
        DataSet dsERPCode = this.getQueryProcessor().getPreparedSqlDataSet( sbSQL.toString(), safeSQL.getValues() );
        Logger.logDebug( this.getClass().getSimpleName(), "dsERPCode :" + dsERPCode.getRowCount() );
        Logger.logDebug( this.getClass().getSimpleName(), dsERPCode );

        DataSet dsBatchProdERP = new DataSet();
        dsBatchProdERP.addColumn( "batchid", DataSet.STRING );
        dsBatchProdERP.addColumn( "u_canbeqcshipped", DataSet.STRING );

        String[] stBatchids = sBatchIds.split( BaseAction.DEFAULT_SEPARATOR );
        for ( int i = 0; i < stBatchids.length; i++ ) {
            HashMap hmFilter = new HashMap();
            hmFilter.put( "s_batchid", stBatchids[i] );
            DataSet dsBatchFiltered = dsERPCode.getFilteredDataSet( hmFilter );
            int iLine = dsBatchProdERP.addRow();
            dsBatchProdERP.setValue( iLine, "batchid", stBatchids[i] );
            if ( dsBatchFiltered.getRowCount() == 1 ) {
                dsBatchProdERP.setValue( iLine, "u_canbeqcshipped", dsBatchFiltered.getValue( 0, "u_canbeqcshipped", "N" ) );
            }
            else {
                dsBatchProdERP.setValue( iLine, "u_canbeqcshipped", "N" );
            }
        }
        Logger.logDebug( this.getClass().getSimpleName(), "dsBatchProdERP :" + dsBatchProdERP.getRowCount() );
        Logger.logDebug( this.getClass().getSimpleName(), dsBatchProdERP );
        HashMap hmFilter = new HashMap();
        hmFilter.put( "u_canbeqcshipped", "Y" );
        DataSet dsBatchCanQCShipped = dsBatchProdERP.getFilteredDataSet( hmFilter );
        Logger.logDebug( this.getClass().getSimpleName(), "dsBatchCanQCShipped :" + dsBatchCanQCShipped.getRowCount() );
        Logger.logDebug( this.getClass().getSimpleName(), dsBatchCanQCShipped );
        if ( dsBatchCanQCShipped.getRowCount() > 0 ) {

            safeSQL = new SafeSQL();
            sbSQL = new StringBuilder();
            sbSQL.append( "SELECT sa.s_sampleid, sa.samplestatus, pal.analyticalstatus, sdi.sdidataid, " );
            sbSQL.append( "sdi.s_datasetstatus, sa.batchid , sdi.u_qcshipmentflag , pal.u_palletid " );
            sbSQL.append( "FROM s_sample sa " );
            sbSQL.append( "INNER JOIN s_batch b ON sa.batchid = b.s_batchid " );
            sbSQL.append( "INNER JOIN u_pallet pal ON pal.batchid = b.s_batchid " );
            sbSQL.append( "INNER join sdidata sdi ON sdi.sdcid='Sample' AND sdi.keyid1 = sa.s_sampleid  AND sdi.s_datasetstatus != 'Cancelled' " );
            sbSQL.append( "WHERE sa.batchid  in (" ).append( safeSQL.addIn( dsBatchCanQCShipped.getColumnValues( "batchid", BaseAction.DEFAULT_SEPARATOR ), BaseAction.DEFAULT_SEPARATOR ) ).append( ") " );
            sbSQL.append( "AND sa.samplestatus != 'Cancelled' " );
            sbSQL.append( "AND sdi.u_qcshipmentflag!= 'Y' " );
            sbSQL.append( "ORDER BY s_sampleid " );
            DataSet dsAnalysisNotQCship = this.getQueryProcessor().getPreparedSqlDataSet( sbSQL.toString(), safeSQL.getValues() );
            Logger.logDebug( this.getClass().getSimpleName(), "dsAnalysisNotQCship :" + dsAnalysisNotQCship.getRowCount() );
            Logger.logDebug( this.getClass().getSimpleName(), dsAnalysisNotQCship );
            if ( dsAnalysisNotQCship.getRowCount() > 0 ) {
                ArrayList<DataSet> byPallet = dsAnalysisNotQCship.getGroupedDataSets( "u_palletid" );
                String sPalletAWQ = "";
                for ( DataSet currentBatch : byPallet ) {
                    String palletid = currentBatch.getValue( 0, "u_palletid" );
                    String sPalStatus = currentBatch.getValue( 0, "analyticalstatus" );
                    if ( !sPalStatus.equals( "CL" ) && !sPalStatus.equals( "AD" ) && !sPalStatus.equals( "AQS" ) ) {
                        boolean allAnalysisCompleted = true;
                        for ( int i = 0; i < currentBatch.getRowCount(); i++ ) {

                            if ( !currentBatch.getValue( i, "s_datasetstatus", "" ).equals( "Completed" ) ) {
                                Logger.logDebug( this.getClass().getSimpleName(), "Pallet " + palletid + "can not be AQS" );
                                allAnalysisCompleted = false;
                                break;
                            }
                        }
                        if ( allAnalysisCompleted ) {
                            sPalletAWQ = sPalletAWQ + BaseAction.DEFAULT_SEPARATOR + palletid;
                        }
                    }
                    Logger.logDebug( this.getClass().getSimpleName(), "sPalletAWQ :" + sPalletAWQ );
                    if ( !sPalletAWQ.equals( "" ) ) {
                        sPalletAWQ = sPalletAWQ.substring( 1 );
                        String[] stPalletAWQ = sPalletAWQ.split( BaseAction.DEFAULT_SEPARATOR );
                        PropertyList pl = new PropertyList();
                        pl.setProperty( EditSDI.PROPERTY_KEYID1, sPalletAWQ );
                        pl.setProperty( EditSDI.PROPERTY_SDCID, "Pallet" );
                        pl.setProperty( "analyticalstatus", "AQS" );
                        this.getActionProcessor().processAction( EditSDI.ID, EditSDI.VERSIONID, pl );
                    }
                }
            }
        }
        Logger.logInfo( this.getClass().getSimpleName(), "Method checkForAQS END" );
    }

    @Override
    public void postDataEntry( SDIData sdiData, PropertyList actionProps ) throws SapphireException {
        Logger.logInfo( "postDataEntry Sample", "Action Sample postDataEntry Start" );

        ap = this.getActionProcessor();


        DataSet dsPrimaryDataItem = sdiData.getDataset( "dataitem" );

        if ( dsPrimaryDataItem != null && dsPrimaryDataItem.getRowCount() > 0 ) {
            Logger.logDebug( "Sample", "dsPrimaryDataItem inputting rule : ".concat( dsPrimaryDataItem.toString() ) );

            String sFlag = actionProps.getProperty( "flagcalcullaunched" );
            Logger.logInfo( "Sample", new StringBuilder( "sFlag=" ).append( sFlag ).toString() );
            if ( !sFlag.equals( "true" ) ) {
                launchSQLResults( dsPrimaryDataItem );
            }
        }

        Logger.logInfo( "postDataEntry Sample", "Action Sample postDataEntry End" );
    }

    /*
     *Get start test date from Data Item (Mantis 0018765 FRS_003)
     * */
    public String getStartTestDateDataItemFromDataSet( String sSampleId, String sParamListId, String sParamListVersionId, String sVariantId, String sDataSet ) {

        Logger.logInfo( "**************Methode getStartTestDateFromDataItem Start********************" );

        StringBuffer sbSQL = new StringBuffer();
        sbSQL.append( "select u_start_testing_dt  " );
        sbSQL.append( "FROM sdidataitem " );
        sbSQL.append( "where sdcid='Sample' " );
        sbSQL.append( "and keyid1='" );
        sbSQL.append( sSampleId );
        sbSQL.append( "' and paramlistid='" );
        sbSQL.append( sParamListId );
        sbSQL.append( "' and paramlistversionid='" );
        sbSQL.append( sParamListVersionId );
        sbSQL.append( "' and variantid='" );
        sbSQL.append( sVariantId );
        sbSQL.append( "' and dataset='" );
        sbSQL.append( sDataSet );
        sbSQL.append( "' and u_start_testing_dt is not null" );

        Logger.logDebug( "*********sbSQL", sbSQL );

        DataSet dsStartTestingDate = this.getQueryProcessor().getSqlDataSet( sbSQL.toString() );

        Logger.logInfo( "**************Methode getStartTestDateFromDataItem End********************" );


        return dsStartTestingDate.getValue( 0, "u_start_testing_dt" );
    }

    /*
     * check if one start Test date in data item (Mantis 0018765 FRS_003)
     * */
    public int getNbreStartTestDateInDataItemWhithDataSet( String sSampleId, String sParamListId, String sParamListVersionId, String sVariantId, String sDataSet ) {


        Logger.logInfo( "**************Methode getNbreStartTestDateInDataItemWhithDataSet Start********************" );

        StringBuffer sbSQL = new StringBuffer();
        sbSQL.append( "select count(u_start_testing_dt) nbre  " );
        sbSQL.append( "FROM sdidataitem " );
        sbSQL.append( "where sdcid='Sample' " );
        sbSQL.append( "and keyid1='" );
        sbSQL.append( sSampleId );
        sbSQL.append( "' and paramlistid='" );
        sbSQL.append( sParamListId );
        sbSQL.append( "' and paramlistversionid='" );
        sbSQL.append( sParamListVersionId );
        sbSQL.append( "' and variantid='" );
        sbSQL.append( sVariantId );
        sbSQL.append( "' and dataset='" );
        sbSQL.append( sDataSet );
        sbSQL.append( "' and u_start_testing_dt is not null" );

        Logger.logDebug( "*********sbSQL", sbSQL );

        DataSet dsNbre = this.getQueryProcessor().getSqlDataSet( sbSQL.toString() );

        Logger.logInfo( "**************Methode getNbreStartTestDateInDataItemWhithDataSet End********************" );


        return dsNbre.getInt( 0, "nbre" );
    }

    /*
     * get Data Set From Sample (Mantis 0018765 FRS_003)
     * */
    public String[] getDataSetFromSample( String sSampleId ) {

        Logger.logInfo( "**************Methode getDataSetFromSample Start********************" );


        String[] sInofDataSet = new String[5];

        StringBuffer sbSQL = new StringBuffer();
        sbSQL.append( "select paramlistid,paramlistversionid,variantid,dataset, (paramlistid+paramlistversionid+variantid+dataset) as key  " );
        sbSQL.append( "FROM sdidata " );
        sbSQL.append( "where sdcid='Sample' " );
        sbSQL.append( "and keyid1 = '" );
        sbSQL.append( sSampleId );
        sbSQL.append( "'" );
        sbSQL.append( " order by 5" );

        Logger.logInfo( "*********sbSQL", sbSQL );

        DataSet dsInofDataSet = this.getQueryProcessor().getSqlDataSet( sbSQL.toString() );

        sInofDataSet[0] = dsInofDataSet.getColumnValues( "paramlistid", ";" );
        sInofDataSet[1] = dsInofDataSet.getColumnValues( "paramlistversionid", ";" );
        sInofDataSet[2] = dsInofDataSet.getColumnValues( "variantid", ";" );
        sInofDataSet[3] = dsInofDataSet.getColumnValues( "dataset", ";" );
        sInofDataSet[4] = dsInofDataSet.getColumnValues( "key", ";" );

        Logger.logDebug( "*********sInofDataSet:", Arrays.asList( sInofDataSet ) );

        Logger.logInfo( "**************Methode getDataSetFromSample End********************" );

        return sInofDataSet;
    }

    /*
     * get Data Item from Data Set (Mantis 0018765 FRS_003)
     * */
    public DataSet getDataItemFromDataSet( String sSampleId, String sParamListId, String ParamlistVersionId, String sVariantId, String sDataSet ) {

        Logger.logInfo( "**************Methode getDataItemFromDataSet Start********************" );


        StringBuffer sbSQL = new StringBuffer();
        sbSQL.append( "select paramid,paramtype,replicateid " );
        sbSQL.append( "FROM sdidataitem " );
        sbSQL.append( "where sdcid='Sample' " );
        sbSQL.append( "and keyid1='" );
        sbSQL.append( sSampleId );
        sbSQL.append( "' and paramlistid='" );
        sbSQL.append( sParamListId );
        sbSQL.append( "' and paramlistversionid='" );
        sbSQL.append( ParamlistVersionId );
        sbSQL.append( "' and variantid='" );
        sbSQL.append( sVariantId );
        sbSQL.append( "' and dataset='" );
        sbSQL.append( sDataSet );
        sbSQL.append( "'" );

        Logger.logDebug( "*********sbSQL", sbSQL );

        DataSet dsInofDataSet = this.getQueryProcessor().getSqlDataSet( sbSQL.toString() );

        Logger.logInfo( "**************Methode getDataItemFromDataSet End********************" );


        return dsInofDataSet;
    }

    @Override
    public void preEditSDIDataItem( SDIData sdiData, PropertyList actionProps ) throws SapphireException {

        Logger.logInfo( "preEditSDIDataItem Sample", "Action Sample preEditSDIDataItem Start" );

        DataSet primaryBeforeDataItem = getBeforeEditImage().getDataset( "dataitem" );
        Logger.logInfo( "Is present: " + primaryBeforeDataItem.isValidColumn( "u_start_testing_dt" ) );

        Logger.logInfo( "primaryBeforeDataItem" );
        primaryBeforeDataItem.addColumn( "DATASETBIS", DataSet.STRING );

        for ( int i = 0; i < primaryBeforeDataItem.getRowCount(); i++ ) {
            primaryBeforeDataItem.setValue( i, "DATASETBIS", primaryBeforeDataItem.getValue( i, "DATASET" ) );
        }

        primaryBeforeDataItem.showData();

        DataSet primaryDataItem = sdiData.getDataset( "dataitem" );
        Logger.logInfo( "primaryDataItem" );

        DataSet copyPrimary = primaryDataItem.copy();
        copyPrimary.addColumn( "DATASETBIS", DataSet.STRING );

        for ( int i = 0; i < copyPrimary.getRowCount(); i++ ) {
            copyPrimary.setValue( i, "DATASETBIS", primaryDataItem.getValue( i, "DATASET" ) );
        }

        copyPrimary.showData();

        int nbreStartTestingDate1 = 0;
        int nbreStartTestingDate2 = 0;
        int nbre = 0;

        //String startDate = "";
        Calendar startDate = Calendar.getInstance();
        //String instanceNumber = "";

        for ( int i = 0; i < primaryDataItem.getRowCount(); i++ ) {

            if ( primaryDataItem.getCalendar( i, "u_start_testing_dt" ) != null ) {

                nbreStartTestingDate1 = countNbreStartDate( primaryDataItem.getValue( i, "KEYID1" ), primaryDataItem.getValue( i, "PARAMLISTID" ),
                        primaryDataItem.getValue( i, "PARAMLISTVERSIONID" ),
                        primaryDataItem.getValue( i, "VARIANTID" ),
                        copyPrimary.getValue( i, "DATASETBIS" ), copyPrimary );

                nbreStartTestingDate2 = countNbreStartDate( primaryDataItem.getValue( i, "KEYID1" ), primaryDataItem.getValue( i, "PARAMLISTID" ),
                        primaryDataItem.getValue( i, "PARAMLISTVERSIONID" ),
                        primaryDataItem.getValue( i, "VARIANTID" ),
                        copyPrimary.getValue( i, "DATASETBIS" ), primaryBeforeDataItem );

                nbre = nbreStartTestingDate1 + nbreStartTestingDate2;
                Logger.logInfo( "nbre total: " + nbre );

                startDate = primaryDataItem.getCalendar( i, "u_start_testing_dt" );
                Logger.logInfo( "startTestingDate: " + startDate );
            }

            if ( nbre == 1 ) {
                copyStartTestingDate( primaryDataItem, primaryDataItem.getValue( i, "KEYID1" ), primaryDataItem.getValue( i, "PARAMLISTID" ),
                        primaryDataItem.getValue( i, "PARAMLISTVERSIONID" ),
                        primaryDataItem.getValue( i, "VARIANTID" ),
                        copyPrimary.getValue( i, "DATASETBIS" ), startDate );
            }
            else {
                Logger.logInfo( " nbreStartTestingDate > 1 " );
                //primaryDataItem.setDate(i, "U_START_TESTING_DT", startDate);
            }

        }


        Logger.logInfo( "preEditSDIDataItem Sample", "Action Sample preEditSDIDataItem End" );

    }

    private int countNbreStartDate( String sSampleId, String sParamListId, String sParamListVersionId, String sVariantId, String sDataSet, DataSet ds ) {

        Logger.logInfo( "countNbreStartDate start" );

        int nbre = 0;

        HashMap<String, String> hmFilter = new HashMap<String, String>();
        hmFilter.put( "keyid1", sSampleId );
        hmFilter.put( "paramlistid", sParamListId );
        hmFilter.put( "paramlistversionid", sParamListVersionId );
        hmFilter.put( "variantid", sVariantId );
        hmFilter.put( "datasetbis", sDataSet );

        DataSet dsFiltered = ds.getFilteredDataSet( hmFilter );
        dsFiltered.showData();

        for ( int j = 0; j < dsFiltered.getRowCount(); j++ ) {
            if ( dsFiltered.getCalendar( j, "u_start_testing_dt" ) != null ) {
                nbre++;
            }
        }

        Logger.logInfo( "nbre: " + nbre );
        Logger.logInfo( "countNbreStartDate end" );

        return nbre;

    }

    /**
     * @param dataItem:         primary before dataset to update
     * @param startTestingDate: the user-entered date
     */
    private void copyStartTestingDate( DataSet dataItem, String sSampleId, String sParamListId, String sParamListVersionId, String sVariantId, String sDataSet, Calendar startTestingDate ) {

        Logger.logInfo( "copyStartTestingDate start" );

        DataSet newPrimary = getAllDatasetFromPrimary( sSampleId,
                sParamListId,
                sParamListVersionId,
                sVariantId,
                sDataSet );
        dataItem.addColumn( "SDCID", DataSet.STRING );
        dataItem.addColumn( "KEYID1", DataSet.STRING );
        dataItem.addColumn( "KEYID2", DataSet.STRING );
        dataItem.addColumn( "KEYID3", DataSet.STRING );
        dataItem.addColumn( "PARAMLISTID", DataSet.STRING );
        dataItem.addColumn( "PARAMLISTVERSIONID", DataSet.STRING );
        dataItem.addColumn( "VARIANTID", DataSet.STRING );
        dataItem.addColumn( "DATASET", DataSet.NUMBER );
        dataItem.addColumn( "PARAMID", DataSet.STRING );
        dataItem.addColumn( "PARAMTYPE", DataSet.STRING );
        dataItem.addColumn( "REPLICATEID", DataSet.NUMBER );
        dataItem.addColumn( "U_START_TESTING_DT", DataSet.DATE );

        for ( int k = 0; k < newPrimary.getRowCount(); k++ ) {

            int newrow = dataItem.addRow();

            dataItem.setValue( newrow, "SDCID", "Sample" );
            dataItem.setValue( newrow, "KEYID1", newPrimary.getValue( k, "KEYID1" ) );
            dataItem.setValue( newrow, "KEYID2", newPrimary.getValue( k, "KEYID2" ) );
            dataItem.setValue( newrow, "KEYID3", newPrimary.getValue( k, "KEYID3" ) );
            dataItem.setValue( newrow, "PARAMLISTID", newPrimary.getValue( k, "PARAMLISTID" ) );
            dataItem.setValue( newrow, "PARAMLISTVERSIONID", newPrimary.getValue( k, "PARAMLISTVERSIONID" ) );
            dataItem.setValue( newrow, "VARIANTID", newPrimary.getValue( k, "VARIANTID" ) );
            dataItem.setValue( newrow, "DATASET", newPrimary.getValue( k, "DATASET" ) );
            dataItem.setValue( newrow, "PARAMID", newPrimary.getValue( k, "PARAMID" ) );
            dataItem.setValue( newrow, "PARAMTYPE", newPrimary.getValue( k, "PARAMTYPE" ) );
            dataItem.setValue( newrow, "REPLICATEID", newPrimary.getValue( k, "REPLICATEID" ) );
            dataItem.setDate( newrow, "U_START_TESTING_DT", startTestingDate );
            //dataItem.setString(k, "u_remarks", "testBH_2");

            Logger.logInfo( "startTestingDate: " + startTestingDate );
            Logger.logInfo( "dataItem after setting u_start_testing_dt & u_remarks values: " );

        }

        dataItem.showData();

        Logger.logInfo( "copyStartTestingDate end" );

    }

    public DataSet getAllDatasetFromPrimary( String sSampleId, String sParamListId, String ParamlistVersionId, String sVariantId, String sDataSet ) {

        Logger.logInfo( "**************Methode getDataItemFromDataSet Start********************" );


        StringBuilder sbSQL = new StringBuilder();
        sbSQL.append( "select * " );
        sbSQL.append( "FROM sdidataitem " );
        sbSQL.append( "where sdcid='Sample' " );
        sbSQL.append( "and keyid1='" );
        sbSQL.append( sSampleId );
        sbSQL.append( "' and paramlistid='" );
        sbSQL.append( sParamListId );
        sbSQL.append( "' and paramlistversionid='" );
        sbSQL.append( ParamlistVersionId );
        sbSQL.append( "' and variantid='" );
        sbSQL.append( sVariantId );
        sbSQL.append( "' and dataset='" );
        sbSQL.append( sDataSet );
        sbSQL.append( "'" );

        Logger.logDebug( "*********sbSQL", sbSQL );

        DataSet dsInofDataSet = this.getQueryProcessor().getSqlDataSet( sbSQL.toString() );

        Logger.logInfo( "**************Methode getDataItemFromDataSet End********************" );


        return dsInofDataSet;
    }

    /**
     * Launch the SQLResult action for calculating the value of Numeric (calc) parameters with a query
     *
     * @param dsPrimaryDataItem
     * @throws SapphireException
     */
    private void launchSQLResults( DataSet dsPrimaryDataItem ) throws SapphireException {
        Logger.logInfo( "Sample", "Method SQLResults Start" );
        String uniquekey = OpalUtil.getUniqueValues( dsPrimaryDataItem.getColumnValues( "keyid1", ";" ), ";" );
        String sActionSQLResults = "SQLResults";
        ActionBlock abSQLResults = new ActionBlock();
        abSQLResults.setAction( sActionSQLResults, "SQLResults", "1" );
        abSQLResults.setActionProperty( sActionSQLResults, "sdcid", "Sample" );
        abSQLResults.setActionProperty( sActionSQLResults, "keyid1", uniquekey );
        ap.processActionBlock( abSQLResults );

        Logger.logInfo( "Sample", "Method SQLResults End" );
    }

    private void syncWorkOrderStatus( DataSet dsPrimaryDataSet ) throws ActionException {
        Logger.logInfo( this.getClass().getSimpleName(), "Method syncWorkOrderStatus START..." );


        if ( dsPrimaryDataSet.isValidColumn( "s_datasetstatus" ) ) {

            String sUniqueKeyid1 = OpalUtil.getUniqueValues( dsPrimaryDataSet.getColumnValues( "keyid1", BaseAction.DEFAULT_SEPARATOR ), BaseAction.DEFAULT_SEPARATOR );

            SafeSQL safeSQL = new SafeSQL();
            StringBuilder sbSQL = new StringBuilder();
            sbSQL.append( "SELECT DISTINCT workorderid " );
            sbSQL.append( "FROM u_workorderitem " );
            sbSQL.append( "WHERE sampleid IN (" ).append( safeSQL.addIn( sUniqueKeyid1, BaseAction.DEFAULT_SEPARATOR ) ).append( ") " );
            DataSet dsWOLinkToSample = this.getQueryProcessor().getPreparedSqlDataSet( sbSQL.toString(), safeSQL.getValues() );
            Logger.logDebug( this.getClass().getSimpleName(), "dsWOLinkToSample :" + dsWOLinkToSample.getRowCount() );
            Logger.logDebug( this.getClass().getSimpleName(), dsWOLinkToSample );

            if ( dsWOLinkToSample.getRowCount() > 0 ) {
                PropertyList pl = new PropertyList();
                pl.setProperty( "workorderid", dsWOLinkToSample.getColumnValues( "workorderid", ";" ) );
                getActionProcessor().processAction( "SyncWOStatus", "1", pl );
            }
        }

        Logger.logInfo( this.getClass().getSimpleName(), "Method syncWorkOrderStatus END" );
    }

    public void preDelete( String rsetid, PropertyList actionProps ) throws SapphireException {
        Logger.logInfo( "SAMPLE", "Rule Sample.preDelete START" );


        String sSampleids = actionProps.getProperty( "keyid1", "" );
        StringBuffer sbBatchIds = new StringBuffer();
        StringBuffer sbPalletIds = new StringBuffer();

        StringBuffer sbSQL = new StringBuffer();
        sbSQL.append( "SELECT s_sampleid, batchid, u_palletid FROM s_sample " );
        sbSQL.append( "WHERE s_sampleid IN ('" ).append( sSampleids.replaceAll( ";", "','" ) ).append( "') AND u_sample_leadtime is not null " );
        DataSet dsSampleInfo = this.getQueryProcessor().getSqlDataSet( sbSQL.toString() );

        if ( dsSampleInfo.getRowCount() > 0 ) {

            for ( int i = 0; i < dsSampleInfo.getRowCount(); i++ ) {
                if ( !dsSampleInfo.getValue( i, "batchid", "" ).equals( "" ) ) {
                    if ( sbBatchIds.length() > 0 ) {
                        sbBatchIds.append( ";" );
                    }
                    sbBatchIds.append( dsSampleInfo.getValue( i, "batchid", "" ) );
                }
                if ( !dsSampleInfo.getValue( i, "u_palletid", "" ).equals( "" ) ) {
                    if ( sbPalletIds.length() > 0 ) {
                        sbPalletIds.append( ";" );
                    }
                    sbPalletIds.append( dsSampleInfo.getValue( i, "u_palletid", "" ) );
                }
            }
        }
        if ( sbBatchIds.length() > 0 ) {
            String[] sDistinctBatchIds = StringUtil.split( OpalUtil.getUniqueValues( sbBatchIds.toString(), ";" ), ";" );

            for ( int i = 0; i < sDistinctBatchIds.length; i++ ) {
                sbSQL = new StringBuffer();
                sbSQL.append( "select max(s.u_sample_leadtime) u_sample_leadtime FROM s_sample s " );
                sbSQL.append( "where batchid='" ).append( sDistinctBatchIds[i] ).append( "' and s.u_sample_leadtime is not null and s.samplestatus != 'Cancelled' " );
                sbSQL.append( "AND s_sampleid NOT IN ('" ).append( sSampleids.replaceAll( ";", "','" ) ).append( "') " );
                DataSet dsSampleLeadTime = this.getQueryProcessor().getSqlDataSet( sbSQL.toString() );

                if ( !dsSampleLeadTime.getValue( 0, "u_sample_leadtime", "" ).equals( "" ) ) {
                    if ( checkUsageDecision( sDistinctBatchIds[i] ) ) {
                        PropertyList pl = new PropertyList();
                        pl.setProperty( "sdcid", "Batch" );
                        pl.setProperty( "keyid1", sDistinctBatchIds[i] );
                        pl.setProperty( "u_batch_analytical_leaddt", dsSampleLeadTime.getValue( 0, "u_sample_leadtime" ) );
                        this.getActionProcessor().processAction( "EditSDI", "1", pl );
                    }

                }
            }
        }

        if ( sbPalletIds.length() > 0 ) {
            String[] sDistinctPalletIds = StringUtil.split( OpalUtil.getUniqueValues( sbPalletIds.toString(), ";" ), ";" );

            for ( int i = 0; i < sDistinctPalletIds.length; i++ ) {
                sbSQL = new StringBuffer();
                sbSQL.append( "SELECT max(s.u_sample_leadtime) u_sample_leadtime FROM s_sample s " );
                sbSQL.append( "WHERE u_palletid='" ).append( sDistinctPalletIds[i] ).append( "' " );
                sbSQL.append( "AND s.u_sample_leadtime is not null AND s.samplestatus != 'Cancelled' " );
                sbSQL.append( "AND s.s_sampleid NOT IN ('" ).append( sSampleids.replaceAll( ";", "','" ) ).append( "') " );
                DataSet dsSampleLeadTime = this.getQueryProcessor().getSqlDataSet( sbSQL.toString() );

                if ( dsSampleLeadTime.getRowCount() > 0 ) {
                    PropertyList pl = new PropertyList();
                    pl.setProperty( "sdcid", "Pallet" );
                    pl.setProperty( "keyid1", sDistinctPalletIds[i] );
                    pl.setProperty( "pallet_analytical_leaddt", dsSampleLeadTime.getValue( 0, "u_sample_leadtime" ) );
                    this.getActionProcessor().processAction( "EditSDI", "1", pl );
                }
            }
        }

        Logger.logInfo( "Sample", "Rule Sample.preDelete END" );
    }

    private void addTrackItem( DataSet dsPrimary ) throws SapphireException {
        Logger.logInfo( "Sample RULES", "-------------START POSTADD Sample--------------" );

        DataSet dsTrackitem;
        dsPrimary.showData();

        DataSet dsAddTrackItem = new DataSet();
        dsAddTrackItem.addColumn( "linksdcid", DataSet.STRING );
        dsAddTrackItem.addColumn( "linkkeyid1", DataSet.STRING );

        SafeSQL safeSQL = new SafeSQL();
        StringBuilder sqlTrackitem = new StringBuilder( " SELECT trackitemid, linkkeyid1 FROM trackitem " );
        sqlTrackitem.append( " WHERE linksdcid = 'Sample' " );
        sqlTrackitem.append( " AND linkkeyid1 in (" ).append( safeSQL.addIn(
                dsPrimary.getColumnValues( "s_sampleid", BaseAction.DEFAULT_SEPARATOR ),
                BaseAction.DEFAULT_SEPARATOR ) ).append( ") " );
        dsTrackitem = this.getQueryProcessor().getPreparedSqlDataSet( sqlTrackitem.toString(), safeSQL.getValues() );
        Logger.logInfo( "dsTrackitem.showData() = " );
        dsTrackitem.showData();

        for ( int i = 0; i < dsPrimary.getRowCount(); i++ ) {
            //Added to check if an event plan is defined for sample creation
            //if so we don't need to add the trackitems as the OOB do it.
            if ( dsPrimary.getValue( i, "eventplan", "" ).equals( "" ) ) {
                HashMap<String, String> hmFilter = new HashMap<>();
                hmFilter.put( "linkkeyid1", dsPrimary.getValue( i, "s_sampleid", "" ) );
                int found = dsTrackitem.findRow( hmFilter );
                if ( found >= 0 ) {
                    Logger.logInfo( "FILIATION RULES", "--------Un Tracktiem existe deja pour l echantillon : " + dsPrimary.getValue( i, "s_sampleid", "" ) + "------------------" );
                }
                else {
                    int newRow = dsAddTrackItem.addRow();
                    dsAddTrackItem.setValue( newRow, "linksdcid", "Sample" );
                    dsAddTrackItem.setValue( newRow, "linkkeyid1", dsPrimary.getValue( i, "s_sampleid", "" ) );
                }
            }
        }

        if ( dsAddTrackItem.getRowCount() > 0 ) {
            Logger.logInfo( "FILIATION RULES", "---------------------START AddTracktiem------------------" );
            PropertyList pl = new PropertyList();
            pl.setProperty( "sdcid", "TrackitemSDC" );
            ActionUtil.processActionByBatch( AddSDI.ID, AddSDI.VERSIONID, dsAddTrackItem, null, pl,
                    this.connectionInfo.getConnectionId(), 500, null, false, false, true );
            Logger.logInfo( "FILIATION RULES", "---------------------END AddTracktiem------------------" );
        }
    }

    /**
     * Update the Laboratory (sdidata.u_departmentid) of dataset linked to stability samples
     * when a request is associated to those samples
     * See FRS_49a, document: 190318_FDS_DANONE_BASTA_1.11.docx
     *
     * @param
     * @throws ActionException
     */
    private void updateLaboratoryOfDatasets( SDIData sdidata ) throws ActionException {
        Logger.logInfo( "Sample", "Rule Sample.postEdit, Method updateLaboratoryOfDatasets START" );

        DataSet dsSample = sdidata.getDataset( "primary" );

        if ( dsSample.isValidColumn( "requestid" ) ) {
            String sCurrentSampleId = "";
            String sSamplesUpdated = "";
            String sCurrentRequestId = "";
            String sOldRequestId = "";

            StringBuilder sbSamplesUpdated = new StringBuilder();
            for ( int i = 0; i < dsSample.getRowCount(); i++ ) {
                sCurrentSampleId = dsSample.getValue( i, "s_sampleid", "" );
                sCurrentRequestId = dsSample.getValue( i, "requestid", "" );
                sOldRequestId = getOldPrimaryValue( dsSample, i, "requestid" );

                if ( !sCurrentRequestId.equals( sOldRequestId ) ) {
                    sbSamplesUpdated.append( sCurrentSampleId ).append( ";" );
                }

            }

            if ( sbSamplesUpdated.length() > 0 ) {
                sSamplesUpdated = sbSamplesUpdated.substring( 0, ( sbSamplesUpdated.lastIndexOf( ";" ) ) );

                StringBuilder sbDataSetToUpdate = new StringBuilder( "SELECT sa.s_sampleid, " )
                        .append( "sd.paramlistid, sd.paramlistversionid, sd.variantid, sd.dataset,   " )
                        .append( "rq.s_requestid, dept.departmentid, dept.departmentid  " )
                        .append( "FROM s_sample sa " )
                        .append( "JOIN sdidata sd ON sa.s_sampleid = sd.keyid1 AND sdcid = 'Sample' " )
                        .append( "JOIN s_request rq ON rq.s_requestid = sa.requestid " )
                        .append( "JOIN u_cbudept dept " )
                        .append( "ON dept.cbu = rq.u_requester_site " )
                        .append( "AND dept.u_sdcid = 'ParamList' " )
                        .append( "AND dept.u_keyid1 = sd.paramlistid " )
                        .append( "AND dept.u_keyid2 = sd.paramlistversionid " )
                        .append( "AND dept.u_keyid3 = sd.variantid " )
                        .append( "WHERE sa.s_sampleid IN ('" ).append( sSamplesUpdated.replaceAll( ";", "','" ) ).append( "') " )
                        .append( "AND sa.studyid is not null " )
                        .append( "ORDER BY dept.usersequence " );

                DataSet dsDataSetToUpdate = this.getQueryProcessor().getSqlDataSet( sbDataSetToUpdate.toString() );

                Logger.logDebug( this.getClass().getSimpleName(), new StringBuffer( "dsDataSetToUpdate: " ).append( dsDataSetToUpdate.getRowCount() ) );
                Logger.logDebug( this.getClass().getSimpleName(), dsDataSetToUpdate );

                if ( dsDataSetToUpdate.getRowCount() > 0 ) {
                    String sSampleids = dsDataSetToUpdate.getColumnValues( "s_sampleid", ";" );
                    String sParamlistids = dsDataSetToUpdate.getColumnValues( "paramlistid", ";" );
                    String sParamlistversionid = dsDataSetToUpdate.getColumnValues( "paramlistversionid", ";" );
                    String sVariantid = dsDataSetToUpdate.getColumnValues( "variantid", ";" );
                    String sDataset = dsDataSetToUpdate.getColumnValues( "dataset", ";" );
                    String sDepartmentid = dsDataSetToUpdate.getColumnValues( "departmentid", ";" );

                    Logger.logInfo( new StringBuffer( "Setting reviewrequiredflag to 'Y' of the following samples: " ).append( sSampleids ).toString() );

                    PropertyList plUpdateDataSetDepartment = new PropertyList();
                    plUpdateDataSetDepartment.setProperty( "sdcid", "Sample" );
                    plUpdateDataSetDepartment.setProperty( "keyid1", sSampleids );
                    plUpdateDataSetDepartment.setProperty( "paramlistid", sParamlistids );
                    plUpdateDataSetDepartment.setProperty( "paramlistversionid", sParamlistversionid );
                    plUpdateDataSetDepartment.setProperty( "variantid", sVariantid );
                    plUpdateDataSetDepartment.setProperty( "dataset", sDataset );
                    plUpdateDataSetDepartment.setProperty( "u_departmentid", sDepartmentid );
                    this.getActionProcessor().processAction( "EditDataSet", "1", plUpdateDataSetDepartment );
                }
            }

        }

        Logger.logInfo( "Sample", "Rule Sample.postEdit, Method updateLaboratoryOfDatasets END" );
    }

    @Override
    public boolean requiresBeforeEditSDIDataImage() {
        return true;
    }


    private void info( Object... o ) {
        CustomLogUtil.info( "Sample", o );
    }

    private void debug( Object... o ) {
        CustomLogUtil.debug( "Sample", o );
    }

    final void info( String title, String msg ) {
        info( new StringBuilder( title ).append( " = " ).append( msg ).toString() );
    }

    public void lg( String msg ) {
        Logger.logInfo( " Sample.java ", msg );
    }

}
