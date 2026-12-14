package sapphire.custom.danoneworld;


import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;

import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;

import com.labvantage.opal.util.OpalUtil;


/**
 *
 * @author: AJ
 * @creation: 2009/09/11
 */

public class PartialCopyAliquot extends BaseAction {


	public ActionProcessor ap = null;
	public QueryProcessor qp = null;


    /**
     *create new copy samples with copy of all fields (except status and all tracked information) as the selected sample (no copy of links).
     *New samples are created at “Initial” status with initial tracked information.
     *@return  SUCCESS or FAILURE
     */

    public int processAction(String actionid, String actionversionid, HashMap properties) {

    	logger.info("********** PartialCopyAliquot START *******************");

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
    			requestidCourant=requestidPromptCourant;
    		}
    		int succesOuFailure=copierTemplate(templateidCourant,copiesCourant,requestidCourant,parentStatusCourant);
    		if(succesOuFailure==FAILURE){
    			globalSuccesOuFailure=FAILURE;
    			info(new StringBuilder("Impossible de copier template ").append(templateidCourant).append("  , ").append(copiesCourant).append("  , ").append(requestidCourant).append("  , ").append(parentStatusCourant).toString());
    		}
		}
    	return globalSuccesOuFailure;
    }

    public int copierTemplate(String templateid,String copies,String requestid,String parentStatus){

		String samplestatus=getSamplestatus(parentStatus);

		if(samplestatus==null){
        	samplestatus="Initial";
        }
		if((requestid==null)){
			requestid="(null)";
		}
		
        info(new StringBuilder("Action TetsTemplate Start templateid ").append(templateid).append(" copies ").append(copies).toString());


        try {

            //Open connection
            ap = this.getActionProcessor();
            qp = this.getQueryProcessor();

            String ActionName="AddSampleTemplate";
            ActionBlock ab=new ActionBlock();
            ab.setAction(ActionName,"AddSDI","1");
            ab.setActionProperty(ActionName,"sdcid","Sample");
            ab.setActionProperty(ActionName,"templateid",templateid);
            ab.setActionProperty(ActionName,"copies",copies);

            info("copierTemplate etape 1");

            // les liens à exclure
            ab.setActionProperty(ActionName,"Excludedataitem","Y");
            ab.setActionProperty(ActionName,"Excludedataset","Y");
            ab.setActionProperty(ActionName,"Excludedataapproval","Y");

            info("copierTemplate etape 2");


            ab.setActionProperty(ActionName,"Excludesdiworkflow","Y");
            ab.setActionProperty(ActionName,"Excludesdidataitemlimits","Y");
            ab.setActionProperty(ActionName,"Excludesdidataitemspec","Y");
            ab.setActionProperty(ActionName,"Excludesdispec","Y");
            ab.setActionProperty(ActionName,"Excludedatalimit", "Y");
            ab.setActionProperty(ActionName,"Excludedataspec","Y");
            ab.setActionProperty(ActionName,"Excludesdispecrule","Y");
            ab.setActionProperty(ActionName,"Excludesdiaddress","Y");
            ab.setActionProperty(ActionName,"Excludesdicoc","Y");
            ab.setActionProperty(ActionName,"Excludesdipricelist","Y");
            ab.setActionProperty(ActionName,"Excludesdiworkitemitem","Y");
            ab.setActionProperty(ActionName,"Excludesdiapproval","Y");
            ab.setActionProperty(ActionName,"Excludesdiapprovalstep","Y");
            ab.setActionProperty(ActionName,"Excludepricelistitem","Y");
            ab.setActionProperty(ActionName,"Excludechargelistitem","Y");
            ab.setActionProperty(ActionName,"Excludeworkgroupitem","Y");
            ab.setActionProperty(ActionName,"Excludeworkgroupparamlist","Y");
            ab.setActionProperty(ActionName,"Excludes_sampledetail","Y");

            info("copierTemplate etape 3");


            ab.setActionProperty(ActionName,"Excludeworkitemitem","Y");// pas dans copie partialSample
            ab.setActionProperty(ActionName,"Excludeworkitem","Y");// pas dans copie partialSample
            ab.setActionProperty(ActionName,"Excludesdiworkitem","Y");

            info("copierTemplate etape 4");


            // les champs à mettre à null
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

            info("copierTemplate etape 5");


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

            ab.setActionProperty(ActionName,"u_preparation_status",sapphire.action.BaseAction.NULL);

            ab.setActionProperty(ActionName,"storagedisposalstatus",sapphire.action.BaseAction.NULL);
            ab.setActionProperty(ActionName,"disposaldt",sapphire.action.BaseAction.NULL);
            ab.setActionProperty(ActionName,"disposedby",sapphire.action.BaseAction.NULL);

            info("copierTemplate etape 6");


            if(!(requestid==null)){
            	ab.setActionProperty(ActionName,"requestid",requestid);
            }
            ab.setActionProperty(ActionName,"basedonsampleid",templateid);

            if(samplestatus.equals("Initial")){
            	//u_initial_by
            	ab.setActionProperty(ActionName,"u_initial_by",connectionInfo.getSysuserId());
            	SimpleDateFormat sdf=new SimpleDateFormat("dd/MM/yy HH:mm:ss");
        		Calendar cal = Calendar.getInstance() ;
            	ab.setActionProperty(ActionName,"u_initial_date",sdf.format(cal.getTime()));
            }

            ap.processActionBlock(ab);
            String newKeyId1=ab.getActionProperty(ActionName,"newkeyid1");




            info(new StringBuilder("TetsTemplateSansDs End with newKeyId1 ").append(newKeyId1).toString());
            return SUCCESS;

        }
        catch(Exception e) {
            info("Exception",e.getMessage());
            setError("Error on partial copy of aliquot");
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

	/**
	 * @Description Ecriture d'un message pour le debugage de l'action dans le fichier jaguar.log
	 * et dans le journal si la création de celui-ci à été réussie.
	 * @param String msg le message
	 */
	final void info(String msg) {
		logger.info(new StringBuilder("***** CUST_INFO : ").append(msg).toString());
	}

	final void info(String title, String msg) {
		logger.info(new StringBuilder("***** CUST_INFO : ").append(title).append(" : ").append(msg).toString());
	}

}

