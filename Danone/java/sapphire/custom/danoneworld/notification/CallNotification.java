package sapphire.custom.danoneworld.notification;


import org.json.JSONObject;
import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

import javax.net.ssl.HttpsURLConnection;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

public class CallNotification extends BaseAction {

    /**
     * @param properties
     * @throws SapphireException
     */
    public void processAction( PropertyList properties) throws SapphireException {

        Logger.logInfo( this.getClass().getSimpleName(), "Class " + this.getClass().getSimpleName() + " Start..." );
        try {

            JSONObject businessData = new JSONObject();

            SimpleDateFormat formatter = new SimpleDateFormat( "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
            Date date = new Date();
            formatter.setTimeZone( TimeZone.getTimeZone("GMT"));
            String operationDate = formatter.format( date );
            logger.info( "OPERATIONDATE=" + operationDate );

            PropertyList policy = this.getConfigurationProcessor().getPolicy( "MuleSoftPolicy", "notification" );
            String strUrl = policy.getProperty( "url" );
            String contentType = policy.getProperty( "contenttype" );
            String method = policy.getProperty( "method" );
            String clientSecret = policy.getProperty( "clientsecret" );
            String clientId = policy.getProperty( "clientid" );

            JSONObject objInput = new JSONObject();
            objInput.put( "objectId", properties.getProperty( "incidentId" ) );
            objInput.put( "objectType", "problem" );
            objInput.put( "operation", "update" );
            objInput.put( "operationDate", operationDate );
            objInput.put( "origin", "Bamboo" );
            objInput.put( "businessData",businessData);

            logger.info("JSONObject ->" +  objInput.toString());

            URL url;
            url = new URL( strUrl );
            HttpsURLConnection connection = (HttpsURLConnection)url.openConnection();
            connection.setDoOutput( true );
            connection.setRequestMethod( method );
            connection.setRequestProperty( "Content-Type", contentType );
            connection.setRequestProperty( "client_id", clientId );
            connection.setRequestProperty( "client_secret", clientSecret );

            InputStream objStream = null;
            OutputStream objOutStream = connection.getOutputStream();
            objOutStream.write( objInput.toString().getBytes() );
            objOutStream.flush();


            if ( connection.getResponseCode() == HttpsURLConnection.HTTP_CREATED ) {
                objStream = connection.getInputStream();
                BufferedReader objReader = new BufferedReader( new InputStreamReader( objStream ) );

                String strLine;
                StringBuilder strResponse = new StringBuilder();
                while ( ( strLine = objReader.readLine() ) != null ) {
                    strResponse.append( strLine );
                }

                connection.disconnect();


                Logger.logInfo( "Response=" + strResponse.toString() );
                properties.put( "output", strResponse.toString() );

            }
            }
        catch( Exception e){
                // TODO Auto-generated catch block
                Logger.logError( "Exception! " + e.getMessage() );
                e.printStackTrace();
                properties.put( "output", e.getMessage() );
                Logger.logError( e.getMessage() );
                throw new SapphireException( "Exception! " + e.getMessage() );

            }

    }


}
