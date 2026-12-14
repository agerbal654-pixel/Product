package sapphire.custom.danoneworld;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class ImportCOAFiles  extends BaseAction {
	
	private QueryProcessor qp;
	private ActionProcessor ap;
	private File fINPath;
	private String sInputDir;
	
	public void processAction(PropertyList properties) throws SapphireException {
		Logger.logInfo("ImportCOAFiles", "Action ImportCOAFiles Start...");
		
		try {
			initVariables(properties);
			
			String [] sFilesPathToImport = getFilesPath(properties);
			
			importFiles(sFilesPathToImport);
			
		} catch (IOException e) {
			Logger.logError("ImportCOAFiles",new StringBuilder("Exception -> ").append(e.getMessage()).toString());
			throw new SapphireException(e);
		} catch (Exception e) {
			Logger.logError("ImportCOAFiles",new StringBuilder("Exception -> ").append(e.getMessage()).toString());
			throw new SapphireException("ImportCOAFiles",e.getMessage());
		}
		
		
		
		Logger.logInfo("ImportCOAFiles", "Action ImportCOAFiles End.");
	}
	
	/**
	 * Init varaible needed for  
	 * @param properties
	 * @throws SapphireException
	 */
	private void initVariables(PropertyList properties) throws SapphireException {
		Logger.logInfo("Procedure ImportCOAFiles.initVariables Start");
		
		qp = getQueryProcessor();
		ap = getActionProcessor();

		DataSet dsVariables = qp.getSqlDataSet(
				new StringBuilder("SELECT u_variablesid, value ")
				.append("FROM u_variables ")
				.append("WHERE u_variablesid = 'ImportCOAFiles' ").toString());
		Logger.logInfo("Variables retrieved from database : ");
		dsVariables.showData();
		
		if(dsVariables.getRowCount()<=0){
			String sErrorMsg = "Variable ImportCOAFiles does not exist";
			Logger.logInfo("ImportCOAFiles", sErrorMsg);
			throw new SapphireException("Please, set variable 'ExtLabWOFromMail'.");
		}else{
			sInputDir=dsVariables.getString(0, "value", "");
			
			if(sInputDir.length() <= 0){
				String sErrorMsg = "Value of variable ImportCOAFiles is empty.";
				Logger.logInfo("ImportCOAFiles", sErrorMsg);
				throw new SapphireException("Please, set variable 'ExtLabWOFromMail'.");
			}
		}
		
		Logger.logInfo("sInputDir: "+sInputDir);
		Logger.logInfo("Procedure ImportCOAFiles.initVariables End");
	}
	
	/**
	 * Get a list (passed as parameter to the action, or retrieved from a default input folder) of files to process.
	 * @param properties PropertyList parameter of the action.
	 * @return An array of String of full files pathes.
	 * @throws SapphireException When exception occurs.
	 */
	private String[] getFilesPath(PropertyList properties) throws SapphireException {
		Logger.logInfo("Procedure ImportCOAFiles.getFilesPath Start");

		fINPath = new File(new StringBuilder(sInputDir).append(File.separatorChar).append("IN").toString());
		
		if(fINPath.isDirectory()){
			String [] sTabToReturn = fINPath.list();
			for(int i=0 ; i<sTabToReturn.length ; i++){
				sTabToReturn [i] = new StringBuilder(fINPath.getAbsolutePath()).append(File.separatorChar).append(sTabToReturn [i]).toString();
			}
			Logger.logInfo("Procedure ImportCOAFiles.getFilesPath End");
			return sTabToReturn;
		}
		Logger.logInfo("Procedure ImportCOAFiles.getFilesPath End");
		return new String[0];
	}
	
	private void importFiles(String [] sFilesPathToImport) throws  IOException, SapphireException {
		Logger.logInfo("Procedure ImportCOAFiles.importFiles Start");
		
		if(sFilesPathToImport.length<=0){
			Logger.logInfo("No file in IN directory.");
		}
		
		for(int i=0 ; i < sFilesPathToImport.length ; i++){
			String sCurrentFilePath = sFilesPathToImport[i];
			Logger.logInfo("sCurrentFilePath: "+sCurrentFilePath);
			
			File fInput = new File(sCurrentFilePath);
			String sFileName = fInput.getName();
			String sFilesCopyPath= new StringBuilder(sInputDir).append(File.separatorChar).append("COA").append(File.separatorChar).append(sFileName).toString();

			Logger.logInfo("sFileName: "+sFileName);
			
			String sCurrentFileExtesion = sFileName.substring(sFileName.lastIndexOf(".")+1, sFileName.length());
			
			String sCurrentWorkorder = "";
			
			Pattern pattern = Pattern.compile("WO-[0-9]{4}-[0-9]{6}");
			Matcher matcher = pattern.matcher(sFileName);
		
			
			if(matcher.find()) {
				sCurrentWorkorder = matcher.group();
			}
			
			if(sCurrentFileExtesion.equals("pdf") && sCurrentWorkorder.length()>0){
				Logger.logInfo("ImportCOAFiles","sCurrentWorkorder2: "+sCurrentWorkorder);
				
				StringBuffer sbSQL = new StringBuffer();
				sbSQL.append("SELECT u_workorderid, status ");
				sbSQL.append("FROM u_workorder  ");
				sbSQL.append("WHERE u_workorderid = '").append(sCurrentWorkorder).append("' ");
				DataSet dsWorkOrderStatus = this.getQueryProcessor().getSqlDataSet(sbSQL.toString());
				Logger.logInfo("ImportCOAFiles","dsWorkOrderStatus: ");
				dsWorkOrderStatus.showData();
				
				if(dsWorkOrderStatus.getRowCount()>0){
					String sCurrentStatus = dsWorkOrderStatus.getString(0, "status", "");
					Logger.logInfo("ImportCOAFiles","sCurrentStatus: "+sCurrentStatus);
					
					if(!sCurrentStatus.equals("Initial")){
						Logger.logInfo("ImportCOAFiles", "sCurrentFilePath: "+sCurrentFilePath);
						

						sbSQL = new StringBuffer();
						sbSQL.append("SELECT keyid1, filename, attachmentnum ");
						sbSQL.append("FROM sdiattachment ");
						sbSQL.append("WHERE sdcid = 'WorkOrder' ");
						sbSQL.append("AND keyid1 = '").append(sCurrentWorkorder).append("' ");
						sbSQL.append("AND filename = '").append(sFilesCopyPath).append("' ");
						DataSet dsAttachement = this.getQueryProcessor().getSqlDataSet(sbSQL.toString());
						
						if(dsAttachement.getRowCount()<=0){
							PropertyList plAddAttachment=new PropertyList();
							plAddAttachment.setProperty("sdcid", "WorkOrder");
							plAddAttachment.setProperty("keyid1", sCurrentWorkorder);
							plAddAttachment.setProperty("filename", sFilesCopyPath);
							plAddAttachment.setProperty("type", "R");
							plAddAttachment.setProperty("description", sFileName);
							this.getActionProcessor().processAction("AddSDIAttachment","1",plAddAttachment);
						}else{
							// Sdi attachement is deleted and created in order to have the correct moddt value.
							PropertyList plDeleteAttachment=new PropertyList();
							plDeleteAttachment.setProperty("sdcid", "WorkOrder");
							plDeleteAttachment.setProperty("keyid1", sCurrentWorkorder);
							plDeleteAttachment.setProperty("attachmentnum", dsAttachement.getValue(0, "attachmentnum", ""));
							this.getActionProcessor().processAction("DeleteSDIAttachment","1",plDeleteAttachment);
							
							PropertyList plAddAttachment=new PropertyList();
							plAddAttachment.setProperty("sdcid", "WorkOrder");
							plAddAttachment.setProperty("keyid1", sCurrentWorkorder);
							plAddAttachment.setProperty("filename", sFilesCopyPath);
							plAddAttachment.setProperty("type", "R");
							plAddAttachment.setProperty("description", sFileName);
							this.getActionProcessor().processAction("AddSDIAttachment","1",plAddAttachment);
						}
							
						FileChannel in = null;
						FileChannel out = null; 
						
						try {
							in = new FileInputStream(sCurrentFilePath).getChannel();
							out = new FileOutputStream(sFilesCopyPath).getChannel();
							in.transferTo(0, in.size(), out);
						}
						finally {
							if(in != null)
								in.close();

							if(out != null)
								out.close();
						}

						if(!fInput.delete()){
							throw new SapphireException(new StringBuilder("File ").append(sCurrentFilePath).append(" cannot be deleted.").toString());
						}
					
					}else{
						Logger.logInfo("ImportCOAFiles", "File not imported because the workorder is at initial status.");
					}
				}else{
					Logger.logInfo("ImportCOAFiles", "File not imported because the workorder does not exists.");
				}
				
			}else{
				Logger.logInfo("ImportCOAFiles", "Following file not imported because no corresponding to COA format file");
			}
			
		}
		
		
		Logger.logInfo("Procedure ImportCOAFiles.importFiles End");
	}
	
}
