package sapphire.custom.danoneworld;


import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.text.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.action.AddSDI;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.M18NUtil;
import sapphire.util.SafeSQL;
import sapphire.util.StringUtil;
import sapphire.xml.PropertyList;

import com.labvantage.opal.util.OpalUtil;

/**
 * Interface with SAP. Automatic batches creation from information coming from a CSV file.
 *
 * @author dsoares
 * @creation 2012/06/15
 */
public class ImportBatchesFromSAP extends BaseAction {


    public ActionProcessor ap = null;

    private File fCurrentFile = null; // Current File
    private String sCurrentFileName = ""; // Current File Name
    private FileReader frCurrentFileReader = null; // Current File Reader
    private BufferedReader brCurrentBufferReader = null; // Current File Buffer Reader
    private DataSet dsCurrentFileInfo = null; // Data with all file data
    private DataSet dsExistingCompositeSampleInfo = null; // Data with existing composite sample info
    private FileWriter fwErrorFileWriter = null; // Error File Writer
    private BufferedWriter bwErrorBufferWriter = null; // Error File Buffer Writer
    private FileWriter fwLogFileWriter = null; // Log File Writer
    private BufferedWriter bwLogBufferWriter = null; // Error File Buffer Writer
    private String sCurrentLine = null; // Current File Line
    private StringBuffer sbErrorMessage = null; // StringBuffer for Error Message
    private StringBuffer sbErrorLines = null; // StringBuffer for Lines in error
    private HashMap<String, Integer> hmBatchSite = null; // HashMap( Site File Code ; Line in DataSet
    // where this information has already been
    // found)
    private HashMap<String, Integer> hmProduct = null; // HashMap( Product File Code + "|" + Supplier
    // Site File Code; Line in DataSet where this
    // information has already been found)
    private HashMap<String, Integer> hmProductForRecipeSample = null; // HashMap( Product File Code For Recipe + "|" + Supplier
    // Site File Code; Line in DataSet where this
    // information has already been found)
    private HashMap<String, Integer> hmSupplier = null; // HashMap( Supplier File Code; Line in
    // DataSet where this information has already
    // been found)
    private HashMap<String, Integer> hmSupplierSite = null; // HashMap( Supplier Site File Code; Line
    // in DataSet where this information has
    // already been found)
    private HashMap<String, Integer> hmFacility = null; // HashMap( Facility File Code; Line in
    // DataSet where this information has already
    // been found)
    private String sEmailLogFrom = "";
    private final String sSecurityUser = "BS";
    public static boolean flag_execute = false;
    public static String PROPERTY_MANUALIMPORT = "manualimport";
    public static String PROPERTY_MANUALPATH = "manualpath";
    public static String ID = "ImportBatchesFromSAP";
    public static String VERSIONID = "1";


    public void processAction( PropertyList props ) throws SapphireException {
        Logger.logInfo( this.getClass().getSimpleName(), "Action ImportBatchesFromSAP START..." );
        String sManualImport = props.getProperty( PROPERTY_MANUALIMPORT, "N" );


        if ( ImportBatchesFromSAP.flag_execute && sManualImport.equals( "N" ) ) {
            Logger.logInfo( this.getClass().getSimpleName(), "*************Cette t�che \"ImportBatchesFromSAP\" est d�j� en cours d'utilisation." );
            setError( super.getTranslationProcessor().translate( "Cette t�che \"ImportBatchesFromSAP\" est d�j� en cours d'utilisation.",
                    connectionInfo.getLanguage() ) );
            throw new SapphireException( super.getTranslationProcessor().translate( "Cette t�che \"ImportBatchesFromSAP\" est d�j� en cours d'utilisation.",
                    connectionInfo.getLanguage() ) );
        }
        else {
            Logger.logInfo( this.getClass().getSimpleName(), "Execution of the action ImportBatchesFromSAP START ..." );
            try {
                if ( sManualImport.equals( "Y" ) ) {
                    ImportBatchesFromSAP.flag_execute = true;
                }
                // OPEN CONNECTIONS
                ap = this.getActionProcessor();

                // INPUT PROPERTIES
                HashMap<String, String> hmVariables = getVariables();
                String sDirectory = hmVariables.get( "SAPInterfaceIn" );
                sEmailLogFrom = hmVariables.get( "SAPInterfaceMail" );
                ArrayList<File> alFilesToImport = new ArrayList<>();
                if ( sManualImport.equals( "Y" ) ) {
                    String sFilePath = props.getProperty( PROPERTY_MANUALPATH, "" );
                    File fManualUpload = new File( sFilePath );
                    alFilesToImport.add( fManualUpload );

                }
                else {
                    File fInDirectory = new File( sDirectory + File.separator + "IN" );
                    File[] alFilesToImportTMP = fInDirectory.listFiles();
                    alFilesToImport.addAll( Arrays.asList( fInDirectory.listFiles() ) );


                }
                Collections.sort( alFilesToImport );
                for ( int iCmptFiles = 0; iCmptFiles < alFilesToImport.size(); iCmptFiles++ ) {

                    // CURRENT FILE TREATMENT

                    hmBatchSite = new HashMap<String, Integer>();
                    hmProduct = new HashMap<String, Integer>();
                    hmProductForRecipeSample = new HashMap<String, Integer>();
                    hmSupplier = new HashMap<String, Integer>();
                    hmSupplierSite = new HashMap<String, Integer>();
                    hmFacility = new HashMap<String, Integer>();

                    sbErrorMessage = new StringBuffer();
                    sbErrorLines = new StringBuffer();
                    fCurrentFile = alFilesToImport.get( iCmptFiles );
                    sCurrentFileName = fCurrentFile.getAbsolutePath();

                    info( "File Treatment: " + sCurrentFileName );
                    if ( !fCurrentFile.isFile() ) {
                        info( sCurrentFileName + " is not a file" );
                        continue;
                    }

                    frCurrentFileReader = new FileReader( sCurrentFileName );
                    brCurrentBufferReader = new BufferedReader( frCurrentFileReader );

                    // Put all file info into DataSet dsCurrentFileInfo
                    dsCurrentFileInfo = getFileInfo( brCurrentBufferReader );
                    // Get existing composite sample info
                    dsExistingCompositeSampleInfo = getExistingCompositeSampleInfo();

                    // Close File
                    if ( frCurrentFileReader != null ) {
                        frCurrentFileReader.close();
                    }
                    if ( brCurrentBufferReader != null ) {
                        brCurrentBufferReader.close();
                    }

                    // Update Batch Site Bamboo, Reception Stage, Production Stage and Multiple Batches Per PO
                    // Flag
                    updateOrganizationInfo();

                    // Update Product Code Bamboo
                    updateProductInfo();// Update Product Code Bamboo
                    updateProductInfoForRecipeSamples();// Update Product Code Bamboo For Recipe Samples

                    // Update Supplier Code Bamboo
                    updateSupplierInfo();

                    // Update Supplier Site Code Bamboo
                    updateSupplierSiteInfo();

                    // Update Facility Code Bamboo
                    updateFacilityInfo();

                    Logger.logInfo( this.getClass().getSimpleName(), "dsCurrentFileInfo :" + dsCurrentFileInfo.getRowCount() );
                    Logger.logDebug( this.getClass().getSimpleName(), dsCurrentFileInfo );


                    for ( int iDSLine = 0; iDSLine < dsCurrentFileInfo.getRowCount(); iDSLine++ ) {

                        try {
                            if ( !dsCurrentFileInfo.getString( iDSLine, "status_line", "" ).equals( "" ) ) {
                                manageErrorLines( iDSLine, dsCurrentFileInfo.getString( iDSLine, "status_line", "" ) );
                                continue;
                            }
                            HashMap<String, String> hmBatchFound = searchBatches( iDSLine );
                            Logger.logDebug( this.getClass().getSimpleName(), "hmBatchFound :" + hmBatchFound );
                            if ( !dsCurrentFileInfo.getString( iDSLine, "status_line", "" ).equals( "" ) ) {
                                manageErrorLines( iDSLine, dsCurrentFileInfo.getString( iDSLine, "status_line", "" ) );
                                continue;
                            }
                            else if ( !hmBatchFound.get( "batchid" ).equals( "" ) ) {
                                if ( !dsCurrentFileInfo.getString( iDSLine, "status_line_bis", "" ).equals( "" ) ) {
                                    manageErrorLines( iDSLine, dsCurrentFileInfo.getString( iDSLine, "status_line_bis", "" ) );
                                    continue;
                                }

                                updateBatch( iDSLine, hmBatchFound );
                                manageSampleAtRecipeLevel( iDSLine, hmBatchFound );
                            }
                            else {
                                createBatch( iDSLine );
                            }
                        }
                        catch ( SapphireException e ) {

                            manageErrorLines( iDSLine, e.getMessage() );

                        }
                        catch ( Exception e ) {

                            manageErrorLines( iDSLine, e.getMessage() );
                        }

                    }

                    if ( sbErrorLines.length() != 0 ) {
                        manageErrorFiles( fCurrentFile );
                    }
                    // Move Current file
                    File fArchiveFile = new File(
                            sDirectory + File.separator + "ARCHIVE" + File.separator + fCurrentFile.getName() );
                    fCurrentFile.renameTo( fArchiveFile );

                }

            }
            catch ( SapphireException e ) {
                Logger.logError( this.getClass().getSimpleName(), new StringBuffer( "SapphireException: " ).append( e.getMessage() ) );
                throw new SapphireException( e.getMessage() );
            }
            catch ( Exception e ) {
                Logger.logError( this.getClass().getSimpleName(), new StringBuffer( "Exception: " ).append( e.getMessage() ) );
                throw new SapphireException( e.getMessage() );
            }
            finally {
                ImportBatchesFromSAP.flag_execute = false;
                try {

                    if ( brCurrentBufferReader != null ) {
                        brCurrentBufferReader.close();
                    }
                    if ( frCurrentFileReader != null ) {
                        frCurrentFileReader.close();
                    }
                    if ( bwErrorBufferWriter != null ) {
                        bwErrorBufferWriter.close();
                    }
                    if ( fwErrorFileWriter != null ) {
                        fwErrorFileWriter.close();
                    }
                    if ( bwLogBufferWriter != null ) {
                        bwLogBufferWriter.close();
                    }
                    if ( fwLogFileWriter != null ) {
                        fwLogFileWriter.close();
                    }
                }
                catch ( IOException e ) {
                    Logger.logError( this.getClass().getSimpleName(), new StringBuffer( "IOException: " ).append( e.getMessage() ) );
                }
            }

        }
        Logger.logInfo( this.getClass().getSimpleName(), "Action ImportBatchesFromSAP END" );
    }

    /**
     * @param brCurrentBufferReader Current File Buffer Reader
     * @return DataSet with all file information <BR>
     * - sap_event_type -> SAP Event Type <BR>
     * - flow -> Flow <BR>
     * - batch_info_3 -> Purchase order or ... <BR>
     * - product_erp_code -> Product ERP Code <BR>
     * - supplier_erp_code -> Supplier Code <BR>
     * - supplier_site_erp_code -> Supplier Site ERP Code <BR>
     * - batch_site -> Batch Site <BR>
     * - batch_erp_number -> Batch ERP Code <BR>
     * - batch_supplier_ref -> Batch Supplier Reference <BR>
     * - batch_info_10 -> ... <BR>
     * - batch_date -> Batch Date (BATCHDT) <BR>
     * - batch_time -> Batch Time <BR>
     * - facility_point_erp_code -> Facility ERP Code <BR>
     * - batch_bbd_ubd -> Batch BBD UBD Date <BR>
     * - batch_quantity -> Batch Quantity <BR>
     * - batch_quantity_units -> Batch Quantity Units <BR>
     * - batch_market_number -> Batch Market Number <BR>
     * - origin_info -> Origin Info <BR>
     * - status_line -> Status of the line (Error Id) <BR>
     * - line -> Copy of the line
     * @throws Exception
     */
    private DataSet getFileInfo( BufferedReader brCurrentBufferReader ) throws Exception {

        info( "Method getFileInfo Start" );

        int iCurrentLineNumber = 0;

        DataSet dsFileInfo = new DataSet();
        dsFileInfo.addColumn( "sap_event_type", DataSet.STRING );
        dsFileInfo.addColumn( "flow", DataSet.STRING );
        dsFileInfo.addColumn( "batch_info_3", DataSet.STRING );
        dsFileInfo.addColumn( "product_erp_code", DataSet.STRING );
        dsFileInfo.addColumn( "supplier_erp_code", DataSet.STRING );
        dsFileInfo.addColumn( "supplier_site_erp_code", DataSet.STRING );
        dsFileInfo.addColumn( "batch_site", DataSet.STRING );
        dsFileInfo.addColumn( "batch_erp_number", DataSet.STRING );
        dsFileInfo.addColumn( "batch_supplier_ref", DataSet.STRING );
        dsFileInfo.addColumn( "batch_info_10", DataSet.STRING );
        dsFileInfo.addColumn( "batch_date", DataSet.STRING );
        dsFileInfo.addColumn( "batch_time", DataSet.STRING );
        dsFileInfo.addColumn( "facility_point_erp_code", DataSet.STRING );
        dsFileInfo.addColumn( "batch_bbd_ubd", DataSet.STRING );
        dsFileInfo.addColumn( "batch_quantity", DataSet.STRING );
        dsFileInfo.addColumn( "batch_quantity_units", DataSet.STRING );
        dsFileInfo.addColumn( "batch_market_number", DataSet.STRING );
        dsFileInfo.addColumn( "origin_info", DataSet.STRING );
        dsFileInfo.addColumn( "status_line", DataSet.STRING );
        dsFileInfo.addColumn( "status_line_bis", DataSet.STRING );
        dsFileInfo.addColumn( "u_erp_class", DataSet.STRING );
        dsFileInfo.addColumn( "param_fat", DataSet.STRING );
        dsFileInfo.addColumn( "param_protein", DataSet.STRING );
        dsFileInfo.addColumn( "param_total_solid", DataSet.STRING );
        dsFileInfo.addColumn( "line", DataSet.STRING );
        dsFileInfo.addColumn( "materialdocument", DataSet.STRING );
        dsFileInfo.addColumn( "goodsrecipt_date", DataSet.STRING );
        dsFileInfo.addColumn( "purchase_doc_nbr", DataSet.STRING );
        dsFileInfo.addColumn( "recipeprodorder", DataSet.STRING );
        dsFileInfo.addColumn( "recipematerialid", DataSet.STRING );
        dsFileInfo.addColumn( "recipebatchid", DataSet.STRING );
        dsFileInfo.addColumn( "u_supplymode", DataSet.STRING );
        dsFileInfo.addColumn( "u_milktraceabilitytype", DataSet.STRING );

        while ( ( sCurrentLine = brCurrentBufferReader.readLine() ) != null ) {

            // READ LINES

            iCurrentLineNumber = dsFileInfo.addRow();

            info( "Line Treatment: " + sCurrentLine );

            String[] alCurrentLine = StringUtil.split( sCurrentLine, ";" );// .split(";", 20);
            info( "alCurrentLine.length: " + alCurrentLine.length );
            if ( alCurrentLine.length < 27 || alCurrentLine.length > 30 ) {
                // Wrong number of fields
                Logger.logError( this.getClass().getSimpleName(), new StringBuffer( "Error at line" ).append( iCurrentLineNumber ).append( ". Wrong Number of file !" ) );
                dsFileInfo.setString( iCurrentLineNumber, "status_line", "NumberOfFieldsError" );
                dsFileInfo.setString( iCurrentLineNumber, "line", sCurrentLine );
                continue;
            }

            dsFileInfo.setString( iCurrentLineNumber, "sap_event_type", alCurrentLine[0] );
            dsFileInfo.setString( iCurrentLineNumber, "flow", alCurrentLine[1] );
            dsFileInfo.setString( iCurrentLineNumber, "batch_info_3", alCurrentLine[2] );
            dsFileInfo.setString( iCurrentLineNumber, "product_erp_code", alCurrentLine[3] );
            dsFileInfo.setString( iCurrentLineNumber, "supplier_erp_code", alCurrentLine[4] );
            dsFileInfo.setString( iCurrentLineNumber, "supplier_site_erp_code", alCurrentLine[5] );
            dsFileInfo.setString( iCurrentLineNumber, "batch_site", alCurrentLine[6] );
            dsFileInfo.setString( iCurrentLineNumber, "batch_erp_number", alCurrentLine[7] );
            dsFileInfo.setString( iCurrentLineNumber, "batch_supplier_ref", alCurrentLine[8] );
            dsFileInfo.setString( iCurrentLineNumber, "batch_info_10", alCurrentLine[9] );
            dsFileInfo.setString( iCurrentLineNumber, "batch_date", alCurrentLine[10] );
            if ( !alCurrentLine[10].equals( "" ) ) {
                if ( !checkDate( alCurrentLine[10] ) ) {
                    dsFileInfo.setString( iCurrentLineNumber, "status_line", "BatchDateFormatError" );
                }
            }
            dsFileInfo.setString( iCurrentLineNumber, "batch_time", alCurrentLine[11] );
            if ( !alCurrentLine[11].equals( "" ) ) {
                if ( !checkTime( alCurrentLine[11] ) ) {
                    dsFileInfo.setString( iCurrentLineNumber, "status_line", "BatchTimeFormatError" );
                }
            }
            dsFileInfo.setString( iCurrentLineNumber, "facility_point_erp_code", alCurrentLine[12] );
            dsFileInfo.setString( iCurrentLineNumber, "batch_bbd_ubd", alCurrentLine[13] );
            if ( !alCurrentLine[13].equals( "" ) ) {
                if ( !checkDate( alCurrentLine[13] ) ) {
                    dsFileInfo.setString( iCurrentLineNumber, "status_line", "BBDUBDDateFormatError" );
                }
            }
            dsFileInfo.setString( iCurrentLineNumber, "batch_quantity", alCurrentLine[14] );
            dsFileInfo.setString( iCurrentLineNumber, "batch_quantity_units", alCurrentLine[15] );
            dsFileInfo.setString( iCurrentLineNumber, "batch_market_number", alCurrentLine[16] );
            dsFileInfo.setString( iCurrentLineNumber, "origin_info", alCurrentLine[17] );

            dsFileInfo.setString( iCurrentLineNumber, "u_erp_class", alCurrentLine[18] );
            dsFileInfo.setString( iCurrentLineNumber, "param_fat", alCurrentLine[19] );
            dsFileInfo.setString( iCurrentLineNumber, "param_protein", alCurrentLine[20] );
            dsFileInfo.setString( iCurrentLineNumber, "param_total_solid", alCurrentLine[21] );

            //add new columns SFD 036

            dsFileInfo.setString( iCurrentLineNumber, "materialdocument", alCurrentLine[22] );
            dsFileInfo.setString( iCurrentLineNumber, "goodsrecipt_date", alCurrentLine[23].equals( "00000000" ) ? "" : alCurrentLine[23] );
            if ( !alCurrentLine[23].equals( "" ) ) {
                if ( !checkDate( alCurrentLine[23] ) ) {
                    dsFileInfo.setString( iCurrentLineNumber, "status_line", "GoodRecipeDateFormatError" );
                }
            }
            dsFileInfo.setString( iCurrentLineNumber, "purchase_doc_nbr", alCurrentLine[24] );

            if ( alCurrentLine.length >= 26 ) {
                dsFileInfo.setString( iCurrentLineNumber, "recipeprodorder", alCurrentLine[25] );
            }
            if ( alCurrentLine.length >= 27 ) {
                dsFileInfo.setString( iCurrentLineNumber, "recipematerialid", alCurrentLine[26] );
            }
            if ( alCurrentLine.length >= 28 ) {
                dsFileInfo.setString( iCurrentLineNumber, "recipebatchid", alCurrentLine[27] );
            }
            if ( alCurrentLine.length >= 29 ) {
                dsFileInfo.setString( iCurrentLineNumber, "u_supplymode", alCurrentLine[28] );
            }
            if ( alCurrentLine.length >= 30 ) {
                dsFileInfo.setString( iCurrentLineNumber, "u_milktraceabilitytype", alCurrentLine[29] );
            }
            dsFileInfo.setString( iCurrentLineNumber, "line", sCurrentLine );

        }

        return dsFileInfo;

    }

