package sapphire.custom.danoneworld;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;

import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;

import com.labvantage.opal.util.OpalUtil;

/**
 *
 * @author: AJ
 * @creation: 2009/09/11
 */

public class CompleteCopyAliquot extends BaseAction {


	public ActionProcessor ap = null;
	public QueryProcessor qp = null;


    /**
     *create new copy samples with copy of all fields (except status and all tracked information) as the selected sample ( copy of links).
     *New samples are created at �Initial� status with initial tracked information.
     *@return  SUCCESS or FAILURE
     */

	public int processAction(String actionid, String actionversionid, HashMap properties) {

		logger.info("********** CompleteCopyAliquot START *******************");

		ap = this.getActionProcessor();
        qp = this.getQueryProcessor();


        String templateid=(String)(OpalUtil.isSapphireNull((String)properties.get("keyid1"))?properties.get("sampledetailid"):properties.get("keyid1"));
    	String copies=(String)properties.get("copies");
    	String requestidPrompt=(String)properties.get("requestidPrompt");

    	if(requestidPrompt==null || requestidPrompt.length()==0){
    		requestidPrompt="(null)";
    	}

    	String [] lesTemplateid=templateid.split(";");
    	String [] lesCopies=copies.split(";");
    	String [] lesRequestidPrompt=requestidPrompt.split(";");

    	String copiesCourant=lesCopies[0];
    	String requestidPromptCourant=lesRequestidPrompt[0];

    	int globalSuccesOuFailure=SUCCESS;

    	String requestidCourant=null;
    	for (int i = 0; i < lesTemplateid.length; i++) {
    		String templateidCourant=lesTemplateid[i];
    		DataSet dsSampleInfo = qp.getSqlDataSet("SELECT requestid, samplestatus FROM s_sample WHERE s_sampleid='"+templateidCourant+"' ");
    		String parentStatusCourant = dsSampleInfo.getValue(i, "samplestatus", "");
    		if(requestidPromptCourant.equals("(null)")){
    			requestidCourant = dsSampleInfo.getValue(0, "requestid", "(null)");
    		}else{
    			requestidCourant = requestidPromptCourant;
    		}
    		int succesOuFailure = copierTemplate(templateidCourant,copiesCourant,requestidCourant,parentStatusCourant);
    		if(succesOuFailure==FAILURE){
    			globalSuccesOuFailure=FAILURE;
    			logger.info(new StringBuilder(" Impossible de copier template ").append(templateidCourant).append("  , ").append(copiesCourant).append("  , ").append(requestidCourant).append("  , ").append(parentStatusCourant).toString());
    		}
		}
    	return globalSuccesOuFailure;
    }

