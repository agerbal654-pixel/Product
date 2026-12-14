package sapphire.custom.danoneworld;

//import java.util.HashMap;

import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;
import sapphire.SapphireException;
import sapphire.action.BaseAction;

import com.labvantage.opal.util.OpalUtil;

public class ReleaseAllDataSet extends BaseAction {

	QueryProcessor qp;
	ActionProcessor ap;

	public void processAction(PropertyList props) throws SapphireException{

		Logger.logInfo("ReleaseAllDataSet", "Action ReleaseAllDataSet Start...");

		ap = this.getActionProcessor();
		qp = this.getQueryProcessor();

		String sdcid = (String)props.get("sdcid");
		String keyid1 = (String)props.get("keyid1");
		String paramlistid = (String)props.get("paramlistid");
		String paramlistversionid = (String)props.get("paramlistversionid");
		String variantid = (String)props.get("variantid");
		String dataset = (String)props.get("dataset");
		String paramid = (String)props.get("paramid");
		String paramtype = (String)props.get("paramtype");
		String replicateid = (String)props.get("replicateid");

		if(OpalUtil.isSapphireNull(keyid1)
				|| OpalUtil.isSapphireNull(sdcid)
				|| OpalUtil.isSapphireNull(paramlistid)
				|| OpalUtil.isSapphireNull(paramlistversionid)
				|| OpalUtil.isSapphireNull(variantid)
				|| OpalUtil.isSapphireNull(dataset)
				|| OpalUtil.isSapphireNull(paramid)
				|| OpalUtil.isSapphireNull(paramtype)
				|| OpalUtil.isSapphireNull(replicateid)){
			throw new SapphireException("A parameter is missing.");
		}

		GetLargeSQLRequest glsr = new GetLargeSQLRequest(qp, logger);
		glsr.setSSelectClause("sdi.sdcid, sdi.keyid1, sdi.paramlistid, sdi.paramlistversionid, sdi.variantid, sdi.dataset, sdi.paramid, sdi.paramtype, sdi.replicateid ");
		glsr.setSFromClause("sdidataitem sdi ");
		glsr.setSWhereClause(new StringBuilder("(sdi.releasedflag = 'N' OR sdi.releasedflag IS NULL) and displayvalue is not null" ).toString());
		DataSet dsToBePopulated = new DataSet();
		GetLargeSQLRequest.populateDataSet(dsToBePopulated, keyid1, "sdi.keyid1");
		GetLargeSQLRequest.populateDataSet(dsToBePopulated, paramlistid, "sdi.paramlistid");
		GetLargeSQLRequest.populateDataSet(dsToBePopulated, paramlistversionid, "sdi.paramlistversionid");
		GetLargeSQLRequest.populateDataSet(dsToBePopulated, variantid, "sdi.variantid");
		GetLargeSQLRequest.populateDataSet(dsToBePopulated, dataset, "sdi.dataset");
		GetLargeSQLRequest.populateDataSet(dsToBePopulated, paramid, "sdi.paramid");
		GetLargeSQLRequest.populateDataSet(dsToBePopulated, paramtype, "sdi.paramtype");
		GetLargeSQLRequest.populateDataSet(dsToBePopulated, replicateid, "sdi.replicateid");
		GetLargeSQLRequest.populateDataSet(dsToBePopulated, sdcid, "sdi.sdcid");
		if (keyid1.indexOf(";")==0){
			dsToBePopulated.deleteRow( 0 );
		}
		DataSet dsResults = glsr.executeQuery(dsToBePopulated);
		Logger.logInfo("****** SQL returned");
		dsResults.showData();

		if(dsResults.getRowCount()>0)
		try{
			//Removed By SM 04/10/12 ticket MANTIS 4735
			/*HashMap<String, String> hmRelease = new HashMap<String, String>();
			hmRelease.put("sdcid", sdcid);
			hmRelease.put("keyid1", dsResults.getColumnValues("keyid1", ";"));
			hmRelease.put("paramlistid", dsResults.getColumnValues("paramlistid", ";"));
			hmRelease.put("paramlistversionid", dsResults.getColumnValues("paramlistversionid", ";"));
			hmRelease.put("variantid", dsResults.getColumnValues("variantid", ";"));
			hmRelease.put("dataset", dsResults.getColumnValues("dataset", ";"));
			hmRelease.put("paramid", dsResults.getColumnValues("paramid", ";"));
			hmRelease.put("paramtype", dsResults.getColumnValues("paramtype", ";"));
			hmRelease.put("replicateid", dsResults.getColumnValues("replicateid", ";"));
			ap.processAction("ReleaseDataItem", "1", hmRelease);
			*///END Removed By SM 04/10/12 ticket MANTIS 4735

			//Added By SM 04/10/12 ticket MANTIS 4735
			String actionName = "";
			ActionBlock abReleaseDI = new ActionBlock();
			for (int i=0; i< dsResults.getRowCount(); i++){
				actionName = "releaseDataItem"+i;
				abReleaseDI.setAction(actionName,"ReleaseDataItem","1");
				abReleaseDI.setActionProperty(actionName,"sdcid",sdcid);
				abReleaseDI.setActionProperty(actionName,"keyid1",dsResults.getValue(i, "keyid1",""));
				abReleaseDI.setActionProperty(actionName,"paramlistid", dsResults.getValue(i,"paramlistid", ""));
				abReleaseDI.setActionProperty(actionName,"paramlistversionid", dsResults.getValue(i,"paramlistversionid", ""));
				abReleaseDI.setActionProperty(actionName,"variantid", dsResults.getValue(i,"variantid", ""));
				abReleaseDI.setActionProperty(actionName,"dataset", dsResults.getValue(i,"dataset", ""));
				abReleaseDI.setActionProperty(actionName,"paramid", dsResults.getValue(i,"paramid", ""));
				abReleaseDI.setActionProperty(actionName,"paramtype", dsResults.getValue(i,"paramtype", ""));
				abReleaseDI.setActionProperty(actionName,"replicateid", dsResults.getValue(i,"replicateid", ""));
			}
			if(abReleaseDI.getActionCount() >0){
				ap.processActionBlock(abReleaseDI);
			}//END Added By SM 04/10/12 ticket MANTIS 4735

		}
		catch(SapphireException se){
			exception(se);
		}

		info("----------------- ACTION ReleaseAllDataSet END ----------------");
	}

	public void info(Object o) {
		if (o == null)
			logger.info("******** CUST_INFO : NULL OBJECT");
		else
			logger.info(new StringBuilder("******** CUST_INFO : ").append(
					o.toString()).toString());
	}

	public void exception(SapphireException se) throws SapphireException {
		info(se.getMessage());
		throw se;
	}

}