    /**
     * Use to update Organization (Batch Site) information. Add 5 new columns in dsCurrentFileInfo
     * DataSet. <BR>
     * - batch_site_bamboo -> Batch Site BAMBOO Code <BR>
     * - batch_site_timezone -> Batch Site TimeZone (for dates update) <BR>
     * - reception_stage -> Batch Site Reception Stage <BR>
     * - production_stage -> Batch Site Production Stage <BR>
     * - multiple_batches_flag -> Batch Site Multiple Batches Flag
     *
     * @throws Exception
     */
    private void updateOrganizationInfo() throws Exception {

        info( "Method updateOrganizationInfo Start" );

        dsCurrentFileInfo.addColumn( "batch_site_bamboo", DataSet.STRING );
        dsCurrentFileInfo.addColumn( "batch_site_timezone", DataSet.STRING );
        dsCurrentFileInfo.addColumn( "reception_stage", DataSet.STRING );
        dsCurrentFileInfo.addColumn( "production_stage", DataSet.STRING );
        dsCurrentFileInfo.addColumn( "multiple_batches_flag", DataSet.STRING );

        for ( int i = 0; i < dsCurrentFileInfo.getRowCount(); i++ ) {

            if ( !dsCurrentFileInfo.getString( i, "status_line", "" ).equals( "" ) ) {
                continue;
            }

            // Batch Site Bamboo, Reception Stage, Production Stage and Multiple Batches Per PO Flag

            if ( hmBatchSite.containsKey( dsCurrentFileInfo.getString( i, "batch_site", "" ) ) ) {

                // Batch Site has already been searched

                int iFindRow = hmBatchSite.get( dsCurrentFileInfo.getString( i, "batch_site", "" ) ).intValue();

                if ( dsCurrentFileInfo.getString( iFindRow, "status_line", "" ).equals( "BatchSiteBambooNotFoundError" )
                        || dsCurrentFileInfo.getString( iFindRow, "status_line", "" ).equals( "BatchSiteBambooAmbigusError" )
                        || dsCurrentFileInfo.getString( iFindRow, "status_line", "" ).equals( "ReceptionStageAmbigusError" )
                        || dsCurrentFileInfo.getString( iFindRow, "status_line", "" ).equals( "ProductionStageAmbigusError" )
                        || dsCurrentFileInfo.getString( iFindRow, "status_line", "" ).equals( "MultiBatchesFlagNotFoundError" )
                        || dsCurrentFileInfo.getString( iFindRow, "status_line", "" ).equals( "MultiBatchesFlagAmbigusError" ) ) {
                    // Previous error found on Batch Site
                    dsCurrentFileInfo.setString( i, "status_line", dsCurrentFileInfo.getString( iFindRow, "status_line", "" ) );
                    continue;
                }
                else {
                    dsCurrentFileInfo.setString( i, "batch_site_bamboo", dsCurrentFileInfo.getString( iFindRow, "batch_site_bamboo", "" ) );
                    dsCurrentFileInfo.setString( i, "batch_site_timezone", dsCurrentFileInfo.getString( iFindRow, "batch_site_timezone", "" ) );
                }

            }
            else {

                // Batch Site has not already been searched

                hmBatchSite.put( dsCurrentFileInfo.getString( i, "batch_site", "" ), i );

                // Search Batch Site Bamboo in database
                StringBuilder sbSQL = new StringBuilder();
                sbSQL.append( "SELECT departmentid AS departmentid, u_timezone AS timezone " );
                sbSQL.append( "FROM department " );
                sbSQL.append( "WHERE departmentid LIKE '%-" ).append( dsCurrentFileInfo.getString( i, "batch_site", "" ) ).append( "' " );
                sbSQL.append( "AND u_level = 'Site' " );
                sbSQL.append( "AND u_type = 'Internal' " );
                DataSet dsBatchSiteBamboo = this.getQueryProcessor().getSqlDataSet( sbSQL.toString() );

                if ( dsBatchSiteBamboo.getRowCount() == 0 ) {
                    dsCurrentFileInfo.setString( i, "status_line", "BatchSiteBambooNotFoundError" );
                    continue;
                }
                else if ( dsBatchSiteBamboo.getRowCount() > 1 ) {
                    dsCurrentFileInfo.setString( i, "status_line", "BatchSiteBambooAmbigusError" );
                }
                else {
                    dsCurrentFileInfo.setString( i, "batch_site_bamboo", dsBatchSiteBamboo.getString( 0, "departmentid", "" ) );
                    dsCurrentFileInfo.setString( i, "batch_site_timezone", dsBatchSiteBamboo.getString( 0, "timezone", "" ) );
                }

            }

            // Search for Reception Stage and Production Stage

            SafeSQL safeSQL = new SafeSQL();
            StringBuilder sql = new StringBuilder();
            sql.append( "SELECT type AS type, eventtype AS eventtype, stage AS stage " );
            sql.append( "FROM u_intin " );
            sql.append( "WHERE departmentid = " ).append( safeSQL.addVar( dsCurrentFileInfo.getString( i, "batch_site_bamboo", "" ) ) ).append( " " );
            sql.append( "AND eventtype = " ).append( safeSQL.addVar( dsCurrentFileInfo.getString( i, "sap_event_type", "" ) ) ).append( " " );
            DataSet dsStage = this.getQueryProcessor().getPreparedSqlDataSet( sql.toString(), safeSQL.getValues() );

            HashMap<String, String> hmFilter = new HashMap<String, String>();
            hmFilter.put( "type", "R" );
            DataSet dsReceptionStage = dsStage.getFilteredDataSet( hmFilter );
            if ( dsReceptionStage.getRowCount() > 1 ) {
                dsCurrentFileInfo.setString( i, "status_line", "ReceptionStageAmbigusError" );
            }
            else {
                dsCurrentFileInfo.setString( i, "reception_stage", dsReceptionStage.getString( 0, "stage", "" ) );
            }

            hmFilter.put( "type", "P" );
            DataSet dsProductionStage = dsStage.getFilteredDataSet( hmFilter );
            if ( dsProductionStage.getRowCount() > 1 ) {
                dsCurrentFileInfo.setString( i, "status_line", "ProductionStageAmbigusError" );
            }
            else {
                dsCurrentFileInfo.setString( i, "production_stage", dsProductionStage.getString( 0, "stage", "" ) );
            }

            // Search for Multiple Batches Per PO Flag

            safeSQL = new SafeSQL();
            sql = new StringBuilder();
            sql.append( "SELECT multiloginflag As flag " );
            sql.append( "FROM u_intmlogin " );
            sql.append( "WHERE departmentid = " ).append( safeSQL.addVar( dsCurrentFileInfo.getString( i, "batch_site_bamboo", "" ) ) ).append( " " );
            sql.append( "AND flow = " ).append( safeSQL.addVar( dsCurrentFileInfo.getString( i, "flow", "" ) ) ).append( " " );
            DataSet dsMultipleBathesFlag = this.getQueryProcessor().getPreparedSqlDataSet( sql.toString(), safeSQL.getValues() );

            if ( dsMultipleBathesFlag.getRowCount() == 0 ) {
                dsCurrentFileInfo.setString( i, "status_line", "MultiBatchesFlagNotFoundError" );
                continue;
            }
            else if ( dsMultipleBathesFlag.getRowCount() > 1 ) {
                dsCurrentFileInfo.setString( i, "status_line", "MultiBatchesFlagAmbigusError" );
            }
            else {
                dsCurrentFileInfo.setString( i, "multiple_batches_flag", dsMultipleBathesFlag.getString( 0, "flag", "" ) );
            }

        }

    }

    /**
     * Used to update Product BAMBOO Code. Add 1 new column in dsCurrentFileInfo DataSet. <BR>
     * - product_code_bamboo -> Product BAMBOO Code
     *
     * @throws Exception
     */
    private void updateProductInfo() throws Exception {

        Logger.logInfo( "Method updateProductInfo Start" );

        dsCurrentFileInfo.addColumn( "product_code_bamboo", DataSet.STRING );

        for ( int i = 0; i < dsCurrentFileInfo.getRowCount(); i++ ) {

            if ( !dsCurrentFileInfo.getString( i, "status_line", "" ).equals( "" ) ) {
                continue;
            }

            // PRODUCT CODE BAMBOO

            StringBuilder sbProductFileKey = new StringBuilder();
            sbProductFileKey.append( dsCurrentFileInfo.getString( i, "product_erp_code", "" ) );
            sbProductFileKey.append( "|" );
            sbProductFileKey.append( dsCurrentFileInfo.getString( i, "supplier_site_erp_code", "" ) );
            sbProductFileKey.append( "|" );
            sbProductFileKey.append( dsCurrentFileInfo.getString( i, "supplier_erp_code", "" ) );
            if ( hmProduct.containsKey( sbProductFileKey.toString() ) ) {

                // Product has already been searched

                int iFindRow = hmProduct.get( sbProductFileKey.toString() ).intValue();
                if ( dsCurrentFileInfo.getString( iFindRow, "status_line", "" ).equals( "ProductCodeBambooNotFoundError" )
                        || dsCurrentFileInfo.getString( iFindRow, "status_line", "" ).equals( "ProductCodeBambooAmbigusError" ) ) {
                    dsCurrentFileInfo.setString( i, "status_line", dsCurrentFileInfo.getString( iFindRow, "status_line", "" ) );
                    continue;
                }
                else {
                    dsCurrentFileInfo.setString( i, "product_code_bamboo", dsCurrentFileInfo.getString( iFindRow, "product_code_bamboo", "" ) );
                }

            }
            else {

                // Product has not already been searched

                hmProduct.put( sbProductFileKey.toString(), i );

                SafeSQL safeSQL = new SafeSQL();
                StringBuilder sql = new StringBuilder();
                sql.append( "SELECT u_keyid1 AS productid, ISNULL(u_supplier_site_erp, 'Unknown') AS product_supplier_site, ISNULL(u_supplier_erp, 'Unknown') AS product_supplier,  " );
                sql.append( "CAST(ISNULL(batchsamplecount, 0) AS NVARCHAR) AS batchsamplecount, batchsampletemplateid " );
                sql.append( "FROM u_erpcode " );
                sql.append( "JOIN s_product ON u_keyid1 = s_productid " );
                sql.append( "WHERE u_erpnumber = " ).append( safeSQL.addVar( dsCurrentFileInfo.getString( i, "product_erp_code", "" ) ) ).append( " " );
                sql.append( "AND u_departmentid = " ).append( safeSQL.addVar( dsCurrentFileInfo.getString( i, "batch_site_bamboo", "" ) ) ).append( " " );
                sql.append( "AND u_sdcid = 'Product' " );
                sql.append( "AND u_status = 'Active' " );
                DataSet dsProductCodeBamboo = this.getQueryProcessor().getPreparedSqlDataSet( sql.toString(), safeSQL.getValues() );

                Logger.logDebug( this.getClass().getSimpleName(), "dsProductCodeBamboo:\n" + dsProductCodeBamboo );

                if ( dsProductCodeBamboo.getRowCount() == 0 ) {
                    dsCurrentFileInfo.setString( i, "status_line", "ProductCodeBambooNotFoundError" );
                    continue;
                }
                else if ( dsProductCodeBamboo.getRowCount() > 1 ) {

                    // Search with Supplier Site ERP Code
                    HashMap<String, String> hmFilter = new HashMap<String, String>();
                    hmFilter.put( "product_supplier", dsCurrentFileInfo.getString( i, "supplier_erp_code", "Unknown" ) );
                    DataSet dsProductCodeBambooBis = dsProductCodeBamboo.getFilteredDataSet( hmFilter );
                    if ( dsProductCodeBambooBis.getRowCount() == 0 ) {
                        dsCurrentFileInfo.setString( i, "status_line", "ProductCodeBambooNotFoundError" );
                    }
                    else if ( dsProductCodeBambooBis.getRowCount() > 1 ) {
                        hmFilter.put( "product_supplier_site", dsCurrentFileInfo.getString( i, "supplier_site_erp_code", "Unknown" ) );
                        DataSet dsProductCodeBambooTer = dsProductCodeBambooBis.getFilteredDataSet( hmFilter );
                        // dsCurrentFileInfo.setString(i, "status_line", "ProductCodeBambooAmbigusError");
                        if ( dsProductCodeBambooTer.getRowCount() == 0 ) {
                            dsCurrentFileInfo.setString( i, "status_line", "ProductCodeBambooNotFoundError" );
                        }
                        else if ( dsProductCodeBambooTer.getRowCount() > 1 ) {
                            dsCurrentFileInfo.setString( i, "status_line", "ProductCodeBambooAmbigusError" );
                        }
                        else {
                            dsCurrentFileInfo.setString( i, "product_code_bamboo", dsProductCodeBambooTer.getString( 0, "productid", "" ) );
                        }
                    }
                    else {
                        dsCurrentFileInfo.setString( i, "product_code_bamboo", dsProductCodeBambooBis.getString( 0, "productid", "" ) );
                    }
                }
                else {
                    dsCurrentFileInfo.setString( i, "product_code_bamboo", dsProductCodeBamboo.getString( 0, "productid", "" ) );
                }

            }
            info( "product_code_bamboo...." + dsCurrentFileInfo.getString( i, "product_code_bamboo", "" ) );
            info( "status_line..." + dsCurrentFileInfo.getString( i, "status_line", "" ) );
        }

        Logger.logInfo( "Method updateProductInfo End" );
    }

