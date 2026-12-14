package sapphire.custom.danoneworld;

import java.util.HashMap;

import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;

public class SampleCollection extends BaseAction {

	QueryProcessor qp;

	ActionProcessor ap;

	public int processAction(String actionid, String actionversionid, HashMap properties){

		info("----------------- ACTION SampleCollection START ----------------");

		ap = this.getActionProcessor();
		qp = this.getQueryProcessor();
		String site = properties.get("site")==null?"":(String)properties.get("site");
		String intervall = properties.get("intervall")==null?"":(String)properties.get("intervall");
		String reportid = properties.get("reportid")==null?"":(String)properties.get("reportid");
		String reportversionid = properties.get("reportversionid")==null?"":(String)properties.get("reportversionid");

		if(site.length()==0 || intervall.length()==0 || reportid.length()==0 || reportversionid.length()==0){
			error("One or more input properties are empty.");
			return FAILURE;
		}

		//Get information about selected well
		DataSet dsRetrieved=qp.getSqlDataSet(
				new StringBuilder("SELECT sys.email AS tomail, dep.u_email AS frommail FROM department dep, sysuser sys WHERE dep.departmentid='")
				.append(site).append("' AND dep.u_contact=sys.sysuserid ").toString());
		info("********CUST INFO: dsRetrieved ");
		dsRetrieved.showData();

		String frommail = dsRetrieved.getValue(0, "frommail", "");
		String tomail = dsRetrieved.getValue(0, "tomail", "");
		if(frommail.length()==0 || tomail.length()==0){
			info("The 'To' mail address (Organization => Email) and/or the 'From' mail address (mail of the default contact of the organization) are empty.");
			return FAILURE;
		}

		try{
			String ActionName = "GenerateSampleCollection";
			ActionBlock ab=new ActionBlock();
			ab.setAction(ActionName, "GenerateReport", "1");

			//report information
			ab.setActionProperty(ActionName,"destination", "email");
			ab.setActionProperty(ActionName,"reportid", reportid);
			ab.setActionProperty(ActionName,"reportversionid", reportversionid);
			ab.setActionProperty(ActionName,"keyid1",site);
			ab.setActionProperty(ActionName,"keyid2",intervall);

			//email information
			ab.setActionProperty(ActionName,"emailfrom", frommail);
			ab.setActionProperty(ActionName,"emailtolist", tomail);

			ap.processActionBlock(ab);
		}
		catch(ActionException ae){
			exception(ae);
			return FAILURE;
		}

		info("----------------- ACTION SampleCollection END ----------------");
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

}
