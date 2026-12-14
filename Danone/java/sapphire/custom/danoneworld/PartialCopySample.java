package sapphire.custom.danoneworld;


import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;

import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;

import com.labvantage.opal.util.OpalUtil;


/**
 *
 * @author: AJ
 * @creation: 2009/09/11
 */

public class PartialCopySample extends BaseAction {


	public ActionProcessor ap = null;
	public QueryProcessor qp = null;


    /**
     *create new copy samples with copy of all fields (except status and all tracked information) as the selected sample (no copy of links).
     *New samples are created at “Initial” status with initial tracked information.
     *@return  SUCCESS or FAILURE
     */

	public int processAction(String actionid, String actionversionid, HashMap properties) {

		logger.info("********** PartialCopySample START *******************");

		ap = this.getActionProcessor();
        qp = this.getQueryProcessor();

        String templateid=(String)(OpalUtil.isSapphireNull((String)properties.get("keyid1"))?properties.get("sampledetailid"):properties.get("keyid1"));
    	String copies=(String)properties.get("copies");
    	String requestidPrompt=(String)properties.get("requestidPrompt");

    	if(requestidPrompt==null){
    		requestidPrompt="(null)";
    	}
    	if(requestidPrompt.equals("")){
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
    		if(requestidPromptCourant.equals("(null)")){
    			requestidCourant = qp.getSqlDataSet("SELECT requestid FROM s_sample WHERE s_sampleid='"+templateidCourant+"' ").getValue(0, "requestid", "(null)");
    		}else{
    			requestidCourant=requestidPromptCourant;
    		}
    		int succesOuFailure=copierTemplate(templateidCourant,copiesCourant,requestidCourant);
    		if(succesOuFailure==FAILURE){
    			globalSuccesOuFailure=FAILURE;
    			logger.info(new StringBuilder(" Impossible de copier template ").append(templateidCourant).append("  , ").append(copiesCourant).append("  , ").append(requestidCourant).append("  , ").toString());
    		}
		}
    	return globalSuccesOuFailure;
    }

