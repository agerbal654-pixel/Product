package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.xml.PropertyList;

public class EditRecipientCBU extends BaseAction {

	QueryProcessor qp;
	ActionProcessor ap;

	public void processAction(PropertyList props) throws SapphireException{

		info("----------------- ACTION EditRecipientCBU START ----------------");

		ap = this.getActionProcessor();
		qp = this.getQueryProcessor();
		String [] keyid1 = (props.get("keyid1")==null?"":(String)props.get("keyid1")).split(";");

		if(keyid1.length==0){
			error("Keyid1 not found.");
		}

		for(int i=0;i<keyid1.length;i++){
			String sCurrentRequest = keyid1[i];


			//Get information about selected well
			DataSet dsRetrieved=qp.getSqlDataSet(
					"select u_parent_department from s_request, department where departmentid = u_recipient_site and s_requestid = '"+sCurrentRequest+"' ");
			info("********CUST INFO: dsRetrieved ");
			dsRetrieved.showData();

			if(dsRetrieved.getValue(0, "u_parent_department", "").length()>0){

				try{
					String ActionName = "EditRecipientCBU";
					ActionBlock ab = new ActionBlock();
					ab.setAction(ActionName, "EditSDI", "1");
					ab.setActionProperty(ActionName,"sdcid", "Request");
					ab.setActionProperty(ActionName,"keyid1", sCurrentRequest);
					ab.setActionProperty(ActionName,"u_recipient_cbu", dsRetrieved.getValue(0, "u_parent_department", ""));
					ap.processActionBlock(ab);
				}
				catch(ActionException ae){
					exception(ae);
				}

			}

		}


		info("----------------- ACTION EditRecipientCBU END ----------------");
	}

	final void error(String msg) throws SapphireException {
		info(msg);
		throw new SapphireException(msg);
	}

	final void exception(Exception e) throws SapphireException {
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
