package sapphire.custom.danoneworld;



import java.util.Arrays;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class MigratUSSTtoSST extends BaseAction{
	
	
	ActionProcessor ap;
	QueryProcessor qp;
	
	public void processAction(PropertyList props) throws SapphireException{
    	Logger.logInfo("********** Action MigratUSSTtoSST Start *****************");
    	
    	  
    	
    	String[] usersequence= getDataFromTableUSStudySampleType().getColumnValues("usersequence", ";").split(";");
    	String[] auditsequence= getDataFromTableUSStudySampleType().getColumnValues("auditsequence", ";").split(";");
    	String[] auditdeferflag= getDataFromTableUSStudySampleType().getColumnValues("auditdeferflag", ";").split(";");
    	String[] tracelogid= getDataFromTableUSStudySampleType().getColumnValues("tracelogid", ";").split(";");
    	String[] createdt= getDataFromTableUSStudySampleType().getColumnValues("createdt", ";").split(";");
    	String[] createby= getDataFromTableUSStudySampleType().getColumnValues("createby", ";").split(";");
    	String[] createtool= getDataFromTableUSStudySampleType().getColumnValues("createtool", ";").split(";");
    	String[] moddt= getDataFromTableUSStudySampleType().getColumnValues("moddt", ";").split(";");
    	String[] modby= getDataFromTableUSStudySampleType().getColumnValues("modby", ";").split(";");
    	String[] modtool= getDataFromTableUSStudySampleType().getColumnValues("modtool", ";").split(";");
    	String[] samplenumber= getDataFromTableUSStudySampleType().getColumnValues("samplenumber", ";").split(";");
    	String[] sampletypeid= getDataFromTableUSStudySampleType().getColumnValues("sampletypeid", ";").split(";");
    	String[] s_studyid= getDataFromTableUSStudySampleType().getColumnValues("s_studyid", ";").split(";");
    	
    	
    	Logger.logInfo("********** usersequence:"+Arrays.asList(usersequence));
    	Logger.logInfo("********** auditsequence:"+Arrays.asList(auditsequence));  
    	Logger.logInfo("********** auditdeferflag:"+Arrays.asList(auditdeferflag));
    	Logger.logInfo("********** tracelogid:"+Arrays.asList(tracelogid));
    	Logger.logInfo("********** createdt:"+Arrays.asList(createdt));
    	Logger.logInfo("********** createby:"+Arrays.asList(createby));
    	Logger.logInfo("********** createtool:"+Arrays.asList(createtool));
    	Logger.logInfo("********** moddt:"+Arrays.asList(moddt));
    	Logger.logInfo("********** modby:"+Arrays.asList(modby));
    	Logger.logInfo("********** modtool:"+Arrays.asList(modtool));
    	Logger.logInfo("********** samplenumber:"+Arrays.asList(samplenumber));
    	Logger.logInfo("********** sampletypeid:"+Arrays.asList(sampletypeid));
    	Logger.logInfo("********** s_studyid:"+Arrays.asList(s_studyid));
    	
    	
    	for (int i = 0; i < s_studyid.length; i++) {
    		
    		
    		PropertyList pl=new PropertyList();
    		ap = getActionProcessor();
    		pl.setProperty("sdcid", "Studyspltype");
    		pl.setProperty("usersequence",usersequence[i]);
    		pl.setProperty("auditsequence",auditsequence[i]);
    		pl.setProperty("auditdeferflag", auditdeferflag[i]);
    		pl.setProperty("tracelogid",tracelogid[i]);
    		pl.setProperty("createdt",createdt[i]);
    		pl.setProperty("createby",createby[i]);
    		pl.setProperty("createtool",createtool[i]);
    		pl.setProperty("moddt",moddt[i]);
    		pl.setProperty("modby",modby[i]);
    		pl.setProperty("modtool",modtool[i]);
    		pl.setProperty("samplenumber",samplenumber[i]);
    		pl.setProperty("sampletypeid",sampletypeid[i]);
    		pl.setProperty("s_studyid",s_studyid[i]);
    		ap.processAction("AddSDI", "1", pl, true);
			
		}
    	
    	
    	
    	
    	
 
    	
    	Logger.logInfo("********** Action MigratUSSTtoSST Start *****************");
	}
	
	
	
	public DataSet getDataFromTableUSStudySampleType(){
		
		
		Logger.logInfo("**************Methode getDataFromTableUSStudySampleType Start********************");
		
		StringBuffer sbSQL = new StringBuffer();
		sbSQL.append("select * ");
		sbSQL.append("FROM u_s_studysampletype ");
		
		Logger.logInfo("*********sbSQL", sbSQL);
		
		DataSet dsDataUSST = this.getQueryProcessor().getSqlDataSet(sbSQL.toString());
		
		                 
		
		
    	
		

		Logger.logInfo("**************Methode getDataFromTableUSStudySampleType End********************");
		
		
		return dsDataUSST;
		
	}
	
	

}
