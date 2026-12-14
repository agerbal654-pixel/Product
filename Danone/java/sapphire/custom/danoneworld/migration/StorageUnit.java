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
import sapphire.accessor.ActionException;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class StorageUnit extends BaseAction {
	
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
		
		Logger.logInfo("StorageUnit"," Action StorageUnit START... ");
		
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
            
            String sql = "select * from storageunit";
            
            stmt = con.createStatement();
            rs = stmt.executeQuery(sql);                
            
            String actionName = "";            
            
            start = new Date().getTime();
            
			while (rs.next()) {            			

				//User Department
                PropertyList plStorageUnit = new PropertyList();  
                
                //departmentsysuser
                plStorageUnit.setProperty("sdcid", "StorageUnitSDC");
                plStorageUnit.setProperty("keyid1", "SHIVA_" + rs.getString(1));			
                plStorageUnit.setProperty("overrideautokey", "Y");			
                plStorageUnit.setProperty("storageunitdesc", rs.getString(3));			
                plStorageUnit.setProperty("storageenvid", rs.getString(5));			
                plStorageUnit.setProperty("storageunittype", rs.getString(6));			
                plStorageUnit.setProperty("storageunitlabel", rs.getString(7));			
                plStorageUnit.setProperty("trackitemallowedflag", rs.getString(8));			
                plStorageUnit.setProperty("spaceavailflag", rs.getString(9));			
                plStorageUnit.setProperty("moveableflag", rs.getString(10));			
                plStorageUnit.setProperty("lastmoveddt", rs.getString(11));			
                plStorageUnit.setProperty("linksdcid", rs.getString(12));			
                plStorageUnit.setProperty("linkkeyid1", rs.getString(13) != null ? "SHIVA_" + rs.getString(13) : "");			
                plStorageUnit.setProperty("templateflag", rs.getString(21));			
                plStorageUnit.setProperty("createdt", rs.getString(22));			
                plStorageUnit.setProperty("createby", rs.getString(23).toLowerCase());			
                plStorageUnit.setProperty("createtool", "DataMigration");			
                plStorageUnit.setProperty("moddt", rs.getString(25));			
                plStorageUnit.setProperty("modby", rs.getString(26).toLowerCase());			
                plStorageUnit.setProperty("modtool", "DataMigration");			
                plStorageUnit.setProperty("labelpath", rs.getString(28));			
                plStorageUnit.setProperty("storageunitsize", rs.getString(29));			
                plStorageUnit.setProperty("maxtiallowed", rs.getString(30));			
                plStorageUnit.setProperty("storageunitindex", rs.getString(31));			
                plStorageUnit.setProperty("generatedlabel", rs.getString(32));			
                plStorageUnit.setProperty("propertytreeid", rs.getString(33));			
                plStorageUnit.setProperty("valuetree", rs.getString(34));			
                plStorageUnit.setProperty("freezethawcandidateflag", rs.getString(35));			
                plStorageUnit.setProperty("activeflag", rs.getString(36));			
                plStorageUnit.setProperty("ancestorid", (rs.getString(2) != null ? "SHIVA_" + rs.getString(2) : ""));			
                plStorageUnit.setProperty("parentid", (rs.getString(4) != null ? "SHIVA_" + rs.getString(4) : ""));			
				   			    					    
				this.getActionProcessor().processAction("AddSDI", "1", plStorageUnit, true);
				Logger.logDebug( this.getClass().getSimpleName(), "StorageUnit Added");
				
                id += ";" + rs.getString(1);
                
                nbRows++;	
            }
                                   
            end = new Date().getTime();            
            timeElapsed = TimeUnit.MILLISECONDS.toMillis(end - start);
		
			rs.close();
        }
        catch (Exception e) {
        	Logger.logError("StorageUnit", e.toString()); 
        	throw new SapphireException(e.toString());
        }
		
        
		if (!id.equals("")) {       	
        	
        	StringBuilder logContent = new StringBuilder("/*******************/\n");   
        	logContent.append(new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date()));
            logContent.append("\nData migration for 'StorageUnitSDC' SDC\n"); 
            logContent.append("List of added StorageUnitSDC SDI:\n"); 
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
        
        Logger.logInfo("StorageUnit"," Action StorageUnit END.");
        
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
														.append("StorageUnit_")
														.append("log").append(".txt").toString();

		File file = new File(fullFileName);
		if(file.exists() && !file.isDirectory()) {
			try {
				FileWriter fw = new FileWriter(fullFileName, true);
				fw.write("\n\n" + content);
				fw.close();
			} catch (IOException e) {
				Logger.logError("Failed to write to the Log file while executing StorageUnit task - " + e.getMessage());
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