    public int copierTemplate(String templateid,String copies,String requestid){

		String samplestatus="Initial";

		if((requestid==null)){
			requestid="(null)";
		}

        System.out.println(new StringBuilder("***** CUST_INFO : Action TetsTemplate Start templateid ").append(templateid).append(" copies ").append(copies).toString());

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

            // les liens à exclure
            ab.setActionProperty(ActionName,"Excludedataitem","Y");//
            ab.setActionProperty(ActionName,"Excludedataset","Y");//
            ab.setActionProperty(ActionName,"Excludedataapproval","Y");//

            ab.setActionProperty(ActionName,"Excludesdiworkflow","Y");
            ab.setActionProperty(ActionName,"Excludesdidataitemlimits","Y");
            ab.setActionProperty(ActionName,"Excludesdidataitemspec","Y");
            ab.setActionProperty(ActionName,"Excludedataspec","Y");
            ab.setActionProperty(ActionName,"Excludedatalimit", "Y");
            ab.setActionProperty(ActionName,"Excludesdispec","Y");
            ab.setActionProperty(ActionName,"Excludesdispecrule","Y");
            ab.setActionProperty(ActionName,"Excludesdiaddress","Y");
            ab.setActionProperty(ActionName,"Excludesdicoc","Y");
            ab.setActionProperty(ActionName,"Excludesdipricelist","Y");
            ab.setActionProperty(ActionName,"Excludesdiworkitemitem","Y");
            ab.setActionProperty(ActionName,"Excludesdiapproval","Y");
            ab.setActionProperty(ActionName,"Excludesdiapprovalstep","Y");
            //ab.setActionProperty(ActionName,"Excludepricelistitem","Y");//
            //ab.setActionProperty(ActionName,"Excludechargelistitem","Y");//
            //ab.setActionProperty(ActionName,"Excludeworkgroupitem","Y");//
            //ab.setActionProperty(ActionName,"Excludeworkgroupparamlist","Y");//
            ab.setActionProperty(ActionName,"Excludes_sampledetail","Y");

            //ab.setActionProperty(ActionName,"Excludeworkitemitem","Y");//
            //ab.setActionProperty(ActionName,"Excludeworkitem","Y");//
            ab.setActionProperty(ActionName,"Excludesdiworkitem","Y");

            // les champs à mettre à null
            ab.setActionProperty(ActionName,"samplestatus",samplestatus);
            ab.setActionProperty(ActionName,"u_planned_by",sapphire.action.BaseAction.NULL);
            ab.setActionProperty(ActionName,"u_planned_date",sapphire.action.BaseAction.NULL);
            ab.setActionProperty(ActionName,"u_initial_date",sapphire.action.BaseAction.NULL);
            ab.setActionProperty(ActionName,"u_initial_by",sapphire.action.BaseAction.NULL);
            ab.setActionProperty(ActionName,"receivedby",sapphire.action.BaseAction.NULL);
            ab.setActionProperty(ActionName,"receiveddt",sapphire.action.BaseAction.NULL);
            ab.setActionProperty(ActionName,"u_inprogress_date",sapphire.action.BaseAction.NULL);
            ab.setActionProperty(ActionName,"u_inprogress_by",sapphire.action.BaseAction.NULL);
            ab.setActionProperty(ActionName,"u_completed_by",sapphire.action.BaseAction.NULL);
            ab.setActionProperty(ActionName,"completedt",sapphire.action.BaseAction.NULL);

            ab.setActionProperty(ActionName,"revieweddt",sapphire.action.BaseAction.NULL);
            ab.setActionProperty(ActionName,"reviewedby",sapphire.action.BaseAction.NULL);
            ab.setActionProperty(ActionName,"reviewdisposition",sapphire.action.BaseAction.NULL);
            ab.setActionProperty(ActionName,"reviewremarks",sapphire.action.BaseAction.NULL);
            ab.setActionProperty(ActionName,"u_review_remarks",sapphire.action.BaseAction.NULL);

            ab.setActionProperty(ActionName,"u_closed_date",sapphire.action.BaseAction.NULL);
            ab.setActionProperty(ActionName,"u_closed_by",sapphire.action.BaseAction.NULL);

            ab.setActionProperty(ActionName,"u_onhold_by",sapphire.action.BaseAction.NULL);
            ab.setActionProperty(ActionName,"u_onhold_date",sapphire.action.BaseAction.NULL);
            ab.setActionProperty(ActionName,"u_onhold_remarks",sapphire.action.BaseAction.NULL);

            ab.setActionProperty(ActionName,"u_cancelled_date",sapphire.action.BaseAction.NULL);
            ab.setActionProperty(ActionName,"u_cancelled_by",sapphire.action.BaseAction.NULL);
            ab.setActionProperty(ActionName,"u_preparation_status",sapphire.action.BaseAction.NULL);
            ab.setActionProperty(ActionName,"u_start_testing_dt",sapphire.action.BaseAction.NULL);
            ab.setActionProperty(ActionName,"u_start_testing_by",sapphire.action.BaseAction.NULL);
            ab.setActionProperty(ActionName,"storagedisposalstatus",sapphire.action.BaseAction.NULL);
            ab.setActionProperty(ActionName,"disposaldt",sapphire.action.BaseAction.NULL);
            ab.setActionProperty(ActionName,"disposedby",sapphire.action.BaseAction.NULL);

            if(!(requestid==null)){
            	ab.setActionProperty(ActionName,"requestid",requestid);
            }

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

            info("Action TetsTemplate End with",newKeyId1);
            return SUCCESS;

        }
        catch(Exception e) {
            info("Exception ",e.getMessage());
            setError(new StringBuilder("Exception  on Complete Copy of Aliquot ").append(templateid).toString());
            return FAILURE;
        }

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

