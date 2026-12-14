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

public class Starter extends BaseAction {
	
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
		
		Logger.logInfo("Starter"," Action Starter START... ");
		
		String id = "";
		int nbRows = 0;
		
		long start, end, timeElapsed = 0;
		
		initCnx();
		
		try {
            String connectionUrl = "jdbc:sqlserver://"+host+":"+port+";databaseName="+instance+";user="+user+";password="+password;
            Connection con = null;
            Statement stmt = null;
            ResultSet rs1, rs2 = null;
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            con = DriverManager.getConnection(connectionUrl);
            String sql1 = "select * from u_starter";
            stmt = con.createStatement();
            rs1 = stmt.executeQuery(sql1);       
            
            //audit table
            String sql2 = "select * from a_u_starter";
            stmt = con.createStatement();
            rs2 = stmt.executeQuery(sql2); 
            
            PropertyList starter = new PropertyList();            
            
            start = new Date().getTime();
            
            while (rs1.next()) {
            	
            	starter.setProperty("sdcid", "Starter");
    			starter.setProperty("keyid1", rs1.getString(1));			
    			starter.setProperty("starterdesc", rs1.getString(2));
    			starter.setProperty("usersequence", rs1.getString(3));
    			starter.setProperty("createdt", new SimpleDateFormat("yyyy-MM-dd hh:mm:ss").format(rs1.getDate(4)));
    			starter.setProperty("createby", rs1.getString(5).toLowerCase());
    			starter.setProperty("createtool", "DataMigration");
    			starter.setProperty("moddt", new SimpleDateFormat("yyyy-MM-dd hh:mm:ss").format(rs1.getDate(7)));
    			starter.setProperty("modby", rs1.getString(8).toLowerCase());
    			starter.setProperty("modtool", "DataMigration");
    			starter.setProperty("auditsequence", rs1.getString(10));
    			starter.setProperty("auditdeferflag", rs1.getString(11));
    			starter.setProperty("tracelogid", rs1.getString(12) != null ? "SHIVA_" + rs1.getString(12) : "");
    			starter.setProperty("notes", rs1.getString(13));
    			starter.setProperty("templateflag", rs1.getString(14));
    			starter.setProperty("status", rs1.getString(15));
    			starter.setProperty("origin", rs1.getString(16));
    			starter.setProperty("ispure", rs1.getString(17));
    			starter.setProperty("refmix", rs1.getString(18));
    			starter.setProperty("creationdate", rs1.getString(19) != null ? new SimpleDateFormat("yyyy-MM-dd hh:mm:ss").format(rs1.getDate(19)) : "");
    			starter.setProperty("activeflag", rs1.getString(20));
    			
    			this.getActionProcessor().processAction("AddSDI","1",starter,true);
    			
                id += ";" + rs1.getString(1);
                
                nbRows++;
    			
            }	
            
            while (rs2.next()) {
            	
            	StringBuilder sqlInsert = new StringBuilder();
        		sqlInsert.append("INSERT INTO A_U_STARTER ");
        		sqlInsert.append("(U_STARTERID, STARTERDESC, USERSEQUENCE, CREATEDT, CREATEBY, CREATETOOL, MODDT, MODBY, MODTOOL, AUDITSEQUENCE, "
        						+ "AUDITDEFERFLAG, TRACELOGID, NOTES, TEMPLATEFLAG, STATUS, ORIGIN, ISPURE, REFMIX, CREATIONDATE, ACTIVEFLAG, AUDITOPFLAG)\n");
        		sqlInsert.append("VALUES (");
        		sqlInsert.append("'" + rs2.getString(1)+"', ");
        		sqlInsert.append("'"+(rs2.getString(2) != null ? rs2.getString(2) : "")+"', ");
        		sqlInsert.append((rs2.getInt(3) != 0 ? rs2.getInt(3) : "''")+", ");
        		sqlInsert.append("TO_DATE('"+new SimpleDateFormat("dd/MM/yyyy").format(rs2.getDate(4))+"', 'dd/mm/yyyy'), ");
        		sqlInsert.append("'"+rs2.getString(5).toLowerCase()+"', ");
        		sqlInsert.append("'DataMigration', ");
        		sqlInsert.append("TO_DATE('"+new SimpleDateFormat("dd/MM/yyyy").format(rs2.getDate(7))+"', 'dd/mm/yyyy'), ");
        		sqlInsert.append("'"+rs2.getString(8).toLowerCase()+"', ");
        		sqlInsert.append("'DataMigration', ");
        		sqlInsert.append(rs2.getInt(10)+", ");
        		sqlInsert.append("'"+(rs2.getString(11) != null ? rs2.getString(11) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(12) != null ? rs2.getString(12) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(13) != null ? rs2.getString(13) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(14) != null ? rs2.getString(14) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(15) != null ? rs2.getString(15) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(16) != null ? rs2.getString(16) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(17) != null ? rs2.getString(17) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(18) != null ? rs2.getString(18) : "")+"', ");
        		sqlInsert.append(rs2.getString(19) != null ? "TO_DATE('"+(new SimpleDateFormat("dd/MM/yyyy").format(rs2.getDate(19)))+"', 'dd/mm/yyyy'), " : "'', ");
        		sqlInsert.append("'"+(rs2.getString(20) != null ? rs2.getString(20) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(21) != null ? rs2.getString(21) : "")+"');");

        		try {
        			//Logger.logInfo("***** sqlInsert.toString(): "+ sqlInsert.toString());
        			generateScriptFile(sqlInsert.toString());
        			//database.executeSQL(sqlInsert.toString());
        		} catch (Exception e) {
                	Logger.logError("Starter", e.getMessage());        	
                }
        		
            }
			
            generateScriptFile("COMMIT;");
            
            end = new Date().getTime();            
            timeElapsed = TimeUnit.MILLISECONDS.toMillis(end - start);
            
			rs1.close();
			rs2.close();
        }
        catch (Exception e) {
        	Logger.logError("Starter", e.getMessage());        	
        }
		
		        
        if (!id.equals("")) {		
        	
        	StringBuilder logContent = new StringBuilder("/*******************/\n");
        	logContent.append(new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date())); 
            logContent.append("\nData migration for 'Starter' SDC\n"); 
            logContent.append("List of added Starter SDI:\n"); 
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
        
