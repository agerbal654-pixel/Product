package sapphire.custom.danoneworld;

import java.util.HashMap;

import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;

public class UpdateSampleStatus extends BaseAction{

	QueryProcessor qp;
	ActionProcessor ap;

	public int processAction(String actionid, String actionversionid, HashMap properties){

		System.out.println("----------------- ACTION UpdateSampleStatus START ----------------");

		ap = this.getActionProcessor();
		qp = this.getQueryProcessor();

		String keyid1 = properties.get("keyid1")==null?"":(String)properties.get("keyid1");
		String action = properties.get("action")==null?"":(String)properties.get("action");
		String sqlKeyid1 = keyid1.replaceAll(";", "','");

		if(keyid1.equals("") || action.equals("")){
			setError("A parameter for action is missing.");
			return FAILURE;
		}

		//Get information about selected well
		DataSet dsSample=qp.getSqlDataSet(
				new StringBuilder("SELECT sa.SAMPLESTATUS, sa.BATCHID, sa.REQUESTID, sd.S_DATASETSTATUS ")
				.append("FROM S_SAMPLE sa LEFT OUTER JOIN SDIDATA sd ON (sd.keyid1=sa.s_sampleid AND sd.sdcid='Sample') ")
				.append("WHERE sa.S_SAMPLEID IN ('").append(sqlKeyid1).append("') ").toString());
		message("********CUST INFO: dsPlateWell ");
		dsSample.showData();

		int nbRow = dsSample.getRowCount();
		if(nbRow==0){
			setError("Selected samples don't have any linked analysis.");
			return FAILURE;
		}

		if(action.equalsIgnoreCase("Release")){

		}
		else if(action.equalsIgnoreCase("Save and release")){

		}
		else if(action.equalsIgnoreCase("Replicate")){

		}
		else if(action.equalsIgnoreCase("Retest")){

		}
		else if(action.equalsIgnoreCase("Remeasure")){

		}
		else if(action.equalsIgnoreCase("Unrelease")){

		}

		try{
			String ActionName="EditionStatutSample";
			ActionBlock ab=new ActionBlock();
			ab.setAction(ActionName,"EditSDI","1");
			ab.setActionProperty(ActionName,"sdcid","Sample");
			ap.processActionBlock(ab);
		}
		catch(ActionException ae){
			setError("");
			message("");
			return FAILURE;
		}

		logger.info("----------------- ACTION UpdateSampleStatus END ----------------");
		properties.put("message", "");
		return SUCCESS;
	}


	/**
	 * @Description Ecriture d'un message pour le debugage de l'action dans le fichier jaguar.log
	 * et dans le journal si la création de celui-ci à été réussie.
	 * @param String msg le message
	 */
	private void message(String msg){
		logger.info(new StringBuilder("***** CUST_INFO : ").append(msg).toString());
	}

}
