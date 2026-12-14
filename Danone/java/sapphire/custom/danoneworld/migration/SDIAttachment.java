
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

public class SDIAttachment extends BaseAction {
	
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
		
		Logger.logInfo("SDIAttachment"," Action SDIAttachment START... ");
		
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
            
            //table sdiattachment
            String sql1 = "select * from sdiattachment";
            stmt = con.createStatement();
            rs1 = stmt.executeQuery(sql1);                
            
            //audit table a_sdiattachment
            String sql2 = "select * from a_sdiattachment";
            stmt = con.createStatement();
            rs2 = stmt.executeQuery(sql2);  
            
            String actionName = "";            
            
            start = new Date().getTime();
 
			ActionBlock actionBlock = new ActionBlock();
        	
            while (rs1.next()) {
            	
            	StringBuilder findAttachmentQuery = new StringBuilder("");
				findAttachmentQuery.append("select * from sdiattachment where sdcid = '")
								.append(rs1.getString(1))
								.append("'")
								.append(" and keyid1 = '")
								.append(rs1.getString(2))
								.append("'")
								.append(" and attachmentnum = '")
								.append(rs1.getString(5) != null ? rs1.getString(5) : "")
								.append("'")
								.append(" and attachmentdesc = '")
								.append(rs1.getString(6) != null ? rs1.getString(6) : "")
								.append("'")
								.append(" and filename = '")
								.append(rs1.getString(7) != null ? rs1.getString(7) : "")
								.append("'");
				
				DataSet dataSetFindAttachment = this.getQueryProcessor().getSqlDataSet(findAttachmentQuery.toString());  
				dataSetFindAttachment.showData();

				if(dataSetFindAttachment.getRowCount() == 0) {
					
	            	PropertyList attachment = new PropertyList(); 
	            	
	            	attachment.setProperty("sdcid", rs1.getString(1));
	            	attachment.setProperty("keyid1", rs1.getString(2));
	            	attachment.setProperty("keyid2", rs1.getString(3));
	            	attachment.setProperty("keyid3", rs1.getString(4));
	            	attachment.setProperty("description", rs1.getString(6));
	            	attachment.setProperty("filename", rs1.getString(7));
	            	attachment.setProperty("type", rs1.getString(10));
	            	attachment.setProperty("auditsequence", rs1.getString(11));
	            	attachment.setProperty("auditdeferflag", rs1.getString(12));
	            	attachment.setProperty("sourcefilename", rs1.getString(19));
	            	attachment.setProperty("tracelogid", rs1.getString(20) != null ? "SHIVA_" + rs1.getString(20) : "");
	            	attachment.setProperty("contentrevision", rs1.getString(33));
	            	
	    			this.getActionProcessor().processAction("AddSDIAttachment","1", attachment, true);		
	    			
	                id += ";" + rs1.getString(1) + "," + rs1.getString(2) ;
	                
	                nbRows++;
					
				}
            }
            