    /**
     * Used to update Product BAMBOO Code For Recipe Samples. Add 1 new column in dsCurrentFileInfo DataSet. <BR>
     * - product_code_bamboo_for_recipe_sample -> Product BAMBOO Code of the recipe sample
     *
     * @throws Exception
     */
    private void updateProductInfoForRecipeSamples() throws Exception {

        Logger.logInfo( "Method updateProductInfoForRecipeSamples Start" );

        dsCurrentFileInfo.addColumn( "product_code_bamboo_for_recipe", DataSet.STRING );

        for ( int i = 0; i < dsCurrentFileInfo.getRowCount(); i++ ) {

            if ( !dsCurrentFileInfo.getString( i, "status_line", "" ).equals( "" ) ) {
                continue;
            }

            if ( dsCurrentFileInfo.getString( i, "recipematerialid", "" ).equals( "" ) ) {
                continue;
            }

            // PRODUCT CODE BAMBOO

            StringBuilder sbProductFileKey = new StringBuilder();
            sbProductFileKey.append( dsCurrentFileInfo.getString( i, "recipematerialid", "" ) );
            sbProductFileKey.append( "|" );
            sbProductFileKey.append( dsCurrentFileInfo.getString( i, "supplier_site_erp_code", "" ) );
            sbProductFileKey.append( "|" );
            sbProductFileKey.append( dsCurrentFileInfo.getString( i, "supplier_erp_code", "" ) );
            if ( hmProductForRecipeSample.containsKey( sbProductFileKey.toString() ) ) {

                // Product has already been searched

                int iFindRow = hmProductForRecipeSample.get( sbProductFileKey.toString() ).intValue();
                if ( dsCurrentFileInfo.getString( iFindRow, "status_line_bis", "" ).equals( "ProductCodeBambooForRecipeNotFoundError" )
                        || dsCurrentFileInfo.getString( iFindRow, "status_line_bis", "" ).equals( "ProductCodeBambooForRecipeAmbigusError" ) ) {
                    dsCurrentFileInfo.setString( i, "status_line_bis", dsCurrentFileInfo.getString( iFindRow, "status_line_bis", "" ) );
                    continue;
                }
                else {
                    dsCurrentFileInfo.setString( i, "product_code_bamboo_for_recipe", dsCurrentFileInfo.getString( iFindRow, "product_code_bamboo_for_recipe", "" ) );
                    dsCurrentFileInfo.setString( i, "batchsamplecount", dsCurrentFileInfo.getString( iFindRow, "batchsamplecount", "" ) );
                    dsCurrentFileInfo.setString( i, "batchsampletemplateid", dsCurrentFileInfo.getString( iFindRow, "batchsampletemplateid", "" ) );
                }

            }
            else {

                // Product has not already been searched

                hmProductForRecipeSample.put( sbProductFileKey.toString(), i );

                SafeSQL safeSQL = new SafeSQL();
                StringBuilder sql = new StringBuilder();
                sql.append( "SELECT u_keyid1 AS productid, ISNULL(u_supplier_site_erp, 'Unknown') AS product_supplier_site, ISNULL(u_supplier_erp, 'Unknown') AS product_supplier,  " );
                sql.append( "CAST(ISNULL(batchsamplecount, 0) AS NVARCHAR) AS batchsamplecount, batchsampletemplateid " );
                sql.append( "FROM u_erpcode " );
                sql.append( "JOIN s_product ON u_keyid1 = s_productid " );
                sql.append( "WHERE u_erpnumber = " ).append( safeSQL.addVar( dsCurrentFileInfo.getString( i, "recipematerialid", "" ) ) ).append( " " );
                sql.append( "AND u_departmentid = " ).append( safeSQL.addVar( dsCurrentFileInfo.getString( i, "batch_site_bamboo", "" ) ) ).append( " " );
                sql.append( "AND u_sdcid = 'Product' " );
                sql.append( "AND u_status = 'Active' " );
                DataSet dsProductCodeBambooForRecipe = this.getQueryProcessor().getPreparedSqlDataSet( sql.toString(), safeSQL.getValues() );

                Logger.logDebug( this.getClass().getSimpleName(), "dsProductCodeBambooForRecipe:\n" + dsProductCodeBambooForRecipe );

                if ( dsProductCodeBambooForRecipe.getRowCount() == 0 ) {
                    dsCurrentFileInfo.setString( i, "status_line_bis", "ProductCodeBambooForRecipeNotFoundError" );

                    continue;
                }
                else if ( dsProductCodeBambooForRecipe.getRowCount() > 1 ) {

                    // Search with Supplier Site ERP Code
                    HashMap<String, String> hmFilter = new HashMap<String, String>();

                    hmFilter.put( "product_supplier", dsCurrentFileInfo.getString( i, "supplier_erp_code", "Unknown" ) );
                    DataSet dsProductCodeBambooForRecipeBis = dsProductCodeBambooForRecipe.getFilteredDataSet( hmFilter );
                    if ( dsProductCodeBambooForRecipeBis.getRowCount() == 0 ) {
                        dsCurrentFileInfo.setString( i, "status_line_bis", "ProductCodeBambooForRecipeNotFoundError" );
                    }
                    else if ( dsProductCodeBambooForRecipeBis.getRowCount() > 1 ) {
                        hmFilter.put( "product_supplier_site", dsCurrentFileInfo.getString( i, "supplier_site_erp_code", "Unknown" ) );
                        DataSet dsProductCodeBambooForRecipeTer = dsProductCodeBambooForRecipeBis.getFilteredDataSet( hmFilter );

                        if ( dsProductCodeBambooForRecipeTer.getRowCount() == 0 ) {
                            dsCurrentFileInfo.setString( i, "status_line_bis", "ProductCodeBambooForRecipeNotFoundError" );
                        }
                        else if ( dsProductCodeBambooForRecipeTer.getRowCount() > 1 ) {
                            dsCurrentFileInfo.setString( i, "status_line_bis", "ProductCodeBambooForRecipeAmbigusError" );
                        }
                        else {
                            dsCurrentFileInfo.setString( i, "product_code_bamboo_for_recipe", dsProductCodeBambooForRecipeTer.getString( 0, "productid", "" ) );
                            dsCurrentFileInfo.setString( i, "batchsamplecount", dsProductCodeBambooForRecipeTer.getString( 0, "batchsamplecount", "" ) );
                            dsCurrentFileInfo.setString( i, "batchsampletemplateid", dsProductCodeBambooForRecipeTer.getString( 0, "batchsampletemplateid", "" ) );
                        }
                    }
                    else {
                        dsCurrentFileInfo.setString( i, "product_code_bamboo_for_recipe", dsProductCodeBambooForRecipeBis.getString( 0, "productid", "" ) );
                        dsCurrentFileInfo.setString( i, "batchsamplecount", dsProductCodeBambooForRecipeBis.getString( 0, "batchsamplecount", "" ) );
                        dsCurrentFileInfo.setString( i, "batchsampletemplateid", dsProductCodeBambooForRecipeBis.getString( 0, "batchsampletemplateid", "" ) );
                    }
                }
                else {
                    dsCurrentFileInfo.setString( i, "product_code_bamboo_for_recipe", dsProductCodeBambooForRecipe.getString( 0, "productid", "" ) );
                    dsCurrentFileInfo.setString( i, "batchsamplecount", dsProductCodeBambooForRecipe.getString( 0, "batchsamplecount", "" ) );
                    dsCurrentFileInfo.setString( i, "batchsampletemplateid", dsProductCodeBambooForRecipe.getString( 0, "batchsampletemplateid", "" ) );
                }

            }
            info( "product_code_bamboo_for_recipe...." + dsCurrentFileInfo.getString( i, "product_code_bamboo_for_recipe", "" ) );
            info( "status_line_bis..." + dsCurrentFileInfo.getString( i, "status_line_bis", "" ) );
        }
        Logger.logInfo( "Method updateProductInfoForRecipeSamples End" );

    }

    /**
     * Used to update Supplier BAMBOO Code. Add 1 new column in dsCurrentFileInfo DataSet. <BR>
     * - supplier_code_bamboo -> Supplier BAMBOO Code
     *
     * @throws Exception
     */
    private void updateSupplierInfo() throws Exception {

        info( "Method updateSupplierInfo Start" );

        dsCurrentFileInfo.addColumn( "supplier_code_bamboo", DataSet.STRING );

        for ( int i = 0; i < dsCurrentFileInfo.getRowCount(); i++ ) {

            if ( !dsCurrentFileInfo.getString( i, "status_line", "" ).equals( "" ) || !dsCurrentFileInfo.getString( i, "flow", "" ).equals( "Reception" )
                    || dsCurrentFileInfo.getString( i, "supplier_erp_code", "" ).equals( "" ) ) {
                continue;
            }

            // SUPPLIER CODE BAMBOO

            if ( hmSupplier.containsKey( dsCurrentFileInfo.getString( i, "supplier_erp_code", "" ) ) ) {

                // Supplier has already been searched

                int iFindRow = hmSupplier.get( dsCurrentFileInfo.getString( i, "supplier_erp_code", "" ) ).intValue();
                if ( dsCurrentFileInfo.getString( iFindRow, "status_line", "" ).equals( "SupplierCodeBambooNotFoundError" )
                        || dsCurrentFileInfo.getString( iFindRow, "status_line", "" ).equals( "SupplierCodeBambooAmbigusError" ) ) {
                    dsCurrentFileInfo.setString( i, "status_line", dsCurrentFileInfo.getString( iFindRow, "status_line", "" ) );
                    continue;
                }
                else {
                    dsCurrentFileInfo.setString( i, "supplier_code_bamboo", dsCurrentFileInfo.getString( iFindRow, "supplier_code_bamboo", "" ) );
                }

            }
            else {

                // Supplier has not already been searched

                hmSupplier.put( dsCurrentFileInfo.getString( i, "supplier_erp_code", "" ), i );

                SafeSQL safeSQL = new SafeSQL();
                StringBuilder sql = new StringBuilder();
                sql.append( "SELECT u_keyid1 AS supplierid " );
                sql.append( "FROM u_erpcode " );
                sql.append( "WHERE u_erpnumber = " ).append( safeSQL.addVar( dsCurrentFileInfo.getString( i, "supplier_erp_code", "" ) ) ).append( " " );
                sql.append( "AND u_departmentid = " ).append( safeSQL.addVar( dsCurrentFileInfo.getString( i, "batch_site_bamboo", "" ) ) ).append( " " );
                sql.append( "AND u_sdcid = 'Supplier' " );
                sql.append( "AND u_status = 'Active' " );
                DataSet dsSupplierCodeBambo = this.getQueryProcessor().getPreparedSqlDataSet( sql.toString(), safeSQL.getValues() );
                if ( dsSupplierCodeBambo.getRowCount() == 0 ) {
                    dsCurrentFileInfo.setString( i, "status_line", "SupplierCodeBambooNotFoundError" );
                    continue;
                }
                else if ( dsSupplierCodeBambo.getRowCount() > 1 ) {
                    dsCurrentFileInfo.setString( i, "status_line", "SupplierCodeBambooAmbigusError" );
                }
                else {
                    dsCurrentFileInfo.setString( i, "supplier_code_bamboo", dsSupplierCodeBambo.getString( 0, "supplierid", "" ) );
                }

            }

        }

    }

    /**
     * Used to update Supplier Site BAMBOO Code. Add 1 new column in dsCurrentFileInfo DataSet. <BR>
     * - supplier_site_code_bamboo -> Supplier BAMBOO Code
     *
     * @throws Exception
     */
    private void updateSupplierSiteInfo() throws Exception {

        info( "Method updateSupplierSiteInfo Start" );

        dsCurrentFileInfo.addColumn( "supplier_site_code_bamboo", DataSet.STRING );

        for ( int i = 0; i < dsCurrentFileInfo.getRowCount(); i++ ) {

            if ( !dsCurrentFileInfo.getString( i, "status_line", "" ).equals( "" ) || !dsCurrentFileInfo.getString( i, "flow", "" ).equals( "Reception" )
                    || dsCurrentFileInfo.getString( i, "supplier_site_erp_code", "" ).equals( "" ) ) {
                continue;
            }

            if ( hmSupplierSite.containsKey( dsCurrentFileInfo.getString( i, "supplier_site_erp_code", "" ) ) ) {

                // Supplier Site has already been searched

                int iFindRow = hmSupplierSite.get( dsCurrentFileInfo.getString( i, "supplier_site_erp_code", "" ) ).intValue();
                if ( dsCurrentFileInfo.getString( iFindRow, "status_line", "" ).equals( "SupplierSiteCodeBambooNotFoundError" )
                        || dsCurrentFileInfo.getString( iFindRow, "status_line", "" ).equals( "SupplierCodeSiteBambooAmbigusError" ) ) {
                    dsCurrentFileInfo.setString( i, "status_line", dsCurrentFileInfo.getString( iFindRow, "status_line", "" ) );
                    continue;
                }
                else {
                    dsCurrentFileInfo.setString( i, "supplier_site_code_bamboo", dsCurrentFileInfo.getString( iFindRow, "supplier_site_code_bamboo", "" ) );
                }

            }
            else {

                // Supplier Site has not already been searched

                hmSupplierSite.put( dsCurrentFileInfo.getString( i, "supplier_site_erp_code", "" ), i );

                SafeSQL safeSQL = new SafeSQL();
                StringBuilder sql = new StringBuilder();
                sql.append( "SELECT u_keyid1 AS suppliersiteid " );
                sql.append( "FROM u_erpcode " );
                sql.append( "WHERE u_erpnumber = " ).append( safeSQL.addVar( dsCurrentFileInfo.getString( i, "supplier_site_erp_code", "" ) ) ).append( " " );
                sql.append( "AND u_departmentid = " ).append( safeSQL.addVar( dsCurrentFileInfo.getString( i, "batch_site_bamboo", "" ) ) ).append( " " );
                sql.append( "AND u_sdcid = 'SupplierSite' " );
                sql.append( "AND u_status = 'Active' " );
                DataSet dsSupplierCodeBambo = this.getQueryProcessor().getPreparedSqlDataSet( sql.toString(), safeSQL.getValues() );

                if ( dsSupplierCodeBambo.getRowCount() == 0 ) {
                    dsCurrentFileInfo.setString( i, "status_line", "SupplierSiteCodeBambooNotFoundError" );
                    continue;
                }
                else if ( dsSupplierCodeBambo.getRowCount() > 1 ) {
                    dsCurrentFileInfo.setString( i, "status_line", "SupplierCodeSiteBambooAmbigusError" );
                }
                else {
                    dsCurrentFileInfo.setString( i, "supplier_site_code_bamboo", dsSupplierCodeBambo.getString( 0, "suppliersiteid", "" ) );
                }

            }

        }

    }

    /**
     * Updates DataSet dsCurrentFileInfo with Facility BAMBOO Code. Add 1 new column in
     * dsCurrentFileInfo DataSet. <BR>
     * - facility_code_bamboo -> Supplier BAMBOO Code
     *
     * @throws Exception
     */
    private void updateFacilityInfo() throws Exception {

        info( "Method updateFacilityInfo Start" );

        dsCurrentFileInfo.addColumn( "facility_code_bamboo", DataSet.STRING );

        for ( int i = 0; i < dsCurrentFileInfo.getRowCount(); i++ ) {

            if ( !dsCurrentFileInfo.getString( i, "status_line", "" ).equals( "" ) || dsCurrentFileInfo.getString( i, "facility_point_erp_code", "" ).equals( "" ) ) {
                continue;
            }

            if ( hmFacility.containsKey( dsCurrentFileInfo.getString( i, "facility_point_erp_code", "" ) ) ) {

                // Facility Point has already been searched

                int iFindRow = hmFacility.get( dsCurrentFileInfo.getString( i, "facility_point_erp_code", "" ) ).intValue();
                if ( dsCurrentFileInfo.getString( iFindRow, "status_line", "" ).equals( "FacilityCodeBambooNotFoundError" )
                        || dsCurrentFileInfo.getString( iFindRow, "status_line", "" ).equals( "FacilityCodeBambooAmbigusError" ) ) {
                    dsCurrentFileInfo.setString( i, "status_line", dsCurrentFileInfo.getString( iFindRow, "status_line", "" ) );
                    continue;
                }
                else {
                    dsCurrentFileInfo.setString( i, "facility_code_bamboo", dsCurrentFileInfo.getString( iFindRow, "facility_code_bamboo", "" ) );
                }

            }
            else {

                // Facility Point has not already been searched

                hmFacility.put( dsCurrentFileInfo.getString( i, "facility_point_erp_code", "" ), i );

                SafeSQL safeSQL = new SafeSQL();
                StringBuilder sql = new StringBuilder();
                sql.append( "SELECT s_samplepointid AS facilityid " );
                sql.append( "FROM s_samplepoint " );
                sql.append( "WHERE u_erp_code = " ).append( safeSQL.addVar( dsCurrentFileInfo.getString( i, "facility_point_erp_code", "" ) ) ).append( " " );
                DataSet dsPFacilityCodeBambo = this.getQueryProcessor().getPreparedSqlDataSet( sql.toString(), safeSQL.getValues() );
                Logger.logInfo( "SQL = " + sql.toString() );
                if ( dsPFacilityCodeBambo.getRowCount() == 0 ) {
                    dsCurrentFileInfo.setString( i, "status_line", "FacilityCodeBambooNotFoundError" );
                    continue;
                }
                else if ( dsPFacilityCodeBambo.getRowCount() > 1 ) {
                    dsCurrentFileInfo.setString( i, "status_line", "FacilityCodeBambooAmbigusError" );
                }
                else {
                    dsCurrentFileInfo.setString( i, "facility_code_bamboo", dsPFacilityCodeBambo.getString( 0, "facilityid", "" ) );
                }
            }

        }
        info( "Method updateFacilityInfo END" );
    }

