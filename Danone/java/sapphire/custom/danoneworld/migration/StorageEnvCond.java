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

public class StorageEnvCond extends BaseAction {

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

		Logger.logInfo("StorageEnvCond"," Action StorageEnvCond START... ");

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

			String sql = "select * from storageenvcond";
			stmt = con.createStatement();
			rs = stmt.executeQuery(sql);                

			PropertyList storageenvcond = new PropertyList();           

			start = new Date().getTime();

			while (rs.next()) {

				storageenvcond.setProperty("sdcid", "StorageEnvSDC");
				storageenvcond.setProperty("linkid", "StorageEnvConditions");
				storageenvcond.setProperty("keyid1", rs.getString(1));			
				storageenvcond.setProperty("keyid2", rs.getString(2));			
				storageenvcond.setProperty("storageenvid", rs.getString(1));			
				storageenvcond.setProperty("overrideautokey", "Y");			
				storageenvcond.setProperty("storagecondid", rs.getString(2));
				storageenvcond.setProperty("storagecondtypeid", rs.getString(3));
				storageenvcond.setProperty("datatypeflag", rs.getString(4));
				storageenvcond.setProperty("condvalue", rs.getString(5));
				storageenvcond.setProperty("condunits", rs.getString(6));
				storageenvcond.setProperty("condtext", rs.getString(7));
				storageenvcond.setProperty("upperlimit", rs.getString(8));
				storageenvcond.setProperty("lowerlimit", rs.getString(9));
				storageenvcond.setProperty("usersequence", rs.getString(10));
				storageenvcond.setProperty("auditsequence", rs.getString(11));
				storageenvcond.setProperty("auditdeferflag", rs.getString(12));
				storageenvcond.setProperty("createdt", rs.getString(13));
				storageenvcond.setProperty("createby", rs.getString(14) != null ? rs.getString(14).toLowerCase() : "");
				storageenvcond.setProperty("createtool",  "DataMigration");
				storageenvcond.setProperty("moddt", rs.getString(16));
				storageenvcond.setProperty("modby", rs.getString(17) != null ? rs.getString(17).toLowerCase() : "");
				storageenvcond.setProperty("modtool",  "DataMigration");
				storageenvcond.setProperty("tracelogid", rs.getString(19));

				this.getActionProcessor().processAction("AddSDIDetail","1",storageenvcond);

				id += ";" + rs.getString(1);

				nbRows++;

			}

			end = new Date().getTime();            
			timeElapsed = TimeUnit.MILLISECONDS.toMillis(end - start);

			rs.close();
		}
		catch (Exception e) {
			Logger.logError("StorageEnvCond", e.getMessage());        	
		}

		Logger.logInfo("StorageEnvCond","############## id: " + id);

    	if (!id.equals("")) {			

			StringBuilder logContent = new StringBuilder("/*******************/\n");
			logContent.append(new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date()));
			logContent.append("Data migration for 'StorageEnvCond' SDC\n"); 
			logContent.append("List of added StorageEnvCond SDI:\n"); 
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

		Logger.logInfo("StorageEnvCond"," Action StorageEnvCond END.");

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
				.append("StorageEnvCond_")
				.append("log").append(".txt").toString();

		File file = new File(fullFileName);
		if(file.exists() && !file.isDirectory()) {
			try {
				FileWriter fw = new FileWriter(fullFileName, true);
				fw.write("\n\n" + content);
				fw.close();
			} catch (IOException e) {
				Logger.logError("Failed to write to the Log file while executing StorageEnvCond task - " + e.getMessage());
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
