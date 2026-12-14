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
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class StarterProd extends BaseAction {
	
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
		
		Logger.logInfo("StarterProd"," Action StarterProd START... ");
		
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
            String sql = "select * from u_starterprod";
            stmt = con.createStatement();
            rs = stmt.executeQuery(sql);                
            
            PropertyList starterProd = new PropertyList();            
            
            start = new Date().getTime();
            
            while (rs.next()) {
            	
            	starterProd.setProperty("sdcid", "StarterProd");
    			starterProd.setProperty("keyid1", rs.getString(1));			
    			starterProd.setProperty("overrideautokey", "Y");			
    			starterProd.setProperty("starterproddesc", rs.getString(2));
    			starterProd.setProperty("usersequence", rs.getString(3));
    			starterProd.setProperty("createdt", rs.getString(4));
    			starterProd.setProperty("createby", rs.getString(5).toLowerCase());
    			starterProd.setProperty("createtool", "DataMigration");
    			starterProd.setProperty("moddt", rs.getString(7));
    			starterProd.setProperty("modby", rs.getString(8).toLowerCase());
    			starterProd.setProperty("modtool", "DataMigration");
    			starterProd.setProperty("auditsequence", rs.getString(10));
    			starterProd.setProperty("auditdeferflag", rs.getString(11));
    			starterProd.setProperty("tracelogid", rs.getString(12));
    			starterProd.setProperty("notes", rs.getString(13));
    			starterProd.setProperty("templateflag", rs.getString(14));
    			starterProd.setProperty("starterid", rs.getString(15));
    			starterProd.setProperty("u_strainproductid", rs.getString(16));
    			starterProd.setProperty("starteddate", rs.getString(17));
    			starterProd.setProperty("endeddate", rs.getString(18));
    			starterProd.setProperty("plantid", rs.getString(19));
    			starterProd.setProperty("u_strainproductversionid", rs.getString(20));
    			starterProd.setProperty("activeflag", rs.getString(21));

    			this.getActionProcessor().processAction("AddSDI","1",starterProd);
    			
                id += ";" + rs.getString(1);
                
                nbRows++;
    			
            }	
			
            end = new Date().getTime();            
            timeElapsed = TimeUnit.MILLISECONDS.toMillis(end - start);
            
			rs.close();
        }
        catch (Exception e) {
        	Logger.logError("StarterProd", e.getMessage());        	
        }
		
		        
        if (!id.equals("")) {		
        	
        	StringBuilder logContent = new StringBuilder("/*******************/\n");    
        	logContent.append(new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date()));
            logContent.append("\nData migration for 'StarterProd' SDC\n"); 
            logContent.append("List of added StarterProd SDI:\n"); 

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
        
        Logger.logInfo("StarterProd"," Action StarterProd END.");
        
    }


	/**
	 * @throws SapphireException
	 */
	private void initCnx() throws SapphireException {
		
		Logger.logInfo("StarterProd", "initCnx() start...");
		
		policyProperties = getConfigurationProcessor().getPolicy(DATA_MIGRATION_POLICY, "datamigration");
				
		PropertyList dataMigrationConnectionInfo = policyProperties.getPropertyList("datamigration_connection_info");

		host = dataMigrationConnectionInfo.getProperty("host");
		port = dataMigrationConnectionInfo.getProperty("port");
		instance = dataMigrationConnectionInfo.getProperty("instance");
		user = dataMigrationConnectionInfo.getProperty("user");
		password = dataMigrationConnectionInfo.getProperty("password");
		
		Logger.logInfo("GMO", "Cnx info:\n" + "[host: " + host + ", port: " 
				+ port + ", instance: " + instance + ", user: " + user + ", password: " + password + "]");

		if(host==null)	throw new SapphireException("host not found");
		if(port==null)	throw new SapphireException("port not found");
		if(instance==null)	throw new SapphireException("instance not found");
		if(user==null)	throw new SapphireException("user not found");
		if(password==null)	throw new SapphireException("password not found");
		
		Logger.logInfo("StarterProd", "initCnx() end.");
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
														.append("StarterProd_")
														.append("log").append(".txt").toString();

		File file = new File(fullFileName);
		if(file.exists() && !file.isDirectory()) {
			try {
				FileWriter fw = new FileWriter(fullFileName, true);
				fw.write("\n\n" + content);
				fw.close();
			} catch (IOException e) {
				Logger.logError("Failed to write to the Log file while executing StarterProd task - " + e.getMessage());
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
