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

public class Strain extends BaseAction {
	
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
		
		Logger.logInfo("Strain"," Action Strain START... ");
		
		String id = "";
		int nbRows = 0;
		
		long start, end, timeElapsed = 0;
		
		initCnx();
		
		try {
            String connectionUrl = "jdbc:sqlserver://"+host+":"+port+";databaseName="+instance+";user="+user+";password="+password;
            Connection con = null;
            Statement stmt1, stmt2 = null;
            ResultSet rs1, rs2 = null;
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            con = DriverManager.getConnection(connectionUrl);
            String sql = "select * from u_strain order by u_strainid asc";
            stmt1 = con.createStatement();
            rs1 = stmt1.executeQuery(sql);                
            
            //audit table
            String sql2 = "select * from a_u_strain order by u_strainid asc";
            stmt2 = con.createStatement();
            rs2 = stmt2.executeQuery(sql2);
            
            start = new Date().getTime();
            
            while (rs1.next()) {
            	
            	PropertyList strain = new PropertyList(); 
            	
            	strain.setProperty("sdcid", "Strain");
    			strain.setProperty("keyid1", rs1.getString(1));			
    			strain.setProperty("overrideautokey", "Y");			
    			strain.setProperty("straindesc", rs1.getString(2));
    			strain.setProperty("usersequence", rs1.getString(3));
    			strain.setProperty("createdt", rs1.getString(4));
    			strain.setProperty("createby", rs1.getString(5) != null ? rs1.getString(5).toLowerCase() : "");
    			strain.setProperty("createtool", "DataMigration");
    			strain.setProperty("moddt", rs1.getString(7));
    			strain.setProperty("modby", rs1.getString(8) != null ? rs1.getString(8).toLowerCase() : "");
    			strain.setProperty("modtool", "DataMigration");
    			strain.setProperty("auditsequence", rs1.getString(10));
    			strain.setProperty("auditdeferflag", rs1.getString(11));
    			strain.setProperty("tracelogid", rs1.getString(12) != null ? "SHIVA_" + rs1.getString(12) : "");
    			strain.setProperty("notes", rs1.getString(13));
    			strain.setProperty("templateflag", rs1.getString(14));
    			strain.setProperty("genus", rs1.getString(15));
    			strain.setProperty("species", rs1.getString(16));
    			strain.setProperty("subspecies", rs1.getString(17));
    			strain.setProperty("iprisklevelid", rs1.getString(18));
    			strain.setProperty("antdate", rs1.getString(19));
    			strain.setProperty("coldate", rs1.getString(20));
    			strain.setProperty("lastculturedate", rs1.getString(21));
    			strain.setProperty("intellectproperty", rs1.getString(22));
    			strain.setProperty("risklevelreason", rs1.getString(23));
    			strain.setProperty("origintype", rs1.getString(24));
    			strain.setProperty("manufacturer", rs1.getString(25));
    			strain.setProperty("gpindustriel", rs1.getString(26));
    			strain.setProperty("strainproductdesc", rs1.getString(27));
    			strain.setProperty("region", rs1.getString(28));
    			strain.setProperty("town", rs1.getString(29));
    			strain.setProperty("village", rs1.getString(30));
    			strain.setProperty("collector", rs1.getString(31));
    			strain.setProperty("collectioname", rs1.getString(32));
    			strain.setProperty("refcollection", rs1.getString(33));
    			strain.setProperty("culturemedium", rs1.getString(34));
    			strain.setProperty("strainstatus", rs1.getString(35));
    			strain.setProperty("parentstrain", rs1.getString(36));
    			strain.setProperty("atmosphere", rs1.getString(37));
    			strain.setProperty("origincountry", rs1.getString(38));
    			strain.setProperty("isolmedium", rs1.getString(39));
    			strain.setProperty("mediumtype", rs1.getString(40));
    			strain.setProperty("refcolannexe", rs1.getString(41));
    			strain.setProperty("straintype", rs1.getString(42));
    			strain.setProperty("research_center", rs1.getString(43));
    			strain.setProperty("nitro_storage", rs1.getString(44));
    			strain.setProperty("benchmark", rs1.getString(45));
    			strain.setProperty("benchmark_ref", rs1.getString(46));
    			strain.setProperty("project", rs1.getString(47));
    			strain.setProperty("sample_project_ref", rs1.getString(48));
    			strain.setProperty("benchmark_company", rs1.getString(49));
    			strain.setProperty("commercial_strain_ref", rs1.getString(50));
    			strain.setProperty("parentalstrain", rs1.getString(51));
    			strain.setProperty("feature", rs1.getString(52));
    			strain.setProperty("publicationcode", rs1.getString(53));
			    strain.setProperty("activeflag", rs1.getString(54));  			
    			strain.setProperty("incubtime", rs1.getString(55));
    			strain.setProperty("temperature", rs1.getString(56));
    			strain.setProperty("strain_category", rs1.getString(57));
    			strain.setProperty("class_risk", rs1.getString(58));
	
    			this.getActionProcessor().processAction("AddSDI","1",strain,false);		
    			
                id += ";" + rs1.getString(1);
                
                nbRows++;
        	}
            
            while (rs2.next()) {
            	
            	StringBuilder sqlInsert = new StringBuilder();
        		sqlInsert.append("INSERT INTO A_U_STRAIN ");
        		sqlInsert.append("(U_STRAINID, STRAINDESC, USERSEQUENCE, CREATEDT, CREATEBY, CREATETOOL, MODDT, MODBY, MODTOOL, "
		        				+ "AUDITSEQUENCE, AUDITDEFERFLAG, TRACELOGID, NOTES, TEMPLATEFLAG, GENUS, SPECIES, SUBSPECIES, IPRISKLEVELID, ANTDATE, "
		        				+ "COLDATE, LASTCULTUREDATE, INTELLECTPROPERTY, RISKLEVELREASON, ORIGINTYPE, MANUFACTURER, GPINDUSTRIEL, "
		        				+ "REGION, TOWN, VILLAGE, COLLECTOR, COLLECTIONAME, REFCOLLECTION, CULTUREMEDIUM, STRAINSTATUS, PARENTSTRAIN, ATMOSPHERE, ORIGINCOUNTRY, "
		        				+ "ISOLMEDIUM, MEDIUMTYPE,  REFCOLANNEXE, STRAINTYPE, RESEARCH_CENTER, NITRO_STORAGE, BENCHMARK, BENCHMARK_REF, "
		        				+ "PROJECT, SAMPLE_PROJECT_REF, BENCHMARK_COMPANY, COMMERCIAL_STRAIN_REF, PARENTALSTRAIN, FEATURE, PUBLICATIONCODE, ACTIVEFLAG, "
		        				+ "AUDITOPFLAG, INCUBTIME, TEMPERATURE, STRAIN_CATEGORY, CLASS_RISK, STRAINPRODUCTDESC)\n");
        		sqlInsert.append("VALUES (");
        		sqlInsert.append("'" + rs2.getString(1)+"', ");
        		sqlInsert.append("'"+(rs2.getString(2) != null ? rs2.getString(2) : "")+"', ");
        		sqlInsert.append((rs2.getInt(3) != 0 ? rs2.getInt(3) : "''")+", ");    		
        		sqlInsert.append(rs2.getString(4) != null ? "TO_DATE('"+new SimpleDateFormat("dd/MM/yyyy").format(rs2.getDate(4))+"', 'dd/mm/yyyy'), " : "'', ");
       			sqlInsert.append(rs2.getString(5) != null ?  "'"+rs2.getString(5).toLowerCase()+"', " : "'', ");    			
        		sqlInsert.append("'DataMigration', ");
        		sqlInsert.append(rs2.getString(7) != null ? "TO_DATE('"+new SimpleDateFormat("dd/MM/yyyy").format(rs2.getDate(7))+"', 'dd/mm/yyyy'), " : "'', ");
        		sqlInsert.append(rs2.getString(8) != null ?  "'"+rs2.getString(8).toLowerCase()+"', " : "'', ");
        		sqlInsert.append("'DataMigration', ");
        		sqlInsert.append(rs2.getInt(10)+", ");
        		sqlInsert.append("'"+(rs2.getString(11) != null ? rs2.getString(11).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(12) != null ? rs2.getString(12).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(13) != null ? rs2.getString(13).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(14) != null ? rs2.getString(14).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(15) != null ? rs2.getString(15).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(16) != null ? rs2.getString(16).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(17) != null ? rs2.getString(17).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(18) != null ? rs2.getString(18).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");  		
        		sqlInsert.append(rs2.getString(19) != null ? "TO_DATE('"+(new SimpleDateFormat("dd/MM/yyyy").format(rs2.getDate(19)))+"', 'dd/mm/yyyy'), " : "'', ");
        		sqlInsert.append(rs2.getString(20) != null ? "TO_DATE('"+(new SimpleDateFormat("dd/MM/yyyy").format(rs2.getDate(20)))+"', 'dd/mm/yyyy'), " : "'', ");
        		sqlInsert.append(rs2.getString(21) != null ? "TO_DATE('"+(new SimpleDateFormat("dd/MM/yyyy").format(rs2.getDate(21)))+"', 'dd/mm/yyyy'), " : "'', ");
        		sqlInsert.append("'"+(rs2.getString(22) != null ? rs2.getString(22).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(23) != null ? rs2.getString(23).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(24) != null ? rs2.getString(24).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(25) != null ? rs2.getString(25).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(26) != null ? rs2.getString(26).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(28) != null ? rs2.getString(28).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(29) != null ? rs2.getString(29).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(30) != null ? rs2.getString(30).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(31) != null ? rs2.getString(31).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(32) != null ? rs2.getString(32).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(33) != null ? rs2.getString(33).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(34) != null ? rs2.getString(34).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(35) != null ? rs2.getString(35).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(36) != null ? rs2.getString(36).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(37) != null ? rs2.getString(37).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(38) != null ? rs2.getString(38).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(39) != null ? rs2.getString(39).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(40) != null ? rs2.getString(40).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(41) != null ? rs2.getString(41).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(42) != null ? rs2.getString(42).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(43) != null ? rs2.getString(43).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(44) != null ? rs2.getString(44).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(45) != null ? rs2.getString(45).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(46) != null ? rs2.getString(46).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(47) != null ? rs2.getString(47).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(48) != null ? rs2.getString(48).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(49) != null ? rs2.getString(49).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(50) != null ? rs2.getString(50).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(51) != null ? rs2.getString(51).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(52) != null ? rs2.getString(52).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(53) != null ? rs2.getString(53).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(54) != null ? rs2.getString(54).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(55) != null ? rs2.getString(55).replace("\r", "").replace("\n", "").replace("'","''").replace("&","'||chr(38)||'") : "")+"', ");
        		sqlInsert.append((rs2.getString(56) != null ? rs2.getString(56) : "''")+", ");
        		sqlInsert.append((rs2.getString(57) != null ? rs2.getString(57) : "''")+", ");
        		sqlInsert.append("'"+(rs2.getString(58) != null ? rs2.getString(58) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(59) != null ? rs2.getString(59) : "")+"', ");
        		sqlInsert.append("'"+(rs2.getString(27) != null ? rs2.getString(27) : "")+"');"); 

        		try {
        			Logger.logInfo("***** sqlInsert.toString(): "+ sqlInsert.toString());
        			generateScriptFile(sqlInsert.toString());
        		} catch (Exception e) {
                	Logger.logError("Strain", e.getMessage());        	
                }
        		
            }
            
            generateScriptFile("COMMIT;");
            
            end = new Date().getTime();                        
            timeElapsed = TimeUnit.MILLISECONDS.toMillis(end - start);
			
			rs1.close();
			rs2.close();
        }
        catch (Exception e) {
        	Logger.logError("Strain", e.getMessage());        	
        }
		
		        
        if (!id.equals("")) {       		
        	
        	StringBuilder logContent = new StringBuilder("/*******************/\n");       
        	logContent.append(new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date())); 
            logContent.append("\nData migration for 'Strain' SDC\n"); 
            logContent.append("List of added Strain SDI:\n"); 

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
        
        Logger.logInfo("Strain"," Action Strain END.");
        
    }


	/**
	 * @throws SapphireException
	 */
	private void initCnx() throws SapphireException {
		
		Logger.logInfo("Strain", "initCnx() start...");
		
		policyProperties = getConfigurationProcessor().getPolicy(DATA_MIGRATION_POLICY, "datamigration");
				
		PropertyList dataMigrationConnectionInfo = policyProperties.getPropertyList("datamigration_connection_info");

		host = dataMigrationConnectionInfo.getProperty("host");
		port = dataMigrationConnectionInfo.getProperty("port");
		instance = dataMigrationConnectionInfo.getProperty("instance");
		user = dataMigrationConnectionInfo.getProperty("user");
		password = dataMigrationConnectionInfo.getProperty("password");
		
		Logger.logInfo("Strain", "Cnx info:\n" + "[host: " + host + ", port: " 
				+ port + ", instance: " + instance + ", user: " + user + ", password: " + password + "]");

		if(host==null)	throw new SapphireException("host not found");
		if(port==null)	throw new SapphireException("port not found");
		if(instance==null)	throw new SapphireException("instance not found");
		if(user==null)	throw new SapphireException("user not found");
		if(password==null)	throw new SapphireException("password not found");
		
		Logger.logInfo("Strain", "initCnx() end.");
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
														.append("StrainAudit")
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
														.append("Strain_")
														.append("log").append(".txt").toString();

		File file = new File(fullFileName);
		if(file.exists() && !file.isDirectory()) {
			try {
				FileWriter fw = new FileWriter(fullFileName, true);
				fw.write("\n\n" + content);
				fw.close();
			} catch (IOException e) {
				Logger.logError("Failed to write to the Log file while executing Strain task - " + e.getMessage());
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
