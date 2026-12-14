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

import com.labvantage.sapphire.services.ConfigService;
import com.labvantage.sapphire.services.ServiceException;

public class UserWithoutDept extends BaseAction {
	
	private String host ;
	private String port;
	private String instance;
	private String user;
	private String password;
	
	Connection sqlServerConnection;
	
	private static final String DATA_MIGRATION_POLICY = "DataMigration";
	private static String DEFAULT_PASSWORD = "Danone01";
	
	PropertyList policyProperties = new PropertyList();
	
    /**
     * @param actionProps
     * @throws SapphireException
     */
    
	public void processAction(PropertyList actionProps) throws SapphireException {
		
		Logger.logInfo("User"," Action User START... ");
		
		String id = "";
		int nbRows = 0;
		
		long start, end, timeElapsed = 0;
		
		initCnx();
		
		try {
	            String connectionUrl = "jdbc:sqlserver://"+host+":"+port+";databaseName="+instance+";user="+user+";password="+password;
	            Connection con = null;
	            Statement stmt = null;
	            ResultSet rsUser = null;
	            
                Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
                con = DriverManager.getConnection(connectionUrl);
                
                String sqlUser = "select * from sysuser";
                stmt = con.createStatement();
                rsUser = stmt.executeQuery(sqlUser);                      		
                
                start = new Date().getTime();
                
                String sDefaultPassword = getDefaultUserPassword();
                
                while (rsUser.next()) {
                	
                	StringBuilder existedUserQuery = new StringBuilder("select * from sysuser ");
                	
                	//User
                    PropertyList user = new PropertyList();
                    
                	//sysuser
                	user.setProperty("sdcid", "User");
        			user.setProperty("keyid1", rsUser.getString(1).toLowerCase());			
        			user.setProperty("password", sDefaultPassword);
        			user.setProperty("sysuserdesc", rsUser.getString(3));
        			user.setProperty("passwordexpirydt", rsUser.getString(4));
        			user.setProperty("biometricregister", rsUser.getString(5));
        			user.setProperty("lastsetuserdt", rsUser.getString(6));
        			user.setProperty("lastclearuserdt", rsUser.getString(7));
        			user.setProperty("lastdeviceid", rsUser.getString(8));
        			user.setProperty("nameduserflag", rsUser.getString(9));
        			user.setProperty("usersequence", rsUser.getString(10));
        			user.setProperty("notes", rsUser.getString(11));
        			user.setProperty("auditsequence", rsUser.getString(12));
        			user.setProperty("auditdeferflag", rsUser.getString(13));
        			user.setProperty("tracelogid", rsUser.getString(14));
        			user.setProperty("templateflag", rsUser.getString(15));
        			user.setProperty("createdt", rsUser.getString(16));
        			user.setProperty("createby", rsUser.getString(17).toLowerCase());
        			user.setProperty("createtool", "DataMigration");
        			user.setProperty("moddt", rsUser.getString(19));
        			user.setProperty("modby", rsUser.getString(20).toLowerCase());
        			user.setProperty("modtool", "DataMigration");
        			user.setProperty("totalattempts", rsUser.getString(22));
        			user.setProperty("failedattempts", rsUser.getString(23));
        			user.setProperty("disabledflag", rsUser.getString(24));
        			user.setProperty("disabledreason", rsUser.getString(25));
        			user.setProperty("changepasswordflag", rsUser.getString(26));
        			user.setProperty("email", rsUser.getString(27));
        			user.setProperty("localeid", rsUser.getString(28));
        			user.setProperty("timezone", rsUser.getString(29));
        			user.setProperty("glpflag", rsUser.getString(30));
        			user.setProperty("phone", rsUser.getString(31));
        			user.setProperty("defaultdepartment", "S-FRNL-SHIVA");
        			user.setProperty("languageid", rsUser.getString(33));
        			user.setProperty("initials", rsUser.getString(34));
        			user.setProperty("casesensitivepasswordflag", rsUser.getString(35));
        			user.setProperty("defaultjobtype", rsUser.getString(36));
        			user.setProperty("lastjobtype", rsUser.getString(37));
        			user.setProperty("activeflag", rsUser.getString(38));
        			user.setProperty("securitytypeflag", rsUser.getString(39));
        			user.setProperty("basedepartment", "S-FRNL-SHIVA");
        			user.setProperty("authenticationtypeflag", rsUser.getString(41));
        			user.setProperty("logonname", rsUser.getString(42));
        			user.setProperty("backgroundjobtype", rsUser.getString(43));
        			
        			existedUserQuery.append("where upper(sysuserid) = upper('");
        			existedUserQuery.append(rsUser.getString(1));
        			existedUserQuery.append("')");
        			
        			DataSet dataSetExistedUser = this.getQueryProcessor().getSqlDataSet(existedUserQuery.toString());   
        			Logger.logDebug( this.getClass().getSimpleName(), "dataSetExistedUser:"+dataSetExistedUser.getRowCount() );
        			if (dataSetExistedUser.getRowCount() == 0) {
        				this.getActionProcessor().processAction("AddSDI","1",user);	
        				Logger.logDebug( this.getClass().getSimpleName(), "User Added");
        				
        				//User roles
                        PropertyList userRole = new PropertyList();
                        
        				//sysuserrole
        				userRole.setProperty("sdcid", "User");
            			userRole.setProperty("keyid1", rsUser.getString(1).toLowerCase());			
            			userRole.setProperty("linkid", "user roles");			
            			userRole.setProperty("roleid", "DanoneStrains");
            			userRole.setProperty("auditsequence", "");
            			userRole.setProperty("auditdeferflag", "");
            			userRole.setProperty("createdt", rsUser.getString(16));
            			userRole.setProperty("createby", rsUser.getString(17).toLowerCase());
            			userRole.setProperty("createtool", "DataMigration");
            			userRole.setProperty("moddt", rsUser.getString(19));
            			userRole.setProperty("modby", rsUser.getString(20).toLowerCase());
            			userRole.setProperty("modtool", "DataMigration");
            			userRole.setProperty("tracelogid", "");
        				this.getActionProcessor().processAction("AddSDIDetail","1",userRole);
        				Logger.logDebug( this.getClass().getSimpleName(), "Role Added");
        				id += ";" + rsUser.getString(1);
                        
                        nbRows++;
                        
        	            ResultSet rsUserRole = null;
        	            Statement stmtRole = null;
                        
                        String sqlUserRole = "select * from sysuserrole where sysuserid = '"+ rsUser.getString(1).toLowerCase() + "'";
                        stmtRole = con.createStatement();
                        rsUserRole = stmtRole.executeQuery(sqlUserRole);                      		
                        
                        while (rsUserRole.next()) {
            				//User role
                            PropertyList userRole2 = new PropertyList();
                            
            				//sysuserrole
            				userRole2.setProperty("sdcid", "User");
                			userRole2.setProperty("keyid1", rsUserRole.getString(1).toLowerCase());			
                			userRole2.setProperty("linkid", "user roles");			
                			userRole2.setProperty("roleid", rsUserRole.getString(2));
                			userRole2.setProperty("auditsequence", rsUserRole.getString(4));
                			userRole2.setProperty("auditdeferflag", "");
                			userRole2.setProperty("createdt", rsUserRole.getString(6));
                			userRole2.setProperty("createby", rsUserRole.getString(7).toLowerCase());
                			userRole2.setProperty("createtool", "DataMigration");
                			userRole2.setProperty("moddt", rsUserRole.getString(9));
                			userRole2.setProperty("modby", rsUserRole.getString(10).toLowerCase());
                			userRole2.setProperty("modtool", "DataMigration");
                			userRole2.setProperty("tracelogid", rsUserRole.getString(12));
            				this.getActionProcessor().processAction("AddSDIDetail","1",userRole2);
            				Logger.logDebug( this.getClass().getSimpleName(), "Role Added");
                        	
                        }
					}
        			
                }
                
                end = new Date().getTime();
                
                timeElapsed = TimeUnit.MILLISECONDS.toMillis(end - start);
                
                Logger.logInfo("User"," #id: " + id);
                
    			rsUser.close();
        }
        catch (Exception e) {
        	Logger.logError("User", e.getMessage());        	
        }
		
		
        if (!id.equals("")) {       		
        	
        	StringBuilder logContent = new StringBuilder("/*******************/\n");
        	logContent.append(new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date())); 
            logContent.append("\nData migration for 'User' SDC\n"); 
            logContent.append("List of added User SDI:\n"); 
            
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
        
        Logger.logInfo("User"," Action User END.");
        
    }


	/**
	 * @throws SapphireException
	 */
	private void initCnx() throws SapphireException {
		
		Logger.logInfo("User", "initCnx() start...");
		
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
		
		Logger.logInfo("User", "initCnx() end.");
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
														.append("User_")
														.append("log").append(".txt").toString();

		File file = new File(fullFileName);
		if(file.exists() && !file.isDirectory()) {
			try {
				FileWriter fw = new FileWriter(fullFileName, true);
				fw.write("\n\n" + content);
				fw.close();
			} catch (IOException e) {
				Logger.logError("Failed to write to the Log file while executing User task - " + e.getMessage());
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
	
	/**
	 * @throws SapphireException
	 */
	private String getDefaultUserPassword() throws ServiceException {
		
		String defaultPassword =  ConfigService.getConfigProperty("com.labvantage.sapphire.DefaultPasswordValidator", DEFAULT_PASSWORD);
		Logger.logInfo("Default Password found: " + defaultPassword);
		
		return defaultPassword;
	}
	
}
