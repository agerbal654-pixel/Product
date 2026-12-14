package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.xml.PropertyList;

public class AddAdjuvant extends BaseAction {

	QueryProcessor qp;
	ActionProcessor ap;

	public void processAction(PropertyList properties) throws SapphireException{

		info("----------------- ACTION AddAdjuvant START ----------------");

		ap = this.getActionProcessor();
		qp = this.getQueryProcessor();

		String trial = (String)properties.get("keyid1");
		String adjuvant = (String)properties.get("adjuvantmaterial");
		String injectionRefId = (String)properties.get("injectionrefid");

		info("properties: " + properties.toJSONString(true));

		info("trial: " + trial);
		info("adjuvant: " + adjuvant);
		info("injectionRefId: " + injectionRefId);

		if(trial.length()==0){
			error("Unable to get trial id.");
		}

		/*
		//Get information about selected injectionref
		DataSet dsInjectionRef = qp.getSqlDataSet(new StringBuilder("select IR.MATERIALREFERENCE, IR.DOSAGE, IR.HYGIENECONDITIONS, IR.NECKQUALITYCHECK, ")
												.append("IR.QUANTITYFORMATERIAL, IR.QUANTITYFORPARTS, IR.QUANTITYFORPROD, IR.RECEIVED, IR.SAMPLINGPOINT, ")
												.append("IR.U_INJECTIONREFID ")
												.append("from u_injectionref IR ")
												.append("WHERE IR.U_INJECTIONREFID = '")
												.append(injectionRefId).append("' ").toString());

		info("********CUST INFO: dsInjectionRef ");
		dsInjectionRef.showData();

		int nbRow = dsInjectionRef.getRowCount();
		if(nbRow == 0){
			error("Unable to get Injection Reference.");
		}
		*/

		ActionBlock ab = new ActionBlock();

		try{
			String ActionName = "AddInjectionRef";
			ab.setAction(ActionName, "AddSDI", "1");
			ab.setActionProperty(ActionName,"sdcid", "InjectionRef");
			ab.setActionProperty(ActionName,"injctiontrialid",trial);
			ab.setActionProperty(ActionName,"materialreference",adjuvant);
			/*
			ab.setActionProperty(ActionName,"dosage",dsInjectionRef.getValue(0, "DOSAGE", ""));
			ab.setActionProperty(ActionName,"received", dsInjectionRef.getValue(0, "RECEIVED", ""));
			ab.setActionProperty(ActionName,"quantityforprod", dsInjectionRef.getValue(0, "QUANTITYFORPROD", ""));
			ab.setActionProperty(ActionName,"quantityformaterial", dsInjectionRef.getValue(0, "QUANTITYFORMATERIAL", ""));
			ab.setActionProperty(ActionName,"quantityforparts", dsInjectionRef.getValue(0, "QUANTITYFORPARTS", ""));
			ab.setActionProperty(ActionName,"samplingpoint", dsInjectionRef.getValue(0, "SAMPLINGPOINT", ""));
			ab.setActionProperty(ActionName,"hygieneconditions", dsInjectionRef.getValue(0, "HYGIENECONDITIONS", ""));
			ab.setActionProperty(ActionName,"neckqualitycheck", dsInjectionRef.getValue(0, "NECKQUALITYCHECK", ""));
			*/
			//ab.setActionProperty(ActionName,"adjuvant", dsInjectionRef.getValue(0, "U_INJECTIONREFID", ""));
			ab.setActionProperty(ActionName,"parent_injection", injectionRefId);
			ap.processActionBlock(ab);

		} catch(ActionException ae){
			exception(ae);
		}

		info("----------------- ACTION AddAdjuvant END ----------------");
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

}