    public int copierTemplate(String templateid,String copies,String requestid,String parentStatus){

		String samplestatus=getSamplestatus(parentStatus);

		if((requestid==null)){
			requestid="(null)";
		}

		Logger.logInfo(new StringBuilder("***** CUST_INFO : Action CompleteCopyAliquot Start templateid ").append(templateid).append(" parentStatus ").append(parentStatus).append(" copies ").append(copies).append(" samplestatus ").append(samplestatus).append("*").toString());


        try {

            //Open connection
            ap = this.getActionProcessor();
            qp = this.getQueryProcessor();

            String ActionName="AddSampleTemplate";
            ActionBlock ab=new ActionBlock();
            ab.setAction(ActionName,"AddSDI","1");
            ab.setActionProperty(ActionName,"sdcid","Sample");
            //ab.setActionProperty(ActionName,"overrideautokey","N");
            //ab.setActionProperty(ActionName,"createdt","N");
            ab.setActionProperty(ActionName, "templateid", templateid);
            ab.setActionProperty(ActionName, "copies", copies);
            ab.setActionProperty(ActionName, "u_localtime", Utils.getLocalDate(connectionInfo.getConnectionId()));

            // les champs � mettre � null selon le Statut

            if(samplestatus==null){
            	samplestatus="Initial";
            }

            ab.setActionProperty(ActionName,"samplestatus",samplestatus);

            if(!(samplestatus.equals("Planned"))){
            	ab.setActionProperty(ActionName,"u_planned_by",sapphire.action.BaseAction.NULL);
            	ab.setActionProperty(ActionName,"u_planned_date",sapphire.action.BaseAction.NULL);
            }

            ab.setActionProperty(ActionName,"u_initial_date",sapphire.action.BaseAction.NULL);
            ab.setActionProperty(ActionName,"u_initial_by",sapphire.action.BaseAction.NULL);

            if(!(samplestatus.equals("Received"))){
	            ab.setActionProperty(ActionName,"receivedby",sapphire.action.BaseAction.NULL);
	            ab.setActionProperty(ActionName,"receiveddt",sapphire.action.BaseAction.NULL);
	        }

            if(!(samplestatus.equals("InProgress"))){
            	ab.setActionProperty(ActionName,"u_inprogress_date",sapphire.action.BaseAction.NULL);
            	ab.setActionProperty(ActionName,"u_inprogress_by",sapphire.action.BaseAction.NULL);
            }

            if(!(samplestatus.equals("Completed"))){
            	ab.setActionProperty(ActionName,"u_completed_by",sapphire.action.BaseAction.NULL);
            	ab.setActionProperty(ActionName,"completedt",sapphire.action.BaseAction.NULL);
            }

            if(!(samplestatus.equals("Reviewed"))){
	            ab.setActionProperty(ActionName,"revieweddt",sapphire.action.BaseAction.NULL);
	            ab.setActionProperty(ActionName,"reviewedby",sapphire.action.BaseAction.NULL);
	            ab.setActionProperty(ActionName,"reviewdisposition",sapphire.action.BaseAction.NULL);
	            ab.setActionProperty(ActionName,"reviewremarks",sapphire.action.BaseAction.NULL);
	            ab.setActionProperty(ActionName,"u_review_remarks",sapphire.action.BaseAction.NULL);
            }

            if(!(samplestatus.equals("Closed"))){
            	ab.setActionProperty(ActionName,"u_closed_date",sapphire.action.BaseAction.NULL);
            	ab.setActionProperty(ActionName,"u_closed_by",sapphire.action.BaseAction.NULL);
            }

            if(!(samplestatus.equals("On hold"))){
            	ab.setActionProperty(ActionName,"u_onhold_by",sapphire.action.BaseAction.NULL);
	            ab.setActionProperty(ActionName,"u_onhold_date",sapphire.action.BaseAction.NULL);
	            ab.setActionProperty(ActionName,"u_onhold_remarks",sapphire.action.BaseAction.NULL);
            }

            if(!(samplestatus.equals("Cancelled"))){
	            ab.setActionProperty(ActionName,"u_cancelled_date",sapphire.action.BaseAction.NULL);
	            ab.setActionProperty(ActionName,"u_cancelled_by",sapphire.action.BaseAction.NULL);
            }

            if(!(samplestatus.equals("Started"))){
	            ab.setActionProperty(ActionName,"u_start_testing_dt",sapphire.action.BaseAction.NULL);
	            ab.setActionProperty(ActionName,"u_start_testing_by",sapphire.action.BaseAction.NULL);
            }

            ab.setActionProperty(ActionName,"storagedisposalstatus",sapphire.action.BaseAction.NULL);
            ab.setActionProperty(ActionName,"disposaldt",sapphire.action.BaseAction.NULL);
            ab.setActionProperty(ActionName,"disposedby",sapphire.action.BaseAction.NULL);
			ab.setActionProperty(ActionName,"collectiondt", "N");
			ab.setActionProperty(ActionName,"u_theor_duedt",sapphire.action.BaseAction.NULL);

            ab.setActionProperty(ActionName,"u_preparation_status",sapphire.action.BaseAction.NULL);

            if(!(requestid==null)){
            	ab.setActionProperty(ActionName,"requestid",requestid);
            }
            ab.setActionProperty(ActionName,"basedonsampleid", templateid);

            if(samplestatus.equals("Initial")){
            	//u_initial_by
            	ab.setActionProperty(ActionName,"u_initial_by",connectionInfo.getSysuserId());
            	SimpleDateFormat sdf=new SimpleDateFormat("dd/MM/yy HH:mm:ss");
        		Calendar cal = Calendar.getInstance() ;
            	ab.setActionProperty(ActionName,"u_initial_date",sdf.format(cal.getTime()));
            }


            ap.processActionBlock(ab);
            String newKeyId1=ab.getActionProperty(ActionName,"newkeyid1");

            ActionName="UpdateDatasetStatus";
            ActionBlock ab2=new ActionBlock();
            ab2.setAction(ActionName,"UpdateDatasetStatus","1");
            ab2.setActionProperty(ActionName,"sdcid","Sample");
            ab2.setActionProperty(ActionName,"keyid1",newKeyId1);
            ap.processActionBlock(ab2);

            Logger.logInfo(new StringBuilder("***** CUST_INFO : Action TetsTemplate End with ").append(newKeyId1).toString());
            return SUCCESS;

        }
        catch(Exception e) {
            setError(new StringBuilder("Error on Complete Copy of Aliquot ").append(templateid).toString());
            return FAILURE;
        }

    }

    private String getSamplestatus( String parentStatus) {
    	if(parentStatus==null){
    		return null;
    	}
    	if(parentStatus.equals("(null)")){
    		return null;
    	}
    	if(parentStatus.equals("")){
    		return null;
    	}
    	if((parentStatus.equals("Planned")||(parentStatus.equals("Initial")||(parentStatus.equals("Received"))))){
    		return parentStatus;
    	}
    	if((parentStatus.equals("Completed")||(parentStatus.equals("On hold"))||(parentStatus.equals("InProgress"))||(parentStatus.equals("Reviewed")||(parentStatus.equals("Closed"))))){
    		return "Received";
    	}
    	return null;
    }

}