    /**
     * Searches a Batch corresponding to File Current Line Info
     *
     * @param iDSLine File Current Line
     * @return HaspMap with Batch Found (Batch Id, Batch ERP Code)
     * @throws Exception
     */
    private HashMap<String, String> searchBatches( int iDSLine ) throws Exception {
        Logger.logInfo( this.getClass().getSimpleName(), "Method searchBatches START..." );

        HashMap<String, String> hmBatchFound = new HashMap<>();
        hmBatchFound.put( "batchid", "" );
        hmBatchFound.put( "erpnumber", "" );
        hmBatchFound.put( "productionstage", "" );
        hmBatchFound.put( "recipeprodorder", "" );
        hmBatchFound.put( "recipematerialid", "" );
        hmBatchFound.put( "recipebatchid", "" );


        // Search Batches in Bamboo

        SafeSQL safeSQL = new SafeSQL();
        StringBuilder sql = new StringBuilder();
        sql.append( "SELECT s_batchid AS batchid, ISNULL(u_erp_code, 'Unknown') AS erpnumber, u_erp_class AS erpclass, batchdt AS batchdt, " );
        sql.append( "u_productionstage as productionstage, batchdesc, u_quantity as quantity, u_quantity_units as quantity_units, " );
        sql.append( "u_recipeprodorder AS recipeprodorder, u_recipematerialid AS recipematerialid, u_recipebatchid AS recipebatchid " );
        sql.append( "FROM s_batch " );

        String sapEventType = dsCurrentFileInfo.getString( iDSLine, "sap_event_type", "" );

        if ( sapEventType.equals( "01" ) ) {
            sql.append( "WHERE u_purchase_order = " ).append( safeSQL.addVar( dsCurrentFileInfo.getString( iDSLine, "batch_info_3", "" ) ) ).append( " " );
        }
        else if ( sapEventType.equals( "02" ) ) {
            sql.append( "WHERE u_suppliercoanumber = " ).append( safeSQL.addVar( dsCurrentFileInfo.getString( iDSLine, "batch_info_3", "" ) ) ).append( " " );
        }
        else {
            sql.append( "WHERE u_workorderid = " ).append( safeSQL.addVar( dsCurrentFileInfo.getString( iDSLine, "batch_info_3", "" ) ) ).append( " " );
        }

        sql.append( "AND productid = " ).append( safeSQL.addVar( dsCurrentFileInfo.getString( iDSLine, "product_code_bamboo", "" ) ) ).append( " " );

        if ( dsCurrentFileInfo.getString( iDSLine, "flow", "" ).equals( "Reception" ) ) {
            if ( !dsCurrentFileInfo.getString( iDSLine, "supplier_code_bamboo", "" ).equals( "" ) ) {
                sql.append( "AND u_supplierid = " ).append( safeSQL.addVar( dsCurrentFileInfo.getString( iDSLine, "supplier_code_bamboo", "" ) ) ).append( " " );
            }
            else {
                sql.append( "AND u_supplierid is null " );
            }
            if ( !dsCurrentFileInfo.getString( iDSLine, "supplier_site_code_bamboo", "" ).equals( "" ) ) {
                sql.append( "AND u_suppliersiteid = " ).append( safeSQL.addVar( dsCurrentFileInfo.getString( iDSLine, "supplier_site_code_bamboo", "" ) ) ).append( " " );
            }
            else {
                sql.append( "AND u_suppliersiteid is null " );
            }
        }

        if ( dsCurrentFileInfo.getString( iDSLine, "multiple_batches_flag", "" ).equals( "Y" ) ) {
            if ( !dsCurrentFileInfo.getString( iDSLine, "batch_erp_number", "" ).equals( "" ) ) {
                sql.append( "AND (u_erp_code = " ).append( safeSQL.addVar( dsCurrentFileInfo.getString( iDSLine, "batch_erp_number", "" ) ) ).append( " or u_erp_code is null) " );
            }
            else {
                sql.append( "AND u_erp_code is null " );
            }
        }

        sql.append( "AND securitydepartment = " ).append( safeSQL.addVar( dsCurrentFileInfo.getString( iDSLine, "batch_site_bamboo", "" ) ) ).append( " " );
        sql.append( "AND batchstatus <> 'C' " );
        DataSet dsBatches = this.getQueryProcessor().getPreparedSqlDataSet( sql.toString(), safeSQL.getValues() );
        Logger.logDebug( this.getClass().getSimpleName(), "dsBatches :" + dsBatches.getRowCount() );
        Logger.logDebug( this.getClass().getSimpleName(), dsBatches );


        if ( dsBatches.getRowCount() == 0 ) {
            Logger.logInfo( this.getClass().getSimpleName(), "Method searchBatches END" );
            return hmBatchFound;
        }
        // Batches are found...
        M18NUtil m18n = new M18NUtil( connectionInfo );

        if ( dsCurrentFileInfo.getString( iDSLine, "multiple_batches_flag", "" ).equals( "Y" ) ) {
            Logger.logDebug( this.getClass().getSimpleName(), "Multiple batch Flag !" );
            HashMap<String, String> hmFilter = new HashMap<>();
            // Multiple Batched Per PO Flag = Yes Then Search Batch with the same ERP Code Number
            if ( !dsCurrentFileInfo.getString( iDSLine, "batch_erp_number", "" ).equals( "" ) ) {
                Logger.logDebug( this.getClass().getSimpleName(), "batch_erp_number not empty" );
                if ( dsBatches.getRowCount() > 0 ) {
                    if ( dsBatches.getCalendar( 0, "batchdt" ) == null ) {
                        dsCurrentFileInfo.setString( iDSLine, "status_line", "BatchDateNull" );
                        Logger.logInfo( this.getClass().getSimpleName(), "Method searchBatches END" );
                        return hmBatchFound;
                    }
                    else {
                        Logger.logDebug( this.getClass().getSimpleName(), "Multiple Batches found" );
                        hmBatchFound.put( "batchid", dsBatches.getString( 0, "batchid", "" ) );
                        hmBatchFound.put( "erpnumber", dsBatches.getString( 0, "erpnumber", "" ) );
                        hmBatchFound.put( "productionstage", dsBatches.getString( 0, "productionstage", "" ) );
                        hmBatchFound.put( "batchdesc", dsBatches.getString( 0, "batchdesc", "" ) );
                        hmBatchFound.put( "quantity", new Double( dsBatches.getDouble( 0, "quantity" ) ).toString() );
                        hmBatchFound.put( "quantity_units", dsBatches.getString( 0, "quantity_units", "" ) );
                        hmBatchFound.put( "batchdt", new StringBuffer( m18n.format( dsBatches.getCalendar( 0, "batchdt" ) ) ).toString() );
                        hmBatchFound.put( "erpclass", dsBatches.getString( 0, "erpclass", "" ) );
                        hmBatchFound.put( "recipeprodorder", dsBatches.getString( 0, "recipeprodorder", "" ) );
                        hmBatchFound.put( "recipematerialid", dsBatches.getString( 0, "recipematerialid", "" ) );
                        hmBatchFound.put( "recipebatchid", dsBatches.getString( 0, "recipebatchid", "" ) );
                        Logger.logInfo( this.getClass().getSimpleName(), "Method searchBatches END" );
                        return hmBatchFound;
                    }
                }
            }

            // Search the oldest Batch with Batch ERP Code empty
            dsBatches.sort( "batchdt" );
            hmFilter.put( "erpnumber", "Unknown" );
            DataSet dsBatchWithNoERPCode = dsBatches.getFilteredDataSet( hmFilter );
            Logger.logDebug( this.getClass().getSimpleName(), "dsBatchWithNoERPCode :" + dsBatchWithNoERPCode.getRowCount() );
            Logger.logDebug( this.getClass().getSimpleName(), dsBatchWithNoERPCode );
            if ( dsBatchWithNoERPCode.getRowCount() > 0 ) {
                if ( dsBatchWithNoERPCode.getCalendar( 0, "batchdt" ) == null ) {
                    dsCurrentFileInfo.setString( iDSLine, "status_line", "BatchDateNull" );
                    Logger.logInfo( this.getClass().getSimpleName(), "Method searchBatches END" );
                    return hmBatchFound;
                }
                else {
                    hmBatchFound.put( "batchid", dsBatchWithNoERPCode.getString( 0, "batchid", "" ) );
                    hmBatchFound.put( "productionstage", dsBatchWithNoERPCode.getString( 0, "productionstage", "" ) );
                    hmBatchFound.put( "erpnumber", "" );
                    hmBatchFound.put( "batchdesc", dsBatchWithNoERPCode.getString( 0, "batchdesc", "" ) );
                    hmBatchFound.put( "quantity", new Double( dsBatchWithNoERPCode.getDouble( 0, "quantity" ) ).toString() );
                    hmBatchFound.put( "quantity_units", dsBatchWithNoERPCode.getString( 0, "quantity_units", "" ) );
                    hmBatchFound.put( "batchdt", new StringBuffer( m18n.format( dsBatchWithNoERPCode.getCalendar( 0, "batchdt" ) ) ).toString() );
                    hmBatchFound.put( "erpclass", dsBatchWithNoERPCode.getString( 0, "erpclass", "" ) );
                    hmBatchFound.put( "recipeprodorder", dsBatchWithNoERPCode.getString( 0, "recipeprodorder", "" ) );
                    hmBatchFound.put( "recipematerialid", dsBatchWithNoERPCode.getString( 0, "recipematerialid", "" ) );
                    hmBatchFound.put( "recipebatchid", dsBatchWithNoERPCode.getString( 0, "recipebatchid", "" ) );
                    Logger.logInfo( this.getClass().getSimpleName(), "Method searchBatches END" );
                    return hmBatchFound;
                }
            }
            else {
                Logger.logInfo( this.getClass().getSimpleName(), "Method searchBatches END" );
                return hmBatchFound;
            }
        }
        else {
            Logger.logDebug( this.getClass().getSimpleName(), "No multiBatch" );
            // Return oldest Batch found
            dsBatches.sort( "batchdt" );

            if ( dsBatches.getCalendar( 0, "batchdt" ) == null ) {
                dsCurrentFileInfo.setString( iDSLine, "status_line", "BatchDateNull" );
                Logger.logInfo( this.getClass().getSimpleName(), "Method searchBatches END" );
                return hmBatchFound;
            }
            else {
                hmBatchFound.put( "batchid", dsBatches.getString( 0, "batchid", "" ) );
                hmBatchFound.put( "erpnumber", dsBatches.getString( 0, "batch_erp_code", "" ) );
                hmBatchFound.put( "productionstage", dsBatches.getString( 0, "productionstage", "" ) );
                hmBatchFound.put( "batchdesc", dsBatches.getString( 0, "batchdesc", "" ) );
                hmBatchFound.put( "quantity", dsBatches.getValue( 0, "quantity", "" ) );
                hmBatchFound.put( "quantity", new Double( dsBatches.getDouble( 0, "quantity" ) ).toString() );
                hmBatchFound.put( "batchdt", new StringBuffer( m18n.format( dsBatches.getCalendar( 0, "batchdt" ) ) ).toString() );
                hmBatchFound.put( "erpclass", dsBatches.getString( 0, "erpclass", "" ) );
                hmBatchFound.put( "recipeprodorder", dsBatches.getString( 0, "recipeprodorder", "" ) );
                hmBatchFound.put( "recipematerialid", dsBatches.getString( 0, "recipematerialid", "" ) );
                hmBatchFound.put( "recipebatchid", dsBatches.getString( 0, "recipebatchid", "" ) );
                Logger.logInfo( this.getClass().getSimpleName(), "Method searchBatches END" );
                return hmBatchFound;
            }
        }


    }

    /**
     * Update Batch for the current file line
     *
     * @param iDSLine      Current File Line
     * @param hmBatchFound
     * @throws Exception
     */
    private void updateBatch( int iDSLine, HashMap<String, String> hmBatchFound ) throws Exception {
        Logger.logInfo( this.getClass().getSimpleName(), "Method updateBatch Start" );


        String sBatchId = hmBatchFound.get( "batchid" );
        String sErpnumber = hmBatchFound.get( "erpnumber" );
        String sProductionstage = hmBatchFound.get( "productionstage" );
        String sBatchdesc = hmBatchFound.get( "batchdesc" );
        String sQuantity = hmBatchFound.get( "quantity" );
        String sQuantityUnits = hmBatchFound.get( "quantity_units" );
        String sBatchdtFound = hmBatchFound.get( "batchdt" );
        String sErpClass = hmBatchFound.get( "erpclass" );
        String sRecipeprodorder = hmBatchFound.get( "recipeprodorder" );
        String sRecipematerialid = hmBatchFound.get( "recipematerialid" );
        String sRecipebatchid = hmBatchFound.get( "recipebatchid" );

        String sErpnumberFile = dsCurrentFileInfo.getString( iDSLine, "batch_erp_number", "" );
        String sQuantityFile = dsCurrentFileInfo.getString( iDSLine, "batch_quantity", "" );
        String sQuantityUnitsFile = dsCurrentFileInfo.getString( iDSLine, "batch_quantity_units", "" );
        String sErpClassFile = dsCurrentFileInfo.getString( iDSLine, "u_erp_class", "" );

        String sRecipeprodorderFile = dsCurrentFileInfo.getString( iDSLine, "recipeprodorder", "" );
        String sRecipematerialidFile = dsCurrentFileInfo.getString( iDSLine, "recipematerialid", "" );
        String sRecipebatchidFile = dsCurrentFileInfo.getString( iDSLine, "recipebatchid", "" );


        boolean bEdit = false;


        Logger.logDebug( this.getClass().getSimpleName(), "Update Batch " + sBatchId );


        // Update Existing Batch
        ActionBlock updateBatch = new ActionBlock();
        updateBatch.setAction( "editBatch", "EditSDI", "1" );
        updateBatch.setActionProperty( "editBatch", "sdcid", "Batch" );
        updateBatch.setActionProperty( "editBatch", "keyid1", sBatchId );

        String sCreateDt =
                getLocalDate( TimeZone.getTimeZone( dsCurrentFileInfo.getString( iDSLine, "batch_site_timezone", "" ) ),
                        dsCurrentFileInfo.getString( iDSLine, "batch_date", "" ), dsCurrentFileInfo.getString( iDSLine, "batch_time", "" ) );

        if ( !sCreateDt.equals( "" ) && !sCreateDt.equals( sBatchdtFound ) ) {
            updateBatch.setActionProperty( "editBatch", "batchdt", sCreateDt );
            bEdit = true;
        }


        info( "Double" );
        Double dQuantityFile = new Double( Double.parseDouble( sQuantityFile ) );
        Logger.logDebug( this.getClass().getSimpleName(), "dQuantityFile :" + dQuantityFile );
        Double dQuantity = new Double( Double.parseDouble( sQuantity ) );
        Logger.logDebug( this.getClass().getSimpleName(), "dQuantity :" + dQuantity );
        if ( !sQuantityFile.equals( "" ) && !dQuantityFile.equals( dQuantity ) ) {
            updateBatch.setActionProperty( "editBatch", "u_quantity", sQuantityFile );
            bEdit = true;
        }

        if ( !sQuantityUnitsFile.equals( "" ) && !sQuantityUnitsFile.equals( sQuantityUnits ) ) {
            updateBatch.setActionProperty( "editBatch", "u_quantity_units", sQuantityUnitsFile );
            bEdit = true;
        }


        if ( !sErpnumberFile.equals( "" ) && !sErpnumber.equals( sErpnumberFile ) ) {
            updateBatch.setActionProperty( "editBatch", "u_erp_code", sErpnumberFile );
            bEdit = true;
        }

        if ( !sErpClassFile.equals( "" ) && !sErpClass.equals( sErpClassFile ) ) {
            updateBatch.setActionProperty( "editBatch", "u_erp_class", sErpClassFile );
            bEdit = true;
        }

        if ( !sRecipeprodorderFile.equals( "" ) && !sRecipeprodorder.equals( sRecipeprodorderFile ) ) {
            updateBatch.setActionProperty( "editBatch", "u_recipeprodorder", sRecipeprodorderFile );
            bEdit = true;
        }

        if ( !sRecipematerialidFile.equals( "" ) && !sRecipematerialid.equals( sRecipematerialidFile ) ) {
            updateBatch.setActionProperty( "editBatch", "u_recipematerialid", sRecipematerialidFile );
            bEdit = true;
        }

        if ( !sRecipebatchidFile.equals( "" ) && !sRecipebatchid.equals( sRecipebatchidFile ) ) {
            updateBatch.setActionProperty( "editBatch", "u_recipebatchid", sRecipebatchidFile );
            bEdit = true;
        }

		/*
		Mantis 29223
		*/
        String sapVendorBatch = dsCurrentFileInfo.getString( iDSLine, "batch_info_10", "" );
        String sapEventType = dsCurrentFileInfo.getString( iDSLine, "sap_event_type", "" );
        String sapDepartment = dsCurrentFileInfo.getString( iDSLine, "batch_site_bamboo", "" );
        if ( !sapEventType.equals( "" ) && !sapEventType.equals( "01" ) && !sapEventType.equals( "02" )
                && ( sapDepartment.equals( "B-FR-3002" ) || sapDepartment.equals( "B-FR-3202" ) ) ) {
            updateBatch.setActionProperty( "editBatch", "u_vendor_batch", sapVendorBatch );
            bEdit = true;
        }
        /* Mantis 29223 */
        String sSupplymode = dsCurrentFileInfo.getString( iDSLine, "u_supplymode", "" );
        String sMilkTracea = dsCurrentFileInfo.getString( iDSLine, "u_milktraceabilitytype", "" );
        if ( sapEventType.equals( "01" ) || sapEventType.equals( "02" ) ) {
            updateBatch.setActionProperty( "editBatch", "u_supplymode", sSupplymode );
            updateBatch.setActionProperty( "editBatch", "u_milktraceabilitytype", sMilkTracea );
            bEdit = true;
        }

        Logger.logDebug( this.getClass().getSimpleName(), new StringBuffer( "Batch Id = " ).append( sBatchId ) );
        Logger.logDebug( this.getClass().getSimpleName(), new StringBuffer( "Batch Production Stage = " ).append( hmBatchFound.get( "productionstage" ) ) );
        Logger.logDebug( this.getClass().getSimpleName(), new StringBuffer( "New Batch Production Stage = " ).append( dsCurrentFileInfo.getString( iDSLine, "production_stage", "" ) ) );


        String sProductERPCodeFile = dsCurrentFileInfo.getString( iDSLine, "product_erp_code", "" );

        String sNewBatchDesc = "Auto " + sErpnumberFile + " / " + sProductERPCodeFile;
        if ( !sNewBatchDesc.equals( sBatchdesc ) ) {

            updateBatch.setActionProperty( "editBatch", "batchdesc", sNewBatchDesc );
            bEdit = true;

            SafeSQL safeSQL = new SafeSQL();
            StringBuilder sbSQL = new StringBuilder();
            sbSQL.append( "SELECT s_sampleid " );
            sbSQL.append( "FROM s_sample " );
            sbSQL.append( "WHERE batchid = " ).append( safeSQL.addVar( sBatchId ) ).append( " " );
            sbSQL.append( " AND sampletypeid = 'Production Sample' " );
            DataSet dsSampleLinkedToBatch = this.getQueryProcessor().getPreparedSqlDataSet( sbSQL.toString(), safeSQL.getValues() );
            Logger.logDebug( this.getClass().getSimpleName(), "dsSampleLinkedToBatch :" + dsSampleLinkedToBatch.getRowCount() );
            Logger.logDebug( this.getClass().getSimpleName(), dsSampleLinkedToBatch );


            if ( dsSampleLinkedToBatch.getRowCount() > 0 ) {

                StringBuilder sbSampleDesc =
                        new StringBuilder( 50 ).append( "Auto " ).append( sBatchId ).append( " (" ).append( sErpnumberFile ).append( " / " ).append( sProductERPCodeFile ).append(
                                ')' );

                String sAN = "UpdateSampleDesc";
                updateBatch.setAction( sAN, "EditSDI", "1" );
                updateBatch.setActionProperty( sAN, "sdcid", "Sample" );
                updateBatch.setActionProperty( sAN, "keyid1", dsSampleLinkedToBatch.getColumnValues( "s_sampleid", ";" ) );
                updateBatch.setActionProperty( sAN, "sampledesc", sbSampleDesc.toString() );
                updateBatch.setActionProperty( sAN, "u_erp_number", sErpnumberFile );

            }

        }

        if ( bEdit ) {
            info( "The infos on the batch are not the same that in the file" );
            ap.processActionBlock( updateBatch, true );
        }
        else {
            info( "The infos on the batch are the same that in the file" );
        }

        updateDataItem( sBatchId, iDSLine );

        Logger.logInfo( this.getClass().getSimpleName(), "Method updateBatch END" );

    }

