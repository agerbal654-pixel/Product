package sapphire.custom.danoneworld;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.TimeZone;

import com.labvantage.opal.util.OpalUtil;
import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.M18NUtil;
import sapphire.util.StringUtil;
import sapphire.xml.PropertyList;

public class ImportMESSample2 extends BaseAction {

    private String sFilesPathToImport;
    private String sDirectory;
    private String sEmailLogFrom;

    private QueryProcessor qp = null;
    private ActionProcessor ap = null;
    private DataSet dsFileInfo = null;
    private DataSet dsFileInfoAnalysis = null;
    private DataSet dsSample = null;
    private BufferedReader brCurrentBufferReader = null;
    private FileReader frCurrentFileReader = null;
    private final FileWriter fwErrorFileWriter = null;                //Error File Writer
    private final BufferedWriter bwErrorBufferWriter = null;            //Error File Buffer Writer
    private FileWriter fwLogFileWriter = null;                    //Log File Writer
    private BufferedWriter bwLogBufferWriter = null;            //Log File Buffer Writer
    private static boolean flag_execute = false;
    private File fCurrentFile = null;

    private StringBuffer sbInfoToLog = null;
    private StringBuffer sbErrorLines = null;

    private boolean sampleCreated = false;
    private boolean nozzleVersion = false;
    private int currentFileLineFields = 0;

    //BAMBOO-381
    private boolean newPallet = false;


    public void processAction( PropertyList properties ) throws SapphireException {
        Logger.logInfo( this.getClass().getSimpleName(), "Action ImportMESSample2 Start..." );
        try {
            ap = getActionProcessor();
            qp = getQueryProcessor();
            sFilesPathToImport = properties.getProperty( "file" );
            sDirectory = properties.getProperty( "sinputdir" );
            sEmailLogFrom = properties.getProperty( "sglobalfrommail" );

            Boolean bError = processFilePath( sFilesPathToImport );
            if ( !bError ) {
                bError = treatmentData();
                if ( !bError ) bError = addOrUpdateSampleInDataBase( sFilesPathToImport );
                if ( bError ) {
                    manageError( sFilesPathToImport );
                }
                else {
                    //Move file in a subdirectory (
                    Logger.logInfo( "ImportMESSample2", "File " + fCurrentFile.getName() + " is going to be moved to subdirectory \"ARCHIVES\" " );
                    String sDestination = "ARCHIVES";
                    movefile( fCurrentFile, new File( new StringBuffer( sDirectory ).append( File.separator ).append( sDestination ).append( File.separator ).toString() ), true );
                }
            }
            else {
                manageError( sFilesPathToImport );
            }
        }
        catch ( Exception e ) {
            e.printStackTrace();

            dsFileInfo.addRow();
            dsFileInfo.setString( 0, "error", "Y" );
            dsFileInfo.setString( 0, "errormsg", "The file " + fCurrentFile + " has encountered exception: " + e.getMessage() );
            dsFileInfo.setString( 0, "errorline", new StringBuffer().append( 1 ).toString() );
            dsFileInfo.setString( 0, "errortype", "Exception" );

            try {
                manageError( sFilesPathToImport );
            }
            catch ( Exception ex ) {
                ex.printStackTrace();
            }
        }
        finally {
            closeResources();
            fCurrentFile = null;
        }

        Logger.logInfo( this.getClass().getSimpleName(), "Action ImportMESSample2 END" );

    }

