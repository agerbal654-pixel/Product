package sapphire.custom.danoneworld;

import java.util.ArrayList;
import java.util.Arrays;

import com.labvantage.opal.util.OpalUtil;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class CopyToAllSubjects  extends BaseAction{
	
	
	ActionProcessor ap;
	QueryProcessor qp;
	String sStudy;
	String sSiteTemplate;
	String sSubjectTemplate;
	
	
	public void processAction(PropertyList props) throws SapphireException{
    	Logger.logInfo("********** Action CopyToAllSubjects Start *****************");
    	
    	/*Variable for message error*/
		 StringBuilder sbMsgError = new StringBuilder("");
    	
		   	String sSampleId = props.get("sSampleId").toString();
		   	String sSiteId = props.get("sSiteId").toString();
    	
		    Logger.logInfo("**********sSampleId:"+sSampleId);
		    Logger.logInfo("**********sSiteId:"+sSiteId);
		   	    	
    	
    	boolean bE=isCheckAllSubjectsFromSampleExpetCurrentSamples(sSampleId);
    	
	    Logger.logInfo("**********bE:"+bE);
	   	
	    if(bE==false){
   		 
   		 sbMsgError.append("<font color=\"red\"> <strong> Error:  Impossible to copy a group of samples belonging to different subject. ");
   		 sbMsgError.append("You need to select samples belonging to the same subject. </strong></font>");
   		 Logger.logInfo("********sbMsgError.toString():"+sbMsgError.toString());
   		 
   		 props.put("msg",sbMsgError.toString());
   		 
	    }else if(bE==true){
	    	
	    	
	    	doCreateSampleWithTheSameProtocole(sSampleId, sSiteId);
	    	
	    	
	    	 props.put("msg","Operation Successful");
	    }
    	
    	
    	
    	Logger.logInfo("********** Action CopyToAllSubjects Start *****************");	
	}
	/*Step 1: searches all subjects (except the current one) linked to the current study of the selected samples and check if all it equal.*/
	public boolean isCheckAllSubjectsFromSampleExpetCurrentSamples(String sSampleId){
		
		Logger.logInfo("********** Action getAllSubjectsFromSampleExpetCurrentSamples Start *****************");
		
		boolean bE=true;

		StringBuffer sbSQL = new StringBuffer();
		sbSQL.append("select distinct sstudyid,u_studysiteid,u_subjectid ");
		sbSQL.append("FROM s_sample ");
		sbSQL.append("where s_sampleid in ('");
		sbSQL.append(sSampleId.replace(";", "','"));
		sbSQL.append("')");
		
		Logger.logInfo("*********sbSQL", sbSQL);
		
		DataSet dsProtocoleSample = this.getQueryProcessor().getSqlDataSet(sbSQL.toString());

		if (dsProtocoleSample.getRowCount()>1) bE=false;
		
		Logger.logInfo("**********bE:"+bE);
		sStudy=dsProtocoleSample.getColumnValues("sstudyid", ";");
		sSiteTemplate=dsProtocoleSample.getColumnValues("u_studysiteid", ";");
		sSubjectTemplate=dsProtocoleSample.getColumnValues("u_subjectid", ";");
		
    	
    	Logger.logInfo("********** Action getAllSubjectsFromSampleExpetCurrentSamples End *****************");	
		
		return bE;
	}
	

	public void doCreateSampleWithTheSameProtocole(String sSampleId, String sSiteId) throws ActionException{
		
		
		Logger.logInfo("**************Methode doCreateSampleWithTheSameProtocole Start********************");
		
		String[] sSampleIds=sSampleId.split(";");
		
		
		ArrayList<String> sNewKeyid1=new ArrayList<String>();	
		
		StringBuffer sbSQL = new StringBuffer();
		sbSQL.append("select distinct u_subjectid , u_studysiteid, sstudyid ");
		sbSQL.append("from s_sample ");
		sbSQL.append("where u_cali_status <> 'Cancelled' and sstudyid='");
		sbSQL.append(sStudy);
		sbSQL.append("' and u_subjectid !='");
		sbSQL.append(sSubjectTemplate);
		if (sSiteId != null && !sSiteId.isEmpty()) {
			sbSQL.append("' and u_studysiteid in ('");
			sbSQL.append(sSiteId.replace(";", "','"));
			sbSQL.append("')");
		}
		else {
			sbSQL.append("'");
		}
		Logger.logInfo("sbSQL.toString():" + sbSQL.toString());	
		DataSet dsSujetSite = this.getQueryProcessor().getSqlDataSet(sbSQL.toString());
		
		Logger.logInfo("**************dataset dsSujetSite********************");
		dsSujetSite.showData();
		
		StringBuffer sbSQL2 = new StringBuffer();
		sbSQL2.append("select s_sampleid, sstudyid, u_studysiteid,u_subjectid,u_visitid,sampletypeid ");
		sbSQL2.append("from s_sample ");
		sbSQL2.append("where s_sampleid in ('");
		sbSQL2.append(sSampleId.replace(";", "','"));
		sbSQL2.append("')");
		
		
		DataSet dsInfoSample = this.getQueryProcessor().getSqlDataSet(sbSQL2.toString());

		Logger.logInfo("**************dataset dsInfoSample********************");
		dsInfoSample.showData();
		
		for (int i = 0; i < sSampleIds.length; i++) {
			
			DataSet dsSampleSujetSitetocreate = new DataSet();
			
			dsSampleSujetSitetocreate.copyRow(dsSujetSite,-1,1);

			dsSampleSujetSitetocreate.addColumn("u_cali_status", DataSet.STRING);
			dsSampleSujetSitetocreate.addColumn("u_visitid", DataSet.STRING);
			dsSampleSujetSitetocreate.addColumn("sampletypeid", DataSet.STRING);
			dsSampleSujetSitetocreate.setValue(-1,"u_cali_status","Initial");
			dsSampleSujetSitetocreate.setValue(-1,"u_visitid",dsInfoSample.getValue(i,"u_visitid", ""));
			dsSampleSujetSitetocreate.setValue(-1,"sampletypeid",dsInfoSample.getValue(i,"sampletypeid", ""));
						
			
				PropertyList pl=new PropertyList();
				ap = getActionProcessor();
				pl.setProperty("sdcid","Sample");
				pl.setProperty("sstudyid",dsSampleSujetSitetocreate.getColumnValues("sstudyid", ";") );
				pl.setProperty("u_studysiteid",dsSampleSujetSitetocreate.getColumnValues("u_studysiteid", ";") );
				pl.setProperty("u_visitid",dsSampleSujetSitetocreate.getColumnValues("u_visitid", ";")); 
				pl.setProperty("sampletypeid",dsSampleSujetSitetocreate.getColumnValues("sampletypeid", ";"));
				pl.setProperty("u_subjectid",dsSampleSujetSitetocreate.getColumnValues("u_subjectid", ";"));
				pl.setProperty("u_cali_status", dsSampleSujetSitetocreate.getColumnValues("u_cali_status", ";"));
				pl.setProperty("copies", Integer.toString(dsSampleSujetSitetocreate.getRowCount()));
				ap.processAction("AddSDI", "1", pl, true);
				  
				
				sNewKeyid1.add(pl.getProperty("newkeyid1"));		
			
			
		}
		
		Logger.logInfo("*****Size of Sample Created:"+sNewKeyid1.size());
		Logger.logInfo("*****New Sample Created:"+sNewKeyid1);
		
		
		
		
		Logger.logInfo("**************Methode doCreateSampleWithTheSameProtocole End********************");

	}
	

	

	
	

}