    /**
     * Batch creation for the current file line
     *
     * @param iDSLine Current File Line
     * @throws Exception
     */
    private void createBatch( int iDSLine ) throws Exception {

        Logger.logInfo( this.getClass().getSimpleName(), "Method createBatch START..." );
        String sSAPEventType = dsCurrentFileInfo.getString( iDSLine, "sap_event_type", "" );
        String sBatchSiteBAMBOO = dsCurrentFileInfo.getString( iDSLine, "batch_site_bamboo", "" );
        // Create New Batch

        ActionBlock addBatch = new ActionBlock();

        addBatch.setAction( "addBatch", "AddSDI", "1" );
        addBatch.setActionProperty( "addBatch", "sdcid", "Batch" );
        addBatch.setActionProperty(
                "addBatch",
                "batchdesc",
                "Auto " + dsCurrentFileInfo.getString( iDSLine, "batch_erp_number", "" ) + " / " + dsCurrentFileInfo.getString( iDSLine, "product_erp_code", "" ) ); // 26/09/12
        // ADDED By
        // SM Mantis
        // 4621

        if ( !dsCurrentFileInfo.getString( iDSLine, "batch_info_3", "" ).equals( "" ) ) {
            if ( sSAPEventType.equals( "01" ) ) {
                addBatch.setActionProperty( "addBatch", "u_purchase_order", dsCurrentFileInfo.getString( iDSLine, "batch_info_3", "" ) );
            }
            else if ( sSAPEventType.equals( "02" ) ) {
                addBatch.setActionProperty( "addBatch", "u_suppliercoanumber", dsCurrentFileInfo.getString( iDSLine, "batch_info_3", "" ) );
            }
            else {
                addBatch.setActionProperty( "addBatch", "u_workorderid", dsCurrentFileInfo.getString( iDSLine, "batch_info_3", "" ) );
            }
        }
        addBatch.setActionProperty( "addBatch", "productid", dsCurrentFileInfo.getString( iDSLine, "product_code_bamboo", "" ) );
        if ( !dsCurrentFileInfo.getString( iDSLine, "supplier_code_bamboo", "" ).equals( "" ) ) {
            addBatch.setActionProperty( "addBatch", "u_supplierid", dsCurrentFileInfo.getString( iDSLine, "supplier_code_bamboo", "" ) );
        }
        if ( !dsCurrentFileInfo.getString( iDSLine, "supplier_site_code_bamboo", "" ).equals( "" ) ) {
            addBatch.setActionProperty( "addBatch", "u_suppliersiteid", dsCurrentFileInfo.getString( iDSLine, "supplier_site_code_bamboo", "" ) );
        }
        addBatch.setActionProperty( "addBatch", "securitydepartment", sBatchSiteBAMBOO );
        addBatch.setActionProperty( "addBatch", "securityuser", sSecurityUser );
        addBatch.setActionProperty( "addBatch", "u_erp_code", dsCurrentFileInfo.getString( iDSLine, "batch_erp_number", "" ) );
        if ( !dsCurrentFileInfo.getString( iDSLine, "batch_supplier_ref", "" ).equals( "" ) ) {
            addBatch.setActionProperty( "addBatch", "u_supplier_ref", dsCurrentFileInfo.getString( iDSLine, "batch_supplier_ref", "" ) );
        }
        if ( !dsCurrentFileInfo.getString( iDSLine, "batch_info_10", "" ).equals( "" ) ) {
            if ( sSAPEventType.equals( "01" ) || sSAPEventType.equals( "02" ) ) {
                addBatch.setActionProperty( "addBatch", "u_supplierlotnumber", dsCurrentFileInfo.getString( iDSLine, "batch_info_10", "" ) );
            }
            else {
                /*Mantis 29223*/
                if ( sBatchSiteBAMBOO.equals( "B-FR-3202" ) || sBatchSiteBAMBOO.equals( "B-FR-3002" ) ) {
                    addBatch.setActionProperty( "addBatch", "u_vendor_batch", dsCurrentFileInfo.getString( iDSLine, "batch_info_10", "" ) );
                }
                /*Mantis 29223*/
            }

        }
        if ( !dsCurrentFileInfo.getString( iDSLine, "u_supplymode", "" ).equals( "" ) ) {
            if ( sSAPEventType.equals( "01" ) || sSAPEventType.equals( "02" ) ) {
                addBatch.setActionProperty( "addBatch", "u_supplymode", dsCurrentFileInfo.getString( iDSLine, "u_supplymode", "" ) );
            }

        }
        if ( !dsCurrentFileInfo.getString( iDSLine, "u_milktraceabilitytype", "" ).equals( "" ) ) {
            if ( sSAPEventType.equals( "01" ) || sSAPEventType.equals( "02" ) ) {
                addBatch.setActionProperty( "addBatch", "u_milktraceabilitytype", dsCurrentFileInfo.getString( iDSLine, "u_milktraceabilitytype", "" ) );
            }

        }
        if ( !dsCurrentFileInfo.getString( iDSLine, "facility_point_erp_code", "" ).equals( "" ) ) {
            addBatch.setActionProperty( "addBatch", "u_production_line", dsCurrentFileInfo.getString( iDSLine, "facility_code_bamboo", "" ) );
        }


        //BAMBOO-388
        if ( !dsCurrentFileInfo.getString( iDSLine, "batch_bbd_ubd", "" ).equals( "" ) ) {
            String sBDDUBDDt = dsCurrentFileInfo.getString( iDSLine, "batch_bbd_ubd", "" );

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern( "yyyyMMdd" );
            LocalDate date = LocalDate.parse( sBDDUBDDt, formatter );
            LocalDateTime dateTime = date.atStartOfDay();

            addBatch.setActionProperty( "addBatch", "u_bbd_ubd", dateTime.toString() );
        }


        if ( !dsCurrentFileInfo.getString( iDSLine, "batch_quantity", "" ).equals( "" ) ) {
            addBatch.setActionProperty( "addBatch", "u_quantity", dsCurrentFileInfo.getString( iDSLine, "batch_quantity", "" ) );
        }

        if ( !dsCurrentFileInfo.getString( iDSLine, "batch_quantity_units", "" ).equals( "" ) ) {
            addBatch.setActionProperty( "addBatch", "u_quantity_units", dsCurrentFileInfo.getString( iDSLine, "batch_quantity_units", "" ) );
        }

        if ( !sSAPEventType.equals( "01" ) && !sSAPEventType.equals( "02" ) && !dsCurrentFileInfo.getString( iDSLine, "production_stage", "" ).equals( "" ) ) {
            addBatch.setActionProperty( "addBatch", "u_productionstage", dsCurrentFileInfo.getString( iDSLine, "production_stage", "" ) );
        }

        if ( !dsCurrentFileInfo.getString( iDSLine, "origin_info", "" ).equals( "" ) ) {
            addBatch.setActionProperty( "addBatch", "u_origin_info", dsCurrentFileInfo.getString( iDSLine, "origin_info", "" ) );
        }

        if ( !dsCurrentFileInfo.getString( iDSLine, "batch_market_number", "" ).equals( "" ) ) {
            addBatch.setActionProperty( "addBatch", "u_market_number", dsCurrentFileInfo.getString( iDSLine, "batch_market_number", "" ) );
        }

        if ( !dsCurrentFileInfo.getString( iDSLine, "u_erp_class", "" ).equals( "" ) ) {
            addBatch.setActionProperty( "addBatch", "u_erp_class", dsCurrentFileInfo.getString( iDSLine, "u_erp_class", "" ) );
        }

        if ( !dsCurrentFileInfo.getString( iDSLine, "materialdocument", "" ).equals( "" ) ) {
            addBatch.setActionProperty( "addBatch", "u_materialdoc", dsCurrentFileInfo.getString( iDSLine, "materialdocument", "" ) );
        }

        if ( !dsCurrentFileInfo.getString( iDSLine, "purchase_doc_nbr", "" ).equals( "" ) ) {
            addBatch.setActionProperty( "addBatch", "u_purchasingdoc", dsCurrentFileInfo.getString( iDSLine, "purchase_doc_nbr", "" ) );
        }

        if ( !dsCurrentFileInfo.getString( iDSLine, "goodsrecipt_date", "" ).equals( "" ) ) {
            String sGoodReciptDt =
                    getLocalDate( TimeZone.getTimeZone( dsCurrentFileInfo.getString( iDSLine, "batch_site_timezone", "" ) ),
                            dsCurrentFileInfo.getString( iDSLine, "goodsrecipt_date", "" ), "000000" );
            addBatch.setActionProperty( "addBatch", "u_goodreceiptdate", sGoodReciptDt );
        }

        if ( !dsCurrentFileInfo.getString( iDSLine, "recipeprodorder", "" ).equals( "" ) ) {
            addBatch.setActionProperty( "addBatch", "u_recipeprodorder", dsCurrentFileInfo.getString( iDSLine, "recipeprodorder", "" ) );
        }
        if ( !dsCurrentFileInfo.getString( iDSLine, "recipematerialid", "" ).equals( "" ) ) {
            addBatch.setActionProperty( "addBatch", "u_recipematerialid", dsCurrentFileInfo.getString( iDSLine, "recipematerialid", "" ) );
        }
        if ( !dsCurrentFileInfo.getString( iDSLine, "recipebatchid", "" ).equals( "" ) ) {
            addBatch.setActionProperty( "addBatch", "u_recipebatchid", dsCurrentFileInfo.getString( iDSLine, "recipebatchid", "" ) );
        }

        String sCreateDt =
                getLocalDate( TimeZone.getTimeZone( dsCurrentFileInfo.getString( iDSLine, "batch_site_timezone", "" ) ),
                        dsCurrentFileInfo.getString( iDSLine, "batch_date", "" ), dsCurrentFileInfo.getString( iDSLine, "batch_time", "" ) );
        if ( !sCreateDt.equals( "" ) ) {
            addBatch.setActionProperty( "addBatch", "batchdt", sCreateDt );
        }
        else {
            addBatch.setActionProperty( "addBatch", "batchdt", "N" );
        }

        ap.processActionBlock( addBatch, true );

        // Edit Batch BatchDt and Batch Status

        String sNewBatchId = addBatch.getActionProperty( "addBatch", "newkeyid1" );

        Logger.logDebug( "ImportBatchesFromSAP", "New Batch Id = " + sNewBatchId );

        //Edit Batch Status

        ActionBlock editBatchCreateDt = new ActionBlock();
        editBatchCreateDt.setAction( "editBatch", "EditSDI", "1" );
        editBatchCreateDt.setActionProperty( "editBatch", "sdcid", "Batch" );
        editBatchCreateDt.setActionProperty( "editBatch", "keyid1", sNewBatchId );
        if ( !dsCurrentFileInfo.getString( iDSLine, "production_stage", "" ).equals( "" )
                || !dsCurrentFileInfo.getString( iDSLine, "reception_stage", "" ).equals( "" ) ) {
            editBatchCreateDt.setActionProperty( "editBatch", "batchstatus", "O" );
        }
        ap.processActionBlock( editBatchCreateDt, true );

        // Execute Control Plans

        if ( !dsCurrentFileInfo.getString( iDSLine, "reception_stage", "" ).equals( "" )
                || !dsCurrentFileInfo.getString( iDSLine, "production_stage", "" ).equals( "" ) ) {

            Logger.logDebug( this.getClass().getSimpleName(), "Control Plans execution..." );

            ActionBlock executeControlPlan = new ActionBlock();

            executeControlPlan.setAction( "executeControlPlan", "ExecuteControlPlan", "1" );
            executeControlPlan.setActionProperty( "executeControlPlan", "keyid1", sNewBatchId );
            executeControlPlan.setActionProperty( "executeControlPlan", "batchsecurityuser", sSecurityUser );

            ap.processActionBlock( executeControlPlan, true );

            String sNewSampleIds = executeControlPlan.getActionProperty( "executeControlPlan", "newkeyid1" );

            if ( sNewSampleIds.length() == 0 ) {
                Logger.logDebug( this.getClass().getSimpleName(), "No sample were created." );
            }


            else {
                ActionBlock ab = new ActionBlock();
                ab.setAction( "printAutoLabels", "PrintAutoLabels", "1" );
                ab.setActionProperty( "printAutoLabels", "departmentid", dsCurrentFileInfo.getString( iDSLine, "batch_site_bamboo", "" ) );
                ab.setActionProperty( "printAutoLabels", "newsampleids", sNewSampleIds );
                ab.setActionProperty( "printAutoLabels", "batchid", sNewBatchId );
                ap.processActionBlock( ab );
            }

            Logger.logDebug( this.getClass().getSimpleName(),
                    "New Samples for Batch " + sNewBatchId + ": " + sNewSampleIds );

        }

        updateDataItem( sNewBatchId, iDSLine );

        Logger.logInfo( this.getClass().getSimpleName(), "Method createBatch END" );
    }


