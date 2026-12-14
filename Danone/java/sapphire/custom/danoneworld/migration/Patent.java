package sapphire.custom.danoneworld.migration;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
//import java.time.Duration;
//import java.time.Instant;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.TimeUnit;

import com.labvantage.sapphire.FileUtil;

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class Patent extends BaseAction {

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

		Logger.logInfo("Patent"," Action Patent START... ");

		String id = "";
		int nbRows = 0;

		long start, end, timeElapsed = 0;

		initCnx();

		try {
			String connectionUrl = "jdbc:sqlserver://"+host+":"+port+";databaseName="+instance+";user="+user+";password="+password;
			Connection con = null;
			Statement stmtPatent, stmtPatentStrain = null;
			ResultSet rsPatent = null;
			ResultSet rsPatentStrain = null;

			Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
			con = DriverManager.getConnection(connectionUrl);

			String sql = "select * from u_patent";
			stmtPatent = con.createStatement();
			rsPatent = stmtPatent.executeQuery(sql);              

			String sqlPatentStrain = "select * from u_patentu_strain";
			stmtPatentStrain = con.createStatement();
			rsPatentStrain = stmtPatentStrain.executeQuery(sqlPatentStrain);

			PropertyList patent = new PropertyList();
			PropertyList patentStrain = new PropertyList();		
			
			start = new Date().getTime();

			while (rsPatent.next()) {

				//u_patent
				patent.setProperty("sdcid", "Patent");
				patent.setProperty("keyid1", rsPatent.getString(1));			
				patent.setProperty("createdt", rsPatent.getString(4));
				patent.setProperty("createby", rsPatent.getString(5).toLowerCase());
				patent.setProperty("createtool", "DataMigration");
				patent.setProperty("moddt", rsPatent.getString(7));
				patent.setProperty("modby", rsPatent.getString(8).toLowerCase());
				patent.setProperty("modtool", "DataMigration");
				patent.setProperty("auditsequence", rsPatent.getString(10));
				patent.setProperty("auditdeferflag", rsPatent.getString(11));
				patent.setProperty("notes", rsPatent.getString(13));
				patent.setProperty("templateflag", rsPatent.getString(14));
				patent.setProperty("depositor", rsPatent.getString(15));
				patent.setProperty("patentdate", rsPatent.getString(16));
				patent.setProperty("activeflag", rsPatent.getString(17));

				this.getActionProcessor().processAction("AddSDI","1",patent);				

				id += ";" + rsPatent.getString(1);

				nbRows++;

			}
			
			while (rsPatentStrain.next()) {
				
				//u_patentu_strain
				patentStrain.setProperty("sdcid", "Patent");
				patentStrain.setProperty("u_patentid", rsPatentStrain.getString(1));	
				patentStrain.setProperty("u_strainid", rsPatentStrain.getString(2));	
				patentStrain.setProperty("linkid", "StrainPatent");
				patentStrain.setProperty("usersequence", rsPatentStrain.getString(3));
				patentStrain.setProperty("auditsequence", rsPatentStrain.getString(4));
				patentStrain.setProperty("auditdeferflag", rsPatentStrain.getString(5));
				patentStrain.setProperty("createdt", rsPatentStrain.getString(6));
				patentStrain.setProperty("createby", rsPatentStrain.getString(7).toLowerCase());
				patentStrain.setProperty("createtool", "DataMigration");
				patentStrain.setProperty("modby", rsPatentStrain.getString(9).toLowerCase());
				patentStrain.setProperty("moddt", rsPatentStrain.getString(10));
				patentStrain.setProperty("modtool", "DataMigration");

				this.getActionProcessor().processAction("AddSDIDetail","1",patentStrain);
			}

			Logger.logInfo("Patent"," #id: " + id);
			
			end = new Date().getTime();            
			timeElapsed = TimeUnit.MILLISECONDS.toMillis(end - start);

			rsPatent.close();
			rsPatentStrain.close();
		}
		catch (Exception e) {
			Logger.logError("Patent", e.getMessage());        	
		}

		StringBuilder patentQuery = new StringBuilder("");
		patentQuery.append("select * from u_patent ");

		DataSet dataSetPatent = this.getQueryProcessor().getSqlDataSet(patentQuery.toString());   

		if (dataSetPatent.getRowCount() > 0) {       		

			StringBuilder logContent = new StringBuilder("/*******************/\n");  
			logContent.append(new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date()));
			logContent.append("Data migration for 'Patent' SDC\n"); 
			logContent.append("List of added Patent SDI:\n"); 
			
			if (!id.equals("")) { 
				logContent.append(id.substring(1).replaceAll(";", "\n"));
			}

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

		Logger.logInfo("Patent"," Action Patent END.");

	}


	/**
	 * @throws SapphireException
	 */
	private void initCnx() throws SapphireException {

		Logger.logInfo("Patent", "initCnx() start...");

		policyProperties = getConfigurationProcessor().getPolicy(DATA_MIGRATION_POLICY, "datamigration");

		PropertyList dataMigrationConnectionInfo = policyProperties.getPropertyList("datamigration_connection_info");

		host = dataMigrationConnectionInfo.getProperty("host");
		port = dataMigrationConnectionInfo.getProperty("port");
		instance = dataMigrationConnectionInfo.getProperty("instance");
		user = dataMigrationConnectionInfo.getProperty("user");
		password = dataMigrationConnectionInfo.getProperty("password");

		Logger.logInfo("Patent", "Cnx info:\n" + "[host: " + host + ", port: " 
				+ port + ", instance: " + instance + ", user: " + user + ", password: " + password + "]");

		if(host==null)	throw new SapphireException("host not found");
		if(port==null)	throw new SapphireException("port not found");
		if(instance==null)	throw new SapphireException("instance not found");
		if(user==null)	throw new SapphireException("user not found");
		if(password==null)	throw new SapphireException("password not found");

		Logger.logInfo("Patent", "initCnx() end.");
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
				.append("Patent_")
				.append("log").append(".txt").toString();

		File file = new File(fullFileName);
		if(file.exists() && !file.isDirectory()) {
			try {
				FileWriter fw = new FileWriter(fullFileName, true);
				fw.write("\n\n" + content);
				fw.close();
			} catch (IOException e) {
				Logger.logError("Failed to write to the Log file while executing Patent task - " + e.getMessage());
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
