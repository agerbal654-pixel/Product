package sapphire.custom.danoneworld;


import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;

import sapphire.accessor.ActionException;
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
 *
 * 		modification : Marc Couture
 * 		Date : 28/03/2011
 */

public class CompleteCopySample extends BaseAction {


	public ActionProcessor ap = null;
	public QueryProcessor qp = null;


    /**
     *create new copy samples with copy of all fields (except status and all tracked information) as the selected sample ( copy of links).
     *New samples are created at �Initial� status with initial tracked information.
     *@return  SUCCESS or FAILURE
     */

	public int processAction(String actionid, String actionversionid, HashMap properties) {

		logger.info("********** CompleteCopySample START *******************");

		 	ap = this.getActionProcessor();
	        qp = this.getQueryProcessor();

	        Set set = properties.entrySet();
	        for(Iterator it = set.iterator();it.hasNext();){
	        	logger.info(it.next().toString());
	        }


	    	//String templateid=(String)(OpalUtil.isSapphireNull((String)properties.get("keyid1"))?properties.get("sampledetailid"):properties.get("keyid1")); removed by marc couture 28/03/11

	    	/*----------------------- modified by mcouture 28/03/2011 ---------------------------*/
	    	String calculationRules=(String)properties.get("calculationRules");
	    	if(calculationRules != null){
	    		int globalSuccesOuFailure=SUCCESS;
	    		logger.info("********** Calculation Rules *******************");
	    		logger.info(new StringBuilder(" Calculation Rules =  ").append(calculationRules).toString());
	    		if(calculationRules.compareToIgnoreCase("B-4002-R001") == 0){
	    			logger.info("********** B-4002-R001 *******************");

	    			String templateid=(String)(OpalUtil.isSapphireNull((String)properties.get("keyid1"))?properties.get("sampledetailid"):properties.get("keyid1"));

	    			String copiesCourant = null;

	    			String requestidPrompt=(String)properties.get("requestidPrompt");

		    		System.out.println();
		    		if(requestidPrompt==null){
		    			requestidPrompt="(null)";
		    		}
		    		if(requestidPrompt.equals("")){
		    			requestidPrompt="(null)";
		    		}

		    		String [] lesTemplateid=templateid.split(";");
		    		String [] lesRequestidPrompt=requestidPrompt.split(";");

		    		String requestidPromptCourant=lesRequestidPrompt[0];

		    		String requestidCourant=null;
					String theordtCourant=null;
		    		for (int i = 0; i < lesTemplateid.length; i++) {
		    			String templateidCourant=lesTemplateid[i];

		    			double quantity = qp.getSqlDataSet("select b.u_quantity from s_batch b join s_sample s on b.s_batchid = s.batchid where s.s_sampleid = '"+templateidCourant+"' ").getDouble(0, "u_quantity");
		    			double result = 0;
		    			int result2 = 0;
		    			if(quantity > 0){
		    				if(quantity > 10){
		    					result = Math.ceil(Math.pow(quantity, (1.0/3.0)));
		    					result2 = (int)result;
		    					copiesCourant = String.valueOf(result2);
		    				}
		    				else
		    					copiesCourant = "3";

		    				if(requestidPromptCourant.equals("(null)")){
		    					requestidCourant = qp.getSqlDataSet("SELECT requestid FROM s_sample WHERE s_sampleid='"+templateidCourant+"' ").getValue(0, "requestid", "(null)");
		    				}else{
		    					requestidCourant=requestidPromptCourant;
		    				}

							theordtCourant = qp.getSqlDataSet("SELECT max(u_analysis_due_date) theordt FROM sdidata WHERE keyid1='"+templateidCourant+"' ").getValue(0, "theordt", "(null)");

		    				logger.info(new StringBuilder(" Sampleid ").append(templateidCourant).append("  , copiesCourant = ").append(copiesCourant).append("  , ").append(requestidCourant).append("  , ").append("  , Quantity = ").append(quantity).append("  , Result = ").append(result).append("  , Result2 = ").append(result2).toString());

							int succesOuFailure=copierTemplate(templateidCourant,copiesCourant,requestidCourant,theordtCourant);
		    				if(succesOuFailure==FAILURE){
		    					globalSuccesOuFailure=FAILURE;
		    					logger.info(new StringBuilder(" Impossible de copier template ").append(templateidCourant).append("  , copiesCourant").append("  , ").append(requestidCourant).append("  , ").toString());
		    				}
		    			}
		    			else{
		    				globalSuccesOuFailure=FAILURE;
		    				logger.info("Quantity must be positive or not empty");
		    			}
		    		}
	    		}
	    		return globalSuccesOuFailure;
	    	}
	    	else{
	    		/*------------------------End of modification --------------------------------------*/
	    		String templateid=(String)(OpalUtil.isSapphireNull((String)properties.get("keyid1"))?properties.get("sampledetailid"):properties.get("keyid1"));
	    		String copies=(String)properties.get("copies");

	    		String requestidPrompt=(String)properties.get("requestidPrompt");

	    		System.out.println();
	    		if(requestidPrompt==null){
	    			requestidPrompt="(null)";
	    		}
	    		if(requestidPrompt.equals("")){
	    			requestidPrompt="(null)";
	    		}

	    		String [] lesTemplateid=templateid.split(";");
	    		String [] lesCopies=copies.split(";");
	    		String [] lesRequestidPrompt=requestidPrompt.split(";");
	    		//String [] lesRequestidSample=requestidSample.split(";");


	    		String copiesCourant=lesCopies[0];
	    		String requestidPromptCourant=lesRequestidPrompt[0];

	    		int globalSuccesOuFailure=SUCCESS;

	    		String requestidCourant=null;
				String theordtCourant=null;
				for (int i = 0; i < lesTemplateid.length; i++) {
	    			String templateidCourant=lesTemplateid[i];

	    			if(requestidPromptCourant.equals("(null)")){
	    				requestidCourant = qp.getSqlDataSet("SELECT requestid FROM s_sample WHERE s_sampleid='"+templateidCourant+"' ").getValue(0, "requestid", "(null)");
	    			}else{
	    				requestidCourant=requestidPromptCourant;
	    			}

					theordtCourant = qp.getSqlDataSet("SELECT max(u_analysis_due_date) theordt FROM sdidata WHERE keyid1='"+templateidCourant+"' ").getValue(0, "theordt", "(null)");

					int succesOuFailure=copierTemplate(templateidCourant,copiesCourant,requestidCourant,theordtCourant);
	    			if(succesOuFailure==FAILURE){
	    				globalSuccesOuFailure=FAILURE;
	    				logger.info(new StringBuilder(" Impossible de copier template ").append(templateidCourant).append("  , copiesCourant").append("  , ").append(requestidCourant).append("  , ").toString());
	    			}
	    		}
	    		return globalSuccesOuFailure;
	    	}
    	//return globalSuccesOuFailure; removed by marc couture 28/03/11
    }

