package sapphire.custom.danoneworld;

import java.util.HashMap;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.xml.PropertyList;

import com.labvantage.opal.util.OpalUtil;

public class SpecialPartialCopySample extends BaseAction {

	QueryProcessor qp;
	ActionProcessor ap;

	public void processAction(PropertyList props) throws SapphireException{

		info("----------------- ACTION SpecialPartialCopySample START ----------------");

		ap = this.getActionProcessor();
		qp = this.getQueryProcessor();

		String templateid=(String)(OpalUtil.isSapphireNull((String)props.get("keyid1"))?props.get("sampledetailid"):props.get("keyid1"));
		int copies=Integer.parseInt((String)props.get("copies"));
		String requestidPrompt=(String)props.get("requestidPrompt");

		ActionBlock ab = new ActionBlock();

		//Get information about selected tempalte
		DataSet dsRetrieved=qp.getSqlDataSet(
				new StringBuilder("SELECT * FROM s_sample WHERE s_sampleid IN ('").append(templateid.replaceAll(";","','")).append("') ").toString());
		info("********CUST INFO: dsRetrieved ");
		dsRetrieved.showData();

		if(dsRetrieved.getRowCount() > 0){
			for(int i = 0; i < dsRetrieved.getRowCount(); i++){

				String sRequestCourant = requestidPrompt;

				if(requestidPrompt==null || requestidPrompt.length()==0){

					sRequestCourant = dsRetrieved.getValue(i, "REQUESTID", "(null)");

				}


				HashMap<String, String> hmSampleToAddProperty = new HashMap<String, String>();
				for(int j=0; j<dsRetrieved.getColumnCount(); j++){

					String sCurrentColumnid = dsRetrieved.getColumnId(j).toLowerCase();
					hmSampleToAddProperty.put(sCurrentColumnid, dsRetrieved.getValue(i, sCurrentColumnid, "(null)"));

				}


				//Standards fields
		        hmSampleToAddProperty.remove("createdt");
		        hmSampleToAddProperty.remove("createby");
		        hmSampleToAddProperty.remove("createtool");
		        hmSampleToAddProperty.remove("moddt");
		        hmSampleToAddProperty.remove("modby");
		        hmSampleToAddProperty.remove("modtool");
		        hmSampleToAddProperty.remove("tracelogid");
		        hmSampleToAddProperty.remove("usersequence");
		        hmSampleToAddProperty.remove("s_sampleid");


		        // les champs à mettre à null
				hmSampleToAddProperty.put("samplestatus", "Initial");
		        hmSampleToAddProperty.put("u_planned_by",BaseAction.NULL);
		        hmSampleToAddProperty.put("u_planned_date",BaseAction.NULL);
		        hmSampleToAddProperty.put("u_initial_date", "N");
		        hmSampleToAddProperty.put("u_initial_by", connectionInfo.getSysuserId());
		        hmSampleToAddProperty.put("receivedby",BaseAction.NULL);
		        hmSampleToAddProperty.put("receiveddt",BaseAction.NULL);
		        hmSampleToAddProperty.put("u_inprogress_date",BaseAction.NULL);
		        hmSampleToAddProperty.put("u_inprogress_by",BaseAction.NULL);
		        hmSampleToAddProperty.put("u_completed_by",BaseAction.NULL);
		        hmSampleToAddProperty.put("completedt",BaseAction.NULL);

		        hmSampleToAddProperty.put("revieweddt",BaseAction.NULL);
		        hmSampleToAddProperty.put("reviewedby",BaseAction.NULL);
		        hmSampleToAddProperty.put("reviewdisposition",BaseAction.NULL);
		        hmSampleToAddProperty.put("reviewremarks",BaseAction.NULL);
		        hmSampleToAddProperty.put("u_review_remarks",BaseAction.NULL);

		        hmSampleToAddProperty.put("u_closed_date", BaseAction.NULL);
		        hmSampleToAddProperty.put("u_closed_by", BaseAction.NULL);

		        hmSampleToAddProperty.put("u_onhold_by", BaseAction.NULL);
		        hmSampleToAddProperty.put("u_onhold_date", BaseAction.NULL);
		        hmSampleToAddProperty.put("u_onhold_remarks", BaseAction.NULL);

		        hmSampleToAddProperty.put("u_cancelled_date", BaseAction.NULL);
		        hmSampleToAddProperty.put("u_cancelled_by", BaseAction.NULL);
		        hmSampleToAddProperty.put("u_preparation_status",BaseAction.NULL);
		        hmSampleToAddProperty.put("u_start_testing_dt",BaseAction.NULL);
		        hmSampleToAddProperty.put("u_start_testing_by",BaseAction.NULL);
		        hmSampleToAddProperty.put("storagedisposalstatus",BaseAction.NULL);
		        hmSampleToAddProperty.put("disposaldt",BaseAction.NULL);
		        hmSampleToAddProperty.put("disposedby",BaseAction.NULL);

		        hmSampleToAddProperty.put("requestid", sRequestCourant);

		        hmSampleToAddProperty.put("copies", copies+"");

				String sActionName = new StringBuffer("AddSample").append(i).toString();
				ab.setAction(sActionName, "AddSDI", "1");
				ab.setActionProperty(sActionName, "sdcid", "Sample");
				ab.setActionProperties(sActionName, hmSampleToAddProperty);
			}
			ap.processActionBlock(ab);
		}
		info("----------------- ACTION SpecialPartialCopySample END ----------------");
	}

	final void error(String msg) throws SapphireException{
		info(msg);
		throw new SapphireException(msg);
	}

	final void exception(Exception e) throws SapphireException{
		info(e.getMessage());
		error(e.getMessage());
	}

	/**
	 * @Description Ecriture d'un message pour le debugage de l'action dans le fichier jaguar.log
	 * @param String msg le message
	 */
	final void info(String msg) {
		logger.info("***** CUST_INFO : " + msg);
	}

}
