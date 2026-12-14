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

public class PhysicalStore extends BaseAction {
	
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
		
		Logger.logInfo("PhysicalStore"," Action PhysicalStore START... ");
		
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
            String sql = "select * from s_physicalstore";
            stmt = con.createStatement();
            rs = stmt.executeQuery(sql);                
            
            start = new Date().getTime();
            
            while (rs.next()) {
            	
            	PropertyList physicalStore = new PropertyList();
            	
            	physicalStore.setProperty("sdcid", "PhysicalStore");
    			physicalStore.setProperty("keyid1", "SHIVA_" + rs.getString(1));
            	physicalStore.setProperty("overrideautokey", "Y");
    			physicalStore.setProperty("physicalstoredesc", rs.getString(2));
    			physicalStore.setProperty("storageclass", rs.getString(3));
    			physicalStore.setProperty("storagetype", rs.getString(4));
    			physicalStore.setProperty("shelves", rs.getString(5));
    			physicalStore.setProperty("racks", rs.getString(6));
    			physicalStore.setProperty("boxes", rs.getString(7));
    			physicalStore.setProperty("stores", rs.getString(8));
    			physicalStore.setProperty("auditsequence", rs.getString(9));  
    			physicalStore.setProperty("auditdeferflag", rs.getString(10));
    			physicalStore.setProperty("notes", rs.getString(11));    
    			physicalStore.setProperty("tracelogid", rs.getString(12) != null ? "SHIVA_" + rs.getString(12) : "");    			    					
    			physicalStore.setProperty("usersequence", rs.getString(13));
    			physicalStore.setProperty("createdt", rs.getDate(14).toString());
    			physicalStore.setProperty("createby", rs.getString(15).toLowerCase());
    			physicalStore.setProperty("createtool", "DataMigration");
    			physicalStore.setProperty("moddt", rs.getDate(17).toString());
    			physicalStore.setProperty("modby", rs.getString(18).toLowerCase());
    			physicalStore.setProperty("modtool", "DataMigration");    	
    			physicalStore.setProperty("templateflag", rs.getString(20));
    			physicalStore.setProperty("departmentid", "S-FRNL-SHIVA");
    			physicalStore.setProperty("manufacturer", rs.getString(22));
    			physicalStore.setProperty("roomlocation", rs.getString(23));
    			physicalStore.setProperty("physicalstorestatus", rs.getString(24));
    			physicalStore.setProperty("freezername", rs.getString(25));
    			physicalStore.setProperty("activeflag", rs.getString(26));
    			physicalStore.setProperty("glpflag", rs.getString(27));
    			physicalStore.setProperty("serialnumber", rs.getString(28));

    			this.getActionProcessor().processAction("AddSDI","1",physicalStore);
    			
                id += ";" + rs.getString(1);
                
                nbRows++;
    			
            }
            
            end = new Date().getTime();            
            timeElapsed = TimeUnit.MILLISECONDS.toMillis(end - start);
			
			rs.close();
        }
        catch (Exception e) {
        	Logger.logError("PhysicalStore", e.getMessage());        	
        }
		
		StringBuilder physicalStoreQuery = new StringBuilder("");
		physicalStoreQuery.append("select * from s_physicalstore ");

		DataSet dataSetPhysicalStore = this.getQueryProcessor().getSqlDataSet(physicalStoreQuery.toString());   
        
        if (dataSetPhysicalStore.getRowCount() > 0) {       		
        	
        	StringBuilder logContent = new StringBuilder("/*******************/\n");  
        	logContent.append(new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date())); 
            logContent.append("\nData migration for 'PhysicalStore' SDC\n"); 
            logContent.append("List of added PhysicalStore SDI:\n"); 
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
        
        Logger.logInfo("PhysicalStore"," Action PhysicalStore END.");
        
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
														.append("PhysicalStore_")
														.append("log").append(".txt").toString();

		File file = new File(fullFileName);
		if(file.exists() && !file.isDirectory()) {
			try {
				FileWriter fw = new FileWriter(fullFileName, true);
				fw.write("\n\n" + content);
				fw.close();
			} catch (IOException e) {
				Logger.logError("Failed to write to the Log file while executing PhysicalStore task - " + e.getMessage());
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