	public int copierTemplate(String templateid,String copies,String requestid,String theordt){

		String samplestatus="Initial";

		if((requestid==null)){
			requestid="(null)";
		}

        Logger.logInfo(new StringBuilder("***** CUST_INFO : Action TetsTemplate Start templateid ").append(templateid).append(" copies ").append(copies).toString());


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
            //ab.setActionProperty(ActionName, "u_localtime", Utils.getLocalDate(connectionInfo.getConnectionId()));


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

            ab.setActionProperty(ActionName,"u_preparation_status",sapphire.action.BaseAction.NULL);

            ab.setActionProperty(ActionName,"storagedisposalstatus",sapphire.action.BaseAction.NULL);
            ab.setActionProperty(ActionName,"disposaldt",sapphire.action.BaseAction.NULL);
            ab.setActionProperty(ActionName,"disposedby",sapphire.action.BaseAction.NULL);
			ab.setActionProperty(ActionName,"collectiondt", "N");


            if(!(requestid==null)){
            	ab.setActionProperty(ActionName,"requestid",requestid);
            }

			if(!(theordt==null)){
				ab.setActionProperty(ActionName,"u_theor_duedt",theordt);
			}

			if(samplestatus.equals("Initial")){
            	//u_initial_by
            	ab.setActionProperty(ActionName,"u_initial_by",connectionInfo.getSysuserId());
            	SimpleDateFormat sdf=new SimpleDateFormat("dd/MM/yy HH:mm:ss");
        		Calendar cal = Calendar.getInstance() ;
            	ab.setActionProperty(ActionName,"u_initial_date",sdf.format(cal.getTime()));
            }

            info("AddSampleTemplate ",ab);
            ap.processActionBlock(ab);
            String newKeyId1=ab.getActionProperty(ActionName,"newkeyid1");

            ActionName="UpdateDatasetStatus";
            ActionBlock ab2=new ActionBlock();
            ab2.setAction(ActionName,"UpdateDatasetStatus","1");
            ab2.setActionProperty(ActionName,"sdcid","Sample");
            ab2.setActionProperty(ActionName,"keyid1",newKeyId1);
            info("UpdateDataSet",ab2);
            ap.processActionBlock(ab2);

            Logger.logInfo(new StringBuilder("***** CUST_INFO : Action TetsTemplate End with ").append(newKeyId1).toString());
            return SUCCESS;

        }
        catch(Exception e) {
            setError(new StringBuilder("Error on Complete Copy of sample ").append(templateid).toString());
            e.getMessage();
            return FAILURE;
        }

    }

	final void info(String blockName, ActionBlock ab) throws ActionException{

		int iNbrAction = ab.getActionCount();
		info(new StringBuilder("Properties of action number ").append(iNbrAction).append(" from ActionBlock ").append(blockName).toString());
		for(int i=0;i<iNbrAction;i++){
			info(ab.getActionProperties(i).entrySet().toString());
		}
	}

	private void info(String msg) {
		logger.info(msg);
	}

    /**
     * retourne le sample status d'un aliquot
     * @param qp2
     * @param isSample
     * @param templateid
     * @param basedonsampleid
     * @param isComplet
     * @return Initial si sample return null si on trouve pas de status pour le parent
     */
	private String getSamplestatus(QueryProcessor qp2, boolean isSample, String templateid, String basedonsampleid, boolean isComplet) {
		if(isSample){
			return "Initial";
		}
		// aliqout
		if(basedonsampleid==null){
			return null;
		}
		if(basedonsampleid.equals("(null)")){
			return null;
		}
		if(basedonsampleid.equals("")){
			return null;
		}


		String parentStatus=getParentStatus(qp2,basedonsampleid);
		if(parentStatus==null){
			return null;
		}
		if((parentStatus.equals("Planned")||(parentStatus.equals("Initial")||(parentStatus.equals("Received"))))){
			return parentStatus;
		}

		if((parentStatus.equals("Completed")||(parentStatus.equals("Reviewed")||(parentStatus.equals("Closed"))))){
			return "Received";
		}
		return null;
	}


	private String getParentStatus(QueryProcessor qp2, String basedonsampleid) {
		if(basedonsampleid==null){
			return null;
		}
		String requete = new StringBuilder("select samplestatus from s_sample where s_sampleid='").append(basedonsampleid).append("' ").toString();
		DataSet ds = qp2.getSqlDataSet(requete);
		String parentStatus = ds.getValue(0, "samplestatus");
		return parentStatus;
	}


}

