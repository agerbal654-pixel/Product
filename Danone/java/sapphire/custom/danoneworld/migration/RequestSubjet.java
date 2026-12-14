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

public class RequestSubjet extends BaseAction {
	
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
		
		Logger.logInfo("RequestSubjet"," Action RequestSubjet START... ");
		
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
            String sql1 = "select * from u_requestsubjet";
            stmt = con.createStatement();
            rs1 = stmt.executeQuery(sql1);       
            
            //audit table
            String sql2 = "select * from a_u_requestsubjet";
            stmt = con.createStatement();
            rs2 = stmt.executeQuery(sql2);  
            
            PropertyList requestSubjet = new PropertyList();           
            
            start = new Date().getTime();
            
            while (rs1.next()) {
            	
            	requestSubjet.setProperty("sdcid", "RequestSubjet");
    			requestSubjet.setProperty("keyid1", rs1.getString(1));			
    			requestSubjet.setProperty("overrideautokey", "Y");		
    			requestSubjet.setProperty("requestsubjetdesc", rs1.getString(2));
    			requestSubjet.setProperty("usersequence", rs1.getString(3));
    			requestSubjet.setProperty("auditsequence", rs1.getString(4));
    			requestSubjet.setProperty("auditdeferflag", rs1.getString(5));
    			requestSubjet.setProperty("tracelogid", rs1.getString(6) != null ? "SHIVA_" + rs1.getString(6) : "");
    			requestSubjet.setProperty("templateflag", rs1.getString(7));
    			requestSubjet.setProperty("notes", rs1.getString(8));  
    			requestSubjet.setProperty("createdt", rs1.getString(9));
    			requestSubjet.setProperty("createby", rs1.getString(10).toLowerCase());
    			requestSubjet.setProperty("createtool", "DataMigration");
    			requestSubjet.setProperty("moddt", rs1.getString(12));
    			requestSubjet.setProperty("modby", rs1.getString(13).toLowerCase());
    			requestSubjet.setProperty("modtool", "DataMigration");
  			  	requestSubjet.setProperty("activeflag", rs1.getString(15));
    			requestSubjet.setProperty("requestid", rs1.getString(16));
    			requestSubjet.setProperty("sampleid", rs1.getString(17));
    			requestSubjet.setProperty("strainid", rs1.getString(18));
    			requestSubjet.setProperty("phageid", rs1.getString(19));
    			requestSubjet.setProperty("gmoid", rs1.getString(20));
    			requestSubjet.setProperty("plasmidid", rs1.getString(21));
    			requestSubjet.setProperty("pcrtargetid", rs1.getString(22));
    			requestSubjet.setProperty("pcrstandardid", rs1.getString(23));
    			requestSubjet.setProperty("studyid", rs1.getString(24));
    			requestSubjet.setProperty("ex_request_subject", rs1.getString(25));
    			requestSubjet.setProperty("attachmentnum", rs1.getString(26));    			

    			this.getActionProcessor().processAction("AddSDI","1",requestSubjet);
    			
                id += ";" + rs1.getString(1);
                
                nbRows++;
    			
            }
            
