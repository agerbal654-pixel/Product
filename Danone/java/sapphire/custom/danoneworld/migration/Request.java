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
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class Request extends BaseAction {
	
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
		
		Logger.logInfo("Request"," Action Request START... ");
		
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
            
            //table s_request
            String sql = "select * from s_request order by s_requestid asc";
            stmt = con.createStatement();
            rs1 = stmt.executeQuery(sql);              
            
            //audit table a_s_request
            String sql2 = "select * from a_s_request order by s_requestid asc";
            stmt = con.createStatement();
            rs2 = stmt.executeQuery(sql2);  
            
            String actionName = "";
            ActionBlock actionBlock = new ActionBlock();
            
            start = new Date().getTime();
            
            while (rs1.next()) {
            	
            	actionName = (new StringBuilder("addRequest").append("_").append(nbRows)).toString();
        		
        		actionBlock.setAction(actionName, "AddSDI", "1");
        		actionBlock.setActionProperty(actionName, "sdcid", "Request");
        		actionBlock.setActionProperty(actionName, "keyid1", rs1.getString(15));        		
        		actionBlock.setActionProperty(actionName, "overrideautokey", "Y");
        		actionBlock.setActionProperty(actionName, "u_localtime", new SimpleDateFormat("yyyyMMdd").format(new Date()));
        		actionBlock.setActionProperty(actionName, "createdt", rs1.getString(1));
        		actionBlock.setActionProperty(actionName, "requestdt", rs1.getString(2));
        		actionBlock.setActionProperty(actionName, "createby", rs1.getString(4).toLowerCase());
        		actionBlock.setActionProperty(actionName, "createtool", "DataMigration");
        		actionBlock.setActionProperty(actionName, "moddt", rs1.getString(7));
        		actionBlock.setActionProperty(actionName, "modby", rs1.getString(9).toLowerCase());
        		actionBlock.setActionProperty(actionName, "modtool", "DataMigration");
        		actionBlock.setActionProperty(actionName, "auditdeferflag", rs1.getString(13));
        		actionBlock.setActionProperty(actionName, "notes", rs1.getString(14));
        		actionBlock.setActionProperty(actionName, "auditsequence", rs1.getString(16));
        		actionBlock.setActionProperty(actionName, "tracelogid", rs1.getString(18) != null ? "SHIVA_" + rs1.getString(18) : "");
        		actionBlock.setActionProperty(actionName, "requestdesc", rs1.getString(12));
        		actionBlock.setActionProperty(actionName, "templateflag", rs1.getString(32));
        		actionBlock.setActionProperty(actionName, "activeflag", rs1.getString(34));        		
        		actionBlock.setActionProperty(actionName, "u_type", rs1.getString(35));
        		actionBlock.setActionProperty(actionName, "u_status", rs1.getString(36));
        		actionBlock.setActionProperty(actionName, "u_date", rs1.getString(37));
        		actionBlock.setActionProperty(actionName, "u_requestor", rs1.getString(38));
        		actionBlock.setActionProperty(actionName, "u_requester_contact",rs1.getString(39) != null ? rs1.getString(39).toLowerCase() : rs1.getString(39));        		
        		actionBlock.setActionProperty(actionName, "u_service", rs1.getString(40));
        		actionBlock.setActionProperty(actionName, "u_recipient_name", rs1.getString(41));
        		actionBlock.setActionProperty(actionName, "u_recipient_site", rs1.getString(42));
        		actionBlock.setActionProperty(actionName, "u_recipient_address", rs1.getString(43));
        		actionBlock.setActionProperty(actionName, "u_recipient_tel", rs1.getString(44));
        		actionBlock.setActionProperty(actionName, "u_recipient_fax", rs1.getString(45));
        		actionBlock.setActionProperty(actionName, "projectid", rs1.getString(46));
        		actionBlock.setActionProperty(actionName, "u_request_propose", rs1.getString(47));
        		actionBlock.setActionProperty(actionName, "u_mta", rs1.getString(48));
        		actionBlock.setActionProperty(actionName, "u_contract_number", rs1.getString(49));
        		actionBlock.setActionProperty(actionName, "u_purity_level", rs1.getString(50));
        		actionBlock.setActionProperty(actionName, "u_nb_samples_requested", rs1.getString(51));
        		actionBlock.setActionProperty(actionName, "u_customer_name", rs1.getString(52));
        		actionBlock.setActionProperty(actionName, "u_internal_external", rs1.getString(53));
        		actionBlock.setActionProperty(actionName, "u_po_number", rs1.getString(54));
        		actionBlock.setActionProperty(actionName, "u_completed_date", rs1.getString(56));
        		actionBlock.setActionProperty(actionName, "u_released_date", rs1.getString(57));
        		actionBlock.setActionProperty(actionName, "u_released_by", rs1.getString(58) != null ? rs1.getString(58).toLowerCase() : rs1.getString(58));
        		actionBlock.setActionProperty(actionName, "u_cancelled_date", rs1.getString(59));
        		actionBlock.setActionProperty(actionName, "u_cancelled_reason", rs1.getString(60));
        		actionBlock.setActionProperty(actionName, "u_cancelled_by", rs1.getString(61) != null ? rs1.getString(61).toLowerCase() : rs1.getString(61));
        		actionBlock.setActionProperty(actionName, "u_method", rs1.getString(62));
        		actionBlock.setActionProperty(actionName, "u_sequence_length", rs1.getString(64));
        		actionBlock.setActionProperty(actionName, "u_ext_reference", rs1.getString(66));        		
        		actionBlock.setActionProperty(actionName, "securitydepartment", "S-FRNL-SHIVA");
        		actionBlock.setActionProperty(actionName, "securityuser", rs1.getString(4).toLowerCase());        		
    			
                id += ";" + rs1.getString(15);
                
                nbRows++;
    			
            }
            
            if(actionBlock.getActionCount() > 0) {
     			Logger.logInfo("Request","********CUSTOM INFO START process AddSDI for SDC Request");   
     			this.getActionProcessor().processActionBlock(actionBlock);
     			Logger.logInfo("Request","********CUSTOM INFO END process AddSDI for SDC Request");
     		}
            
        	Logger.logInfo("Update Audit table");
        	
            while (rs2.next()) {            	
            	            	
            	StringBuilder sqlInsert = new StringBuilder();
        		sqlInsert.append("insert into a_s_request ");
        		sqlInsert.append("(CREATEDT, PURPOSE, REQUESTDT, CREATEBY, CREATETOOL, MODDT, REQUESTSTATUS, MODBY, MODTOOL, REQUESTDESC, AUDITDEFERFLAG, "
        				+ "NOTES, S_REQUESTID, AUDITSEQUENCE, TRACELOGID, TEMPLATEFLAG, ACTIVEFLAG, U_TYPE, U_STATUS, U_DATE, U_REQUESTOR, "
        				+ "U_REQUESTER_CONTACT, U_SERVICE, U_RECIPIENT_NAME, U_RECIPIENT_SITE, U_RECIPIENT_ADDRESS, U_RECIPIENT_TEL, "
        				+ "U_RECIPIENT_FAX, PROJECTID, U_REQUEST_PROPOSE, U_MTA, U_CONTRACT_NUMBER, U_PURITY_LEVEL, U_NB_SAMPLES_REQUESTED, "
        				+ "U_CUSTOMER_NAME, U_INTERNAL_EXTERNAL, U_PO_NUMBER, U_COMPLETED_DATE, U_RELEASED_DATE, U_RELEASED_BY, "
        				+ "U_CANCELLED_DATE, U_CANCELLED_REASON, U_CANCELLED_BY, U_METHOD, U_SEQUENCE_LENGTH, U_EXT_REFERENCE, "
        				+ "SECURITYDEPARTMENT, SECURITYUSER)\n");
        		sqlInsert.append("VALUES (");
        		sqlInsert.append(rs2.getString(1) != null ? "TO_DATE('"+(new SimpleDateFormat("dd/MM/yyyy").format(rs2.getDate(1)))+"', 'dd/mm/yyyy'), " : "'', ");
        		sqlInsert.append("'"+(rs2.getString(2) != null ? rs2.getString(2) : "")+"', ");
        		sqlInsert.append(rs2.getString(3) != null ? "TO_DATE('"+(new SimpleDateFormat("dd/MM/yyyy").format(rs2.getDate(3)))+"', 'dd/mm/yyyy'), " : "'', ");
       			sqlInsert.append(rs2.getString(4) != null ?  "'"+rs2.getString(4).toLowerCase()+"', " : "'', ");  
       			sqlInsert.append("'DataMigration', ");
        		sqlInsert.append(rs2.getString(7) != null ? "TO_DATE('"+(new SimpleDateFormat("dd/MM/yyyy").format(rs2.getDate(7)))+"', 'dd/mm/yyyy'), " : "'', ");
        		sqlInsert.append("'"+(rs2.getString(8) != null ? rs2.getString(8) : "")+"', ");
       			sqlInsert.append(rs2.getString(9) != null ?  "'"+rs2.getString(9).toLowerCase()+"', " : "'', ");  
        		sqlInsert.append("'DataMigration', ");
        		sqlInsert.append("'"+(rs2.getString(12) != null ? rs2.getString(12) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(13) != null ? rs2.getString(13) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(14) != null ? rs2.getString(14).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'").replace(":","'||chr(58)||'").replace(";","'||chr(59)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(15) != null ? rs2.getString(15) : "")+"', ");
        		sqlInsert.append((rs2.getString(16) != null ? rs2.getString(16) : "''")+", ");
        		sqlInsert.append("'"+(rs2.getString(18) != null ? rs2.getString(18) : "")+"', ");        		        		        		
        		sqlInsert.append("'"+(rs2.getString(32) != null ? rs2.getString(32) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(34) != null ? rs2.getString(34) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(35) != null ? rs2.getString(35) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(36) != null ? rs2.getString(36) : "")+"', ");
        		sqlInsert.append(rs2.getString(37) != null ? "TO_DATE('"+(new SimpleDateFormat("dd/MM/yyyy").format(rs2.getDate(37)))+"', 'dd/mm/yyyy'), " : "'', ");
        		sqlInsert.append("'"+(rs2.getString(38) != null ? rs2.getString(38) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(39) != null ? rs2.getString(39).toLowerCase() : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(40) != null ? rs2.getString(40).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'").replace(":","'||chr(58)||'").replace(";","'||chr(59)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(41) != null ? rs2.getString(41).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'").replace(":","'||chr(58)||'").replace(";","'||chr(59)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(42) != null ? rs2.getString(42) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(43) != null ? rs2.getString(43).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'").replace(":","'||chr(58)||'").replace(";","'||chr(59)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(44) != null ? rs2.getString(44) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(45) != null ? rs2.getString(45) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(46) != null ? rs2.getString(46) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(47) != null ? rs2.getString(47).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'").replace(":","'||chr(58)||'").replace(";","'||chr(59)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(48) != null ? rs2.getString(48) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(49) != null ? rs2.getString(49) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(50) != null ? rs2.getString(50) : "")+"', ");
        		sqlInsert.append((rs2.getString(51) != null ? rs2.getString(51) : "''")+", ");
        		sqlInsert.append("'"+(rs2.getString(52) != null ? rs2.getString(52) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(53) != null ? rs2.getString(53) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(54) != null ? rs2.getString(54) : "")+"', ");
        		sqlInsert.append(rs2.getString(56) != null ? "TO_DATE('"+(new SimpleDateFormat("dd/MM/yyyy").format(rs2.getDate(56)))+"', 'dd/mm/yyyy'), " : "'', ");
        		sqlInsert.append(rs2.getString(57) != null ? "TO_DATE('"+(new SimpleDateFormat("dd/MM/yyyy").format(rs2.getDate(57)))+"', 'dd/mm/yyyy'), " : "'', ");
        		sqlInsert.append("'"+(rs2.getString(58) != null ? rs2.getString(58).toLowerCase() : "")+"', ");
        		sqlInsert.append(rs2.getString(59) != null ? "TO_DATE('"+(new SimpleDateFormat("dd/MM/yyyy").format(rs2.getDate(59)))+"', 'dd/mm/yyyy'), " : "'', ");
        		sqlInsert.append("'"+(rs2.getString(60) != null ? rs2.getString(60) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(61) != null ? rs2.getString(61).toLowerCase() : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(62) != null ? rs2.getString(62) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(64) != null ? rs2.getString(64) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(67) != null ? rs2.getString(67) : "")+"', ");
        		sqlInsert.append("'S-FRNL-SHIVA', ");
       			sqlInsert.append(rs2.getString(4) != null ?  "'"+rs2.getString(4).toLowerCase()+"'); " : "''); ");  
       			Logger.logInfo("sqlInsert = " + sqlInsert.toString());

        		try {
        			Logger.logInfo("***** sqlInsert.toString(): "+ sqlInsert.toString());
        			generateScriptFile(sqlInsert.toString());
        		} catch (Exception e) {
                	Logger.logError("Request", e.toString());        	
                }
        		
            }
            
            generateScriptFile("COMMIT;");
            
            end = new Date().getTime();            
            timeElapsed = TimeUnit.MILLISECONDS.toMillis(end - start);
			
			rs1.close();
			rs2.close();
        }
        catch (Exception e) {
        	Logger.logError("Request", e.toString());        	        	
        }
		
		StringBuilder requestQuery = new StringBuilder("");
		requestQuery.append("select * from s_request\n")
						.append("order by 1 " );

		DataSet dataSetRequest = this.getQueryProcessor().getSqlDataSet(requestQuery.toString());
        
        if (dataSetRequest.getRowCount() > 0) {       		
        	
        	StringBuilder logContent = new StringBuilder("/*******************/\n");      
        	logContent.append(new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date())); 
            logContent.append("\nData migration for 'Request' SDC\n"); 
            logContent.append("List of added Request SDI:\n"); 
            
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
        
        Logger.logInfo("Request"," Action Request END.");
        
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
	 * @throws SapphireException
	 * @throws IOException
	 */
	private void generateScriptFile(String content) throws SapphireException, IOException {

		Logger.logInfo("Method generateScriptFile start");
		
		String logPath = searchPath(true);
		
		String fullFileName = new StringBuilder(logPath).append(File.separatorChar)
														.append("RequestAudit")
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
														.append("Request_")
														.append("log").append(".txt").toString();

		File file = new File(fullFileName);
		if(file.exists() && !file.isDirectory()) {
			try {
				FileWriter fw = new FileWriter(fullFileName, true);
				fw.write("\n\n" + content);
				fw.close();
			} catch (IOException e) {
				Logger.logError("Failed to write to the Log file while executing Request task - " + e.getMessage());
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
