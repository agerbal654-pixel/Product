package sapphire.custom.danoneworld;

import java.util.HashMap;

import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;

public class LinkManySampleTmp extends BaseAction {

	QueryProcessor qp;

	ActionProcessor ap;

	public int processAction(String actionid, String actionversionid, HashMap properties){

		info("----------------- ACTION LinkManySampleTmp START ----------------");

		ap = this.getActionProcessor();
		qp = this.getQueryProcessor();
		String sEntityId = properties.get("s_requestid")==null?"":(String)properties.get("s_requestid");
		String sampleid = properties.get("s_sampleid")==null?"":(String)properties.get("s_sampleid");
		String sdcid = properties.get("sdcid")==null?"":(String)properties.get("sdcid");
		String numcopies = properties.get("numcopies")==null?"":(String)properties.get("numcopies");
		String sEntityType = properties.get("entitytype")==null?"":(String)properties.get("entitytype");

		if(sEntityType.length()==0 || sEntityId.length()==0 || sampleid.length()==0 || sdcid.length()==0){
			error("Input parameter is missing.");
			return FAILURE;
		}

		try{
			String sSQL = "";
			if(sEntityType.equalsIgnoreCase("Event")){
				sSQL = new StringBuilder("SELECT s_sampleid FROM u_requestsample WHERE u_eventid='").append(sEntityId).append("' AND s_sampleid IN ('").append(sampleid.replaceAll(";","','")).append("') ").toString();
			}
			else if(sEntityType.equalsIgnoreCase("Request")){
				sSQL = new StringBuilder("SELECT s_sampleid FROM u_requestsample WHERE s_requestid='").append(sEntityId).append("' AND s_sampleid IN ('").append(sampleid.replaceAll(";","','")).append("') ").toString();
			}
			else{
				error("Invaid entity type.");
			}

			DataSet dsSampleExist = qp.getSqlDataSet(sSQL);
			if(dsSampleExist.getRowCount()>0){
				error(new StringBuilder("Sample(s) ").append(dsSampleExist.getColumnValues("s_sampleid", ";")).append(" are already linked with ").append(sEntityType).append(" ").append(sEntityId).toString());
				return FAILURE;
			}

			String [] tabSampleid = sampleid.split(";");
			ActionBlock ab=new ActionBlock();

			String sFieldToEdit = "";
			if(sEntityType.equalsIgnoreCase("Event")){
				sFieldToEdit = "u_eventid";
			}
			else{
				sFieldToEdit = "s_requestid";
			}

			for(int i=0;i<tabSampleid.length;i++){
				String ActionName= new StringBuilder("AddTemplateSample").append(i).toString();
				ab.setAction(ActionName, "AddSDI", "1");
				ab.setActionProperty(ActionName, "sdcid", "RequestSample");
				ab.setActionProperty(ActionName, sFieldToEdit, sEntityId);
				ab.setActionProperty(ActionName, "s_sampleid", tabSampleid[i]);
				ab.setActionProperty(ActionName, "numcopies", numcopies);
			}
			ap.processActionBlock(ab);
		}
		catch(Exception ae){
			exception(ae);
			return FAILURE;
		}

		info("----------------- ACTION LinkManySampleTmp END ----------------");
		return SUCCESS;
	}

	private void error(String msg) {
		info(msg);
		setError(msg);
	}

	private void exception(Exception e) {
		info(e.getMessage());
		e.printStackTrace();
		setError(e.getMessage());
	}

	/**
	 * @Description Ecriture d'un message pour le debugage de l'action dans le fichier jaguar.log
	 * @param String msg le message
	 */
	private void info(String msg) {
		logger.info(new StringBuilder("***** CUST_INFO : ").append(msg).toString());
	}

	final void linkToRequestTemplate(){

	}

	final void linkToEventTemplate(){

	}

}
