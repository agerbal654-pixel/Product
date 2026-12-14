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
 * @version AddDataSetLR.java  pour la R5.0
 * <BR> Creation: 2007/08/28
 * <BR> Modification:
 */

public class AddDataSetLR extends BaseAction {

	@Override
	public int processAction(String actionid, String actionversionid, HashMap properties) {
		Logger.logInfo("----------------- START AddDataSetLR -------------------");
		ActionProcessor ap = getActionProcessor();


		String keyid1 = properties.get("keyid1") == null ? "" : (String)properties.get("keyid1");
		String paramlistid = properties.get("paramlistid") == null ? "" : (String)properties.get("paramlistid");
		String paramlistversionid = properties.get("paramlistversionid") == null ? "" : (String)properties.get("paramlistversionid");
		String variantid = properties.get("variantid") == null ? "" : (String)properties.get("variantid");
		String sdcid = properties.get("sdcid") == null ? "" : (String)properties.get("sdcid");


		Logger.logInfo("keyid1 " + keyid1);
		Logger.logInfo("paramlistid " + paramlistid);
		Logger.logInfo("paramlistversionid " + paramlistversionid);
		Logger.logInfo("variantid " + variantid);
		Logger.logInfo("sdcid " + sdcid);


		try{
			ActionBlock ab = new ActionBlock();
			ab.setAction("AddDataSet", "AddDataSet", "1");
			ab.setActionProperty("AddDataSet", "sdcid", sdcid);
			ab.setActionProperty("AddDataSet", "keyid1", keyid1);
			ab.setActionProperty("AddDataSet", "paramlistid", paramlistid);
			ab.setActionProperty("AddDataSet", "paramlistversionid", paramlistversionid);
			ab.setActionProperty("AddDataSet", "variantid", variantid);
			ap.processActionBlock(ab);

		}
		catch(ActionException e){
			Logger.logInfo("Error during AddDataSetLR");
			return FAILURE;
		}
		Logger.logInfo("----------------- END AddDataSetLR -------------------");
		return SUCCESS;
	}
}