            while (rs2.next()) {
            	
            	StringBuilder sqlInsert = new StringBuilder();
        		sqlInsert.append("insert into a_u_requestsubjet ");
        		sqlInsert.append("(U_REQUESTSUBJETID, REQUESTSUBJETDESC, USERSEQUENCE, AUDITSEQUENCE, AUDITDEFERFLAG, TRACELOGID, TEMPLATEFLAG, NOTES, CREATEDT, CREATEBY, "
        				+ "CREATETOOL, MODDT, MODBY, MODTOOL, ACTIVEFLAG, REQUESTID, SAMPLEID, STRAINID, PHAGEID, GMOID, PLASMIDID, PCRTARGETID, PCRSTANDARDID, STUDYID, "
        				+ "EX_REQUEST_SUBJECT, ATTACHMENTNUM, AUDITOPFLAG)\n");
        		sqlInsert.append("VALUES (");
        		sqlInsert.append("'"+rs2.getString(1)+"', ");
        		sqlInsert.append("'"+(rs2.getString(2) != null ? rs2.getString(2) : "")+"', ");
           		sqlInsert.append(rs2.getString(3) != null ? rs2.getString(3)+", " : "'', ");  
           		sqlInsert.append(rs2.getString(4) != null ? rs2.getString(4)+", " : "'', ");  
        		sqlInsert.append("'"+(rs2.getString(5) != null ? rs2.getString(5) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(6) != null ? rs2.getString(6) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(7) != null ? rs2.getString(7) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(8) != null ? rs2.getString(8).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append(rs2.getString(9) != null ? "TO_DATE('"+(new SimpleDateFormat("dd/MM/yyyy").format(rs2.getDate(9)))+"', 'dd/mm/yyyy'), " : "'', ");
       			sqlInsert.append(rs2.getString(10) != null ?  "'"+rs2.getString(10).toLowerCase()+"', " : "'', ");  
        		sqlInsert.append("'DataMigration', ");
        		sqlInsert.append(rs2.getString(12) != null ? "TO_DATE('"+(new SimpleDateFormat("dd/MM/yyyy").format(rs2.getDate(12)))+"', 'dd/mm/yyyy'), " : "'', ");
       			sqlInsert.append(rs2.getString(13) != null ?  "'"+rs2.getString(13).toLowerCase()+"', " : "'', ");  
        		sqlInsert.append("'DataMigration', ");
        		sqlInsert.append("'"+(rs2.getString(15) != null ? rs2.getString(15) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(16) != null ? rs2.getString(16) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(17) != null ? rs2.getString(17) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(18) != null ? rs2.getString(18) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(19) != null ? rs2.getString(19) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(20) != null ? rs2.getString(20) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(21) != null ? rs2.getString(21) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(22) != null ? rs2.getString(22) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(23) != null ? rs2.getString(23) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(24) != null ? rs2.getString(24) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(25) != null ? rs2.getString(25) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(26) != null ? rs2.getString(26) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(27) != null ? rs2.getString(27) : "")+"');");

        		try {
        			Logger.logInfo("***** sqlInsert.toString(): "+ sqlInsert.toString());
        			generateScriptFile(sqlInsert.toString());
        		} catch (Exception e) {
                	Logger.logError("RequestSubjet", e.getMessage());        	
                }
        		
            }
            
            generateScriptFile("COMMIT;");
            
            end = new Date().getTime();                        
            timeElapsed = TimeUnit.MILLISECONDS.toMillis(end - start);
			
			rs1.close();
			rs2.close();
        }
        catch (Exception e) {
        	Logger.logError("RequestSubjet", e.getMessage());        	
        }
		
		        
        if (!id.equals("")) { 		
        	
        	StringBuilder logContent = new StringBuilder("/*******************/\n");
        	logContent.append(new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date())); 
            logContent.append("\nData migration for 'RequestSubjet' SDC\n"); 
            logContent.append("List of added RequestSubjet SDI:\n"); 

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
        
        Logger.logInfo("RequestSubjet"," Action RequestSubjet END.");
        
    }


	/**
	 * @throws SapphireException
	 */
	private void initCnx() throws SapphireException {
		
		Logger.logInfo("RequestSubjet", "initCnx() start...");
		
		policyProperties = getConfigurationProcessor().getPolicy(DATA_MIGRATION_POLICY, "datamigration");
				
		PropertyList dataMigrationConnectionInfo = policyProperties.getPropertyList("datamigration_connection_info");

		host = dataMigrationConnectionInfo.getProperty("host");
		port = dataMigrationConnectionInfo.getProperty("port");
		instance = dataMigrationConnectionInfo.getProperty("instance");
		user = dataMigrationConnectionInfo.getProperty("user");
		password = dataMigrationConnectionInfo.getProperty("password");
		
		Logger.logInfo("RequestSubjet", "Cnx info:\n" + "[host: " + host + ", port: " 
				+ port + ", instance: " + instance + ", user: " + user + ", password: " + password + "]");

		if(host==null)	throw new SapphireException("host not found");
		if(port==null)	throw new SapphireException("port not found");
		if(instance==null)	throw new SapphireException("instance not found");
		if(user==null)	throw new SapphireException("user not found");
		if(password==null)	throw new SapphireException("password not found");
		
		Logger.logInfo("RequestSubjet", "initCnx() end.");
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
														.append("RequestSubjetAudit")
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
														.append("RequestSubjet_")
														.append("log").append(".txt").toString();

		File file = new File(fullFileName);
		if(file.exists() && !file.isDirectory()) {
			try {
				FileWriter fw = new FileWriter(fullFileName, true);
				fw.write("\n\n" + content);
				fw.close();
			} catch (IOException e) {
				Logger.logError("Failed to write to the Log file while executing RequestSubjet task - " + e.getMessage());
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
