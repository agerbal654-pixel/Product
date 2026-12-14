package sapphire.custom.danoneworld.importcsv;



import java.io.File;



import sapphire.SapphireException;

import sapphire.action.BaseAction;
import sapphire.custom.danoneworld.ImportBatchesFromSAP;

import sapphire.util.DataSet;
import sapphire.util.Logger;

import sapphire.xml.PropertyList;


/**
 * Interface with SAP. Improt Manuel for automatic batches creation from information coming from a CSV file.
 *
 * @author maennami
 * @creation 2016/09/20
 *
 */  
public class ManImportBtchFromSAP extends BaseAction {


	public void processAction(PropertyList props) throws SapphireException {

		Logger.logInfo(this.getClass().getSimpleName(),"Action ManImportBtchFromSAP START...");
		
		//InPut
		String sFilePath =  props.getProperty("filepath","");
		String sExpression =  props.getProperty("expression","");
		
		Logger.logInfo("***************sFilePaths:"+sFilePath);
		Logger.logInfo("***************sExpression:"+sExpression);

		  
		File f = new File(sFilePath);  
		String sNameFile=f.getAbsolutePath().substring(f.getAbsolutePath().lastIndexOf("\\")+1);
		
		sNameFile=sNameFile.toLowerCase();
		
		Logger.logInfo("*********sNameFile:"+sNameFile);

		String sExtension=sNameFile.substring(sNameFile.lastIndexOf(".") + 1);
		
		Logger.logInfo("*********sExtension: " +sExtension); 
		
		boolean bContainExpression=sNameFile.contains(sExpression.toLowerCase());
		
		Logger.logInfo("*********bContainExpression: " +bContainExpression); 
        
		if(!"csv".equals(sExtension) & !bContainExpression)
			props.put("msg", "<font color=\"red\">The file is not a CVS file and The name of file must includ the mention BAMBOO_BAT</font>");
		else if(!"csv".equals(sExtension)){
			props.put("msg","<font color=\"red\">The file is not a CVS file</font>");
			
		}else if(!bContainExpression){
			props.put("msg","<font color=\"red\">The name of file must includ the mention BAMBOO_BAT</font>");
		}else{
				
				Logger.logInfo(this.getClass().getSimpleName(), "Execution of the action ManImportBtchFromSAP Start");
				try {
					PropertyList pl = new PropertyList();
					pl.setProperty(ImportBatchesFromSAP.PROPERTY_MANUALIMPORT,"Y");
					pl.setProperty(ImportBatchesFromSAP.PROPERTY_MANUALPATH,sFilePath);
					getActionProcessor().processAction(ImportBatchesFromSAP.ID,ImportBatchesFromSAP.VERSION,pl);
					
				}catch (SapphireException e) {
					Logger.logError(this.getClass().getSimpleName(), "SapphireException: "+e.getMessage());
					throw new SapphireException(e.getMessage());
				} catch (Exception e) {
					Logger.logError(this.getClass().getSimpleName(), new StringBuffer("Exception: ").append(e.getMessage()));
					throw new SapphireException(e.getMessage());
				}
	
				props.put("msg","Operation Successful");
		}
		
		
		
		Logger.logInfo("ManImportBtchFromSAP","***********Action ManImportBtchFromSAP End*****************");
		
		

	}




}
