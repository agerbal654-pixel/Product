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

public class CaracSouche extends BaseAction {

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

		Logger.logInfo("CaracSouche"," Action CaracSouche START... ");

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
			String sql = "select * from u_caracsouche";
			stmt = con.createStatement();
			rs = stmt.executeQuery(sql);                

			PropertyList caracSouche = new PropertyList();           

			start = new Date().getTime();


			while (rs.next()) {

				caracSouche.setProperty("sdcid", "CaracSouche");
				caracSouche.setProperty("keyid1", rs.getString(1));			
				caracSouche.setProperty("usersequence", rs.getString(3));
				caracSouche.setProperty("createdt", rs.getString(4));
				caracSouche.setProperty("createby", rs.getString(5).toLowerCase());
				caracSouche.setProperty("createtool", "DataMigration");
				caracSouche.setProperty("moddt", rs.getString(7));
				caracSouche.setProperty("modby", rs.getString(8).toLowerCase());
				caracSouche.setProperty("modtool", "DataMigration");
				caracSouche.setProperty("notes", rs.getString(13));
				caracSouche.setProperty("templateflag", rs.getString(14));
				caracSouche.setProperty("strainid", rs.getString(15));
				caracSouche.setProperty("caracterisation", rs.getString(16));
				caracSouche.setProperty("caracsouchedate", rs.getString(17));
				caracSouche.setProperty("location", rs.getString(18));
				caracSouche.setProperty("activeflag", rs.getString(19));
				caracSouche.setProperty("overrideautokey", "Y");

				this.getActionProcessor().processAction("AddSDI","1",caracSouche);

				id += ";" + rs.getString(1);

				nbRows++;

			}

			end = new Date().getTime();            
			timeElapsed = TimeUnit.MILLISECONDS.toMillis(end - start);

			rs.close();
		}
		catch (Exception e) {
			Logger.logError("CaracSouche", e.getMessage());        	
		}

		StringBuilder caracSoucheQuery = new StringBuilder("");
		caracSoucheQuery.append("select * from u_caracsouche ");

		DataSet dataSetCaracSouche = this.getQueryProcessor().getSqlDataSet(caracSoucheQuery.toString());   

		if (dataSetCaracSouche.getRowCount() > 0) {       		

			StringBuilder logContent = new StringBuilder("/*******************/\n"); 
			logContent.append(new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date()));
			logContent.append("Data migration for 'CaracSouche' SDC\n"); 
			logContent.append("List of added CaracSouche SDI:\n"); 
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

		Logger.logInfo("CaracSouche"," Action CaracSouche END.");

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
				.append("CaracSouche_")
				.append("log").append(".txt").toString();

		File file = new File(fullFileName);
		if(file.exists() && !file.isDirectory()) {
			try {
				FileWriter fw = new FileWriter(fullFileName, true);
				fw.write("\n\n" + content);
				fw.close();
			} catch (IOException e) {
				Logger.logError("Failed to write to the Log file while executing CaracSouche task - " + e.getMessage());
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
