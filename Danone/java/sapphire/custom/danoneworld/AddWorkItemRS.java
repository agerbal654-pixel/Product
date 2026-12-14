package sapphire.custom.danoneworld;

import java.util.HashMap;
import sapphire.action.BaseAction;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
/**
 * <BR>SPLIMS
 * @version AddWorkItemRS.java
 * <BR> Creation: 2016/12/21
 * <BR> Author: Imane EL HAKMAOUI
 */

public class AddWorkItemRS extends BaseAction {

	@Override
	public int processAction(String actionid, String actionversionid, HashMap properties) {
		Logger.logInfo("----------------- START AddWorkItemRS -------------------");
		ActionProcessor ap = getActionProcessor();


		String keyid1 = properties.get("keyid1") == null ? "" : (String)properties.get("keyid1");
		String workitemid = properties.get("workitemid") == null ? "" : (String)properties.get("workitemid");
		String workitemversionid = properties.get("workitemversionid") == null ? "" : (String)properties.get("workitemversionid");
		String sdcid = properties.get("sdcid") == null ? "" : (String)properties.get("sdcid");


		Logger.logInfo("keyid1 " + keyid1);
		Logger.logInfo("workitemid " + workitemid);
		Logger.logInfo("workitemversionid " + workitemversionid);
		Logger.logInfo("sdcid " + sdcid);


		try{
			ActionBlock ab = new ActionBlock();
			ab.setAction("AddWorkItemRS", "AddSDIWorkItem", "1");
			ab.setActionProperty("AddWorkItemRS", "sdcid", sdcid);
			ab.setActionProperty("AddWorkItemRS", "keyid1", keyid1);
			ab.setActionProperty("AddWorkItemRS", "workitemid", workitemid);
			ab.setActionProperty("AddWorkItemRS", "workitemversionid", workitemversionid);
			ap.processActionBlock(ab);

		}
		catch(ActionException e){
			Logger.logInfo("Error during AddWorkItemRS");
			return FAILURE;
		}
		Logger.logInfo("----------------- END AddWorkItemRS -------------------");
		return SUCCESS;
	}
}