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

public class Trackitem extends BaseAction {
	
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
		
		Logger.logInfo("Trackitem"," Action Trackitem START... ");
		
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
            
            String sql1 = "select * from trackitem order by trackitemid asc";
            stmt = con.createStatement();
            rs1 = stmt.executeQuery(sql1);
            
            
           
            String actionName = "";            
            
            start = new Date().getTime();			
			
			while (rs1.next()) {            	
					
				ActionBlock actionBlock = new ActionBlock();
				
            	actionName = (new StringBuilder("addTrackitem").append("_").append(nbRows)).toString();
        		
        		actionBlock.setAction(actionName, "AddSDI", "1");
        		actionBlock.setActionProperty(actionName, "sdcid", "TrackItemSDC");
        		actionBlock.setActionProperty(actionName, "keyid1", "SHIVA_" + rs1.getString(1));
        		actionBlock.setActionProperty(actionName, "overrideautokey", "Y");
        		actionBlock.setActionProperty(actionName, "trackitemdesc", rs1.getString(2));
        		actionBlock.setActionProperty(actionName, "trackitemstatus", rs1.getString(3));
        		actionBlock.setActionProperty(actionName, "parentid", rs1.getString(4));
        		actionBlock.setActionProperty(actionName, "linksdcid", rs1.getString(5));
        		
        		if (rs1.getString(6).startsWith("BX-")) {
    				actionBlock.setActionProperty(actionName, "linkkeyid1", rs1.getString(6) != null ? "SHIVA_" + rs1.getString(6) : "");
				} else {
					actionBlock.setActionProperty(actionName, "linkkeyid1", rs1.getString(6));
				}
        		
        		actionBlock.setActionProperty(actionName, "containertypeid", rs1.getString(9));
        		actionBlock.setActionProperty(actionName, "qtyunits", rs1.getString(11));
        		actionBlock.setActionProperty(actionName, "currentstorageunitid", rs1.getString(12) != null ? "SHIVA_" + rs1.getString(12) : "");
        		actionBlock.setActionProperty(actionName, "usersequence", rs1.getString(17));
        		actionBlock.setActionProperty(actionName, "notes", rs1.getString(18));
        		actionBlock.setActionProperty(actionName, "auditsequence", rs1.getString(19));
        		actionBlock.setActionProperty(actionName, "auditdeferflag", rs1.getString(20));
        		actionBlock.setActionProperty(actionName, "tracelogid", rs1.getString(21) != null ? "SHIVA_" + rs1.getString(21) : "");
        		actionBlock.setActionProperty(actionName, "templateflag", rs1.getString(22));
        		actionBlock.setActionProperty(actionName, "createdt", rs1.getString(23));
        		actionBlock.setActionProperty(actionName, "createby", rs1.getString(24).toLowerCase());
        		actionBlock.setActionProperty(actionName, "createtool", "DataMigration");
        		actionBlock.setActionProperty(actionName, "moddt", rs1.getString(26));
        		actionBlock.setActionProperty(actionName, "modby", rs1.getString(27).toLowerCase());
        		actionBlock.setActionProperty(actionName, "modtool", "DataMigration");
        		actionBlock.setActionProperty(actionName, "custodialdepartmentid", "S-FRNL-SHIVA");
        		actionBlock.setActionProperty(actionName, "custodialuserid", rs1.getString(31) != null ? rs1.getString(31).toLowerCase() : "");
        		actionBlock.setActionProperty(actionName, "custodytakendt", rs1.getString(32));
        		actionBlock.setActionProperty(actionName, "freezethawcount", rs1.getString(38));
        		actionBlock.setActionProperty(actionName, "activeflag", rs1.getString(42));
				
        		Logger.logInfo("START process AddSDI for SDC Trackitem","Trackitem ID: " + rs1.getString(1));
     			this.getActionProcessor().processActionBlock(actionBlock, true);
     			Logger.logInfo("END process AddSDI for SDC Trackitem","Trackitem ID: " + rs1.getString(1));
     			
        		id += ";" + rs1.getString(1);
        		
        		//audit table
                String sql2 = "select * from a_trackitem ";
                sql2 += "where trackitemid ='" +rs1.getString(1) +"' ";
                stmt = con.createStatement();
                rs2 = stmt.executeQuery(sql2); 
                while (rs2.next()) {
            	StringBuilder sqlInsert = new StringBuilder();
        		sqlInsert.append("INSERT INTO a_trackitem ");
        		sqlInsert.append("(trackitemid, trackitemdesc, trackitemstatus, parentid, linksdcid, linkkeyid1, linkkeyid2, "
        				+ "linkkeyid3, containertypeid, qtycurrent, qtyunits, currentstorageunitid, reservestorageunitid, orientation, "
        				+ "cocrequiredflag, controlsubstanceflag, usersequence, notes, auditsequence, auditdeferflag, tracelogid, "
        				+ "templateflag, createdt, createby, createtool, moddt, modby, modtool, "
        				+ "qtycurrenttype, custodialdepartmentid, custodialuserid, custodytakendt, ownerdepartmentid, firstusedt, expirydt, "
        				+ "usecount, freezethawflag, freezethawcount, freezethawcountmax, freezethawcountwarn, trackitemlabel, activeflag, auditopflag)\n");
        		sqlInsert.append("VALUES (");
        		sqlInsert.append("'SHIVA_" + rs2.getString(1)+"', ");
				sqlInsert.append( "'" + ( rs2.getString(2) != null ? rs2.getString(2) : "" ) + "', " );
				sqlInsert.append( "'" + ( rs2.getString(3) != null ? rs2.getString(3) : "" ) + "', " );
				sqlInsert.append( "'" + ( rs2.getString(4) != null ? rs2.getString(4) : "" ) + "', " );
				sqlInsert.append( "'" + ( rs2.getString(5) != null ? rs2.getString(5) : "" ) + "', " );
        		
				if (rs2.getString(6).startsWith("BX-")) {
					sqlInsert.append( "'" + ( rs2.getString(6) != null ? "SHIVA_" + rs2.getString(6) : "" ) + "', " );
				} else {
					sqlInsert.append( "'" + ( rs2.getString(6) != null ? rs2.getString(6) : "" ) + "', " );
				}
				
				sqlInsert.append( "'" + ( rs2.getString(7) != null ? rs2.getString(7) : "" ) + "', " );
				sqlInsert.append( "'" + ( rs2.getString(8) != null ? rs2.getString(8) : "" ) + "', " );
				sqlInsert.append( "'" + ( rs2.getString(9) != null ? rs2.getString(9) : "" ) + "', " );
				sqlInsert.append( "'" + ( rs2.getString(10) != null ? rs2.getString(10) : "" ) + "', " );
				sqlInsert.append( "'" + ( rs2.getString(11) != null ? rs2.getString(11) : "" ) + "', " );
				sqlInsert.append( "'" + ( rs2.getString(12) != null ? "SHIVA_" + rs2.getString(12) : "" ) + "', " );
				sqlInsert.append( "'" + ( rs2.getString(13) != null ? rs2.getString(13) : "" ) + "', " );
				sqlInsert.append( "'" + ( rs2.getString(14) != null ? rs2.getString(14) : "" ) + "', " );
				sqlInsert.append( "'" + ( rs2.getString(15) != null ? rs2.getString(15) : "" ) + "', " );
				sqlInsert.append( "'" + ( rs2.getString(16) != null ? rs2.getString(16) : "" ) + "', " );
        		sqlInsert.append((rs2.getString(17) != null ? rs2.getString(17) : "''")+", "); // USERSEQUENCE
        		sqlInsert.append("'"+(rs2.getString(18) != null ? rs2.getString(18).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'").replace(":","'||chr(58)||'").replace(";","'||chr(59)||'") : "")+"', ");
        		sqlInsert.append((rs2.getString(19) != null ? rs2.getString(19) : "''")+", "); // AUDITSEQUENCE
				sqlInsert.append( "'" + ( rs2.getString(20) != null ? rs2.getString(20) : "" ) + "', " );
       		    sqlInsert.append("'"+(rs2.getString(21) != null ? "SHIVA_" + rs2.getString(21) : "")+"', ");
				sqlInsert.append( "'" + ( rs2.getString(22) != null ? rs2.getString(22) : "" ) + "', " );
        		sqlInsert.append(rs2.getString(23) != null ? "TO_DATE('"+(new SimpleDateFormat("dd/MM/yyyy").format(rs2.getDate(23)))+"', 'dd/mm/yyyy'), " : "'', ");
       			sqlInsert.append(rs2.getString(24) != null ?  "'"+rs2.getString(24).toLowerCase()+"', " : "'', ");  
       			sqlInsert.append("'DataMigration', ");
        		sqlInsert.append(rs2.getString(26) != null ? "TO_DATE('"+(new SimpleDateFormat("dd/MM/yyyy").format(rs2.getDate(26)))+"', 'dd/mm/yyyy'), " : "'', ");
       			sqlInsert.append(rs2.getString(27) != null ?  "'"+rs2.getString(27).toLowerCase()+"', " : "'', ");  
        		sqlInsert.append("'DataMigration', ");
				sqlInsert.append( "'" + ( rs2.getString(29) != null ? rs2.getString(29) : "" ) + "', " );
				sqlInsert.append( "'" + ( rs2.getString(30) != null ? rs2.getString(30) : "" ) + "', " );
				sqlInsert.append( "'" + ( rs2.getString(31) != null ? rs2.getString(31) : "" ) + "', " );
        		sqlInsert.append(rs2.getString(32) != null ? "TO_DATE('"+(new SimpleDateFormat("dd/MM/yyyy").format(rs2.getDate(32)))+"', 'dd/mm/yyyy'), " : "'', ");
       			sqlInsert.append(rs2.getString(33) != null ?  "'"+rs2.getString(33).toLowerCase()+"', " : "'', ");  
        		sqlInsert.append(rs2.getString(34) != null ? "TO_DATE('"+(new SimpleDateFormat("dd/MM/yyyy").format(rs2.getDate(34)))+"', 'dd/mm/yyyy'), " : "'', ");
        		sqlInsert.append(rs2.getString(35) != null ? "TO_DATE('"+(new SimpleDateFormat("dd/MM/yyyy").format(rs2.getDate(35)))+"', 'dd/mm/yyyy'), " : "'', ");
        		sqlInsert.append((rs2.getString(36) != null ? rs2.getString(36) : "''")+", "); // USECOUNT
				sqlInsert.append( "'" + ( rs2.getString(37) != null ? rs2.getString(37) : "" ) + "', " );
        		sqlInsert.append((rs2.getString(38) != null ? rs2.getString(38) : "''")+", "); 
        		sqlInsert.append((rs2.getString(39) != null ? rs2.getString(39) : "''")+", "); 
        		sqlInsert.append((rs2.getString(40) != null ? rs2.getString(40) : "''")+", "); 
				sqlInsert.append( "'" + ( rs2.getString(41) != null ? rs2.getString(41) : "" ) + "', " );
				sqlInsert.append( "'" + ( rs2.getString(42) != null ? rs2.getString(42) : "" ) + "', " );
				sqlInsert.append( "'" + ( rs2.getString(43) != null ? rs2.getString(43) : "" ) + "'); " );


        		try {
        			Logger.logInfo("***** sqlInsert.toString(): "+ sqlInsert.toString());
        			generateScriptFile(sqlInsert.toString());
        		} catch (Exception e) {
                	Logger.logError("Trackitem", e.toString());        	
                }
                }
        		nbRows++;
            }
            
            generateScriptFile("COMMIT;");
            
            end = new Date().getTime();            
            timeElapsed = TimeUnit.MILLISECONDS.toMillis(end - start);
			
			rs1.close();
			rs2.close();
        }
        catch (Exception e) {
        	Logger.logError("Trackitem", e.getMessage());
        	throw new SapphireException(e.toString());
        }

       
    	if (!id.equals("")) {			
        	
        	StringBuilder logContent = new StringBuilder("/*******************/\n");           
            logContent.append(new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date())); 
            logContent.append("\nData migration for 'Trackitem' SDC\n"); 
            logContent.append("List of added Trackitem SDI:\n"); 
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
	
        Logger.logInfo("Trackitem"," Action Trackitem END.");
        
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
														.append("Trackitem_")
														.append("log").append(".txt").toString();

		File file = new File(fullFileName);
		if(file.exists() && !file.isDirectory()) {
			try {
				FileWriter fw = new FileWriter(fullFileName, true);
				fw.write("\n\n" + content);
				fw.close();
			} catch (IOException e) {
				Logger.logError("Failed to write to the Log file while executing Trackitem task - " + e.getMessage());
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
														.append("TrackitemAudit")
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
	private String searchPath(boolean audit) throws SapphireException {
		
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