    private void closeResources() {
        Logger.logInfo( "ImportMESSample2", "Procedure closeResources Begin..." );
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
            System.err.println( "Error closing resources: " + e.getMessage() );
        }
        Logger.logInfo( "ImportMESSample2", "Procedure closeResources End..." );
    }

    /**
     * Populated dsAddSample with Data from File
     *
     * @return
     * @throws Exception
     */
    private boolean treatmentData() throws Exception {
        Logger.logInfo( "ImportMESSample2", "Procedure treatmentData Begin..." );
        boolean bError = false;
        HashMap<String, String> hmFilter = null;
        int iRow = 0;
        //Retrieve LIMS Batch
        DataSet dsBatches = getBatchInfo();

        for ( int i = 0; i < dsFileInfo.getRowCount(); i++ ) {
            HashMap<String, String> filter = filterBatchRow( i );
            if ( filter == null ) {
                bError = missingInputProdOrd_SapMaterial( i );
            }
            if ( !bError ) {
                DataSet dsOneBatch = dsBatches.getFilteredDataSet( filter );
                String templateId = dsFileInfo.getValue( i, "sampletemplate", "" );
                String recipeId = dsFileInfo.getValue( i, "recipeid", "" );

                //BAMBOO-370
                DataSet dsSamplePointInfo = getSamplePointID();

                if ( ( !nozzleVersion ) || ( nozzleVersion && dsSamplePointInfo.getRowCount() == 1 ) || ( nozzleVersion && dsSamplePointInfo.getRowCount() == 0 && dsFileInfo.getValue( 0, "nozzleid", "" ).isEmpty() ) ) {
                    if ( dsOneBatch.getRowCount() == 1 ) {
                        Logger.logInfo( "ImportMESSample2", "Filtered dsOneBatch:" );
                        dsOneBatch.showData();
                        if ( checkTemplate( templateId ) && checkReleased( recipeId ) ) {
                            String sampleid = checkExistingSample( recipeId );
                            sampleCreated = sampleid.equals( "empty" );
                            iRow = dsSample.addRow();
                            bError = setSampleDetails( sampleid, dsOneBatch, dsSamplePointInfo, recipeId, i );
                        }
                        else {
                            bError = handleTemplateOrReleaseError( templateId, recipeId, i );
                        }
                    }
                    else {
                        bError = handleNotUniqueBatches( i, dsOneBatch );
                    }
                }
                else {
                    bError = handleSamplePointError( dsSamplePointInfo, recipeId, i );
                }
            }
        }
        Logger.logInfo( "ImportMESSample2", "Procedure treatmentData End..." );
        return bError;
    }

    private boolean handleSamplePointError( DataSet dsSamplePointInfo, String recipeId, int i ) {
        Logger.logInfo( "ImportMESSample2", "Procedure handleSamplePointError Start..." );
        boolean bError = false;
        String prod_line = dsFileInfo.getValue( 0, "prodline", "" );
        String nozzleid = dsFileInfo.getValue( 0, "nozzleid", "" );
        if ( nozzleVersion && dsSamplePointInfo.getRowCount() == 0 ) {
            bError = true;
            dsFileInfo.setString( i, "error", "Y" );
            dsFileInfo.setString( i, "errormsg", "No candidate values found for the update of Sample Point on the target Sample. Cannot create Sample for input MES Sample ID [RecipeId \"" + recipeId + "\"]." );
            dsFileInfo.setString( i, "errorline", new StringBuffer().append( i + 1 ).toString() );
            dsFileInfo.setString( i, "errortype", "No sample point found" );
            Logger.logInfo( "ImportMESSample2", "No Sample Point found for production line " + prod_line + "and nozzle id " + nozzleid + " to set on Sample. Cannot create Sample for input MES Sample ID [RecipeId \"" + recipeId + "\"]." );
        }
        else if ( nozzleVersion && dsSamplePointInfo.getRowCount() > 1 ) {
            bError = true;
            dsFileInfo.setString( i, "error", "Y" );
            dsFileInfo.setString( i, "errormsg", "Multiple candidate values found for the update of Sample Point on the target Sample. Cannot create Sample for input MES Sample ID [RecipeId \"" + recipeId + "\"]." );
            dsFileInfo.setString( i, "errorline", new StringBuffer().append( i + 1 ).toString() );
            dsFileInfo.setString( i, "errortype", "More than one samplepointid found" );
            Logger.logInfo( "ImportMESSample2", "More than one Sample Point found for production line " + prod_line + "and nozzle id " + nozzleid + " Cannot create Sample for input MES Sample ID [RecipeId \"" + recipeId + "\"]." );

        }
        Logger.logInfo( "ImportMESSample2", "Procedure handleSamplePointError End..." );
        return bError;
    }

    private boolean handleNotUniqueBatches( int i, DataSet dsOneBatch ) {
        //BAMBOO-368 -- Error handling of more than one batch or none match in LIMS
        Logger.logInfo( "ImportMESSample2", "Procedure handleNotUniqueBatches Start..." );
        String plantNb = dsFileInfo.getValue( i, "plantnb", "" );
        String sapBatchId = dsFileInfo.getValue( i, "sapbatchid", "" );
        String recipeId = dsFileInfo.getValue( i, "recipeid", "" );
        String prodOrderNb = dsFileInfo.getValue( i, "prodordernb", "" );
        String sapMaterialCode = dsFileInfo.getValue( i, "sapmaterialcode", "" );

        dsFileInfo.setString( i, "error", "Y" );
        dsFileInfo.setString( i, "errorline", new StringBuffer().append( i + 1 ).toString() );
        dsFileInfo.setString( i, "errortype", "LIMS Batch ID not found" );

        StringBuilder errorMsg = new StringBuilder();

        if ( !prodOrderNb.isEmpty() ) {

            errorMsg.append( "Unique LIMS Batch could not be found for the input PlantNb \"" ).append( plantNb )
                    .append( "\" - SAPBatchID \"" ).append( sapBatchId )
                    .append( "\" - ProdOrderNb \"" ).append( prodOrderNb )
                    .append( "\" combination. Cannot create Sample for the input MES Sample Id [RecipeId \"" ).append( recipeId ).append( "\"]." ).toString();
            Logger.logInfo( "ImportMESSample2", errorMsg );

        }
        else if ( !sapMaterialCode.isEmpty() ) {
            errorMsg.append( "Unique LIMS Batch could not be found for the input PlantNb \"" ).append( plantNb )
                    .append( "\" - SAPBatchID \"" ).append( sapBatchId ).append( "\" - SAPMaterialCode \"" ).append( sapMaterialCode )
                    .append( "\" combination. Cannot create Sample for the input MES Sample Id [RecipeId \"" ).append( recipeId ).append( "\"]." ).toString();
            Logger.logInfo( "ImportMESSample2", errorMsg );
        }

        dsFileInfo.setString( i, "errormsg", errorMsg.toString() );

        Logger.logInfo( "ImportMESSample2", "Procedure handleNotUniqueBatches End..." );
        return true;
    }

    private boolean setSampleDetails( String sampleId, DataSet dsOneBatch, DataSet dsSamplePointInfo, String recipeId, int i ) throws SapphireException {
        Logger.logInfo( "ImportMESSample2", "Procedure setSampleDetails Start..." );
        boolean bError = false;
        String prod_line = dsFileInfo.getValue( 0, "prodline", "empty" );
        String recipeBatchId = dsFileInfo.getValue( 0, "recipebatchid", "empty" );
        String planb = dsFileInfo.getValue( 0, "plantnb", "empty" );
        String batchId = dsOneBatch.getValue( 0, "s_batchid" );

        dsSample.setString( 0, "sampleid", sampleId );
        dsSample.setString( 0, "batchid", dsOneBatch.getValue( 0, "s_batchid" ) );
        dsSample.setString( 0, "templateid", dsFileInfo.getValue( i, "sampletemplate" ) );
        dsSample.setString( 0, "collectiondt", dsFileInfo.getValue( i, "samplecoldatetime" ) );
        dsSample.setString( 0, "productid", dsFileInfo.getValue( i, "sapmaterialcode" ) );
        dsSample.setString( 0, "securitydepartment", dsOneBatch.getValue( 0, "securitydepartment" ) );
        dsSample.setString( 0, "securityuser", dsOneBatch.getValue( 0, "securityuser" ) );
        dsSample.setString( 0, "starttestingdt", sapphire.action.BaseAction.NULL );

        //BAMBOO-370
        //NozzleID has value set samplepointid on sample
        if ( nozzleVersion ) {
            dsSample.setString( 0, "samplepointid", dsSamplePointInfo.getString( 0, "s_samplepointid", "" ) );
        }
        //370 in case no NozzleID then samplepoint for sample should be empty
        else {
            dsSample.setString( 0, "samplepointid", "" );
        }

        //BAMBOO-370
        bError = updateBatch( batchId, prod_line, recipeBatchId, planb, recipeId, i );
        //BAMBOO-381 - After all checks if there still no error, check pallet
        if ( !bError ) {
            String ssccnumber = dsFileInfo.getValue( i, "ssccnumber", "" );
            if ( !ssccnumber.equals( "" ) ) {
                String palletid = checkExistingPallet( ssccnumber );
                dsSample.setString( 0, "palletid", palletid );
            }
        }
        Logger.logInfo( "ImportMESSample2", "Procedure setSampleDetails End..." );
        return bError;
    }

    private boolean handleTemplateOrReleaseError( String templateId, String recipeId, int i ) {
        if ( !checkTemplate( templateId ) ) {
            dsFileInfo.setString( i, "error", "Y" );
            dsFileInfo.setString( i, "errormsg", "SampleTemplateId " + templateId + " not found in Bamboo for MES sample " + recipeId );
            dsFileInfo.setString( i, "errorline", new StringBuffer().append( i + 1 ).toString() );
            dsFileInfo.setString( i, "errortype", "SampleTemplateIdnot found" );
            Logger.logInfo( "ImportMESSample2", "SampleTemplateId " + templateId + " not found in Bamboo for MES sample " + recipeId );
        }
        else if ( !checkReleased( recipeId ) ) {
            dsFileInfo.setString( i, "error", "Y" );
            dsFileInfo.setString( i, "errormsg", "Sample " + recipeId + " already released in Bamboo, no update" );
            dsFileInfo.setString( i, "errorline", new StringBuffer().append( i + 1 ).toString() );
            dsFileInfo.setString( i, "errortype", "Sample is Released" );
            Logger.logInfo( "ImportMESSample2", "Sample " + recipeId + " already released in Bamboo, no update" );
        }
        return true;
    }

    /**
     * Error case when both ProdOrderNb and SAPMaterialCode are not present in the file
     */
    private boolean missingInputProdOrd_SapMaterial( int i ) {

        ////BAMBOO-368 - New error messages in case neither ProdOrderNb nor SAPMaterialCode are present
        dsFileInfo.setString( i, "error", "Y" );
        dsFileInfo.setString( i, "errormsg", new StringBuffer( "Neither ProdOrderNb nor SAPMaterialCode present in the input record. Cannot create Sample for the input MES Sample Id [RecipeId \"" )
                .append( dsFileInfo.getValue( i, "recipeid", "" ) )
                .append( "\"]." ).toString() );
        dsFileInfo.setString( i, "errorline", new StringBuffer().append( i + 1 ).toString() );
        dsFileInfo.setString( i, "errortype", "LIMS Batch ID not found" );
        Logger.logInfo( "ImportMESSample2", new StringBuffer( "******CUSTOM INFO (Error): No LIMS Batch found for SAP Batch Number \"" ).append( dsFileInfo.getValue( i, "sapbatchid", "" ) ).append( "\" (no sapmaterialcode and prodordernb defined in the file)." ).toString() );
        return true;

    }

    private HashMap<String, String> filterBatchRow( int rowIndex ) {
        Logger.logInfo( "ImportMESSample2", "Procedure filterBatchRow Start..." );
        HashMap<String, String> filter = new HashMap<>();

        String sapBatchId = dsFileInfo.getValue( rowIndex, "sapbatchid", "" );
        filter.put( "u_erp_code", sapBatchId );

        String prodOrderNb = dsFileInfo.getValue( rowIndex, "prodordernb", "" );
        String sapMaterialCode = dsFileInfo.getValue( rowIndex, "sapmaterialcode", "" );

        if ( !prodOrderNb.isEmpty() ) {
            Logger.logInfo( "ImportMESSample2", "prodOrderNb=" + prodOrderNb );
            filter.put( "u_workorderid", prodOrderNb );
        }
        else if ( !sapMaterialCode.isEmpty() ) {
            Logger.logInfo( "ImportMESSample2", "sapMaterialCode=" + sapMaterialCode );
            filter.put( "productid", sapMaterialCode );
        }
        else {
            Logger.logInfo( "ImportMESSample2", "filterBatchRow returns null" );
            Logger.logInfo( "ImportMESSample2", "Procedure filterBatchRow End..." );
            return null;
        }
        Logger.logInfo( "ImportMESSample2", "Procedure filterBatchRow End..." );
        return filter;
    }

    /**
     * Initialisation of used Dataset
     */
    private void initialisationDataSet() {
        Logger.logInfo( "ImportMESSample2", "Procedure initialisationDataSet Begin..." );

        dsFileInfo = new DataSet();
        dsFileInfo.addColumn( "plantnb", DataSet.STRING );
        dsFileInfo.addColumn( "fromsystem", DataSet.STRING );
        dsFileInfo.addColumn( "tosystem", DataSet.STRING );
        dsFileInfo.addColumn( "msgid", DataSet.STRING );
        dsFileInfo.addColumn( "msgtype", DataSet.STRING );

        dsFileInfo.addColumn( "samplecoldatetime", DataSet.STRING );
        dsFileInfo.addColumn( "sapbatchid", DataSet.STRING );
        dsFileInfo.addColumn( "recipebatchid", DataSet.STRING );
        dsFileInfo.addColumn( "recipeid", DataSet.STRING );
        dsFileInfo.addColumn( "sampletemplate", DataSet.STRING );
        dsFileInfo.addColumn( "sapmaterialcode", DataSet.STRING );
        dsFileInfo.addColumn( "prodordernb", DataSet.STRING );
        dsFileInfo.addColumn( "prodline", DataSet.STRING );
        dsFileInfo.addColumn( "ssccnumber", DataSet.STRING );
        dsFileInfo.addColumn( "recipesample", DataSet.STRING );
        //Add Nozzleid
        dsFileInfo.addColumn( "nozzleid", DataSet.STRING );

        dsFileInfo.addColumn( "error", DataSet.STRING );
        dsFileInfo.addColumn( "errormsg", DataSet.STRING );
        dsFileInfo.addColumn( "errorline", DataSet.STRING );
        dsFileInfo.addColumn( "errortype", DataSet.STRING );
        dsFileInfo.addColumn( "line", DataSet.STRING );


        dsFileInfoAnalysis = new DataSet();
        dsFileInfoAnalysis.addColumn( "analysiscode", DataSet.STRING );
        dsFileInfoAnalysis.addColumn( "method", DataSet.STRING );
        dsFileInfoAnalysis.addColumn( "version", DataSet.STRING );
        dsFileInfoAnalysis.addColumn( "paramdatetime", DataSet.STRING );
        dsFileInfoAnalysis.addColumn( "paramid", DataSet.STRING );
        dsFileInfoAnalysis.addColumn( "paramvalue", DataSet.STRING );

        dsFileInfoAnalysis.addColumn( "error", DataSet.STRING );
        dsFileInfoAnalysis.addColumn( "errormsg", DataSet.STRING );
        dsFileInfoAnalysis.addColumn( "errorline", DataSet.STRING );
        dsFileInfoAnalysis.addColumn( "errortype", DataSet.STRING );
        dsFileInfoAnalysis.addColumn( "linenumber", DataSet.NUMBER );
        dsFileInfoAnalysis.addColumn( "line", DataSet.STRING );

        dsSample = new DataSet();
        dsSample.addColumn( "sampleid", DataSet.STRING );
        dsSample.addColumn( "batchid", DataSet.STRING );
        dsSample.addColumn( "template", DataSet.STRING );
        dsSample.addColumn( "collectiondt", DataSet.STRING );
        dsSample.addColumn( "productid", DataSet.STRING );
        dsSample.addColumn( "workorder", DataSet.STRING );
        dsSample.addColumn( "palletid", DataSet.STRING );
        dsSample.addColumn( "securitydepartment", DataSet.STRING );
        dsSample.addColumn( "securityuser", DataSet.STRING );
        dsSample.addColumn( "starttestingdt", DataSet.STRING );

        //BAMBOO-370
        dsSample.addColumn( "samplepointid", DataSet.STRING );

        Logger.logInfo( "ImportMESSample2", "Procedure initialisationDataSet End..." );
    }

    //BAMBOO-370
    //Update the batch info with the one from the file if not empty
    private boolean updateBatch( String batchid, String prod_line, String recipebatchid, String planb, String recipeid, int i ) throws SapphireException {
        Logger.logInfo( "ImportMESSample2", "Procedure updateBatch Start..." );
        boolean bError = false;
        boolean bUpdate = false;

        String sql = "select u_mesbatchid, u_production_line from s_batch where s_batchid='" + batchid + "'";
        DataSet dsBatch = this.getQueryProcessor().getSqlDataSet( sql );

        PropertyList pl = new PropertyList();
        pl.setProperty( "sdcid", "Batch" );
        pl.setProperty( "keyid1", batchid );

        if ( dsBatch.getValue( 0, "u_mesbatchid", "empty" ).equals( "empty" ) ) {
            pl.setProperty( "u_mesbatchid", recipebatchid );
            bUpdate = true;
        }

        //Update the s_batch.u_production_line only first time
        if ( dsBatch.getValue( 0, "u_production_line", "empty" ).equals( "empty" ) && !prod_line.equals( "empty" ) ) {

            //BAMBOO-370
            //Retrieve Sample Point for updating batch SDC based on the prod_line input
            StringBuffer sbSqlSamplePointInfo = new StringBuffer();
            sbSqlSamplePointInfo.append( "select s_samplepointid " );
            sbSqlSamplePointInfo.append( "from s_samplepoint " );
            sbSqlSamplePointInfo.append( "where u_erp_code = '" ).append( prod_line ).append( "' " );
            sbSqlSamplePointInfo.append( "and securitydepartment  LIKE concat('%',concat('-','" ).append( planb ).append( "'))" );

            DataSet dsSamplePointInfo = this.getQueryProcessor().getSqlDataSet( sbSqlSamplePointInfo.toString() );
            Logger.logInfo( "dsSamplePointInfo: " );
            dsSamplePointInfo.showData();

            if ( dsSamplePointInfo.getRowCount() == 1 ) {
                String sSamplePoint = dsSamplePointInfo.getString( 0, "s_samplepointid", "" );
                pl.setProperty( "u_production_line", sSamplePoint );
                bUpdate = true;
            }
            else if ( dsSamplePointInfo.getRowCount() > 1 ) {
                bError = true;
                dsFileInfo.setString( i, "error", "Y" );
                dsFileInfo.setString( i, "errormsg", "Multiple candidate values found for the update of Production Line on the related Batch " + batchid + ". Cannot continue / create Sample for input MES Sample ID [RecipeId \"" + recipeid + "\"]." );
                dsFileInfo.setString( i, "errorline", new StringBuffer().append( i + 1 ).toString() );
                dsFileInfo.setString( i, "errortype", "More than one samplepointid found" );
                Logger.logInfo( "ImportMESSample2", "More than one Sample Point found for Production Line " + prod_line + " while attempting to update the related Batch " + batchid );
            }
            else {
                bError = true;
                dsFileInfo.setString( i, "error", "Y" );
                dsFileInfo.setString( i, "errormsg", "No candidate values found for the update of Production Line on the related Batch " + batchid + ". Cannot continue / create Sample for input MES Sample ID [RecipeId \"" + recipeid + "\"]." );
                dsFileInfo.setString( i, "errorline", new StringBuffer().append( i + 1 ).toString() );
                dsFileInfo.setString( i, "errortype", "No sample point found" );
                Logger.logInfo( "ImportMESSample2", "No sample point found for Production Line " + prod_line + " while attempting to update the related Batch " + batchid );
            }
        }
        //BAMBOO-370
        //Logs for tracing cases when no update is required
        else {

            if ( !prod_line.equals( "empty" ) ) {
                Logger.logInfo( "ImportMESSample2", "Batch " + batchid + " for input Plant Nb " + planb + " and Production Line " + prod_line + " already has a value populated for u_production_line. Skipping the update... " );
            }
            else {
                Logger.logInfo( "ImportMESSample2", "Batch " + batchid + " for input Plant Nb " + planb + " already has a value populated for u_production_line. Skipping the update... " );
            }
        }
        if ( bUpdate ) {
            this.getActionProcessor().processAction( "EditSDI", "1", pl );
        }
        Logger.logInfo( "ImportMESSample2", "Procedure updateBatch End..." );
        return bError;
    }

    private String checkExistingSample( String recipeid ) {
        Logger.logInfo( "ImportMESSample2", "Procedure checkExistingSample Start..." );
        String sql = "Select s.s_sampleid from s_sample s "
                + "join sdialias sdi on s.s_sampleid=sdi.keyid1 and sdi.aliastype='MESSampleID' "
                + "where sdi.aliasid='" + recipeid + "'";
        DataSet dsReleased = this.getQueryProcessor().getSqlDataSet( sql );

        if ( !dsReleased.getValue( 0, "s_sampleid", "empty" ).equals( "empty" ) ) {
            Logger.logInfo( "ImportMESSample2", "Procedure checkExistingSample End..." );
            return dsReleased.getValue( 0, "s_sampleid", "empty" );
        }
        Logger.logInfo( "ImportMESSample2", "Sample do not exist" );
        Logger.logInfo( "ImportMESSample2", "Procedure checkExistingSample End..." );
        return "empty";
    }

    //Check if the sample with the alias provided is at a Released status
    private boolean checkReleased( String recipeid ) {
        String sql = "Select s.s_sampleid, s.samplestatus from s_sample s "
                + "join sdialias sdi on s.s_sampleid=sdi.keyid1 and sdi.aliastype='MESSampleID' "
                + "where sdi.aliasid='" + recipeid + "'";
        DataSet dsReleased = this.getQueryProcessor().getSqlDataSet( sql );

        return !dsReleased.getValue( 0, "samplestatus", "empty" ).equals( "Released" );
    }

    //Check if the template provided exists in BAMBOO
    private boolean checkTemplate( String templateId ) {
        String sql = "Select * from s_sample where s_sampleid='" + templateId + "'";
        DataSet dsTemplate = this.getQueryProcessor().getSqlDataSet( sql );

        return dsTemplate.getRowCount() > 0;
    }

    /**
     * LIMS Batch Id for Local ERP number equals the field "SAPBatchNumber" + associated to good product ERP Code (field "SAPMaterialCode")
     * AND -
     * - U_ERP_CODE.SITE = Batch Site (S_BATCH - SECURITYDEPARTMENT)
     * - u_ERP_CODE.STATUS = ï¿½Activeï¿½
     *
     * @return
     * @throws SapphireException
     */
    private DataSet getBatchInfo() throws SapphireException {
        Logger.logInfo( "ImportMESSample2", "Procedure getBatchInfo Begin..." );

        String ssapbatchid = OpalUtil.getUniqueValues( dsFileInfo.getColumnValues( "sapbatchid", ";" ), ";" ).replaceAll( ";", "','" );

        //BAMBOO-368 - Add PlantNB to the below query to retrieve the LIMS batch ID
        String plantnb = OpalUtil.getUniqueValues( dsFileInfo.getColumnValues( "plantnb", ";" ), ";" ).replaceAll( ";", "','" );


        StringBuffer sbSQL = new StringBuffer( "SELECT ba.s_batchid, ba.securitydepartment, ba.securityuser, ba.u_erp_code, ba.productid, ba.u_workorderid " )
                .append( "FROM s_batch ba " )
                .append( "WHERE ba.u_erp_code IN ('" ).append( ssapbatchid ).append( "') " )
                //BAMBOO-368
                .append( "and securitydepartment  LIKE concat('%',concat('-','" ).append( plantnb ).append( "'))" );

        DataSet dsBatchInfo = qp.getSqlDataSet( sbSQL.toString() );
        if ( dsBatchInfo.getRowCount() > 0 ) {
            Logger.logInfo( "ImportMESSample2", "DataSet dsBatchInfo" );
            dsBatchInfo.showData();
        }

        Logger.logInfo( "ImportMESSample2", "Procedure getBatchInfo End..." );
        return dsBatchInfo;
    }

    /**
     * Add Sample with data found in one file.
     *
     * @throws SapphireException
     */
    private boolean addOrUpdateSampleInDataBase( String sCurrentFileName ) throws SapphireException {
        Logger.logInfo( "ImportMESSample2", "Procedure addOrUpdateSampleInDataBase Begin..." );
        boolean bError = false;
        //we use getValue because just one sample by file
        if ( dsSample.getRowCount() == 1 ) {
            Logger.logInfo( "ImportMESSample2", new StringBuffer( "User " ).append( connectionInfo.getSysuserId() ) );
            //we use getValue
            String stCollectiondtFile = dsSample.getValue( 0, "collectiondt", "" );
            String collectiondt = getLocalDate( "", stCollectiondtFile.substring( 0, 8 ), stCollectiondtFile.substring( 8, 14 ) );

            //G-10789, G-10903
            if ( sampleCreated ) {
                addSample( collectiondt );
            }
            else {
                editSample( collectiondt );
            }

            bError = enterResults( sCurrentFileName, dsSample.getValue( 0, "sampleid", "" ) );
        }
        else {
            Logger.logInfo( "ImportMESSample2", "not import the file because the file must contain only one Sample not more" );
            return bError;
        }

        Logger.logInfo( "ImportMESSample2", "Procedure addOrUpdateSampleInDataBase End..." );
        return bError;
    }

    private void editSample( String collectiondt ) throws ActionException {
        Logger.logInfo( "ImportMESSample2", "Procedure editSample Start..." );
        String sActionName;
        sActionName = "EditSample";
        ActionBlock abEditSample = new ActionBlock();
        abEditSample.setAction( sActionName, "EditSDI", "1" );
        abEditSample.setActionProperty( sActionName, "sdcid", "Sample" );
        abEditSample.setActionProperty( sActionName, "keyid1", dsSample.getColumnValues( "sampleid", ";" ) );
        abEditSample.setActionProperty( sActionName, "batchid", dsSample.getColumnValues( "batchid", ";" ) );
        abEditSample.setActionProperty( sActionName, "collectiondt", collectiondt );
        abEditSample.setActionProperty( sActionName, "productid", dsSample.getColumnValues( "productid", ";" ) );
        abEditSample.setActionProperty( sActionName, "workorderid", dsSample.getColumnValues( "workorderid", ";" ) );
        abEditSample.setActionProperty( sActionName, "u_palletid", dsSample.getColumnValues( "palletid", ";" ) );
        abEditSample.setActionProperty( sActionName, "u_recipesample", dsFileInfo.getValue( 0, "recipesample", "" ) );
        abEditSample.setActionProperty( sActionName, "samplepointid", dsSample.getString( 0, "s_samplepointid", "" ) );
        if ( nozzleVersion ) {
            abEditSample.setActionProperty( sActionName, "u_nozzleid", dsFileInfo.getValue( 0, "nozzleid", "" ) );
        }
        try {
            ap.processActionBlock( abEditSample );
        }
        catch ( Exception e ) {
            if ( newPallet ) {
                //BAMBOO-381 - Delete new Pallet if edit of sample fails
                PropertyList props = new PropertyList();
                props.setProperty( "sdcid", "Pallet" );
                props.setProperty( "keyid1", dsSample.getColumnValues( "palletid", ";" ) );
                props.setProperty( "auditreason", "Delete Pallet in ImportMESSample" );
                ap.processAction( "DeleteSDI", "1", props, true );
                Logger.logInfo( "ImportMESSample2", "Fail to editSample , delete Pallet created in ImportMESSample2" );
            }
        }
        Logger.logInfo( "ImportMESSample2", "Procedure editSample End..." );
    }

    private void addSample( String collectiondt ) throws ActionException {
        Logger.logInfo( "ImportMESSample2", "Procedure addSample Start..." );
        String sActionName;
        sActionName = "AddSample";
        ActionBlock abAddSample = new ActionBlock();
        abAddSample.setAction( sActionName, "AddSDI", "1" );
        abAddSample.setActionProperty( sActionName, "sdcid", "Sample" );
        abAddSample.setActionProperty( sActionName, "batchid", dsSample.getValue( 0, "batchid", "" ) );
        abAddSample.setActionProperty( sActionName, "templateid", dsSample.getValue( 0, "templateid", "" ) );
        abAddSample.setActionProperty( sActionName, "collectiondt", collectiondt );
        abAddSample.setActionProperty( sActionName, "productid", dsSample.getValue( 0, "productid", "" ) );
        abAddSample.setActionProperty( sActionName, "workorderid", dsSample.getValue( 0, "workorder", "" ) );
        abAddSample.setActionProperty( sActionName, "u_palletid", dsSample.getValue( 0, "palletid", "" ) );
        abAddSample.setActionProperty( sActionName, "securitydepartment", dsSample.getValue( 0, "securitydepartment", "" ) );
        abAddSample.setActionProperty( sActionName, "securityuser", dsSample.getValue( 0, "securityuser", "" ) );
        abAddSample.setActionProperty( sActionName, "samplestatus", "Initial" );//G-10789
        abAddSample.setActionProperty( sActionName, "u_recipesample", dsFileInfo.getValue( 0, "recipesample", "" ) );
        abAddSample.setActionProperty( sActionName, "samplepointid", dsSample.getString( 0, "samplepointid", "" ) );
        if ( nozzleVersion ) {
            abAddSample.setActionProperty( sActionName, "u_nozzleid", dsFileInfo.getValue( 0, "nozzleid", "" ) );
        }

        if ( dsFileInfoAnalysis.getRowCount() > 0 ) {
            Logger.logInfo( "ImportMESSample2", new StringBuffer( "Timezone " ).append( connectionInfo.getTimeZone() ) );
            String stParamDateTimeFile = dsFileInfoAnalysis.getValue( 0, "paramdatetime", "" );
            String paramdatetime = getLocalDate( "", stParamDateTimeFile.substring( 0, 8 ), stParamDateTimeFile.substring( 8, 14 ) );
            abAddSample.setActionProperty( sActionName, "starttestingdt", paramdatetime );
        }

        try {
            ap.processActionBlock( abAddSample );
            dsSample.setString( 0, "sampleid", abAddSample.getActionProperty( sActionName, "newkeyid1" ) );
        }
        catch ( Exception e ) {
            if ( newPallet ) {
                //BAMBOO-381 - Delete new Pallet if add of sample fails
                PropertyList props = new PropertyList();
                props.setProperty( "sdcid", "Pallet" );
                props.setProperty( "keyid1", dsSample.getColumnValues( "palletid", ";" ) );
                props.setProperty( "auditreason", "Delete Pallet in ImportMESSample" );
                ap.processAction( "DeleteSDI", "1", props, true );
                Logger.logInfo( "ImportMESSample2", "Fail to editSample , delete Pallet created in ImportMESSample2" );
            }

        }
        addAlias();
        Logger.logInfo( "ImportMESSample2", "Procedure addSample End..." );
    }

    private void addAlias() throws ActionException {
        String sActionName;
        sActionName = "AddAlias";
        ActionBlock abAlias = new ActionBlock();
        abAlias.setAction( sActionName, "AddSDIAlias", "1" );
        abAlias.setActionProperty( sActionName, "sdcid", "Sample" );
        abAlias.setActionProperty( sActionName, "keyid1", dsSample.getValue( 0, "sampleid", "" ) );
        abAlias.setActionProperty( sActionName, "aliasid", dsFileInfo.getValue( 0, "recipeid", "" ) );
        abAlias.setActionProperty( sActionName, "aliastype", "MESSampleID" );//G-10789
        ap.processActionBlock( abAlias );
    }

    private boolean enterResults( String sCurrentFileName, String sCurrentKeyid1 ) throws SapphireException {
        Logger.logInfo( "ImportMESSample2", "Procedure enterResults Begin..." );
        boolean bError = false;
        String sActionName = "";
        StringBuffer sbSQL = new StringBuffer( "SELECT sdidataitem.keyid1, sdidataitem.paramlistid , sdidataitem.paramlistversionid, " )
                .append( "sdidataitem.variantid, sdidataitem.dataset,CAST(sdidataitem.dataset AS NVARCHAR) as chardataset, sdidataitem.paramid, sdidataitem.paramtype, " )
                .append( "sdidataitem.replicateid, CAST(sdidataitem.replicateid AS NVARCHAR) as charreplicateid, sdidataitem.enteredtext as enteredtext " )
                .append( ",sdidata.securityuser, sdidata.securitydepartment " )
                .append( "FROM sdidataitem " )
                .append( "INNER JOIN sdidata ON sdidata.sdcid=sdidataitem.sdcid and sdidata.keyid1=sdidataitem.keyid1 and sdidata.paramlistid=sdidataitem.paramlistid and sdidata.variantid=sdidataitem.variantid and sdidata.dataset=sdidataitem.dataset " )
                .append( "WHERE sdidataitem.keyid1='" )
                .append( sCurrentKeyid1 )
                .append( "' order by sdidataitem.dataset desc" );


        DataSet dsAnalysisFinal = new DataSet();
        dsAnalysisFinal.addColumn( "sdcid", DataSet.STRING );
        dsAnalysisFinal.addColumn( "keyid1", DataSet.STRING );
        dsAnalysisFinal.addColumn( "paramlistid", DataSet.STRING );
        dsAnalysisFinal.addColumn( "paramlistversionid", DataSet.STRING );
        dsAnalysisFinal.addColumn( "variantid", DataSet.STRING );
        dsAnalysisFinal.addColumn( "dataset", DataSet.STRING );
        dsAnalysisFinal.addColumn( "paramid", DataSet.STRING );
        dsAnalysisFinal.addColumn( "paramtype", DataSet.STRING );
        dsAnalysisFinal.addColumn( "replicateid", DataSet.STRING );
        dsAnalysisFinal.addColumn( "enteredtext", DataSet.STRING );
        dsAnalysisFinal.addColumn( "u_start_testing_dt", DataSet.STRING );

        DataSet dsAnalysisRemesure = new DataSet();
        dsAnalysisRemesure.addColumn( "sdcid", DataSet.STRING );
        dsAnalysisRemesure.addColumn( "keyid1", DataSet.STRING );
        dsAnalysisRemesure.addColumn( "paramlistid", DataSet.STRING );
        dsAnalysisRemesure.addColumn( "paramlistversionid", DataSet.STRING );
        dsAnalysisRemesure.addColumn( "variantid", DataSet.STRING );
        dsAnalysisRemesure.addColumn( "dataset", DataSet.STRING );
        dsAnalysisRemesure.addColumn( "newdsstatus", DataSet.STRING );
        dsAnalysisRemesure.addColumn( "securityuser", DataSet.STRING );
        dsAnalysisRemesure.addColumn( "securitydepartment", DataSet.STRING );

        int rownumds = 0;

        DataSet dsSampleAnalysisParam = qp.getSqlDataSet( sbSQL.toString() );
        dsSampleAnalysisParam.sort( "sampleid A, paramlistid A, paramlistversionid A, variantid A, dataset A, paramid A, paramtype A, replicateid A" );
        dsFileInfoAnalysis.sort( "analysiscode A, version A, method A, paramid A" );

        Logger.logInfo( "ImportMESSample2", "DatasetAna" );
        dsSampleAnalysisParam.showData();
        ArrayList<DataSet> alByAnalysis = dsFileInfoAnalysis.getGroupedDataSets( "analysiscode,version,method" );

        for ( DataSet dsCurrentAnalysisFile : alByAnalysis ) {


            String sCurrentParamlistid = dsCurrentAnalysisFile.getValue( 0, "analysiscode" );
            String sCurrentParamlistversionid = dsCurrentAnalysisFile.getValue( 0, "version", "" );
            String sCurrentVariantid = dsCurrentAnalysisFile.getValue( 0, "method", "" );


            HashMap<String, String> hmFilterAnalyse = new HashMap<String, String>();
            hmFilterAnalyse.put( "keyid1", sCurrentKeyid1 );
            hmFilterAnalyse.put( "paramlistid", sCurrentParamlistid );
            hmFilterAnalyse.put( "paramlistversionid", sCurrentParamlistversionid );
            hmFilterAnalyse.put( "variantid", sCurrentVariantid );

            DataSet dsSampleAnalysis = dsSampleAnalysisParam.getFilteredDataSet( hmFilterAnalyse );

            if ( dsSampleAnalysis.getRowCount() > 0 ) {

                dsSampleAnalysis.sort( "dataset D" );

                String sCurrentCharDataset = dsSampleAnalysis.getValue( 0, "chardataset", "" );
                String sCurrentSecurityUser = dsSampleAnalysis.getValue( 0, "securityuser", "" );
                String sCurrentDepartmentSecurity = dsSampleAnalysis.getValue( 0, "securitydepartment", "" );
                hmFilterAnalyse.put( "chardataset", sCurrentCharDataset );

                dsSampleAnalysis = dsSampleAnalysisParam.getFilteredDataSet( hmFilterAnalyse );

                int dataset = Integer.parseInt( dsSampleAnalysis.getValue( 0, "dataset", "" ) );

                boolean bRemesure = false;

                dsSampleAnalysis.sort( "paramid A, dataset A, replicateid A" );

                DataSet dsAnalysisTemp = new DataSet();
                dsAnalysisTemp.addColumn( "sdcid", DataSet.STRING );
                dsAnalysisTemp.addColumn( "keyid1", DataSet.STRING );
                dsAnalysisTemp.addColumn( "paramlistid", DataSet.STRING );
                dsAnalysisTemp.addColumn( "paramlistversionid", DataSet.STRING );
                dsAnalysisTemp.addColumn( "variantid", DataSet.STRING );
                dsAnalysisTemp.addColumn( "dataset", DataSet.STRING );
                dsAnalysisTemp.addColumn( "paramid", DataSet.STRING );
                dsAnalysisTemp.addColumn( "paramtype", DataSet.STRING );
                dsAnalysisTemp.addColumn( "replicateid", DataSet.STRING );
                dsAnalysisTemp.addColumn( "enteredtext", DataSet.STRING );
                dsAnalysisTemp.addColumn( "u_start_testing_dt", DataSet.STRING );

                for ( int i = 0; i < dsCurrentAnalysisFile.getRowCount(); i++ ) {

                    String sCurrentparamid = dsCurrentAnalysisFile.getValue( i, "paramid", "" );
                    HashMap<String, String> hmFilterParam = new HashMap<String, String>();
                    hmFilterParam.put( "keyid1", sCurrentKeyid1 );
                    hmFilterParam.put( "paramlistid", sCurrentParamlistid );
                    hmFilterParam.put( "paramlistversionid", sCurrentParamlistversionid );
                    hmFilterParam.put( "variantid", sCurrentVariantid );
                    hmFilterParam.put( "chardataset", sCurrentCharDataset );
                    hmFilterParam.put( "paramid", sCurrentparamid );
                    hmFilterParam.put( "charreplicateid", "1" );//always one replicat of param in the analyses for MES interface

                    int iRowFound = dsSampleAnalysis.findRow( hmFilterParam );

                    if ( iRowFound >= 0 ) {
                        if ( !bRemesure && !dsSampleAnalysis.getValue( iRowFound, "enteredtext", "(EMPTYNULL)" ).equals( "(EMPTYNULL)" ) ) {
                            bRemesure = true;
                        }

                        rownumds = dsAnalysisTemp.addRow();

                        Logger.logInfo( "ImportMESSample2", new StringBuffer( "Timezone " ).append( connectionInfo.getTimeZone() ) );
                        String stParamDateTimeFile = dsCurrentAnalysisFile.getValue( i, "paramdatetime", "" );
                        String paramdatetime = getLocalDate( "", stParamDateTimeFile.substring( 0, 8 ), stParamDateTimeFile.substring( 8, 14 ) );

                        dsAnalysisTemp.setString( rownumds, "sdcid", "Sample" );
                        dsAnalysisTemp.setString( rownumds, "keyid1", sCurrentKeyid1 );
                        dsAnalysisTemp.setString( rownumds, "paramlistid", sCurrentParamlistid );
                        dsAnalysisTemp.setString( rownumds, "paramlistversionid", sCurrentParamlistversionid );
                        dsAnalysisTemp.setString( rownumds, "variantid", sCurrentVariantid );
                        dsAnalysisTemp.setString( rownumds, "dataset", Integer.toString( dataset ) );
                        dsAnalysisTemp.setString( rownumds, "paramid", sCurrentparamid );
                        dsAnalysisTemp.setString( rownumds, "paramtype", dsSampleAnalysis.getValue( iRowFound, "paramtype", "" ) );
                        dsAnalysisTemp.setString( rownumds, "replicateid", dsSampleAnalysis.getValue( iRowFound, "replicateid", "" ) );
                        dsAnalysisTemp.setString( rownumds, "enteredtext", dsCurrentAnalysisFile.getValue( i, "paramvalue", "" ) );
                        dsAnalysisTemp.setString( rownumds, "u_start_testing_dt", paramdatetime );
                    }
                    else {
                        bError = true;

                        HashMap<String, String> hmFilterError = new HashMap<String, String>();
                        hmFilterError.put( "line", dsCurrentAnalysisFile.getValue( i, "line", "" ) );
                        hmFilterError.put( "analysiscode", sCurrentParamlistid );
                        hmFilterError.put( "version", sCurrentParamlistversionid );
                        hmFilterError.put( "method", sCurrentVariantid );
                        hmFilterError.put( "paramid", sCurrentparamid );

                        int iRow = dsFileInfoAnalysis.findRow( hmFilterError );

                        dsFileInfoAnalysis.setString( iRow, "error", "Y" );
                        dsFileInfoAnalysis.setString( iRow, "errormsg", new StringBuffer( "Parameter " ).append( sCurrentparamid ).append( "not found in Bamboo for MES sample " ).append( dsFileInfo.getColumnValues( "recipeid", ";" ) ).toString() );
                        dsFileInfoAnalysis.setString( iRow, "errorline", new StringBuffer().append( dsCurrentAnalysisFile.getValue( iRow, "linenumber", "" ) ).toString() );
                        dsFileInfoAnalysis.setString( iRow, "errortype", "Parameter not found" );
                    }
                }

                if ( dsAnalysisTemp.getRowCount() > 0 ) {
                    if ( bRemesure ) {
                        rownumds = dsAnalysisRemesure.addRow();
                        dsAnalysisRemesure.setString( rownumds, "sdcid", "Sample" );
                        dsAnalysisRemesure.setString( rownumds, "keyid1", sCurrentKeyid1 );
                        dsAnalysisRemesure.setString( rownumds, "paramlistid", sCurrentParamlistid );
                        dsAnalysisRemesure.setString( rownumds, "paramlistversionid", sCurrentParamlistversionid );
                        dsAnalysisRemesure.setString( rownumds, "variantid", sCurrentVariantid );
                        dsAnalysisRemesure.setString( rownumds, "dataset", Integer.toString( dataset ) );
                        dsAnalysisRemesure.setString( rownumds, "newdsstatus", "Initial" );
                        dsAnalysisRemesure.setString( rownumds, "securityuser", sCurrentSecurityUser );
                        dsAnalysisRemesure.setString( rownumds, "securitydepartment", sCurrentDepartmentSecurity );

                        dataset++;
                        dsAnalysisTemp.setString( -1, "dataset", Integer.toString( dataset ) );
                    }
                    dsAnalysisFinal.copyRow( dsAnalysisTemp, -1, 1 );
                }
            }
            else {
                bError = true;

                HashMap<String, String> hmFilterError = new HashMap<String, String>();
                hmFilterError.put( "line", dsCurrentAnalysisFile.getValue( 0, "line", "" ) );
                hmFilterError.put( "analysiscode", sCurrentParamlistid );
                hmFilterError.put( "version", sCurrentParamlistversionid );
                hmFilterError.put( "method", sCurrentVariantid );

                int iRow = dsFileInfoAnalysis.findRow( hmFilterError );
                dsFileInfoAnalysis.setString( iRow, "error", "Y" );
                dsFileInfoAnalysis.setString( iRow, "errormsg", new StringBuffer( "Analysis " ).append( sCurrentParamlistid ).append( ";" ).append( sCurrentVariantid ).append( ";" ).append( sCurrentParamlistversionid ).append( " not found in Bamboo for MES sample " ).append( dsFileInfo.getColumnValues( "recipeid", ";" ) ).toString() );
                dsFileInfoAnalysis.setString( iRow, "errorline", new StringBuffer().append( dsCurrentAnalysisFile.getValue( iRow, "linenumber", "" ) ).toString() );
                dsFileInfoAnalysis.setString( iRow, "errortype", "Analysis not found" );
            }
        }

        if ( !bError ) {
            if ( dsAnalysisRemesure.getRowCount() > 0 ) {
                ActionBlock RemeasureSDII = new ActionBlock();
                RemeasureSDII.setAction( "RemeasureSDII", "RemeasureDataSet", "1" );
                RemeasureSDII.setActionProperty( "RemeasureSDII", "sdcid", "Sample" );
                RemeasureSDII.setActionProperty( "RemeasureSDII", "keyid1", dsAnalysisRemesure.getValue( 0, "keyid1", "" ) );//possible because just one sample treated by file
                RemeasureSDII.setActionProperty( "RemeasureSDII", "paramlistid", dsAnalysisRemesure.getColumnValues( "paramlistid", ";" ) );
                RemeasureSDII.setActionProperty( "RemeasureSDII", "paramlistversionid", dsAnalysisRemesure.getColumnValues( "paramlistversionid", ";" ) );
                RemeasureSDII.setActionProperty( "RemeasureSDII", "variantid", dsAnalysisRemesure.getColumnValues( "variantid", ";" ) );
                RemeasureSDII.setActionProperty( "RemeasureSDII", "dataset", dsAnalysisRemesure.getColumnValues( "dataset", ";" ) );
                RemeasureSDII.setActionProperty( "RemeasureSDII", "securitydepartment", dsAnalysisRemesure.getColumnValues( "securitydepartment", ";" ) );
                RemeasureSDII.setActionProperty( "RemeasureSDII", "securityuser", dsAnalysisRemesure.getColumnValues( "securityuser", ";" ) );
                RemeasureSDII.setActionProperty( "RemeasureSDII", "newdsstatus", "Initial" );
                RemeasureSDII.setActionProperty( "RemeasureSDII", "auditactivity", "Remeasure" );
                RemeasureSDII.setActionProperty( "RemeasureSDII", "auditreason", "Import MES" );
                ap.processActionBlock( RemeasureSDII );
            }

            if ( dsAnalysisFinal.getRowCount() > 0 ) {

                sActionName = "EnterDataItemSample";
                ActionBlock abEditAnalysisSample = new ActionBlock();
                abEditAnalysisSample.setAction( sActionName, "EnterDataItem", "1" );
                abEditAnalysisSample.setActionProperty( sActionName, "sdcid", "Sample" );
                abEditAnalysisSample.setActionProperty( sActionName, "keyid1", dsAnalysisFinal.getColumnValues( "keyid1", ";" ) );
                abEditAnalysisSample.setActionProperty( sActionName, "paramlistid", dsAnalysisFinal.getColumnValues( "paramlistid", ";" ) );
                abEditAnalysisSample.setActionProperty( sActionName, "paramlistversionid", dsAnalysisFinal.getColumnValues( "paramlistversionid", ";" ) );
                abEditAnalysisSample.setActionProperty( sActionName, "variantid", dsAnalysisFinal.getColumnValues( "variantid", ";" ) );
                abEditAnalysisSample.setActionProperty( sActionName, "dataset", dsAnalysisFinal.getColumnValues( "dataset", ";" ) );
                abEditAnalysisSample.setActionProperty( sActionName, "paramid", dsAnalysisFinal.getColumnValues( "paramid", ";" ) );
                abEditAnalysisSample.setActionProperty( sActionName, "paramtype", dsAnalysisFinal.getColumnValues( "paramtype", ";" ) );
                abEditAnalysisSample.setActionProperty( sActionName, "replicateid", dsAnalysisFinal.getColumnValues( "replicateid", ";" ) );
                abEditAnalysisSample.setActionProperty( sActionName, "enteredtext", dsAnalysisFinal.getColumnValues( "enteredtext", ";" ) );
                abEditAnalysisSample.setActionProperty( sActionName, "propsmatch", "Y" );
                ap.processActionBlock( abEditAnalysisSample );


                sActionName = "EditDataItem";
                ActionBlock abEditDateSample = new ActionBlock();
                abEditDateSample.setAction( sActionName, "EditDataItem", "1" );
                abEditDateSample.setActionProperty( sActionName, "sdcid", "Sample" );
                abEditDateSample.setActionProperty( sActionName, "keyid1", dsAnalysisFinal.getColumnValues( "keyid1", ";" ) );
                abEditDateSample.setActionProperty( sActionName, "paramlistid", dsAnalysisFinal.getColumnValues( "paramlistid", ";" ) );
                abEditDateSample.setActionProperty( sActionName, "paramlistversionid", dsAnalysisFinal.getColumnValues( "paramlistversionid", ";" ) );
                abEditDateSample.setActionProperty( sActionName, "variantid", dsAnalysisFinal.getColumnValues( "variantid", ";" ) );
                abEditDateSample.setActionProperty( sActionName, "dataset", dsAnalysisFinal.getColumnValues( "dataset", ";" ) );
                abEditDateSample.setActionProperty( sActionName, "paramid", dsAnalysisFinal.getColumnValues( "paramid", ";" ) );
                abEditDateSample.setActionProperty( sActionName, "paramtype", dsAnalysisFinal.getColumnValues( "paramtype", ";" ) );
                abEditDateSample.setActionProperty( sActionName, "replicateid", dsAnalysisFinal.getColumnValues( "replicateid", ";" ) );
                abEditDateSample.setActionProperty( sActionName, "u_start_testing_dt", dsAnalysisFinal.getColumnValues( "u_start_testing_dt", ";" ) );
                abEditDateSample.setActionProperty( sActionName, "propsmatch", "Y" );
                ap.processActionBlock( abEditDateSample );


                //	Release SDIDATAITEM
                ActionBlock ReleaseSDII = new ActionBlock();
                sActionName = "ReleaseSDII";
                ReleaseSDII.setAction( sActionName, "ReleaseDataItem", "1" );
                ReleaseSDII.setActionProperty( sActionName, "sdcid", "Sample" );
                ReleaseSDII.setActionProperty( sActionName, "keyid1", dsAnalysisFinal.getColumnValues( "keyid1", ";" ) );
                ReleaseSDII.setActionProperty( sActionName, "paramlistid", dsAnalysisFinal.getColumnValues( "paramlistid", ";" ) );
                ReleaseSDII.setActionProperty( sActionName, "paramlistversionid", dsAnalysisFinal.getColumnValues( "paramlistversionid", ";" ) );
                ReleaseSDII.setActionProperty( sActionName, "variantid", dsAnalysisFinal.getColumnValues( "variantid", ";" ) );
                ReleaseSDII.setActionProperty( sActionName, "dataset", dsAnalysisFinal.getColumnValues( "dataset", ";" ) );
                ReleaseSDII.setActionProperty( sActionName, "paramid", dsAnalysisFinal.getColumnValues( "paramid", ";" ) );
                ReleaseSDII.setActionProperty( sActionName, "paramtype", dsAnalysisFinal.getColumnValues( "paramtype", ";" ) );
                ReleaseSDII.setActionProperty( sActionName, "replicateid", dsAnalysisFinal.getColumnValues( "replicateid", ";" ) );
                ReleaseSDII.setActionProperty( sActionName, "propsmatch", "Y" );
                ap.processActionBlock( ReleaseSDII );

                //Update starteddt on DataSet
                DataSet dsSDIData = new DataSet();
                dsAnalysisFinal.sort( "keyid1,paramlistid,paramlistversionid,variantid,dataset" );
                ArrayList alBySDIData = dsAnalysisFinal.getGroupedDataSets( "keyid1,paramlistid,paramlistversionid,variantid,dataset" );
                for ( int a = 0; a < alBySDIData.size(); a++ ) {
                    DataSet dsOneSDIData = (DataSet)alBySDIData.get( a );
                    if ( !dsOneSDIData.getValue( 0, "u_start_testing_dt", "" ).equals( "" ) ) {
                        dsSDIData.copyRow( dsOneSDIData, 0, 1 );
                    }
                }
                if ( dsSDIData.getRowCount() > 0 ) {
                    PropertyList pl = new PropertyList();
                    pl.setProperty( "sdcid", "Sample" );
                    pl.setProperty( "keyid1", dsSDIData.getColumnValues( "keyid1", ";" ) );
                    pl.setProperty( "paramlistid", dsSDIData.getColumnValues( "paramlistid", ";" ) );
                    pl.setProperty( "paramlistversionid", dsSDIData.getColumnValues( "paramlistversionid", ";" ) );
                    pl.setProperty( "variantid", dsSDIData.getColumnValues( "variantid", ";" ) );
                    pl.setProperty( "dataset", dsSDIData.getColumnValues( "dataset", ";" ) );
                    pl.setProperty( "starteddt", dsSDIData.getColumnValues( "u_start_testing_dt", ";" ) );
                    pl.setProperty( "propsmatch", "Y" );
                    ap.processAction( "EditDataSet", "1", pl );
                }
                //	Process UpdateDatasetStatus Action

                PropertyList pl = new PropertyList();
                pl.setProperty( "sdcid", "Sample" );
                pl.setProperty( "keyid1", dsAnalysisFinal.getValue( 0, "keyid1", "" ) );
                pl.setProperty( "eventnotify", "Y" );
                ap.processAction( "UpdateDatasetStatus", "1", pl );

                //Process SyncSDIDataSetStatus Action
                pl = new PropertyList();
                pl.setProperty( "sdcid", "Sample" );
                pl.setProperty( "keyid1", dsAnalysisFinal.getValue( 0, "keyid1", "" ) );
                ap.processAction( "SyncSDIDataSetStatus", "1", pl );
            }
        }

        Logger.logInfo( "ImportMESSample2", "Procedure enterResults End..." );
        return bError;
    }

    //BAMBOO-370 - Retrieve Sample Point for Sample based on prod_line and nozzleid
    private DataSet getSamplePointID() {
        Logger.logInfo( "ImportMESSample2", "Procedure getSamplePointID Begin..." );
        String prod_line = dsFileInfo.getValue( 0, "prodline", "empty" );
        String planb = dsFileInfo.getValue( 0, "plantnb", "empty" );
        String nozzleid = "";

        DataSet dsSamplePointInfo = null;
        if ( nozzleVersion ) {
            nozzleid = dsFileInfo.getValue( 0, "nozzleid", "empty" );
            Logger.logInfo( "ImportMESSample2", "nozzleid=" + nozzleid );

            //Retrieve Sample Point for Sample based on prod_line + nozzleid
            StringBuffer sbSqlSamplePointInfo = new StringBuffer();
            sbSqlSamplePointInfo.append( "select s_samplepointid " );
            sbSqlSamplePointInfo.append( "from s_samplepoint " );
            sbSqlSamplePointInfo.append( "where u_erp_code = '" ).append( prod_line + "_" + nozzleid ).append( "' " );
            sbSqlSamplePointInfo.append( "and securitydepartment  LIKE concat('%',concat('-','" ).append( planb ).append( "'))" );

            dsSamplePointInfo = this.getQueryProcessor().getSqlDataSet( sbSqlSamplePointInfo.toString() );
        }
        Logger.logInfo( "ImportMESSample2", "Procedure getSamplePointID End..." );
        return dsSamplePointInfo;

    }

    private String checkExistingPallet( String ssccnumber ) throws SapphireException {
        String sql = "select u_palletid from u_pallet where ssccnumber='" + ssccnumber + "'";
        DataSet dsValue = qp.getSqlDataSet( sql );

        if ( !dsValue.getValue( 0, "u_palletid", "empty" ).equals( "empty" ) ) {
            newPallet = false;
            dsValue.showData();
            return dsValue.getValue( 0, "u_palletid" );

        }
        else {
            PropertyList pl = new PropertyList();
            pl.setProperty( "sdcid", "Pallet" );
            pl.setProperty( "ssccnumber", ssccnumber );
            pl.setProperty( "auditreason", "New pallet created in ImportMESSample" );
            this.getActionProcessor().processAction( "AddSDI", "1", pl, true );
            newPallet = true;
            return pl.getProperty( "newkeyid1" );
        }
    }

    private String getLocalDate( String stTimeZone, String sDateDay, String sDateTime ) {
        Logger.logInfo( "ImportMESSample2", "Method getLocalDate Start" );

        M18NUtil m18n = new M18NUtil();
        TimeZone tzTimeZone;

        if ( stTimeZone.equals( "" ) ) {
            tzTimeZone = m18n.getTimezone();
        }
        else {
            tzTimeZone = TimeZone.getTimeZone( stTimeZone );
        }

        if ( sDateDay.equals( "" ) ) {
            return "";
        }

        if ( sDateTime.equals( "" ) ) {
            sDateTime = "000000";
        }

        int iYear = ( new Integer( sDateDay.substring( 0, 4 ) ) ).intValue();
        int iMonth = ( new Integer( sDateDay.substring( 4, 6 ) ) ).intValue() - 1;
        int iDay = ( new Integer( sDateDay.substring( 6, 8 ) ) ).intValue();
        int iHours = ( new Integer( sDateTime.substring( 0, 2 ) ) ).intValue();
        int iMinutes = ( new Integer( sDateTime.substring( 2, 4 ) ) ).intValue();
        int iSeconds = ( new Integer( sDateTime.substring( 4, 6 ) ) ).intValue();
        int iMilSeconds = 0;

        Calendar gc = new GregorianCalendar( tzTimeZone );

        gc.set( Calendar.YEAR, iYear );
        gc.set( Calendar.MONTH, iMonth );
        gc.set( Calendar.DAY_OF_MONTH, iDay );
        gc.set( Calendar.HOUR_OF_DAY, iHours );
        gc.set( Calendar.MINUTE, iMinutes );
        gc.set( Calendar.SECOND, iSeconds );
        gc.set( Calendar.MILLISECOND, iMilSeconds );

        int offsetDepart = tzTimeZone.getOffset( gc.getTimeInMillis() );
        Logger.logDebug( "ImportMESSample2", new StringBuffer( "*****CUSTOM INFO offsetDepart " ).append( offsetDepart ).toString() );

        Logger.logInfo( "ImportMESSample2", new StringBuffer( "File Date = " ).append( sDateDay ).toString() );
        Logger.logInfo( "ImportMESSample2", new StringBuffer( "File Time = " ).append( sDateTime ).toString() );
        Logger.logInfo( "ImportMESSample2", new StringBuffer( "TimeZone File= " ).append( m18n.getTimezone() ).toString() );
        Logger.logInfo( "ImportMESSample2", new StringBuffer( "TimeZone System= " ).append( m18n.getTimezone() ).toString() );
        Logger.logInfo( "ImportMESSample2", new StringBuffer( "System Date = " ).append( m18n.format( gc ) ).toString() );

        Logger.logInfo( "ImportMESSample2", "Method getLocalDate End" );
        return m18n.format( gc );
    }


    /**
     * Wrapper for treating input files regarding extension (excel or xml)
     *
     * @param sFilePath File path designates the file to process
     * @return A dataset with needed informations retrieved from the file
     * @throws Exception
     */
    private Boolean processFilePath( String sFilePath ) throws Exception {

        Logger.logInfo( this.getClass().getSimpleName(), "Method processFilePath START..." );

        fCurrentFile = new File( sFilePath );

        if ( !fCurrentFile.isFile() ) {
            Logger.logInfo( this.getClass().getSimpleName(), "Method processFilePath End.." );
            return null;
        }
        else {

            Logger.logInfo( this.getClass().getSimpleName(), "Method processFilePath End.." );
            return processCSVFile( sFilePath );
        }
    }

    /**
     * Extract informations from a csv file
     *
     * @param sCurrentFileName Path where file is
     * @return true if there is an issue with the csv file
     * @throws IOException
     */
    private boolean processCSVFile( String sCurrentFileName ) throws Exception {
        Logger.logInfo( "ImportMESSample2", "Method processCSVFile Start..." );

        initialisationDataSet();
        sbInfoToLog = new StringBuffer();
        sbErrorLines = new StringBuffer();
        // FileInputStream fis = null;
        Boolean bError = false;
        try {
            // fis = new FileInputStream( sCurrentFileName );
            frCurrentFileReader = new FileReader( sCurrentFileName );
            brCurrentBufferReader = new BufferedReader( frCurrentFileReader );
            Logger.logInfo( "ImportMESSample2", new StringBuffer( "File Treatment: " ).append( sCurrentFileName ).toString() );

            bError = isFileValid( sCurrentFileName );
            if ( !bError ) {
                //Put all file info into DataSet dsCurrentFileInfo
                bError = getFileInfo();
                if ( !bError ) {
                    bError = checkMandatory();
                }
            }
        }
        finally {
            closeResources();
        }

        Logger.logInfo( "ImportMESSample2", "Method processCSVFile End." );
        return bError;

    }

    private boolean isFileValid( String sCurrentFileName ) {
        Logger.logInfo( "ImportMESSample2", "Procedure isFileValid Begin..." );
        boolean validFile = true;
        try {
            dsFileInfo.addRow();
            String tempLine = "";
            int count = 0;
            FileReader tempFileReader = new FileReader( sCurrentFileName );
            BufferedReader tempBufferReader = new BufferedReader( tempFileReader );
            while ( ( tempLine = tempBufferReader.readLine() ) != null ) {
                count++;
            }
            if ( count < 2 ) {
                validFile = false;
                dsFileInfo.setString( 0, "error", "Y" );
                dsFileInfo.setString( 0, "errormsg", "The file " + sCurrentFileName + " has incorrect structure and cannot be processed" );
                dsFileInfo.setString( 0, "errorline", new StringBuffer().append( 1 ).toString() );
                dsFileInfo.setString( 0, "errortype", "File contains less than 2 lines" );
                Logger.logInfo( "ImportMESSample2", "The file " + sCurrentFileName + " has incorrect structure and cannot be processed" );
            }
            if ( tempFileReader != null ) {
                tempFileReader.close();
            }
            if ( tempBufferReader != null ) {
                tempBufferReader.close();
            }
        }
        catch ( Exception e ) {
            validFile = false;
        }
        Logger.logInfo( "ImportMESSample2", "Procedure isFileValid End..." );
        return !validFile;
    }

    /**
     * Split file info
     *
     * @return
     * @throws Exception
     */
    private boolean getFileInfo() throws Exception {
        Logger.logInfo( "ImportMESSample2", "Procedure getFileInfo Begin..." );
        boolean bError = false;
        String sCurrentLine = "";
        while ( ( sCurrentLine = brCurrentBufferReader.readLine() ) != null ) {
            sCurrentLine = sCurrentLine.replaceAll( "\"", "" );
            // READ LINES
            try {
                Logger.logInfo( "READ LINES", sCurrentLine );
                String[] alCurrentLine = sCurrentLine.split( ";", -1 );
                currentFileLineFields = alCurrentLine.length;
                String errorFields = areFieldLengthsValid( alCurrentLine );
                if ( errorFields.length() == 0 ) {
                    if ( alCurrentLine[0].equals( "H" ) ) {
                        if ( dsFileInfo.getValue( 0, "line", "" ).equals( "" ) ) {
                            dsFileInfo.setString( 0, "line", sCurrentLine );
                        }
                        else {
                            dsFileInfo.setString( 0, "line", dsFileInfo.getValue( 0, "line", "" ) + "\n" + sCurrentLine );
                        }
                        dsFileInfo.setString( 0, "samplecoldatetime", alCurrentLine[1] );
                        dsFileInfo.setString( 0, "sapbatchid", alCurrentLine[2] );
                        dsFileInfo.setString( 0, "recipebatchid", alCurrentLine[3] );
                        dsFileInfo.setString( 0, "recipeid", alCurrentLine[4] );
                        dsFileInfo.setString( 0, "sampletemplate", alCurrentLine[5] );
                        dsFileInfo.setString( 0, "sapmaterialcode", alCurrentLine[6].replaceAll( "^0+", "" ) );
                        dsFileInfo.setString( 0, "prodordernb", alCurrentLine[7] );
                        dsFileInfo.setString( 0, "prodline", alCurrentLine[8] );
                        dsFileInfo.setString( 0, "ssccnumber", alCurrentLine[9] );
                        dsFileInfo.setString( 0, "recipesample", alCurrentLine[10] );
                        if ( nozzleVersion ) {
                            dsFileInfo.setString( 0, "nozzleid", alCurrentLine[11] );
                        }
                    }
                    else if ( alCurrentLine[0].equals( "D" ) ) {
                        int i = dsFileInfoAnalysis.addRow();
                        dsFileInfoAnalysis.setString( i, "line", sCurrentLine );
                        dsFileInfoAnalysis.setString( i, "analysiscode", alCurrentLine[1] );
                        dsFileInfoAnalysis.setString( i, "method", alCurrentLine[2] );
                        dsFileInfoAnalysis.setString( i, "version", alCurrentLine[3] );
                        dsFileInfoAnalysis.setString( i, "paramdatetime", alCurrentLine[4] );
                        dsFileInfoAnalysis.setString( i, "paramid", alCurrentLine[5] );
                        dsFileInfoAnalysis.setString( i, "paramvalue", alCurrentLine[6] );
                        dsFileInfoAnalysis.setNumber( i, "linenumber", i + 3 );

                    }
                    else {
                        dsFileInfo.setString( 0, "line", sCurrentLine );
                        dsFileInfo.setString( 0, "plantnb", alCurrentLine[0] );
                        dsFileInfo.setString( 0, "fromsystem", alCurrentLine[1] );
                        dsFileInfo.setString( 0, "tosystem", alCurrentLine[2] );
                        dsFileInfo.setString( 0, "msgid", alCurrentLine[3] );
                        dsFileInfo.setString( 0, "msgtype", alCurrentLine[4] );
                    }
                }
                else {
                    bError = true;
                    dsFileInfo.setString( 0, "error", "Y" );
                    dsFileInfo.setString( 0, "errormsg", "Max field length exceeded for following fields: " + errorFields );
                    dsFileInfo.setString( 0, "errorline", new StringBuffer().append( 1 ).toString() );
                    dsFileInfo.setString( 0, "errortype", "Max field length exceeded" );
                    Logger.logInfo( "ImportMESSample2", "Max field length exceeded for following fields: " + errorFields );
                }
            }
            catch ( Exception exc ) {
                bError = true;
                dsFileInfo.setString( 0, "error", "Y" );
                dsFileInfo.setString( 0, "errormsg", "Only found " + currentFileLineFields + " fields. Valid file versions must have either 11 or 12" );
                dsFileInfo.setString( 0, "errorline", new StringBuffer().append( 1 ).toString() );
                dsFileInfo.setString( 0, "errortype", "Invalid amount of fields: " + currentFileLineFields );
                Logger.logInfo( "ImportMESSample2", "Only found " + currentFileLineFields + " fields. Valid file versions must have either 11 or 12" );
            }
        }

        dsFileInfo.showData();
        dsFileInfoAnalysis.showData();
        Logger.logInfo( "ImportMESSample2", "Procedure getFileInfo End..." );
        return bError;
    }

    private Boolean checkMandatory() {
        Logger.logInfo( "ImportMESSample2", "Procedure checkMandatory Begin..." );
        boolean bError = false;
        String mandatoryColumnFileInfo = "";
        String mandatoryColumnFileInfoAnalysis = "";

        for ( int i = 0; i < dsFileInfo.getRowCount(); i++ ) {
            if ( dsFileInfo.getValue( 0, "plantnb", "empty" ).equals( "empty" ) ) {
                mandatoryColumnFileInfo = "PlantNb is empty";
            }
            if ( dsFileInfo.getValue( 0, "fromsystem", "empty" ).equals( "empty" ) ) {
                if ( mandatoryColumnFileInfo.equals( "" ) ) {
                    mandatoryColumnFileInfo = "FromSystem is empty";
                }
                else {
                    mandatoryColumnFileInfo = mandatoryColumnFileInfo + ";FromSystem is empty";
                }
            }
            if ( dsFileInfo.getValue( 0, "tosystem", "empty" ).equals( "empty" ) ) {
                if ( mandatoryColumnFileInfo.equals( "" ) ) {
                    mandatoryColumnFileInfo = "ToSystem is empty";
                }
                else {
                    mandatoryColumnFileInfo = mandatoryColumnFileInfo + ";ToSystem is empty";
                }
            }
            if ( dsFileInfo.getValue( 0, "msgid", "empty" ).equals( "empty" ) ) {
                if ( mandatoryColumnFileInfo.equals( "" ) ) {
                    mandatoryColumnFileInfo = "MsgId is empty";
                }
                else {
                    mandatoryColumnFileInfo = mandatoryColumnFileInfo + ";MsgId is empty";
                }
            }
            if ( dsFileInfo.getValue( 0, "msgtype", "empty" ).equals( "empty" ) ) {
                if ( mandatoryColumnFileInfo.equals( "" ) ) {
                    mandatoryColumnFileInfo = "MsgType is empty";
                }
                else {
                    mandatoryColumnFileInfo = mandatoryColumnFileInfo + ";MsgType is empty";
                }
            }
            if ( dsFileInfo.getValue( 0, "samplecoldatetime", "empty" ).equals( "empty" ) ) {
                if ( mandatoryColumnFileInfo.equals( "" ) ) {
                    mandatoryColumnFileInfo = "SampleCollDateTime is empty";
                }
                else {
                    mandatoryColumnFileInfo = mandatoryColumnFileInfo + ";SampleCollDateTime is empty";
                }
            }
            if ( dsFileInfo.getValue( 0, "sapbatchid", "empty" ).equals( "empty" ) ) {
                if ( mandatoryColumnFileInfo.equals( "" ) ) {
                    mandatoryColumnFileInfo = "SAPBatchID is empty";
                }
                else {
                    mandatoryColumnFileInfo = mandatoryColumnFileInfo + ";SAPBatchID is empty";
                }
            }
            if ( dsFileInfo.getValue( 0, "recipebatchid", "empty" ).equals( "empty" ) ) {
                if ( mandatoryColumnFileInfo.equals( "" ) ) {
                    mandatoryColumnFileInfo = "RecipeBatchId is empty";
                }
                else {
                    mandatoryColumnFileInfo = mandatoryColumnFileInfo + ";RecipeBatchId is empty";
                }
            }
            if ( dsFileInfo.getValue( 0, "recipeid", "empty" ).equals( "empty" ) ) {
                if ( mandatoryColumnFileInfo.equals( "" ) ) {
                    mandatoryColumnFileInfo = "RecipeId is empty";
                }
                else {
                    mandatoryColumnFileInfo = mandatoryColumnFileInfo + ";RecipeId is empty";
                }
            }
            if ( dsFileInfo.getValue( 0, "sampletemplate", "empty" ).equals( "empty" ) ) {
                if ( mandatoryColumnFileInfo.equals( "" ) ) {
                    mandatoryColumnFileInfo = "SampleTemplateId is empty";
                }
                else {
                    mandatoryColumnFileInfo = mandatoryColumnFileInfo + ";SampleTemplateId is empty";
                }
            }
            if ( nozzleVersion ) {
                if ( !dsFileInfo.getValue( 0, "nozzleid", "empty" ).equals( "empty" ) ) {
                    if ( dsFileInfo.getValue( 0, "prodline", "empty" ).equals( "empty" ) ) {
                        if ( mandatoryColumnFileInfo.equals( "" ) ) {
                            mandatoryColumnFileInfo = "ProdLine is empty";
                        }
                        else {
                            mandatoryColumnFileInfo = mandatoryColumnFileInfo + ";ProdLine is empty";
                        }
                    }
                }
            }

            if ( !mandatoryColumnFileInfo.equals( "" ) ) {
                bError = true;
                dsFileInfo.setString( i, "error", "Y" );
                dsFileInfo.setString( i, "errormsg", "No value found for a mandatory field. The field name described in the previous tab will be defined in the Error" );
                dsFileInfo.setString( i, "errorline", new StringBuffer().append( i + 1 ).toString() );
                dsFileInfo.setString( i, "errortype", mandatoryColumnFileInfo );
            }
        }

        for ( int i = 0; i < dsFileInfoAnalysis.getRowCount(); i++ ) {
            if ( dsFileInfoAnalysis.getValue( i, "analysiscode", "empty" ).equals( "empty" ) ) {
                if ( mandatoryColumnFileInfoAnalysis.equals( "" ) ) {
                    mandatoryColumnFileInfoAnalysis = "AnalysisCode is empty";
                }
                else {
                    mandatoryColumnFileInfoAnalysis = mandatoryColumnFileInfoAnalysis + ";AnalysisCode is empty";
                }
            }
            if ( dsFileInfoAnalysis.getValue( i, "method", "empty" ).equals( "empty" ) ) {
                if ( mandatoryColumnFileInfoAnalysis.equals( "" ) ) {
                    mandatoryColumnFileInfoAnalysis = "AnalysisMethod is empty";
                }
                else {
                    mandatoryColumnFileInfoAnalysis = mandatoryColumnFileInfoAnalysis + ";AnalysisMethod is empty";
                }
            }
            if ( dsFileInfoAnalysis.getValue( i, "version", "empty" ).equals( "empty" ) ) {
                if ( mandatoryColumnFileInfoAnalysis.equals( "" ) ) {
                    mandatoryColumnFileInfoAnalysis = "AnalysisVersion is empty";
                }
                else {
                    mandatoryColumnFileInfoAnalysis = mandatoryColumnFileInfoAnalysis + ";AnalysisVersion is empty";
                }
            }
            if ( dsFileInfoAnalysis.getValue( i, "paramdatetime", "empty" ).equals( "empty" ) ) {
                if ( mandatoryColumnFileInfoAnalysis.equals( "" ) ) {
                    mandatoryColumnFileInfoAnalysis = "ParamCollDateTime is empty";
                }
                else {
                    mandatoryColumnFileInfoAnalysis = mandatoryColumnFileInfoAnalysis + ";ParamCollDateTime is empty";
                }
            }
            if ( dsFileInfoAnalysis.getValue( i, "paramid", "empty" ).equals( "empty" ) ) {
                if ( mandatoryColumnFileInfoAnalysis.equals( "" ) ) {
                    mandatoryColumnFileInfoAnalysis = "ParameterId is empty";
                }
                else {
                    mandatoryColumnFileInfoAnalysis = mandatoryColumnFileInfoAnalysis + ";ParameterId is empty";
                }
            }
            if ( dsFileInfoAnalysis.getValue( i, "paramvalue", "empty" ).equals( "empty" ) ) {
                if ( mandatoryColumnFileInfoAnalysis.equals( "" ) ) {
                    mandatoryColumnFileInfoAnalysis = "ParameterValue is empty";
                }
                else {
                    mandatoryColumnFileInfoAnalysis = mandatoryColumnFileInfoAnalysis + ";ParameterValue is empty";
                }
            }
            if ( !mandatoryColumnFileInfoAnalysis.equals( "" ) ) {
                bError = true;
                dsFileInfoAnalysis.setString( i, "error", "Y" );
                dsFileInfoAnalysis.setString( i, "errormsg", "No value found for a mandatory field. The field name described in the previous tab will be defined in the Error" );
                dsFileInfoAnalysis.setString( i, "errorline", new StringBuffer().append( i + 2 ).toString() );
                dsFileInfoAnalysis.setString( i, "errortype", mandatoryColumnFileInfoAnalysis );
            }
        }
        Logger.logInfo( "ImportMESSample2", "Procedure checkMandatory End..." );
        return bError;
    }

    //BAMBOO-365
    private String areFieldLengthsValid( String[] alCurrentLine ) {
        ArrayList<String> lengthErrors = new ArrayList<String>();
        String errorFields = "";
        if ( alCurrentLine[0].startsWith( "H" ) ) {
            errorFields += alCurrentLine[0].length() > 1 ? "LineTypeH," : "";
            errorFields += alCurrentLine[1].length() > 17 ? "samplecoldatetime," : "";
            errorFields += alCurrentLine[2].length() > 20 ? "sapbatchid," : "";
            errorFields += alCurrentLine[3].length() > 15 ? "recipebatchid," : "";
            errorFields += alCurrentLine[4].length() > 40 ? "recipeid," : "";
            errorFields += alCurrentLine[5].length() > 40 ? "sampletemplate," : "";
            errorFields += alCurrentLine[6].replaceAll( "^0+", "" ).length() > 40 ? "sapmaterialcode," : "";
            errorFields += alCurrentLine[7].length() > 40 ? "prodordernb," : "";
            errorFields += alCurrentLine[8].length() > 20 ? "prodline," : "";
            errorFields += alCurrentLine[9].length() > 20 ? "ssccnumber," : "";
            errorFields += alCurrentLine[10].length() > 20 ? "recipesample," : "";

            nozzleVersion = false;
            if ( alCurrentLine.length == 12 ) {
                errorFields += alCurrentLine[11].length() > 2 ? "nozzleid," : "";
                nozzleVersion = true;
            }
        }
        else if ( alCurrentLine[0].startsWith( "D" ) ) {
            errorFields += alCurrentLine[0].length() > 1 ? "LineTypeD," : "";
            errorFields += alCurrentLine[1].length() > 40 ? "analysiscode," : "";
            errorFields += alCurrentLine[2].length() > 40 ? "method," : "";
            errorFields += alCurrentLine[3].length() > 40 ? "version," : "";
            errorFields += alCurrentLine[4].length() > 17 ? "paramdatetime," : "";
            errorFields += alCurrentLine[5].length() > 40 ? "paramid," : "";
            errorFields += alCurrentLine[6].length() > 20 ? "paramvalue," : "";
        }
        else {
            errorFields += alCurrentLine[0].length() > 4 ? "plantnb," : "";
            errorFields += alCurrentLine[1].length() > 6 ? "fromsystem," : "";
            errorFields += alCurrentLine[2].length() > 6 ? "tosystem," : "";
            errorFields += alCurrentLine[3].length() > 17 ? "msgid," : "";
            errorFields += alCurrentLine[4].length() > 1 ? "msgtype," : "";
        }

        if ( errorFields.length() > 0 && errorFields.substring( errorFields.length() - 1 ).equalsIgnoreCase( "," ) ) {
            errorFields = errorFields.substring( 0, errorFields.length() - 1 );
        }

        return errorFields;
    }

    /**
     * A file named  BAMBOO_CREATE_SSCC_YYYYMMDDHHMMSS.LOG will be generated in the subdirectory "logs" if an error has been encountered
     *
     * @param sCurrentFileName
     * @throws Exception
     */
    private void manageError( String sCurrentFileName ) throws Exception {
        Logger.logInfo( "ImportMESSample2", "Procedure manageError Start..." );
        String sPlantNbs = "";
        HashMap<String, String> hmFilter = new HashMap<String, String>();
        hmFilter.put( "error", "Y" );
        DataSet dsFileError = dsFileInfo.getFilteredDataSet( hmFilter );
        Logger.logInfo( "ImportMESSample2", "dsFileError..." );

        dsFileInfoAnalysis.sort( "linenumber A" );
        for ( int i = 0; i < dsFileInfoAnalysis.getRowCount(); i++ ) {
            if ( dsFileInfoAnalysis.getValue( i, "error", "empty" ).equals( "Y" ) ) {
                int iRowToAdd = dsFileError.addRow();
                dsFileError.setString( iRowToAdd, "error", "Y" );
                dsFileError.setString( iRowToAdd, "errormsg", dsFileInfoAnalysis.getValue( i, "errormsg", "" ) );
                dsFileError.setString( iRowToAdd, "errorline", dsFileInfoAnalysis.getValue( i, "errorline", "" ) );
                dsFileError.setString( iRowToAdd, "errortype", dsFileInfoAnalysis.getValue( i, "errortype", "" ) );
                dsFileError.setString( iRowToAdd, "line", dsFileInfoAnalysis.getValue( i, "line", "" ) );
            }
        }
        dsFileError.showData();
        if ( dsFileError.getRowCount() > 0 ) {
            sbInfoToLog.append( "FILE : " ).append( sCurrentFileName ).append( "\n" );
            for ( int i = 0; i < dsFileError.getRowCount(); i++ ) {
                sbInfoToLog.append( "Error type \"" ).append( dsFileError.getValue( i, "errortype", "" ) ).append( "\" : " ).append( dsFileError.getValue( i, "errormsg" ) ).append( "\n" );
                sbErrorLines.append( dsFileError.getValue( i, "line", "" ) ).append( "\n" );
            }

            sPlantNbs = OpalUtil.getUniqueValues( dsFileInfo.getValue( 0, "plantnb", "" ), ";" );

            Logger.logInfo( "ImportMESSample2", new StringBuffer( "******CUSTOM INFO: sbInfoToLog : " ).append( sbInfoToLog ).toString() );
            Logger.logInfo( "ImportMESSample2", new StringBuffer( "******CUSTOM INFO: sbErrorLines : " ).append( sbErrorLines ).toString() );
            Date dt = new Date();
            SimpleDateFormat fmt = new SimpleDateFormat( "yyyyMMddHHmmssSSS" );
            String sLogFileName = new StringBuffer( "BAMBOO" ).append( fmt.format( dt ) ).append( ".log" ).toString();
            String sLogFullPath = new StringBuffer( sDirectory ).append( File.separator ).append( "LOGS" ).append( File.separator ).append( sLogFileName ).toString();


            String sErrorFileName = new StringBuffer( "BAMBOO_ERROR" ).append( fmt.format( dt ) ).append( ".csv" ).toString();
            String sErrorDirectory = new StringBuffer( sDirectory ).append( File.separator ).append( "ERRORS" ).toString();


            fwLogFileWriter = new FileWriter( new File( sLogFullPath ) );
            bwLogBufferWriter = new BufferedWriter( fwLogFileWriter );
            bwLogBufferWriter.write( sbInfoToLog.toString() );

            File fFileSource = new File( sCurrentFileName );
            String sRenamedPath = new StringBuffer( fFileSource.getParent() ).append( File.separator ).append( sErrorFileName ).toString();
            fFileSource.renameTo( new File( sRenamedPath ) );
            File fRenamedFileSource = new File( sRenamedPath );
            File fDestination = new File( sErrorDirectory );
            String sErrorFullPath = new StringBuffer( sErrorDirectory ).append( File.separator ).append( sErrorFileName ).toString();

            movefile( fRenamedFileSource, fDestination, false );

            bwLogBufferWriter.close();
            fwLogFileWriter.close();

            StringBuffer sbMessage = new StringBuffer();
            sbMessage.append( "Dear BAMBOO Key Users,\n" );
            sbMessage.append( "Please find enclosed the log and the TXT file containing the errors encountered during Sample integration from MES.\n" );
            sbMessage.append( "Best Regards,\n" );
            sbMessage.append( "BAMBOO Team" );

            StringBuffer sbEmailAttachment = new StringBuffer();
            sbEmailAttachment.append( sLogFullPath ).append( ";" ).append( sErrorFullPath );

            DataSet dsEmailInfo = getEmailInfo( sPlantNbs );
            dsEmailInfo.sort( "departmentid" );
            @SuppressWarnings("unchecked")
            ArrayList<DataSet> alEmailInfo = dsEmailInfo.getGroupedDataSets( "departmentid" );

            for ( int i = 0; i < alEmailInfo.size(); i++ ) {

                StringBuffer sbObject = new StringBuffer();
                sbObject.append( "BAMBOO: Anomalies in Sample or Results integration from MES / " ).append( dsEmailInfo.getString( 0, "departmentdesc" ) );

                DataSet alOneEmailInfo = alEmailInfo.get( i );

                Logger.logDebug( "ImportMESSample2", new StringBuffer( "address: " ).append( alOneEmailInfo.getColumnValues( "mail", ";" ) ).toString() );
                Logger.logDebug( "ImportMESSample2", new StringBuffer( "from: " ).append( sEmailLogFrom ).toString() );
                Logger.logDebug( "ImportMESSample2", new StringBuffer( "message: " ).append( sbMessage.toString() ).toString() );
                Logger.logDebug( "ImportMESSample2", new StringBuffer( "subject: " ).append( sbObject.toString() ).toString() );
                Logger.logDebug( "ImportMESSample2", new StringBuffer( "filename: " ).append( sbEmailAttachment.toString() ).toString() );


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
        Logger.logInfo( "ImportMESSample2", "Procedure manageError End..." );
    }

    /**
     * Move a file from source to destination
     *
     * @param fFileSource           : source file
     * @param fDestinationDirectory : folder destination
     * @param withprefix            : use prefixe
     * @return file destination
     */
    private File movefile( File fFileSource, File fDestinationDirectory, boolean withprefix ) throws SapphireException {
        Logger.logInfo( "ImportMESSample2", "Procedure movefile Start..." );
        String sPrefix = "";

        if ( withprefix ) {
            Date dt = new Date();
            SimpleDateFormat fmt = new SimpleDateFormat( "yyyyMMddHHmmss" );
            sPrefix = new StringBuffer().append( fmt.format( dt ) ).append( "_" ).toString();
        }

        File FileDest = new File( new StringBuffer( fDestinationDirectory.getAbsolutePath() ).append( File.separator ).append( sPrefix ).append( fFileSource.getName() ).toString() );

        if ( FileDest.exists() && !FileDest.equals( fFileSource ) ) {
            FileDest.delete();
        }

        fFileSource.renameTo( FileDest );
        Logger.logInfo( "ImportMESSample2", "Procedure movefile End..." );
        return FileDest;
    }

    /**
     * Return the list of email addresses for Batch Site to error email
     *
     * @return
     * @throws Exception
     */
    private DataSet getEmailInfo( String sPlants ) throws Exception {

        Logger.logInfo( "ImportMESSample2", "Method getEmailLogTo Start" );
        DataSet dsEmailInfo = new DataSet();
        String[] sPlantTab = StringUtil.split( sPlants, ";" );
        for ( int i = 0; i < sPlantTab.length; i++ ) {

            StringBuffer sbSQL = new StringBuffer();
            sbSQL.append( "SELECT address.email as mail, departmentid as departmentid, departmentdesc as departmentdesc " );
            sbSQL.append( "FROM address, sdiaddress, department " );
            sbSQL.append( "WHERE sdiaddress.sdcid = 'Department' " );
            sbSQL.append( "AND sdiaddress.keyid1 = department.departmentid " );
            sbSQL.append( "AND department.departmentid like ('%-" ).append( sPlantTab[i] ).append( "') " );
            sbSQL.append( "AND sdiaddress.addressid = address.addressid " );
            sbSQL.append( "AND sdiaddress.addresstype = address.addresstype " );
            sbSQL.append( "AND address.addresstype = 'Support' " );
            sbSQL.append( "AND address.email is not null " );
            DataSet dsEmailInfoTmp = qp.getSqlDataSet( sbSQL.toString() );

            for ( int j = 0; j < dsEmailInfoTmp.getRowCount(); j++ ) {
                dsEmailInfo.copyRow( dsEmailInfoTmp, j, 1 );
            }
        }
        if ( Logger.isDebugEnabled() ) {
            Logger.logInfo( "ImportMESSample2", "dsEmailInfo:" );
            dsEmailInfo.showData();
        }
        Logger.logInfo( "ImportMESSample2", "Method getEmailLogTo End" );
        return dsEmailInfo;


    }
}

