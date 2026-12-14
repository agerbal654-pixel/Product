/**
 * SHIVA (SDC: Product) -> BAMBOO (SDC: StrainProduct)
 */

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

public class ProductToStrainProduct extends BaseAction {
	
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
		
		Logger.logInfo("ProductToStrainProduct"," Action ProductToStrainProduct START... ");
		
		String id = "";
		int nbRows = 0;
		
		long start, end, timeElapsed = 0;
		
		initCnx();
		
		try {
            String connectionUrl = "jdbc:sqlserver://"+host+":"+port+";databaseName="+instance+";user="+user+";password="+password;
            Connection con = null;
            Statement stmt = null;
            ResultSet rs = null;
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            con = DriverManager.getConnection(connectionUrl);
            String sql = "select * from s_product";
            stmt = con.createStatement();
            rs = stmt.executeQuery(sql);                
            
            PropertyList strainProduct = new PropertyList();
            
            start = new Date().getTime();
            
            while (rs.next()) {
            	
            	strainProduct.setProperty("sdcid", "StrainProduct");
    			strainProduct.setProperty("keyid1", rs.getString(1));			
    			strainProduct.setProperty("overrideautokey", "Y");		
    			strainProduct.setProperty("strainproductdesc", rs.getString(2));
    			strainProduct.setProperty("usersequence", rs.getString(3));
    			strainProduct.setProperty("createdt", rs.getString(5));
    			strainProduct.setProperty("controlsubstanceflag", rs.getString(6));
    			strainProduct.setProperty("createby", rs.getString(7).toLowerCase());
    			strainProduct.setProperty("createtool", "DataMigration");
    			strainProduct.setProperty("moddt", rs.getString(10));
    			strainProduct.setProperty("modby", rs.getString(11).toLowerCase());
    			strainProduct.setProperty("modtool", "DataMigration");    					
    			strainProduct.setProperty("auditdeferflag", rs.getString(14));
    			strainProduct.setProperty("notes", rs.getString(15));    
    			strainProduct.setProperty("auditsequence", rs.getString(16));    			
    			strainProduct.setProperty("templateflag", rs.getString(20));
    			strainProduct.setProperty("u_strainproductversionid", rs.getString(32));
    			strainProduct.setProperty("versionstatus", rs.getString(33));
    			strainProduct.setProperty("u_range", rs.getString(34));
    			strainProduct.setProperty("u_country", rs.getString(35));
    			strainProduct.setProperty("u_producttype", rs.getString(36));
    			strainProduct.setProperty("productmodeflag", rs.getString(46));

    			this.getActionProcessor().processAction("AddSDI","1",strainProduct);
    			
                id += ";" + rs.getString(1);
                
                nbRows++;
    			
            }
            
            end = new Date().getTime();            
            timeElapsed = TimeUnit.MILLISECONDS.toMillis(end - start);
			
			rs.close();
        }
        catch (Exception e) {
        	Logger.logError("Filiation", e.getMessage());        	
        }
		
		        
        if (!id.equals("")) {       		
        	
        	StringBuilder logContent = new StringBuilder("/*******************/\n");    
        	logContent.append(new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date())); 
            logContent.append("\nData migration for 'StrainProduct' SDC\n"); 
            logContent.append("List of added StrainProduct SDI:\n"); 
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
        
        Logger.logInfo("ProductToStrainProduct"," Action ProductToStrainProduct END.");
        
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
		
		String logPath = searchPath();
		
		String fullFileName = new StringBuilder(logPath).append(File.separatorChar)
														.append("ProductToStrainProduct_")
														.append("log").append(".txt").toString();

		File file = new File(fullFileName);
		if(file.exists() && !file.isDirectory()) {
			try {
				FileWriter fw = new FileWriter(fullFileName, true);
				fw.write("\n\n" + content);
				fw.close();
			} catch (IOException e) {
				Logger.logError("Failed to write to the Log file while executing ProductToStrainProduct task - " + e.getMessage());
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
