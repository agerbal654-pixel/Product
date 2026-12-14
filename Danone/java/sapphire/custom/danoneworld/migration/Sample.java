package sapphire.custom.danoneworld.migration;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.TimeUnit;

import com.labvantage.sapphire.FileUtil;

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class Sample extends BaseAction {

	private String host;
	private String port;
	private String instance;
	private String user;
	private String password;

	Connection sqlServerConnection;

	private static final String DATA_MIGRATION_POLICY = "DataMigration";

	PropertyList policyProperties = new PropertyList();

	/**
	 * @param actionProps
	 * @throws SapphireException
	 */

	public void processAction( PropertyList actionProps ) throws SapphireException {

		Logger.logInfo( "Sample", "Action Sample START... " );

		String id = "";
		int nbRows = 0;


		long start, end, timeElapsed = 0;

		initCnx();

		try {
			String connectionUrl = "jdbc:sqlserver://" + host + ":" + port + ";databaseName=" + instance + ";user=" + user + ";password=" + password;
			Connection con = null;
			Statement stmt = null;
			ResultSet rs1, rs2 = null;
			Class.forName( "com.microsoft.sqlserver.jdbc.SQLServerDriver" );
			con = DriverManager.getConnection( connectionUrl );

			// SDC
			String sql1 = "select * from s_sample where templateflag !='Y' order by s_sampleid asc";
			stmt = con.createStatement();
			rs1 = stmt.executeQuery( sql1 );

			start = new Date().getTime();

			while (rs1.next()) {

				
            	PropertyList sample = new PropertyList(); 
            	
            	sample.setProperty("sdcid", "Sample");
            	sample.setProperty("keyid1", rs1.getString(1));
            	sample.setProperty("keyid2", "(null)");
            	sample.setProperty("keyid3", "(null)");
            	sample.setProperty("overrideautokey", "Y");
            	sample.setProperty("createdt", new SimpleDateFormat("yyyy-MM-dd hh:mm:ss").format(rs1.getDate(4)));
            	sample.setProperty("createby", rs1.getString(5).toLowerCase());
            	sample.setProperty("createtool", "DataMigration");
            	sample.setProperty("moddt", new SimpleDateFormat("yyyy-MM-dd hh:mm:ss").format(rs1.getDate(7)));
            	sample.setProperty("modby", rs1.getString(8).toLowerCase());
            	sample.setProperty("modtool", "DataMigration");
            	sample.setProperty("auditdeferflag", rs1.getString(12));
            	sample.setProperty("notes", rs1.getString(13));
            	sample.setProperty("auditsequence", rs1.getString(14));
            	sample.setProperty("tracelogid", rs1.getString(15) != null ? "SHIVA_" + rs1.getString(15) : "");
            	sample.setProperty("reviewrequiredflag", rs1.getString(18));
            	sample.setProperty("samplestatus", rs1.getString(20));
            	sample.setProperty("templateflag", rs1.getString(36));
            	sample.setProperty("qcsampletype", rs1.getString(75));
            	sample.setProperty("activeflag", rs1.getString(83));
            	sample.setProperty("u_type", rs1.getString(88));
            	sample.setProperty("u_shivasamplesource", rs1.getString(89));
            	sample.setProperty("u_strainid", rs1.getString(90));
            	sample.setProperty("u_origin", rs1.getString(91));
            	sample.setProperty("u_phageid", rs1.getString(92));
            	sample.setProperty("u_gmoid", rs1.getString(93));
            	sample.setProperty("u_plasmidid", rs1.getString(94));
            	sample.setProperty("u_status", rs1.getString(95));
            	sample.setProperty("u_batch_number", rs1.getString(96));
            	sample.setProperty("u_external_reference", rs1.getString(97));
            	sample.setProperty("u_check_out_reason", rs1.getString(98));
            	sample.setProperty("u_barcode", rs1.getString(99));
            	sample.setProperty("u_starflag", rs1.getString(100));
            	sample.setProperty("u_starimportid", rs1.getString(101));
            	sample.setProperty("u_samplerequestorderid", rs1.getString(102));
            	sample.setProperty("u_samplerequestorderflag", rs1.getString(103));
            	sample.setProperty("securitydepartment", "S-FRNL-SHIVA");
            	sample.setProperty("securityuser", rs1.getString(5).toLowerCase());

    			this.getActionProcessor().processAction("AddSDI","1", sample, true);		

				id += ";" + rs1.getString( 1 );

				nbRows++;
				// audit table
				String sql2 = "select * from a_s_sample ";
				sql2 += "where s_sampleid ='" + rs1.getString(1) + "'";
				stmt = con.createStatement();
				rs2 = stmt.executeQuery( sql2 );
				while (rs2.next()) {
					StringBuilder sqlInsert = new StringBuilder();
					sqlInsert.append( "INSERT INTO a_s_sample " );
					sqlInsert.append( "(S_SAMPLEID, SAMPLEDESC, SAMPLETYPEID, CREATEDT, CREATEBY, CREATETOOL, MODDT, MODBY, SUBMITTERID, SUBMITTEDDT, MODTOOL, AUDITDEFERFLAG, NOTES, ");
					sqlInsert.append( " AUDITSEQUENCE, TRACELOGID, USERSEQUENCE, PRIORITY, REVIEWREQUIREDFLAG, DISPOSALSTATUS, SAMPLESTATUS, TEMPLATEFLAG, QCSAMPLETYPE, ");
					sqlInsert.append( " ACTIVEFLAG, AUDITOPFLAG, U_TYPE, U_STRAINID, U_ORIGIN, U_PHAGEID, U_GMOID, U_PLASMIDID, U_STATUS, U_BATCH_NUMBER, U_EXTERNAL_REFERENCE, "); 
					sqlInsert.append( " U_CHECK_OUT_REASON, U_BARCODE, U_STARFLAG, U_STARIMPORTID, U_SAMPLEREQUESTORDERID, U_SAMPLEREQUESTORDERFLAG, U_SHIVASAMPLESOURCE)\n" );
					sqlInsert.append( "VALUES (" );
					sqlInsert.append( "'" + rs2.getString( 1 ) + "', " );
					sqlInsert.append( "'" + ( rs2.getString( 2 ) != null ? rs2.getString( 2 ) : "" ) + "', "  );
					sqlInsert.append( "'" + ( rs2.getString( 3 ) != null ? rs2.getString( 3 ) : "" ) + "', "  );
	        		sqlInsert.append(rs2.getString(4) != null ? "TO_DATE('"+(new SimpleDateFormat("dd/MM/yyyy").format(rs2.getDate(4)))+"', 'dd/mm/yyyy'), " : "'', ");
	       			sqlInsert.append(rs2.getString(5) != null ?  "'"+rs2.getString(5).toLowerCase()+"', " : "'', ");  
					sqlInsert.append( "'DataMigration', " );
	        		sqlInsert.append(rs2.getString(7) != null ? "TO_DATE('"+(new SimpleDateFormat("dd/MM/yyyy").format(rs2.getDate(7)))+"', 'dd/mm/yyyy'), " : "'', ");
	       			sqlInsert.append(rs2.getString(8) != null ?  "'"+rs2.getString(8).toLowerCase()+"', " : "'', ");  
	       			sqlInsert.append(rs2.getString(9) != null ?  "'"+rs2.getString(9).toLowerCase()+"', " : "'', ");  
	        		sqlInsert.append(rs2.getString(10) != null ? "TO_DATE('"+(new SimpleDateFormat("dd/MM/yyyy").format(rs2.getDate(10)))+"', 'dd/mm/yyyy'), " : "'', ");
					sqlInsert.append( "'DataMigration', " );
					sqlInsert.append( "'" + ( rs2.getString( 12 ) != null ? rs2.getString( 12 ) : "" ) + "', " );
	        		sqlInsert.append("'"+(rs2.getString(13) != null ? rs2.getString(13).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'").replace(":","'||chr(58)||'").replace(";","'||chr(59)||'") : "")+"', ");
	        		sqlInsert.append((rs2.getString(14) != null ? rs2.getString(14) : "''")+", "); // AUDITSEQUENCE
					sqlInsert.append( "'" + ( rs2.getString( 15 ) != null ? rs2.getString( 15 ) : "" ) + "', " );
	        		sqlInsert.append((rs2.getString(16) != null ? rs2.getString(16) : "''")+", ");
					sqlInsert.append( "'" + ( rs2.getString( 17 ) != null ? rs2.getString( 17 ) : "" ) + "', " );
					sqlInsert.append( "'" + ( rs2.getString( 18 ) != null ? rs2.getString( 18 ) : "" ) + "', " );
					sqlInsert.append( "'" + ( rs2.getString( 19 ) != null ? rs2.getString( 19 ) : "" ) + "', " );
					sqlInsert.append( "'" + ( rs2.getString( 20 ) != null ? rs2.getString( 20 ) : "" ) + "', " );
					sqlInsert.append( "'" + ( rs2.getString( 36 ) != null ? rs2.getString( 36 ) : "" ) + "', " );
					sqlInsert.append( "'" + ( rs2.getString( 75 ) != null ? rs2.getString( 75 ) : "" ) + "', " );
					sqlInsert.append( "'" + ( rs2.getString( 83 ) != null ? rs2.getString( 83 ) : "" ) + "', " );
					sqlInsert.append( "'" + ( rs2.getString( 88 ) != null ? rs2.getString( 88 ) : "" ) + "', " );
					sqlInsert.append( "'" + ( rs2.getString( 89 ) != null ? rs2.getString( 89 ) : "" ) + "', " ); // U_TYPE
					sqlInsert.append( "'" + ( rs2.getString( 91 ) != null ? rs2.getString( 91 ) : "" ) + "', " );
					sqlInsert.append( "'" + ( rs2.getString( 92 ) != null ? rs2.getString( 92 ) : "" ) + "', " );
					sqlInsert.append( "'" + ( rs2.getString( 93 ) != null ? rs2.getString( 93 ) : "" ) + "', " );
					sqlInsert.append( "'" + ( rs2.getString( 94 ) != null ? rs2.getString( 94 ) : "" ) + "', " );
					sqlInsert.append( "'" + ( rs2.getString( 95 ) != null ? rs2.getString( 95 ) : "" ) + "', " );
					sqlInsert.append( "'" + ( rs2.getString( 96 ) != null ? rs2.getString( 96 ) : "" ) + "', " );
	        		sqlInsert.append(rs2.getString(97) != null ? "TO_DATE('"+(new SimpleDateFormat("dd/MM/yyyy").format(rs2.getDate(97)))+"', 'dd/mm/yyyy'), " : "'', ");
					sqlInsert.append( "'" + ( rs2.getString( 98 ) != null ? rs2.getString( 98 ) : "" ) + "', " );
					sqlInsert.append( "'" + ( rs2.getString( 99 ) != null ? rs2.getString( 99 ) : "" ) + "', " );//U_CHECKOUT
					sqlInsert.append( "'" + ( rs2.getString( 100 ) != null ? rs2.getString( 100 ) : "" ) + "', " );
					sqlInsert.append( "'" + ( rs2.getString( 101 ) != null ? rs2.getString( 101 ) : "" ) + "', " );
					sqlInsert.append( "'" + ( rs2.getString( 102 ) != null ? rs2.getString( 102 ) : "" ) + "', " );
					sqlInsert.append( "'" + ( rs2.getString( 103 ) != null ? rs2.getString( 103 ) : "" ) + "', " );
					sqlInsert.append( "'" + ( rs2.getString( 104 ) != null ? rs2.getString( 104 ) : "" ) + "', " );
					sqlInsert.append( "'" + ( rs2.getString( 90 ) != null ? rs2.getString( 90 ) : "" ) + "'); " );

					try {
						Logger.logInfo( "***** sqlInsert.toString(): " + sqlInsert.toString() );
						generateScriptFile( sqlInsert.toString() );
					} catch (Exception e) {
						Logger.logError( "Sample", e.getMessage() );
					}
				}
			}

			generateScriptFile( "COMMIT;" );

			end = new Date().getTime();
			timeElapsed = TimeUnit.MILLISECONDS.toMillis( end - start );

			rs1.close();
			rs2.close();
		} catch (Exception e) {
			Logger.logError( "Sample", e.toString() );
			throw new SapphireException( e.toString() );
		}


		if (!id.equals( "" )) {

			StringBuilder logContent = new StringBuilder( "/*******************/\n" );
			logContent.append( new SimpleDateFormat( "dd/MM/yyyy HH:mm:ss" ).format( new Date() ) );
			logContent.append( "\nData migration for 'Sample' SDC\n" );
			logContent.append( "List of added Sample SDI:\n" );
			logContent.append( id.substring( 1 ).replaceAll( ";", "\n" ) );
			logContent.append( "\n\nNumber of rows added: " );
			logContent.append( Integer.toString( nbRows ) );
			logContent.append( "\nTime taken: " );

			if (timeElapsed != 0) {
				logContent.append( timeElapsed + " milliseconds" );
			} else {
				logContent.append( "0 milliseconds" );
			}

			policyProperties = getConfigurationProcessor().getPolicy( DATA_MIGRATION_POLICY, "datamigration" );

			try {
				generateTaskLog( logContent.toString() );
			} catch (IOException e) {
				new SapphireException( "Error generating log file!" );
			}

		}

		Logger.logInfo( "Sample", "Action Sample END." );

	}


	/**
	 * @throws SapphireException
	 */
	private void initCnx() throws SapphireException {

		policyProperties = getConfigurationProcessor().getPolicy( DATA_MIGRATION_POLICY, "datamigration" );

		PropertyList dataMigrationConnectionInfo = policyProperties.getPropertyList( "datamigration_connection_info" );

		host = dataMigrationConnectionInfo.getProperty( "host" );
		port = dataMigrationConnectionInfo.getProperty( "port" );
		instance = dataMigrationConnectionInfo.getProperty( "instance" );
		user = dataMigrationConnectionInfo.getProperty( "user" );
		password = dataMigrationConnectionInfo.getProperty( "password" );

		if (host == null)
			throw new SapphireException( "host not found" );
		if (port == null)
			throw new SapphireException( "port not found" );
		if (instance == null)
			throw new SapphireException( "instance not found" );
		if (user == null)
			throw new SapphireException( "user not found" );
		if (password == null)
			throw new SapphireException( "password not found" );
	}


	/**
	 * 
	 * @param content
	 * @throws IOException
	 * @throws SapphireException
	 */
	private void generateTaskLog( String content ) throws IOException, SapphireException {

		String logPath = searchPath( false );

		String fullFileName = new StringBuilder( logPath ).append( File.separatorChar ).append( "Sample_" ).append( "log" ).append( ".txt" ).toString();

		File file = new File( fullFileName );
		if (file.exists() && !file.isDirectory()) {
			try {
				FileWriter fw = new FileWriter( fullFileName, true );
				fw.write( "\n\n" + content );
				fw.close();
			} catch (IOException e) {
				Logger.logError( "Failed to write to the Log file while executing Sample task - " + e.getMessage() );
			}
		} else {
			FileUtil.writeFileString( new File( fullFileName ), content );
		}

	}

	/**
	 * 
	 * @param content
	 * @throws SapphireException
	 * @throws IOException
	 */
	private void generateScriptFile( String content ) throws SapphireException, IOException {

		Logger.logInfo( "Method generateScriptFile start" );

		String logPath = searchPath( true );

		String fullFileName = new StringBuilder( logPath ).append( File.separatorChar ).append( "SampleAudit" ).append( ".sql" ).toString();

		File file = new File( fullFileName );
		if (file.exists() && !file.isDirectory()) {
			try {
				FileWriter fw = new FileWriter( fullFileName, true );
				fw.write( "\n\n" + content );
				fw.close();
			} catch (IOException e) {
				Logger.logError( "Failed to write to the script file while executing Sample task - " + e.getMessage() );
			}
		} else {
			FileUtil.writeFileString( new File( fullFileName ), content );
		}

		Logger.logInfo( "Method generateScriptFile end" );
	}


	/**
	 * 
	 * @return path of the log file
	 * @throws SapphireException
	 */
	private String searchPath(boolean audit) throws SapphireException {
		
		Logger.logInfo("Method searchPath start ");
		
		String filePath;
		
		if (policyProperties != null) {
			if (audit) {
				filePath = policyProperties.getProperty("AuditScripts", "");
			} else {
				filePath = policyProperties.getProperty("Location", "");
			}
            if (filePath.equals("")) {
                throw new SapphireException("There is no path defined in the DataMigration Location property.");
            }
        } else {
            throw new SapphireException("The Location where the Migration task's log needs to be generated is missing.\n"
            		+ "Please configure the policy 'DataMigration'.");
        }
		
		Logger.logInfo("Method searchPath end. ");
		
		return filePath;		
		
	}

}