    private void updateDataItem( String sBatchid, int iDSLine ) throws Exception {
        Logger.logInfo( this.getClass().getSimpleName(), "Method updateDataItem Start" );

        boolean bFatFound = false, bProteinFound = false, bTotalSolidFound = false;
        boolean bFatIsEmpty = false, bProteinIsEmpty = false, bTotalSolidIsEmpty = false;
        HashMap<String, String> hmFilter = null;

        if ( dsCurrentFileInfo.getString( iDSLine, "param_fat", "" ).equals( "" ) ) {
            bFatIsEmpty = true;
        }
        if ( dsCurrentFileInfo.getString( iDSLine, "param_protein", "" ).equals( "" ) ) {
            bProteinIsEmpty = true;
        }
        if ( dsCurrentFileInfo.getString( iDSLine, "param_total_solid", "" ).equals( "" ) ) {
            bTotalSolidIsEmpty = true;
        }

        if ( !bFatIsEmpty || !bProteinIsEmpty || !bTotalSolidIsEmpty ) {
            StringBuilder sbParamSQL = new StringBuilder();
            if ( !bFatIsEmpty ) {
                sbParamSQL.append( "Fat" );
            }
            if ( !bProteinIsEmpty ) {
                if ( !bFatIsEmpty ) {
                    sbParamSQL.append( BaseAction.DEFAULT_SEPARATOR );
                }
                sbParamSQL.append( "Protein" );
            }
            if ( !bTotalSolidIsEmpty ) {
                if ( !bFatIsEmpty || !bProteinIsEmpty ) {
                    sbParamSQL.append( BaseAction.DEFAULT_SEPARATOR );
                }
                sbParamSQL.append( "Total Solids" );
            }

            SafeSQL safeSQL = new SafeSQL();
            StringBuilder sql = new StringBuilder();
            sql.append( "SELECT sdii.sdcid , sdii.keyid1, sdii.paramlistid, sdii.paramlistversionid, sdii.variantid, sdii.dataset, " );
            sql.append( "sdii.paramid, sdii.paramtype, sdii.replicateid, sdii.enteredtext, s_batch.u_erp_code " );
            sql.append( "FROM s_batch " );
            sql.append( "JOIN s_sample ON s_batch.s_batchid = s_sample.batchid " );
            sql.append( "JOIN sdidataitem sdii ON sdii.sdcid='Sample' AND s_sample.s_sampleid=sdii.keyid1 AND sdii.paramid in (" ).append( safeSQL.addIn( sbParamSQL.toString(), BaseAction.DEFAULT_SEPARATOR ) ).append( ") " );
            sql.append( "and (sdii.releasedflag is null or sdii.releasedflag='N') " );
            sql.append( "WHERE s_batch.s_batchid =" ).append( safeSQL.addVar( sBatchid ) ).append( " " );
            DataSet dsParamToUpdate = this.getQueryProcessor().getPreparedSqlDataSet( sql.toString(), safeSQL.getValues() );
            Logger.logDebug( this.getClass().getSimpleName(), "dsParamToUpdate :" + dsParamToUpdate.getRowCount() );
            Logger.logDebug( this.getClass().getSimpleName(), dsParamToUpdate );


            if ( dsParamToUpdate.getRowCount() > 0 ) {
                DataSet dsActionSDII = new DataSet();

                if ( !bFatIsEmpty ) {
                    hmFilter = new HashMap<String, String>();
                    hmFilter.put( "paramid", "Fat" );
                    DataSet dsTmp = dsParamToUpdate.getFilteredDataSet( hmFilter );
                    if ( dsTmp.getRowCount() > 0 ) {
                        bFatFound = true;
                        for ( int j = 0; j < dsTmp.getRowCount(); j++ ) {
                            dsTmp.setString( j, "enteredtext", dsCurrentFileInfo.getString( iDSLine, "param_fat", "" ) );
                        }
                        dsActionSDII.copyRow( dsTmp, -1, 1 );

                    }
                }
                if ( !bProteinIsEmpty ) {
                    hmFilter = new HashMap<String, String>();
                    hmFilter.put( "paramid", "Protein" );
                    DataSet dsTmp = dsParamToUpdate.getFilteredDataSet( hmFilter );
                    if ( dsTmp.getRowCount() > 0 ) {
                        bProteinFound = true;
                        for ( int j = 0; j < dsTmp.getRowCount(); j++ ) {
                            dsTmp.setString( j, "enteredtext", dsCurrentFileInfo.getString( iDSLine, "param_protein", "" ) );
                        }
                        dsActionSDII.copyRow( dsTmp, -1, 1 );
                    }
                }

                if ( !bTotalSolidIsEmpty ) {
                    hmFilter = new HashMap<String, String>();
                    hmFilter.put( "paramid", "Total Solids" );
                    DataSet dsTmp = dsParamToUpdate.getFilteredDataSet( hmFilter );
                    if ( dsTmp.getRowCount() > 0 ) {
                        bTotalSolidFound = true;
                        for ( int j = 0; j < dsTmp.getRowCount(); j++ ) {
                            dsTmp.setString( j, "enteredtext", dsCurrentFileInfo.getString( iDSLine, "param_total_solid", "" ) );
                        }
                        dsActionSDII.copyRow( dsTmp, -1, 1 );
                    }
                }

                if ( dsActionSDII.getRowCount() > 0 ) {

                    // update SDIDATAITEM
                    ActionBlock editSDII = new ActionBlock();

                    editSDII.setAction( "editSDII", "EnterDataItem", "1" );
                    editSDII.setActionProperty( "editSDII", "sdcid", "Sample" );
                    editSDII.setActionProperty( "editSDII", "keyid1", dsActionSDII.getColumnValues( "keyid1", ";" ) );
                    editSDII.setActionProperty( "editSDII", "paramlistid", dsActionSDII.getColumnValues( "paramlistid", ";" ) );
                    editSDII.setActionProperty( "editSDII", "paramlistversionid", dsActionSDII.getColumnValues( "paramlistversionid", ";" ) );
                    editSDII.setActionProperty( "editSDII", "variantid", dsActionSDII.getColumnValues( "variantid", ";" ) );
                    editSDII.setActionProperty( "editSDII", "dataset", dsActionSDII.getColumnValues( "dataset", ";" ) );
                    editSDII.setActionProperty( "editSDII", "paramid", dsActionSDII.getColumnValues( "paramid", ";" ) );
                    editSDII.setActionProperty( "editSDII", "paramtype", dsActionSDII.getColumnValues( "paramtype", ";" ) );
                    editSDII.setActionProperty( "editSDII", "replicateid", dsActionSDII.getColumnValues( "replicateid", ";" ) );
                    editSDII.setActionProperty( "editSDII", "enteredtext", dsActionSDII.getColumnValues( "enteredtext", ";" ) );
                    editSDII.setActionProperty( "editSDII", "propsmatch", "Y" );
                    ap.processActionBlock( editSDII, true );

                    // Release SDIDATAITEM
                    ActionBlock ReleaseSDII = new ActionBlock();

                    ReleaseSDII.setAction( "ReleaseSDII", "ReleaseDataItem", "1" );
                    ReleaseSDII.setActionProperty( "ReleaseSDII", "sdcid", "Sample" );
                    ReleaseSDII.setActionProperty( "ReleaseSDII", "keyid1", dsActionSDII.getColumnValues( "keyid1", ";" ) );
                    ReleaseSDII.setActionProperty( "ReleaseSDII", "paramlistid", dsActionSDII.getColumnValues( "paramlistid", ";" ) );
                    ReleaseSDII.setActionProperty( "ReleaseSDII", "paramlistversionid", dsActionSDII.getColumnValues( "paramlistversionid", ";" ) );
                    ReleaseSDII.setActionProperty( "ReleaseSDII", "variantid", dsActionSDII.getColumnValues( "variantid", ";" ) );
                    ReleaseSDII.setActionProperty( "ReleaseSDII", "dataset", dsActionSDII.getColumnValues( "dataset", ";" ) );
                    ReleaseSDII.setActionProperty( "ReleaseSDII", "paramid", dsActionSDII.getColumnValues( "paramid", ";" ) );
                    ReleaseSDII.setActionProperty( "ReleaseSDII", "paramtype", dsActionSDII.getColumnValues( "paramtype", ";" ) );
                    ReleaseSDII.setActionProperty( "ReleaseSDII", "replicateid", dsActionSDII.getColumnValues( "replicateid", ";" ) );
                    ReleaseSDII.setActionProperty( "ReleaseSDII", "propsmatch", "Y" );
                    ap.processActionBlock( ReleaseSDII, true );

                    // Process UpdateDatasetStatus Action
                    PropertyList pl = new PropertyList();
                    pl.setProperty( "sdcid", "Sample" );
                    pl.setProperty( "keyid1", OpalUtil.getUniqueValues( dsActionSDII.getColumnValues( "keyid1", ";" ), ";" ) );

                    ap.processAction( "UpdateDatasetStatus", "1", pl, true );

                    // Process SyncSDIDataSetStatus Action
                    pl = new PropertyList();
                    pl.setProperty( "sdcid", "Sample" );
                    pl.setProperty( "keyid1", OpalUtil.getUniqueValues( dsActionSDII.getColumnValues( "keyid1", ";" ), ";" ) );
                    ap.processAction( "SyncSDIDataSetStatus", "1", pl, true );


                }

                if ( ( !bProteinFound && !bProteinIsEmpty ) || ( !bFatFound && !bFatIsEmpty ) || ( !bTotalSolidFound && !bTotalSolidIsEmpty ) ) {

                    StringBuilder sbBatchDesc = new StringBuilder( "Auto " ).append( dsActionSDII.getValue( 0, "u_erp_code", "" ) ).append( " / " );
                    if ( !bFatFound && !bFatIsEmpty ) {
                        sbBatchDesc.append( "Fat" );
                    }
                    if ( !bProteinFound && !bProteinIsEmpty ) {
                        if ( !bFatFound && !bFatIsEmpty ) {
                            sbBatchDesc.append( ", " );
                        }
                        sbBatchDesc.append( "Protein" );
                    }
                    if ( !bTotalSolidFound && !bTotalSolidIsEmpty ) {
                        if ( ( !bFatFound && !bFatIsEmpty ) || ( !bProteinFound && !bProteinIsEmpty ) ) {
                            sbBatchDesc.append( ", " );
                        }
                        sbBatchDesc.append( "Total Solids" );
                    }

                }
            }

        }


        Logger.logInfo( this.getClass().getSimpleName(), "Method updateDataItem END" );

    }

    /**
     * Transforms a File date into a date corresponding to the Batch Site Timezone.
     *
     * @param tzBatchTimeZone Batch Site Timezone
     * @param sDateDay        File Date (Format YYYYMMDD)
     * @param sDateTime       File Hour (Format HHMMSSS)
     * @return String corresponding to the date for Batch Site Timezone
     * @throws Exception
     */
    private String getLocalDate( TimeZone tzBatchTimeZone, String sDateDay, String sDateTime ) throws Exception {

        info( "Method getLocalDate Start" );

        if ( sDateDay.equals( "" ) ) {
            Logger.logDebug( "ImportBatchesFromSAP", "sDateDay is empty!" );
            return "";
        }
        if ( sDateDay.equals( "00000000" ) ) {
            Logger.logDebug( "ImportBatchesFromSAP", "sDateDay equals 00000000! Replaced by 19000101" );
            sDateDay = "19000101";
        }
        if ( sDateTime.equals( "" ) ) {
            Logger.logDebug( "ImportBatchesFromSAP", "sDateTime is empty! Replaced by 000000" );
            sDateTime = "000000";
        }

        int iYear = ( new Integer( sDateDay.substring( 0, 4 ) ) ).intValue();
        int iMonth = ( new Integer( sDateDay.substring( 4, 6 ) ) ).intValue() - 1;
        int iDay = ( new Integer( sDateDay.substring( 6, 8 ) ) ).intValue();
        int iHours = ( new Integer( sDateTime.substring( 0, 2 ) ) ).intValue();
        int iMinutes = ( new Integer( sDateTime.substring( 2, 4 ) ) ).intValue();
        int iSeconds = ( new Integer( sDateTime.substring( 4, 6 ) ) ).intValue();
        int iMilSeconds = 0;

        Calendar gc = new GregorianCalendar( tzBatchTimeZone );
        gc.set( Calendar.YEAR, iYear );
        gc.set( Calendar.MONTH, iMonth );
        gc.set( Calendar.DAY_OF_MONTH, iDay );
        gc.set( Calendar.HOUR_OF_DAY, iHours );
        gc.set( Calendar.MINUTE, iMinutes );
        gc.set( Calendar.SECOND, iSeconds );
        gc.set( Calendar.MILLISECOND, iMilSeconds );
        // Add by FR ticket 0003894:
        int offsetDepart = tzBatchTimeZone.getOffset( gc.getTimeInMillis() );
        Logger.logDebug( "InterfaceInstruQPO", "*****CUSTOM INFO offsetDepart " + offsetDepart );
        // END by FR ticket 0003894:

        M18NUtil m18n = new M18NUtil( connectionInfo );
        Locale userLocale = m18n.getLocale();
        TimeZone userTimeZone = m18n.getTimezone();

        DateFormat sdt = DateFormat.getDateTimeInstance( DateFormat.MEDIUM, DateFormat.SHORT, userLocale );
        sdt.setTimeZone( userTimeZone );
        gc.setTimeZone( userTimeZone );


        Logger.logInfo( this.getClass().getSimpleName(), "Batch TimeZone = " + tzBatchTimeZone );
        Logger.logInfo( this.getClass().getSimpleName(), "File Date = " + sDateDay );
        Logger.logInfo( this.getClass().getSimpleName(), "System TimeZone = " + TimeZone.getDefault() );
        Logger.logInfo( this.getClass().getSimpleName(), "Connection TimeZone = " + userTimeZone );
        Logger.logInfo( this.getClass().getSimpleName(), "Connection Local= " + userLocale );
        Logger.logInfo( this.getClass().getSimpleName(), "Local Date with dtformat = " + sdt.format( gc.getTime() ) );
        Logger.logInfo( this.getClass().getSimpleName(), "Local Date with m18N = " + m18n.format( gc ) );

        return sdt.format( gc.getTime() );

    }

    /**
     * Transforms a File date into a date corresponding to the Batch Site Timezone.
     *
     * @param tzBatchTimeZone Batch Site Timezone
     * @param sDateDay        File Date (Format YYYYMMDD)
     * @param sDateTime       File Hour (Format HHMMSSS)
     * @return String corresponding to the date for Batch Site Timezone
     * @throws Exception
     */
    private String getLocalDateTEST( TimeZone tzBatchTimeZone, String sDateDay, String sDateTime ) throws Exception {

        info( "Method getLocalDate Start" );

        if ( sDateDay.equals( "" ) ) {
            Logger.logDebug( "ImportBatchesFromSAP", "sDateDay is empty!" );
            return "";
        }
        if ( sDateDay.equals( "00000000" ) ) {
            Logger.logDebug( "ImportBatchesFromSAP", "sDateDay equals 00000000! Replaced by 19000101" );
            sDateDay = "19000101";
        }
        if ( sDateTime.equals( "" ) ) {
            Logger.logDebug( "ImportBatchesFromSAP", "sDateTime is empty! Replaced by 000000" );
            sDateTime = "000000";
        }

        int iYear = ( new Integer( sDateDay.substring( 0, 4 ) ) ).intValue();
        int iMonth = ( new Integer( sDateDay.substring( 4, 6 ) ) ).intValue() - 1;
        int iDay = ( new Integer( sDateDay.substring( 6, 8 ) ) ).intValue();
        int iHours = ( new Integer( sDateTime.substring( 0, 2 ) ) ).intValue();
        int iMinutes = ( new Integer( sDateTime.substring( 2, 4 ) ) ).intValue();
        int iSeconds = ( new Integer( sDateTime.substring( 4, 6 ) ) ).intValue();
        int iMilSeconds = 0;

        Calendar gc = new GregorianCalendar( tzBatchTimeZone );
        gc.set( Calendar.YEAR, iYear );
        gc.set( Calendar.MONTH, iMonth );
        gc.set( Calendar.DAY_OF_MONTH, iDay );
        gc.set( Calendar.HOUR_OF_DAY, iHours );
        gc.set( Calendar.MINUTE, iMinutes );
        gc.set( Calendar.SECOND, iSeconds );
        gc.set( Calendar.MILLISECOND, iMilSeconds );
        // Add by FR ticket 0003894:
        int offsetDepart = tzBatchTimeZone.getOffset( gc.getTimeInMillis() );
        Logger.logDebug( "InterfaceInstruQPO", "*****CUSTOM INFO offsetDepart " + offsetDepart );
        // END by FR ticket 0003894:

        M18NUtil m18n = new M18NUtil( connectionInfo );
        Locale userLocale = m18n.getLocale();
        TimeZone userTimeZone = m18n.getTimezone();

        DateFormat sdt = DateFormat.getDateTimeInstance( DateFormat.MEDIUM, DateFormat.SHORT, userLocale );
        sdt.setTimeZone( userTimeZone );
        gc.setTimeZone( userTimeZone );


        Logger.logInfo( this.getClass().getSimpleName(), "Batch TimeZone = " + tzBatchTimeZone );
        Logger.logInfo( this.getClass().getSimpleName(), "File Date = " + sDateDay );
        Logger.logInfo( this.getClass().getSimpleName(), "System TimeZone = " + TimeZone.getDefault() );
        Logger.logInfo( this.getClass().getSimpleName(), "Connection TimeZone = " + userTimeZone );
        Logger.logInfo( this.getClass().getSimpleName(), "Connection Local= " + userLocale );
        Logger.logInfo( this.getClass().getSimpleName(), "Local Date with dtformat = " + sdt.format( gc.getTime() ) );
        Logger.logInfo( this.getClass().getSimpleName(), "Local Date with m18N = " + m18n.format( gc ) );

        return sdt.format( gc.getTime() );

    }