        Logger.logInfo("Starter"," Action Starter END.");
        
    }


	/**
	 * @throws SapphireException
	 */
	private void initCnx() throws SapphireException {
		
		Logger.logInfo("Starter", "initCnx() start...");
		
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
		
		Logger.logInfo("Starter", "initCnx() end.");
	}
	
	/**
	 * 
	 * @param content
	 * @throws SapphireException
	 * @throws IOException
	 */
	private void generateScriptFile(String content) throws SapphireException, IOException {

		Logger.logInfo("Method generateScriptFile start");
		
		String logPath = searchPath(true);
		
		String fullFileName = new StringBuilder(logPath).append(File.separatorChar)
														.append("StarterAudit")
														.append(".sql").toString();

		File file = new File(fullFileName);
		if(file.exists() && !file.isDirectory()) {
			try {
				FileWriter fw = new FileWriter(fullFileName, true);
				fw.write("\n\n" + content);
				fw.close();
			} catch (IOException e) {
				Logger.logError("Failed to write to the script file while executing Sample task - " + e.getMessage());
			}
		}
		else {
			FileUtil.writeFileString(new File(fullFileName), content);
		}		
		
		Logger.logInfo("Method generateScriptFile end");
	}
	
	
	/**
	 * 
	 * @param content
	 * @throws IOException
	 * @throws SapphireException 
	 */
	private void generateTaskLog(String content) throws IOException, SapphireException {
		
		String logPath = searchPath(false);
		
		String fullFileName = new StringBuilder(logPath).append(File.separatorChar)
														.append("Starter_")
														.append("log").append(".txt").toString();

		File file = new File(fullFileName);
		if(file.exists() && !file.isDirectory()) {
			try {
				FileWriter fw = new FileWriter(fullFileName, true);
				fw.write("\n\n" + content);
				fw.close();
			} catch (IOException e) {
				Logger.logError("Failed to write to the Log file while executing Starter task - " + e.getMessage());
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
	private String searchPath(boolean audit) throws SapphireException{
		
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
