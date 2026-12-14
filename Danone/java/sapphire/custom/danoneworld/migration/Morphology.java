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
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class Morphology extends BaseAction {

	private String host ;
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

	public void processAction(PropertyList actionProps) throws SapphireException {

		Logger.logInfo("Morphology"," Action Morphology START... ");

		String id = "";
		int nbRows = 0;

		long start, end, timeElapsed = 0;

		initCnx();

		try {
			String connectionUrl = "jdbc:sqlserver://"+host+":"+port+";databaseName="+instance+";user="+user+";password="+password;
			Connection con = null;
			Statement stmt = null;
			ResultSet rs = null;
			Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
			con = DriverManager.getConnection(connectionUrl);
			String sql = "select * from u_morphology";
			stmt = con.createStatement();
			rs = stmt.executeQuery(sql);                

			start = new Date().getTime();

			while (rs.next()) {

				PropertyList morphology = new PropertyList();      
				
				morphology.setProperty("sdcid", "Morphology");
				morphology.setProperty("keyid1", rs.getString(1));			
				morphology.setProperty("overrideautokey", "Y");			
				morphology.setProperty("usersequence", rs.getString(3));
				morphology.setProperty("createdt", rs.getString(4));
				morphology.setProperty("createby", rs.getString(5).toLowerCase());
				morphology.setProperty("createtool", "DataMigration");
				morphology.setProperty("moddt", rs.getString(7));
				morphology.setProperty("modby", rs.getString(8).toLowerCase());
				morphology.setProperty("modtool", "DataMigration");
				morphology.setProperty("notes", rs.getString(13));
				morphology.setProperty("templateflag", rs.getString(14));
				morphology.setProperty("morphtype", rs.getString(15));
				morphology.setProperty("shape", rs.getString(16));
				morphology.setProperty("opacity", rs.getString(17));
				morphology.setProperty("aspect", rs.getString(18));
				morphology.setProperty("contour", rs.getString(19));
				morphology.setProperty("color", rs.getString(20));
				morphology.setProperty("grouping", rs.getString(21));
				morphology.setProperty("coloration", rs.getString(22));
				morphology.setProperty("culturemedium", rs.getString(23));	
				morphology.setProperty("atmosphere", rs.getString(24));
				morphology.setProperty("surface", rs.getString(25));
				morphology.setProperty("taille", rs.getString(26));
				morphology.setProperty("strainid", rs.getString(27));
				morphology.setProperty("activeflag", rs.getString(28));
				morphology.setProperty("temperature", rs.getString(29));
				morphology.setProperty("incubationtime", rs.getString(30));

				this.getActionProcessor().processAction("AddSDI","1",morphology);

				id += ";" + rs.getString(1);

				nbRows++;

			}

			end = new Date().getTime();            
			timeElapsed = TimeUnit.MILLISECONDS.toMillis(end - start);

			rs.close();
			
			StringBuilder morphologyMaxID = new StringBuilder("");
			morphologyMaxID.append("select max(u_morphologyid) as maxid from u_morphology");
			
			DataSet dsMaxID = this.getQueryProcessor().getSqlDataSet(morphologyMaxID.toString());
			String sMaxID = dsMaxID.getValue(0, "maxid").substring(6);
			Integer iMaxID = Integer.parseInt(sMaxID);

			//check if morphology entry exists
			StringBuilder entryExists = new StringBuilder("");
			entryExists.append("select * from sdcsequence where sdcid = 'morphology' and sequenceid = 'mainkey'");
			DataSet dsEntryExists = this.getQueryProcessor().getSqlDataSet(entryExists.toString());

			StringBuilder updateSDCSequence = new StringBuilder("");
			if (dsEntryExists.getRowCount() > 0) {
				updateSDCSequence.append("update sdcsequence set sequencevalue = ");
				updateSDCSequence.append(iMaxID);
				updateSDCSequence.append(" where sdcid = 'morphology' and sequenceid = 'mainkey' ");
			}
			else {
				updateSDCSequence.append("insert into sdcsequence (sdcid, sequenceid, sequencevalue) ");
				updateSDCSequence.append(" values('morphology',  'mainkey', ");
				updateSDCSequence.append(iMaxID);
				updateSDCSequence.append(") ");				
			}
				
	
			int res = this.getQueryProcessor().execSQL(updateSDCSequence.toString());
			if (res == SUCCESS)
				Logger.logInfo("Morphology", "The morphology mainkey entry in sdcsequence was set to: " + iMaxID);        	
			else
				Logger.logError("Morphology", "There was a problem updating the morphology mainkey entry in sdcsequence: " + this.getQueryProcessor().getLastError());        	
				
			
		}
		catch (Exception e) {
			Logger.logError("Morphology", e.getMessage());        	
		}

		StringBuilder morphologyQuery = new StringBuilder("");
		morphologyQuery.append("select * from u_morphology ");

		DataSet dataSetMorphology = this.getQueryProcessor().getSqlDataSet(morphologyQuery.toString());   

		if (dataSetMorphology.getRowCount() > 0) {       		

			StringBuilder logContent = new StringBuilder("/*******************/\n"); 
			logContent.append(new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date()));
			logContent.append("Data migration for 'Morphology' SDC\n"); 
			logContent.append("List of added Morphology SDI:\n"); 
			logContent.append(id.substring(1).replaceAll(";", "\n"));
			logContent.append("\n\nNumber of rows added: ");
			logContent.append(Integer.toString(nbRows));
			logContent.append("\nTime taken: ");

			if (timeElapsed != 0) {
				logContent.append(timeElapsed + " milliseconds");
			} else {
				logContent.append("0 milliseconds");
			}

			policyProperties = getConfigurationProcessor().getPolicy(DATA_MIGRATION_POLICY, "datamigration");            

			try {
				generateTaskLog(logContent.toString());
			} catch (IOException e) {
				new SapphireException("Error generating log file!");
			}

		}

		Logger.logInfo("Morphology"," Action Morphology END.");

	}


	/**
	 * @throws SapphireException
	 */
	private void initCnx() throws SapphireException {

		policyProperties = getConfigurationProcessor().getPolicy(DATA_MIGRATION_POLICY, "datamigration");

		PropertyList dataMigrationConnectionInfo = policyProperties.getPropertyList("datamigration_connection_info");

		host = dataMigrationConnectionInfo.getProperty("host");
		port = dataMigrationConnectionInfo.getProperty("port");
		instance = dataMigrationConnectionInfo.getProperty("instance");
		user = dataMigrationConnectionInfo.getProperty("user");
		password = dataMigrationConnectionInfo.getProperty("password");

		if(host==null)	throw new SapphireException("host not found");
		if(port==null)	throw new SapphireException("port not found");
		if(instance==null)	throw new SapphireException("instance not found");
		if(user==null)	throw new SapphireException("user not found");
		if(password==null)	throw new SapphireException("password not found");
	}


	/**
	 * 
	 * @param content
	 * @throws IOException
	 * @throws SapphireException 
	 */
	private void generateTaskLog(String content) throws IOException, SapphireException {

		String logPath = searchPath();

		String fullFileName = new StringBuilder(logPath).append(File.separatorChar)
				.append("Morphology_")
				.append("log").append(".txt").toString();

		File file = new File(fullFileName);
		if(file.exists() && !file.isDirectory()) {
			try {
				FileWriter fw = new FileWriter(fullFileName, true);
				fw.write("\n\n" + content);
				fw.close();
			} catch (IOException e) {
				Logger.logError("Failed to write to the Log file while executing Morphology task - " + e.getMessage());
			}
		}
		else {
			FileUtil.writeFileString(new File(fullFileName), content);
		}

	}


	/**
	 * 
	 * @return path of the log file
	 * @throws SapphireException
	 */
	private String searchPath() throws SapphireException{

		Logger.logInfo("Method searchPath start ");

		String logPath;

		if (policyProperties != null) {
			logPath = policyProperties.getProperty("Location", "");
			if (logPath.equals("")) {
				throw new SapphireException("There is no path defined in the DataMigration Location property.");
			}
		} else {
			throw new SapphireException("The Location where the Migration task's log needs to be generated is missing.\n"
					+ "Please configure the policy 'DataMigration'.");
		}

		Logger.logInfo("Method searchPath end. ");

		return logPath;		

	}

}