    /**
     * Checks Date Format.
     *
     * @param sDateDay Date to check
     * @return False is format date is different than YYYYMMDD
     * @throws Exception
     */
    private boolean checkDate( String sDateDay ) throws Exception {

        info( "Method checkDate START..." );

        String sPattern = "([0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9])";
        Pattern pPattern = Pattern.compile( sPattern );

        Matcher mMatcher = pPattern.matcher( sDateDay );
        info( "Method checkDate END" );
        return mMatcher.matches();

    }

    /**
     * Checks Hour Format.
     *
     * @param sDateTime Hour to check
     * @return False is format date is different than HHMMSS
     * @throws Exception
     */
    private boolean checkTime( String sDateTime ) throws Exception {

        info( "Method checkTime Start" );

        String sPattern = "([0-9][0-9][0-9][0-9][0-9][0-9])";
        Pattern pPattern = Pattern.compile( sPattern );

        Matcher mMatcher = pPattern.matcher( sDateTime );

        return mMatcher.matches();

    }

    private void manageErrorLines( int iDSLine, String sErrorType ) throws Exception {

        info( "Method manageErrorLines Start" );
        Logger.logDebug( this.getClass().getSimpleName(), "sErrorType :" + sErrorType );
        Logger.logDebug( this.getClass().getSimpleName(), "iDSLine :" + iDSLine );
        if ( sErrorType.equalsIgnoreCase( "NumberOfFieldsError" ) ) {
            sbErrorMessage.append( "Line " );
            sbErrorMessage.append( iDSLine );
            sbErrorMessage.append( " could not be integrated because the number of fields is not correct!" );
            sbErrorMessage.append( "\n" );
        }
        else if ( sErrorType.equalsIgnoreCase( "BatchSiteBambooNotFoundError" ) ) {
            sbErrorMessage.append( "Batch " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "batch_erp_number", "" ) );
            sbErrorMessage.append( " could not be integrated because the Organization ID corresponding to SAP code " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "batch_site", "" ) );
            sbErrorMessage.append( " was not found in BAMBOO. This Batch was coming from " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "origin_info", "" ) );
            sbErrorMessage.append( "\n" );
        }
        else if ( sErrorType.equalsIgnoreCase( "BatchSiteBambooAmbigusError" ) ) {
            sbErrorMessage.append( "Batch " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "batch_erp_number", "" ) );
            sbErrorMessage.append( " could not be integrated because the Organization ID corresponding to SAP code " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "batch_site", "" ) );
            sbErrorMessage.append( " was ambigus in BAMBOO. This Batch was coming from " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "origin_info", "" ) );
            sbErrorMessage.append( "\n" );
        }
        else if ( sErrorType.equalsIgnoreCase( "ReceptionStageAmbigusError" ) ) {
            sbErrorMessage.append( "Batch " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "batch_erp_number", "" ) );
            sbErrorMessage.append( " could not be integrated because Reception Stage for the Organization ID corresponding to SAP code " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "batch_site", "" ) );
            sbErrorMessage.append( " was ambigus in BAMBOO. This Batch was coming from " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "origin_info", "" ) );
            sbErrorMessage.append( "\n" );
        }
        else if ( sErrorType.equalsIgnoreCase( "ProductionStageAmbigusError" ) ) {
            sbErrorMessage.append( "Batch " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "batch_erp_number", "" ) );
            sbErrorMessage.append( " could not be integrated because Production Stage for the Organization ID corresponding to SAP code " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "batch_site", "" ) );
            sbErrorMessage.append( " was ambigus in BAMBOO. This Batch was coming from " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "origin_info", "" ) );
            sbErrorMessage.append( "\n" );
        }
        else if ( sErrorType.equalsIgnoreCase( "MultiBatchesFlagNotFoundError" ) ) {
            sbErrorMessage.append( "Plant " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "batch_site", "" ) );
            sbErrorMessage.append( ": no set up was found for the Multiple batches per PO" );
            sbErrorMessage.append( "\n" );
        }
        else if ( sErrorType.equalsIgnoreCase( "MultiBatchesFlagAmbigusError" ) ) {
            sbErrorMessage.append( "Plant " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "batch_site", "" ) );
            sbErrorMessage.append( ": set up for the Multiple batches per PO was ambigus" );
            sbErrorMessage.append( "\n" );
        }
        else if ( sErrorType.equalsIgnoreCase( "ProductCodeBambooNotFoundError" ) ) {
            sbErrorMessage.append( "Batch " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "batch_erp_number", "" ) );
            sbErrorMessage.append( " could not be integrated because the Product ID corresponding to SAP code " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "product_erp_code", "" ) );
            sbErrorMessage.append( " was not found in BAMBOO. This Batch was coming from " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "origin_info", "" ) );
            sbErrorMessage.append( "\n" );
        }
        else if ( sErrorType.equalsIgnoreCase( "ProductCodeBambooAmbigusError" ) ) {
            sbErrorMessage.append( "Batch " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "batch_erp_number", "" ) );
            sbErrorMessage.append( " could not be integrated because the Product ID corresponding to SAP code " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "product_erp_code", "" ) );
            sbErrorMessage.append( " was ambigus in BAMBOO. This Batch was coming from " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "origin_info", "" ) );
            sbErrorMessage.append( "\n" );
        }
        else if ( sErrorType.equalsIgnoreCase( "ProductCodeBambooForRecipeNotFoundError" ) ) {
            sbErrorMessage.append( "Batch " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "batch_erp_number", "" ) );
            sbErrorMessage.append( " could not be integrated because the Product ID corresponding to SAP code " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "recipematerialid", "" ) );
            sbErrorMessage.append( " was not found in BAMBOO. This Batch was coming from " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "origin_info", "" ) );
            sbErrorMessage.append( "\n" );
        }
        else if ( sErrorType.equalsIgnoreCase( "ProductCodeBambooForRecipeAmbigusError" ) ) {
            sbErrorMessage.append( "Batch " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "batch_erp_number", "" ) );
            sbErrorMessage.append( " could not be integrated because the Product ID corresponding to SAP code " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "recipematerialid", "" ) );
            sbErrorMessage.append( " was ambigus in BAMBOO. This Batch was coming from " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "origin_info", "" ) );
            sbErrorMessage.append( "\n" );
        }
        else if ( sErrorType.equalsIgnoreCase( "SupplierCodeBambooNotFoundError" ) ) {
            sbErrorMessage.append( "Batch " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "batch_erp_number", "" ) );
            sbErrorMessage.append( " could not be integrated because the Supplier ID corresponding to SAP code " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "supplier_erp_code", "" ) );
            sbErrorMessage.append( " was not found in BAMBOO. This Batch was coming from " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "origin_info", "" ) );
            sbErrorMessage.append( "\n" );
        }
        else if ( sErrorType.equalsIgnoreCase( "SupplierCodeBambooAmbigusError" ) ) {
            sbErrorMessage.append( "Batch " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "batch_erp_number", "" ) );
            sbErrorMessage.append( " could not be integrated because the Supplier ID corresponding to SAP code " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "supplier_erp_code", "" ) );
            sbErrorMessage.append( " was ambigus in BAMBOO. This Batch was coming from " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "origin_info", "" ) );
            sbErrorMessage.append( "\n" );
        }
        else if ( sErrorType.equalsIgnoreCase( "SupplierSiteCodeBambooNotFoundError" ) ) {
            sbErrorMessage.append( "Batch " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "batch_erp_number", "" ) );
            sbErrorMessage.append( " could not be integrated because the Supplier Site ID corresponding to SAP code " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "supplier_site_erp_code", "" ) );
            sbErrorMessage.append( " was not found in BAMBOO. This Batch was coming from " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "origin_info", "" ) );
            sbErrorMessage.append( "\n" );
        }
        else if ( sErrorType.equalsIgnoreCase( "SupplierSiteCodeBambooAmbigusError" ) ) {
            sbErrorMessage.append( "Batch " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "batch_erp_number", "" ) );
            sbErrorMessage.append( " could not be integrated because the Supplier Site ID corresponding to SAP code " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "supplier_site_erp_code", "" ) );
            sbErrorMessage.append( " was ambigus in BAMBOO. This Batch was coming from " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "origin_info", "" ) );
            sbErrorMessage.append( "\n" );
        }
        else if ( sErrorType.equalsIgnoreCase( "FacilityCodeBambooNotFoundError" ) ) {
            sbErrorMessage.append( "Batch " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "batch_erp_number", "" ) );
            sbErrorMessage.append( " could not be integrated because the Production Line ID corresponding to SAP code " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "facility_point_erp_code", "" ) );
            sbErrorMessage.append( " was not found in BAMBOO. This Batch was coming from " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "origin_info", "" ) );
            sbErrorMessage.append( "\n" );
        }
        else if ( sErrorType.equalsIgnoreCase( "FacilityCodeBambooAmbigusError" ) ) {
            sbErrorMessage.append( "Batch " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "batch_erp_number", "" ) );
            sbErrorMessage.append( " could not be integrated because the Production Line ID corresponding to SAP code " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "facility_point_erp_code", "" ) );
            sbErrorMessage.append( " was ambigus in BAMBOO. This Batch was coming from " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "origin_info", "" ) );
            sbErrorMessage.append( "\n" );
        }
        else if ( sErrorType.equalsIgnoreCase( "BatchDateFormatError" ) ) {
            sbErrorMessage.append( "Batch " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "batch_erp_number", "" ) );
            sbErrorMessage.append( " could not be integrated because the format of Batch Date is not correct." );
            sbErrorMessage.append( " This Batch was coming from " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "origin_info", "" ) );
            sbErrorMessage.append( "\n" );
        }
        else if ( sErrorType.equalsIgnoreCase( "BatchTimeFormatError" ) ) {
            sbErrorMessage.append( "Batch " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "batch_erp_number", "" ) );
            sbErrorMessage.append( " could not be integrated because the format of Batch Time is not correct." );
            sbErrorMessage.append( " This Batch was coming from " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "origin_info", "" ) );
            sbErrorMessage.append( "\n" );
        }
        else if ( sErrorType.equalsIgnoreCase( "BBDUBDDateFormatError" ) ) {
            sbErrorMessage.append( "Batch " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "batch_erp_number", "" ) );
            sbErrorMessage.append( " could not be integrated because the format of BDD UBD Date is not correct." );
            sbErrorMessage.append( " This Batch was coming from " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "origin_info", "" ) );
            sbErrorMessage.append( "\n" );
        }
        else if ( sErrorType.equalsIgnoreCase( "GoodRecipeDateFormatError" ) ) {
            sbErrorMessage.append( "Batch " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "batch_erp_number", "" ) );
            sbErrorMessage.append( " could not be integrated because the format of Good receipt Date is not correct." );
            sbErrorMessage.append( " This Batch was coming from " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "origin_info", "" ) );
            sbErrorMessage.append( "\n" );
        }
        else if ( sErrorType.equalsIgnoreCase( "BatchDateNull" ) ) {
            //Remarks : Note for developer, if this error is returned it because at the 1st import the Addtotodolist is used
            // and user connected have a locale not equals to server.
            // Workaroud : update batchdt and if you want use Addtotodlist with a user without locale.
            sbErrorMessage.append( "Batch " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "batch_erp_number", "" ) );
            sbErrorMessage.append( " could not be integrated because the Batch Date on database is null." );
            sbErrorMessage.append( " This Batch was coming from " );
            sbErrorMessage.append( dsCurrentFileInfo.getString( iDSLine, "origin_info", "" ) );
            sbErrorMessage.append( "\n" );
        }
        else {
            sbErrorMessage.append( "Error at Line " );
            sbErrorMessage.append( iDSLine );
            sbErrorMessage.append( ": " );
            sbErrorMessage.append( sErrorType );
            sbErrorMessage.append( "\n" );
        }

        sbErrorLines.append( dsCurrentFileInfo.getString( iDSLine, "line", "" ) );
        sbErrorLines.append( "\n" );
        Logger.logDebug( this.getClass().getSimpleName(), "sbErrorLines :" + sbErrorLines );
        Logger.logDebug( this.getClass().getSimpleName(), "sbErrorMessage :" + sbErrorMessage );
        info( "Method manageErrorLines End" );
    }

    private HashMap<String, String> getVariables() throws Exception {

        info( "Method getVariables Start" );

        HashMap<String, String> hmVariables = new HashMap<String, String>();

        // Search Facility Point Code Bamboo in database
        StringBuilder sbSQL = new StringBuilder();
        sbSQL.append( "SELECT u_variablesid as variableid, value AS variablevalue " );
        sbSQL.append( "FROM u_variables " );
        sbSQL.append( "WHERE u_variablesid IN ('SAPInterfaceIn', 'SAPInterfaceMail') " );
        DataSet dsDirectoryId = this.getQueryProcessor().getSqlDataSet( sbSQL.toString() );

        if ( dsDirectoryId.getRowCount() != 2 ) {
            throw new Exception( "Variables SAPInterfaceIn and/or SAPInterfaceMail not found" );
        }

        for ( int i = 0; i < dsDirectoryId.getRowCount(); i++ )
            hmVariables.put( dsDirectoryId.getString( i, "variableid", "" ), dsDirectoryId.getString( i, "variablevalue", "" ) );

        String sDirectory = hmVariables.get( "SAPInterfaceIn" );
        File fDirectory = new File( sDirectory );

        if ( !fDirectory.isDirectory() ) {
            throw new Exception( sDirectory + " is not a directory!" );
        }

        StringBuilder sbDirectoryIn = new StringBuilder( sDirectory ).append( File.separator ).append( "IN" );
        File fDirectoryIn = new File( sbDirectoryIn.toString() );
        if ( !fDirectoryIn.isDirectory() ) {
            throw new Exception( sbDirectoryIn + " is not a directory!" );
        }

        StringBuilder sbDirectoryArchive = new StringBuilder( sDirectory ).append( File.separator ).append( "ARCHIVE" );
        File fDirectoryArchive = new File( sbDirectoryArchive.toString() );
        if ( !fDirectoryArchive.isDirectory() ) {
            throw new Exception( sbDirectoryArchive + " is not a directory!" );
        }

        StringBuilder sbDirectoryLog = new StringBuilder( sDirectory ).append( File.separator ).append( "LOG" );
        File fDirectoryLog = new File( sbDirectoryLog.toString() );
        if ( !fDirectoryLog.isDirectory() ) {
            throw new Exception( sbDirectoryLog + " is not a directory!" );
        }

        StringBuilder sbDirectoryError = new StringBuilder( sDirectory ).append( File.separator ).append( "ERROR" );
        File fDirectoryError = new File( sbDirectoryLog.toString() );
        if ( !fDirectoryError.isDirectory() ) {
            throw new Exception( sbDirectoryError + " is not a directory!" );
        }

        return hmVariables;

    }

    /**
     * Return the list of email addresses for Batch Site to error email
     *
     * @return
     * @throws Exception
     */
    private DataSet getEmailInfo() throws Exception {

        Logger.logDebug( this.getClass().getSimpleName(), "Method getEmailLogTo Start ..." );
        info( "dsCurrentFileInfo" );
        dsCurrentFileInfo.showData();
        DataSet dsEmailInfo = new DataSet();
        StringBuilder sbBatchSites = new StringBuilder();

        for ( int i = 0; i < dsCurrentFileInfo.getRowCount(); i++ ) {
            info( "dsCurrentFileInfo batch_site: " + dsCurrentFileInfo.getString( i, "batch_site_bamboo", "" ) );
            if ( sbBatchSites.indexOf( dsCurrentFileInfo.getString( i, "batch_site_bamboo", "" ) ) == -1 ) {
                sbBatchSites.append( ";" ).append( dsCurrentFileInfo.getString( i, "batch_site_bamboo", "" ) );
            }
        }
        if ( sbBatchSites.length() > 0 ) {
            String sBatchSites = sbBatchSites.substring( 1 );
            Logger.logDebug( "sBatchSites = " + sBatchSites );


            SafeSQL safeSQL2 = new SafeSQL();
            StringBuilder sql = new StringBuilder();
            sql.append( "SELECT address.email as mail, departmentid as departmentid, departmentdesc as departmentdesc " );
            sql.append( "FROM address, sdiaddress, department " );
            sql.append( "WHERE sdiaddress.sdcid = 'Department' " );
            sql.append( "AND sdiaddress.keyid1 = department.departmentid " );
            sql.append( "AND department.departmentid IN ('" ).append( sBatchSites.replaceAll( ";", "','" ) ).append( "') " );
            sql.append( "AND sdiaddress.addressid = address.addressid " );
            sql.append( "AND sdiaddress.addresstype = address.addresstype " );
            sql.append( "AND address.addresstype = 'Support' " );
            sql.append( "AND address.email is not null " );
            dsEmailInfo = this.getQueryProcessor().getSqlDataSet( sql.toString() );
            Logger.logDebug( this.getClass().getSimpleName(), "dsEmailInfo:" + dsEmailInfo );

        }

        Logger.logDebug( this.getClass().getSimpleName(), "Method getEmailLogTo END" );
        return dsEmailInfo;

    }

    private void info( String msg ) {
        Logger.logInfo( this.getClass().getSimpleName(), msg );
    }

    private void manageErrorFiles( File fCurrentFile ) throws Exception {

        info( "Method manageErrorFiles Start" );

        SimpleDateFormat sdf = new SimpleDateFormat( "yyyyMMddHHmmssSSS" );
        Date gcSystemDate = new Date();
        String sDateFormated = sdf.format( gcSystemDate );

        String sPattern = "(.*)(_BAMBOO_BAT_)(.*)(\\.CSV)";
        Pattern pPattern = Pattern.compile( sPattern, Pattern.CASE_INSENSITIVE );
        Matcher mMatcher = pPattern.matcher( fCurrentFile.getName() );

        StringBuilder sbErrorFileName = new StringBuilder();
        sbErrorFileName.append( new File( fCurrentFile.getParent() ).getParent() );
        sbErrorFileName.append( File.separator ).append( "ERROR" ).append( File.separator );
        sbErrorFileName.append( sDateFormated );
        sbErrorFileName.append( "_BAMBOO_BAT_ERROR_" );
        if ( mMatcher.matches() ) {
            sbErrorFileName.append( mMatcher.group( 3 ) );
        }
        sbErrorFileName.append( ".CSV" );

        StringBuilder sbLogFileName = new StringBuilder();
        sbLogFileName.append( new File( fCurrentFile.getParent() ).getParent() );
        sbLogFileName.append( File.separator ).append( "LOG" ).append( File.separator );
        sbLogFileName.append( sDateFormated );
        sbLogFileName.append( "_BAMBOO_BAT_ERROR_" );
        if ( mMatcher.matches() ) {
            sbLogFileName.append( mMatcher.group( 3 ) );
        }
        sbLogFileName.append( ".LOG" );

        fwErrorFileWriter = new FileWriter( new File( sbErrorFileName.toString() ), true );
        bwErrorBufferWriter = new BufferedWriter( fwErrorFileWriter );
        bwErrorBufferWriter.write( sbErrorLines.toString() );

        fwLogFileWriter = new FileWriter( new File( sbLogFileName.toString() ) );
        bwLogBufferWriter = new BufferedWriter( fwLogFileWriter );
        bwLogBufferWriter.write( sbErrorMessage.toString() );

        info( "Method manageErrorFiles End." );

        bwErrorBufferWriter.close();
        fwErrorFileWriter.close();
        bwLogBufferWriter.close();
        fwLogFileWriter.close();

        // Send Mail

        StringBuilder sbMessage = new StringBuilder();
        sbMessage.append( "BAMBOO Key Users,\n" );
        sbMessage.append( "Please find enclosed the log and the Excel file containing the errors encountered during Batch integration from SAP.\n" );
        sbMessage.append( "Best Regards,\n" );
        sbMessage.append( "BAMBOO Team" );

        StringBuilder sbEmailAttachment = new StringBuilder();
        sbEmailAttachment.append( sbLogFileName ).append( ";" ).append( sbErrorFileName );
        DataSet dsEmailInfo = getEmailInfo();
        dsEmailInfo.sort( "departmentid" );
        @SuppressWarnings("unchecked")
        ArrayList<DataSet> alEmailInfo = dsEmailInfo.getGroupedDataSets( "departmentid" );

        for ( int i = 0; i < alEmailInfo.size(); i++ ) {

            StringBuilder sbObject = new StringBuilder();
            sbObject.append( "BAMBOO: Anomalies in Batch integration from SAP / " ).append( dsEmailInfo.getString( 0, "departmentdesc" ) );

            DataSet alOneEmailInfo = alEmailInfo.get( i );
            ActionBlock sendMail = new ActionBlock();
            sendMail.setAction( "sendMail", "SendMail", "1" );
            sendMail.setActionProperty( "sendMail", "address", alOneEmailInfo.getColumnValues( "mail", ";" ) );
            sendMail.setActionProperty( "sendMail", "from", sEmailLogFrom );
            sendMail.setActionProperty( "sendMail", "message", sbMessage.toString() );
            sendMail.setActionProperty( "sendMail", "subject", sbObject.toString() );
            sendMail.setActionProperty( "sendMail", "filename", sbEmailAttachment.toString() );

            ap.processActionBlock( sendMail, true );

        }

    }

    private void manageSampleAtRecipeLevel( int iDSLine, HashMap<String, String> hmBatchFound ) throws SapphireException {
        Logger.logInfo( this.getClass().getSimpleName(), "Action manageSampleAtRecipeLevel Start..." );

        String sBatchid = hmBatchFound.get( "batchid" );
        Logger.logDebug( this.getClass().getSimpleName(), "sBatchid: " + sBatchid );
        Logger.logDebug( this.getClass().getSimpleName(), "iDSLine: " + iDSLine );

        Logger.logDebug( this.getClass().getSimpleName(), "dsCurrentFileInfo:\n" + dsCurrentFileInfo );

        String sBatchsamplecount = dsCurrentFileInfo.getString( iDSLine, "batchsamplecount", "" );
        int iBatchsamplecount = 0;
        String sTemplateid = dsCurrentFileInfo.getString( iDSLine, "batchsampletemplateid", "" );
        String sProductid = dsCurrentFileInfo.getString( iDSLine, "product_code_bamboo_for_recipe", "" );
        String sRecipeprodorder = dsCurrentFileInfo.getString( iDSLine, "recipeprodorder", "" );
        String sRecipematerialid = dsCurrentFileInfo.getString( iDSLine, "recipematerialid", "" );
        String sRecipebatchid = dsCurrentFileInfo.getString( iDSLine, "recipebatchid", "" );

        try {
            iBatchsamplecount = Integer.parseInt( sBatchsamplecount );
        }
        catch ( NumberFormatException nfe ) {
            iBatchsamplecount = 0;
        }

        Logger.logDebug( this.getClass().getSimpleName(), "iBatchsamplecount: " + iBatchsamplecount );
        Logger.logDebug( this.getClass().getSimpleName(), "sTemplateid: " + sTemplateid );
        Logger.logDebug( this.getClass().getSimpleName(), "sRecipeprodorder: " + sRecipeprodorder );
        Logger.logDebug( this.getClass().getSimpleName(), "sRecipematerialid: " + sRecipematerialid );
        Logger.logDebug( this.getClass().getSimpleName(), "sRecipebatchid: " + sRecipebatchid );

        if ( sRecipeprodorder.length() > 0 && sRecipematerialid.length() > 0 && sRecipebatchid.length() > 0 && iBatchsamplecount > 0 ) {
            Logger.logDebug( this.getClass().getSimpleName(), "Creating Recipe Samples2... " );
            ActionBlock abAddSampleRecipe = new ActionBlock();
            abAddSampleRecipe.setAction( "AddSampleRecipe", "AddSDI", "1" );
            abAddSampleRecipe.setActionProperty( "AddSampleRecipe", "sdcid", "Sample" );
            abAddSampleRecipe.setActionProperty( "AddSampleRecipe", "templateid", sTemplateid );
            abAddSampleRecipe.setActionProperty( "AddSampleRecipe", "batchid", sBatchid );
            abAddSampleRecipe.setActionProperty( "AddSampleRecipe", "productid", sProductid );
            abAddSampleRecipe.setActionProperty( "AddSampleRecipe", "copies", sBatchsamplecount );
            ap.processActionBlock( abAddSampleRecipe );

            String sSampleids = abAddSampleRecipe.getActionProperty( "AddSampleRecipe", "newkeyid1" );
            int iIndex = sSampleids.indexOf( ";" );
            String sFirstSample = iIndex > -1 ? sSampleids.split( ";" )[0] : sSampleids;

            Logger.logDebug( this.getClass().getSimpleName(), "sSampleids: " + sSampleids );
            Logger.logDebug( this.getClass().getSimpleName(), "sFirstSample: " + sFirstSample );

            SafeSQL safeSQL = new SafeSQL();
            StringBuilder sqlExistingCompositeSample = new StringBuilder();
            sqlExistingCompositeSample.append( "select s_sampleid " );
            sqlExistingCompositeSample.append( "from s_sample " );
            sqlExistingCompositeSample.append( "where sampletypeid = 'Composite Sample' " );
            sqlExistingCompositeSample.append( "and u_recipeprodorder = " ).append( safeSQL.addVar( sRecipeprodorder ) );
            sqlExistingCompositeSample.append( "and u_recipematerialid = " ).append( safeSQL.addVar( sRecipematerialid ) );
            sqlExistingCompositeSample.append( "and u_recipebatchid = " ).append( safeSQL.addVar( sRecipebatchid ) );
            DataSet dsExistingCompositeSample = getQueryProcessor().getPreparedSqlDataSet( sqlExistingCompositeSample.toString(), safeSQL.getValues() );
            Logger.logDebug( "ImportBatchesFromSAP", "dsExistingCompositeSample:\n " + dsExistingCompositeSample );

            if ( dsExistingCompositeSample.getRowCount() <= 0 ) {

                safeSQL = new SafeSQL();
                StringBuilder sqlDataSetLinkedToSampleRecipe = new StringBuilder();
                sqlDataSetLinkedToSampleRecipe.append( "select keyid1, sdidataid, paramlistid, paramlistversionid, variantid, dataset " );
                sqlDataSetLinkedToSampleRecipe.append( "from sdidata " );
                sqlDataSetLinkedToSampleRecipe.append( "where sdcid='Sample' " );
                sqlDataSetLinkedToSampleRecipe.append( "and keyid1 = " ).append( safeSQL.addVar( sFirstSample ) );
                DataSet dsDataSetLinkedToSampleRecipe = getQueryProcessor().getPreparedSqlDataSet( sqlDataSetLinkedToSampleRecipe.toString(), safeSQL.getValues() );
                Logger.logDebug( this.getClass().getSimpleName(), "dsDataSetLinkedToSampleRecipe:\n " + dsDataSetLinkedToSampleRecipe );

                Logger.logDebug( "No Sample composite found. Creating a new Sample composite." );
                ActionBlock abAddCompositeSample = new ActionBlock();
                abAddCompositeSample.setAction( "AddComposite", "AddComposite", "1" );
                abAddCompositeSample.setActionProperty( "AddComposite", "sampleid", sSampleids );
                abAddCompositeSample.setActionProperty( "AddComposite", "sdidataid", dsDataSetLinkedToSampleRecipe.getColumnValues( "sdidataid", ";" ) );
                abAddCompositeSample.setActionProperty( "AddComposite", "paramlistid", dsDataSetLinkedToSampleRecipe.getColumnValues( "paramlistid", ";" ) );
                abAddCompositeSample.setActionProperty( "AddComposite", "paramlistversionid", dsDataSetLinkedToSampleRecipe.getColumnValues( "paramlistversionid", ";" ) );
                abAddCompositeSample.setActionProperty( "AddComposite", "variantid", dsDataSetLinkedToSampleRecipe.getColumnValues( "variantid", ";" ) );
                abAddCompositeSample.setActionProperty( "AddComposite", "numberofsamples", String.valueOf( sSampleids.split( ";" ).length ) );
                abAddCompositeSample.setActionProperty( "AddComposite", "dataset", dsDataSetLinkedToSampleRecipe.getColumnValues( "dataset", ";" ) );
                abAddCompositeSample.setActionProperty( "AddComposite", "isrecipesample", "Y" );
                abAddCompositeSample.setActionProperty( "AddComposite", "u_recipeprodorder", sRecipeprodorder );
                abAddCompositeSample.setActionProperty( "AddComposite", "u_recipematerialid", sRecipematerialid );
                abAddCompositeSample.setActionProperty( "AddComposite", "u_recipebatchid", sRecipebatchid );
                ap.processActionBlock( abAddCompositeSample );

                String sCompositeSampleids = abAddCompositeSample.getActionProperty( "AddComposite", "newcompositeid" );
                Logger.logDebug( this.getClass().getSimpleName(), "sCompositeSampleids2: " + sCompositeSampleids );

            }
            else {
                Logger.logDebug( "Existing sample composite found" );
                String sExistingSampleComposite = dsExistingCompositeSample.getString( 0, "s_sampleid", "" );
                Logger.logDebug( "Linking recipe samples " + sSampleids + " to sample composite: " + sExistingSampleComposite );

                ActionBlock abLinkingSamplesRecipeToComposite = new ActionBlock();
                abLinkingSamplesRecipeToComposite.setAction( "AddComposite", "AddSDI", "1" );
                abLinkingSamplesRecipeToComposite.setActionProperty( "AddComposite", "sdcid", "SampleLinked" );
                abLinkingSamplesRecipeToComposite.setActionProperty( "AddComposite", "sampleid", sSampleids );
                abLinkingSamplesRecipeToComposite.setActionProperty( "AddComposite", "compositeid", StringUtil.repeat( sExistingSampleComposite, sSampleids.split( ";" ).length, BaseAction.DEFAULT_SEPARATOR ) );
                abLinkingSamplesRecipeToComposite.setActionProperty( "AddComposite", AddSDI.PROPERTY_KEYID1, StringUtil.repeat( BaseAction.NULL, sSampleids.split( ";" ).length, BaseAction.DEFAULT_SEPARATOR ) );
                abLinkingSamplesRecipeToComposite.setActionProperty( "AddComposite", AddSDI.PROPERTY_OVERRIDEAUTOKEY, BaseAction.NO );
                abLinkingSamplesRecipeToComposite.setActionProperty( "AddComposite", AddSDI.PROPERTY_COPIES, Integer.toString( sSampleids.split( ";" ).length ) );
                ap.processActionBlock( abLinkingSamplesRecipeToComposite );

            }

        }
        else {
            Logger.logDebug( this.getClass().getSimpleName(), "No Recipe samples created." );
        }

        Logger.logInfo( this.getClass().getSimpleName(), "Action manageSampleAtRecipeLevel End." );
    }

    private DataSet getExistingCompositeSampleInfo() throws Exception {
        Logger.logInfo( this.getClass().getSimpleName(), "Action getExistingCompositeSampleInfo Start..." );

        dsExistingCompositeSampleInfo = new DataSet();

        String sRecipeprodorders = dsCurrentFileInfo.getColumnValues( "recipeprodorder", ";" );
        String sRecipematerialids = dsCurrentFileInfo.getColumnValues( "recipematerialid", ";" );
        String sRecipebatchids = dsCurrentFileInfo.getColumnValues( "recipebatchid", ";" );

        if ( sRecipeprodorders.length() > 0 && sRecipematerialids.length() > 0 && sRecipebatchids.length() > 0 ) {
            Logger.logDebug( this.getClass().getSimpleName(), "Looking for existing composite samples" );
            Logger.logDebug( this.getClass().getSimpleName(), "sRecipeprodorders: " + sRecipeprodorders );
            Logger.logDebug( this.getClass().getSimpleName(), "sRecipematerialids: " + sRecipematerialids );
            Logger.logDebug( this.getClass().getSimpleName(), "sRecipebatchids: " + sRecipebatchids );

            SafeSQL safeSQL = new SafeSQL();
            StringBuilder sql = new StringBuilder();
            sql.append( "select s_sampleid, u_recipeprodorder, u_recipematerialid, u_recipebatchid " );
            sql.append( "from s_sample " );
            sql.append( "where sampletypeid = 'Composite Sample' " );
            sql.append( "and u_recipeprodorder IN (" ).append( safeSQL.addIn( sRecipeprodorders, ";" ) ).append( ") " );
            sql.append( "and u_recipematerialid IN (" ).append( safeSQL.addIn( sRecipematerialids, ";" ) ).append( ") " );
            sql.append( "and u_recipeprodorder IN (" ).append( safeSQL.addIn( sRecipebatchids, ";" ) ).append( ") " );
            DataSet dsExistingCompositeSampleInfo = getQueryProcessor().getPreparedSqlDataSet( sql.toString(), safeSQL.getValues() );

        }
        else {
            Logger.logDebug( this.getClass().getSimpleName(), "Not looking for existing composite samples" );
        }

        Logger.logDebug( this.getClass().getSimpleName(), "dsExistingCompositeSampleInfo:\n " + dsExistingCompositeSampleInfo );

        Logger.logInfo( this.getClass().getSimpleName(), "Action getExistingCompositeSampleInfo End" );
        return dsExistingCompositeSampleInfo;

    }

}
