package sapphire.custom.danoneworld;

import java.io.File;
import java.util.ArrayList;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

/**
 * This action is used to import Sample from MES (CSV file) to Bamboo Database
 *
 * @author kayrault
 * @version 2017/12/18
 * 150615_FDS_BAMBOO_EAGLE_V27.7 document FRS_093
 * (interface similar of TEKDAN)
 */
public class ImportMESSample extends BaseAction {

    private QueryProcessor qp;
    private ActionProcessor ap;
    private String sDirectory = "";
    private String sEmailLogFrom = null;
    private static boolean flag_execute = false;

    public void processAction( PropertyList properties ) throws SapphireException {

        Logger.logInfo( "ImportMESSample", "Action ImportMESSample Start..." );
        if ( ImportMESSample.flag_execute ) {

            Logger.logInfo( "ImportMESSample", "*************Task \"ImportMESSample\" is already in progress." );
            setError( super.getTranslationProcessor().translate( "Task \"ImportMESSample\" is already in progress", connectionInfo.getLanguage() ) );
            throw new SapphireException( super.getTranslationProcessor().translate( "Task \"ImportMESSample\" is already in progress", connectionInfo.getLanguage() ) );
        }
        else {

            try {
                //update static variable
                ImportMESSample.flag_execute = true;

                initVariables( properties );

                String[] sFilesPathToImport = getFilesPath( properties );

                for ( int i = 0; i < sFilesPathToImport.length; i++ ) {

                    String actionName4 = new StringBuffer( "ImportSampleMES2" ).toString();
                    ActionBlock ab = new ActionBlock();
                    ab.setAction( actionName4, "ImportSampleMES2", "1" );
                    ab.setActionProperty( actionName4, "file", sFilesPathToImport[i] );
                    ab.setActionProperty( actionName4, "sglobalfrommail", sEmailLogFrom );
                    ab.setActionProperty( actionName4, "sinputdir", sDirectory );
                    ap.processActionBlock( ab, true );

                    properties.setProperty( "msg", ab.getActionProperty( actionName4, "msg" ) );
                }
            }
            catch ( SapphireException e ) {
                Logger.logError( "ImportMESSample", ( new StringBuffer( "SapphireException - " ).append( e.getMessage() ) ).toString() );
            }
            finally {
                ImportMESSample.flag_execute = false;
            }
            info( "Action ImportMESSample END" );
        }
    }

    /**
     * Get a list (retrieved from a default input folder) of files to process.
     *
     * @param properties PropertyList parameter of the action.
     * @return An array of String of full files pathes.
     * @throws SapphireException When exception occurs.
     */
    private String[] getFilesPath( PropertyList properties ) throws SapphireException {
        info( "Procedure ImportMESSample.getFilesPath START" );

        if ( sDirectory == null ) {
            throw new SapphireException( "Please, set variable 'ImportMESSample'." );
        }

        File sDirPath = new File( new StringBuilder( sDirectory ).append( File.separatorChar ).append( "IN" ).toString() );
        if ( sDirPath.isDirectory() ) {
            String[] sTabToReturnTemp = sDirPath.list();

            ArrayList<String> alFileToImport = new ArrayList<String>();

            for ( int i = 0; i < sTabToReturnTemp.length; i++ ) {

                String sCurrentFileExtesion = sTabToReturnTemp[i].substring( sTabToReturnTemp[i].lastIndexOf( "." ) + 1, sTabToReturnTemp[i].length() );

                if ( sCurrentFileExtesion.toLowerCase().equals( "csv" ) ) {
                    alFileToImport.add( new StringBuilder( sDirPath.getAbsolutePath() ).append( File.separatorChar ).append( sTabToReturnTemp[i] ).toString() );
                }
            }
            String[] sTabToReturn = new String[alFileToImport.size()];
            sTabToReturn = alFileToImport.toArray( sTabToReturn );
            info( "Procedure ImportMESSample.getFilesPath END" );
            return sTabToReturn;
        }
        else {
            throw new SapphireException( "ImportMESSample", new StringBuffer( sDirectory ).append( File.separator ).append( "IN" ).append( " is not a directory!" ).toString() );
        }
    }


    /**
     * Init variables common to all workorders. Retrieve informations from database.
     *
     * @param properties
     * @throws SapphireException
     */
    private void initVariables( PropertyList properties ) throws SapphireException {
        info( "Procedure ImportMESSample.initVariables START" );

        qp = getQueryProcessor();
        ap = getActionProcessor();

        //Get input properties
        String sVariableId = properties.getProperty( "variableid", "MESSamplesInterfaceI" );
        if ( sVariableId.equals( "" ) ) {
            Logger.logError( "ImportMESSample", "Input property is empty." );
            throw new SapphireException( "ImportMESSample", "Input property is empty." );
        }

        //Get Variable info
        StringBuffer sbSQL = new StringBuffer();
        sbSQL.append( "SELECT value FROM u_variables WHERE u_variablesid='" ).append( sVariableId ).append( "' " );
        DataSet dsVariables = qp.getSqlDataSet( sbSQL.toString() );

        if ( !( dsVariables.getRowCount() > 0 ) ) {
            Logger.logError( "ImportMESSample", new StringBuffer( "Variable \"" ).append( sVariableId ).append( "\" doesn't exist." ).toString() );
            throw new SapphireException( "ImportMESSample", new StringBuffer( "Variable \"" ).append( sVariableId ).append( "\" doesn't exist." ).toString() );
        }
        else if ( dsVariables.getValue( 0, "value", "" ).equals( "" ) ) {
            Logger.logError( "ImportMESSample", new StringBuffer( "Variable \"" ).append( sVariableId ).append( "\" is empty." ).toString() );
            throw new SapphireException( "ImportMESSample", new StringBuffer( "Variable \"" ).append( sVariableId ).append( "\" is empty." ).toString() );
        }

        //Get Variable info
        sbSQL = new StringBuffer();
        sbSQL.append( "SELECT value FROM u_variables WHERE u_variablesid='MESSamplesMail' " );
        DataSet dsVariablesMail = qp.getSqlDataSet( sbSQL.toString() );

        if ( !( dsVariablesMail.getRowCount() > 0 ) ) {
            Logger.logError( "ImportMESSample", new StringBuffer( "Variable \"MESSamplesInterfaceMail\" doesn't exist." ).toString() );
            throw new SapphireException( "ImportMESSample", new StringBuffer( "Variable \"SCCInterfaceMail\" doesn't exist." ).toString() );
        }
        else if ( dsVariablesMail.getValue( 0, "value", "" ).equals( "" ) ) {
            Logger.logError( "ImportMESSample", new StringBuffer( "Variable \"MESSamplesInterfaceMail\" is empty." ).toString() );
            throw new SapphireException( "ImportMESSample", new StringBuffer( "Variable \"SCCInterfaceMail\" is empty." ).toString() );
        }
        sEmailLogFrom = dsVariablesMail.getValue( 0, "value", "" );
        sDirectory = dsVariables.getValue( 0, "value", "" );

        info( "Variables retrieved from database : " );
        dsVariables.showData();
        info( "Variables Email retrieved from database : " );
        dsVariablesMail.showData();

        info( "Procedure ImportMESSample.initVariables END" );
    }


    /**
     * Write messages into sapphire.log
     *
     * @param message to write
     */
    private void info( Object message ) {
        String msg = "";
        if ( message == null ) {
            msg = "CUST_LIMS: NULL OBJECT";
        }
        else {
            msg = new StringBuilder( "CUST_LIMS: " ).append( message.toString() ).toString();
        }
        Logger.logInfo( msg );
    }

}

