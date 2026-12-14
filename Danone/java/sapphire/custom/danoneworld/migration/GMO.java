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
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class GMO extends BaseAction {
	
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
		
		Logger.logInfo("GMO"," Action GMO START... ");
		
		String id = "";
		int nbRows = 0;
		
		long start, end, timeElapsed = 0;
		
		initCnx();
		
		try {
            String connectionUrl = "jdbc:sqlserver://"+host+":"+port+";databaseName="+instance+";user="+user+";password="+password;
            Connection con1 = null;
            Statement stmtGMO, stmtGMOPLasmid = null;
            ResultSet rsGMO = null;
            ResultSet rsGMOPLasmid = null;
            
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            con1 = DriverManager.getConnection(connectionUrl);
            
            String sql = "select * from u_gmo";
            stmtGMO = con1.createStatement();
            rsGMO = stmtGMO.executeQuery(sql);            
            
            start = new Date().getTime();
            
            //u_gmou
            while (rsGMO.next()) {
            	
            	PropertyList gMO = new PropertyList();
            	            	
            	gMO.setProperty("sdcid", "GMO");
    			gMO.setProperty("keyid1", rsGMO.getString(1));			
    			gMO.setProperty("overrideautokey", "Y");			
    			gMO.setProperty("gmodesc", rsGMO.getString(2));
    			gMO.setProperty("usersequence", rsGMO.getString(3));
    			gMO.setProperty("createdt", rsGMO.getString(4));
    			gMO.setProperty("createby", rsGMO.getString(5).toLowerCase());
    			gMO.setProperty("createtool", "DataMigration");
    			gMO.setProperty("moddt", rsGMO.getString(7));
    			gMO.setProperty("modby", rsGMO.getString(8).toLowerCase());
    			gMO.setProperty("modtool", "DataMigration");
    			gMO.setProperty("auditsequence", rsGMO.getString(10));
    			gMO.setProperty("auditdeferflag", rsGMO.getString(11));
    			gMO.setProperty("tracelogid", rsGMO.getString(12) != null ? "SHIVA_" + rsGMO.getString(12) : "");
    			gMO.setProperty("notes", rsGMO.getString(13));
    			gMO.setProperty("templateflag", rsGMO.getString(14));
    			gMO.setProperty("strainid", rsGMO.getString(15));
    			gMO.setProperty("mutation", rsGMO.getString(16));
    			gMO.setProperty("creationdate", rsGMO.getString(17));
    			gMO.setProperty("culturecondition", rsGMO.getString(18));
    			gMO.setProperty("creator", rsGMO.getString(20) != null ? rsGMO.getString(20).toLowerCase() : "");
    			gMO.setProperty("activeflag", rsGMO.getString(21) != null ? rsGMO.getString(21) : "");

    			this.getActionProcessor().processAction("AddSDI","1",gMO, true);
    			
    			//update "parent_gmo" field
    			updateImportedGMO(rsGMO.getString(1), rsGMO.getString(19));
    			
    			String sqlGMOPLasmid = "select * from u_gmou_plasmid where u_gmoid = '" + rsGMO.getString(1) + "'";
                stmtGMOPLasmid = con1.createStatement();
                rsGMOPLasmid = stmtGMOPLasmid.executeQuery(sqlGMOPLasmid);
                
                //u_gmou_plasmid
                while (rsGMOPLasmid.next()) {
                	
                	PropertyList gMOPlasmid = new PropertyList();    
                	
        			gMOPlasmid.setProperty("sdcid", "GMO");
        			gMOPlasmid.setProperty("keyid1", rsGMOPLasmid.getString(1));					
        			gMOPlasmid.setProperty("linkid", "PlasmidGMO");
        			gMOPlasmid.setProperty("u_plasmidid", rsGMOPLasmid.getString(2));	
        			gMOPlasmid.setProperty("usersequence", rsGMOPLasmid.getString(3));
        			gMOPlasmid.setProperty("auditsequence", rsGMOPLasmid.getString(4));
        			gMOPlasmid.setProperty("auditdeferflag", rsGMOPLasmid.getString(5));
        			gMOPlasmid.setProperty("createdt", rsGMOPLasmid.getString(6));
        			gMOPlasmid.setProperty("createby", rsGMOPLasmid.getString(7) != null ? rsGMOPLasmid.getString(7).toLowerCase() : "");
        			gMOPlasmid.setProperty("createtool", "DataMigration");
        			gMOPlasmid.setProperty("modby", rsGMOPLasmid.getString(9) != null ? rsGMOPLasmid.getString(9).toLowerCase() : "");
        			gMOPlasmid.setProperty("moddt", rsGMOPLasmid.getString(10));
        			gMOPlasmid.setProperty("modtool", "DataMigration");
        			gMOPlasmid.setProperty("tracelogid", rsGMOPLasmid.getString(12) != null ? "SHIVA_" + rsGMOPLasmid.getString(12) : "");
        			
        			this.getActionProcessor().processAction("AddSDIDetail","1",gMOPlasmid);
                	
                }
                
                id += ";" + rsGMO.getString(1);
                
                nbRows++;
    			
            }
                       
            Logger.logInfo("GMO"," #id: " + id);
            
            end = new Date().getTime();            
            timeElapsed = TimeUnit.MILLISECONDS.toMillis(end - start);
			
			rsGMO.close();
			rsGMOPLasmid.close();
        }
        catch (Exception e) {
        	Logger.logError("GMO", e.getMessage());        	
        }
		
		        
        if (!id.equals("")) {       		
        	
        	StringBuilder logContent = new StringBuilder("/*******************/\n");     
        	logContent.append(new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date()));
            logContent.append("\nData migration for 'GMO' SDC\n"); 
            logContent.append("List of added GMO SDI:\n"); 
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
        
        Logger.logInfo("GMO"," Action GMO END.");
        
    }

	
	/**
	 * 
	 * @param id
	 * @param parent
	 * @throws ActionException 
	 */
	private void updateImportedGMO(String id, String parent) throws ActionException {

		StringBuilder importedSUQuery = new StringBuilder("");
		importedSUQuery.append("select * from u_gmo ")
						.append("where u_gmoid = '")
						.append(id)
						.append("'");

		DataSet dataSetImportedGMO = this.getQueryProcessor().getSqlDataSet(importedSUQuery.toString());   
        
        if (dataSetImportedGMO.getRowCount() > 0) {
        	
        	PropertyList updateGMO = new PropertyList();
        	updateGMO.setProperty("sdcid", "GMO");
        	updateGMO.setProperty("keyid1", id);
        	updateGMO.setProperty("parent_gmo", parent);
        	
        	this.getActionProcessor().processAction("EditSDI","1",updateGMO);
        }
		
	}

	/**
	 * @throws SapphireException
	 */
	private void initCnx() throws SapphireException {
		
		Logger.logInfo("GMO", "initCnx() start...");
		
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
		
		Logger.logInfo("GMO", "initCnx() end.");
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
														.append("GMO_")
														.append("log").append(".txt").toString();

		File file = new File(fullFileName);
		if(file.exists() && !file.isDirectory()) {
			try {
				FileWriter fw = new FileWriter(fullFileName, true);
				fw.write("\n\n" + content);
				fw.close();
			} catch (IOException e) {
				Logger.logError("Failed to write to the Log file while executing GMO task - " + e.getMessage());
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