            //audit
            while (rs2.next()) {
            	
            	StringBuilder sqlInsert = new StringBuilder();
        		sqlInsert.append("INSERT INTO a_sdiattachment ");
        		sqlInsert.append("(sdcid, keyid1, keyid2, keyid3, attachmentnum, attachmentdesc, filename, oleclass, attachment, "
        				+ "typeflag, auditsequence, auditdeferflag, createdt, createby, createtool, moddt, "
        				+ "modby, modtool, sourcefilename, tracelogid, attachmentuse, attachmentlabel, "
        				+ "activeflag, linksdcid, linkkeyid1, linkkeyid2, linkkeyid3, linkattachmentnum, attachmentclob, attachmentclass, editableflag, url, contentrevision)\n");
        		sqlInsert.append("VALUES (");
        		sqlInsert.append("'"+(rs2.getString(1) != null ? rs2.getString(1) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(2) != null ? rs2.getString(2) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(3) != null ? rs2.getString(3) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(4) != null ? rs2.getString(4) : "")+"', ");
        		sqlInsert.append(rs2.getInt(5)+", ");
        		sqlInsert.append("'"+(rs2.getString(6) != null ? rs2.getString(6) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(7) != null ? rs2.getString(7) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(8) != null ? rs2.getString(8) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(9) != null ? rs2.getString(9) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(10) != null ? rs2.getString(10) : "")+"', ");
        		sqlInsert.append(rs2.getInt(11)+", ");
        		sqlInsert.append("'"+(rs2.getString(12) != null ? rs2.getString(12) : "")+"', ");
        		sqlInsert.append("TO_DATE('"+new SimpleDateFormat("dd/MM/yyyy").format(rs2.getDate(13))+"', 'dd/mm/yyyy'), ");
        		sqlInsert.append("'"+rs2.getString(14).toLowerCase()+"', ");
        		sqlInsert.append("'DataMigration', ");
        		sqlInsert.append("TO_DATE('"+new SimpleDateFormat("dd/MM/yyyy").format(rs2.getDate(16))+"', 'dd/mm/yyyy'), ");
        		sqlInsert.append("'"+rs2.getString(17).toLowerCase()+"', ");
        		sqlInsert.append("'DataMigration', ");
        		sqlInsert.append("'"+(rs2.getString(19) != null ? rs2.getString(19) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(20) != null ? "SHIVA_"+rs2.getString(20) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(21) != null ? rs2.getString(21) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(22) != null ? rs2.getString(22) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(23) != null ? rs2.getString(23) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(24) != null ? rs2.getString(24) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(25) != null ? rs2.getString(25) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(26) != null ? rs2.getString(26) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(27) != null ? rs2.getString(27) : "")+"', ");
        		sqlInsert.append(""+rs2.getString(28)+", ");
        		sqlInsert.append("'"+(rs2.getString(29) != null ? rs2.getString(29) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(30) != null ? rs2.getString(30) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(31) != null ? rs2.getString(31) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(32) != null ? rs2.getString(32) : "")+"', ");
        		sqlInsert.append(""+(rs2.getString(33) != null ? rs2.getString(33) : "")+"); ");

        		try {
        			Logger.logInfo("***** sqlInsert.toString(): "+ sqlInsert.toString());
        			generateScriptFile(sqlInsert.toString());
        		} catch (Exception e) {
                	Logger.logError("SDIAttachment", e.getMessage());        	
                }
        		
            }
            
            generateScriptFile("COMMIT;");
            
            end = new Date().getTime();            
            timeElapsed = TimeUnit.MILLISECONDS.toMillis(end - start);
			
			rs1.close();
			rs2.close();
        }
        catch (Exception e) {
        	Logger.logError("SDIAttachment", e.toString());    
        	throw new SapphireException(e.toString());
        }
				
        
		if (!id.equals("")) {	
        	
        	StringBuilder logContent = new StringBuilder("/*******************/\n");           
            logContent.append("Data migration for 'SDIAttachment' SDC\n"); 
            logContent.append("List of added SDIAttachment SDI:\n"); 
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
        
        Logger.logInfo("SDIAttachment"," Action SDIAttachment END.");
        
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
														.append("SDIAttachment_")
														.append("log").append(".txt").toString();

		File file = new File(fullFileName);
		if(file.exists() && !file.isDirectory()) {
			try {
				FileWriter fw = new FileWriter(fullFileName, true);
				fw.write("\n\n" + content);
				fw.close();
			} catch (IOException e) {
				Logger.logError("Failed to write to the Log file while executing SDIAttachment task - " + e.getMessage());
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

		Logger.logInfo("Method generateScriptFile start ");
		
		String logPath = searchPath(true);
		
		String fullFileName = new StringBuilder(logPath).append(File.separatorChar)
														.append("SDIAttachmentAudit")
														.append(".sql").toString();

		File file = new File(fullFileName);
		if(file.exists() && !file.isDirectory()) {
			try {
				FileWriter fw = new FileWriter(fullFileName, true);
				fw.write("\n\n" + content);
				fw.close();
			} catch (IOException e) {
				Logger.logError("Failed to write to the script file while executing SDIAttachment task - " + e.getMessage());
			}
		}
		else {
			FileUtil.writeFileString(new File(fullFileName), content);
		}		
		
		Logger.logInfo("Method generateScriptFile end ");
		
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
