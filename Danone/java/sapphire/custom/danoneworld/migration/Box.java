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
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class Box extends BaseAction {
	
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
		
		Logger.logInfo("Box"," Action Box START... ");
		String sBoxID = actionProps.getProperty("boxid");

		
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
            
            //table s_box
            String sql1 = "select * from s_box";
    		if (sBoxID != null && !sBoxID.trim().isEmpty())
    			sql1 += " where s_boxid in ('" + sBoxID.replace(";", "','") + "')";
            stmt = con.createStatement();
            rs1 = stmt.executeQuery(sql1);   
            
            //audit table a_s_box
            String sql2 = "select * from a_s_box";
    		if (sBoxID != null && !sBoxID.trim().isEmpty())
    			sql2 += " where s_boxid in ('" + sBoxID.replace(";", "','") + "')";
            stmt = con.createStatement();
            rs2 = stmt.executeQuery(sql2); 
            
            String actionName = "";            
            
            start = new Date().getTime();
            
            while (rs1.next()) {
            	            	
				ActionBlock actionBlock = new ActionBlock();
            	
            	actionName = (new StringBuilder("addBox").append("_").append(nbRows)).toString();
        		
        		actionBlock.setAction(actionName, "AddSDI", "1");
        		actionBlock.setActionProperty(actionName, "sdcid", "LV_Box");
        		actionBlock.setActionProperty(actionName, "keyid1", "SHIVA_" + rs1.getString(1));
        		actionBlock.setActionProperty(actionName, "overrideautokey", "Y");
        		actionBlock.setActionProperty(actionName, "boxdesc", rs1.getString(2));
        		actionBlock.setActionProperty(actionName, "boxtype", rs1.getString(3));
        		actionBlock.setActionProperty(actionName, "boxstatus", rs1.getString(4));
        		actionBlock.setActionProperty(actionName, "sampletypeid", rs1.getString(5));
        		actionBlock.setActionProperty(actionName, "sstudyid", rs1.getString(6));
        		actionBlock.setActionProperty(actionName, "activeflag", rs1.getString(7));
        		actionBlock.setActionProperty(actionName, "usersequence", rs1.getString(8));
        		actionBlock.setActionProperty(actionName, "notes", rs1.getString(9));    
        		actionBlock.setActionProperty(actionName, "auditsequence", rs1.getString(10));  
        		actionBlock.setActionProperty(actionName, "auditdeferflag", rs1.getString(11));    			    					
        		actionBlock.setActionProperty(actionName, "tracelogid", rs1.getString(12) != null ? "SHIVA_" + rs1.getString(12) : "");    			    					
        		actionBlock.setActionProperty(actionName, "templateflag", rs1.getString(13));
        		actionBlock.setActionProperty(actionName, "createdt", rs1.getString(14));
        		actionBlock.setActionProperty(actionName, "createby", rs1.getString(15).toLowerCase());
        		actionBlock.setActionProperty(actionName, "createtool", "DataMigration");
        		actionBlock.setActionProperty(actionName, "moddt", rs1.getString(17));
        		actionBlock.setActionProperty(actionName, "modby", rs1.getString(18).toLowerCase());
        		actionBlock.setActionProperty(actionName, "modtool", "DataMigration");  
    			
        		Logger.logInfo("START process AddSDI for SDC LV_Box","Box ID: " + rs1.getString(1));
     			this.getActionProcessor().processActionBlock(actionBlock, true);
     			Logger.logInfo("END process AddSDI for SDC LV_Box","Box ID: " + rs1.getString(1));
     			
                id += ";" + rs1.getString(1);
                
                nbRows++;
	                
            }
            
            //audit
            while (rs2.next()) {
            	
            	StringBuilder sqlInsert = new StringBuilder();
        		sqlInsert.append("INSERT INTO A_S_BOX ");
        		sqlInsert.append("(S_BOXID, BOXDESC, BOXTYPE, BOXSTATUS, SAMPLETYPEID, SSTUDYID, ACTIVEFLAG, USERSEQUENCE, NOTES, "
        						+ "AUDITSEQUENCE, AUDITDEFERFLAG, TRACELOGID, TEMPLATEFLAG, CREATEDT, CREATEBY, CREATETOOL, MODDT, MODBY, MODTOOL, AUDITOPFLAG)\n");
        		sqlInsert.append("VALUES (");
        		sqlInsert.append("'SHIVA_" + rs2.getString(1)+"', ");
        		sqlInsert.append("'"+(rs2.getString(2) != null ? rs2.getString(2).replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(3) != null ? rs2.getString(3) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(4) != null ? rs2.getString(4) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(5) != null ? rs2.getString(5) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(6) != null ? rs2.getString(6) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(7) != null ? rs2.getString(7) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(8) != null ? rs2.getString(8) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(9) != null ? rs2.getString(9) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(10) != null ? rs2.getString(10) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(11) != null ? rs2.getString(11) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(12) != null ? rs2.getString(12) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(13) != null ? rs2.getString(13) : "")+"', ");
           		sqlInsert.append("TO_DATE('"+new SimpleDateFormat("dd/MM/yyyy").format(rs2.getDate(14)) + "', 'dd/mm/yyyy'), ");
        		sqlInsert.append("'"+rs2.getString(15).toLowerCase()+"', ");
        		sqlInsert.append("'DataMigration', ");
           		sqlInsert.append("TO_DATE('"+new SimpleDateFormat("dd/MM/yyyy").format(rs2.getDate(17)) + "','dd/mm/yyyy'), ");
        		sqlInsert.append("'"+rs2.getString(18).toLowerCase()+"', ");
        		sqlInsert.append("'DataMigration', ");
        		sqlInsert.append("'"+rs2.getString(20)+"'); ");

        		try {
        			Logger.logInfo("***** sqlInsert.toString(): "+ sqlInsert.toString());
        			generateScriptFile(sqlInsert.toString());
        		} catch (Exception e) {
                	Logger.logError("Box", e.toString());        	
                }
        		
            }
            
            generateScriptFile("COMMIT;");
            
            end = new Date().getTime();            
            timeElapsed = TimeUnit.MILLISECONDS.toMillis(end - start);
			
			rs1.close();
			rs2.close();
        }
        catch (Exception e) {
        	Logger.logError("Box", e.toString());   
        	throw new SapphireException(e.toString());
        }
        
		if (!id.equals("")) {       		
        	
        	StringBuilder logContent = new StringBuilder("/*******************/\n");  
        	logContent.append(new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date())); 
            logContent.append("\nData migration for 'LV_Box' SDC\n"); 
            logContent.append("List of added LV_Box SDI:\n"); 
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
        
        Logger.logInfo("Box"," Action Box END.");
        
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
		
		String logPath = searchPath(false);
		
		String fullFileName = new StringBuilder(logPath).append(File.separatorChar)
														.append("Box_")
														.append("log").append(".txt").toString();

		File file = new File(fullFileName);
		if(file.exists() && !file.isDirectory()) {
			try {
				FileWriter fw = new FileWriter(fullFileName, true);
				fw.write("\n\n" + content);
				fw.close();
			} catch (IOException e) {
				Logger.logError("Failed to write to the Log file while executing Box task - " + e.getMessage());
			}
		}
		else {
			FileUtil.writeFileString(new File(fullFileName), content);
		}
		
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
														.append("BoxAudit")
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
