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

public class UserDepartment extends BaseAction {
	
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
		
		Logger.logInfo("User"," Action UserDepartment START... ");
		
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
                
                while (rsUser.next()) {
                	
                	StringBuilder existedUserQuery = new StringBuilder("select * from sysuser ");
        			existedUserQuery.append( "where upper(sysuserid) = upper('").append(rsUser.getString(1)).append("')");
        			existedUserQuery.append( "and createtool = 'DataMigration'" );
        			DataSet dataSetExistedUser = this.getQueryProcessor().getSqlDataSet(existedUserQuery.toString());   
        			Logger.logDebug( this.getClass().getSimpleName(), "dataSetExistedUser:"+dataSetExistedUser.getRowCount() );
        			if (dataSetExistedUser.getRowCount() == 1) {
							        			
        				//User Department
                        PropertyList userDepartment1 = new PropertyList();  
                        
                        //departmentsysuser
        				userDepartment1.setProperty("sdcid", "User");
                		userDepartment1.setProperty("keyid1", rsUser.getString(1).toLowerCase());			
                		userDepartment1.setProperty("departmentid", "S-FRNL-SHIVA");			
                		userDepartment1.setProperty("linkid", "user departments");			                        		
                		userDepartment1.setProperty("usersequence", "");
                		userDepartment1.setProperty("auditsequence", "");
                		userDepartment1.setProperty("auditdeferflag", "");
                		userDepartment1.setProperty("createdt", rsUser.getString(16));
                		userDepartment1.setProperty("createby", rsUser.getString(17).toLowerCase());
                		userDepartment1.setProperty("createtool", "DataMigration");
                		userDepartment1.setProperty("moddt", rsUser.getString(19));
                		userDepartment1.setProperty("modby", rsUser.getString(20).toLowerCase());
                		userDepartment1.setProperty("modtool", "DataMigration");
                		userDepartment1.setProperty("tracelogid", "");
                		userDepartment1.setProperty("sourceflag", "");
            			
        				this.getActionProcessor().processAction("AddSDIDetail","1",userDepartment1);
        				Logger.logDebug( this.getClass().getSimpleName(), "Department Added : S-FRNL-SHIVA");
        				PropertyList userDepartment2 = new PropertyList();  
                        
        				userDepartment2.setProperty("sdcid", "User");
                		userDepartment2.setProperty("keyid1", rsUser.getString(1).toLowerCase());			
                		userDepartment2.setProperty("departmentid", "S-FRNL-SHIVA Labs");	//S-FRNL-SHIVA Laboratories?		
                		userDepartment2.setProperty("linkid", "user departments");			                        		
                		userDepartment2.setProperty("usersequence", "");
                		userDepartment2.setProperty("auditsequence", "");
                		userDepartment2.setProperty("auditdeferflag", "");
                		userDepartment2.setProperty("createdt", rsUser.getString(16));
                		userDepartment2.setProperty("createby", rsUser.getString(17).toLowerCase());
                		userDepartment2.setProperty("createtool", "DataMigration");
                		userDepartment2.setProperty("moddt", rsUser.getString(19));
                		userDepartment2.setProperty("modby", rsUser.getString(20).toLowerCase());
                		userDepartment2.setProperty("modtool", "DataMigration");
                		userDepartment2.setProperty("tracelogid", "");
                		userDepartment2.setProperty("sourceflag", "");
            			
        				this.getActionProcessor().processAction("AddSDIDetail","1",userDepartment2);
        				Logger.logDebug( this.getClass().getSimpleName(), "Department Added : S-FRNL-SHIVA Labs");
        				
        				id += ";" + rsUser.getString(1);
                        
                        nbRows++;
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
            logContent.append("\nData migration for 'User' SDC (part Department)\n"); 
            logContent.append("List of added User/Department SDI:\n"); 
            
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
        
        Logger.logInfo("User"," Action UserDepartment END.");
        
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
	
}
