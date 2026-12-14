/**
* If one of the selected requests already have a WorkOrder which is not at "Initial" or "Cancelled" status, the edition should not be possible and the following error message must be displayed : "At least one of requests or the request selected have (has) their WorkOrder(s) to a status different than Initial or Cancelled ".
* @author Arsène Gaudé
* @version 2016/11/28
*/
package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class EditRequest extends BaseAction {

	public void processAction(PropertyList props) throws SapphireException {

		Logger.logInfo(this.getClass().getSimpleName(), "----------------- ACTION EditRequest START ----------------");
		
		String[] keyid1 = (props.get("keyid1") == null ? "" : (String) props.get("keyid1")).split(";");

		if (keyid1.length == 0) {
			error("Keyid1 not found.");
		}

		for (int i = 0; i < keyid1.length; i++) {
			String sCurrentRequest = keyid1[i];

			// Get information about selected well
			DataSet dsRetrieved = this.getQueryProcessor().getSqlDataSet(
					"select status from u_workorder where requestid = '" + sCurrentRequest + "' ");
			Logger.logInfo(this.getClass().getSimpleName(), "********CUST INFO: dsRetrieved ");
			dsRetrieved.showData();

			for (int j = 0; j < dsRetrieved.size(); j++) {
				if (!dsRetrieved.getValue(j, "status", "").equals("Initial") && !dsRetrieved.getValue(j, "status", "").equals("Cancelled")) {
					error("At least one of requests or the request selected have(has) their WorkOrder(s) status different than Initial or Cancelled.");
				}
			}
		}

		Logger.logInfo(this.getClass().getSimpleName(), "----------------- ACTION EditRequest END ----------------");
	}

	final void error(String msg) throws SapphireException {
		Logger.logInfo(this.getClass().getSimpleName(), msg);
		throw new SapphireException(msg);
	}

	final void exception(Exception e) throws SapphireException {
		Logger.logInfo(this.getClass().getSimpleName(), e.getMessage());
		error(e.getMessage());
	}

}
